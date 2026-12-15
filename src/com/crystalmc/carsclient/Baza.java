package com.crystalmc.carsclient;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Wspolna powloka ekranow Cars Client: pasek nawigacji (poziomo z lewej, pionowo na dole) + tresc.
 * Podklasa buduje tresc jak dawniej (setContentView(widok)) - Baza owija ja paskiem.
 * Obracanie (ustawienie "obrot", domyslnie wylaczone = zawsze poziomo): ekran nie jest tworzony od nowa,
 * tylko przebudowywany z plynnym przejsciem (configChanges w manifescie).
 */
abstract class Baza extends Activity {
    static final int START = 0, WERSJE = 1, EKRAN = 2, ZAPISY = 3, USTAWIENIA = 4;
    private static final Class<?>[] KLASY = {MainActivity.class, WersjeActivity.class, EkranActivity.class,
            ZapisyActivity.class, SettingsActivity.class};
    private static final int[] IKONY = {R.drawable.ic_nav_start, R.drawable.ic_nav_wersje, R.drawable.ic_nav_ekran,
            R.drawable.ic_nav_zapisy, R.drawable.ic_nav_ustawienia};
    private static final String[] KLUCZE = {"nav_start", "nav_versions", "nav_display", "nav_saves", "settings"};

    private int mojaWersja;
    private int orientacja;
    private boolean plynnie;
    private float obrotIkon;
    private final ArrayList<View> ikony = new ArrayList<>();
    // uklad biezacego ekranu - odstepy od paskow systemu ustawia odstepy()
    private LinearLayout pasNaw;
    private FrameLayout ramkaTresci;
    private boolean ukladPoziomy;
    private final Rect odst = new Rect();
    private final DisplayManager.DisplayListener ekran = new DisplayManager.DisplayListener() {
        @Override
        public void onDisplayAdded(int id) {
        }

        @Override
        public void onDisplayRemoved(int id) {
        }

        /** Takze obrot o 180 stopni (poziomo <-> poziomo), ktory nie zmienia orientacji. */
        @Override
        public void onDisplayChanged(int id) {
            odstepy(false);
        }
    };

