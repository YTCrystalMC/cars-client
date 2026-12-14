package com.crystalmc.carsclient;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/**
 * Prosty pasek postepu (14.12: zamiast fali - uzytkownik woli zwykly pasek): tor + wypelnienie, zaokraglone konce.
 * postep < 0 = nieokreslony (krotki odcinek przesuwa sie po torze).
 */
final class PasekFali extends View {
    private final Paint wyp = new Paint(Paint.ANTI_ALIAS_FLAG), tor = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float postep = 0f;

    PasekFali(Context c) {
        super(c);
        float g = Ui.dp(c, 6);
        for (Paint p : new Paint[]{wyp, tor}) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(g);
            p.setStrokeCap(Paint.Cap.ROUND);
        }
        wyp.setColor(Ui.AKCENT);
        tor.setColor(Ui.alfa(Ui.AKCENT, 0x40));
    }

    /** 0..1 albo -1 (nieokreslony). */
    void ustaw(float p) {
        postep = p;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float r = wyp.getStrokeWidth() / 2f, y = getHeight() / 2f, w = getWidth() - 2 * r;
        c.drawLine(r, y, r + w, y, tor);
        if (postep >= 0) {
            float x = r + w * Math.min(1f, postep);
            if (x > r) c.drawLine(r, y, x, y, wyp);
        } else {
            float f = (System.currentTimeMillis() % 1200) / 1200f;      // odcinek 30% jezdzi w kolko
            float a = r + (w * 1.3f) * f - w * 0.3f, b = a + w * 0.3f;
            c.drawLine(Math.max(r, a), y, Math.min(r + w, b), y, wyp);
            if (isShown()) postInvalidateOnAnimation();
        }
    }
}
