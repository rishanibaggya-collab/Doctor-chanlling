import java.util.*;

public class Main {

    // ────────────────────────────────
    // PATIENT CLASS
    // ────────────────────────────────
    static class Patient {
        String name, mobile, email, city, medicalHistory;
        int age;

        public Patient(String name, String mobile, String email, String city, int age, String medicalHistory) {
            this.name = name;
            this.mobile = mobile;
            this.email = email;
            this.city = city;
            this.age = age;
            this.medicalHistory = medicalHistory;
        }

        @Override
        public String toString() {
            return String.format("%-15s | %-10s | %-5d | %-10s | %-20s", name, city, age, mobile, email);
        }
    }

    // ────────────────────────────────
    // DOCTOR CLASS
    // ────────────────────────────────
    static class Doctor {
        String doctorID, name, specialization, availableTime;
        double consultationFee;

        public Doctor(String doctorID, String name, String specialization, String availableTime, double consultationFee) {
            this.doctorID = doctorID;
            this.name = name;
            this.specialization = specialization;
            this.availableTime = availableTime;
            this.consultationFee = consultationFee;
        }

        @Override
        public String toString() {
            return String.format("%-10s | %-15s | %-15s | %-15s | Rs.%.2f",
                    doctorID, name, specialization, availableTime, consultationFee);
        }
    }

    // ────────────────────────────────
    // APPOINTMENT CLASS
    // ────────────────────────────────
    static class Appointment {
        Patient patient;
        Doctor doctor;
        String dateTime;

        public Appointment(Patient patient, Doctor doctor, String dateTime) {
            this.patient = patient;
            this.doctor = doctor;
            this.dateTime = dateTime;
        }

        @Override
        public String toString() {
            return "Patient: " + patient.name + " | Doctor: " + doctor.name + " | Time: " + dateTime;
        }
    }

    // ────────────────────────────────
    // MAIN SYSTEM
    // ────────────────────────────────
    private static final Scanner input = new Scanner(System.in);
    private static final ArrayList<Patient> patients = new ArrayList<>();
    private static final ArrayList<Doctor> doctors = new ArrayList<>();
    private static final ArrayList<Appointment> appointments = new ArrayList<>();
    private static final Stack<String> actionHistory = new Stack<>();
    private static final Queue<String> notificationQueue = new LinkedList<>();
    private static final HashMap<String, Doctor> doctorMap = new HashMap<>();

