package com.schedulix.faculty_coordination.repository;

import com.schedulix.faculty_coordination.model.DayOfWeek;
import com.schedulix.faculty_coordination.model.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface TimetableRepository extends JpaRepository<TimetableEntry, Long> {

    // --- CORRECTION: Methods now search by the faculty User object or its ID ---
    List<TimetableEntry> findByFacultyIdAndDay(Long facultyId, DayOfWeek day);

    // This method checks for availability
    boolean existsByFacultyIdAndDayAndStartTimeBeforeAndEndTimeAfter(Long facultyId, DayOfWeek day, LocalTime time1, LocalTime time2);

    // Method to delete an existing timetable for a faculty before uploading a new one
    void deleteByFacultyId(Long facultyId);
}