package voting;

import java.io.File;
import java.io.IOException;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.BufferedReader;

import java.util.ArrayList;

public class VoterFileManager {
    private File dir;
    private File voterFile;

    public VoterFileManager() {
        dir = new File("/home/workspace/Java/OnlineVotingSystem/Details");
        if (!dir.exists()){
             dir.mkdirs();
        }

        voterFile = new File(dir, "Voters.txt");
        try {
            if (!voterFile.exists()){
                 voterFile.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("VoterFileManager init: " + e.getMessage());
        }
    }

    public void saveVoter(Voter v) {
        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter(voterFile, true));
            bw.write(v.toFileString());
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("saveVoter: " + e.getMessage());
        }
    }

    public ArrayList<Voter> loadAllVoters() {
        ArrayList<Voter> list = new ArrayList<>();
        try{
            BufferedReader br = new BufferedReader(new FileReader(voterFile));
            String line;
            while ((line = br.readLine()) != null) {
                Voter v = Voter.fromFileString(line);
                if (v != null){
                    list.add(v);
                }
            }
        } catch (IOException e) {
            System.out.println("loadAllVoters: " + e.getMessage());
        }
        return list;
    }

    public void updateAllVoters(ArrayList<Voter> voters) {
        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter(voterFile));
            for (Voter v : voters) {
                bw.write(v.toFileString());
                bw.newLine();
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("updateAllVoters: " + e.getMessage());
        }
    }
}