package com.crystalmc.carsclient;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Odczyt zapisu z oficjalnej gry Gameloft (ten sam pakiet, inny podpis - nie da sie miec obu naraz):
 * - root: "su" + cat plikow z /data/data/<pakiet>/files,
 * - Shizuku: "bu backup" (jak adb backup; oficjalna gra ma allowBackup=true) -> parsowanie .ab (zlib + tar).
 * Wynik: ZIP w formacie eksportu Cars Client, zapisany w files/oficjalny_zapis.zip.
 */
final class Oficjalna {
    static final String PLIK_ZIP = "oficjalny_zapis.zip";
    /** Baza databases/gameloft_sharing (klucz szyfrowania zapisu) - w ZIP jako JSON, jak w eksporcie gry. */
    static final String BAZA = "@gameloft_sharing";
    static final String GLSHARE_JSON = "gameloft_sharing.json";
    /** LATKA 10b: stale kody bledow kopii (PC/Shizuku) - Cars Client zamienia je na tekst w jezyku telefonu. */
    static final String BLAD_ANULOWANO = "cancelled";
    static final String BLAD_BRAK_ZAPISU = "nosave";

    /** Czy pliki z kopii zawieraja zapis postepu (miasto), a nie np. sama baze gameloft_sharing. */
    static boolean maZapis(List<Object[]> pliki) {
        for (Object[] o : pliki) {
            if ("US_TOWN.sav".equals(o[0]) || "udsf.sav".equals(o[0])) return true;
        }
        return false;
    }
    private static final int MAX = 8 * 1024 * 1024;

    private Oficjalna() {}

    /** Ktore pliki z files/ gry sa zapisem postepu (to samo co w grze - CfalZapis.plikZapisu). */
    static boolean plikZapisu(String n) {
        if (n == null || n.length() == 0 || n.length() > 80 || !n.matches("[A-Za-z0-9_.\\-]+")) return false;
        return n.endsWith(".sav") || n.equals("GameSave.dat") || n.equals("backupSaveFile.dat")
                || n.equals("UserDefaults.json") || n.equals("userProfileA.txt")
                || n.equals("cfal_czas.txt") || n.equals("cfal_zegar.txt");      // czas gry i zegar licznikow
    }

    static File plik(Context c) {
        return new File(c.getFilesDir(), PLIK_ZIP);
    }

    /** Czy ZIP wyglada na zapis Cars (jest miasto). Zwraca liczbe plikow zapisu albo -1. */
    /**
     * Klucz szyfrowania zapisu jest w bazie gameloft_sharing pod nazwa pakietu gry (ANMP.GloftCAHM_GAIA_ENC_KEY_GLUID,
     * w 1.1.0 ANMP.GloftC110_..., w naszej 1.3.4d bez przedrostka: _GAIA_...; w srodku "pck_name" = ten przedrostek).
     * Przy imporcie z innej wersji gra nie znajduje klucza i zaczyna od nowa - dlatego kazdy klucz *_GAIA_* zapisujemy
     * we wszystkich trzech formach (z pasujacym pck_name). Pozostale pliki bez zmian.
     */
    static byte[] kluczDla(byte[] zip, String pakiet) {
        try {
            ZipInputStream we = new ZipInputStream(new java.io.ByteArrayInputStream(zip));
            ByteArrayOutputStream bo = new ByteArrayOutputStream(zip.length + 1024);
            ZipOutputStream wy = new ZipOutputStream(bo);
            boolean zmiana = false;
            byte[] buf = new byte[16384];
            for (ZipEntry e; (e = we.getNextEntry()) != null; ) {
                ByteArrayOutputStream d = new ByteArrayOutputStream();
                for (int n; (n = we.read(buf)) > 0; ) d.write(buf, 0, n);
                byte[] b = d.toByteArray();
                if (e.getName().endsWith(GLSHARE_JSON)) {
                    byte[] n = kluczeWszystkie(b);
                    if (n != null) {
                        b = n;
                        zmiana = true;
                    }
                }
                ZipEntry ne = new ZipEntry(e.getName());
                if (e.getTime() > 0) ne.setTime(e.getTime());
                wy.putNextEntry(ne);
                wy.write(b);
                wy.closeEntry();
            }
            wy.close();
            return zmiana ? bo.toByteArray() : zip;
        } catch (Throwable e) {
            return zip;
        }
    }

