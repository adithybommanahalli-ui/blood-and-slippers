package com.bloodandslippers.nights3d;
import android.content.Context;
import android.media.*;
class Sound{
 SoundPool pool; MediaPlayer[] music=new MediaPlayer[2];int track=-1,fly;int[] ids=new int[14];boolean paused;
 Sound(Context ctx){
 pool=new SoundPool.Builder().setMaxStreams(7).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build()).build();
 int[] files={R.raw.tap,R.raw.open,R.raw.rush,R.raw.smack,R.raw.sip,R.raw.glass,R.raw.win,R.raw.spritz,R.raw.bonus,R.raw.guard,R.raw.lose,R.raw.flap,R.raw.wings};
 for(int j=0;j<files.length;j++)ids[j]=pool.load(ctx,files[j],1);
 for(int i=0;i<2;i++){MediaPlayer p=music[i]=MediaPlayer.create(ctx,i==0?R.raw.moon:R.raw.chase);if(p!=null)p.setLooping(true);}
 }
 void fx(int id){if(!paused)pool.play(ids[id],.74f,.74f,2,0,id==3||id==7?.89f+(float)Math.random()*.21f:1);}
 void frame(Flight f,boolean mute,boolean quiet){
 if(paused)return;
 int next=quiet||f.mode==Flight.PAUSE?-1:f.mode==Flight.RUN&&(f.boss()||f.level>=20&&f.level/10%2==1)?1:0;
 if(next!=track){if(track>=0&&music[track]!=null)music[track].pause();track=next;
 if(track>=0&&music[track]!=null){music[track].setVolume(.32f,.32f);music[track].start();}}
 if(!mute&&f.mode==Flight.RUN){
 if(fly==0)fly=pool.play(ids[12],.115f,.115f,1,-1,1);
 if(fly!=0){float x=(float)(f.x/1280);pool.setVolume(fly,.19f-.11f*x,.08f+.11f*x);pool.setRate(fly,f.boost>0?1.34f:f.bite>0?.79f:f.dist(f.tx,f.tz)>10?1.05f:.91f);}
 }else if(fly!=0){pool.stop(fly);fly=0;}
 if(!mute&&f.sfx!=0)fx(f.mode==Flight.LOSE?10:f.sfx);
 }
 void pause(){paused=true;pool.autoPause();if(track>=0&&music[track]!=null)music[track].pause();track=-1;}
 void resume(){paused=false;pool.autoResume();}
 void close(){pool.release();for(MediaPlayer p:music)if(p!=null)p.release();}
}
