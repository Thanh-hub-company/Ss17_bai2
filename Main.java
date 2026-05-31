package com.todo;

import java.util.Scanner;

/**
 * Lớp Main – chương trình chính của ứng dụng To-Do List.
 * Hiển thị menu console và gọi các phương thức của TaskManagement.
 */
public class Main {

    private static final TaskManagement tm      = new TaskManagement();
    private static final Scanner        scanner = new Scanner(System.in, "UTF-8");

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║    ỨNG DỤNG QUẢN LÝ TO-DO LIST       ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Chọn chức năng: ");

            switch (choice) {
                case 1 -> handleAddTask();
                case 2 -> tm.listTasks();
                case 3 -> handleUpdateStatus();
                case 4 -> handleDeleteTask();
                case 5 -> handleSearchTask();
                case 6 -> tm.taskStatistics();
                case 0 -> {
                    System.out.println("Tạm biệt!");
                    running = false;
                }
                default -> System.out.println("[LỖI] Lựa chọn không hợp lệ. Vui lòng thử lại.");
            }
        }
        scanner.close();
    }

    // ----------------------------------------------------------------
    // In menu chính
    // ----------------------------------------------------------------
    private static void printMenu() {
        System.out.println();
        System.out.println("┌─────────────────────────────────────┐");
        System.out.println("│              MENU CHÍNH              │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│  1. Thêm công việc                  │");
        System.out.println("│  2. Liệt kê công việc               │");
        System.out.println("│  3. Cập nhật trạng thái             │");
        System.out.println("│  4. Xóa công việc                   │");
        System.out.println("│  5. Tìm kiếm công việc              │");
        System.out.println("│  6. Thống kê công việc              │");
        System.out.println("│  0. Thoát                           │");
        System.out.println("└─────────────────────────────────────┘");
    }

    // ----------------------------------------------------------------
    // Xử lý: Thêm công việc
    // ----------------------------------------------------------------
    private static void handleAddTask() {
        System.out.println("\n--- THÊM CÔNG VIỆC ---");
        String name = readString("Nhập tên công việc: ");
        String status = readStatus();
        tm.addTask(name, status);
    }

    // ----------------------------------------------------------------
    // Xử lý: Cập nhật trạng thái
    // ----------------------------------------------------------------
    private static void handleUpdateStatus() {
        System.out.println("\n--- CẬP NHẬT TRẠNG THÁI ---");
        tm.listTasks();  // Hiển thị danh sách để người dùng chọn ID
        int id = readInt("Nhập ID công việc cần cập nhật: ");
        String status = readStatus();
        tm.updateTaskStatus(id, status);
    }

    // ----------------------------------------------------------------
    // Xử lý: Xóa công việc
    // ----------------------------------------------------------------
    private static void handleDeleteTask() {
        System.out.println("\n--- XÓA CÔNG VIỆC ---");
        tm.listTasks();
        int id = readInt("Nhập ID công việc cần xóa: ");

        // Xác nhận trước khi xóa
        System.out.print("Bạn có chắc muốn xóa công việc ID " + id + "? (y/n): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("y")) {
            tm.deleteTask(id);
        } else {
            System.out.println("Đã hủy thao tác xóa.");
        }
    }

    // ----------------------------------------------------------------
    // Xử lý: Tìm kiếm công việc
    // ----------------------------------------------------------------
    private static void handleSearchTask() {
        System.out.println("\n--- TÌM KIẾM CÔNG VIỆC ---");
        String keyword = readString("Nhập từ khóa tìm kiếm: ");
        tm.searchTaskByName(keyword);
    }

    // ================================================================
    // CÁC HÀM ĐỌC DỮ LIỆU TỪ CONSOLE (có try/catch xử lý lỗi)
    // ================================================================

    /**
     * Đọc một chuỗi không rỗng từ console.
     * Lặp lại nếu người dùng nhập trống.
     */
    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine();
                if (input == null || input.trim().isEmpty()) {
                    System.out.println("[LỖI] Không được để trống. Vui lòng nhập lại.");
                } else {
                    return input.trim();
                }
            } catch (Exception e) {
                System.out.println("[LỖI] Lỗi đọc dữ liệu: " + e.getMessage());
            }
        }
    }

    /**
     * Đọc một số nguyên từ console.
     * Lặp lại nếu người dùng nhập sai kiểu dữ liệu.
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("[LỖI] Vui lòng nhập một số nguyên.");
                    continue;
                }
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("[LỖI] Sai kiểu dữ liệu – vui lòng nhập số nguyên.");
            } catch (Exception e) {
                System.out.println("[LỖI] " + e.getMessage());
            }
        }
    }

    /**
     * Hiển thị menu chọn trạng thái và đọc lựa chọn.
     */
    private static String readStatus() {
        while (true) {
            System.out.println("Chọn trạng thái:");
            System.out.println("  1. Chưa hoàn thành");
            System.out.println("  2. Đã hoàn thành");
            int choice = readInt("Lựa chọn (1/2): ");
            switch (choice) {
                case 1 -> { return "chưa hoàn thành"; }
                case 2 -> { return "đã hoàn thành"; }
                default -> System.out.println("[LỖI] Vui lòng chọn 1 hoặc 2.");
            }
        }
    }
}
