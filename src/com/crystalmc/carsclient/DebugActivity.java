package com.crystalmc.carsclient;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

/** Menu debug (20 stukniec w "YTCrystalMC" w O aplikacji) - do testow na telefonie. Celowo po angielsku. */
public final class DebugActivity extends Baza {
    private String log = null;

    @Override
    protected int zakladka() {
        return USTAWIENIA;
    }

    @Override
    protected void onResume() {
        super.onResume();
        zbuduj();
    }

    @Override
    protected void przebuduj() {
        zbuduj();
    }

    private void zbuduj() {
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout kor = new LinearLayout(this);
        kor.setOrientation(LinearLayout.VERTICAL);
        sv.addView(kor, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        kor.addView(Ui.pasek(this, "Debug", true, null));
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 16));
        kor.addView(l);

        LinearLayout przyc = new LinearLayout(this);
        przyc.setOrientation(LinearLayout.VERTICAL);
        LinearLayout r1 = new LinearLayout(this), r2 = new LinearLayout(this);
        dodaj(r1, "Update popup", true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                OknoPobierania o = new OknoPobierania();
                o.tytul = t("update_title");
                o.stara = "Cars Client 1.0";
                o.nowa = "1.1";
                o.zmiany = new String[]{"Test: new launcher look", "Test: light theme and accent colours", "Test: save import fixes"};
                o.rozmiar = "1.9 MB";
                o.data = "2026-12-14";
                o.ignoruj = new Runnable() {
                    @Override
                    public void run() {
                    }
                };
                o.test = true;
                o.pokaz(DebugActivity.this);
            }
        });
        dodaj(r1, Aktualizacje.czeka(this) ? "Badge: ON" : "Badge: OFF", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Gra.ustawieniaAplikacji(DebugActivity.this).edit().putBoolean("akt_czeka", !Aktualizacje.czeka(DebugActivity.this)).apply();
                Ui.wersja++;
                recreate();
            }
        });
        dodaj(r1, "Read save", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.komunikat(DebugActivity.this, "Reading…");
                Statystyki.odswiez(DebugActivity.this, new Runnable() {
                    @Override
                    public void run() {
                        zbuduj();
                    }
                });
            }
        });
        dodaj(r2, log == null ? "Show log" : "Hide log", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                log = log == null ? Raport.logcat(250) : null;
                zbuduj();
            }
        });
        dodaj(r2, "Export report", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Raport.wyslij(DebugActivity.this, "debug", info());
            }
        });
        dodaj(r2, "Reset / first run", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Gra.ustawieniaAplikacji(DebugActivity.this).edit().clear().commit();
                Ui.wersja++;
                Intent i = new Intent(DebugActivity.this, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }
        });
        // 14.12: podglad aktualizacji gry Cars (bez internetu i bez pobierania)
        LinearLayout r3 = new LinearLayout(this);
        dodaj(r3, "Cars update popup", true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                OknoPobierania o = new OknoPobierania();
                o.ikona = getResources().getDrawable(R.drawable.w110, null);
                o.tytul = t("game_update_title");
                o.stara = "Cars 1.1.0g · Ver. 12";
                o.nowa = "Ver. 13 · 32-bit";
                o.zmiany = Pobieranie.zmiany(Pobieranie.testGry(12));
                o.rozmiar = "360 MB";
                o.data = "2026-12-14";
                o.glowny = t("install");
                o.ignoruj = new Runnable() {
                    @Override
                    public void run() {
                    }
                };
                o.test = true;
                Pobieranie.Zadanie z = new Pobieranie.Zadanie();   // 15.12: udawane pobieranie tez w powiadomieniu
                z.opis = "Cars 1.1.0g · 32-bit";
                z.gra = true;
                o.zadanie = z;
                o.pokaz(DebugActivity.this);
            }
        });
        final boolean udawaj = Gra.ustawieniaAplikacji(this).getBoolean("test_akt_gry", false);
        dodaj(r3, udawaj ? "Fake Cars update: ON" : "Fake Cars update: OFF", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Gra.ustawieniaAplikacji(DebugActivity.this).edit().putBoolean("test_akt_gry", !udawaj).apply();
                recreate();
            }
        });
        final int tz = Ui.trybZegarka(this);
        LinearLayout r4 = new LinearLayout(this);
        dodaj(r4, "Watch Mode: " + (tz == 1 ? "ON" : tz == 2 ? "OFF" : "AUTO (" + (Ui.prawdziwyZegarek ? "watch" : "phone") + ")"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // AUTO -> ON -> OFF -> AUTO; wszystkie ekrany przebuduja sie przy powrocie (Ui.wersja)
                Gra.ustawieniaAplikacji(DebugActivity.this).edit().putInt("tryb_zegarka", (tz + 1) % 3).apply();
                Ui.wersja++;
                recreate();
            }
        });
        dodaj(r4, "Remove cheat mark (" + Gra.WERSJE[Gra.wybranaWersja(this)] + ")", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Cheaty.usunZnak(DebugActivity.this, new Gra.Wynik() {
                    @Override
                    public void gotowe(Bundle b) {
                        Ui.komunikat(DebugActivity.this, b.getString("tekst"));
                        Ui.wersja++;       // Start pokaze zapis juz bez znaku
                        Statystyki.odswiez(DebugActivity.this, new Runnable() {
                            @Override
                            public void run() {
                                zbuduj();
                            }
                        });
                    }
                });
            }
        });
        dodaj(r3, "Clear downloads", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.komunikat(DebugActivity.this, (Pobieranie.wyczysc(DebugActivity.this) / 1048576) + " MB");
            }
        });
        // zapis w chmurze: serwer probny na komputerze (narzedzia/test_chmura, adb reverse tcp:8791 tcp:8791) zamiast Dysku Google
        final boolean pr = Dysk.probny(this) != null;
        LinearLayout r5 = new LinearLayout(this);
        dodaj(r5, "Cloud test server (USB): " + (pr ? "ON" : "OFF"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new Thread(new Runnable() {         // jak zmiana konta: niewyslany postep idzie na stary Dysk, kopia chmury znika z telefonu
                    @Override
                    public void run() {
                        try {
                            Chmura.pozegnajKonto(getApplicationContext(), Gra.P134);
                        } catch (Exception e) {
                            android.util.Log.w("Chmura", "pozegnajKonto: " + e);
                        }
                        Dysk.prefs(DebugActivity.this).edit().putString("probny", pr ? null : "http://127.0.0.1:8791").commit();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                recreate();
                            }
                        });
                    }
                }).start();
            }
        });
        // miejsce na koncie Google: udawane 120 MB albo pelne konto (nic nie zmienia na Dysku)
        final long ud = Dysk.prefs(this).getLong("udawane", -1);
        dodaj(r5, "Google space test: " + (ud < 0 ? "OFF (real: " + (Dysk.wolne(this) < 0 ? "?" : (Dysk.wolne(this) >> 20) + " MB") + ")" : ud == 0 ? "FULL" : "120 MB"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long n = ud < 0 ? 120L << 20 : ud > 0 ? 0 : -1;
                Dysk.prefs(DebugActivity.this).edit().putLong("udawane", n).putLong("wolne", n).commit();
                recreate();
            }
        });
        przyc.addView(r1);
        przyc.addView(r2);
        przyc.addView(r3);
        przyc.addView(r4);
        przyc.addView(r5);
        l.addView(przyc);

        TextView t = Ui.tekst(this, info(), 11.5f, Ui.BIALY, false);
        t.setTypeface(Typeface.MONOSPACE);
        t.setTextIsSelectable(true);
        t.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        t.setBackground(Ui.ksztalt(this, Ui.KARTA, 12, Ui.OBRYS, 1));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.topMargin = Ui.dp(this, 8);
        l.addView(t, tp);
        if (log != null) {
            TextView lt = Ui.tekst(this, log, 9.5f, 0xFF9CFFB0, false);
            lt.setTypeface(Typeface.MONOSPACE);
            lt.setTextIsSelectable(true);
            lt.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
            lt.setBackground(Ui.ksztalt(this, 0xFF101114, 10, Ui.OBRYS, 1));
            l.addView(lt, tp);
        }
        setContentView(sv);
    }

    private void dodaj(LinearLayout r, String s, boolean akcent, View.OnClickListener k) {
        if (Ui.zegarek) {     // zegarek: przyciski jeden pod drugim na cala szerokosc
            r.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, Ui.dp(this, 3), 0, Ui.dp(this, 3));
            r.addView(Ui.przycisk(this, s, akcent, k), lp);
            return;
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp.setMargins(0, Ui.dp(this, 4), Ui.dp(this, 6), Ui.dp(this, 4));
        r.addView(Ui.przycisk(this, s, akcent, k), lp);
    }

    private String info() {
        StringBuilder s = new StringBuilder();
        DisplayMetrics m = getResources().getDisplayMetrics();
        s.append("== DEVICE\n")
                .append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append(" (").append(Build.DEVICE).append(")\n")
                .append("Android ").append(Build.VERSION.RELEASE).append(" / SDK ").append(Build.VERSION.SDK_INT).append('\n')
                .append("ABIs ").append(Arrays.toString(Build.SUPPORTED_ABIS)).append('\n')
                .append("screen ").append(m.widthPixels).append('x').append(m.heightPixels).append(" px, ")
                .append(m.densityDpi).append(" dpi, ").append(Math.round(m.widthPixels / m.density)).append('x')
                .append(Math.round(m.heightPixels / m.density)).append(" dp\n")
                .append("system lang ").append(Teksty.systemowy()).append(" (").append(java.util.Locale.getDefault()).append(")\n");
        s.append("\n== APP\n")
                .append(getPackageName()).append(' ').append(Aktualizacje.wersjaAplikacji(this)).append('\n')
                .append("cert ").append(certyfikat(getPackageName())).append('\n')
                .append("lang ").append(Gra.jezyk).append(" (choice ").append(Gra.wyborJezyka).append(")\n")
                .append("dark ").append(Ui.ciemny).append(", accent #").append(Integer.toHexString(Ui.AKCENT))
                .append(", labels ").append(Ui.napisy).append(", rotate ").append(Ui.obrot).append(", ui ver ").append(Ui.wersja).append('\n');
        TreeMap<String, Object> pr = new TreeMap<>(Gra.ustawieniaAplikacji(this).getAll());
        for (Map.Entry<String, ?> e : pr.entrySet()) s.append("  ").append(e.getKey()).append(" = ").append(e.getValue()).append('\n');
        int st = Gra.stan(this);
        s.append("\n== GAME\n")
                .append("state ").append(Raport.nazwaStanu(st)).append('\n')
                .append("version ").append(Gra.wersjaGry(this)).append(" (").append(Gra.kodWersjiGry(this)).append("), ")
                .append(Gra.bity(this)).append("-bit, phone ").append(Gra.bityTelefonu()).append("-bit\n")
                .append("cert ").append(certyfikat(Gra.PAKIET)).append('\n')
                .append("provider v").append(Gra.wersjaDostawcy).append(", patch ").append(Gra.ustawieniaAplikacji(this).getInt(Gra.klucz("latka"), 0))
                .append(", running ").append(Gra.dziala).append('\n')
                .append("mode ").append(Gra.tryb).append(", height ").append(Gra.wysokosc).append('\n')
                .append("last error ").append(Gra.ostatniBlad).append('\n');
        try {
            s.append("installer ").append(getPackageManager().getInstallerPackageName(Gra.PAKIET)).append('\n');
        } catch (Throwable ignored) {
        }
        s.append("\n== SAVE\n")
                .append("level ").append(Statystyki.poziom).append(", coins ").append(Statystyki.monety)
                .append(", gems ").append(Statystyki.diamenty).append('\n')
                .append("read ").append(Statystyki.czas == 0 ? "never" : Raport.czas(Statystyki.czas)).append('\n');
        return s.toString();
    }

    @SuppressWarnings("deprecation")
    private String certyfikat(String pakiet) {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(pakiet, PackageManager.GET_SIGNATURES);
            byte[] h = MessageDigest.getInstance("SHA-256").digest(pi.signatures[0].toByteArray());
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < 8; i++) s.append(String.format("%02X", h[i])).append(i < 7 ? ":" : "…");
            return s.toString();
        } catch (Throwable e) {
            return "-";
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
    }
}
