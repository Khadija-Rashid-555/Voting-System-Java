import java.io.*;
import java.util.*;

// ===================== ABSTRACT USER =====================
abstract class User {
    private String id;
    private String name;
    private String password;

    public User(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public boolean login(String id, String password) {
        return this.id.equals(id) && this.password.equals(password);
    }

    public abstract void displayInfo();
}

// ===================== ADMIN =====================
class Admin extends User {
    public Admin(String id, String name, String password) {
        super(id, name, password);
    }

    public void addCandidate(Election election, int id, String name, String party) {
        election.addCandidate(new Candidate(id, name, party, 0)); // 0 votes initially
        System.out.println("✓ Candidate added: " + name + " (" + party + ")");
    }

    // NEW METHOD: Delete Candidate
    public void deleteCandidate(Election election, int id) {
        if (election.removeCandidateById(id)) {
            System.out.println("✓ Candidate with ID " + id + " has been removed from the system.");
        } else {
            System.out.println("✗ Candidate ID not found.");
        }
    }

    public void viewResults(Election election) {
        election.announceResult();
    }

    @Override
    public void displayInfo() {
        System.out.println("Admin: " + getName() + " (ID: " + getId() + ")");
    }
}

// ===================== STAFF =====================
class Staff extends User {
    public Staff(String id, String name, String password) {
        super(id, name, password);
    }

    public void viewSystemInfo(Election election) {
        System.out.println("\n--- SYSTEM INFORMATION ---");
        System.out.println("Total Candidates: " + election.getCandidates().size());
        System.out.println("Total Votes Cast: " + election.getTotalVotes());
        System.out.println("--------------------------\n");
    }

    public void viewCandidates(Election election) {
        System.out.println("\n--- CANDIDATES LIST ---");
        election.displayCandidates();
    }

    @Override
    public void displayInfo() {
        System.out.println("Staff: " + getName() + " (ID: " + getId() + ")");
    }
}

// ===================== VOTER =====================
class Voter extends User {
    private String cnic;
    private int age;

    public Voter(String name, String cnic, int age) {
        super(cnic, name, ""); 
        this.cnic = cnic;
        this.age = age;
    }

    public int getAge() { return age; }
    public String getCnic() { return cnic; }

    @Override
    public void displayInfo() {
        System.out.println("CNIC: " + cnic + " | Age: " + age);
    }
}

// ===================== CANDIDATE =====================
class Candidate {
    private int candidateId;
    private String candidateName;
    private String party;
    private int voteCount;

    public Candidate(int candidateId, String candidateName, String party, int voteCount) {
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.party = party;
        this.voteCount = voteCount;
    }

    public int getCandidateId() { return candidateId; }
    public String getCandidateName() { return candidateName; }
    public String getParty() { return party; }
    public int getVoteCount() { return voteCount; }
    
    public void addVote() { voteCount++; }
}

// ===================== INTERFACES =====================
interface IVoting {
    void castVote(Voter voter, Candidate candidate) throws InvalidVoteException;
}

interface IAuthentication {
    boolean authenticate(User user, String id, String password);
}

// ===================== AUTHENTICATION =====================
class Authentication implements IAuthentication {
    @Override
    public boolean authenticate(User user, String id, String password) {
        return user.login(id, password);
    }
}

// ===================== EXCEPTIONS =====================
class InvalidVoteException extends Exception {
    public InvalidVoteException(String message) {
        super(message);
    }
}

// ===================== REPOSITORY =====================
class Repository<T> {
    private List<T> items = new ArrayList<>();

    public void add(T item) {
         items.add(item); 
        }
    public List<T> getAll() { 
        return items; }
    public int size() { 
        return items.size();
     }
    public void remove(T item) {
         items.remove(item); 
        }
}

// ===================== ELECTION =====================
class Election implements IVoting {

    private Repository<Candidate> candidates = new Repository<>();
    private Set<String> votedCnics = new HashSet<>();

    public void addCandidate(Candidate c) {
        candidates.add(c);
    }


    public boolean removeCandidateById(int id) {
        Candidate c = getCandidateById(id);
        if (c != null) {
            candidates.remove(c);
            return true;
        }
        return false;
    }

    public Candidate getCandidateById(int id) {
        for (Candidate c : candidates.getAll()) {
            if (c.getCandidateId() == id) return c;
        }
        return null;
    }

    public boolean isCnicUsed(String cnic) {
        return votedCnics.contains(cnic);
    }

    public void restoreVotedCnic(String cnic) {
        votedCnics.add(cnic);
    }
    
    public Set<String> getVotedCnics() {
        return votedCnics;
    }

