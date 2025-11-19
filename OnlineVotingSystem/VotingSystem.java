package voting;

import java.util.Scanner;
import java.time.LocalDate;
import java.util.ArrayList;
import java.io.File;
import java.io.IOException;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.BufferedReader;

public class VotingSystem {

    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String BLUE = "\u001B[34m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String MAGENTA = "\u001B[35m";

    public static final String TOP_BORDER = BLUE + "┌───────────────────────────────────────────────┐";
    public static final String BOTTOM_BORDER = BLUE + "└───────────────────────────────────────────────┘";

    static int getValidInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println(RED + "Invalid number. Please enter digits only." + RESET);
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        AdminFileManager adminManager = new AdminFileManager();
        ElectionFileManager electionManager = new ElectionFileManager();
        CandidateFileManager candidateFM = new CandidateFileManager();
        VoterFileManager voterFM = new VoterFileManager();
        LoginFileManager loginManager = new LoginFileManager();
        VoteService service = new VoteService();

        new File("/home/workspace/Java/OnlineVotingSystem/Details").mkdirs();

        Admin admin = adminManager.loadAdmin();
        if (admin == null) {
            System.out.println(RED + "No Admin Found...! Create an admin account now." + RESET);
            try {
                int adID = service.generateId();
                System.out.println(BLUE + "Admin ID : " + adID + RESET);
                System.out.print(BLUE + "Enter Admin Name : " + RESET);
                String adName = sc.nextLine();
                System.out.print(BLUE + "Enter Email : " + RESET);
                String adEmail = sc.nextLine();
                System.out.print(BLUE + "Enter Password : " + RESET);
                String adPass = sc.nextLine();
                System.out.print(BLUE + "Enter Birth Year : " + RESET);
                int adBirth = getValidInt(sc, "Birth Year: ");

                admin = new Admin(adID, adName, adEmail, adPass, adBirth);
                adminManager.saveAdmin(admin);
                System.out.println(GREEN + "Admin Registered Successfully...!" + RESET);
            } catch (Exception e) {
                System.out.println(RED + "Invalid input. Admin not created. " + e.getMessage() + RESET);
            }
        }

        System.out.println(
                GREEN + "╔═══════════════════════════════════════════════╗"
                        + "\n         Welcome to ZS Online Voting System  "
                        + "\n╚═══════════════════════════════════════════════╝" + RESET);

        boolean running = true;
        while (running) {
            System.out.println(TOP_BORDER + CYAN
                    + "\n      1. Admin Login\n      2. Voter Panel\n      3. New User SignUp\n      4. Exit \n"
                    + BOTTOM_BORDER + RESET);
            int mainChoice = getValidInt(sc,"\nEnter choice: ");

            switch (mainChoice) {
                case 1:
                    System.out.print("Enter Admin ID: ");
                    int adminId = getValidInt(sc, "");
                    System.out.print("Enter Admin Password: ");
                    String adminPwd = sc.nextLine();
                    if (!adminManager.verifyAdmin(adminId, adminPwd)) {
                        System.out.println(RED+"Invalid Admin details.");
                        break;
                    }
                    System.out.println(GREEN+"Admin Login Successful.");
                    handleAdminMenu(sc, adminManager, electionManager, candidateFM, voterFM, loginManager, service,adminId);
                    break;

                case 2:
                    handleVoterPanel(sc, electionManager, candidateFM, voterFM, loginManager, service);
                    break;

                case 3:
                    System.out.println("---- Voter Registration ----");
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Enter Email: ");
                    String email = sc.nextLine().trim();
                    int birth = getValidInt(sc, "Enter Birth Year: ");
                    System.out.print("Enter Password: ");
                    String pwd = sc.nextLine();

                    if (LocalDate.now().getYear() - birth < 18) {
                        System.out.println("You must be at least 18 to register.");
                        break;
                    }

                    if (loginManager.existsLoginOrPending(name, pwd)) {
                        System.out.println("This name/password is already used. Choose different credentials.");
                        break;
                    }

                    loginManager.savePendingVoter(name, pwd, birth);
                    // System.out.println("Registration submitted. Wait for admin approval.");
                    break;

                case 4:
                    System.out.println(GREEN+"!.......... Thank you for visiting Online Voting System...........!");
                    running = false;
                    break;

                default:
                    System.out.println(RED+"Invalid option.");
            }
        }

        sc.close();
    }

