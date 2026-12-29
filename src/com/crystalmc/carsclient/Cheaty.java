package com.crystalmc.carsclient;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Ustawienia -> Cheaty (prosba uzytkownika 24.12.2026): monety, diamenty i paliwo wybranej gry, jedno pod drugim; pole na dowolna
 * liczbe i przelacznik "nieskonczone" (= maksimum). Zapis idzie przez eksport / import gry (gra robi swoja kopie "przed importem"),
 * a Client dodatkowo raz dziennie odklada kopie do kategorii "Przed cheatami".
 * udsf.sav: monety u32@9, diamenty @13, paliwo @25; 1.0.1g (format 33) koduje je jako rotl(v, 5) ^ 0xBAADF00D.
 */
final class Cheaty {
    private Cheaty() {}

    // sprawdzone 24.12 w 5 wersjach: 9 cyfr diamentow nie miesci sie na pasku gry, a paliwo gra sama ucina do 99
    private static final int[] MAKS = {999999999, 99999999, 99};
    private static final int[] MIEJSCA = {9, 13, 25};
    private static final String[] ZNAKI = {"$", "◆", "⛽"}, NAZWY = {"ch_money", "ch_gems", "inf_fuel"}, BEZ_KONCA = {"ch_um", "ch_ug", "ch_uf"};

    private static final int CZEKANIE = 3;         // tyle sekund "Wlacz" jest szare
    private static AlertDialog pytanie = null;    // otwarte okno "Wlaczyc cheaty?"
    private static SettingsActivity czyje = null;
    private static LinearLayout tytul = null;
    private static String gra = null;             // czyje liczby sa w "teraz"
    private static int[] teraz = null;
    private static boolean nowaGra = false;        // gra bez zapisu (nieuruchomiona): liczby z ZapisStartowy
    private static final String[] wpisane = new String[3];
    private static final boolean[] odblok = new boolean[2];     // wlaczone przelaczniki "wszystkie auta" / "wszystkie lakiery", czekaja na "Zapisz w grze"
    private static boolean pomin = false;          // "Pomin samouczek" (tylko gra przed koncem samouczka, poziom 1)

    private static String t(String k) {
        return Teksty.t(Gra.jezyk, k);
    }

