package service;

import model.*;
import java.time.LocalDate;
import java.util.*;

/** Applies all job criteria and returns clear reasons for any failed check. */
public class EligibilityService {
    public List<String> checkEligibility(Student student,Job job){List<String> reasons=new ArrayList<>();if(student==null||job==null){reasons.add("Student or job record is missing.");return reasons;}if(!job.isActive())reasons.add("Job is closed.");if(LocalDate.parse(job.getDeadline()).isBefore(LocalDate.now()))reasons.add("Application deadline has passed.");if(student.isPlaced())reasons.add("Student already has a placement result.");if(student.getCgpa()<job.getMinCgpa())reasons.add("CGPA is below the minimum of "+job.getMinCgpa()+".");if(job.getAllowedBranches().stream().noneMatch(b->b.equalsIgnoreCase(student.getBranch())))reasons.add("Student branch is not eligible.");if(student.getActiveBacklogs()>job.getMaxActiveBacklogs())reasons.add("Active backlog limit is exceeded.");if(job.getGraduationYear()>0&&student.getGraduationYear()!=job.getGraduationYear())reasons.add("Graduation year does not match.");return reasons;}
    public boolean isEligible(Student student,Job job){return checkEligibility(student,job).isEmpty();}
    public List<Student> getEligibleApplicants(Job job,List<Student> applicants){return applicants.stream().filter(s->isEligible(s,job)).toList();}
}
