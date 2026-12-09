package ru.drivestore.mobile;
import android.Manifest;
import android.app.*;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.webkit.*;
import android.widget.*;
import android.view.View;
public class MainActivity extends Activity {
 private WebView web; private LinearLayout error; private GeolocationPermissions.Callback geo; private String geoOrigin;
 private final Uri base=Uri.parse(BuildConfig.DRIVE_URL);
 private boolean same(Uri u){return base.getScheme().equals(u.getScheme()) && base.getHost().equalsIgnoreCase(u.getHost()) && base.getPort()==u.getPort();}
 private void external(Uri u){if(!"https".equals(u.getScheme())&&!"http".equals(u.getScheme()))return;try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff0d1220);getWindow().setNavigationBarColor(0xff0d1220);
 FrameLayout root=new FrameLayout(this);web=new WebView(this);web.setBackgroundColor(0xff0d1220);root.addView(web,new FrameLayout.LayoutParams(-1,-1));
 error=new LinearLayout(this);error.setOrientation(1);error.setGravity(17);error.setPadding(24,24,24,24);error.setBackgroundColor(0xff0d1220);TextView msg=new TextView(this);msg.setText("DRIVE\n\nНет подключения к серверу");msg.setTextColor(0xffedf1fa);msg.setTextSize(20);msg.setGravity(17);error.addView(msg);Button retry=new Button(this);retry.setText("Повторить");retry.setOnClickListener(v->load());error.addView(retry);root.addView(error,new FrameLayout.LayoutParams(-1,-1));error.setVisibility(View.GONE);setContentView(root);
 WebSettings s=web.getSettings();s.setUserAgentString(s.getUserAgentString()+" DRIVEAndroid/31");s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setGeolocationEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setSupportMultipleWindows(true);
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest q){Uri u=q.getUrl();if(!q.isForMainFrame())return false;if(same(u)&&"/mobile".equals(u.getPath())&&!"admin".equals(u.getFragment()))return false;if(!same(u))external(u);return true;}@Override public void onReceivedError(WebView w,WebResourceRequest q,WebResourceError e){if(q.isForMainFrame())error.setVisibility(View.VISIBLE);}@Override public void onReceivedHttpError(WebView w,WebResourceRequest q,WebResourceResponse e){if(q.isForMainFrame())error.setVisibility(View.VISIBLE);}});
 web.setWebChromeClient(new WebChromeClient(){@Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){if(!same(Uri.parse(origin))){cb.invoke(origin,false,false);return;}if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED||checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED){cb.invoke(origin,true,false);return;}geo=cb;geoOrigin=origin;requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},7);}
 @Override public boolean onCreateWindow(WebView w,boolean dialog,boolean gesture,android.os.Message result){if(!gesture)return false;WebView child=new WebView(MainActivity.this);child.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest q){external(q.getUrl());v.post(v::destroy);return true;}});((WebView.WebViewTransport)result.obj).setWebView(child);result.sendToTarget();return true;}});load();}
 private void load(){error.setVisibility(View.GONE);web.loadUrl(BuildConfig.DRIVE_URL,java.util.Collections.singletonMap("ngrok-skip-browser-warning","1"));}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==7&&geo!=null){boolean ok=false;for(int x:g)ok|=x==PackageManager.PERMISSION_GRANTED;geo.invoke(geoOrigin,ok,false);geo=null;}}
 @Override public void onBackPressed(){if(error.getVisibility()==View.VISIBLE){super.onBackPressed();return;}if(web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){web.destroy();super.onDestroy();}
}