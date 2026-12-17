package com.bloodandslippers.nights3d;
import static java.lang.Math.*;
class ThumbTest extends Flight{
 void step(int n){for(int i=0;i<n;i++)tick(1./120);}
 void check(boolean b,String m){if(!b)throw new AssertionError(m);System.out.println(m+" OK");}
 void run(){
 start(0);pad.down(12,144,553);pad.drag(12,151,550);step(40);check(dist(256,439)==0,"dead zone");
 pad.drag(12,144,459);pad.down(8,980,390);pad.drag(8,792,455);step(45);
 check(pad.yaw>.4&&pad.pitch>.88&&x<225&&z<295,"simultaneous camera + camera-relative forward");
 pad.release(8);double last=z;step(12);check(z<last-10,"camera lift preserves stick");
 pad.down(7,1050,350);pad.release(12);double a=x,b=z;pad.drag(7,1280,274);step(60);
 check(dist(a,b)==0&&pad.yaw<0,"stick lift stops movement without dropping camera");
 pad.center();step(80);check(abs(pad.yaw)<.001,"recenter");
 pad.down(9,341,344);pad.drag(9,470,344);step(5);pad.stop();a=x;b=z;step(20);check(dist(a,b)==0&&pad.moveId==-1&&pad.lookId==-1,"cancel all");
 double prev=0;for(int i:new int[]{50,100,150}){pad.moveGain=i;pad.down(7,144,553);pad.drag(7,192,553);check(pad.magnitude>prev,"stick gain "+i);prev=pad.magnitude;pad.stop();}
 leftHand=true;start(0);pad.down(4,1110,553);pad.down(6,140,330);check(pad.moveId==4&&pad.lookId==6,"mirror");
 leftHand=false;pad.moveGain=100;prev=0;
 for(int i:new int[]{50,100,150}){start(0);pad.lookGain=i;pad.down(6,850,360);pad.drag(6,950,360);step(48);check(-pad.yaw>prev,"look gain "+i);prev=-pad.yaw;}
 }
 public static void main(String[] args){new ThumbTest().run();}
}
