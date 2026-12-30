# Tài liệu kỹ thuật

Tài liệu này dành cho kỹ sư dựng, sửa và phát hành HiTechCloud Mail cho Android. Nội dung khớp với bản **0.1.8-hitechcloud.1** (versionCode 9). Bản tiếng Anh chi tiết hơn: [architecture.md](../architecture.md) và [development.md](../development.md).

## Tổng quan

| Mục | Giá trị |
| --- | --- |
| Mã ứng dụng | `vn.hitechcloud.mail` |
| Ngôn ngữ, giao diện | Kotlin, Jetpack Compose |
| Android thấp nhất | API 29 (Android 10) |
| API mục tiêu, API biên dịch | 36, 37.2 |
| Bộ xử lý | `arm64-v8a`, `x86_64` |
| Lõi thư | `hitechcloud-mail-core` 0.1.143-hitechcloud.1, viết bằng Rust |
| Mã ứng dụng | 367 tệp Kotlin, 57.440 dòng |
| Kiểm thử | 100 tệp, 1.067 ca chạy trên JVM; 5 ca chạy trên thiết bị |

<!-- hitechcloud:keep -->
Ứng dụng là bản chỉnh sửa của [Nimbra for Android](https://github.com/nimbra-mail/android), dựa trên commit `762980a`. Nhóm Nimbra không phát hành và không bảo trợ bản này. Các thay đổi nằm trong [CHANGES-HITECHCLOUD.md](../../CHANGES-HITECHCLOUD.md).
<!-- /hitechcloud:keep -->

Số tệp và số dòng đếm bằng:

```sh
git ls-files 'app/src/main/java/*.kt' | wc -l
git ls-files 'app/src/main/java/*.kt' | xargs cat | wc -l
grep -rhE '^\s*@Test' app/src/test | wc -l
```

## Kiến trúc

Ứng dụng có bốn lớp. Lớp trên chỉ gọi lớp ngay dưới.

```text
Màn hình (features/, design/)      Compose, đọc AppState, gọi AppModel
        |
AppModel (model/)                  ViewModel, một AppState bất biến trong StateFlow
        |
EngineHost (engine/)               luồng riêng, thử lại khi Busy, đổi lỗi thành MailError
        |
MailEngine  -->  Engine (Rust)     qua UniFFI và JNA
            -->  SampleEngine      thư mẫu, dùng cho bản demo và kiểm thử
```

- **AppModel** là nơi duy nhất đổi trạng thái. Mỗi mảng là một tệp hàm mở rộng: `AppModelReading.kt`, `AppModelSending.kt`, `AppModelFilters.kt`…
- **AppState** là lớp dữ liệu bất biến. Mọi thay đổi tạo bản sao mới trên luồng chính.
- **ListingKey** xác định một danh sách: tài khoản và hộp thư. Tài khoản để trống nghĩa là gộp mọi tài khoản.
- **EngineHost.call** chạy một lời gọi lõi trên nhóm luồng riêng. Mọi hàm của lõi đều chờ kết quả, nên không gọi trên luồng chính. Gặp lỗi `Busy`, hàm chờ 2, 4, 8, 16 rồi 30 giây và thử lại.
- **SharedEngine** giữ một lõi duy nhất cho cả tiến trình, dùng chung giữa giao diện và việc chạy nền.
- **AppModel không chứa câu chữ.** Hàm trả về `Words`, màn hình lấy câu trong `strings.xml`.

Bố cục lớp giống ứng dụng iOS, nên một tính năng ở bên này thường có tệp cùng tên ở bên kia.

## Bản đồ mã nguồn

Gốc: `app/src/main/java/vn/hitechcloud/mail/`.

| Thư mục | Tệp | Dòng | Nội dung |
| --- | --- | --- | --- |
| `app/` | 19 | 3.497 | Khung ứng dụng, bố cục theo bề rộng, phím tắt |
| `features/` | 140 | 23.950 | Mỗi màn hình một thư mục |
| `model/` | 123 | 21.303 | `AppModel`, trạng thái, thư mẫu, `SampleEngine` |
| `design/` | 54 | 5.233 | Màu, kiểu chữ, biểu tượng, thành phần dùng chung |
| `background/` | 16 | 1.809 | Thông báo, kiểm tra thư nền, thông báo đẩy, đếm lượt mở |
| `engine/` | 13 | 1.196 | Mở lõi, kho bí mật, DNS, cấu hình đăng nhập, lỗi |

Ở gốc còn `MainActivity.kt` (activity duy nhất) và `HiTechCloudMailApplication.kt`.

Khi cần sửa một mảng, bắt đầu từ các tệp này:

| Mảng | Tệp |
| --- | --- |
| Danh sách và làm mới | `AppModelRefresh.kt`, `features/inbox/` |
| Cuộc trò chuyện, khung xem thư | `AppModelReading.kt`, `features/thread/`, `MailWebView.kt`, `MailDocument.kt` |
| Soạn và gửi | `Composer.kt`, `AppModelSending.kt`, `AppModelHeldSends.kt`, `features/compose/` |
| Ký số và mã hoá | `AppModelProtection.kt`, `ProtectionParts.kt`, `features/settings/SecurityScreen.kt` |
| Bộ lọc | `AppModelFilters.kt`, `FilterSearch.kt`, `features/filters/` |
| Không gian | `AppModelSpaces.kt`, `features/spaces/` |
| Thông báo, chạy nền | `background/SystemNotifier.kt`, `background/BackgroundRefresh.kt`, `SnoozeAlarms.kt` |
| Kho bí mật | `engine/KeystoreSecretStore.kt` |
| Bố cục | `app/AppLayout.kt`, `app/WindowShape.kt`, `app/PhoneRoot.kt` |

## Luồng dữ liệu

### Mở ứng dụng và giữ thư luôn mới

1. `MainActivity` lấy lõi từ `SharedEngine` và tạo `AppModel`.
2. Danh sách hiện ngay từ bản lưu trên máy.
3. `AppModelRefresh` hỏi máy chủ, rồi chờ lõi báo thay đổi trong thời gian bằng cài đặt **Kiểm tra thư** (10 giây, 30 giây, 1 phút hoặc 5 phút).
4. Mất mạng thì thử lại sau 2, 5, 10, 20 rồi 30 giây.
5. Ứng dụng đọc trước 10 thư mới nhất để mở nhanh.

### Khi ứng dụng đóng

`BackgroundRefresh` đăng ký một việc định kỳ với WorkManager, chu kỳ 15 phút, chỉ chạy khi có mạng. Mỗi lần chạy có ngân sách một phút. Nếu có thư hẹn gửi hoặc thư tạm ẩn đến hạn sớm hơn, một việc riêng được đặt cho thời điểm đó. Android có thể chạy muộn hơn dự kiến.

`SnoozeAlarms` đặt báo thức cho tối đa 64 thư tạm ẩn gần nhất. Khi không có quyền báo thức chính xác, giờ quay lại có thể lệch.

### Mở một thư

1. `ThreadScreen` gọi `open(key)`.
2. Lõi đọc bản lưu, thiếu thì tải từ máy chủ, rồi giải mã và lọc HTML.
3. Nội dung vào `AppState`, `MailWebView` hiện thư.
4. Hình ảnh đi qua địa chỉ riêng `hitechcloud-mail-image:` do ứng dụng trả lời. Khung xem không tự ra mạng.

### Gửi một thư

1. `Composer` giữ thư và tự lưu bản nháp.
2. `protectionProblem` kiểm tra khoá và chứng chỉ trước khi gửi hoặc hẹn gửi.
3. `queueSend` giữ thư trong thời gian **Hoàn tác gửi**.
4. Lõi dựng thư, ký, mã hoá và gửi.
5. Bản sao được đưa vào Đã gửi. Với IMAP, nếu máy chủ chưa nhận bản sao, lõi giữ tối đa 14 ngày để xếp sau, không gửi lại thư.

Khi không biết chắc thư đã đi hay chưa, ứng dụng không tự gửi lại mà nhắc người dùng kiểm tra.

## Lưu trữ

| Nơi lưu | Nội dung | Bảo vệ |
| --- | --- | --- |
| `noBackupFiles/hitechcloudmail` | Kho thư và cài đặt của lõi | Kho thư mã hoá bằng SQLCipher |
| `noBackupFiles/secrets` | Mật khẩu, mã đăng nhập, khoá kho thư | AES-256-GCM, khoá trong Android Keystore |
| `noBackupFiles/held-drafts` | Thư đóng khi mất mạng | AES-256-GCM |
| `cache/hitechcloudmail` | Dữ liệu tải lại được | Vùng riêng của ứng dụng |
| `cache/attachments` | Tệp mở bằng ứng dụng khác | Chia sẻ từng tệp qua FileProvider |
| `SharedPreferences` | Chủ đề, thao tác vuốt, thông báo | Không chứa nội dung thư |

Mỗi tài khoản có một cơ sở dữ liệu SQLite, mã hoá bằng SQLCipher 4 (AES-256-CBC và HMAC-SHA512). Khoá tạo từ 32 byte ngẫu nhiên nằm trong kho bí mật. Lõi giữ thư trong một năm theo mặc định. Bản Android chưa có màn hình để đổi khoảng thời gian này.

## Mô hình bảo mật

### Bí mật

`KeystoreSecretStore` mã hoá từng mục bằng AES-256-GCM với khoá 256 bit không xuất ra được. Tên dịch vụ và tài khoản được dùng làm dữ liệu liên kết, nên không thể tráo nội dung giữa hai mục. Tên tệp là mã băm SHA-256, không lộ địa chỉ.

### Mạng

- `usesCleartextTraffic="false"`: Android chặn kết nối không mã hoá.
- Lõi kiểm tra chứng chỉ TLS theo danh sách gốc của Mozilla.
- Đăng nhập OAuth mở trong thẻ trình duyệt (Custom Tab), dùng PKCE. Địa chỉ trả về chỉ được nhận một lần, khi ứng dụng đang chờ.

### Hiển thị thư

- Khung xem thư tắt JavaScript, chặn mạng, cookie, lưu trữ và truy cập tệp.
- Khung soạn thư là khung khác, chỉ chạy mã soạn thảo của ứng dụng.
- Hình ảnh trong Thư rác và Thùng rác chờ người dùng cho phép. Pixel theo dõi không được tải.
- Tệp đính kèm của thư mã hoá được đọc từ bộ nhớ, không ghi ra tệp.
- Màn hình có khoá riêng bật cờ chặn chụp màn hình (`SecureWindow`).

### Sao lưu của hệ thống

`allowBackup` tắt, và `data_extraction_rules.xml` loại trừ mọi thứ khỏi sao lưu đám mây lẫn chuyển máy. Bản sao lưu cài đặt là tệp do người dùng tự xuất, không mã hoá và không chứa mật khẩu.

### Quyền

| Quyền | Lý do |
| --- | --- |
| `INTERNET` | Kết nối máy chủ thư |
| `ACCESS_NETWORK_STATE` | Biết khi có mạng trở lại |
| `POST_NOTIFICATIONS` | Báo thư mới, hỏi từ Android 13 |
| `SCHEDULE_EXACT_ALARM` | Đưa thư tạm ẩn về đúng giờ |
| `READ_CONTACTS` | Gợi ý địa chỉ, chỉ hỏi khi bật Danh bạ |

### Ngoài phạm vi bảo vệ

Các lớp trên không chống được phần mềm độc hại có quyền root, hoặc người đang cầm điện thoại đã mở khoá. Ứng dụng không có khoá riêng bằng mã PIN hay vân tay.

## Dựng từ mã nguồn

Cần JDK 17 và Android SDK có nền tảng 37.2. Không cần Rust.

```sh
git clone https://github.com/hitechcloudvn/hitechcloud-mail-android
cd hitechcloud-mail-android
./gradlew assembleDebug
./gradlew installDebug
```

Tác vụ `hitechcloudmailCore` tải `HiTechCloudMailCoreAndroid.zip` theo phiên bản trong `gradle.properties` và dừng lại nếu mã SHA-256 không khớp.

### Chạy với thư mẫu

Chỉ có ở bản debug. Chế độ này không ra mạng và từ chối mọi lần đăng nhập.

```sh
adb shell am start -n vn.hitechcloud.mail/.MainActivity --ez signedIn true
```

| Thêm vào lệnh | Mở ra |
| --- | --- |
| `--es present add-account` | Màn hình thêm tài khoản |
| `--es present other-address` | Màn hình nhập địa chỉ khác |
| `--es present inbox-zero` | Hộp thư trống |
| `--es present settings` | Cài đặt |
| `--es compose attachments` | Soạn thư có tệp đính kèm |
| `--ez sampleSpaces true` | Không gian mẫu |
| `--ez groupBySender true` | Danh sách gom theo người gửi |
| `--ez offline true` | Trạng thái mất mạng |

## Cấu hình

Đặt trong `local.properties`. Tệp này nằm trong `.gitignore`, không đưa khoá thật vào kho.

| Khoá | Tác dụng | Khi để trống |
| --- | --- | --- |
| `hitechcloudmail.googleClientId` | Đăng nhập Google bằng mã của bạn | Đăng nhập qua HiTechCloud ID |
| `hitechcloudmail.microsoftClientId` | Đăng nhập Microsoft bằng mã của bạn | Đăng nhập qua HiTechCloud ID |
| `hitechcloudmail.firebase.projectId`, `.appId`, `.apiKey`, `.senderId` | Bật thông báo đẩy | Dịch vụ đẩy bị bỏ khỏi manifest |
| `hitechcloudmail.gmailTopic` | Đẩy cho Gmail | Gmail kiểm tra theo chu kỳ |
| `hitechcloudmail.core=local` | Dùng lõi ở `../core` | Dùng lõi đã phát hành |

Biến môi trường `HITECHCLOUD_MAIL_POSTHOG_KEY` bật phần đếm lượt mở ẩn danh khi dựng bản release. CI của HiTechCloud không đặt biến này.

## Làm việc với lõi thư

Lõi nằm ở [kho riêng](https://github.com/hitechcloudvn/hitechcloud-mail-desktop-core). Kho lõi có thể mới hơn phiên bản ứng dụng đang ghim, nên hãy đọc mã ở thẻ `v0.1.143-hitechcloud.1` khi tra cứu.

Để dựng với lõi của bạn, cần rustup, Android NDK và cargo-ndk:

```sh
git clone https://github.com/hitechcloudvn/hitechcloud-mail-desktop-core ../core
rustup target add aarch64-linux-android x86_64-linux-android
cargo install cargo-ndk
../core/scripts/build-android-core.sh
scripts/local-core.sh on      # dùng lõi ở ../core
scripts/local-core.sh off     # quay lại lõi đã phát hành
```

Để nâng phiên bản lõi, sửa `hitechcloudmail.core.version` và `hitechcloudmail.core.sha256` trong `gradle.properties`. Sửa cả `ANDROID_CORE_VERSION` và `ANDROID_CORE_SHA256` trong `tools/rebrand/patches.py` để công cụ đổi tên không ghi đè giá trị cũ.

## Kiểm thử

```sh
./gradlew testDebugUnitTest            # trên JVM
./gradlew connectedDebugAndroidTest    # cần thiết bị hoặc máy giả lập
```

| Mảng | Số ca |
| --- | --- |
| `model` | 948 |
| `features` | 62 |
| `engine` | 23 |
| `app` | 21 |
| `background` | 7 |
| `design` | 6 |

Kiểm thử chạy `AppModel` trên `SampleEngine`, không tải thư viện lõi và không ra mạng. Năm ca trên thiết bị kiểm tra `KeystoreSecretStore`. CI chưa chạy năm ca này, nên hãy tự chạy khi sửa kho bí mật.

## CI và phát hành

| Quy trình | Khi nào chạy | Làm gì |
| --- | --- | --- |
| `ci.yml` | Pull request, đẩy lên `main` | Dựng debug và release, chạy kiểm thử, lint chỉ báo cáo |
| `pr-title.yml` | Pull request | Kiểm tra tên theo Conventional Commits |
| `screenshots.yml` | Chạy riêng | Chụp màn hình trên máy giả lập với thư mẫu |
| `release.yml` | Thẻ `v*-hitechcloud.*` | Kiểm thử, dựng, đăng bản phát hành |

Các bước ra bản mới:

1. Tăng `versionCode` và `versionName` trong `app/build.gradle.kts`.
2. Thêm mục vào `CHANGELOG.md` và `CHANGES-HITECHCLOUD.md`.
3. Hợp nhất vào `main` khi CI xanh.
4. Đẩy thẻ, ví dụ `v0.1.8-hitechcloud.1`.
5. Kiểm tra trang phát hành có đủ `unsigned`, `debug-signed` và `SHA256SUMS.txt`.

Bản `debug-signed` ký bằng khoá debug tạo tạm trong mỗi lượt chạy. Vì vậy hai bản có thể khác chữ ký và không cài đè nhau được. Bản ký bằng khoá riêng chỉ xuất hiện khi kho có đủ bốn bí mật `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_PASSWORD` và `ANDROID_KEY_ALIAS`. Đến bản 0.1.8, trang phát hành chưa có tệp này.

## Thêm một tính năng

1. **Lời gọi lõi.** Kiểm tra hàm đã có trong `MailEngine`. Viết câu trả lời mẫu trong `SampleEngine`.
2. **Trạng thái.** Thêm trường vào `AppState` và hàm vào `AppModel<Mảng>.kt`. Gọi lõi qua `engine(accountId) { … }` để lỗi được xử lý thống nhất.
3. **Màn hình.** Tạo trong `features/`, dùng lại thành phần của `design/`. Đặt chữ trong `res/values/strings_*.xml` và bản dịch trong `res/values-<mã ngôn ngữ>/`.
4. **Kiểm thử.** Viết JUnit trong `app/src/test`, chạy trên `SampleEngine`.

Mọi cài đặt mới phải có trong bản sao lưu: thêm vào `PhoneSettings` cùng kiểm thử của nó.

Khi sửa mã, giữ các quy tắc trong [CONTRIBUTING.md](../../CONTRIBUTING.md): bí mật chỉ nằm trong kho Keystore, không chạy mã trong thư, không thêm việc nặng lúc khởi động, thảo luận trước khi thêm thư viện hoặc kết nối mạng mới.

## Cập nhật theo bản gốc

```sh
git fetch upstream
git switch -c sync-upstream origin/main
git merge upstream/main
python3 tools/rebrand/rebrand.py android --icons
python3 tools/rebrand/rebrand.py android --check
```

Lệnh cuối trả về 0 khi không còn tên hoặc địa chỉ của bản gốc ngoài phần ghi công. Đoạn cố ý nhắc tới dự án gốc đặt giữa hai dấu `hitechcloud:keep`. Nếu chạy công cụ mà thiếu `--check`, nó sẽ sửa tệp trong kho.

## Lỗi thường gặp khi phát triển

| Hiện tượng | Cách xử lý |
| --- | --- |
| Gradle từ chối tệp lõi | Kiểm tra phiên bản và SHA-256 trong `gradle.properties` có cùng một bản phát hành |
| Ứng dụng dùng lõi không như mong đợi | Chạy `scripts/local-core.sh status` |
| Nút Google hoặc Microsoft mở HiTechCloud ID dù đã đặt mã | Mã sai dạng được coi như để trống. Sửa `local.properties` rồi dựng lại |
| Mở với `signedIn` nhưng không thấy thư mẫu | Tham số chỉ có tác dụng ở bản debug |
| Bản release lỗi còn bản debug chạy tốt | R8 thu gọn mã ở bản release. Xem lại quy tắc giữ lớp trong tệp ProGuard |
| Android không cho cài đè | Chữ ký khác nhau. Gỡ bản cũ rồi cài lại |

## Thuật ngữ

| Từ | Nghĩa |
| --- | --- |
| Android Keystore | Kho khoá của Android, khoá bên trong không xuất ra được |
| APK | Tệp cài ứng dụng Android |
| BIMI, VMC | Chuẩn đưa logo doanh nghiệp vào thư, và chứng chỉ chứng minh logo |
| IMAP, SMTP | Cách đọc thư từ máy chủ, và cách gửi thư đi |
| Jetpack Compose | Bộ công cụ viết giao diện Android bằng Kotlin |
| JMAP | Chuẩn thư mới hơn, dùng cho cả đọc và gửi |
| JNA | Thư viện gọi mã gốc từ máy ảo Java |
| OAuth, PKCE | Cách đăng nhập không đưa mật khẩu cho ứng dụng, và phần chống lấy trộm mã |
| OpenPGP, S/MIME | Hai chuẩn ký số và mã hoá thư |
| R8 | Công cụ thu gọn mã của Android |
| SQLCipher | Cơ sở dữ liệu SQLite có mã hoá |
| StateFlow | Luồng dữ liệu luôn giữ giá trị mới nhất |
| UniFFI | Công cụ sinh hàm Kotlin và Swift từ mã Rust |
| WorkManager | Bộ lập lịch việc chạy nền của Android |
