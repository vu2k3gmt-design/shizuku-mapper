package com.example.shizukukeymapper;
import android.Manifest;import android.app.Activity;import android.content.*;import android.content.pm.PackageManager;import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;import rikka.shizuku.Shizuku;import java.util.*;
public class MainActivity extends Activity {
static IRemoteService shizukuService; TextView pillOverlay,pillNotif,pillPin,pillShizuku,tabGame,tabConfig,tabDisplay,tabSettings; FrameLayout content; int cursorSize=70; int currentTab=3;
ServiceConnection conn=new ServiceConnection(){
public void onServiceConnected(ComponentName n,IBinder b){shizukuService=IRemoteService.Stub.asInterface(b);ui(()->{toast("Shizuku: ĐÃ KẾT NỐI");refresh();});}
public void onServiceDisconnected(ComponentName n){shizukuService=null;ui(()->refresh());}};
Shizuku.OnRequestPermissionResultListener pl=(c,r)->{if(r==PackageManager.PERMISSION_GRANTED)bind();refresh();};
protected void onCreate(Bundle b){super.onCreate(b);Shizuku.addRequestPermissionResultListener(pl);
LinearLayout root=col();root.setBackgroundColor(0xFFF5F5F7);root.setPadding(28,36,28,0);
LinearLayout hd=row();TextView logo=tv("⚙️",26,Color.BLACK,true);logo.setGravity(Gravity.CENTER);logo.setBackground(shape(Color.WHITE,50,0xFFDDDDDD));hd.addView(logo,lp(90,90));hd.addView(tv("SHIZUKU ENGINE",20,Color.BLACK,true),w1());hd.addView(tv("☰",24,0xFF222222,true));root.addView(hd);
LinearLayout card=row();card.setBackground(shape(Color.WHITE,28,0xFFE0E0E0));card.setPadding(24,20,24,20);
LinearLayout lc=col();lc.addView(tv("Bản quyền",12,0xFF666666,false));lc.addView(tv("Đã kích hoạt",14,0xFF4CAF50,true));lc.addView(pill("⌨️ + 🖱️ Không kết nối",0xFF9E9E9E));card.addView(lc,w1());
LinearLayout rc=col();rc.addView(tv("Quyền",12,0xFF666666,false));LinearLayout r1=row(),r2=row();
pillOverlay=pill("LỚP PHỦ",0xFF9E9E9E);pillNotif=pill("THÔNG BÁO",0xFF9E9E9E);r1.addView(pillOverlay,wp());r1.addView(pillNotif,wp());
pillPin=pill("PIN",0xFF9E9E9E);pillShizuku=pill("SHIZUKU",0xFF9E9E9E);r2.addView(pillPin,wp());r2.addView(pillShizuku,wp());
rc.addView(r1);rc.addView(r2);card.addView(rc,w1());root.addView(card);
pillOverlay.setOnClickListener(v->{if(!Settings.canDrawOverlays(this))startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));else{startService(new Intent(this,OverlayService.class));toast("Đã bật con trỏ nổi!");}});
pillNotif.setOnClickListener(v->{if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);else toast("Thông báo OK");});
pillPin.setOnClickListener(v->toast("PIN đang phát triển"));pillShizuku.setOnClickListener(v->check());
LinearLayout tb=row();tb.setPadding(0,28,0,16);
tabGame=tv("🎮 Game",14,0x77777777,true);tabConfig=tv("⇄ Cấu hình",14,0x77777777,true);tabDisplay=tv("⛶ Hiển thị",14,0x77777777,true);tabSettings=tv("⚙ Cài đặt",14,0x77777777,true);
tb.addView(tabGame,wp());tb.addView(tabConfig,wp());tb.addView(tabDisplay,wp());tb.addView(tabSettings,wp());root.addView(tb);
tabGame.setOnClickListener(v->tab(0));tabConfig.setOnClickListener(v->tab(1));tabDisplay.setOnClickListener(v->tab(2));tabSettings.setOnClickListener(v->tab(3));
ScrollView sc=new ScrollView(this);sc.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));content=new FrameLayout(this);sc.addView(content);root.addView(sc);
setContentView(root);tab(3);if(Shizuku.pingBinder())check();refresh();}
void tab(int i){currentTab=i;tabGame.setTextColor(i==0?0xFF000000:0xFF777777);tabConfig.setTextColor(i==1?0xFF000000:0xFF777777);tabDisplay.setTextColor(i==2?0xFF000000:0xFF777777);tabSettings.setTextColor(i==3?0xFF000000:0xFF777777);content.removeAllViews();if(i==3)content.addView(settingsView());else content.addView(listView(i));}
View listView(int i){LinearLayout b=col();b.setPadding(0,12,0,24);LinearLayout t=row();t.addView(tv(i==0?"Game":i==1?"Cấu hình":"Hiển thị",18,Color.BLACK,true),w1());TextView add=pill("+ Thêm Game",0xFF757575);add.setOnClickListener(v->showAppPicker());t.addView(add);b.addView(t);
List<String> pkgs=getSavedGames();if(pkgs.isEmpty()){TextView e=tv("Chưa có game nào ở đây",15,0xFF777777,false);e.setGravity(Gravity.CENTER);e.setLayoutParams(new LinearLayout.LayoutParams(-1,700));b.addView(e);}else{SharedPreferences sp=getSharedPreferences("games",MODE_PRIVATE);for(String pkg:pkgs){String name=sp.getString(pkg,pkg);TextView it=tv("🎮 "+name+"\n"+pkg,15,Color.BLACK,false);it.setPadding(24,24,24,24);it.setBackground(shape(Color.WHITE,16,0xFFE0E0E0));LinearLayout.LayoutParams ll=new LinearLayout.LayoutParams(-1,-2);ll.setMargins(0,0,0,12);it.setLayoutParams(ll);b.addView(it);}}return b;}
void showAppPicker(){Intent i=new Intent(Intent.ACTION_MAIN,null);i.addCategory(Intent.CATEGORY_LAUNCHER);PackageManager pm=getPackageManager();List<android.content.pm.ResolveInfo> apps=pm.queryIntentActivities(i,0);List<String> names=new ArrayList<>();List<String> pkgs=new ArrayList<>();for(android.content.pm.ResolveInfo r:apps){names.add(r.loadLabel(pm).toString());pkgs.add(r.activityInfo.packageName);}new android.app.AlertDialog.Builder(this).setTitle("Chọn Game / Ứng dụng").setItems(names.toArray(new String[0]),(d,w)->{saveGame(pkgs.get(w),names.get(w));toast("Đã thêm: "+names.get(w));tab(currentTab);}).show();}
View settingsView(){LinearLayout b=col();b.setPadding(0,12,0,40);b.addView(tv("Cài đặt",18,Color.BLACK,true));b.addView(tv("Giao diện",16,Color.BLACK,true));b.addView(radios("Theo hệ thống","Tối","Sáng"));b.addView(div());b.addView(tv("Hướng màn hình",16,Color.BLACK,true));b.addView(radios("Theo hệ thống","Dọc","Ngang"));b.addView(div());b.addView(tv("Ngôn ngữ",16,Color.BLACK,true));b.addView(radios("Theo hệ thống","Tiếng Việt","English"));b.addView(radios("Português","Indonesia","Español"));b.addView(div());b.addView(tv("Con trỏ",16,Color.BLACK,true));LinearLayout cr=row();TextView mi=pill("-",0xFF616161),pl=pill("+",0xFF616161),sz=tv("Kích thước con trỏ: "+cursorSize+" px",15,Color.BLACK,false);mi.setOnClickListener(v->{if(cursorSize>30)cursorSize-=10;sz.setText("Kích thước con trỏ: "+cursorSize+" px");});pl.setOnClickListener(v->{cursorSize+=10;sz.setText("Kích thước con trỏ: "+cursorSize+" px");});cr.addView(mi,lp(100,80));cr.addView(pl,lp(100,80));cr.addView(sz);b.addView(cr);b.addView(div());b.addView(sw("Chế độ hiệu năng",false));b.addView(div());b.addView(sw("Stream mode",false));b.addView(div());b.addView(sw("Tương thích cảm ứng",true));b.addView(div());b.addView(sw("Chế độ debug",false));b.addView(tv("Nếu gặp lỗi hãy bật debug và gửi log.",13,0xFF333333,false));return b;}
View radios(String... s){RadioGroup g=new RadioGroup(this);g.setOrientation(RadioGroup.HORIZONTAL);for(int i=0;i<s.length;i++){RadioButton r=new RadioButton(this);r.setText(s[i]);r.setTextColor(Color.BLACK);r.setChecked(i==0);g.addView(r);}return g;}
LinearLayout sw(String t,boolean c){LinearLayout r=row();r.setPadding(0,18,0,18);r.addView(tv(t,16,Color.BLACK,true),w1());Switch s=new Switch(this);s.setChecked(c);r.addView(s);return r;}
View div(){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(-1,2));v.setBackgroundColor(0xFFE0E0E0);return v;}
void saveGame(String pkg,String name){getSharedPreferences("games",MODE_PRIVATE).edit().putString(pkg,name).apply();}
List<String> getSavedGames(){return new ArrayList<>(getSharedPreferences("games",MODE_PRIVATE).getAll().keySet());}
void refresh(){setP(pillOverlay,Settings.canDrawOverlays(this));setP(pillNotif,Build.VERSION.SDK_INT<33||checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==0);setP(pillShizuku,Shizuku.pingBinder()&&Shizuku.checkSelfPermission()==0);}
void setP(TextView p,boolean ok){((GradientDrawable)p.getBackground()).setColor(ok?0xFF4CAF50:0xFF9E9E9E);}
void check(){if(!Shizuku.pingBinder()){toast("Shizuku chưa chạy!");return;}if(Shizuku.checkSelfPermission()==0)bind();else Shizuku.requestPermission(1);}
void bind(){ComponentName c=new ComponentName(this,ShizukuInjectService.class);Shizuku.bindUserService(new Shizuku.UserServiceArgs(c).daemon(false).processNameSuffix("shizuku_service").debuggable(false).version(1),conn);}
void ui(Runnable r){runOnUiThread(r);}void toast(String m){Toast.makeText(this,m,Toast.LENGTH_SHORT).show();}
LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
TextView tv(String s,int sz,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(sz);t.setTextColor(c);if(b)t.setTypeface(Typeface.DEFAULT_BOLD);return t;}
TextView pill(String s,int bg){TextView t=tv(s,12,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setPadding(20,14,20,14);t.setBackground(shape(bg,50,0));return t;}
GradientDrawable shape(int c,int r,int st){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);if(st!=0)d.setStroke(2,st);return d;}
LinearLayout.LayoutParams w1(){return new LinearLayout.LayoutParams(0,-2,1);}LinearLayout.LayoutParams wp(){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(0,-2,1);l.setMargins(6,6,6,6);return l;}LinearLayout.LayoutParams lp(int w,int h){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(w,h);l.setMargins(0,0,16,0);return l;}
public static void injectTap(float x,float y){if(shizukuService!=null){try{shizukuService.injectTouch(2,x,y);}catch(Exception e){e.printStackTrace();}}}
protected void onResume(){super.onResume();refresh();}protected void onDestroy(){Shizuku.removeRequestPermissionResultListener(pl);super.onDestroy();}
}
