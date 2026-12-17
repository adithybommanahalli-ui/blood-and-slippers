package com.bloodandslippers.nights3d;
import android.app.Activity;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.FrameLayout;
import android.graphics.*;
import android.media.*;
import android.opengl.GLSurfaceView;
import java.io.*;
import static java.lang.Math.*;
import static com.bloodandslippers.nights3d.Flight.*;

public class GameActivity extends Activity{
 final Flight f=new Flight();
 Room room;GLSurfaceView gl;Hud hud;SharedPreferences prefs; Sound sound;boolean muted,quiet;
 void date(){
 java.util.Calendar d=java.util.Calendar.getInstance();int today=d.get(java.util.Calendar.YEAR)*400+d.get(java.util.Calendar.DAY_OF_YEAR);
 if(today!=f.day){f.day=today;f.dailyIndex=Math.floorMod(today*113+47,f.opened+1);prefs.edit().putInt("day",today).putInt("daily",f.dailyIndex).apply();}}
 void saveGame(){
 SharedPreferences.Editor e=prefs.edit().putInt("stars"+f.level,f.stars[f.level]).putInt("score"+f.level,f.best[f.level]).putInt("wallet",f.money).putInt("skin",f.skin).putInt("medals",f.medals).putInt("claimed",f.lastDaily).putBoolean("silent",muted).putBoolean("quiet",quiet).putBoolean("mirrorStick",f.leftHand).putInt("movement",f.pad.moveGain).putInt("cameraGain",f.pad.lookGain).putBoolean("vibrate",f.haptic);
 for(int i=0;i<3;i++)e.putInt("skill"+i,f.skills[i]);e.apply();f.dirty=false;}
 void restore(){
 quiet=prefs.getBoolean("quiet",false);f.haptic=prefs.getBoolean("vibrate",true);f.leftHand=prefs.getBoolean("mirrorStick",false);f.pad.moveGain=prefs.getInt("movement",100);f.pad.lookGain=prefs.getInt("cameraGain",100);f.money=prefs.getInt("wallet",0);f.skin=prefs.getInt("skin",0);
 f.medals=prefs.getInt("medals",0);f.lastDaily=prefs.getInt("claimed",-1);
 for(int j=0;j<3;j++)f.skills[j]=prefs.getInt("skill"+j,0);
 f.day=prefs.getInt("day",0);f.dailyIndex=Math.min(f.opened,prefs.getInt("daily",0));date();
 try{sound=new Sound(this);}catch(Exception ignored){}}


