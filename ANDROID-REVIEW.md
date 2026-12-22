# Huawei Store Update • Security Hardening and Alignment Update

## Phạm vi và mức ưu tiên

- Cao — Kiểm tra lại danh sách đen khi đưa vào hàng đợi, sau khi tải xong, lúc cài từ lịch sử và từ thông báo. Không thu hồi phiên đã gửi cho Android.
- Trung bình — Giới hạn FileProvider vào cache/Downloads nội bộ. Chỉ gửi Intent của chế độ App Manager tới hai package được hỗ trợ. Đặt dịch vụ WorkManager ở chế độ riêng tư ngay trong manifest chính.
- Trung bình — Chỉ hủy đăng ký callback khi đã khởi tạo để tránh lỗi khi dữ liệu cài đặt bị thiếu.

## Kiểm tra

Đã kiểm tra tĩnh exported trong manifest chính, quyền của receiver và provider công khai, phạm vi paths.xml. Chưa kiểm tra manifest hợp nhất. AAPT2 đã biên dịch tài nguyên chính. Bốn kiểm thử SaiSplitsTest đạt trên JVM, không bao phủ thay đổi Android lần này. Gradle lỗi FileLockContentionHandler và ADB không mở được socket. Chưa có APK mới.

Trên thiết bị, thêm một gói vào danh sách đen khi đang tải rồi thử cài từ thông báo và lịch sử. Trình cài phải bỏ qua. Gỡ chặn, thử lại với phiên Android, Shizuku và App Manager. Kiểm tra khi dịch vụ Shizuku dừng và khi từ chối miễn tối ưu pin.

## Tệp thay đổi

Không thêm thư viện.

- app/src/main/AndroidManifest.xml
- app/src/main/java/com/aurora/store/data/activity/InstallActivity.kt
- app/src/main/java/com/aurora/store/data/helper/DownloadHelper.kt
- app/src/main/java/com/aurora/store/data/installer/AMInstaller.kt
- app/src/main/java/com/aurora/store/data/installer/AppInstaller.kt
- app/src/main/java/com/aurora/store/data/work/DownloadWorker.kt
- app/src/main/java/com/aurora/store/viewmodel/downloads/DownloadsViewModel.kt
- app/src/main/res/xml/paths.xml

## Bản vá

