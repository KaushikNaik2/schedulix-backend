package com.schedulix.faculty_coordination.dto;

import com.schedulix.faculty_coordination.model.MeetingRequestStatus;
import lombok.Data;

// Yeh class sirf wahi data rakhegi jo humein frontend ko dikhana hai.
@Data
public class MeetingRequestDTO {

    private Long id;
    private String studentName;
    private String facultyName;
    private String topic;
    private MeetingRequestStatus status;

}