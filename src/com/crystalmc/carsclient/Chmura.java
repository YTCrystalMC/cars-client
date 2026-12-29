package com.crystalmc.carsclient;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * "Zapis w chmurze" (1.3, na razie tylko 1.3.4d; domyslnie wylaczone). Dwa osobne zapisy:
 * - TELEFON: jak zawsze (import, kopie, cheaty),
 * - CHMURA: jeden zapis dla wszystkich telefonow gracza. Zeby cos w nim zmienic: Pobierz na telefon -> zmiana -> Wyslij do chmury.
 * Gra czyta zawsze te same pliki; zapis, ktory akurat nie jest uzywany, czeka w files/chmura/<wersja>/telefon.zip albo chmura.zip.
 *
 * Pamietamy, ktory plik z chmury mamy (id, numer) i odcisk jego tresci. Ten sam plik w chmurze = nic nie pobieramy, inny = nowszy
 * zapis z innego telefonu. Gdy w miedzyczasie gralismy i tu, i tam - KONFLIKT (wybiera gracz, przegrany zapis zostaje na Dysku jako kopia z dopiskiem "grano w tym samym czasie").
 * Daty nie maja znaczenia (zegar telefonu bywa przestawiony). Wszystko tutaj wolac w tle.
 */
final class Chmura {
    static final String WERSJA = "1.3.4d";
    static final int BRAK = 0, TELEFON = 1, CHMURA = 2;          // ktorym zapisem gramy; BRAK = jeszcze nie wybrano
    static final int BEZ_ZMIAN = 0, WYSLANO = 1, POBRANO = 2, KONFLIKT = 3, PUSTA = 4, CZEKA = 5;
    private static final Object BLOKADA = new Object();

    /** Wynik synchronizacji; przy KONFLIKT oba zapisy. */
    static final class Wynik {
        int co;
        Dysk.Wpis chmura;
        byte[] tutaj;
    }

    /** Zanim gracz wybral, inne urzadzenie wyslalo nowszy zapis - okno trzeba pokazac od nowa. */
    static final class Zmienilo extends Exception {
        Zmienilo() {
            super("the cloud save has just changed");
        }
    }

    /** Gra jest na ekranie: jej zapisu nie da sie teraz wziac (da znac, gdy z niego zejdzie). */
    static final class NaEkranie extends Exception {
        NaEkranie() {
            super("game is on screen");
        }
    }

    /** Przerwanie przez "Pomin": po ustawieniu nic juz nie podmieni zapisu gry. */
    static final class Stop {
        boolean stop;
    }

    private Chmura() {}

    private static volatile Stop tlo;

    /** Dla synchronizacji przy otwartej aplikacji: start gry ja przerywa (przerwijTlo), wiec nic nie podmieni zapisu, gdy gra juz sie wczytuje. */
    static Stop stopTla() {
        return tlo = new Stop();
    }

    static void przerwijTlo() {
        Stop s = tlo;
        if (s == null) return;
        synchronized (s) {
            s.stop = true;
        }
    }

    private static SharedPreferences p(Context c) {
        return Dysk.prefs(c);
    }

    static boolean obsluguje(String pakiet) {
        return Gra.P134.equals(pakiet);
    }

    static boolean wlaczona(Context c, String pakiet) {
        return obsluguje(pakiet) && p(c).getBoolean("wl_" + pakiet, false);
    }

    static int tryb(Context c, String pakiet) {
        return wlaczona(c, pakiet) ? p(c).getInt("tryb_" + pakiet, BRAK) : TELEFON;
    }

    /** Chmura byla niedostepna i gracz wzial zapis telefonu: zapytaj znowu, gdy bedzie internet. */
    static boolean wroci(Context c, String pakiet) {
        return p(c).getBoolean("wroci_" + pakiet, false);
    }

    static void ustawWroci(Context c, String pakiet, boolean v) {
        p(c).edit().putBoolean("wroci_" + pakiet, v).commit();
    }

    static boolean jestCo(KopiaInfo k) {
        return k != null && k.poziom > 0;
    }

    /** Gramy zapisem z chmury: import, kopie i cheaty dotycza tylko zapisu telefonu. */
    static boolean aktywna(Context c, String pakiet) {
        return obsluguje(pakiet) && p(c).getInt("tryb_" + pakiet, BRAK) == CHMURA;
    }

