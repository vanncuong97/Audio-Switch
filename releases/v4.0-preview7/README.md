# Audio Switch 4.0 Preview 7

[**Downloader 4958957**](#downloader) · [**Tải APK đã ký**](https://raw.githubusercontent.com/vanncuong97/DoiLoaTV/main/releases/v4.0-preview7/AudioSwitch-4.0-preview7.apk) · [SHA-256](SHA256SUMS.txt) · [Hướng dẫn cài đặt](../../README.md)

Bản thử nghiệm cho TV Xiaomi quốc tế chạy Android TV hoặc Google TV từ Android 9. Ứng dụng kiểm tra ADB nội bộ và đầu ra âm thanh của từng TV. Khả năng chuyển loa phụ thuộc model và firmware.

## Thay đổi từ Preview 3

- Chuẩn bị kết nối ADB nội bộ khi bảng Google xuất hiện. Khi thấy câu lệnh đổi loa phù hợp, ứng dụng đối chiếu với kết quả nhận dạng cuối và kiểm tra cửa sổ Google.
- Ưu tiên xử lý câu lệnh đã xác nhận để giảm khả năng Google gửi yêu cầu tìm kiếm sang YouTube. Giữ nguyên nút micro, câu lệnh và trợ lý mặc định.
- Giữ tối đa tám lần đo thời gian xử lý trong bộ nhớ để hỗ trợ chẩn đoán. Ứng dụng không lưu giọng nói hoặc bản chép lời.

## Giới hạn khi xem YouTube

Google có thể tạm dừng video hoặc mở tìm kiếm ngay cả khi loa đã chuyển. Để đổi loa mà tránh kích hoạt Google, hãy gán một phím remote trong Audio Switch. Nhận lệnh bằng micro cần Android 13 trở lên và ứng dụng Google tương thích.

## Kết quả kiểm thử

Cả 11 nhóm kiểm thử trên Windows đều đạt. Trên một TV Xiaomi chạy Android 14, ứng dụng đã đổi được cả hai chiều giữa loa TV và cổng quang. Khi dùng nút micro của remote vật lý, Google vẫn gửi yêu cầu sang YouTube trong 2 trên 14 lượt mà ứng dụng đã xác nhận.

Trong một phép thử khác, remote qua mạng gửi 100 mẫu câu tiếng Việt khi video đang phát. Google nhận đúng 12 lệnh và ứng dụng xác nhận đúng đầu ra ở cả 12 lượt. Hai trong số đó vẫn mở YouTube. Có 86 lượt nhận thành câu khác, trong đó 84 lượt mở YouTube. Hai lượt thiếu kết quả nhận dạng cuối. TV báo ngôn ngữ hệ thống là tiếng Anh (Mỹ) khi kiểm tra. Kết quả này phụ thuộc câu mẫu và môi trường thử, không đại diện cho mọi remote hay dòng TV.

## Thông tin APK

| Thuộc tính | Giá trị |
| --- | --- |
| Tệp | `AudioSwitch-4.0-preview7.apk` |
| Tên gói | `vn.cuong.doiloa` |
| Phiên bản | `4.0-preview7` · versionCode `4` |
| Android tối thiểu | 9 (API 28) |
| SHA-256 | `99170e0cdbe4305ac4f8e5331335013c740fce6ce24d034a3f84d184d6460068` |

## Downloader

Mở **Downloader** trên TV, nhập mã bên dưới rồi chọn **Go** để tải `AudioSwitch-4.0-preview7.apk`.

**Mã Downloader** · [**4958957**](https://aftv.news/4958957)