 @Override public void onCreate(Bundle state){
 super.onCreate(state);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
 prefs=getSharedPreferences("flight",MODE_PRIVATE);
 muted=prefs.getBoolean("silent",false);
 for(int i=0;i<100;i++){f.stars[i]=prefs.getInt("stars"+i,0);f.best[i]=prefs.getInt("score"+i,0);if(f.stars[i]>0)f.opened=min(i+1,99);}
 restore();
 FrameLayout frame=new FrameLayout(this);gl=new GLSurfaceView(this);gl.setEGLContextClientVersion(2);gl.setPreserveEGLContextOnPause(true);
 room=new Room(f,getAssets());gl.setRenderer(room);frame.addView(gl);hud=new Hud();frame.addView(hud);setContentView(frame);
 if(Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::onBackPressed);
 }
 @Override public void onWindowFocusChanged(boolean yes){super.onWindowFocusChanged(yes);if(yes)getWindow().getDecorView().setSystemUiVisibility(5894);else synchronized(f){f.pad.stop();if(f.mode==RUN)f.mode=PAUSE;}}
 @Override public void onPause(){synchronized(f){f.pad.stop();if(f.mode==RUN)f.mode=PAUSE;}if(sound!=null)sound.pause();gl.onPause();super.onPause();}
 @Override public void onResume(){super.onResume();date();if(sound!=null)sound.resume();gl.onResume();}
 @Override public void onDestroy(){if(sound!=null)sound.close();sound=null;super.onDestroy();}
 @Override public void onBackPressed(){synchronized(f){f.pad.stop();if(f.mode==OPTIONS&&hud.inGameOptions){hud.closeOptions();return;}if(f.mode==HOME)finish();else f.mode=f.mode==RUN?PAUSE:f.mode==PAUSE?RUN:HOME;}}
 class Hud extends View{
 Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);Bitmap logo;Canvas c;long prev;
 int ink=0xff1c1233,cream=0xfffff3cd,gold=0xffffc43b,purple=0xff553b83,sky=0xff84eee6,red=0xffff485b;
 Hud(){super(GameActivity.this);setWillNotDraw(false);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD));
 try(InputStream a=getAssets().open("logo.png")){logo=BitmapFactory.decodeStream(a);}catch(IOException e){throw new RuntimeException(e);}}
 void box(float x,float y,float w,float h,float r,int color){p.setColor(color);c.drawRoundRect(x-w/2,y-h/2,x+w/2,y+h/2,r,r,p);}
 void text(String s,float x,float y,float size,int color){
 p.setTextSize(size);float z=y-(p.ascent()+p.descent())/2;
 if(color!=ink){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(size*.15f);p.setStrokeJoin(Paint.Join.ROUND);p.setColor(ink);c.drawText(s,x,z,p);p.setStyle(Paint.Style.FILL);}
 p.setColor(color);c.drawText(s,x,z,p);}
 void btn(String s,int x,int y,int w,int h,boolean bright){
 box(x,y+4,w+10,h+14,24,ink);box(x,y+4,w,h+4,20,bright?0xffcd5b29:0xff39244f);box(x,y-3,w,h,20,bright?gold:purple);
 text(s,x,y-2,min(34,w*1.35f/s.length()),bright?ink:cream);}
 void ring(float x,float y,float r,int color,float fraction){
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(9);p.setColor(ink);c.drawCircle(x,y,r,p);
 p.setColor(color);p.setStrokeWidth(5);c.drawArc(x-r,y-r,x+r,y+r,-90,360*fraction,false,p);p.setStyle(Paint.Style.FILL);}
 void soundBtn(){btn("SETTINGS",1110,58,188,73,false);}
 void menu(){
 c.drawBitmap(logo,null,new Rect(0,0,1280,720),pWhite());btn(f.opened==0?"PLAY":"NIGHT "+(f.opened+1),274,441,282,82,true);
 btn("?",489,441,89,82,false);btn("LEVELS",274,545,282,78,false);btn("WORKSHOP",531,545,194,78,false);soundBtn();
 text("100 NIGHTS",622,440,21,sky);
 text("★ "+f.total()+"     "+f.money+" AMBER",215,51,27,gold);
 btn(f.lastDaily==f.day?"DAILY DONE":"DAILY +20",274,646,282,72,false);btn("MEDALS",531,646,194,72,false);
 for(int i=0;i<3;i++){float k=(float)((f.clock*.34+i/3.)%1);text("Z",1070+76*k,325-156*k,24+20*k,sky);}}
 Paint pWhite(){p.setColor(Color.WHITE);return p;}
 void page(String title){
 c.drawColor(0xe5120b2c);box(640,360,1170,652,32,0xec2e2052);
 text(title,640,102,42,gold);btn("X",1156,97,72,70,false);}
 void map(){
 page(chapters[f.page]);btn("<",144,103,80,67,false);btn(">",1009,103,80,67,false);
 text("CHAPTER "+(f.page+1)+" / 10    •    "+f.total()+" / 300 STARS",640,159,20,sky);
 for(int i=0;i<10;i++){int n=f.page*10+i,x=204+i%5*218,y=274+i/5*162;
 boolean active=n==f.opened&&f.stars[n]==0;
 box(x,y,200,144,18,active?gold:n>f.opened?0xff23193f:purple);
 text(""+(n+1),x,y-32,32,active?ink:n>f.opened?0xff978cab:cream);
 String name=levels[n].name;text(name,x,y+3,min(19,295f/name.length()),active?ink:cream);
 text(active?"PLAY":n>f.opened?"LOCKED":"★★★".substring(0,f.stars[n]),x,y+42,22,active?ink:gold);}
 text(f.practice?"Free flight • No damage, timer or rewards":"Earn up to three stars per night. Replay to improve your score.",640,548,20,cream);
 btn(f.practice?"PRACTICE ON":"PRACTICE OFF",640,616,320,67,f.practice);}
 String[] skins={"Ruby","Lagoon","Honey","Iris","Rose"};
 void lab(){
 page("WORKSHOP");text(f.money+" AMBER   •   "+f.total()+" STARS",640,158,23,sky);
 for(int i=0;i<3;i++){int x=303+i*337;box(x,319,306,235,23,0xff45316b);
 text(skillNames[i],x,244,27,cream);text(new String[]{"+6.5% flight speed","0.35s less cooldown","+18 pickup radius"}[i],x,287,19,sky);
 int n=f.skills[i];text("RANK   "+n+" / 3",x,326,20,gold);btn(n==3?"MAX":(12+n*14)+" AMBER",x,388,218,60,n<3&&f.money>=12+n*14);}
 text("WING SUITS    /    One unlock every 12 stars",640,480,23,cream);
 for(int i=0;i<5;i++)btn(i<f.skinCount()?skins[i]:i*12+" ★",224+i*208,554,177,68,f.skin==i);
 text("Finish nights and collect gold gems to earn amber.",640,635,21,sky);}
 void book(){
 page("MEDALS");for(int i=0;i<6;i++){int x=373+i%2*535,y=228+i/2*164;boolean got=(f.medals&(1<<i))!=0;
 box(x,y,499,132,20,got?purple:ink);text((got?"★  ":"")+badges[i],x,y-23,28,got?gold:cream);
 text(needs[i],x,y+24,min(21,785f/needs[i].length()),sky);}}
 boolean[] flags(){return new boolean[]{!quiet,!muted,f.haptic,f.leftHand};}
 boolean inGameOptions;
 void closeOptions(){f.mode=inGameOptions?PAUSE:HOME;inGameOptions=false;f.pad.mirror=f.leftHand;f.pad.stop();}
 void settings(){
 page("SETTINGS");
 String[] labels={"Music","Sound effects","Haptic feedback","Mirror controls"};
 for(int j=0;j<4;j++){
 int y=213+100*j;text(labels[j],268,y,25,cream);btn(flags()[j]?"ON":"OFF",492,y,145,63,flags()[j]);}
 box(890,355,524,384,27,ink);
 for(int j=0;j<2;j++){
 int y=270+j*163;
 text(j==0?"JOYSTICK SENSITIVITY":"CAMERA SENSITIVITY",890,y-58,22,sky);
 btn("−",731,y+10,92,70,false);btn("+",1049,y+10,92,70,false);
 int value=j==0?f.pad.moveGain:f.pad.lookGain;
 text(value+"%",890,y+10,35,cream);
 box(890,y+67,364,8,4,purple);float extent=(value-50)*3.64f;
 if(extent>0)box(708+extent/2,y+67,extent,8,4,gold);}
 text(f.leftHand?"Right stick  •  Swipe left side to look":"Left stick  •  Swipe right side to look",354,603,22,sky);
 btn("RESET",770,608,182,70,false);btn(inGameOptions?"BACK":"GUIDE",1013,608,211,70,true);
 }
 void drawPad(){
 Controls a=f.pad;boolean active=a.moveId>=0;
 float x=(float)(active?a.baseX:a.homeX()),y=(float)(active?a.baseY:a.homeY());
 p.setColor(active?0x92201640:0x60201640);c.drawCircle(x,y,96,p);
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4);p.setColor(active?0xc58ff4ee:0x88fff6da);c.drawCircle(x,y,94,p);p.setStyle(Paint.Style.FILL);
 for(int j=0;j<4;j++){double t=j*PI/2;c.drawCircle(x+80*(float)cos(t),y+80*(float)sin(t),4,p);}
 float nx=x+65*(float)a.knobX,ny=y+65*(float)a.knobY;
 p.setColor(0xbf160e32);c.drawCircle(nx,ny+3,36,p);p.setColor(active?sky:0xb4fff6dd);c.drawCircle(nx,ny,31,p);
 if(!active&&f.t<4)text("MOVE",x,y+121,20,cream);
 if(f.t<4&&a.lookId<0&&f.level==0)text("SWIPE TO LOOK",f.leftHand?173:1107,526,20,sky);
 if(abs(a.yaw)>.015||abs(a.pitch-Controls.DEFAULT_PITCH)>.015){
 box(397,54,112,66,19,0xdb1b1034);text("RESET",397,54,21,sky);}
 }
 int guidePage;
 void guide(){
 page(new String[]{"FLIGHT SCHOOL","PICKUPS","ENEMY GUIDE","DISTRACTIONS"}[guidePage]);
 String[][] lines={{"Move the joystick to fly. Release it to hover.","Swipe the other side to rotate the camera.","Hover at the drop, then fly back to the jar.","Boost over fans. Dash to dodge a slap."},{"Night 3   •   Gold gems earn 5 amber on a clear.","Night 6   •   Blue clocks add six seconds.","Night 11   •   Bubbles block one hit.","Night 16   •   Hearts heal. Night 26   •   Ice stops time."},{"Night 21   •   Fly below the swinging spider.","Night 31   •   Hornets chase, then retreat.","Night 41   •   Leave the drone’s red strike circle.","Queen nights combine all available enemies."},{"Night 51   •   Dash through slowing wind.","Night 61   •   Follow the ring during blackouts.","Night 71   •   Purple decoys cost three seconds.","Finish a daily bounty for 20 extra amber."}};
 for(int i=0;i<4;i++)text(lines[guidePage][i],640,216+i*82,27,i%2==0?cream:sky);
 btn("PLAY",451,595,233,78,true);btn("MORE   "+(guidePage+1)+"/4",824,595,247,78,false);}
 void extras(){
 if(f.dim()){p.setShader(new RadialGradient(640,405,540,0x32150633,0xc91a102f,Shader.TileMode.CLAMP));c.drawRect(0,0,1280,720,p);p.setShader(null);}
 if(f.wind()){p.setStrokeWidth(4);p.setColor(0x998cddff);for(int i=0;i<16;i++){float x=(float)((i*195-f.t*435)%1450+1450)%1450;c.drawLine(x,175+i*30,x-77,182+i*30,p);}}
 if(f.flash>0)c.drawColor(0x46ff2646);
 float[] b=room.screen(f.x/100,f.alt,f.z/100);
 if(f.guard||f.dash>0)ring(b[0],b[1],56,f.guard?sky:gold,1);
 if(f.full)text("♦",b[0],b[1]+38,27,red);
 if(f.drone()&&f.laser<=1.45){float[] a=room.screen(f.ax/100,3.93,f.az/100);p.setColor(0x66ff2152);c.drawCircle(a[0],a[1],82,p);ring(a[0],a[1],82,red,(float)(f.laser/1.45));text("MOVE",a[0],a[1]-96,24,red);}
 if(f.fake()){float[] a=room.screen(10.8,3.93,5.87);ring(a[0],a[1],38,0xffca85ff,1);text("♦",a[0],a[1],45,0xffcb75ff);}
 if(f.hasDrop){float[] a=room.screen(f.px/100,3.93,f.pz/100);int k=f.dropKind;
 int col=new int[]{gold,0xff9fcaff,sky,red,0xffb2fffa}[k];box(a[0],a[1],58,58,29,ink);ring(a[0],a[1],28,col,1);text(new String[]{"♦","+6","◉","♥","❄"}[k],a[0],a[1],27,col);}
 if(f.freeze>0)text("FROZEN   "+(int)ceil(f.freeze),640,166,20,sky);
 btn(f.rest<=0?"DASH":"Wait "+(int)ceil(f.rest)+"s",f.leftHand?290:990,632,150,80,f.rest<=0);
 }

 float[] target(boolean jar){double[] a=f.site();return jar?room.screen(1.93,3.51,5.13):room.screen(a[0]/100,a[2],a[1]/100);}
 void play(){extras();drawPad();
 box(174,54,312,74,22,ink);text("NIGHT "+(f.level+1),100,54,22,gold);
 for(int i=0;i<3;i++)text("♥",199+i*46,54,39,i<f.hearts?red:purple);
 box(640,54,337,74,22,ink);text(f.count+" / "+f.st.route.length()+"     "+(f.practice?"FREE":(int)ceil(f.left)+"s"),640,54,34,f.left<10?red:cream);
 text(""+f.points,956,54,34,gold);text("♦ "+f.runCash,1099,54,22,gold);btn("II",1221,58,83,73,false);
 String msg=f.to>0?f.notice:f.shield>0?f.reason:f.boost>0?"Flying high!":f.full?"Back to the jar!":f.bite>0?"Hold still…":f.t<1.65?f.st.name:f.t<3.25?f.hazard():f.wind()?"Headwind • dash!":"Hover on the red drop";
 text(msg,640,126,26,cream);
 float[] a=target(f.full);float x=a[0],y=a[1];
 if(f.shield<=0&&(f.full||f.slap<-.36)){
 ring(x,y,51,f.bite>0||f.full?gold:cream,f.bite>0?(float)f.bite:1);
 text(f.full?"DROP HERE":f.bite>0?"HOLD":"BITE",x,max(171,y-73),24,gold);
 if(!f.full&&f.bite==0){p.setColor(red);c.drawCircle(x,y+6,18,p);Path q=new Path();q.moveTo(x,y-26);q.lineTo(x-16,y);q.lineTo(x+16,y);q.close();c.drawPath(q,p);p.setColor(cream);c.drawCircle(x-7,y+5,4,p);}}
  if(f.shield<=0&&f.bite==0&&(f.full||f.slap<-.36)){
 double[] site=f.site();
 double h=f.full?3.51:site[2],gx=f.full?193:site[0],gz=f.full?513:site[1];
 float[] cursor=room.screen(f.x/100,h,f.z/100);
 float[] pos=room.screen(f.x/100,f.alt,f.z/100);
 if(hypot(cursor[0]-pos[0],cursor[1]-pos[1])>26&&f.dist(gx,gz)<280){
 p.setStrokeWidth(3);p.setColor(0x99fffbd1);c.drawLine(pos[0],pos[1],cursor[0],cursor[1],p);
 p.setColor(ink);c.drawCircle(cursor[0],cursor[1],9,p);p.setColor(sky);c.drawCircle(cursor[0],cursor[1],6,p);
 }}
 if(f.slap>0){a=room.screen(f.sx/100,4,f.sz/100);ring(a[0],a[1],80,red,(float)(f.slap/f.st.delay));text("DODGE!",a[0],a[1]-100,28,gold);}
 if(f.st.gas>0&&f.gasTimer<1)text("!",470,576,44,sky);
 btn(f.cool<=0?"↑ BOOST":"Wait "+(int)ceil(f.cool)+"s",f.leftHand?110:1170,632,169,90,f.cool<=0);}
 void panel(){
 c.drawColor(0xa0100829);box(640,360,740,510,42,ink);box(640,360,722,492,36,0xff432e68);
 boolean help=f.mode==HELP,pause=f.mode==PAUSE,lost=f.mode==LOSE,last=f.level==99;
 text(help?"HOW TO PLAY":pause?"PAUSED":lost?"GAME OVER":f.practice?"PRACTICE CLEAR":last?"100 NIGHTS CLEAR!":"NIGHT "+(f.level+1)+" CLEAR!",640,190,48,gold);
 if(help){text("Hover over the red drop to bite.",640,268,26,cream);text("Fly to the jar before the slipper hits.",640,324,26,cream);text("Use BOOST to clear fans and green spray.",640,380,25,sky);}
 else{text(lost?f.reason:f.mode==CLEAR&&!f.practice?f.st.name+"   +"+f.earned+" amber":f.st.name,640,263,31,cream);text("SCORE   "+f.points,640,324,36,gold);text(f.mode==CLEAR?"★★★".substring(0,f.hearts):f.count+" / "+f.st.route.length()+" drops",640,380,30,sky);}
 btn(help?"PLAY":pause?"RESUME":lost?"TRY AGAIN":last||f.practice?"LEVELS":"NEXT NIGHT",640,464,316,74,true);btn("MAIN MENU",640,558,254,57,false);if(pause)btn("CONTROLS",640,654,260,65,true);if(lost&&!f.revived&&f.money>=15)btn("REVIVE   15 AMBER",640,655,370,68,true);}

 float scale(){return min(getWidth()/1280f,getHeight()/720f);}
 @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);synchronized(f){
 long now=System.nanoTime();double dt=min(.065,(now-prev)*1e-9);prev=now;
 while(dt>0){double d=min(dt,.009);f.tick(d);dt-=d;}
 if(f.mode!=RUN)f.pad.stop();if(f.dirty)saveGame();if(sound!=null)sound.frame(f,muted,quiet);if(f.haptic&&(f.sfx==3||f.sfx==6||f.sfx==8))performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);f.sfx=0;
 room.camera();c=canvas;c.save();float k=scale();c.translate((getWidth()-1280*k)/2,(getHeight()-720*k)/2);c.scale(k,k);c.clipRect(0,0,1280,720);
 if(f.mode==HOME)menu();else if(f.mode==MAP)map();else if(f.mode==RUN)play();else if(f.mode==LAB)lab();else if(f.mode==OPTIONS)settings();else if(f.mode==HELP)guide();else if(f.mode==BOOK)book();else panel();
 c.restore();postInvalidateOnAnimation();}}
 boolean near(float x,float y,float a,float b,float w,float h){return abs(x-a)<=w/2+5&&abs(y-b)<=h/2+6;}
 @Override public boolean onTouchEvent(MotionEvent e){synchronized(f){
 int action=e.getActionMasked(),i=e.getActionIndex();Controls pad=f.pad;
 if(action==MotionEvent.ACTION_CANCEL){pad.stop();return true;}
 if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){pad.release(e.getPointerId(i));return true;}
 boolean down=action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN;
 float k=scale();if(k<=0)return true;
 if(!down){
 if(f.mode==RUN&&action==MotionEvent.ACTION_MOVE){
 for(int j=0;j<e.getPointerCount();j++){
 int id=e.getPointerId(j);
 pad.drag(id,(e.getX(j)-getWidth()/2f)/k+640,(e.getY(j)-getHeight()/2f)/k+360);
 }}
 return true;}
 if(action==MotionEvent.ACTION_DOWN) {pad.release(pad.moveId);pad.release(pad.lookId);}
 float x=(e.getX(i)-getWidth()/2f)/k+640,y=(e.getY(i)-getHeight()/2f)/k+360;
 if(down){
 if(!muted&&sound!=null&&f.mode!=RUN)sound.fx(0);
 if(f.mode==HOME){
 date();f.practice=false;
 if(near(x,y,274,441,282,85))f.start(f.opened);
 else if(near(x,y,489,441,89,85)){guidePage=0;f.mode=HELP;}
 else if(near(x,y,274,545,282,78)){f.mode=MAP;f.page=f.opened/10;}
 else if(near(x,y,531,545,194,78))f.mode=LAB;
 else if(near(x,y,531,646,194,72))f.mode=BOOK;
 else if(near(x,y,274,646,282,72))f.start(f.dailyIndex);
 else if(near(x,y,1110,58,188,73)){inGameOptions=false;f.mode=OPTIONS;}
 return true;}
 if(f.mode==MAP||f.mode>=HELP){
 if(near(x,y,1156,97,72,70)){if(f.mode==OPTIONS)closeOptions();else{f.mode=HOME;f.practice=false;}return true;}
 if(f.mode==MAP){
 if(near(x,y,144,103,80,67))f.page=(f.page+9)%10;
 else if(near(x,y,1009,103,80,67))f.page=(f.page+1)%10;
 else if(near(x,y,640,616,320,67))f.practice=!f.practice;
 else for(int j=0;j<10;j++)if(near(x,y,204+j%5*218,274+j/5*162,200,144)){f.start(f.page*10+j);break;}
 }else if(f.mode==LAB){
 for(int j=0;j<3;j++)if(near(x,y,303+j*337,388,218,60))f.buy(j);
 for(int j=0;j<f.skinCount();j++)if(near(x,y,224+j*208,554,177,68)){f.skin=j;f.dirty=true;}
 }else if(f.mode==OPTIONS){
 for(int j=0;j<4;j++)if(near(x,y,492,213+j*100,145,63)){
 if(j==0)quiet=!quiet;if(j==1)muted=!muted;if(j==2)f.haptic=!f.haptic;if(j==3)f.leftHand=!f.leftHand;f.dirty=true;}
 for(int j=0;j<2;j++)for(int side=-1;side<=1;side+=2)if(near(x,y,890+side*159,280+j*163,92,70)){
 if(j==0)f.pad.moveGain=max(50,min(150,f.pad.moveGain+side*10));
 else f.pad.lookGain=max(50,min(150,f.pad.lookGain+side*10));f.dirty=true;}
 if(near(x,y,770,608,182,70)){f.pad.moveGain=100;f.pad.lookGain=100;f.leftHand=false;f.dirty=true;}
 if(near(x,y,1013,608,211,70)){if(inGameOptions)closeOptions();else{guidePage=0;f.mode=HELP;}}
 }else if(f.mode==HELP){
 if(near(x,y,451,595,233,78)){f.practice=false;f.start(f.opened);}
 else if(near(x,y,824,595,247,78))guidePage=(guidePage+1)%4;}
 if(f.dirty)saveGame();return true;}
 if(f.mode!=RUN){
 if(f.mode==PAUSE&&near(x,y,640,654,260,65)){inGameOptions=true;f.mode=OPTIONS;return true;}
 if(near(x,y,640,558,254,57)){f.mode=HOME;f.practice=false;}
 else if(f.mode==LOSE&&near(x,y,640,655,370,68)){f.revive();if(f.dirty)saveGame();}
 else if(near(x,y,640,464,316,74)){
 if(f.mode==PAUSE)f.mode=RUN;else if(f.mode==LOSE)f.start(f.level);
 else if(f.practice||f.level==99){f.page=f.level/10;f.mode=MAP;}else f.start(f.level+1);}
 return true;}
 if(near(x,y,1221,58,90,80)){pad.stop();f.mode=PAUSE;return true;}
 if(near(x,y,397,54,112,66)&&(abs(pad.yaw)>.015||abs(pad.pitch-Controls.DEFAULT_PITCH)>.015)){pad.center();return true;}
 if(near(x,y,f.leftHand?110:1170,632,169,90)){f.lift();return true;}
 if(near(x,y,f.leftHand?290:990,632,150,80)){f.burst();return true;}
 pad.down(e.getPointerId(i),x,y);}
 return true;}}
 }
}

