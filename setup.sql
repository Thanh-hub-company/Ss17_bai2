-- ============================================================
--  TO-DO LIST DATABASE SETUP
--  Database: PostgreSQL
-- ============================================================

-- Tạo database (chạy riêng nếu cần)
-- CREATE DATABASE todo_db;

-- Kết nối vào todo_db rồi chạy phần còn lại
-- \c todo_db;

-- ============================================================
-- 1. TẠO BẢNG tasks
-- ============================================================
DROP TABLE IF EXISTS tasks;

CREATE TABLE tasks (
    id        SERIAL PRIMARY KEY,
    task_name VARCHAR(255) NOT NULL,
    status    VARCHAR(50)  NOT NULL
                  CHECK (status IN ('chưa hoàn thành', 'đã hoàn thành'))
);

-- ============================================================
-- 2. STORED PROCEDURE: add_task
--    Thêm một công việc mới vào bảng tasks
-- ============================================================
CREATE OR REPLACE PROCEDURE add_task(
    p_task_name VARCHAR,
    p_status    VARCHAR
)
LANGUAGE plpgsql
AS $$
BEGIN
    -- Kiểm tra tên công việc không rỗng
    IF TRIM(p_task_name) = '' THEN
        RAISE EXCEPTION 'Tên công việc không được để trống.';
    END IF;

    -- Kiểm tra trạng thái hợp lệ
    IF p_status NOT IN ('chưa hoàn thành', 'đã hoàn thành') THEN
        RAISE EXCEPTION 'Trạng thái phải là "chưa hoàn thành" hoặc "đã hoàn thành".';
    END IF;

    INSERT INTO tasks (task_name, status)
    VALUES (TRIM(p_task_name), p_status);

    RAISE NOTICE 'Đã thêm công việc: %', p_task_name;
END;
$$;

-- ============================================================
-- 3. STORED PROCEDURE: list_tasks
--    Trả về toàn bộ danh sách công việc (dùng REFCURSOR)
-- ============================================================
CREATE OR REPLACE PROCEDURE list_tasks(
    INOUT p_cursor REFCURSOR DEFAULT 'task_cursor'
)
LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_cursor FOR
        SELECT id, task_name, status
        FROM tasks
        ORDER BY id;
END;
$$;

-- ============================================================
-- 4. STORED PROCEDURE: update_task_status
--    Cập nhật trạng thái công việc theo ID
-- ============================================================
CREATE OR REPLACE PROCEDURE update_task_status(
    p_id     INT,
    p_status VARCHAR
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_count INT;
BEGIN
    -- Kiểm tra ID tồn tại
    SELECT COUNT(*) INTO v_count FROM tasks WHERE id = p_id;
    IF v_count = 0 THEN
        RAISE EXCEPTION 'Không tìm thấy công việc với ID = %.', p_id;
    END IF;

    -- Kiểm tra trạng thái hợp lệ
    IF p_status NOT IN ('chưa hoàn thành', 'đã hoàn thành') THEN
        RAISE EXCEPTION 'Trạng thái phải là "chưa hoàn thành" hoặc "đã hoàn thành".';
    END IF;

    UPDATE tasks SET status = p_status WHERE id = p_id;

    RAISE NOTICE 'Đã cập nhật trạng thái công việc ID % thành "%".', p_id, p_status;
END;
$$;

-- ============================================================
-- 5. STORED PROCEDURE: delete_task
--    Xóa công việc theo ID
-- ============================================================
CREATE OR REPLACE PROCEDURE delete_task(
    p_id INT
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_count INT;
BEGIN
    SELECT COUNT(*) INTO v_count FROM tasks WHERE id = p_id;
    IF v_count = 0 THEN
        RAISE EXCEPTION 'Không tìm thấy công việc với ID = %.', p_id;
    END IF;

    DELETE FROM tasks WHERE id = p_id;

    RAISE NOTICE 'Đã xóa công việc ID %.', p_id;
END;
$$;

-- ============================================================
-- 6. STORED PROCEDURE: search_task_by_name
--    Tìm công việc theo tên (không phân biệt hoa/thường)
-- ============================================================
CREATE OR REPLACE PROCEDURE search_task_by_name(
    p_name   VARCHAR,
    INOUT p_cursor REFCURSOR DEFAULT 'search_cursor'
)
LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_cursor FOR
        SELECT id, task_name, status
        FROM tasks
        WHERE task_name ILIKE '%' || p_name || '%'
        ORDER BY id;
END;
$$;

-- ============================================================
-- 7. STORED PROCEDURE: task_statistics
--    Thống kê số lượng công việc theo trạng thái
-- ============================================================
CREATE OR REPLACE PROCEDURE task_statistics(
    INOUT p_cursor REFCURSOR DEFAULT 'stats_cursor'
)
LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_cursor FOR
        SELECT
            status,
            COUNT(*) AS so_luong
        FROM tasks
        GROUP BY status
        ORDER BY status;
END;
$$;

-- ============================================================
-- Dữ liệu mẫu để kiểm tra
-- ============================================================
CALL add_task('Học Java JDBC', 'chưa hoàn thành');
CALL add_task('Làm bài tập To-Do List', 'đã hoàn thành');
CALL add_task('Ôn thi cuối kỳ', 'chưa hoàn thành');
CALL add_task('Đọc sách Design Pattern', 'chưa hoàn thành');
CALL add_task('Viết báo cáo thực tập', 'đã hoàn thành');
