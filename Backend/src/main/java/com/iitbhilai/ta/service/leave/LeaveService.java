package com.iitbhilai.ta.service.leave;

import com.iitbhilai.ta.domain.leave.Leave;
import com.iitbhilai.ta.domain.leave.LeaveStatus;
import com.iitbhilai.ta.exception.AppException;
import com.iitbhilai.ta.exception.ResourceNotFoundException;
import com.iitbhilai.ta.repository.LeaveRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveService {

    private final LeaveRepository leaveRepository;

    public Leave applyLeave(String taIdNumber, String courseCode, String reason,
                            LocalDate startDate, LocalDate endDate) {
        Leave leave = Leave.builder()
                .taIdNumber(taIdNumber.toLowerCase())
                .courseCode(courseCode.toUpperCase())
                .reason(reason)
                .startDate(startDate)
                .endDate(endDate)
                .appliedAt(Instant.now())
                .build();

        log.info("Leave applied by TA {} for course {}", taIdNumber, courseCode);
        return leaveRepository.save(leave);
    }

    public Leave reviewLeave(String leaveId, String facultyIdNumber, LeaveStatus decision) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found: " + leaveId));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new AppException("Leave has already been reviewed", HttpStatus.CONFLICT);
        }

        leave.setStatus(decision);
        leave.setReviewedBy(facultyIdNumber);
        leave.setReviewedAt(Instant.now());

        log.info("Leave {} {} by faculty {}", leaveId, decision, facultyIdNumber);
        return leaveRepository.save(leave);
    }

    public List<Leave> getLeavesByTA(String taIdNumber) {
        return leaveRepository.findByTaIdNumber(taIdNumber.toLowerCase());
    }

    public List<Leave> getLeavesByCourse(String courseCode) {
        return leaveRepository.findByCourseCode(courseCode.toUpperCase());
    }

    public List<Leave> getPendingLeavesByCourse(String courseCode) {
        return leaveRepository.findByCourseCodeAndStatus(courseCode.toUpperCase(), LeaveStatus.PENDING);
    }
}
