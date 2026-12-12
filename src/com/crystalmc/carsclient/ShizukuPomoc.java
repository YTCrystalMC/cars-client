package com.crystalmc.carsclient;

import android.content.pm.PackageManager;

import rikka.shizuku.Shizuku;

/** Wszystkie odwolania do biblioteki Shizuku (tylko Android 7+, tylko gdy uzytkownik wybierze Shizuku). */
final class ShizukuPomoc {
    static final int KOD = 4711;

    interface Zgoda {
        void wynik(boolean ok);
    }

    private ShizukuPomoc() {}

    static boolean dziala() {
        try {
            return Shizuku.pingBinder();
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean maZgode() {
        try {
            return !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Prosi o zgode Shizuku; wynik w watku UI. */
    static void popros(final Zgoda z) {
        if (maZgode()) {
            z.wynik(true);
            return;
        }
        final Shizuku.OnRequestPermissionResultListener[] s = new Shizuku.OnRequestPermissionResultListener[1];
        s[0] = new Shizuku.OnRequestPermissionResultListener() {
            @Override
            public void onRequestPermissionResult(int kod, int wynik) {
                if (kod != KOD) return;
                Shizuku.removeRequestPermissionResultListener(s[0]);
                z.wynik(wynik == PackageManager.PERMISSION_GRANTED);
            }
        };
        try {
            Shizuku.addRequestPermissionResultListener(s[0]);
            Shizuku.requestPermission(KOD);
        } catch (Throwable t) {
            Shizuku.removeRequestPermissionResultListener(s[0]);
            z.wynik(false);
        }
    }
}
