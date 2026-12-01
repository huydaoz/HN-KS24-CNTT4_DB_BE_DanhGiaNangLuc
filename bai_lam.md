# Bài làm CinemaBox – Database + Backend

Họ tên:
Mã sinh viên:
Lớp:

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [ ] I1  - [ ] I2  - [ ] I3  - [ ] Endpoint GET /api/movies/{id}/showtimes
- [ ] F1  - [ ] F2  - [ ] F3  - [ ] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Sử dụng Pessimistic Write Lock trên Showtime trong transaction đặt vé. Request đầu tiên khóa suất, kiểm tra và trừ ghế; request sau chờ lấy khóa rồi đọc số ghế mới, tránh race condition và chỉ chấp nhận thừa ghế khi còn thực sự đủ. Đã kiểm chứng bằng test đồng thời.

### Cách bạn hoàn tác khi thanh toán lỗi

Thanh toán được gọi trong transaction trước khi tạo booking và trước khi thay đổi available_seats. Khi PaymentFailedException xảy ra, transaction không ghi booking và không thay đổi ghế; ngoài ra không cập nhật ghế trước khi cổng thanh toán thành công.

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

- `BookingApiTest.thanhToanTuChoiKhongThayDoiDuLieu`: đặt tại suất có tổng tiền vượt 1.000.000, mong đợi 402 và kiểm tra ghế, số booking xác nhận không đổi.
- `BookingApiTest.datVeDongThoiKhongBanVuotGhe`: nhiều luồng đặt cùng một suất, kiểm tra tổng vé và ghế còn lại khớp, không có ghế âm.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Cách thiết kế API/customer và xử lý lỗi tập trung | Sinh DTO/controller/service và các exception handler | Giữ cấu trúc controller-service-repository; sửa thông báo và validation cho đúng tên trường đề |
| 2 | Cách chống bán vượt khi đặt vé đồng thời | Pessimistic lock hoặc đồng bộ hóa JVM | Giữ Pessimistic Write Lock của JPA vì hoạt động đúng trong môi trường database nhiều instance; kiểm chứng bằng test đồng thời |
| 3 | Cách hoàn tác khi cổng thanh toán từ chối | Gọi thanh toán trước khi lưu vé/trừ ghế | Giữ nguyên thứ tự và xác nhận qua test dữ liệu không thay đổi |
