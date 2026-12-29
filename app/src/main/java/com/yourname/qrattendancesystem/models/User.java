package com.yourname.qrattendancesystem.models;

/* JADX INFO: loaded from: classes4.dex */
public class User {
    private String email;
    private String name;
    private String rollNo;
    private String subject;
    private String userId;
    private String userType;

    public User() {
    }

    public User(String userId, String name, String email, String userType, String rollNo, String subject) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.userType = userType;
        this.rollNo = rollNo;
        this.subject = subject;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUserType() {
        return this.userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getRollNo() {
        return this.rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getSubject() {
        return this.subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }
}
