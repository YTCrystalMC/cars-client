package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Locale;

/** Wspolne dla ekranow "Zapis w chmurze" i "Kopie na Dysku Google": praca w tle, przyciski z ikonami, liczby zapisu. */
abstract class ChmuraEkran extends Baza {
    final Handler h = new Handler(Looper.getMainLooper());
    final String pakiet = Gra.P134;

    static String tt(String k) {
        return Teksty.t(Gra.jezyk, k);
    }

    @Override
    protected int zakladka() {
        return ZAPISY;
    }

    @Override
    protected void przebuduj() {
        zbuduj();
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.motyw(this);
    }

    static volatile boolean naWierzchu = false;

    @Override
    protected void onPause() {
        naWierzchu = false;
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        naWierzchu = true;
        Gra.wczytaj(this);
        zbuduj();
        odswiez();
    }

    abstract void zbuduj();

    /** Odczyt danych w tle, potem zbuduj(). */
    abstract void odswiez();

    // ------------------------------------------------------------------ praca w tle

    interface Zadanie {
        void zrob(Context c) throws Exception;
    }

    void zrob(final Zadanie z, final String udane) {
        final AlertDialog czekaj = Ui.czekaj(this, null);
        final Context c = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                Throwable b = null;
                try {
                    z.zrob(c);
                } catch (Throwable e) {
                    b = e;
                    DziennikChmury.dopisz(c, "failed: " + DziennikChmury.blad(e));     // 29.12: tablet z Androidem 5 - powod byl tylko w wyslanym raporcie
                }
                final Throwable bb = b;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        Ui.zamknijOkno(czekaj);
                        if (isFinishing()) return;
                        if (bb instanceof Dysk.Odlaczone) Ui.info(ChmuraEkran.this, tt("cl_off") + "\n\n" + TekstyGoogle.rozlaczone(false));
                        else if (bb instanceof android.accounts.AuthenticatorException) Ui.info(ChmuraEkran.this, TekstyGoogle.odrzucone());
                        else if (bb instanceof Dysk.Pelno) Miejsce.okno(ChmuraEkran.this, null);
                        else if (bb instanceof java.io.IOException && !Dysk.siec(c)) Ui.info(ChmuraEkran.this, tt("cl_nonet"));
                        else if (bb instanceof java.io.IOException) Ui.bladZRaportem(ChmuraEkran.this, tt("cl_offline"), "cloud: " + DziennikChmury.blad(bb));
                        else if (bb != null) Ui.bladZRaportem(ChmuraEkran.this, krotko(bb), "cloud: " + DziennikChmury.blad(bb));
                        else if (udane != null) Ui.komunikat(ChmuraEkran.this, udane);
                        zbuduj();
                        odswiez();
                    }
                });
            }
        }, "cfal-chmura-zrob").start();
    }

    /** Powod bledu do okna (zamiast drugi raz "Cos poszlo nie tak"). */
    private static String krotko(Throwable e) {
        String s = DziennikChmury.oczysc(DziennikChmury.blad(e));
        return s.length() > 160 ? s.substring(0, 160) + "…" : s;
    }

    void pytaj(String tytul, String s, final Zadanie z, final String udane) {
        new AlertDialog.Builder(this, Ui.dialog()).setTitle(tytul).setMessage(s)
                .setPositiveButton(tytul, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        zrob(z, udane);
                    }
                }).setNegativeButton(tt("cancel"), null).show();
    }

    // ------------------------------------------------------------------ wyglad

    /** Przewijany ekran z tytulem; zwraca kolumne na zawartosc. */
    LinearLayout ekran(String tytul) {
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(LinearLayout.VERTICAL);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kor.addView(Ui.pasek(this, tytul, true, null));
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 16), Ui.dp(this, 4), Ui.dp(this, 16), Ui.dp(this, 16));
        kor.addView(l);
        sv.setFitsSystemWindows(true);
        setContentView(sv);
        return l;
    }

    /** Nowa karta na calej szerokosci. */
    LinearLayout karta(LinearLayout l, boolean akcent) {
        LinearLayout w = new LinearLayout(this);
        w.setOrientation(LinearLayout.VERTICAL);
        w.setBackground(Ui.ksztalt(this, akcent ? Ui.KARTA_WYB : Ui.KARTA, 18, akcent ? Ui.AKCENT : Ui.OBRYS, akcent ? 1.5f : 1));
        w.setClipToOutline(true);
        int m = Ui.dp(this, 2);           // obrazek na gorze karty nie zaslania obramowania
        w.setPadding(m, m, m, m);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 10);
        l.addView(w, lp);
        return w;
    }

    static ImageView ikona(Context c, int zasob, int kolor, int dp) {
        ImageView i = new ImageView(c);
        i.setImageResource(zasob);
        if (kolor != 0) i.setColorFilter(kolor);
        i.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(c, dp), Ui.dp(c, dp)));
        return i;
    }

    /** Przycisk jak Ui.przycisk, z ikona przed napisem (0 = bez ikony). */
    static View przycisk(Context c, String s, int ikona, boolean akcent, View.OnClickListener k) {
        if (ikona == 0 || Ui.zegarek) return Ui.przycisk(c, s, akcent, k);
        LinearLayout w = new LinearLayout(c);
        w.setGravity(Gravity.CENTER);
        w.setPadding(Ui.dp(c, 10), Ui.dp(c, 9), Ui.dp(c, 10), Ui.dp(c, 9));
        w.setBackground(Ui.klikalny(c, Ui.ksztalt(c, akcent ? Ui.AKCENT : Ui.KARTA2, 12, akcent ? Ui.AKCENT : Ui.OBRYS, 1), 12));
        int kolor = akcent ? Ui.NA_AKCENCIE : Ui.BIALY;
        w.addView(ikona(c, ikona, kolor, 17));
        TextView t = Ui.tekst(c, s, 13.5f, kolor, true);
        t.setGravity(Gravity.CENTER);
        t.setPaddingRelative(Ui.dp(c, 6), 0, 0, 0);
        w.addView(t);
        w.setOnClickListener(k);
        return w;
    }

    LinearLayout przyciski(LinearLayout k) {
        LinearLayout p = new LinearLayout(this);
        if (Ui.zegarek) p.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, k.getChildCount() > 0 && "przyciski".equals(k.getChildAt(k.getChildCount() - 1).getTag()) ? 8 : 12);
        p.setTag("przyciski");
        k.addView(p, lp);
        return p;
    }

    void dodaj(LinearLayout p, String s, int ikona, boolean akcent, View.OnClickListener k) {
        LinearLayout.LayoutParams lp = Ui.zegarek ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
        if (p.getChildCount() > 0 && Ui.zegarek) lp.topMargin = Ui.dp(this, 6);
        else if (p.getChildCount() > 0) lp.setMarginStart(Ui.dp(this, 8));
        p.addView(przycisk(this, s, ikona, akcent, k), lp);
    }

    /** Pas z obrazkiem na gorze karty. */
    static FrameLayout obrazek(Context c, int zasob, int wysDp, float rogi) {
        FrameLayout f = new FrameLayout(c);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF3A7FB8, 0xFF1D3F66});
        float r = Ui.dp(c, rogi);
        g.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        f.setBackground(g);
        ImageView i = new ImageView(c);
        i.setImageResource(zasob);
        i.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int m = Ui.dp(c, 7);
        f.setPadding(0, m, 0, m);
        f.addView(i, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, wysDp), Gravity.CENTER));
        return f;
    }

    /** LinearLayout.getGravity() jest dopiero od Androida 7 (29.12: awaria ekranu chmury na tablecie z Androidem 5 zaraz po wlaczeniu). */
    private static int grawitacja(LinearLayout l) {
        if (android.os.Build.VERSION.SDK_INT >= 24) return l.getGravity();
        try {
            java.lang.reflect.Field f = LinearLayout.class.getDeclaredField("mGravity");
            f.setAccessible(true);
            return f.getInt(l);
        } catch (Throwable e) {
            return Gravity.START | Gravity.TOP;
        }
    }

    /** Poziom, monety, diamenty (i czas gry) w jednej linii; co sie nie miesci, przechodzi do nastepnej. */
    static void staty(Activity a, LinearLayout l, KopiaInfo k, int szerokosc) {
        if (k == null) return;
        if (k.poziom <= 0) {
            OknoImportu.staty(a, l, k);
            return;
        }
        NumberFormat f = NumberFormat.getIntegerInstance(Locale.forLanguageTag(Gra.jezyk != null ? Gra.jezyk : "en"));
        View[] w = {Ui.stat(a, "★", 0, 0, String.format(tt("level"), f.format(k.poziom)), 18, 14.5f), Ui.stat(a, "$", 0, 0, f.format(k.monety), 18, 14.5f),
                Ui.stat(a, "◆", 0, 0, f.format(k.diamenty), 18, 14.5f)};
        LinearLayout r = null;
        int zajete = 0;
        for (View v : w) {
            v.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            int s = v.getMeasuredWidth() + Ui.dp(a, 16);
            if (r == null || zajete + s - Ui.dp(a, 16) > szerokosc) {
                r = new LinearLayout(a);
                r.setGravity(grawitacja(l));
                r.setPadding(0, Ui.dp(a, 6), 0, 0);
                l.addView(r, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                zajete = 0;
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (zajete > 0) lp.setMarginStart(Ui.dp(a, 16));
            r.addView(v, lp);
            zajete += s;
        }
        if (k.cheaty) {
            View z = Ui.znakCheatow(a);
            LinearLayout.LayoutParams zp = z.getLayoutParams() instanceof LinearLayout.LayoutParams ? (LinearLayout.LayoutParams) z.getLayoutParams()
                    : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            zp.gravity = grawitacja(l) & android.view.Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK;
            l.addView(z, zp);
        }
    }

    TextView opis(LinearLayout l, String s) {
        TextView t = Ui.tekst(this, s, 13, Ui.SZARY, false);
        t.setPadding(0, Ui.dp(this, 6), 0, 0);
        l.addView(t);
        return t;
    }

    /** Czcionka napisow z gry (Groboldov); gdy nie ma w niej znakow danego jezyka - zwykla gruba. */
    static void czcionkaGry(TextView t) {
        try {
            Context c = t.getContext();
            File f = new File(c.getCacheDir(), "czcionka_gry.ttf");
            if (!f.isFile()) {
                File x = new File(f.getPath() + ".tmp");
                InputStream in = c.getResources().openRawResource(R.raw.czcionka_gry);
                FileOutputStream o = new FileOutputStream(x);
                byte[] b = new byte[16384];
                int n;
                while ((n = in.read(b)) > 0) o.write(b, 0, n);
                o.close();
                in.close();
                x.renameTo(f);
            }
            for (char z : t.getText().toString().toCharArray())      // lacinka i cyrylica, bez s/t z przecinkiem (rumunski)
                if (!(z < 0x180 || z >= 0x400 && z < 0x460 || z >= 0x2010 && z < 0x2030)) return;
            t.setTypeface(Typeface.createFromFile(f));
        } catch (Throwable ignored) {
        }
    }
}
