package com.crystalmc.carsclient;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Wspolny wyglad Cars Client. Kolory zaleza od motywu (jasny / ciemny / systemowy) i koloru zaznaczen
 * (systemowy na Androidzie 12+, inaczej zielony). Ustawiane w zastosuj() - przed budowaniem ekranu.
 * BIALY = glowny kolor tekstu (w jasnym motywie ciemny), NA_AKCENCIE = tekst na kolorze zaznaczen.
 */
final class Ui {
    static int TLO, TLO2, KARTA, KARTA2, OBRYS, PASEK, AKCENT, ZLOTY, BIALY, SZARY, CIEMNOSZARY;
    static int KARTA_WYB, OSTRZ_TLO, OSTRZ_TEKST, RIPPLE;
    static final int NA_AKCENCIE = 0xFFFFFFFF;
    static boolean ciemny, oled, napisy, obrot;
    /** Zmienia sie przy zmianie motywu/akcentu/jezyka/obrotu - otwarte ekrany odbudowuja sie (Baza.onResume). */
    static int wersja = 0;

    /** Kolory do wyboru (0 = systemowy, Android 12+). Na starszym Androidzie "systemowy" = zielony. */
    static final int[] AKCENTY = {0, 0xFF43A047, 0xFFE53935, 0xFF1E88E5, 0xFFFB8C00, 0xFF8E24AA, 0xFFD81B60, 0xFF00897B};
    static final int ZIELONY_JASNY = 0xFF2E7D32;

    static {
        ustawKolory(false, 0xFF43A047);
    }

    static SharedPreferences prefs(Context c) {
        return Gra.ustawieniaAplikacji(c);
    }

    static boolean systemowyAkcentDostepny() {
        return Build.VERSION.SDK_INT >= 31;
    }

    /** Wczytuje ustawienia wygladu i liczy kolory. */
    static void zastosuj(Context c) {
        SharedPreferences p = prefs(c);
        int motyw = p.getInt("motyw", MOTYW_DOMYSLNY);   // 0 systemowy, 1 jasny, 2 ciemny, 3 OLED (czysta czern)
        int akcent = p.getInt("akcent", AKCENT_DOMYSLNY);        // indeks w AKCENTY
        napisy = p.getBoolean("napisy", true);
        obrot = p.getBoolean("obrot", true);    // 19.12: obracanie domyslnie wlaczone
        boolean noc = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        oled = motyw == 3;
        boolean ciem = motyw >= 2 || (motyw == 0 && noc);
        int a;
        if (akcent <= 0 || akcent >= AKCENTY.length) {
            a = ciem ? 0xFF43A047 : ZIELONY_JASNY;
            if (systemowyAkcentDostepny()) {
                try {
                    a = c.getResources().getColor(ciem ? android.R.color.system_accent1_400 : android.R.color.system_accent1_600, null);
                } catch (Throwable ignored) {
                }
            }
        } else {
            a = AKCENTY[akcent];
        }
        ustawKolory(ciem, a);
    }