    /** Wybor z okienka w grze (ChmuraDostawca) - odbiera go zaraz potem ChmuraStartActivity; wazny pol minuty. 0 = nie ma. */
    static void zadaj(Context c, int co) {
        p(c).edit().putInt("zadany", co).putLong("zadany_czas", System.currentTimeMillis()).commit();
    }

    static int zadany(Context c) {
        int co = Math.abs(System.currentTimeMillis() - p(c).getLong("zadany_czas", 0)) < 30000 ? p(c).getInt("zadany", 0) : 0;
        p(c).edit().remove("zadany").remove("zadany_czas").commit();
        return co;
    }

    /** Na ktorym urzadzeniu i kiedy powstal zapis z chmury, ktory jest tutaj. */
    static String urzadzenie(Context c, String pakiet) {
        return p(c).getString("urz_" + pakiet, "");
    }

    static long czas(Context c, String pakiet) {
        return p(c).getLong("czas_" + pakiet, 0);
    }

    static long ostatnio(Context c, String pakiet) {
        return p(c).getLong("ostatnio_" + pakiet, 0);
    }

    // ------------------------------------------------------------------ pliki

    private static File plik(Context c, boolean chmura) {
        File k = new File(c.getFilesDir(), "chmura/" + WERSJA);
        k.mkdirs();
        return new File(k, chmura ? "chmura.zip" : "telefon.zip");
    }

    private static byte[] czytaj(File f) {
        if (!f.isFile()) return null;
        try {
            byte[] b = new byte[(int) f.length()];
            FileInputStream in = new FileInputStream(f);
            Oficjalna.czytajPelne(in, b);
            in.close();
            return b;
        } catch (Throwable e) {
            return null;
        }
    }

    private static void zapisz(File f, byte[] b) throws Exception {
        File t = new File(f.getPath() + ".tmp");
        FileOutputStream o = new FileOutputStream(t);
        o.write(b);
        o.getFD().sync();
        o.close();
        if (!t.renameTo(f)) throw new Exception("rename " + f.getName());
    }

    /** Odcisk samego postepu (bez klucza, opisu i naszych licznikow czasu - te roznia sie miedzy telefonami). */
    static String odcisk(byte[] zip) throws Exception {
        TreeMap<String, byte[]> m = new TreeMap<>();
        for (Map.Entry<String, byte[]> e : ZapisDla130.rozpakuj(zip).entrySet()) {
            String n = ZapisDla130.nazwa(e.getKey());
            if (Oficjalna.plikZapisu(n) && !n.startsWith("cfal_")) m.put(n, e.getValue());
        }
        MessageDigest d = MessageDigest.getInstance("SHA-256");
        for (Map.Entry<String, byte[]> e : m.entrySet()) {
            d.update((e.getKey() + "\n" + e.getValue().length + "\n").getBytes("UTF-8"));
            d.update(e.getValue());
        }
        StringBuilder s = new StringBuilder();
        for (byte b : d.digest()) s.append(String.format("%02x", b & 0xFF));
        return s.substring(0, 32);
    }

    // ------------------------------------------------------------------ gra

    /** Gracz wybral zapis w oknie startowym: gra uruchomi sie od nowa, wiec wolno ja zamknac. */
    static volatile boolean wolnoZamknac = false;

    /** Obecny zapis w grze bez zamykania jej; null = gra nie ma jeszcze zapisu. */
    private static byte[] zGry(Context c, String pakiet) throws Exception {
        Bundle b = Gra.wywolaj(c, pakiet, "eksport_tlo", null);
        // okno otwarte z opcji gry: gra potrzebuje chwili, zeby zejsc z ekranu i zapisac
        for (int i = 0; i < (wolnoZamknac ? 6 : 12) && b != null && !b.getBoolean("ok") && String.valueOf(b.getString("blad")).contains("on screen"); i++) {
            Thread.sleep(400);
            b = Gra.wywolaj(c, pakiet, "eksport_tlo", null);
        }
        // 29.12: Android 5 dalej zglasza gre jako widoczna, choc nad nia jest nasze okno; i tak zaraz ja zamykamy, wiec zamykamy teraz (zapis juz jest na dysku)
        if (b != null && !b.getBoolean("ok") && wolnoZamknac && String.valueOf(b.getString("blad")).contains("on screen")) b = Gra.wywolaj(c, pakiet, "eksport", null);
        if (b != null && !b.getBoolean("ok") && String.valueOf(b.getString("blad")).contains("on screen")) throw new NaEkranie();
        if (b == null || !b.getBoolean("ok")) throw new Exception("game: " + (b == null ? Gra.ostatniBlad : b.getString("blad")));
        byte[] zip = b.getByteArray("zip");
        if (zip == null) throw new Exception("game too old");
        return Oficjalna.sprawdzZip(zip) < 0 ? null : zip;
    }

