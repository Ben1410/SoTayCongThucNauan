# Prototype Sổ tay Công thức Nấu ăn

Prototype ứng dụng Desktop bằng **Java SE + Java Swing**, theo yêu cầu trong báo cáo đề tài.

## Chức năng đã mô phỏng

1. **Sổ tay món ăn:** xem danh sách, thêm, sửa, xóa công thức; lưu tên món, danh mục, thời gian nấu, độ khó, đường dẫn hình ảnh, nguyên liệu và các bước thực hiện.
2. **Tìm kiếm & lọc:** tìm theo tên món, lọc theo danh mục và chỉ hiển thị món yêu thích.
3. **Hôm nay ăn gì?:** bốc thăm ngẫu nhiên một món trong toàn bộ danh sách hoặc theo danh mục.
4. **Danh sách đi chợ:** chọn nhiều món, tự động gộp nguyên liệu trùng tên/đơn vị, cộng số lượng dạng số; sao chép checklist `[ ]` vào clipboard hoặc xuất danh sách thành file TXT UTF-8 để gửi sang điện thoại/in ra giấy.

## Cập nhật danh sách đi chợ

- Đã bỏ cột và thao tác **Đánh dấu đã mua** khỏi bảng danh sách đi chợ.
- Nút **Sao chép danh sách** tạo checklist văn bản có dấu `[ ]` ở đầu từng dòng và sao chép vào clipboard của máy tính.
- Nút **Xuất file TXT** mở hộp thoại chọn nơi lưu, tự thêm đuôi `.txt` nếu cần và lưu bằng UTF-8 để không lỗi tiếng Việt.
- Nội dung xuất ra gồm tên nguyên liệu, số lượng đã gộp và đơn vị.

## Cập nhật giao diện nút bấm

- Nút chính: nền xanh đậm, chữ trắng để dễ đọc.
- Nút phụ: nền xanh nhạt, chữ xanh đậm.
- Nút đang bị vô hiệu hóa: nền xám nhạt, chữ xám đậm.
- Màu khi rê chuột được làm đậm hơn nhưng vẫn giữ nguyên màu chữ có độ tương phản cao.
- Sử dụng Swing Cross-Platform Look & Feel để hạn chế khác biệt màu sắc giữa các máy Windows.

## Lưu ý về dữ liệu

Đây là **prototype giao diện và luồng chức năng**. Dữ liệu mẫu và các thao tác thêm/sửa/xóa hiện được lưu trong bộ nhớ khi chương trình đang chạy; đóng ứng dụng thì dữ liệu quay lại bộ mẫu. Bản này chưa kết nối MySQL/JDBC. File `database/schema.sql` là thiết kế cơ sở dữ liệu tham khảo cho giai đoạn hoàn thiện theo báo cáo.

## Yêu cầu

- JDK 17 trở lên (khuyến nghị JDK 21).
- Eclipse IDE for Java Developers.
- Không cần cài thư viện ngoài.

## Mở bằng Eclipse

1. Giải nén `SoTayCongThuc_Prototype_Eclipse_MoiNhat.zip`.
2. Mở Eclipse, chọn **File → Import... → General → Existing Projects into Workspace**.
3. Chọn **Select root directory**, trỏ đến thư mục `SoTayCongThuc_Prototype_Eclipse` vừa giải nén.
4. Chọn project `SoTayCongThuc_Prototype`, nhấn **Finish**.
5. Mở `src/vn/edu/nctu/sotay/App.java`.
6. Nhấn chuột phải trong file → **Run As → Java Application**.

Nếu Eclipse báo lỗi JRE System Library, vào **Project → Properties → Java Build Path → Libraries**, xóa JRE container bị lỗi và chọn **Add Library → JRE System Library → Workspace default JRE** (đã cấu hình JDK 17+).

## Quy ước nhập nguyên liệu

Mỗi nguyên liệu nhập trên một dòng theo mẫu:

`Tên nguyên liệu | Số lượng | Đơn vị`

Ví dụ:

```text
Thịt ba chỉ | 500 | g
Nước mắm | 2 | muỗng
Trứng vịt | 4 | quả
```

Khi tạo danh sách đi chợ, ứng dụng gộp các nguyên liệu cùng tên và cùng đơn vị. Số lượng dạng số sẽ được cộng lại.

## Cấu trúc thư mục

```text
SoTayCongThuc_Prototype_Eclipse/
├── .project
├── .classpath
├── README.md
├── database/
│   └── schema.sql
└── src/
    └── vn/edu/nctu/sotay/
        └── App.java
```