    private static void ustawKolory(boolean ciem, int akcent) {
        ciemny = ciem;
        AKCENT = akcent;
        if (ciem) {
            TLO = 0xFF17181C; TLO2 = 0xFF1E2025; KARTA = 0xFF2A2D34; KARTA2 = 0xFF33363E; OBRYS = 0xFF3A3E47; PASEK = 0xFF121317;
            BIALY = 0xFFFFFFFF; SZARY = 0xFFAEB3BD; CIEMNOSZARY = 0xFF7B808A; ZLOTY = 0xFFFFC233;
            OSTRZ_TLO = 0xFF3A2C12; OSTRZ_TEKST = 0xFFFFE3A3; RIPPLE = 0x33FFFFFF;
            if (oled) {
                // wszystko czarne (na OLED-zie wylaczone piksele); karty odcina sama ramka
                TLO = KARTA = PASEK = 0xFF000000;
                TLO2 = 0xFF0A0A0C; KARTA2 = 0xFF101114; OBRYS = 0xFF2C2E34; OSTRZ_TLO = 0xFF1C1506;
            }
        } else {
            TLO = 0xFFEEF0F4; TLO2 = 0xFFE4E7EC; KARTA = 0xFFFFFFFF; KARTA2 = 0xFFF4F5F8; OBRYS = 0xFFD5D9E0; PASEK = 0xFFFFFFFF;
            BIALY = 0xFF17181C; SZARY = 0xFF4A4F59; CIEMNOSZARY = 0xFF7B808A; ZLOTY = 0xFFC77C02;
            OSTRZ_TLO = 0xFFFFF4D6; OSTRZ_TEKST = 0xFF6B4A00; RIPPLE = 0x22000000;
        }
        KARTA_WYB = mieszaj(KARTA, AKCENT, ciem ? 0.14f : 0.08f);
    }

    /** Kolor a z domieszka b (0..1). */
    static int mieszaj(int a, int b, float ile) {
        int r = Math.round(Color.red(a) * (1 - ile) + Color.red(b) * ile);
        int g = Math.round(Color.green(a) * (1 - ile) + Color.green(b) * ile);
        int bl = Math.round(Color.blue(a) * (1 - ile) + Color.blue(b) * ile);
        return Color.rgb(r, g, bl);
    }

    static int alfa(int kolor, int a) {
        return (kolor & 0x00FFFFFF) | (a << 24);
    }

    /** Styl okien dialogowych zgodny z motywem. */
    static int dialog() {
        if (oled) return R.style.OknoOled;
        // Android 5-6: DeviceDefault u producentow (np. Lenovo) bywa szary i wyblakly -> czysty Material
        if (android.os.Build.VERSION.SDK_INT < 24)
            return ciemny ? android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert;
        return ciemny ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    // ------------------------------------------------------------------ zegarek (Wear OS) - 15.12.2026

    /** Client na zegarku (Wear OS): bez dolnego paska, menu na Starcie, mniejsza skala, odstep od okraglej krawedzi. */
    static boolean zegarek, okragly, prawdziwyZegarek;

    /** Debug "Watch Mode": 0 = automatycznie (wykrycie Wear OS), 1 = zawsze wlaczony, 2 = zawsze wylaczony. */
    static int trybZegarka(Context c) {
        return c.getSharedPreferences("cars_settings", Context.MODE_PRIVATE).getInt("tryb_zegarka", 0);
    }
    /** Zegarek: ekran ok. 206 dp to za malo na uklad telefonu - udajemy ok. 275 dp (wszystko o 1/4 mniejsze). */
    static final float SKALA_ZEGARKA = 0.75f;

    /** Konfiguracja z mniejsza skala dla zegarka (null = nie zegarek). */
    static android.content.res.Configuration konfigZegarka(Context base) {
        android.content.res.Configuration k = base.getResources().getConfiguration();
        prawdziwyZegarek = (k.uiMode & android.content.res.Configuration.UI_MODE_TYPE_MASK) == android.content.res.Configuration.UI_MODE_TYPE_WATCH
                || base.getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_WATCH);
        int tryb = trybZegarka(base);
        zegarek = tryb == 1 || (tryb == 0 && prawdziwyZegarek);
        okragly = zegarek && android.os.Build.VERSION.SDK_INT >= 23 && k.isScreenRound();
        if (!zegarek || !prawdziwyZegarek) return null;     // wymuszony na telefonie: uklad zegarka, ale bez zmniejszania
        android.content.res.Configuration n = new android.content.res.Configuration(k);
        n.densityDpi = Math.round(k.densityDpi * SKALA_ZEGARKA);
        n.screenWidthDp = Math.round(k.screenWidthDp / SKALA_ZEGARKA);
        n.screenHeightDp = Math.round(k.screenHeightDp / SKALA_ZEGARKA);
        n.smallestScreenWidthDp = Math.round(k.smallestScreenWidthDp / SKALA_ZEGARKA);
        return n;
    }

