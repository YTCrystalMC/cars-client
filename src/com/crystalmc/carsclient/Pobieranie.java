package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.CheckBox;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;

/**
 * Pobieranie i instalacja APK (14.12.2026):
 * - gry: pliki na Cloudflare R2, lista w R2 + "/wersje.json";
 * - Cars Client: GitHub Releases repozytorium cars-client (Aktualizacje).
 * Pobieranie ze wznawianiem (Range), kontrola SHA256, instalacja: systemowy instalator (PackageInstaller),
 * Shizuku albo root ("pm install -S", plik przez stdin) - ustawienie "instalacja" (Ustawienia -> Aktualizacje).
 *
 * wersje.json: {"gry":[{"wersja":"1.3.4d","bity":32,"plik":"1.3.4d/32-bit/Cars_1.3.4d_32bit.apk","rozmiar":377212416,
 *   "sha256":"...","pakiet":"com.gameloft.android.ANMP.GloftCAHM","latka":12,"data":"2026-12-14",
 *   "zmiany":{"pl":["..."],"en":["..."]}}]}      (zmiany moga tez byc zwykla lista)
 */
final class Pobieranie {
    /** Adres plikow gier na Cloudflare R2 (Worker albo wlasna domena), bez "/" na koncu. Pusty = jeszcze nieustawiony. */
    static final String R2 = "";     // game file server address - set in the official build
    private static final String AKCJA = "com.crystalmc.carsclient.INSTALACJA";
    private static final String UA = "CarsClient/1.0 (Android)";

    static final int SYSTEM = 0, ROOT = 1, SHIZUKU = 2, Z_OPCJAMI = 3;
    static final String[] NAZWY_METOD = {"inst_system", "inst_root", "inst_shizuku", "inst_options"};

    /** Ostatnio wczytana lista gier z R2 (null = jeszcze nie / brak). */
    static volatile JSONObject lista;

    private Pobieranie() {}

    static boolean grySaUstawione() {
        return R2.length() > 0;
    }

    static int metoda(Context c) {
        return Gra.ustawieniaAplikacji(c).getInt("instalacja", SYSTEM);
    }

    static void ustawMetode(Context c, int m) {
        Gra.ustawieniaAplikacji(c).edit().putInt("instalacja", m).apply();
    }

    // ------------------------------------------------------------ zadanie / postep

    /** Co pobrac i zainstalowac. */
    static final class Zadanie {
        String adres, nazwa, sha256 = "", pakiet = "";
        long rozmiar;
        int latka;                        // numer latki z wersje.json - zapamietywany po udanej instalacji
        String opis;                      // "Cars 1.3.4d · 64-bit" - tytul powiadomienia
        boolean gra;                      // gra z R2 (pobieranie w tle z powiadomieniem); Client - tylko w oknie
        int metoda = SYSTEM;
        boolean starsza, uprawnienia;     // pm install -d / -g (tylko root i Shizuku)
    }

    /** Postep dla okna (wywolania zawsze w watku UI). */
    interface Postep {
        int POBIERANIE = 0, SPRAWDZANIE = 1, INSTALOWANIE = 2, POTWIERDZ = 3;

        void etap(int etap);

        /** p = 0..1 albo -1 (nieokreslony); zrobione/calosc w bajtach. */
        void pasek(float p, long zrobione, long calosc);

        /** ok = zainstalowano; blad = tekst albo null; anulowano = uzytkownik przerwal (wtedy bez komunikatu). */
        void koniec(boolean ok, String blad, boolean anulowano);
    }

    // ------------------------------------------------------------ siec

    /** Pobiera tekst (JSON) z adresu - wywolywac poza watkiem UI. null = 404. */
    static String tekst(String adres) throws Exception {
        HttpURLConnection p = polacz(adres, 0);
        try {
            int kod = p.getResponseCode();
            if (kod == 404) return null;
            if (kod / 100 != 2) throw new Exception("HTTP " + kod);
            InputStream in = p.getInputStream();
            java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
            in.close();
            return b.toString("UTF-8");
        } finally {
            p.disconnect();
        }
    }

