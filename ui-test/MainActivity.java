package com.bechir.note;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.view.WindowInsets;
import android.graphics.Insets;
import android.util.Base64;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.view.View;
import android.view.WindowManager;
import android.graphics.Color;
import android.view.Gravity;
import android.graphics.Bitmap;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.widget.Button;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.webkit.WebResourceResponse;
import android.os.Handler;
import android.os.Looper;

public class MainActivity extends Activity {
    private WebView web;
    private LinearLayout loading;
    private TextView loadingText;
    private ProgressBar spinner;
    private Button retry;
    private int loadGeneration=0;
    private boolean loadFailed=false;
    private boolean themed=false;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final String url = "https://gueddich46-lab.github.io/bechir-note/";
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(0xfff4f1fa);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xff30204f);
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        else getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) getWindow().setNavigationBarContrastEnforced(false);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        getWindow().getDecorView().setSystemUiVisibility(Build.VERSION.SDK_INT >= 30 ? 0 : View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        root.setOnApplyWindowInsetsListener((view,insets)->{
            int l,t,r,b;
            if(Build.VERSION.SDK_INT >= 30){
                Insets safe=insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                Insets ime=insets.getInsets(WindowInsets.Type.ime());
                l=safe.left;t=safe.top;r=safe.right;b=Math.max(safe.bottom,ime.bottom);
            } else {
                l=insets.getSystemWindowInsetLeft();t=insets.getSystemWindowInsetTop();r=insets.getSystemWindowInsetRight();b=insets.getSystemWindowInsetBottom();
            }
            view.setPadding(l,t,r,b);
            return insets;
        });
        root.addView(web,new FrameLayout.LayoutParams(-1,-1));
        web.setAlpha(0f);
        loading=new LinearLayout(this);
        loading.setOrientation(LinearLayout.VERTICAL);
        loading.setGravity(Gravity.CENTER);
        loading.setBackgroundColor(0xff30204f);
        loading.setClickable(true);
        loading.setFocusable(true);
        root.addView(loading,new FrameLayout.LayoutParams(-1,-1));
        TextView brand=new TextView(this);
        brand.setText("BECHIR NOTE");
        brand.setTextColor(0xfff0d69c);
        brand.setTextSize(23);
        brand.setGravity(Gravity.CENTER);
        loading.addView(brand);
        spinner=new ProgressBar(this);
        spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(0xffdfc17e));
        LinearLayout.LayoutParams progressParams=new LinearLayout.LayoutParams(dp(28),dp(28));
        progressParams.topMargin=dp(24);
        loading.addView(spinner,progressParams);
        loadingText=new TextView(this);
        loadingText.setTextColor(0xffe8dcf5);
        loadingText.setTextSize(14);
        loadingText.setGravity(Gravity.CENTER);
        loadingText.setPadding(dp(20),dp(16),dp(20),dp(12));
        loading.addView(loadingText);
        retry=new Button(this);
        retry.setText("إعادة المحاولة");
        retry.setOnClickListener(v->{web.stopLoading();beginLoad();web.loadUrl(url);});
        loading.addView(retry);
        beginLoad();
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView view,String address,Bitmap favicon) {
                super.onPageStarted(view,address,favicon);
                if (isNotePage(address)) beginLoad();
            }
            @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error) {
                super.onReceivedError(view,request,error);
                if(request.isForMainFrame()) failLoad("تعذر فتح الدفتر. تحقق من الاتصال ثم أعد المحاولة.");
            }
            @Override public void onReceivedHttpError(WebView view,WebResourceRequest request,WebResourceResponse error) {
                super.onReceivedHttpError(view,request,error);
                if(request.isForMainFrame()) failLoad("تعذر تحميل الدفتر. أعد المحاولة.");
            }
            @Override public void onPageFinished(WebView view, String finishedUrl) {
                super.onPageFinished(view, finishedUrl);
                if (!isNotePage(finishedUrl)||loadFailed||themed) return;
                final int generation=loadGeneration;
                try {
                    String css=new String(readAsset("note-premium.css"), StandardCharsets.UTF_8);
                    String icon="data:image/webp;base64,"+Base64.encodeToString(readAsset("note-hd.webp"),Base64.NO_WRAP);
                    css=css.replace("__NOTE_ICON__",icon);
                    String js="(function(){var s=document.getElementById('bechir-premium-ui');if(!s){s=document.createElement('style');s.id='bechir-premium-ui';document.head.appendChild(s);}s.textContent="+JSONObject.quote(css)+";})();";
                    String appearance=new String(readAsset("note-appearance.js"), StandardCharsets.UTF_8);
                    String script=js+"\n"+appearance+"\n;Boolean(document.getElementById('bechir-premium-ui') && document.getElementById('note-theme-main'));";
                    view.evaluateJavascript(script,result->{
                        if(generation!=loadGeneration||loadFailed||isFinishing())return;
                        if(!"true".equals(result)){failLoad("تعذر تجهيز الواجهة. أعد المحاولة.");return;}
                        view.postVisualStateCallback(generation,new WebView.VisualStateCallback(){
                            @Override public void onComplete(long requestId){
                                if(requestId!=loadGeneration||loadFailed||isFinishing())return;
                                themed=true;
                                view.setAlpha(1f);
                                loading.setVisibility(View.GONE);
                            }
                        });
                    });
                } catch (Exception e) {
                    android.util.Log.w("BechirNote","Visual theme could not load",e);
                    failLoad("تعذر تجهيز الواجهة. أعد المحاولة.");
                }
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest req) {
                Uri uri = req.getUrl();
                if ("gueddich46-lab.github.io".equals(uri.getHost()) && uri.getPath().startsWith("/bechir-note/")) return false;
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
                return true;
            }
        });
        setContentView(root);
        root.requestApplyInsets();
        web.loadUrl(url);
    }
    private int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
    private boolean isNotePage(String address){
        if(address==null)return false;
        Uri uri=Uri.parse(address);
        return "https".equals(uri.getScheme()) && "gueddich46-lab.github.io".equals(uri.getHost()) && "/bechir-note/".equals(uri.getPath());
    }
    private void beginLoad(){
        int generation=++loadGeneration;
        themed=false;loadFailed=false;
        web.setAlpha(0f);
        loading.setVisibility(View.VISIBLE);
        spinner.setVisibility(View.VISIBLE);
        retry.setVisibility(View.GONE);
        loadingText.setText("جاري فتح الدفتر…");
        ui.removeCallbacksAndMessages(null);
        ui.postDelayed(()->{
            if(generation==loadGeneration&&!themed&&!loadFailed&&!isFinishing())
                failLoad("استغرق التحميل وقتًا أطول. يمكنك إعادة المحاولة.");
        },25000);
    }
    private void failLoad(String message){
        if(isFinishing())return;
        loadFailed=true;
        web.setAlpha(0f);
        loading.setVisibility(View.VISIBLE);
        spinner.setVisibility(View.GONE);
        loadingText.setText(message);
        retry.setVisibility(View.VISIBLE);
    }
    private byte[] readAsset(String name) throws java.io.IOException {
        try(InputStream in=getAssets().open(name); ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192]; int n; while((n=in.read(buf))!=-1)out.write(buf,0,n); return out.toByteArray();
        }
    }
    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
    @Override protected void onDestroy() {
        ui.removeCallbacksAndMessages(null);
        loadGeneration++;
        if (web != null) web.destroy();
        super.onDestroy();
    }
}