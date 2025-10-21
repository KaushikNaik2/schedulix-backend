package com.schedulix.faculty_coordination.service;

import com.schedulix.faculty_coordination.model.MeetingRequest;
import com.schedulix.faculty_coordination.model.User;
import com.schedulix.faculty_coordination.repository.MeetingRequestRepository;
import com.schedulix.faculty_coordination.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MeetingRequestService {

    @Autowired
    private MeetingRequestRepository meetingRequestRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Naya method jo ab facultyName ka istemaal karta hai.
     */
    public MeetingRequest createRequest(User student, String facultyName, String topic) {
        // Step 1: Naam se faculty ko database mein dhoondhein.
        User faculty = userRepository.findByUsername(facultyName)
                .orElseThrow(() -> new EntityNotFoundException("Faculty with name '" + facultyName + "' not found."));

        // Step 2: Naya request object banayein.
        MeetingRequest request = new MeetingRequest();

        // Step 3: Student aur faculty objects set karein.
        request.setStudent(student);
        request.setFaculty(faculty);
        request.setTopic(topic);

        // Step 4: Save karein aur return karein.
        return meetingRequestRepository.save(request);
    }
}