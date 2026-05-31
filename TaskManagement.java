package com.todo;

import java.sql.*;

/**
 * Lớp TaskManagement – xử lý toàn bộ nghiệp vụ To-Do List.
 * Sử dụng JDBC + CallableStatement để gọi Stored Procedure PostgreSQL.
 */
public class TaskManagement {

    // ----------------------------------------------------------------
    // Thông tin kết nối – chỉnh lại cho đúng môi trường của bạn
    // ----------------------------------------------------------------
    private static final String DB_URL  = "jdbc:postgresql://localhost:5432/todo_db";
    private static final String DB_USER = "postgres";
    private static final String DB_PASS = "your_password";

    // ----------------------------------------------------------------
    // Lấy kết nối JDBC
    // ----------------------------------------------------------------
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // ================================================================
    // 1. THÊM CÔNG VIỆC
    // ================================================================
    /**
     * Gọi stored procedure add_task để thêm công việc mới.
     *
     * @param taskName tên công việc (không rỗng)
     * @param status   "chưa hoàn thành" hoặc "đã hoàn thành"
     */
    public void addTask(String taskName, String status) {
        // Kiểm tra đầu vào phía Java trước khi xuống DB
        if (taskName == null || taskName.trim().isEmpty()) {
            System.out.println("[LỖI] Tên công việc không được để trống.");
            return;
        }
        if (!status.equals("chưa hoàn thành") && !status.equals("đã hoàn thành")) {
            System.out.println("[LỖI] Trạng thái không hợp lệ. Chọn: chưa hoàn thành / đã hoàn thành");
            return;
        }

        String sql = "CALL add_task(?, ?)";
        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setString(1, taskName.trim());
            cs.setString(2, status);
            cs.execute();
            System.out.println("[OK] Đã thêm công việc: \"" + taskName.trim() + "\"");

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
        }
    }

    // ================================================================
    // 2. LIỆT KÊ CÔNG VIỆC
    // ================================================================
    /**
     * Gọi stored procedure list_tasks và in toàn bộ danh sách ra console.
     */
    public void listTasks() {
        String sql = "CALL list_tasks(?)";
        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            // PostgreSQL: đăng ký REFCURSOR là OUT param
            conn.setAutoCommit(false);                          // bắt buộc khi dùng REFCURSOR
            cs.registerOutParameter(1, Types.OTHER);
            cs.execute();

            ResultSet rs = (ResultSet) cs.getObject(1);

            System.out.println("\n" + "=".repeat(60));
            System.out.printf("%-5s %-35s %-20s%n", "ID", "TÊN CÔNG VIỆC", "TRẠNG THÁI");
            System.out.println("=".repeat(60));

            boolean hasRow = false;
            while (rs.next()) {
                hasRow = true;
                System.out.printf("%-5d %-35s %-20s%n",
                        rs.getInt("id"),
                        rs.getString("task_name"),
                        rs.getString("status"));
            }
            if (!hasRow) {
                System.out.println("  (Danh sách trống)");
            }
            System.out.println("=".repeat(60));

            rs.close();
            conn.commit();

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
        }
    }

    // ================================================================
    // 3. CẬP NHẬT TRẠNG THÁI
    // ================================================================
    /**
     * Gọi stored procedure update_task_status.
     *
     * @param taskId ID công việc cần cập nhật
     * @param status trạng thái mới
     */
    public void updateTaskStatus(int taskId, String status) {
        if (taskId <= 0) {
            System.out.println("[LỖI] ID phải là số nguyên dương.");
            return;
        }
        if (!status.equals("chưa hoàn thành") && !status.equals("đã hoàn thành")) {
            System.out.println("[LỖI] Trạng thái không hợp lệ. Chọn: chưa hoàn thành / đã hoàn thành");
            return;
        }

        String sql = "CALL update_task_status(?, ?)";
        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, taskId);
            cs.setString(2, status);
            cs.execute();
            System.out.println("[OK] Đã cập nhật công việc ID " + taskId + " → \"" + status + "\"");

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
        }
    }

    // ================================================================
    // 4. XÓA CÔNG VIỆC
    // ================================================================
    /**
     * Gọi stored procedure delete_task để xóa công việc theo ID.
     *
     * @param taskId ID công việc cần xóa
     */
    public void deleteTask(int taskId) {
        if (taskId <= 0) {
            System.out.println("[LỖI] ID phải là số nguyên dương.");
            return;
        }

        String sql = "CALL delete_task(?)";
        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, taskId);
            cs.execute();
            System.out.println("[OK] Đã xóa công việc ID " + taskId);

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
        }
    }

    // ================================================================
    // 5. TÌM KIẾM CÔNG VIỆC THEO TÊN
    // ================================================================
    /**
     * Gọi stored procedure search_task_by_name.
     *
     * @param taskName từ khóa tìm kiếm (không phân biệt hoa/thường)
     */
    public void searchTaskByName(String taskName) {
        if (taskName == null || taskName.trim().isEmpty()) {
            System.out.println("[LỖI] Từ khóa tìm kiếm không được để trống.");
            return;
        }

        String sql = "CALL search_task_by_name(?, ?)";
        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            conn.setAutoCommit(false);
            cs.setString(1, taskName.trim());
            cs.registerOutParameter(2, Types.OTHER);
            cs.execute();

            ResultSet rs = (ResultSet) cs.getObject(2);

            System.out.println("\nKết quả tìm kiếm cho: \"" + taskName + "\"");
            System.out.println("=".repeat(60));
            System.out.printf("%-5s %-35s %-20s%n", "ID", "TÊN CÔNG VIỆC", "TRẠNG THÁI");
            System.out.println("=".repeat(60));

            boolean hasRow = false;
            while (rs.next()) {
                hasRow = true;
                System.out.printf("%-5d %-35s %-20s%n",
                        rs.getInt("id"),
                        rs.getString("task_name"),
                        rs.getString("status"));
            }
            if (!hasRow) {
                System.out.println("  Không tìm thấy công việc nào khớp.");
            }
            System.out.println("=".repeat(60));

            rs.close();
            conn.commit();

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
        }
    }

    // ================================================================
    // 6. THỐNG KÊ CÔNG VIỆC
    // ================================================================
    /**
     * Gọi stored procedure task_statistics và in thống kê.
     */
    public void taskStatistics() {
        String sql = "CALL task_statistics(?)";
        try (Connection conn = getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            conn.setAutoCommit(false);
            cs.registerOutParameter(1, Types.OTHER);
            cs.execute();

            ResultSet rs = (ResultSet) cs.getObject(1);

            System.out.println("\n===== THỐNG KÊ CÔNG VIỆC =====");
            int total = 0;
            while (rs.next()) {
                String status  = rs.getString("status");
                int    soLuong = rs.getInt("so_luong");
                total += soLuong;
                System.out.printf("  %-20s : %d công việc%n", status, soLuong);
            }
            System.out.println("  ----------------------");
            System.out.printf("  %-20s : %d công việc%n", "Tổng cộng", total);
            System.out.println("================================");

            rs.close();
            conn.commit();

        } catch (SQLException e) {
            System.out.println("[LỖI DB] " + e.getMessage());
        }
    }
}
