package com.bloodandslippers.nights3d;
import android.opengl.*;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.*;
import java.nio.*;
import java.util.*;
import javax.microedition.khronos.opengles.GL10;
import javax.microedition.khronos.egl.EGLConfig;
import static android.opengl.GLES20.*;
import static android.opengl.Matrix.*;
import static java.lang.Math.*;

class Room implements GLSurfaceView.Renderer {
 final Flight f; final AssetManager files;
 int program,uniVP,uniM,alpha,tex,useTex,hue,coat;
 float[] vp=new float[16],m=new float[16],parent=new float[16],view=new float[16],proj=new float[16],tmp=new float[4],out=new float[4];
 Map<String,int[]> models=new HashMap<>();
 Room(Flight f,AssetManager a){this.f=f;files=a;}
 static String vs="uniform mat4 VP,M;attribute vec3 p,n;attribute vec4 color;attribute vec2 uv;varying mediump vec2 v;varying mediump vec3 light;uniform vec3 tint;uniform vec3 suit;"+
 "void main(){vec4 w=M*vec4(p,1.);gl_Position=VP*w;v=uv;vec3 N=normalize(mat3(M)*n);"+
 "float a=max(0.,dot(N,normalize(vec3(-.6,1.,.6))));float b=max(0.,dot(N,normalize(vec3(.4,.7,-1.))));"+
 "vec3 l=vec3(.52,.46,.62)+a*vec3(.59,.52,.4)+b*vec3(.27,.46,.64)*tint;"+
 "l+=vec3(.8,.34,.08)*max(0.,1.-distance(w.xyz,vec3(.34,3.7,2.3))*.24);"+
 "light=(color.r>color.g*1.6 && color.r>.65 ? mix(color.rgb,suit,suit.r>0.?1.:0.):color.rgb)*mix(l,vec3(1.),color.a);}";
 static String fs="precision mediump float;varying mediump vec2 v;varying mediump vec3 light;uniform sampler2D pic;uniform float opacity,paint;void main(){vec3 c=light;if(paint>.5)c=texture2D(pic,v).rgb;gl_FragColor=vec4(c,opacity);}";
 int shader(int type,String code){int s=glCreateShader(type);glShaderSource(s,code);glCompileShader(s);int[] ok={0};glGetShaderiv(s,GL_COMPILE_STATUS,ok,0);if(ok[0]==0)throw new RuntimeException(glGetShaderInfoLog(s));return s;}
 void load(String name)throws IOException{
 int[] a=new int[4];models.put(name,a);
 try(InputStream in=files.open(name+".mesh",AssetManager.ACCESS_STREAMING)){
 ByteBuffer b=ByteBuffer.allocateDirect(in.available()).order(ByteOrder.LITTLE_ENDIAN);
 byte[] chunk=new byte[32768];int r;while((r=in.read(chunk))>0)b.put(chunk,0,r);
 b.flip();int len=b.getInt();glGenBuffers(2,a,0);
 glBindBuffer(GL_ARRAY_BUFFER,a[0]);glBufferData(GL_ARRAY_BUFFER,len,b,GL_STATIC_DRAW);b.position(4+len);
 a[2]=b.remaining()/2;glBindBuffer(GL_ELEMENT_ARRAY_BUFFER,a[1]);glBufferData(GL_ELEMENT_ARRAY_BUFFER,b.remaining(),b,GL_STATIC_DRAW);}
 if(name.equals("sky")||name.equals("clock"))try(InputStream in=files.open(name+".png")){
 Bitmap bit=BitmapFactory.decodeStream(in);glGenTextures(1,a,3);glBindTexture(GL_TEXTURE_2D,a[3]);
 for(int d:new int[]{GL_TEXTURE_WRAP_S,GL_TEXTURE_WRAP_T})glTexParameteri(GL_TEXTURE_2D,d,GL_CLAMP_TO_EDGE);
 glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
 GLUtils.texImage2D(GL_TEXTURE_2D,0,bit,0);bit.recycle();}
 }
 public void onSurfaceCreated(GL10 gl,EGLConfig cfg){
 program=glCreateProgram();glAttachShader(program,shader(GL_VERTEX_SHADER,vs));glAttachShader(program,shader(GL_FRAGMENT_SHADER,fs));
 String[] attrs={"p","n","color","uv"};for(int i=0;i<4;i++){glBindAttribLocation(program,i,attrs[i]);glEnableVertexAttribArray(i);}
 glLinkProgram(program);int[] ok={0};glGetProgramiv(program,GL_LINK_STATUS,ok,0);if(ok[0]==0)throw new RuntimeException(glGetProgramInfoLog(program));glUseProgram(program);
 uniVP=glGetUniformLocation(program,"VP");uniM=glGetUniformLocation(program,"M");alpha=glGetUniformLocation(program,"opacity");useTex=glGetUniformLocation(program,"paint");coat=glGetUniformLocation(program,"suit");hue=glGetUniformLocation(program,"tint");
 try{for(String k:"spider wasp drone room room2 sky clock glass asleep alert juice spray turbine rotor cloud flip insect wingL wingR".split(" "))load(k);}catch(IOException e){throw new RuntimeException(e);}
 glEnable(GL_DEPTH_TEST);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);glClearColor(.055f,.042f,.128f,1);}
 public void onSurfaceChanged(GL10 gl,int w,int h){int width=min(w,h*16/9),height=min(h,w*9/16);glViewport((w-width)/2,(h-height)/2,width,height);}
 void draw(String key){
 int[] a=models.get(key);glBindBuffer(GL_ARRAY_BUFFER,a[0]);glBindBuffer(GL_ELEMENT_ARRAY_BUFFER,a[1]);
 glVertexAttribPointer(0,3,GL_FLOAT,false,48,0);glVertexAttribPointer(1,3,GL_FLOAT,false,48,12);glVertexAttribPointer(2,4,GL_FLOAT,false,48,24);glVertexAttribPointer(3,2,GL_FLOAT,false,48,40);
 if(a[3]!=0)glBindTexture(GL_TEXTURE_2D,a[3]);glUniform1f(useTex,a[3]!=0?1:0);
 glUniformMatrix4fv(uniM,1,false,m,0);glDrawElements(GL_TRIANGLES,a[2],GL_UNSIGNED_SHORT,0);
 }
 void at(double x,double y,double z,double size){setIdentityM(m,0);translateM(m,0,(float)x,(float)y,(float)z);float s=(float)size;scaleM(m,0,s,s,s);}
 void rot(double r,int x,int y,int z){rotateM(m,0,(float)toDegrees(r),x,y,z);}
 boolean title(){return f.mode==Flight.HOME||f.mode==Flight.MAP||f.mode>=Flight.HELP;}
 void camera(){
 perspectiveM(proj,0,33,16f/9,.15f,65);
 if(title())setLookAtM(view,0,5.6f+.74f*(float)sin(f.clock*.32),7.52f,16.78f,6.57f,3.88f,3.72f,0,1,0);
 else{
 Controls pad=f.pad;double radius=pad.distance(),flat=radius*cos(pad.pitch);
 setLookAtM(view,0,(float)(6.4+flat*sin(pad.yaw)),(float)(3.24+radius*sin(pad.pitch)),(float)(3.25+flat*cos(pad.yaw)),6.4f,3.24f,3.25f,0,1,0);
 }
 multiplyMM(vp,0,proj,0,view,0);}
 float[] screen(double x,double y,double z){
 tmp[0]=(float)x;tmp[1]=(float)y;tmp[2]=(float)z;tmp[3]=1;multiplyMV(out,0,vp,0,tmp,0);
 return new float[]{640*(1+out[0]/out[3]),360*(1-out[1]/out[3])};}
 void fan(double x,double z,double s,double w){at(x,3.85,z,s);draw("turbine");rot(w,0,1,0);draw("rotor");}
 public void onDrawFrame(GL10 gl){synchronized(f){
 glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);camera();glUniformMatrix4fv(uniVP,1,false,vp,0);
 int j=title()?0:(f.level/5)%4;glUniform3f(hue,j==1?1.65f:1,j==2?1.55f:1,j==3?.25f:1);
 glUniform1f(alpha,1);at(0,0,0,1);draw("room");draw("room2");draw("sky");draw("clock");draw(!title()&&f.slap>-.33?"alert":"asleep");
 double fill=title()?.46:.08+1.13*f.count/f.st.route.length();
 at(1.93,2.13+fill*.49,5.13,1);scaleM(m,0,1,(float)fill,1);draw("juice");
 if(!title()){
 fan(5.2,f.fan()/100,1,f.t*(4.5+min(21,f.level)*.24));if(f.st.twin>0)fan(7.32,f.twin()/100,.685,-9*f.t);
 if(f.st.gas>0){at(3.8,1.73,7.24,1);draw("spray");}
 for(double a:f.clouds)if(a>=0){at(f.gx(a)/100,3.85,f.gz(a)/100,.9+.11*sin(f.t*9));rot(f.t*2,0,1,0);draw("cloud");}
 if(f.spider()){at(f.spiderX/100,3.94,f.spiderZ/100,1);rot(.18*sin(f.t*5),0,1,0);draw("spider");}
 if(f.wasp()){at(f.waspX/100,4.02+.11*sin(f.t*12),f.waspZ/100,1);rot(atan2(f.x-f.waspX,f.z-f.waspZ),0,1,0);rot(.16*sin(f.t*14),0,0,1);draw("wasp");}
 if(f.drone()){at(10.04+.82*sin(f.t*1.5),4.41,1.59+.23*cos(f.t),.89);rot(f.t*1.65,0,1,0);draw("drone");}
 if(f.slap>-.35){double k=max(0,f.slap/f.st.delay);at(f.sx/100+4*k*k,4+13*k*k,f.sz/100+2*k,max(.02,1+min(0,f.slap+.14)*4.5));rot(-k*1.3,1,0,0);rot(-.46,0,1,0);rot(k*2,0,0,1);draw("flip");}}
 if(title()||f.shield<=0||(int)(f.shield*12)%3!=1){
 if(title()){at(8.34,6.02+.085*sin(3*f.clock),6.94,.7);rot(.34+.085*sin(f.clock*1.7),0,1,0);rot(-.11,0,0,1);}
 else{at(f.x/100,f.alt+.044*sin(f.t*10),f.z/100,.391);rot(f.heading,0,1,0);rot(f.bite>.04?.93:-.125,1,0,0);}
 switch(f.skin){case 1:glUniform3f(coat,.08f,.94f,.84f);break;case 2:glUniform3f(coat,1,.73f,.14f);break;case 3:glUniform3f(coat,.72f,.39f,1);break;case 4:glUniform3f(coat,.99f,.41f,.68f);break;}draw("insect");glUniform3f(coat,0,0,0);System.arraycopy(m,0,parent,0,16);
 for(int i=-1;i<=1;i+=2){System.arraycopy(parent,0,m,0,16);translateM(m,0,.225f*i,.26f,-.235f);rot(i*(.58+.36*sin(f.clock*(title()?16:39))),0,0,1);draw(i<0?"wingL":"wingR");}}
 at(0,0,0,1);glEnable(GL_BLEND);glDepthMask(false);glUniform1f(alpha,.26f);draw("glass");glDepthMask(true);glDisable(GL_BLEND);
 }}
}

