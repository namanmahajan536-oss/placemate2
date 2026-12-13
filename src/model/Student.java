package model;

/** Student account and academic profile. */
public class Student extends User {
    private static final long serialVersionUID = 1L;
    private String rollNumber, branch;
    private double cgpa;
    private int graduationYear, activeBacklogs;
    private boolean placed;
    public Student(String id,String username,String passwordHash,String name,String email,String rollNumber,String branch,double cgpa,int year,int backlogs){
        super(id,username,passwordHash,name,email,Role.STUDENT); this.rollNumber=rollNumber; this.branch=branch; this.cgpa=cgpa; graduationYear=year; activeBacklogs=backlogs;
    }
    public String getRollNumber(){return rollNumber;} public void setRollNumber(String v){rollNumber=v;}
    public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
    public double getCgpa(){return cgpa;} public void setCgpa(double v){cgpa=v;}
    public int getGraduationYear(){return graduationYear;} public void setGraduationYear(int v){graduationYear=v;}
    public int getActiveBacklogs(){return activeBacklogs;} public void setActiveBacklogs(int v){activeBacklogs=v;}
    public boolean isPlaced(){return placed;} public void setPlaced(boolean v){placed=v;}
    @Override public String getDisplayName(){return getFullName()+" ("+rollNumber+")";}
}
