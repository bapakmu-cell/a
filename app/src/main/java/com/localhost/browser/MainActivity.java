package com.localhost.browser;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.View;
import android.view.Gravity;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.PermissionRequest;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

public class MainActivity extends Activity {

    private WebView webView;
    private LinearLayout toolbar;
    private FrameLayout root;
    private PermissionRequest pendingRequest;

    private static final String HOME_URL =
            "http://127.0.0.1:8080";

    private static final String DESKTOP_UA =
            "Mozilla/5.0 (X11; Linux x86_64) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/131.0.0.0 Safari/537.36";

    private String mobileUA;
    private boolean desktopMode = false;
    private boolean fullscreen = false;

    private static final int PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        mobileUA = WebSettings.getDefaultUserAgent(this);

        buatTampilan();
        aturWebView();

        webView.loadUrl(HOME_URL);
    }

    private void buatTampilan() {

        root = new FrameLayout(this);

        LinearLayout halaman = new LinearLayout(this);
        halaman.setOrientation(LinearLayout.VERTICAL);

        toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER);
        toolbar.setBackgroundColor(Color.rgb(20, 45, 45));
        toolbar.setPadding(4, 6, 4, 6);

        Button btnPC = tombol("PC VIEW");
        Button btnHP = tombol("MOBILE");
        Button btnZoom = tombol("ZOOM +");
        Button btnFull = tombol("FULLSCREEN");

        toolbar.addView(btnPC);
        toolbar.addView(btnHP);
        toolbar.addView(btnZoom);
        toolbar.addView(btnFull);

        btnPC.setOnClickListener(v -> aktifkanDesktop());
        btnHP.setOnClickListener(v -> aktifkanMobile());

        btnZoom.setOnClickListener(v -> {
            webView.zoomIn();
        });

        btnFull.setOnClickListener(v -> {
            toggleFullscreen();
        });

        webView = new WebView(this);

        halaman.addView(
                toolbar,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        halaman.addView(
                webView,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        root.addView(halaman);

        setContentView(root);
    }

    private Button tombol(String teks) {

        Button button = new Button(this);
        button.setText(teks);
        button.setTextSize(10);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(30, 110, 100)
                )
        );

        return button;
    }

    private void aturWebView() {

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);

        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);

        settings.setMediaPlaybackRequiresUserGesture(false);

        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);

        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);

        settings.setMixedContentMode(
                WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        );

        webView.setBackgroundColor(Color.WHITE);

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public void onReceivedError(
                    WebView view,
                    android.webkit.WebResourceRequest request,
                    android.webkit.WebResourceError error) {

                super.onReceivedError(view, request, error);

                if (request.isForMainFrame()) {
                    tampilkanError();
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onPermissionRequest(
                    PermissionRequest request) {

                runOnUiThread(() -> prosesPermission(request));
            }
        });
    }

    private void aktifkanDesktop() {

        desktopMode = true;

        webView.getSettings().setUserAgentString(DESKTOP_UA);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setLoadWithOverviewMode(true);

        webView.reload();

        Toast.makeText(
                this,
                "Desktop View Aktif",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void aktifkanMobile() {

        desktopMode = false;

        webView.getSettings().setUserAgentString(mobileUA);
        webView.getSettings().setUseWideViewPort(false);
        webView.getSettings().setLoadWithOverviewMode(false);

        webView.reload();

        Toast.makeText(
                this,
                "Mobile View Aktif",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void toggleFullscreen() {

        fullscreen = !fullscreen;

        if (fullscreen) {

            toolbar.setVisibility(View.GONE);

            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );

        } else {

            toolbar.setVisibility(View.VISIBLE);

            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_VISIBLE
            );
        }
    }

    private void prosesPermission(PermissionRequest request) {

        boolean perluKamera = false;
        boolean perluMic = false;

        for (String resource : request.getResources()) {

            if (resource.equals(
                    PermissionRequest.RESOURCE_VIDEO_CAPTURE)) {
                perluKamera = true;
            }

            if (resource.equals(
                    PermissionRequest.RESOURCE_AUDIO_CAPTURE)) {
                perluMic = true;
            }
        }

        boolean izinKamera =
                !perluKamera ||
                checkSelfPermission(Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;

        boolean izinMic =
                !perluMic ||
                checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;

        if (izinKamera && izinMic) {

            request.grant(request.getResources());

        } else {

            pendingRequest = request;

            java.util.ArrayList<String> izin =
                    new java.util.ArrayList<>();

            if (perluKamera && !izinKamera) {
                izin.add(Manifest.permission.CAMERA);
            }

            if (perluMic && !izinMic) {
                izin.add(Manifest.permission.RECORD_AUDIO);
            }

            requestPermissions(
                    izin.toArray(new String[0]),
                    PERMISSION_CODE
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == PERMISSION_CODE &&
                pendingRequest != null) {

            boolean semuaDiizinkan = true;

            for (int hasil : grantResults) {
                if (hasil != PackageManager.PERMISSION_GRANTED) {
                    semuaDiizinkan = false;
                }
            }

            if (semuaDiizinkan) {
                pendingRequest.grant(
                        pendingRequest.getResources()
                );
            } else {
                pendingRequest.deny();
                Toast.makeText(
                        this,
                        "Izin kamera atau mikrofon ditolak",
                        Toast.LENGTH_LONG
                ).show();
            }

            pendingRequest = null;
        }
    }

    private void tampilkanError() {

        TextView pesan = new TextView(this);

        pesan.setText(
                "KERJO IVAN\n\n" +
                "Tidak dapat terhubung ke localhost.\n\n" +
                "Pastikan AWebServer sudah berjalan."
        );

        pesan.setTextSize(18);
        pesan.setTextColor(Color.DKGRAY);
        pesan.setGravity(Gravity.CENTER);
        pesan.setPadding(20, 20, 20, 20);

        Button bukaServer = tombol("BUKA AWEBSERVER");
        Button cobaLagi = tombol("COBA LAGI");

        LinearLayout layoutError = new LinearLayout(this);
        layoutError.setOrientation(LinearLayout.VERTICAL);
        layoutError.setGravity(Gravity.CENTER);
        layoutError.setPadding(25, 25, 25, 25);

        layoutError.addView(pesan);
        layoutError.addView(bukaServer);
        layoutError.addView(cobaLagi);

        root.addView(
                layoutError,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                )
        );

        bukaServer.setOnClickListener(v -> {

            try {
                Intent intent = getPackageManager()
                        .getLaunchIntentForPackage("com.sylkat.apache");

                if (intent != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(
                            this,
                            "AWebServer tidak ditemukan",
                            Toast.LENGTH_LONG
                    ).show();
                }

            } catch (Exception e) {
                Toast.makeText(
                        this,
                        "Gagal membuka AWebServer",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        cobaLagi.setOnClickListener(v -> {
            root.removeView(layoutError);
            webView.loadUrl(HOME_URL);
        });
    }

    @Override
    public void onBackPressed() {

        if (fullscreen) {
            toggleFullscreen();
            return;
        }

        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {

        if (webView != null) {
            webView.destroy();
        }

        super.onDestroy();
    }
}
