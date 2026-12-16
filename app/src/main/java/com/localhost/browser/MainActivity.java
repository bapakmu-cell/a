package com.localhost.browser;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.PermissionRequest;
import android.widget.LinearLayout;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    WebView webView;
    LinearLayout errorLayout;
    PermissionRequest pendingRequest;

    String URL = "http://127.0.0.1:8080";
    String AWEB_PACKAGE = "com.sylkat.apache";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadBrowser();
    }

    private void loadBrowser() {

        webView = new WebView(this);

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);

        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        );

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public void onReceivedError(
                WebView view,
                android.webkit.WebResourceRequest request,
                android.webkit.WebResourceError error
            ) {

                if (request.isForMainFrame()) {
                    showError();
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onPermissionRequest(PermissionRequest request) {

                runOnUiThread(() -> {

                    boolean needsPermission = false;

                    for (String resource : request.getResources()) {

                        if (
                            PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource) ||
                            PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)
                        ) {
                            needsPermission = true;
                        }
                    }

                    if (needsPermission &&
                        checkSelfPermission(Manifest.permission.CAMERA)
                        != PackageManager.PERMISSION_GRANTED) {

                        pendingRequest = request;

                        requestPermissions(
                            new String[]{
                                Manifest.permission.CAMERA,
                                Manifest.permission.RECORD_AUDIO
                            },
                            101
                        );

                    } else {

                        request.grant(request.getResources());
                    }
                });
            }
        });

        setContentView(webView);

        webView.loadUrl(URL);
    }

    private void showError() {

        runOnUiThread(() -> {

            LinearLayout layout = new LinearLayout(this);

            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setGravity(17);
            layout.setPadding(30, 30, 30, 30);
            layout.setBackgroundColor(Color.WHITE);

            TextView title = new TextView(this);

            title.setText("LOCALHOST TIDAK AKTIF");
            title.setTextSize(22);
            title.setTextColor(Color.RED);
            title.setGravity(17);

            layout.addView(title);

            TextView info = new TextView(this);

            info.setText(
                "AWebServer belum aktif atau server tidak dapat diakses."
            );

            info.setTextSize(16);
            info.setTextColor(Color.BLACK);
            info.setGravity(17);

            layout.addView(info);

            Button openServer = new Button(this);

            openServer.setText("BUKA AWEBSERVER");

            openServer.setOnClickListener(v -> {

                try {

                    Intent intent =
                        getPackageManager().getLaunchIntentForPackage(
                            AWEB_PACKAGE
                        );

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
                        Toast.LENGTH_LONG
                    ).show();
                }
            });

            layout.addView(openServer);

            Button retry = new Button(this);

            retry.setText("COBA LAGI");

            retry.setOnClickListener(v -> {

                setContentView(webView);

                webView.loadUrl(URL);
            });

            layout.addView(retry);

            setContentView(layout);
        });
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        );

        if (requestCode == 101 && pendingRequest != null) {

            boolean granted =
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED;

            if (granted) {

                pendingRequest.grant(
                    pendingRequest.getResources()
                );

            } else {

                pendingRequest.deny();
            }

            pendingRequest = null;
        }
    }

    @Override
    public void onBackPressed() {

        if (webView != null && webView.canGoBack()) {

            webView.goBack();

        } else {

            super.onBackPressed();
        }
    }
}