    /** Ktora pozycja paska jest podswietlona (ekran albo jego podekran). */
    protected abstract int zakladka();

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(base);
        android.content.res.Configuration z = Ui.konfigZegarka(base);
        if (z != null) applyOverrideConfiguration(z);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Gra.wczytaj(this);
        Ui.zastosuj(this);
        Ui.motyw(this);
        mojaWersja = Ui.wersja;
        orientacja = getResources().getConfiguration().orientation;
        ustawObrot(this);
        getWindow().getDecorView().addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                v.post(new Runnable() {
                    @Override
                    public void run() {
                        odstepy(false);
                    }
                });
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        UslugaPobierania.naEkranie(this);
        ((DisplayManager) getSystemService(DISPLAY_SERVICE)).registerDisplayListener(ekran, null);
    }

    @Override
    protected void onStop() {
        ((DisplayManager) getSystemService(DISPLAY_SERVICE)).unregisterDisplayListener(ekran);
        super.onStop();
        UslugaPobierania.widoczne = Math.max(0, UslugaPobierania.widoczne - 1);
    }

    static void ustawObrot(Activity a) {
        a.setRequestedOrientation(Ui.zegarek ? ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                : Ui.obrot ? ActivityInfo.SCREEN_ORIENTATION_SENSOR : ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mojaWersja != Ui.wersja) {
            mojaWersja = Ui.wersja;
            recreate();
            return;
        }
        // awaria gry: okno na kazdej zakladce (Start sprawdza sam, po synchronizacji ustawien)
        if (!(this instanceof MainActivity)) Awaria.sprawdz(this);
    }

    /** Zmiana orientacji bez tworzenia ekranu od nowa. */
    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        if (c.orientation != orientacja) {
            obrotIkon = c.orientation == Configuration.ORIENTATION_PORTRAIT ? -90 : 90;
            orientacja = c.orientation;
            plynnie = true;
            przebuduj();
        }
    }

    /** Przebudowa ekranu po obrocie; podklasy z metoda zbuduj() ja nadpisuja. */
    protected void przebuduj() {
        recreate();
    }

    boolean poziomo() {
        return getResources().getConfiguration().orientation != Configuration.ORIENTATION_PORTRAIT;
    }

    String t(String k) {
        return Teksty.t(Gra.jezyk, k);
    }

    @Override
    public void setContentView(View tresc) {
        Ui.kierunek(this);
        View w = powloka(tresc);
        super.setContentView(w);
        if (plynnie) {
            plynnie = false;
            w.setAlpha(0f);
            w.animate().alpha(1f).setDuration(260).start();
            for (View ik : ikony) {
                ik.setRotation(obrotIkon);
                ik.animate().rotation(0f).setDuration(380).start();
            }
        }
    }

    private View powloka(View tresc) {
        if (Ui.zegarek) return powlokaZegarka(tresc);
        boolean poz = poziomo();
        tresc.setFitsSystemWindows(false);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(poz ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);

        LinearLayout pas = new LinearLayout(this);
        pas.setOrientation(poz ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        pas.setGravity(Gravity.CENTER_HORIZONTAL);
        pas.setBackgroundColor(Ui.PASEK);
        ikony.clear();
        for (int i = 0; i < 4; i++) pas.addView(pozycja(i, poz));
        if (poz) {
            // wolne miejsce (w przyszlosci: Mody) - ustawienia zawsze na dole
            pas.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
        }
        pas.addView(pozycja(USTAWIENIA, poz));

        FrameLayout ramka = new FrameLayout(this);
        ramka.addView(tresc, Ui.pelny());

        View linia = new View(this);
        linia.setBackgroundColor(Ui.OBRYS);
        if (poz) {
            kor.addView(pas, new LinearLayout.LayoutParams(szerPaska(), ViewGroup.LayoutParams.MATCH_PARENT));
            kor.addView(linia, new LinearLayout.LayoutParams(Math.max(1, Ui.dp(this, 0.7f)), ViewGroup.LayoutParams.MATCH_PARENT));
            kor.addView(ramka, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        } else {
            kor.addView(ramka, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            kor.addView(linia, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.7f))));
            kor.addView(pas, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        FrameLayout caly = new FrameLayout(this);
        caly.setBackgroundColor(Ui.TLO);
        caly.addView(kor, Ui.pelny());

        pasNaw = pas;
        ramkaTresci = ramka;
        ukladPoziomy = poz;
        odstepy(true);
        caly.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets wi) {
                odstepy(false);
                return wi;
            }
        });
        return caly;
    }

    /**
     * Zegarek: bez paska nawigacji (menu jest na Starcie, "wstecz" = przycisk / przesuniecie z lewej krawedzi),
     * tresc odsunieta od okraglej krawedzi; przewijana lista moze wjezdzac pod krawedz (clipToPadding false).
     */
    private View powlokaZegarka(View tresc) {
        pasNaw = null;
        ikony.clear();
        android.util.DisplayMetrics m = getResources().getDisplayMetrics();
        int bok = Ui.okragly ? Math.round(m.widthPixels * 0.045f) : Ui.dp(this, 2);
        int gora = Ui.okragly ? Math.round(m.heightPixels * 0.10f) : Ui.dp(this, 6);
        tresc.setFitsSystemWindows(false);
        tresc.setPadding(bok, gora, bok, gora * 2);
        if (tresc instanceof ViewGroup) ((ViewGroup) tresc).setClipToPadding(false);
        tresc.setVerticalScrollBarEnabled(false);
        FrameLayout caly = new FrameLayout(this);
        caly.setBackgroundColor(Ui.TLO);
        caly.addView(tresc, Ui.pelny());
        if (!Ui.okragly) caly.setFitsSystemWindows(true);    // prostokatny ekran / tryb wymuszony na telefonie: odstep od paskow systemu
        return caly;
    }

    private int szerPaska() {
        return Ui.dp(this, Ui.napisy ? 82 : 66);
    }

    /**
     * Odstepy od paskow systemu i wyciecia aparatu. Liczone zawsze od nowa z biezacego stanu ekranu:
     * automatyczne (setFitsSystemWindows) po obrocie zostawaly stare - ekran sie kurczyl i po bokach byly szare paski.
     */
    private void odstepy(boolean zawsze) {
        if (pasNaw == null || poziomo() != ukladPoziomy) return;   // w trakcie obrotu - zaraz bedzie przebudowa
        Rect o = new Rect();   // Android < 11: system sam odsuwa tresc okna od paskow
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                o = Ui.Okno30.odstepy(this);
            } catch (Throwable ignored) {
            }
        }
        if (!zawsze && o.equals(odst)) return;
        odst.set(o);
        boolean rtl = Teksty.rtl(Gra.jezyk);
        int d4 = Ui.dp(this, 4), d8 = Ui.dp(this, 8);
        if (ukladPoziomy) {
            int lewo = rtl ? 0 : o.left, prawo = rtl ? o.right : 0;
            pasNaw.setPadding(lewo, o.top + d8, prawo, o.bottom + d8);
            ViewGroup.LayoutParams lp = pasNaw.getLayoutParams();
            lp.width = szerPaska() + lewo + prawo;
            pasNaw.setLayoutParams(lp);
            ramkaTresci.setPadding(rtl ? o.left : 0, o.top, rtl ? 0 : o.right, o.bottom);
        } else {
            pasNaw.setPadding(o.left + d4, d4, o.right + d4, o.bottom + d4);
            ramkaTresci.setPadding(o.left, o.top, o.right, 0);
        }
    }

    private View pozycja(final int nr, boolean poz) {
        boolean wyb = nr == zakladka();
        int kolor = wyb ? Ui.AKCENT : Ui.CIEMNOSZARY;
        FrameLayout f = new FrameLayout(this);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        boolean zNapisem = Ui.napisy;
        l.setPadding(0, Ui.dp(this, zNapisem ? 7 : 11), 0, Ui.dp(this, zNapisem ? 6 : 11));
        ImageView ik = new ImageView(this);
        ik.setImageResource(IKONY[nr]);
        ik.setImageTintList(ColorStateList.valueOf(kolor));
        l.addView(ik, new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24)));
        ikony.add(ik);
        String napis = t(KLUCZE[nr]);
        if (zNapisem) {
            TextView n = Ui.tekst(this, napis, 10, kolor, wyb);
            n.setSingleLine(true);
            n.setGravity(Gravity.CENTER);
            l.addView(n);
        }
        f.setContentDescription(napis);
        f.addView(l, Ui.pelny());
        if (nr == USTAWIENIA && Aktualizacje.czeka(this)) {
            View kropka = new View(this);
            kropka.setBackground(Ui.ksztalt(this, 0xFFFFC233, 5, Ui.PASEK, 2));
            FrameLayout.LayoutParams k = new FrameLayout.LayoutParams(Ui.dp(this, 10), Ui.dp(this, 10), Gravity.TOP | Gravity.END);
            k.setMargins(0, Ui.dp(this, 6), Ui.dp(this, zNapisem ? 14 : 10), 0);
            f.addView(kropka, k);
        }
        f.setBackground(Ui.klikalny(this, Ui.ksztalt(this, wyb ? Ui.alfa(Ui.AKCENT, 0x26) : 0x00000000, 12, 0, 0), 12));
        f.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                idz(Baza.this, nr);
            }
        });
        LinearLayout.LayoutParams lp;
        if (poz) {
            lp = new LinearLayout.LayoutParams(Ui.dp(this, zNapisem ? 72 : 52), ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Ui.dp(this, 4);
        } else {
            lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
        }
        f.setLayoutParams(lp);
        return f;
    }

    // ---------- przesuwanie palcem (tylko pionowo): w lewo / w prawo = nastepna / poprzednia zakladka ----------

    private float gX, gY;
    private long gCzas;
    private int gStan;   // 0 = nic, 1 = sledzimy, 2 = to jest przesuniecie (dzieci dostaly CANCEL), 3 = nie nasze

    /** Przesuwanie dziala tylko na glownych ekranach zakladek (nie w podekranach, np. kopiach czy folderze). */
    private boolean przesuwanie() {
        if (Ui.zegarek) return false;      // na zegarku przesuniecie w prawo = systemowe "wstecz"
        int z = zakladka();
        return !poziomo() && z >= 0 && z < KLASY.length && KLASY[z] == getClass() && !getIntent().hasExtra("folder");
    }

    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent e) {
        int akcja = e.getActionMasked();
        if (akcja == android.view.MotionEvent.ACTION_DOWN) {
            gX = e.getRawX();
            gY = e.getRawY();
            gCzas = e.getEventTime();
            gStan = przesuwanie() && !wPoziomejLiscie(getWindow().getDecorView(), (int) gX, (int) gY) ? 1 : 3;
        } else if (akcja == android.view.MotionEvent.ACTION_POINTER_DOWN) {
            if (gStan == 1) gStan = 3;
        } else if (gStan == 1 && akcja == android.view.MotionEvent.ACTION_MOVE) {
            float dx = e.getRawX() - gX, dy = e.getRawY() - gY;
            int prog = Ui.dp(this, 24);
            if (Math.abs(dy) > prog && Math.abs(dy) > Math.abs(dx)) {
                gStan = 3;   // przewijanie w gore/dol - nie przeszkadzamy
            } else if (Math.abs(dx) > prog && Math.abs(dx) > 2 * Math.abs(dy)) {
                gStan = 2;   // nasze: dzieci (przycisk, lista) dostaja CANCEL, nic sie nie kliknie
                android.view.MotionEvent c = android.view.MotionEvent.obtain(e);
                c.setAction(android.view.MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(c);
                c.recycle();
                return true;
            }
        } else if (gStan == 2) {
            if (akcja == android.view.MotionEvent.ACTION_UP) {
                float dx = e.getRawX() - gX;
                long t = Math.max(1, e.getEventTime() - gCzas);
                float szer = getResources().getDisplayMetrics().widthPixels;
                // daleko (1/5 ekranu) albo szybko (krotki ruch, ale zamaszysty)
                if (Math.abs(dx) > szer / 5 || (Math.abs(dx) > Ui.dp(this, 48) && Math.abs(dx) / t > 0.6f)) {
                    boolean wLewo = dx < 0;
                    if (Teksty.rtl(Gra.jezyk)) wLewo = !wLewo;   // pasek w RTL jest odwrocony
                    int cel = zakladka() + (wLewo ? 1 : -1);
                    if (cel >= 0 && cel < KLASY.length) idz(this, cel, wLewo);
                }
                gStan = 0;
            } else if (akcja == android.view.MotionEvent.ACTION_CANCEL) {
                gStan = 0;
            }
            return true;
        }
        return super.dispatchTouchEvent(e);
    }

    /** Czy dotyk zaczal sie na liscie przewijanej w bok (np. zakladki ustawien, kolory) - tam palec przewija liste. */
    private static boolean wPoziomejLiscie(View v, int x, int y) {
        if (v.getVisibility() != View.VISIBLE) return false;
        int[] p = new int[2];
        v.getLocationOnScreen(p);
        if (x < p[0] || y < p[1] || x >= p[0] + v.getWidth() || y >= p[1] + v.getHeight()) return false;
        if (v instanceof android.widget.HorizontalScrollView && (v.canScrollHorizontally(1) || v.canScrollHorizontally(-1))) return true;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) if (wPoziomejLiscie(g.getChildAt(i), x, y)) return true;
        }
        return false;
    }

    /** Przejscie po przesunieciu palcem - z animacja wjazdu z boku. */
    static void idz(Activity a, int nr, boolean wLewo) {
        idz(a, nr, wLewo ? R.anim.wjazd_z_prawej : R.anim.wjazd_z_lewej, wLewo ? R.anim.wyjazd_w_lewo : R.anim.wyjazd_w_prawo);
    }

    /** Przejscie do zakladki. Stos zawsze: [Start] albo [Start, zakladka(, podekran)] - "wstecz" wraca do Startu. */
    static void idz(Activity a, int nr) {
        idz(a, nr, 0, 0);
    }

    /** wej/wyj = animacje (0, 0 = bez animacji, jak po stuknieciu w pasek). */
    private static void idz(Activity a, int nr, int wej, int wyj) {
        if (KLASY[nr] == a.getClass()) return;
        int bez = wej == 0 ? Intent.FLAG_ACTIVITY_NO_ANIMATION : 0;
        Intent glowny = new Intent(a, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP | bez);
        if (nr == START) {
            a.startActivity(glowny);
        } else if (a instanceof MainActivity) {
            a.startActivity(new Intent(a, KLASY[nr]).addFlags(bez));
        } else {
            a.startActivities(new Intent[]{glowny.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION), new Intent(a, KLASY[nr]).addFlags(bez)});
        }
        a.overridePendingTransition(wej, wyj);
    }
}
