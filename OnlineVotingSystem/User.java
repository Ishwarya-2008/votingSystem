package voting;

public class User {
     int userId;
     String name;
     String email;
     String password;
     int birthYear;

    public User(){}

    public User(int userId, String name) {
        this.userId = userId;
        this.name = name;
    }

    public User(int userId, String name, int birthYear) {
        this.userId = userId;
        this.name = name;
        this.birthYear = birthYear;
    }

    public User(int userId, String name, String password, int birthYear) {
        this.userId = userId;
        this.name = name;
        this.password = password;
        this.birthYear = birthYear;
    }

    public User(int userId, String name, String email, String password, int birthYear) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.birthYear = birthYear;
    }

    public int getUserId(){ 
        return userId; 
    }

    public String getName(){
         return name; 
    }

    public String getEmail(){ 
        return email; 
    }

    public String getPassword(){
         return password; 
    }

    public int getBirthYear(){
         return birthYear; 
    }

    public void setUserId(int id){
         this.userId = id; 
    }
    
    public void setName(String n){
         this.name = n;
    }

    public void setPassword(String p){
         this.password = p; 
    }

    public void setEmail(String e){
         this.email = e; 
    }

    public void setBirthYear(int y){
         this.birthYear = y; 
    }
}