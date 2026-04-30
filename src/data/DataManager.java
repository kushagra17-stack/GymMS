package data;

import model.*;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class DataManager {
    private static final String DATA_DIR = "data";
    private static final String MEMBERS_FILE    = DATA_DIR + "/members.txt";
    private static final String PLANS_FILE      = DATA_DIR + "/plans.txt";
    private static final String EQUIPMENT_FILE  = DATA_DIR + "/equipment.txt";
    private static final String ATTENDANCE_FILE = DATA_DIR + "/attendance.txt";
    private static final String PAYMENTS_FILE   = DATA_DIR + "/payments.txt";

    static {
        new File(DATA_DIR).mkdirs();
        seedDefaultData();
    }

    // ─── Members ─────────────────────────────────────────────────────────────
    public static List<Member> loadMembers() {
        List<Member> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(MEMBERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Member m = Member.fromString(line);
                    if (m != null) list.add(m);
                }
            }
        } catch (IOException ignored) {}
        return list;
    }

    public static void saveMembers(List<Member> members) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(MEMBERS_FILE))) {
            for (Member m : members) pw.println(m.toString());
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static int nextMemberId() {
        return loadMembers().stream().mapToInt(Member::getId).max().orElse(0) + 1;
    }

    // ─── Plans ───────────────────────────────────────────────────────────────
    public static List<Plan> loadPlans() {
        List<Plan> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(PLANS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Plan p = Plan.fromString(line);
                    if (p != null) list.add(p);
                }
            }
        } catch (IOException ignored) {}
        return list;
    }

    public static void savePlans(List<Plan> plans) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PLANS_FILE))) {
            for (Plan p : plans) pw.println(p.toString());
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static int nextPlanId() {
        return loadPlans().stream().mapToInt(Plan::getId).max().orElse(0) + 1;
    }

    // ─── Equipment ───────────────────────────────────────────────────────────
    public static List<Equipment> loadEquipment() {
        List<Equipment> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(EQUIPMENT_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Equipment e = Equipment.fromString(line);
                    if (e != null) list.add(e);
                }
            }
        } catch (IOException ignored) {}
        return list;
    }

    public static void saveEquipment(List<Equipment> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(EQUIPMENT_FILE))) {
            for (Equipment e : list) pw.println(e.toString());
        } catch (IOException e2) { e2.printStackTrace(); }
    }

    public static int nextEquipmentId() {
        return loadEquipment().stream().mapToInt(Equipment::getId).max().orElse(0) + 1;
    }

    // ─── Attendance ──────────────────────────────────────────────────────────
    public static List<Attendance> loadAttendance() {
        List<Attendance> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ATTENDANCE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Attendance a = Attendance.fromString(line);
                    if (a != null) list.add(a);
                }
            }
        } catch (IOException ignored) {}
        return list;
    }

    public static void saveAttendance(List<Attendance> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ATTENDANCE_FILE))) {
            for (Attendance a : list) pw.println(a.toString());
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static int nextAttendanceId() {
        return loadAttendance().stream().mapToInt(Attendance::getId).max().orElse(0) + 1;
    }

    // ─── Payments ────────────────────────────────────────────────────────────
    public static List<Payment> loadPayments() {
        List<Payment> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(PAYMENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Payment p = Payment.fromString(line);
                    if (p != null) list.add(p);
                }
            }
        } catch (IOException ignored) {}
        return list;
    }

    public static void savePayments(List<Payment> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PAYMENTS_FILE))) {
            for (Payment p : list) pw.println(p.toString());
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static int nextPaymentId() {
        return loadPayments().stream().mapToInt(Payment::getId).max().orElse(0) + 1;
    }

    // ─── Seed Default Data ───────────────────────────────────────────────────
    private static void seedDefaultData() {
        // Seed plans
        if (!new File(PLANS_FILE).exists() || new File(PLANS_FILE).length() == 0) {
            List<Plan> plans = Arrays.asList(
                new Plan(1, "Basic",    999,  1, "Access to gym floor only"),
                new Plan(2, "Standard", 1999, 3, "Gym + Cardio area + Locker"),
                new Plan(3, "Premium",  4999, 6, "All access + Personal Trainer"),
                new Plan(4, "Annual",   7999, 12,"All access + PT + Diet Plan")
            );
            savePlans(plans);
        }
        // Seed equipment
        if (!new File(EQUIPMENT_FILE).exists() || new File(EQUIPMENT_FILE).length() == 0) {
            List<Equipment> eq = Arrays.asList(
                new Equipment(1, "Treadmill",       5, "Good",        "2026-03-15", "Cardio"),
                new Equipment(2, "Dumbbell Set",    20,"Good",        "2026-04-01", "Free Weights"),
                new Equipment(3, "Barbell",         10,"Good",        "2026-04-01", "Free Weights"),
                new Equipment(4, "Bench Press",     4, "Fair",        "2026-02-20", "Strength"),
                new Equipment(5, "Elliptical",      3, "Needs Repair","2026-01-10", "Cardio"),
                new Equipment(6, "Cable Machine",   2, "Good",        "2026-03-28", "Strength"),
                new Equipment(7, "Rowing Machine",  2, "Good",        "2026-03-10", "Cardio"),
                new Equipment(8, "Leg Press",       2, "Fair",        "2026-02-05", "Strength")
            );
            saveEquipment(eq);
        }
        // Seed members
        if (!new File(MEMBERS_FILE).exists() || new File(MEMBERS_FILE).length() == 0) {
            List<Member> members = Arrays.asList(
                new Member(1,"Rahul Sharma","rahul@email.com","9876543210","Male",  28,"Premium","Active",
                        LocalDate.now().minusMonths(3), LocalDate.now().plusMonths(3),"Delhi"),
                new Member(2,"Priya Singh","priya@email.com","9876543211","Female",25,"Standard","Active",
                        LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(1),"Mumbai"),
                new Member(3,"Amit Kumar","amit@email.com","9876543212","Male",  32,"Basic","Expired",
                        LocalDate.now().minusMonths(4), LocalDate.now().minusDays(20),"Bangalore"),
                new Member(4,"Sneha Patel","sneha@email.com","9876543213","Female",22,"Annual","Active",
                        LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(11),"Pune"),
                new Member(5,"Vikram Rao","vikram@email.com","9876543214","Male",  35,"Premium","Active",
                        LocalDate.now().minusMonths(5), LocalDate.now().plusMonths(1),"Hyderabad")
            );
            saveMembers(members);
        }
        // Seed payments
        if (!new File(PAYMENTS_FILE).exists() || new File(PAYMENTS_FILE).length() == 0) {
            List<Payment> payments = Arrays.asList(
                new Payment(1,1,"Rahul Sharma",4999, LocalDate.now().minusMonths(3),"Premium","Cash","Paid"),
                new Payment(2,2,"Priya Singh", 1999, LocalDate.now().minusMonths(2),"Standard","Card","Paid"),
                new Payment(3,3,"Amit Kumar",  999,  LocalDate.now().minusMonths(4),"Basic","UPI","Paid"),
                new Payment(4,4,"Sneha Patel", 7999, LocalDate.now().minusMonths(1),"Annual","Card","Paid"),
                new Payment(5,5,"Vikram Rao",  4999, LocalDate.now().minusMonths(5),"Premium","Cash","Paid")
            );
            savePayments(payments);
        }
    }
}
