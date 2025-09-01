package com.rahul.instagramapp.widgets;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.util.AttributeSet;
import android.widget.ImageView;

/**
 * Created by rahul on 8/14/25.
 */

public class CircleImageView extends ImageView {
    private Path clipPath = new Path();
    public CircleImageView(Context c){ super(c);}
    public CircleImageView(Context c, AttributeSet a){super(c,a);}
    public CircleImageView(Context c,AttributeSet a,int s){super(c,a,s);}
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
        super.onSizeChanged(w,h,oldw,oldh);
        clipPath.reset();
        float r = Math.min(w,h)/2f;
        clipPath.addCircle(w/2f,h/2f,r,Path.Direction.CW);
        clipPath.close();
    }
    @Override protected void onDraw(Canvas canvas){
        int save = canvas.save();
        canvas.clipPath(clipPath);
        super.onDraw(canvas);
        canvas.restoreToCount(save);
    }
}
