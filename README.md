# Chặn App 5 Phút

App Android (Kotlin thuần, không dùng thư viện ngoài) để tự giới hạn thời gian dùng
một số app. Chọn app muốn chặn trong danh sách, khi mở app đó vẫn dùng bình thường,
nhưng nếu ở LIÊN TỤC trong app đó đủ 5 phút thì tự động bị đưa về Home. Nếu bạn
thoát ra rồi quay lại trước khi hết 5 phút, đồng hồ được tính lại từ đầu. Muốn dùng
tiếp thì phải tự mở lại app đó (tính là 1 phiên 5 phút mới).

App KHÔNG tự chọn app nào để chặn — bạn tự tick app nào muốn chặn trong danh sách,
nên các app ngân hàng cứ để trống (không tick) là dùng bình thường, không bị ảnh hưởng.

## 1. Build APK

Máy build cần có Android Studio (đã kèm sẵn JDK 17 + Android SDK, không cần cài thêm gì).

1. Mở Android Studio → **File > Open** → chọn thư mục `D:\APPBLOCK5MINUTE`.
2. Đợi Gradle sync xong (lần đầu sẽ tự tải Gradle wrapper + SDK components cần thiết,
   cần internet). Nếu Android Studio hỏi "Upgrade Gradle Plugin" thì bấm đồng ý.
3. Cắm điện thoại Xiaomi qua USB, bật **Cài đặt > Về điện thoại** bấm 7 lần vào
   "Phiên bản MIUI" để mở Developer Options, vào **Cài đặt dành cho nhà phát triển**
   bật **USB Debugging** (và **Cài đặt qua USB** nếu có).
4. Trong Android Studio bấm nút **Run ▶** để cài thẳng lên máy, hoặc
   **Build > Build Bundle(s)/APK(s) > Build APK(s)** để lấy file APK trong
   `app/build/outputs/apk/debug/app-debug.apk` rồi tự copy qua điện thoại cài.

Không cần đăng ký tài khoản, không cần đưa lên Play Store — cài trực tiếp (sideload)
là đủ dùng cho mục đích cá nhân.

## 2. Cấp quyền sau khi cài (bắt buộc để hoạt động đúng)

Mở app, sẽ có 3 nút ở trên cùng, bấm lần lượt:

1. **Bật quyền theo dõi ứng dụng** → mở Settings > Accessibility → tìm "Chặn App 5 Phút"
   → bật lên. Đây là quyền BẮT BUỘC, không có quyền này app không biết bạn đang mở
   app nào để đếm giờ.
2. **Tắt tối ưu hoá pin cho app này** → chọn "Không tối ưu hoá / Allow" để Android
   không tự tắt app ngầm.
3. **Cài đặt Tự khởi động (Xiaomi)** → bật công tắc "Chặn App 5 Phút" trong danh sách
   Tự khởi động (Autostart) của MIUI.

### Riêng cho Xiaomi Note 11T Pro (MIUI/Poco), làm thêm 2 bước sau để app không bị hệ thống dọn:

- **Cài đặt > Pin & hiệu năng > Tiết kiệm pin cho từng app** → tìm "Chặn App 5 Phút"
  → chọn **Không hạn chế**.
- Mở màn hình **Recents (app gần đây)**, tìm thẻ app "Chặn App 5 Phút" (nếu có),
  nhấn giữ và bấm biểu tượng **khoá (lock)** để MIUI không tắt khi bạn vuốt "Xoá tất cả".

> Lưu ý kỹ thuật: AccessibilityService không hiển thị trong danh sách Recents (không
> có Activity/task nào chạy), nên thao tác "vuốt xoá app gần đây" không tắt được nó
> trong điều kiện bình thường. Việc bật Autostart + bỏ giới hạn pin ở trên chỉ nhằm
> tránh trường hợp trình dọn RAM của MIUI kill toàn bộ tiến trình app trong lúc máy
> ít RAM. Đây là giới hạn chung của Android/MIUI, không có app nào (kể cả AppLock,
> Digital Wellbeing...) đảm bảo 100% sống sót nếu người dùng chủ động vào App Info
> bấm "Buộc dừng" hoặc gỡ quyền Accessibility.

## 3. Cách hoạt động (tóm tắt kỹ thuật)

- `MainActivity`: liệt kê toàn bộ app có icon trong màn hình chính (dùng
  `queryIntentActivities` với `ACTION_MAIN`/`CATEGORY_LAUNCHER`, không cần quyền
  `QUERY_ALL_PACKAGES`), lưu danh sách app bị chặn vào `SharedPreferences`.
- `BlockAccessibilityService`: lắng nghe sự kiện `TYPE_WINDOW_STATE_CHANGED` để biết
  app nào đang hiển thị. Nếu app đó nằm trong danh sách bị chặn, đặt hẹn giờ 5 phút
  (`Handler.postDelayed`). Nếu người dùng chuyển sang app/màn hình khác trước khi hết
  giờ, hẹn giờ bị huỷ (reset). Nếu hết 5 phút mà vẫn ở trong app đó, gọi
  `performGlobalAction(GLOBAL_ACTION_HOME)` để đưa về màn hình chính.
- Không có notification, không có màn hình chặn màu mè — đúng yêu cầu "nhẹ nhất
  có thể".
