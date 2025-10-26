
// Main.java
import java.util.*;
import java.util.stream.Collectors;

public class Main {
	private static Scanner sc = new Scanner(System.in);
	private static MemberManager manager = new MemberManager();

	public static void main(String[] args) {
		String defaultFile = "member_data.csv";
		// Try load default file if exists
		manager.loadFromCSV(defaultFile);

		boolean exit = false;
		while (!exit) {
			printMenu();
			String option = sc.nextLine().trim();
			switch (option) {
			case "1":
				System.out.print("Enter filename to load: ");
				String fn = sc.nextLine().trim();
				manager.loadFromCSV(fn);
				break;
			case "2":
				addNewMember();
				break;
			case "3":
				updateMember();
				break;
			case "4":
				deleteMember();
				break;
			case "5":
				queryMenu();
				break;
			case "6":
				performanceMenu();
				break;
			case "7":
				System.out.print("Save current members to filename (or blank to skip): ");
				String fn5 = sc.nextLine().trim();
				if (!fn5.isEmpty())
					manager.saveToCSV(fn5);
				break;
			case "8":
				System.out.println("Exiting...");
				exit = true;
				break;
			case "9":
				// NEW: List all members in formatted table
				List<Member> all = manager.getAllMembers();
				if (all.isEmpty()) {
					System.out.println("No members to display.");
				} else {
					printMembersTable(all);
				}
				break;
			default:
				System.out.println("Invalid option.");
			}
		}
	}

	private static void printMenu() {
		System.out.println("\n===== Member Management System =====");
		System.out.println("1. Load records from file");
		System.out.println("2. Add new member");
		System.out.println("3. Update member");
		System.out.println("4. Delete member");
		System.out.println("5. Query members (by ID/name/performance)");
		System.out.println("6. Performance & fee management (letters/discount)");
		System.out.println("7. Save current members to file");
		System.out.println("8. Exit");
		System.out.println("9. List all members (formatted table)");
		System.out.print("Please choose an option: ");
	}

	private static void addNewMember() {
		System.out.print("Enter ID: ");
		String id = sc.nextLine().trim();
		System.out.print("First name: ");
		String fn = sc.nextLine().trim();
		System.out.print("Last name: ");
		String ln = sc.nextLine().trim();
		System.out.print("Age: ");
		int age = readInt();
		System.out.print("Type (Regular/Premium): ");
		String type = sc.nextLine().trim();
		System.out.print("Base fee: ");
		double fee = readDouble();
		System.out.print("Performance rating (0-100): ");
		int pr = readInt();
		if ("Premium".equalsIgnoreCase(type)) {
			System.out.print("Has personal trainer? (Y/N): ");
			String trainer = sc.nextLine().trim();
			manager.addMember(new PremiumMember(id, fn, ln, age, fee, pr, trainer.equalsIgnoreCase("Y")));
		} else {
			manager.addMember(new RegularMember(id, fn, ln, age, fee, pr));
		}
	}

	private static void updateMember() {
		System.out.print("Enter ID of member to update: ");
		String id = sc.nextLine().trim();
		Member m = manager.findById(id);
		if (m == null) {
			System.out.println("Member not found.");
			return;
		}
		System.out.println("Current: " + m);
		Map<String, String> updates = new HashMap<>();
		System.out.print("First name (blank to keep): ");
		String s = sc.nextLine().trim();
		if (!s.isEmpty())
			updates.put("firstName", s);
		System.out.print("Last name (blank to keep): ");
		s = sc.nextLine().trim();
		if (!s.isEmpty())
			updates.put("lastName", s);
		System.out.print("Age (blank to keep): ");
		s = sc.nextLine().trim();
		if (!s.isEmpty())
			updates.put("age", s);
		System.out.print("Base fee (blank to keep): ");
		s = sc.nextLine().trim();
		if (!s.isEmpty())
			updates.put("baseFee", s);
		System.out.print("Performance rating (blank to keep): ");
		s = sc.nextLine().trim();
		if (!s.isEmpty())
			updates.put("performanceRating", s);
		if (m instanceof PremiumMember) {
			System.out.print("Has personal trainer? (Y/N blank to keep): ");
			s = sc.nextLine().trim();
			if (!s.isEmpty())
				updates.put("hasPersonalTrainer", s);
		}
		boolean ok = manager.updateMember(id, updates);
		System.out.println(ok ? "Member updated." : "Update failed.");
	}

	private static void deleteMember() {
		System.out.print("Enter ID to delete: ");
		String id = sc.nextLine().trim();
		boolean ok = manager.deleteMember(id);
		System.out.println(ok ? "Member deleted." : "Member not found.");
	}

