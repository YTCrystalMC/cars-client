package com.crystalmc.carsclient;

import android.content.Intent;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Ustawienia: Wyglad (motyw, kolor, napisy, obracanie), Jezyk, Cheaty (Cheaty.java), Aktualizacje, O aplikacji (zgloszenie bledu). */
public final class SettingsActivity extends Baza {
    private static int karta = 0;     // 0 wyglad, 1 jezyk, 2 aktualizacje, 3 o aplikacji, 4 cheaty
    private static final int[] KOLEJNOSC = {0, 1, 4, 2, 3};
    private int klikniecia = 0;
    private long ostatnieKlikniecie = 0;

    @Override
    protected int zakladka() {
        return USTAWIENIA;
    }

    @Override
    protected void onResume() {
        super.onResume();
        Gra.wczytaj(this);
        zbuduj();
    }

    @Override
    protected void przebuduj() {
        zbuduj();
    }

    /** Start -> "Cheaty" na karcie zapisu. */
    static void cheaty(android.app.Activity a) {
        karta = 4;
        Baza.zapomnijZrzuty();     // podglad przy przesuwaniu pokazywalby poprzednia zakladke
        Baza.idz(a, USTAWIENIA);
    }

    /** "Anuluj" w oknie "Wlaczyc cheaty?": na Start, a Ustawienia otworza sie nastepnym razem na Wygladzie. */
    void zCheatowNaStart() {
        karta = 0;
        Baza.zapomnijZrzuty();
        Baza.idz(this, START);
    }

    @Override
    protected void onDestroy() {
        Cheaty.zamknij(this);
        super.onDestroy();
    }

    private SharedPreferences p() {
        return Gra.ustawieniaAplikacji(this);
    }

    /** Zmiana wygladu: zapis, przeliczenie kolorow i odbudowa wszystkich otwartych ekranow. */
    private void zmieniono() {
        Ui.zastosuj(this);
        Ui.wersja++;
        recreate();
    }

