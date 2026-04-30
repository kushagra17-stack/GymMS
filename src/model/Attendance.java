package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Attendance {
    private int id;
    private int memberId;
    private String memberName;
    private LocalDate date;
    private String checkInTime;
    private String checkOutTime;

    public Attendance() {}

    public Attendance(int id, int memberId, String memberName, LocalDate date, String checkInTime, String checkOutTime) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.date = date;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getCheckInTime() { return checkInTime; }
    public void setCheckInTime(String checkInTime) { this.checkInTime = checkInTime; }

    public String getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(String checkOutTime) { this.checkOutTime = checkOutTime; }

    @Override
    public String toString() {
        return id + "|" + memberId + "|" + memberName + "|" + date + "|" + checkInTime + "|" + checkOutTime;
    }

    public static Attendance fromString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) return null;
        Attendance a = new Attendance();
        a.id = Integer.parseInt(p[0].trim());
        a.memberId = Integer.parseInt(p[1].trim());
        a.memberName = p[2].trim();
        a.date = LocalDate.parse(p[3].trim());
        a.checkInTime = p[4].trim();
        a.checkOutTime = p[5].trim();
        return a;
    }
}
