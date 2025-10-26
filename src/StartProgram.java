// This file decides which interface to show
import javax.swing.*; // This lets us create windows and buttons

public class StartProgram {
    public static void main(String[] args) {
        // Show a window asking which interface to use
        String[] choices = {"🎯 Visual Interface (Easy)", "📟 Text Interface"};
        
        int answer = JOptionPane.showOptionDialog(
            null, // Center on screen
            "Choose how you want to use the Gym System:\n\n" +
            "• Visual Interface: Click buttons and use forms\n" +
            "• Text Interface: Type commands (original version)", 
            "🏋️ Gym Management System", // Window title
            JOptionPane.DEFAULT_OPTION, // Button type
            JOptionPane.QUESTION_MESSAGE, // Message type
            null, // No custom icon
            choices, // Our two choices
            choices[0] // Default selection
        );
        
        // Check what user chose
        if (answer == 0) {
            // User chose Visual Interface
            System.out.println("Starting Visual Interface...");
            new SimpleGymGUI().show();
        } else if (answer == 1) {
            // User chose Text Interface
            System.out.println("Starting Text Interface...");
            // Run the original group project
            Main.main(args);
        } else {
            // User closed the window
            System.out.println("Program closed.");
        }
    }
}