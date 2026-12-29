package com.crystalmc.carsclient;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * LATKA 10b: kopia zapisu oficjalnej gry z komputera (ADB) - dla telefonow bez roota i bez Shizuku
 * (np. Android 5/6, gdzie Shizuku nie dziala).
 *
 * Uruchamiane przez skrypt cars.sh, ktory Cars Client zapisuje w swoim folderze na pamieci telefonu:
 *   adb shell sh /sdcard/Android/data/com.crystalmc.carsclient/files/cars.sh
 * Skrypt startuje te klase przez app_process z uprawnieniami powloki ADB (uid shell - jak Shizuku),
 * a ona robi "bu backup" gry (jak adb backup), wyciaga z kopii tylko pliki zapisu + baze gameloft_sharing
 * i zapisuje je jako adb_kopia.zip obok skryptu. Postep w adb_status.txt - Cars Client go obserwuje.
 *
 * Bez Context (to nie jest aplikacja) - tylko klasy niezalezne od Androida UI.
 */
public final class AdbKopia {
    static final String SKRYPT = "cars.sh";
    static final String WYNIK = "adb_kopia.zip";
    static final String STATUS = "adb_status.txt";
    /** Gra Gameloftu (zawsze 1.3.4d). Stala wkompilowana - bez ladowania klasy Gra (Handler bez Loopera wywraca app_process). */
    private static final String OFICJALNA = Gra.P134;

    private AdbKopia() {}

    public static void main(String[] a) {
        File d = new File(a.length > 0 ? a[0] : "/sdcard/Android/data/com.crystalmc.carsclient/files");
        int kod = 1;
        Process p = null;
        try {
            new File(d, WYNIK).delete();
            status(d, "start");
            System.out.println("Cars Client: copying the save of the official Cars: Fast as Lightning...");
            System.out.println("Look at the phone: leave the password empty and tap \"Back up my data\".");
            p = Runtime.getRuntime().exec(new String[]{"bu", "backup", "-noapk", "-noobb", "-noshared", OFICJALNA});
            try {
                p.getOutputStream().close();
            } catch (Throwable ignored) {
            }
            status(d, "backup");
            InputStream s = new BufferedInputStream(p.getInputStream(), 65536);
            String naglowek = Oficjalna.linia(s);
            if (naglowek == null || !naglowek.equals("ANDROID BACKUP")) throw new Exception(Oficjalna.BLAD_ANULOWANO);
            Oficjalna.linia(s);                                    // wersja
            boolean kompresja = "1".equals(Oficjalna.linia(s));
            String szyfr = Oficjalna.linia(s);
            if (szyfr == null || !szyfr.equalsIgnoreCase("none")) throw new Exception("encrypted");
            List<Object[]> pliki = Oficjalna.czytajTar(kompresja ? new InflaterInputStream(s) : s, OFICJALNA);
            int n = 0;
            for (Object[] o : pliki) {
                if (!o[0].equals(Oficjalna.BAZA)) n++;
            }
            if (!Oficjalna.maZapis(pliki)) throw new Exception(Oficjalna.BLAD_BRAK_ZAPISU);
            File tmp = new File(d, WYNIK + ".tmp");
            ZipOutputStream z = new ZipOutputStream(new FileOutputStream(tmp));
            for (Object[] o : pliki) {
                z.putNextEntry(new ZipEntry((String) o[0]));
                z.write((byte[]) o[1]);
                z.closeEntry();
            }
            z.close();
            File cel = new File(d, WYNIK);
            if (!tmp.renameTo(cel)) throw new Exception("cannot write " + cel);
            status(d, "ok " + n);
            System.out.println("OK - " + n + " save files copied. Go back to Cars Client on the phone.");
            kod = 0;
        } catch (Throwable t) {
            String m = t.getMessage() != null ? t.getMessage() : t.toString();
            status(d, "error " + m);   // kody cancelled / nosave / encrypted - Cars Client pokazuje tekst w jezyku telefonu
            if (m.equals(Oficjalna.BLAD_ANULOWANO)) m = "cancelled on the phone - nothing was copied. Run the same command again and tap \"Back up my data\".";
            else if (m.equals(Oficjalna.BLAD_BRAK_ZAPISU)) m = "no save in the backup - open the official game, play a moment, close it and run the same command again.";
            else if (m.equals("encrypted")) m = "the backup is encrypted - remove the desktop backup password (Developer options) and run the same command again.";
            System.out.println("ERROR: " + m);
        } finally {
            if (p != null) p.destroy();   // reszta kopii (pliki gry ~850 MB) nie jest potrzebna
        }
        System.exit(kod);
    }

    private static void status(File d, String s) {
        try {
            FileOutputStream o = new FileOutputStream(new File(d, STATUS));
            o.write((s + "\n").getBytes("UTF-8"));
            o.close();
        } catch (Throwable ignored) {
        }
    }

    /** Skrypt dla "adb shell sh .../cars.sh" (sciezka APK zmienia sie po aktualizacji - zapisujemy go za kazdym razem). */
    static String skrypt(String apk) {
        return "# Cars Client by YTCrystalMC - copy the save of the official Cars: Fast as Lightning (Gameloft)\n"
                + "# Run from a computer:  adb shell sh /sdcard/Android/data/com.crystalmc.carsclient/files/cars.sh\n"
                + "D=\"${0%/*}\"\n"
                + "[ \"$D\" = \"$0\" ] && D=.\n"
                + "CLASSPATH=\"" + apk + "\" exec app_process /system/bin " + AdbKopia.class.getName() + " \"$D\"\n";
    }
}