    private static void doGry(Context c, String pakiet, byte[] zip, boolean kopia) throws Exception {
        Bundle d = new Bundle();
        d.putByteArray("zip", zip);
        d.putBoolean("chmura", true);
        d.putBoolean("bez_kopii", !kopia);
        Bundle b = Gra.wywolaj(c, pakiet, "import", d);
        if (b == null || !b.getBoolean("ok")) throw new Exception("game: " + (b == null ? Gra.ostatniBlad : b.getString("blad")));
    }

    /** Liczby zapisu, ktorym gra teraz gra - takze gdy jest na ekranie; null = nie ma albo nie da sie odczytac. */
    static KopiaInfo teraz(Context c, String pakiet) {
        try {
            Bundle b = Gra.wywolaj(c, pakiet, "statystyki", null);
            byte[] u = Statystyki.odszyfruj(b.getByteArray("udsf"), Statystyki.klucz(b.getString("klucz")));
            int[] w = Statystyki.liczby(u);
            KopiaInfo k = new KopiaInfo();
            k.poziom = w[0];
            k.monety = w[1];
            k.diamenty = w[2];
            k.cheaty = Odblokuj.oznaczony(u);
            return k;
        } catch (Throwable e) {
            return null;
        }
    }

    /** Zapis, ktory akurat czeka obok (telefon albo chmura); null = nie ma. */
    static KopiaInfo odlozony(Context c, boolean chmura) {
        byte[] z = czytaj(plik(c, chmura));
        return z == null ? null : KopiaInfo.odczytaj(z);
    }

    /** Czy gra ma przed startem pytac Cars Client. */
    private static void powiedzGrze(Context c, String pakiet) {
        Bundle d = new Bundle();
        d.putInt("tryb", Gra.tryb);
        d.putInt("wysokosc", Gra.wysokosc);
        d.putBoolean("tylko_chmura", true);
        d.putInt("chmura", wlaczona(c, pakiet) && (tryb(c, pakiet) != TELEFON || wroci(c, pakiet)) ? 1 : 0);
        Gra.wywolaj(c, pakiet, "zapisz", d);
    }

    /** Czy jest odlozony zapis telefonu (gdy gramy chmura). */
    static boolean jestTelefon(Context c, String pakiet) {
        return !aktywna(c, pakiet) || plik(c, false).isFile();
    }

    static byte[] zapisTelefonu(Context c, String pakiet) throws Exception {
        return aktywna(c, pakiet) ? czytaj(plik(c, false)) : zGry(c, pakiet);
    }

    /** Zapis chmury, ktory jest na tym telefonie (moze byc nowszy niz w chmurze, gdy gralismy bez internetu). */
    static byte[] zapisChmury(Context c, String pakiet) throws Exception {
        return aktywna(c, pakiet) ? zGry(c, pakiet) : czytaj(plik(c, true));
    }

    private static void zapamietaj(Context c, String pakiet, Dysk.Wpis w, String odcisk) {
        p(c).edit().putString("id_" + pakiet, w.id).putLong("nr_" + pakiet, w.nr).putLong("czas_" + pakiet, w.czas).putString("urz_" + pakiet, w.urz).putString("odcisk_" + pakiet, odcisk)
                .putLong("ostatnio_" + pakiet, System.currentTimeMillis()).remove("naraz_" + pakiet).commit();
    }

