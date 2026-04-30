package model;

import java.time.LocalDate;

public class Payment {
    private int id;
    private int memberId;
    private String memberName;
    private double amount;
    private LocalDate paymentDate;
    private String planName;
    private String method; // Cash, Card, UPI
    private String status; // Paid, Pending, Overdue

    public Payment() {}

    public Payment(int id, int memberId, String memberName, double amount,
                   LocalDate paymentDate, String planName, String method, String status) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.planName = planName;
        this.method = method;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return id + "|" + memberId + "|" + memberName + "|" + amount + "|" +
               paymentDate + "|" + planName + "|" + method + "|" + status;
    }

    public static Payment fromString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 8) return null;
        Payment pay = new Payment();
        pay.id = Integer.parseInt(p[0].trim());
        pay.memberId = Integer.parseInt(p[1].trim());
        pay.memberName = p[2].trim();
        pay.amount = Double.parseDouble(p[3].trim());
        pay.paymentDate = LocalDate.parse(p[4].trim());
        pay.planName = p[5].trim();
        pay.method = p[6].trim();
        pay.status = p[7].trim();
        return pay;
    }
}
