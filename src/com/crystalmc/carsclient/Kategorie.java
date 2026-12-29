package com.crystalmc.carsclient;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

/**
 * Kategorie automatycznych kopii (1.3, prosba YTCrystalMC 27.12), w folderze kazdej gry: codzienne, z chmury (tylko gry z chmura),
 * przed importem, przed cheatami. Kazda ma przelacznik, liczbe kopii (1-20, nadmiar - najstarsze - znika przy nowej kopii) i "Wyczysc wszystko"; samych kategorii nie da sie usunac.
 * "Moje kopie" nie maja limitu i nic w nich nie znika samo (uzytkownik 28.12.2026). "Przed cheatami" tez nigdy nic nie kasuje samo. Kopie sprzed importu robi i trzyma gra (files/cfal_kopie), pozostale leza w files/kopie/a_*.
 */
final class Kategorie {
    static final String CODZIENNE = "codzienne", CHMURA = "chmura", IMPORT = "import", CHEATY = "cheaty";
    static final String[] WSZYSTKIE = {CODZIENNE, CHMURA, IMPORT, CHEATY};
    static final int DOMYSLNIE = 5, MAX = 20;
    private static final HashSet<String> probowane = new HashSet<>();
    private static boolean trwa;

    private Kategorie() {}

    private static SharedPreferences p(Context c) {
        return Gra.ustawieniaAplikacji(c);
    }

    static boolean jest(String k) {
        for (String x : WSZYSTKIE) if (x.equals(k)) return true;
        return false;
    }

    static String ikona(String k) {
        return CODZIENNE.equals(k) ? "🕒" : CHMURA.equals(k) ? "☁️" : IMPORT.equals(k) ? "📥" : "🎮";
    }

    static String nazwa(String k) {
        return Teksty.t(Gra.jezyk, CODZIENNE.equals(k) ? "ka_dz" : CHMURA.equals(k) ? "ka_ch" : IMPORT.equals(k) ? "ka_im" : "ch_name");
    }

    static String opis(String k) {
        return Teksty.t(Gra.jezyk, CODZIENNE.equals(k) ? "ka_dz_d" : CHMURA.equals(k) ? "ka_ch_d" : IMPORT.equals(k) ? "ka_im_d" : "ka_cz_d");
    }

    static boolean wl(Context c, String k, String pakiet) {
        return p(c).getBoolean("kat_wl_" + k + "_" + pakiet, true);
    }

    static void ustawWl(Context c, String k, String pakiet, boolean v) {
        p(c).edit().putBoolean("kat_wl_" + k + "_" + pakiet, v).apply();
    }

    static int ile(Context c, String k, String pakiet) {
        return Math.max(1, Math.min(MAX, p(c).getInt("kat_ile_" + k + "_" + pakiet, DOMYSLNIE)));
    }

    static void ustawIle(Context c, String k, String pakiet, int ile) {
        p(c).edit().putInt("kat_ile_" + k + "_" + pakiet, Math.max(1, Math.min(MAX, ile))).apply();
    }

    /** Kopie jednej gry w kategorii (najnowsza pierwsza); dla IMPORT pusto - trzyma je gra. */
    static List<File> lista(Context c, String k, String pakiet) {
        ArrayList<File> l = new ArrayList<>();
        File d = katalog(c, k);
        if (d != null) for (File f : KopieActivity.moje(d)) if (pakiet.equals(gra(f))) l.add(f);
        return l;
    }

    /** Kto przed ta zmiana mial wiecej kopii niz 5, temu nic nie znika: zaczyna z taka liczba, jaka ma. Raz na kategorie i gre. */
    static void zacznijOd(Context c, String k, String pakiet, int jest) {
        String kl = "kat_start_" + k + "_" + pakiet;
        if (p(c).getBoolean(kl, false)) return;
        if (jest > ile(c, k, pakiet)) ustawIle(c, k, pakiet, jest);
        p(c).edit().putBoolean(kl, true).apply();
    }

    /** Folder kategorii w Cars Client; null = kopie trzyma gra. */
    static File katalog(Context c, String k) {
        if (IMPORT.equals(k)) return null;
        File f = new File(KopieActivity.katalog(c), "a_" + k);
        f.mkdirs();
        return f;
    }

    private static String gra(File zip) {
        return KopieActivity.pakietDla(KopieActivity.opis(zip).wersjaGry());
    }

