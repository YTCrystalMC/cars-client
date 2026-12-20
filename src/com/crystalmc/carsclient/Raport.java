package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * "Report a bug": zbiera informacje o telefonie, Cars Client i grze do pliku .txt
 * i otwiera aplikacje poczty z adresem twórcy, tematem i zalacznikiem.
 */
final class Raport {
    static final String EMAIL = "crystalmc.app@gmail.com";
    static final String TEMAT = "Bug report from Cars Client";

    private Raport() {}

    /** powod: np. "user", "Cars Client crash", "game crash"; dodatek: dodatkowy tekst (slad awarii). */
    static void wyslij(final Activity a, final String powod, final String dodatek) {
        final android.app.AlertDialog czekaj = Ui.czekaj(a, null);
        final Context c = a.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                File plik = null;
                // plik ma byc ZAWSZE: gdy pelny raport sie nie uda - skrocony z opisem bledu
                String tekst;
                try {
                    tekst = zbuduj(c, powod, dodatek);
                } catch (Throwable e) {
                    tekst = "==== Cars Client – short report ====\ncreated: " + czas(System.currentTimeMillis()) + "\nreason: " + powod
                            + "\nversion: " + wersjaCs(c) + "\ndevice: " + Build.MANUFACTURER + " " + Build.MODEL + ", Android " + Build.VERSION.RELEASE
                            + "\nreport error: " + android.util.Log.getStackTraceString(e) + "\n\n" + (dodatek == null ? "" : dodatek) + "\n";
                }
                try {
                    plik = zapisz(c, tekst);
                } catch (Throwable ignored) {
                }
                final File f = plik;
                final boolean kopia = f != null && doPobranych(c, f);
                final String skrot = skrot(powod, dodatek, f == null);
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        if (a.isFinishing() || a.isDestroyed()) return;
                        if (kopia) android.widget.Toast.makeText(c, "📄 Download/" + f.getName(), android.widget.Toast.LENGTH_LONG).show();
                        otworzPoczte(a, f, skrot);
                    }
                });
            }
        }, "raport").start();
    }

    static File zapisz(Context c, String tekst) throws Exception {
        File k = PlikiDostawca.katalog(c);
        k.mkdirs();
        // poprzednie zgloszenia moga jeszcze czekac w poczcie - zostaje 5 najnowszych
        File[] stare = k.listFiles();
        if (stare != null && stare.length > 4) {
            Arrays.sort(stare);   // nazwa = data
            for (int i = 0; i < stare.length - 4; i++) stare[i].delete();
        }
        String nazwa = "CarsClient_report_" + new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(new Date()) + ".txt";
        File f = new File(k, nazwa);
        FileOutputStream o = new FileOutputStream(f);
        o.write(tekst.getBytes("UTF-8"));
        o.close();
        return f;
    }

    /** Kopia zgloszenia w folderze Pobrane (Android 10+, bez uprawnien) - na wypadek, gdyby poczta zgubila zalacznik. */
    @android.annotation.TargetApi(29)
    private static boolean doPobranych(Context c, File f) {
        if (Build.VERSION.SDK_INT < 29) return false;
        Uri u = null;
        try {
            android.content.ContentValues v = new android.content.ContentValues();
            v.put("_display_name", f.getName());
            v.put("mime_type", "text/plain");
            u = c.getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            java.io.OutputStream o = c.getContentResolver().openOutputStream(u);
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            byte[] b = new byte[16384];
            int n;
            while ((n = in.read(b)) > 0) o.write(b, 0, n);
            in.close();
            o.close();
            return true;
        } catch (Throwable t) {
            try {
                if (u != null) c.getContentResolver().delete(u, null, null);
            } catch (Throwable ignored) {
            }
            return false;
        }
    }

    /** Krotki opis awarii do tresci wiadomosci - dotrze nawet bez zalacznika. */
    private static String skrot(String powod, String dodatek, boolean bezPliku) {
        if (dodatek == null || dodatek.length() == 0) return bezPliku ? "\n\n[no report file]" : "";
        int max = bezPliku ? 6000 : 700;
        return "\n\n[" + powod + "]\n" + (dodatek.length() > max ? dodatek.substring(0, max) + "…" : dodatek);
    }

    static void otworzPoczte(Activity a, File f, String skrot) {
        String j = Gra.jezyk;
        String tresc = Teksty.t(j, "report_body") + "\n\n— " + Build.MANUFACTURER + " " + Build.MODEL + ", Android "
                + Build.VERSION.RELEASE + ", Cars Client " + wersjaCs(a) + skrot;
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_EMAIL, new String[]{EMAIL});
        i.putExtra(Intent.EXTRA_SUBJECT, TEMAT);
        i.putExtra(Intent.EXTRA_TEXT, tresc);
        if (f != null) {
            Uri u = PlikiDostawca.uri(f.getName());
            i.putExtra(Intent.EXTRA_STREAM, u);
            i.setClipData(ClipData.newRawUri(f.getName(), u));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        // Tylko aplikacje pocztowe. Selektor "mailto:" nie wystarcza: gdy pasuje kilka aplikacji, Android 14+
        // pokazuje dla ACTION_SEND ogolny arkusz udostepniania ze wszystkimi aplikacjami (Moto g32: Gmail +
        // aplikacja z Biblia deklarujaca mailto). Dlatego sami szukamy aplikacji obslugujacych i mailto, i wysylanie.
        final List<String[]> poczty = aplikacjePoczty(a, i);
        if (poczty.size() == 1) {
            if (uruchom(a, i, poczty.get(0)[0])) return;
        } else if (poczty.size() > 1) {
            String[] nazwy = new String[poczty.size()];
            for (int k = 0; k < nazwy.length; k++) nazwy[k] = poczty.get(k)[1];
            final Intent wyslij = i;
            new AlertDialog.Builder(a, Ui.dialog())
                    .setTitle(Teksty.t(j, "report"))
                    .setItems(nazwy, new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface d, int k) {
                            if (!uruchom(a, wyslij, poczty.get(k)[0])) brakPoczty(a, wyslij);
                        }
                    })
                    .setNegativeButton(Teksty.t(j, "cancel"), null)
                    .show();
            return;
        }
        brakPoczty(a, i);
    }

    /** {pakiet, nazwa} aplikacji, ktore obsluguja mailto: ORAZ wysylanie tego zgloszenia (ACTION_SEND). */
    static List<String[]> aplikacjePoczty(Context c, Intent wyslij) {
        List<String[]> w = new java.util.ArrayList<>();
        PackageManager pm = c.getPackageManager();
        try {
            java.util.Set<String> wysylajace = new java.util.HashSet<>();
            for (android.content.pm.ResolveInfo r : pm.queryIntentActivities(wyslij, 0))
                wysylajace.add(r.activityInfo.packageName);
            java.util.Set<String> byly = new java.util.HashSet<>();
            Intent mailto = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
            for (android.content.pm.ResolveInfo r : pm.queryIntentActivities(mailto, 0)) {
                String p = r.activityInfo.packageName;
                if (!wysylajace.contains(p) || !byly.add(p)) continue;
                w.add(new String[]{p, String.valueOf(r.loadLabel(pm))});
            }
        } catch (Throwable ignored) {
        }
        return w;
    }

    private static boolean uruchom(Activity a, Intent i, String pakiet) {
        try {
            Intent x = new Intent(i);
            x.setPackage(pakiet);
            Uri u = i.getParcelableExtra(Intent.EXTRA_STREAM);
            // jawne prawo do odczytu pliku (niektore aplikacje poczty czytaja go pozniej, w tle)
            if (u != null) a.grantUriPermission(pakiet, u, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            a.startActivity(x);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    /** Brak aplikacji poczty: ogolny arkusz udostepniania, a gdy i to sie nie uda - adres do schowka. */
    private static void brakPoczty(Activity a, Intent i) {
        String j = Gra.jezyk;
        try {
            a.startActivity(Intent.createChooser(i, Teksty.t(j, "report")));
            return;
        } catch (Throwable ignored) {
        }
        try {
            ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("e-mail", EMAIL));
        } catch (Throwable ignored) {
        }
        new AlertDialog.Builder(a, Ui.dialog())
                .setTitle(Teksty.t(j, "report"))
                .setMessage(String.format(Teksty.t(j, "report_no_mail"), EMAIL))
                .setPositiveButton("OK", null).show();
    }

    static String wersjaCs(Context c) {
        try {
            PackageInfo p = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return p.versionName + " (" + p.versionCode + ")";
        } catch (Throwable t) {
            return "?";
        }
    }

    static String czas(long ms) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(ms));
    }

    // ------------------------------------------------------------------------------------

    static String zbuduj(Context c, String powod, String dodatek) {
        StringBuilder s = new StringBuilder(64 * 1024);
        s.append("==== Cars Client – bug report ====\n");
        s.append("created: ").append(czas(System.currentTimeMillis())).append("  (").append(TimeZone.getDefault().getID()).append(")\n");
        s.append("reason: ").append(powod).append("\n");

        sekcja(s, "Cars Client");
        s.append("version: ").append(wersjaCs(c)).append('\n');
        s.append("language: ").append(Gra.jezyk).append("  system locale: ").append(Locale.getDefault()).append('\n');
        s.append("selected mode: ").append(Ui.prawdziwyZegarek ? (Gra.tryb == 1 ? "Watch: full dial" : Gra.tryb == 2 ? "Watch: full width" : "Watch: whole picture") : Gra.tryb == 1 ? "Full screen" : "Classic 16:9")
                .append("  render height: ").append(Gra.wysokosc == 0 ? "native" : Gra.wysokosc + "p").append('\n');
        s.append("game state: ").append(nazwaStanu(Gra.stan(c))).append('\n');

        sekcja(s, "Device");
        s.append("manufacturer: ").append(Build.MANUFACTURER).append("  brand: ").append(Build.BRAND).append('\n');
        s.append("model: ").append(Build.MODEL).append("  device: ").append(Build.DEVICE).append("  product: ").append(Build.PRODUCT).append('\n');
        s.append("board: ").append(Build.BOARD).append("  hardware: ").append(Build.HARDWARE).append('\n');
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                s.append("SoC: ").append(Build.class.getField("SOC_MANUFACTURER").get(null)).append(' ')
                        .append(Build.class.getField("SOC_MODEL").get(null)).append('\n');
            } catch (Throwable ignored) {
            }
        }
        s.append("Android: ").append(Build.VERSION.RELEASE).append("  SDK: ").append(Build.VERSION.SDK_INT);
        if (Build.VERSION.SDK_INT >= 23) s.append("  security patch: ").append(Build.VERSION.SECURITY_PATCH);
        s.append('\n');
        s.append("build: ").append(Build.DISPLAY).append('\n');
        s.append("fingerprint: ").append(Build.FINGERPRINT).append('\n');
        s.append("ABIs: ").append(Arrays.toString(Build.SUPPORTED_ABIS)).append('\n');
        s.append("32-bit ABIs: ").append(Arrays.toString(Build.SUPPORTED_32_BIT_ABIS))
                .append(Build.SUPPORTED_32_BIT_ABIS.length == 0 ? "  (64-bit only device)" : "").append('\n');
        s.append("kernel: ").append(System.getProperty("os.version")).append("  VM: ").append(System.getProperty("java.vm.version")).append('\n');
        s.append("native bridge: ").append(wlasciwosc("ro.dalvik.vm.native.bridge")).append('\n');

        sekcja(s, "Screen");
        try {
            WindowManager wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
            Display d = wm.getDefaultDisplay();
            DisplayMetrics m = new DisplayMetrics();
            d.getRealMetrics(m);
            s.append("real size: ").append(m.widthPixels).append('x').append(m.heightPixels)
                    .append("  density: ").append(m.densityDpi).append(" dpi (").append(m.density).append(")")
                    .append("  refresh: ").append(d.getRefreshRate()).append(" Hz\n");
        } catch (Throwable t) {
            s.append(t).append('\n');
        }

        sekcja(s, "Memory and storage");
        try {
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            s.append("RAM: total ").append(mi.totalMem / 1048576).append(" MB, available ").append(mi.availMem / 1048576)
                    .append(" MB, low: ").append(mi.lowMemory).append('\n');
            s.append("app memory class: ").append(am.getMemoryClass()).append(" MB, large: ").append(am.getLargeMemoryClass()).append(" MB\n");
        } catch (Throwable t) {
            s.append(t).append('\n');
        }
        s.append("internal storage: ").append(miejsce(Environment.getDataDirectory())).append('\n');
        s.append("shared storage: ").append(miejsce(Environment.getExternalStorageDirectory())).append('\n');

        sekcja(s, "Game (package)");
        try {
            PackageManager pm = c.getPackageManager();
            PackageInfo p = pm.getPackageInfo(Gra.PAKIET, 0);
            ApplicationInfo ai = p.applicationInfo;
            s.append("version: ").append(p.versionName).append(" (").append(p.versionCode).append(")\n");
            s.append("signature: ").append(pm.checkSignatures(c.getPackageName(), Gra.PAKIET) == PackageManager.SIGNATURE_MATCH
                    ? "YTCrystalMC" : "OTHER (not YTCrystalMC)").append('\n');
            s.append("targetSdk: ").append(ai.targetSdkVersion);
            if (Build.VERSION.SDK_INT >= 24) s.append("  minSdk: ").append(ai.minSdkVersion);
            s.append("  enabled: ").append(ai.enabled).append('\n');
            s.append("installed: ").append(czas(p.firstInstallTime)).append("  updated: ").append(czas(p.lastUpdateTime)).append('\n');
            try {
                s.append("installer: ").append(pm.getInstallerPackageName(Gra.PAKIET)).append('\n');
            } catch (Throwable ignored) {
            }
            s.append("apk: ").append(new File(ai.sourceDir).length()).append(" B");
            if (ai.splitSourceDirs != null) s.append("  splits: ").append(ai.splitSourceDirs.length);
            s.append('\n');
            s.append("primaryCpuAbi: ").append(pole(ai, "primaryCpuAbi")).append("  nativeLibraryDir: ").append(ai.nativeLibraryDir).append('\n');
            s.append("provider: ").append(pm.resolveContentProvider(Gra.AUTORYTET, 0) != null ? "yes" : "NO").append('\n');
        } catch (PackageManager.NameNotFoundException e) {
            s.append("NOT INSTALLED\n");
        } catch (Throwable t) {
            s.append(t).append('\n');
        }
        s.append("Shizuku app: ").append(zainstalowany(c, "moe.shizuku.privileged.api")).append('\n');

        if (dodatek != null && dodatek.length() > 0) {
            sekcja(s, "Error details");
            s.append(dodatek).append('\n');
        }

        sekcja(s, "Game (from the game itself)");
        if (Gra.stan(c) == Gra.OK) {
            Bundle b = Gra.wywolaj(c, "info", null);
            if (b != null && b.getBoolean("ok") && b.getString("tekst") != null) s.append(b.getString("tekst"));
            else if (b != null && b.getBoolean("ok")) s.append("(old game version – no details)\n");
            else s.append("game not reachable: ").append(Gra.ostatniBlad).append('\n');
        } else {
            s.append("(not available)\n");
        }

        File awaria = Awaria.plik(c);
        if (awaria.exists()) {
            sekcja(s, "Cars Client crash");
            s.append(Awaria.czytaj(c)).append('\n');
        }

        sekcja(s, "Cars Client log");
        s.append(logcat(250));
        s.append("\n==== end of report ====\n");
        return s.toString();
    }

    static String nazwaStanu(int st) {
        switch (st) {
            case Gra.OK: return "OK (YTCrystalMC version)";
            case Gra.BRAK_GRY: return "game not installed";
            case Gra.OFICJALNA: return "other signature (official Gameloft?)";
            case Gra.BEZ_UPRAWNIENIA: return "Cars Client has no permission";
            case Gra.STARA: return "old YTCrystalMC version (no provider)";
            default: return "unreachable";
        }
    }

    private static void sekcja(StringBuilder s, String t) {
        s.append("\n---- ").append(t).append(" ----\n");
    }

    private static String miejsce(File f) {
        try {
            StatFs st = new StatFs(f.getPath());
            return (st.getAvailableBytes() / 1048576) + " MB free of " + (st.getTotalBytes() / 1048576) + " MB";
        } catch (Throwable t) {
            return String.valueOf(t);
        }
    }

    private static String zainstalowany(Context c, String pakiet) {
        try {
            return "yes (" + c.getPackageManager().getPackageInfo(pakiet, 0).versionName + ")";
        } catch (Throwable t) {
            return "no";
        }
    }

    private static Object pole(Object o, String nazwa) {
        try {
            Field f = o.getClass().getField(nazwa);
            return f.get(o);
        } catch (Throwable t) {
            return "?";
        }
    }

    private static String wlasciwosc(String k) {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            return (String) sp.getMethod("get", String.class).invoke(null, k);
        } catch (Throwable t) {
            return "?";
        }
    }

    static String logcat(int linii) {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"logcat", "-d", "-v", "time", "-t", String.valueOf(linii)});
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), "UTF-8"));
            StringBuilder s = new StringBuilder();
            String l;
            while ((l = r.readLine()) != null && s.length() < 80000) s.append(l).append('\n');
            r.close();
            p.destroy();
            return s.toString();
        } catch (Throwable t) {
            return "logcat error: " + t + "\n";
        }
    }
}
