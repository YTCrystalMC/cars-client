package com.crystalmc.carsclient;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

/**
 * Ustawienia aplikacji + komunikacja z gra (dostawca CfalDostawca w grze, chroniony podpisem).
 * Od gry z LATKA 10 dostawca dziala w osobnym procesie ":cfal" (nie uruchamia gry).
 * Gdy system blokuje dostawce (np. VPhoneGaga - IntentFirewall), budzimy go niewidocznym oknem CfalMost,
 * a ustawienia i tak trafiaja do gry przy "Zastosuj i graj" (extras).
 */
final class Gra {
    /** Gra 1.3.4d i oficjalne wersje (wspolny pakiet) oraz 1.1.0g YTCrystalMC (osobny pakiet - mozna miec obie naraz). */
    static final String P134 = "com.gameloft.android.ANMP.GloftCAHM", P110 = "com.gameloft.android.ANMP.GloftC110";
    static final String W110 = "1.1.0g";
    static final String P130 = "com.gameloft.android.ANMP.GloftC130", W130 = "1.3.0v";
    static final String P122 = "com.gameloft.android.ANMP.GloftC122", W122 = "1.2.2b";
    static final String P101 = "com.gameloft.android.ANMP.GloftC101", W101 = "1.0.1g";
    /** Wersje YTCrystalMC z wlasnym pakietem (mozna je miec obok 1.3.4d). */
    static final String[] OSOBNE_W = {W101, W110, W122, W130}, OSOBNE_P = {P101, P110, P122, P130};

    /** Pakiet osobnej wersji (1.1.0g, 1.3.0v) albo null. */
    static String pakietOsobny(String wersja) {
        for (int i = 0; i < OSOBNE_W.length; i++) if (OSOBNE_W[i].equals(wersja)) return OSOBNE_P[i];
        return null;
    }

    /** Wersja dla osobnego pakietu albo null (1.3.4d / oficjalne). */
    static String wersjaOsobna(String pakiet) {
        for (int i = 0; i < OSOBNE_P.length; i++) if (OSOBNE_P[i].equals(pakiet)) return OSOBNE_W[i];
        return null;
    }

    /** Pakiety naszych gier (z dostawca), od najnowszej. */
    static String[] naszePakiety() {
        return new String[]{P134, P130, P122, P110, P101};
    }
    /** Pakiet, na ktorym teraz pracuje aplikacja (zalezy od wersji wybranej na karcie Start) - ustawia go ustawPakiet(). */
    static volatile String PAKIET = P134;
    static volatile String AUTORYTET = P134 + ".cfal";
    static final String UPRAWNIENIE = "com.crystalmc.carsclient.permission.USTAWIENIA";
    private static volatile Uri URI = Uri.parse("content://" + AUTORYTET);
    /** Stan gry na telefonie. */
    static final int OK = 0, BRAK_GRY = 1, BRAK_DOSTEPU = 2, OFICJALNA = 3, BEZ_UPRAWNIENIA = 4, STARA = 5;

    static int tryb = 0;       // 0 = Classic 16:9, 1 = Full screen
    static int wysokosc = 0;   // 0 = natywna
    static int motyw = 0;      // motyw miasta: 0 zwykly, 1 swieta, 2 chinski, 3 mieszany, 4 snieg, 5 noc
    static final int MOTYW_AUTO = 9;
    static int motywAuto = -1;       // motyw, ktory automat wybralby teraz; -1 = gra nie ma automatu
    static boolean motywAutoNoc = false;
    static int motywyIle = 6;        // ile motywow zna gra (6 = starsze, bez topniejacego sniegu)
    static boolean motywy = false;   // gra ma w sobie motywy (mowi dostawca)
    static int grafika = 0;          // 19.12: 0 normalna, 1 wydajnosc (GameOptions.json gry)
    static boolean auta = false, autaJest = false;   // 28.12: "Wszystkie auta w miescie" w trybie Wydajnosc
    static boolean grafikaJest = false;  // gra obsluguje tryb grafiki (mowi dostawca)
    static boolean ekranZegarka = true;  // gra zna tryb obrazu na zegarku (mowi dostawca); do odpowiedzi gry - tak
    private static boolean znane = false;   // motyw i grafika tej gry sa znane (od gry albo zapamietane z poprzedniego razu)
    private static int zmiany = 0;          // licznik zmian uzytkownika: odpowiedz gry sprzed zmiany nie moze jej cofnac
    static String jezyk = null;
    /** Wybor uzytkownika: "auto" = jezyk systemu (domyslnie) albo kod jezyka. */
    static String wyborJezyka = "auto";
    static boolean dziala = false;   // proces gry dziala w tle
    static int wersjaDostawcy = 0;   // 1 = LATKA 9, 2 = LATKA 10
    static String ostatniBlad = "";
    private static long ostatnieBudzenie = 0;
    private static final Handler UI = new Handler(Looper.getMainLooper());