    /**
     * Grano na dwoch urzadzeniach naraz, a w chmurze jest juz zapis z drugiego: ten stad od razu idzie na Dysk jako kopia
     * z dopiskiem (gracz wybierze przy starcie gry). false = gracz nie chce kopii na Dysku (0).
     */
    private static boolean kopiaNaraz(Context c, String pakiet, byte[] zip, long nrChmury) throws Exception {
        String o = odcisk(zip);
        for (Dysk.Wpis w : Dysk.lista(c, WERSJA)) if (w.naraz && o.equals(w.odcisk)) return true;
        if (Dysk.ileKopii(c, WERSJA) == 0) return false;
        Dysk.Wpis w = Dysk.wyslij(c, WERSJA, Math.max(1, nrChmury - 1), zip, o, true);
        String stara = p(c).getString("naraz_" + pakiet, null);
        p(c).edit().putString("naraz_" + pakiet, w.id).commit();
        DziennikChmury.dopisz(c, "played at the same time: save from this device kept as a copy on Drive, " + krotko(w));
        if (stara != null) usunCicho(c, stara);      // wczesniejszy etap tej samej gry
        return true;
    }

    private static void usunCicho(Context c, String id) {
        try {
            Dysk.usun(c, id);
        } catch (Exception ignored) {      // gracz sam ja usunal
        }
    }

    /** Postep z chmury, ktory zaraz by przepadl: do kategorii "Kopie chmury", takze gdy jest wylaczona. */
    private static void odloz(Context c, String pakiet, byte[] zip) throws Exception {
        if (zip != null) Kategorie.dodaj(c, Kategorie.CHMURA, pakiet, zip, true);
    }

    // ------------------------------------------------------------------ czynnosci gracza

    /** Wlaczenie / wylaczenie. Wylaczenie w trakcie gry zapisem chmury wraca do zapisu telefonu. */
    static void wlacz(Context c, String pakiet, boolean wl) throws Exception {
        DziennikChmury.dopisz(c, "cloud save turned " + (wl ? "on" : "off"));
        synchronized (BLOKADA) {
            if (!wl && aktywna(c, pakiet) && plik(c, false).isFile()) przelacz(c, pakiet, TELEFON);
            SharedPreferences.Editor e = p(c).edit().putBoolean("wl_" + pakiet, wl);
            if (!wl) e.remove("tryb_" + pakiet).remove("wroci_" + pakiet);
            e.commit();
            powiedzGrze(c, pakiet);
        }
    }

    /** Zmienia zapis, ktorym gramy. Dotychczasowy odkladamy obok, nic nie ginie. */
    static void przelacz(Context c, String pakiet, int naCo) throws Exception {
        synchronized (BLOKADA) {
            int teraz = p(c).getInt("tryb_" + pakiet, BRAK);
            boolean zChmury = teraz == CHMURA;
            if (naCo == TELEFON && zChmury || naCo == CHMURA && !zChmury) {
                byte[] nowy = czytaj(plik(c, naCo == CHMURA)), stary = zGry(c, pakiet);
                if (nowy == null) throw new Exception(naCo == CHMURA ? "no cloud save here" : "no phone save");
                if (stary != null) zapisz(plik(c, zChmury), stary);
                doGry(c, pakiet, nowy, false);
            }
            SharedPreferences.Editor e = p(c).edit().putInt("tryb_" + pakiet, naCo);
            if (naCo == CHMURA) e.remove("wroci_" + pakiet);
            e.commit();
            powiedzGrze(c, pakiet);
            if (teraz != naCo) DziennikChmury.dopisz(c, "playing with: " + (naCo == CHMURA ? "cloud save" : "device save"));
            if (zChmury && naCo == TELEFON) ChmuraPraca.zaplanuj(c);      // ostatni postep z chmury, jesli jeszcze nie wyslany
        }
    }

    /** Wybor gracza w Cars Client: najpierw synchronizacja (konflikt pokaze okno przy starcie gry), potem zmiana. PUSTA = nie ma czego wybrac. */
    static int uzyj(Context c, String pakiet, int co) throws Exception {
        int w = BEZ_ZMIAN;
        if (co == CHMURA) {
            try {
                w = synchronizuj(c, pakiet, null).co;
            } catch (java.io.IOException e) {     // pelne konto, offline, konto rozlaczone: wysle sie pozniej, a grac ostatnia kopia mozna
                if (zapisChmury(c, pakiet) == null) throw e;
            }
            if (w == PUSTA) return w;
        } else if (aktywna(c, pakiet)) {
            try {
                synchronizuj(c, pakiet, null, true);
            } catch (Exception ignored) {         // bez internetu: wysle sie pozniej
            }
        }
        przelacz(c, pakiet, co);
        return w;
    }

