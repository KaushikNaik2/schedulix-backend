package com.schedulix.faculty_coordination.controller;

import com.schedulix.faculty_coordination.dto.AnnouncementDTO;
import com.schedulix.faculty_coordination.model.Announcement;
import com.schedulix.faculty_coordination.model.User;
import com.schedulix.faculty_coordination.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    // --- CORRECTION 1: Inject the Service, not the Repository ---
    @Autowired
    private AnnouncementService announcementService;

    // --- CORRECTION 2: Add Security ---
    // Only users with the 'FACULTY' role can create an announcement.
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('ROLE_FACULTY')")
    public ResponseEntity<AnnouncementDTO> createAnnouncement(@RequestBody Map<String, String> payload, @AuthenticationPrincipal User faculty) {
        String title = payload.get("title");
        String message = payload.get("message");

        if (message == null || message.trim().isEmpty() || title == null || title.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // --- CORRECTION 3: Use the Service Layer ---
        Announcement savedAnnouncement = announcementService.createAnnouncement(title, message, faculty);

        // --- CORRECTION 4: Return a DTO ---
        return ResponseEntity.ok(convertToDto(savedAnnouncement));
    }

    // This endpoint can be accessed by any logged-in user (student or faculty).
    @GetMapping("/all")
    public ResponseEntity<List<AnnouncementDTO>> getAllAnnouncements() {
        List<Announcement> announcements = announcementService.getAllAnnouncements();

        // Convert the list of entities to a list of DTOs
        List<AnnouncementDTO> announcementDtos = announcements.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(announcementDtos);
    }

    // Helper method to convert an Entity to a DTO
    private AnnouncementDTO convertToDto(Announcement announcement) {
        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setId(announcement.getId());
        dto.setTitle(announcement.getTitle());
        dto.setMessage(announcement.getMessage());
        dto.setCreatedAt(announcement.getCreatedAt());
        dto.setFacultyName(announcement.getFaculty().getUsername()); // Get name from User object
        return dto;
    }
}