import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SimpleGymGUI {
    private JFrame mainWindow;
    private JTextArea displayArea;
    private EnhancedMemberManager manager;
    
    public SimpleGymGUI() {
        manager = new EnhancedMemberManager();
        createMainWindow();
        loadSampleData();
    }
    
    private void createMainWindow() {
        // Create the main window
        mainWindow = new JFrame("🏋️ Gym Member Management System");
        mainWindow.setSize(700, 500);
        mainWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainWindow.setLocationRelativeTo(null); // Center on screen
        
        // Create buttons with emojis
        JButton addButton = new JButton("➕ Add Member");
        JButton viewButton = new JButton("👥 View All");
        JButton searchButton = new JButton("🔍 Search");
        JButton sortButton = new JButton("📊 Sort");
        JButton saveButton = new JButton("💾 Save");
        
        // Make buttons bigger
        addButton.setPreferredSize(new Dimension(120, 30));
        viewButton.setPreferredSize(new Dimension(120, 30));
        searchButton.setPreferredSize(new Dimension(120, 30));
        
        // Create display area for showing members
        displayArea = new JTextArea(15, 60);
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Courier New", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(displayArea);
        
        // Create panel for buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(sortButton);
        buttonPanel.add(saveButton);
        
        // Add everything to window
        mainWindow.setLayout(new BorderLayout());
        mainWindow.add(buttonPanel, BorderLayout.NORTH);
        mainWindow.add(scrollPane, BorderLayout.CENTER);
        
        // Make buttons work
        addButton.addActionListener(e -> addMember());
        viewButton.addActionListener(e -> showAllMembers());
        searchButton.addActionListener(e -> searchMembers());
        sortButton.addActionListener(e -> sortMembers());
        saveButton.addActionListener(e -> saveData());
    }
    
    private void loadSampleData() {
        // Try to load existing data
        manager.loadFromCSV("member_data.csv");
        showAllMembers();
    }
    
    private void addMember() {
        // Create a simple form using multiple input dialogs
        String id = JOptionPane.showInputDialog(mainWindow, "Enter Member ID:");
        if (id == null) return; // User clicked cancel
        
        String firstName = JOptionPane.showInputDialog(mainWindow, "Enter First Name:");
        if (firstName == null) return;
        
        String lastName = JOptionPane.showInputDialog(mainWindow, "Enter Last Name:");
        if (lastName == null) return;
        
        String ageStr = JOptionPane.showInputDialog(mainWindow, "Enter Age:");
        if (ageStr == null) return;
        int age = Integer.parseInt(ageStr);
        
        // Ask for member type
        String[] types = {"Regular", "Premium"};
        int typeChoice = JOptionPane.showOptionDialog(mainWindow,
            "Select Member Type:",
            "Member Type",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            types,
            types[0]);
        
        if (typeChoice == -1) return; // User closed dialog
        
        String feeStr = JOptionPane.showInputDialog(mainWindow, "Enter Base Fee:");
        if (feeStr == null) return;
        double fee = Double.parseDouble(feeStr);
        
        String perfStr = JOptionPane.showInputDialog(mainWindow, "Enter Performance (0-100):");
        if (perfStr == null) return;
        int performance = Integer.parseInt(perfStr);
        
        // Create the member
        Member newMember;
        if (typeChoice == 1) { // Premium
            int trainer = JOptionPane.showConfirmDialog(mainWindow, 
                "Has Personal Trainer? (+$30)", "Trainer", JOptionPane.YES_NO_OPTION);
            newMember = new PremiumMember(id, firstName, lastName, age, fee, performance, trainer == JOptionPane.YES_OPTION);
        } else { // Regular
            newMember = new RegularMember(id, firstName, lastName, age, fee, performance);
        }
        
        manager.addMember(newMember);
        JOptionPane.showMessageDialog(mainWindow, "✅ Member added successfully!");
        showAllMembers();
    }
    
    private void showAllMembers() {
        displayArea.setText(""); // Clear display
        displayArea.append("=== ALL MEMBERS ===\n\n");
        
        for (Member member : manager.getAllMembers()) {
            displayArea.append(member.toString() + "\n");
            displayArea.append("─────────────────────────────────────────────────────\n");
        }
        
        if (manager.getAllMembers().isEmpty()) {
            displayArea.append("No members found. Click 'Add Member' to get started!");
        }
    }
    
    private void searchMembers() {
        String searchName = JOptionPane.showInputDialog(mainWindow, 
            "Enter name to search for:");
        
        if (searchName != null && !searchName.trim().isEmpty()) {
            displayArea.setText(""); // Clear display
            displayArea.append("=== SEARCH RESULTS ===\n\n");
            
            boolean found = false;
            for (Member member : manager.getAllMembers()) {
                if (member.getFullName().toLowerCase().contains(searchName.toLowerCase())) {
                    displayArea.append(member.toString() + "\n");
                    displayArea.append("─────────────────────────────────────────────────────\n");
                    found = true;
                }
            }
            
            if (!found) {
                displayArea.append("No members found with name: " + searchName + "\n");
            }
        }
    }
    
    private void sortMembers() {
        String[] sortOptions = {"By Name (A-Z)", "By Performance (High to Low)", "Cancel"};
        int choice = JOptionPane.showOptionDialog(mainWindow,
            "How do you want to sort members?",
            "Sort Members",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            sortOptions,
            sortOptions[0]);
        
        if (choice == 0) {
            // Sort by name
            java.util.List<Member> sorted = manager.sortMembers("name");
            displayArea.setText("");
            displayArea.append("=== MEMBERS SORTED BY NAME ===\n\n");
            for (Member member : sorted) {
                displayArea.append(member.toString() + "\n");
                displayArea.append("─────────────────────────────────────────────────────\n");
            }
        } else if (choice == 1) {
            // Sort by performance
            java.util.List<Member> sorted = manager.sortMembers("performance");
            displayArea.setText("");
            displayArea.append("=== MEMBERS SORTED BY PERFORMANCE ===\n\n");
            for (Member member : sorted) {
                displayArea.append(member.toString() + "\n");
                displayArea.append("─────────────────────────────────────────────────────\n");
            }
        }
    }
    
    private void saveData() {
        manager.saveToCSV("member_data.csv");
        JOptionPane.showMessageDialog(mainWindow, 
            "✅ Data saved successfully to member_data.csv");
    }
    
    public void show() {
        mainWindow.setVisible(true);
    }
}