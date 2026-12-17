package com.bloodandslippers.nights3d;
import static java.lang.Math.*;
class Flight {
 final Controls pad=new Controls();
 static class Stage{
 String name,route;double seconds,travel,rpm,gas,delay,twin;
 Stage(String n,String r,double s,double tr,double vel,double g,double d,double t){name=n;route=r;seconds=s;travel=tr;rpm=vel;gas=g;delay=d;twin=t;}
 }
 static final Stage[] first={new Stage("First Flight","01",34,0,0,0,1.5,0),
new Stage("Pillow Patrol","032",38,0,0,0,1.28,0),
new Stage("Green Mist","105",40,0,0,8,1.2,0),
new Stage("Slow Spin","402",39,55,0.67,0,1.22,0),
new Stage("Midnight Snack","0231",46,51,0.8,7.7,1.17,0),
new Stage("Warm Front","1403",45,66,0.88,7.4,1.14,0),
new Stage("Spray Alley","3520",44,0,0,5.6,1.1,0),
new Stage("Fast Hands","0425",40,61,1.06,0,0.9,0),
new Stage("Two Turbines","2301",46,51,0.78,0,1.08,0.78),
new Stage("Hot Pursuit","41025",52,68,0.92,6.5,1.04,0.75),
new Stage("Cool Breeze","30521",51,75,1.16,5.6,1,0),
new Stage("High Voltage","21435",51,77,1.2,0,0.97,1.03),
new Stage("Mint Condition","50213",51,48,1.02,4.4,0.95,0),
new Stage("Thin Air","14352",49,72,1.15,5.25,0.92,1.1),
new Stage("Double Trouble","203514",58,81,1.24,5.4,0.91,0.96),
new Stage("Early Riser","124053",57,86,1.34,4.8,0.89,0),
new Stage("Wake-up Call","430251",55,70,1.41,5.2,0.85,1.35),
new Stage("Slipper Storm","531240",54,79,1.38,4.9,0.8,1.26),
new Stage("Last Light","2143502",62,85,1.45,4.6,0.78,1.21),
new Stage("Sunrise Showdown","40523104",68,86,1.52,4.3,0.76,1.38)};
 static final String[] chapters={"Moonrise","First light","Cobweb corner","Yellow jackets","Power surge","Crosswinds","Lights out","False signals","Night patrol","The last swarm"};
 static final String[] lootNames={"Amber","Time +6s","Bubble shield","Extra heart","Freeze"};
 static final String[] skillNames={"Faster wings","Quick boost","Pickup magnet"};
 static final String[] badges={"First delivery","Ten nights","Crown hunter","Fifty stars","Century","Flawless rush"};
 static final String[] needs={"Clear one night","Clear night 10","Clear night 30","Earn 50 stars","Clear night 100","Clear without dash, boost or damage"};
 static final Stage[] levels=generate();
 static Stage[] generate(){
 Stage[] all=java.util.Arrays.copyOf(first,100);
 String[] theme={"Silk","Hive","Voltage","Gale","Shadow","Mirage","Sting","Eclipse"};
 String[] titles={"Arrival","Circuit","Ambush","Chase","Relay","Twist","Hunt","Frenzy","Gauntlet","Queen"};
 java.util.Random rng=new java.util.Random(812);
 for(int i=20;i<100;i++){
 int j=i/10-2,n=i%10;boolean queen=n==9;
 int len=5+j/3+n/4+(queen?1:0);String route="";
 while(route.length()<len){int d=rng.nextInt(6);if(!route.endsWith(""+d))route+=d;}
 all[i]=new Stage(theme[j]+" "+titles[n],route,ceil(len*(10.1-.34*j)+6),52+((i*23)%39),.95+.07*j+.062*n,n%4==0?0:6.5-.26*j-.14*n,1.04-.023*j-.018*n,n%3==0||queen?.94+j*.079:0);
 }return all;
 }
 static final int LAB=7,BOOK=8,OPTIONS=9;
 int page,money,skin,mask,used,runCash,earned,starsNow,dropKind,shots,medals,day,dailyIndex,lastDaily=-1;
 int[] skills=new int[3];boolean practice,leftHand,haptic=true,dirty,revived,guard,hasDrop,clean;
 double dash,rest,freeze,dropAt,px,pz,to,spiderX,spiderZ,waspX,waspZ,laser,ax,az,bait,flash;
 String notice="";
 int total(){int n=0;for(int i:stars)n+=i;return n;}
 int skinCount(){return min(5,1+total()/12);}
 void say(String msg){notice=msg;to=1.5;}
 boolean boss(){return level>=20&&level%10==9;}
 boolean spider(){return level>=20&&(level<30||level%3==0||boss());}
 boolean wasp(){return level>=30&&(level<40||level%3==1||boss());}
 boolean drone(){return level>=40&&(level<50||level%3==2||boss());}
 boolean wind(){return level>=50&&(level<60||level%4==0)&&t%9>5;}
 boolean dim(){return level>=60&&(level<70||level%4==1)&&t%11>8;}
 boolean fake(){return level>=70&&(level<80||level%4==2||boss())&&bait<=0&&t%10>4;}
 String hazard(){return boss()?"Queen patrol • stay alert":level>=70?"Avoid the violet decoy":level>=60?"Lights fade • follow the ring":level>=50?"Dash through the headwind":drone()?"Evade the drone landing zone":wasp()?"Hornet patrol • fly low":spider()?"Watch the hanging spider":st.twin>0?"Two spinning fans":st.gas>0?"Avoid the rising spray":"Stay clear of the fan";}
 void setup(){
 runCash=earned=shots=used=0;clean=true;guard=hasDrop=revived=false;rest=dash=freeze=flash=to=bait=0;
 dropAt=2.1;laser=6;waspX=1050;waspZ=175;spiderX=620;spiderZ=125;
 }
 void burst(){if(mode==RUN&&rest<=0){dash=.48;rest=5.6;sfx=2;used++;}}
 boolean buy(int i){int cost=12+skills[i]*14;if(skills[i]>=3||money<cost)return false;
 money-=cost;skills[i]++;dirty=true;sfx=8;return true;}
 void revive(){
 if(mode==LOSE&&!revived&&!practice&&money>=15){money-=15;dirty=true;revived=true;hearts=1;left=max(left,16+4*(st.route.length()-count));mode=RUN;
 shield=2;reason="Second chance";slap=-2;full=false;x=tx=193;z=tz=513;sfx=9;}}
 void win(){
 if(practice)return;
 boolean firstClear=stars[level]==0;
 stars[level]=max(stars[level],hearts);best[level]=max(best[level],points);opened=max(opened,min(99,level+1));
 earned=runCash+hearts+(firstClear?6:0)+(boss()?5:0);
 if(level==dailyIndex&&lastDaily!=day){earned+=20;lastDaily=day;}
 money+=earned;dirty=true;
 if(stars[0]>0)medals|=1;if(stars[9]>0)medals|=2;if(stars[29]>0)medals|=4;if(total()>=50)medals|=8;if(stars[99]>0)medals|=16;if(clean&&used==0&&!revived)medals|=32;
 }
 void extras(double dt){
 dash=max(0,dash-dt);rest=max(0,rest-dt);to-=dt;flash-=dt;freeze=max(0,freeze-dt);bait-=dt;
 if(level>=2&&!hasDrop&&t>=dropAt){
 hasDrop=true;dropKind=(level+shots)%min(5,level>=25?5:level>=15?4:level>=10?3:level>=5?2:1);
 px=shots%2==0?460:860;pz=shots%2==0?619:536;shots++;
 }
 if(hasDrop&&dist(px,pz)<48+skills[2]*18){
 hasDrop=false;dropAt=t+4.7;say(lootNames[dropKind]);sfx=8;
 switch(dropKind){case 0:runCash+=5;say("+5 amber");break;case 1:left+=6;break;case 2:guard=true;break;case 3:if(hearts<3)hearts++;else{points+=150;say("Full health +150");}break;case 4:freeze=3.8;break;}
 }
 spiderX=618+60*sin(t*1.35);spiderZ=128+343*(.5-.5*cos(t*1.46));
 if(wasp()&&freeze==0){double wx=t%7<3.4?max(465,min(1070,x)):1100,wz=t%7<3.4?min(515,z):120;
 double d=hypot(wx-waspX,wz-waspZ);if(d>1){double k=min(1,dt*(88+level*.39)/d);waspX+=(wx-waspX)*k;waspZ+=(wz-waspZ)*k;}}
 if(drone()&&freeze==0){double old=laser;laser-=dt;if(old>1.45&&laser<=1.45){ax=x;az=z;sfx=11;}
 if(laser<=0){if(dist(ax,az)<95&&boost<=0)hit("Drone strike!");laser=boss()?5:7;}}
 if(boost<=0&&freeze==0){
 if(spider()&&dist(spiderX,spiderZ)<54)hit("Spider bite!");
 if(wasp()&&dist(waspX,waspZ)<44)hit("Hornet sting!");
 if(fake()&&dist(1080,587)<55){left=max(1,left-3);bait=7;say("Decoy!  -3s");sfx=3;}}
 }



