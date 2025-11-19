package voting;

import java.util.ArrayList;
import java.io.File;
import java.io.IOException;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.BufferedReader;

public class AdminFileManager {
    private File dir;
    private File adminFile;

    public AdminFileManager() {
        dir = new File("/home/workspace/Java/OnlineVotingSystem/Details");
        if (!dir.exists()){
             dir.mkdirs();
        }

        adminFile = new File(dir, "AdminDetails.txt");
        try {
            if (!adminFile.exists()){
                adminFile.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("AdminFileManager : " + e.getMessage());
        }
    }

    public void saveAdmin(Admin admin) {
        try{
            FileWriter f1 = new FileWriter(adminFile,true);
            BufferedWriter bw = new BufferedWriter(f1);
            bw.write(admin.getUserId() + "," + admin.getName() + "," + admin.getEmail() + "," + admin.getPassword() + "," + admin.getBirthYear());
            
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            // System.out.println("saveAdmin: " + e.getMessage());
        }
    }

    public boolean verifyAdmin(int userId, String password) {
        try{
            BufferedReader br = new BufferedReader(new FileReader(adminFile));
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 5) {
                    int id = Integer.parseInt(d[0].trim());
                    String pass = d[3].trim();
                    if (id == userId && pass.equals(password)){
                         return true;
                    }
                }
            }
            br.close();
        } catch (IOException e) {
            // System.out.println("verifyAdmin: " + e.getMessage());
        }
        return false;
    }

    public Admin loadAdmin() {
        try{
            FileReader r1 =  new FileReader(adminFile);
            BufferedReader br = new BufferedReader(r1);
            String line = br.readLine();
            if (line != null) {
                String[] d = line.split(",");
                if (d.length >= 5) {
                    int id = Integer.parseInt(d[0].trim());
                    String name = d[1];
                    String email = d[2];
                    String pass = d[3];
                    int by = Integer.parseInt(d[4].trim());
                    return new Admin(id, name, email, pass, by);
                }
            }
            br.close();
        } catch (IOException e) {
            // System.out.println("loadAdmin: " + e.getMessage());
        }
        return null;
    }
}