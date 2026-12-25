package com.attendance.utils;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Date;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class ExportUtils {

    private static final String EXPORT_DIR = "exports";

    private static void ensureExportDirExists() {
        File dir = new File(EXPORT_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static String getExportPath(String filename) {
        ensureExportDirExists();
        return EXPORT_DIR + File.separator + filename;
    }

    public static class MatrixData {
        public String displayTitle;
        public int month;
        public int year;
        public int daysInMonth;
        public Set<Integer> workingDays;
        public List<Map<String, String>> students;
        public Map<String, Map<Integer, String>> attendanceMap;
        public int totalPresent;
    }

    public static class Semester {
        public String name;
        public int year;
        public int part; // 1 for Jan-Jun, 2 for Jul-Dec
        public List<MatrixData> months = new ArrayList<>();
    }

    private static List<Semester> groupIntoSemesters(List<MatrixData> matrixList) {
        List<Semester> semesters = new ArrayList<>();
        Semester currentSemester = null;
        int semesterCounter = 1;
        int lastYear = -1;

        for (MatrixData data : matrixList) {
            if (lastYear != data.year) {
                lastYear = data.year;
                semesterCounter = 1;
                currentSemester = null;
            }

            if (currentSemester == null || currentSemester.months.size() >= 6) {
                currentSemester = new Semester();
                currentSemester.year = data.year;
                currentSemester.part = semesterCounter++;
                semesters.add(currentSemester);
            }
            currentSemester.months.add(data);
        }

        for (Semester sem : semesters) {
            if (sem.months.isEmpty()) continue;
            MatrixData first = sem.months.get(0);
            MatrixData last = sem.months.get(sem.months.size() - 1);
            
            String firstMonthName = getMonthAbbreviation(first.month);
            String lastMonthName = getMonthAbbreviation(last.month);
            
            sem.name = "Semester " + sem.part + " (" + firstMonthName + " - " + lastMonthName + ") " + sem.year;
        }

        return semesters;
    }

    private static String getMonthAbbreviation(int month) {
        String[] abbreviations = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun", 
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        };
        if (month >= 1 && month <= 12) {
            return abbreviations[month - 1];
        }
        return "";
    }


    public static List<MatrixData> getMatrixDataList(String targetMonth) {
        List<MatrixData> list = new ArrayList<>();
        Connection conn = com.attendance.db.DBConnection.getConnection();
        if (conn == null) return list;

        try {
            List<String> monthsToExport = new ArrayList<>();
            if (targetMonth == null || targetMonth.equalsIgnoreCase("ALL") || targetMonth.equalsIgnoreCase("All Months")) {
                String sql = "SELECT DATE_FORMAT(attendance_date, '%Y-%m') as m FROM attendance GROUP BY m ORDER BY m ASC";
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery(sql)) {
                    while (rs.next()) {
                        String m = rs.getString(1);
                        if (m != null) monthsToExport.add(m);
                    }
                }
                if (monthsToExport.isEmpty()) {
                    monthsToExport.add(java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")));
                }
            } else {
                monthsToExport.add(targetMonth);
            }

            for (String mTarget : monthsToExport) {
                MatrixData data = generateMatrixDataForMonth(mTarget, conn);
                if (data != null) {
                    list.add(data);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private static MatrixData generateMatrixDataForMonth(String monthYearStr, Connection conn) {
        int month = java.time.LocalDate.now().getMonthValue();
        int year = java.time.LocalDate.now().getYear();
        
        try {
            String s = monthYearStr.trim().toLowerCase();
            if (s.contains("jan")) month = 1; else if (s.contains("feb")) month = 2;
            else if (s.contains("mar")) month = 3; else if (s.contains("apr")) month = 4;
            else if (s.contains("may")) month = 5; else if (s.contains("jun")) month = 6;
            else if (s.contains("jul")) month = 7; else if (s.contains("aug")) month = 8;
            else if (s.contains("sep")) month = 9; else if (s.contains("oct")) month = 10;
            else if (s.contains("nov")) month = 11; else if (s.contains("dec")) month = 12;
            else {
                // Try format YYYY-MM
                String[] pts = monthYearStr.split("-");
                if (pts.length >= 2) {
                    year = Integer.parseInt(pts[0]);
                    month = Integer.parseInt(pts[1]);
                }
            }
        } catch (Exception e) {}
        if (year < 100) year += 2000;

        YearMonth yearMonth = YearMonth.of(year, month);
        int daysInMonth = yearMonth.lengthOfMonth();
        String monthName = yearMonth.getMonth().name().substring(0, 1) + yearMonth.getMonth().name().substring(1).toLowerCase();
        
        MatrixData data = new MatrixData();
        data.displayTitle = monthName + " " + year;
        data.month = month;
        data.year = year;
        data.daysInMonth = daysInMonth;
        data.students = new ArrayList<>();
        data.attendanceMap = new HashMap<>();
        data.workingDays = new TreeSet<>();
        data.totalPresent = 0;

        try {
            // Students
            String studentSql = "SELECT id, student_id, name FROM users ORDER BY student_id ASC";
            try (PreparedStatement ps = conn.prepareStatement(studentSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> s = new HashMap<>();
                    String sid = rs.getString("student_id");
                    String dbId = rs.getString("id");
                    s.put("id", sid);
                    s.put("db_id", dbId);
                    s.put("name", rs.getString("name"));
                    data.students.add(s);
                    data.attendanceMap.put(sid, new HashMap<>());
                }
            }

            // Attendance - Filtered by month/year in SQL
            String attSql = "SELECT user_id, attendance_date FROM attendance " +
                            "WHERE attendance_date BETWEEN ? AND ?";
            LocalDate start = LocalDate.of(year, month, 1);
            LocalDate end = start.withDayOfMonth(daysInMonth);
            
            try (PreparedStatement ps2 = conn.prepareStatement(attSql)) {
                ps2.setDate(1, Date.valueOf(start));
                ps2.setDate(2, Date.valueOf(end));
                
                try (ResultSet rs2 = ps2.executeQuery()) {
                    while (rs2.next()) {
                        String attDbId = rs2.getString("user_id");
                        Date dateVal = rs2.getDate("attendance_date");
                        if (dateVal == null || attDbId == null) continue;
                        
                        LocalDate lDate = dateVal.toLocalDate();
                        int day = lDate.getDayOfMonth();
                        
                        data.workingDays.add(day);
                        for (Map<String, String> student : data.students) {
                            if (student.get("db_id").equals(attDbId)) {
                                data.attendanceMap.get(student.get("id")).put(day, "Present");
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        
        return data;
    }

    public static boolean exportMatrixToCSV(String targetMonth, String path) {
        List<MatrixData> matrixList = getMatrixDataList(targetMonth);
        if (matrixList.isEmpty()) return false;

        boolean isAll = targetMonth.equalsIgnoreCase("ALL") || targetMonth.equalsIgnoreCase("All Months");

        try (FileWriter fw = new FileWriter(path, StandardCharsets.UTF_8)) {
            fw.append("Attendance Report\n\n");
            
            if (isAll) {
                List<Semester> semesters = groupIntoSemesters(matrixList);
                boolean firstSem = true;
                for (Semester sem : semesters) {
                    if (sem.months.isEmpty()) continue;
                    if (!firstSem) {
                        fw.append("\n\n");
                    }
                    firstSem = false;
                    
                    fw.append(sem.name).append("\n");
                    
                    List<LocalDate> allDates = new ArrayList<>();
                    for (MatrixData data : sem.months) {
                        for (int day : data.workingDays) {
                            allDates.add(LocalDate.of(data.year, data.month, day));
                        }
                    }
                    
                    // Write headers
                    fw.append("SL,Student ID,Name of the Student,");
                    for (LocalDate date : allDates) {
                        fw.append(date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))).append(",");
                    }
                    fw.append("Total Classes,Total Present,Total Absent,Attendance (%),Attendance Mark\n");
                    
                    // Write student data
                    int slNum = 1;
                    List<Map<String, String>> students = sem.months.get(0).students;
                    for (Map<String, String> student : students) {
                        String sid = student.get("id");
                        fw.append(String.valueOf(slNum++)).append(",")
                          .append(sid).append(",")
                          .append(student.get("name").replace(",", " ")).append(",");
                        
                        int pCount = 0;
                        int xCount = 0;
                        
                        for (LocalDate date : allDates) {
                            MatrixData monthData = findMatrixData(sem.months, date.getYear(), date.getMonthValue());
                            String status = null;
                            if (monthData != null) {
                                Map<Integer, String> sAtt = monthData.attendanceMap.getOrDefault(sid, Collections.emptyMap());
                                status = sAtt.get(date.getDayOfMonth());
                            }
                            
                            String ds = "X";
                            if (status != null && status.equalsIgnoreCase("Present")) { 
                                ds = "P"; 
                                pCount++; 
                            } else {
                                xCount++;
                            }
                            fw.append(ds).append(",");
                        }
                        
                        double attendancePercent = allDates.isEmpty() ? 0 : (double) pCount * 100 / allDates.size();
                        int attMark = calculateAttendanceMark(attendancePercent);
                        
                        fw.append(String.valueOf(allDates.size())).append(",")
                          .append(String.valueOf(pCount)).append(",")
                          .append(String.valueOf(xCount)).append(",")
                          .append(String.format(Locale.US, "%.2f", attendancePercent)).append(",")
                          .append(String.valueOf(attMark)).append("\n");
                    }
                }
            } else {
                // Keep monthwise export as it was
                boolean first = true;
                for (MatrixData data : matrixList) {
                    if (!first) {
                        fw.append("\n\n");
                    }
                    first = false;
                    
                    // Columns
                    fw.append("SL,Student ID,Name of the Student,");
                    for (int i : data.workingDays) {
                        fw.append(String.format("%02d-%02d-%d,", i, data.month, data.year));
                    }
                    fw.append("Total Classes,Total Present,Total Absent,Attendance (%),Attendance Mark\n");

                    int slNum = 1;
                    data.totalPresent = 0;
                    for (Map<String, String> student : data.students) {
                        String sid = student.get("id");
                        fw.append(String.valueOf(slNum++)).append(",")
                          .append(sid).append(",")
                          .append(student.get("name").replace(",", " ")).append(",");
                        
                        int pCount = 0; int xCount = 0;
                        Map<Integer, String> sAtt = data.attendanceMap.getOrDefault(sid, new HashMap<>());
                        for (int i : data.workingDays) {
                            String status = sAtt.get(i);
                            String ds = "X";
                            if (status != null && status.equalsIgnoreCase("Present")) { 
                                ds = "P"; 
                                pCount++; 
                                data.totalPresent++; 
                            } else {
                                xCount++;
                            }
                            fw.append(ds).append(",");
                        }
                        double attendancePercent = data.workingDays.isEmpty() ? 0 : (double) pCount * 100 / data.workingDays.size();
                        int attMark = calculateAttendanceMark(attendancePercent);

                        fw.append(String.valueOf(data.workingDays.size())).append(",")
                          .append(String.valueOf(pCount)).append(",")
                          .append(String.valueOf(xCount)).append(",")
                          .append(String.format(Locale.US, "%.2f", attendancePercent)).append(",")
                          .append(String.valueOf(attMark)).append("\n");
                    }
                    fw.append("\n");
                }
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportMatrixToExcel(String targetMonth, String path) {
        List<MatrixData> matrixList = getMatrixDataList(targetMonth);
        if (matrixList.isEmpty()) return false;

        boolean isAll = targetMonth.equalsIgnoreCase("ALL") || targetMonth.equalsIgnoreCase("All Months");

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fileOut = new FileOutputStream(path)) {

            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headFont = workbook.createFont();
            headFont.setBold(true);
            headerStyle.setFont(headFont);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            
            CellStyle centerStyle = workbook.createCellStyle();
            centerStyle.setAlignment(HorizontalAlignment.CENTER);

            if (isAll) {
                List<Semester> semesters = groupIntoSemesters(matrixList);
                for (Semester sem : semesters) {
                    if (sem.months.isEmpty()) continue;
                    
                    // Create sheet name
                    String sheetName = sem.name;
                    // Sheet name cannot contain special characters like : \ / ? * [ ] or exceed 31 chars
                    sheetName = sheetName.replaceAll("[\\\\/\\?\\*\\[\\]:]", "");
                    if (sheetName.length() > 31) {
                        sheetName = sheetName.substring(0, 31);
                    }
                    Sheet sheet = workbook.createSheet(sheetName);
                    
                    int rowIdx = 0;
                    
                    // Add Title inside the sheet
                    Row titleRow = sheet.createRow(rowIdx++);
                    Cell titleCell = titleRow.createCell(0);
                    titleCell.setCellValue("Attendance Report");
                    titleCell.setCellStyle(titleStyle);
                    
                    rowIdx++; // blank spacer row
                    
                    Row headerRow = sheet.createRow(rowIdx++);
                    headerRow.createCell(0).setCellValue("SL");
                    headerRow.createCell(1).setCellValue("Student ID");
                    headerRow.createCell(2).setCellValue("Name of the Student");
                    
                    for (int i = 0; i <= 2; i++) headerRow.getCell(i).setCellStyle(headerStyle);

                    // Gather all working dates in this semester
                    List<LocalDate> allDates = new ArrayList<>();
                    for (MatrixData data : sem.months) {
                        for (int day : data.workingDays) {
                            allDates.add(LocalDate.of(data.year, data.month, day));
                        }
                    }

                    int colIdx = 1;
                    for (LocalDate date : allDates) {
                        Cell c = headerRow.createCell(2 + colIdx++);
                        c.setCellValue(date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                        c.setCellStyle(headerStyle);
                    }
                    
                    Cell tcCell = headerRow.createCell(2 + colIdx++);
                    tcCell.setCellValue("Total Classes");
                    tcCell.setCellStyle(headerStyle);

                    Cell pCell = headerRow.createCell(2 + colIdx++);
                    pCell.setCellValue("Total Present");
                    pCell.setCellStyle(headerStyle);
                    
                    Cell aCell = headerRow.createCell(2 + colIdx++);
                    aCell.setCellValue("Total Absent");
                    aCell.setCellStyle(headerStyle);

                    Cell perCell = headerRow.createCell(2 + colIdx++);
                    perCell.setCellValue("Attendance (%)");
                    perCell.setCellStyle(headerStyle);

                    Cell mCell = headerRow.createCell(2 + colIdx++);
                    mCell.setCellValue("Attendance Mark");
                    mCell.setCellStyle(headerStyle);

                    // Create perStyle once per sheet (optimization to avoid creating too many cell styles)
                    CellStyle perStyle = workbook.createCellStyle();
                    perStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));

                    int slNum = 1;
                    List<Map<String, String>> students = sem.months.get(0).students;
                    for (Map<String, String> student : students) {
                        Row row = sheet.createRow(rowIdx++);
                        String sid = student.get("id");
                        
                        row.createCell(0).setCellValue(slNum++);
                        row.createCell(1).setCellValue(sid);
                        row.createCell(2).setCellValue(student.get("name"));
                        
                        int pCount = 0; int xCount = 0;
                        int dataColIdx = 1;
                        
                        for (LocalDate date : allDates) {
                            MatrixData monthData = findMatrixData(sem.months, date.getYear(), date.getMonthValue());
                            String status = null;
                            if (monthData != null) {
                                Map<Integer, String> sAtt = monthData.attendanceMap.getOrDefault(sid, Collections.emptyMap());
                                status = sAtt.get(date.getDayOfMonth());
                            }
                            
                            String ds = "X";
                            if (status != null && status.equalsIgnoreCase("Present")) { 
                                ds = "P"; 
                                pCount++; 
                            } else {
                                xCount++;
                            }
                            
                            Cell c = row.createCell(2 + dataColIdx++);
                            c.setCellValue(ds);
                            c.setCellStyle(centerStyle);
                        }
                        
                        double attendancePercent = allDates.isEmpty() ? 0 : (double) pCount * 100 / allDates.size();
                        int attMark = calculateAttendanceMark(attendancePercent);

                        row.createCell(2 + dataColIdx++).setCellValue(allDates.size());
                        row.createCell(2 + dataColIdx++).setCellValue(pCount);
                        row.createCell(2 + dataColIdx++).setCellValue(xCount);
                        
                        Cell perC = row.createCell(2 + dataColIdx++);
                        perC.setCellValue(attendancePercent);
                        perC.setCellStyle(perStyle);

                        row.createCell(2 + dataColIdx++).setCellValue(attMark);
                    }

                    sheet.autoSizeColumn(0);
                    sheet.autoSizeColumn(1);
                    sheet.autoSizeColumn(2);
                }
            } else {
                // Keep monthwise export as it was
                for (MatrixData data : matrixList) {
                    // Ensure sheet name is unique and valid
                    String sheetName = data.displayTitle.replaceAll("[^a-zA-Z0-9 ]", "");
                    if (sheetName.length() > 31) sheetName = sheetName.substring(0, 31);
                    Sheet sheet = workbook.createSheet(sheetName);

                    int rowIdx = 0;

                    Row headerRow = sheet.createRow(rowIdx++);
                    headerRow.createCell(0).setCellValue("SL");
                    headerRow.createCell(1).setCellValue("Student ID");
                    headerRow.createCell(2).setCellValue("Name of the Student");
                    
                    for (int i = 0; i <= 2; i++) headerRow.getCell(i).setCellStyle(headerStyle);

                    int colIdx = 1;
                    for (int i : data.workingDays) {
                        Cell c = headerRow.createCell(2 + colIdx++);
                        c.setCellValue(String.format("%02d-%02d-%d", i, data.month, data.year));
                        c.setCellStyle(headerStyle);
                    }
                    Cell tcCell = headerRow.createCell(2 + colIdx++);
                    tcCell.setCellValue("Total Classes");
                    tcCell.setCellStyle(headerStyle);

                    Cell pCell = headerRow.createCell(2 + colIdx++);
                    pCell.setCellValue("Total Present");
                    pCell.setCellStyle(headerStyle);
                    
                    Cell aCell = headerRow.createCell(2 + colIdx++);
                    aCell.setCellValue("Total Absent");
                    aCell.setCellStyle(headerStyle);

                    Cell perCell = headerRow.createCell(2 + colIdx++);
                    perCell.setCellValue("Attendance (%)");
                    perCell.setCellStyle(headerStyle);

                    Cell mCell = headerRow.createCell(2 + colIdx++);
                    mCell.setCellValue("Attendance Mark");
                    mCell.setCellStyle(headerStyle);

                    int slNum = 1;
                    data.totalPresent = 0;
                    for (Map<String, String> student : data.students) {
                        Row row = sheet.createRow(rowIdx++);
                        String sid = student.get("id");
                        
                        row.createCell(0).setCellValue(slNum++);
                        row.createCell(1).setCellValue(sid);
                        row.createCell(2).setCellValue(student.get("name"));
                        
                        int pCount = 0; int xCount = 0;
                        int dataColIdx = 1;
                        Map<Integer, String> sAtt = data.attendanceMap.getOrDefault(sid, new HashMap<>());
                        for (int i : data.workingDays) {
                            String status = sAtt.get(i);
                            String ds = "X";
                            if (status != null && status.equalsIgnoreCase("Present")) { 
                                ds = "P"; 
                                pCount++; 
                                data.totalPresent++; 
                            } else {
                                xCount++;
                            }
                            Cell c = row.createCell(2 + dataColIdx++);
                            c.setCellValue(ds);
                            c.setCellStyle(centerStyle);
                        }
                        double attendancePercent = data.workingDays.isEmpty() ? 0 : (double) pCount * 100 / data.workingDays.size();
                        int attMark = calculateAttendanceMark(attendancePercent);

                        row.createCell(2 + dataColIdx++).setCellValue(data.workingDays.size());
                        row.createCell(2 + dataColIdx++).setCellValue(pCount);
                        row.createCell(2 + dataColIdx++).setCellValue(xCount);
                        Cell perC = row.createCell(2 + dataColIdx++);
                        perC.setCellValue(attendancePercent);
                        
                        CellStyle perStyle = workbook.createCellStyle();
                        perStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));
                        perC.setCellStyle(perStyle);

                        row.createCell(2 + dataColIdx++).setCellValue(attMark);
                    }

                    sheet.autoSizeColumn(0);
                    sheet.autoSizeColumn(1);
                    sheet.autoSizeColumn(2);
                }
            }

            workbook.write(fileOut);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean exportMatrixToPDF(String targetMonth, String path) {
        List<MatrixData> matrixList = getMatrixDataList(targetMonth);
        if (matrixList.isEmpty()) return false;

        boolean isAll = targetMonth.equalsIgnoreCase("ALL") || targetMonth.equalsIgnoreCase("All Months");

        try {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, new FileOutputStream(path));
            document.open();

            com.lowagie.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22);
            com.lowagie.text.Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7);
            com.lowagie.text.Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 7);
            if (!isAll) {
                Paragraph pTitle = new Paragraph("Attendance Report", titleFont);
                pTitle.setAlignment(Element.ALIGN_CENTER);
                pTitle.setSpacingAfter(20);
                document.add(pTitle);
            }

            if (isAll) {
                List<Semester> semesters = groupIntoSemesters(matrixList);
                boolean firstSem = true;
                for (Semester sem : semesters) {
                    if (sem.months.isEmpty()) continue;
                    
                    if (!firstSem) {
                        document.newPage();
                    }
                    firstSem = false;

                    Paragraph pSemTitle = new Paragraph("Attendance Report", titleFont);
                    pSemTitle.setAlignment(Element.ALIGN_CENTER);
                    pSemTitle.setSpacingAfter(20);
                    document.add(pSemTitle);

                    // Gather all dates in this semester
                    List<LocalDate> allDates = new ArrayList<>();
                    for (MatrixData data : sem.months) {
                        for (int day : data.workingDays) {
                            allDates.add(LocalDate.of(data.year, data.month, day));
                        }
                    }

                    int totalCols = 3 + allDates.size() + 5;
                    float[] widths = new float[totalCols];
                    widths[0] = 18f; widths[1] = 50f; widths[2] = 100f;
                    for (int i = 3; i < 3 + allDates.size(); i++) widths[i] = 12f;
                    widths[totalCols - 5] = 45f; // Total Classes
                    widths[totalCols - 4] = 45f; // Total Present
                    widths[totalCols - 3] = 45f; // Total Absent
                    widths[totalCols - 2] = 55f; // Attendance %
                    widths[totalCols - 1] = 55f; // Attendance Mark

                    PdfPTable table = new PdfPTable(widths);
                    table.setWidthPercentage(100);

                    addHeaderCell(table, "SL", headFont);
                    addHeaderCell(table, "Student ID", headFont);
                    addHeaderCell(table, "Name of the Student", headFont);
                    
                    for (LocalDate date : allDates) {
                        String dl = date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                        PdfPCell c = new PdfPCell(new Phrase(dl, headFont));
                        c.setRotation(90);
                        c.setHorizontalAlignment(Element.ALIGN_CENTER);
                        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
                        table.addCell(c);
                    }
                    
                    addHeaderCell(table, "Total Classes", headFont);
                    addHeaderCell(table, "Total Present", headFont);
                    addHeaderCell(table, "Total Absent", headFont);
                    addHeaderCell(table, "Attendance (%)", headFont);
                    addHeaderCell(table, "Attendance Mark", headFont);

                    int slNum = 1;
                    List<Map<String, String>> students = sem.months.get(0).students;
                    for (Map<String, String> student : students) {
                        String sid = student.get("id");
                        table.addCell(new Phrase(String.valueOf(slNum++), dataFont));
                        table.addCell(new Phrase(sid, dataFont));
                        table.addCell(new Phrase(student.get("name"), dataFont));
                        
                        int pCount = 0; int xCount = 0;
                        for (LocalDate date : allDates) {
                            MatrixData monthData = findMatrixData(sem.months, date.getYear(), date.getMonthValue());
                            String status = null;
                            if (monthData != null) {
                                Map<Integer, String> sAtt = monthData.attendanceMap.getOrDefault(sid, Collections.emptyMap());
                                status = sAtt.get(date.getDayOfMonth());
                            }
                            
                            String ds = "X";
                            if (status != null && status.equalsIgnoreCase("Present")) { 
                                ds = "P"; 
                                pCount++; 
                            } else {
                                xCount++;
                            }
                            PdfPCell c = new PdfPCell(new Phrase(ds, dataFont));
                            c.setHorizontalAlignment(Element.ALIGN_CENTER);
                            c.setVerticalAlignment(Element.ALIGN_MIDDLE);
                            table.addCell(c);
                        }
                        
                        double attendancePercent = allDates.isEmpty() ? 0 : (double) pCount * 100 / allDates.size();
                        int attMark = calculateAttendanceMark(attendancePercent);

                        table.addCell(new Phrase(String.valueOf(allDates.size()), dataFont));
                        table.addCell(new Phrase(String.valueOf(pCount), dataFont));
                        table.addCell(new Phrase(String.valueOf(xCount), dataFont));
                        table.addCell(new Phrase(String.format(Locale.US, "%.2f", attendancePercent), dataFont));
                        table.addCell(new Phrase(String.valueOf(attMark), dataFont));
                    }
                    document.add(table);
                }
            } else {
                // Keep monthwise export as it was
                boolean first = true;
                for (MatrixData data : matrixList) {
                    if (!first) {
                        Paragraph spacer = new Paragraph(" ");
                        spacer.setSpacingBefore(30);
                        document.add(spacer);
                    }
                    first = false;

                    int totalCols = 3 + data.workingDays.size() + 5;
                    float[] widths = new float[totalCols];
                    widths[0] = 18f; widths[1] = 50f; widths[2] = 100f;
                    for (int i = 3; i < 3 + data.workingDays.size(); i++) widths[i] = 12f;
                    widths[totalCols - 5] = 45f; // Total Classes
                    widths[totalCols - 4] = 45f; // Total Present
                    widths[totalCols - 3] = 45f; // Total Absent
                    widths[totalCols - 2] = 55f; // Attendance %
                    widths[totalCols - 1] = 55f; // Attendance Mark

                    PdfPTable table = new PdfPTable(widths);
                    table.setWidthPercentage(100);

                    addHeaderCell(table, "SL", headFont);
                    addHeaderCell(table, "Student ID", headFont);
                    addHeaderCell(table, "Name of the Student", headFont);
                    for (int i : data.workingDays) {
                        String dl = String.format("%02d-%02d-%d", i, data.month, data.year);
                        PdfPCell c = new PdfPCell(new Phrase(dl, headFont));
                        c.setRotation(90);
                        c.setHorizontalAlignment(Element.ALIGN_CENTER);
                        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
                        table.addCell(c);
                    }
                    addHeaderCell(table, "Total Classes", headFont);
                    addHeaderCell(table, "Total Present", headFont);
                    addHeaderCell(table, "Total Absent", headFont);
                    addHeaderCell(table, "Attendance (%)", headFont);
                    addHeaderCell(table, "Attendance Mark", headFont);

                    int slNum = 1;
                    data.totalPresent = 0;
                    for (Map<String, String> student : data.students) {
                        String sid = student.get("id");
                        table.addCell(new Phrase(String.valueOf(slNum++), dataFont));
                        table.addCell(new Phrase(sid, dataFont));
                        table.addCell(new Phrase(student.get("name"), dataFont));
                        int pCount = 0; int xCount = 0;
                        Map<Integer, String> sAtt = data.attendanceMap.getOrDefault(sid, new HashMap<>());
                        for (int i : data.workingDays) {
                            String status = sAtt.get(i);
                            String ds = "X";
                            if (status != null && status.equalsIgnoreCase("Present")) { 
                                ds = "P"; 
                                pCount++; 
                                data.totalPresent++; 
                            } else {
                                xCount++;
                            }
                            PdfPCell c = new PdfPCell(new Phrase(ds, dataFont));
                            c.setHorizontalAlignment(Element.ALIGN_CENTER);
                            c.setVerticalAlignment(Element.ALIGN_MIDDLE);
                            table.addCell(c);
                        }
                        double attendancePercent = data.workingDays.isEmpty() ? 0 : (double) pCount * 100 / data.workingDays.size();
                        int attMark = calculateAttendanceMark(attendancePercent);

                        table.addCell(new Phrase(String.valueOf(data.workingDays.size()), dataFont));
                        table.addCell(new Phrase(String.valueOf(pCount), dataFont));
                        table.addCell(new Phrase(String.valueOf(xCount), dataFont));
                        table.addCell(new Phrase(String.format(Locale.US, "%.2f", attendancePercent), dataFont));
                        table.addCell(new Phrase(String.valueOf(attMark), dataFont));
                    }
                    document.add(table);
                }
            }

            document.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static MatrixData findMatrixData(List<MatrixData> list, int year, int month) {
        for (MatrixData d : list) {
            if (d.year == year && d.month == month) return d;
        }
        return null;
    }

    private static int calculateAttendanceMark(double percentage) {
        if (percentage >= 90) return 10;
        if (percentage >= 85) return 9;
        if (percentage >= 80) return 8;
        if (percentage >= 75) return 7;
        if (percentage >= 70) return 6;
        if (percentage >= 65) return 5;
        if (percentage >= 60) return 4;
        return 0;
    }

    private static void addHeaderCell(PdfPTable table, String text, com.lowagie.text.Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        table.addCell(cell);
    }
}
