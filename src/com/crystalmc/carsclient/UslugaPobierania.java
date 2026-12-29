package com.crystalmc.carsclient;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.IBinder;

/**
 * Pobieranie gier w tle (15.12.2026): usluga pierwszoplanowa (system nie zabije procesu, gdy Client jest w tle)
 * + powiadomienie z paskiem, MB, predkoscia i pozostalym czasem. Po pobraniu:
 *  - Root / Shizuku: instaluje od razu ("Instalowanie..." na tym samym powiadomieniu), potem "Zainstalowano";
 *  - instalator systemowy: Client w tle -> powiadomienie "Gotowe do instalacji" (stukniecie otwiera Client,
 *    a ten od razu pokazuje systemowe okno instalacji - Baza.onStart).
 * Tylko gry - aktualizacje samego Clienta pobiera sie w oknie aplikacji (bez powiadomien).
 */
public final class UslugaPobierania extends Service {
    static final int ID_POSTEP = 41, ID_KONIEC = 42;
    private static final String KANAL_POSTEP = "pobieranie", KANAL_KONIEC = "pobrane";
    private static final String ANULUJ = "com.crystalmc.carsclient.ANULUJ";

    /** Ile ekranow Clienta jest widocznych (Baza.onStart/onStop). 0 = Client w tle. */
    static int widoczne;
    /** Systemowe okno "Zainstalowac?" odlozone, bo Client byl w tle - pokaze je pierwszy widoczny ekran. */
    static Intent czekaNaPotwierdzenie;

    private static boolean[] przerwij;
    private static Notification biezace;

    // ------------------------------------------------------------------ usluga