	private static void queryMenu() {
		System.out.println("Query options: 1) By ID 2) By Name 3) By Performance threshold 4) List all (plain)");
		String opt = sc.nextLine().trim();
		switch (opt) {
		case "1":
			System.out.print("Enter ID: ");
			String id = sc.nextLine().trim();
			Member m = manager.findById(id);
			if (m == null)
				System.out.println("Not found.");
			else
				System.out.println(m);
			break;
		case "2":
			System.out.print("Enter name search string: ");
			String name = sc.nextLine().trim();
			List<Member> found = manager.queryByName(name);
			if (found.isEmpty())
				System.out.println("No results.");
			else
				found.forEach(System.out::println);
			break;
		case "3":
			System.out.print("Enter minimum performance rating: ");
			int th = readInt();
			List<Member> perf = manager.queryByPerformance(th);
			if (perf.isEmpty())
				System.out.println("No results.");
			else
				perf.forEach(System.out::println);
			break;
		case "4":
			manager.getAllMembers().forEach(System.out::println);
			break;
		default:
			System.out.println("Invalid option.");
		}
	}

	private static void performanceMenu() {
		System.out.println(
				"Performance menu: 1) View member details 2) Issue reminder 3) Issue appreciation 4) Award discount 5) Enqueue request 6) Process request queue");
		String opt = sc.nextLine().trim();
		switch (opt) {
		case "1":
			System.out.print("Enter ID: ");
			manager.viewMemberDetails(sc.nextLine().trim());
			break;
		case "2":
			System.out.print("Enter ID: ");
			manager.issueReminderLetter(sc.nextLine().trim());
			break;
		case "3":
			System.out.print("Enter ID: ");
			manager.issueAppreciationLetter(sc.nextLine().trim());
			break;
		case "4":
			System.out.print("Enter ID: ");
			String id = sc.nextLine().trim();
			System.out.print("Enter threshold to award discount: ");
			int t = readInt();
			manager.awardDiscountIfGoalAchieved(id, t);
			break;
		case "5":
			System.out.print("Enter request like REMIND:<id> or APPRECIATE:<id>: ");
			String r = sc.nextLine().trim();
			manager.enqueueRequest(r);
			System.out.println("Request enqueued.");
			break;
		case "6":
			manager.processAllRequests();
			break;
		default:
			System.out.println("Invalid option.");
		}
	}

	private static int readInt() {
		try {
			return Integer.parseInt(sc.nextLine().trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private static double readDouble() {
		try {
			return Double.parseDouble(sc.nextLine().trim());
		} catch (NumberFormatException e) {
			return 0.0;
		}
	}

	// Print formatted table of members:
	private static void printMembersTable(List<Member> members) {
		// Define headers
		String[] headers = { "ID", "FirstName", "LastName", "Age", "Type", "BaseFee", "Performance", "Trainer",
				"CalcFee" };
		// Compute column widths
		Map<String, Integer> widths = new LinkedHashMap<>();
		for (String h : headers)
			widths.put(h, h.length());
		// measure contents
		for (Member m : members) {
			widths.put("ID", Math.max(widths.get("ID"), m.getId().length()));
			widths.put("FirstName", Math.max(widths.get("FirstName"), m.getFirstName().length()));
			widths.put("LastName", Math.max(widths.get("LastName"), m.getLastName().length()));
			widths.put("Age", Math.max(widths.get("Age"), String.valueOf(m.getAge()).length()));
			widths.put("Type", Math.max(widths.get("Type"), m.getMemberType().length()));
			widths.put("BaseFee", Math.max(widths.get("BaseFee"), String.format("%.2f", m.getBaseFee()).length()));
			widths.put("Performance",
					Math.max(widths.get("Performance"), String.valueOf(m.getPerformanceRating()).length()));
			String trainer = (m instanceof PremiumMember) ? (((PremiumMember) m).hasPersonalTrainer() ? "Y" : "N") : "";
			widths.put("Trainer", Math.max(widths.get("Trainer"), trainer.length()));
			widths.put("CalcFee",
					Math.max(widths.get("CalcFee"), String.format("%.2f", m.calculateMonthlyFee()).length()));
		}

		// Build format string
		String fmt = widths.values().stream().map(w -> " %-" + w + "s |").collect(Collectors.joining());
		// Print header separator
		int totalWidth = widths.values().stream().mapToInt(Integer::intValue).sum() + headers.length * 3
				+ headers.length; // rough
		printSeparator(totalWidth);
		// Print headers
		Object[] hdrs = headers;
		System.out.println(String.format(fmt, hdrs));
		printSeparator(totalWidth);
		// Print rows
		for (Member m : members) {
			String trainer = (m instanceof PremiumMember) ? (((PremiumMember) m).hasPersonalTrainer() ? "Y" : "N") : "";
			Object[] row = new Object[] { m.getId(), m.getFirstName(), m.getLastName(), String.valueOf(m.getAge()),
					m.getMemberType(), String.format("%.2f", m.getBaseFee()), String.valueOf(m.getPerformanceRating()),
					trainer, String.format("%.2f", m.calculateMonthlyFee()) };
			System.out.println(String.format(fmt, row));
		}
		printSeparator(totalWidth);
		System.out.println("Total members: " + members.size());
	}

	private static void printSeparator(int width) {
		// simple repeated dash line
		for (int i = 0; i < width; i++)
			System.out.print("-");
		System.out.println();
	}
}
