package com.bloodandslippers.nights3d;
class Checks extends Flight{
 void test(boolean a,String label){if(!a)throw new Error(label);System.out.println(label+" OK");}
 public static void main(String[] args){new Checks().run();}
 void run(){
 day=1;start(1);test(mode==HOME,"locked");start(0);win();test(earned==29&&money==29&&medals==33,"daily bounty + badges");win();test(earned==3&&money==32,"no duplicate bounty");day++;win();test(earned==23,"rollover");
 practice=true;start(1);hit("test");double v=left;tick(.1);win();test(v==left&&hearts==3&&stars[1]==0&&opened==1,"practice");
 practice=false;money=300;for(int i=0;i<3;i++){for(int r=0;r<3;r++)test(buy(i),"skill "+i+" rank "+r);test(!buy(i),"max rank");}
 int bal=money;mode=LOSE;revive();test(hearts==1&&revived&&money==bal-15&&mode==RUN,"revive");mode=LOSE;revive();test(mode==LOSE,"once per run");
 opened=99;start(99);test(boss()&&wasp()&&spider()&&drone(),"final swarm");
 burst();hit("test");test(hearts==3&&rest>0,"dash armor");dash=0;burst();test(dash==0,"cooldown");
 for(int i=0;i<5;i++){start(25);dropKind=i;hearts=2;hasDrop=true;px=x+80;pz=z;v=left;extras(.008);
 test(!hasDrop&&(i==0?runCash==5:i==1?left==v+6:i==2?guard:i==3?hearts==3:freeze>3),"pickup "+i);}
 v=left;tick(.1);test(v==left&&t==0,"freeze");
 start(50);t=7;test(wind(),"wind");start(60);t=9;test(dim(),"darkness");start(70);t=7;tx=x=1080;tz=z=587;v=left;tick(.001);test(left<v-3,"decoy");
 start(40);laser=1.451;tick(.005);laser=.003;tick(.005);test(hearts==2,"drone strike");
 for(int i=0;i<100;i++){start(i);win();}test(total()==300&&skinCount()==5&&medals==63,"all skins medals and stars");
 }
}