    @Override
    public void castVote(Voter voter, Candidate candidate) throws InvalidVoteException {
        if (votedCnics.contains(voter.getCnic()))
            throw new InvalidVoteException("Security Alert: This CNIC (" + voter.getCnic() + ") has already voted!");

        if (candidate == null)
            throw new InvalidVoteException("Invalid candidate selected.");

        if (voter.getAge() < 18)
            throw new InvalidVoteException("You must be 18 or older to vote.");

        candidate.addVote();
        votedCnics.add(voter.getCnic());
    }

    public void displayCandidates() {
        if (candidates.size() == 0) {
            System.out.println("No candidates available.");
            return;
        }
        System.out.println("\n========== CANDIDATES LIST ==========");
        for (Candidate c : candidates.getAll()) {
            System.out.println("ID: " + c.getCandidateId() + " | Name: " + c.getCandidateName() + " | Party: " + c.getParty());
        }
        System.out.println("=====================================\n");
    }

    public void announceResult() {
        System.out.println("\n========== ELECTION RESULTS ==========");
        int totalVotes = votedCnics.size();
        System.out.println("Total Votes Cast: " + totalVotes);
        System.out.println("--------------------------------------");

        Candidate winner = null;
        int maxVotes = -1;

        for (Candidate c : candidates.getAll()) {
            double percentage = totalVotes > 0 ? (c.getVoteCount() * 100.0 / totalVotes) : 0;
            System.out.printf("%s (%s): %d votes (%.2f%%)\n", c.getCandidateName(), c.getParty(), c.getVoteCount(), percentage);
            
            if (c.getVoteCount() > maxVotes) {
                maxVotes = c.getVoteCount();
                winner = c;
            }
        }
        System.out.println("--------------------------------------");
        if (winner != null && maxVotes > 0) {
            System.out.println("🏆 WINNER: " + winner.getCandidateName() + " (" + winner.getParty() + ")");
        } else {
            System.out.println("No votes cast yet!");
        }
        System.out.println("======================================\n");
    }

    public Repository<Candidate> getCandidates() { return candidates; }
    public int getTotalVotes() { return votedCnics.size(); }
}

// ===================== FILE HANDLER =====================
class FileHandler {

    private static final String CANDIDATE_FILE = "candidates.txt";
    private static final String RECORD_FILE = "records.txt";

    public static void saveData(Election election) {
        try {
            FileWriter fw = new FileWriter(CANDIDATE_FILE);
            for (Candidate c : election.getCandidates().getAll()) {
                fw.write(c.getCandidateId() + "," + c.getCandidateName() + "," + c.getParty() + "," + c.getVoteCount() + "\n");
            }
            fw.close();

            FileWriter fw2 = new FileWriter(RECORD_FILE);
            for (String cnic : election.getVotedCnics()) {
                fw2.write(cnic + "\n");
            }
            fw2.close();

            System.out.println("✓ System Data Saved Successfully.");

        } catch (IOException e) {
            System.out.println("✗ Error Saving Data: " + e.getMessage());
        }
    }

    public static void loadData(Election election) {
        File cFile = new File(CANDIDATE_FILE);
        File rFile = new File(RECORD_FILE);

        if (cFile.exists()) {
            try (Scanner sc = new Scanner(cFile)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine();
                    String[] parts = line.split(",");
                    if (parts.length == 4) {
                        int id = Integer.parseInt(parts[0]);
                        String name = parts[1];
                        String party = parts[2];
                        int votes = Integer.parseInt(parts[3]);
                        election.addCandidate(new Candidate(id, name, party, votes));
                    }
                }
                System.out.println("✓ Previous Candidates Loaded.");
            } catch (Exception e) {
                System.out.println("! Warning: Could not load candidates.");
            }
        }

        if (rFile.exists()) {
            try (Scanner sc = new Scanner(rFile)) {
                while (sc.hasNextLine()) {
                    String cnic = sc.nextLine();
                    if (!cnic.trim().isEmpty()) {
                        election.restoreVotedCnic(cnic);
                    }
                }
                System.out.println("✓ Previous Voting Records Loaded.");
            } catch (Exception e) {
                System.out.println("! Warning: Could not load records.");
            }
        }
    }
}

// ===================== INPUT UTILITY =====================
class InputHandler {
    private Scanner scanner;
    public InputHandler(Scanner scanner) { this.scanner = scanner; }

    public int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = scanner.nextInt();
                scanner.nextLine(); 
                return value;
            } catch (InputMismatchException e) {
                System.out.println("✗ Invalid input! Enter a number.");
                scanner.nextLine(); 
            }
        }
    }

    public String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}

// ===================== MAIN CLASS =====================
public class VotingSystem {

    static Election election = new Election();
    static Authentication auth = new Authentication();
    static List<Admin> adminList = new ArrayList<>();
    static Staff staffUser = new Staff("333", "Staff Member", "staff123");

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        InputHandler input = new InputHandler(sc);