    /** "Utworz kopie teraz" z chmury: najnowszy zapis, a gdy tu jest niewyslany postep albo nie ma polaczenia - ten z urzadzenia. null = nie ma zadnego. */
    static byte[] doKopii(Context c, String pakiet) throws Exception {
        byte[] tu = zapisChmury(c, pakiet);
        try {
            Dysk.Wpis n = tu != null && zmieniony(c, pakiet, tu) ? null : najnowszy(c);
            if (n != null && (tu == null || nowszy(c, pakiet, n))) return Dysk.pobierz(c, n.id);
        } catch (java.io.IOException e) {
            if (tu == null) throw e;
        }
        return tu;
    }

    /** Czy w chmurze jest zapis, ktorego to urzadzenie jeszcze nie ma. */
    static boolean jestNowszy(Context c, String pakiet) throws Exception {
        return nowszy(c, pakiet, najnowszy(c));
    }

    static boolean nowszy(Context c, String pakiet, Dysk.Wpis n) {
        return n != null && !n.id.equals(p(c).getString("id_" + pakiet, "")) && !starszy(c, pakiet, n) && !n.odcisk.equals(p(c).getString("odcisk_" + pakiet, "-"));
    }

    /** "Wyslij do chmury": zapis telefonu staje sie zapisem w chmurze (poprzednie zostaja na Dysku). */
    static void wyslijTelefon(Context c, String pakiet) throws Exception {
        synchronized (BLOKADA) {
            byte[] zip = zapisTelefonu(c, pakiet);
            if (zip == null) throw new Exception("no phone save");
            naChmure(c, pakiet, zip);
        }
    }

    /** Podany zapis (z telefonu, z pliku ZIP albo starsza kopia) staje sie zapisem w chmurze. */
    static void naChmure(Context c, String pakiet, byte[] zip) throws Exception {
        synchronized (BLOKADA) {
            List<Dysk.Wpis> l = Dysk.lista(c, WERSJA);
            if (l.isEmpty()) Dysk.foldery(c);
            // niewyslany postep z chmury, ktory zaraz zastapimy
            byte[] stary = zapisChmury(c, pakiet);
            if (stary != null && zmieniony(c, pakiet, stary)) odloz(c, pakiet, stary);
            String o = odcisk(zip);
            Dysk.Wpis w = Dysk.wyslij(c, WERSJA, (l.isEmpty() ? 0 : l.get(0).nr) + 1, zip, o);
            zapisz(plik(c, true), zip);
            if (aktywna(c, pakiet)) doGry(c, pakiet, zip, false);
            zapamietaj(c, pakiet, w, o);
            DziennikChmury.dopisz(c, "sent by the player: " + krotko(w));
        }
    }

    private static String krotko(Dysk.Wpis w) {
        return w == null ? "-" : "no. " + w.nr + ", level " + w.info.poziom + ", coins " + w.info.monety + ", " + w.urz;
    }

    /** Do raportu: ktory zapis z chmury jest tutaj i czy cos czeka na wyslanie. */
    static String opis(Context c, String pakiet) {
        String zm;
        try {
            byte[] tu = zapisChmury(c, pakiet);
            zm = tu == null ? "no cloud save here" : zmieniony(c, pakiet, tu) ? "NOT SENT YET" : "all sent";
        } catch (Throwable e) {
            zm = "could not read (" + DziennikChmury.blad(e) + ")";
        }
        long o = ostatnio(c, pakiet);
        int m = Miejsce.poziom(c);
        return "space on the Google account: " + (m == Miejsce.PELNO ? "FULL" : m == Miejsce.MALO ? "low" : Dysk.wolne(c) < 0 ? "?" : "enough") + ", on this device: no. " + p(c).getLong("nr_" + pakiet, 0) + ", progress: " + zm + ", last sync: " + (o == 0 ? "never" : Raport.czas(o))
                + ", device save kept aside: " + (aktywna(c, pakiet) ? plik(c, false).isFile() ? "yes" : "NO" : "in use");
    }

