package com.example.shizukukeymapper;
import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.os.*;import android.view.*;import android.widget.*;
public class FloatingOverlayService extends Service {
WindowManager wm;View floatBtn;LinearLayout expMenu;boolean expanded=false;AlertDialog dlg;
int opacity=50,overlaySize=25,sens=10,lineThick=3,lineLen=10,outline=20,lineGap=5;boolean random=false,showFps=false,showTouch=false;String currentMode="Tap";
public void onCreate(){super.onCreate();startForeground(1,makeNotif());wm=(WindowManager)getSystemService(WINDOW_SERVICE);
floatBtn=buildFloatBtn();WindowManager.LayoutParams lp=new WindowManager.LayoutParams(120,120,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
lp.gravity=Gravity.TOP|Gravity.START;lp.x=20;lp.y=300;
floatBtn.setOnTouchListener(new View.OnTouchListener(){int ix,iy;float tx,ty;boolean moved;long t0;
public boolean onTouch(View v,MotionEvent e){switch(e.getAction()){
case MotionEvent.ACTION_DOWN:ix=lp.x;iy=lp.y;tx=e.getRawX();ty=e.getRawY();moved=false;t0=System.currentTimeMillis();return true;
case MotionEvent.ACTION_MOVE:lp.x=ix+(int)(e.getRawX()-tx);lp.y=iy+(int)(e.getRawY()-ty);if(Math.abs(lp.x-ix)>25||Math.abs(lp.y-iy)>25)moved=true;wm.updateViewLayout(floatBtn,lp);return true;
case MotionEvent.ACTION_UP:if(!moved&&System.currentTimeMillis()-t0<400)toggleExpand();return true;}return false;}});
wm.addView(floatBtn,lp);}
Notification makeNotif(){String ch="ov";if(Build.VERSION.SDK_INT>=26){NotificationManager nm=getSystemService(NotificationManager.class);NotificationChannel c=new NotificationChannel(ch,"Overlay",NotificationManager.IMPORTANCE_LOW);nm.createNotificationChannel(c);}return new Notification.Builder(this,ch).setContentTitle("Shizuku Engine").setContentText("Lớp phủ map phím đang chạy").setSmallIcon(android.R.drawable.ic_menu_compass).build();}
View buildFloatBtn(){TextView tv=new TextView(this);tv.setText("⚙");tv.setTextColor(Color.WHITE);tv.setTextSize(22);tv.setGravity(Gravity.CENTER);GradientDrawable bg=new GradientDrawable();bg.setShape(GradientDrawable.OVAL);bg.setColor(Color.argb(opacity*255/100,25,118,210));bg.setStroke(2,Color.WHITE);tv.setBackground(bg);return tv;}
void toggleExpand(){if(expanded){removeExp();return;}expMenu=row();expMenu.setPadding(12,12,12,12);
TextView edit=pill("Sửa",0xFF455A64),set=pill("Cài đặt",0xFF455A64),center=pill("Tâm",0xFF455A64);
edit.setOnClickListener(v->{removeExp();showMappingDialog();});
set.setOnClickListener(v->{removeExp();showOverlaySettings();});
center.setOnClickListener(v->{removeExp();showDrawSettings();});
expMenu.addView(edit);expMenu.addView(set);expMenu.addView(center);
WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
lp.gravity=Gravity.TOP|Gravity.START;lp.x=150;lp.y=300;wm.addView(expMenu,lp);expanded=true;}
void removeExp(){if(expMenu!=null){try{wm.removeView(expMenu);}catch(Exception e){}expMenu=null;expanded=false;}}
void showMappingDialog(){LinearLayout box=col(0xCC333333);Spinner sp=new Spinner(this);ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"mapping"});sp.setAdapter(ad);box.addView(sp);
String[] modes={"Tap","Xoay tự do","Tự động Tap","Joystick","Thả tap","Macro","FPS Look"};
for(int r=0;r<3;r++){LinearLayout rr=row();for(int c=0;c<3;c++){int idx=r*3+c;if(idx<modes.length){String m=modes[idx];TextView b=pill(m,0xFF455A64);b.setOnClickListener(v->{currentMode=m;addNode(m);});rr.addView(b,wp());}}box.addView(rr);}
LinearLayout br=row();TextView reset=pill("Đặt lại",0xFF1976D2),cancel=pill("Hủy",0xFFD32F2F),save=pill("Lưu",0xFF388E3C);
reset.setOnClickListener(v->{currentMode="Tap";toast("Đã đặt lại");});cancel.setOnClickListener(v->dismiss());save.setOnClickListener(v->{toast("Đã lưu: "+currentMode);dismiss();});
br.addView(reset,wp());br.addView(cancel,wp());br.addView(save,wp());box.addView(br);showBox(box);}
void showOverlaySettings(){LinearLayout box=col(0xCC333333);
box.addView(numSetting("Độ mờ lớp phủ",opacity));box.addView(numSetting("Kích thước lớp phủ",overlaySize));box.addView(numSetting("Độ nhạy chuột",sens));
LinearLayout mRow=row();mRow.addView(tv("Đổi mapping",Color.WHITE),w1());mRow.addView(et("none",110));mRow.addView(pill("×",0xFF5D4037));box.addView(mRow);
LinearLayout hRow=row();hRow.addView(tv("Ẩn lớp phủ",Color.WHITE),w1());hRow.addView(et("none",110));hRow.addView(pill("×",0xFF5D4037));box.addView(hRow);
box.addView(switchRow("CHẾ ĐỘ RANDOM",random));box.addView(switchRow("HIỆN FPS",showFps));box.addView(switchRow("HIỂN THỊ VỊ TRÍ CHẠM",showTouch));
TextView save=pill("Lưu",0xFF388E3C);save.setOnClickListener(v->{toast("Đã lưu cài đặt lớp phủ");dismiss();});box.addView(save);showBox(box);}
void showDrawSettings(){LinearLayout box=col(0xCC333333);
LinearLayout r1=row();r1.addView(tv("Dot",Color.WHITE));r1.addView(new Switch(this));r1.addView(tv("Line",Color.WHITE));r1.addView(new Switch(this));r1.addView(tv("Outline",Color.WHITE));r1.addView(new Switch(this));box.addView(r1);
box.addView(numSetting("Độ dày",lineThick));box.addView(numSetting("Độ dài line",lineLen));box.addView(numSetting("Cỡ Outline",outline));box.addView(numSetting("Cách Line",lineGap));
LinearLayout cRow=row();cRow.addView(tv("Vị trí tùy chỉnh",Color.WHITE),w1());cRow.addView(new Switch(this));box.addView(cRow);
LinearLayout br=row();TextView color=pill("■",0xFFFF0000),save=pill("Lưu",0xFF388E3C);save.setOnClickListener(v->{toast("Đã lưu kiểu vẽ");dismiss();});br.addView(color,wp());br.addView(save,wp());box.addView(br);showBox(box);}
void addNode(String type){TextView node=new TextView(this);node.setText(type.startsWith("Tap")?"T":type.equals("Joystick")?"J":"●");node.setTextColor(Color.WHITE);node.setTextSize(16);node.setGravity(Gravity.CENTER);
GradientDrawable bg=new GradientDrawable();bg.setShape(GradientDrawable.OVAL);bg.setColor(0xAAE91E63);bg.setStroke(2,Color.WHITE);node.setBackground(bg);
WindowManager.LayoutParams lp=new WindowManager.LayoutParams(140,140,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
lp.gravity=Gravity.TOP|Gravity.START;lp.x=400;lp.y=500;
node.setOnTouchListener(new View.OnTouchListener(){int ix,iy;float tx,ty;boolean moved;long t0;
public boolean onTouch(View v,MotionEvent e){switch(e.getAction()){
case MotionEvent.ACTION_DOWN:ix=lp.x;iy=lp.y;tx=e.getRawX();ty=e.getRawY();moved=false;t0=System.currentTimeMillis();return true;
case MotionEvent.ACTION_MOVE:lp.x=ix+(int)(e.getRawX()-tx);lp.y=iy+(int)(e.getRawY()-ty);if(Math.abs(lp.x-ix)>25||Math.abs(lp.y-iy)>25)moved=true;wm.updateViewLayout(node,lp);return true;
case MotionEvent.ACTION_UP:if(!moved&&System.currentTimeMillis()-t0<300)MainActivity.injectTap(lp.x+70,lp.y+70);return true;}return false;}});
wm.addView(node,lp);toast("Đã tạo: "+type);}
void showBox(View v){dismiss();AlertDialog.Builder b=new AlertDialog.Builder(this,android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);b.setView(v);dlg=b.create();dlg.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);dlg.show();}
void dismiss(){if(dlg!=null&&dlg.isShowing()){dlg.dismiss();dlg=null;}}
TextView pill(String t,int c){TextView tv=new TextView(this);tv.setText(t);tv.setTextColor(Color.WHITE);tv.setGravity(Gravity.CENTER);tv.setPadding(22,16,22,16);GradientDrawable d=new GradientDrawable();d.setCornerRadius(16);d.setColor(c);tv.setBackground(d);return tv;}
LinearLayout col(int bg){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(28,28,28,28);l.setBackgroundColor(bg);return l;}
LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
LinearLayout.LayoutParams wp(){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(0,-2,1);l.setMargins(5,5,5,5);return l;}
LinearLayout.LayoutParams w1(){return new LinearLayout.LayoutParams(0,-2,1);}
TextView tv(String s,int c){TextView t=new TextView(this);t.setText(s);t.setTextColor(c);t.setTextSize(14);return t;}
EditText et(String s,int w){EditText e=new EditText(this);e.setText(s);e.setTextColor(Color.WHITE);e.setLayoutParams(new LinearLayout.LayoutParams(w,-2));return e;}
View numSetting(String name,int val){LinearLayout r=row();r.addView(tv(name,Color.WHITE),w1());r.addView(et(String.valueOf(val),120));return r;}
LinearLayout switchRow(String s,boolean c){LinearLayout r=row();r.addView(tv(s,Color.WHITE),w1());Switch sw=new Switch(this);sw.setChecked(c);r.addView(sw);return r;}
void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
public IBinder onBind(Intent i){return null;}
public void onDestroy(){super.onDestroy();dismiss();removeExp();if(wm!=null&&floatBtn!=null)wm.removeView(floatBtn);}
}
