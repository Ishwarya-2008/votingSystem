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

public class LoginFileManager {
    private File dir;
    private File loginFile;
    private File pendingVotersFile;

    public LoginFileManager() {
        dir = new File("/home/workspace/Java/OnlineVotingSystem/Details");
        if (!dir.exists()){
            dir.mkdirs();
        }

        loginFile = new File(dir, "LoginDetails.txt");
        pendingVotersFile = new File(dir, "PendingVoters.txt");

        try {
            if (!loginFile.exists()){
                 loginFile.createNewFile();
            }
            if (!pendingVotersFile.exists()){
                 pendingVotersFile.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("LoginFileManager init: " + e.getMessage());
        }
    }

    public void saveLogins(User user) {
        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter(loginFile, true));
            bw.write(user.getUserId() + "," + user.getName() + "," + user.getPassword() + "," + user.getBirthYear());
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("saveLogins: " + e.getMessage());
        }
    }

    public void savePendingVoter(String name, String password, int birthYear) {
        try{
            BufferedWriter bw = new BufferedWriter(new FileWriter(pendingVotersFile, true));
            bw.write(name + "," + password + "," + birthYear);
            bw.newLine();
            bw.close();
            System.out.println("Registration submitted. Wait for admin approval.");
        } catch (IOException e) {
            System.out.println("savePendingVoter: " + e.getMessage());
        }
    }

    public ArrayList<Voter> loadPendingVoters() {
        ArrayList<Voter> list = new ArrayList<>();
        try{
            BufferedReader br = new BufferedReader(new FileReader(pendingVotersFile));
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 3) {
                    list.add(new Voter(-1, d[0], d[1], Integer.parseInt(d[2].trim())));
                }
            }
        } catch (IOException e) {
            System.out.println("loadPendingVoters: " + e.getMessage());
        }
        return list;
    }

    public Voter approvePendingVoter(int assignId, String name, String password, int birthYear) {
        System.out.println("HELLO---------");
        File temp = new File(dir, "PendingVoters_tmp.txt");
        Voter approved = null;

        try{
            BufferedReader br = new BufferedReader(new FileReader(pendingVotersFile));
            BufferedWriter bw = new BufferedWriter(new FileWriter(temp));

            String line;
            boolean removed = false;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 3) {
                    String n = d[0];
                    String p = d[1];
                    int by = Integer.parseInt(d[2].trim());

                    if (!removed && n.equals(name) && p.equals(password) && by == birthYear) {
                        approved = new Voter(assignId, name, password, birthYear, true, false, -1);
                        removed = true;
                    } else {
                        bw.write(line);
                        bw.newLine();
                    }
                }
            }
            bw.close();
            br.close();
        } catch (IOException e) {
            System.out.println("approvePendingVoter: " + e.getMessage());
        }

        if (temp.exists()) {
            pendingVotersFile.delete();
            temp.renameTo(pendingVotersFile);
        }

        return approved;
    }

    public boolean existsLoginOrPending(String name, String password) {
        try{
            BufferedReader brLogin = new BufferedReader(new FileReader(loginFile));
            String line;
            while ((line = brLogin.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 3 && d[1].equalsIgnoreCase(name) && d[2].equals(password)){
                     return true;
                }
            }
            brLogin.close();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        try{
            BufferedReader brPending = new BufferedReader(new FileReader(pendingVotersFile));
            String line;
            while ((line = brPending.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 2 && d[0].equalsIgnoreCase(name) && d[1].equals(password)){
                    return true;
                }
            }
            brPending.close();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        return false;
    }

   public Voter validateLoginByDetails(String name, int birthYear, String password, VoterFileManager vfm) {
    try{
        BufferedReader br = new BufferedReader(new FileReader(loginFile));
        String line;
        while ((line = br.readLine()) != null) {
            String[] d = line.split(",");
            if (d.length >= 4) {
                int id = Integer.parseInt(d[0].trim());
                String n = d[1].trim();
                String p = d[2].trim();
                int by = Integer.parseInt(d[3].trim());
                if (n.equalsIgnoreCase(name.trim()) && p.equals(password) && by == birthYear) {
                    return new Voter(id, n, p, by, true, false, -1);
                }
            }
        }
        br.close();
    } catch (IOException e) {
        System.out.println("validateLogin: " + e.getMessage());
    }

    ArrayList<Voter> all = vfm.loadAllVoters();
    for (Voter v : all) {
        if (v.getName().equalsIgnoreCase(name.trim()) && v.getBirthYear() == birthYear && v.getPassword().equals(password)) {
            return v;
        }
    }

    return null;
    }
}