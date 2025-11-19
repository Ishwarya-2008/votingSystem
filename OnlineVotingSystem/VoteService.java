package voting;

import java.util.ArrayList;

public class VoteService {

    public int generateId() {
        return (int) (System.currentTimeMillis() % 100000) + (int) (Math.random() * 900);
    }

    public int generateElectionId() {
        return (int) ((System.currentTimeMillis() / 7) % 100000) + (int) (Math.random() * 900);
    }

    public void submitVote(Voter v, Election e, int candidateId, CandidateFileManager cfm, VoterFileManager vfm) {
        if (e == null) {
            System.out.println("Invalid election.");
            return;
        }
        if (!e.isOpen()) {
            System.out.println("Election is not open!");
            return;
        }
        if (!v.checkEligibility()) {
            System.out.println("Voter is not eligible!");
            return;
        }
        if (!v.isApproved()) {
            System.out.println("Voter not approved!");
            return;
        }

        ArrayList<Candidate> allCandidates = cfm.loadAllCandidates();
        Candidate candidate = null;
        for (Candidate c : allCandidates){
            if (c.getUserId() == candidateId && c.getElectionId() == e.getElectionId()) {
                candidate = c;
                break;
            }
        }
        if (candidate == null) {
            System.out.println("Candidate not found in this election!");
            return;
        }

        ArrayList<Voter> allVoters = vfm.loadAllVoters();
        Voter storedVoter = null;
        for (Voter vv : allVoters) {
            if (vv.getUserId() == v.getUserId()) { 
                storedVoter = vv; break; 
            }
        }
        if (storedVoter == null) {
            System.out.println("Voter not registered in the system for this election.");
            return;
        }
        if (!storedVoter.isApproved()) {
            System.out.println("Your registration is not approved by admin yet.");
            return;
        }
        if (storedVoter.hasVoted() && storedVoter.getVotedElectionId() == e.getElectionId()) {
            System.out.println("You have already voted in this election.");
            return;
        }

        candidate.addVote();

        for (int i = 0; i < allCandidates.size(); i++) {
            if (allCandidates.get(i).getUserId() == candidate.getUserId() && allCandidates.get(i).getElectionId() == e.getElectionId()) {
                allCandidates.set(i, candidate);
                break;
            }
        }
        cfm.updateAllCandidates(allCandidates);

        storedVoter.setVoted(true);
        storedVoter.setVotedElectionId(e.getElectionId());

        for (int i = 0; i < allVoters.size(); i++) {
            if (allVoters.get(i).getUserId() == storedVoter.getUserId()) {
                allVoters.set(i, storedVoter);
                break;
            }
        }
        vfm.updateAllVoters(allVoters);

        System.out.println(v.getName() + " voted for " + candidate.getName() + " successfully!");
    }
}