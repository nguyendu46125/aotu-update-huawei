# Đóng góp cho Huawei Store Update

Mọi người đều có thể gửi pull request. Chủ kho @nguyendu46125 xem xét thay đổi trước khi gộp vào `main`.

1. Fork kho và tạo nhánh từ `main`.
2. Chạy `./gradlew :app:assembleDebug :app:testDebugUnitTest` với JDK 21 và Android SDK 37.
3. Mở pull request về nhánh `main`. Mô tả thay đổi, cách kiểm thử và phiên bản Android đã thử. Nêu rõ nếu thay đổi liên quan đến quyền, Shizuku hoặc cài đặt ứng dụng.

Không gửi khóa ký, mật khẩu, token, APK hoặc nhật ký chứa thông tin cá nhân.
