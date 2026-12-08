package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;

public class VoiceVisualizerView extends View {

    private Paint micCirclePaint;
    private Paint micIconPaint;
    private Paint wavePaint;
    private Paint barPaint;

    private boolean isLayoutExpanded = false;
    private float currentAmplitude = 0F;
    private float targetAmplitude = 0F;
    private float wavePhase = 0F;

    private float layoutTransitionProgress =    0f;

    private float noiseFloor = 30F;

    public VoiceVisualizerView(Context context) {
        super(context);
        init();
    }

    public VoiceVisualizerView(Context context , AttributeSet attributeSet) {
        super(context , attributeSet);
        init();
    }

    public VoiceVisualizerView(Context context , AttributeSet attributeSet , int defStyleAttr) {
        super(context , attributeSet , defStyleAttr);
        init();
    }

    private void init() {
        micCirclePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        micCirclePaint.setStyle(Paint.Style.FILL);

        micIconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        micIconPaint.setColor(Color.WHITE);
        micIconPaint.setStyle(Paint.Style.STROKE);
        micIconPaint.setStrokeCap(Paint.Cap.ROUND);

        wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        wavePaint.setStyle(Paint.Style.STROKE);
        wavePaint.setStrokeWidth(3F);

        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setColor(Color.WHITE);
        barPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onSizeChanged(int width , int height , int oldWidth , int oldHeight) {
        super.onSizeChanged(width , height , oldWidth , oldHeight );

        Shader centerGradient = new LinearGradient(width / 2F - 80F , height / 2F - 80F , width / 2F + 80F , height / 2F + 80F , Color.parseColor("#4CA1AF") , Color.parseColor("#C471ED") , Shader.TileMode.CLAMP);
        micCirclePaint.setShader(centerGradient);

        Shader waveGradient = new LinearGradient(0 , 0 , width ,0 , Color.parseColor("#3A7DB5") ,Color.parseColor("#3A7DB5") , Shader.TileMode.CLAMP);
        wavePaint.setShader(waveGradient);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int cx = getWidth() / 2;
        int cy = getHeight() / 2;

        if(isLayoutExpanded && layoutTransitionProgress < 1.0F) {
            layoutTransitionProgress += 0.05F;
            invalidate();
        }
        else if(!isLayoutExpanded && layoutTransitionProgress > 0.0F) {
            layoutTransitionProgress -= 0.05F;
            invalidate();
        }

        currentAmplitude = currentAmplitude + 0.2F * (targetAmplitude - currentAmplitude);

        float baseRadius = 80F;
        float expansionFactor = 1.0F + (layoutTransitionProgress * 0.3F);
        float pulseFactor = currentAmplitude * 40F;
        float finalCircleRadius = (baseRadius * expansionFactor) + pulseFactor;

        float dynamicSpeed = 0.01F + (currentAmplitude * 0.06F);
        wavePhase += dynamicSpeed;
        drawWaterWaves(canvas , cx , cy , finalCircleRadius);

        canvas.drawCircle(cx ,cy , finalCircleRadius , micCirclePaint);

        drawMicIcon(canvas , cx , cy , finalCircleRadius);

        drawAudioBars(canvas , cx ,cy , finalCircleRadius);

        invalidate();
    }

    private void drawWaterWaves(Canvas canvas , int cx , int cy , float baseRadius) {
        Path wavePath1 = new Path();
        Path wavePath2 = new Path();

        int points = 80;
        float waveIntensity = 12F + (currentAmplitude * 25F);

        for(int i = 0; i <= points; i++) {
            float angle = (float) (i * (2.0 * Math.PI / points));

            float waveOffset1 = (float) Math.sin(angle * 5.0 + wavePhase) * waveIntensity;
            float waveOffset2 = (float) Math.cos(angle * 4.0 - wavePhase) * (waveIntensity * 0.7F);

            float r1 = baseRadius + 30F + waveOffset1;
            float x1 = (float) (cx + r1 * Math.cos(angle));
            float y1 = (float) (cy + r1 * Math.sin(angle));

            float r2 = baseRadius + 55F + waveOffset2;
            float x2 = (float) (cx + r2 * Math.cos(angle));
            float y2 = (float) (cy + r2 * Math.sin(angle));

            if(i == 0) {
                wavePath1.moveTo(x1 , y1);
                wavePath2.moveTo(x2 , y2);
            }
            else {
                wavePath1.lineTo(x1 , y1);
                wavePath2.lineTo(x2 , y2);
            }
        }
        wavePath1.close();
        wavePath2.close();

        wavePaint.setAlpha((int) (120F * (1.0F - layoutTransitionProgress * 0.3F)));
        canvas.drawPath(wavePath1 , wavePaint);

        wavePaint.setAlpha((int) (60 * (1.0F - layoutTransitionProgress * 0.3F)));
        canvas.drawPath(wavePath2 , wavePaint);
    }

    private void drawMicIcon(Canvas canvas , int cx , int cy , float  finalCircleRadius) {
        float scaleFactor = finalCircleRadius / 140F;

        micIconPaint.setStrokeWidth(10F * scaleFactor);
        micIconPaint.setStyle(Paint.Style.STROKE);

        float capsuleWidth = 24F * scaleFactor;
        float capsuleOffset = 40 * scaleFactor;
        float capsuleBottomOffset = 20F * scaleFactor;

        float capsuleLeft = cx - capsuleWidth;
        float capsuleRight = cx + capsuleWidth;
        float capsuleTop = cy - capsuleOffset;
        float capsuleBottom = cy + capsuleBottomOffset;

        canvas.drawRoundRect(capsuleLeft , capsuleTop , capsuleRight , capsuleBottom , capsuleWidth , capsuleWidth , micIconPaint);

        float stemTopY = cy + (32F * scaleFactor);
        float stemBottomY = cy + (52F * scaleFactor);
        canvas.drawLine(cx , stemTopY , cx , stemBottomY , micIconPaint);

        float baseLeftX = cx - (20F * scaleFactor);
        float baseRightX = cx + (20F * scaleFactor);
        canvas.drawLine(baseLeftX , stemBottomY , baseRightX , stemBottomY , micIconPaint);

        float arcLeft = cx - (38F * scaleFactor);
        float arcTop = cy - (15F * scaleFactor);
        float arcRight = cx + (38F * scaleFactor);
        float arcBottom = cy + (32F * scaleFactor);
        float startAngle = 0F;
        float sweepAngle = 180F;
        boolean useCenter = false;

        canvas.drawArc(arcLeft , arcTop , arcRight , arcBottom , startAngle , sweepAngle , useCenter , micIconPaint);

    }

    private void drawAudioBars(Canvas canvas , int cx , int cy , float coreRadius) {
        int barCount = 7;
        float barWidth = 10F;
        float barGap = 12F;

        float layoutShrinkage = 1.0F - (layoutTransitionProgress * 0.6F);

        for(int i = 0; i < barCount; i++) {
            float distanceFromCircle = coreRadius + 40F + (i * (barWidth  + barGap));

            float naturalFalloff = (float) Math.cos((i / (float) barCount) * (Math.PI / 2.5));
            float calculatedHeight = (30F + (currentAmplitude * 120F)) * naturalFalloff * layoutShrinkage;

            if(currentAmplitude < 0.05F) {
                calculatedHeight = (float) (15F + Math.sin(wavePhase * 1 + i) * 6F) * layoutShrinkage;
            }

            float topBound = cy - (calculatedHeight / 2);
            float bottomBound = cy + (calculatedHeight / 2);
            float halfWidth = barWidth / 2;

            float leftX = cx - distanceFromCircle;
            canvas.drawRoundRect(leftX -  halfWidth , topBound , leftX + halfWidth , bottomBound , halfWidth , halfWidth , barPaint);

            float rightX = cx + distanceFromCircle;
            canvas.drawRoundRect(rightX - halfWidth , topBound , rightX + halfWidth , bottomBound , halfWidth , halfWidth , barPaint);
        }
    }

    public void updateAmplitude(float rawAmplitude) {
        final float alpha = 0.05F;

        if(rawAmplitude < noiseFloor * 1.5F) {
            noiseFloor = (1 - alpha) * noiseFloor + alpha * rawAmplitude;
        }

        if(rawAmplitude <= (noiseFloor * 1.2F)) {
            targetAmplitude = 0f;
        }
        else {
            float cleanSignal = rawAmplitude - noiseFloor;
            targetAmplitude = Math.min(cleanSignal / 100F , 1.0F);
        }
        postInvalidate();
    }

    public void setLayoutExpanded(boolean expanded) {
        this.isLayoutExpanded = expanded;
        postInvalidate();
    }
}











