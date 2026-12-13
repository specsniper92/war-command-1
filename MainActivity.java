package com.warcommand.rts;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        setContentView(new Battlefield(this));
    }

    static class Unit {
        float x,y,hp=100,tx,ty; boolean enemy,selected; int kind;
        Unit(float x,float y,boolean e,int k){this.x=x;this.y=y;enemy=e;kind=k;tx=x;ty=y;}
    }

    class Battlefield extends View {
        Paint p=new Paint(3); ArrayList<Unit> units=new ArrayList<>();
        Handler handler=new Handler(); Random rng=new Random();
        float sx,sy,scale=1; int credits=1800, power=100, wave=1;
        String message="SELECT A UNIT  •  TAP GROUND TO MOVE";
        long last=System.currentTimeMillis(); boolean placing=false;
        float mapW=1400,mapH=900;
        Battlefield(android.content.Context c){super(c); setLayerType(View.LAYER_TYPE_SOFTWARE,null);
            units.add(new Unit(220,430,false,0));
            units.add(new Unit(330,350,false,1)); units.add(new Unit(390,470,false,1));
            units.add(new Unit(460,380,false,2));
            for(int i=0;i<5;i++) units.add(new Unit(1050+rng.nextInt(180),250+rng.nextInt(420),true,i%2));
            handler.post(tick);
        }
        Runnable tick=new Runnable(){public void run(){long now=System.currentTimeMillis(); float dt=Math.min(.06f,(now-last)/1000f);last=now;
            for(Unit u:units){
                if(u.enemy && rng.nextFloat()<.012f){Unit target=nearestFriendly(u); if(target!=null){u.tx=target.x;u.ty=target.y;}}
                float dx=u.tx-u.x,dy=u.ty-u.y,d=(float)Math.hypot(dx,dy);
                if(d>3){float speed=u.enemy?42:65;u.x+=dx/d*speed*dt;u.y+=dy/d*speed*dt;}
            }
            invalidate(); handler.postDelayed(this,33);
        }};
        Unit nearestFriendly(Unit from){Unit best=null;float d0=Float.MAX_VALUE;for(Unit u:units)if(!u.enemy){float d=(float)Math.hypot(u.x-from.x,u.y-from.y);if(d<d0){d0=d;best=u;}}return best;}
        void color(Canvas c,int col,float l,float t,float r,float b){p.setColor(col);c.drawRect(l,t,r,b,p);}
        void text(Canvas c,String s,float x,float y,float size,int col){p.setColor(col);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));c.drawText(s,x,y,p);}
        @Override protected void onDraw(Canvas raw){
            super.onDraw(raw); float w=getWidth(),h=getHeight(); raw.save(); raw.scale(w/mapW,h/mapH);
            Canvas c=raw;
            color(c,Color.rgb(48,65,48),0,0,mapW,mapH);
            // terrain grid and roads
            p.setColor(0x224a593e);p.setStrokeWidth(2);
            for(int x=0;x<mapW;x+=70)c.drawLine(x,0,x,mapH,p);
            for(int y=0;y<mapH;y+=70)c.drawLine(0,y,mapW,y,p);
            p.setColor(0xff77745d);c.drawRect(0,610,mapW,690,p);
            p.setColor(0xff93866a);c.drawRect(0,625,mapW,675,p);
            // rocks / scrub
            for(int i=0;i<24;i++){float x=(i*173+80)%1300,y=(i*97+65)%850;p.setColor(0xff354535);c.drawCircle(x,y,13+(i%4)*4,p);}
            // player base
            building(c,95,315,190,145,0xff425a68,"COMMAND HQ");
            building(c,300,285,110,85,0xff6a654c,"POWER");
            building(c,300,405,110,85,0xff66523e,"BARRACKS");
            building(c,445,300,130,100,0xff5d5948,"WAR FACTORY");
            building(c,450,440,110,80,0xff6a654c,"REFINERY");
            // enemy outpost
            building(c,1110,345,155,130,0xff69433b,"ENEMY HQ");
            for(Unit u:units){
                if(u.hp<=0)continue;
                int body=u.enemy?0xffa84b3e:(u.kind==0?0xffd4bd62:0xff9cae9c);
                if(u.kind==0){p.setColor(body);c.drawRoundRect(u.x-22,u.y-15,u.x+22,u.y+15,5,5,p);
                    p.setColor(0xff303b32);c.drawRect(u.x-7,u.y-24,u.x+8,u.y+4,p);
                    p.setColor(0xff202820);c.drawRect(u.x-25,u.y-18,u.x+25,u.y-12,p);c.drawRect(u.x-25,u.y+12,u.x+25,u.y+18,p);
                } else {p.setColor(body);c.drawCircle(u.x,u.y,13,p);p.setColor(0xff263329);c.drawRect(u.x-3,u.y-20,u.x+4,u.y+2,p);}
                if(u.selected){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(0xff7dff70);c.drawCircle(u.x,u.y,28,p);p.setStyle(Paint.Style.FILL);}
                p.setColor(0xff202020);c.drawRect(u.x-19,u.y-31,u.x+19,u.y-26,p);
                p.setColor(u.enemy?0xffe45a4d:0xff73df6b);c.drawRect(u.x-19,u.y-31,u.x-19+38*u.hp/100f,u.y-26,p);
            }
            // HUD
            color(c,0xee101a20,0,0,mapW,82);
            text(c,"WAR COMMAND",28,34,29,0xffe8d7a1);
            text(c,"CREDITS  "+credits,360,33,23,0xffffd66b);
            text(c,"POWER  "+power+"%",570,33,23,0xff8ad9ed);
            text(c,"SECTOR 01  /  WAVE "+wave,800,33,22,0xffd7e0d5);
            text(c,message,28,69,17,0xffcbd4c8);
            // action bar
            color(c,0xee101a20,0,790,mapW,900);
            button(c,25,808,230,875,"TRAIN TANK  -500",0xff586c45);
            button(c,270,808,475,875,"TRAIN SOLDIER  -150",0xff586c45);
            button(c,490,808,695,875,"BUILD TURRET  -400",0xff655d42);
            button(c,1120,808,1370,875,"ATTACK",0xff8a4438);
            raw.restore();
        }
        void building(Canvas c,float x,float y,float w,float h,int col,String name){
            p.setColor(0x55000000);c.drawRoundRect(x+8,y+9,x+w+8,y+h+9,8,8,p);
            p.setColor(col);c.drawRoundRect(x,y,x+w,y+h,8,8,p);
            p.setColor(0xff26343a);c.drawRect(x+12,y+12,x+w-12,y+h-12,p);
            p.setColor(0xff9ba49a);c.drawRect(x+w*.38f,y+h*.32f,x+w*.62f,y+h*.68f,p);
            p.setColor(0xffd7c58c);c.drawRect(x+8,y+h-23,x+w-8,y+h-17,p);
            text(c,name,x+5,y+h+18,15,0xffffffff);
        }
        void button(Canvas c,float l,float t,float r,float b,String s,int col){p.setColor(col);c.drawRoundRect(l,t,r,b,9,9,p);p.setColor(0xffe9e5d7);p.setTextSize(18);p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText(s,l+12,t+42,p);}
        @Override public boolean onTouchEvent(MotionEvent e){
            float x=e.getX()*mapW/getWidth(),y=e.getY()*mapH/getHeight();
            if(e.getAction()!=MotionEvent.ACTION_UP)return true;
            if(y>790){
                if(x<255){if(credits>=500){credits-=500;units.add(new Unit(505,500,false,0));message="TANK DEPLOYED";}else message="NOT ENOUGH CREDITS";}
                else if(x<480){if(credits>=150){credits-=150;units.add(new Unit(530,530,false,1));message="INFANTRY DEPLOYED";}else message="NOT ENOUGH CREDITS";}
                else if(x<710){if(credits>=400){credits-=400;message="TURRET CONSTRUCTION STARTED";}else message="NOT ENOUGH CREDITS";}
                else {for(Unit u:units)if(!u.enemy&&u.selected){u.tx=1130;u.ty=410;}message="ATTACK ORDER ISSUED";}
                invalidate();return true;
            }
            Unit hit=null;for(Unit u:units)if(!u.enemy&&Math.hypot(u.x-x,u.y-y)<35)hit=u;
            if(hit!=null){for(Unit u:units)u.selected=false;hit.selected=true;message="UNIT SELECTED  •  TAP DESTINATION";}
            else {boolean any=false;for(Unit u:units)if(!u.enemy&&u.selected){u.tx=x;u.ty=y;any=true;}if(any)message="MOVE ORDER ISSUED";}
            invalidate();return true;
        }
    }
}
