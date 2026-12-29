package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

/** Okno przed zastapieniem zapisu: CO wczytujemy (wersja, liczby, telefon) i DOKAD (gra i jej obecny zapis). Tez wiersze "Informacji o zapisie". */
final class OknoImportu {
    private OknoImportu() {}

    private static String t(String k) {
        return Teksty.t(Gra.jezyk, k);
    }

    private static String liczba(int n) {
        return java.text.NumberFormat.getIntegerInstance(Locale.forLanguageTag(Gra.jezyk != null ? Gra.jezyk : "en")).format(n);
    }

    /** cel = pakiet gry; obecny = jej obecny zapis (null = jeszcze nie ma / nie da sie odczytac). */
    static void pokaz(Activity a, String tytul, KopiaInfo co, String nazwaCo, String cel, KopiaInfo obecny, String przycisk, final Runnable ok) {
        pokaz(a, tytul, co, nazwaCo, cel, obecny, przycisk, t("import_confirm"), ok);
    }

    /** dopisek = co stanie sie z obecnym zapisem. */
    static void pokaz(Activity a, String tytul, KopiaInfo co, String nazwaCo, String cel, KopiaInfo obecny, String przycisk, String dopisek, final Runnable ok) {
        String wCel = Gra.wersjaOsobna(cel) != null ? Gra.wersjaOsobna(cel) : Gra.wersja(a, cel);
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(a, 18), Ui.dp(a, 10), Ui.dp(a, 18), Ui.dp(a, 4));

        LinearLayout k1 = karta(a, t("imp_what"), co.wersjaGry() != null ? "Cars " + co.wersjaGry() : t(co.oficjalna ? "inf_official" : "imp_unknown"),
                Gra.nrWersji(co.wersjaGry()), false);
        if (nazwaCo != null) {
            TextView n = Ui.tekst(a, nazwaCo, 12.5f, Ui.SZARY, false);
            n.setPadding(0, Ui.dp(a, 4), 0, 0);
            k1.addView(n);
        }
        staty(a, k1, co);
        wiersze(a, k1, co, co.data);
        l.addView(k1);

