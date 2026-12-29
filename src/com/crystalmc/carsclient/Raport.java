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
    static final String TEMAT_OPINIA = "Feedback from Cars Client";

    /** Okno otwarte z "Wydania": to samo zgloszenie z plikiem, ale z napisami "opinia". */
    private static boolean opinia = false;

    private Raport() {}

    private static String tytul(String j) {
        return Teksty.t(j, opinia ? "feedback" : "report");
    }

    private static String tresc(String j) {
        return Teksty.t(j, opinia ? "feedback_body" : "report_body");
    }

    /** powod: np. "user", "Cars Client crash", "game crash"; dodatek: dodatkowy tekst (slad awarii). */
    static void wyslij(final Activity a, final String powod, final String dodatek) {
        opinia = "feedback".equals(powod);
        zapytajOpis(a, powod, dodatek);
    }

    /** 23.12: opis wpisywany PRZED otwarciem poczty (22.12 oba zgloszenia przyszly bez slowa o tym, co sie stalo). */
    private static void zapytajOpis(final Activity a, final String powod, final String dodatek) {
        final String j = Gra.jezyk;
        final String prosba = tresc(j).split("\n")[0].trim();
        final android.widget.EditText pole = new android.widget.EditText(a);
        pole.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        pole.setMinLines(2);
        pole.setMaxLines(6);
        pole.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        pole.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(3000)});
        pole.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        android.widget.FrameLayout ram = new android.widget.FrameLayout(a);
        ram.setPadding(Ui.dp(a, 24), Ui.dp(a, 4), Ui.dp(a, 24), 0);
        android.widget.LinearLayout srodek = new android.widget.LinearLayout(a);
        srodek.setOrientation(android.widget.LinearLayout.VERTICAL);
        srodek.addView(pole);
        // 27.12 (prosba YTCrystalMC): zapis gry w zgloszeniu - tylko gdy gracz sam wlaczy; za kazdym razem od nowa wylaczone
        final boolean[] zZapisem = {false};
        if (Gra.stan(a) == Gra.OK) {
            final android.widget.FrameLayout miejsce = new android.widget.FrameLayout(a);
            miejsce.setPadding(0, Ui.dp(a, 10), 0, 0);
            new Runnable() {
                @Override
                public void run() {
                    miejsce.removeAllViews();
                    final Runnable jeszczeRaz = this;
                    miejsce.addView(Ui.opcjaWl(a, Teksty.t(j, "rs_t"), String.format(Teksty.t(j, "rs_d"), nazwaGry()), zZapisem[0], new android.view.View.OnClickListener() {
                        @Override
                        public void onClick(android.view.View v) {
                            zZapisem[0] = !zZapisem[0];
                            jeszczeRaz.run();
                        }
                    }));
                }
            }.run();
            srodek.addView(miejsce);
        }
        android.widget.ScrollView przewijane = new android.widget.ScrollView(a);      // niski ekran + klawiatura
        przewijane.addView(srodek);
        ram.addView(przewijane);
        final AlertDialog o = new AlertDialog.Builder(a, Ui.dialog())
                .setTitle(tytul(j))
                .setMessage(prosba)
                .setView(ram)
                .setPositiveButton(tytul(j), null)
                .setNegativeButton(Teksty.t(j, "cancel"), null)
                .show();
        o.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new android.view.View.OnClickListener() {
            boolean pytany = false;

            @Override
            public void onClick(android.view.View v) {
                String t = pole.getText().toString().trim();
                if (t.length() == 0 && !pytany) {      // pusty opis: raz przypominamy, drugie klikniecie wysyla mimo to
                    pytany = true;
                    pole.setError(prosba);
                    pole.requestFocus();
                    return;
                }
                o.dismiss();
                zbierz(a, powod, dodatek, t, zZapisem[0]);
            }
        });
    }

    private static String nazwaGry() {
        return "Cars " + (Gra.wersjaOsobna(Gra.PAKIET) == null ? "1.3.4d" : Gra.wersjaOsobna(Gra.PAKIET));
    }

    private static void zbierz(final Activity a, final String powod, final String dodatek, final String opis, final boolean zZapisem) {
        final android.app.AlertDialog czekaj = Ui.czekaj(a, null);
        final Context c = a.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                File plik = null;
                // plik ma byc ZAWSZE: gdy pelny raport sie nie uda - skrocony z opisem bledu
                String tekst;
                byte[] zapis = null;
                String bladZapisu = null;
                try {
                    Gra.odswiez(c);
                } catch (Throwable ignored) {
                }
                try {
                    tekst = zbuduj(c, powod, dodatek, opis);
                } catch (Throwable e) {
                    tekst = "==== Cars Client – short report ====\ncreated: " + czas(System.currentTimeMillis()) + "\nreason: " + DziennikChmury.oczysc(powod)
                            + "\nversion: " + wersjaCs(c) + "\ndevice: " + Build.MANUFACTURER + " " + Build.MODEL + ", Android " + Build.VERSION.RELEASE
                            + "\nplayer: " + opis + "\nreport error: " + DziennikChmury.oczysc(android.util.Log.getStackTraceString(e) + "\n\n" + (dodatek == null ? "" : dodatek)) + "\n";
                }
                if (zZapisem) {
                    try {
                        zapis = zapisDoRaportu(c);
                    } catch (Throwable e) {
                        bladZapisu = String.valueOf(e.getMessage());
                    }
                    tekst += "\ngame save attached: " + (zapis != null ? "yes – this ZIP can be imported in Cars Client" : "NO – " + DziennikChmury.oczysc(bladZapisu)) + "\n";
                }
                try {
                    plik = zapisz(c, tekst, zapis);
                } catch (Throwable e) {
                    try {
                        if (zapis != null) plik = zapisz(c, tekst, null);
                    } catch (Throwable ignored) {
                    }
                }
                final boolean brakZapisu = zZapisem && (plik == null || !plik.getName().endsWith(".zip"));
                final File f = plik;
                final boolean kopia = f != null && doPobranych(c, f);
                final String skrot = postepKrotko + skrot(powod, dodatek, f == null);
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        if (a.isFinishing() || a.isDestroyed()) return;
                        if (brakZapisu) android.widget.Toast.makeText(c, Teksty.t(Gra.jezyk, "rs_no"), android.widget.Toast.LENGTH_LONG).show();
                        else if (kopia) android.widget.Toast.makeText(c, "📄 Download/" + f.getName(), android.widget.Toast.LENGTH_LONG).show();
                        otworzPoczte(a, f, skrot, opis);
                    }
                });
            }
        }, "raport").start();
    }

    /**
     * Zapis wybranej gry dla zgloszenia. Z gameloft_sharing.json zostaje tylko klucz szyfrowania (bez niego zapisu nie da sie odczytac);
     * identyfikatory telefonu, login Gameloftu, wiek i kraj nie sa potrzebne do szukania bledu, wiec nie wychodza z telefonu.
     */
    private static byte[] zapisDoRaportu(Context c) throws Exception {
        Bundle b = Gra.wywolaj(c, "eksport", null);
        byte[] zip = b == null ? null : b.getByteArray("zip");
        if (zip == null) throw new Exception(b == null ? Gra.ostatniBlad : b.getString("blad", "no save"));
        java.util.zip.ZipInputStream we = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(zip));
        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream(zip.length);
        java.util.zip.ZipOutputStream wy = new java.util.zip.ZipOutputStream(bo);
        byte[] buf = new byte[16384];
        for (java.util.zip.ZipEntry e; (e = we.getNextEntry()) != null; ) {
            java.io.ByteArrayOutputStream d = new java.io.ByteArrayOutputStream();
            for (int n; (n = we.read(buf)) > 0; ) d.write(buf, 0, n);
            byte[] w = d.toByteArray();
            if (e.getName().equals(Oficjalna.GLSHARE_JSON)) {
                org.json.JSONObject stare = new org.json.JSONObject(new String(w, "UTF-8")), nowe = new org.json.JSONObject();
                for (java.util.Iterator<String> i = stare.keys(); i.hasNext(); ) {
                    String k = i.next();
                    if (k.endsWith("GAIA_ENC_KEY_GLUID")) nowe.put(k, stare.get(k));
                }
                w = nowe.toString().getBytes("UTF-8");
            }
            java.util.zip.ZipEntry ne = new java.util.zip.ZipEntry(e.getName());
            if (e.getTime() > 0) ne.setTime(e.getTime());
            wy.putNextEntry(ne);
            wy.write(w);
            wy.closeEntry();
        }
        wy.close();
        return bo.toByteArray();
    }

    /** Sam raport = .txt; raport z zapisem = .zip z zapisem gry i raportem w srodku (jeden zalacznik, da sie go od razu zaimportowac). */
    static File zapisz(Context c, String tekst, byte[] zapis) throws Exception {
        File k = PlikiDostawca.katalog(c);
        k.mkdirs();
        // poprzednie zgloszenia moga jeszcze czekac w poczcie - zostaje 5 najnowszych
        File[] stare = k.listFiles();
        if (stare != null && stare.length > 4) {
            Arrays.sort(stare);   // nazwa = data
            for (int i = 0; i < stare.length - 4; i++) stare[i].delete();
        }
        String nazwa = "CarsClient_report_" + new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(new Date());
        File f = new File(k, nazwa + (zapis == null ? ".txt" : ".zip"));
        FileOutputStream o = new FileOutputStream(f);
        try {
            if (zapis == null) {
                o.write(tekst.getBytes("UTF-8"));
            } else {
                java.util.zip.ZipOutputStream wy = new java.util.zip.ZipOutputStream(o);
                wy.putNextEntry(new java.util.zip.ZipEntry(nazwa + ".txt"));
                wy.write(tekst.getBytes("UTF-8"));
                wy.closeEntry();
                java.util.zip.ZipInputStream we = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(zapis));
                byte[] buf = new byte[16384];
                for (java.util.zip.ZipEntry e; (e = we.getNextEntry()) != null; ) {
                    java.util.zip.ZipEntry ne = new java.util.zip.ZipEntry(e.getName());
                    if (e.getTime() > 0) ne.setTime(e.getTime());
                    wy.putNextEntry(ne);
                    for (int n; (n = we.read(buf)) > 0; ) wy.write(buf, 0, n);
                    wy.closeEntry();
                }
                wy.finish();
            }
        } finally {
            o.close();
        }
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
            v.put("mime_type", f.getName().endsWith(".zip") ? "application/zip" : "text/plain");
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
        dodatek = DziennikChmury.oczysc(dodatek);
        return "\n\n[" + DziennikChmury.oczysc(powod) + "]\n" + (dodatek.length() > max ? dodatek.substring(0, max) + "…" : dodatek);
    }

    static void otworzPoczte(Activity a, File f, String skrot, String opis) {
        String j = Gra.jezyk;
        String tresc = (opis.length() > 0 ? opis : tresc(j)) + "\n\n— " + Build.MANUFACTURER + " " + Build.MODEL + ", Android "
                + Build.VERSION.RELEASE + ", Cars Client " + wersjaCs(a) + skrot;
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType(f != null && f.getName().endsWith(".zip") ? "application/zip" : "text/plain");
        i.putExtra(Intent.EXTRA_EMAIL, new String[]{EMAIL});
        i.putExtra(Intent.EXTRA_SUBJECT, opinia ? TEMAT_OPINIA : TEMAT);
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
                    .setTitle(tytul(j))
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
            a.startActivity(Intent.createChooser(i, tytul(j)));
            return;
        } catch (Throwable ignored) {
        }
        try {
            ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("e-mail", EMAIL));
        } catch (Throwable ignored) {
        }
        new AlertDialog.Builder(a, Ui.dialog())
                .setTitle(tytul(j))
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

    static String zbuduj(Context c, String powod, String dodatek, String opis) {
        StringBuilder s = new StringBuilder(64 * 1024);
        s.append(opinia ? "==== Cars Client – feedback ====\n" : "==== Cars Client – bug report ====\n");
        s.append("created: ").append(czas(System.currentTimeMillis())).append("  (").append(TimeZone.getDefault().getID()).append(")\n");
        s.append("reason: ").append(DziennikChmury.oczysc(powod)).append("\n");

        sekcja(s, opinia ? "Feedback (written by the player)" : "What happened (written by the player)");
        s.append(opis == null || opis.length() == 0 ? "(nothing written)" : opis).append('\n');
        int slowaGracza = s.length();

        sekcja(s, "Cars Client");
        s.append("version: ").append(wersjaCs(c)).append('\n');
        s.append("language: ").append(Gra.jezyk).append("  system locale: ").append(Locale.getDefault()).append('\n');
        s.append("selected mode: ").append(Ui.prawdziwyZegarek ? (Gra.tryb == 1 ? "Watch: full dial" : Gra.tryb == 2 ? "Watch: full width" : "Watch: whole picture") : Gra.tryb == 1 ? "Full screen" : "Classic 16:9")
                .append("  render height: ").append(Gra.wysokosc == 0 ? "native" : Gra.wysokosc + "p").append('\n');
        s.append("game state: ").append(nazwaStanu(Gra.stan(c))).append('\n');
        s.append("theme: ").append(!Gra.motywy ? "not available in this game version" : Gra.motyw == Gra.MOTYW_AUTO ? "9 (Automatic -> " + Gra.motywAuto + (Gra.motywAutoNoc ? ", night)" : ", day)") : String.valueOf(Gra.motyw))
                .append("  graphics: ").append(!Gra.grafikaJest ? "default" : Gra.grafika == 1 ? Gra.auta ? "Performance + all cars in town" : "Performance" : "Normal").append('\n');
        s.append("our games on this phone:");
        for (String p : Gra.naszePakiety()) {
            try {
                PackageInfo i = c.getPackageManager().getPackageInfo(p, 0);
                s.append("\n  ").append(p.equals(Gra.PAKIET) ? "* " : "  ").append(i.versionName).append(' ').append(Gra.bity(c, p)).append("-bit, updated ").append(czas(i.lastUpdateTime));
            } catch (Throwable ignored) {
            }
        }
        s.append("\n  (* = selected)\n");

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

        sekcja(s, "Graphics and system");
        try {
            s.append("GPU: ").append(gpu()).append('\n');
            s.append("OpenGL ES: ").append(((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getDeviceConfigurationInfo().getGlEsVersion()).append('\n');
            android.os.PowerManager pw = (android.os.PowerManager) c.getSystemService(Context.POWER_SERVICE);
            s.append("battery saver: ").append(pw.isPowerSaveMode());
            if (Build.VERSION.SDK_INT >= 29) s.append("  heat level: ").append(pw.getCurrentThermalStatus()).append(" (0 = normal, 6 = shutdown)");
            Intent b = c.registerReceiver(null, new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (b != null) s.append("  battery: ").append(b.getIntExtra("level", -1)).append("%, ").append(b.getIntExtra("temperature", 0) / 10f).append(" C");
            s.append("\nphone on for: ").append(android.os.SystemClock.elapsedRealtime() / 60000).append(" min\n");
            s.append("font scale: ").append(c.getResources().getConfiguration().fontScale).append('\n');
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
            s.append(dodatek.length() > 1500 ? dodatek.substring(0, 1500) + "\n... (full text below, [last game crash])" : dodatek).append('\n');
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

        sekcja(s, "Progress in the game (from the save)");
        postep(c, s);

        sekcja(s, "Internet and cloud save (no IP address, no e-mail)");
        DziennikChmury.raport(c, s);

        File awaria = Awaria.plik(c);
        if (awaria.exists()) {
            sekcja(s, "Cars Client crash");
            s.append(Awaria.czytaj(c)).append('\n');
        }

        sekcja(s, "Cars Client log");
        s.append(logcat(250));
        s.append("\n==== end of report ====\n");
        return s.substring(0, slowaGracza) + DziennikChmury.oczysc(s.substring(slowaGracza));
    }

    private static volatile String postepKrotko = "";     // to samo jednym zdaniem w tresci maila (dotrze bez zalacznika)

    /** Poziom, czas gry, misje i drogi wybranej gry. Bez nicku i bez klucza zapisu - raport idzie mailem. */
    private static void postep(Context c, StringBuilder s) {
        postepKrotko = "";
        if (Gra.stan(c) != Gra.OK) {
            s.append("(not available)\n");
            return;
        }
        try {
            Bundle b = Gra.wywolaj(c, "eksport", null);
            byte[] zip = b == null ? null : b.getByteArray("zip");
            if (zip == null) {
                s.append("no save: ").append(b == null ? Gra.ostatniBlad : b.getString("blad", "?")).append('\n');
                return;
            }
            KopiaInfo k = KopiaInfo.odczytaj(zip);
            if (k.poziom < 0) s.append("save could not be read (files: ").append(k.pliki).append(")\n");
            s.append("level: ").append(ile(k.poziom)).append("  play time: ").append(k.minuty < 0 ? "?" : (k.czasDokladny ? "" : "about ") + k.minuty + " min").append('\n');
            s.append("coins: ").append(ile(k.monety)).append("  gems: ").append(ile(k.diamenty)).append("  fuel: ").append(ile(k.paliwo)).append('\n');
            s.append("races: ").append(ile(k.wyscigi)).append("  won: ").append(ile(k.wygrane)).append("  buildings: ").append(ile(k.budynki)).append('\n');
            postepKrotko = "\n\n[Cars " + (Gra.wersjaOsobna(Gra.PAKIET) == null ? "1.3.4d" : Gra.wersjaOsobna(Gra.PAKIET)) + ", level " + ile(k.poziom) + ", play time " + (k.minuty < 0 ? "?" : k.minuty + " min") + ", missions " + ile(k.misje) + "]";
            s.append("missions done: ").append(ile(k.misje));
            int od = Math.max(0, k.misjeGotowe.size() - 25);
            if (od > 0) s.append("  (last 25)");
            s.append('\n');
            for (String m : k.misjeGotowe.subList(od, k.misjeGotowe.size())) s.append("  ").append(m).append('\n');
            s.append("missions not finished: ").append(k.misjeWToku).append('\n');
            s.append("roads: ").append(k.drogi == null ? "?" : k.drogi).append("\n  (9 = built, 1 = can be bought, 0 = not yet)\n");
            String[] p = k.pochodzenie;
            if (p != null) s.append("save started on: ").append(p[1]).append(", ").append(p[2]).append(", Android ").append(p[3]).append(", ").append(p[4]).append(p[0].length() > 0 ? " (official game)" : "").append('\n');
        } catch (Throwable t) {
            s.append(t).append('\n');
        }
    }

    private static String ile(int n) {
        return n < 0 ? "?" : String.valueOf(n);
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

    /** Nazwa ukladu graficznego i sterownika - maly kontekst EGL poza ekranem, od razu zamykany. */
    private static String gpu() {
        android.opengl.EGLDisplay d = android.opengl.EGL14.eglGetDisplay(android.opengl.EGL14.EGL_DEFAULT_DISPLAY);
        int[] v = new int[2];
        if (!android.opengl.EGL14.eglInitialize(d, v, 0, v, 1)) return "?";
        android.opengl.EGLConfig[] k = new android.opengl.EGLConfig[1];
        // 0x3040 = EGL_RENDERABLE_TYPE (4 = ES2), 0x3033 = EGL_SURFACE_TYPE (1 = pbuffer), 0x3038 = koniec
        android.opengl.EGL14.eglChooseConfig(d, new int[]{0x3040, 4, 0x3033, 1, 0x3038}, 0, k, 0, 1, v, 0);
        android.opengl.EGLContext x = android.opengl.EGL14.eglCreateContext(d, k[0], android.opengl.EGL14.EGL_NO_CONTEXT, new int[]{0x3098, 2, 0x3038}, 0);
        android.opengl.EGLSurface p = android.opengl.EGL14.eglCreatePbufferSurface(d, k[0], new int[]{0x3057, 1, 0x3056, 1, 0x3038}, 0);
        try {
            android.opengl.EGL14.eglMakeCurrent(d, p, p, x);
            return android.opengl.GLES20.glGetString(0x1F01) + " (" + android.opengl.GLES20.glGetString(0x1F00) + "), " + android.opengl.GLES20.glGetString(0x1F02);
        } finally {
            android.opengl.EGL14.eglMakeCurrent(d, android.opengl.EGL14.EGL_NO_SURFACE, android.opengl.EGL14.EGL_NO_SURFACE, android.opengl.EGL14.EGL_NO_CONTEXT);
            android.opengl.EGL14.eglDestroySurface(d, p);
            android.opengl.EGL14.eglDestroyContext(d, x);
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
