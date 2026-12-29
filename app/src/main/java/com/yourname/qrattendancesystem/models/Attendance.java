package com.yourname.qrattendancesystem.models;

/* JADX INFO: loaded from: classes4.dex */
public class Attendance {
    private String attendanceId;
    private String date;
    private String studentName;
    private String studentRollNo;
    private String subject;
    private String teacherId;
    private String timestamp;

    public Attendance() {
    }

    public Attendance(String attendanceId, String studentRollNo, String studentName, String teacherId, String subject, String timestamp, String date) {
        this.attendanceId = attendanceId;
        this.studentRollNo = studentRollNo;
        this.studentName = studentName;
        this.teacherId = teacherId;
        this.subject = subject;
        this.timestamp = timestamp;
        this.date = date;
    }

    public String getAttendanceId() {
        return this.attendanceId;
    }

    public void setAttendanceId(String attendanceId) {
        this.attendanceId = attendanceId;
    }

    public String getStudentRollNo() {
        return this.studentRollNo;
    }

    public void setStudentRollNo(String studentRollNo) {
        this.studentRollNo = studentRollNo;
    }

    public String getStudentName() {
        return this.studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getTeacherId() {
        return this.teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getSubject() {
        return this.subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getDate() {
        return this.date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
