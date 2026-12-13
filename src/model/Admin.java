package model;

/** Placement office account. */
public class Admin extends User {
    private static final long serialVersionUID = 1L;
    private String department;
    public Admin(String id,String username,String hash,String name,String email,String department){super(id,username,hash,name,email,Role.ADMIN);this.department=department;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    @Override public String getDisplayName(){return "Admin: "+getFullName();}
}
