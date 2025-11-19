package voting;

public class Admin extends User {

    public Admin() { 
        super(); 
    }

    public Admin(int userId, String name, String email, String password, int birthYear) {
        super(userId, name, email, password, birthYear);
    }

    public void startElection(Election e, ElectionFileManager efm) {
        if (e == null){
             return;
        }

        if (efm.isFinished(e.getElectionId())) {
            System.out.println("This election is already finished and cannot be started.");
            return;
        }

        if (e.isOpen()) {
            System.out.println("Election is already open.");
            return;
        }

        e.setOpen(true);
        efm.updateElectionStatus(e);
        System.out.println("Election started successfully!");
    }

    public void closeElection(Election e, ElectionFileManager efm) {
        if (e == null){
             return;
        }

        if (!e.isOpen()) {
            System.out.println("Election is already closed.");
            return;
        }
        
        e.setOpen(false);
        efm.updateElectionStatus(e);
        efm.markFinished(e.getElectionId());
        System.out.println("Election closed and finished successfully!");
    }

    public void viewElections(ElectionFileManager efm) {
        System.out.println("\nAvailable elections:");
        for (Election e : efm.loadAlElections()) {
            System.out.println(e.getElectionId() + " - " + e.getTitle() + " (" + (e.isOpen() ? "Open" : "Closed") + ")");
        }
    }
}