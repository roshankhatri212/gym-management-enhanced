// MemberManager.java
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class MemberManager {
    private List<Member> members;
    private Queue<String> requestQueue;

    public MemberManager() {
        members = new ArrayList<>();
        requestQueue = new LinkedList<>();
    }

    // Load CSV (handles header row if present)
    public void loadFromCSV(String filename) {
        members.clear();
        Path p = Paths.get(filename);
        if (!Files.exists(p)) {
            System.out.println("File not found: " + filename + " — starting with empty list.");
            return;
        }
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            boolean headerChecked = false;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // detect and skip header line (common header tokens)
                if (!headerChecked) {
                    String low = line.toLowerCase();
                    if (low.contains("id") && low.contains("firstname") || low.startsWith("id,")) {
                        headerChecked = true;
                        continue; // skip header
                    }
                    headerChecked = true; // if first line not header, proceed to parse it
                }
                String[] tok = line.split(",");
                if (tok.length < 7) continue; // malformed line
                String id = tok[0].trim();
                String first = tok[1].trim();
                String last = tok[2].trim();
                int age = parseIntSafe(tok[3].trim(), 0);
                String type = tok[4].trim();
                double baseFee = parseDoubleSafe(tok[5].trim(), 0.0);
                int perf = parseIntSafe(tok[6].trim(), 0);
                if ("premium".equalsIgnoreCase(type)) {
                    boolean trainer = false;
                    if (tok.length >= 8) trainer = tok[7].trim().equalsIgnoreCase("Y");
                    members.add(new PremiumMember(id, first, last, age, baseFee, perf, trainer));
                } else {
                    members.add(new RegularMember(id, first, last, age, baseFee, perf));
                }
            }
            System.out.println("Loaded " + members.size() + " members from " + filename);
        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }

    // Save CSV with header row
    public void saveToCSV(String filename) {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(Paths.get(filename)))) {
            pw.println("ID,FirstName,LastName,Age,Type,BaseFee,PerformanceRating,TrainerFlag");
            for (Member m : members) {
                pw.println(m.toCSV());
            }
            System.out.println("Saved " + members.size() + " members to " + filename);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    public void addMember(Member m) {
        if (findById(m.getId()) != null) {
            System.out.println("Member with ID " + m.getId() + " already exists.");
            return;
        }
        members.add(m);
        System.out.println("Member added: " + m.getFullName());
    }

    public Member findById(String id) {
        return members.stream().filter(m -> m.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public List<Member> queryByName(String name) {
        String q = name.toLowerCase();
        return members.stream()
                .filter(m -> (m.getFirstName() + " " + m.getLastName()).toLowerCase().contains(q)
                        || m.getFirstName().toLowerCase().contains(q)
                        || m.getLastName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public List<Member> queryByPerformance(int minRating) {
        return members.stream().filter(m -> m.getPerformanceRating() >= minRating).collect(Collectors.toList());
    }

    public boolean updateMember(String id, Map<String, String> updates) {
        Member m = findById(id);
        if (m == null) return false;
        if (updates.containsKey("firstName")) m.setFirstName(updates.get("firstName"));
        if (updates.containsKey("lastName")) m.setLastName(updates.get("lastName"));
        if (updates.containsKey("age")) m.setAge(parseIntSafe(updates.get("age"), m.getAge()));
        if (updates.containsKey("baseFee")) m.setBaseFee(parseDoubleSafe(updates.get("baseFee"), m.getBaseFee()));
        if (updates.containsKey("performanceRating")) m.setPerformanceRating(parseIntSafe(updates.get("performanceRating"), m.getPerformanceRating()));
        if (m instanceof PremiumMember && updates.containsKey("hasPersonalTrainer")) {
            ((PremiumMember) m).setPersonalTrainer(updates.get("hasPersonalTrainer").equalsIgnoreCase("Y"));
        }
        return true;
    }

    public boolean deleteMember(String id) {
        Member m = findById(id);
        if (m == null) return false;
        return members.remove(m);
    }

    public void viewMemberDetails(String id) {
        Member m = findById(id);
        if (m == null) {
            System.out.println("Member not found: " + id);
            return;
        }
        System.out.println(m);
    }

    public void issueReminderLetter(String id) {
        Member m = findById(id);
        if (m == null) {
            System.out.println("Member not found: " + id);
            return;
        }
        String text = String.format("Dear %s,\n\nOur records show your performance rating for this month is %d. Please improve to avoid additional charges.\n\nRegards,\nGym Admin",
                m.getFullName(), m.getPerformanceRating());
        saveLetter(id, "REMINDER", text);
        System.out.println("Reminder letter issued for " + m.getFullName());
    }

    public void issueAppreciationLetter(String id) {
        Member m = findById(id);
        if (m == null) {
            System.out.println("Member not found: " + id);
            return;
        }
        String text = String.format("Dear %s,\n\nCongratulations on your excellent performance (%d)! Keep up the great work.\n\nRegards,\nGym Admin",
                m.getFullName(), m.getPerformanceRating());
        saveLetter(id, "APPRECIATION", text);
        System.out.println("Appreciation letter issued for " + m.getFullName());
    }

    public void awardDiscountIfGoalAchieved(String id, int threshold) {
        Member m = findById(id);
        if (m == null) {
            System.out.println("Member not found: " + id);
            return;
        }
        if (m.getPerformanceRating() >= threshold) {
            double oldFee = m.calculateMonthlyFee();
            m.setBaseFee(m.getBaseFee() * 0.95);
            double newFee = m.calculateMonthlyFee();
            System.out.printf("Discount awarded to %s: fee %.2f -> %.2f\n", m.getFullName(), oldFee, newFee);
        } else {
            System.out.println("No discount — performance below threshold.");
        }
    }

    private void saveLetter(String id, String type, String content) {
        try {
            Path dir = Paths.get("letters");
            if (!Files.exists(dir)) Files.createDirectories(dir);
            String filename = "letters/" + id + "_" + type + ".txt";
            Files.write(Paths.get(filename), content.getBytes());
        } catch (IOException e) {
            System.out.println("Error saving letter: " + e.getMessage());
        }
    }

    // Request queue demo
    public void enqueueRequest(String req) {
        requestQueue.offer(req);
    }

    public void processAllRequests() {
        while (!requestQueue.isEmpty()) {
            String r = requestQueue.poll();
            System.out.println("Processing request: " + r);
            if (r.startsWith("REMIND:")) {
                String id = r.substring("REMIND:".length());
                issueReminderLetter(id);
            } else if (r.startsWith("APPRECIATE:")) {
                String id = r.substring("APPRECIATE:".length());
                issueAppreciationLetter(id);
            }
        }
    }

    public List<Member> getAllMembers() {
        return Collections.unmodifiableList(members);
    }

    private int parseIntSafe(String s, int defaultVal) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return defaultVal; }
    }

    private double parseDoubleSafe(String s, double defaultVal) {
        try { return Double.parseDouble(s); } catch (NumberFormatException e) { return defaultVal; }
    }
}
