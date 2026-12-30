# Giới thiệu HiTechCloud Mail cho Android

HiTechCloud Mail cho Android là ứng dụng đọc và gửi thư cho điện thoại, máy gập và máy tính bảng chạy Android 10 trở lên. Ứng dụng kết nối thẳng tới nhà cung cấp thư của bạn và giữ một bản sao thư đã mã hoá trên máy.

Tài liệu này viết cho bản 0.1.8-hitechcloud.1. Dự án đang ở giai đoạn đầu: bạn cài bằng tệp APK, ứng dụng chưa có trên Google Play.

## Dành cho ai

- **Người có nhiều hộp thư.** Xem chung mọi hộp thư đến, hoặc chia tài khoản thành từng Không gian như Công việc và Cá nhân.
- **Công ty có máy chủ thư riêng.** Kết nối bằng IMAP và SMTP, hoặc JMAP nếu máy chủ hỗ trợ.
- **Người cần ký số và mã hoá thư.** Có OpenPGP và S/MIME.
- **Đội kỹ thuật muốn tự dựng ứng dụng.** Toàn bộ mã nguồn được công khai theo giấy phép GPL.

IMAP là cách ứng dụng đọc thư trên máy chủ, SMTP là cách gửi thư đi. JMAP là chuẩn mới hơn, làm cả hai việc.

## Ứng dụng làm được gì

| Việc | Tính năng |
| --- | --- |
| Xem nhiều hộp thư | Tất cả hộp thư đến, Không gian, màu cho từng tài khoản |
| Giảm thư gây xao nhãng | Danh mục hộp thư đến, Người gác cổng, Gom thư theo người gửi, chặn người gửi, huỷ đăng ký bản tin |
| Xử lý thư sau | Tạm ẩn, lời nhắc khi không ai trả lời |
| Sắp xếp tự động | Bộ lọc theo người gửi, người nhận, tiêu đề, từ khoá, tệp đính kèm |
| Tìm thư | Tìm trong mọi tài khoản cùng lúc, có từ khoá như `from:` và `has:attachment` |
| Viết thư | Gợi ý người nhận, định dạng, mẫu thư, chữ ký, tệp đính kèm tới 25 MB |
| Gửi an toàn hơn | Hoàn tác gửi, Gửi sau, ký số, mã hoá |
| Nhận biết người gửi | Logo doanh nghiệp, dấu người gửi đã xác minh, kiểm tra chữ ký |
| Đổi giao diện | Sáu bộ màu, bản sáng và tối, 26 ngôn ngữ |
| Dùng màn hình lớn | Nhiều cột trên máy tính bảng và máy gập, phím tắt cho bàn phím cứng |

<p><img src="images/ba-man-hinh.jpg" width="720" alt="Hộp thư đến, cuộc trò chuyện có chữ ký số và màn hình soạn thư"></p>

Ảnh chụp từ ứng dụng chạy trên máy giả lập với thư mẫu, theo bố cục có từ bản 0.1.7.

## Kết nối được với tài khoản nào

| Tài khoản | Cách kết nối hiện nay |
| --- | --- |
| Gmail, Google Workspace | Chọn Địa chỉ khác và dùng mật khẩu ứng dụng. Đăng nhập Google qua HiTechCloud ID chỉ dùng được khi HiTechCloud mở tính năng này |
| Outlook.com, Hotmail, Microsoft 365 | Đăng nhập Microsoft qua HiTechCloud ID, khi HiTechCloud mở tính năng này |
| Fastmail | JMAP, bằng mã API |
| Stalwart và máy chủ JMAP khác | JMAP, bằng mật khẩu hoặc mã API |
| iCloud, Yahoo, Zoho, máy chủ của công ty | IMAP và SMTP, bằng mật khẩu hoặc mật khẩu ứng dụng |

Mật khẩu ứng dụng là mật khẩu riêng cho một ứng dụng, bạn tạo ở trang của nhà cung cấp thư.

## Thư của bạn được bảo vệ ra sao

- Ứng dụng kết nối thẳng tới nhà cung cấp thư. Nội dung thư không đi qua máy chủ HiTechCloud.
- Mọi kết nối dùng TLS (mã hoá đường truyền) và luôn kiểm tra chứng chỉ.
- Thư trên máy nằm trong cơ sở dữ liệu có mã hoá. Mật khẩu được niêm phong bằng khoá trong Android Keystore, kho khoá của Android.
- Mã lệnh trong thư không được chạy. Pixel theo dõi, tức ảnh nhỏ dùng để biết bạn đã mở thư, không được tải.
- Các bản phát hành của HiTechCloud không gửi số liệu sử dụng.

## Những điều chưa có

- **Chưa có trên Google Play.** Tệp APK phát hành ký bằng khoá thử nghiệm, nên Android có thể cảnh báo và bản sau có thể không cài đè được.
- **Chưa có thông báo đẩy.** Khi ứng dụng đóng, thư được kiểm tra khoảng 15 phút một lần.
- **Đăng nhập Gmail và Outlook qua HiTechCloud ID** còn chờ HiTechCloud mở ở phía máy chủ.
- **Không hỗ trợ** POP3, và Exchange qua EWS hoặc ActiveSync.
- **Chưa có mục chọn** giữ thư bao lâu trên máy. Lõi thư dùng mặc định một năm.
- **Chưa hiện cảnh báo thư lừa đảo.** Lõi thư có phần này, giao diện Android chưa dùng.
- **Chưa công bố kết quả thử trên máy thật.** Kho mã chỉ ghi nhận kiểm thử tự động và ảnh chụp từ máy giả lập.

## Nguồn gốc và giấy phép

<!-- hitechcloud:keep -->
HiTechCloud Mail cho Android là bản chỉnh sửa của [Nimbra for Android](https://github.com/nimbra-mail/android), phần mềm mã nguồn mở của Luan Gjokaj và những người đóng góp cho Nimbra. Nhóm Nimbra không phát hành và không bảo trợ bản này.
<!-- /hitechcloud:keep -->

Bản này do HiTechCloud chỉnh sửa và phân phối theo cùng giấy phép GPL-3.0-or-later, kèm điều khoản bổ sung cho các kho ứng dụng. Xem [NOTICE](../../NOTICE), [LICENSE](../../LICENSE) và [danh sách thay đổi](../../CHANGES-HITECHCLOUD.md).

## Bước tiếp theo

- Cài và dùng: [Hướng dẫn sử dụng](HUONG-DAN-SU-DUNG.md)
- Dựng và sửa mã: [Tài liệu kỹ thuật](KY-THUAT.md)
- Cần giúp đỡ: [support.hitechcloud.vn](https://support.hitechcloud.vn)
