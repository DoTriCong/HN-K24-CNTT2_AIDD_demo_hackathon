# Kế hoạch

| Bước | Nội dung | Kiểm chứng trước khi commit |
|---|---|---|
| 0 | Commit nguyên trạng starter kit | `git log`, không có `.env` |
| 1 | Quy ước, đặc tả, kế hoạch | Đọc lại đối chiếu đề |
| 2 | Vấn đề 1: schema, entity, danh sách/lọc, tạo, huỷ, xử lý lỗi | curl trên MySQL 8: lọc `" milo "`, 400, 409 |
| 3 | Vấn đề 2: đổi lịch, phí, lịch sử | curl: 0/15/30%, lần 3, ngày đầy |
| 4 | Vấn đề 3: hoàn tất, PAW10, báo cáo ngày | curl: trần 100.000, 400, 409, số liệu báo cáo |
| 5 | Ghép React | `npm run build`, thao tác thật trên trình duyệt, tải lại trang |
| 6 | `scripts/verify.sh`, `submission.md` | Chạy lại từ DB mới, dán output thật |
