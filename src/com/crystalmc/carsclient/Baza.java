package com.crystalmc.carsclient;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Wspolna powloka ekranow Cars Client: pasek nawigacji (poziomo z lewej, pionowo na dole) + tresc.
 * Podklasa buduje tresc jak dawniej (setContentView(widok)) - Baza owija ja paskiem.
 * Obracanie (ustawienie "obrot", od 19.12 domyslnie wlaczone): ekran nie jest tworzony od nowa,
 * tylko przebudowywany z plynnym przejsciem (configChanges w manifescie).
 *
 * 19.12.2026 - plynny pasek: pasek stoi w miejscu (przejscia bez animacji okna), zaznaczenie to osobna "pigulka",
 * ktora przejezdza do nowej ikony; tresc przy przesuwaniu palcem jedzie razem z palcem, a obok wjezdza
 * podglad sasiedniej zakladki (zrzut z ostatniej wizyty, w pamieci; bez zrzutu - tlo z tytulem zakladki).
 */
abstract class Baza extends Activity {
    static final int START = 0, WERSJE = 1, EKRAN = 2, ZAPISY = 3, USTAWIENIA = 4;
    private static final Class<?>[] KLASY = {MainActivity.class, WersjeActivity.class, EkranActivity.class,
            ZapisyActivity.class, SettingsActivity.class};
    private static final int[] IKONY = {R.drawable.ic_nav_start, R.drawable.ic_nav_wersje, R.drawable.ic_nav_ekran,
            R.drawable.ic_nav_zapisy, R.drawable.ic_nav_ustawienia};
    private static final String[] KLUCZE = {"nav_start", "nav_versions", "nav_display", "nav_saves", "settings"};
    /** Extra przejscia: z ktorej zakladki (int), czy po przesunieciu palcem (tresc juz na miejscu). */
    private static final String Z_ZAKLADKI = "cfal_z_zakladki", PO_PRZESUNIECIU = "cfal_po_przesunieciu",
            BEZ_PODGLADU = "cfal_bez_podgladu";
    /** Krzywa "emphasized" z Material 3 - szybki start, miekkie dojscie. */
    private static final PathInterpolator KRZYWA = new PathInterpolator(0.2f, 0f, 0f, 1f);

    /** Zrzuty tresci zakladek (do podgladu przy przesuwaniu). Kasowane przy zmianie wygladu (Ui.wersja). */
    private static final Bitmap[] ZRZUTY = new Bitmap[KLASY.length];
    private static int zrzutyWersja = -1;

    private int mojaWersja;
    private int orientacja;
    private boolean plynnie;
    private float obrotIkon;
    private final ArrayList<View> ikony = new ArrayList<>();
    // uklad biezacego ekranu - odstepy od paskow systemu ustawia odstepy()
    private FrameLayout pasNaw;
    private LinearLayout pasPozycje;
    private View wskaznik;
    private final View[] pozycje = new View[KLASY.length];
    private final ImageView[] ikonyNaw = new ImageView[KLASY.length];
    private final TextView[] napisyNaw = new TextView[KLASY.length];
    /** Ostatnio ustawione (0 = nic) - kolor i pogrubienie zmieniane w kazdej klatce zacinaly przesuwanie. */
    private final int[] kolorNaw = new int[KLASY.length], gruboscNaw = new int[KLASY.length];
    private FrameLayout ramkaTresci;
    private View tresc;
    private View sasiad;
    private int sasiadNr = -1;
    /** Szybkie przesuwanie: zakladka "wirtualna" (podglad, na ktorym juz stoimy, zanim otworzy sie jej ekran); -1 = prawdziwa tresc. */
    private int wirt = -1;
    private View podloga;
    /** Dokad jedzie biezaca animacja przejscia (-1 = powrot na miejsce) i jej koncowe przesuniecie. */
    private int animCel = -1;
    private float animDoX;
    /** Przesuniecie zrobione w chwili, gdy nastepny ekran dopiero sie otwieral (+1/-1) - wykona je nowy ekran. */
    private static int zalegle;
    private static long zalegleKiedy;
    private static Baza biezaca;
    /** Po dojezdzie chwile stoimy na podgladzie (wyglada tak samo), zeby nastepne szybkie przesuniecie nie trafilo w zmiane ekranu. */
    private final Runnable otworz = new Runnable() {
        @Override
        public void run() {
            if (wirt < 0 || odjezdza || anim != null || gStan == 2) return;
            odjezdza = true;      // tresc jest juz odsunieta - bez zrzutu w onPause
            idz(Baza.this, wirt, true);
        }
    };

    private void otworzZaChwile() {
        View d = getWindow().getDecorView();
        d.removeCallbacks(otworz);
        sprawdzZrzuty();
        d.postDelayed(otworz, wirt >= 0 && ZRZUTY[wirt] == null ? 150 : 800);   // bez podgladu (sam tytul) - szybciej prawdziwa tresc
    }

    /**
     * Podmiana ekranow gubi dotyk (system zabiera palec staremu oknu), wiec czeka, az palce odpoczna. Zeby nie bylo tego czuc,
     * stukniecie, przewiniecie w pionie i "wstecz" na podgladzie otwieraja prawdziwy ekran od razu i tam sa wykonywane.
     */
    private static float tapX = -1, tapY, rzutY;
    private static long gestKiedy;
    /** Przewiniecie tresci w chwili zrobienia zrzutu (stukniecie powtarzamy tylko, gdy podglad pokazywal sama gore). */
    private static final int[] ZRZUT_Y = new int[KLASY.length];
    private boolean wznowiony;

    private void otworzZGestem(float x, float y, float vy) {
        tapX = x;
        tapY = y;
        rzutY = vy;
        gestKiedy = android.os.SystemClock.uptimeMillis();
        otworz.run();
    }

    private void odbierzGest(final int prob) {
        if (tapX < 0 && rzutY == 0) return;
        getWindow().getDecorView().postOnAnimation(new Runnable() {
            @Override
            public void run() {
                if (biezaca != Baza.this || isFinishing() || (tapX < 0 && rzutY == 0)) return;
                boolean stare = android.os.SystemClock.uptimeMillis() - gestKiedy > 1000;
                if (!stare && prob > 0 && (ramkaTresci == null || ramkaTresci.getWidth() <= 0 || ramkaTresci.isLayoutRequested())) {
                    odbierzGest(prob - 1);
                    return;
                }
                float x = tapX, y = tapY, vy = rzutY;
                tapX = -1;
                rzutY = 0;
                if (stare || ramkaTresci == null || ramkaTresci.getWidth() <= 0 || gStan == 1 || gStan == 2) return;
                if (vy != 0) {
                    if (tresc instanceof android.widget.ScrollView) ((android.widget.ScrollView) tresc).fling(Math.round(-vy));
                    return;
                }
                long t0 = android.os.SystemClock.uptimeMillis();
                stuknij(t0, t0, MotionEvent.ACTION_DOWN, x, y);
                stuknij(t0, t0 + 40, MotionEvent.ACTION_UP, x, y);
            }
        });
    }

    private void stuknij(long t0, long t, int akcja, float x, float y) {
        MotionEvent e = MotionEvent.obtain(t0, t, akcja, x, y, 0);
        super.dispatchTouchEvent(e);
        e.recycle();
    }