    private static final String[] PRZEDROSTKI = {"", "ANMP.GloftCAHM", "ANMP.GloftC101", "ANMP.GloftC110", "ANMP.GloftC122", "ANMP.GloftC130"};

    /** gameloft_sharing.json: klucze *_GAIA_* we wszystkich formach; null = bez zmian. */
    private static byte[] kluczeWszystkie(byte[] json) {
        try {
            org.json.JSONObject o = new org.json.JSONObject(new String(json, "UTF-8"));
            org.json.JSONObject n = new org.json.JSONObject();
            java.util.HashMap<String, String> gaia = new java.util.HashMap<>();
            for (java.util.Iterator<String> it = o.keys(); it.hasNext(); ) {
                String k = it.next();
                n.put(k, o.get(k));
                int i = k.indexOf("_GAIA_");
                if (i >= 0 && o.get(k) instanceof String) {
                    String baza = k.substring(i);
                    // najpierw forma bez przedrostka (nasza 1.3.4d), potem pozostale
                    if (i == 0 || !gaia.containsKey(baza)) gaia.put(baza, (String) o.get(k));
                }
            }
            if (gaia.isEmpty()) return null;
            for (java.util.Map.Entry<String, String> g : gaia.entrySet()) {
                for (String p : PRZEDROSTKI) {
                    String w = g.getValue().replaceAll("\"pck_name\":\"[^\"]*\"",
                            java.util.regex.Matcher.quoteReplacement("\"pck_name\":\"" + p + "\""));
                    n.put(p + g.getKey(), w);
                }
            }
            return n.toString().getBytes("UTF-8");
        } catch (Throwable e) {
            return null;
        }
    }

    static int sprawdzZip(byte[] zip) {
        try {
            ZipInputStream z = new ZipInputStream(new java.io.ByteArrayInputStream(zip));
            ZipEntry e;
            int n = 0;
            boolean miasto = false;
            while ((e = z.getNextEntry()) != null) {
                String nazwa = e.getName();
                int k = Math.max(nazwa.lastIndexOf('/'), nazwa.lastIndexOf('\\'));
                if (k >= 0) nazwa = nazwa.substring(k + 1);
                if (!plikZapisu(nazwa)) continue;
                n++;
                if (nazwa.equals("US_TOWN.sav") || nazwa.equals("udsf.sav")) miasto = true;
            }
            z.close();
            return miasto ? n : -1;
        } catch (Throwable t) {
            return -1;
        }
    }

    // ------------------------------------------------------------ root

    /** Kopiuje zapis przez root. Zwraca liczbe plikow; wyjatek "root" = brak/odmowa roota. */
    static int przezRoot(Context c) throws Exception {
        String skrypt = "am force-stop " + Gra.PAKIET + " >/dev/null 2>&1\n"
                + "cd /data/data/" + Gra.PAKIET + "/files || exit 3\n"
                + "for f in *.sav GameSave.dat backupSaveFile.dat UserDefaults.json userProfileA.txt; do\n"
                + "  [ -f \"$f\" ] || continue\n"
                + "  s=$(wc -c < \"$f\")\n"
                + "  echo \"CFAL $s $f\"\n"
                + "  cat \"$f\"\n"
                + "done\n"
                + "f=../databases/gameloft_sharing\n"
                + "if [ -f \"$f\" ]; then s=$(wc -c < \"$f\"); echo \"CFAL $s @gameloft_sharing\"; cat \"$f\"; fi\n"
                + "echo CFAL_KONIEC\n"
                + "exit 0\n";
        // Android 11+: w przestrzeni montowania aplikacji /data/data pokazuje tylko wlasny katalog (izolacja danych),
        // a "su" ja dziedziczy -> katalog gry "nie istnieje" (sprawdzone 06.12 na Moto g32 + Magisk: exit 3).
        // Dlatego: 1) su --mount-master (Magisk/KernelSU: globalna przestrzen), 2) nsenter do przestrzeni init,
        // 3) zwykle su (starsze Androidy).
        String[][] proby = {
                {"su", "--mount-master"},
                {"su"},
                {"su"},
        };
        String[] skrypty = {
                skrypt,
                "nsenter -t 1 -m -- sh -c '" + skrypt + "'\n",
                skrypt,
        };
        int kod = -1;
        boolean jakikolwiekSu = false;
        for (int i = 0; i < proby.length; i++) {
            Object[] w = uruchomRoot(proby[i], skrypty[i]);
            if (w == null) continue;              // nie da sie uruchomic su
            jakikolwiekSu = true;
            @SuppressWarnings("unchecked")
            List<Object[]> pliki = (List<Object[]>) w[0];
            if (pliki != null) return zapiszZip(c, pliki, "root");
            kod = (Integer) w[1];
        }
        if (!jakikolwiekSu) throw new Exception("root");
        throw new Exception(kod == 3 ? "no data (is the official game installed and started once?)" : "root");
    }