    /** Starsza kopia z Dysku znow jest obecnym zapisem w chmurze (dotychczasowy zostaje jako kopia). */
    static void przywroc(Context c, String pakiet, Dysk.Wpis w) throws Exception {
        byte[] zip = Dysk.pobierz(c, w.id);
        if (Oficjalna.sprawdzZip(zip) < 0 || w.odcisk.length() > 0 && !odcisk(zip).equals(w.odcisk)) throw new Exception("damaged cloud save");
        naChmure(c, pakiet, zip);
    }

    /**
     * Przed przejsciem na inne konto Google: niewyslany postep idzie na Dysk starego konta (albo do kopii chmury, gdy sie nie da),
     * gra wraca do zapisu telefonu, a kopia chmury starego konta znika z telefonu.
     */
    static void pozegnajKonto(Context c, String pakiet) throws Exception {
        synchronized (BLOKADA) {
            byte[] tu = zapisChmury(c, pakiet);
            if (tu != null && zmieniony(c, pakiet, tu)) {
                boolean wyslany = false;
                try {
                    int co = synchronizuj(c, pakiet, null, true).co;
                    wyslany = co == WYSLANO || co == BEZ_ZMIAN;
                } catch (Exception ignored) {      // bez internetu, stare konto usuniete z telefonu
                }
                if (!wyslany) odloz(c, pakiet, tu);
            }
            if (aktywna(c, pakiet)) {
                if (plik(c, false).isFile()) przelacz(c, pakiet, TELEFON);
                else p(c).edit().putInt("tryb_" + pakiet, TELEFON).commit();      // telefon nie mial swojego zapisu: zostaje ten
            }
            plik(c, true).delete();
            p(c).edit().remove("id_" + pakiet).remove("nr_" + pakiet).remove("czas_" + pakiet).remove("urz_" + pakiet).remove("odcisk_" + pakiet).remove("ostatnio_" + pakiet).remove("naraz_" + pakiet).commit();
        }
    }

    /** "Pobierz na telefon": zapis z chmury zastepuje zapis telefonu (stary idzie do Moich kopii). */
    static void pobierzNaTelefon(Context c, String pakiet) throws Exception {
        synchronized (BLOKADA) {
            Wynik w = synchronizuj(c, pakiet, null);
            if (w.co == PUSTA) throw new Exception("cloud is empty");
            byte[] zip = w.co == KONFLIKT ? Dysk.pobierz(c, w.chmura.id) : zapisChmury(c, pakiet), stary = zapisTelefonu(c, pakiet);
            if (zip == null) throw new Exception("no cloud save");
            if (stary != null && !odcisk(stary).equals(odcisk(zip))) KopieActivity.zapiszMoja(KopieActivity.katalog(c, pakiet), stary, Teksty.t(Gra.jezyk, "cl_phone"));
            if (aktywna(c, pakiet)) zapisz(plik(c, false), zip);
            else doGry(c, pakiet, zip, false);
        }
    }

    // ------------------------------------------------------------------ synchronizacja

    private static boolean zmieniony(Context c, String pakiet, byte[] zip) throws Exception {
        return !odcisk(zip).equals(p(c).getString("odcisk_" + pakiet, ""));
    }

    /** Najnowszy zapis w chmurze albo null, gdy chmura pusta. */
    static Dysk.Wpis najnowszy(Context c) throws Exception {
        List<Dysk.Wpis> l = Dysk.lista(c, WERSJA);
        return l.isEmpty() ? null : l.get(0);
    }

    /**
     * Porownuje zapis chmury na telefonie z Dyskiem: wysyla nowszy stad, pobiera nowszy stamtad.
     * stop == null: wolno podmienic zapis (gra nie dziala); w tle (ChmuraPraca) tylkoWyslij.
     */
    static Wynik synchronizuj(Context c, String pakiet, Stop stop) throws Exception {
        return synchronizuj(c, pakiet, stop, false);
    }

