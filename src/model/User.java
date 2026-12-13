package model;

import java.io.Serializable;

/** Shared account fields for every system role. */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Role { STUDENT, ADMIN, EMPLOYEE, RECRUITER }
    private String id, username, passwordHash, fullName, email;
    private Role role;

    protected User(String id, String username, String passwordHash, String fullName, String email, Role role) {
        this.id=id; this.username=username; this.passwordHash=passwordHash; this.fullName=fullName; this.email=email; this.role=role;
    }
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public Role getRole(){return role;} protected void setRole(Role v){role=v;}
    public String getDisplayName(){return fullName;}
}
