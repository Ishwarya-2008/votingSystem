package voting;

import java.io.File;
import java.io.IOException;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.util.ArrayList;

public class CandidateFileManager {
    private File dir;
    private File candidateFile;

    public CandidateFileManager() {
        dir = new File("/home/workspace/Java/OnlineVotingSystem/Details");
        if (!dir.exists()){
            dir.mkdirs();
        }

        candidateFile = new File(dir, "Candidates.txt");
        try {
            if (!candidateFile.exists()){
                candidateFile.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("CandidateFileManager init: " + e.getMessage());
        }
    }

    public void saveCandidate(Candidate c) {
        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter(candidateFile, true));
            bw.write(c.toFileString());
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("saveCandidate: " + e.getMessage());
        }
    }

    public ArrayList<Candidate> loadAllCandidates() {
        ArrayList<Candidate> list = new ArrayList<>();
        try{
            BufferedReader br = new BufferedReader(new FileReader(candidateFile));
            String line;
            while ((line = br.readLine()) != null) {
                Candidate c = Candidate.fromFileString(line);
                if (c != null){
                     list.add(c);
                }
            }
        } catch (IOException e) {
            System.out.println("loadAllCandidates: " + e.getMessage());
        }
        return list;
    }

    public void updateAllCandidates(ArrayList<Candidate> candidates) {
        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter(candidateFile));
            for (Candidate c : candidates) {
                bw.write(c.toFileString());
                bw.newLine();
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("updateAllCandidates: " + e.getMessage());
        }
    }

    public ArrayList<Candidate> getCandidatesForElection(int electionId) {
        ArrayList<Candidate> allCandidates = loadAllCandidates();
        ArrayList<Candidate> result = new ArrayList<>();
        for (Candidate c : allCandidates) {
            if (c.getElectionId() == electionId) {
                result.add(c);
            }
        }
        return result;
    }
}