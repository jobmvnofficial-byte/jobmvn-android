package com.jobmvn.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.*;
import android.widget.*;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String HOME = "https://jobmvn.com/";
    private static final int PICK_FILE = 101;
    private WebView web;
    private FrameLayout root;
    private LinearLayout shell;
    private Button profileShare;
    private ResumeSave resumeSave;
    private NativeCareerTools careerTools;
    private LinearLayout overlay;
    private ProgressBar progress;
    private ValueCallback<Uri[]> fileCallback;
    private String lastPage = HOME;
    private boolean failed = false;
    private boolean firstLoad = true;
    private boolean splashDone = true, pageReady = false;
    private WelcomeArt welcomeArt;
    private int pageGeneration = 0;
    private long lastAuthNotice = 0;
    private String appUiScript = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        appUiScript = loadAppUiScript();
        root = new FrameLayout(this); root.setBackgroundColor(Color.WHITE);
        setContentView(root);
        root.setOnApplyWindowInsetsListener((v,insets)->{
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets a = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
                v.setPadding(a.left,a.top,a.right,Math.max(a.bottom,ime.bottom));
            } else {
                v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | (Build.VERSION.SDK_INT >= 26 ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0));
        root.requestApplyInsets();
        resumeSave=new ResumeSave(this);careerTools=new NativeCareerTools(this);
        shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);root.addView(shell,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER);bar.setPadding(dp(8),0,dp(8),0);bar.setBackgroundColor(Color.rgb(235,245,243));shell.addView(bar,new LinearLayout.LayoutParams(-1,dp(48)));
        ImageView brand=new ImageView(this);brand.setImageResource(R.drawable.jobmvn_logo);brand.setContentDescription("JobMVN");brand.setScaleType(ImageView.ScaleType.FIT_CENTER);bar.addView(brand,new LinearLayout.LayoutParams(dp(160),-1));
        profileShare=new Button(this);profileShare.setText("Share App / ऐप शेयर करें");profileShare.setAllCaps(false);profileShare.setVisibility(View.GONE);shell.addView(profileShare,new LinearLayout.LayoutParams(-1,dp(48)));profileShare.setOnClickListener(v->{if(web!=null&&RoutePolicy.isProfileSharePage(web.getUrl()))shareApp();});
        web = new WebView(this); shell.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setAllowFileAccessFromFileURLs(false); s.setAllowUniversalAccessFromFileURLs(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW); s.setJavaScriptCanOpenWindowsAutomatically(false); s.setSupportMultipleWindows(false);
        s.setUseWideViewPort(true); s.setLoadWithOverviewMode(true); s.setSupportZoom(true); s.setBuiltInZoomControls(true); s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(true); s.setSafeBrowsingEnabled(true);
        WebView.setWebContentsDebuggingEnabled(false);
        CookieManager.getInstance().setAcceptCookie(true); CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if(!request.isForMainFrame())return false;String u=request.getUrl().toString();if(RoutePolicy.isCandidate(u))return false;if(RoutePolicy.isSite(u)||RoutePolicy.isGoogleAuth(u)||request.hasGesture())return route(u);return true;
            }
            @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon) {
                if (!RoutePolicy.isCandidate(url)) { v.stopLoading(); if(RoutePolicy.isGoogleAuth(url))route(url); v.loadUrl(HOME); return; }
                updateProfileShare(url);
                resumeSave.onNavigation();lastPage=url; failed=false; pageReady=false; pageGeneration++; if(!firstLoad)showSplash(false); progress.setVisibility(View.VISIBLE);
            }
            @Override public void doUpdateVisitedHistory(WebView v,String url,boolean reload) {
                updateProfileShare(url);
                if (RoutePolicy.isSite(url) && !RoutePolicy.isCandidate(url)) { v.stopLoading(); v.loadUrl(HOME); toast("Candidate app only"); }
                else if (RoutePolicy.isCandidate(url)) lastPage=url;
            }
            @Override public void onPageFinished(WebView v,String url) {
                progress.setVisibility(View.GONE);
                if(failed || !RoutePolicy.isCandidate(url) || !url.equals(v.getUrl()))return;
                updateProfileShare(url);
                final int generation=pageGeneration;
                // Remove role-only links from the candidate UI. Backend role policies remain authoritative.
                if (RoutePolicy.isCandidate(url)) v.evaluateJavascript("(function(){function hide(){document.querySelectorAll('a[href]').forEach(a=>{try{const u=new URL(a.href,location.origin);if(u.origin===location.origin&&/^\\/(admin|recruiter|employer|ai-training)(\\/|$)/i.test(u.pathname))a.hidden=true;}catch(e){}})}hide();if(!window.__jmvCandidateObserver){window.__jmvCandidateObserver=new MutationObserver(hide);window.__jmvCandidateObserver.observe(document.documentElement,{childList:true,subtree:true});}})();",null);
                if (!appUiScript.isEmpty()) v.evaluateJavascript(appUiScript,ignored->finishPage(v,generation));
                else finishPage(v,generation);
                CookieManager.getInstance().flush();
            }
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e) { if(r.isForMainFrame()) showError("Internet connection unavailable. Please try again.\nइंटरनेट जांचकर फिर प्रयास करें।"); }
            @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse e) { if(r.isForMainFrame()&&e.getStatusCode()>=400)showError("Page unavailable ("+e.getStatusCode()+"). / पेज उपलब्ध नहीं है।"); }
            @Override public void onReceivedSslError(WebView v,SslErrorHandler handler,SslError error) { handler.cancel(); if(error.getUrl()!=null&&error.getUrl().equals(v.getUrl()))showError("Secure connection failed. / सुरक्षित कनेक्शन नहीं हो सका।"); }
            @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail) { resumeSave.cancel(); shell.removeView(v); v.destroy(); web=null; showError("App page closed. Tap Retry to restart.");return true; }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onProgressChanged(WebView v,int percent){progress.setProgress(percent);if(percent>=100)progress.setVisibility(View.GONE);}
            @Override public boolean onShowFileChooser(WebView view,ValueCallback<Uri[]> cb,FileChooserParams params){
                if(!RoutePolicy.isCandidate(view.getUrl()))return false;
                if(fileCallback!=null)fileCallback.onReceiveValue(null); fileCallback=cb;
                Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                pick.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/pdf","image/jpeg","image/png","image/webp"});
                pick.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,false);
                try{startActivityForResult(pick,PICK_FILE);return true;}catch(Exception e){fileCallback=null;cb.onReceiveValue(null);return true;}
            }
            @Override public void onPermissionRequest(PermissionRequest r){r.deny();}
        });
        web.setDownloadListener((url,ua,cd,mime,len)->{
            if(resumeSave.begin(web,url,mime))return;
            if(url!=null&&url.startsWith("https://"))new AlertDialog.Builder(this).setMessage("Open this download in your browser? You may need to sign in again.").setPositiveButton("Open",(d,w)->external(url)).setNegativeButton("Cancel",null).show();
            else toast("For this download, open JobMVN in your browser. / डाउनलोड के लिए ब्राउजर खोलें।");
        });
        overlay = new LinearLayout(this);overlay.setOrientation(LinearLayout.VERTICAL);overlay.setGravity(Gravity.CENTER);overlay.setPadding(dp(24),dp(24),dp(24),dp(24));overlay.setBackgroundColor(Color.WHITE);root.addView(overlay,new FrameLayout.LayoutParams(-1,-1));
        progress = new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(-1,dp(3),Gravity.TOP);root.addView(progress,pp);
        showSplash(state==null);
        if(state!=null){String page=state.getString("page",HOME);web.loadUrl(RoutePolicy.isCandidate(page)?page:HOME);}else web.loadUrl(HOME);
    }
    private String loadAppUiScript(){
        try(InputStream in=getAssets().open("jobmvn-app-ui.js");ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buffer=new byte[4096];int count;
            while((count=in.read(buffer))!=-1)out.write(buffer,0,count);
            return new String(out.toByteArray(),StandardCharsets.UTF_8);
        }catch(java.io.IOException e){android.util.Log.w("JobMVN","App UI asset unavailable",e);return "";}
    }
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
    private void finishPage(WebView v,int generation){
        if(web!=v||failed||generation!=pageGeneration)return;
        // Ensure the injected app-only styling is drawn before revealing the WebView.
        v.postVisualStateCallback(generation,new WebView.VisualStateCallback(){@Override public void onComplete(long requestId){if(web==v&&!failed&&generation==pageGeneration){pageReady=true;firstLoad=false;maybeReveal();}}});
    }
    private void maybeReveal(){if(!failed&&pageReady&&splashDone&&overlay!=null){overlay.setVisibility(View.GONE);overlay.removeAllViews();welcomeArt=null;}}
    private void stopWelcome(){if(welcomeArt!=null){welcomeArt.stop();welcomeArt=null;}}
    private void showSplash(boolean animated){stopWelcome();overlay.removeAllViews();overlay.setVisibility(View.VISIBLE);pageReady=false;splashDone=!animated;
        if(animated){welcomeArt=new WelcomeArt(this);overlay.addView(welcomeArt,new LinearLayout.LayoutParams(-1,-1));welcomeArt.start(()->{splashDone=true;maybeReveal();});}
        else {ImageView img=new ImageView(this);img.setImageResource(R.drawable.jobmvn_logo);img.setScaleType(ImageView.ScaleType.FIT_CENTER);img.setContentDescription("JobMVN");overlay.addView(img,new LinearLayout.LayoutParams(dp(244),dp(120)));}
    }
    private void showError(String message){stopWelcome();failed=true;pageReady=false;splashDone=true;progress.setVisibility(View.GONE);overlay.removeAllViews();TextView t=new TextView(this);t.setText(message);t.setTextSize(16);t.setGravity(Gravity.CENTER);overlay.addView(t);Button retry=new Button(this);retry.setText("Retry / फिर कोशिश करें");retry.setOnClickListener(v->{if(web==null){recreate();return;}showSplash(false);web.loadUrl(RoutePolicy.isCandidate(lastPage)?lastPage:HOME);});overlay.addView(retry);Button home=new Button(this);home.setText("Home / होम");home.setOnClickListener(v->{if(web==null){recreate();return;}showSplash(false);web.loadUrl(HOME);});overlay.addView(home);Button offline=new Button(this);offline.setText("Offline career tools / ऑफलाइन टूल्स");offline.setOnClickListener(v->careerTools.open());overlay.addView(offline);overlay.setVisibility(View.VISIBLE);}
    private void updateProfileShare(String url){if(profileShare!=null)profileShare.setVisibility(RoutePolicy.isProfileSharePage(url)?View.VISIBLE:View.GONE);}
    private void shareApp(){Intent intent=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,"JobMVN – Multiple Vacancy Network\n"+HOME);startActivity(Intent.createChooser(intent,"Share JobMVN"));}
    private boolean route(String value){
        if(RoutePolicy.isCandidate(value))return false;
        if(RoutePolicy.isSite(value)){toast("This section is not available in the candidate app.");return true;}
        if(RoutePolicy.isGoogleAuth(value)){
            if(System.currentTimeMillis()-lastAuthNotice>2000){lastAuthNotice=System.currentTimeMillis();new AlertDialog.Builder(this).setTitle("Google sign-in / गूगल लॉगिन").setMessage("Google sign-in is not supported in this test app. Use Email OTP here, or open JobMVN in your browser. Browser login does not transfer to this app.").setPositiveButton("Email OTP",(d,w)->web.loadUrl(HOME+"login?next=/candidate")).setNeutralButton("Browser",(d,w)->external(HOME+"login?next=/candidate")).setNegativeButton("Cancel",null).show();}return true;
        }
        external(value);return true;
    }
    private void external(String value){
        try{Uri u=Uri.parse(value);String s=u.getScheme();Intent intent;if("tel".equalsIgnoreCase(s))intent=new Intent(Intent.ACTION_DIAL,u);else if("https".equalsIgnoreCase(s)&&u.getHost()!=null&&u.getUserInfo()==null)intent=new Intent(Intent.ACTION_VIEW,u);else if("mailto".equalsIgnoreCase(s)||"sms".equalsIgnoreCase(s)||"smsto".equalsIgnoreCase(s))intent=new Intent(Intent.ACTION_SENDTO,u);else{toast("Unsupported link / लिंक उपलब्ध नहीं है");return;}startActivity(intent);}catch(Exception e){toast("No compatible app found / ऐप नहीं मिला");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==ResumeSave.REQUEST){resumeSave.result(result,data);return;}if(request==PICK_FILE&&fileCallback!=null){Uri u=result==RESULT_OK&&data!=null?data.getData():null;fileCallback.onReceiveValue(u!=null&&"content".equals(u.getScheme())?new Uri[]{u}:null);fileCallback=null;}}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("page",RoutePolicy.publicShareURL(lastPage).isEmpty()?HOME:RoutePolicy.publicShareURL(lastPage));}
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack()&&!failed){web.goBack();return;}new AlertDialog.Builder(this).setMessage("Exit JobMVN? / ऐप बंद करें?").setPositiveButton("Exit",(d,w)->finish()).setNegativeButton("Cancel",null).show();}
    @Override protected void onDestroy(){stopWelcome();if(fileCallback!=null){fileCallback.onReceiveValue(null);fileCallback=null;}if(resumeSave!=null)resumeSave.cancel();if(web!=null){shell.removeView(web);web.destroy();}super.onDestroy();}
}