    /**
     * Duzy tablet (krotszy bok > 640 dp, np. Tab S8 Ultra 1480x924 dp): caly Client powiekszony, max 1,5x - inaczej wszystko jak na telefonie,
     * malutkie. Tylko gestosc: wymiary i orientacja zostaja z systemu, wiec obrot dziala (activity nie jest tworzone od nowa).
     */
    static android.content.res.Configuration konfigTabletu(Context base) {
        android.content.res.Configuration k = base.getResources().getConfiguration();
        float f = Math.min(1.5f, k.smallestScreenWidthDp / 640f);
        if (zegarek || prawdziwyZegarek || f < 1.05f || k.densityDpi <= 0) return null;
        android.content.res.Configuration n = new android.content.res.Configuration();
        n.fontScale = 0;                                    // 0 = nie zmieniaj wielkosci czcionki uzytkownika
        n.densityDpi = Math.round(k.densityDpi * f);
        return n;
    }

    /** Szerokosc okna w dp po przeskalowaniu (Configuration.screenWidthDp nie wie o konfigTabletu). */
    static int szerDp(Context c) {
        android.util.DisplayMetrics m = c.getResources().getDisplayMetrics();
        return Math.min(c.getResources().getConfiguration().screenWidthDp, Math.round(m.widthPixels / m.density));
    }

