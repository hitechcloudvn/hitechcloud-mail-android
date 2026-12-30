<div align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/icon-dark.png" />
    <img src=".github/assets/icon-light.png" alt="HiTechCloud Mail" width="128" height="128" />
  </picture>

  <h1>HiTechCloud Mail cho Android</h1>

  <p><a href="README.md">English</a> · <strong>Tiếng Việt</strong></p>

  <p><strong>Thư nhanh tức thì. Không thừa thứ gì.</strong></p>

  <p>
    Ứng dụng thư cho điện thoại, máy tính bảng và máy gập Android, viết bằng Kotlin và Jetpack Compose.<br />
    Dùng chung lõi thư với bản máy tính và iPhone, và thư nằm trên máy của bạn.
  </p>

  <p>
    <a href="#tính-năng">Tính năng</a> ·
    <a href="#tài-khoản">Tài khoản</a> ·
    <a href="#cài-đặt">Cài đặt</a> ·
    <a href="#quyền-riêng-tư">Quyền riêng tư</a> ·
    <a href="docs/development.md">Phát triển</a> ·
    <a href="https://support.hitechcloud.vn">Hỗ trợ</a>
  </p>
</div>

> **HiTechCloud Mail cho Android** là bản chỉnh sửa của một ứng dụng thư mã nguồn mở, do [HiTechCloud](https://hitechcloud.vn) đổi thương hiệu và phát hành theo cùng giấy phép GPL-3.0-or-later. Dự án gốc và tác giả được ghi trong [NOTICE](NOTICE), các thay đổi trong [CHANGES-HITECHCLOUD.md](CHANGES-HITECHCLOUD.md).

<p align="center">
  <img src=".github/assets/screens/vi-inbox-light.png" alt="Hộp thư đến, giao diện sáng" width="24%" />
  <img src=".github/assets/screens/vi-thread-dark.png" alt="Một cuộc trò chuyện đã ký số, giao diện tối" width="24%" />
  <img src=".github/assets/screens/vi-compose.png" alt="Soạn thư có tệp đính kèm" width="24%" />
  <img src=".github/assets/screens/vi-security.png" alt="Ký số và mã hoá bằng S/MIME hoặc OpenPGP" width="24%" />
</p>

## Tính năng

- **Mọi tài khoản một nơi.** Gmail, Microsoft, JMAP và mọi địa chỉ có IMAP, SMTP. Nhiều tài khoản cùng lúc, xem chung trong Tất cả hộp thư.
- **Hộp thư đến chia nhóm.** Cá nhân, Thông báo và Bản tin, hoặc Quan trọng và Khác, có số thư chưa đọc; hoặc để nguyên một danh sách.
- **Người gửi đã xác minh.** Logo thương hiệu (BIMI) kèm dấu xác minh khi chứng chỉ khẳng định logo là của họ. Kiểm tra chữ ký S/MIME, OpenPGP; ký và mã hoá bằng chứng chỉ của bạn.
- **Người gác cổng.** Thư đầu tiên từ người lạ chờ ngoài hộp thư đến, không thông báo, cho đến khi bạn nhận hoặc chặn.
- **Một chạm là xong.** Xong, Tạm ẩn, Xoá, Trả lời và Chuyển tiếp ngay cuối mỗi cuộc trò chuyện; vuốt để xử lý nhanh trong danh sách.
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
- **Không gửi số liệu sử dụng.** Các bản phát hành của HiTechCloud không gửi gì cả. Chi tiết ở [README tiếng Anh](README.md#telemetry).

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
