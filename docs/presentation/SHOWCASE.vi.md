<p align="center"><img src="images/banner-vi.png" alt="HiTechCloud Mail cho Android"></p>

# Showcase: HiTechCloud Mail cho Android

[English](SHOWCASE.md) · **Tiếng Việt** · [Về README](../../README.vi.md)

Ứng dụng thư cho Android 10 trở lên, giữ thư ngay trên điện thoại.

Tải về: [PowerPoint](hitechcloud-mail-android-vi.pptx) · [PDF](hitechcloud-mail-android-vi.pdf) · Slide đầy đủ: [PowerPoint](hitechcloud-mail-android-day-du-vi.pptx), [PDF](hitechcloud-mail-android-day-du-vi.pdf) · [Catalog](hitechcloud-mail-android-catalog-vi.pdf) · [Sổ tay](hitechcloud-mail-android-so-tay-ky-thuat-vi.pdf) · [Hướng dẫn](../vi/README.md)

## Đọc thư không qua trung gian

| Trước đây | Với dự án này |
| --- | --- |
| Nhiều ứng dụng đọc hộp thư trên máy chủ của họ | Ứng dụng kết nối thẳng tới nhà cung cấp thư |
| Bản tin lấp mất thư cá nhân | Hộp thư chia nhóm Cá nhân, Thông báo và Bản tin |
| Người gửi giả trông như thật | Kiểm tra logo BIMI, chữ ký S/MIME và OpenPGP |

## Bạn làm được gì

<img src="images/features-vi.png" alt="Hộp thư chia nhóm; Tạm ẩn và nhắc lại; Hoàn tác, gửi sau; Ký và mã hoá; Người gác cổng; Máy tính bảng, máy gập">

## Hình ảnh thực tế

**Hộp thư đến, giao diện sáng**

<img src="../../.github/assets/screens/en-inbox-light.png" alt="Hộp thư đến, giao diện sáng">

**Cuộc trò chuyện có chữ ký, giao diện tối**

<img src="../../.github/assets/screens/en-thread-dark.png" alt="Cuộc trò chuyện có chữ ký, giao diện tối">

**Hộp thư đến bằng tiếng Việt**

<img src="../../.github/assets/screens/vi-inbox-light.png" alt="Hộp thư đến bằng tiếng Việt">

## Từ máy chủ đến màn hình

<img src="images/flow-vi.png" alt="Tài khoản → Lõi thư → Kho mã hoá → Ứng dụng">

## Dự án gồm những gì

| Thành phần | Nhiệm vụ |
| --- | --- |
| app/ | Ứng dụng Android: Kotlin, Jetpack Compose |
| Lõi thư | Dựng sẵn từ hitechcloud-mail-core, đối chiếu SHA-256 |
| Phần nhận thông báo đẩy | Có sẵn, tắt cho tới khi có máy chủ chuyển tiếp |
| docs/ | Hướng dẫn phát triển, kiến trúc và số liệu sử dụng |

## Cách cài

1. Tải APK debug-signed ở trang phát hành
2. Cho phép trình duyệt cài ứng dụng khi Android hỏi
3. Thêm tài khoản. Gmail tạm thời cần mật khẩu ứng dụng
4. Bật Người gác cổng và chia nhóm cho từng tài khoản trong Cài đặt

```bash
gh repo clone hitechcloudvn/hitechcloud-mail-android
cd hitechcloud-mail-android

# JDK 17 and the Android SDK, no Rust needed
./gradlew installDebug

# look around with sample mail, no account
adb shell am start -n vn.hitechcloud.mail/.MainActivity \
  --ez signedIn true
```

## Tình trạng hiện tại

- **Chữ ký thử nghiệm.** APK ký bằng khoá thử. Bản sau dùng khoá khác thì phải gỡ ra cài lại
- **Kiểm tra mỗi 15 phút.** Thông báo đẩy chưa chạy nên thư trong nền đến theo chu kỳ
- **Chưa có trên Google Play.** Cài thủ công từ trang phát hành
- **Không có POP3, Exchange EWS.** ActiveSync cũng chưa được hỗ trợ

## Xem trước bài giới thiệu

[<img src="images/deck-vi.png" alt="Xem trước bài giới thiệu">](hitechcloud-mail-android-vi.pdf)