        adminList.add(new Admin("111", "Farhan", "farhan123"));
        adminList.add(new Admin("222", "Khadija", "khadija123"));

        System.out.println("=========================================");
        System.out.println("   WELCOME TO E-VOTING SYSTEM");
        System.out.println("=========================================");

        System.out.println(">> Loading System Data...");
        FileHandler.loadData(election);
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Open Admin Panel");
            System.out.println("2. Open Staff Panel");
            System.out.println("3. Cast Vote");
            System.out.println("4. Show Results");
            System.out.println("0. Exit (Save & Close)");
            System.out.println("===============================");
            
            int choice = input.getIntInput("Enter your choice: ");

            switch (choice) {
                case 1: handleAdminPanel(input); break;
                case 2: handleStaffPanel(input); break;
                case 3: handleVotingProcess(input); break;
                case 4: handleResultView(input); break;
                case 0:
                    running = false;
                    System.out.println(">> Saving Data...");
                    FileHandler.saveData(election);
                    System.out.println("Exiting System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
        sc.close();
    }

    private static Admin authenticateAdmin(InputHandler input) {
        System.out.println("\n--- ADMIN LOGIN ---");
        String id = input.getStringInput("Enter Admin ID: ");
        String pass = input.getStringInput("Enter Admin Password: ");

        for (Admin a : adminList) {
            if (auth.authenticate(a, id, pass)) {
                System.out.println("✓ Welcome, " + a.getName() + "!");
                return a;
            }
        }
        System.out.println("✗ Invalid Credentials.");
        return null;
    }

    private static void handleAdminPanel(InputHandler input) {
        Admin currentAdmin = authenticateAdmin(input);
        if (currentAdmin == null) return;

        boolean inAdmin = true;
        while (inAdmin) {
            System.out.println("\n>> ADMIN MENU (" + currentAdmin.getName() + ")");
            System.out.println("1. Add Candidate");
            System.out.println("2. View Candidates");
            System.out.println("3. Delete Candidate");
            System.out.println("4. Back to Main Menu");

            int subChoice = input.getIntInput("Select Option: ");

            switch (subChoice) {
                case 1:
                    int cId = input.getIntInput("Enter Candidate ID: ");
                    String cName = input.getStringInput("Enter Candidate Name: ");
                    String cParty = input.getStringInput("Enter Party Name: ");
                    currentAdmin.addCandidate(election, cId, cName, cParty);
                    break;
                case 2:
                    election.displayCandidates();
                    break;
                case 3:
                    int delId = input.getIntInput("Enter Candidate ID to delete: ");
                    currentAdmin.deleteCandidate(election, delId);
                    break;
                case 4:
                    inAdmin = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void handleStaffPanel(InputHandler input) {
        System.out.println("\n--- STAFF LOGIN ---");
        System.out.println("(Hint -> ID: 333 | Password: staff123)");
        String id = input.getStringInput("Enter Staff ID: ");
        String pass = input.getStringInput("Enter Staff Password: ");

        if (!auth.authenticate(staffUser, id, pass)) {
            System.out.println("✗ Access Denied.");
            return;
        }

        boolean inStaff = true;
        while (inStaff) {
            System.out.println("\n>> STAFF MENU");
            System.out.println("1. View System Info");
            System.out.println("2. View Candidates");
            System.out.println("3. Back to Main Menu");

            int subChoice = input.getIntInput("Select Option: ");
            switch (subChoice) {
                case 1: staffUser.viewSystemInfo(election); break;
                case 2: staffUser.viewCandidates(election); break;
                case 3: inStaff = false; break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void handleVotingProcess(InputHandler input) {
        System.out.println("\n--- VOTING BOOTH ---");
        String cnic = input.getStringInput("Enter your CNIC: ");
        
        if (election.isCnicUsed(cnic)) {
            System.out.println("⛔ ACCESS DENIED: This CNIC (" + cnic + ") has already voted.");
            return;
        }

        String name = input.getStringInput("Enter your Name: ");
        int age = input.getIntInput("Enter your Age: ");
        Voter currentVoter = new Voter(name, cnic, age);

        try {
            election.displayCandidates();
            int voteChoice = input.getIntInput("Enter Candidate ID to vote: ");
            Candidate selected = election.getCandidateById(voteChoice);
            election.castVote(currentVoter, selected);
            System.out.println("✓ Your vote has been cast successfully!");
        } 
        catch (InvalidVoteException e) {
            System.out.println("✗ " + e.getMessage());
        }
    }

    private static void handleResultView(InputHandler input) {
        System.out.println("\n>> Security Check: Only Admin can view results.");
        Admin admin = authenticateAdmin(input);
        if (admin != null) {
            admin.viewResults(election);
        }
    }
}