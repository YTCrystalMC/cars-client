package com.crystalmc.carsclient;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** "Kopie na Dysku Google": ile starszych kopii zostawiac (0-10, wspolne dla wszystkich telefonow gracza), lista, przywracanie i usuwanie. */
public final class ChmuraKopieActivity extends ChmuraEkran {
    private List<Dysk.Wpis> lista;
    private int ile = -1;
    private Throwable blad;
    private int proba;

    @Override
    void odswiez() {
        final int moja = ++proba;
        final Context c = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                List<Dysk.Wpis> l = null;
                int n = -1;
                Throwable e = null;
                try {
                    l = Dysk.lista(c, Chmura.WERSJA);
                    n = Dysk.ileKopii(c, Chmura.WERSJA);
                } catch (Throwable x) {
                    e = x;
                }
                final List<Dysk.Wpis> ll = l;
                final int nn = n;
                final Throwable ee = e;
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        if (moja != proba || isFinishing()) return;
                        lista = ll;
                        ile = nn;
                        blad = ee;
                        zbuduj();
                    }
                });
            }
        }, "cfal-chmura-kopie").start();
    }

    @Override
    void zbuduj() {
        LinearLayout l = ekran(tt("cl_copies"));
        if (blad != null || lista == null || ile < 0) {
            opis(l, blad == null ? tt("cl_checking") : tt(blad instanceof Dysk.Odlaczone ? "cl_off" : Dysk.siec(this) ? "cl_offline" : "cl_nonet"));
            if (blad != null) dodaj(przyciski(l), tt("cl_retry"), 0, true, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    blad = null;
                    lista = null;
                    zbuduj();
                    odswiez();
                }
            });
            return;
        }
        liczba(l);
        for (int i = 0; i < lista.size(); i++) kopia(l, lista.get(i), i == 0);
        if (lista.size() < 2) opis(l, tt("cl_nocopies")).setGravity(Gravity.CENTER);
    }

    /** Pole z liczba 0-10. */
    private void liczba(LinearLayout l) {
        final LinearLayout k = karta(l, false);
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        k.addView(Ui.tekst(this, tt("cl_keep"), 15.5f, Ui.BIALY, true));
        opis(k, tt("cl_keep_d") + " " + TekstyWydanie.t(Gra.jezyk, 1));
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        final EditText pole = new EditText(this);
        pole.setInputType(InputType.TYPE_CLASS_NUMBER);
        pole.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2)});
        pole.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        pole.setSingleLine(true);
        pole.setTextSize(19);
        pole.setTextColor(Ui.BIALY);
        pole.setGravity(Gravity.CENTER);
        pole.setText(String.valueOf(ile));
        pole.setSelectAllOnFocus(true);
        pole.setBackground(Ui.ksztalt(this, Ui.TLO2, 12, Ui.OBRYS, 1));
        r.addView(pole, new LinearLayout.LayoutParams(Ui.dp(this, 76), Ui.dp(this, 44)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1);
        lp.setMarginStart(Ui.dp(this, 10));
        r.addView(Ui.przycisk(this, tt("cl_save"), true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                zapiszLiczbe(pole);
            }
        }), lp);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rp.topMargin = Ui.dp(this, 10);
        k.addView(r, rp);
        pole.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView t, int a, android.view.KeyEvent e) {
                zapiszLiczbe(pole);
                return true;
            }
        });
        k.setFocusableInTouchMode(true);       // pole nie otwiera klawiatury samo
        k.requestFocus();
    }

    private void zapiszLiczbe(EditText pole) {
        int n;
        try {
            n = Integer.parseInt(pole.getText().toString().trim());
        } catch (NumberFormatException e) {
            n = -1;
        }
        if (n < 0 || n > Dysk.MAX_KOPII) {
            pole.setError(tt("cl_keep_bad"));
            pole.requestFocus();
            return;
        }
        ((android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(pole.getWindowToken(), 0);
        final int nowa = n, nadmiar = Dysk.nadmiar(lista, n).size();
        final Zadanie z = new Zadanie() {
            @Override
            public void zrob(Context c) throws Exception {
                Dysk.ustawIleKopii(c, Chmura.WERSJA, nowa);
            }
        };
        if (nadmiar <= 0) {
            zrob(z, tt("cl_saved"));
            return;
        }
        new AlertDialog.Builder(this, Ui.dialog()).setTitle(tt("cl_copies")).setMessage(String.format(tt("cl_keep_q"), nadmiar))
                .setPositiveButton(tt("cl_save"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        zrob(z, tt("cl_saved"));
                    }
                }).setNegativeButton(tt("cancel"), null).show();
    }

    private void kopia(LinearLayout l, final Dysk.Wpis w, boolean obecny) {
        LinearLayout k = karta(l, obecny);
        k.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 12));
        LinearLayout g = new LinearLayout(this);
        g.setGravity(Gravity.CENTER_VERTICAL);
        g.addView(Ui.tekst(this, Chmura.kiedy(w.czas), 15, Ui.BIALY, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (obecny) g.addView(Ui.chip(this, tt("cl_current"), true));
        k.addView(g);
        if (w.urz.length() > 0) opis(k, w.urz).setPadding(0, Ui.dp(this, 2), 0, 0);
        if (w.naraz && !obecny) k.addView(Ui.tekst(this, tt("cl_par"), 13, Ui.ZLOTY, false));
        staty(this, k, w.info, getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 64));
        if (obecny) return;
        LinearLayout p = przyciski(k);
        dodaj(p, tt("cl_restore"), R.drawable.chm_historia, false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pytaj(tt("cl_restore"), tt("cl_restore_q"), new Zadanie() {
                    @Override
                    public void zrob(Context c) throws Exception {
                        Chmura.przywroc(c, pakiet, w);
                    }
                }, tt("cl_restored"));
            }
        });
        dodaj(p, tt("cl_delete"), R.drawable.chm_kosz, false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pytaj(tt("cl_delete"), tt("cl_delete_q"), new Zadanie() {
                    @Override
                    public void zrob(Context c) throws Exception {
                        Dysk.usun(c, w.id);
                    }
                }, null);
            }
        });
    }
}
