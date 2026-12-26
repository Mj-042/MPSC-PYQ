package com.mj.mpscpyq;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.*;
import org.json.JSONObject;

public class MainActivity extends Activity{
 private WebView web;
 private static final String CHANNEL="achievements";
 private static final int REQ_NOTIFY=4101;

 public class Bridge{
  @JavascriptInterface public String notificationPermissionState(){
   if(Build.VERSION.SDK_INT<33)return "not_required";
   if(checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)return "granted";
   boolean asked=getSharedPreferences("quest",MODE_PRIVATE).getBoolean("notify_asked",false);
   return asked?"denied":"not_asked";
  }
  @JavascriptInterface public void requestNotificationPermission(){
   runOnUiThread(()->{
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
     getSharedPreferences("quest",MODE_PRIVATE).edit().putBoolean("notify_asked",true).apply();
     requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},REQ_NOTIFY);
    }else{
     notifyPermResult(true);
    }
   });
  }
  @JavascriptInterface public void notifyAchievement(String title,String body,String id){
   runOnUiThread(()->showNotification(title,body,id));
  }
  @JavascriptInterface public void haptic(String kind){
   runOnUiThread(()->{
    if(web==null)return;
    int type="success".equals(kind)?HapticFeedbackConstants.CONFIRM:HapticFeedbackConstants.KEYBOARD_TAP;
    web.performHapticFeedback(type,HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING);
   });
  }
  @JavascriptInterface public void openUrl(String url){
   runOnUiThread(()->{
    try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception ignored){}
   });
  }
  @JavascriptInterface public void shareText(String title,String text){
   runOnUiThread(()->{
    Intent i=new Intent(Intent.ACTION_SEND);
    i.setType("text/plain");
    i.putExtra(Intent.EXTRA_SUBJECT,title);
    i.putExtra(Intent.EXTRA_TEXT,text);
    try{startActivity(Intent.createChooser(i,title));}catch(Exception ignored){}
   });
  }
 }

 private void notifyPermResult(boolean granted){
  if(web!=null)web.evaluateJavascript("window.__onNotifyPerm&&window.__onNotifyPerm("+(granted?"true":"false")+")",null);
 }
 public void onRequestPermissionsResult(int req,String[] perms,int[] results){
  super.onRequestPermissionsResult(req,perms,results);
  if(req==REQ_NOTIFY){
   boolean ok=results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED;
   notifyPermResult(ok);
  }
 }
 private void ensureChannel(){
  if(Build.VERSION.SDK_INT<26)return;
  NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  if(nm==null||nm.getNotificationChannel(CHANNEL)!=null)return;
  NotificationChannel ch=new NotificationChannel(CHANNEL,"Achievements",NotificationManager.IMPORTANCE_DEFAULT);
  ch.setDescription("Alerts when you unlock an achievement in MPSC PYQ Sahyadri Quest");
  ch.enableLights(true);ch.setLightColor(Color.rgb(230,163,65));
  nm.createNotificationChannel(ch);
 }
 private void showNotification(String title,String body,String id){
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;
  ensureChannel();
  Intent open=new Intent(this,MainActivity.class);
  open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  int flags=PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0);
  PendingIntent pi=PendingIntent.getActivity(this,0,open,flags);
  Notification.Builder b=Build.VERSION.SDK_INT>=26
   ?new Notification.Builder(this,CHANNEL)
   :new Notification.Builder(this);
  b.setSmallIcon(R.drawable.ic_stat_quest)
   .setContentTitle(title)
   .setContentText(body)
   .setStyle(new Notification.BigTextStyle().bigText(body))
   .setContentIntent(pi)
   .setAutoCancel(true)
   .setColor(Color.rgb(140,9,2))
   .setCategory(Notification.CATEGORY_SOCIAL)
   .setVisibility(Notification.VISIBILITY_PUBLIC);
  NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  if(nm!=null)nm.notify(Math.abs((id==null?"ach":id).hashCode()%100000)+1000,b.build());
 }

 protected void onCreate(Bundle b){super.onCreate(b);
  ensureChannel();
  web=new WebView(this);web.setBackgroundColor(Color.rgb(255,248,236));web.setOverScrollMode(View.OVER_SCROLL_NEVER);
  WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);
  s.setAllowFileAccess(true);s.setAllowFileAccessFromFileURLs(true);s.setAllowUniversalAccessFromFileURLs(true);s.setAllowContentAccess(false);s.setCacheMode(WebSettings.LOAD_NO_CACHE);s.setDatabaseEnabled(false);s.setSaveFormData(false);s.setGeolocationEnabled(false);s.setMediaPlaybackRequiresUserGesture(false) /* v5.1.1: WebAudio sound effects (only when user enables them) must not be blocked by the media-gesture gate */;s.setSupportZoom(false);
  s.setLoadWithOverviewMode(true);s.setUseWideViewPort(true);s.setBuiltInZoomControls(false);s.setTextZoom(100);
  web.addJavascriptInterface(new Bridge(),"AndroidBridge");
  web.setWebViewClient(new WebViewClient());
  web.setWebChromeClient(new WebChromeClient());
  setContentView(web);
  if(b!=null)web.restoreState(b);else web.loadUrl("file:///android_asset/www/index.html");
 }
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);web.saveState(b);}
 public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
 protected void onPause(){super.onPause();if(web!=null){web.onPause();web.pauseTimers();}}
 protected void onResume(){super.onResume();if(web!=null){web.resumeTimers();web.onResume();}}
 protected void onDestroy(){if(web!=null){web.stopLoading();web.removeJavascriptInterface("AndroidBridge");web.setWebViewClient(null);web.setWebChromeClient(null);web.destroy();web=null;}super.onDestroy();}
}