    /** Nowa kopia. Taka sama jak ostatnia z tej gry nie powstaje drugi raz. false = kategoria wylaczona (zawsze = ratuje postep, ktory inaczej by przepadl). */
    static synchronized boolean dodaj(Context c, String k, String pakiet, byte[] zip, boolean zawsze) throws Exception {
        if (!zawsze && !wl(c, k, pakiet)) return false;
        File d = katalog(c, k);
        String o = Chmura.odcisk(zip);
        List<File> l = lista(c, k, pakiet);
        if (!l.isEmpty() && o.equals(odcisk(l.get(0)))) return true;
        File nowa = KopieActivity.zapiszMoja(d, zip, null);
        if (CHEATY.equals(k)) return true;
        int n = 1, max = ile(c, k, pakiet);
        for (File f : l) if (++n > max) usun(f);
        return true;
    }

    private static String odcisk(File f) {
        try {
            return Chmura.odcisk(KopieActivity.czytaj(f));
        } catch (Throwable e) {
            return "";
        }
    }

    static void usun(File zip) {
        //noinspection ResultOfMethodCallIgnored
        zip.delete();
        //noinspection ResultOfMethodCallIgnored
        KopieActivity.plikNazwy(zip).delete();
    }

    /** Po imporcie: kopie w grze ponad limit (gra sama trzyma do 20, starsze wersje gry do 5-10). */
    static void przytnijGre(Context c, String pakiet) {
        Bundle b = Gra.wywolaj(c, pakiet, "kopie", null);
        String[] n = b != null && b.getBoolean("ok") ? b.getStringArray("nazwy") : null;      // najnowsza pierwsza
        if (n == null || b.getInt("wersja", 1) < 3) return;
        zacznijOd(c, IMPORT, pakiet, n.length);
        for (int i = ile(c, IMPORT, pakiet); i < n.length; i++) {
            Bundle d = new Bundle();
            d.putString("nazwa", n[i]);
            Gra.wywolaj(c, pakiet, "kopia_usun", d);
        }
    }

    /** Raz na dobe, po otwarciu Cars Client: kopia zapisu z urzadzenia kazdej naszej gry, jesli od ostatniej cos sie zmienilo. */
    static void codzienna(Context a) {
        final Context c = a.getApplicationContext();
        synchronized (probowane) {
            if (trwa) return;
            trwa = true;
        }
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(2500);          // najpierw to, co widac na ekranie
                    scal(c, KopieActivity.katalog(c));
                    String dzis = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
                    for (String g : Gra.naszePakiety()) {
                        String kl = "kat_dzien_" + g;
                        if (!wl(c, CODZIENNE, g) || dzis.equals(p(c).getString(kl, "")) || probowane.contains(g + dzis) || Gra.stan(c, g) != Gra.OK) continue;
                        try {
                            byte[] zip = Chmura.zapisTelefonu(c, g);
                            if (zip != null) dodaj(c, CODZIENNE, g, zip, false);
                            p(c).edit().putString(kl, dzis).apply();
                        } catch (Chmura.NaEkranie e) {      // gra akurat otwarta: nastepnym razem
                        } catch (Throwable e) {             // stara wersja gry, gra uspiona: dzis juz nie budzimy
                            probowane.add(g + dzis);
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    synchronized (probowane) {
                        trwa = false;
                    }
                }
            }
        }, "cfal-codzienna");
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    /** Raz: dotychczasowe "Przed cheatami" i "Zapis w chmurze" z Moich kopii do kategorii (poznajemy po nazwie, w kazdym jezyku). Nic nie ginie. */
    static synchronized void scal(Context c, File glowny) {
        if (p(c).getBoolean("kat_scalone", false)) return;
        try {
            HashMap<String, String> m = new HashMap<>();
            for (String j : Teksty.KODY) {
                m.put(Teksty.t(j, "ch_name"), CHEATY);
                m.put(Teksty.t(j, "cl_name"), CHMURA);
            }
            for (File f : KopieActivity.moje(glowny)) {
                String n = KopieActivity.nazwaUzytkownika(f), k = n == null ? null : m.get(n);
                if (k != null) KopieActivity.przenies(f, katalog(c, k));
            }
            zacznijOd(c, CHMURA, Gra.P134, lista(c, CHMURA, Gra.P134).size());
            p(c).edit().putBoolean("kat_scalone", true).apply();
        } catch (Throwable ignored) {      // reszta nastepnym razem
        }
    }
}