    private void zbuduj() {
        final boolean bezCh = Gra.bezCheatow(this);
        if (bezCh && karta == 4) karta = 0;
        final ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(LinearLayout.VERTICAL);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kor.addView(karta == 4 ? Ui.naglowekGry(this, t("settings"), null) : Ui.naglowek(this, t("settings"), null));   // cheaty dotycza wybranej gry

        // zakladki
        final HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        final LinearLayout zak = new LinearLayout(this);
        zak.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), Ui.dp(this, 10));
        String[] nazwy = {t("appearance"), t("language"), t("updates") + (Aktualizacje.czeka(this) ? "  ●" : ""), t("about"), t("cheats")};
        for (final int i : KOLEJNOSC) {
            if (bezCh && i == 4) continue;
            final int nr = i;
            boolean w = i == karta;
            final TextView z = Ui.tekst(this, nazwy[i], 13.5f, w ? Ui.NA_AKCENCIE : Ui.SZARY, w);
            z.setPadding(Ui.dp(this, 14), Ui.dp(this, 7), Ui.dp(this, 14), Ui.dp(this, 7));
            z.setBackground(Ui.klikalny(this, Ui.ksztalt(this, w ? Ui.AKCENT : Ui.KARTA, 18, w ? Ui.AKCENT : Ui.OBRYS, 1), 18));
            z.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (nr == karta) return;
                    karta = nr;
                    if (!wolny(SettingsActivity.this)) {
                        zbuduj();
                        return;
                    }
                    // slaby sprzet: najpierw zaznaczenie, tresc (np. 32 jezyki) klatke pozniej
                    for (int j = 0; j < zak.getChildCount(); j++) {
                        TextView x = (TextView) zak.getChildAt(j);
                        boolean ten = x == v;
                        x.setTextColor(ten ? Ui.NA_AKCENCIE : Ui.SZARY);
                        x.setBackground(Ui.ksztalt(SettingsActivity.this, ten ? Ui.AKCENT : Ui.KARTA, 18, ten ? Ui.AKCENT : Ui.OBRYS, 1));
                    }
                    sv.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (karta == nr && !isFinishing()) zbuduj();
                        }
                    }, 34);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(Ui.dp(this, 8));
            zak.addView(z, lp);
            if (w) hs.post(new Runnable() {      // wybrana zakladka ma byc widoczna (waski ekran)
                @Override
                public void run() {
                    hs.scrollTo(Math.max(0, z.getLeft() + z.getWidth() / 2 - hs.getWidth() / 2), 0);
                }
            });
        }
        hs.addView(zak);
        kor.addView(hs);

        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 16));
        kor.addView(l);
        if (karta == 0) wyglad(l);
        else if (karta == 1) jezyki(l);
        else if (karta == 2) aktualizacje(l);
        else if (karta == 4) Cheaty.zbuduj(this, l);
        else oAplikacji(l);
        setContentView(sv);
    }

    // ---------- Wyglad ----------

    private void wyglad(LinearLayout l) {
        final int motyw = p().getInt("motyw", Ui.MOTYW_DOMYSLNY);
        l.addView(Ui.opcjaSegmenty(this, t("theme"), t("theme_desc"),
                Ui.segmenty(this, new String[]{t("theme_system"), t("theme_light"), t("theme_dark"), "OLED"}, motyw, new Ui.Wybor() {
                    @Override
                    public void wybrano(int nr) {
                        if (nr == motyw) return;
                        p().edit().putInt("motyw", nr).apply();
                        zmieniono();
                    }
                })));

        // kolory zaznaczen
        LinearLayout kolory = new LinearLayout(this);
        kolory.setOrientation(LinearLayout.VERTICAL);
        kolory.setPadding(Ui.dp(this, 14), Ui.dp(this, 11), Ui.dp(this, 12), Ui.dp(this, 12));
        kolory.setBackground(Ui.ksztalt(this, Ui.KARTA, 14, Ui.OBRYS, 1));
        kolory.addView(Ui.tekst(this, t("accent"), 15.5f, Ui.BIALY, true));
        kolory.addView(Ui.tekst(this, t("accent_desc"), 12.5f, Ui.SZARY, false));
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, Ui.dp(this, 10), 0, 0);
        int akc = p().getInt("akcent", Ui.AKCENT_DOMYSLNY);
        boolean sys = Ui.systemowyAkcentDostepny();
        if (!sys && akc == 0) akc = 1;    // bez Androida 12: "systemowy" = zielony
        for (int i = sys ? 0 : 1; i < Ui.AKCENTY.length; i++) {
            final int nr = i;
            final boolean wyb = i == akc;
            int kolor = i == 0 ? Ui.AKCENT : Ui.AKCENTY[i];
            if (i == 0 && akc != 0) {
                // podglad koloru systemowego bez zmiany biezacego
                try {
                    kolor = getResources().getColor(Ui.ciemny ? android.R.color.system_accent1_400 : android.R.color.system_accent1_600, null);
                } catch (Throwable ignored) {
                }
            }
            TextView k = Ui.tekst(this, i == 0 ? t("theme_system") : (wyb ? "✓" : ""), i == 0 ? 11.5f : 15, Ui.NA_AKCENCIE, true);
            k.setGravity(Gravity.CENTER);
            k.setBackground(Ui.klikalny(this, Ui.ksztalt(this, kolor, 17, Ui.BIALY, wyb ? 3 : 0), 17));
            if (i == 0) {
                k.setText((wyb ? "✓ " : "") + t("theme_system"));
                k.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
            }
            k.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (wyb) return;
                    p().edit().putInt("akcent", nr).apply();
                    zmieniono();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(i == 0 ? ViewGroup.LayoutParams.WRAP_CONTENT : Ui.dp(this, 34), Ui.dp(this, 34));
            lp.setMarginEnd(Ui.dp(this, 10));
            r.addView(k, lp);
        }
        hs.addView(r);
        kolory.addView(hs);
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        kp.bottomMargin = Ui.dp(this, 8);
        l.addView(kolory, kp);

        if (!Ui.zegarek) l.addView(Ui.opcjaWl(this, t("labels"), t("labels_desc"), Ui.napisy, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                p().edit().putBoolean("napisy", !Ui.napisy).apply();
                zmieniono();
            }
        }));
        if (!Ui.zegarek) l.addView(Ui.opcjaWl(this, t("rotation"), t("rotation_desc"), Ui.obrot, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                p().edit().putBoolean("obrot", !Ui.obrot).apply();
                Ui.zastosuj(SettingsActivity.this);
                Ui.wersja++;
                Baza.ustawObrot(SettingsActivity.this);
                zbuduj();
            }
        }));
        final boolean wszystkie = Gra.wszystkieBity(this);
        l.addView(Ui.opcjaWl(this, t("all_bits"), t("all_bits_desc"), wszystkie, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                p().edit().putBoolean("wszystkie_bity", !wszystkie).apply();
                zbuduj();
            }
        }));
        final boolean bezCh = Gra.bezCheatow(this);
        l.addView(Ui.opcjaWl(this, t("ch_hide"), t("ch_hide_d"), bezCh, new View.OnClickListener() {
            @Override
            public void onClick(View v) {      // zgoda tez znika: po wlaczeniu z powrotem okno "Wlaczyc cheaty?" zapyta od nowa
                p().edit().putBoolean("bez_cheatow", !bezCh).putBoolean("cheaty_zgoda", false).apply();
                Ui.wersja++;
                Baza.zapomnijZrzuty();
                zbuduj();
            }
        }));
    }

    // ---------- Jezyk ----------

    private void jezyki(LinearLayout l) {
        boolean auto = "auto".equals(Gra.wyborJezyka);
        String sys = Teksty.systemowy();
        String opisAuto = sys == null ? t("lang_unsupported") : nazwa(Teksty.indeks(sys));
        l.addView(pozycjaJezyka(t("lang_auto"), opisAuto, auto, "auto"));
        int kol = Ui.zegarek ? 1 : poziomo() ? 3 : 2;
        LinearLayout rzad = null;
        for (int i = 0; i < Teksty.KODY.length; i++) {
            if (i % kol == 0) {
                rzad = new LinearLayout(this);
                l.addView(rzad);
            }
            View w = pozycjaJezyka(nazwa(i), null, !auto && Teksty.KODY[i].equals(Gra.jezyk), Teksty.KODY[i]);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.setMarginEnd(i % kol == kol - 1 ? 0 : Ui.dp(this, 8));
            rzad.addView(w, lp);
        }
        int reszta = Teksty.KODY.length % kol;
        if (reszta != 0) for (int i = reszta; i < kol; i++) rzad.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
    }

    /** Nazwa jezyka i flaga PO nazwie (prosba YTCrystalMC). */
    private static String nazwa(int i) {
        return Teksty.NAZWY[i] + "  " + Teksty.FLAGI[i];
    }

    private View pozycjaJezyka(String tytul, String opis, boolean wyb, final String kod) {
        LinearLayout w = new LinearLayout(this);
        w.setGravity(Gravity.CENTER_VERTICAL);
        w.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        w.setBackground(Ui.klikalny(this, Ui.ksztalt(this, wyb ? Ui.KARTA_WYB : Ui.KARTA, 12, wyb ? Ui.AKCENT : Ui.OBRYS, wyb ? 2 : 1), 12));
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.addView(Ui.tekst(this, tytul, 14.5f, Ui.BIALY, wyb));
        if (opis != null) k.addView(Ui.tekst(this, opis, 12.5f, Ui.SZARY, false));
        w.addView(k, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (wyb) w.addView(Ui.tekst(this, "✓", 16, Ui.AKCENT, true));
        w.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Gra.wyborJezyka = kod;
                Gra.jezyk = "auto".equals(kod) ? Teksty.domyslny() : kod;
                Gra.zapiszLokalnie(SettingsActivity.this);
                Ui.wersja++;
                recreate();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 8);
        w.setLayoutParams(lp);
        return w;
    }

    // ---------- Aktualizacje ----------

    private void aktualizacje(LinearLayout l) {
        long czas = Aktualizacje.ostatnieSprawdzenie(this);
        String kiedy = czas == 0 ? t("never") : android.text.format.DateFormat.getDateFormat(this).format(new java.util.Date(czas))
                + " " + android.text.format.DateFormat.getTimeFormat(this).format(new java.util.Date(czas));
        l.addView(Ui.opcja(this, "Cars Client " + Aktualizacje.wersjaAplikacji(this), String.format(t("last_check"), kiedy),
                Ui.przycisk(this, t("check_now"), true, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Aktualizacje.sprawdz(SettingsActivity.this);
                        zbuduj();
                    }
                })));
        final boolean auto = p().getBoolean("akt_auto", true);
        l.addView(Ui.opcjaWl(this, t("auto_check"), t("auto_check_desc"), auto, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                p().edit().putBoolean("akt_auto", !auto).apply();
                zbuduj();
            }
        }));
        // domyslna instalacja pobranych gier i aktualizacji (rozwijana lista)
        final TextView wyb = Ui.przycisk(this, t(Pobieranie.NAZWY_METOD[Pobieranie.metoda(this)]) + "  ▾", false, null);
        wyb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                android.widget.PopupMenu m = new android.widget.PopupMenu(SettingsActivity.this, wyb);
                for (int i = 0; i < Pobieranie.NAZWY_METOD.length; i++) m.getMenu().add(0, i, i, t(Pobieranie.NAZWY_METOD[i]));
                m.setOnMenuItemClickListener(new android.widget.PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(android.view.MenuItem it) {
                        Pobieranie.ustawMetode(SettingsActivity.this, it.getItemId());
                        zbuduj();
                        Pobieranie.zgodaZGory(SettingsActivity.this, it.getItemId());   // od razu okno roota / Shizuku
                        return true;
                    }
                });
                m.show();
            }
        });
        l.addView(Ui.opcja(this, t("inst_default"), t("inst_desc"), wyb));
        LinearLayout zr = new LinearLayout(this);
        zr.setOrientation(LinearLayout.VERTICAL);
        zr.setPadding(Ui.dp(this, 14), Ui.dp(this, 6), Ui.dp(this, 14), Ui.dp(this, 6));
        zr.setBackground(Ui.ksztalt(this, Ui.KARTA, 14, Ui.OBRYS, 1));
        for (int i = 0; i < Aktualizacje.ZRODLA.length; i++) {
            LinearLayout w = new LinearLayout(this);
            w.setGravity(Gravity.CENTER_VERTICAL);
            w.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
            TextView nr = Ui.tekst(this, String.valueOf(i + 1), 12, Ui.NA_AKCENCIE, true);
            nr.setGravity(Gravity.CENTER);
            nr.setBackground(Ui.ksztalt(this, Ui.AKCENT, 11, 0, 0));
            w.addView(nr, new LinearLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22)));
            TextView n = Ui.tekst(this, Aktualizacje.ZRODLA[i], 15, Ui.BIALY, true);
            n.setPaddingRelative(Ui.dp(this, 12), 0, 0, 0);
            w.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            w.addView(Ui.chip(this, Aktualizacje.LINKI[i].length() > 0 ? "✓" : t("soon"), false));
            zr.addView(w);
        }
        l.addView(zr);
    }

    // ---------- O aplikacji ----------

    private void oAplikacji(LinearLayout l) {
        // 14.12: bez zdjecia - tylko wersja aplikacji i "Zglos blad"
        LinearLayout k = new LinearLayout(this);
        k.setGravity(Gravity.CENTER_VERTICAL);
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        k.setBackground(Ui.klikalny(this, Ui.ksztalt(this, Ui.KARTA, 14, Ui.OBRYS, 1), 14));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo_k);
        k.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 52), Ui.dp(this, 52)));
        LinearLayout kol = new LinearLayout(this);
        kol.setOrientation(LinearLayout.VERTICAL);
        kol.setPaddingRelative(Ui.dp(this, 14), 0, 0, 0);
        kol.addView(Ui.tekst(this, "Cars Client " + Aktualizacje.wersjaAplikacji(this), 17, Ui.BIALY, true));
        kol.addView(Ui.tekst(this, t("developer") + ": YTCrystalMC", 13.5f, Ui.SZARY, false));
        kol.addView(Ui.tekst(this, "Cars: Fast as Lightning 1.3.4d, 1.3.0v, 1.2.2b, 1.1.0g, 1.0.1g", 12, Ui.CIEMNOSZARY, false));
        k.addView(kol);
        // menu debug: 20 stukniec w "YTCrystalMC"
        k.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long teraz = System.currentTimeMillis();
                if (teraz - ostatnieKlikniecie > 1500) klikniecia = 0;
                ostatnieKlikniecie = teraz;
                klikniecia++;
                if (klikniecia >= 20) {
                    klikniecia = 0;
                    startActivity(new Intent(SettingsActivity.this, DebugActivity.class));
                } else if (klikniecia >= 15) {
                    Ui.komunikat(SettingsActivity.this, String.valueOf(20 - klikniecia));
                }
            }
        });
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        kp.bottomMargin = Ui.dp(this, 8);
        l.addView(k, kp);

        l.addView(Ui.wiersz(this, "🐞", t("report"), t("report_desc"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Raport.wyslij(SettingsActivity.this, "user", null);
            }
        }));
        TextView z = Ui.tekst(this, "Unofficial fan-made tool for Cars: Fast as Lightning.\nNot affiliated with Gameloft or Disney/Pixar.",
                12, Ui.CIEMNOSZARY, false);
        z.setPadding(Ui.dp(this, 4), Ui.dp(this, 6), Ui.dp(this, 4), 0);
        l.addView(z);
    }
}