 static final int HOME=0,MAP=1,RUN=2,PAUSE=3,LOSE=4,CLEAR=5,HELP=6;
 static final double[][] sites={{907,421,3.98},{618,616,2.58},{1115,381,3.96},{782,615,2.62},{956,293,4.26},{1015,466,3.65}};
 Stage st=levels[0];
 int mode,level,hearts,count,points,combo,opened,sfx; int[] stars=new int[100],best=new int[100];
 double x,z,tx,tz,t,clock,left,heading,alt,bite,boost,cool,shield,slap,sx,sz,gasTimer;
 double[] clouds={-1,-1,-1}; String reason="";
 void start(int i){
 if(i<0||i>opened||i>=100)return;
 pad.mirror=leftHand;pad.reset();level=i;st=levels[i];hearts=3;points=count=combo=0;left=st.seconds;
 x=tx=256;z=tz=439;t=shield=bite=boost=cool=0;slap=-2;alt=3.93;heading=1.4;full=false;gasTimer=4.85;
 java.util.Arrays.fill(clouds,-1);mode=RUN;sfx=1;setup();
 }
 boolean full;
 double[] site(){return sites[st.route.charAt(min(count,st.route.length()-1))-'0'];}
 double fan(){return 256+st.travel*(1-cos(st.rpm*t));}
 double twin(){return 235+79*(1+sin(t*st.twin+.1));}
 double gx(double age){return 380+45*sin(age*2);}
 double gz(double age){return 699-age*(105+min(level+1,24)*2.8);}
 double dist(double a,double b){return hypot(x-a,z-b);}
 void lift(){if(cool<=0&&mode==RUN){boost=1.24;cool=4.3-.35*skills[1];used++;bite=0;sfx=2;}}
 void hit(String r){if(shield>0||mode!=RUN||dash>0||freeze>0)return;if(guard||practice){guard=false;shield=1.1;reason=practice?"Practice":"Blocked!";sfx=9;return;}flash=.22;clean=false;shield=1.65;combo=0;bite=0;full=false;reason=r;sfx=3;if(--hearts==0)mode=LOSE;}
 void tick(double dt){
 if(mode!=PAUSE)clock+=dt;if(mode!=RUN)return;
 extras(dt);if(mode!=RUN)return;double step=freeze>0?0:dt;t+=step;if(!practice)left-=step;if(left<=0){reason="Time’s up!";mode=LOSE;sfx=3;return;}
 shield-=dt;boost=max(0,boost-dt);cool=max(0,cool-dt);
 pad.update(dt);double dx=pad.worldX(),dz=pad.worldZ(),d=hypot(dx,dz),speed=dt*(1+.065*skills[0])*(dash>0?1.95:wind()?.69:1)*(boost>0?1.32:1)*(full?410:465);
 if(d>.001){heading+=atan2(sin(atan2(dx,dz)-heading),cos(atan2(dx,dz)-heading))*min(1,dt*18);x=max(32,min(1248,x+dx*speed));z=max(85,min(685,z+dz*speed));}
 tx=x+dx*60;tz=z+dz*60;
 if(boost<.1&&(dist(520,fan())<120||st.twin>0&&dist(732,twin())<81))hit("Fan strike!");
 if(st.gas>0&&(gasTimer-=step)<=0){gasTimer=st.gas;sfx=7;for(int i=0;i<3;i++)if(clouds[i]<0){clouds[i]=0;break;}}
 for(int i=0;i<3;i++)if(clouds[i]>=0){double a=clouds[i]+=step;if(gz(a)<24)clouds[i]=-1;else if(boost<.1&&dist(gx(a),gz(a))<63)hit("Repellent!");}
 if(slap>0&&slap<=step){sfx=11;if(dist(sx,sz)<96)hit("Slipper slap!");else if(full){points+=25;if(dist(sx,sz)<146){points+=75;say("Close dodge! +100");sfx=8;}}}
 slap-=step;if(mode!=RUN)return;
 double[] p=site();
 if(!full&&slap<-.36&&shield<=0&&boost<=0&&dist(p[0],p[1])<76){
 bite+=dt/.59;if(bite>=1){full=true;bite=0;slap=st.delay;sx=x;sz=z;sfx=4;}
 }else bite=0;
 double h=bite>0?p[2]+.48:3.93+1.56*min(1,min(boost,1.24-boost)*5)+1.28*max(0,1-dist(994,356)/270);
 alt+=(h-alt)*min(1,14*dt);
 if(full&&boost==0&&dist(193,513)<88){full=false;points+=100+25*combo++;sfx=5;
 if(++count==st.route.length()){points+=10*(int)ceil(left)+hearts*50;win();mode=CLEAR;sfx=6;}}
 }
}

