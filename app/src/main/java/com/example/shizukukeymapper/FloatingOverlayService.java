package com.example.shizukukeymapper;
import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.os.*;import android.view.*;import android.widget.*;
public class FloatingOverlayService extends Service {
WindowManager wm;View floatBtn;int opacity=50,size=25,sens=10;
public void onCreate(){super.onCreate();startForeground(1,makeNotif());wm=(WindowManager)getSystemService(WINDOW_SERVICE);floatBtn=buildFloatBtn();
WindowManager.LayoutParams lp=new WindowManager.LayoutParams(120,120,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
lp.gravity=Gravity.TOP|Gravity.START;lp.x=20;lp.y=300;
floatBtn.setOnTouchListener(new View.OnTouchListener(){int ix,iy;float tx,ty;boolean moved;long t0;
public boolean onTouch(View v,MotionEvent e){switch(e.getAction()){
case MotionEvent.ACTION_DOWN:ix=lp.x;iy=lp.y;tx=e.getRawX();ty=e.getRawY();moved=false;t0=System.currentTimeMillis();return true;
case MotionEvent.ACTION_MOVE:lp.x=ix+(int)(e.getRawX()-tx);lp.y=iy+(int)(e.getRawY()-ty);if(Math.abs(lp.x-ix)>25||Math.abs(lp.y-iy)>25)moved=true;wm.updateViewLayout(floatBtn,lp);return true;
case MotionEvent.ACTION_UP:if(!moved&&System.currentTimeMillis()-t0<400){openMenu();}return true;}return false;}});
wm.addView(floatBtn,lp);}
Notification makeNotif(){String ch="ov";if(Build.VERSION.SDK_INT>=26){NotificationManager nm=getSystemService(NotificationManager.class);NotificationChannel c=new NotificationChannel(ch,"Overlay",NotificationManager.IMPORTANCE_LOW);nm.createNotificationChannel(c);}return new Notification.Builder(this,ch).setContentTitle("Shizuku Engine").setContentText("Đang chạy lớp phủ map phím").setSmallIcon(android.R.drawable.ic_menu_compass).build();}
View buildFloatBtn(){TextView tv=new TextView(this);tv.setText("⚙");tv.setTextColor(Color.WHITE);tv.setTextSize(22);tv.setGravity(Gravity.CENTER);GradientDrawable bg=new GradientDrawable();bg.setShape(GradientDrawable.OVAL);bg.setColor(Color.argb(opacity*255/100,25,118,210));bg.setStroke(2,Color.WHITE);tv.setBackground(bg);return tv;}
void openMenu(){LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(30,30,30,30);box.setBackgroundColor(0xCC222222);
String[] mains={"Tap","Xoay tự do","Tự động Tap","Joystick","Thả tap","Macro","FPS Look"};
for(String s:mains){TextView b=pillBtn(s,0xFF37474F);b.setOnClickListener(v->addNode(s));box.addView(b,marg(0,4,0,4));}
LinearLayout ctrl=row();TextView reset=pillBtn("Đặt lại",0xFF1976D2),cancel=pillBtn("Hủy",0xFFD32F2F),save=pillBtn("Lưu",0xFF388E3C);
reset.setOnClickListener(v->toast("Đặt lại"));cancel.setOnClickListener(v->toast("Hủy"));save.setOnClickListener(v->toast("Đã lưu"));
ctrl.addView(reset,wp());ctrl.addView(cancel,wp());ctrl.addView(save,wp());box.addView(ctrl);
box.addView(label("Độ mờ lớp phủ"));box.addView(numRow(50));box.addView(label("Kích thước lớp phủ"));box.addView(numRow(25));box.addView(label("Độ nhạy chuột"));box.addView(numRow(10));
box.addView(switchRow("CHẾ ĐỘ RANDOM",false));box.addView(switchRow("HIỆN FPS",false));box.addView(switchRow("HIỂN THỊ VỊ TRÍ CHẠM",false));
new AlertDialog.Builder(this,android.R.style.Theme_DeviceDefault_Dialog_NoActionBar).setView(box).show();}
void addNode(String type){TextView node=new TextView(this);node.setText(type.equals("Tap")?"T":type.equals("Joystick")?"J":"●");node.setTextColor(Color.WHITE);node.setTextSize(16);node.setGravity(Gravity.CENTER);
GradientDrawable bg=new GradientDrawable();bg.setShape(GradientDrawable.OVAL);bg.setColor(0xAAE91E63);bg.setStroke(2,Color.WHITE);node.setBackground(bg);
WindowManager.LayoutParams lp=new WindowManager.LayoutParams(140,140,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
lp.gravity=Gravity.TOP|Gravity.START;lp.x=400;lp.y=500;
node.setOnTouchListener(new View.OnTouchListener(){int ix,iy;float tx,ty;boolean moved;long t0;
public boolean onTouch(View v,MotionEvent e){switch(e.getAction()){
case MotionEvent.ACTION_DOWN:ix=lp.x;iy=lp.y;tx=e.getRawX();ty=e.getRawY();moved=false;t0=System.currentTimeMillis();return true;
case MotionEvent.ACTION_MOVE:lp.x=ix+(int)(e.getRawX()-tx);lp.y=iy+(int)(e.getRawY()-ty);if(Math.abs(lp.x-ix)>25||Math.abs(lp.y-iy)>25)moved=true;wm.updateViewLayout(node,lp);return true;
case MotionEvent.ACTION_UP:if(!moved&&System.currentTimeMillis()-t0<300)MainActivity.injectTap(lp.x+70,lp.y+70);return true;}return false;}});
wm.addView(node,lp);toast("Đã tạo nút "+type);}
TextView pillBtn(String t,int c){TextView tv=new TextView(this);tv.setText(t);tv.setTextColor(Color.WHITE);tv.setGravity(Gravity.CENTER);tv.setPadding(24,18,24,18);GradientDrawable d=new GradientDrawable();d.setCornerRadius(18);d.setColor(c);tv.setBackground(d);return tv;}
LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);return l;}
LinearLayout.LayoutParams wp(){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(0,-2,1);l.setMargins(6,6,6,6);return l;}
LinearLayout.LayoutParams marg(int a,int b,int c,int d){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.setMargins(a,b,c,d);return l;}
TextView label(String s){TextView tv=new TextView(this);tv.setText(s);tv.setTextColor(Color.WHITE);tv.setTextSize(14);tv.setPadding(0,12,0,4);return tv;}
View numRow(int val){LinearLayout r=row();EditText ed=new EditText(this);ed.setText(String.valueOf(val));ed.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);ed.setTextColor(Color.WHITE);r.addView(ed,wp());return r;}
LinearLayout switchRow(String s,boolean c){LinearLayout r=row();TextView t=label(s);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));Switch sw=new Switch(this);sw.setChecked(c);r.addView(sw);return r;}
void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
public IBinder onBind(Intent i){return null;}
public void onDestroy(){super.onDestroy();if(wm!=null&&floatBtn!=null)wm.removeView(floatBtn);}
}
