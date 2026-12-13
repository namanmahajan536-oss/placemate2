package util;

import model.*;
import java.util.List;
import java.util.Map;

/** Console formatting kept separate from business rules. */
public class ReportPrinter {
    public void printStudents(List<Student> records){if(records.isEmpty()){System.out.println("No students found.");return;}line("STUDENTS");System.out.printf("%-16s %-24s %-12s %-8s %-8s%n","ID","NAME","BRANCH","CGPA","PLACED");line("------------------------------------------------------------------------");for(Student s:records)System.out.printf("%-16s %-24s %-12s %-8.2f %-8s%n",cell(s.getId(),16),cell(s.getFullName(),24),cell(s.getBranch(),12),s.getCgpa(),s.isPlaced()?"Yes":"No");}
    public void printCompanies(List<Company> records){if(records.isEmpty()){System.out.println("No companies found.");return;}line("COMPANIES");System.out.printf("%-16s %-24s %-18s %-18s %-10s%n","ID","COMPANY","INDUSTRY","LOCATION","STATUS");line("------------------------------------------------------------------------");for(Company c:records)System.out.printf("%-16s %-24s %-18s %-18s %-10s%n",cell(c.getId(),16),cell(c.getName(),24),cell(c.getIndustry(),18),cell(c.getLocation(),18),c.isActive()?"Active":"Inactive");}
    public void printJobs(List<Job> records){if(records.isEmpty()){System.out.println("No jobs found.");return;}line("JOB OPENINGS");System.out.printf("%-16s %-22s %-20s %-10s %-9s %-12s%n","JOB ID","TITLE","ROLE","PACKAGE","MIN CGPA","DEADLINE");line("------------------------------------------------------------------------");for(Job j:records)System.out.printf("%-16s %-22s %-20s %-10.2f %-9.2f %-12s%n",cell(j.getId(),16),cell(j.getTitle(),22),cell(j.getRole(),20),j.getPackageLpa(),j.getMinCgpa(),cell(j.getDeadline(),12));}
    public void printApplications(List<Application> records){if(records.isEmpty()){System.out.println("No applications found.");return;}line("APPLICATIONS");System.out.printf("%-16s %-16s %-14s %-12s %s%n","APP ID","JOB ID","STATUS","APPLIED","REMARKS");line("------------------------------------------------------------------------");for(Application a:records)System.out.printf("%-16s %-16s %-14s %-12s %s%n",cell(a.getId(),16),cell(a.getJobId(),16),a.getStatus(),cell(a.getAppliedOn(),12),a.getRemarks()==null?"":a.getRemarks());}
    public void printInterviews(List<Interview> records){if(records.isEmpty()){System.out.println("No interviews scheduled.");return;}line("INTERVIEW SCHEDULES");System.out.printf("%-16s %-12s %-6s %-22s %-10s %-12s %-12s%n","INTERVIEW ID","DATE","TIME","ROUND","MODE","LOCATION","STATUS");line("------------------------------------------------------------------------");for(Interview i:records){System.out.printf("%-16s %-12s %-6s %-22s %-10s %-12s %-12s%n",cell(i.getId(),16),cell(i.getDate(),12),cell(i.getTime(),6),cell(i.getRoundName(),22),cell(i.getMode(),10),cell(i.getLocation(),12),i.getStatus());if(i.getFeedback()!=null&&!i.getFeedback().isBlank())System.out.println("  Feedback: "+i.getFeedback());}}
    private void line(String title){System.out.println("\n--- "+title+" "+"-".repeat(Math.max(1,54-title.length())));}
    private String cell(String value,int width){if(value==null)return "";return value.length()>width?value.substring(0,Math.max(0,width-1))+"…":value;}
    public void printExperiences(List<InterviewExperience> records,Map<String,String> companyNames){
        if(records.isEmpty()){System.out.println("No interview experiences found.");return;}
        for(InterviewExperience e:records){String company=e.getCompanyName();if(company==null||company.isBlank())company=companyNames.getOrDefault(e.getCompanyId(),e.getCompanyId());
            System.out.println("\n============================================================");System.out.println("Experience ID: "+e.getId()+" | "+e.getModerationStatus());
            System.out.println("Company: "+company+" | Role: "+e.getJobRole());System.out.println("Interview period: "+e.getInterviewPeriod()+" | Difficulty: "+e.getDifficulty()+" | Rounds: "+e.getRoundCount());
            System.out.println("Rounds: "+String.join("; ",e.getRounds()));System.out.println("\nExperience:\n"+e.getExperienceDescription());
            System.out.println("\nTechnical questions:\n - "+String.join("\n - ",e.getTechnicalQuestions()));
            System.out.println("\nHR questions:\n - "+String.join("\n - ",e.getHrQuestions()));System.out.println("\nPreparation tips:\n"+e.getPreparationTips());
            if(e.getModerationNote()!=null&&!e.getModerationNote().isBlank())System.out.println("Moderation note: "+e.getModerationNote());}
        System.out.println("============================================================");
    }
    public void printStatistics(Map<String,Object> data){data.forEach((key,value)->System.out.println(key+": "+value));}
}
