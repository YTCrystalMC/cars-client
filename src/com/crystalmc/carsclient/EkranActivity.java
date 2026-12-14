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
    private final LinearLayout[] karty = new LinearLayout[2];
    private final TextView[] znaczki = new TextView[2];

    @Override
    protected int zakladka() {
        return EKRAN;
    }

    @Override
    protected void onResume() {
        super.onResume();
        Gra.wczytaj(this);
        zbuduj();
        final int t0 = Gra.tryb, w0 = Gra.wysokosc;
        Gra.synchronizuj(this, new Runnable() {
            @Override
            public void run() {
                if (Gra.tryb != t0 || Gra.wysokosc != w0) zbuduj();
            }
        });
    }

    @Override
    protected void przebuduj() {
        zbuduj();
    }

    private void zbuduj() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(LinearLayout.VERTICAL);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kor.addView(Ui.naglowek(this, t("nav_display"), t("display_sub")));

        if (Gra.stan(this) == Gra.OFICJALNA) {
            TextView of = Ui.tekst(this, "ℹ  " + t("official_hint"), 14, Ui.OSTRZ_TEKST, false);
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
        for (int i = 0; i < 2; i++) {
            LinearLayout k = karta(i);
            LinearLayout.LayoutParams lp = poz
                    ? new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1)
                    : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            int mg = Ui.dp(this, 6);
            lp.setMargins(mg, mg, mg, mg);
            rzad.addView(k, lp);
        }
        kor.addView(rzad);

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
        String rozd = Gra.wysokosc > 0 ? Gra.wysokosc + "p" : t("native");
        dol.addView(Ui.wiersz(this, Ui.emoji("🛠", "🔧"), t("advanced"), t("advanced_desc") + " · " + rozd, new View.OnClickListener() {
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
        TextView nazwa = Ui.tekst(this, t(tryb == 0 ? "classic" : "full"), 18, Ui.BIALY, true);
        tyt.addView(nazwa, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView zn = Ui.tekst(this, t("selected"), 11, Ui.NA_AKCENCIE, true);
        zn.setTypeface(Typeface.DEFAULT_BOLD);
        zn.setPadding(Ui.dp(this, 9), Ui.dp(this, 3), Ui.dp(this, 9), Ui.dp(this, 3));
        zn.setBackground(Ui.ksztalt(this, Ui.AKCENT, 10, 0, 0));
        tyt.addView(zn);
        znaczki[tryb] = zn;
        k.addView(tyt);
        k.addView(Ui.tekst(this, t(tryb == 0 ? "classic_desc" : "full_desc"), 13, Ui.SZARY, false));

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
        for (int i = 0; i < 2; i++) {
            boolean wyb = Gra.tryb == i && Gra.wysokosc == 0;
            karty[i].setBackground(Ui.klikalny(this, Ui.ksztalt(this, wyb ? Ui.KARTA_WYB : Ui.KARTA, 18, wyb ? Ui.AKCENT : Ui.OBRYS, wyb ? 2.5f : 1), 18));
            znaczki[i].setVisibility(wyb ? View.VISIBLE : View.INVISIBLE);
        }
    }
}