    @Override
    public void onBackPressed() {
        if (wirt >= 0 && !odjezdza) {        // na podgladzie: "wstecz" dotyczy strony, ktora widac
            getWindow().getDecorView().removeCallbacks(otworz);
            zatrzymajAnim();
            if (zakladka() == START) naMiejsce();
            else idz(this, START);
            return;
        }
        super.onBackPressed();
    }
    private boolean ukladPoziomy;
    private final Rect odst = new Rect();
    /** Polozenie pigulki w "numerach zakladek" (np. 2.5 = w polowie miedzy Ekranem a Zapisami). */
    private float wskPoz = Float.NaN;
    /** Przesuniecie tresci w px (przesuwanie palcem / wjazd). */
    private float przes;
    private float wjazdAlfa = 1f;
    private ValueAnimator anim;
    // przejscie przy wejsciu na ekran (z extra intencji) - zuzywane przy pierwszym setContentView
    private int wejZ = -1;
    private boolean wejPoPrzesunieciu, wejBezPodgladu;
    private boolean odjezdza;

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
        if (z == null) z = Ui.konfigTabletu(base);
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
        najszybszyEkran();
        if (b == null) czytajWejscie(getIntent());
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

    /** Prosi o najszybsze odswiezanie w tej samej rozdzielczosci (np. 120 Hz); system i tak zwolni przy oszczedzaniu baterii. */
    @SuppressWarnings("deprecation")
    private void najszybszyEkran() {
        if (Ui.zegarek || Build.VERSION.SDK_INT < 23 || robiePodglad) return;
        try {
            android.view.Display d = getWindowManager().getDefaultDisplay();
            android.view.Display.Mode m = d.getMode();
            float hz = m.getRefreshRate();
            for (android.view.Display.Mode x : d.getSupportedModes())
                if (x.getPhysicalWidth() == m.getPhysicalWidth() && x.getPhysicalHeight() == m.getPhysicalHeight()) hz = Math.max(hz, x.getRefreshRate());
            android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.preferredRefreshRate = hz;
            getWindow().setAttributes(lp);
        } catch (Throwable ignored) {
        }
    }