    /**
     * Zaokraglone rogi takze na zrzucie zakladki (podglad przy przesuwaniu): setClipToOutline nie dziala na zwyklym Canvas,
     * wiec ikony na chwile robily sie kwadratowe. Wywolac po narysowaniu widoku na warstwie (saveLayer).
     */
    private static void zetnijRogi(android.graphics.Canvas c, int w, int h, float r) {
        android.graphics.Path p = new android.graphics.Path();
        p.addRoundRect(new android.graphics.RectF(0, 0, w, h), r, r, android.graphics.Path.Direction.CW);
        p.setFillType(android.graphics.Path.FillType.INVERSE_WINDING);
        android.graphics.Paint m = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        m.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR));
        c.drawPath(p, m);
    }

    /** Obrazek z zaokraglonymi rogami (r w dp). */
    static final class Obraz extends android.widget.ImageView {
        private final float r;

        Obraz(Context c, float r) {
            super(c);
            this.r = dp(c, r);
        }

        @Override
        public void draw(android.graphics.Canvas c) {
            if (c.isHardwareAccelerated()) {
                super.draw(c);
                return;
            }
            int s = c.saveLayer(0, 0, getWidth(), getHeight(), null);
            super.draw(c);
            zetnijRogi(c, getWidth(), getHeight(), r);
            c.restoreToCount(s);
        }
    }

    /** Ramka z zaokraglonymi rogami (r w dp). */
    static final class Ramka extends android.widget.FrameLayout {
        private final float r;

        Ramka(Context c, float r) {
            super(c);
            this.r = dp(c, r);
        }

        @Override
        public void draw(android.graphics.Canvas c) {
            if (c.isHardwareAccelerated()) {
                super.draw(c);
                return;
            }
            int s = c.saveLayer(0, 0, getWidth(), getHeight(), null);
            super.draw(c);
            zetnijRogi(c, getWidth(), getHeight(), r);
            c.restoreToCount(s);
        }
    }

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable ksztalt(Context c, int kolor, float promien, int obrys, float grubosc) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(kolor);
        g.setCornerRadius(dp(c, promien));
        if (grubosc > 0) g.setStroke(dp(c, grubosc), obrys);
        return g;
    }

    static Drawable klikalny(Context c, Drawable tlo, float promien) {
        GradientDrawable maska = new GradientDrawable();
        maska.setColor(Color.WHITE);
        maska.setCornerRadius(dp(c, promien));
        return new RippleDrawable(ColorStateList.valueOf(RIPPLE), tlo, maska);
    }

    /**
     * Emotka z zapasem dla starych Androidow: Android 5 ma emotki tylko z Unicode 6 (np. brak 🛠 🗂 🗑 🧩 - pusty prostokat).
     * Android 6+: system sprawdza, czy ma znak; starszy - od razu zapasowa (ze starszego zestawu).
     */
    static String emoji(String nowa, String zapasowa) {
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                if (new android.graphics.Paint().hasGlyph(nowa)) return nowa;
            } catch (Throwable ignored) {
            }
        }
        return zapasowa;
    }

    static TextView tekst(Context c, String s, float sp, int kolor, boolean gruby) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(kolor);
        if (gruby) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    @SuppressWarnings("deprecation")
    static void motyw(Activity a) {
        View d = a.getWindow().getDecorView();
        d.setBackgroundColor(TLO);
        int pasekSys = TLO;
        if (!ciemny && Build.VERSION.SDK_INT < 23) pasekSys = 0xFF5F6670;   // Android 5: brak ciemnych ikon paska stanu
        a.getWindow().setStatusBarColor(pasekSys);
        a.getWindow().setNavigationBarColor(!ciemny && Build.VERSION.SDK_INT < 26 ? 0xFF5F6670 : PASEK);
        if (Build.VERSION.SDK_INT >= 30) Okno30.odKrawedziDoKrawedzi(a.getWindow());
        int f = d.getSystemUiVisibility() & ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | 0x10);
        if (!ciemny && Build.VERSION.SDK_INT >= 23) f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (!ciemny && Build.VERSION.SDK_INT >= 26) f |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        d.setSystemUiVisibility(f);
    }

    /** Android 11+: rysowanie na calym ekranie (tlo takze pod paskami systemu i wycieciem aparatu). Odstepy liczy Baza. */
    @android.annotation.TargetApi(30)
    static final class Okno30 {
        private Okno30() {}

        @SuppressWarnings("deprecation")
        static void odKrawedziDoKrawedzi(android.view.Window w) {
            w.setDecorFitsSystemWindows(false);
            w.setStatusBarColor(0);
            w.setNavigationBarColor(0);
            w.setStatusBarContrastEnforced(false);
            w.setNavigationBarContrastEnforced(false);
            android.view.WindowManager.LayoutParams p = w.getAttributes();
            p.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
            w.setAttributes(p);
        }

        /** Miejsce zajete przez paski systemu i wyciecie - prosto od systemu (nie ze starych, zapamietanych wartosci). */
        static android.graphics.Rect odstepy(Activity a) {
            android.graphics.Insets i = a.getWindowManager().getCurrentWindowMetrics().getWindowInsets()
                    .getInsets(android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout());
            return new android.graphics.Rect(i.left, i.top, i.right, i.bottom);
        }
    }

    /** Kierunek ukladu wg jezyku aplikacji (arabski: od prawej do lewej), niezaleznie od jezyka systemu. */
    static void kierunek(Activity a) {
        a.getWindow().getDecorView().setLayoutDirection(Teksty.rtl(Gra.jezyk) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
    }

    /** Gorny pasek podekranu: [<-] tytul ............ [prawy] */
    static LinearLayout pasek(final Activity a, String tytul, boolean wstecz, View prawy) {
        kierunek(a);
        LinearLayout p = new LinearLayout(a);
        p.setOrientation(LinearLayout.HORIZONTAL);
        p.setGravity(Gravity.CENTER_VERTICAL);
        p.setPaddingRelative(dp(a, 16), dp(a, 12), dp(a, 12), dp(a, 6));
        if (wstecz) {
            TextView w = okragly(a, Teksty.rtl(Gra.jezyk) ? "→" : "←", 20);
            w.setLayoutParams(new LinearLayout.LayoutParams(dp(a, 42), dp(a, 42)));
            w.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    a.finish();
                }
            });
            p.addView(w);
            View odstep = new View(a);
            p.addView(odstep, new LinearLayout.LayoutParams(dp(a, 12), 1));
        }
        TextView t = tekst(a, tytul, 20, BIALY, true);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);   // przy RTL do prawej, takze dla tytulu po angielsku
        LinearLayout.LayoutParams lt = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        if (prawy != null) lt.setMarginEnd(dp(a, 12));
        p.addView(t, lt);
        if (prawy != null) p.addView(prawy);
        return p;
    }

    /** Naglowek glownego ekranu (zakladki paska): tytul + szary dopisek. */
    static LinearLayout naglowek(Activity a, String tytul, String dopisek) {
        kierunek(a);
        if (zegarek) dopisek = null;     // zegarek: sam tytul (dopisek obok sie nie miesci)
        LinearLayout p = new LinearLayout(a);
        p.setOrientation(LinearLayout.HORIZONTAL);
        p.setGravity(Gravity.BOTTOM);
        p.setPaddingRelative(dp(a, 18), dp(a, 14), dp(a, 16), dp(a, 8));
        p.addView(tekst(a, tytul, 20, BIALY, true));
        if (dopisek != null) {
            TextView d = tekst(a, dopisek, 12.5f, CIEMNOSZARY, false);
            d.setPaddingRelative(dp(a, 10), 0, 0, dp(a, 3));
            p.addView(d);
        }
        return p;
    }

    static TextView okragly(Context c, String znak, float sp) {
        TextView b = tekst(c, znak, sp, BIALY, false);
        b.setGravity(Gravity.CENTER);
        b.setBackground(klikalny(c, ksztalt(c, KARTA, 24, OBRYS, 1), 24));
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(c, 48), dp(c, 48)));
        b.setClickable(true);
        return b;
    }

    /** Wiersz ustawien: ikona, tytul, podtytul, strzalka. */
    /** Motyw, gdy uzytkownik nie wybral: 2 = ciemny (czarny). */
    static final int MOTYW_DOMYSLNY = 2;
    static final int AKCENT_DOMYSLNY = 1;   // zielony (nie systemowy) - prosba uzytkownika 15.12

    /** Kolory znaczkow poziomu, monet i diamentow (Start, kopie zapasowe). */
    static final int POZIOM_TLO = 0xFFFFC233, POZIOM_ZNAK = 0xFF7A4A00, MONETY_TLO = 0xFFC99A2E, DIAMENTY_TLO = 0xFF4FC3F7;

    /** Kolko ze znakiem (★ $ ◆) i liczba obok - jak na karcie zapisu na Starcie. */
    static LinearLayout stat(Context c, String znak, int tlo, int kolor, String tekst, int kolkoDp, float tekstSp) {
        LinearLayout w = new LinearLayout(c);
        w.setGravity(Gravity.CENTER_VERTICAL);
        int ikona = "★".equals(znak) ? R.drawable.ik_poziom : "$".equals(znak) ? R.drawable.ik_monety
                : "◆".equals(znak) ? R.drawable.ik_diamenty : 0;   // ikony z gry (Spritesheet_1 / icon_coinlarge)
        if (ikona != 0) {
            android.widget.ImageView z = new android.widget.ImageView(c);
            z.setImageResource(ikona);
            z.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            int r = dp(c, kolkoDp * 1.2f);
            w.addView(z, new LinearLayout.LayoutParams(r, r));
        } else {
            TextView z = tekst(c, znak, kolkoDp * 13f / 24, kolor, true);
            z.setGravity(Gravity.CENTER);
            z.setIncludeFontPadding(false);
            z.setBackground(ksztalt(c, tlo, kolkoDp / 2f, 0, 0));
            w.addView(z, new LinearLayout.LayoutParams(dp(c, kolkoDp), dp(c, kolkoDp)));
        }
        TextView t = tekst(c, tekst, tekstSp, BIALY, true);
        t.setSingleLine(true);
        t.setPaddingRelative(dp(c, kolkoDp * 10 / 24f), 0, 0, 0);
        w.addView(t);
        return w;
    }

    static LinearLayout wiersz(Context c, String ikona, String tytul, String podtytul, View.OnClickListener klik) {
        LinearLayout w = new LinearLayout(c);
        w.setOrientation(LinearLayout.HORIZONTAL);
        w.setGravity(Gravity.CENTER_VERTICAL);
        // zegarek: mniejsze odstepy i ikona, bez strzalki - wiecej miejsca na tekst
        w.setPadding(dp(c, zegarek ? 10 : 14), dp(c, zegarek ? 10 : 12), dp(c, zegarek ? 10 : 14), dp(c, zegarek ? 10 : 12));
        w.setBackground(klikalny(c, ksztalt(c, KARTA, 14, OBRYS, 1), 14));
        TextView ik = tekst(c, ikona, zegarek ? 18 : 22, BIALY, false);
        ik.setGravity(Gravity.CENTER);
        w.addView(ik, new LinearLayout.LayoutParams(dp(c, zegarek ? 28 : 40), ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout kol = new LinearLayout(c);
        kol.setOrientation(LinearLayout.VERTICAL);
        kol.setPaddingRelative(dp(c, zegarek ? 8 : 10), 0, dp(c, zegarek ? 0 : 8), 0);
        kol.addView(tekst(c, tytul, zegarek ? 15 : 16, BIALY, true));
        if (podtytul != null) kol.addView(tekst(c, podtytul, zegarek ? 12 : 13, SZARY, false));
        w.addView(kol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (klik != null && zegarek) {
            w.setOnClickListener(klik);
        } else if (klik != null) {
            w.addView(tekst(c, Teksty.rtl(Gra.jezyk) ? "‹" : "›", 24, CIEMNOSZARY, false));
            w.setOnClickListener(klik);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, 8);
        w.setLayoutParams(lp);
        return w;
    }

    /** Karta z przelacznikiem: stukniecie w CALA karte przelacza (jak w ustawieniach Androida). */
    static LinearLayout opcjaWl(Context c, String tytul, String opis, boolean wl, View.OnClickListener klik) {
        View prz = przelacznik(c, wl, klik);
        prz.setTag("przelacznik");          // opcja(): przelacznik zostaje z boku takze na zegarku
        prz.setClickable(false);           // dotyk przechodzi na karte (jedna animacja na calosci)
        prz.setOnClickListener(null);
        prz.setClickable(false);
        LinearLayout w = opcja(c, tytul, opis, prz);
        w.setBackground(klikalny(c, ksztalt(c, KARTA, 14, OBRYS, 1), 14));
        w.setOnClickListener(klik);
        return w;
    }

    /** Karta opcji: tytul + opis z lewej, kontrolka z prawej. */
    static LinearLayout opcja(Context c, String tytul, String opis, View prawy) {
        LinearLayout w = new LinearLayout(c);
        w.setOrientation(LinearLayout.HORIZONTAL);
        w.setGravity(Gravity.CENTER_VERTICAL);
        w.setPadding(dp(c, zegarek ? 11 : 14), dp(c, 11), dp(c, zegarek ? 10 : 12), dp(c, 11));
        w.setBackground(ksztalt(c, KARTA, 14, OBRYS, 1));
        LinearLayout kol = new LinearLayout(c);
        kol.setOrientation(LinearLayout.VERTICAL);
        kol.addView(tekst(c, tytul, zegarek ? 14.5f : 15.5f, BIALY, true));
        if (opis != null) kol.addView(tekst(c, opis, zegarek ? 12 : 12.5f, SZARY, false));
        w.addView(kol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (prawy != null && zegarek && !"przelacznik".equals(prawy.getTag())) {
            // zegarek: przycisk / lista pod tekstem na cala szerokosc (obok sciskal tekst do 1 litery w linii)
            w.setOrientation(LinearLayout.VERTICAL);
            w.setGravity(Gravity.START);
            kol.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(c, 8);
            w.addView(prawy, lp);
        } else if (prawy != null) {
            // zachowaj rozmiar kontrolki (przelacznik ma staly 46x26 dp)
            LinearLayout.LayoutParams lp = prawy.getLayoutParams() instanceof LinearLayout.LayoutParams
                    ? (LinearLayout.LayoutParams) prawy.getLayoutParams()
                    : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(dp(c, 10));
            w.addView(prawy, lp);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, 8);
        w.setLayoutParams(lp);
        return w;
    }

    /** Przelacznik wl/wyl (rysowany, ten sam wyglad na Androidzie 5-16). */
    static View przelacznik(Context c, boolean wl, View.OnClickListener klik) {
        FrameLayout tor = new FrameLayout(c);
        tor.setBackground(ksztalt(c, wl ? AKCENT : (ciemny ? 0xFF5C616C : 0xFFC3C8D0), 13, 0, 0));
        tor.setLayoutParams(new LinearLayout.LayoutParams(dp(c, 46), dp(c, 26)));
        View galka = new View(c);
        galka.setBackground(ksztalt(c, 0xFFFFFFFF, 10, 0, 0));
        FrameLayout.LayoutParams g = new FrameLayout.LayoutParams(dp(c, 20), dp(c, 20), Gravity.CENTER_VERTICAL | (wl ? Gravity.END : Gravity.START));
        g.setMargins(dp(c, 3), 0, dp(c, 3), 0);
        tor.addView(galka, g);
        tor.setClickable(true);
        tor.setOnClickListener(klik);
        return tor;
    }

    /** Przyciski segmentowe (np. Systemowy | Jasny | Ciemny). */
    static LinearLayout segmenty(Context c, String[] napisy, int wybrany, final Wybor wybor) {
        LinearLayout s = new LinearLayout(c);
        s.setOrientation(zegarek ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        s.setPadding(dp(c, 3), dp(c, 3), dp(c, 3), dp(c, 3));
        s.setBackground(ksztalt(c, TLO2, 10, OBRYS, 1));
        LinearLayout rzad = null;
        for (int i = 0; i < napisy.length; i++) {
            final int nr = i;
            boolean w = i == wybrany;
            TextView t = tekst(c, napisy[i], 13, w ? NA_AKCENCIE : SZARY, w);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(c, 11), dp(c, 6), dp(c, 11), dp(c, 6));
            t.setBackground(klikalny(c, ksztalt(c, w ? AKCENT : 0x00000000, 8, 0, 0), 8));
            t.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    wybor.wybrano(nr);
                }
            });
            if (zegarek) {      // zegarek: po 2 w rzedzie, rowne szerokosci
                if (i % 2 == 0) {
                    rzad = new LinearLayout(c);
                    s.addView(rzad);
                }
                t.setSingleLine(true);
                t.setEllipsize(android.text.TextUtils.TruncateAt.END);
                rzad.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            } else {
                s.addView(t);
            }
        }
        return s;
    }

    /** Karta opcji z przyciskami segmentowymi; gdy ekran waski (pionowo) - przyciski pod opisem, na cala szerokosc. */
    static LinearLayout opcjaSegmenty(Context c, String tytul, String opis, LinearLayout seg) {
        if (szerDp(c) >= 640) return opcja(c, tytul, opis, seg);
        if (!zegarek) for (int i = 0; i < seg.getChildCount(); i++) {     // zegarek: segmenty juz w rzedach po 2
            View s = seg.getChildAt(i);
            s.setPadding(dp(c, 4), dp(c, 7), dp(c, 4), dp(c, 7));
            s.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        }
        LinearLayout w = opcja(c, tytul, opis, null);
        LinearLayout kol = (LinearLayout) w.getChildAt(0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 9);
        kol.addView(seg, lp);
        return w;
    }

    interface Wybor {
        void wybrano(int nr);
    }

    /** Maly znaczek z tekstem. */
    static TextView chip(Context c, String s, boolean akcent) {
        TextView t = tekst(c, s, 11, akcent ? AKCENT : SZARY, akcent);
        t.setPadding(dp(c, 8), dp(c, 3), dp(c, 8), dp(c, 3));
        t.setBackground(ksztalt(c, akcent ? alfa(AKCENT, 0x26) : TLO2, 8, akcent ? alfa(AKCENT, 0x66) : OBRYS, 1));
        return t;
    }

    /** Przycisk: wypelniony kolorem zaznaczen albo z obrysem. */
    static TextView przycisk(Context c, String s, boolean akcent, View.OnClickListener klik) {
        TextView t = tekst(c, s, 13.5f, akcent ? NA_AKCENCIE : BIALY, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 14), dp(c, 8), dp(c, 14), dp(c, 8));
        t.setBackground(klikalny(c, ksztalt(c, akcent ? AKCENT : KARTA2, 10, akcent ? AKCENT : OBRYS, 1), 10));
        t.setOnClickListener(klik);
        return t;
    }

    static void komunikat(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }

    static void info(Activity a, String s) {
        new AlertDialog.Builder(a, dialog())
                .setTitle("Cars Client").setMessage(s).setPositiveButton("OK", null).show();
    }

    /** Komunikat o stanie gry (brak / oficjalna / stara / bez uprawnienia / nieosiagalna). */
    static void bladGry(final Activity a, int stan) {
        if (stan == Gra.OK) return;
        String j = Gra.jezyk;
        String k = stan == Gra.BRAK_GRY ? "no_game" : stan == Gra.OFICJALNA ? "official_installed"
                : stan == Gra.BEZ_UPRAWNIENIA ? "reinstall_cs" : stan == Gra.STARA ? "game_old" : "game_unreachable";
        AlertDialog.Builder b = new AlertDialog.Builder(a, dialog())
                .setTitle("Cars Client").setMessage(Teksty.t(j, k)).setPositiveButton("OK", null);
        if (stan == Gra.OFICJALNA && !(a instanceof ZapisyActivity)) {
            b.setNeutralButton(Teksty.t(j, "nav_saves"), new android.content.DialogInterface.OnClickListener() {
                @Override
                public void onClick(android.content.DialogInterface d, int i) {
                    Baza.idz(a, Baza.ZAPISY);
                }
            });
        }
        b.show();
    }

    /** Blad z mozliwoscia wyslania zgloszenia (Report a bug / OK). */
    static void bladZRaportem(final Activity a, String tekst, final String szczegoly) {
        final String j = Gra.jezyk;
        new AlertDialog.Builder(a, dialog())
                .setTitle("Cars Client")
                .setMessage(String.format(Teksty.t(j, "error_report"), tekst))
                .setPositiveButton(Teksty.t(j, "report"), new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int i) {
                        Raport.wyslij(a, "Error: " + szczegoly, null);
                    }
                })
                .setNegativeButton("OK", null)
                .show();
    }

    /** Okno "Prosze czekac" (bez anulowania). */
    static AlertDialog czekaj(Activity a, String tekst) {
        AlertDialog d = new AlertDialog.Builder(a, dialog())
                .setMessage(tekst == null ? Teksty.t(Gra.jezyk, "working") : tekst).setCancelable(false).create();
        d.show();
        return d;
    }

    static void zamknijOkno(android.app.Dialog d) {
        try {
            if (d != null && d.isShowing()) d.dismiss();
        } catch (Throwable ignored) {
        }
    }

    static FrameLayout.LayoutParams pelny() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }
}
