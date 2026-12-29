package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Point;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Zaawansowane: rozdzielczosc renderowania gry (eksperymentalne). */
public final class AdvancedActivity extends Baza {
    @Override
    protected int zakladka() {
        return EKRAN;
    }

    @Override
    protected void przebuduj() {
        zbuduj();
    }

    private static final int[] WYSOKOSCI = {1080, 900, 720, 600, 540, 480, 360};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.motyw(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Gra.wczytaj(this);
        zbuduj();
    }


    /** Rozmiar ekranu w poziomie (szerokosc > wysokosc). */
    private Point ekran() {
        Point p = new Point();
        getWindowManager().getDefaultDisplay().getRealSize(p);
        return new Point(Math.max(p.x, p.y), Math.min(p.x, p.y));
    }

    private void zbuduj() {
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(LinearLayout.VERTICAL);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kor.addView(Ui.pasek(this, t("advanced"), true, Ui.znaczekGry(this)));

        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        lista.setPadding(Ui.dp(this, 16), Ui.dp(this, 4), Ui.dp(this, 16), Ui.dp(this, 16));
        kor.addView(lista);

        TextView ostrz = Ui.tekst(this, "⚠  " + t("experimental"), 14, Ui.OSTRZ_TEKST, false);
        ostrz.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        ostrz.setBackground(Ui.ksztalt(this, Ui.OSTRZ_TLO, 14, Ui.ZLOTY, 1.5f));
        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        op.bottomMargin = Ui.dp(this, 14);
        lista.addView(ostrz, op);

        lista.addView(Ui.tekst(this, t("res_title"), 17, Ui.BIALY, true));
        View odst = new View(this);
        lista.addView(odst, new LinearLayout.LayoutParams(1, Ui.dp(this, 8)));

        Point e = ekran();
        lista.addView(opcja(t("native") + "  (" + e.x + " × " + e.y + ")", 0));
        boolean wlasna = Gra.wysokosc > 0;
        for (int h : WYSOKOSCI) {
            if (h >= e.y) continue;
            int w = Math.round(e.x * (float) h / e.y);
            lista.addView(opcja(h + "p  (" + w + " × " + h + ")", h));
            if (h == Gra.wysokosc) wlasna = false;
        }
        String cust = t("custom");
        if (wlasna) cust += "  " + Gra.wysokosc + "p";
        LinearLayout c = opcja(cust, -1);
        if (wlasna) zaznacz(c, true);
        lista.addView(c);

        TextView uw = Ui.tekst(this, t("restart_note"), 13, Ui.CIEMNOSZARY, false);
        uw.setGravity(Gravity.CENTER);
        uw.setPadding(0, Ui.dp(this, 10), 0, 0);
        lista.addView(uw);
        sv.setFitsSystemWindows(true);
        setContentView(sv);
    }

    private LinearLayout opcja(String tekst, final int wys) {
        LinearLayout w = new LinearLayout(this);
        w.setOrientation(LinearLayout.HORIZONTAL);
        w.setGravity(Gravity.CENTER_VERTICAL);
        w.setPadding(Ui.dp(this, 16), Ui.dp(this, 13), Ui.dp(this, 16), Ui.dp(this, 13));
        TextView kolko = Ui.tekst(this, "○", 20, Ui.SZARY, false);
        kolko.setTag("kolko");
        w.addView(kolko, new LinearLayout.LayoutParams(Ui.dp(this, 34), ViewGroup.LayoutParams.WRAP_CONTENT));
        w.addView(Ui.tekst(this, tekst, 16, Ui.BIALY, false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 8);
        w.setLayoutParams(lp);
        zaznacz(w, wys >= 0 && wys == Gra.wysokosc);
        w.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (wys < 0) wlasna();
                else ustaw(wys);
            }
        });
        return w;
    }

    private void zaznacz(LinearLayout w, boolean tak) {
        w.setBackground(Ui.klikalny(this, Ui.ksztalt(this, tak ? Ui.KARTA_WYB : Ui.KARTA, 14, tak ? Ui.AKCENT : Ui.OBRYS, tak ? 2.5f : 1), 14));
        TextView k = (TextView) w.findViewWithTag("kolko");
        k.setText(tak ? "◉" : "○");
        k.setTextColor(tak ? Ui.AKCENT : Ui.SZARY);
    }

    private void ustaw(int wys) {
        Gra.wysokosc = wys;
        Gra.wyslij(this, t("restart_note"));
        zbuduj();
    }

    private void wlasna() {
        final int max = ekran().y;
        final EditText pole = new EditText(this);
        pole.setInputType(InputType.TYPE_CLASS_NUMBER);
        pole.setHint(t("custom_hint"));
        if (Gra.wysokosc > 0) pole.setText(String.valueOf(Gra.wysokosc));
        FrameLayout ram = new FrameLayout(this);
        ram.setPadding(Ui.dp(this, 24), Ui.dp(this, 8), Ui.dp(this, 24), 0);
        ram.addView(pole);
        new AlertDialog.Builder(this, Ui.dialog())
                .setTitle(t("custom").replace("…", "") + " (240 – " + max + ")")
                .setView(ram)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        int h = 0;
                        try {
                            h = Integer.parseInt(pole.getText().toString().trim());
                        } catch (Exception ignored) {
                        }
                        if (h >= max || h <= 0) h = 0;
                        else if (h < 240) h = 240;
                        ustaw(h);
                    }
                })
                .setNegativeButton(t("cancel"), null)
                .show();
    }
}