    interface Wynik {
        /** b == null: gra nieosiagalna */
        void gotowe(Bundle b);
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("cars_settings", Context.MODE_PRIVATE);
    }

    static SharedPreferences ustawieniaAplikacji(Context c) {
        return prefs(c);
    }

    /** Wybiera pakiet gry: wersja z listy na Starcie, a bez wyboru - zainstalowana gra (gdy sa obie: 1.3.4d). */
    static void ustawPakiet(Context c) {
        String p = P134;
        String os = pakietOsobny(wybrana);
        if (os != null) {
            // oficjalna wersja w pakiecie 1.3.4d tez sie liczy, jesli nie ma naszej
            if (jest(c, os) || !wybrana.equals(wersja(c, P134))) p = os;
        } else if (nrWersji(wybrana) < 0 && !jest(c, P134)) {
            for (String q : OSOBNE_P) if (jest(c, q)) { p = q; break; }
        }
        if (p.equals(PAKIET)) return;
        PAKIET = p;
        AUTORYTET = p + ".cfal";
        URI = Uri.parse("content://" + AUTORYTET);
        motywy = false;
        motywAuto = -1;
        motyw = 0;
        grafikaJest = false;
        grafika = 0;
        auta = autaJest = false;
        znane = false;
        dziala = false;
        wersjaDostawcy = 0;
        ostatnieBudzenie = 0;
        Statystyki.wczytaj(c);
    }

    /** Nazwa ustawienia osobna dla kazdej gry (1.3.4d: bez zmian, 1.1.0g: z dopiskiem). */
    static String klucz(String nazwa) {
        return klucz(nazwa, PAKIET);
    }

    static String klucz(String nazwa, String pakiet) {
        return P110.equals(pakiet) ? nazwa + "_110" : P130.equals(pakiet) ? nazwa + "_130" : P122.equals(pakiet) ? nazwa + "_122" : P101.equals(pakiet) ? nazwa + "_101" : nazwa;
    }

    static boolean jest(Context c, String pakiet) {
        return wersja(c, pakiet) != null;
    }

    static String wersja(Context c, String pakiet) {
        try {
            return c.getPackageManager().getPackageInfo(pakiet, 0).versionName;
        } catch (Throwable e) {
            return null;
        }
    }

    /** Pakiet, w ktorym jest zainstalowana ta wersja z listy, albo null. */
    static String pakietWersji(Context c, String nazwa) {
        String os = pakietOsobny(nazwa);
        if (os != null && jest(c, os)) return os;
        return nazwa.equals(wersja(c, P134)) ? P134 : null;
    }

    /** Wersje YTCrystalMC, ktore mozna miec (reszta listy: "wkrotce"). */
    /**
     * Wersje z poprawka dla zegarka (LATKA 13: bez WebView bez reklam). Pozostale na Wear OS sie wysypuja -
     * Client w trybie zegarka pisze "Nie dziala na zegarku" (dopoki nie zbudujemy dla nich wersji).
     */
    static boolean naZegarek(String wersja) {
        return "1.3.4d".equals(wersja);
    }

    static boolean wydana(int nr) {
        return nr == 0 || W110.equals(WERSJE[nr]) || W122.equals(WERSJE[nr]) || W130.equals(WERSJE[nr]) || W101.equals(WERSJE[nr]);
    }

