package com.rahul.instagramapp.widgets;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ImageView;

/**
 * Created by rahul on 8/14/25.
 */

public class SquareImageView extends ImageView {

    public SquareImageView(Context c){super(c);}
    public SquareImageView(Context c , AttributeSet a){super(c,a);}
    public SquareImageView(Context c , AttributeSet a,int s){super(c,a,s);}
    @Override
    protected void onMeasure(int widthMeasureSpec,int heightMeasureSpec){
        super.onMeasure(widthMeasureSpec,widthMeasureSpec);

    }
}