    public static void handleAdminMenu(Scanner sc, AdminFileManager adminManager, ElectionFileManager electionManager,CandidateFileManager candidateFM, VoterFileManager voterFM, LoginFileManager loginManager,VoteService service, int adminId) {
        Admin admin = adminManager.loadAdmin();
        boolean exit = false;
        while (!exit) {
            System.out.println(CYAN
                    + "\n╭───────────────────────────────────────╮\n              Admin Menu              \n╰───────────────────────────────────────╯ "+RESET);
            System.out.println("\n    1. View Pending Users");
            System.out.println("    2. Approve Users");
            System.out.println("    3. Create Election");
            System.out.println("    4. Start Election");
            System.out.println("    5. End Election");
            System.out.println("    6. Add Candidate");
            System.out.println("    7. Update (Election/Voter/Candidate)");
            System.out.println("    8. View Elections");
            System.out.println("    9. View Results");
            System.out.println("   10. Back");
            
            int ch = getValidInt(sc, "\nEnter choice: ");

            switch (ch) {
                case 1:
                    ArrayList<Voter> pending = loginManager.loadPendingVoters();
                    if (pending.isEmpty()) {
                        System.out.println(RED + "No pending registrations." + RESET);
                    } else {
                        System.out.println(WHITE + "Pending registrations:");
                        int idx = 1;
                        for (Voter p : pending) {
                            System.out.println(idx + ". Name: " + p.getName() + " | BirthYear: " + p.getBirthYear());
                            idx++;
                        }
                    }
                    break;

                case 2:
                    ArrayList<Voter> pendingList = loginManager.loadPendingVoters();
                    if (pendingList.isEmpty()) {
                        System.out.println(RED + "No pending registrations." + RESET);
                        break;
                    }
                    System.out.println(WHITE + "Pending registrations:");
                    int i = 1;
                    for (Voter p : pendingList) {
                        System.out.println(i + ". " + p.getName() + " | " + p.getBirthYear());
                        i++;
                    }
                    int sel = getValidInt(sc,"Enter index to approve : " + RESET);
                    if (sel == 0) {
                        for (Voter p : pendingList) {
                            int newId = service.generateId();
                            Voter approved = loginManager.approvePendingVoter(newId, p.getName(), p.getPassword(),p.getBirthYear());
                            if (approved != null) {
                                voterFM.saveVoter(approved);
                                loginManager.saveLogins(approved);
                                System.out.println(GREEN + "Approved: " + approved.getName() + " | Assigned Voter ID: V"+ approved.getUserId() + RESET);
                            }
                        }
                    } else {
                        if (sel < 1 || sel > pendingList.size()) {
                            System.out.println(RED + "Invalid index." + RESET);
                            break;
                        }
                        Voter pick = pendingList.get(sel - 1);
                        int newId = service.generateId();
                        Voter approved = loginManager.approvePendingVoter(newId, pick.getName(), pick.getPassword(),pick.getBirthYear());
                        if (approved != null) {
                            voterFM.saveVoter(approved);
                            loginManager.saveLogins(approved);
                            System.out.println(GREEN + "Approved: " + approved.getName() + " | Assigned Voter ID: V"+approved.getUserId() + RESET);
                        } else {
                            System.out.println(RED + "Approval failed." + RESET);
                        }
                    }
                    break;

                case 3:
                    int eid = service.generateElectionId();
                    System.out.print("Enter Election Title: " + RESET);
                    String eTitle = sc.nextLine();
                    if (electionManager.verifyElection(eid, eTitle)) {
                        System.out.println(BLUE + "Election already exists." + RESET);
                        break;
                    }
                    Election e = new Election(eid, eTitle);
                    electionManager.saveElection(e);
                    System.out.println(GREEN + "Election created." + CYAN + "\nID: " + e.getElectionId());
                    break;

                case 4:
                    ArrayList<Election> closed = electionManager.getClosedElections();
                    if (closed.isEmpty()) {
                        System.out.println(RED + "No CLOSED elections available to start." + RESET);
                        break;
                    }
                    System.out.println(WHITE + "Closed elections:" + RESET);
                    for (Election ex : closed) {
                        System.out.println(ex.getElectionId() + " - " + ex.getTitle());
                    }
                    int sid = getValidInt(sc,"Enter election ID to START: " + RESET);
                    Election se = electionManager.getElectionById(closed, sid);
                    if (se == null) {
                        System.out.println(RED + "Invalid election id." + RESET);
                        break;
                    }
                    admin.startElection(se, electionManager);
                    break;

                case 5:
                    ArrayList<Election> openNow = electionManager.getOpenElections();
                    if (openNow.isEmpty()) {
                        System.out.println(RED + "No OPEN elections to close." + RESET);
                        break;
                    }
                    System.out.println(WHITE + "Open elections:" + RESET);
                    for (Election ex : openNow) {
                        System.out.println(ex.getElectionId() + " - " + ex.getTitle());
                    }
                    int cid = getValidInt(sc,"Enter election ID to CLOSE: ");
                    Election ce = electionManager.getElectionById(openNow, cid);
                    if (ce == null) {
                        System.out.println(RED + "Invalid election id." + RESET);
                        break;
                    }
                    admin.closeElection(ce, electionManager);
                    break;

                case 6:
                    ArrayList<Election> openE = electionManager.getOpenElections();

                    if (openE.isEmpty()) {
                        System.out.println(RED + "No open elections to add candidate." + RESET);
                        break;
                    }
                    System.out.println(WHITE + "Open elections:" + RESET);
                    for (Election ex : openE) {
                        System.out.println(ex.getElectionId() + " - " + ex.getTitle());
                    }
                    int addE = getValidInt(sc,"Enter Election ID to add candidate to: " + RESET);
                    Election tgt = electionManager.getElectionById(openE, addE);
                    if (tgt == null) {
                        System.out.println(RED + "Invalid or closed election." + RESET);
                        break;
                    }
                    int candId = service.generateId();
                    System.out.print("Enter Candidate Name: ");
                    String candName = sc.nextLine();
                    System.out.print("Enter Candidate Password: ");
                    String candPass = sc.nextLine();
                    int candBirth = getValidInt(sc, "Enter Candidate Birth Year: ");
                    if (LocalDate.now().getYear() - candBirth < 25) {
                        System.out.println(RED + "Candidate must be 25+");
                        break;
                    }
                    System.out.print("Enter Party Name: ");
                    String party = sc.nextLine();

                    boolean duplicateFound = false;
                    ArrayList<Candidate> allCand = candidateFM.loadAllCandidates();

                    for (Candidate c : allCand) {
                        if (c.getName().equalsIgnoreCase(candName) && c.getPassword().equals(candPass)) {
                            duplicateFound = true;
                            break;
                        }
                    }
                    if (loginManager.existsLoginOrPending(candName, candPass) || duplicateFound) {
                        System.out.println(RED + "Name/password already used. Cannot add candidate.");
                        break;
                    }

                    Candidate cand = new Candidate(candId, candName, candPass, candBirth, party, addE);
                    candidateFM.saveCandidate(cand);
                    System.out.println(GREEN + "Candidate added with ID: C" + cand.getUserId());
                    break;

                case 7:
                    System.out.println(
                              "\n==========Update Menu==========\n1.Update Election Title\n2.Update Voter\n3.Update Candidate\n4.Back"
                                    + RESET);
                    int upd = getValidInt(sc,  "\nEnter choice: ");
                    if (upd == 1) {
                        ArrayList<Election> allE = electionManager.loadAlElections();

                        for (Election ex : allE) {
                            System.out.println(ex.getElectionId() + " - " + ex.getTitle());
                        }

                        int uid = getValidInt(sc,  "Enter election id to update title: ");
                        Election ue = electionManager.getElectionById(allE, uid);

                        if (ue == null) {
                            System.out.println(RED + "Invalid election id.");
                            break;
                        }

                        if (ue.isOpen()) {
                            System.out.println(RED + "Cannot rename an election that has started.");
                            break;
                        }

                        System.out.print("Enter new title: ");
                        String newTitle = sc.nextLine();

                        try {
                            File ef = new File("/home/workspace/Java/OnlineVotingSystem/Details",
                                    "ElectionDetails.txt");
                            ArrayList<String> lines = new ArrayList<>();
                            try (Scanner fscan = new Scanner(ef)) {
                                while (fscan.hasNextLine()) {
                                    lines.add(fscan.nextLine());
                                }
                            }
                            try (BufferedWriter bw = new BufferedWriter(new FileWriter(ef))) {
                                for (String ln : lines) {
                                    String[] parts = ln.split(",");
                                    if (parts.length >= 1) {
                                        int id = Integer.parseInt(parts[0].trim());
                                        if (id == uid) {
                                            String status = (parts.length >= 3) ? parts[2] : "false";
                                            bw.write(uid + "," + newTitle + "," + status);
                                            bw.newLine();
                                            continue;
                                        }
                                    }
                                    bw.write(ln);
                                    bw.newLine();
                                }
                            }
                            System.out.println(GREEN + "Election title updated.");
                        } catch (Exception ex) {
                            System.out.println(RED + "Failed to update election title: " + ex.getMessage());
                        }
                    } else if (upd == 2) {
                        int uid = getValidInt(sc,"Enter Voter ID to update: ");
                        ArrayList<Voter> voters = voterFM.loadAllVoters();
                        boolean found = false;
                        for (int i1 = 0; i1 < voters.size(); i1++) {
                            if (voters.get(i1).getUserId() == uid) {
                                System.out.print("Enter new name: ");
                                String nn = sc.nextLine();
                                System.out.print("Enter new password: ");
                                String pp = sc.nextLine();
                                Voter old = voters.get(i1);
                                Voter updated = new Voter(old.getUserId(), nn, pp, old.getBirthYear(), old.isApproved(),
                                        old.hasVoted(), old.getVotedElectionId());
                                voters.set(i1, updated);
                                found = true;
                                break;
                            }
                        }
                        if (found) {
                            voterFM.updateAllVoters(voters);
                            System.out.println(GREEN + "Voter updated.");
                        } else {
                            System.out.println(RED + "Voter not found.");
                        }

                    } else if (upd == 3) {
                        cid = getValidInt(sc, "Enter Candidate ID to update: ");
                        ArrayList<Candidate> candidates = candidateFM.loadAllCandidates();
                        boolean found = false;
                        for (int i2 = 0; i2 < candidates.size(); i2++) {
                            if (candidates.get(i2).getUserId() == cid) {
                                System.out.print("Enter new name: ");
                                String nn = sc.nextLine();
                                System.out.print("Enter new password: ");
                                String pp = sc.nextLine();
                                Candidate old = candidates.get(i2);
                                Candidate updated = new Candidate(old.getUserId(), nn, pp, old.getBirthYear(),
                                        old.getPartyName(), old.getElectionId(), old.getVoteCount());
                                candidates.set(i2, updated);
                                found = true;
                                break;
                            }
                        }
                        if (found) {
                            candidateFM.updateAllCandidates(candidates);
                            System.out.println(GREEN + "Candidate updated.");
                        } else {
                            System.out.println(RED + "Candidate not found.");
                        }
                    }
                    break;

                case 8:
                    admin.viewElections(electionManager);
                    break;

                case 9:
                    ArrayList<Election> elections = electionManager.loadAlElections();
                    if (elections.isEmpty()) {
                        System.out.println("No elections found.");
                        break;
                    }

                    System.out.println("\n=== Elections List ===");
                    int x = 1;
                    for (Election ele : elections) {
                        System.out.println(x + ". " + ele.getTitle() + " (ID: " + ele.getElectionId() + ")");
                        x++;
                    }

                    int idx = getValidInt(sc, "Select election index to view result: ");

                    if (idx < 1 || idx > elections.size()) {
                        System.out.println(RED+"Invalid index!");
                        break;
                    }

                    Election chosen = elections.get(idx - 1);
                    chosen.getResults(candidateFM);
                    break;

                case 10:
                    exit = true;
                    System.out.println("\n");
                    break;

                default:
                    System.out.println(RED + "Invalid choice.");
            }
        }
    }

