package com.crystalmc.carsclient;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Kopia "Moich kopii" na pamieci telefonu dla Androida 5-9 (15.12.2026).
 * Tam odinstalowanie Cars Client kasuje jego dane, a system nie ma pola "Zachowaj dane" (to jest od Androida 10 -
 * manifest hasFragileUserData). Dlatego katalog files/kopie jest lustrzany do Documents/Cars Client/kopie
 * (kilobajty). Po ponownej instalacji: pierwsza synchronizacja najpierw dokleja kopie z lustra (bez nadpisywania),
 * dopiero potem lustro idzie za aplikacja (takze usuwanie). Android 10+: nic nie robi.
 */
final class Lustro {
    static final String PRAWO = "android.permission.WRITE_EXTERNAL_STORAGE";
    static final int PROSBA = 77;
    private static final String PREF_GOTOWE = "lustro_gotowe";   // ta instalacja juz przejela kopie z lustra
    private static final String PREF_PYTANO = "lustro_pytano";

    private Lustro() {}

    static boolean dotyczy() {
        return Build.VERSION.SDK_INT < 29;
    }

    static File katalog() {
        return new File(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "Cars Client"), "kopie");
    }

    static boolean mozna(Context c) {
        if (!dotyczy()) return false;
        if (Build.VERSION.SDK_INT >= 23 && c.checkSelfPermission(PRAWO) != PackageManager.PERMISSION_GRANTED) return false;
        return Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
    }

    /** Raz na instalacje: prosba o zapis na pamieci (Android 6-9). Android 5 ma zgode od instalacji. */
    static void popros(Activity a) {
        if (!dotyczy() || Build.VERSION.SDK_INT < 23 || mozna(a)) return;
        if (Gra.ustawieniaAplikacji(a).getBoolean(PREF_PYTANO, false)) return;
        Gra.ustawieniaAplikacji(a).edit().putBoolean(PREF_PYTANO, true).apply();
        try {
            a.requestPermissions(new String[]{PRAWO}, PROSBA);
        } catch (Throwable ignored) {
        }
    }

    /** W tle: (pierwszy raz w tej instalacji) przejmij kopie z lustra, potem lustro = files/kopie. Potem - gotowe w watku UI. */
    static void synchronizuj(final Context c, final File wew, final Runnable przejeto) {
        if (!mozna(c)) return;
        final Context app = c.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean zmiana = false;
                synchronized (Lustro.class) {
                    try {
                        File lu = katalog();
                        if (!Gra.ustawieniaAplikacji(app).getBoolean(PREF_GOTOWE, false)) {
                            if (lu.isDirectory()) zmiana = dolacz(lu, wew);
                            Gra.ustawieniaAplikacji(app).edit().putBoolean(PREF_GOTOWE, true).apply();
                        }
                        odbij(wew, lu);
                    } catch (Throwable ignored) {
                    }
                }
                if (zmiana && przejeto != null) new android.os.Handler(android.os.Looper.getMainLooper()).post(przejeto);
            }
        }).start();
    }

    /** Dokleja brakujace pliki z lustra (nic nie nadpisuje). */
    private static boolean dolacz(File z, File d) throws Exception {
        boolean zm = false;
        File[] w = z.listFiles();
        if (w == null) return false;
        d.mkdirs();
        for (File f : w) {
            File t = new File(d, f.getName());
            if (f.isDirectory()) zm |= dolacz(f, t);
            else if (!t.exists()) {
                kopiuj(f, t);
                zm = true;
            }
        }
        return zm;
    }

    /** Lustro: kopiuje nowe/zmienione, usuwa w lustrze to, czego juz nie ma w aplikacji. */
    private static void odbij(File z, File d) throws Exception {
        d.mkdirs();
        File[] w = z.listFiles();
        java.util.HashSet<String> sa = new java.util.HashSet<>();
        if (w != null) for (File f : w) {
            if (f.getName().endsWith(".tmp")) continue;
            sa.add(f.getName());
            File t = new File(d, f.getName());
            if (f.isDirectory()) odbij(f, t);
            else if (!t.isFile() || t.length() != f.length() || t.lastModified() / 1000 != f.lastModified() / 1000) kopiuj(f, t);
        }
        File[] l = d.listFiles();
        if (l != null) for (File f : l) if (!sa.contains(f.getName())) usun(f);
    }

    private static void kopiuj(File z, File d) throws Exception {
        File tmp = new File(d.getPath() + ".tmp");
        InputStream in = new FileInputStream(z);
        OutputStream o = new FileOutputStream(tmp);
        try {
            byte[] b = new byte[16384];
            int n;
            while ((n = in.read(b)) > 0) o.write(b, 0, n);
        } finally {
            in.close();
            o.close();
        }
        if (d.exists()) //noinspection ResultOfMethodCallIgnored
            d.delete();
        if (!tmp.renameTo(d)) throw new Exception("rename");
        //noinspection ResultOfMethodCallIgnored
        d.setLastModified(z.lastModified());
    }

    private static void usun(File f) {
        File[] w = f.listFiles();
        if (w != null) for (File x : w) usun(x);
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }
}