    /** {pliki albo null, kod wyjscia}; null = nie udalo sie uruchomic polecenia. */
    private static Object[] uruchomRoot(String[] polecenie, String skrypt) {
        Process p;
        try {
            p = Runtime.getRuntime().exec(polecenie);
        } catch (Throwable t) {
            return null;
        }
        try {
            OutputStream wej = p.getOutputStream();
            wej.write(skrypt.getBytes("UTF-8"));
            wej.flush();
            wej.close();
            InputStream in = p.getInputStream();
            List<Object[]> pliki = new ArrayList<>();
            boolean koniec = false;
            long razem = 0;
            while (true) {
                String l = linia(in);
                if (l == null) break;
                if (l.equals("CFAL_KONIEC")) {
                    koniec = true;
                    break;
                }
                if (!l.startsWith("CFAL ")) continue;
                String[] cz = l.substring(5).trim().split(" ", 2);
                int dl = Integer.parseInt(cz[0].trim());
                String nazwa = cz[1];
                razem += dl;
                if (dl < 0 || razem > MAX) throw new Exception("too big");
                byte[] b = new byte[dl];
                czytajPelne(in, b);
                if (nazwa.equals(BAZA)) pliki.add(new Object[]{BAZA, b});
                else if (plikZapisu(nazwa)) pliki.add(new Object[]{nazwa, b});
            }
            int kod = p.waitFor();
            return new Object[]{koniec ? pliki : null, kod};
        } catch (Throwable t) {
            p.destroy();
            return new Object[]{null, -1};
        }
    }

    static String linia(InputStream in) throws Exception {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int z;
        while ((z = in.read()) >= 0) {
            if (z == '\n') return b.toString("UTF-8");
            b.write(z);
            if (b.size() > 4096) throw new Exception("bad output");
        }
        return b.size() > 0 ? b.toString("UTF-8") : null;
    }

    // ------------------------------------------------------------ Shizuku

    /**
     * Uruchamia "bu backup" przez Shizuku i wyciaga pliki zapisu z kopii .ab.
     * postep: wywolywane z liczba odczytanych bajtow (dane skompresowane).
     */
    static int przezShizuku(Context c, final Postep postep) throws Exception {
        Method m = Class.forName("rikka.shizuku.Shizuku").getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
        m.setAccessible(true);
        final Process p = (Process) m.invoke(null, new String[]{"bu", "backup", "-noapk", "-noobb", "-noshared", Gra.PAKIET}, null, null);
        try {
            p.getOutputStream().close();
        } catch (Throwable ignored) {
        }
        try {
            InputStream surowe = new LicznikStream(p.getInputStream(), postep);
            String naglowek = linia(surowe);
            if (naglowek == null || !naglowek.equals("ANDROID BACKUP")) throw new Exception(BLAD_ANULOWANO);
            linia(surowe);                                   // wersja
            boolean kompresja = "1".equals(linia(surowe));
            String szyfr = linia(surowe);
            if (szyfr == null || !szyfr.equalsIgnoreCase("none")) throw new Exception("encrypted");
            InputStream tar = kompresja ? new InflaterInputStream(surowe) : surowe;
            List<Object[]> pliki = czytajTar(tar);
            if (!maZapis(pliki)) throw new Exception(BLAD_BRAK_ZAPISU);
            return zapiszZip(c, pliki, "shizuku");
        } finally {
            p.destroy();   // reszta kopii (pliki gry ~850 MB) nie jest potrzebna
        }
    }

    // ------------------------------------------------------------ komputer (ADB) - LATKA 10b

    /** Katalog Cars Client na pamieci telefonu (widoczny dla "adb shell"); null = brak pamieci. */
    static File katalogAdb(Context c) {
        File d = c.getExternalFilesDir(null);
        if (d != null) d.mkdirs();
        return d;
    }

