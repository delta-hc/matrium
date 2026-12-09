package com.matrium.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * The Matrium mark: a five-by-five pixel letter M, one colour per column.
 */
public final class LogoMView extends View {

    private static final boolean[][] FILLED = {
            {true, false, false, false, true},
            {true, true, false, true, true},
            {true, false, true, false, true},
            {true, false, false, false, true},
            {true, false, false, false, true}
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF square = new RectF();
    private final int[] colors = new int[5];

    public LogoMView(Context context) {
        super(context);
        colors[0] = context.getColor(R.color.coral);
        colors[1] = context.getColor(R.color.mustard);
        colors[2] = context.getColor(R.color.teal);
        colors[3] = context.getColor(R.color.blue);
        colors[4] = context.getColor(R.color.plum);
        setContentDescription("Logo Matrium: huruf M dari piksel warna");
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float side = Math.min(getWidth(), getHeight());
        float left = (getWidth() - side) / 2f;
        float top = (getHeight() - side) / 2f;
        float gap = side * 0.035f;
        float cell = (side - gap * 4f) / 5f;
        float radius = cell * 0.18f;

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                if (!FILLED[row][col]) {
                    continue;
                }
                float x = left + col * (cell + gap);
                float y = top + row * (cell + gap);
                square.set(x, y, x + cell, y + cell);
                paint.setColor(colors[col]);
                canvas.drawRoundRect(square, radius, radius, paint);
            }
        }
    }
}
