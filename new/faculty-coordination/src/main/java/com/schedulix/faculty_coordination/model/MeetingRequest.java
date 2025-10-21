package com.schedulix.faculty_coordination.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "meeting_requests")
public class MeetingRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- CORRECTION 1: Using Relationships ---
    // We are no longer using String for names.
    // Instead, we are linking to the User entity.
    // This means many requests can belong to one user (student or faculty).
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false) // Creates a 'student_id' column in the database table
    private User student;

    @ManyToOne
    @JoinColumn(name = "faculty_id", nullable = false) // Creates a 'faculty_id' column
    private User faculty;

    private String topic;

    @Enumerated(EnumType.STRING)
    private MeetingRequestStatus status;

    // --- CORRECTION 2: Setting a Default Status ---
    // This method will automatically run before a new request is created.
    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = MeetingRequestStatus.PENDING;
        }
    }
}