        TextView s = Ui.tekst(a, "▼", 18, Ui.AKCENT, true);
        s.setGravity(Gravity.CENTER);
        s.setPadding(0, Ui.dp(a, 4), 0, Ui.dp(a, 4));
        l.addView(s, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout k2 = karta(a, t("imp_to"), "Cars " + wCel, Gra.nrWersji(wCel), true);
        if (obecny != null && obecny.poziom > 0) {
            TextView n = Ui.tekst(a, t("imp_now"), 12.5f, Ui.SZARY, false);
            n.setPadding(0, Ui.dp(a, 8), 0, 0);
            k2.addView(n);
            staty(a, k2, obecny);
            if (obecny.minuty >= 0) wiersz(a, k2, "inf_time", czas(obecny));
        }
        l.addView(k2);

        if (co.wersjaGry() != null && !co.wersjaGry().equals(wCel)) {
            TextView u = Ui.tekst(a, "⚠  " + String.format(t("imp_other"), "Cars " + co.wersjaGry(), "Cars " + wCel), 13.5f, Ui.OSTRZ_TEKST, false);
            u.setPadding(Ui.dp(a, 12), Ui.dp(a, 8), Ui.dp(a, 12), Ui.dp(a, 8));
            u.setBackground(Ui.ksztalt(a, Ui.OSTRZ_TLO, 12, Ui.ZLOTY, 1.5f));
            LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            up.topMargin = Ui.dp(a, 10);
            l.addView(u, up);
        }
        TextView d = Ui.tekst(a, dopisek, 13.5f, Ui.SZARY, false);
        d.setPadding(Ui.dp(a, 2), Ui.dp(a, 12), Ui.dp(a, 2), Ui.dp(a, 4));
        l.addView(d);

        ScrollView sv = new ScrollView(a);
        sv.addView(l);
        new AlertDialog.Builder(a, Ui.dialog()).setTitle(tytul).setView(sv)
                .setPositiveButton(przycisk, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dd, int i) {
                        ok.run();
                    }
                })
                .setNegativeButton(t("cancel"), null).show();
    }

    static String rozmiar(long b) {
        return b >= 1024 * 1024 ? String.format(Locale.US, "%.1f MB", b / 1048576.0) : (b + 1023) / 1024 + " KB";
    }

    /** Okno "Informacje o zapisie" - wszystko, co wiadomo o zapisie. */
    static void info(Activity a, String tytul, String data, KopiaInfo k) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(a, 24), Ui.dp(a, 12), Ui.dp(a, 24), Ui.dp(a, 4));
        staty(a, l, k);
        wiersz(a, l, "inf_version", k.gra != null ? (k.oficjalna ? t("inf_official") + " " : "") + k.gra : k.oficjalna ? t("inf_official") : null);
        wiersze(a, l, k, data);
        wiersz(a, l, "inf_size", (k.pliki >= 0 ? String.format(t("files_count"), k.pliki) + " · " : "") + rozmiar(k.rozmiar));
        ScrollView s = new ScrollView(a);
        s.setVerticalScrollBarEnabled(false);
        s.addView(l);
        new AlertDialog.Builder(a, Ui.dialog()).setTitle(tytul).setView(s).setPositiveButton("OK", null).show();
    }

    private static LinearLayout karta(Activity a, String nad, String nazwa, int nr, boolean cel) {
        LinearLayout k = new LinearLayout(a);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(Ui.dp(a, 12), Ui.dp(a, 10), Ui.dp(a, 12), Ui.dp(a, 10));
        k.setBackground(Ui.ksztalt(a, cel ? Ui.KARTA_WYB : Ui.KARTA, 14, cel ? Ui.AKCENT : Ui.OBRYS, cel ? 2f : 1));
        LinearLayout r = new LinearLayout(a);
        r.setGravity(Gravity.CENTER_VERTICAL);
        if (nr >= 0) {
            ImageView ik = new Ui.Obraz(a, 11);
            ik.setBackground(Ui.ksztalt(a, 0x00000000, 11, 0, 0));
            ik.setClipToOutline(true);
            ik.setImageResource(Gra.IKONY_WERSJI[nr]);
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(Ui.dp(a, 40), Ui.dp(a, 40));
            ip.setMarginEnd(Ui.dp(a, 12));
            r.addView(ik, ip);
        }
        LinearLayout n = new LinearLayout(a);
        n.setOrientation(LinearLayout.VERTICAL);
        n.addView(Ui.tekst(a, nad, 12.5f, cel ? Ui.AKCENT : Ui.SZARY, true));
        n.addView(Ui.tekst(a, nazwa, 17, Ui.BIALY, true));
        r.addView(n);
        k.addView(r);
        return k;
    }

    /** Poziom, monety, diamenty - te same znaczki co na Starcie. */
    static void staty(Activity a, LinearLayout l, KopiaInfo k) {
        if (k.poziom <= 0) {
            TextView b = Ui.tekst(a, t("inf_error"), 13, Ui.SZARY, false);
            b.setPadding(0, Ui.dp(a, 8), 0, Ui.dp(a, 4));
            l.addView(b);
            return;
        }
        String[] s = {String.format(t("level"), liczba(k.poziom)), liczba(k.monety), liczba(k.diamenty)};
        String[] znak = {"★", "$", "◆"};
        int[] tlo = {Ui.POZIOM_TLO, Ui.MONETY_TLO, Ui.DIAMENTY_TLO}, kolor = {Ui.POZIOM_ZNAK, 0xFFFFFFFF, 0xFFFFFFFF};
        // duze liczby na waskim ekranie: znaczek, ktory sie nie miesci, idzie do nastepnej linii (zamiast byc uciety)
        int wolne = a.getResources().getDisplayMetrics().widthPixels - Ui.dp(a, 96), zajete = 0;
        LinearLayout z = null;
        for (int i = 0; i < s.length; i++) {
            View st = Ui.stat(a, znak[i], tlo[i], kolor[i], s[i], 19, 13.5f);
            st.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            int szer = st.getMeasuredWidth() + Ui.dp(a, 10);
            if (z == null || zajete + szer > wolne) {
                z = new LinearLayout(a);
                z.setGravity(Gravity.CENTER_VERTICAL);
                z.setPadding(0, Ui.dp(a, 6), 0, Ui.dp(a, 4));
                l.addView(z);
                zajete = 0;
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(Ui.dp(a, 10));
            z.addView(st, lp);
            zajete += szer;
        }
        if (k.cheaty) l.addView(Ui.znakCheatow(a));
    }

    static void wiersze(Activity a, LinearLayout l, KopiaInfo k, String data) {
        wiersz(a, l, "inf_date", data);
        if (k.minuty >= 0) wiersz(a, l, "inf_time", czas(k));
        if (k.paliwo >= 0) wiersz(a, l, "inf_fuel", liczba(k.paliwo));
        if (k.wyscigi >= 0) {
            wiersz(a, l, "inf_races", liczba(k.wyscigi));
            wiersz(a, l, "inf_wins", liczba(k.wygrane) + (k.wyscigi > 0 ? " (" + Math.round(100.0 * k.wygrane / k.wyscigi) + "%)" : ""));
        }
        if (k.misje >= 0) wiersz(a, l, "inf_missions", liczba(k.misje));
        if (k.budynki >= 0) wiersz(a, l, "inf_buildings", liczba(k.budynki));
        wiersz(a, l, "inf_nick", k.nick);
        wiersz(a, l, "cl_dev", k.urzadzenie == null ? null : Urzadzenie.nazwa(a, k.urzadzenie, k.nazwaUrz) + (k.android != null ? "\nAndroid " + k.android : ""));
        String[] p = Pochodzenie.daj(a, k);
        if (p != null) {
            String g = "official".equals(p[0]) ? t("inf_official") + (p[1].length() > 0 ? " " + p[1] : "") : p[1].length() > 0 ? "Cars " + p[1] : "";
            String u = (p[2].length() > 0 ? Urzadzenie.nazwa(a, p[2], null) : "") + (p[2].length() > 0 && p[3].length() > 0 ? "\nAndroid " + p[3] : "");
            wiersz(a, l, "inf_origin", u + (g.length() > 0 && u.length() > 0 ? "\n" : "") + g);
        }
    }

    /** Minuty gry: "≈ 3 h 36 min" (czas sprzed naszego licznika jest przyblizony). */
    static String czas(KopiaInfo k) {
        int min = k.minuty;
        return (k.czasDokladny ? "" : "≈ ") + (min >= 60 ? liczba(min / 60) + " h " : "") + min % 60 + " min";
    }

    static void wiersz(Activity a, LinearLayout l, String klucz, String wartosc) {
        if (wartosc == null || wartosc.length() == 0) return;
        LinearLayout w = new LinearLayout(a);
        w.setPadding(0, Ui.dp(a, 4), 0, Ui.dp(a, 4));
        w.addView(Ui.tekst(a, t(klucz), 14, Ui.SZARY, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView v = Ui.tekst(a, wartosc, 14, Ui.BIALY, true);
        v.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f);
        lp.setMarginStart(Ui.dp(a, 12));
        w.addView(v, lp);
        l.addView(w);
    }
}