    /** Polaczenie z certyfikatami dla starych Androidow (Certyfikaty) i recznymi przekierowaniami (GitHub -> serwer plikow). */
    private static HttpURLConnection polacz(String adres, long od) throws Exception {
        URL u = new URL(adres);
        for (int i = 0; ; i++) {
            HttpURLConnection p = (HttpURLConnection) u.openConnection();
            if (p instanceof javax.net.ssl.HttpsURLConnection)
                ((javax.net.ssl.HttpsURLConnection) p).setSSLSocketFactory(Certyfikaty.fabryka());
            p.setConnectTimeout(15000);
            p.setReadTimeout(30000);
            p.setInstanceFollowRedirects(false);
            p.setRequestProperty("User-Agent", UA);
            if (od > 0) p.setRequestProperty("Range", "bytes=" + od + "-");
            int kod = p.getResponseCode();
            String dalej = p.getHeaderField("Location");
            if (kod / 100 != 3 || kod == 304 || dalej == null) return p;
            p.disconnect();
            if (i >= 5) throw new Exception("HTTP " + kod + " (too many redirects)");
            u = new URL(u, dalej);
            if (!"https".equals(u.getProtocol())) throw new Exception("HTTP " + kod + " -> " + u.getProtocol());
        }
    }

    /** Wczytuje liste gier z R2 w tle; gotowe() w watku UI (takze przy bledzie - wtedy lista bez zmian). */
    static void wczytajListe(final Runnable gotowe) {
        if (!grySaUstawione()) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String s = tekst(R2 + "/wersje.json");
                    if (s != null) lista = new JSONObject(s);
                    bladListy = null;
                } catch (Throwable e) {
                    bladListy = String.valueOf(e.getMessage());     // np. brak internetu
                }
                if (gotowe != null) new Handler(Looper.getMainLooper()).post(gotowe);
            }
        }).start();
    }

    /** Blad ostatniego wczytania listy (null = wczytana); WersjeActivity pokazuje go zamiast "linki wkrotce". */
    static volatile String bladListy;

    /** Wpis z listy dla wersji i bitow (albo null). */
    static JSONObject wpis(String wersja, int bity) {
        JSONObject l = lista;
        if (l == null) return null;
        JSONArray g = l.optJSONArray("gry");
        for (int i = 0; g != null && i < g.length(); i++) {
            JSONObject o = g.optJSONObject(i);
            if (o != null && wersja.equals(o.optString("wersja")) && o.optInt("bity") == bity) return o;
        }
        return null;
    }

    static Zadanie zadanie(JSONObject w) {
        Zadanie z = new Zadanie();
        z.nazwa = w.optString("plik");
        z.adres = R2 + "/" + Uri.encode(z.nazwa, "/");
        z.rozmiar = w.optLong("rozmiar");
        z.sha256 = w.optString("sha256");
        z.pakiet = w.optString("pakiet");
        z.latka = w.optInt("latka");
        z.opis = "Cars " + w.optString("wersja") + (w.optInt("bity") > 0 ? " · " + w.optInt("bity") + "-bit" : "");
        z.gra = true;
        return z;
    }

    /** Lista zmian z wpisu: {"pl":[..],"en":[..]} albo [..]. */
    static String[] zmiany(JSONObject w) {
        JSONArray a = w.optJSONArray("zmiany");
        if (a == null) {
            JSONObject o = w.optJSONObject("zmiany");
            if (o != null) {
                a = o.optJSONArray(Gra.jezyk);
                if (a == null) a = o.optJSONArray("en");
            }
        }
        if (a == null) return new String[0];
        String[] s = new String[a.length()];
        for (int i = 0; i < s.length; i++) s[i] = a.optString(i);
        return s;
    }

    // ------------------------------------------------------------ przed pobraniem (watek UI)

    /**
     * Sprawdza, czy mozna instalowac wybrana metoda (konflikt podpisu, zgoda na nieznane zrodla, Shizuku, miejsce);
     * przy "Instaluj z opcjami" najpierw pyta o sposob i opcje. Gdy wszystko gra - dalej.run() z ustawionym z.metoda.
     */
    static void przygotuj(final Activity a, final Zadanie z, final Runnable dalej) {
        final String j = Gra.jezyk;
        final PackageManager pm = a.getPackageManager();
        if (z.pakiet.length() > 0 && !z.pakiet.equals(a.getPackageName()) && Gra.jest(a, z.pakiet)) {
            try {
                if (pm.checkSignatures(a.getPackageName(), z.pakiet) != PackageManager.SIGNATURE_MATCH) {
                    if (Gra.P134.equals(z.pakiet) && Gra.stan(a, z.pakiet) == Gra.OFICJALNA) {
                        // od razu droga dalej: kopia zapisu, a po niej usuniecie oryginalnej gry
                        new android.app.AlertDialog.Builder(a, Ui.dialog())
                                .setMessage(Teksty.t(j, "dl_official"))
                                .setPositiveButton(Teksty.t(j, "backup_first"), new android.content.DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(android.content.DialogInterface d, int i) {
                                        Gra.wybrana = String.valueOf(Gra.wersja(a, z.pakiet));
                                        Gra.wczytaj(a);
                                        ZapisyActivity.odRazuOficjalna = true;
                                        Baza.idz(a, Baza.ZAPISY);
                                    }
                                })
                                .setNegativeButton(Teksty.t(j, "cancel"), null)
                                .show();
                        return;
                    }
                    Ui.info(a, Teksty.t(j, "dl_official"));
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        File kat = katalog(a);
        long juz = new File(kat, bezpieczna(z.nazwa) + ".part").length();
        if (z.rozmiar > 0 && kat.getUsableSpace() < (z.rozmiar - juz) + z.rozmiar + 50L * 1024 * 1024) {
            Ui.info(a, String.format(Teksty.t(j, "dl_space"), String.valueOf((2 * z.rozmiar) / (1024 * 1024) + 50)));
            return;
        }
        int m = metoda(a);
        if (m == Z_OPCJAMI) {
            opcje(a, z, dalej);
            return;
        }
        z.metoda = m;
        sprawdzMetode(a, z, dalej);
    }

    /** Po wybraniu Root/Shizuku w Ustawieniach: od razu prosi o zgode (zeby nie pytac dopiero przy instalacji). */
    static void zgodaZGory(final Activity a, int metoda) {
        final String j = Gra.jezyk;
        if (metoda == SHIZUKU) {
            if (Build.VERSION.SDK_INT < 24 || !ShizukuPomoc.dziala()) {
                Ui.info(a, Teksty.t(j, "shizuku_off"));
                return;
            }
            ShizukuPomoc.popros(new ShizukuPomoc.Zgoda() {
                @Override
                public void wynik(boolean ok) {
                    if (a.isFinishing()) return;
                    if (ok) {
                        dajSobiePowiadomienia(a, SHIZUKU);
                        Ui.komunikat(a, Teksty.t(Gra.jezyk, "shizuku_ok"));
                    } else Ui.info(a, Teksty.t(Gra.jezyk, "shizuku_off"));
                }
            });
        } else if (metoda == ROOT) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    boolean ok = false;
                    try {
                        Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "id"});   // Magisk/KernelSU pokaze okno zgody
                        java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()));
                        String w = r.readLine();
                        p.waitFor();
                        ok = w != null && w.contains("uid=0");
                    } catch (Throwable ignored) {
                    }
                    final boolean wynik = ok;
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            if (a.isFinishing()) return;
                            if (wynik) {
                                dajSobiePowiadomienia(a, ROOT);
                                Ui.komunikat(a, Teksty.t(Gra.jezyk, "root_ok"));
                            }
                            else Ui.info(a, Teksty.t(Gra.jezyk, "root_none"));
                        }
                    });
                }
            }).start();
        }
    }

    static final String POWIADOMIENIA = "android.permission.POST_NOTIFICATIONS";

    static boolean mamPowiadomienia(Context c) {
        return Build.VERSION.SDK_INT < 33 || c.checkSelfPermission(POWIADOMIENIA) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Root / Shizuku: Client sam nadaje sobie zgode na powiadomienia ("pm grant"), bez systemowego pytania.
     * W tle; gdy sie nie uda - nic (zostaje zwykla prosba przy pobieraniu).
     */
    static void dajSobiePowiadomienia(Context ctx, final int metoda) {
        if (mamPowiadomienia(ctx) || (metoda != ROOT && metoda != SHIZUKU)) return;
        final String pol = "pm grant " + ctx.getPackageName() + " " + POWIADOMIENIA;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Process p;
                    if (metoda == SHIZUKU) {
                        Method m = Class.forName("rikka.shizuku.Shizuku").getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
                        m.setAccessible(true);
                        p = (Process) m.invoke(null, new String[]{"sh", "-c", pol}, null, null);
                    } else {
                        p = Runtime.getRuntime().exec(new String[]{"su", "-c", pol});
                    }
                    p.waitFor();
                    p.destroy();
                } catch (Throwable ignored) {
                }
            }
        }).start();
    }

    private static void sprawdzMetode(final Activity a, final Zadanie z, final Runnable dalej) {
        final String j = Gra.jezyk;
        if (z.metoda == SHIZUKU) {
            if (Build.VERSION.SDK_INT < 24 || !ShizukuPomoc.dziala()) {
                Ui.info(a, Teksty.t(j, "shizuku_off"));
                return;
            }
            ShizukuPomoc.popros(new ShizukuPomoc.Zgoda() {
                @Override
                public void wynik(boolean ok) {
                    if (ok) dalej.run();
                    else Ui.info(a, Teksty.t(Gra.jezyk, "shizuku_off"));
                }
            });
            return;
        }
        if (z.metoda == SYSTEM && Build.VERSION.SDK_INT >= 26 && !a.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(a, Ui.dialog()).setTitle("Cars Client").setMessage(Teksty.t(j, "dl_allow"))
                    .setPositiveButton(Teksty.t(j, "dl_settings"), new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface d, int i) {
                            try {
                                a.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                        Uri.parse("package:" + a.getPackageName())));
                            } catch (Throwable e) {
                                Ui.komunikat(a, String.valueOf(e));
                            }
                        }
                    })
                    .setNegativeButton(Teksty.t(j, "cancel"), null).show();
            return;
        }
        dalej.run();
    }

    /** "Instaluj z opcjami": sposob + pm install -d / -g. */
    private static void opcje(final Activity a, final Zadanie z, final Runnable dalej) {
        final String j = Gra.jezyk;
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(a, 20), Ui.dp(a, 8), Ui.dp(a, 20), 0);
        final int[] wyb = {SYSTEM};
        final android.widget.RadioGroup rg = new android.widget.RadioGroup(a);
        for (int i = 0; i < 3; i++) {
            android.widget.RadioButton rb = new android.widget.RadioButton(a);
            rb.setId(100 + i);
            rb.setText(Teksty.t(j, NAZWY_METOD[i]));
            rb.setTextColor(Ui.BIALY);
            rg.addView(rb);
        }
        rg.check(100);
        l.addView(rg);
        final CheckBox cd = new CheckBox(a), cg = new CheckBox(a);
        cd.setText(Teksty.t(j, "opt_downgrade"));
        cg.setText(Teksty.t(j, "opt_grant"));
        cd.setTextColor(Ui.BIALY);
        cg.setTextColor(Ui.BIALY);
        l.addView(cd);
        l.addView(cg);
        l.addView(Ui.tekst(a, Teksty.t(j, "opt_note"), 12, Ui.SZARY, false));
        new AlertDialog.Builder(a, Ui.dialog()).setTitle(Teksty.t(j, "opt_title")).setView(l)
                .setPositiveButton(Teksty.t(j, "install"), new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int i) {
                        wyb[0] = rg.getCheckedRadioButtonId() - 100;
                        z.metoda = wyb[0];
                        z.starsza = cd.isChecked();
                        z.uprawnienia = cg.isChecked();
                        sprawdzMetode(a, z, dalej);
                    }
                })
                .setNegativeButton(Teksty.t(j, "cancel"), null).show();
    }

    // ------------------------------------------------------------ pobieranie + instalacja (watek w tle)

    static File katalog(Context c) {
        File kat = c.getExternalFilesDir("pobrane");
        if (kat == null) kat = new File(c.getFilesDir(), "pobrane");
        //noinspection ResultOfMethodCallIgnored
        kat.mkdirs();
        return kat;
    }

    private static String bezpieczna(String n) {
        String s = n == null ? "" : n.replaceAll("[^A-Za-z0-9_.\\-]", "_");
        return s.length() == 0 ? "pobrany.apk" : s;
    }

    /** Uruchamia pobieranie i instalacje; przerwij[0] = true anuluje (pobrana czesc zostaje do wznowienia). */
    static void start(final Activity a, final Zadanie z, final Postep p, final boolean[] przerwij) {
        final Handler ui = new Handler(Looper.getMainLooper());
        final File kat = katalog(a);
        final File gotowy = new File(kat, bezpieczna(z.nazwa));
        final File czesc = new File(kat, bezpieczna(z.nazwa) + ".part");
        new Thread(new Runnable() {
            long ostatnio = 0;

            void etap(final int e) {
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        p.etap(e);
                    }
                });
            }

            void pasek(final float f, final long zr, final long cal, boolean zawsze) {
                long teraz = System.currentTimeMillis();
                if (!zawsze && teraz - ostatnio < 150) return;
                ostatnio = teraz;
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        p.pasek(f, zr, cal);
                    }
                });
            }

            void koniec(final boolean ok, final String blad, final boolean anul) {
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        p.koniec(ok, blad, anul);
                    }
                });
            }

            @Override
            public void run() {
                try {
                    etap(Postep.POBIERANIE);
                    if (!(gotowy.isFile() && (z.rozmiar <= 0 || gotowy.length() == z.rozmiar) && shaZgodne(gotowy, z.sha256))) {
                        //noinspection ResultOfMethodCallIgnored
                        gotowy.delete();
                        sciagnij();
                        if (przerwij[0]) {
                            koniec(false, null, true);
                            return;
                        }
                        etap(Postep.SPRAWDZANIE);
                        pasek(-1, 0, 0, true);
                        if (!shaZgodne(czesc, z.sha256)) {
                            //noinspection ResultOfMethodCallIgnored
                            czesc.delete();
                            throw new Exception(Teksty.t(Gra.jezyk, "dl_bad"));
                        }
                        if (!czesc.renameTo(gotowy)) throw new Exception("rename");
                    }
                    if (przerwij[0]) {
                        koniec(false, null, true);
                        return;
                    }
                    etap(Postep.INSTALOWANIE);
                    pasek(-1, 0, 0, true);
                    if (z.metoda == SYSTEM) {
                        instalujSystemowo(a, gotowy, z.pakiet, p, ui);       // wynik przyjdzie przez odbiornik
                    } else {
                        String wynik = instalujPm(gotowy, z);
                        if (wynik != null) throw new Exception(wynik);
                        //noinspection ResultOfMethodCallIgnored
                        gotowy.delete();
                        koniec(true, null, false);
                    }
                } catch (Throwable e) {
                    android.util.Log.w("CarsClient", "pobieranie/instalacja", e);
                    koniec(false, e.getMessage() == null ? e.toString() : e.getMessage(), przerwij[0]);
                }
            }

            void sciagnij() throws Exception {
                long od = czesc.isFile() ? czesc.length() : 0;
                if (z.rozmiar > 0 && od >= z.rozmiar) od = 0;
                for (int proba = 0; ; proba++) {
                    HttpURLConnection pol = polacz(z.adres, od);
                    try {
                        int kod = pol.getResponseCode();
                        if (kod / 100 != 2) throw new Exception("HTTP " + kod);
                        boolean dopisz = od > 0 && kod == 206;
                        if (!dopisz) od = 0;
                        long calosc = z.rozmiar > 0 ? z.rozmiar : (pol.getContentLength() > 0 ? od + pol.getContentLength() : 0);
                        InputStream in = pol.getInputStream();
                        OutputStream out = new FileOutputStream(czesc, dopisz);
                        byte[] buf = new byte[65536];
                        long zr = od;
                        int n;
                        try {
                            while ((n = in.read(buf)) > 0) {
                                if (przerwij[0]) return;
                                out.write(buf, 0, n);
                                zr += n;
                                pasek(calosc > 0 ? (float) zr / calosc : -1, zr, calosc, false);
                            }
                        } finally {
                            out.close();
                            in.close();
                        }
                        pasek(1f, zr, calosc, true);
                        if (z.rozmiar > 0 && czesc.length() < z.rozmiar) throw new java.io.IOException("incomplete");
                        return;
                    } catch (java.io.IOException e) {
                        if (przerwij[0] || proba >= 3) throw e;     // zerwane polaczenie: do 3 wznowien
                        od = czesc.isFile() ? czesc.length() : 0;
                        Thread.sleep(2000);
                    } finally {
                        pol.disconnect();
                    }
                }
            }
        }).start();
    }

    static boolean shaZgodne(File f, String sha256) throws Exception {
        if (sha256 == null || sha256.length() == 0) return true;
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        InputStream in = new FileInputStream(f);
        try {
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        } finally {
            in.close();
        }
        StringBuilder s = new StringBuilder();
        for (byte b : md.digest()) s.append(String.format("%02x", b));
        return s.toString().equalsIgnoreCase(sha256.trim());
    }

    /** Root / Shizuku: "pm install -r -S rozmiar" z plikiem na stdin. null = sukces, inaczej tekst bledu. */
    private static String instalujPm(File apk, Zadanie z) throws Exception {
        // Android < 7: pm nie zna "-S" (instalacja ze strumienia) - "Unknown option", pm konczy, zapis -> EPIPE.
        // Wtedy pm dostaje sciezke pliku (root i shell czytaja Android/data na pamieci zewnetrznej).
        boolean strumien = Build.VERSION.SDK_INT >= 24;
        String pol = "pm install -r" + (z.starsza ? " -d" : "") + (z.uprawnienia && Build.VERSION.SDK_INT >= 23 ? " -g" : "")
                + (strumien ? " -S " + apk.length() : " '" + apk.getAbsolutePath() + "'");
        Process p;
        if (z.metoda == SHIZUKU) {
            Method m = Class.forName("rikka.shizuku.Shizuku").getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
            m.setAccessible(true);
            p = (Process) m.invoke(null, new String[]{"sh", "-c", pol}, null, null);
        } else {
            try {
                p = Runtime.getRuntime().exec(new String[]{"su", "-c", pol});
            } catch (Throwable t) {
                return Teksty.t(Gra.jezyk, "root_none");
            }
        }
        try {
            OutputStream out = p.getOutputStream();
            if (strumien) {
                InputStream in = new FileInputStream(apk);
                byte[] buf = new byte[65536];
                int n;
                try {
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                } finally {
                    in.close();
                    out.close();
                }
            } else {
                out.close();
            }
            String wyj = czytaj(p.getInputStream()) + czytaj(p.getErrorStream());
            int kod = p.waitFor();
            if (wyj.contains("Success")) return null;
            if (z.metoda == ROOT && kod != 0 && wyj.trim().length() == 0) return Teksty.t(Gra.jezyk, "root_none");
            if (wyj.contains("INSTALL_FAILED_")) return powod(wyj.trim(), false);
            return wyj.trim().length() > 0 ? wyj.trim() : "exit " + kod;
        } finally {
            p.destroy();
        }
    }

    /**
     * Tekst bledu instalacji. "Konflikt" to nie tylko inny podpis tej samej gry: takze uprawnienie albo dostawca zajety
     * przez inna aplikacje (np. inna gre Gameloftu) - wtedy podajemy jej nazwe. Dokladny kod Androida zawsze na koncu.
     */
    static String powod(String kod, boolean konflikt) {
        if (kod == null) return konflikt ? Teksty.t(Gra.jezyk, "dl_official") : null;
        String krotki = kod.length() > 260 ? kod.substring(0, 260) + "…" : kod;
        if (kod.contains("DUPLICATE_PERMISSION") || kod.contains("CONFLICTING_PROVIDER")) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?:owned|used) by ([A-Za-z0-9_.]+)").matcher(kod);
            return String.format(Teksty.t(Gra.jezyk, "block_app"), m.find() ? m.group(1) : "?") + "\n\n" + krotki;
        }
        if (konflikt || kod.contains("UPDATE_INCOMPATIBLE") || kod.contains("DELETE_KEEP_DATA"))   // DELETE_KEEP_DATA = ukryta resztka po odinstalowaniu
            return Teksty.t(Gra.jezyk, "dl_official") + "\n\n" + krotki;
        return krotki;
    }

    private static String czytaj(InputStream in) {
        try {
            java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0 && b.size() < 8192) b.write(buf, 0, n);
            return b.toString("UTF-8");
        } catch (Throwable t) {
            return "";
        }
    }

    /** Sesja PackageInstaller; wynik (w tym systemowe okno "Zainstalowac?") przez odbiornik AKCJA. */
    private static void instalujSystemowo(final Activity a, final File apk, String pakiet, final Postep p, final Handler ui) throws Exception {
        final Context app = a.getApplicationContext();
        PackageInstaller pi = app.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams sp = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        if (pakiet.length() > 0) sp.setAppPackageName(pakiet);
        sp.setSize(apk.length());
        int id = pi.createSession(sp);
        PackageInstaller.Session s = pi.openSession(id);
        try {
            OutputStream out = s.openWrite("base.apk", 0, apk.length());
            InputStream in = new FileInputStream(apk);
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            s.fsync(out);
            out.close();
            BroadcastReceiver odb = new BroadcastReceiver() {
                @Override
                public void onReceive(Context c, Intent i) {
                    int st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
                    if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                        p.etap(Postep.POTWIERDZ);
                        Intent potw = i.getParcelableExtra(Intent.EXTRA_INTENT);
                        if (potw != null && UslugaPobierania.widoczne == 0) {
                            potw.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            UslugaPobierania.odloz(potw);    // Client w tle: okno pokaze sie po powrocie (powiadomienie "Gotowe do instalacji")
                        } else if (potw != null) {
                            potw.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            try {
                                c.startActivity(potw);
                            } catch (Throwable e) {
                                Ui.komunikat(c, String.valueOf(e));
                            }
                        }
                        return;
                    }
                    try {
                        c.unregisterReceiver(this);
                    } catch (Throwable ignored) {
                    }
                    if (st == PackageInstaller.STATUS_SUCCESS) {
                        //noinspection ResultOfMethodCallIgnored
                        apk.delete();      // ok. 400 MB mniej - plik niepotrzebny po instalacji
                        p.koniec(true, null, false);
                    } else if (st == PackageInstaller.STATUS_FAILURE_ABORTED) {
                        p.koniec(false, null, true);
                    } else {
                        String m = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
                        m = powod(m, st == PackageInstaller.STATUS_FAILURE_CONFLICT);
                        p.koniec(false, m == null ? "status " + st : m, false);
                    }
                }
            };
            IntentFilter f = new IntentFilter(AKCJA);
            if (Build.VERSION.SDK_INT >= 33) app.registerReceiver(odb, f, Context.RECEIVER_NOT_EXPORTED);
            else app.registerReceiver(odb, f);
            int flagi = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? 0x02000000 /* FLAG_MUTABLE */ : 0);
            PendingIntent wynik = PendingIntent.getBroadcast(app, id, new Intent(AKCJA).setPackage(app.getPackageName()), flagi);
            s.commit(wynik.getIntentSender());
        } catch (Throwable e) {
            s.abandon();
            throw e instanceof Exception ? (Exception) e : new Exception(e);
        } finally {
            s.close();
        }
    }

    // ------------------------------------------------------------ aktualizacje gier

    /** Menu debug: udawana nowsza latka (wpis "test": true - okno tylko animuje, nic nie pobiera). */
    static JSONObject testGry(int mam) {
        try {
            JSONObject o = new JSONObject();
            o.put("latka", mam + 1).put("rozmiar", 377212416L).put("data", "2026-12-14").put("test", true);
            JSONObject z = new JSONObject();
            z.put("pl", new JSONArray().put("Test: pełny ekran także w sklepie i garażu").put("Test: poprawione przyciski na ekranie VS")
                    .put("Test: szybsze wczytywanie"));
            z.put("en", new JSONArray().put("Test: full screen also in the shop and garage").put("Test: fixed buttons on the VS screen")
                    .put("Test: faster loading"));
            o.put("zmiany", z);
            return o;
        } catch (Throwable e) {
            return new JSONObject();
        }
    }

    /** Nowsza latka zainstalowanej gry (biezacy pakiet) albo null. Pomija wersje oznaczona "Ignoruj". */
    static JSONObject aktualizacjaGry(Context c) {
        if (Gra.stan(c) != Gra.OK) return null;
        String w = Gra.wersjaGry(c);
        int b = Gra.bity(c);
        if (w == null || b <= 0) return null;
        if (Gra.ustawieniaAplikacji(c).getBoolean("test_akt_gry", false))
            return testGry(Gra.ustawieniaAplikacji(c).getInt(Gra.klucz("latka"), 0));
        JSONObject o = wpis(w, b);
        if (o == null) return null;
        SharedPreferences p = Gra.ustawieniaAplikacji(c);
        int mam = p.getInt(Gra.klucz("latka"), 0);
        int nowa = o.optInt("latka");
        if (mam <= 0) return null;        // gra jeszcze nie zglosila latki (np. tuz po instalacji) - nie zgadujemy
        if (nowa <= mam || p.getInt("ignoruj_" + w + "_" + b, 0) >= nowa) return null;
        return o;
    }

    /** Po udanej instalacji: zapisz latke zainstalowanej gry (gra zglasza ja dopiero po chwili - bez tego Start pokazywal
     *  "Aktualizuj" z Ver. 0/12 -> 12). */
    static void zapamietajLatke(Context c, Zadanie z) {
        if (z == null || z.latka <= 0 || z.pakiet.length() == 0) return;
        String k = Gra.klucz("latka", z.pakiet);
        Gra.ustawieniaAplikacji(c).edit().putInt(k, z.latka).apply();
    }

    static void ignorujGre(Context c, JSONObject o) {
        Gra.ustawieniaAplikacji(c).edit().putInt("ignoruj_" + o.optString("wersja") + "_" + o.optInt("bity"), o.optInt("latka")).apply();
    }

    /** Zwolnienie miejsca: kasuje pobrane pliki. */
    static long wyczysc(Context c) {
        long ile = 0;
        File[] pl = katalog(c).listFiles();
        if (pl != null) for (File f : pl) {
            ile += f.length();
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
        return ile;
    }
}
