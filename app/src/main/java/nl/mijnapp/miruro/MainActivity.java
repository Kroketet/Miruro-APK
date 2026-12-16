package nl.mijnapp.miruro;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.io.ByteArrayInputStream;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String START_URL = "https://miruro.tv/";

    /**
     * Hoofdnavigatie is alleen toegestaan naar deze domeinen (inclusief subdomeinen).
     * anilist.co staat erbij voor het inloggen; voeg hier zelf domeinen aan toe als
     * een login of pagina niet laadt.
     */
    private static final String[] ALLOWED_HOSTS = {
            "miruro.tv",
            "anilist.co",
    };

    /**
     * Advertentie-, tracking- en popunder-netwerken. Verzoeken naar deze hosts
     * (en hun subdomeinen) worden geblokkeerd. Lijst is niet uitputtend.
     */
    private static final String[] BLOCKED_HOSTS = {
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "adservice.google.com", "google-analytics.com", "googletagmanager.com",
            "adnxs.com", "amazon-adsystem.com", "criteo.com", "rubiconproject.com",
            "pubmatic.com", "openx.net", "taboola.com", "outbrain.com", "mgid.com",
            "popads.net", "popcash.net", "propellerads.com", "exoclick.com",
            "exosrv.com", "juicyads.com", "trafficjunky.net", "adsterra.com",
            "highperformanceformat.com", "effectivegatecpm.com", "clickadu.com",
            "hilltopads.net", "monetag.com", "adcash.com", "a-ads.com",
            "ad-maven.com", "admaven.com", "realsrv.com", "magsrv.com",
            "tsyndicate.com", "onclickads.net", "pushame.com", "adsco.re",
            "bidgear.com", "richads.com", "popunder.net", "syndication.realsrv.com",
    };

    private FrameLayout root;
    private WebView web;
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSupportMultipleWindows(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setGeolocationEnabled(false);
        // Zorgt dat de site de app niet als "WebView" herkent.
        s.setUserAgentString(s.getUserAgentString()
                .replace("; wv", "")
                .replace("Version/4.0 ", ""));

        // Cookies, localStorage en login blijven bewaard tussen sessies.
        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new AppClient());
        web.setWebChromeClient(new AppChromeClient());

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl(START_URL);
        }
    }

    // ---------- Hulpfuncties ----------

    private static boolean hostMatches(String host, String[] list) {
        if (host == null) return false;
        host = host.toLowerCase(Locale.ROOT);
        for (String d : list) {
            if (host.equals(d) || host.endsWith("." + d)) return true;
        }
        return false;
    }

    private static boolean isNavigationAllowed(Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme();
        if (!"https".equals(scheme) && !"http".equals(scheme)) return false;
        String host = uri.getHost();
        return hostMatches(host, ALLOWED_HOSTS) && !hostMatches(host, BLOCKED_HOSTS);
    }

    // ---------- WebViewClient: navigatie en adblock ----------

    private class AppClient extends WebViewClient {

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (isNavigationAllowed(request.getUrl())) {
                return false; // in de app laden
            }
            return true; // blokkeren
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri uri = request.getUrl();
            if (hostMatches(uri.getHost(), BLOCKED_HOSTS)) {
                return new WebResourceResponse("text/plain", "utf-8",
                        new ByteArrayInputStream(new byte[0]));
            }
            return null;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            // Geen blauwe tikmarkering (ook niet op onzichtbare lagen).
            view.evaluateJavascript("(function(){var s=document.createElement('style');"
                    + "s.textContent='*{-webkit-tap-highlight-color:transparent!important}';"
                    + "document.head.appendChild(s);})();", null);
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (request.isForMainFrame()) {
                String html = "<html><body style='background:#000;color:#ddd;font-family:sans-serif;"
                        + "text-align:center;padding-top:40vh'>"
                        + "<h3>Geen verbinding</h3>"
                        + "<p><a style='color:#9d7bff' href='" + START_URL + "'>Opnieuw proberen</a></p>"
                        + "</body></html>";
                view.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
            }
        }
    }

    // ---------- WebChromeClient: popups en fullscreen video ----------

    private class AppChromeClient extends WebChromeClient {

        @Override
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
            // Popups zonder klik (popunders) worden nooit geopend.
            if (!isUserGesture) return false;

            final WebView popup = new WebView(MainActivity.this);
            popup.getSettings().setJavaScriptEnabled(true);
            popup.setWebViewClient(new WebViewClient() {
                private boolean done = false;

                private void route(String url) {
                    if (done || url == null || url.isEmpty() || url.equals("about:blank")) return;
                    done = true;
                    if (isNavigationAllowed(Uri.parse(url))) {
                        web.loadUrl(url);
                    }
                    popup.stopLoading();
                    root.post(popup::destroy);
                }

                @Override
                public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                    route(r.getUrl().toString());
                    return true;
                }

                @Override
                public void onPageStarted(WebView v, String url, android.graphics.Bitmap favicon) {
                    route(url);
                }
            });

            WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
            transport.setWebView(popup);
            resultMsg.sendToTarget();
            return true;
        }

        @Override
        public void onShowCustomView(View view, CustomViewCallback callback) {
            if (customView != null) {
                callback.onCustomViewHidden();
                return;
            }
            customView = view;
            customViewCallback = callback;
            web.setVisibility(View.GONE);
            root.addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            setFullscreenVideo(true);
        }

        @Override
        public void onHideCustomView() {
            if (customView == null) return;
            root.removeView(customView);
            customView = null;
            if (customViewCallback != null) customViewCallback.onCustomViewHidden();
            customViewCallback = null;
            web.setVisibility(View.VISIBLE);
            setFullscreenVideo(false);
        }
    }

    @SuppressWarnings("deprecation")
    private void setFullscreenVideo(boolean on) {
        int flags = on
                ? View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                : View.SYSTEM_UI_FLAG_VISIBLE;
        getWindow().getDecorView().setSystemUiVisibility(flags);
    }

    // ---------- Levenscyclus ----------

    @Override
    public void onBackPressed() {
        if (customView != null) {
            web.getWebChromeClient().onHideCustomView();
        } else if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.onPause();
        CookieManager.getInstance().flush(); // login direct naar schijf wegschrijven
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onDestroy() {
        root.removeAllViews();
        web.destroy();
        super.onDestroy();
    }
}