    static Wynik synchronizuj(Context c, String pakiet, Stop stop, boolean tylkoWyslij) throws Exception {
        long od = android.os.SystemClock.elapsedRealtime();
        String co = tylkoWyslij ? "send: " : "sync: ";
        try {
            Wynik w = synchronizuj0(c, pakiet, stop, tylkoWyslij);
            String[] nazwy = {"no changes", "sent", "downloaded", "CONFLICT (played on two devices)", "cloud is empty", "newer save in the cloud, waits for the start of the game"};
            DziennikChmury.dopisz(c, co + nazwy[w.co] + ", " + krotko(w.chmura) + ", " + (android.os.SystemClock.elapsedRealtime() - od) + " ms");
            return w;
        } catch (NaEkranie e) {      // to nie blad: gracz juz gra, gra sama da znac, gdy z niej wyjdzie
            DziennikChmury.dopisz(c, co + "postponed, the game is on screen (it will be sent after the game)");
            throw e;
        } catch (Exception e) {
            DziennikChmury.dopisz(c, co + "FAILED after " + (android.os.SystemClock.elapsedRealtime() - od) + " ms, " + DziennikChmury.blad(e));
            throw e;
        }
    }

    private static Wynik synchronizuj0(Context c, String pakiet, Stop stop, boolean tylkoWyslij) throws Exception {
        synchronized (BLOKADA) {
            Wynik w = new Wynik();
            if (p(c).getLong("udawane", -1) == 0) throw new Dysk.Pelno();      // proba z menu Debug
            byte[] tu = zapisChmury(c, pakiet);
            Dysk.Wpis n = w.chmura = najnowszy(c);
            boolean zm = tu != null && zmieniony(c, pakiet, tu);
            long nr = p(c).getLong("nr_" + pakiet, 0);
            boolean starszy = n != null && starszy(c, pakiet, n);
            // n.nr < nr: gracz skasowal nowsze pliki na Dysku - na telefonie jest nowszy; chyba ze plik powstal pozniej niz nasz ostatni
            // (Dysk wyczyszczony, a inne urzadzenie wyslalo swoj zapis z numerem od 1) - wtedy to zapis z innego urzadzenia
            if (n == null && tu == null) {
                w.co = PUSTA;
            } else if (tu != null && (n == null || starszy || n.id.equals(p(c).getString("id_" + pakiet, "")))) {
                if (n == null || starszy || zm) {
                    if (n == null) Dysk.foldery(c);
                    String o = odcisk(tu);
                    Dysk.Wpis m = w.chmura = Dysk.wyslij(c, WERSJA, Math.max(nr, n == null ? 0 : n.nr) + 1, tu, o);
                    if (m.szybszy != null && !m.szybszy.odcisk.equals(o)) {      // dwa urzadzenia wyslaly w tej samej chwili: pierwszy zostaje, ten jest kopia
                        Dysk.oznaczNaraz(c, m.id);
                        p(c).edit().putString("naraz_" + pakiet, m.id).commit();
                        w.chmura = m.szybszy;
                        w.co = KONFLIKT;
                        w.tutaj = tu;
                        return w;
                    }
                    zapisz(plik(c, true), tu);
                    zapamietaj(c, pakiet, w.chmura, o);
                    w.co = WYSLANO;
                } else {
                    zapamietaj(c, pakiet, n, n.odcisk);      // to samo co na telefonie: nic nie pobieramy
                    w.co = BEZ_ZMIAN;
                }
            } else if (tu != null && odcisk(tu).equals(n.odcisk)) {
                zapamietaj(c, pakiet, n, n.odcisk);          // inny plik, ale ta sama tresc
                w.co = BEZ_ZMIAN;
            } else if (tu != null && zm) {
                w.co = KONFLIKT;
                w.tutaj = tu;
                if (tylkoWyslij) kopiaNaraz(c, pakiet, tu, n.nr);
            } else if (tylkoWyslij) {
                w.co = CZEKA;
            } else {
                wez(c, pakiet, n, stop);
                w.co = POBRANO;
            }
            return w;
        }
    }

    private static boolean starszy(Context c, String pakiet, Dysk.Wpis n) {
        return n.nr < p(c).getLong("nr_" + pakiet, 0) && n.czas <= p(c).getLong("czas_" + pakiet, Long.MAX_VALUE);
    }

