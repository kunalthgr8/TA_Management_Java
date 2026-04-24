package com.iitbhilai.ta.events;

import org.springframework.context.ApplicationEvent;

public class TAAllocatedEvent extends ApplicationEvent {

    private final String taIdNumber;
    private final String courseCode;

    public TAAllocatedEvent(Object source, String taIdNumber, String courseCode) {
        super(source);
        this.taIdNumber = taIdNumber;
        this.courseCode = courseCode;
    }

    public String getTaIdNumber() { return taIdNumber; }
    public String getCourseCode() { return courseCode; }
}
