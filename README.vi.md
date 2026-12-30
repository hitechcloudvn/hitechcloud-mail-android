<p align="center"><img src="docs/presentation/images/banner-vi.png" alt="HiTechCloud Mail cho Android: Ứng dụng thư cho Android 10 trở lên, giữ thư ngay trên điện thoại"></p>

# HiTechCloud Mail cho Android

[English](README.md) · **Tiếng Việt**

Ứng dụng viết bằng Kotlin và Jetpack Compose cho tài khoản Gmail, Microsoft, JMAP, IMAP và SMTP. Ứng dụng nói chuyện thẳng với nhà cung cấp thư, lưu thư trong kho mã hoá trên máy và có 26 ngôn ngữ, gồm tiếng Việt. Dự án đang ở giai đoạn đầu, là bản chỉnh sửa của một dự án mã nguồn mở được ghi công ở bên dưới và trong NOTICE.

**Showcase**: [tính năng, luồng xử lý, thành phần](docs/presentation/SHOWCASE.vi.md) · **Bài giới thiệu**: [PowerPoint](docs/presentation/hitechcloud-mail-android-vi.pptx), [PDF](docs/presentation/hitechcloud-mail-android-vi.pdf)

**Hướng dẫn**: [giới thiệu](docs/vi/GIOI-THIEU.md), [sử dụng](docs/vi/HUONG-DAN-SU-DUNG.md), [kỹ thuật](docs/vi/KY-THUAT.md) · **Catalog**: [PDF](docs/presentation/hitechcloud-mail-android-catalog-vi.pdf) · **Slide đầy đủ**: [PowerPoint](docs/presentation/hitechcloud-mail-android-day-du-vi.pptx), [PDF](docs/presentation/hitechcloud-mail-android-day-du-vi.pdf) · **Sổ tay**: [PDF](docs/presentation/hitechcloud-mail-android-so-tay-ky-thuat-vi.pdf) · [Tất cả tài liệu](docs/vi/README.md)

<p align="center"><img src="docs/presentation/images/features-vi.png" alt="Bạn làm được gì: Hộp thư chia nhóm; Tạm ẩn và nhắc lại; Hoàn tác, gửi sau; Ký và mã hoá; Người gác cổng; Máy tính bảng, máy gập"></p>

<p align="center">
<img src=".github/assets/screens/en-inbox-light.png" width="32%" alt="Hộp thư đến, giao diện sáng">
<img src=".github/assets/screens/en-thread-dark.png" width="32%" alt="Cuộc trò chuyện có chữ ký, giao diện tối">
<img src=".github/assets/screens/vi-inbox-light.png" width="32%" alt="Hộp thư đến bằng tiếng Việt">
</p>

## Cách hoạt động

<p align="center"><img src="docs/presentation/images/flow-vi.png" alt="Tài khoản → Lõi thư → Kho mã hoá → Ứng dụng"></p>

## Nguồn gốc

