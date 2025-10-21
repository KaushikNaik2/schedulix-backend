package com.schedulix.faculty_coordination.service;

import com.schedulix.faculty_coordination.model.DayOfWeek;
import com.schedulix.faculty_coordination.model.TimetableEntry;
import com.schedulix.faculty_coordination.model.User;
import com.schedulix.faculty_coordination.repository.TimetableRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Service
public class TimetableService {

    @Autowired
    private TimetableRepository timetableRepository;

    @Transactional
    public void saveTimetableFromExcel(MultipartFile file, User faculty) throws IOException {
        // This part remains the same: delete the old timetable first.
        timetableRepository.deleteByFacultyId(faculty.getId());

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter dataFormatter = new DataFormatter();
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");

            // --- NEW LOGIC STARTS HERE ---

            // Step 1: Read the header row to map column index to the Day of the week.
            Row headerRow = sheet.getRow(0);
            Map<Integer, DayOfWeek> dayColumnMap = new HashMap<>();
            for (Cell cell : headerRow) {
                if (cell.getCellType() == CellType.STRING) {
                    try {
                        DayOfWeek day = DayOfWeek.valueOf(cell.getStringCellValue().trim().toUpperCase());
                        dayColumnMap.put(cell.getColumnIndex(), day);
                    } catch (IllegalArgumentException e) {
                        // Ignore cells that aren't valid days (like "Time Slot")
                    }
                }
            }
            if (dayColumnMap.isEmpty()) {
                throw new IOException("Invalid Excel format: Header row with days (MONDAY, TUESDAY, etc.) not found.");
            }

            // Step 2: Iterate through the data rows (starting from the second row).
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row currentRow = sheet.getRow(i);
                if (isRowEmpty(currentRow)) continue;

                try {
                    // Step 3: Parse the time slot from the first cell (e.g., "9:30 - 10:30").
                    String timeSlotStr = dataFormatter.formatCellValue(currentRow.getCell(0)).trim();
                    String[] times = timeSlotStr.split("-");
                    if (times.length != 2) continue; // Skip if format is wrong

                    LocalTime startTime = LocalTime.parse(times[0].trim(), timeFormatter);
                    LocalTime endTime = LocalTime.parse(times[1].trim(), timeFormatter);

                    // Step 4: Go through each day column we identified in the header.
                    for (Map.Entry<Integer, DayOfWeek> entry : dayColumnMap.entrySet()) {
                        int columnIndex = entry.getKey();
                        DayOfWeek day = entry.getValue();

                        Cell subjectCell = currentRow.getCell(columnIndex);
                        String subject = dataFormatter.formatCellValue(subjectCell).trim();

                        // Step 5: If the cell is not empty, it's a lecture. Create and save it.
                        if (!subject.isEmpty()) {
                            TimetableEntry timetableEntry = new TimetableEntry();
                            timetableEntry.setFaculty(faculty);
                            timetableEntry.setDay(day);
                            timetableEntry.setStartTime(startTime);
                            timetableEntry.setEndTime(endTime);
                            timetableEntry.setSubject(subject);

                            timetableRepository.save(timetableEntry);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Skipping row " + (currentRow.getRowNum() + 1) + ". Could not parse. Error: " + e.getMessage());
                }
            }
        }
    }

    // This checking method remains the same and will work with the new data.
    public String checkFacultyAvailability(Long facultyId, DayOfWeek day, LocalTime time) {
        boolean isBusy = timetableRepository.existsByFacultyIdAndDayAndStartTimeBeforeAndEndTimeAfter(facultyId, day, time, time);
        if (isBusy) {
            return "Faculty is BUSY at " + time + " on " + day;
        }
        return "Faculty is AVAILABLE at " + time + " on " + day;
    }

    private boolean isRowEmpty(Row row) {
        if (row == null) return true;
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) return false;
        }
        return true;
    }
}