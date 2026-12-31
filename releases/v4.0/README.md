# Audio Switch 4.0

Gán phím remote để chuyển giữa loa TV và cổng quang S/PDIF. Thông báo xuất hiện sau khi ứng dụng xác minh đầu ra âm thanh.

**Mã Downloader** · [**1395642**](https://aftv.news/1395642)

Mở **Downloader** trên TV, nhập **1395642** rồi chọn **Go** để tải **AudioSwitch-4.0.apk**.

[**GitHub Releases · 4.0**](https://github.com/vanncuong97/DoiLoaTV/releases/tag/v4.0) · [**Tải APK đã ký**](https://github.com/vanncuong97/DoiLoaTV/releases/download/v4.0/AudioSwitch-4.0.apk) · [SHA-256](https://github.com/vanncuong97/DoiLoaTV/releases/download/v4.0/SHA256SUMS.txt) · [Hướng dẫn cài đặt và gán phím](../../README.md)

**Phiên bản 4.0** · Bản dựng của [vanncuong97](https://github.com/vanncuong97)

## Thay đổi

- Ưu tiên gán một phím **Đổi qua lại**. Vẫn có thể gán riêng **Loa TV** và **Loa ngoài**.
- Hiển thị phiên bản và người dựng ngay dưới tên ứng dụng. Giữ ba tùy chọn thông báo trên màn hình, âm báo và đọc tiếng Việt ngoại tuyến.
- Tạm gác điều khiển bằng giọng nói. Dịch vụ Trợ năng chỉ yêu cầu lọc phím, không yêu cầu đọc nội dung cửa sổ.
- Giữ tên gói và thành phần Trợ năng cũ để hỗ trợ cập nhật. Mã phiên bản Android tăng lên 5.

## Kiểm tra bản dựng

- Đã dựng APK từ mã nguồn, kiểm tra chữ ký và đối chiếu chứng thư với bản trước. APK hỗ trợ cài đặt từ Android 9.
- Cả 9 bộ kiểm tra trên máy tính đều đạt. Trong đó có 39 kiểm tra phím mô phỏng, bao gồm nhấn giữ, đổi phím, bỏ gán và bỏ qua phím trợ lý. Các bài kiểm tra cũng bao gồm xác minh đầu ra, thông báo, kết nối và phục hồi ADB.
- Đã kiểm tra APK chứa đủ bốn tệp đọc thông báo và không còn mã nhận lệnh Google.
- Đã cài đè trên một TV Xiaomi chạy Android 14. Ba phím đã gán được giữ lại, Trợ năng hoạt động và ADB nội bộ đã kết nối. Android xác nhận đầu ra lần lượt là loa TV và cổng quang.
- Chưa xác minh phím remote vật lý khi đang phát video. Phím màu mô phỏng qua ADB chưa kích hoạt chuyển loa trong lần kiểm tra này.
