package com.crystalmc.carsclient;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Co dzialo sie z chmura i internetem - do raportu bledu (prosba YTCrystalMC 26.12): ostatnie zdarzenia + stan polaczenia w chwili zgloszenia.
 * Bez adresu IP, e-maila, nazwy Wi-Fi, kluczy dostepu i identyfikatorow plikow: z konta tylko to, czy jest polaczone i czy dostep dziala.
 * Lezy w files/chmura/dziennik.txt; nic samo nie wychodzi z telefonu.
 */
final class DziennikChmury {
    private static final int MAX = 32 * 1024, PO_CIECIU = 20 * 1024;
    private static final Pattern MAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}");
    private static final String O = "(?:25[0-5]|2[0-4]\\d|1?\\d?\\d)", X = "[0-9A-Fa-f]{1,4}";
    private static final Pattern IP4 = Pattern.compile("(?<![\\w.])" + O + "(?:\\." + O + "){3}(?![\\w]|\\.\\d)");
    // pelny adres IPv6 albo MAC (min. 6 czlonow) i skrocony z "::"; godzina 15:31:25 ma tylko 3 czlony
    private static final Pattern IP6 = Pattern.compile("(?<![\\w:])(?:(?:" + X + ":){5,7}" + X + "|(?:" + X + ":){1,6}(?::" + X + "){1,6}|(?:" + X + ":){1,7}:|::(?:" + X + ":){0,6}" + X + ")(?![\\w:])");
    private static final Pattern DLUGIE = Pattern.compile("[A-Za-z0-9_-]{25,}");      // identyfikator pliku, klucz

    private DziennikChmury() {}

    private static File plik(Context c) {
        File k = new File(c.getFilesDir(), "chmura");
        k.mkdirs();
        return new File(k, "dziennik.txt");
    }

    static synchronized void dopisz(Context c, String co) {
        try {
            File f = plik(c);
            String w = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date()) + " [" + siec(c) + "] " + DLUGIE.matcher(oczysc(co)).replaceAll("(id)").replaceAll("\\s+", " ") + "\n";
            if (f.length() > MAX) {
                String s = czytaj(c);
                s = s.substring(Math.max(0, s.length() - PO_CIECIU));
                zapisz(f, s.substring(s.indexOf('\n') + 1), false);
            }
            zapisz(f, w, true);
        } catch (Throwable ignored) {
        }
    }

    private static void zapisz(File f, String s, boolean dopisz) throws Exception {
        FileOutputStream o = new FileOutputStream(f, dopisz);
        o.write(s.getBytes("UTF-8"));
        o.close();
    }

    static synchronized String czytaj(Context c) {
        try {
            File f = plik(c);
            byte[] b = new byte[(int) f.length()];
            FileInputStream in = new FileInputStream(f);
            Oficjalna.czytajPelne(in, b);
            in.close();
            return new String(b, "UTF-8");
        } catch (Throwable e) {
            return "";
        }
    }

    static String blad(Throwable e) {
        StringBuilder s = new StringBuilder(e.getClass().getSimpleName()).append(": ").append(e.getMessage());
        for (Throwable p = e.getCause(); p != null && s.length() < 500; p = p.getCause()) s.append(" <- ").append(p.getClass().getSimpleName()).append(": ").append(p.getMessage());
        return s.length() > 600 ? s.substring(0, 600) : s.toString();
    }

    /** Bez adresow IP / MAC i e-maili (caly raport oprocz slow gracza). */
    static String oczysc(String s) {
        if (s == null) return "";
        return IP6.matcher(IP4.matcher(MAIL.matcher(s).replaceAll("(e-mail)")).replaceAll("(ip)")).replaceAll("(ip)");
    }

    // ------------------------------------------------------------------ polaczenie

    private static ConnectivityManager cm(Context c) {
        return (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    /** Krotko, do kazdego zdarzenia: "Wi-Fi", "mobile+VPN", "Wi-Fi, no internet", "no network". */
    @SuppressWarnings("deprecation")
    static String siec(Context c) {
        try {
            if (Build.VERSION.SDK_INT < 23) {
                android.net.NetworkInfo n = cm(c).getActiveNetworkInfo();
                return n == null ? "no network" : n.getTypeName() + (n.isConnected() ? "" : ", connecting");
            }
            NetworkCapabilities m = cm(c).getNetworkCapabilities(cm(c).getActiveNetwork());
            if (m == null) return "no network";
            StringBuilder s = new StringBuilder();
            String[] nazwy = {"mobile", "Wi-Fi", "Bluetooth", "cable", "VPN"};
            for (int i = 0; i < nazwy.length; i++) if (m.hasTransport(i)) s.append(s.length() > 0 ? "+" : "").append(nazwy[i]);
            if (s.length() == 0) s.append("other");
            if (m.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)) s.append(", login page");
            else if (!m.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) s.append(", not checked yet or no internet");
            return s.toString();
        } catch (Throwable e) {
            return "?";
        }
    }

    private static String tak(boolean b) {
        return b ? "yes" : "no";
    }

    private static int ustawienie(Context c, String k) {
        return Settings.Global.getInt(c.getContentResolver(), k, -1);
    }

    /** Proba polaczenia: kod, czas i roznica zegara telefonu (zly zegar psuje polaczenia https). */
    private static String proba(String adres) {
        long od = android.os.SystemClock.elapsedRealtime();
        HttpURLConnection h = null;
        try {
            h = (HttpURLConnection) new URL(adres).openConnection();
            h.setConnectTimeout(5000);
            h.setReadTimeout(5000);
            h.setUseCaches(false);
            h.setInstanceFollowRedirects(false);
            h.setRequestMethod("HEAD");
            int kod = h.getResponseCode();
            long d = h.getHeaderFieldDate("Date", 0);
            return "answers (HTTP " + kod + ", " + (android.os.SystemClock.elapsedRealtime() - od) + " ms" + (d > 0 ? ", phone clock " + (System.currentTimeMillis() - d) / 1000 + " s off" : "") + ")";
        } catch (Throwable e) {
            return "NO ANSWER after " + (android.os.SystemClock.elapsedRealtime() - od) + " ms: " + blad(e);
        } finally {
            if (h != null) h.disconnect();
        }
    }

    /** Czesc raportu "Internet and cloud save". W tle; bez internetu nie czeka na serwery. */
    static void raport(Context c, StringBuilder s) {
        try {
            polaczenie(c, s);
        } catch (Throwable e) {
            s.append("connection: ").append(e).append('\n');
        }
        try {
            chmura(c, s);
        } catch (Throwable e) {
            s.append("cloud save: ").append(e).append('\n');
        }
        String d = czytaj(c);
        s.append("last events:").append(d.length() == 0 ? " (none)\n" : "\n" + d);
    }

    private static void polaczenie(Context c, StringBuilder s) {
        boolean jest = Dysk.siec(c);
        s.append("connection: ").append(siec(c));
        if (Build.VERSION.SDK_INT >= 23) {
            Network n = cm(c).getActiveNetwork();
            NetworkCapabilities m = cm(c).getNetworkCapabilities(n);
            LinkProperties l = cm(c).getLinkProperties(n);
            if (m != null) s.append("  works: ").append(tak(m.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)))
                    .append("  metered: ").append(tak(!m.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)))
                    .append("  VPN: ").append(tak(m.hasTransport(NetworkCapabilities.TRANSPORT_VPN)))
                    .append("  speed: ").append(m.getLinkDownstreamBandwidthKbps() / 1000).append('/').append(m.getLinkUpstreamBandwidthKbps() / 1000).append(" Mb/s");
            if (l != null) {
                s.append("  proxy: ").append(tak(l.getHttpProxy() != null));
                if (Build.VERSION.SDK_INT >= 28) s.append("  private DNS: ").append(l.isPrivateDnsActive() ? l.getPrivateDnsServerName() != null ? "custom" : "automatic" : "no");
            }
        }
        s.append("\nairplane mode: ").append(tak(ustawienie(c, Settings.Global.AIRPLANE_MODE_ON) == 1));
        if (Build.VERSION.SDK_INT >= 24) s.append("  data saver: ").append(new String[]{"?", "off", "on, but we are allowed", "ON"}[Math.max(0, Math.min(3, cm(c).getRestrictBackgroundStatus()))]);
        s.append("  automatic time: ").append(tak(ustawienie(c, Settings.Global.AUTO_TIME) == 1)).append('\n');
        s.append("Google: ").append(jest ? proba("https://www.googleapis.com/generate_204") : "not checked (no network)").append('\n');
        if (Pobieranie.R2.length() > 0) s.append("game download server: ").append(jest ? proba(Pobieranie.R2 + "/") : "not checked (no network)").append('\n');
    }

    @SuppressWarnings("deprecation")
    private static void chmura(Context c, StringBuilder s) throws Exception {
        String p = Gra.P134;
        boolean polaczone = Dysk.polaczony(c);
        s.append("cloud save: ").append(Chmura.wlaczona(c, p) ? "on" : "off").append("  playing now with: ").append(new String[]{"not chosen yet", "device save", "cloud save"}[Chmura.tryb(c, p)]);
        s.append(Chmura.wroci(c, p) ? "  (cloud was unavailable, will ask again)" : "").append(Dysk.probny(c) != null ? "  TEST SERVER" : "").append('\n');
        s.append("Google Play services: ").append(Dysk.saUslugiGoogle(c) ? c.getPackageManager().getPackageInfo("com.google.android.gms", 0).versionName : "MISSING OR DISABLED").append('\n');
        s.append("Google account connected: ").append(tak(polaczone));
        if (polaczone && Dysk.probny(c) == null) s.append("  still on this device: ").append(Dysk.kontoJest(c));
        s.append('\n');
        if (!polaczone && !Chmura.wlaczona(c, p)) return;
        if (!polaczone || !Dysk.siec(c)) s.append("access to Drive: not checked (").append(polaczone ? "no network" : "no account").append(")\n");
        else {
            long od = android.os.SystemClock.elapsedRealtime();
            try {
                java.util.List<Dysk.Wpis> l = Dysk.lista(c, Chmura.WERSJA);
                s.append("access to Drive: works (").append(android.os.SystemClock.elapsedRealtime() - od).append(" ms), saves there: ").append(l.size());
                if (l.size() > 0) s.append(", newest no. ").append(l.get(0).nr).append(" from ").append(l.get(0).urz).append(", ").append(Raport.czas(l.get(0).czas)).append(", level ").append(l.get(0).info.poziom).append(", coins ").append(l.get(0).info.monety);
                s.append('\n');
            } catch (Throwable e) {
                s.append("access to Drive: FAILED after ").append(android.os.SystemClock.elapsedRealtime() - od).append(" ms: ").append(blad(e)).append('\n');
            }
        }
        s.append(Chmura.opis(c, p)).append('\n');
        JobInfo j = null;
        for (JobInfo i : ((JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE)).getAllPendingJobs()) if (i.getId() == ChmuraPraca.NR) j = i;
        s.append("upload after the game: ").append(j != null ? "WAITING (for internet or for the system)" : "nothing waiting").append('\n');
        PowerManager pw = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        s.append("background work:");
        if (Build.VERSION.SDK_INT >= 23) s.append(" battery optimization ").append(pw.isIgnoringBatteryOptimizations(c.getPackageName()) ? "off for us" : "on").append(", deep sleep ").append(tak(pw.isDeviceIdleMode()));
        if (Build.VERSION.SDK_INT >= 28) {
            s.append(", restricted by the user ").append(tak(((android.app.ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).isBackgroundRestricted()));
            s.append(", standby group ").append(((android.app.usage.UsageStatsManager) c.getSystemService(Context.USAGE_STATS_SERVICE)).getAppStandbyBucket()).append(" (10 active ... 45 restricted)");
        }
        s.append('\n');
    }
}
