package com.schedulix.faculty_coordination.controller;

import com.schedulix.faculty_coordination.dto.MeetingRequestDTO;
import com.schedulix.faculty_coordination.model.MeetingRequest;
import com.schedulix.faculty_coordination.model.MeetingRequestStatus;
import com.schedulix.faculty_coordination.model.User;
import com.schedulix.faculty_coordination.repository.MeetingRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/faculty")
@PreAuthorize("hasAuthority('ROLE_FACULTY')") // Secures all endpoints in this controller for faculty only
public class FacultyController {

    @Autowired
    private MeetingRequestRepository meetingRequestRepository;

    /**
     * Gets only the PENDING meeting requests for the logged-in faculty.
     */
    @GetMapping("/meetings/pending")
    public ResponseEntity<List<MeetingRequestDTO>> getMyPendingRequests(@AuthenticationPrincipal User loggedInUser) {
        List<MeetingRequest> pendingRequests = meetingRequestRepository.findByFacultyIdAndStatus(loggedInUser.getId(), MeetingRequestStatus.PENDING);
        List<MeetingRequestDTO> dtos = pendingRequests.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Gets ALL meeting requests (pending, approved, denied) for the logged-in faculty.
     */
    @GetMapping("/meetings/all")
    public ResponseEntity<List<MeetingRequestDTO>> getAllMyRequests(@AuthenticationPrincipal User faculty) {
        List<MeetingRequest> requests = meetingRequestRepository.findByFacultyIdOrderByStatusDesc(faculty.getId());
        List<MeetingRequestDTO> dtos = requests.stream().map(this::convertToDto).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Approves or denies a specific meeting request.
     * Requires the 'action' parameter in the URL (e.g., ?action=approve).
     */
    @PatchMapping("/meetings/{requestId}")
    public ResponseEntity<String> updateRequestStatus(
            @PathVariable Long requestId,
            @RequestParam("action") String action,
            @AuthenticationPrincipal User loggedInUser) {

        Optional<MeetingRequest> optionalRequest = meetingRequestRepository.findById(requestId);

        if (optionalRequest.isEmpty()) {
            return ResponseEntity.status(404).body("Meeting request not found.");
        }

        MeetingRequest request = optionalRequest.get();

        // Security check: Ensure the faculty is only modifying their own requests.
        if (!request.getFaculty().getId().equals(loggedInUser.getId())) {
            return ResponseEntity.status(403).body("Forbidden: You cannot modify this request.");
        }

        if ("approve".equalsIgnoreCase(action)) {
            request.setStatus(MeetingRequestStatus.APPROVED);
        } else if ("deny".equalsIgnoreCase(action)) {
            request.setStatus(MeetingRequestStatus.DENIED);
        } else {
            return ResponseEntity.badRequest().body("Invalid action. Use 'approve' or 'deny'.");
        }

        meetingRequestRepository.save(request);
        return ResponseEntity.ok("Request has been successfully " + request.getStatus().toString().toLowerCase() + ".");
    }

    /**
     * A private helper method to convert a MeetingRequest entity into a clean DTO.
     * This prevents sending sensitive data like passwords to the frontend.
     */
    private MeetingRequestDTO convertToDto(MeetingRequest request) {
        MeetingRequestDTO dto = new MeetingRequestDTO();
        dto.setId(request.getId());
        dto.setStudentName(request.getStudent().getUsername());
        dto.setFacultyName(request.getFaculty().getUsername());
        dto.setTopic(request.getTopic());
        dto.setStatus(request.getStatus());
        return dto;
    }
}