    /** Start (singleTop) dostaje powrot z innej zakladki jako nowa intencje. */
    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        czytajWejscie(i);
    }

    private void czytajWejscie(Intent i) {
        wejZ = -1;
        wejPoPrzesunieciu = false;
        wejBezPodgladu = false;
        if (i == null) return;
        try {
            wejZ = i.getIntExtra(Z_ZAKLADKI, -1);
            wejPoPrzesunieciu = i.getBooleanExtra(PO_PRZESUNIECIU, false);
            wejBezPodgladu = i.getBooleanExtra(BEZ_PODGLADU, false);
            i.removeExtra(BEZ_PODGLADU);
            i.removeExtra(Z_ZAKLADKI);
            i.removeExtra(PO_PRZESUNIECIU);
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (robiePodglad) return;
        UslugaPobierania.naEkranie(this);
        ((DisplayManager) getSystemService(DISPLAY_SERVICE)).registerDisplayListener(ekran, null);
    }

    @Override
    protected void onStop() {
        if (robiePodglad) {
            super.onStop();
            return;
        }
        ((DisplayManager) getSystemService(DISPLAY_SERVICE)).unregisterDisplayListener(ekran);
        super.onStop();
        UslugaPobierania.widoczne = Math.max(0, UslugaPobierania.widoczne - 1);
    }

    static void ustawObrot(Activity a) {
        a.setRequestedOrientation(Ui.zegarek ? ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                : Ui.obrot ? ActivityInfo.SCREEN_ORIENTATION_USER : ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean wrocil = odjezdza;
        odjezdza = false;
        wznowiony = true;
        biezaca = this;
        if (odrazuCel >= 0) zdejmij(warstwy[0]);
        if (odrazuCel >= 0 || (wirt >= 0 && anim == null && wrocil)) naMiejsce();
        odrazuCel = -1;
        if (mojaWersja != Ui.wersja) {
            mojaWersja = Ui.wersja;
            recreate();
            return;
        }
        // awaria gry: okno na kazdej zakladce (Start sprawdza sam, po synchronizacji ustawien)
        if (!(this instanceof MainActivity)) Awaria.sprawdz(this);
        odbierzZalegle();
        odbierzKlik(20);
        odbierzGest(20);
        podgladyPozniej(350);
    }

    @Override
    protected void onDestroy() {
        getWindow().getDecorView().removeCallbacks(podglady);
        if (biezaca == this) biezaca = null;
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        wznowiony = false;
        // zrzut do podgladu (po przesunieciu tresc jest juz odsunieta - zrzut zrobiony przy starcie gestu)
        getWindow().getDecorView().removeCallbacks(otworz);
        getWindow().getDecorView().removeCallbacks(odswiezZrzut);
        if (!odjezdza && (!poziomo() || (zrzutStary && podgladPoziomo()))) zrobZrzut();
        super.onPause();
    }

    /** Zmiana orientacji bez tworzenia ekranu od nowa. */
    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        if (c.orientation != orientacja) {
            obrotIkon = c.orientation == Configuration.ORIENTATION_PORTRAIT ? -90 : 90;
            orientacja = c.orientation;
            plynnie = true;
            zatrzymajAnim();
            przes = 0;
            wjazdAlfa = 1f;
            wskPoz = Float.NaN;
            przebuduj();
            Awaria.poObrocie(this);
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
        // przebudowa (np. przyszla lista gier) w chwili, gdy stoimy na podgladzie: od razu prawdziwy ekran zamiast skoku z powrotem
        final int naPodgladzie = wznowiony && !odjezdza && anim == null && gStan != 2 ? wirt : -1;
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
        if (Ui.zegarek) return;
        // przejscie przy wejsciu (tylko raz); przebudowa w trakcie animacji przejmuje jej biezacy stan
        if (wejZ >= 0 || wejPoPrzesunieciu) {
            int z = wejZ;
            boolean poPrz = wejPoPrzesunieciu;
            wejZ = -1;
            wejPoPrzesunieciu = false;
            wejdz(z, poPrz);
            if (poPrz) bezPodskoku();
            if (poPrz && wejBezPodgladu) pojaw();
            wejBezPodgladu = false;
        } else if (Float.isNaN(wskPoz) || anim == null) {
            wskPoz = zakladka();
            przes = 0;
            wjazdAlfa = 1f;
        }
        zastosujStan();
        if (naPodgladzie >= 0) {
            odjezdza = true;
            idz(this, naPodgladzie, true);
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
        ikony.clear();
        for (int i = 0; i < 4; i++) pas.addView(pozycja(i, poz));
        if (poz) {
            // wolne miejsce (w przyszlosci: Mody) - ustawienia zawsze na dole
            pas.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
        }
        pas.addView(pozycja(USTAWIENIA, poz));

        // pasek = ramka: pod spodem pigulka zaznaczenia, na wierzchu ikony
        FrameLayout pasR = new FrameLayout(this);
        pasR.setBackgroundColor(Ui.PASEK);
        pasR.setClipChildren(false);
        pasR.setClipToPadding(false);
        wskaznik = new View(this);
        wskaznik.setBackground(Ui.ksztalt(this, Ui.alfa(Ui.AKCENT, Ui.ciemny ? 0x33 : 0x26), 14, 0, 0));
        wskaznik.setVisibility(View.INVISIBLE);
        pasR.addView(wskaznik, new FrameLayout.LayoutParams(1, 1, Gravity.TOP | Gravity.LEFT));
        pasR.addView(pas, Ui.pelny());
        pas.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                ustawWskaznik();   // od razu w ukladzie - pigulka jest juz na pierwszej klatce ekranu
            }
        });

        FrameLayout ramka = new FrameLayout(this);
        ramka.addView(tresc, Ui.pelny());
        ramka.setClipToPadding(false);
        for (int i = 0; i < warstwy.length; i++) ramka.addView(warstwy[i] = new Podglad(this), Ui.pelny());
        zrzutStary = true;
        ramka.getViewTreeObserver().addOnDrawListener(new android.view.ViewTreeObserver.OnDrawListener() {
            @Override
            public void onDraw() {
                if (!spoczynek()) return;
                zrzutStary = true;
                View d = getWindow().getDecorView();
                d.removeCallbacks(odswiezZrzut);
                d.postDelayed(odswiezZrzut, 400);
            }
        });

        View linia = new View(this);
        linia.setBackgroundColor(Ui.OBRYS);
        if (poz) {
            kor.addView(pasR, new LinearLayout.LayoutParams(szerPaska(), ViewGroup.LayoutParams.MATCH_PARENT));
            kor.addView(linia, new LinearLayout.LayoutParams(Math.max(1, Ui.dp(this, 0.7f)), ViewGroup.LayoutParams.MATCH_PARENT));
            kor.addView(ramka, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        } else {
            kor.addView(ramka, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            kor.addView(linia, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 0.7f))));
            kor.addView(pasR, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        FrameLayout caly = new FrameLayout(this);
        caly.setBackgroundColor(Ui.TLO);
        caly.addView(kor, Ui.pelny());

        pasNaw = pasR;
        pasPozycje = pas;
        ramkaTresci = ramka;
        this.tresc = tresc;
        sasiad = null;
        sasiadNr = -1;
        podloga = null;
        wirt = -1;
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
        pasPozycje = null;
        wskaznik = null;
        ramkaTresci = null;
        this.tresc = null;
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
        ulozWarstwy();
    }

    private View pozycja(final int nr, boolean poz) {
        FrameLayout f = new FrameLayout(this);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        boolean zNapisem = Ui.napisy;
        l.setPadding(0, Ui.dp(this, zNapisem ? 7 : 11), 0, Ui.dp(this, zNapisem ? 6 : 11));
        ImageView ik = new ImageView(this);
        ik.setImageResource(IKONY[nr]);
        ik.setImageTintList(ColorStateList.valueOf(Ui.CIEMNOSZARY));
        l.addView(ik, new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24)));
        ikony.add(ik);
        ikonyNaw[nr] = ik;
        kolorNaw[nr] = gruboscNaw[nr] = 0;
        String napis = t(KLUCZE[nr]);
        napisyNaw[nr] = null;
        if (zNapisem) {
            final TextView n = Ui.tekst(this, napis, 10, Ui.CIEMNOSZARY, false);
            n.setSingleLine(true);
            n.setGravity(Gravity.CENTER);
            n.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {       // dlugi napis (grecki): mniejszy zamiast uciety
                @Override
                public void onLayoutChange(View v, int a, int b, int c, int d, int e, int f, int g, int h) {
                    final float ile = n.getPaint().measureText(n.getText().toString()), jest = n.getWidth();
                    if (jest > 0 && ile > jest && n.getTextSize() > Ui.dp(Baza.this, 6)) n.post(new Runnable() {
                        @Override
                        public void run() {
                            n.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, n.getTextSize() * Math.max(0.7f, jest / ile * 0.97f));
                        }
                    });
                }
            });
            l.addView(n);
            napisyNaw[nr] = n;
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
        f.setBackground(Ui.klikalny(this, Ui.ksztalt(this, 0x00000000, 14, 0, 0), 14));
        f.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                przejdz(nr);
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
        pozycje[nr] = f;
        return f;
    }

    // ---------- pigulka zaznaczenia + przesuniecie tresci ----------

    /** Ustawia pigulke, kolory ikon i polozenie tresci wedlug wskPoz / przes / wjazdAlfa. */
    private void zastosujStan() {
        ustawWskaznik();
        if (wirt >= 0 && podloga != null) {
            podloga.setTranslationX(przes);
        } else if (tresc != null) {
            tresc.setTranslationX(przes);
            tresc.setAlpha(wjazdAlfa);
        }
        if (sasiad != null) {
            float w = ramkaTresci.getWidth();
            int kier = sasiadNr > strona() ? 1 : -1;
            if (Teksty.rtl(Gra.jezyk)) kier = -kier;
            sasiad.setTranslationX(przes + kier * w);
        }
    }

    private void ustawWskaznik() {
        if (wskaznik == null || pasPozycje == null || Float.isNaN(wskPoz)) return;
        float p = Math.max(0, Math.min(KLASY.length - 1, wskPoz));
        for (int i = 0; i < KLASY.length; i++) {
            float bl = Math.max(0f, 1f - Math.abs(p - i));
            int kolor = Ui.mieszaj(Ui.CIEMNOSZARY, Ui.AKCENT, bl) | 0xFF000000;
            if (kolor != kolorNaw[i]) {
                kolorNaw[i] = kolor;
                if (ikonyNaw[i] != null) ikonyNaw[i].setImageTintList(ColorStateList.valueOf(kolor));
                if (napisyNaw[i] != null) napisyNaw[i].setTextColor(kolor);
            }
            int grubosc = bl > 0.5f ? 2 : 1;
            // zmiana czcionki uklada pasek od nowa - dopiero gdy ruch sie skonczy
            if (napisyNaw[i] != null && grubosc != gruboscNaw[i] && (gruboscNaw[i] == 0 || (gStan != 2 && anim == null))) {
                gruboscNaw[i] = grubosc;
                napisyNaw[i].setTypeface(null, grubosc == 2 ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
            }
        }
        int a = (int) Math.floor(p), b = Math.min(KLASY.length - 1, a + 1);
        float f = p - a;
        View va = pozycje[a], vb = pozycje[b];
        if (va == null || vb == null || va.getWidth() == 0) return;
        float x = va.getLeft() + (vb.getLeft() - va.getLeft()) * f + pasPozycje.getLeft();
        float y = va.getTop() + (vb.getTop() - va.getTop()) * f + pasPozycje.getTop();
        int w = va.getWidth(), h = va.getHeight();
        ViewGroup.LayoutParams lp = wskaznik.getLayoutParams();
        if (lp.width != w || lp.height != h) {
            lp.width = w;
            lp.height = h;
        }
        if (wskaznik.getWidth() != w || wskaznik.getHeight() != h) {
            wskaznik.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
            int l = pasNaw.getPaddingLeft(), g = pasNaw.getPaddingTop();
            wskaznik.layout(l, g, l + w, g + h);
        }
        // w drodze pigulka lekko sie rozciaga w kierunku ruchu (jak kropla)
        float roz = (float) Math.sin(Math.PI * f) * 0.22f;
        wskaznik.setPivotX(w / 2f);
        wskaznik.setPivotY(h / 2f);
        wskaznik.setScaleX(ukladPoziomy ? 1f : 1f + roz);
        wskaznik.setScaleY(ukladPoziomy ? 1f + roz : 1f);
        wskaznik.setTranslationX(x - wskaznik.getLeft());
        wskaznik.setTranslationY(y - wskaznik.getTop());
        wskaznik.setVisibility(View.VISIBLE);
    }

    private void zatrzymajAnim() {
        if (anim != null) {
            ValueAnimator a = anim;
            anim = null;
            a.removeAllListeners();
            a.cancel();
        }
    }

    /** Wejscie na zakladke: pigulka jedzie z poprzedniej, tresc wjezdza z boku (po stuknieciu w pasek). */
    private void wejdz(int z, boolean poPrzesunieciu) {
        final int cel = zakladka();
        zatrzymajAnim();
        if (poPrzesunieciu || z < 0 || z == cel) {
            wskPoz = cel;
            przes = 0;
            wjazdAlfa = 1f;
            return;
        }
        final float odP = z;
        int kier = cel > z ? 1 : -1;
        if (Teksty.rtl(Gra.jezyk)) kier = -kier;
        final float odX = kier * Ui.dp(this, 36);
        wskPoz = odP;
        przes = odX;
        wjazdAlfa = 0f;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(300);
        a.setInterpolator(KRZYWA);
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator v) {
                float t = (float) v.getAnimatedValue();
                wskPoz = odP + (cel - odP) * t;
                przes = odX * (1f - t);
                wjazdAlfa = Math.min(1f, t * 1.6f);
                zastosujStan();
            }
        });
        a.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator x) {
                if (anim != x) return;
                anim = null;
                wskPoz = cel;
                przes = 0;
                wjazdAlfa = 1f;
                zastosujStan();
            }
        });
        anim = a;
        ruszPoKlatce(a);
    }

    /** Po przesunieciu na zakladke bez podgladu: tresc lagodnie sie pojawia zamiast wyskoczyc. */
    private void pojaw() {
        wjazdAlfa = 0f;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(180);
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator v) {
                wjazdAlfa = (float) v.getAnimatedValue();
                zastosujStan();
            }
        });
        a.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator x) {
                if (anim == x) anim = null;
                wjazdAlfa = 1f;
                zastosujStan();
            }
        });
        anim = a;
        ruszPoKlatce(a);
    }

    /** Pierwsza klatka nowego ekranu trwa najdluzej - animacja liczona juz od niej przeskakiwala poczatek. */
    private void ruszPoKlatce(final ValueAnimator a) {
        final View d = getWindow().getDecorView();
        d.postOnAnimation(new Runnable() {
            @Override
            public void run() {
                d.postOnAnimation(new Runnable() {
                    @Override
                    public void run() {
                        if (anim == a) a.start();
                    }
                });
            }
        });
    }

    // ---------- zrzuty zakladek (podglad sasiada przy przesuwaniu) ----------

    private boolean glownyEkranZakladki() {
        int z = zakladka();
        return z >= 0 && z < KLASY.length && KLASY[z] == getClass() && !getIntent().hasExtra("folder");
    }

    /** Wybrano inna gre z listy w naglowku: ten sam ekran, dane nowej gry. */
    void zmianaGry() {
        przebuduj();
    }

    /** Zmieniono wybrana gre: podglady innych zakladek (znaczek wersji, ustawienia gry) sa nieaktualne. */
    static void zapomnijZrzuty() {
        for (int i = 0; i < ZRZUTY.length; i++) ZRZUTY[i] = null;
    }

    private static void sprawdzZrzuty() {
        if (zrzutyWersja != Ui.wersja) {
            zrzutyWersja = Ui.wersja;
            for (int i = 0; i < ZRZUTY.length; i++) ZRZUTY[i] = null;
        }
    }

    /** 565 zmienia odcien ciemnego tla (widac przy podmianie na prawdziwy ekran); oszczedzamy tylko na slabych i starych telefonach. */
    private boolean pelneKolory() {
        android.app.ActivityManager m = (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
        if (m == null) return false;
        // stare urzadzenia z malym ekranem (tablet 1024x600: 2,3 MB na zakladke) tez dostaja pelne kolory
        if (Build.VERSION.SDK_INT < 26) return m.getMemoryClass() >= 96 && ramkaTresci != null && ramkaTresci.getWidth() * ramkaTresci.getHeight() <= 1000000;
        return !m.isLowRamDevice();
    }

    private void zrobZrzut() {
        if (Ui.zegarek || ramkaTresci == null || tresc == null || wirt >= 0 || odrazuCel >= 0 || !glownyEkranZakladki()) return;
        int w = ramkaTresci.getWidth(), h = ramkaTresci.getHeight();
        if (w <= 0 || h <= 0) return;
        sprawdzZrzuty();
        try {
            Bitmap b = ZRZUTY[zakladka()];
            if (b == null || b.getWidth() != w || b.getHeight() != h) b = Bitmap.createBitmap(w, h, pelneKolory() ? Bitmap.Config.ARGB_8888 : Bitmap.Config.RGB_565);
            b.setHasAlpha(false);
            Canvas c = new Canvas(b);
            c.drawColor(Ui.TLO);
            float tx = tresc.getTranslationX(), al = tresc.getAlpha();
            int sv = sasiad != null ? sasiad.getVisibility() : View.GONE;
            tresc.setTranslationX(0);
            tresc.setAlpha(1f);
            if (sasiad != null) sasiad.setVisibility(View.INVISIBLE);
            ramkaTresci.draw(c);
            tresc.setTranslationX(tx);
            tresc.setAlpha(al);
            if (sasiad != null) sasiad.setVisibility(sv);
            ZRZUTY[zakladka()] = b;
            ZRZUT_Y[zakladka()] = tresc.getScrollY();
            zrzutStary = false;
            b.prepareToDraw();          // od razu do pamieci grafiki - nie w trakcie ruchu
        } catch (Throwable t) {
            ZRZUTY[zakladka()] = null;   // np. brak pamieci - podglad bedzie samym tytulem
        }
    }

    /** Ekran rysowal sie od ostatniego zrzutu (przewiniecie, nowa tresc) - zrzut odswiezamy, gdy nic sie nie rusza. */
    private boolean zrzutStary = true;
    private final Runnable odswiezZrzut = new Runnable() {
        @Override
        public void run() {
            if (biezaca != Baza.this || isFinishing() || !zrzutStary || !spoczynek() || !(przesuwanie() || podgladPoziomo())) return;
            zrobZrzut();
        }
    };

    private boolean spoczynek() {
        return odrazuCel < 0 && gStan != 1 && gStan != 2 && gStan != 6 && anim == null && wirt < 0 && sasiad == null && !odjezdza;
    }

    /** Trwa tworzenie podgladu: tworzona zakladka nie rejestruje sie jako widoczna. */
    private static boolean robiePodglad;

    /** Cala tresc jest juz ulozona (podglad w tle) - ostatnie poprawki wymiarow. */
    protected void poUlozeniu() {
    }

    private void podgladyPozniej(long ms) {
        View d = getWindow().getDecorView();
        d.removeCallbacks(podglady);
        d.postDelayed(podglady, ms);
    }

    /** W wolnej chwili robi po jednym podgladzie jeszcze nieodwiedzonych zakladek (inaczej pierwsze przesuniecie pokazywalo szare tlo). */
    private final Runnable podglady = new Runnable() {
        @Override
        public void run() {
            if (biezaca != Baza.this || isFinishing() || odrazuCel >= 0 || !(przesuwanie() || podgladPoziomo())) return;
            if (gStan == 1 || gStan == 2 || anim != null || wirt >= 0 || ramkaTresci.getWidth() <= 0) {
                podgladyPozniej(250);
                return;
            }
            for (int i = 1; i < KLASY.length; i++) {          // najpierw sasiedzi
                for (int nr : new int[]{zakladka() + i, zakladka() - i}) {
                    if (nr <= START || nr >= KLASY.length || jestPodglad(nr) || NIEUDANE[nr]) continue;
                    zrobPodglad(nr);
                    podgladyPozniej(wolny(Baza.this) ? 200 : 60);
                    return;
                }
            }
        }
    };
    private static final boolean[] NIEUDANE = new boolean[KLASY.length];

    private boolean jestPodglad(int nr) {
        sprawdzZrzuty();
        Bitmap b = ZRZUTY[nr];
        return b != null && b.getWidth() == ramkaTresci.getWidth() && b.getHeight() == ramkaTresci.getHeight();
    }

    /** Buduje zakladke nr bez pokazywania jej (osadzona, nigdy nie wznowiona) i zapamietuje jej zrzut. */
    @SuppressWarnings("deprecation")
    private void zrobPodglad(int nr) {
        if (nr <= START || nr >= KLASY.length || NIEUDANE[nr] || robiePodglad) return;
        long t0 = android.os.SystemClock.uptimeMillis();
        robiePodglad = true;
        android.app.LocalActivityManager m = null;
        try {
            m = new android.app.LocalActivityManager(this, true);
            m.dispatchCreate(null);
            m.startActivity("p", new Intent(this, KLASY[nr]));
            Baza z = (Baza) m.getActivity("p");
            z.przebuduj();
            z.ramkaTresci.setPadding(ramkaTresci.getPaddingLeft(), ramkaTresci.getPaddingTop(),
                    ramkaTresci.getPaddingRight(), ramkaTresci.getPaddingBottom());
            z.ulozWarstwy();
            z.ulozPodglad(ramkaTresci.getWidth(), ramkaTresci.getHeight());
            z.poUlozeniu();
            z.ulozPodglad(ramkaTresci.getWidth(), ramkaTresci.getHeight());
            wysrodkujNapisy(z.ramkaTresci);
            z.zrobZrzut();
        } catch (Throwable t) {
            android.util.Log.w("CarsClient", "podglad " + nr, t);
        }
        try {
            if (m != null) m.dispatchDestroy(true);
        } catch (Throwable t) {
            android.util.Log.w("CarsClient", "podglad koniec " + nr, t);
        }
        robiePodglad = false;
        if (!jestPodglad(nr)) NIEUDANE[nr] = true;      // zostaje sam tytul, bez ponawiania
        android.util.Log.i("CarsClient", "podglad " + nr + ": " + (android.os.SystemClock.uptimeMillis() - t0) + " ms, " + jestPodglad(nr));
    }

    /** Wysrodkowany napis w jednej linii android ustawia dopiero tuz przed pierwszym rysowaniem w oknie - na obrazku robionym w tle byl pusty. */
    private static void wysrodkujNapisy(View v) {
        if (v instanceof android.widget.TextView) ((android.widget.TextView) v).onPreDraw();
        else if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) wysrodkujNapisy(((ViewGroup) v).getChildAt(i));
    }

    private void ulozPodglad(int w, int h) {
        ramkaTresci.forceLayout();
        ramkaTresci.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        ramkaTresci.layout(0, 0, w, h);
    }

    /**
     * Dwie warstwy na podglady, zawsze w ukladzie (niewidoczne): pokazanie i podmiana obrazka to samo rysowanie.
     * Dokladanie widoku w trakcie ruchu ukladalo caly ekran od nowa i gubilo klatke przy kazdym przesunieciu.
     */
    private static final class Podglad extends View {
        private Bitmap obraz;

        Podglad(Activity a) {
            super(a);
            setVisibility(INVISIBLE);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void pokaz(Bitmap b) {
            obraz = b;
            invalidate();
            setVisibility(VISIBLE);
        }

        @Override
        protected void onDraw(Canvas c) {
            if (obraz != null) c.drawBitmap(obraz, 0, 0, null);
        }
    }

    private final Podglad[] warstwy = new Podglad[2];

    /** Zrzut obejmuje padding ramki - warstwy leza na calej ramce (ujemne marginesy). */
    private void ulozWarstwy() {
        for (Podglad w : warstwy) {
            if (w == null) continue;
            FrameLayout.LayoutParams lp = Ui.pelny();
            lp.setMargins(-ramkaTresci.getPaddingLeft(), -ramkaTresci.getPaddingTop(), -ramkaTresci.getPaddingRight(), -ramkaTresci.getPaddingBottom());
            w.setLayoutParams(lp);
        }
    }

    private void zdejmij(View v) {
        if (v == null || ramkaTresci == null) return;
        if (v instanceof Podglad) {
            v.setVisibility(View.INVISIBLE);
            ((Podglad) v).obraz = null;
        } else {
            ramkaTresci.removeView(v);
        }
    }

    /** Warstwa z podgladem zakladki nr obok biezacej tresci. */
    private void pokazSasiada(int nr) {
        if (sasiadNr == nr && sasiad != null) return;
        zdejmij(sasiad);
        sasiad = null;
        sasiadNr = nr;
        if (nr < 0) return;
        if (!jestPodglad(nr)) zrobPodglad(nr);      // bardzo szybki palec: podgladu jeszcze nie ma
        Podglad wolna = warstwy[0] != podloga ? warstwy[0] : warstwy[1];
        if (jestPodglad(nr) && wolna != null && wolna.getWidth() == ZRZUTY[nr].getWidth() && wolna.getHeight() == ZRZUTY[nr].getHeight()) {
            wolna.pokaz(ZRZUTY[nr]);
            sasiad = wolna;
            return;
        }
        // jeszcze nie odwiedzona: tlo z tytulem zakladki (prawdziwa tresc pojawi sie po przejsciu)
        FrameLayout s = new FrameLayout(this);
        s.setBackgroundColor(Ui.TLO);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.addView(Ui.naglowek(this, t(KLUCZE[nr]), null));
        s.addView(l, Ui.pelny());
        ramkaTresci.addView(s, Ui.pelny());
        sasiad = s;
    }

    /** Zakladka, na ktorej wzrokowo stoimy. */
    private int strona() {
        return wirt >= 0 ? wirt : zakladka();
    }

    /**
     * Palec zlapal ekran w trakcie dojazdu do nastepnej zakladki: uznajemy, ze juz na niej jestesmy (jej podglad staje sie trescia),
     * wiec nowe przesuniecie prowadzi do kolejnej zakladki, a nie jeszcze raz do tej samej.
     */
    private void awansujSasiada() {
        int cel = animCel;
        animCel = -1;
        if (cel < 0 || sasiad == null || sasiadNr != cel) return;
        zdejmij(podloga);
        podloga = null;
        przes -= animDoX;
        if (cel == zakladka()) {          // wrocilismy na wlasna zakladke - znowu prawdziwa tresc
            schowajSasiada();
            wirt = -1;
            tresc.setVisibility(View.VISIBLE);
        } else {
            podloga = sasiad;
            sasiad = null;
            sasiadNr = -1;
            wirt = cel;
            tresc.setVisibility(View.INVISIBLE);
        }
        wjazdAlfa = 1f;
    }

    /** Wlasna tresc z powrotem na miejscu, bez podgladow. */
    private void naMiejsce() {
        zdejmij(podloga);
        podloga = null;
        wirt = -1;
        animCel = -1;
        schowajSasiada();
        if (tresc != null) tresc.setVisibility(View.VISIBLE);
        przes = 0;
        wjazdAlfa = 1f;
        wskPoz = zakladka();
        zastosujStan();
    }

    /** Nowy ekran wykonuje przesuniecia, ktore trafily jeszcze w poprzedni (dopiero gdy ma juz wymiary). */
    private void odbierzZalegle() {
        if (zalegle != 0) odbierzZalegle(20);
    }

    private void odbierzZalegle(final int prob) {
        getWindow().getDecorView().postOnAnimation(new Runnable() {
            @Override
            public void run() {
                if (zalegle == 0 || biezaca != Baza.this || isFinishing()) return;
                if (!mozeBycPrzesuwany() || ramkaTresci.getWidth() <= 0) {
                    if (prob > 0) odbierzZalegle(prob - 1);
                    return;
                }
                if (gStan == 2 || odjezdza) return;
                int cel = wezZalegle();
                if (cel < 0) return;
                pokazSasiada(cel);
                dojedz(cel, 160);
            }
        });
    }

    /** Zabiera zapamietane przesuniecia: zakladka docelowa (-1 = nic / za stare); tresc ustawiona na miejscu. */
    private int wezZalegle() {
        int d = zalegle;
        zalegle = 0;
        if (d == 0 || android.os.SystemClock.uptimeMillis() - zalegleKiedy > 800) return -1;
        getWindow().getDecorView().removeCallbacks(otworz);
        zatrzymajAnim();
        awansujSasiada();
        przes = 0;
        wjazdAlfa = 1f;
        zastosujStan();
        int cel = Math.max(0, Math.min(KLASY.length - 1, strona() + d));
        if (cel == strona()) {
            if (wirt >= 0) otworzZaChwile();
            return -1;
        }
        zrobZrzut();
        return cel;
    }

    private void schowajSasiada() {
        zdejmij(sasiad);
        sasiad = null;
        sasiadNr = -1;
    }

    // ---------- przesuwanie palcem (tylko pionowo): tresc jedzie za palcem, pigulka razem z nia ----------

    private float gX, gY, gPocz;     // gPocz = gdzie palec dotknal ekranu (gX przesuwa sie o prog)
    private int gStan;   // 0 = nic, 1 = sledzimy, 2 = przesuniecie (dzieci dostaly CANCEL), 3 = nie nasze, 4 = ekran juz odjezdza, 5 = zapamietane
    private float gStartPrzes;
    private VelocityTracker predkosc;

    /** Przesuwanie dziala tylko na glownych ekranach zakladek (nie w podekranach, np. kopiach czy folderze). */
    private boolean przesuwanie() {
        if (Ui.zegarek || ramkaTresci == null) return false;      // na zegarku przesuniecie w prawo = systemowe "wstecz"
        return !odjezdza && mozeBycPrzesuwany();
    }

    private boolean mozeBycPrzesuwany() {
        return !Ui.zegarek && ramkaTresci != null && !poziomo() && glownyEkranZakladki();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        int akcja = e.getActionMasked();
        if (akcja == MotionEvent.ACTION_DOWN && odrazuCel >= 0 && !naPasku((int) e.getRawX(), (int) e.getRawY())) gStan = 7;
        else if (akcja == MotionEvent.ACTION_DOWN && gStan == 7) gStan = 0;
        if (gStan == 7) {       // widac podglad nowej zakladki: dotyk nie moze trafic w stara tresc pod nim
            if (akcja == MotionEvent.ACTION_DOWN) {
                gX = e.getRawX();
                gY = e.getRawY();
            } else if (akcja == MotionEvent.ACTION_UP && odrazuCel >= 0 && ZRZUTY[odrazuCel] != null && ZRZUT_Y[odrazuCel] == 0
                    && Math.abs(e.getRawX() - gX) < Ui.dp(this, 16) && Math.abs(e.getRawY() - gY) < Ui.dp(this, 16)) {
                tapX = e.getX();
                tapY = e.getY();
                rzutY = 0;
                gestKiedy = android.os.SystemClock.uptimeMillis();
                if (biezaca != null && biezaca != this) biezaca.odbierzGest(20);
            }
            return true;
        }
        if (akcja == MotionEvent.ACTION_DOWN) {
            gX = gPocz = e.getRawX();
            gY = e.getRawY();
            gStan = odjezdza && mozeBycPrzesuwany() ? 4
                    : przesuwanie() && !wPoziomejLiscie(getWindow().getDecorView(), (int) gX, (int) gY) ? 1 : 3;
            if (predkosc != null) predkosc.recycle();
            predkosc = null;
            if (gStan == 1) {
                predkosc = VelocityTracker.obtain();
                predkosc.addMovement(e);
            }
            if (gStan == 1 && anim != null && naPasku((int) gX, (int) gY)) gStan = 3;   // pasek dziala takze w trakcie przejazdu
            if (gStan == 1 && zalegle != 0 && biezaca == this && !naPasku((int) gX, (int) gY)) {
                int cel = wezZalegle();      // palec wyprzedzil zapamietane przesuniecie - wykonaj je od razu
                if (cel >= 0) {
                    pokazSasiada(cel);
                    animCel = cel;
                    animDoX = koniec(cel);
                    przes = animDoX;
                    awansujSasiada();
                    wskPoz = strona();
                    zastosujStan();
                }
            }
            if (gStan == 1 && wirt >= 0 && anim == null) {     // stoimy na podgladzie, jej ekran zaraz sie otworzy
                getWindow().getDecorView().removeCallbacks(otworz);
                if (naPasku((int) gX, (int) gY)) {
                    gStan = 3;                                  // stukniecie w pasek dziala normalnie
                } else {
                    gStan = 6;
                    return true;
                }
            }
            // palec w trakcie powrotu/wjazdu - lapiemy tresc tam, gdzie jest
            if (gStan == 1 && anim != null && przes != 0) {
                zatrzymajAnim();
                awansujSasiada();
                zastosujStan();
                gStan = 2;
                gStartPrzes = przes;
                gX = e.getRawX();
                return true;
            }
        } else if (akcja == MotionEvent.ACTION_POINTER_DOWN) {
            if (gStan == 1) gStan = 3;
        } else if (gStan == 4 && (akcja == MotionEvent.ACTION_MOVE || akcja == MotionEvent.ACTION_CANCEL || akcja == MotionEvent.ACTION_UP)) {
            // CANCEL: system zabiera palec staremu ekranowi w chwili podmiany - ruch i tak sie liczy
            float dx = e.getRawX() - gX, dy = e.getRawY() - gY;
            if (Math.abs(dx) > Ui.dp(this, 16) && Math.abs(dx) > 1.5f * Math.abs(dy)) {
                gStan = 5;
                MotionEvent c = MotionEvent.obtain(e);
                c.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(c);
                c.recycle();
                zalegle += (dx < 0) != Teksty.rtl(Gra.jezyk) ? 1 : -1;
                zalegleKiedy = android.os.SystemClock.uptimeMillis();
                if (biezaca != null && biezaca != this) biezaca.odbierzZalegle();   // nowy ekran juz stoi
                return true;
            }
            if (akcja == MotionEvent.ACTION_UP && wirt >= 0 && ZRZUT_Y[wirt] == 0 && !naPasku((int) gX, (int) gY)) {
                tapX = e.getX();
                tapY = e.getY();
                rzutY = 0;
                gestKiedy = android.os.SystemClock.uptimeMillis();
                if (biezaca != null && biezaca != this) biezaca.odbierzGest(20);
            }
            if (akcja == MotionEvent.ACTION_CANCEL && naPasku((int) gX, (int) gY)) {    // zabrane stukniecie w pasek
                int nr = pozycjaPod((int) gX, (int) gY);
                if (nr >= 0) przejdz(nr);
            }
        } else if (gStan == 5) {
            return true;
        } else if (gStan == 6) {
            if (predkosc != null) predkosc.addMovement(e);
            float dx = e.getRawX() - gPocz, dy = e.getRawY() - gY;
            int prog = Ui.dp(this, 16);
            boolean koniec = akcja == MotionEvent.ACTION_UP;
            if (Math.abs(dx) > prog && Math.abs(dx) > 1.5f * Math.abs(dy)) {
                gStan = 2;
                gStartPrzes = 0;
                gX = gPocz + Math.signum(dx) * prog;
                przesun(e.getRawX() - gX);
                if (!koniec) return true;
                // caly ruch w jednej porcji - ponizej od razu puszczenie
            } else if (Math.abs(dy) > prog) {
                predkosc.computeCurrentVelocity(1000);
                float vy = predkosc.getYVelocity();
                gStan = 0;
                otworzZGestem(-1, 0, vy == 0 ? Math.signum(dy) : vy);
                return true;
            } else if (koniec) {
                gStan = 0;
                if (ZRZUT_Y[wirt] == 0) otworzZGestem(e.getX(), e.getY(), 0);
                else otworz.run();
                return true;
            } else if (akcja == MotionEvent.ACTION_CANCEL) {
                gStan = 0;
                otworzZaChwile();
                return true;
            } else {
                return true;
            }
        }
        if (gStan == 1 && akcja == MotionEvent.ACTION_MOVE) {
            if (predkosc != null) predkosc.addMovement(e);
            float dx = e.getRawX() - gX, dy = e.getRawY() - gY;
            int prog = Ui.dp(this, 16);
            if (Math.abs(dy) > prog && Math.abs(dy) > Math.abs(dx)) {
                gStan = 3;   // przewijanie w gore/dol - nie przeszkadzamy
            } else if (Math.abs(dx) > prog && Math.abs(dx) > 1.5f * Math.abs(dy)) {
                gStan = 2;   // nasze: dzieci (przycisk, lista) dostaja CANCEL, nic sie nie kliknie
                MotionEvent c = MotionEvent.obtain(e);
                c.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(c);
                c.recycle();
                zatrzymajAnim();
                if (zrzutStary || !jestPodglad(zakladka())) zrobZrzut();
                gX = gPocz + Math.signum(dx) * prog;          // bez skoku o prog, ale i bez gubienia drogi
                gStartPrzes = 0;
                przesun(e.getRawX() - gX);
                return true;
            }
        } else if (gStan == 2) {
            if (predkosc != null) predkosc.addMovement(e);
            if (akcja == MotionEvent.ACTION_MOVE) {
                przesun(gStartPrzes + e.getRawX() - gX);
            } else if (akcja == MotionEvent.ACTION_UP) {
                float v = 0;
                if (predkosc != null) {
                    predkosc.computeCurrentVelocity(1000);
                    v = predkosc.getXVelocity();
                }
                // telefon zajety: caly ruch przyszedl w 1-2 porcjach - koncowka drogi i predkosc liczone z calego gestu
                float g = e.getRawX() - gPocz;
                long ms = Math.max(1, e.getEventTime() - e.getDownTime());
                if (Math.abs(v) < Ui.dp(this, 500) && ms < 250 && Math.abs(g) > Ui.dp(this, 48)) v = g * 1000f / ms;
                if (e.getRawX() != gX) przesun(gStartPrzes + e.getRawX() - gX);
                if (wirt >= 0 && przes == 0 && Math.abs(e.getRawX() - gPocz) < Ui.dp(this, 16)) {
                    if (predkosc != null) predkosc.recycle();
                    predkosc = null;
                    gStan = 0;
                    otworz.run();       // stukniecie w podglad - od razu prawdziwy ekran
                    return true;
                }
                if (przes != 0 && Math.abs(g) < Ui.dp(this, 16)) {
                    if (predkosc != null) predkosc.recycle();
                    predkosc = null;
                    dojedz(-1, 160);
                } else {
                    pusc(v, g);
                }
                gStan = 0;
            } else if (akcja == MotionEvent.ACTION_CANCEL) {
                pusc(0, 0);
                gStan = 0;
            }
            return true;
        }
        if (gStan == 3 && wirt >= 0 && anim == null && !odjezdza && (akcja == MotionEvent.ACTION_UP || akcja == MotionEvent.ACTION_CANCEL))
            otworzZaChwile();
        return super.dispatchTouchEvent(e);
    }

    private boolean naPasku(int x, int y) {
        if (pasNaw == null) return false;
        int[] p = new int[2];
        pasNaw.getLocationOnScreen(p);
        return x >= p[0] && y >= p[1] && x < p[0] + pasNaw.getWidth() && y < p[1] + pasNaw.getHeight();
    }

    /** Zakladka, do ktorej prowadzi przesuniecie o dx (lub -1 na koncu paska). */
    private int celPrzesuniecia(float dx) {
        if (dx == 0) return -1;
        boolean wLewo = dx < 0;
        if (Teksty.rtl(Gra.jezyk)) wLewo = !wLewo;   // pasek w RTL jest odwrocony
        int cel = strona() + (wLewo ? 1 : -1);
        return cel >= 0 && cel < KLASY.length ? cel : -1;
    }

    private void przesun(float dx) {
        float w = Math.max(1, ramkaTresci.getWidth());
        int cel = celPrzesuniecia(dx);
        if (cel < 0) {
            dx = dx * 0.25f;            // koniec paska: opor jak w launcherze
            schowajSasiada();
        } else {
            dx = Math.max(-w, Math.min(w, dx));
            pokazSasiada(cel);
        }
        przes = dx;
        wjazdAlfa = 1f;
        float f = Math.min(1f, Math.abs(dx) / w);
        wskPoz = cel < 0 ? strona() : strona() + (cel - strona()) * f;
        zastosujStan();
    }

    /**
     * Puszczenie palca (v = predkosc, g = droga tego gestu): dalej niz 1/3 ekranu albo szybki rzut = przejscie, inaczej powrot.
     * Rzut liczy sie w strone ruchu palca - takze gdy poprzednia zakladka jeszcze nie dojechala do konca.
     */
    private void pusc(float v, float g) {
        if (predkosc != null) {
            predkosc.recycle();
            predkosc = null;
        }
        float w = Math.max(1, ramkaTresci.getWidth()), prog = Ui.dp(this, 500);
        boolean szybko = Math.abs(v) > prog;
        int cel = -1;
        if (szybko) {
            if (Math.signum(v) == Math.signum(g) || Math.signum(v) == Math.signum(przes)) cel = celPrzesuniecia(v);
        } else if (Math.abs(przes) > w / 3) {
            cel = celPrzesuniecia(przes);
        }
        float droga = Math.abs(koniec(cel) - przes) / w;
        dojedz(cel, (long) Math.max(110, Math.min(300, droga * (szybko ? 220 : 320))));
    }

    /** Koncowe przesuniecie tresci przy przejsciu do zakladki cel (-1 = zostajemy). */
    private float koniec(int cel) {
        if (cel < 0) return 0;
        float w = Math.max(1, ramkaTresci.getWidth());
        return (cel > strona()) != Teksty.rtl(Gra.jezyk) ? -w : w;
    }

    /** Animacja do zakladki cel (-1 = powrot na miejsce); na koncu otwiera jej ekran. */
    private void dojedz(int cel, long czas) {
        final float od = przes, odW = wskPoz;
        final float doX = koniec(cel), doW = cel >= 0 ? cel : strona();
        animCel = cel;
        animDoX = doX;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(czas);
        a.setInterpolator(new DecelerateInterpolator(1.6f));
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator x) {
                float t = (float) x.getAnimatedValue();
                przes = od + (doX - od) * t;
                wskPoz = odW + (doW - odW) * t;
                // po minieciu srodka widac sasiada z drugiej strony; stukniecie w pasek moze prowadzic o kilka zakladek dalej
                int obok = cel >= 0 && Math.signum(przes) == Math.signum(doX) ? cel : celPrzesuniecia(przes);
                if (obok >= 0) pokazSasiada(obok);
                zastosujStan();
            }
        });
        final int dokad = cel >= 0 ? cel : strona();
        a.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator x) {
                if (anim != x) return;
                anim = null;
                if (dokad != zakladka()) {
                    awansujSasiada();
                    if (wirt == dokad) {
                        przes = 0;
                        wskPoz = dokad;
                        zastosujStan();
                        otworzZaChwile();
                    } else {              // brak podgladu (np. ekran przebudowany w trakcie) - od razu
                        odjezdza = true;
                        idz(Baza.this, dokad, true);
                    }
                } else {
                    naMiejsce();
                }
            }
        });
        anim = a;
        a.start();
    }

    /** Stukniecie w pasek, ktore trafilo w chwile podmiany ekranow - wykona je nowy ekran. */
    /** Slaby albo stary sprzet (np. tablet z Androidem 5): budowa ekranu trwa 0,2-0,4 s, wiec bez wjazdu tresci. */
    static boolean wolny(Activity a) {
        if (Build.VERSION.SDK_INT < 24) return true;
        if (malyRam == null) {
            android.app.ActivityManager m = (android.app.ActivityManager) a.getSystemService(ACTIVITY_SERVICE);
            malyRam = m != null && m.isLowRamDevice();
        }
        return malyRam;
    }

    private static Boolean malyRam;

    /** Slaby sprzet, poziomo: podglady zakladek sa tylko do natychmiastowego pokazania po stuknieciu w pasek (bez przesuwania). */
    private boolean podgladPoziomo() {
        return !Ui.zegarek && ramkaTresci != null && poziomo() && wolny(this) && glownyEkranZakladki();
    }

    private int odrazuCel = -1;
    private final Runnable odrazuOtworz = new Runnable() {
        @Override
        public void run() {
            if (odrazuCel < 0 || isFinishing()) return;
            int cel = odrazuCel;
            if (podgladPoziomo() && (zrzutStary || !jestPodglad(zakladka()))) {      // wlasny zrzut dopiero teraz - po pokazaniu nowej zakladki
                int w = warstwy[0].getVisibility();
                warstwy[0].setVisibility(View.INVISIBLE);
                odrazuCel = -1;
                zrobZrzut();
                odrazuCel = cel;
                warstwy[0].setVisibility(w);
            }
            odrazuWys = ramkaTresci == null ? 0 : ramkaTresci.getHeight();
            idz(Baza.this, cel, true);
        }
    };
    /** Wysokosc tresci na poprzednim ekranie. Android 5: pierwsza klatka nowego okna ma pasek systemu odjety dwa razy (dol podskakiwal). */
    private static int odrazuWys;

    private void bezPodskoku() {
        final int wys = odrazuWys;
        odrazuWys = 0;
        if (wys <= 0 || ramkaTresci == null || !poziomo()) return;
        final View r = ramkaTresci;
        r.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            private int prob;

            @Override
            public boolean onPreDraw() {
                if (r.getHeight() < wys && prob++ < 6) {
                    r.requestLayout();
                    return false;              // poprzedni ekran zostaje jeszcze chwile widoczny
                }
                r.getViewTreeObserver().removeOnPreDrawListener(this);
                return true;
            }
        });
    }

    /** Slaby sprzet, uklad poziomy: zaznaczenie przeskakuje w nastepnej klatce, dopiero potem powstaje nowy ekran. */
    private void odrazu(int nr) {
        zatrzymajAnim();
        odrazuCel = nr;
        wskPoz = nr;
        przes = 0;
        wjazdAlfa = 1f;
        zastosujStan();
        if (jestPodglad(nr)) warstwy[0].pokaz(ZRZUTY[nr]);
        else zdejmij(warstwy[0]);
        final View d = getWindow().getDecorView();
        d.removeCallbacks(odrazuOtworz);
        d.postDelayed(odrazuOtworz, 34);
    }

    private static int klikCel = -1;
    private static long klikKiedy;

    /** Stukniecie w pasek: jedzie od razu do zakladki nr - takze w trakcie poprzedniego przejazdu, bez czekania na jego koniec. */
    private void przejdz(int nr) {
        getWindow().getDecorView().removeCallbacks(otworz);
        if (odjezdza && mozeBycPrzesuwany()) {
            klikCel = nr;
            klikKiedy = android.os.SystemClock.uptimeMillis();
            if (biezaca != null && biezaca != this) biezaca.odbierzKlik(20);
            return;
        }
        if (!przesuwanie() || ramkaTresci.getWidth() <= 0) {     // poziomo, podekrany (kopie, foldery): zwykle otwarcie
            if (wirt >= 0 && nr == zakladka()) naMiejsce();
            else if (nr != zakladka() && !odjezdza && wolny(this) && !Ui.zegarek) odrazu(nr);
            else idz(this, nr);
            return;
        }
        if (anim != null) {
            if (animCel == nr) return;                           // juz tam jedzie
            zatrzymajAnim();
            awansujSasiada();
        }
        gStan = 0;
        wjazdAlfa = 1f;
        if (nr == strona()) {
            if (przes != 0) dojedz(-1, 160);
            else if (wirt >= 0) otworzZaChwile();
            else zastosujStan();
            return;
        }
        if (wirt < 0 && (zrzutStary || !jestPodglad(zakladka()))) zrobZrzut();
        dojedz(nr, 220);
    }

    private void odbierzKlik(final int prob) {
        if (klikCel < 0) return;
        getWindow().getDecorView().postOnAnimation(new Runnable() {
            @Override
            public void run() {
                if (klikCel < 0 || biezaca != Baza.this || isFinishing()) return;
                boolean stare = android.os.SystemClock.uptimeMillis() - klikKiedy > 1500;
                if (!stare && prob > 0 && (ramkaTresci == null || ramkaTresci.getWidth() <= 0 || ramkaTresci.isLayoutRequested())) {
                    odbierzKlik(prob - 1);
                    return;
                }
                int nr = klikCel;
                klikCel = -1;
                if (!stare) przejdz(nr);
            }
        });
    }

    /** Pozycja paska pod palcem albo -1. */
    private int pozycjaPod(int x, int y) {
        int[] p = new int[2];
        for (int i = 0; i < KLASY.length; i++) {
            View v = pozycje[i];
            if (v == null) continue;
            v.getLocationOnScreen(p);
            if (x >= p[0] && y >= p[1] && x < p[0] + v.getWidth() && y < p[1] + v.getHeight()) return i;
        }
        return -1;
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

    /** Przejscie do zakladki. Stos zawsze: [Start] albo [Start, zakladka(, podekran)] - "wstecz" wraca do Startu. */
    static void idz(Activity a, int nr) {
        idz(a, nr, false);
    }

    /**
     * Przejscie bez animacji okna (pasek stoi w miejscu); nowy ekran sam animuje pigulke i wjazd tresci.
     * poPrzesunieciu: tresc juz przyjechala za palcem (podglad) - nowy ekran pokazuje sie od razu na miejscu.
     */
    static void idz(Activity a, int nr, boolean poPrzesunieciu) {
        if (KLASY[nr] == a.getClass()) return;
        int z = a instanceof Baza ? ((Baza) a).zakladka() : -1;
        Intent glowny = new Intent(a, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        Intent cel = nr == START ? glowny : new Intent(a, KLASY[nr]).addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        cel.putExtra(Z_ZAKLADKI, z).putExtra(PO_PRZESUNIECIU, poPrzesunieciu)
                .putExtra(BEZ_PODGLADU, poPrzesunieciu && ZRZUTY[nr] == null && !(a instanceof Baza && ((Baza) a).odrazuCel == nr));
        if (nr == START || a instanceof MainActivity) {
            a.startActivity(cel);
        } else if (poPrzesunieciu && !(a instanceof Baza && !((Baza) a).glownyEkranZakladki())) {
            // stary ekran zamykamy chwile pozniej: zamkniety od razu zabieral ze soba palec w trakcie nastepnego przesuniecia
            a.startActivity(cel);
            final Activity stary = a;
            a.getWindow().getDecorView().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!stary.isFinishing()) {
                        stary.finish();
                        stary.overridePendingTransition(0, 0);
                    }
                }
            }, 700);
        } else {
            a.startActivities(new Intent[]{new Intent(glowny), cel});
        }
        a.overridePendingTransition(0, 0);
    }
}