    public static void handleVoterPanel(Scanner sc, ElectionFileManager electionManager,
            CandidateFileManager candidateFM, VoterFileManager voterFM, LoginFileManager loginManager,
            VoteService service) {

        System.out.println(BLUE + "\nVoter Panel:\n1. Sign In\n2. Back");
        int vChoice = getValidInt(sc,"Enter choice: ");
        if (vChoice != 1)
            return;

        System.out.print("Enter Name: ");
        String voterName = sc.nextLine().trim();
        int voterBirth = getValidInt(sc, "Enter Birth Year: ");
        System.out.print("Enter Password: ");
        String voterPassword = sc.nextLine();

        Voter loggedVoter = loginManager.validateLoginByDetails(voterName, voterBirth, voterPassword, voterFM);
        if (loggedVoter == null) {
            System.out.println(
                    RED + "Voter not found. Please Sign Up or wait for Admin approval if you already registered.");
            return;
        }
        if (!loggedVoter.isApproved()) {
            System.out.println(RED + "Your registration is not approved yet by Admin.");
            return;
        }
        System.out.println(GREEN + "Voter Login Successful...! Your Voter ID: V" + loggedVoter.getUserId());

        boolean voterExit = false;
        while (!voterExit) {
            System.out.println(
                    MAGENTA + "\n============ Voter Menu ============ " +
                            CYAN
                            + "\n1.View Open Elections \n2.View Candidates (for an election) \n3.Cast Vote \n4.View Voter Profile \n5.Back");
            int voterChoice = getValidInt(sc,"Enter choice: ");

            switch (voterChoice) {
                case 1:
                    ArrayList<Election> openElections = electionManager.getOpenElections();
                    if (openElections.isEmpty()) {
                        System.out.println(RED + "No open elections right now. Try later.");
                        break;
                    }
                    System.out.println(WHITE + "Open elections:");
                    for (Election e : openElections) {
                        System.out.println(e.getElectionId() + " - " + e.getTitle());
                    }
                    break;

                case 2:
                    openElections = electionManager.getOpenElections();
                    if (openElections.isEmpty()) {
                        System.out.println(RED + "No open elections right now. Try later.");
                        break;
                    }
                    System.out.println(WHITE + "Open elections:");
                    for (Election e : openElections) {
                        System.out.println(e.getElectionId() + " - " + e.getTitle());
                    }
                    int showEid = getValidInt(sc,"Enter Election ID to view candidates: ");
                    Election showEl = electionManager.getElectionById(openElections, showEid);
                    if (showEl == null) {
                        System.out.println(RED + "Invalid or closed election.");
                        break;
                    }

                    ArrayList<Candidate> candidates = candidateFM.getCandidatesForElection(showEid);
                    if (candidates.isEmpty()) {
                        System.out.println(RED + "No candidates registered for this election.");
                    } else {
                        System.out.println("---- Candidates for " + showEl.getTitle() + " ----");
                        for (Candidate c : candidates) {
                            System.out.println(c.getUserId() + " - " + c.getName() + " (" + c.getPartyName() + ")");
                        }
                    }
                    break;

                case 3:
                    openElections = electionManager.getOpenElections();
                    if (openElections.isEmpty()) {
                        System.out.println(RED + "No open elections right now. Try later.");
                        break;
                    }
                    System.out.println(WHITE + "Open elections:");
                    for (Election e : openElections) {
                        System.out.println(e.getElectionId() + " - " + e.getTitle());
                    }
                    int voteEid = getValidInt(sc,"Enter Election ID to vote in: ");
                    Election voteEl = electionManager.getElectionById(openElections, voteEid);
                    if (voteEl == null) {
                        System.out.println(RED + "Invalid Election ID or election not open!");
                        break;
                    }

                    candidates = candidateFM.getCandidatesForElection(voteEid);
                    if (candidates.isEmpty()) {
                        System.out.println(RED + "No candidates available for this election. Voting not allowed.");
                        break;
                    }

                    System.out.println("---- Candidates for " + voteEl.getTitle() + " ----");
                    for (Candidate c : candidates) {
                        System.out.println(c.getUserId() + " - " + c.getName() + " (" + c.getPartyName() + ")");
                    }

                    int candidateId = getValidInt(sc,"Enter Candidate ID to vote: ");
                    service.submitVote(loggedVoter, voteEl, candidateId, candidateFM, voterFM);
                    break;

                case 4:
                    loggedVoter.displayProfile();
                    break;

                case 5:
                    System.out.println(GREEN + "Logging out...");
                    voterExit = true;
                    break;

                default:
                    System.out.println(RED + "Invalid choice." + RESET);
            }
        }
    }
}