package com.schedulix.faculty_coordination.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "timetable_entries")
public class TimetableEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- CORRECTION 1: Using a real relationship instead of String IDs ---
    // This securely links the timetable entry to a specific user in your database.
    @ManyToOne(optional = false)
    @JoinColumn(name = "faculty_id")
    private User faculty;

    @Enumerated(EnumType.STRING)
    private DayOfWeek day;

    private String subject;
    private LocalTime startTime;
    private LocalTime endTime;
}