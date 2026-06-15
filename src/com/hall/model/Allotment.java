package com.hall.model;

import java.sql.Date;

/**
 * Model class representing a room allotment in the layered package structure.
 */
public class Allotment {
    private int id;
    private String studentId;
    private String studentName;
    private String roomNumber;
    private Date allotmentDate;
    private String feesStatus;

    public Allotment() {}

    public Allotment(int id, String studentId, String studentName, String roomNumber, Date allotmentDate, String feesStatus) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomNumber = roomNumber;
        this.allotmentDate = allotmentDate;
        this.feesStatus = feesStatus;
    }

    public Allotment(String studentId, String studentName, String roomNumber, Date allotmentDate, String feesStatus) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomNumber = roomNumber;
        this.allotmentDate = allotmentDate;
        this.feesStatus = feesStatus;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public Date getAllotmentDate() { return allotmentDate; }
    public void setAllotmentDate(Date allotmentDate) { this.allotmentDate = allotmentDate; }

    public String getFeesStatus() { return feesStatus; }
    public void setFeesStatus(String feesStatus) { this.feesStatus = feesStatus; }
}
