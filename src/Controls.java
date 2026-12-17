package com.bloodandslippers.nights3d;
import static java.lang.Math.*;
final class Controls {
 static final double DEFAULT_PITCH=atan2(11.56,11.07), RADIUS=94;
 int moveId=-1,lookId=-1,moveGain=100,lookGain=100;
 double baseX,baseY,knobX,knobY,lastX,lastY,yaw,pitch=DEFAULT_PITCH,goalYaw,goalPitch=DEFAULT_PITCH,magnitude,velX,velY;
 boolean mirror;
 double homeX(){return mirror?1136:144;}
 double homeY(){return 553;}
 double limit(double n,double lo,double hi){return max(lo,min(hi,n));}
 void center(){goalYaw=0;goalPitch=DEFAULT_PITCH;lookId=-1;}
 void release(int id){
 if(moveId==id){moveId=-1;knobX=knobY=magnitude=velX=velY=0;}
 if(lookId==id)lookId=-1;
 }
 void stop(){release(moveId);lookId=-1;goalYaw=yaw;goalPitch=pitch;}
 void reset(){stop();center();yaw=0;pitch=DEFAULT_PITCH;}
 void down(int id,double x,double y){
 if((x<640)!=mirror){
 if(moveId>=0)return;
 moveId=id;
 // Use the visible base if the thumb lands on it. Otherwise float the pad to the thumb.
 boolean fixed=hypot(x-homeX(),y-homeY())<=RADIUS+13;
 baseX=fixed?homeX():x;baseY=fixed?homeY():y;
 drag(id,x,y);
 }else if(lookId<0){lookId=id;lastX=x;lastY=y;}
 }
 void drag(int id,double x,double y){
 if(id==moveId){
 double dx=x-baseX,dy=y-baseY,d=hypot(dx,dy);
 // Follow long strokes so a reversal never requires dragging across the entire screen.
 if(d>RADIUS*1.45){double excess=(d-RADIUS*1.45)/d;baseX+=dx*excess;baseY+=dy*excess;}
 double scale=1/max(d,RADIUS);
 knobX=dx*scale;knobY=dy*scale;
 double strength=limit((d/RADIUS-.115)/.885,0,1);
 magnitude=pow(strength,1.5*100/moveGain);
 if(strength==0)velX=velY=0;
 }else if(id==lookId){
 double k=.00225*lookGain/100;
 goalYaw=limit(goalYaw-(x-lastX)*k,-1.05,1.05);
 goalPitch=limit(goalPitch+(y-lastY)*k*.71,.58,1.16);
 lastX=x;lastY=y;
 }}
 void update(double dt){
 double k=1-exp(-dt*20);
 yaw+=(goalYaw-yaw)*k;pitch+=(goalPitch-pitch)*k;
 double gain=magnitude/max(.001,hypot(knobX,knobY));
 double a=1-exp(-dt*32);
 velX+=(knobX*gain-velX)*a;velY+=(knobY*gain-velY)*a;
 }
 double worldX(){return cos(yaw)*velX+sin(yaw)*velY;}
 double worldZ(){return -sin(yaw)*velX+cos(yaw)*velY;}
 double distance(){return 16.01+abs(sin(yaw))*6.9+max(0,pitch-DEFAULT_PITCH)*3;}
}
