package com.raviprakash.fujidrift;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.webkit.ScriptHandler;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

import java.util.Collections;

public class MainActivity extends Activity {

    private static final String GAME_URL = "https://fuji-drift.vercel.app";

    // Runs before the game's own JavaScript on supported Android System WebView versions.
    // It skips only the mobile warning, removes GitHub anchors, and limits WebGL pixel density.
    private static final String GAME_PATCH_SCRIPT =
            "(function(){"
          + "try{var dpr=Number(window.devicePixelRatio||1);var capped=Math.min(dpr,1.25);"
          + "Object.defineProperty(window,'devicePixelRatio',{configurable:true,get:function(){return capped;}});}catch(e){}"
          + "var proto=window.HTMLDialogElement&&window.HTMLDialogElement.prototype;"
          + "if(proto&&typeof proto.showModal==='function'){"
          + "var originalShowModal=proto.showModal;"
          + "try{Object.defineProperty(proto,'showModal',{configurable:true,writable:true,value:function(){"
          + "if(this&&this.id==='mobile-notice'){var dialog=this;Promise.resolve().then(function(){dialog.dispatchEvent(new Event('close'));});return;}"
          + "return originalShowModal.apply(this,arguments);}});}catch(e){}"
          + "}"
          + "var hideGithub=function(){"
          + "var links=document.querySelectorAll(\"a[href*='github.com'],a[aria-label*='github' i],a[title*='github' i]\");"
          + "for(var i=0;i<links.length;i++){links[i].remove();}"
          + "};"
          + "var observer=new MutationObserver(hideGithub);"
          + "observer.observe(document,{childList:true,subtree:true});"
          + "hideGithub();"
          + "setTimeout(function(){hideGithub();observer.disconnect();},10000);"
          + "})();";

    private WebView webView;
    private ScriptHandler gamePatchHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Keep the window GPU-accelerated, but do not wrap the WebView in an extra hardware layer.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
        webView.setLayerType(View.LAYER_TYPE_NONE, null);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Helps Android keep the WebView renderer important under memory pressure.
            webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true);
        }

        // Register before loadUrl so the changes run before the game's module scripts.
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            gamePatchHandler = WebViewCompat.addDocumentStartJavaScript(
                    webView,
                    GAME_PATCH_SCRIPT,
                    Collections.singleton("https://fuji-drift.vercel.app")
            );
        }

        root.addView(
                webView,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                )
        );

        setContentView(root);
        root.post(this::hideSystemUi);

        if (savedInstanceState == null || webView.restoreState(savedInstanceState) == null) {
            webView.loadUrl(GAME_URL);
        }
    }

    private void hideSystemUi() {
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().post(this::hideSystemUi);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (webView != null) {
            webView.saveState(outState);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (gamePatchHandler != null) {
            gamePatchHandler.remove();
            gamePatchHandler = null;
        }
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}