package model;

import java.io.Serializable;
public class Interview implements Serializable {
    private static final long serialVersionUID=1L;
    private String id,applicationId,studentId,jobId,date,time,roundName,mode,location,feedback;
    private String status="SCHEDULED";
    public Interview(String id,String applicationId,String studentId,String jobId,String date,String time,String roundName,String mode,String location){this.id=id;this.applicationId=applicationId;this.studentId=studentId;this.jobId=jobId;this.date=date;this.time=time;this.roundName=roundName;this.mode=mode;this.location=location;}
    public String getId(){return id;} public void setId(String v){id=v;} public String getApplicationId(){return applicationId;} public void setApplicationId(String v){applicationId=v;}
    public String getStudentId(){return studentId;} public void setStudentId(String v){studentId=v;} public String getJobId(){return jobId;} public void setJobId(String v){jobId=v;}
    public String getDate(){return date;} public void setDate(String v){date=v;} public String getTime(){return time;} public void setTime(String v){time=v;}
    public String getRoundName(){return roundName;} public void setRoundName(String v){roundName=v;} public String getMode(){return mode;} public void setMode(String v){mode=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;} public String getFeedback(){return feedback;} public void setFeedback(String v){feedback=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    @Override public String toString(){return id+" | "+date+" "+time+" | "+roundName+" | "+mode+" | "+status;}
}
