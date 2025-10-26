import java.util.*;

// This extends your original MemberManager to add new features
public class EnhancedMemberManager extends MemberManager {
    
    // Simple bubble sort by name (A-Z)
    public List<Member> sortByName(List<Member> members) {
        List<Member> sorted = new ArrayList<>(members); // Make a copy
        
        // Bubble sort - simple but works
        for (int i = 0; i < sorted.size() - 1; i++) {
            for (int j = 0; j < sorted.size() - i - 1; j++) {
                // Compare two members' names
                String name1 = sorted.get(j).getFullName();
                String name2 = sorted.get(j + 1).getFullName();
                
                // If names are in wrong order, swap them
                if (name1.compareTo(name2) > 0) {
                    Member temp = sorted.get(j);
                    sorted.set(j, sorted.get(j + 1));
                    sorted.set(j + 1, temp);
                }
            }
        }
        return sorted;
    }
    
    // Sort by performance (high to low)
    public List<Member> sortByPerformance(List<Member> members) {
        List<Member> sorted = new ArrayList<>(members);
        
        // Selection sort - find highest performance first
        for (int i = 0; i < sorted.size() - 1; i++) {
            int maxIndex = i; // Assume current is highest
            for (int j = i + 1; j < sorted.size(); j++) {
                // If we find someone with higher performance
                if (sorted.get(j).getPerformanceRating() > sorted.get(maxIndex).getPerformanceRating()) {
                    maxIndex = j;
                }
            }
            // Swap to put highest at current position
            Member temp = sorted.get(maxIndex);
            sorted.set(maxIndex, sorted.get(i));
            sorted.set(i, temp);
        }
        return sorted;
    }
    
    // Main sort method that other classes call
    public List<Member> sortMembers(String sortType) {
        switch (sortType.toLowerCase()) {
            case "name":
                return sortByName(getAllMembers());
            case "performance":
                return sortByPerformance(getAllMembers());
            default:
                return getAllMembers(); // Return original if unknown sort type
        }
    }
    
    // Better search that can handle multiple criteria
    public List<Member> searchMembers(String name, Integer minPerformance) {
        List<Member> results = new ArrayList<>();
        
        for (Member member : getAllMembers()) {
            boolean matches = true;
            
            // Check name if provided
            if (name != null && !name.trim().isEmpty()) {
                if (!member.getFullName().toLowerCase().contains(name.toLowerCase())) {
                    matches = false;
                }
            }
            
            // Check performance if provided
            if (minPerformance != null) {
                if (member.getPerformanceRating() < minPerformance) {
                    matches = false;
                }
            }
            
            if (matches) {
                results.add(member);
            }
        }
        
        return results;
    }
}