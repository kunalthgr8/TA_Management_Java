package com.iitbhilai.ta.graphql;

import com.iitbhilai.ta.domain.leave.Leave;
import com.iitbhilai.ta.domain.leave.LeaveStatus;
import com.iitbhilai.ta.service.leave.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @QueryMapping
    public List<Leave> getLeavesByTA(@Argument String taIdNumber) {
        return leaveService.getLeavesByTA(taIdNumber);
    }

    @QueryMapping
    public List<Leave> getLeavesByCourse(@Argument String courseCode) {
        return leaveService.getLeavesByCourse(courseCode);
    }

    @QueryMapping
    public List<Leave> getPendingLeavesByCourse(@Argument String courseCode) {
        return leaveService.getPendingLeavesByCourse(courseCode);
    }

    @MutationMapping
    public Leave applyLeave(@Argument Map<String, String> input) {
        return leaveService.applyLeave(
                input.get("taIdNumber"),
                input.get("courseCode"),
                input.get("reason"),
                LocalDate.parse(input.get("startDate")),
                LocalDate.parse(input.get("endDate"))
        );
    }

    @MutationMapping
    public Leave reviewLeave(@Argument String leaveId,
                             @Argument String facultyIdNumber,
                             @Argument String decision) {
        LeaveStatus status = LeaveStatus.valueOf(decision.toUpperCase());
        return leaveService.reviewLeave(leaveId, facultyIdNumber, status);
    }
}