    static void wczytaj(Context c) {
        ustawPakiet(c);
        SharedPreferences p = prefs(c);
        tryb = p.getInt(klucz("tryb"), 0);
        wysokosc = p.getInt(klucz("wysokosc"), 0);
        // motyw i grafika: od razu to, co gra powiedziala ostatnio (budzenie uspionej gry trwa kilka sekund); po aktualizacji gry pytamy od nowa
        long gra = czasGry(c);
        if (gra != 0 && p.getLong(klucz("zn_gra"), 0) == gra) {
            motywy = p.getBoolean(klucz("zn_motywy"), false);
            motyw = p.getInt(klucz("zn_motyw"), 0);
            motywyIle = p.getInt(klucz("zn_motywy_ile"), 6);
            motywAuto = p.getInt(klucz("zn_motyw_auto"), -1);
            motywAutoNoc = p.getBoolean(klucz("zn_motyw_auto_noc"), false);
            grafikaJest = p.getBoolean(klucz("zn_grafika_jest"), false);
            grafika = p.getInt(klucz("zn_grafika"), 0);
            ekranZegarka = p.getBoolean(klucz("zn_ekran_zegarka"), true);
            autaJest = p.getBoolean(klucz("zn_auta_jest"), false);
            auta = p.getBoolean(klucz("zn_auta"), false);
            znane = true;
        }
        // nowy klucz "jezyk_wybor" (stary "jezyk" zapisywal sie zawsze, takze bez wyboru uzytkownika)
        wyborJezyka = p.getString("jezyk_wybor", "auto");
        jezyk = "auto".equals(wyborJezyka) ? Teksty.domyslny() : wyborJezyka;
    }

    /** Wlasna nazwa wersji (tylko na karcie Start i w jej liscie); "" = brak. */
    static String nazwaWlasna(Context c, String wersja) {
        return prefs(c).getString("nazwa_" + wersja, "");
    }

    static void zapiszNazwe(Context c, String wersja, String nazwa) {
        SharedPreferences.Editor e = prefs(c).edit();
        if (nazwa.length() == 0) e.remove("nazwa_" + wersja);
        else e.putString("nazwa_" + wersja, nazwa);
        e.apply();
    }

    /** "Cars 1.3.4d" albo "Moja nazwa · 1.3.4d". */
    static String podpis(Context c, String wersja, String numer) {
        String n = nazwaWlasna(c, wersja);
        return n.length() == 0 ? "Cars " + numer : android.text.BidiFormatter.getInstance(Teksty.rtl(jezyk)).unicodeWrap(n) + " · " + numer;
    }

    static void zapiszLokalnie(Context c) {
        SharedPreferences.Editor e = prefs(c).edit().putInt(klucz("tryb"), tryb).putInt(klucz("wysokosc"), wysokosc).putString("jezyk_wybor", wyborJezyka);
        if (znane) e.putLong(klucz("zn_gra"), czasGry(c))
                .putBoolean(klucz("zn_motywy"), motywy).putInt(klucz("zn_motyw"), motyw).putInt(klucz("zn_motywy_ile"), motywyIle)
                .putInt(klucz("zn_motyw_auto"), motywAuto).putBoolean(klucz("zn_motyw_auto_noc"), motywAutoNoc)
                .putBoolean(klucz("zn_grafika_jest"), grafikaJest).putInt(klucz("zn_grafika"), grafika)
                .putBoolean(klucz("zn_auta_jest"), autaJest).putBoolean(klucz("zn_auta"), auta)
                .putBoolean(klucz("zn_ekran_zegarka"), ekranZegarka);
        e.apply();
    }

