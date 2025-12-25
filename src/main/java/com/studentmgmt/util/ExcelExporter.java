package com.studentmgmt.util;

import com.studentmgmt.model.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Utility class để xuất dữ liệu ra file Excel
 */
public class ExcelExporter {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    /**
     * Xuất danh sách sinh viên ra file Excel
     * @param students Danh sách sinh viên
     * @param filePath Đường dẫn file xuất
     * @throws IOException nếu có lỗi ghi file
     */
    public static void exportStudents(List<Student> students, String filePath) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Danh sách sinh viên");
            
            // Tạo style cho header
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // Tạo header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"STT", "Mã SV", "Họ và tên", "Giới tính", "Ngày sinh", 
                               "Điện thoại", "Email", "Lớp", "Trạng thái"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Tạo data rows
            CellStyle dataStyle = createDataStyle(workbook);
            int rowNum = 1;
            
            for (Student student : students) {
                Row row = sheet.createRow(rowNum);
                
                createCell(row, 0, rowNum, dataStyle);
                createCell(row, 1, student.getStudentCode(), dataStyle);
                createCell(row, 2, student.getFullName(), dataStyle);
                createCell(row, 3, student.getGender(), dataStyle);
                createCell(row, 4, student.getDob() != null ? 
                          student.getDob().format(DATE_FORMATTER) : "", dataStyle);
                createCell(row, 5, student.getPhone(), dataStyle);
                createCell(row, 6, student.getEmail(), dataStyle);
                createCell(row, 7, student.getClassName() != null ? 
                          student.getClassName() : "", dataStyle);
                createCell(row, 8, student.isStatus() ? "Đang học" : "Nghỉ học", dataStyle);
                
                rowNum++;
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // Ghi file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }
        }
    }
    
    /**
     * Xuất danh sách đăng ký ra file Excel
     * @param enrollments Danh sách đăng ký
     * @param filePath Đường dẫn file xuất
     * @throws IOException nếu có lỗi ghi file
     */
    public static void exportEnrollments(List<com.studentmgmt.model.Enrollment> enrollments, String filePath) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Danh sách đăng ký");
            
            // Tạo style cho header
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // Tạo header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"STT", "Mã SV", "Tên sinh viên", "Mã môn", "Tên môn học", 
                               "Học kỳ", "Ngày ĐK", "Ghi chú"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Tạo data rows
            CellStyle dataStyle = createDataStyle(workbook);
            int rowNum = 1;
            
            for (com.studentmgmt.model.Enrollment enrollment : enrollments) {
                Row row = sheet.createRow(rowNum);
                
                createCell(row, 0, rowNum, dataStyle);
                createCell(row, 1, enrollment.getStudentCode(), dataStyle);
                createCell(row, 2, enrollment.getStudentName(), dataStyle);
                createCell(row, 3, enrollment.getCourseCode(), dataStyle);
                createCell(row, 4, enrollment.getCourseName(), dataStyle);
                createCell(row, 5, enrollment.getSemester(), dataStyle);
                createCell(row, 6, enrollment.getEnrollDate() != null ? 
                          enrollment.getEnrollDate().format(DATE_FORMATTER) : "", dataStyle);
                createCell(row, 7, enrollment.getNote(), dataStyle);
                
                rowNum++;
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // Ghi file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }
        }
    }
    
    /**
     * Tạo style cho header
     */
    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }
    
    /**
     * Tạo style cho data
     */
    private static CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
    
    /**
     * Tạo cell với giá trị String
     */
    private static void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }
    
    /**
     * Tạo cell với giá trị số
     */
    private static void createCell(Row row, int column, int value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}
