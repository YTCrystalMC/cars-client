package com.crystalmc.carsclient;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Gra zeszla z ekranu -> wyslij zapis do chmury (za kilka sekund, w tle). */
public final class ChmuraOdbiornik extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        if (!Chmura.aktywna(c, Gra.P134)) return;
        DziennikChmury.dopisz(c, "game left the screen, upload planned");
        ChmuraPraca.zaplanuj(c);
    }
}
