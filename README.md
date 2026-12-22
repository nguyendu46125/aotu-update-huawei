# Huawei Store Update

[![Miễn phí](https://img.shields.io/badge/Mi%E1%BB%85n_ph%C3%AD-0A7A52)](https://github.com/nguyendu46125/aotu-update-huawei/releases/latest)
[![Giấy phép GPL v3](https://img.shields.io/badge/License-GPL_v3-2454A6)](LICENSE)

Huawei Store Update là ứng dụng **miễn phí, mã nguồn mở** giúp kiểm tra và cập nhật ứng dụng trên Huawei và các thiết bị Android 10 trở lên. Ứng dụng hỗ trợ cài APK chia nhỏ bằng mã nguồn SAI và cài nền khi Shizuku đang chạy và đã được cấp quyền.

**[Tải bản mới nhất kèm Shizuku](https://github.com/nguyendu46125/aotu-update-huawei/releases/latest)**

Đây là bản tùy chỉnh độc lập dựa trên Aurora Store và SAI, không phải sản phẩm chính thức của Huawei.

## Giấy phép

Bạn có thể sử dụng miễn phí, nghiên cứu, sửa đổi và chia sẻ mã nguồn theo các điều khoản của [GNU GPL v3](LICENSE). Phần mã tích hợp từ SAI giữ nguyên [giấy phép và các điều khoản bổ sung của SAI](LICENSES/SAI-GPL-3.0.txt). Shizuku được đóng gói riêng theo [Apache 2.0](https://github.com/RikkaApps/Shizuku/blob/v13.6.0/LICENSE).

## Khởi động Shizuku

**Không có máy tính vẫn dùng được Huawei Store Update.** Chọn **Trình cài đặt phiên** và xác nhận khi Android yêu cầu. Nếu muốn cài nền bằng Shizuku, giải nén gói Release, cài cả hai APK và chọn cách khởi động theo thiết bị.

| Thiết bị | Có cần máy tính để khởi động Shizuku? |
|---|---|
| Huawei ELS-N39 chạy Android 10, chưa root | Có. Dùng ADB qua USB mỗi lần khởi động lại điện thoại hoặc khi Shizuku dừng. |
| Android 11 trở lên có Gỡ lỗi không dây | Không. Ghép nối ngay trên điện thoại qua Wi-Fi. |
| Máy đã root | Không. Trong Shizuku chọn **Bắt đầu** ở mục dành cho thiết bị đã root. |

### Không dùng máy tính trên Android 11 trở lên

1. Kết nối Wi-Fi, mở Shizuku, cho phép thông báo và chọn **Ghép nối**.
2. Mở **Tùy chọn nhà phát triển → Gỡ lỗi không dây**. Bật tính năng này và chọn **Ghép nối thiết bị bằng mã ghép nối**.
3. Nhập mã vào thông báo của Shizuku, rồi quay lại Shizuku và nhấn **Bắt đầu**. Sau khi khởi động lại điện thoại, thường chỉ cần bật lại gỡ lỗi không dây và nhấn **Bắt đầu**.

Nếu máy không có mục Gỡ lỗi không dây, dùng cách USB bên dưới.

### Dùng máy tính và cáp USB

1. Cài [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools) trên máy tính. Mở Terminal hoặc PowerShell trong thư mục `platform-tools`.
2. Trên điện thoại, vào **Cài đặt → Giới thiệu điện thoại** và chạm 7 lần vào **Số bản dựng** để bật tùy chọn nhà phát triển. Trên Huawei, vào **Hệ thống và cập nhật → Tùy chọn nhà phát triển** và bật **Gỡ lỗi USB**.
3. Cắm cáp truyền dữ liệu, mở khóa điện thoại và chạy hai lệnh bên dưới lần lượt. Chỉ đồng ý cho phép gỡ lỗi trên máy tính bạn tin tưởng. Nếu thấy `unauthorized`, xác nhận trên điện thoại rồi chạy lại lệnh đầu cho đến khi trạng thái là `device`.

**Windows PowerShell**

```powershell
.\adb.exe devices
.\adb.exe shell
```

**Linux và macOS**

```sh
./adb devices
./adb shell
```

Nếu đã thêm ADB vào PATH, dùng `adb devices` và `adb shell` ở bất kỳ thư mục nào.

**Sau khi vào shell Android**, chạy lần lượt các dòng sau cho [Shizuku 13.6.0](https://github.com/RikkaApps/Shizuku/releases/tag/v13.6.0) đi kèm. Nếu Shizuku đã chạy thì bỏ qua bước này.

```sh
apk=$(pm path moe.shizuku.privileged.api)
apk=${apk#package:}
"${apk%/*}"/lib/*/libshizuku.so
exit
```

Mở Shizuku và kiểm tra trạng thái **Shizuku đang chạy**. Lúc này có thể rút cáp. Nếu gặp `No such file or directory`, kiểm tra đã cài Shizuku và dùng lệnh hiện trong **Shizuku → Xem lệnh** cho đúng phiên bản.

**Cách nhanh cho máy ARM64 khi đã tải mã nguồn** — Trên Linux hoặc macOS có ADB trong PATH, mở Terminal tại thư mục chứa [start-shizuku.sh](start-shizuku.sh) rồi chạy lệnh dưới đây thay cho bước vào shell Android. Nếu chỉ tải ZIP chứa hai APK thì dùng hướng dẫn USB ở trên.

```sh
sh ./start-shizuku.sh
```

### Bật cài nền trong Huawei Store Update

Vào **Thiết đặt → Cài đặt → Phương thức cài đặt → Cài đặt bằng Shizuku**. Xác nhận quyền cho đúng ứng dụng nếu bạn tin tưởng bản đã cài. Bản Debug và Release cần cấp quyền riêng.

Nếu đã tải xong nhưng chưa cài được, kiểm tra Shizuku còn chạy, khởi động lại dịch vụ nếu cần rồi vào **Tải xuống** để thử cài lại. Xem thêm [hướng dẫn chính thức của Shizuku](https://shizuku.rikka.app/guide/setup/).

## Tạo APK
 
Trên Linux, chạy `./gradlew :app:exportHuaweiStoreUpdate` trong thư mục này. Nếu terminal đang dùng Java 11, script tự tìm JDK mới hơn trong bộ nhớ đệm Gradle hoặc thư mục cài Java. Gradle có thể tải JDK 21 cho bước biên dịch khi có Internet. Kiểm tra bằng `./gradlew --version`.

1. Clone kho mã hoặc giải nén ZIP từ GitHub. Mở Android Studio hỗ trợ Android Gradle Plugin 9.5.3, chọn File → Open và chọn thư mục chứa settings.gradle.kts.
2. Trong Tools → SDK Manager cài Android SDK Platform 37. Cài JDK 21 và chọn trong Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK. Dự án dùng Gradle Wrapper 9.6.0. Không cần tải Git hay giải nén hai kho nguồn lần nữa.
3. Bật mạng, chọn File → Sync Project with Gradle Files. Gradle cần Google Maven, Maven Central, Gradle Plugin Portal và JitPack cùng các nguồn trong settings.gradle.kts.
4. Chọn **debug** để chạy thử hoặc **release** để ký APK phát hành (vn.may.market). Dùng cùng khóa ký với APK trước nếu muốn cài đè.
5. Trong Terminal tại thư mục gốc của dự án chạy lệnh phù hợp. Lệnh kiểm tra phần xử lý split rồi tạo APK.

Windows PowerShell

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.aurora.store.data.installer.SaiSplitsTest" :app:exportHuaweiStoreUpdate
```

Linux hoặc macOS

```sh
sh gradlew :app:testDebugUnitTest --tests "com.aurora.store.data.installer.SaiSplitsTest" :app:exportHuaweiStoreUpdate
```

6. Khi thấy BUILD SUCCESSFUL, chép `app/build/outputs/Huawei Store Update/Huawei Store Update.apk` sang điện thoại. Mở bằng ứng dụng Tệp, cấp quyền cài từ nguồn này nếu được hỏi. Bản debug dùng khóa cục bộ của máy build. Giữ cùng khóa nếu muốn cài đè các bản sau. Không dùng bản debug để phát hành.

## Thiết lập một lần trên Huawei

1. Mở Huawei Store Update, hoàn thành màn hình giới thiệu. Cho phép cài ứng dụng từ nguồn này, thông báo và **Cho phép chạy nền** (miễn tối ưu pin). Không cần chọn thư mục, xuất tệp từ Aurora hoặc cài thêm SAI. Chọn Truy cập tất cả tệp rồi bật quyền cho Huawei Store Update trong Cài đặt Android và quay lại. Android 10 dùng hộp thoại cấp quyền bộ nhớ. Quyền này là tùy chọn.
2. Đăng nhập trong bản mới. Phiên đăng nhập của Aurora gốc không được chuyển sang. Nếu có thông báo cần tài khoản để tra cứu hàng loạt, đăng nhập tài khoản được hỗ trợ. Phiên ẩn danh bị giới hạn có thể không tra cứu được cập nhật.
3. Để cài nền, làm theo mục [Khởi động Shizuku](#khởi-động-shizuku).
4. Trong phần Cập nhật → Tự động cập nhật ứng dụng, kiểm tra đã chọn **Tự động kiểm tra & cài đặt các bản cập nhật có sẵn**. Nếu chỉ thấy thông báo, kiểm tra miễn tối ưu pin trước rồi chọn lại chế độ này. Trong quản lý khởi chạy ứng dụng của EMUI, cho phép tự khởi chạy và chạy nền cho ứng dụng và Shizuku nếu các tùy chọn đó có trên máy.
5. Đặt danh sách đen trước khi cập nhật. Thử trước với một app nhỏ có bản mới. Có thể dùng Cập nhật tất cả trên tab Cập nhật. Sau thiết lập, WorkManager kiểm tra định kỳ 3 giờ theo mặc định, khi pin không yếu và có mạng không tính phí lưu lượng. Không bắt buộc máy ở trạng thái rảnh. Android có thể trì hoãn công việc. Không buộc dừng ứng dụng.
6. Không có Shizuku, chọn Trình cài đặt phiên. Nếu Android không cho phép cài im lặng, Aurora thông báo để bạn thao tác. SAI không cấp quyền cài ngầm. Ứng dụng khác chữ ký, bị loại theo bộ lọc, thiếu dữ liệu OBB hoặc không được ROM hỗ trợ có thể không cập nhật tự động.

## Phạm vi thay đổi

- AuroraStore-master.zip, commit 425156ec0f96de17a07e97a3fee2735b54cff172, phiên bản 4.8.6. Giữ tài khoản, giao diện Aurora, tra cứu Google Play, hàng đợi tải, kiểm tra chứng chỉ, trình cài và WorkManager. Tab Cập nhật mở đầu tiên. ID vn.may.market.debug cho debug. Tắt nguồn tự cập nhật chính ứng dụng từ APK Aurora chính thức. Giữ bộ lọc mặc định của Aurora, bao gồm loại ứng dụng F-Droid.
- SAI-master.zip, commit 55505d231b1390e824d1cc0c8f4fa35fd4677105. Bốn lớp Java nguyên bản dưới app/src/main/java/com/aefyr/sai/model. SaiSplits.kt chuyển logic ghi từng phần của RootlessSaiPackageInstaller sang Kotlin. SessionInstaller và ShizukuInstaller dùng chung nguồn này để truyền dữ liệu trực tiếp từ bản tải nội bộ của chính ứng dụng. Không mở giao diện SAI, không quét Download.
- Kiểm tra danh sách đen cục bộ trước khi lên hàng đợi. Nếu một tác vụ thêm vào hàng đợi lỗi, xử lý các app tiếp theo. Xem chi tiết trạng thái ở giao diện tải và thông báo của Aurora. Không có hộp tổng kết riêng của bản 1.1.
- Xem [tài liệu Aurora Store](README-Aurora.md) và [các giấy phép thành phần](LICENSES/).
- Đã chạy riêng bốn kiểm thử SaiSplitsTest trên JVM và biên dịch tài nguyên chính bằng AAPT2. Chưa kiểm thử Gradle đầy đủ, đăng nhập thực tế, Shizuku hoặc điện thoại Huawei.

## Đóng góp

Mọi người đều có thể [gửi pull request](CONTRIBUTING.md) để chủ kho duyệt.
