package model;

import java.io.Serializable;
public class PlacementResult implements Serializable {
    private static final long serialVersionUID=1L;
    public enum Status { SELECTED, WAITLISTED, REJECTED }
    private String id,studentId,jobId,companyId,position,resultDate;
    private double packageLpa;
    private Status status;
    public PlacementResult(String id,String studentId,String jobId,String companyId,String position,double packageLpa,String date,Status status){this.id=id;this.studentId=studentId;this.jobId=jobId;this.companyId=companyId;this.position=position;this.packageLpa=packageLpa;resultDate=date;this.status=status;}
    public String getId(){return id;} public void setId(String v){id=v;} public String getStudentId(){return studentId;} public void setStudentId(String v){studentId=v;}
    public String getJobId(){return jobId;} public void setJobId(String v){jobId=v;} public String getCompanyId(){return companyId;} public void setCompanyId(String v){companyId=v;}
    public String getPosition(){return position;} public void setPosition(String v){position=v;} public double getPackageLpa(){return packageLpa;} public void setPackageLpa(double v){packageLpa=v;}
    public String getResultDate(){return resultDate;} public void setResultDate(String v){resultDate=v;} public Status getStatus(){return status;} public void setStatus(Status v){status=v;}
    @Override public String toString(){return id+" | "+studentId+" | "+companyId+" | "+position+" | "+packageLpa+" LPA | "+status;}
}