    /** Kiedy zainstalowano / zaktualizowano gre (0 = nie ma jej). */
    private static long czasGry(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(PAKIET, 0).lastUpdateTime;
        } catch (Throwable e) {
            return 0;
        }
    }

    static boolean zainstalowana(Context c) {
        try {
            c.getPackageManager().getPackageInfo(PAKIET, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Nazwa wersji zainstalowanej gry (np. "1.3.4d") albo null. */
    static String wersjaGry(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(PAKIET, 0).versionName;
        } catch (Throwable e) {
            return null;
        }
    }

    static int kodWersjiGry(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(PAKIET, 0).versionCode;
        } catch (Throwable e) {
            return 0;
        }
    }

    /** 64 / 32 - w jakim trybie system uruchamia zainstalowana gre (wg katalogu bibliotek); 0 = nie wiadomo. */
    static int bity(Context c) {
        return bity(c, PAKIET);
    }

    static int bity(Context c, String pakiet) {
        try {
            String d = c.getPackageManager().getApplicationInfo(pakiet, 0).nativeLibraryDir;
            if (d == null) return 0;
            return d.endsWith("64") ? 64 : 32;   // .../lib/arm64, .../lib/x86_64 albo .../lib/arm, .../lib/x86
        } catch (Throwable e) {
            return 0;
        }
    }

    /** Bity zalecane dla tego telefonu (64, gdy procesor i system to obsluguja). */
    static int bityTelefonu() {
        return android.os.Build.SUPPORTED_64_BIT_ABIS.length > 0 ? 64 : 32;
    }

    static boolean obsluguje32() {
        return android.os.Build.SUPPORTED_32_BIT_ABIS.length > 0;
    }

    /**
     * Zalecana wersja gry dla tego telefonu: 32-bit, gdy telefon ja uruchamia (gra jest 32-bitowa - dziala bez emulatora),
     * a 64-bit (silnik z emulatorem ARM32) tylko na telefonach bez obslugi 32-bit.
     */
    static int bityZalecane() {
        return obsluguje32() ? 32 : 64;
    }

    /** Czy telefon uruchomi te wersje (64-bit wymaga 64-bitowego systemu, 32-bit - obslugi 32-bit). */
    static boolean mozna(int bity) {
        return bity == 64 ? bityTelefonu() == 64 : obsluguje32();
    }

    /** Ustawienie "Pokazuj inne wersje 32/64-bit" (domyslnie wylaczone - na liscie tylko zalecana albo zainstalowana). */
    static boolean wszystkieBity(Context c) {
        return prefs(c).getBoolean("wszystkie_bity", false);
    }

    /** Ustawienie "Wylacz calkowicie cheaty" (25.12.2026): bez znaczka na Start i bez zakladki w Ustawieniach. */
    static boolean bezCheatow(Context c) {
        return prefs(c).getBoolean("bez_cheatow", false);
    }

    /** 1.0.0h = 1.0.1g i 1.2.1b = 1.2.2b (prawie to samo; od 22.12 portujemy 1.2.2b) - starsze z par usuniete z listy. */
    /** Wersje gry do wyboru na karcie Start (od najnowszej): nazwa, aktualizacja, ikona, zdjecie w tle karty. */
    static final String[] WERSJE = {"1.3.4d", "1.3.0v", "1.2.2b", "1.1.0g", "1.0.1g"};
    static final String[] AKTUALIZACJE = {"Neon Racing Update", "Amazon Version", "ICE Update", "Christmas Update", "Initial Release"};
    static final int[] IKONY_WERSJI = {R.drawable.w134, R.drawable.w130, R.drawable.w122, R.drawable.w110, R.drawable.w101};
    static final int[] TLA_WERSJI = {R.drawable.tlo_tokio, R.drawable.tlo_tokio, R.drawable.tlo_lod, R.drawable.tlo_swieta,
            R.drawable.tlo_jasne};

    static int nrWersji(String nazwa) {
        for (int i = 0; i < WERSJE.length; i++) if (WERSJE[i].equals(nazwa)) return i;
        return -1;
    }

    /** Wybor z listy; tylko do zamkniecia aplikacji - po ponownym otwarciu na Starcie jest znow gra, ktora mozna uruchomic. */
    static String wybrana = "";

    /** Wersja wybrana na karcie Start; domyslnie zainstalowana, a bez gry - najnowsza. */
    static int wybranaWersja(Context c) {
        int n = nrWersji(wybrana);
        if (n < 0) n = nrWersji(wersjaGry(c));
        return n < 0 ? 0 : n;
    }

    /** Ikona wersji gry (wg versionCode) z zasobow aplikacji. */
    static int ikonaWersji(int kod) {
        if (kod <= 0) return R.drawable.w134;
        if (kod < 10100) return R.drawable.w100;
        if (kod < 11000) return R.drawable.w101;
        if (kod < 12100) return R.drawable.w110;
        if (kod < 12200) return R.drawable.w121;
        if (kod < 13000) return R.drawable.w122;
        if (kod < 13400) return R.drawable.w130;
        return R.drawable.w134;
    }

    /** Co jest zainstalowane: brak gry / oficjalna (inny podpis) / stara wersja YTCrystalMC / OK. */
    static int stan(Context c) {
        return stan(c, PAKIET);
    }

    /** Stan dowolnej z gier (1.3.4d / 1.1.0g) - np. automatyczne kopie obu gier na jednym ekranie. */
    static int stan(Context c, String pakiet) {
        PackageManager pm = c.getPackageManager();
        if (!jest(c, pakiet)) return BRAK_GRY;
        try {
            if (pm.checkSignatures(c.getPackageName(), pakiet) != PackageManager.SIGNATURE_MATCH) return OFICJALNA;
        } catch (Throwable ignored) {
        }
        if (c.checkCallingOrSelfPermission(UPRAWNIENIE) != PackageManager.PERMISSION_GRANTED) return BEZ_UPRAWNIENIA;
        try {
            if (pm.resolveContentProvider(pakiet + ".cfal", 0) == null) return STARA;
        } catch (Throwable ignored) {
        }
        return OK;
    }

    /**
     * Polaczenie "niestabilne": gdy proces dostawcy w grze padnie, dostajemy wyjatek
     * (przy zwyklym ContentResolver.call system potrafi zamknac takze Cars Client).
     */
    static Bundle zapytaj(Context c, String pakiet, String metoda, Bundle dane) throws Exception {
        Uri u = pakiet.equals(PAKIET) ? URI : Uri.parse("content://" + pakiet + ".cfal");
        for (int proba = 0; ; proba++) {
            android.content.ContentProviderClient k = c.getContentResolver().acquireUnstableContentProviderClient(u);
            if (k == null) return null;
            try {
                return k.call(metoda, null, dane);
            } catch (android.os.DeadObjectException e) {
                if (proba > 0) throw e;
            } finally {
                k.release();
            }
        }
    }

    /** Wywolanie dostawcy w grze (w biezacym watku). null = brak polaczenia. */
    static Bundle wywolaj(Context c, String metoda, Bundle dane) {
        return wywolaj(c, PAKIET, metoda, dane);
    }

    /** Wywolanie dostawcy w podanej grze; stan "biezacej" gry (wersja dostawcy, czy dziala) tylko dla PAKIET. */
    static Bundle wywolaj(Context c, String pakiet, String metoda, Bundle dane) {
        // gramy zapisem z chmury: import, kopie i cheaty nie moga go po cichu podmienic
        if (("import".equals(metoda) || "przywroc".equals(metoda)) && Chmura.aktywna(c, pakiet) && (dane == null || !dane.getBoolean("chmura"))) {
            ostatniBlad = Teksty.t(jezyk, "cl_locked");
            Bundle z = new Bundle();
            z.putBoolean("ok", false);
            z.putString("blad", ostatniBlad);
            return z;
        }
        boolean wgrywa = ("import".equals(metoda) || "przywroc".equals(metoda)) && dane != null && !dane.getBoolean("chmura");
        if (wgrywa && !Kategorie.wl(c, Kategorie.IMPORT, pakiet)) dane.putBoolean("bez_kopii", true);
        KopiaInfo skad = null;
        if ("import".equals(metoda) && dane != null && dane.getByteArray("zip") != null) {   // kopia z innej wersji gry
            skad = KopiaInfo.odczytaj(dane.getByteArray("zip"));
            dane.putByteArray("zip", Oficjalna.kluczDla(dane.getByteArray("zip"), pakiet));
            if ("1.3.0v".equals(wersjaOsobna(pakiet)))   // zapis z 1.3.4d -> format 1.3.0
                dane.putByteArray("zip", ZapisDla130.popraw(dane.getByteArray("zip")));
        }
        try {
            Bundle b = zapytaj(c, pakiet, metoda, dane);
            if (b == null) {
                ostatniBlad = "null";
                return null;
            }
            if (pakiet.equals(PAKIET)) {
                wersjaDostawcy = b.getInt("wersja", 1);
                dziala = b.getBoolean("dziala", false);
            }
            if (wgrywa && b.getBoolean("ok")) Kategorie.przytnijGre(c, pakiet);
            if (!b.getBoolean("ok")) ostatniBlad = b.getString("blad", "?");
            else if (skad != null) Pochodzenie.zapamietaj(c, skad);
            else if ("eksport".equals(metoda) && b.getByteArray("zip") != null) b.putByteArray("zip", Pochodzenie.dopisz(c, b.getByteArray("zip")));
            return b;
        } catch (Throwable t) {
            ostatniBlad = String.valueOf(t);
            return null;
        }
    }

    /**
     * Wywolanie w tle; gdy dostawca zablokowany - budzi go oknem CfalMost i ponawia (do ~4 s).
     * Wynik zawsze w watku UI.
     */
    static void wywolajAsync(final Activity a, final String metoda, final Bundle dane, final Wynik w) {
        wywolajAsync(a, PAKIET, metoda, dane, w);
    }

    static void wywolajAsync(final Activity a, final String pakiet, final String metoda, final Bundle dane, final Wynik w) {
        final Context c = a.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                Bundle b = wywolaj(c, pakiet, metoda, dane);
                if (b == null && stan(c, pakiet) == OK && obudz(a, pakiet)) {
                    for (int i = 0; i < 14 && b == null; i++) {
                        try {
                            Thread.sleep(300);
                        } catch (InterruptedException ignored) {
                        }
                        b = wywolaj(c, pakiet, metoda, dane);
                    }
                }
                final Bundle wynik = b;
                UI.post(new Runnable() {
                    @Override
                    public void run() {
                        if (!a.isFinishing()) w.gotowe(wynik);
                    }
                });
            }
        }, "cfal-" + metoda).start();
    }

    /** Uruchamia niewidoczne okno CfalMost w glownym procesie gry (najwyzej raz na 3 s). */
    static boolean obudz(Activity a) {
        return obudz(a, PAKIET);
    }

    static boolean obudz(Activity a, String pakiet) {
        long t = System.currentTimeMillis();
        if (t - ostatnieBudzenie < 3000) return true;
        ostatnieBudzenie = t;
        try {
            Intent i = new Intent();
            i.setClassName(pakiet, P134 + ".CfalMost");   // klasy gry maja te sama nazwe w obu pakietach
            i.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            a.startActivity(i);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    /** Ustawienia z odpowiedzi gry ("odczytaj"). */
    private static void przyjmij(Bundle b) {
        tryb = b.getInt("tryb", tryb);
        wysokosc = b.getInt("wysokosc", wysokosc);
        motywy = b.getBoolean("motywy", false);
        motyw = b.getInt("motyw", 0);
        motywyIle = b.getInt("motywy_ile", 6);
        motywAuto = b.getInt("motyw_auto", -1);
        motywAutoNoc = b.getBoolean("motyw_auto_noc", false);
        grafikaJest = b.containsKey("grafika");
        grafika = b.getInt("grafika", 0);
        autaJest = b.containsKey("auta");
        auta = b.getInt("auta", 0) == 1;
        ekranZegarka = b.getBoolean("ekran_zegarka", false);
        znane = true;
    }

    /** To samo co synchronizuj, ale od razu w watku w tle (raport bledu zaraz po zmianie wersji nie znal motywu). */
    static void odswiez(Context c) {
        if (stan(c) != OK) return;
        String pakiet = PAKIET;
        Bundle b = wywolaj(c, "odczytaj", null);
        if (b != null && b.getBoolean("ok") && pakiet.equals(PAKIET)) przyjmij(b);
    }

    /** Pobiera aktualne ustawienia z gry, zeby aplikacja pokazywala prawde. */
    static void synchronizuj(final Activity a, final Runnable potem) {
        if (stan(a) != OK) {
            if (potem != null) potem.run();
            return;
        }
        final String pakiet = PAKIET;
        final int zm0 = zmiany;
        wywolajAsync(a, "odczytaj", null, new Wynik() {
            @Override
            public void gotowe(Bundle b) {
                if (!pakiet.equals(PAKIET)) return;   // w miedzyczasie wybrano inna wersje gry
                if (b != null && b.getBoolean("ok")) {
                    boolean zmienione = zmiany != zm0, bylMotyw = motywy, bylaGrafika = grafikaJest, byleAuta = autaJest, au = auta;
                    int t = tryb, w = wysokosc, m = motyw, g = grafika;
                    przyjmij(b);
                    if (zmienione) {   // uzytkownik wybral cos, zanim gra odpowiedziala
                        tryb = t;
                        wysokosc = w;
                        if (bylMotyw) motyw = m;
                        if (bylaGrafika) grafika = g;
                        if (byleAuta) auta = au;
                    }
                    zapiszLokalnie(a);
                }
                if (potem != null) potem.run();
            }
        });
    }

    /**
     * Zapisuje ustawienia lokalnie i wysyla do gry. Gdy gra dziala - zamyka ja (zmiany dzialaja po starcie).
     * Komunikat dla uzytkownika pokazuje sama.
     */
    static void wyslij(final Activity a, final String dopisek) {
        zmiany++;
        zapiszLokalnie(a);
        final int s = stan(a);
        if (s != OK) {
            Ui.bladGry(a, s);
            return;
        }
        Bundle d = new Bundle();
        d.putInt("tryb", tryb);
        d.putInt("wysokosc", wysokosc);
        if (motywy) d.putInt("motyw", motyw);
        if (grafikaJest) d.putInt("grafika", grafika);
        if (autaJest) d.putInt("auta", auta ? 1 : 0);
        wywolajAsync(a, "zapisz", d, new Wynik() {
            @Override
            public void gotowe(Bundle b) {
                if (b == null || !b.getBoolean("ok")) {
                    // np. VPhoneGaga: dostawca zablokowany - ustawienia pojda przy "Zastosuj i graj"
                    Ui.komunikat(a, Teksty.t(jezyk, "applied_on_play"));
                    return;
                }
                if (!b.getBoolean("dziala", false)) {
                    Ui.komunikat(a, Teksty.t(jezyk, "saved") + (dopisek == null ? "" : " – " + dopisek));
                    return;
                }
                wywolajAsync(a, "zamknij", null, new Wynik() {
                    @Override
                    public void gotowe(Bundle z) {
                        if (z != null && z.getBoolean("ok")) {
                            dziala = false;
                            Ui.komunikat(a, Teksty.t(jezyk, "game_closed"));
                        } else {
                            Ui.info(a, Teksty.t(jezyk, "close_first"));
                        }
                    }
                });
            }
        });
    }

    /** Zapisuje, zamyka gre (jesli dziala) i uruchamia ja od nowa z nowymi ustawieniami (takze w extras). */
    static void uruchom(final Activity a) {
        zapiszLokalnie(a);
        final int s = stan(a);
        if (s != OK && s != STARA) {
            Ui.bladGry(a, s);
            return;
        }
        Bundle d = new Bundle();
        d.putInt("tryb", tryb);
        d.putInt("wysokosc", wysokosc);
        if (motywy) d.putInt("motyw", motyw);
        if (grafikaJest) d.putInt("grafika", grafika);
        if (autaJest) d.putInt("auta", auta ? 1 : 0);
        final Runnable start = new Runnable() {
            @Override
            public void run() {
                if (Chmura.tryb(a, PAKIET) != Chmura.TELEFON) {      // najpierw synchronizacja / wybor zapisu, potem gra
                    a.startActivity(ChmuraStartActivity.intent(a, PAKIET, false));
                    return;
                }
                Intent i = a.getPackageManager().getLaunchIntentForPackage(PAKIET);
                if (i == null) return;
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                i.putExtra("cfal_tryb", tryb);
                i.putExtra("cfal_wysokosc", wysokosc);
                if (motywy) i.putExtra("cfal_motyw", motyw);
                if (grafikaJest) i.putExtra("cfal_grafika", grafika);
                if (autaJest) i.putExtra("cfal_auta", auta ? 1 : 0);
                try {
                    a.startActivity(i);
                } catch (Throwable ignored) {
                }
            }
        };
        if (s == STARA) {
            UI.postDelayed(start, 150);
            return;
        }
        // zapisz + zamknij w jednym przebiegu w tle, potem start
        final Context c = a.getApplicationContext();
        final Bundle dd = d;
        new Thread(new Runnable() {
            @Override
            public void run() {
                Bundle b = wywolaj(c, "zapisz", dd);
                boolean zamykano = false;
                // proces gry bez okna (np. po budzeniu) tez zamykamy - gra startuje zawsze w czystym procesie
                if (b != null && (b.getBoolean("dziala", false) || b.getBoolean("proces", false))) {
                    wywolaj(c, "zamknij", null);
                    zamykano = true;
                }
                dziala = false;
                UI.postDelayed(start, zamykano ? 400 : 100);
            }
        }, "cfal-uruchom").start();
    }
}
