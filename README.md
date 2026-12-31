<p align="center"><img src="res/drawable-nodpi/banner.png" alt="Audio Switch trên Xiaomi Google TV" width="460"></p>

# Audio Switch 4.0

Gán một phím remote để chuyển giữa **loa TV** và **cổng quang S/PDIF** ngay khi đang xem phim trên TV Xiaomi. Sau khi xác nhận đầu ra, ứng dụng hiện thông báo ở giữa cạnh dưới màn hình.

**Mã Downloader** · [**1395642**](https://aftv.news/1395642)

Mở **Downloader** trên TV, nhập **1395642** rồi chọn **Go** để tải **AudioSwitch-4.0.apk**.

[**GitHub Releases · 4.0**](https://github.com/vanncuong97/Audio-Switch/releases/tag/v4.0) · [**Tải APK đã ký**](https://github.com/vanncuong97/Audio-Switch/releases/download/v4.0/AudioSwitch-4.0.apk) · [SHA-256](https://github.com/vanncuong97/Audio-Switch/releases/download/v4.0/SHA256SUMS.txt) · [Ghi chú phát hành](releases/v4.0/README.md)

**Phiên bản 4.0** · Bản dựng của [vanncuong97](https://github.com/vanncuong97) · Android TV và Google TV từ Android 9

## Giao diện

**Trên TV Xiaomi** · Màn hình chính cho biết loa đang dùng và các phím đã gán. Trong ví dụ này, phím xanh dương dùng để đổi qua lại, phím vàng chọn loa TV và phím xanh lá chọn loa ngoài.

[![Audio Switch 4.0 đang phát qua cổng quang, Trợ năng hoạt động và ADB nội bộ đã kết nối](docs/screenshots/main.png)](docs/screenshots/main.png)

<details>
<summary>Xem thời điểm chuyển từ cổng quang sang loa TV</summary>

Khi nút hiện **Đang chuyển…**, ứng dụng đang kiểm tra đầu ra mới. Thông báo xác nhận sẽ hiện sau khi kiểm tra xong nếu bạn đã bật hiển thị.

[![Màn hình TV Xiaomi trong lúc Audio Switch chuyển đầu ra âm thanh](docs/screenshots/switching.png)](docs/screenshots/switching.png)

</details>

**Thiết lập trên Google TV** · Hai ảnh dưới được chụp trên máy ảo. Chọn ảnh để xem kích thước đầy đủ.

| Gán phím remote | Thông báo khi đổi loa |
| :--- | :--- |
| [![Dòng Đổi qua lại đang chờ người dùng nhấn phím muốn gán](docs/screenshots/remote.png)](docs/screenshots/remote.png) | [![Tùy chọn hiển thị trên màn hình và đọc thông báo đang bật, âm báo đang tắt](docs/screenshots/notifications.png)](docs/screenshots/notifications.png) |
| Khi thấy **Nhấn nút…**, bấm phím muốn gán. | Bật hoặc tắt riêng phần hiển thị, âm báo và giọng đọc. |

## Gán một phím đổi loa

1. Cài Audio Switch rồi mở ứng dụng. Kiểm tra **ADB nội bộ** và bật **Trợ năng** cho Audio Switch để dùng phím khi đang xem phim.
2. Trong **Gán phím remote**, chọn **Đổi qua lại** và nhấn **OK**. Bấm phím muốn dùng, chẳng hạn phím xanh dương. Chọn phím bạn ít dùng vì ứng dụng sẽ nhận phím này khi sẵn sàng đổi loa.
3. Quay lại video. Bấm phím đã gán một lần để đổi loa, bấm lần nữa để trở về đầu ra trước. Giữ phím chỉ tính là một lần bấm.

Muốn gán riêng từng đầu ra, chọn **Loa TV** hoặc **Loa ngoài**. Để bỏ gán, chọn dòng đã gán, nhấn **OK** rồi nhấn **OK** lần nữa. Nhấn **Quay lại** để hủy thao tác. Một số phím hệ thống có thể bị TV giữ lại.

## Thông báo khi đổi loa

- Trong **Thông báo khi đổi loa**, bật hoặc tắt riêng **Hiển thị trên màn hình**, **Âm báo** và **Đọc thông báo**.
- Khi đã xác minh chuyển thành công, app báo “Đã chuyển ra loa ngoài” hoặc “Đã chuyển qua loa TV”. Nếu chọn đúng loa đang dùng, app báo “Đang sử dụng loa ngoài” hoặc “Đang sử dụng loa TV”.
- Bốn câu tiếng Việt được phát từ tệp có sẵn trong app, không cần tải giọng đọc. Kiểm tra kết nối và khởi động dịch vụ không phát thông báo thành công.
- Bản 4.0 tạm gác nhận lệnh giọng nói. Nút micro và chức năng tìm kiếm vẫn do TV xử lý. Audio Switch không yêu cầu đọc nội dung cửa sổ, không thu âm, không đọc nhật ký nhận dạng và không dừng ứng dụng Google.

## Cài đặt và khả năng tương thích

Ứng dụng dùng cùng tên gói và khóa ký với các bản trước. Cài đè để giữ phím đã gán và tùy chọn thông báo. Sau khi cập nhật, kiểm tra lại trạng thái Trợ năng. Android hoặc Play Protect có thể giới hạn cài đặt và Trợ năng với ứng dụng tải ngoài. Hãy giữ các cơ chế bảo vệ của TV.

Có thể cài từ Android 9. Khả năng chuyển loa phụ thuộc cổng quang, ADB nội bộ và phần mềm của từng TV. Chưa xác minh trên mọi dòng Xiaomi.

## Kiểm tra TV Xiaomi

Ứng dụng dùng cùng điều kiện kiểm tra cho mọi model. Tên máy và mã thiết bị chỉ xuất hiện trên màn hình Thông tin TV. Để sử dụng cần Android TV hoặc Google TV từ Android 9 (API 28), có ADB xác thực trên 127.0.0.1 cổng 5555 và giao diện điều khiển âm thanh phù hợp. Chưa có ghép đôi ADB bằng mã Wi-Fi và cổng động.

1. Mở Audio Switch và chọn **Kết nối ADB** nếu cần. Chỉ cho phép khi tin tưởng app và mã khóa trong hai hộp thoại trùng nhau. ADB có quyền điều khiển hệ thống. Dùng trên mạng tin cậy.
2. Chọn **Thông tin TV** để xem riêng trạng thái ADB, âm thanh và Trợ năng. Chỉ cần ghi tên model, phiên bản Android và mã kiểm tra, không chia sẻ mã khóa.
3. Khi đã xác minh loa hiện tại và hệ thống khai báo hỗ trợ cả loa TV lẫn S/PDIF trên cùng mô-đun đầu ra, app cho phép thử đổi loa. Nếu chưa đủ dữ liệu, chọn đầu ra còn thiếu một lần trong cài đặt âm thanh của TV rồi quay lại app. Mã 32 cần thử loa TV. Mã 33 cần thử S/PDIF nếu có. Dữ liệu đã quan sát được lưu theo bản hệ thống của từng TV.
4. Mã 21 hoặc 28 cho biết kết nối ADB chưa phù hợp. Mã 23, 24, 26, 27 liên quan đến khóa hoặc xác nhận. Mã 29, 30, 31, 34 liên quan đến lệnh âm thanh hoặc dữ liệu đầu ra. Không thay đổi thiết lập bảo mật của TV để xử lý các mã này.
5. Có thể đổi loa trong app trước. Trên Android 14, việc kích hoạt Trợ năng ngay trong app cần hồ sơ chính, kết nối và đầu ra đã được xác minh. Dịch vụ nhận phím đã gán và hiển thị thông báo. Khi chọn **Đồng ý kích hoạt**, app dùng ADB nội bộ để cho phép cài đặt bị hạn chế riêng cho chính nó nếu cần và bật dịch vụ. Có thể tắt trong cài đặt Trợ năng của TV.
6. Khi thử với phim, kiểm tra loa TV, S/PDIF, rồi quay lại loa ban đầu. Xác nhận âm thanh bằng tai, hình ảnh không bị gián đoạn và mỗi lệnh chỉ có một thông báo. Nếu dùng HDMI ARC, Bluetooth hoặc nhiều đầu ra cùng lúc, app có thể từ chối thao tác để tránh đổi nhầm.

## Trạng thái trên màn hình chính

- **Trợ năng** hiển thị “Hoạt động” khi dịch vụ của Audio Switch đã sẵn sàng, “Chưa bật” nếu chưa bật trong hệ thống hoặc “Đang kết nối” trong lúc chờ. Nếu sau 6 giây vẫn chưa sẵn sàng, app báo “Mất kết nối”. Khi đã hoạt động, chọn ô này để quản lý dịch vụ trong Cài đặt.
- **ADB nội bộ** hiển thị “Đang kiểm tra” khi mở lại app hoặc kiểm tra đầu ra. Xác thực thành công sẽ hiện “Đã kết nối”. Nếu chưa có khóa, app báo “Cần cấp quyền”. Khi bạn bấm Kết nối để xin quyền, app hiện “Chờ xác nhận”. Việc kiểm tra tự động không yêu cầu cấp lại quyền và không đổi loa.
- ADB kết nối theo từng lần sử dụng. Trạng thái cho biết kết quả kiểm tra gần nhất. Khi màn hình chính đang mở và có tiêu điểm, app định kỳ xác thực lại mà không chạy lệnh đổi loa hoặc hiện yêu cầu cấp quyền. Việc kiểm tra của màn hình này dừng khi rời app. Khi Trợ năng hoạt động, dịch vụ kiểm tra lúc bắt đầu và có thể thử lại sau lỗi tạm thời với khoảng chờ tăng dần, tối đa một lần mỗi phút khi đã đạt giới hạn chờ. Việc này dừng khi trạng thái đã được xác minh, cần cấp quyền hoặc dịch vụ bị ngắt.

## Cách hoạt động và giới hạn

Ứng dụng tạo khóa riêng trên TV và kết nối ADB với chính TV tại `127.0.0.1:5555`. Quyền ADB có phạm vi hệ thống. App chỉ cho phép các thao tác được định nghĩa sẵn. Có thể xóa khóa nội bộ trong phần kết nối. Không cấp quyền root hay WRITE_SECURE_SETTINGS. App không thay đổi trợ lý hoặc launcher mặc định.

App chọn cách gọi dịch vụ âm thanh phù hợp với bản hệ thống. Trên Android 9–12, app đối chiếu mã đầu ra, thiết bị phát, trạng thái hoạt động và luồng nhạc. Khi có nhiều đầu ra mà app chưa phân biệt được, app dừng kiểm tra để tránh đổi nhầm. App kiểm tra thiết bị thực tế, luồng nhạc, đường phát khi hoạt động hoặc chính sách phát tiếp theo khi nghỉ. Nếu không xác minh được sau khi chuyển, app cố gắng khôi phục đầu ra ban đầu. Trên bản hệ thống MiTV-MOEU0 đã thử, Xiaomi có thể chuyển đường phát xong nhưng Android từ chối lưu một cài đặt liên quan. Khi nhận đúng lỗi này và thiết bị đã đổi, app xác minh lại đường phát hai lần, không thử ghi cài đặt bị từ chối. Lựa chọn có thể không giữ sau khi khởi động lại. TV không kiểm tra được dây quang, bộ giải mã và loa ở đầu bên kia. Hãy nghe trực tiếp khi kiểm tra phần đó.

## Âm thanh thông báo

Bốn câu tiếng Việt trong [res/raw](res/raw) được xuất trực tiếp từ bộ đọc Google trên Android bằng giọng `vi-vn-x-gft-network` đã dùng ở bản 3.5. Từ bản 3.7, app lưu âm thanh Ogg Vorbis một kênh ở 48 kHz và thêm khoảng lặng ngắn ở đầu để loa quang có thời gian nhận tín hiệu. Ứng dụng phát tệp cục bộ, không gọi dịch vụ đọc của Google.

## Dựng từ mã nguồn

Dùng Windows, PowerShell 7, JDK 17 trở lên, Android SDK Platform 35 và Build Tools 35.0.0. Đặt `ANDROID_HOME` hoặc dùng SDK mặc định trong `%LOCALAPPDATA%\Android\Sdk`.

```powershell
.\Build-Portable.ps1
Get-ChildItem .\tests\Test-*.ps1 | ForEach-Object { & $_.FullName }
```

Bản dựng thử nằm ở `build\portable\DoiLoaTV-debug.apk`, dùng khóa thử cục bộ. Bản này chỉ dùng để cài mới trên máy thử. Các bài kiểm thử Android trên máy tính dùng SDK 35 tại đường dẫn mặc định. Kiểm thử không kết nối TV thật. Để tạo lại biểu tượng từ tệp SVG, chạy `.\tools\Build-Icon.ps1` trong PowerShell 7 trên Windows. Sau đó chạy `java tools/Build-Brand.java` để dựng ảnh bìa từ biểu tượng mới và phông Segoe UI.

Để ký cập nhật, dùng khóa gốc với `-KeyStorePath` và `-KeyAlias`. Truyền mật khẩu bằng biến môi trường `DOILOA_KEYSTORE_PASSWORD` và `DOILOA_KEY_PASSWORD` nếu khác nhau. Khóa ký, thông tin ADB của TV, mật khẩu và thư mục dựng không nằm trong kho.
