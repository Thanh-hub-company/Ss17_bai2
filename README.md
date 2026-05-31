# Hệ Thống Quản Lý To-Do List
**Java + JDBC + PostgreSQL**

---

## Cấu trúc project

```
todo-project/
├── sql/
│   └── setup.sql              ← Tạo DB, bảng, stored procedures
└── src/
    └── com/todo/
        ├── TaskManagement.java ← Lớp nghiệp vụ (gọi stored procedure)
        └── Main.java           ← Chương trình chính (menu console)
```

---

## Hướng dẫn cài đặt

### Bước 1 – Chuẩn bị PostgreSQL
```bash
# Đăng nhập PostgreSQL
psql -U postgres

# Tạo database
CREATE DATABASE todo_db;

# Kết nối vào todo_db
\c todo_db
```

### Bước 2 – Chạy script SQL
```bash
psql -U postgres -d todo_db -f sql/setup.sql
```
Script sẽ tự động:
- Tạo bảng `tasks`
- Tạo 6 stored procedures
- Chèn 5 dòng dữ liệu mẫu

### Bước 3 – Tải JDBC Driver
Tải file `postgresql-xx.x.x.jar` từ:
https://jdbc.postgresql.org/download/

### Bước 4 – Chỉnh thông tin kết nối
Mở `TaskManagement.java`, sửa 3 hằng số:
```java
private static final String DB_URL  = "jdbc:postgresql://localhost:5432/todo_db";
private static final String DB_USER = "postgres";
private static final String DB_PASS = "your_password";  // ← đổi password
```

### Bước 5 – Biên dịch và chạy
```bash
# Biên dịch (thêm JDBC driver vào classpath)
javac -cp ".;postgresql-42.x.x.jar" -encoding UTF-8 src/com/todo/*.java -d out/

# Chạy chương trình
java -cp ".;postgresql-42.x.x.jar;out" com.todo.Main
```
> Linux/macOS: thay `;` bằng `:`

---

## Stored Procedures

| Procedure              | Tham số                          | Mô tả                         |
|------------------------|----------------------------------|-------------------------------|
| `add_task`             | `p_task_name`, `p_status`        | Thêm công việc mới            |
| `list_tasks`           | `p_cursor` (OUT REFCURSOR)       | Liệt kê tất cả công việc      |
| `update_task_status`   | `p_id`, `p_status`               | Cập nhật trạng thái theo ID   |
| `delete_task`          | `p_id`                           | Xóa công việc theo ID         |
| `search_task_by_name`  | `p_name`, `p_cursor` (OUT)       | Tìm theo tên (không phân biệt hoa thường) |
| `task_statistics`      | `p_cursor` (OUT REFCURSOR)       | Thống kê theo trạng thái      |

---

## Xử lý lỗi

| Tình huống                   | Xử lý                                      |
|------------------------------|--------------------------------------------|
| Nhập tên công việc trống     | Thông báo lỗi, yêu cầu nhập lại           |
| Nhập ID không phải số        | `NumberFormatException` → thông báo lỗi   |
| ID không tồn tại trong DB    | `SQLException` từ procedure → in thông báo |
| Trạng thái không hợp lệ      | Kiểm tra cả Java lẫn DB (CHECK constraint)|
| Lỗi kết nối DB               | `SQLException` → in thông báo rõ ràng     |
