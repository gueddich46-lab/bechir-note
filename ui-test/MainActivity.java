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

public class MainActivity extends Activity {
    private WebView web;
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
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String finishedUrl) {
                super.onPageFinished(view, finishedUrl);
                Uri uri=Uri.parse(finishedUrl);
                if (!"https".equals(uri.getScheme()) || !"gueddich46-lab.github.io".equals(uri.getHost()) || !"/bechir-note/".equals(uri.getPath())) return;
                try {
                    String css=new String(readAsset("note-premium.css"), StandardCharsets.UTF_8);
                    String icon="data:image/webp;base64,"+Base64.encodeToString(readAsset("note-hd.webp"),Base64.NO_WRAP);
                    css=css.replace("__NOTE_ICON__",icon);
                    String js="(function(){var s=document.getElementById('bechir-premium-ui');if(!s){s=document.createElement('style');s.id='bechir-premium-ui';document.head.appendChild(s);}s.textContent="+JSONObject.quote(css)+";})();";
                    String appearance=new String(readAsset("note-appearance.js"), StandardCharsets.UTF_8);
                    view.evaluateJavascript(js+"\n"+appearance,null);
                } catch (Exception e) { android.util.Log.w("BechirNote","Optional visual theme could not load",e); }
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
        if (web != null) web.destroy();
        super.onDestroy();
    }
}