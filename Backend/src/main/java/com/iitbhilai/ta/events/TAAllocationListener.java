package com.iitbhilai.ta.events;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TAAllocationListener {

    /**
     * Fires asynchronously after a TA is assigned to a course.
     * Can be extended: send email, push notification, update audit log, etc.
     */
    @EventListener
    @Async("virtualExecutor")
    public void onTAAllocated(TAAllocatedEvent event) {
        log.info("[EVENT] TA {} allocated to course {} - triggering post-allocation tasks",
                event.getTaIdNumber(), event.getCourseCode());
        // TODO: Send email notification to TA
        // TODO: Update audit trail
        // TODO: Push real-time notification via WebSocket
    }
}
