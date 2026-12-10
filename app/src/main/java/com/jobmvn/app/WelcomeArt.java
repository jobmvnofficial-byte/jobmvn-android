package com.jobmvn.app;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** One short cold-start animation; actual website loads independently behind it. */
public final class WelcomeArt extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Bitmap logo;
    private ValueAnimator animator;
    private float phase = 0f;
    private final Path line=new Path();
    private final RectF bitmapRect=new RectF();
    private final Typeface normal=Typeface.create("sans-serif",Typeface.NORMAL), boldFace=Typeface.create("sans-serif",Typeface.BOLD);
    private final int[] palette={0xff0f766e,0xff2563eb,0xffb45309,0xff7c3aed,0xffbe185d,0xff047857,0xff0369a1,0xffb91c1c};
    private final String[] symbols={"FACTORY","IT","HR","FINANCE","TECH","DATA","DRIVER","LOGISTICS","SALES","HEALTH","OFFICE","CAREER"};
    public WelcomeArt(Context c){super(c);logo=BitmapFactory.decodeResource(getResources(),R.drawable.jobmvn_logo);setContentDescription("Welcome to JobMVN. Multiple Vacancy Network.");setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);}
    public void start(Runnable done){
        if(!ValueAnimator.areAnimatorsEnabled()){phase=1;invalidate();done.run();return;}
        animator=ValueAnimator.ofFloat(0f,1f);animator.setDuration(1750L);animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a->{phase=(Float)a.getAnimatedValue();invalidate();});
        animator.addListener(new AnimatorListenerAdapter(){private boolean cancelled;@Override public void onAnimationCancel(Animator a){cancelled=true;}@Override public void onAnimationEnd(Animator a){if(!cancelled)done.run();}});animator.start();
    }
    public void stop(){if(animator!=null){animator.cancel();animator=null;}}
    @Override protected void onDetachedFromWindow(){stop();super.onDetachedFromWindow();}
    private static float clamp(float t){return Math.max(0f,Math.min(1f,t));}
    private static float ease(float t){t=clamp(t);return 1f-(1f-t)*(1f-t)*(1f-t);}
    private float dp(float x){return x*getResources().getDisplayMetrics().density;}
    private void text(Canvas c,String value,float x,float y,float size,int color,int alpha,boolean bold){p.setColor(color);p.setAlpha(alpha);p.setTypeface(bold?boldFace:normal);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(size);c.drawText(value,x,y,p);p.setAlpha(255);}
    private void lines(Canvas c,float... points){line.reset();line.moveTo(points[0],points[1]);for(int j=2;j<points.length;j+=2)line.lineTo(points[j],points[j+1]);c.drawPath(line,p);}
    private void icon(Canvas c,int i,float x,float y,float size,int alpha){
        c.save();c.translate(x,y);c.scale(size/24f,size/24f);c.translate(-12,-12);p.setColor(Color.WHITE);p.setAlpha(alpha);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        switch(i){
            case 0: lines(c,3,21,3,10,9,13,9,8,15,12,15,4,20,4,21,21,3,21);lines(c,7,17,9,17);lines(c,13,17,15,17);break;
            case 1: c.drawRect(4,4,20,16,p);lines(c,4,16,2,20,22,20,20,16);break;
            case 2: c.drawCircle(9,7,3,p);c.drawCircle(17,9,2,p);c.drawRoundRect(3,12,15,20,3,3,p);lines(c,17,13,21,14,22,20);break;
            case 3: c.drawOval(4,3,20,9,p);lines(c,4,6,4,18,8,21,16,21,20,18,20,6);lines(c,4,12,8,15,16,15,20,12);break;
            case 4: c.drawCircle(12,12,5,p);c.drawCircle(12,12,2,p);for(int k=0;k<8;k++){double a=k*Math.PI/4;lines(c,12+7*(float)Math.cos(a),12+7*(float)Math.sin(a),12+10*(float)Math.cos(a),12+10*(float)Math.sin(a));}break;
            case 5: c.drawRoundRect(2,5,22,19,2,2,p);for(int a=6;a<=18;a+=4)for(int b=9;b<=13;b+=4)c.drawPoint(a,b,p);lines(c,8,16,16,16);break;
            case 6: c.drawCircle(12,12,9,p);lines(c,4,10,20,10);lines(c,12,10,12,20);c.drawCircle(12,12,2,p);break;
            case 7: c.drawRect(2,5,14,17,p);lines(c,14,8,19,8,22,12,22,17,14,17);c.drawCircle(6,19,2,p);c.drawCircle(18,19,2,p);break;
            case 8: lines(c,3,17,3,9,8,9,19,4,19,20,8,15,3,15);lines(c,8,15,10,21,13,21,11,17);break;
            case 9: c.drawRoundRect(3,5,21,19,3,3,p);lines(c,12,8,12,16);lines(c,8,12,16,12);break;
            case 10: c.drawRect(5,3,19,21,p);lines(c,8,7,16,7);lines(c,8,11,16,11);lines(c,8,15,14,15);break;
            default: lines(c,2,9,12,4,22,9,12,14,2,9);lines(c,6,11,6,17,12,20,18,17,18,11);lines(c,22,9,22,16);break;
        }
        p.setStyle(Paint.Style.FILL);p.setAlpha(255);c.restore();
    }
    @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight(),cx=w/2f,cy=h*.45f;float scale=Math.min(w/dp(360),1f),r=dp(19)*scale;int ink=0xff14364a;
        c.drawColor(Color.WHITE);
        // Colored orbiting category tiles approach the logo, then dissolve.
        for(int i=0;i<symbols.length;i++){
            float delay=i*.012f,t=ease((phase-delay)/.68f),a=clamp((phase-delay)/.12f)*(1-clamp((phase-.48f-delay)/.22f));
            double angle=2*Math.PI*i/symbols.length+.28;float dx=(float)Math.cos(angle),dy=(float)Math.sin(angle);float rx=Math.min(w*.43f,dp(160)),ry=Math.min(h*.33f,dp(200));
            float x=cx+dx*rx*(1.05f-.91f*t),y=cy+dy*ry*(1.05f-.91f*t);float sz=r*(.75f+.25f*a);
            p.setColor(palette[i%palette.length]);p.setAlpha((int)(220*a));c.drawRoundRect(x-sz,y-sz,x+sz,y+sz,dp(8),dp(8),p);p.setAlpha(255);
            icon(c,i,x,y-dp(3)*scale,dp(22)*scale,(int)(255*a));text(c,symbols[i],x,y+dp(13)*scale,dp(6.3f)*scale,Color.WHITE,(int)(255*a),true);
        }
        // English lettering assembles in the centre; official bitmap replaces the lettering.
        String word="JobMVN";float glyph=dp(28)*scale;
        for(int i=0;i<word.length();i++){float t=ease((phase-.12f-i*.035f)/.38f);float a=clamp((phase-.10f-i*.035f)/.12f)*(1-clamp((phase-.59f)/.16f));float x=cx+(i-2.5f)*glyph+(1-t)*(i%2==0?-w*.38f:w*.38f),y=cy+dp(10)+(1-t)*(i%2==0?-h*.23f:h*.23f);text(c,String.valueOf(word.charAt(i)),x,y,dp(33)*scale,i<3?ink:0xff087c70,(int)(255*a),true);}
        float show=ease((phase-.57f)/.22f);if(logo!=null&&show>0){float lw=Math.min(w*.76f,dp(285)),lh=lw*logo.getHeight()/logo.getWidth();p.setAlpha((int)(255*show));float zoom=.9f+.1f*show;lw*=zoom;lh*=zoom;bitmapRect.set(cx-lw/2,cy-lh/2,cx+lw/2,cy+lh/2);c.drawBitmap(logo,null,bitmapRect,p);p.setAlpha(255);}
        float welcome=ease((phase-.76f)/.18f);text(c,"Welcome to JobMVN",cx,cy+dp(93)*scale,dp(22)*scale,ink,(int)(255*welcome),true);text(c,"Your career starts here.",cx,cy+dp(119)*scale,dp(14)*scale,0xff52697a,(int)(255*welcome),false);
    }
}
