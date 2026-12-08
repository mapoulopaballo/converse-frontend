package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class GridItemDividerDecoration extends RecyclerView.ItemDecoration {
    private final Paint dividerPaint;
    private final int spanCount;
    private final boolean isHeader;
    private final float cornerRadius;
    private final float baseStrokeWidthPx;

    public GridItemDividerDecoration(int dividerColor , float strokeWidthPx , int spanCount , boolean isHeader , float cornerRadiusDp , Context context) {
        this.spanCount = spanCount;
        this.isHeader = isHeader;
        this.cornerRadius = cornerRadiusDp * context.getResources().getDisplayMetrics().density;
        this.baseStrokeWidthPx = strokeWidthPx;

        dividerPaint = new Paint();
        dividerPaint.setColor(dividerColor);
        dividerPaint.setStrokeWidth(strokeWidthPx);
        dividerPaint.setAntiAlias(true);
    }

    public void updateScale(float scaleFactor) {
        dividerPaint.setStrokeWidth(baseStrokeWidthPx * scaleFactor);
    }

    @Override
    public void onDrawOver(@NonNull Canvas c , @NonNull RecyclerView parent , @NonNull RecyclerView.State state) {
        int childCount = parent.getChildCount();

        for(int i = 0; i < childCount; i++) {
            View child = parent.getChildAt(i);
            int position = parent.getChildAdapterPosition(child);

            if(position == RecyclerView.NO_POSITION) {
                continue;
            }

            int column = position % spanCount;
            if(column == 0) {
                continue;
            }

            float left = child.getLeft();
            float right = child.getRight();
            float top = child.getTop();
            float bottom = child.getBottom();

            if(isHeader) {
                if(column == 1) {
                    RectF  arcBounds = new RectF(left , top , left + (cornerRadius * 2) , top + (cornerRadius * 2));
                    c.drawArc(arcBounds , 180 , 90 , false , dividerPaint);

                    c.drawLine(left + cornerRadius , top , right , top , dividerPaint);

                    c.drawLine(left , top + cornerRadius , left , bottom , dividerPaint);
                }
                else {
                    c.drawLine(left , top , right , top , dividerPaint);
                }
                c.drawLine(left , bottom , right , bottom , dividerPaint);

                c.drawLine(right , top , right , bottom , dividerPaint);
            }
            else {
                c.drawLine(left , bottom , right , bottom , dividerPaint);

                if(column == 1) {
                    c.drawLine(left , top , left , bottom , dividerPaint);
                }
                c.drawLine(right , top , right , bottom , dividerPaint);
            }
        }
    }

}







