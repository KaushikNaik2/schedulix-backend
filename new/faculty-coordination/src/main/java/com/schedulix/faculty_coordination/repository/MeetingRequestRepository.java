package com.schedulix.faculty_coordination.repository;

import com.schedulix.faculty_coordination.model.MeetingRequest;
import com.schedulix.faculty_coordination.model.MeetingRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MeetingRequestRepository extends JpaRepository<MeetingRequest, Long> {

    // For the faculty dashboard (pending requests)
    List<MeetingRequest> findByFacultyIdAndStatus(Long facultyId, MeetingRequestStatus status);

    // NEW: For a student to see all their sent requests
    List<MeetingRequest> findByStudentIdOrderByStatusDesc(Long studentId);

    // NEW: For a faculty to see all their received requests
    List<MeetingRequest> findByFacultyIdOrderByStatusDesc(Long facultyId);
}