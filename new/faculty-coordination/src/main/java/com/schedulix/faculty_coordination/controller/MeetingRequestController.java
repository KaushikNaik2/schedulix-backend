package com.schedulix.faculty_coordination.controller;

import com.schedulix.faculty_coordination.dto.MeetingRequestDTO;
import com.schedulix.faculty_coordination.model.MeetingRequest;
import com.schedulix.faculty_coordination.model.User;
import com.schedulix.faculty_coordination.repository.MeetingRequestRepository;
import com.schedulix.faculty_coordination.service.MeetingRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/meetings")
public class MeetingRequestController {

    @Autowired
    private MeetingRequestService meetingRequestService;

    @Autowired
    private MeetingRequestRepository meetingRequestRepository;

    @PostMapping("/request")
    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    public ResponseEntity<MeetingRequestDTO> createRequest(@RequestBody Map<String, String> payload, @AuthenticationPrincipal User student) {
        String facultyName = payload.get("facultyName");
        String topic = payload.get("topic");

        if (facultyName == null || topic == null) {
            return ResponseEntity.badRequest().build();
        }

        MeetingRequest savedRequest = meetingRequestService.createRequest(student, facultyName, topic);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDto(savedRequest));
    }

    // NEW ENDPOINT: Get all requests for the logged-in student
    @GetMapping("/my-requests")
    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    public ResponseEntity<List<MeetingRequestDTO>> getMyRequests(@AuthenticationPrincipal User student) {
        List<MeetingRequest> requests = meetingRequestRepository.findByStudentIdOrderByStatusDesc(student.getId());

        List<MeetingRequestDTO> dtos = requests.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    // NEW HELPER METHOD: To convert a MeetingRequest entity to a clean DTO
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