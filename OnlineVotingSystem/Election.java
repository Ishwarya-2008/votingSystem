package voting;

import java.util.ArrayList;
import java.io.File;
import java.io.IOException;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.BufferedReader;

public class Election {
    private int electionId;
    private String title;
    private boolean open;

    public Election(int electionId, String title) {
        this.electionId = electionId;
        this.title = title;
        this.open = false;
    }

    public Election(int electionId, String title, boolean open) {
        this.electionId = electionId;
        this.title = title;
        this.open = open;
    }

    public int getElectionId(){
         return electionId; 
    }

    public String getTitle(){
         return title; 
    }

    public boolean isOpen(){
         return open; 
    }

    public void setOpen(boolean open){
         this.open = open;
    }

    public void showCandidatesForThisElection(CandidateFileManager cfm) {
        ArrayList<Candidate> all = cfm.loadAllCandidates();
        boolean any = false;
        System.out.println("\n---- Candidates for " + title + " ----");
        for (Candidate c : all) {
            if (c.getElectionId() == this.electionId) {
                c.displayCandidate();
                any = true;
            }
        }
        if (!any){
             System.out.println("No candidates registered for this election.");
        }
    }

    public void getResults(CandidateFileManager cfm) {
        ArrayList<Candidate> all = cfm.loadAllCandidates();
        Candidate winner = null;
        boolean any = false;
        System.out.println("\n===== Results for " + title + " =====");
        for (Candidate c : all) {
            if (c.getElectionId() == this.electionId) {
                any = true;
                System.out.println("Name: " + c.getName() + " | ID: " + c.getUserId() + " | Party: " + c.getPartyName() + " | Votes: " + c.getVoteCount());
                if (winner == null || c.getVoteCount() > winner.getVoteCount()){
                    winner = c;
                }
            }
        }
        if (!any) {
            System.out.println("No candidates.");
            return;
        }
        if (winner != null) {
            System.out.println("\nWinner: " + winner.getName() + " (" + winner.getPartyName() + ") with " + winner.getVoteCount() + " votes.");
        }
    }
}
