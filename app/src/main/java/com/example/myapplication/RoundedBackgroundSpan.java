package com.example.myapplication;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.style.ReplacementSpan;

import androidx.annotation.NonNull;

public class RoundedBackgroundSpan extends ReplacementSpan {
    private final int backgroundColor;
    private final int textColor;
    private final int padding;

    public RoundedBackgroundSpan(int backgroundColor , int textColor , int padding) {
        this.backgroundColor = backgroundColor;
        this.textColor = textColor;
        this.padding = padding;
    }

    @Override
    public int getSize(@NonNull Paint paint , CharSequence text , int start , int end , Paint.FontMetricsInt fm) {
        return (int) paint.measureText(text , start , end) + (padding * 2);

    }

    @Override
    public void draw(@NonNull Canvas canvas , CharSequence text , int start , int end , float x , int top , int y , int bottom , @NonNull Paint paint) {
        float textWidth = paint.measureText(text , start , end);
        Paint.FontMetrics fm = paint.getFontMetrics();
        float textHeight = fm.descent - fm.ascent;

        float radius = Math.max(textWidth , textHeight) / 2F + padding;
        float cx = x + textWidth / 2F + padding;
        float cy = (top + bottom) / 2F;

        Paint bgPaint = new Paint(paint);
        bgPaint.setColor(backgroundColor);
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setAntiAlias(true);
        canvas.drawCircle(cx , cy , radius , bgPaint);

        paint.setColor(textColor);
        canvas.drawText(text , start , end , x + padding , y, paint);
    }
}