    static String liczba(int v) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag(Gra.jezyk)).format(v);
    }

    // ------------------------------------------------------------------ ekran

    static void zbuduj(final SettingsActivity a, final LinearLayout l) {
        int st = Gra.stan(a);
        pytaj(a, st);
        if (st != Gra.OK) {
            pusto(a, l, t(st == Gra.OFICJALNA ? "save_official" : "save_hint"));
            return;
        }
        if (Chmura.aktywna(a, Gra.PAKIET)) {       // zapisu z chmury nie zmieniamy tutaj: najpierw "Pobierz na telefon"
            pusto(a, l, t("cl_locked"));
            l.addView(Ui.przycisk(a, t("cl_name"), true, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    a.startActivity(new Intent(a, ChmuraActivity.class));
                }
            }));
            return;
        }
        if (Gra.PAKIET.equals(gra) && teraz != null) pola(a, l);
        final String pakiet = Gra.PAKIET;
        // zawsze swieze liczby: gra mogla w miedzyczasie zapisac nowe
        Gra.wywolajAsync(a, "eksport", null, new Gra.Wynik() {
            @Override
            public void gotowe(Bundle b) {
                if (!pakiet.equals(Gra.PAKIET) || l.getWindowToken() == null) return;
                byte[] zip = b != null && b.getBoolean("ok") ? b.getByteArray("zip") : null;
                boolean nowa = zip != null && Oficjalna.sprawdzZip(zip) < 0;      // ani udsf.sav, ani miasta
                if (nowa) zip = ZapisStartowy.zip(Gra.wersja(a, pakiet));
                int[] n = odczytaj(zip);
                if (n != null && nowa == nowaGra && pakiet.equals(gra) && java.util.Arrays.equals(n, teraz)) return;   // to samo: nie ruszaj wpisywanych pol
                l.removeAllViews();
                teraz = n;
                nowaGra = nowa && n != null;
                gra = pakiet;
                odblok[0] = odblok[1] = pomin = false;
                for (int i = 0; i < 3; i++) wpisane[i] = n == null ? "" : String.valueOf(n[i]);
                if (n == null) pusto(a, l, t(b == null ? "game_unreachable" : "no_save_yet"));
                else pola(a, l);
            }
        });
    }

    /**
     * "Wlaczyc cheaty?" - do pierwszego "Wlacz"; potem juz nigdy, takze po zmianie wersji gry (prosba uzytkownika 24.12.2026).
     * W prawym rogu wybor wersji; zmiana przebudowuje zakladke pod spodem, a okno i odliczanie zostaja.
     */
    private static void pytaj(final SettingsActivity a, int st) {
        if (Gra.ustawieniaAplikacji(a).getBoolean("cheaty_zgoda", false)) return;
        if (pytanie != null && pytanie.isShowing() && czyje == a) {
            tytul.removeViewAt(1);
            tytul.addView(Ui.znaczekGry(a));
            return;
        }
        if (st != Gra.OK) return;     // nie ma czego edytowac
        zamknij(null);
        czyje = a;
        tytul = new LinearLayout(a);
        tytul.setGravity(Gravity.CENTER_VERTICAL);
        tytul.setPaddingRelative(Ui.dp(a, Ui.zegarek ? 12 : 24), Ui.dp(a, 18), Ui.dp(a, Ui.zegarek ? 12 : 16), Ui.dp(a, 4));
        tytul.setLayoutDirection(Teksty.rtl(Gra.jezyk) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        TextView n = Ui.tekst(a, t("ch_t"), 19, Ui.BIALY, true);
        n.setPaddingRelative(0, 0, Ui.dp(a, 10), 0);
        tytul.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        tytul.addView(Ui.znaczekGry(a));
        final AlertDialog d = new AlertDialog.Builder(a, Ui.dialog()).setCustomTitle(tytul).setMessage(t("ch_w"))
                .setNegativeButton(t("cancel"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface o, int w) {
                        o.cancel();
                    }
                })
                .setPositiveButton(t("ch_on"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface o, int w) {
                        Gra.ustawieniaAplikacji(a).edit().putBoolean("cheaty_zgoda", true).apply();
                    }
                }).create();
        d.setCanceledOnTouchOutside(false);
        d.setOnCancelListener(new DialogInterface.OnCancelListener() {      // "Anuluj" i przycisk wstecz
            @Override
            public void onCancel(DialogInterface o) {
                a.zCheatowNaStart();
            }
        });
        pytanie = d;
        d.show();
        final TextView wl = d.getButton(AlertDialog.BUTTON_POSITIVE);
        wl.setEnabled(false);
        wl.setTextColor(Ui.CIEMNOSZARY);
        wl.post(new Runnable() {
            private int zostalo = CZEKANIE;

            @Override
            public void run() {
                if (!d.isShowing()) return;
                if (zostalo == 0) {
                    wl.setText(t("ch_on"));
                    wl.setTextColor(Ui.ciemny ? 0xFFFF5252 : 0xFFD32F2F);
                    wl.setEnabled(true);
                    return;
                }
                wl.setText(t("ch_on") + " (" + zostalo-- + ")");
                wl.postDelayed(this, 1000);
            }
        });
    }

    /** Ekran znika (null = dowolny): okno zamykamy bez skutkow, zeby nie zostalo bez wlasciciela. */
    static void zamknij(SettingsActivity a) {
        if (pytanie == null || a != null && czyje != a) return;
        Ui.zamknijOkno(pytanie);
        pytanie = null;
        czyje = null;
        tytul = null;
    }

    private static void dodaj(Context c, LinearLayout l, View v) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = Ui.dp(c, 8);
        l.addView(v, p);
    }

    private static void pusto(Context c, LinearLayout l, String s) {
        TextView h = Ui.tekst(c, s, 14, Ui.SZARY, false);
        h.setPadding(Ui.dp(c, 4), Ui.dp(c, 8), Ui.dp(c, 4), Ui.dp(c, 8));
        dodaj(c, l, h);
    }

    private static int wartosc(int nr) {
        try {
            return Math.min(MAKS[nr], Integer.parseInt(wpisane[nr].trim()));
        } catch (Throwable e) {
            return -1;      // puste pole
        }
    }

    private static void pola(final SettingsActivity a, final LinearLayout l) {
        final TextView zapisz = Ui.przycisk(a, t("ch_save"), true, null);
        final Runnable stan = new Runnable() {
            @Override
            public void run() {
                boolean zm = false, ok = true;
                for (int i = 0; i < 3; i++) {
                    int v = wartosc(i);
                    ok &= v >= 0;
                    zm |= v != teraz[i];
                }
                zm |= odblok[0] || odblok[1] || pomin;
                zapisz.setEnabled(zm && ok);
                zapisz.setAlpha(zm && ok ? 1f : 0.4f);
            }
        };
        if (nowaGra) pusto(a, l, t("ch_new"));
        for (int i = 0; i < 3; i++) dodaj(a, l, karta(a, i, stan));
        if (teraz[4] > 0) for (int i = 0; i < 2; i++) dodaj(a, l, kartaOdblokuj(a, l, i, stan));
        if (teraz[7] <= 1) dodaj(a, l, kartaPomin(a, l));
        zapisz.setPadding(Ui.dp(a, 14), Ui.dp(a, 13), Ui.dp(a, 14), Ui.dp(a, 13));
        zapisz.setTextSize(15.5f);
        zapisz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                zapisz(a);
            }
        });
        dodaj(a, l, zapisz);
        stan.run();
        TextView u = Ui.tekst(a, t("ch_note"), 12.5f, Ui.SZARY, false);
        u.setPadding(Ui.dp(a, 4), Ui.dp(a, 4), Ui.dp(a, 4), Ui.dp(a, 6));
        dodaj(a, l, u);
        TextView w = Ui.przycisk(a, t("ch_off"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {      // zgoda znika, wiec okno "Wlaczyc cheaty?" wroci; znak w zapisie zostaje
                Gra.ustawieniaAplikacji(a).edit().putBoolean("cheaty_zgoda", false).apply();
                teraz = null;
                gra = null;
                Ui.komunikat(a, t("ch_offed"));
                a.zCheatowNaStart();
            }
        });
        w.setPadding(Ui.dp(a, 14), Ui.dp(a, 13), Ui.dp(a, 14), Ui.dp(a, 13));
        dodaj(a, l, w);
    }

    /** "Odblokuj wszystkie auta / lakiery": obrazek z gry, nazwa, "4 / 31" i przelacznik. Wszystko odblokowane = wlaczony na stale. */
    private static LinearLayout kartaOdblokuj(final SettingsActivity a, final LinearLayout l, final int nr, final Runnable stan) {
        final LinearLayout k = new LinearLayout(a);
        k.setGravity(Gravity.CENTER_VERTICAL);
        k.setPadding(Ui.dp(a, 14), Ui.dp(a, 11), Ui.dp(a, 12), Ui.dp(a, 11));
        k.setBackground(Ui.ksztalt(a, Ui.KARTA, 14, Ui.OBRYS, 1));
        final int ma = teraz[3 + 2 * nr], razem = teraz[4 + 2 * nr];
        final Runnable rysuj = new Runnable() {
            @Override
            public void run() {
                k.removeAllViews();
                android.widget.ImageView ik = new android.widget.ImageView(a);
                ik.setImageResource(nr == 0 ? R.drawable.ik_auto : R.drawable.ik_lakier);
                k.addView(ik, new LinearLayout.LayoutParams(Ui.dp(a, 32), Ui.dp(a, 32)));
                LinearLayout o = new LinearLayout(a);
                o.setOrientation(LinearLayout.VERTICAL);
                o.setPaddingRelative(Ui.dp(a, 12), 0, Ui.dp(a, 10), 0);
                o.addView(Ui.tekst(a, t(nr == 0 ? "ch_cars" : "ch_paint"), 14.5f, Ui.BIALY, true));
                o.addView(Ui.tekst(a, "\u200E" + liczba(odblok[nr] ? razem : ma) + " / " + liczba(razem), 12.5f, Ui.SZARY, false));
                k.addView(o, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                View prz = Ui.przelacznik(a, ma >= razem || odblok[nr], null);
                prz.setClickable(false);
                prz.setAlpha(ma >= razem ? 0.5f : 1f);
                k.addView(prz);
            }
        };
        rysuj.run();
        if (ma < razem) k.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (teraz[7] <= 1 && !pomin && !odblok[nr]) {
                    najpierwSamouczek(a, l, nr);
                    return;
                }
                odblok[nr] = !odblok[nr];
                rysuj.run();
                stan.run();
            }
        });
        return k;
    }

    /** Przed koncem samouczka wszystkie auta psuja samouczek: gracz konczy go sam albo Client go pomija (prosba uzytkownika 25.12.2026). */
    private static void najpierwSamouczek(final SettingsActivity a, final LinearLayout l, final int nr) {
        new AlertDialog.Builder(a, Ui.dialog()).setTitle(t("ch_skip_t")).setMessage(t("ch_first"))
                .setNegativeButton(t("ch_self"), null)
                .setPositiveButton(t("ch_skip_t"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface o, int w) {
                        if (l.getWindowToken() == null || teraz == null) return;
                        pomin = true;
                        odblok[nr] = true;
                        l.removeAllViews();
                        pola(a, l);
                    }
                }).show();
    }

    /** "Pomin samouczek": poczatek w miescie zaraz po samouczku; wylaczenie cofa tez wybrane odblokowania. */
    private static LinearLayout kartaPomin(final SettingsActivity a, final LinearLayout l) {
        LinearLayout k = new LinearLayout(a);
        k.setGravity(Gravity.CENTER_VERTICAL);
        k.setPadding(Ui.dp(a, 14), Ui.dp(a, 11), Ui.dp(a, 12), Ui.dp(a, 11));
        k.setBackground(Ui.ksztalt(a, Ui.KARTA, 14, Ui.OBRYS, 1));
        LinearLayout o = new LinearLayout(a);
        o.setOrientation(LinearLayout.VERTICAL);
        o.setPaddingRelative(0, 0, Ui.dp(a, 10), 0);
        o.addView(Ui.tekst(a, t("ch_skip_t"), 14.5f, Ui.BIALY, true));
        o.addView(Ui.tekst(a, t("ch_skip"), 12.5f, Ui.SZARY, false));
        k.addView(o, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        View prz = Ui.przelacznik(a, pomin, null);
        prz.setClickable(false);
        k.addView(prz);
        k.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pomin = !pomin;
                if (!pomin) odblok[0] = odblok[1] = false;
                l.removeAllViews();
                pola(a, l);
            }
        });
        return k;
    }

    /** Monety / diamenty / paliwo: ikona, nazwa, pole z liczba i przelacznik "nieskonczone". */
    private static LinearLayout karta(final SettingsActivity a, final int nr, final Runnable stan) {
        LinearLayout k = new LinearLayout(a);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(Ui.dp(a, 14), Ui.dp(a, 11), Ui.dp(a, 12), Ui.dp(a, 11));
        k.setBackground(Ui.ksztalt(a, Ui.KARTA, 14, Ui.OBRYS, 1));

        LinearLayout g = new LinearLayout(a);
        g.setGravity(Gravity.CENTER_VERTICAL);
        if (Ui.zegarek) g.setOrientation(LinearLayout.VERTICAL);
        LinearLayout nazwa = Ui.stat(a, ZNAKI[nr], 0, Ui.BIALY, t(NAZWY[nr]), 24, 15.5f);
        g.addView(nazwa, new LinearLayout.LayoutParams(Ui.zegarek ? ViewGroup.LayoutParams.MATCH_PARENT : 0, ViewGroup.LayoutParams.WRAP_CONTENT, Ui.zegarek ? 0 : 1));
        final EditText pole = new EditText(a);
        pole.setInputType(InputType.TYPE_CLASS_NUMBER);
        pole.setFilters(new InputFilter[]{new InputFilter.LengthFilter(String.valueOf(MAKS[nr]).length())});
        pole.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        pole.setSingleLine(true);
        pole.setTextSize(17);
        pole.setTextColor(Ui.BIALY);
        pole.setGravity(Gravity.CENTER);
        pole.setSelectAllOnFocus(true);
        pole.setContentDescription(t(NAZWY[nr]));
        pole.setPadding(Ui.dp(a, 10), Ui.dp(a, 8), Ui.dp(a, 10), Ui.dp(a, 8));
        pole.setBackground(Ui.ksztalt(a, Ui.TLO2, 10, Ui.OBRYS, 1));
        pole.setText(wpisane[nr]);
        g.addView(pole, new LinearLayout.LayoutParams(Ui.zegarek ? ViewGroup.LayoutParams.MATCH_PARENT : Ui.dp(a, 140), ViewGroup.LayoutParams.WRAP_CONTENT));
        k.addView(g);

        final LinearLayout p = new LinearLayout(a);
        p.setGravity(Gravity.CENTER_VERTICAL);
        p.setPadding(0, Ui.dp(a, 10), 0, 0);
        k.addView(p);
        final Runnable przelacznik = new Runnable() {
            @Override
            public void run() {
                p.removeAllViews();
                final boolean wl = wartosc(nr) == MAKS[nr];
                LinearLayout o = new LinearLayout(a);
                o.setOrientation(LinearLayout.VERTICAL);
                o.addView(Ui.tekst(a, t(BEZ_KONCA[nr]), 14, Ui.BIALY, false));
                o.addView(Ui.tekst(a, String.format(t("ch_max"), liczba(MAKS[nr])), 12, Ui.SZARY, false));
                p.addView(o, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                View prz = Ui.przelacznik(a, wl, null);
                prz.setClickable(false);
                p.addView(prz);
                p.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // wylaczenie: z powrotem liczba z zapisu (gdy w zapisie jest juz maksimum - puste pole do wpisania)
                        pole.setText(wl ? (teraz[nr] == MAKS[nr] ? "" : String.valueOf(teraz[nr])) : String.valueOf(MAKS[nr]));
                        pole.setSelection(pole.length());
                    }
                });
            }
        };
        przelacznik.run();
        pole.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable e) {
                boolean bylo = wartosc(nr) == MAKS[nr];
                wpisane[nr] = e.toString();
                if (bylo != (wartosc(nr) == MAKS[nr])) przelacznik.run();
                stan.run();
            }
        });
        return k;
    }

    // ------------------------------------------------------------------ zapis

    private static void zapisz(final SettingsActivity a) {
        if (ChmuraActivity.zajete(a, Gra.PAKIET)) return;
        final int[] nowe = new int[3];
        for (int i = 0; i < 3; i++) nowe[i] = wartosc(i);
        final int[] stare = teraz.clone();
        final boolean skok = pomin;
        // kto juz ma wszystko (odblokowane przed samouczkiem), po pominieciu tez ma wszystko
        final boolean auta = odblok[0] || skok && stare[4] > 0 && stare[3] >= stare[4], lakiery = odblok[1] || skok && stare[6] > 0 && stare[5] >= stare[6];
        final boolean nowa = nowaGra;
        final Context c = a.getApplicationContext();
        final String pakiet = Gra.PAKIET;
        View f = a.getCurrentFocus();
        if (f != null) ((android.view.inputmethod.InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(f.getWindowToken(), 0);
        final AlertDialog czekaj = Ui.czekaj(a, null);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String blad = null;
                try {
                    Bundle b = Gra.wywolaj(c, pakiet, "eksport", null);
                    byte[] zip = b == null ? null : b.getByteArray("zip");
                    boolean mamKopie = false;
                    boolean pusto = nowa && zip != null && Oficjalna.sprawdzZip(zip) < 0;     // sprawdzone jeszcze raz tuz przed wgraniem
                    int[] byly = pusto ? null : odczytaj(zip);
                    boolean miasto = skok && (pusto || byly != null && byly[7] <= 1);      // od razu miasto po samouczku
                    if (miasto && !pusto) mamKopie = Kategorie.dodaj(c, Kategorie.CHEATY, pakiet, zip, false);
                    if (miasto) zip = ZapisStartowy.miasto(c, Gra.wersja(c, pakiet), zip);
                    else if (pusto) zip = ZapisStartowy.zip(Gra.wersja(c, pakiet));
                    if (zip == null || Oficjalna.sprawdzZip(zip) < 0) throw new Exception("export: " + (b == null ? Gra.ostatniBlad : b.getString("blad", "no save")));
                    byte[] n = zmien(zip, new Zmiana() {
                        @Override
                        public byte[] zrob(byte[] u) {
                            return wpisz(u, stare, nowe, auta, lakiery);
                        }
                    });
                    if (!pusto && !miasto) mamKopie = Kategorie.dodaj(c, Kategorie.CHEATY, pakiet, zip, false);
                    Bundle d = new Bundle();
                    d.putByteArray("zip", n);
                    d.putBoolean("bez_kopii", mamKopie);
                    b = Gra.wywolaj(c, pakiet, "import", d);
                    if (b == null || !b.getBoolean("ok")) throw new Exception("import: " + Gra.ostatniBlad);
                    b = Gra.wywolaj(c, pakiet, "eksport", null);
                    int[] po = b == null ? null : odczytaj(b.getByteArray("zip"));
                    for (int i = 0; i < 3; i++)
                        if (po == null || nowe[i] != stare[i] && po[i] != nowe[i]) throw new Exception("check: " + java.util.Arrays.toString(po));
                    if (auta && po[3] < po[4] || lakiery && po[5] < po[6]) throw new Exception("check: " + java.util.Arrays.toString(po));
                } catch (Throwable e) {
                    blad = String.valueOf(e);
                }
                final String w = blad;
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        teraz = null;      // zakladka wczyta liczby z gry
                        gra = null;
                        if (a.isFinishing()) return;
                        a.przebuduj();
                        if (w != null) Ui.bladZRaportem(a, t("failed"), "cheats: " + w);
                        else Ui.info(a, nowa ? t("ch_new_ok") : String.format(t("ch_done"), t("backups")));
                    }
                });
            }
        }, "cfal-cheaty").start();
    }

    /** {monety, diamenty, paliwo, auta, wszystkie auta, lakiery, wszystkie lakiery, poziom} z ZIP-a zapisu albo null (0 = nie da sie policzyc). */
    private static int[] odczytaj(byte[] zip) {
        if (zip == null) return null;
        try {
            LinkedHashMap<String, byte[]> p = ZapisDla130.rozpakuj(zip);
            List<byte[]> klucze = ZapisDla130.klucze(p);
            for (Map.Entry<String, byte[]> e : p.entrySet()) {
                if (!ZapisDla130.nazwa(e.getKey()).equals("udsf.sav")) continue;
                byte[][] r = ZapisDla130.odszyfruj(e.getValue(), klucze);
                if (r != null) return liczby(r[0]);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int[] liczby(byte[] u) {
        int[] s = Statystyki.liczby(u);
        int p = Statystyki.paliwo(u);
        if (s == null || p < 0) return null;
        int[] o = Odblokuj.ile(u);
        return o == null ? new int[]{s[1], s[2], p, 0, 0, 0, 0, s[0]} : new int[]{s[1], s[2], p, o[0], o[1], o[2], o[3], s[0]};
    }

    private interface Zmiana {
        byte[] zrob(byte[] udsf);      // null = nieznany uklad
    }

    /** Menu debug: zdejmuje znak "Zapis z cheatami" z obecnego zapisu wybranej gry (liczby i auta zostaja). potem dostaje wynik po angielsku. */
    static void usunZnak(final DebugActivity a, final Gra.Wynik potem) {
        final Context c = a.getApplicationContext();
        final String pakiet = Gra.PAKIET;
        final AlertDialog czekaj = Ui.czekaj(a, null);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String w;
                try {
                    byte[] zip = eksport(c, pakiet);
                    if (!oznaczony(zip)) w = "No cheat mark in this save";
                    else {
                        Bundle d = new Bundle();
                        d.putByteArray("zip", zmien(zip, new Zmiana() {
                            @Override
                            public byte[] zrob(byte[] u) {
                                if (liczby(u) == null) return null;
                                byte[] n = u.clone();
                                n[7] &= ~Odblokuj.ZNAK;
                                return n;
                            }
                        }));
                        Bundle b = Gra.wywolaj(c, pakiet, "import", d);
                        if (b == null || !b.getBoolean("ok")) throw new Exception("import: " + Gra.ostatniBlad);
                        if (oznaczony(eksport(c, pakiet))) throw new Exception("mark is still there");
                        w = "Cheat mark removed";
                    }
                } catch (Throwable e) {
                    w = "Failed: " + e.getMessage();
                }
                final Bundle o = new Bundle();
                o.putString("tekst", w);
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        teraz = null;
                        gra = null;
                        if (!a.isFinishing()) potem.gotowe(o);
                    }
                });
            }
        }, "cfal-znak").start();
    }

    private static byte[] eksport(Context c, String pakiet) throws Exception {
        Bundle b = Gra.wywolaj(c, pakiet, "eksport", null);
        byte[] zip = b == null ? null : b.getByteArray("zip");
        if (zip == null || Oficjalna.sprawdzZip(zip) < 0) throw new Exception("no save");
        return zip;
    }

    private static boolean oznaczony(byte[] zip) throws Exception {
        LinkedHashMap<String, byte[]> p = ZapisDla130.rozpakuj(zip);
        for (Map.Entry<String, byte[]> e : p.entrySet()) {
            if (!ZapisDla130.nazwa(e.getKey()).equals("udsf.sav")) continue;
            byte[][] r = ZapisDla130.odszyfruj(e.getValue(), ZapisDla130.klucze(p));
            if (r != null) return Odblokuj.oznaczony(r[0]);
        }
        throw new Exception("can't read the save");
    }

    /** ZIP ze zmienionym udsf.sav (i jego drugimi kopiami). Wyjatek = nieznany uklad, nic nie wgrywamy. */
    private static byte[] zmien(byte[] zip, Zmiana zm) throws Exception {
        LinkedHashMap<String, byte[]> p = ZapisDla130.rozpakuj(zip);
        List<byte[]> klucze = ZapisDla130.klucze(p);
        boolean ok = false;
        for (Map.Entry<String, byte[]> e : p.entrySet()) {
            String n = ZapisDla130.nazwa(e.getKey());
            boolean glowny = n.equals("udsf.sav");
            if (!glowny && !n.equals("ogsf.sav") && !n.equals("GameSave.dat") && !n.equals("backupSaveFile.dat")) continue;
            byte[][] r = ZapisDla130.odszyfruj(e.getValue(), klucze);
            if (r == null) {
                if (glowny) throw new Exception("udsf.sav: key");
                continue;
            }
            byte[] d = glowny ? zm.zrob(r[0]) : drugaKopia(r[0], zm);
            if (d == null) {
                if (glowny) throw new Exception("udsf.sav: format " + Statystyki.le(r[0], 0));
                continue;
            }
            byte[] z = Statystyki.zaszyfruj(d, r[1], ZapisDla130.koniec(e.getValue()));
            if (!java.util.Arrays.equals(d, Statystyki.odszyfruj(z, r[1]))) throw new Exception(n + ": encrypt");
            e.setValue(z);
            ok |= glowny;
        }
        if (!ok) throw new Exception("no udsf.sav");
        return ZapisDla130.spakujZip(p);
    }

    private static byte[] wpisz(byte[] u, int[] stare, int[] nowe, boolean auta, boolean lakiery) {
        if (liczby(u) == null) return null;
        byte[] d = u.clone();
        boolean kod = Statystyki.le(u, 0) <= 33;
        for (int i = 0; i < 3; i++) {
            if (nowe[i] == stare[i]) continue;
            int v = kod ? Integer.rotateLeft(nowe[i], 5) ^ 0xBAADF00D : nowe[i];
            for (int k = 0; k < 4; k++) d[MIEJSCA[i] + k] = (byte) (v >>> (8 * k));
        }
        if (Statystyki.le(u, 0) < 49) {
            // 1.2.2b, 1.1.0g i 1.0.1g przed samouczkiem: lista samouczkow (u32 @4) = 0 -> gra przy starcie kasuje udsf.sav,
            // a bajt 8 = 0 ("nic jeszcze nie dostal") -> kwoty wracaja do 5000/50. Bit 30 nie nalezy do zadnego samouczka (sa kroki 0-22).
            if (Statystyki.le(u, 4) == 0) d[7] = 0x40;
            d[8] = 1;
        }
        d[7] |= Odblokuj.ZNAK;      // "Zapis z cheatami" - zostaje (zdejmuje go tylko menu debug)
        return Odblokuj.dodaj(d, auta, lakiery);
    }

    /** ogsf.sav / GameSave.dat: JSON z "udsf.sav" w base64. null = bez zmian. */
    private static byte[] drugaKopia(byte[] d, Zmiana zm) throws Exception {
        String s = new String(d, "ISO-8859-1");
        int a = s.indexOf("\"udsf.sav\"");
        if (a < 0) return null;
        a = s.indexOf('"', s.indexOf(':', a + 10)) + 1;
        int b = s.indexOf('"', a);
        byte[] n = zm.zrob(Base64.decode(s.substring(a, b).replace("\\/", "/"), Base64.DEFAULT));
        return n == null ? null : (s.substring(0, a) + Base64.encodeToString(n, Base64.NO_WRAP) + s.substring(b)).getBytes("ISO-8859-1");
    }
}