    /** Zapisuje skrypt cars.sh i usuwa stary wynik/status. */
    static void przygotujAdb(Context c) throws Exception {
        File d = katalogAdb(c);
        if (d == null) throw new Exception("no storage");
        new File(d, AdbKopia.WYNIK).delete();
        new File(d, AdbKopia.STATUS).delete();
        FileOutputStream o = new FileOutputStream(new File(d, AdbKopia.SKRYPT));
        o.write(AdbKopia.skrypt(c.getApplicationInfo().sourceDir).getBytes("UTF-8"));
        o.close();
    }

    /** Status z adb_status.txt ("" = jeszcze nic). */
    static String statusAdb(Context c) {
        File d = katalogAdb(c);
        if (d == null) return "";
        File f = new File(d, AdbKopia.STATUS);
        if (!f.exists()) return "";
        try {
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            byte[] b = new byte[(int) Math.min(f.length(), 4096)];
            int n = 0, r;
            while (n < b.length && (r = in.read(b, n, b.length - n)) > 0) n += r;
            in.close();
            return new String(b, 0, n, "UTF-8").trim();
        } catch (Throwable t) {
            return "";
        }
    }

    /** Zamienia adb_kopia.zip (surowe pliki z AdbKopia) na oficjalny_zapis.zip. Zwraca liczbe plikow. */
    static int zAdb(Context c) throws Exception {
        File d = katalogAdb(c);
        File f = new File(d, AdbKopia.WYNIK);
        List<Object[]> pliki = new ArrayList<>();
        ZipInputStream z = new ZipInputStream(new java.io.FileInputStream(f));
        try {
            ZipEntry e;
            long razem = 0;
            while ((e = z.getNextEntry()) != null) {
                String n = e.getName();
                if (!n.equals(BAZA) && !plikZapisu(n)) continue;
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] b = new byte[16384];
                int r;
                while ((r = z.read(b)) > 0) {
                    bo.write(b, 0, r);
                    razem += r;
                    if (razem > MAX) throw new Exception("too big");
                }
                pliki.add(new Object[]{n, bo.toByteArray()});
            }
        } finally {
            z.close();
        }
        int n = zapiszZip(c, pliki, "adb");
        sprzatnijAdb(c);
        return n;
    }

    /** Po bledzie, ktory uzytkownik moze naprawic sam (anulowal, brak zapisu, haslo): skrypt zostaje, kasujemy tylko wynik. */
    static void wyczyscStatusAdb(Context c) {
        File d = katalogAdb(c);
        if (d == null) return;
        new File(d, AdbKopia.STATUS).delete();
        new File(d, AdbKopia.WYNIK + ".tmp").delete();
    }

    static void sprzatnijAdb(Context c) {
        File d = katalogAdb(c);
        if (d == null) return;
        new File(d, AdbKopia.WYNIK).delete();
        new File(d, AdbKopia.WYNIK + ".tmp").delete();
        new File(d, AdbKopia.STATUS).delete();
        new File(d, AdbKopia.SKRYPT).delete();
    }

    /**
     * Android pomija w kopii aplikacje w stanie "zatrzymana" (nigdy nieotwarta albo po "Wymus zatrzymanie").
     * Na Androidzie 15+ zdjac go moze tylko otwarcie aplikacji (dostawca KeyProvider jest chroniony uprawnieniem
     * Gameloftu, broadcast nie dociera) - sprawdzone 06.12 na Moto g32 (Android 16). Dlatego tylko wykrywamy.
     */
    static boolean zatrzymana(Context c) {
        try {
            return (c.getPackageManager().getApplicationInfo(Gra.PAKIET, 0).flags
                    & android.content.pm.ApplicationInfo.FLAG_STOPPED) != 0;
        } catch (Throwable t) {
            return false;
        }
    }

    interface Postep {
        void bajty(long n);
    }

    /** Czyta tar z kopii Androida; bierze apps/<pakiet>/f/<plik zapisu>; konczy przy danych zewnetrznych (ef). */
    static List<Object[]> czytajTar(InputStream in) throws Exception {
        return czytajTar(in, Gra.PAKIET);
    }

    /** pakiet podany wprost: AdbKopia (app_process) nie moze ruszac klasy Gra - jej Handler bez Loopera = ExceptionInInitializerError. */
    static List<Object[]> czytajTar(InputStream in, String pakiet) throws Exception {
        List<Object[]> w = new ArrayList<>();
        byte[] h = new byte[512];
        String nastepnaNazwa = null;
        long razem = 0;
        while (true) {
            try {
                czytajPelne(in, h);
            } catch (EOFException e) {
                break;
            }
            boolean zera = true;
            for (byte x : h) if (x != 0) { zera = false; break; }
            if (zera) break;
            String nazwa = cstr(h, 0, 100);
            if ("ustar".equals(cstr(h, 257, 5))) {
                String pref = cstr(h, 345, 155);
                if (pref.length() > 0) nazwa = pref + "/" + nazwa;
            }
            long rozmiar = Long.parseLong(cstr(h, 124, 12).trim().isEmpty() ? "0" : cstr(h, 124, 12).trim(), 8);
            char typ = (char) h[156];
            long dopelnienie = (512 - (rozmiar % 512)) % 512;
            if (typ == 'x' || typ == 'g') {   // rozszerzony naglowek PAX (dlugie nazwy)
                byte[] pax = new byte[(int) Math.min(rozmiar, 65536)];
                czytajPelne(in, pax);
                pomin(in, rozmiar - pax.length + dopelnienie);
                if (typ == 'x') {
                    for (String l : new String(pax, "UTF-8").split("\n")) {
                        int k = l.indexOf(" path=");
                        if (k >= 0) nastepnaNazwa = l.substring(k + 6);
                    }
                }
                continue;
            }
            if (nastepnaNazwa != null) {
                nazwa = nastepnaNazwa;
                nastepnaNazwa = null;
            }
            String przedrostek = "apps/" + pakiet + "/";
            if (nazwa.startsWith(przedrostek + "ef/") || nazwa.startsWith(przedrostek + "obb/")) break;  // dalej juz tylko pliki gry
            String plikF = nazwa.startsWith(przedrostek + "f/") ? nazwa.substring(przedrostek.length() + 2) : null;
            if (nazwa.equals(przedrostek + "db/gameloft_sharing") && rozmiar <= 4 * 1024 * 1024) {
                byte[] b = new byte[(int) rozmiar];
                czytajPelne(in, b);
                pomin(in, dopelnienie);
                w.add(new Object[]{BAZA, b});
                continue;
            }
            if (plikF != null && plikF.indexOf('/') < 0 && plikZapisu(plikF) && (typ == '0' || typ == 0) && rozmiar <= 4 * 1024 * 1024) {
                razem += rozmiar;
                if (razem > MAX) throw new Exception("too big");
                byte[] b = new byte[(int) rozmiar];
                czytajPelne(in, b);
                pomin(in, dopelnienie);
                w.add(new Object[]{plikF, b});
            } else {
                pomin(in, rozmiar + dopelnienie);
            }
        }
        return w;
    }

    private static String cstr(byte[] b, int od, int dl) {
        int k = od;
        while (k < od + dl && b[k] != 0) k++;
        try {
            return new String(b, od, k - od, "UTF-8");
        } catch (Exception e) {
            return "";
        }
    }

    // ------------------------------------------------------------ wspolne

    static void czytajPelne(InputStream in, byte[] b) throws Exception {
        int n = 0;
        while (n < b.length) {
            int r = in.read(b, n, b.length - n);
            if (r < 0) throw new EOFException();
            n += r;
        }
    }

    static void pomin(InputStream in, long ile) throws Exception {
        byte[] b = new byte[16384];
        while (ile > 0) {
            int r = in.read(b, 0, (int) Math.min(b.length, ile));
            if (r < 0) throw new EOFException();
            ile -= r;
        }
    }

    static int zapiszZip(Context c, List<Object[]> pliki, String zrodlo) throws Exception {
        boolean miasto = false;
        String glshare = null;
        for (Object[] o : pliki) {
            if (o[0].equals("US_TOWN.sav") || o[0].equals("udsf.sav")) miasto = true;
            if (o[0].equals(BAZA)) glshare = glshareJson(c, (byte[]) o[1]);
        }
        if (!miasto) throw new Exception("no save found (play the official game at least once)");
        File cel = plik(c);
        File tmp = new File(c.getFilesDir(), PLIK_ZIP + ".tmp");
        ZipOutputStream z = new ZipOutputStream(new FileOutputStream(tmp));
        String opis = "Cars: Fast as Lightning save (copied from the official game by Cars Client)\nformat=1\nsource=" + zrodlo
                + (Gra.wersja(c, Gra.P134) != null ? "\ngame=" + Gra.wersja(c, Gra.P134) : "") + "\nandroid=" + android.os.Build.VERSION.RELEASE
                + "\ndevice=" + Awaria.urzadzenie() + (Urzadzenie.nazwaTu(c) != null ? "\ndevice_name=" + Urzadzenie.nazwaTu(c) : "") + "\ndate=" + Raport.czas(System.currentTimeMillis()) + "\n";
        z.putNextEntry(new ZipEntry("cars_save_info.txt"));
        z.write(opis.getBytes("UTF-8"));
        z.closeEntry();
        if (glshare != null) {
            z.putNextEntry(new ZipEntry(GLSHARE_JSON));
            z.write(glshare.getBytes("UTF-8"));
            z.closeEntry();
        }
        int n = 0;
        for (Object[] o : pliki) {
            if (o[0].equals(BAZA)) continue;
            n++;
            z.putNextEntry(new ZipEntry((String) o[0]));
            z.write((byte[]) o[1]);
            z.closeEntry();
        }
        z.close();
        // te same dopisane dane co w ZIP-ie z naszej gry (poziom, paliwo, czas gry, pochodzenie); gdy sie nie uda - zostaje sam zapis
        try {
            java.io.RandomAccessFile r = new java.io.RandomAccessFile(tmp, "r");
            byte[] surowy = new byte[(int) r.length()];
            r.readFully(surowy);
            r.close();
            byte[] pelny = Pochodzenie.dopisz(c, surowy);
            if (pelny != surowy) {
                File tmp2 = new File(c.getFilesDir(), PLIK_ZIP + ".tmp2");
                FileOutputStream o = new FileOutputStream(tmp2);
                o.write(pelny);
                o.close();
                if (!tmp2.renameTo(tmp)) tmp2.delete();
            }
        } catch (Throwable ignored) {
        }
        if (cel.exists()) cel.delete();
        if (!tmp.renameTo(cel)) throw new Exception("rename");
        return n;
    }

    /** Kopia bazy gameloft_sharing -> tabela glshare jako JSON (null = nie da sie odczytac). */
    static String glshareJson(Context c, byte[] baza) {
        File f = new File(c.getCacheDir(), "glshare_tmp.db");
        android.database.sqlite.SQLiteDatabase d = null;
        android.database.Cursor k = null;
        try {
            FileOutputStream o = new FileOutputStream(f);
            o.write(baza);
            o.close();
            d = android.database.sqlite.SQLiteDatabase.openDatabase(f.getPath(), null,
                    android.database.sqlite.SQLiteDatabase.OPEN_READONLY | android.database.sqlite.SQLiteDatabase.NO_LOCALIZED_COLLATORS);
            k = d.rawQuery("select key, value from glshare", null);
            org.json.JSONObject j = new org.json.JSONObject();
            while (k.moveToNext()) j.put(k.getString(0), k.getString(1));
            return j.length() == 0 ? null : j.toString();
        } catch (Throwable t) {
            return null;
        } finally {
            if (k != null) k.close();
            if (d != null) d.close();
            f.delete();
            new File(f.getPath() + "-journal").delete();
        }
    }

    static String nazwaPliku(String przedrostek) {
        return przedrostek + new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US).format(new java.util.Date()) + ".zip";
    }

    /** Zlicza bajty dla paska postepu. */
    private static final class LicznikStream extends java.io.FilterInputStream {
        private final Postep postep;
        private long n = 0, ostatnio = 0;

        LicznikStream(InputStream in, Postep p) {
            super(in);
            postep = p;
        }

        private void dodaj(long k) {
            if (k <= 0) return;
            n += k;
            if (postep != null && n - ostatnio > 256 * 1024) {
                ostatnio = n;
                postep.bajty(n);
            }
        }

        @Override
        public int read() throws java.io.IOException {
            int z = super.read();
            if (z >= 0) dodaj(1);
            return z;
        }

        @Override
        public int read(byte[] b, int o, int l) throws java.io.IOException {
            int r = super.read(b, o, l);
            dodaj(r);
            return r;
        }
    }
}
