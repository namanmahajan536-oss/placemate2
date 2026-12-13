package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Employee-submitted account of an interview, reviewed before student access. */
public class InterviewExperience implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum ModerationStatus { PENDING, APPROVED, REJECTED }

    private String id, employeeId, companyId, companyName, jobRole, submittedOn;
    private String interviewPeriod, difficulty, experienceDescription, preparationTips, moderationNote;
    private List<String> technicalQuestions = new ArrayList<>();
    private List<String> hrQuestions = new ArrayList<>();
    private List<String> rounds = new ArrayList<>();
    private ModerationStatus moderationStatus = ModerationStatus.PENDING;

    public InterviewExperience(String id, String employeeId, String companyId, String companyName,
            String jobRole, String submittedOn, String interviewPeriod, String difficulty,
            String experienceDescription, String preparationTips, List<String> technicalQuestions,
            List<String> hrQuestions, List<String> rounds) {
        this.id = id;
        this.employeeId = employeeId;
        this.companyId = companyId;
        this.companyName = companyName;
        this.jobRole = jobRole;
        this.submittedOn = submittedOn;
        this.interviewPeriod = interviewPeriod;
        this.difficulty = difficulty;
        this.experienceDescription = experienceDescription;
        this.preparationTips = preparationTips;
        setTechnicalQuestions(technicalQuestions);
        setHrQuestions(hrQuestions);
        setRounds(rounds);
    }

    public String getId(){return id;} public void setId(String v){id=v;}
    public String getEmployeeId(){return employeeId;} public void setEmployeeId(String v){employeeId=v;}
    public String getCompanyId(){return companyId;} public void setCompanyId(String v){companyId=v;}
    public String getCompanyName(){return companyName;} public void setCompanyName(String v){companyName=v;}
    public String getJobRole(){return jobRole;} public void setJobRole(String v){jobRole=v;}
    public String getSubmittedOn(){return submittedOn;} public void setSubmittedOn(String v){submittedOn=v;}
    public String getInterviewPeriod(){return interviewPeriod;} public void setInterviewPeriod(String v){interviewPeriod=v;}
    public String getDifficulty(){return difficulty;} public void setDifficulty(String v){difficulty=v;}
    public String getExperienceDescription(){return experienceDescription;} public void setExperienceDescription(String v){experienceDescription=v;}
    public String getPreparationTips(){return preparationTips;} public void setPreparationTips(String v){preparationTips=v;}
    public String getModerationNote(){return moderationNote;} public void setModerationNote(String v){moderationNote=v;}
    public List<String> getTechnicalQuestions(){return new ArrayList<>(technicalQuestions);}
    public void setTechnicalQuestions(List<String> v){technicalQuestions=new ArrayList<>(v==null?List.of():v);}
    public List<String> getHrQuestions(){return new ArrayList<>(hrQuestions);}
    public void setHrQuestions(List<String> v){hrQuestions=new ArrayList<>(v==null?List.of():v);}
    public List<String> getRounds(){return new ArrayList<>(rounds);}
    public void setRounds(List<String> v){rounds=new ArrayList<>(v==null?List.of():v);}
    public int getRoundCount(){return rounds==null?0:rounds.size();}
    public ModerationStatus getModerationStatus(){return moderationStatus;}
    public void setModerationStatus(ModerationStatus v){moderationStatus=v;}

    @Override public String toString(){return id+" | "+companyName+" | "+jobRole+" | "+interviewPeriod+" | "+moderationStatus;}
}
