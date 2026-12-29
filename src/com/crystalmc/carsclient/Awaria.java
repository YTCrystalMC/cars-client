package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Awarie: Cars Client (wlasny handler -> plik) i gry (od gry przez dostawce "awaria").
 * Przy nastepnym otwarciu: okno "Report a bug / Ignore". Tylko powazne bledy (zamkniecie aplikacji/gry).
 */
public final class Awaria extends Application {
    private static final String PLIK = "awaria_cars_settings.txt";
    private static final long OKNO_MS = 3L * 24 * 3600 * 1000;   // pokazujemy awarie gry z ostatnich 3 dni
    /** Otwarte okno awarii (zeby nie pokazac dwoch naraz); kazda NOWA awaria pokazuje sie od nowa. */
    private static AlertDialog otwarte;
    private static Activity otwarteW;
    private static String ostTekst;
    private static Runnable ostRaport, ostIgnoruj;

    /** Po obrocie ekranu: okno otwarte jeszcze w poziomie zostawalo szersze niz ekran w pionie (przyciski poza ekranem) - otwieramy je od nowa. */
    static void poObrocie(Activity a) {
        if (!widoczne() || otwarteW != a || a.isFinishing()) return;
        AlertDialog stare = otwarte;
        okno(a, ostTekst, ostRaport, ostIgnoruj);
        stare.dismiss();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        final File f = plik(this);
        final Thread.UncaughtExceptionHandler stary = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                try {
                    StringWriter sw = new StringWriter();
                    PrintWriter pw = new PrintWriter(sw);
                    pw.println("time: " + Raport.czas(System.currentTimeMillis()));
                    pw.println("thread: " + t.getName());
                    e.printStackTrace(pw);
                    pw.flush();
                    FileOutputStream o = new FileOutputStream(f);
                    o.write(sw.toString().getBytes("UTF-8"));
                    o.close();
                } catch (Throwable ignored) {
                }
                if (stary != null) stary.uncaughtException(t, e);
            }
        });
    }

    static File plik(Context c) {
        return new File(c.getFilesDir(), PLIK);
    }

    static String czytaj(Context c) {
        try {
            File f = plik(c);
            FileInputStream in = new FileInputStream(f);
            byte[] b = new byte[(int) Math.min(f.length(), 20000)];
            int n = 0, r;
            while (n < b.length && (r = in.read(b, n, b.length - n)) > 0) n += r;
            in.close();
            return new String(b, 0, n, "UTF-8");
        } catch (Throwable t) {
            return "";
        }
    }

    /** Wolane w MainActivity.onResume (po synchronizacji z gra). */
    static void sprawdz(final Activity a) {
        if (widoczne()) return;
        final String j = Gra.jezyk;
        if (plik(a).exists()) {
            okno(a, Teksty.t(j, "crash_cs"), new Runnable() {
                @Override
                public void run() {
                    Raport.wyslij(a, "Cars Client crash", null);
                    usunPozniej(a);
                }
            }, new Runnable() {
                @Override
                public void run() {
                    plik(a).delete();
                }
            });
            return;
        }
        if (Gra.stan(a) != Gra.OK) return;
        Gra.wywolajAsync(a, "awaria", null, new Gra.Wynik() {
            @Override
            public void gotowe(Bundle b) {
                if (b == null || !b.getBoolean("ok") || widoczne() || a.isDestroyed()) return;
                final long czas = b.getLong("czas", 0);
                final SharedPreferences p = Gra.ustawieniaAplikacji(a);
                long widziana = p.getLong(Gra.klucz("awaria_gry_widziana"), 0);
                if (czas <= 0 || czas <= widziana || czas < System.currentTimeMillis() - OKNO_MS) return;
                final String opis = b.getString("opis", "");
                okno(a, String.format(Teksty.t(j, "crash_game"), Raport.czas(czas)), new Runnable() {
                    @Override
                    public void run() {
                        p.edit().putLong(Gra.klucz("awaria_gry_widziana"), czas).apply();
                        Raport.wyslij(a, "game crash " + Raport.czas(czas), opis);
                    }
                }, new Runnable() {
                    @Override
                    public void run() {
                        p.edit().putLong(Gra.klucz("awaria_gry_widziana"), czas).apply();
                    }
                });
            }
        });
    }

    /** Raport z plikiem awarii jest budowany w tle - plik usuwamy dopiero po chwili. */
    private static void usunPozniej(final Context c) {
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                plik(c).delete();
            }
        }, 20000);
    }

    private static boolean widoczne() {
        return otwarte != null && otwarte.isShowing() && otwarteW != null && !otwarteW.isDestroyed();
    }

    private static void okno(Activity a, String tekst, final Runnable raport, final Runnable ignoruj) {
        String j = Gra.jezyk;
        otwarteW = a;
        ostTekst = tekst;
        ostRaport = raport;
        ostIgnoruj = ignoruj;
        otwarte = new AlertDialog.Builder(a, Ui.dialog())
                .setTitle("⚠  " + Teksty.t(j, "report"))
                .setMessage(tekst)
                .setCancelable(false)
                .setPositiveButton(Teksty.t(j, "report"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        raport.run();
                    }
                })
                .setNegativeButton(Teksty.t(j, "ignore"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        if (ignoruj != null) ignoruj.run();
                    }
                })
                .show();
    }

    static String urzadzenie() {
        return Build.MANUFACTURER + " " + Build.MODEL;
    }
}
