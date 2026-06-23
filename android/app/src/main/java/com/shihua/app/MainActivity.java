package com.shihua.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Shihua —— 把单文件网页应用装进一个离线 WebView。
 * - 启用 IndexedDB / localStorage（网页端自带三级降级，数据持久）
 * - 处理 <input type=file>（头像选图 / 导入备份）
 * - 通过 AndroidBridge.saveBackup 走系统「另存为」导出 JSON（WebView 不支持 blob 下载）
 */
public class MainActivity extends AppCompatActivity {

    private WebView webView;

    // <input type=file> 的回调
    private ValueCallback<Uri[]> filePathCallback;
    private ActivityResultLauncher<Intent> fileChooserLauncher;

    // 导出备份：暂存内容，等用户在 SAF 里选好位置再写入
    private String pendingBackupContent;
    private ActivityResultLauncher<Intent> createDocLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        fileChooserLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                this::onFileChooserResult);

        createDocLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                this::onCreateDocResult);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);       // localStorage
        ws.setDatabaseEnabled(true);         // 配合 IndexedDB
        ws.setAllowFileAccess(true);         // 读 assets 里的 index.html / 图片
        ws.setAllowContentAccess(true);
        // 允许内置 file:// 页面调用 DeepSeek 等外部接口（本应用只加载自带 HTML，安全）
        ws.setAllowFileAccessFromFileURLs(true);
        ws.setAllowUniversalAccessFromFileURLs(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        ws.setSupportZoom(false);

        webView.setWebViewClient(new WebViewClient());          // 导航留在应用内
        webView.setWebChromeClient(new AppChromeClient());
        webView.addJavascriptInterface(new JsBridge(), "AndroidBridge");

        // 物理返回键：优先让网页后退
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        webView.loadUrl("file:///android_asset/index.html");
    }

    /* ---------- 文件选择（头像 / 导入） ---------- */
    private class AppChromeClient extends WebChromeClient {
        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                         FileChooserParams params) {
            if (filePathCallback != null) {
                filePathCallback.onReceiveValue(null);
            }
            filePathCallback = callback;
            try {
                fileChooserLauncher.launch(params.createIntent());
            } catch (Exception e) {
                filePathCallback = null;
                Toast.makeText(MainActivity.this, "打不开文件选择器", Toast.LENGTH_SHORT).show();
                return false;
            }
            return true;
        }
    }

    private void onFileChooserResult(ActivityResult result) {
        if (filePathCallback == null) return;
        Uri[] uris = WebChromeClient.FileChooserParams.parseResult(
                result.getResultCode(), result.getData());
        filePathCallback.onReceiveValue(uris);
        filePathCallback = null;
    }

    /* ---------- 导出备份（系统「另存为」） ---------- */
    public class JsBridge {
        @JavascriptInterface
        public void saveBackup(String filename, String content) {
            pendingBackupContent = content;
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE, filename);
                try {
                    createDocLauncher.launch(intent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "无法导出", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void onCreateDocResult(ActivityResult result) {
        if (result.getResultCode() != Activity.RESULT_OK
                || result.getData() == null
                || pendingBackupContent == null) {
            pendingBackupContent = null;
            return;
        }
        Uri uri = result.getData().getData();
        try (OutputStream os = getContentResolver().openOutputStream(uri)) {
            if (os != null) {
                os.write(pendingBackupContent.getBytes(StandardCharsets.UTF_8));
                os.flush();
                Toast.makeText(this, "已导出备份 ✅", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "导出失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            pendingBackupContent = null;
        }
    }
}