    @Override
    public int onStartCommand(Intent i, int flagi, int id) {
        if (i != null && ANULUJ.equals(i.getAction())) {
            boolean[] p = przerwij;
            if (p != null) p[0] = true;
            return START_NOT_STICKY;
        }
        Notification n = biezace;
        if (n == null) {
            stopSelf();
            return START_NOT_STICKY;
        }
        try {
            if (Build.VERSION.SDK_INT >= 29) startForeground(ID_POSTEP, n, 1 /* ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC */);
            else startForeground(ID_POSTEP, n);
        } catch (Throwable e) {
            stopSelf();       // np. zakaz uruchomienia z tla - pobieranie i tak idzie, tylko bez ochrony procesu
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        stopForeground(true);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    // ------------------------------------------------------------------ dla okna pobierania

    /** Postep okna + to samo w powiadomieniu (tylko gry). Wywolac w watku UI, gdy Client jest na ekranie. */
    static Pobieranie.Postep owin(final Context ctx, final Pobieranie.Zadanie z, Drawable ikona, boolean[] stop,
                                  final boolean test, final Pobieranie.Postep okno) {
        final Context c = ctx.getApplicationContext();
        final String j = Gra.jezyk;
        kanaly(c);
        przerwij = stop;
        final Bitmap duza = bitmapa(ikona);
        final String tytul = z.opis != null ? z.opis : "Cars";
        final Notification.Builder nb = budowniczy(c, KANAL_POSTEP)
                .setSmallIcon(R.drawable.ic_pobieranie)
                .setContentTitle(tytul)
                .setContentText(Teksty.t(j, "n_dl") + "…")
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setColor(Ui.AKCENT)
                .setCategory(Notification.CATEGORY_PROGRESS)
                .setContentIntent(otworz(c))
                .setProgress(100, 0, true);
        if (duza != null) nb.setLargeIcon(duza);
        //noinspection deprecation
        nb.addAction(0, Teksty.t(j, "cancel"), PendingIntent.getService(c, 1,
                new Intent(c, UslugaPobierania.class).setAction(ANULUJ), niezmienny()));
        biezace = nb.build();
        try {
            Intent us = new Intent(c, UslugaPobierania.class);
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(us);
            else c.startService(us);
        } catch (Throwable ignored) {
        }

        return new Pobieranie.Postep() {
            long ostatnio, start = System.currentTimeMillis(), odBajtow = -1;
            int etap = POBIERANIE;

            @Override
            public void etap(int e) {
                etap = e;
                okno.etap(e);
                if (e == POTWIERDZ) {
                    zakoncz(c);
                    // w tle: "Gotowe do instalacji" (na ekranie systemowe okno pokazalo sie samo)
                    if (widoczne == 0) koniecPowiadomienie(c, tytul, duza, "n_ready", "n_ready_d", true);
                    return;
                }
                nb.setContentText(Teksty.t(j, e == SPRAWDZANIE ? "n_verify" : e == INSTALOWANIE ? "n_inst" : "n_dl") + "…")
                        .setSubText(null).setProgress(100, 0, true);
                if (e != POBIERANIE && Build.VERSION.SDK_INT >= 24) nb.setActions();   // instalacji nie da sie przerwac
                pokaz(c, nb);
            }

            @Override
            public void pasek(float f, long zr, long cal) {
                okno.pasek(f, zr, cal);
                if (etap != POBIERANIE) return;
                long teraz = System.currentTimeMillis();
                if (odBajtow < 0 && zr > 0) {           // wznowione pobieranie: predkosc liczona od tego miejsca
                    odBajtow = zr;
                    start = teraz;
                }
                if (teraz - ostatnio < 1000 && f < 1f) return;   // system i tak nie odswieza czesciej
                ostatnio = teraz;
                int proc = f < 0 ? 0 : Math.round(f * 100);
                String mb = cal > 0 ? String.format(java.util.Locale.ROOT, "%.1f / %.1f MB", zr / 1048576.0, cal / 1048576.0) : "";
                double sek = (teraz - start) / 1000.0;
                double bps = sek > 1.5 && odBajtow >= 0 ? (zr - odBajtow) / sek : 0;
                String podpis = f < 0 ? null : proc + "%";
                if (bps > 0 && cal > zr) {
                    mb += String.format(java.util.Locale.ROOT, "  ·  %.1f MB/s", bps / 1048576.0);
                    podpis += "  ·  " + String.format(Teksty.t(j, "n_left"), czas((long) ((cal - zr) / bps)));
                }
                nb.setContentText(mb.length() > 0 ? mb : Teksty.t(j, "n_dl") + "…").setSubText(podpis)
                        .setProgress(100, proc, f < 0);
                pokaz(c, nb);
            }

            @Override
            public void koniec(boolean ok, String blad, boolean anulowano) {
                zakoncz(c);
                if (ok && !test) Pobieranie.zapamietajLatke(c, z);
                okno.koniec(ok, blad, anulowano);
                if (anulowano || widoczne > 0) return;   // na ekranie wynik pokazuje okno
                if (ok) koniecPowiadomienie(c, tytul, duza, "n_done", "n_done_d", false);
                else koniecPowiadomienie(c, tytul, duza, "n_fail", blad, false);
            }
        };
    }

    /** Systemowe okno instalacji, gdy Client jest w tle: odloz (pokaze je Baza.onStart). */
    static void odloz(Intent potw) {
        czekaNaPotwierdzenie = potw;
    }

    /** Baza.onStart: odlozone okno instalacji + sprzatniecie powiadomienia "gotowe". */
    static void naEkranie(android.app.Activity a) {
        widoczne++;
        Intent p = czekaNaPotwierdzenie;
        czekaNaPotwierdzenie = null;
        try {
            NotificationManager nm = (NotificationManager) a.getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(ID_KONIEC);
        } catch (Throwable ignored) {
        }
        if (p != null) {
            try {
                a.startActivity(p);
            } catch (Throwable e) {
                Ui.komunikat(a, String.valueOf(e));
            }
        }
    }

    // ------------------------------------------------------------------ pomocnicze

    private static void zakoncz(Context c) {
        przerwij = null;
        biezace = null;
        try {
            c.stopService(new Intent(c, UslugaPobierania.class));
        } catch (Throwable ignored) {
        }
        NotificationManager nm = (NotificationManager) c.getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) nm.cancel(ID_POSTEP);
    }

    private static void pokaz(Context c, Notification.Builder nb) {
        if (przerwij == null) return;            // juz po wszystkim - nie wskrzeszaj paska
        Notification n = nb.build();
        biezace = n;
        NotificationManager nm = (NotificationManager) c.getSystemService(NOTIFICATION_SERVICE);
        try {
            if (nm != null) nm.notify(ID_POSTEP, n);
        } catch (Throwable ignored) {
        }
    }

    private static void koniecPowiadomienie(Context c, String tytul, Bitmap duza, String kluczTytulu, String tekst, boolean przycisk) {
        String j = Gra.jezyk;
        String t = Teksty.t(j, kluczTytulu);
        String opis = tekst == null ? "" : tekst.startsWith("n_") ? Teksty.t(j, tekst) : tekst;
        Notification.Builder nb = budowniczy(c, KANAL_KONIEC)
                .setSmallIcon(R.drawable.ic_pobieranie)
                .setContentTitle(t + " · " + tytul)
                .setContentText(opis)
                .setStyle(new Notification.BigTextStyle().bigText(opis))
                .setAutoCancel(true)
                .setColor(Ui.AKCENT)
                .setContentIntent(otworz(c));
        if (duza != null) nb.setLargeIcon(duza);
        //noinspection deprecation
        if (przycisk) nb.addAction(0, Teksty.t(j, "install"), otworz(c));
        if (Build.VERSION.SDK_INT < 26) //noinspection deprecation
            nb.setDefaults(Notification.DEFAULT_ALL).setPriority(Notification.PRIORITY_HIGH);
        NotificationManager nm = (NotificationManager) c.getSystemService(NOTIFICATION_SERVICE);
        try {
            if (nm != null) nm.notify(ID_KONIEC, nb.build());
        } catch (Throwable ignored) {
        }
    }

    /** Stukniecie: Client na wierzch (ten sam stos - z otwartym oknem pobierania), jak ikona na ekranie glownym. */
    private static PendingIntent otworz(Context c) {
        Intent i = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        if (i == null) i = new Intent(c, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        return PendingIntent.getActivity(c, 0, i, niezmienny());
    }

    private static int niezmienny() {
        return PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
    }

    @SuppressWarnings("deprecation")
    private static Notification.Builder budowniczy(Context c, String kanal) {
        if (Build.VERSION.SDK_INT >= 26) return new Notification.Builder(c, kanal);
        Notification.Builder b = new Notification.Builder(c);
        if (KANAL_POSTEP.equals(kanal)) b.setPriority(Notification.PRIORITY_LOW);
        return b;
    }

    private static void kanaly(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(NOTIFICATION_SERVICE);
        if (nm == null) return;
        String j = Gra.jezyk;
        NotificationChannel p = new NotificationChannel(KANAL_POSTEP, Teksty.t(j, "n_ch_dl"), NotificationManager.IMPORTANCE_LOW);
        p.setShowBadge(false);
        nm.createNotificationChannel(p);
        nm.createNotificationChannel(new NotificationChannel(KANAL_KONIEC, Teksty.t(j, "n_ch_done"), NotificationManager.IMPORTANCE_HIGH));
    }

    private static String czas(long s) {
        if (s < 60) return Math.max(1, s) + " s";
        if (s < 3600) return ((s + 30) / 60) + " min";
        return (s / 3600) + " h " + ((s % 3600) / 60) + " min";
    }

    private static Bitmap bitmapa(Drawable d) {
        if (d == null) return null;
        if (d instanceof BitmapDrawable) return ((BitmapDrawable) d).getBitmap();
        try {
            Bitmap b = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
            Canvas cv = new Canvas(b);
            d.setBounds(0, 0, 128, 128);
            d.draw(cv);
            return b;
        } catch (Throwable t) {
            return null;
        }
    }
}
