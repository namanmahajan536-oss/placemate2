package model;

import java.io.Serializable;
import java.time.LocalDate;
public class Application implements Serializable {
    private static final long serialVersionUID=1L;
    public enum Status { APPLIED, SHORTLISTED, INTERVIEW, SELECTED, REJECTED, WITHDRAWN }
    private String id,studentId,jobId,appliedOn,remarks;
    private Status status=Status.APPLIED;
    public Application(String id,String studentId,String jobId){this.id=id;this.studentId=studentId;this.jobId=jobId;appliedOn=LocalDate.now().toString();}
    public String getId(){return id;} public void setId(String v){id=v;} public String getStudentId(){return studentId;} public void setStudentId(String v){studentId=v;}
    public String getJobId(){return jobId;} public void setJobId(String v){jobId=v;} public String getAppliedOn(){return appliedOn;} public void setAppliedOn(String v){appliedOn=v;}
    public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;} public Status getStatus(){return status;} public void setStatus(Status v){status=v;}
    @Override public String toString(){return id+" | job="+jobId+" | "+status+" | "+appliedOn+(remarks==null?"":" | "+remarks);}
}
