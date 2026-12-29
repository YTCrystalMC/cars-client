package com.crystalmc.carsclient;

import android.content.Intent;
import android.graphics.Typeface;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Ekran: wybor trybu obrazu (Klasyczny 16:9 / Pelny ekran) + Zaawansowane + Zastosuj i graj (dawny ekran glowny). */
public final class EkranActivity extends Baza {
    private final LinearLayout[] karty = new LinearLayout[3];
    private final TextView[] znaczki = new TextView[3];

    @Override
    protected int zakladka() {
        return EKRAN;
    }

    @Override
    protected void onResume() {
        super.onResume();
        Gra.wczytaj(this);
        zmianaGry();
    }

    /** Ekran pokazuje od razu to, co wiemy, a potem prawdziwe ustawienia z gry. */
    @Override
    void zmianaGry() {
        zbuduj();
        final int t0 = Gra.tryb, w0 = Gra.wysokosc, m0 = Gra.motyw, a0 = Gra.motywAuto, g0 = Gra.grafika;
        final boolean au0 = Gra.auta, aj0 = Gra.autaJest;
        final boolean ms0 = Gra.motywy, gj0 = Gra.grafikaJest, ez0 = Gra.ekranZegarka;
        Gra.synchronizuj(this, new Runnable() {
            @Override
            public void run() {
                if (Gra.tryb != t0 || Gra.wysokosc != w0 || Gra.motyw != m0 || Gra.motywAuto != a0 || Gra.motywy != ms0
                        || Gra.grafika != g0 || Gra.grafikaJest != gj0 || Gra.auta != au0 || Gra.autaJest != aj0 || Gra.ekranZegarka != ez0) zbuduj();
            }
        });
    }

    @Override
    protected void przebuduj() {
        zbuduj();
    }

