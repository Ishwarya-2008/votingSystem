package voting;

import java.util.ArrayList;
import java.io.File;
import java.io.IOException;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.BufferedReader;

public class ElectionFileManager {
    File dir;
    File electionFile;
    File finishedFile;

    public ElectionFileManager() {
        dir = new File("/home/workspace/Java/OnlineVotingSystem/Details");
        if (!dir.exists()){
            dir.mkdirs();
        }
        electionFile = new File(dir, "ElectionDetails.txt");
        finishedFile = new File(dir, "FinishedElections.txt");
        try {
            if (!electionFile.exists()){
                 electionFile.createNewFile();
            }
            if (!finishedFile.exists()){
                finishedFile.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("ElectionFileManager init: " + e.getMessage());
        }
    }

    public void saveElection(Election e) {
        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter(electionFile, true));
            bw.write(e.getElectionId() + "," + e.getTitle() + "," + e.isOpen());
            bw.newLine();
            bw.close();
        } catch (IOException ex) {
            // System.out.println("saveElection: " + ex.getMessage());
        }
    }

    public ArrayList<Election> loadAlElections() {
        ArrayList<Election> list = new ArrayList<>();
        ArrayList<Integer> finished = loadFinishedList();
        try{
            BufferedReader br = new BufferedReader(new FileReader(electionFile));
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 3) {
                    int id = Integer.parseInt(d[0].trim());
                    if (finished.contains(id)) continue;
                    String title = d[1];
                    boolean status = Boolean.parseBoolean(d[2].trim());
                    list.add(new Election(id, title, status));
                } else if (d.length >= 2) {
                    int id = Integer.parseInt(d[0].trim());
                    if (finished.contains(id)) continue;
                    String title = d[1];
                    list.add(new Election(id, title, false));
                }
            }
        } catch (IOException e) {
            // System.out.println("loadAlElections: " + e.getMessage());
        }
        return list;
    }

    public ArrayList<Election> getOpenElections() {
        ArrayList<Election> all = loadAlElections();
        ArrayList<Election> open = new ArrayList<>();
        for (Election e : all){
             if (e.isOpen()){
                 open.add(e);
             }
        }
        return open;
    }

    public ArrayList<Election> getClosedElections() {
        ArrayList<Election> all = loadAlElections();
        ArrayList<Election> closed = new ArrayList<>();
        for (Election e : all){
             if (!e.isOpen()){
                 closed.add(e);
             }
        }
        return closed;
    }

    public Election getElectionById(ArrayList<Election> list, int id) {
        for (Election e : list){
            if (e.getElectionId() == id){
                 return e;
            }
        }
        return null;
    }

    public Election getElectionById(int id) {
        ArrayList<Election> all = loadAlElections();
        for (Election e : all){
            if (e.getElectionId() == id){
                 return e;
            }
        }
        return null;
    }

    public void updateElectionStatus(Election updated) {
        ArrayList<Election> list = new ArrayList<>();
        try{
            BufferedReader br = new BufferedReader(new FileReader(electionFile));
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 3) {
                    int id = Integer.parseInt(d[0].trim());
                    String title = d[1];
                    boolean status = Boolean.parseBoolean(d[2].trim());
                    list.add(new Election(id, title, status));
                } else if (d.length >= 2) {
                    int id = Integer.parseInt(d[0].trim());
                    String title = d[1];
                    list.add(new Election(id, title, false));
                }
            }br.close();
        } catch (IOException e) {
            // System.out.println("updateElectionStatus read: " + e.getMessage());
        }
        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter(electionFile));
            for (Election e : list) {
                if (e.getElectionId() == updated.getElectionId()){
                     e.setOpen(updated.isOpen());
                }
                bw.write(e.getElectionId() + "," + e.getTitle() + "," + e.isOpen());
                bw.newLine();
            }
            bw.close(); 
        } catch (IOException ex) {
            // System.out.println("updateElectionStatus write: " + ex.getMessage());
        }
    }

    public void markFinished(int electionId) {
        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter(finishedFile, true));
            bw.write(String.valueOf(electionId));
            bw.newLine();
            bw.close();
        }
         catch (IOException e) {
            // System.out.println("markFinished: " + e.getMessage());
        }
    }

    public boolean isFinished(int electionId) {
        ArrayList<Integer> finished = loadFinishedList();
        return finished.contains(electionId);
    }

    public ArrayList<Integer> loadFinishedList() {
        ArrayList<Integer> list = new ArrayList<>();
        try{
            BufferedReader br = new BufferedReader(new FileReader(finishedFile));
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    list.add(Integer.parseInt(line.trim()));
                } catch (NumberFormatException nfe) { 
                    System.out.println(nfe.getMessage());
                }
            }
        } catch (IOException e) {
            // System.out.println(e.getMessage());
        }
        return list;
    }

    public boolean verifyElection(int id, String title) {
        ArrayList<Election> all = loadAlElections();
        for (Election e : all) {
            if (e.getElectionId() == id || e.getTitle().equalsIgnoreCase(title)){
                return true;
            }
        }
        return false;
    }
}