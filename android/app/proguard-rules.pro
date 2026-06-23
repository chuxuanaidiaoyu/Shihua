# 保留 WebView 的 JavaScript 接口（@JavascriptInterface 方法不能被混淆）
-keepclassmembers class com.shihua.app.MainActivity$JsBridge {
   public *;
}
