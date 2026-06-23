# Shihua · 安卓 APK（离线内嵌 WebView）

把单文件网页应用 `index.html` 原样打进一个原生 WebView 里 —— **核心功能完全离线、不申请存储权限、不连服务器**，和「纯本地」理念一致。唯一的例外：可选的「AI 周报(DeepSeek)」需要联网，因此声明了 `INTERNET` 权限；不开启 AI 时全程不联网。

- 数据存在 WebView 的 IndexedDB/localStorage（网页端自带三级降级，持久保存）
- 头像选图 / 导入备份：走系统文件选择器
- 导出备份：走系统「另存为」(SAF)，落到你选的位置
- 物理返回键：先让页面后退，到头再退出

---

## 一、需要装什么

只需要 **Android Studio**（自带 JDK 17 + Android SDK + Gradle，一装全有）：
- 下载：https://developer.android.com/studio
- 第一次打开工程，它会自动下载并配置 Gradle（本工程用 Gradle 8.9 + AGP 8.5.2，compileSdk 34，minSdk 26 = 安卓 8.0+）。

> 这台开发机没有安卓工具链，所以 APK 没法在这边直接编出来 —— 用 Android Studio 一键构建即可。

## 二、出 APK（最简单：调试包）

1. **同步最新网页**（只有改过根目录 `index.html` 才需要）：
   - Windows：`powershell -File android\sync-web.ps1`
   - 或：`bash android/sync-web.sh`
   （首次克隆已自带一份，可跳过。）
2. Android Studio → **Open** → 选 `android/` 这个文件夹 → 等它 Gradle Sync 完成。
3. 菜单 **Build → Build Bundle(s) / APK(s) → Build APK(s)**。
4. 完成后右下角弹窗点 **locate**，拿到：
   `android/app/build/outputs/apk/debug/app-debug.apk`
5. 把这个 `app-debug.apk` 传到手机，点开安装（需在系统里允许「安装未知来源应用」）。

调试包用的是 Android Studio 自带的 debug 签名，自己装、发给朋友装都行。

## 三、用命令行出包（可选，需已配置好 SDK）

```bash
cd android
# 首次没有 gradle wrapper jar 时，用本机 gradle 生成一次：gradle wrapper
./gradlew assembleDebug      # 产物同上：app/build/outputs/apk/debug/app-debug.apk
```

## 四、发布签名包（上架/长期分发再看）

调试包会过期、不适合正式分发。要发布版：

1. Android Studio → **Build → Generate Signed Bundle / APK → APK**。
2. 新建一个 keystore（**务必妥善保管**，以后更新必须用同一个），按引导选 `release`。
3. 产物在 `android/app/build/outputs/apk/release/`。

## 五、改了网页之后

根目录 `index.html` 是**唯一真源**。改完它，跑一次 `sync-web` 脚本把最新版同步进 `app/src/main/assets/`，再重新 Build 即可。

## 常见问题

- **打开工程提示 AGP 版本要升级**：点 Android Studio 的「Upgrade」助手按提示升即可，不影响功能。
- **Gradle 同步慢/失败**：多为网络问题，挂代理或换 Gradle 镜像后 `File → Sync Project with Gradle Files` 重试。
- **导出/导入/选头像没反应**：确认用的是本工程构建的包（这些走的是原生桥接，普通浏览器无关）。
- **AI「测试连接」失败、连不上接口**：本工程已加 `INTERNET` 权限并放开 file:// 页面的跨域访问，需**重新构建**安装新包；另确认手机有网、接口地址是 **https**（安卓默认禁止明文 http）。
- **图标在很老的机器上不显示**：本工程 minSdk 26，低于安卓 8.0 不支持；自适应图标在 8.0+ 正常。
