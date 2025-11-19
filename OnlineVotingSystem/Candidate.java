package voting;

public class Candidate extends User {
    String partyName;
    int electionId;
    int voteCount;

    public Candidate() { 
        super(); 
    }

    public Candidate(int userId, String name, String password, int birthYear, String partyName, int electionId) {
        super(userId, name, password, birthYear);
        this.partyName = partyName;
        this.electionId = electionId;
        this.voteCount = 0;
    }

    public Candidate(int userId, String name, String password, int birthYear, String partyName, int electionId, int voteCount) {
        super(userId, name, password, birthYear);
        this.partyName = partyName;
        this.electionId = electionId;
        this.voteCount = voteCount;
    }

    public String getPartyName(){
         return partyName; 
    }

    public int getElectionId(){ 
        return electionId; 
    }

    public int getVoteCount(){
         return voteCount; 
    }

    public void addVote(){
         voteCount++;
    }

    public void setPartyName(String p){
         this.partyName = p; 
    }

    public void setElectionId(int id){
         this.electionId = id; 
    }

    public void setVoteCount(int v){
         this.voteCount = v; 
    }

    public String toFileString() {
        return getUserId() + "," + getName() + "," + getPassword() + "," + getBirthYear() + "," + partyName + "," + electionId + "," + voteCount;
    }

    public static Candidate fromFileString(String line) {
        try {
            String[] d = line.split(",");
            if (d.length < 7){
                 return null;
            }
            int id = Integer.parseInt(d[0].trim());
            String name = d[1];
            String pass = d[2];
            int by = Integer.parseInt(d[3].trim());
            String party = d[4];
            int eid = Integer.parseInt(d[5].trim());
            int votes = Integer.parseInt(d[6].trim());
            return new Candidate(id, name, pass, by, party, eid, votes);
        } catch (Exception e) {
            return null;
        }
    }

    public void displayCandidate() {
        System.out.println("Candidate ID : " + getUserId() + " | Name : " + getName() + " | Party : " + partyName + " | Votes : " + voteCount + " | Election ID: " + electionId);
    }
}