```diff
--- a/app/src/main/AndroidManifest.xml
+++ b/app/src/main/AndroidManifest.xml
@@ -135,6 +135,7 @@
         <!-- DownloadWorker -->
         <service
             android:name="androidx.work.impl.foreground.SystemForegroundService"
+            android:exported="false"
             android:foregroundServiceType="dataSync"
             tools:node="merge" />
 
--- a/app/src/main/java/com/aurora/store/data/activity/InstallActivity.kt
+++ b/app/src/main/java/com/aurora/store/data/activity/InstallActivity.kt
@@ -16,6 +16,7 @@
 import com.aurora.store.data.installer.SessionInstaller
 import com.aurora.store.data.room.download.Download
 import dagger.hilt.android.AndroidEntryPoint
+import com.aurora.store.data.providers.BlacklistProvider
 import javax.inject.Inject
 
 @AndroidEntryPoint
@@ -23,6 +24,9 @@
 
     @Inject
     lateinit var sessionInstaller: SessionInstaller
+
+    @Inject
+    lateinit var blacklistProvider: BlacklistProvider
 
     private lateinit var sessionCallback: SessionCallback
 
@@ -33,6 +37,10 @@
         val download =
             IntentCompat.getParcelableExtra(intent, Constants.PARCEL_DOWNLOAD, Download::class.java)
 
+        if (download != null && blacklistProvider.isBlacklisted(download.packageName)) {
+            finish()
+            return
+        }
         if (download != null) {
             sessionCallback = object : SessionCallback() {
                 override fun onCreated(sessionId: Int) {}
@@ -59,7 +67,9 @@
     }
 
     override fun onDestroy() {
-        packageManager.packageInstaller.unregisterSessionCallback(sessionCallback)
+        if (::sessionCallback.isInitialized) {
+            packageManager.packageInstaller.unregisterSessionCallback(sessionCallback)
+        }
         super.onDestroy()
     }
 
--- a/app/src/main/java/com/aurora/store/data/helper/DownloadHelper.kt
+++ b/app/src/main/java/com/aurora/store/data/helper/DownloadHelper.kt
@@ -273,6 +273,7 @@
      * gone, falls through and is (re)enqueued.
      */
     private suspend fun enqueue(download: Download) {
+        if (appInstaller.isBlocked(download.packageName)) return
         val existing = getDownload(download.packageName)
         if (existing != null && existing.versionCode == download.versionCode) {
             if (existing.canInstall(context)) {
@@ -294,6 +295,7 @@
     }
 
     suspend fun installPending(packageName: String): Boolean {
+        if (appInstaller.isBlocked(packageName)) return false
         val existing = getDownload(packageName) ?: return false
         if (!existing.canInstall(context)) {
             // Auto-delete may have removed the APKs after an earlier install attempt. Nothing
--- a/app/src/main/java/com/aurora/store/data/installer/AMInstaller.kt
+++ b/app/src/main/java/com/aurora/store/data/installer/AMInstaller.kt
@@ -14,6 +14,7 @@
 import com.aurora.store.data.model.Installer
 import com.aurora.store.data.model.InstallerInfo
 import com.aurora.store.data.room.download.Download
+import com.aurora.store.util.PackageUtil.isInstalled
 import com.aurora.store.util.PackageUtil.isSharedLibraryInstalled
 import com.aurora.store.util.PathUtil
 import dagger.hilt.android.qualifiers.ApplicationContext
@@ -72,6 +73,7 @@
 
     private fun install(files: List<File>) {
         val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
+            setPackage(if (isInstalled(context, AM_PACKAGE_NAME)) AM_PACKAGE_NAME else AM_DEBUG_PACKAGE_NAME)
             type = "application/x-apks"
             flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
             putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(files.map { getUri(it) }))
--- a/app/src/main/java/com/aurora/store/data/installer/AppInstaller.kt
+++ b/app/src/main/java/com/aurora/store/data/installer/AppInstaller.kt
@@ -31,6 +31,7 @@
 import com.aurora.store.util.Preferences
 import com.aurora.store.util.Preferences.PREFERENCE_DHIZUKU_ATTRIBUTED_INSTALLS
 import com.aurora.store.util.Preferences.PREFERENCE_INSTALLER_ID
+import com.aurora.store.data.providers.BlacklistProvider
 import com.aurora.store.util.Preferences.PREFERENCE_PLAY_ATTRIBUTED_INSTALLS
 import com.topjohnwu.superuser.Shell
 import dagger.hilt.android.qualifiers.ApplicationContext
@@ -43,6 +44,7 @@
 @Singleton
 class AppInstaller @Inject constructor(
     @ApplicationContext private val context: Context,
+    private val blacklistProvider: BlacklistProvider,
     private val sessionInstaller: SessionInstaller,
     private val nativeInstaller: NativeInstaller,
     private val rootInstaller: RootInstaller,
@@ -344,6 +346,9 @@
     private val defaultInstaller: IInstaller
         get() = sessionInstaller
 
+    // The user may have changed the blacklist while the download was queued.
+    fun isBlocked(packageName: String): Boolean = blacklistProvider.isBlacklisted(packageName)
+
     fun getMicroGInstaller(): IInstaller = microGInstaller
 
     /**
--- a/app/src/main/java/com/aurora/store/data/work/DownloadWorker.kt
+++ b/app/src/main/java/com/aurora/store/data/work/DownloadWorker.kt
@@ -346,6 +346,10 @@
         Log.i(TAG, "Finished downloading & verifying ${download.packageName}")
         notifyStatus(DownloadStatus.COMPLETED)
 
+        if (appInstaller.isBlocked(download.packageName)) {
+            Log.i(TAG, "Skipping blocked package ${download.packageName}")
+            return Result.success()
+        }
         return onSuccess()
     }
 
--- a/app/src/main/java/com/aurora/store/viewmodel/downloads/DownloadsViewModel.kt
+++ b/app/src/main/java/com/aurora/store/viewmodel/downloads/DownloadsViewModel.kt
@@ -88,6 +88,7 @@
     }
 
     fun install(download: Download) {
+        if (appInstaller.isBlocked(download.packageName)) return
         try {
             appInstaller.getPreferredInstaller(notifyOnFallback = true).install(download)
         } catch (exception: Exception) {
--- a/app/src/main/res/xml/paths.xml
+++ b/app/src/main/res/xml/paths.xml
@@ -3,13 +3,5 @@
   ~ SPDX-License-Identifier: GPL-3.0-or-later
   -->
 <paths>
-    <files-path
-        name="files"
-        path="." />
-    <cache-path
-        name="cache"
-        path="." />
-    <external-path
-        name="external_files"
-        path="." />
-</paths>+    <cache-path name="apk_downloads" path="Downloads/" />
+</paths>

```
