package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
public class Job implements Serializable {
    private static final long serialVersionUID=1L;
    private String id,companyId,title,description,role,location,deadline;
    private double packageLpa,minCgpa;
    private List<String> allowedBranches;
    private int maxActiveBacklogs,graduationYear;
    private boolean active=true;
    public Job(String id,String companyId,String title,String description,String role,String location,double packageLpa,double minCgpa,List<String> branches,int maxBacklogs,int year,String deadline){this.id=id;this.companyId=companyId;this.title=title;this.description=description;this.role=role;this.location=location;this.packageLpa=packageLpa;this.minCgpa=minCgpa;this.allowedBranches=new ArrayList<>(branches);this.maxActiveBacklogs=maxBacklogs;this.graduationYear=year;this.deadline=deadline;}
    public String getId(){return id;} public void setId(String v){id=v;} public String getCompanyId(){return companyId;} public void setCompanyId(String v){companyId=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getRole(){return role;} public void setRole(String v){role=v;} public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public double getPackageLpa(){return packageLpa;} public void setPackageLpa(double v){packageLpa=v;} public double getMinCgpa(){return minCgpa;} public void setMinCgpa(double v){minCgpa=v;}
    public List<String> getAllowedBranches(){return new ArrayList<>(allowedBranches);} public void setAllowedBranches(List<String> v){allowedBranches=new ArrayList<>(v);}
    public int getMaxActiveBacklogs(){return maxActiveBacklogs;} public void setMaxActiveBacklogs(int v){maxActiveBacklogs=v;} public int getGraduationYear(){return graduationYear;} public void setGraduationYear(int v){graduationYear=v;}
    public String getDeadline(){return deadline;} public void setDeadline(String v){deadline=v;} public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
    @Override public String toString(){return id+" | "+title+" | "+role+" | "+packageLpa+" LPA | apply by "+deadline;}
}
