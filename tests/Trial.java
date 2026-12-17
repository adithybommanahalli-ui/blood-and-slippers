package com.bloodandslippers.nights3d;
class Trial extends Flight {
 void steps(int n){while(n-->0)tick(1./120);}
 void check(boolean ok){if(!ok)throw new Error(level+" "+mode+" "+reason+" "+count);}
 void steer(double a,double b){
 if(pad.moveId<0)pad.down(7,144,553);
 double dx=a-x,dz=b-z,d=Math.hypot(dx,dz);
 if(d<18){pad.drag(7,144,553);return;}
 double angle=Math.atan2(dz,dx)+pad.yaw;
 double radius=d<44?56:94;
 pad.drag(7,144+radius*Math.cos(angle),553+radius*Math.sin(angle));
 }
 void run(){for(int i=0;i<100;i++){
 if(i>=20){buy(0);buy(1);buy(2);}for(int attempt=0;attempt<10;attempt++){start(i);steps(31*attempt);check(mode==RUN&&level==i);
 while(mode==RUN){
 boolean gas=st.gas>0&&gasTimer<.61;
 for(double age:clouds)if(age>=0&&gz(age)>556)gas=true;
 double a=full?193:site()[0],b=full?513:site()[1];
 if(full){
 if(x>656&&site()[0]!=618){a=524;b=661;}
 else if(x>470){a=389;b=646;}
 else if(x>287){a=233;b=632;}
 if(x<=560&&x>=525&&gas){if(cool<=0)lift();else if(boost<=0){a=x;b=642;}}
 }else{
 if(x<349&&gas){if(cool<=0)lift();else if(boost<=0){a=x;b=578;}}
 else if(x<593){a=653;b=635;}
 else if(x<829&&site()[0]!=618&&site()[0]!=782){a=895;b=609;}}
 if(dist(520,fan())<160||st.twin>0&&dist(732,twin())<125||wasp()&&dist(waspX,waspZ)<97||laser<.31&&dist(ax,az)<120||spider()&&dist(spiderX,spiderZ)<89)burst();steer(a,b);steps(2);if(mode==LOSE)revive();}
 if(mode==CLEAR)break;} check(mode==CLEAR);System.out.println((i+1)+" "+st.name+" "+points);
 }}
 public static void main(String[] args){new Trial().run();}
}






