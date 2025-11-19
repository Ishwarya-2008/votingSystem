package voting;

import java.time.LocalDate;

public class Voter extends User {
    boolean approved;
    boolean voted;
    int votedElectionId;

    public Voter(){ 
        super();
        this.approved = false;
        this.voted = false; 
        this.votedElectionId = -1; 
    }

    public Voter(int userId, String name) {
        super(userId, name);
        this.approved = false;
        this.voted = false;
        this.votedElectionId = -1;
    }

    public Voter(int userId, String name, int birthYear) {
        super(userId, name, birthYear);
        this.approved = false;
        this.voted = false;
        this.votedElectionId = -1;
    }

    public Voter(int userId, String name, String password, int birthYear) {
        super(userId, name, password, birthYear);
        this.approved = false;
        this.voted = false;
        this.votedElectionId = -1;
    }

    public Voter(int userId, String name, String password, int birthYear, boolean approved, boolean voted, int votedElectionId) {
        super(userId, name, password, birthYear);
        this.approved = approved;
        this.voted = voted;
        this.votedElectionId = votedElectionId;
    }

    public boolean checkEligibility() {
        int currentYear = LocalDate.now().getYear();
        int age = currentYear - getBirthYear();
        return age >= 18;
    }

    public boolean hasVoted(){
         return voted; 
    }

    public void setVoted(boolean v){
         this.voted = v;
    }

    public boolean isApproved(){
         return approved; 
    }

    public void setApproved(boolean a){
         this.approved = a; 
    }

    public int getVotedElectionId(){ 
        return votedElectionId; 
    }

    public void setVotedElectionId(int eid){
         this.votedElectionId = eid; 
    }

    public void displayProfile(){
        System.out.println("Voter ID : " + getUserId() + " | Name : " + getName() + " | BirthYear : " + getBirthYear()
                + " | Approved : " + approved + " | Voted : " + voted + (voted ? " | Voted Election ID: " + votedElectionId : ""));
    }

    public String toFileString() {
        return getUserId() + "," + getName() + "," + getPassword() + "," + getBirthYear() + "," + approved + "," + voted + "," + votedElectionId;
    }

    public static Voter fromFileString(String line) {
        try {
            String[] d = line.split(",");
            if (d.length < 7){
                 return null;
            }
            int id = Integer.parseInt(d[0].trim());
            String name = d[1];
            String pass = d[2];
            int by = Integer.parseInt(d[3].trim());
            boolean approved = Boolean.parseBoolean(d[4].trim());
            boolean voted = Boolean.parseBoolean(d[5].trim());
            int votedElectionId = Integer.parseInt(d[6].trim());
            return new Voter(id, name, pass, by, approved, voted, votedElectionId);
        } catch (Exception e) {
            return null;
        }
    }
}