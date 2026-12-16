package com.goldcalculator.app;
import android.app.Activity;
import android.os.*;
import android.content.Context;
import android.webkit.*;
import android.net.Uri;
import android.graphics.Color;
import java.net.*;
import java.io.*;
public class MainActivity extends Activity {
 private WebView web;
 @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(Color.rgb(16,16,18));getWindow().setNavigationBarColor(Color.rgb(16,16,18));web=new WebView(this);web.setBackgroundColor(Color.rgb(16,16,18));setContentView(web);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);web.addJavascriptInterface(new Bridge(),"GoldAndroid");web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
 @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){Uri u=r.getUrl();try{if(u.toString().equals("https://app.goldcalculator.local/index.html"))return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));if(u.toString().equals("https://bank.gov.ua/NBUStatService/v1/statdirectory/exchange?json")){HttpURLConnection c=(HttpURLConnection)new URL(u.toString()).openConnection();c.setConnectTimeout(10000);c.setReadTimeout(10000);c.setInstanceFollowRedirects(false);try{if(c.getResponseCode()!=200)throw new IOException();ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}java.util.Map<String,String> h=new java.util.HashMap<>();h.put("Access-Control-Allow-Origin","https://app.goldcalculator.local");return new WebResourceResponse("application/json","UTF-8",200,"OK",h,new ByteArrayInputStream(out.toByteArray()));}finally{c.disconnect();}}}catch(Exception e){return new WebResourceResponse("text/plain","UTF-8",502,"Unavailable",null,new ByteArrayInputStream(new byte[0]));}return new WebResourceResponse("text/plain","UTF-8",403,"Blocked",null,new ByteArrayInputStream(new byte[0]));}
 });web.loadUrl("https://app.goldcalculator.local/index.html");}
 public class Bridge {@JavascriptInterface public void vibrate(){try{Vibrator v=(Vibrator)getSystemService(Context.VIBRATOR_SERVICE);if(v!=null&&v.hasVibrator()){if(Build.VERSION.SDK_INT>=26)v.vibrate(VibrationEffect.createOneShot(18,VibrationEffect.DEFAULT_AMPLITUDE));else v.vibrate(18);}}catch(Exception ignored){}}}
 @Override protected void onDestroy(){web.removeJavascriptInterface("GoldAndroid");web.destroy();super.onDestroy();}
}