    private static void wez(Context c, String pakiet, Dysk.Wpis n, Stop stop) throws Exception {
        byte[] zip = Dysk.pobierz(c, n.id);
        String o = odcisk(zip);
        if (Oficjalna.sprawdzZip(zip) < 0 || n.odcisk.length() > 0 && !o.equals(n.odcisk)) throw new Exception("damaged cloud save");
        if (stop == null) stop = new Stop();
        synchronized (stop) {
            if (stop.stop) throw new Exception("skipped");
            try {
                byte[] stary = zapisChmury(c, pakiet);
                if (stary != null) Kategorie.dodaj(c, Kategorie.CHMURA, pakiet, stary, false);
            } catch (NaEkranie e) {
                throw e;
            } catch (Exception e) {      // kopia nie moze zatrzymac nowszego zapisu
                DziennikChmury.dopisz(c, "automatic cloud copy failed, " + DziennikChmury.blad(e));
            }
            if (aktywna(c, pakiet)) doGry(c, pakiet, zip, false);
            zapisz(plik(c, true), zip);
            zapamietaj(c, pakiet, n, o);
        }
    }

    /** Decyzja gracza przy KONFLIKT; niewybrany zapis zostaje na Dysku jako kopia z dopiskiem (gdy sie nie da - w kopiach chmury). */
    static void rozstrzygnij(Context c, String pakiet, Wynik k, boolean zostajeTutejszy) throws Exception {
        synchronized (BLOKADA) {
            Dysk.Wpis teraz = najnowszy(c);
            if (teraz != null && !teraz.id.equals(k.chmura.id)) {
                DziennikChmury.dopisz(c, "cloud changed before the choice: " + krotko(teraz));
                throw new Zmienilo();
            }
            if (zostajeTutejszy) {
                String o = odcisk(k.tutaj);
                Dysk.Wpis w = Dysk.wyslij(c, WERSJA, k.chmura.nr + 1, k.tutaj, o);
                zapisz(plik(c, true), k.tutaj);
                String kopia = p(c).getString("naraz_" + pakiet, null);
                zapamietaj(c, pakiet, w, o);
                if (kopia != null) usunCicho(c, kopia);      // ten sam zapis jest juz obecnym
                try {
                    Dysk.oznaczNaraz(c, k.chmura.id);
                } catch (Exception e) {
                    DziennikChmury.dopisz(c, "could not mark the other save, " + DziennikChmury.blad(e));
                }
            } else {
                boolean naDysku = false;
                try {
                    naDysku = kopiaNaraz(c, pakiet, k.tutaj, k.chmura.nr);
                } catch (Exception e) {
                    DziennikChmury.dopisz(c, "copy on Drive failed, kept in Cars Client, " + DziennikChmury.blad(e));
                }
                if (!naDysku) odloz(c, pakiet, k.tutaj);
                wez(c, pakiet, k.chmura, null);
            }
            DziennikChmury.dopisz(c, "conflict solved: kept " + (zostajeTutejszy ? "this device" : "cloud") + ", other was " + krotko(k.chmura));
        }
    }

    static String kiedy(long ms) {
        return kiedy(ms, Gra.jezyk != null ? Gra.jezyk : "en");
    }

    static String kiedy(long ms, String jezyk) {
        if (ms > 0 && jezyk.equals("ar"))      // inaczej data i godzina sklejaja sie
            return java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM, Locale.forLanguageTag(jezyk)).format(new java.util.Date(ms)) + "\u200F، \u200F"
                    + java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT, Locale.forLanguageTag(jezyk)).format(new java.util.Date(ms));
        return ms <= 0 ? "" : java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT,
                Locale.forLanguageTag(jezyk)).format(new java.util.Date(ms));
    }

    /** "Nokia 8 Sirocco · 25 gru 2026, 20:15" */
    static String skad(Dysk.Wpis n, String jezyk) {
        return skad(n.urz, n.czas, jezyk);
    }

    static String skad(String urz, long czas, String jezyk) {
        if ("ar".equals(jezyk)) return "\u200F" + (urz.length() > 0 ? urz + "\u200F · " : "") + kiedy(czas, jezyk);      // pismo od prawej: nazwa i data nie mieszaja sie
        return (urz.length() > 0 ? urz + " · " : "") + kiedy(czas, jezyk);
    }
}