> **HiTechCloud Mail** là bản chỉnh sửa của một dự án mã nguồn mở, do [HiTechCloud](https://hitechcloud.vn) đổi thương hiệu theo cùng giấy phép GPL-3.0-or-later. Dự án gốc và tác giả được ghi trong [NOTICE](NOTICE), các thay đổi trong [CHANGES-HITECHCLOUD.md](CHANGES-HITECHCLOUD.md).

## Tính năng

- **Mọi tài khoản một nơi.** Gmail, Microsoft, JMAP và mọi địa chỉ có IMAP, SMTP. Nhiều tài khoản cùng lúc, xem chung trong Tất cả hộp thư đến.
- **Mọi thứ trong tầm tay.** Thanh tìm kiếm ở đầu mỗi danh sách; hộp thư, tài khoản, nhãn và Cài đặt trong menu trượt từ bên trái; nút Soạn thư nổi ở góc dưới bên phải.
- **Hộp thư đến chia nhóm.** Cá nhân, Thông báo và Bản tin, hoặc Quan trọng và Khác, có số thư chưa đọc; hoặc để nguyên một danh sách.
- **Người gửi đã xác minh.** Logo thương hiệu (BIMI) kèm dấu xác minh khi chứng chỉ khẳng định logo là của họ. Kiểm tra chữ ký S/MIME, OpenPGP; ký và mã hoá bằng chứng chỉ của bạn.
- **Người gác cổng.** Thư đầu tiên từ người lạ chờ ngoài hộp thư đến, không thông báo, cho đến khi bạn nhận hoặc chặn.
- **Gom thư theo người gửi.** Bật trong Cài đặt › Giao diện: các cuộc trò chuyện với cùng một người hoặc dịch vụ nằm chung một hàng, để đọc, chuyển hoặc dọn cùng lúc.
- **Một chạm là xong.** Xong, Xoá và Đánh dấu chưa đọc ở đầu cuộc trò chuyện, Tạm ẩn trong menu Thêm; Trả lời, Trả lời tất cả và Chuyển tiếp ở cuối. Trong danh sách, chạm ngôi sao, vuốt, hoặc chạm ảnh người gửi để chọn nhiều thư.
- **Tạm ẩn và nhắc lại.** Đến lúc bạn chọn thư mới quay lại, hoặc chỉ nhắc khi chưa ai trả lời.
- **Soạn thư.** Gợi ý người nhận, chữ ký theo từng địa chỉ, định dạng, tệp đính kèm, hoàn tác gửi và gửi sau.
- **Mẫu thư và bộ lọc.** Lưu lại thư hay viết; thư mới tự sắp xếp theo người gửi, từ khoá hay tệp đính kèm.
- **Tìm kiếm, nhãn, chặn.** Tìm trong mọi tài khoản cùng lúc, nhãn dạng cây, chặn người gửi.
- **Giao diện.** Sáu bộ màu, sáng và tối; bố cục nhiều cột trên máy tính bảng và máy gập.
- **26 ngôn ngữ,** có tiếng Việt, theo ngôn ngữ của máy hoặc do bạn chọn.

Thông báo đẩy tức thì đã có trong mã nguồn nhưng chưa bật, vì HiTechCloud chưa vận hành máy chủ chuyển tiếp. Hiện ứng dụng kiểm tra thư mới trong nền mỗi 15 phút.

## Tài khoản

| Tài khoản | Cách kết nối |
| --- | --- |
| Gmail, Google Workspace | Đăng nhập Google qua HiTechCloud ID khi HiTechCloud mở tính năng này; trước lúc đó, chọn **Địa chỉ khác** và dùng [mật khẩu ứng dụng](https://myaccount.google.com/apppasswords) (IMAP và SMTP) |
| Outlook.com, Hotmail, Microsoft 365 | Đăng nhập Microsoft qua HiTechCloud ID, khi HiTechCloud mở tính năng này |
| Fastmail, Stalwart, máy chủ JMAP bất kỳ | JMAP, với mã API hoặc mật khẩu |
| iCloud, Yahoo, Zoho, máy chủ riêng của công ty | IMAP và SMTP, tự tìm máy chủ từ địa chỉ, với mật khẩu hoặc mật khẩu ứng dụng |

Chưa hỗ trợ: POP3, và Exchange qua EWS hoặc ActiveSync.

## Cài đặt

Ứng dụng chưa có trên Google Play. Mỗi [bản phát hành](https://github.com/hitechcloudvn/hitechcloud-mail-android/releases) có tệp APK để tự cài, cần Android 10 trở lên:

1. Tải tệp APK có chữ `debug-signed` (tệp `unsigned` dành cho người muốn tự ký).
2. Mở tệp, và cho phép trình duyệt hoặc trình quản lý tệp cài ứng dụng khi Android hỏi.

Tệp này ký bằng khoá thử nghiệm, chưa phải khoá phát hành của HiTechCloud, nên Android có thể cảnh báo. Khi có bản ký chính thức, bạn cần gỡ bản này rồi cài lại và thêm lại tài khoản; thư của bạn vẫn ở nhà cung cấp.

Muốn tự dựng, xem [hướng dẫn phát triển](docs/development.md) (tiếng Anh).

## Quyền riêng tư

- **Thư nằm trên điện thoại,** được mã hoá. Ứng dụng nói chuyện thẳng với nhà cung cấp thư của bạn. Khi đăng nhập Gmail hay Outlook, HiTechCloud ID giữ phiên đăng nhập và cấp quyền truy cập ngắn hạn cho ứng dụng; nội dung thư không đi qua đó.
- **Mật khẩu được niêm phong** bằng khoá trong Android Keystore, không vào bản sao lưu, không vào nhật ký.
- **Mọi kết nối đều qua TLS** và luôn kiểm tra chứng chỉ.
- **Không gửi số liệu sử dụng.** Các bản phát hành của HiTechCloud không gửi gì cả. Chi tiết ở [docs/telemetry.md](docs/telemetry.md).

## HiTechCloud Mail trên mọi thiết bị

| Thiết bị | Tải về | Ngôn ngữ |
| --- | --- | --- |
| [Mac, Windows, Linux](https://github.com/hitechcloudvn/hitechcloud-mail-desktop) | [Trang phát hành](https://github.com/hitechcloudvn/hitechcloud-mail-desktop/releases/latest), hoặc [Homebrew](https://github.com/hitechcloudvn/homebrew-tap) | 26 |
| [Android](https://github.com/hitechcloudvn/hitechcloud-mail-android) | [Trang phát hành](https://github.com/hitechcloudvn/hitechcloud-mail-android/releases) | 26 |
| [iPhone và iPad](https://github.com/hitechcloudvn/hitechcloud-mail-ios) | [Trang phát hành](https://github.com/hitechcloudvn/hitechcloud-mail-ios/releases) | 26 |
| [HarmonyOS](https://github.com/hitechcloudvn/hitechcloud-mail-harmony) | [Trang phát hành](https://github.com/hitechcloudvn/hitechcloud-mail-harmony/releases) (chưa chạy thử trên máy thật) | Anh, Việt |

Tất cả dùng chung một [lõi thư](https://github.com/hitechcloudvn/hitechcloud-mail-desktop-core) viết bằng Rust.

## Đóng góp

Xem [CONTRIBUTING.md](CONTRIBUTING.md). Phát hiện lỗ hổng bảo mật? Hãy báo riêng theo [SECURITY.md](SECURITY.md). Có câu hỏi? Liên hệ [HiTechCloud Support](https://support.hitechcloud.vn).

## Giấy phép

GPL-3.0-or-later ([LICENSE](LICENSE)), kèm điều khoản bổ sung cho các kho ứng dụng ([APP_STORE_EXCEPTION.md](APP_STORE_EXCEPTION.md)).

## Tài liệu dự án

[Giấy phép](LICENSE) · [Thông báo pháp lý](NOTICE) · [Chính sách bảo mật](SECURITY.md) · [Đóng góp](CONTRIBUTING.md) · [Quy tắc ứng xử](CODE_OF_CONDUCT.md) · [Hỗ trợ](SUPPORT.md) · [Nhật ký thay đổi](CHANGELOG.md)