    public static void main(String[] args) {
        while (true) {
            printMenu();
            System.out.print("Enter your choice: ");
            int choice = getIntInput();

            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> registerDoctor();
                case 3 -> searchDoctors();
                case 4 -> bookAppointment();
                case 5 -> cancelAppointment();
                case 6 -> rescheduleAppointment();
                case 7 -> displayAppointments();
                case 8 -> viewActionHistory();
                case 9 -> viewAllPatients();
                case 10 -> viewAllDoctors();
                case 0 -> {
                    System.out.println("\n👋 Thank you for using Doctor Channelling System!");
                    return;
                }
                default -> System.out.println("⚠️ Invalid choice. Try again.");
            }
        }
    }

    // ────────────────────────────────
    // MENU DISPLAY
    // ────────────────────────────────
    private static void printMenu() {
        System.out.println("\n+=======================================+");
        System.out.println("|             MAIN MENU                 |");
        System.out.println("+=======================================+");
        System.out.println("| [1] Register Patient                  |");
        System.out.println("| [2] Register Doctor                   |");
        System.out.println("| [3] Search Doctors                    |");
        System.out.println("| [4] Book Appointment                  |");
        System.out.println("| [5] Cancel Appointment                |");
        System.out.println("| [6] Reschedule Appointment            |");
        System.out.println("| [7] Display All Appointments          |");
        System.out.println("| [8] View Action History               |");
        System.out.println("| [9] View All Patients (Sorted)        |");
        System.out.println("| [10] View All Doctors (Sorted)        |");
        System.out.println("| [0] Exit System                       |");
        System.out.println("+=======================================+");
    }

    // ────────────────────────────────
    // PATIENT REGISTRATION
    // ────────────────────────────────
    private static void registerPatient() {
        System.out.println("\n--- PATIENT REGISTRATION FORM ---");
        System.out.print("Name: ");
        String name = input.nextLine();
        System.out.print("Mobile: ");
        String mobile = input.nextLine();
        System.out.print("Email: ");
        String email = input.nextLine();
        System.out.print("City: ");
        String city = input.nextLine();
        System.out.print("Age: ");
        int age = getIntInput();
        System.out.print("Medical History: ");
        String history = input.nextLine();

        patients.add(new Patient(name, mobile, email, city, age, history));
        actionHistory.push("Registered Patient: " + name);
        System.out.println("✅ Patient registered successfully!");
    }

    // ────────────────────────────────
    // DOCTOR REGISTRATION
    // ────────────────────────────────
    private static void registerDoctor() {
        System.out.println("\n--- DOCTOR REGISTRATION FORM ---");
        System.out.print("Doctor ID: ");
        String id = input.nextLine();
        System.out.print("Name: ");
        String name = input.nextLine();
        System.out.print("Specialization: ");
        String spec = input.nextLine();
        System.out.print("Available Time: ");
        String time = input.nextLine();
        System.out.print("Consultation Fee: ");
        double fee = getDoubleInput();

        Doctor d = new Doctor(id, name, spec, time, fee);
        doctors.add(d);
        doctorMap.put(id, d);
        actionHistory.push("Registered Doctor: " + name);
        System.out.println("✅ Doctor registered successfully!");
    }

    // ────────────────────────────────
    // SEARCH DOCTORS BY SPECIALIZATION
    // ────────────────────────────────
    private static void searchDoctors() {
        System.out.print("\nEnter specialization to search: ");
        String search = input.nextLine();
        boolean found = false;

        for (Doctor d : doctors) {
            if (d.specialization.equalsIgnoreCase(search)) {
                System.out.println(d);
                found = true;
            }
        }
        if (!found) System.out.println("❌ No doctors found in this specialization.");
    }

    // ────────────────────────────────
    // BOOK APPOINTMENT
    // ────────────────────────────────
    private static void bookAppointment() {
        System.out.print("\nEnter Patient Name: ");
        String pname = input.nextLine();
        Patient patient = findPatient(pname);

        if (patient == null) {
            System.out.println("❌ Patient not found. Please register first.");
            return;
        }

        System.out.print("Enter Doctor ID: ");
        String did = input.nextLine();
        Doctor doctor = doctorMap.get(did);

        if (doctor == null) {
            System.out.println("❌ Doctor not found!");
            return;
        }

        System.out.print("Enter Appointment Date & Time: ");
        String time = input.nextLine();

        appointments.add(new Appointment(patient, doctor, time));
        notificationQueue.offer("Appointment booked for " + patient.name + " with Dr. " + doctor.name);
        actionHistory.push("Booked Appointment: " + patient.name);
        System.out.println("✅ Appointment booked successfully!");
    }

    // ────────────────────────────────
    // CANCEL APPOINTMENT
    // ────────────────────────────────
    private static void cancelAppointment() {
        System.out.print("\nEnter Patient Name to cancel: ");
        String pname = input.nextLine();

        Appointment toRemove = null;
        for (Appointment a : appointments) {
            if (a.patient.name.equalsIgnoreCase(pname)) {
                toRemove = a;
                break;
            }
        }

        if (toRemove != null) {
            appointments.remove(toRemove);
            actionHistory.push("Cancelled Appointment: " + pname);
            notificationQueue.offer("Appointment cancelled for " + pname);
            System.out.println("✅ Appointment cancelled successfully!");
        } else {
            System.out.println("❌ Appointment not found!");
        }
    }

    // ────────────────────────────────
    // RESCHEDULE APPOINTMENT
    // ────────────────────────────────
    private static void rescheduleAppointment() {
        System.out.print("\nEnter Patient Name to reschedule: ");
        String pname = input.nextLine();

        Appointment found = null;
        for (Appointment a : appointments) {
            if (a.patient.name.equalsIgnoreCase(pname)) {
                found = a;
                break;
            }
        }

        if (found == null) {
            System.out.println("❌ Appointment not found!");
            return;
        }

        System.out.print("Enter new Date & Time: ");
        String newTime = input.nextLine();
        found.dateTime = newTime;

        actionHistory.push("Rescheduled Appointment: " + pname);
        notificationQueue.offer("Appointment rescheduled for " + pname);
        System.out.println("✅ Appointment rescheduled successfully!");
    }

    // ────────────────────────────────
    // DISPLAY ALL APPOINTMENTS
    // ────────────────────────────────
    private static void displayAppointments() {
        System.out.println("\n--- ALL APPOINTMENTS ---");
        if (appointments.isEmpty()) System.out.println("No appointments found.");
        else appointments.forEach(System.out::println);
    }

    // ────────────────────────────────
    // ACTION HISTORY (STACK)
    // ────────────────────────────────
    private static void viewActionHistory() {
        System.out.println("\n--- ACTION HISTORY ---");
        if (actionHistory.isEmpty()) System.out.println("No actions recorded.");
        else {
            Stack<String> temp = new Stack<>();
            while (!actionHistory.isEmpty()) {
                String action = actionHistory.pop();
                System.out.println(action);
                temp.push(action);
            }
            while (!temp.isEmpty()) actionHistory.push(temp.pop());
        }
    }

    // ────────────────────────────────
    // VIEW ALL PATIENTS (MERGE SORT)
    // ────────────────────────────────
    private static void viewAllPatients() {
        if (patients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        List<Patient> sorted = mergeSortPatients(patients);
        System.out.println("\n--- ALL PATIENTS (Sorted by Name) ---");
        sorted.forEach(System.out::println);
    }

    // ────────────────────────────────
    // VIEW ALL DOCTORS (BUBBLE SORT)
    // ────────────────────────────────
    private static void viewAllDoctors() {
        if (doctors.isEmpty()) {
            System.out.println("No doctors registered.");
            return;
        }
        bubbleSortDoctors(doctors);
        System.out.println("\n--- ALL DOCTORS (Sorted by Name) ---");
        doctors.forEach(System.out::println);
    }

    // ────────────────────────────────
    // HELPER FUNCTIONS
    // ────────────────────────────────
    private static Patient findPatient(String name) {
        for (Patient p : patients)
            if (p.name.equalsIgnoreCase(name))
                return p;
        return null;
    }

    private static List<Patient> mergeSortPatients(List<Patient> list) {
        if (list.size() <= 1) return list;
        int mid = list.size() / 2;
        List<Patient> left = mergeSortPatients(list.subList(0, mid));
        List<Patient> right = mergeSortPatients(list.subList(mid, list.size()));
        return merge(left, right);
    }

    private static List<Patient> merge(List<Patient> left, List<Patient> right) {
        List<Patient> merged = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).name.compareToIgnoreCase(right.get(j).name) <= 0)
                merged.add(left.get(i++));
            else
                merged.add(right.get(j++));
        }
        merged.addAll(left.subList(i, left.size()));
        merged.addAll(right.subList(j, right.size()));
        return merged;
    }

    private static void bubbleSortDoctors(List<Doctor> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (list.get(j).name.compareToIgnoreCase(list.get(j + 1).name) > 0) {
                    Doctor temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    private static int getIntInput() {
        try {
            return Integer.parseInt(input.nextLine());
        } catch (Exception e) {
            return 0;
        }
    }

    private static double getDoubleInput() {
        try {
            return Double.parseDouble(input.nextLine());
        } catch (Exception e) {
            return 0.0;
        }
    }
}
