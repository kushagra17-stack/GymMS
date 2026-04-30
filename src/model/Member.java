package model;

import java.time.LocalDate;

public class Member {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String gender;
    private String planName;
    private String status; // Active, Inactive, Expired
    private LocalDate joinDate;
    private LocalDate expiryDate;
    private String address;
    private int age;

    public Member() {}

    public Member(int id, String name, String email, String phone, String gender,
                  int age, String planName, String status, LocalDate joinDate,
                  LocalDate expiryDate, String address) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.age = age;
        this.planName = planName;
        this.status = status;
        this.joinDate = joinDate;
        this.expiryDate = expiryDate;
        this.address = address;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    @Override
    public String toString() {
        return id + "|" + name + "|" + email + "|" + phone + "|" + gender + "|" +
               age + "|" + planName + "|" + status + "|" + joinDate + "|" + expiryDate + "|" + address;
    }

    public static Member fromString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 11) return null;
        Member m = new Member();
        m.id = Integer.parseInt(p[0].trim());
        m.name = p[1].trim();
        m.email = p[2].trim();
        m.phone = p[3].trim();
        m.gender = p[4].trim();
        m.age = Integer.parseInt(p[5].trim());
        m.planName = p[6].trim();
        m.status = p[7].trim();
        m.joinDate = LocalDate.parse(p[8].trim());
        m.expiryDate = LocalDate.parse(p[9].trim());
        m.address = p[10].trim();
        return m;
    }
}
