# Hướng dẫn sử dụng

Hướng dẫn này viết cho HiTechCloud Mail cho Android bản 0.1.8-hitechcloud.1. Tên nút và tên mục được viết **đậm**, đúng như trong ứng dụng khi dùng tiếng Việt. Ảnh minh hoạ chụp từ ứng dụng với thư mẫu.

## Cài đặt

Bạn cần điện thoại hoặc máy tính bảng chạy Android 10 trở lên. Ứng dụng chưa có trên Google Play.

1. Mở [trang phát hành](https://github.com/hitechcloudvn/hitechcloud-mail-android/releases) và tải tệp APK có chữ `debug-signed`. Tệp `unsigned` chưa ký nên không cài được, chỉ dành cho người muốn tự ký.
2. Mở tệp vừa tải. Nếu Android hỏi, cho phép trình duyệt hoặc trình quản lý tệp cài ứng dụng.
3. Mở **HiTechCloud Mail**.

Tệp này ký bằng khoá thử nghiệm, nên Android có thể cảnh báo. Nếu muốn kiểm tra tệp tải về, so sánh mã SHA-256 của tệp với dòng tương ứng trong `SHA256SUMS.txt` ở cùng trang.

### Cập nhật lên bản mới

Thử cài đè bản mới trước. Nếu Android báo ứng dụng không cài được vì khác chữ ký:

1. Vào **Cài đặt**, mục **Sao lưu**, chọn **Xuất…** và cất tệp ở nơi an toàn.
2. Kiểm tra mục **Đã hẹn gửi**, **Đã tạm ẩn** và **Lời nhắc**. Những mục này nằm trên máy và sẽ mất khi gỡ ứng dụng.
3. Gỡ bản cũ, cài bản mới.
4. Vào **Sao lưu**, chọn **Nhập…**, rồi đăng nhập lại từng tài khoản.

Thư của bạn vẫn ở nhà cung cấp thư.

## Thêm tài khoản

Lần đầu mở ứng dụng, hoặc khi chọn **Cài đặt** rồi **Thêm tài khoản**, bạn thấy màn hình **Thêm một hộp thư**.

<p><img src="images/add-account.jpg" width="230" alt="Màn hình Thêm một hộp thư"></p>

| Lựa chọn | Dùng khi nào |
| --- | --- |
| **Gmail qua HiTechCloud ID** | Khi HiTechCloud đã mở đăng nhập Google qua HiTechCloud ID. Trước lúc đó, dùng **Địa chỉ khác** |
| **Outlook qua HiTechCloud ID** | Khi HiTechCloud đã mở đăng nhập Microsoft qua HiTechCloud ID |
| **Địa chỉ khác** | Gmail bằng mật khẩu ứng dụng, iCloud, Yahoo, Zoho, Fastmail hoặc địa chỉ của công ty |

### Gmail bằng mật khẩu ứng dụng

Mật khẩu ứng dụng là mật khẩu riêng cho một ứng dụng, không phải mật khẩu Google của bạn.

1. Bật Xác minh 2 bước trong Tài khoản Google.
2. Mở [myaccount.google.com/apppasswords](https://myaccount.google.com/apppasswords) và tạo mật khẩu ứng dụng. Google cho bạn 16 chữ cái.
3. Trong ứng dụng, chọn **Địa chỉ khác**, nhập địa chỉ Gmail và dán 16 chữ cái đó.
4. Chạm **Đăng nhập**.

### iCloud, Yahoo và AOL

Ba dịch vụ này cũng chỉ nhận mật khẩu ứng dụng. Với iCloud, tạo tại account.apple.com, mục Đăng nhập và bảo mật. Với Yahoo và AOL, tạo trong phần bảo mật tài khoản.

Nếu bạn dùng tên miền riêng với iCloud, nhập địa chỉ iCloud vào ô **Tên người dùng**, không nhập địa chỉ tên miền riêng.

### Fastmail

Fastmail đăng nhập bằng mã API. Tạo mã trong phần cài đặt của Fastmail và cấp hai quyền Mail và Email submission. Thiếu quyền thứ hai thì ứng dụng không gửi được thư.

### Địa chỉ của công ty

1. Chọn **Địa chỉ khác**, nhập địa chỉ và mật khẩu.
2. Ứng dụng tự tìm máy chủ và thử đăng nhập.
3. Nếu không tìm thấy, chạm **Tự nhập máy chủ**. Nhập máy chủ, cổng, kiểu bảo mật và tên người dùng cho **Thư đến (IMAP)** và **Thư đi (SMTP)**. Người quản trị thư của công ty có các thông tin này.

Nếu ứng dụng nói máy chủ thuộc tổ chức khác, hãy hỏi nhà cung cấp thư trước khi tiếp tục. Có thể ai đó đang giả làm nhà cung cấp để lấy mật khẩu.

### Đăng nhập lại

Khi mật khẩu đổi hoặc phiên hết hạn, ứng dụng báo **Đã đăng xuất**. Mở **Cài đặt**, chọn tài khoản, rồi chọn **Đăng nhập lại**.

## Hộp thư đến

<p><img src="images/hop-thu.jpg" width="720" alt="Hộp thư đến, menu trượt và lúc chọn nhiều thư"></p>

- **Thanh tìm kiếm** ở trên cùng. Nút ba gạch bên trái mở menu trượt. Ảnh bên phải mở tài khoản và cài đặt.
- **Hàng thẻ** chia thư theo danh mục, nếu bạn đã bật.
- **Danh sách** có người gửi, tiêu đề, dòng đầu của thư và giờ. Thư chưa đọc có chữ đậm.
- **Soạn thư** ở góc dưới bên phải.

Kéo danh sách xuống để kiểm tra thư ngay.

### Thao tác với một thư

| Bạn muốn | Cách làm |
| --- | --- |
| Đọc | Chạm vào hàng |
| Đánh dấu xong, đưa ra khỏi hộp thư đến | Vuốt sang phải |
| Tạm ẩn | Vuốt sang trái |
| Chuyển vào Thùng rác | Vuốt hết sang trái |
| Gắn sao | Chạm ngôi sao cuối hàng |
| Mở menu của thư | Nhấn giữ hàng |
| Chọn nhiều thư | Chạm ảnh người gửi, rồi chạm các hàng khác |
| Lấy lại thao tác vừa làm | Chạm **Hoàn tác** |

Bạn đổi được ba thao tác vuốt trong **Cài đặt**, mục **Thao tác vuốt**.

Khi đang chọn nhiều thư, mở **Tuỳ chọn khác** (⋯) để chọn tất cả. Mỗi lần chọn được tối đa 2.000 cuộc trò chuyện.

### Danh mục hộp thư đến

Mở **Cài đặt**, chọn tài khoản, rồi **Danh mục hộp thư đến**:

- **Tắt**: một danh sách. Đây là mặc định, kể cả với Gmail.
- **Danh mục**: chia thành **Cá nhân**, **Thông báo** và **Bản tin**.
- **Quan trọng và Khác**: chia thành hai nhóm. Bạn có thể bật **Chỉ thông báo thư quan trọng**.

Nếu một thư nằm sai nhóm, nhấn giữ thư và chọn **Luôn hiển thị trong…** để đặt nhóm cho người gửi đó.

### Người gác cổng

Người gác cổng giữ lại thư đầu tiên từ người bạn chưa quen. Thư không hiện trong hộp thư đến và không có thông báo cho đến khi bạn quyết định. Tính năng này mặc định tắt, bạn bật ở trang của từng tài khoản.

1. Chạm hàng **Người gác cổng** ở đầu hộp thư đến.
2. Với từng người gửi, chọn **Chấp nhận** hoặc **Chặn**.

Mỗi thiết bị có Người gác cổng riêng. Người gửi bị chặn thì bị chặn trên mọi thiết bị. Các ứng dụng thư khác vẫn hiện thư đang chờ.

### Gom thư theo người gửi

Bật trong **Cài đặt**, **Giao diện**, **Gom thư theo người gửi**. Mỗi người hoặc dịch vụ có một hàng, kèm số cuộc trò chuyện. Chạm để mở danh sách bên trong. Nhấn giữ để đánh dấu xong, chuyển thư mục hoặc chuyển vào Thùng rác cả nhóm.

## Đọc thư

<p><img src="images/thread-dark.jpg" width="230" alt="Cuộc trò chuyện, giao diện tối"></p>

- Thanh trên có **Xong**, **Thùng rác**, **Đánh dấu chưa đọc** và **Tuỳ chọn khác** (⋯).
- Thanh dưới có **Trả lời**, **Trả lời tất cả** và **Chuyển tiếp**.
- Chạm một thư đã thu gọn để mở ra. Chạm dòng người nhận để xem chi tiết.
- Chạm tệp đính kèm để mở, thêm vào Lịch hoặc chia sẻ.

Trong **Tuỳ chọn khác** có **Tạm ẩn**, **Gắn nhãn**, **Chặn người gửi**, **Lọc các thư tương tự**, **Huỷ đăng ký** (nếu thư có hỗ trợ), **Chuyển sang chế độ đọc** và các mục khác.

### Hình ảnh trong thư

Ứng dụng mặc định tải hình ảnh từ xa. Người gửi có thể nhờ hình ảnh mà biết bạn đã mở thư. Để tắt, vào **Cài đặt**, **Giao diện**, **Đọc thư** rồi tắt **Tải hình ảnh từ xa**.

Khi đã tắt, bạn chạm **Tải hình ảnh** và chọn **Chỉ thư này** hoặc **Luôn tải từ** người gửi đó. Trong Thư rác và Thùng rác, hình ảnh luôn chờ bạn cho phép.

### Liên kết

Chạm một liên kết, ứng dụng hiện địa chỉ thật trước khi mở. Nếu địa chỉ khác với chữ hiện trong thư, đừng mở.

### Dấu trên thư

| Dấu | Nghĩa là | Bạn nên |
| --- | --- | --- |
| Dấu xác minh cạnh tên | Công ty có chứng chỉ chứng minh logo là của họ | Đọc bình thường |
| **Đã ký số** | Chữ ký đúng, khoá hoặc chứng chỉ được tin cậy | Đọc bình thường |
| **Đã ký số, khoá chưa xác minh** | Chữ ký đúng nhưng chưa rõ khoá có phải của họ | So sánh dấu vân tay |
| **Người ký không khớp** | Khoá thuộc địa chỉ khác | Hỏi lại người gửi qua kênh khác |
| **Chữ ký số không hợp lệ** | Thư bị thay đổi hoặc chữ ký hỏng | Không làm theo yêu cầu trong thư |
| **Đã mã hoá** | Thư được mã hoá khi gửi cho bạn | Đọc bình thường |
| **Không giải mã được** | Điện thoại chưa có khoá cần dùng | Nhập khoá hoặc chứng chỉ |

Không có dấu xác minh không có nghĩa là thư giả. Nhiều công ty chưa dùng loại chứng chỉ này.

## Tạm ẩn và lời nhắc

Chọn **Tạm ẩn**, rồi chọn lúc thư quay lại: **Lát nữa hôm nay**, **Sau ba giờ**, **Ngày mai**, **Tối mai**, **Cuối tuần này**, **Tuần sau**, hoặc **Chọn ngày và giờ**.

Bật **Chỉ khi không ai trả lời** nếu bạn chỉ muốn được nhắc khi người kia chưa trả lời.

Xem lại ở mục **Đã tạm ẩn** và **Lời nhắc** trong menu trượt. Nếu Android không cho phép đặt giờ chính xác, thư có thể quay lại trễ vài phút khi máy đang ngủ.

## Tìm thư

<p><img src="images/search.jpg" width="230" alt="Màn hình tìm kiếm"></p>

Chạm thanh **Tìm kiếm thư** và gõ. Bạn chọn tìm trong **Tất cả tài khoản** hoặc một tài khoản. Bật **Thùng rác và Thư rác** để tìm ở cả hai nơi đó.

| Gõ | Để tìm |
| --- | --- |
| `from:lan` | Thư từ một người |
| `cc:lan` hoặc `bcc:lan` | Thư có Cc hoặc Bcc cho một người |
| `has:attachment` | Thư có tệp đính kèm |
| `is:unread` | Thư chưa đọc |
| `newer_than:7d` | Thư trong tuần qua |

## Nhãn, thư mục và bộ lọc

### Nhãn và thư mục

Các nhãn nằm trong menu trượt, dạng cây. Nhấn giữ một nhãn để sửa, chuyển vào nhãn khác hoặc tạo nhãn con. Bạn cũng có thể đặt tên dạng `Cha/Con` để tạo nhãn con.

**Cẩn thận khi xoá.** Với tài khoản IMAP và Microsoft, nhãn là thư mục thật trên máy chủ. Xoá thư mục là xoá cả thư bên trong. Ứng dụng cảnh báo trước khi xoá.

### Bộ lọc

Bộ lọc xếp thư mới giúp bạn, ví dụ đưa mọi hoá đơn vào một nhãn.

1. Mở một thư, chọn **Tuỳ chọn khác**, **Lọc các thư tương tự**. Hoặc vào **Cài đặt**, **Bộ lọc**, **Bộ lọc mới**.
2. Ở phần **Khi thư mới khớp với**, điền **Từ**, **Đến**, **Tiêu đề**, **Có các từ**, **Không có** hoặc **Có tệp đính kèm**.
3. Xem số thư hiện có khớp điều kiện. Nếu quá nhiều, hãy thêm điều kiện.
4. Ở phần **Thực hiện**, chọn việc cần làm.
5. Bật **Áp dụng cho thư hiện có** nếu muốn, rồi chạm **Tạo bộ lọc**.

Bộ lọc nằm trên điện thoại, không nằm trên máy chủ. Thư đến khi ứng dụng đóng sẽ được xếp vào lần mở tiếp theo. Mỗi tài khoản có tối đa 200 bộ lọc.

### Chặn người gửi

Mở thư của họ, chọn **Tuỳ chọn khác**, **Chặn người gửi**. Thư của họ vào thẳng nhãn **Đã chặn**. Bỏ chặn trong **Cài đặt**, **Người gửi bị chặn**.

## Soạn và gửi thư

<p><img src="images/compose.jpg" width="230" alt="Màn hình soạn thư"></p>

1. Chạm **Soạn thư**, hoặc **Trả lời** trong một thư.
2. Chọn địa chỉ gửi ở ô **Từ** nếu bạn có nhiều tài khoản.
3. Nhập người nhận. Chạm **Cc Bcc** để thêm hai ô này.
4. Viết thư. Thanh dưới có **Đậm**, **Nghiêng**, **Gạch chân**, danh sách và **Liên kết**.
5. Chạm hình ghim để đính kèm **Ảnh** hoặc **Tệp**. Tổng dung lượng tối đa 25 MB.
6. Chạm nút gửi.

Sau khi gửi, bạn có 5 giây để chạm **Hoàn tác**. Đổi thành 10, 20, 30 giây hoặc tắt trong **Cài đặt**, **Hoàn tác gửi**.

### Gửi sau

Trong màn hình soạn thư, mở **Tuỳ chọn khác**, chọn **Gửi sau**, rồi chọn giờ. Thư chờ ở mục **Đã hẹn gửi**. Ở đó bạn có thể **Gửi ngay**, **Đổi giờ** hoặc **Huỷ hẹn gửi**.

Chính điện thoại gửi thư này. Nếu đến giờ mà máy tắt hoặc không có mạng, thư được gửi ngay khi ứng dụng chạy lại được.

### Mẫu thư

- **Lưu**: soạn thư, mở **Tuỳ chọn khác**, chọn **Lưu thành mẫu thư…**. Mẫu gồm tiêu đề và nội dung, không gồm người nhận, tệp đính kèm và chữ ký.
- **Dùng**: khi soạn thư, mở **Tuỳ chọn khác**, **Mẫu thư**, rồi chạm một mẫu. Hoặc mở **Mẫu thư** trong menu trượt để bắt đầu thư mới.
- **Cập nhật**: lưu bản mới với cùng tên.

Bạn có tối đa 100 mẫu, dùng chung cho mọi tài khoản trên máy.

### Khi mất mạng

- Đóng thư đang soạn: bản nháp được giữ trên điện thoại và lưu vào **Thư nháp** khi có mạng.
- Gửi thư: thư chờ và được gửi khi có mạng.
- Nếu ứng dụng nói thư **có thể đã được gửi**, hãy kiểm tra mục **Đã gửi** trước khi gửi lại.

## Ký số và mã hoá thư

Ký số chứng minh thư do bạn gửi và không bị sửa. Mã hoá giúp chỉ người nhận đọc được nội dung. Ứng dụng hỗ trợ hai chuẩn: OpenPGP, bạn tự tạo khoá, và S/MIME, dùng chứng chỉ do một tổ chức cấp.

<p><img src="images/security.jpg" width="230" alt="Trang Bảo mật của tài khoản"></p>

### Chuẩn bị khoá

Mở **Cài đặt**, chọn tài khoản, rồi **Bảo mật**:

- **OpenPGP**: tạo khoá mới, hoặc nhập khoá từ tệp `.asc`, `.gpg`, `.key`.
- **S/MIME**: nhập chứng chỉ từ tệp `.p12` hoặc `.pfx`.

Ngay sau khi tạo khoá OpenPGP, hãy lưu bản sao khoá riêng và đặt cụm mật khẩu cho tệp. Mất khoá riêng thì bạn không đọc lại được thư đã mã hoá cho khoá đó. Ai có tệp này mà không cần cụm mật khẩu sẽ đọc được thư của bạn.

### Gửi thư có bảo vệ

1. Khi soạn thư, chạm dấu cạnh ô **Từ**.
2. Bật **Ký số**, **Mã hoá** hoặc cả hai.
3. Nếu thiếu khoá của người nhận, ứng dụng tìm trên tên miền của họ. Bạn có thể chọn **Tìm trên keys.openpgp.org**. Máy chủ đó sẽ biết bạn đang tìm địa chỉ nào.

Nếu không ký hoặc không mã hoá được như bạn chọn, thư ở lại điện thoại. Ứng dụng không tự gửi bản kém bảo vệ hơn.

### Xác minh khoá của người khác

Dấu vân tay là dãy ký tự rút gọn của một khoá.

1. Mở **Cài đặt**, **Khoá**, rồi chọn người đó.
2. Gọi điện hoặc gặp trực tiếp, nhờ họ đọc dấu vân tay của họ.
3. Chỉ đánh dấu đã xác minh khi hai dãy trùng nhau hoàn toàn.

Nếu ứng dụng báo **Khoá này đã thay đổi**, hãy hỏi lại họ. Nếu họ không tạo khoá mới, giữ khoá cũ.

## Không gian

Mỗi Không gian là một nhóm tài khoản, ví dụ Công việc và Cá nhân. Hộp thư đến, tìm kiếm và ô **Từ** chỉ dùng tài khoản của Không gian đang mở.

1. Vào **Cài đặt**, **Không gian**, **Không gian mới**.
2. Đặt tên, chọn biểu tượng, màu và tài khoản.
3. Chạm **Tạo**.

Chuyển Không gian ở cuối menu trượt. Nhấn giữ một Không gian để đổi tên, tắt thông báo hoặc xoá. Xoá Không gian không xoá thư: các tài khoản chuyển sang Không gian còn lại.

## Cài đặt

<p><img src="images/cai-dat.jpg" width="480" alt="Màn hình Cài đặt và màn hình Giao diện"></p>

| Mục | Làm gì |
| --- | --- |
| **Kiểm tra thư** | Bao lâu kiểm tra một lần khi ứng dụng đang mở: 10 giây, 30 giây, 1 phút, 5 phút |
| **Thông báo** | Bật tắt, chọn phạm vi, âm thanh, số trên biểu tượng và nút trên thông báo |
| **Bộ lọc**, **Người gửi bị chặn**, **Khoá** | Xem và sửa từng danh sách |
| **Gửi thư mới từ** | Địa chỉ mặc định khi đang xem mọi tài khoản |
| **Trích dẫn khi trả lời** | Có kèm nội dung thư cũ hay không |
| **Xong sau khi trả lời hoặc chuyển tiếp** | Tự đưa thư ra khỏi hộp thư đến |
| **Giao diện** | Chủ đề, bộ màu, cỡ chữ, cách nhóm thư, hình ảnh, ảnh đại diện |
| **Quyền riêng tư và bảo mật** | Danh bạ, xoá thư lưu trên máy, đếm lượt dùng ẩn danh |
| **Giới thiệu** | Phiên bản ứng dụng và lõi thư |
| **Sao lưu** | **Xuất…** và **Nhập…** cài đặt |

### Trang của từng tài khoản

Chạm một tài khoản trong **Cài đặt** để đổi tên, màu, ảnh; sửa **Chữ ký**, **Địa chỉ** và **Luôn Bcc**; chọn **Vai trò của thư mục** khi máy chủ đặt tên thư mục khác thường; thêm **Hộp thư dùng chung** của Microsoft 365; hoặc **Tắt tài khoản này** mà không đăng xuất.

### Sao lưu cài đặt

**Xuất…** ghi cài đặt, danh sách tài khoản, chữ ký, địa chỉ, màu nhãn, mẫu thư, bộ lọc và Không gian ra một tệp. Tệp không có mật khẩu và thư. Tệp **không được mã hoá**, nên hãy cất ở nơi an toàn.

**Nhập…** cho xem trước những gì sẽ thay đổi, rồi mới thay khi bạn chọn **Thay thế**. Sau đó bạn đăng nhập lại từng tài khoản.

## Máy tính bảng, máy gập và bàn phím

Ứng dụng đổi bố cục theo bề rộng cửa sổ. Máy gập đang mở có hai cột. Máy tính bảng có thanh bên, danh sách và cuộc trò chuyện cạnh nhau.

Với bàn phím cứng:

| Phím | Việc | Phím | Việc |
| --- | --- | --- | --- |
| Ctrl+N | Thư mới | E | Xong |
| R | Trả lời | H | Tạm ẩn |
| A | Trả lời tất cả | Delete | Chuyển vào thùng rác |
| F | Chuyển tiếp | S | Gắn hoặc bỏ sao |
| J, K | Thư tiếp theo, thư trước | U | Đã đọc hoặc chưa đọc |
| Ctrl+F | Tìm kiếm | Z | Hoàn tác |
| Ctrl+R | Kiểm tra thư mới | Esc | Quay lại hoặc bỏ chọn |

Các phím một chữ cái dùng được khi cuộc trò chuyện hiện cạnh danh sách.

## Xử lý sự cố

| Hiện tượng | Nguyên nhân thường gặp | Cách xử lý |
| --- | --- | --- |
| Android không cho cài | Chưa cho phép cài từ nguồn này, hoặc tải nhầm tệp `unsigned` | Cho phép khi được hỏi, tải tệp `debug-signed` |
| Bản mới không cài đè được | Hai bản có chữ ký khác nhau | Làm theo mục Cập nhật lên bản mới |
| Nút Gmail hoặc Outlook không đăng nhập được | HiTechCloud chưa mở đăng nhập qua HiTechCloud ID | Với Gmail, dùng **Địa chỉ khác** và mật khẩu ứng dụng |
| Mật khẩu không được chấp nhận | Dịch vụ cần mật khẩu ứng dụng | Tạo mật khẩu ứng dụng ở trang của nhà cung cấp |
| Không tìm thấy máy chủ | Tên miền không khai báo máy chủ thư | Chạm **Tự nhập máy chủ** |
| Báo **Bạn đang ngoại tuyến** | Mất mạng hoặc không tới được máy chủ | Kiểm tra mạng. Thư đã lưu vẫn đọc được |
| Báo dịch vụ thư đang bận | Nhà cung cấp yêu cầu chậm lại | Đợi khoảng một phút rồi thử lại |
| Thư mới đến chậm | Ứng dụng đang đóng, Android kiểm tra khoảng 15 phút một lần | Mở ứng dụng hoặc kéo danh sách xuống |
| Không có thông báo | Quyền thông báo tắt, tài khoản hoặc Không gian bị tắt thông báo, thư đang ở Người gác cổng | Kiểm tra lần lượt từng chỗ |
| Không thấy thư cần tìm | Thư ở Thùng rác, Thư rác hoặc Không gian khác | Bật **Thùng rác và Thư rác** khi tìm, chuyển Không gian |
| Thư không gửi được vì thiếu khoá | Người nhận chưa có khoá hoặc chứng chỉ | Tìm khoá, xin họ gửi thư đã ký số, hoặc tự chọn gửi không mã hoá |
| Ứng dụng chiếm nhiều dung lượng | Thư được lưu trên máy | Mở trang tài khoản, **Xoá thư đã lưu của tài khoản này** |

### Báo lỗi

Gửi yêu cầu tại [support.hitechcloud.vn](https://support.hitechcloud.vn) hoặc mở issue trong [kho mã](https://github.com/hitechcloudvn/hitechcloud-mail-android). Hãy ghi phiên bản ứng dụng (xem **Giới thiệu**), tên máy, phiên bản Android, loại tài khoản và các bước làm. Che địa chỉ email và nội dung thư trong ảnh chụp.

Nếu là lỗ hổng bảo mật, đừng mở issue công khai. Làm theo [SECURITY.md](../../SECURITY.md).

## Câu hỏi thường gặp

### HiTechCloud có đọc được thư của tôi không?

Không. Ứng dụng kết nối thẳng tới nhà cung cấp thư. HiTechCloud ID, khi được mở, chỉ giữ phiên đăng nhập Gmail và Outlook, nội dung thư không đi qua đó.

### Tôi gỡ ứng dụng thì có mất thư không?

Thư vẫn ở nhà cung cấp. Những gì chỉ có trên máy thì mất: thư tạm ẩn, lời nhắc, thư hẹn gửi, bộ lọc, mẫu thư và khoá mã hoá. Hãy xuất cài đặt và lưu bản sao khoá trước khi gỡ. Bản sao lưu cài đặt có mẫu thư và bộ lọc, không có khoá.

### Ứng dụng có gửi số liệu sử dụng không?

Các bản phát hành của HiTechCloud không gửi. Mã nguồn có phần đếm lượt mở ẩn danh, nhưng chỉ chạy khi bản dựng được cấp khoá. Xem [docs/telemetry.md](../telemetry.md).

### Đổi ngôn ngữ ở đâu?

Ứng dụng theo ngôn ngữ của máy. Từ Android 13, bạn chọn ngôn ngữ riêng cho ứng dụng trong phần cài đặt ứng dụng của Android.

### Vì sao không có thông báo ngay khi thư đến?

Thông báo tức thì cần một máy chủ chuyển tiếp mà HiTechCloud chưa vận hành. Khi mở, ứng dụng kiểm tra 30 giây một lần. Khi đóng, khoảng 15 phút một lần.

### Có dùng được POP3 hoặc Exchange không?

Không có POP3. Exchange qua EWS và ActiveSync cũng chưa hỗ trợ. Nếu máy chủ Exchange của công ty bật IMAP và SMTP, hãy hỏi người quản trị rồi thử thêm bằng **Địa chỉ khác**.

<!-- hitechcloud:keep -->
### Ứng dụng này có liên quan gì tới Nimbra?

HiTechCloud Mail là bản chỉnh sửa của Nimbra for Android, phần mềm mã nguồn mở theo giấy phép GPL. Nhóm Nimbra không phát hành và không bảo trợ bản này. Khi cần giúp đỡ, bạn liên hệ HiTechCloud, không liên hệ nhóm Nimbra.
<!-- /hitechcloud:keep -->