    private void zbuduj() {
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setFillViewport(true);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(LinearLayout.VERTICAL);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kor.addView(Ui.naglowekGry(this, t("nav_display"), t("display_sub")));

        if (Gra.stan(this) == Gra.OFICJALNA) {
            TextView of = Ui.tekst(this, Ui.emoji("ℹ", "💡") + "  " + t("official_hint"), 14, Ui.OSTRZ_TEKST, false);
            of.setGravity(Gravity.CENTER);
            of.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 10));
            of.setBackground(Ui.klikalny(this, Ui.ksztalt(this, Ui.OSTRZ_TLO, 14, Ui.ZLOTY, 2f), 14));
            of.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Ui.bladGry(EkranActivity.this, Gra.OFICJALNA);
                }
            });
            LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            op.setMargins(Ui.dp(this, 18), Ui.dp(this, 4), Ui.dp(this, 18), 0);
            kor.addView(of, op);
        }

        boolean poz = poziomo();
        LinearLayout rzad = new LinearLayout(this);
        rzad.setOrientation(poz ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        rzad.setPadding(Ui.dp(this, 10), Ui.dp(this, 4), Ui.dp(this, 10), Ui.dp(this, 2));
        // zegarek: caly obraz (0) / pelna szerokosc (2) / na cala tarcze (1); telefon: 16:9 (0) / pelny ekran (1)
        for (int i : Ui.prawdziwyZegarek ? new int[]{0, 2, 1} : new int[]{0, 1}) {
            LinearLayout k = karta(i);
            LinearLayout.LayoutParams lp = poz
                    ? new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1)
                    : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            int mg = Ui.dp(this, 6);
            lp.setMargins(mg, mg, mg, mg);
            rzad.addView(k, lp);
        }
        // zegarek ze starsza gra: tryby obrazu nic by nie zmienily
        if (!Ui.prawdziwyZegarek || Gra.ekranZegarka || Gra.stan(this) != Gra.OK) kor.addView(rzad);

        LinearLayout dol = new LinearLayout(this);
        dol.setOrientation(LinearLayout.VERTICAL);
        dol.setPadding(Ui.dp(this, 16), Ui.dp(this, 4), Ui.dp(this, 16), Ui.dp(this, 14));
        if (Gra.wysokosc > 0) {
            TextView r = Ui.tekst(this, "⚠  " + String.format(t("exp_active"), Gra.wysokosc + "p"), 14, Ui.OSTRZ_TEKST, false);
            r.setGravity(Gravity.CENTER);
            r.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 10));
            r.setBackground(Ui.ksztalt(this, Ui.OSTRZ_TLO, 14, Ui.ZLOTY, 2f));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rp.bottomMargin = Ui.dp(this, 8);
            dol.addView(r, rp);
        }
        if (Gra.grafikaJest) dol.addView(grafika());
        if (Gra.motywy) {
            dol.addView(Ui.wiersz(this, Ui.emoji("🎄", "★"), TekstyMotyw.t(0), TekstyMotyw.nazwa(Gra.motyw), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    wybierzMotyw();
                }
            }));
        }
        String rozd = Gra.wysokosc > 0 ? Gra.wysokosc + "p" : t("native");
        // zegarek: obraz ma ok. 215 px wysokosci, nizsze rozdzielczosci nie maja sensu
        if (!Ui.prawdziwyZegarek) dol.addView(Ui.wiersz(this, Ui.emoji("🛠", "🔧"), t("advanced"), t("advanced_desc") + " · " + rozd, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(EkranActivity.this, AdvancedActivity.class));
            }
        }));
        TextView graj = Ui.tekst(this, "▶  " + t("play"), 17, Ui.NA_AKCENCIE, true);
        graj.setGravity(Gravity.CENTER);
        graj.setBackground(Ui.klikalny(this, Ui.ksztalt(this, Ui.AKCENT, 26, 0, 0), 26));
        graj.setPadding(Ui.dp(this, 24), Ui.dp(this, 12), Ui.dp(this, 24), Ui.dp(this, 12));
        graj.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Gra.uruchom(EkranActivity.this);
            }
        });
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gp.gravity = Gravity.CENTER_HORIZONTAL;
        gp.topMargin = Ui.dp(this, 6);
        dol.addView(graj, gp);
        kor.addView(dol);
        setContentView(sv);
        odswiez();
    }

    /**
     * Tryb grafiki (19.12): Wydajnosc / Normalna - przelacznik z pigulka, ktora przejezdza do wybranego.
     * Gra zmienia GameOptions.json w pamieci przy starcie (CfalGrafika). "Jakosci" nie ma: opcje gry nic widocznego nie daja.
     */
    private View grafika() {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        k.setBackground(Ui.ksztalt(this, Ui.KARTA, 18, Ui.OBRYS, 1));
        LinearLayout tyt = new LinearLayout(this);
        tyt.setOrientation(LinearLayout.HORIZONTAL);
        tyt.setGravity(Gravity.CENTER_VERTICAL);
        tyt.addView(Ui.tekst(this, Ui.emoji("⚡", "★") + "  " + TekstyGrafika.t(0), 16, Ui.BIALY, true));
        TextView kiedy = Ui.tekst(this, "  · " + TekstyMotyw.t(1), 12, Ui.CIEMNOSZARY, false);
        kiedy.setSingleLine(true);
        kiedy.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tyt.addView(kiedy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        k.addView(tyt);

        // kolejnosc na ekranie: Wydajnosc | Normalna (numery trybow 1, 0)
        final int[] tryby = {1, 0};
        final FrameLayout seg = new FrameLayout(this);
        seg.setBackground(Ui.ksztalt(this, Ui.TLO2, 14, 0, 0));
        seg.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
        final View pig = new View(this);
        pig.setBackground(Ui.ksztalt(this, Ui.AKCENT, 11, 0, 0));
        seg.addView(pig, new FrameLayout.LayoutParams(1, 1, Gravity.TOP | Gravity.LEFT));   // rozmiar ustawia przesunPigulke
        final LinearLayout rz = new LinearLayout(this);
        rz.setOrientation(LinearLayout.HORIZONTAL);
        seg.addView(rz, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final TextView[] opcje = new TextView[tryby.length];
        final TextView opis = Ui.tekst(this, TekstyGrafika.opis(Gra.grafika), 13, Ui.SZARY, false);
        final LinearLayout auta = new LinearLayout(this);
        wierszAut(auta, opis);
        for (int i = 0; i < tryby.length; i++) {
            final int tr = tryby[i];
            TextView o = Ui.tekst(this, TekstyGrafika.nazwa(tr), 14, Ui.SZARY, true);
            o.setGravity(Gravity.CENTER);
            o.setSingleLine(true);
            o.setEllipsize(android.text.TextUtils.TruncateAt.END);
            o.setPadding(Ui.dp(this, 6), Ui.dp(this, 9), Ui.dp(this, 6), Ui.dp(this, 9));
            o.setBackground(Ui.klikalny(this, Ui.ksztalt(this, 0, 11, 0, 0), 11));
            o.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Gra.grafika == tr) return;
                    Gra.grafika = tr;
                    przesunPigulke(pig, opcje, tryby, true);
                    opis.setText(TekstyGrafika.opis(tr));
                    wierszAut(auta, opis);
                    Gra.wyslij(EkranActivity.this, TekstyMotyw.t(1));
                }
            });
            opcje[i] = o;
            rz.addView(o, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        pigulka = new Runnable() {
            @Override
            public void run() {
                przesunPigulke(pig, opcje, tryby, false);
            }
        };
        rz.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                przesunPigulke(pig, opcje, tryby, false);
            }
        });
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.topMargin = Ui.dp(this, 10);
        k.addView(seg, sp);
        opis.setPadding(Ui.dp(this, 2), Ui.dp(this, 8), Ui.dp(this, 2), 0);
        k.addView(opis);
        k.addView(auta);
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        kp.bottomMargin = Ui.dp(this, 8);
        k.setLayoutParams(kp);
        return k;
    }

    /** Przelacznik "Wszystkie auta w miescie" - tylko przy Wydajnosci i gdy gra go zna. */
    private void wierszAut(final LinearLayout w, final TextView opis) {
        w.removeAllViews();
        w.setVisibility(Gra.autaJest && Gra.grafika == 1 ? View.VISIBLE : View.GONE);
        w.setOrientation(LinearLayout.HORIZONTAL);
        w.setGravity(Gravity.CENTER_VERTICAL);
        w.setPadding(Ui.dp(this, 2), Ui.dp(this, 10), Ui.dp(this, 2), 0);
        LinearLayout n = new LinearLayout(this);
        n.setOrientation(LinearLayout.VERTICAL);
        n.addView(Ui.tekst(this, TekstyGrafika.auta(0), 14, Ui.BIALY, true));
        n.addView(Ui.tekst(this, TekstyGrafika.auta(1), 12, Ui.SZARY, false));
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        np.setMarginEnd(Ui.dp(this, 10));
        w.addView(n, np);
        View p = Ui.przelacznik(this, Gra.auta, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Gra.auta = !Gra.auta;
                opis.setText(TekstyGrafika.opis(Gra.grafika));
                wierszAut(w, opis);
                Gra.wyslij(EkranActivity.this, TekstyMotyw.t(1));
            }
        });
        p.setContentDescription(TekstyGrafika.auta(0));
        w.addView(p);
    }

    /** Obrazek zakladki robiony w tle: zaznaczenie od razu na miejscu. */
    private Runnable pigulka;

    @Override
    protected void poUlozeniu() {
        if (pigulka != null) pigulka.run();
    }

    private void przesunPigulke(View pig, TextView[] opcje, int[] tryby, boolean plynnie) {
        int i = 0;
        for (int j = 0; j < tryby.length; j++) if (tryby[j] == Gra.grafika) i = j;
        TextView o = opcje[i];
        if (o.getWidth() == 0) return;
        ViewGroup.LayoutParams lp = pig.getLayoutParams();
        if (lp.width != o.getWidth() || lp.height != o.getHeight()) {
            lp.width = o.getWidth();
            lp.height = o.getHeight();
        }
        // rozmiar od razu, bez czekania na nastepne ukladanie (inaczej zaznaczenie znikalo na klatke po otwarciu ekranu)
        if (pig.getWidth() != lp.width || pig.getHeight() != lp.height)
            pig.layout(pig.getLeft(), pig.getTop(), pig.getLeft() + lp.width, pig.getTop() + lp.height);
        float x = o.getLeft();
        if (plynnie) pig.animate().translationX(x).setDuration(260).setInterpolator(new android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f)).start();
        else pig.setTranslationX(x);
        for (int j = 0; j < opcje.length; j++) opcje[j].setTextColor(j == i ? Ui.NA_AKCENCIE : Ui.SZARY);
    }

    /** Motyw miasta: gra naklada go przy nastepnym starcie (CfalMotyw), zapis gry sie nie zmienia. */
    private void wybierzMotyw() {
        // "Automatyczny" na gorze listy (tylko gdy gra go ma), potem motywy w kolejnosci numerow
        final int p = Gra.motywAuto >= 0 ? 1 : 0;
        final int[] numery = TekstyMotyw.lista(p == 1);
        String[] n = new String[numery.length];
        int z = -1;
        for (int i = 0; i < n.length; i++) {
            n[i] = TekstyMotyw.nazwa(numery[i]);
            if (numery[i] == Gra.motyw) z = i;
        }
        final int zazn = z;
        final android.app.AlertDialog okno = new android.app.AlertDialog.Builder(this, Ui.dialog())
                .setTitle(TekstyMotyw.t(0))
                .setSingleChoiceItems(n, zazn, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int poz) {
                        int nr = numery[poz];
                        d.dismiss();
                        if (nr == Gra.motyw) return;
                        Gra.motyw = nr;
                        zbuduj();
                        Gra.wyslij(EkranActivity.this, TekstyMotyw.t(1));
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        // lista otwierala sie na zaznaczonym i zaslaniala "Automatyczny" nad nim
        final int od = Math.max(0, zazn - 1);
        if (okno.getListView() != null) okno.getListView().post(new Runnable() {
            @Override
            public void run() {
                okno.getListView().setSelection(od);
            }
        });
    }

    private LinearLayout karta(final int tryb) {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        k.setClickable(true);
        PodgladView pv = new PodgladView(this, tryb);
        DisplayMetrics m = getResources().getDisplayMetrics();
        pv.maxWys = Math.round(Math.min(m.widthPixels, m.heightPixels) * (m.widthPixels > m.heightPixels ? 0.26f : 0.22f));
        k.addView(pv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout tyt = new LinearLayout(this);
        tyt.setOrientation(LinearLayout.HORIZONTAL);
        tyt.setGravity(Gravity.CENTER_VERTICAL);
        tyt.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 4));
        TextView nazwa = Ui.tekst(this, TekstyObraz.nazwa(tryb), Ui.prawdziwyZegarek ? 15 : 18, Ui.BIALY, true);
        tyt.addView(nazwa, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView zn = Ui.tekst(this, t("selected"), 11, Ui.NA_AKCENCIE, true);
        zn.setTypeface(Typeface.DEFAULT_BOLD);
        zn.setPadding(Ui.dp(this, 9), Ui.dp(this, 3), Ui.dp(this, 9), Ui.dp(this, 3));
        zn.setBackground(Ui.ksztalt(this, Ui.AKCENT, 10, 0, 0));
        tyt.addView(zn);
        znaczki[tryb] = zn;
        k.addView(tyt);
        k.addView(Ui.tekst(this, TekstyObraz.opis(tryb), 13, Ui.SZARY, false));

        k.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Gra.tryb == tryb && Gra.wysokosc == 0) return;
                boolean bylaEksp = Gra.wysokosc > 0;
                Gra.tryb = tryb;
                Gra.wysokosc = 0;   // wybor trybu = powrot do natywnej rozdzielczosci
                if (bylaEksp) zbuduj(); else odswiez();
                Gra.wyslij(EkranActivity.this, null);
            }
        });
        karty[tryb] = k;
        return k;
    }

    private void odswiez() {
        for (int i = 0; i < 3; i++) {
            if (karty[i] == null) continue;
            boolean wyb = Gra.tryb == i && Gra.wysokosc == 0;
            karty[i].setBackground(Ui.klikalny(this, Ui.ksztalt(this, wyb ? Ui.KARTA_WYB : Ui.KARTA, 18, wyb ? Ui.AKCENT : Ui.OBRYS, wyb ? 2.5f : 1), 18));
            znaczki[i].setVisibility(wyb ? View.VISIBLE : View.INVISIBLE);
        }
    }
}
