package com.nepoli.callshow;
import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import android.graphics.Typeface;
import java.io.*;

public class MainActivity extends Activity {
 private static final String HOST="nepoli-card-game.onrender.com", ONLINE="https://"+HOST+"/", LOCAL="https://appassets.androidplatform.net/offline.html";
 private WebView web; private PermissionRequest pending; private boolean online; private FrameLayout root;
 @Override public void onCreate(Bundle b){super.onCreate(b);home();}
 private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private void immersive(){getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);}
 @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)immersive();}
 private void home(){if(pending!=null){pending.deny();pending=null;}if(web!=null){web.stopLoading();web.destroy();web=null;}online=false;root=new FrameLayout(this);root.setBackgroundColor(Color.rgb(16,25,24));ScrollView sc=new ScrollView(this);sc.setFillViewport(true);LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setGravity(Gravity.CENTER);l.setPadding(dp(24),dp(30),dp(24),dp(30));ImageView icon=new ImageView(this);icon.setImageResource(com.nepoli.callshow.R.drawable.nepoli_icon);l.addView(icon,new LinearLayout.LayoutParams(dp(100),dp(100)));TextView title=new TextView(this);title.setText("Nepoli · Call & Show");title.setTextSize(27);title.setTypeface(Typeface.SERIF,Typeface.BOLD);title.setTextColor(0xfff1d38d);title.setGravity(Gravity.CENTER);l.addView(title);TextView note=new TextView(this);note.setText("Play with friends or challenge AI offline");note.setTextColor(0xffcbd8cb);note.setGravity(Gravity.CENTER);note.setPadding(0,dp(10),0,dp(18));l.addView(note);add(l,"Play online",()->game(true),true);add(l,"Play offline",()->game(false),false);sc.addView(l);root.addView(sc);setContentView(root);immersive();}
 private void add(LinearLayout l,String text,Runnable r,boolean gold){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextColor(gold?0xff17251d:0xfff1d38d);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold?0xffe4bd65:0xff243b30));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(Math.min(dp(320),getResources().getDisplayMetrics().widthPixels-dp(48)),dp(54));p.setMargins(0,dp(5),0,dp(5));l.addView(b,p);b.setOnClickListener(v->r.run());}
 private boolean trusted(Uri u){return u!=null&&"https".equals(u.getScheme())&&HOST.equals(u.getHost())&&(u.getPort()==-1||u.getPort()==443);}
 private boolean local(Uri u){return u!=null&&"https".equals(u.getScheme())&&"appassets.androidplatform.net".equals(u.getHost())&&"/offline.html".equals(u.getPath())&&(u.getPort()==-1||u.getPort()==443);}
 private void game(boolean network){online=network;web=new WebView(this);web.setBackgroundColor(0xff101918);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setSupportMultipleWindows(false);s.setMediaPlaybackRequiresUserGesture(false);web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();return !(online?trusted(u):local(u));}
 @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){if(!online){if("data".equals(r.getUrl().getScheme())||"blob".equals(r.getUrl().getScheme()))return null;if(local(r.getUrl())){try{return new WebResourceResponse("text/html","UTF-8",getAssets().open("offline.html"));}catch(IOException e){return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream("Offline file missing".getBytes()));}}return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));}return null;}
 @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()&&online&&!isFinishing())new AlertDialog.Builder(MainActivity.this).setTitle("Could not connect").setMessage("Check your internet connection. You can retry or play offline.").setPositiveButton("Retry",(d,w)->{if(web!=null)web.loadUrl(ONLINE);}).setNegativeButton("Home",(d,w)->home()).show();}
 });web.setWebChromeClient(new WebChromeClient(){@Override public void onPermissionRequest(PermissionRequest r){runOnUiThread(()->{boolean audio=false;for(String x:r.getResources())if(PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(x))audio=true;if(!online||!trusted(r.getOrigin())||!audio){r.deny();return;}if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED){r.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});}else{if(pending!=null){r.deny();return;}pending=r;requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},41);}});}@Override public void onPermissionRequestCanceled(PermissionRequest r){if(pending==r)pending=null;}});setContentView(web);immersive();web.loadUrl(network?ONLINE:LOCAL);}
 @Override public void onRequestPermissionsResult(int c,String[] p,int[] g){super.onRequestPermissionsResult(c,p,g);if(c==41&&pending!=null){PermissionRequest r=pending;pending=null;if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED&&online&&trusted(r.getOrigin()))r.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});else r.deny();}}
 @Override public void onBackPressed(){if(web==null){super.onBackPressed();return;}new AlertDialog.Builder(this).setTitle("Return to home?").setMessage(online?"Your online seat stays reserved while the room exists. AI may take over if you are away.":"Your current offline match will end.").setPositiveButton("Home",(d,w)->home()).setNegativeButton("Keep playing",null).show();}
 @Override protected void onDestroy(){if(pending!=null){pending.deny();pending=null;}if(web!=null){web.destroy();web=null;}super.onDestroy();}
}
