package service;

import model.*;
import util.FileStorage;
import util.IdGenerator;
import java.util.*;

/** Application submission, status progression, and role-scoped applicant access. */
public class ApplicationService {
    private final FileStorage storage;private final List<Application> applications;private final StudentService students;private final JobService jobs;private final EmployeeService employees;private final EligibilityService eligibility;
    public ApplicationService(FileStorage storage,StudentService students,JobService jobs,EmployeeService employees,EligibilityService eligibility){this.storage=storage;this.students=students;this.jobs=jobs;this.employees=employees;this.eligibility=eligibility;applications=storage.loadApplications();}
    public synchronized Application apply(Student student,String jobId){requireStudent(student);Student saved=students.getById(student.getId());Job job=jobs.getById(jobId);if(applications.stream().anyMatch(a->a.getStudentId().equals(saved.getId())&&a.getJobId().equals(jobId)&&a.getStatus()!=Application.Status.WITHDRAWN))throw new IllegalArgumentException("You have already applied for this job.");List<String> reasons=eligibility.checkEligibility(saved,job);if(!reasons.isEmpty())throw new IllegalArgumentException("Not eligible: "+String.join(" ",reasons));Application app=new Application(IdGenerator.nextId("APP"),saved.getId(),job.getId());applications.add(app);storage.saveApplications(applications);return app;}
    public synchronized List<Application> getApplicationsForStudent(Student actor){requireStudent(actor);return applications.stream().filter(a->a.getStudentId().equals(actor.getId())).toList();}
    public synchronized List<Application> getAllApplications(Admin admin){AdminService.requireAdmin(admin);return new ArrayList<>(applications);}
    public synchronized List<Application> getApplicantsForJob(Employee recruiter,String jobId){Job job=jobs.getById(jobId);employees.requireRecruiterForCompany(recruiter,job.getCompanyId());return applications.stream().filter(a->a.getJobId().equals(jobId)).toList();}
    public synchronized List<Application> getShortlistedApplicants(Employee recruiter,String jobId){Job job=jobs.getById(jobId);employees.requireRecruiterForCompany(recruiter,job.getCompanyId());return applications.stream().filter(a->a.getJobId().equals(jobId)&&a.getStatus()==Application.Status.SHORTLISTED).toList();}
    public synchronized List<Student> getEligibleApplicants(Employee recruiter,String jobId){Job job=jobs.getById(jobId);employees.requireRecruiterForCompany(recruiter,job.getCompanyId());List<Student> candidates=applications.stream().filter(a->a.getJobId().equals(jobId)).map(a->students.getById(a.getStudentId())).toList();return eligibility.getEligibleApplicants(job,candidates);}
    public synchronized void updateStatus(Admin admin,String id,Application.Status status,String remarks){AdminService.requireAdmin(admin);update(id,status,remarks);}
    public synchronized void updateProgress(Employee recruiter,String id,Application.Status status,String remarks){Application a=find(id);Job job=jobs.getById(a.getJobId());employees.requireRecruiterForCompany(recruiter,job.getCompanyId());if(status!=Application.Status.SHORTLISTED&&status!=Application.Status.INTERVIEW)throw new SecurityException("Recruiters may only shortlist applicants or mark them in interview progress.");update(id,status,remarks);}
    public synchronized void withdraw(Student student,String id){Application a=find(id);if(!a.getStudentId().equals(student.getId()))throw new SecurityException("You can only withdraw your own application.");if(a.getStatus()==Application.Status.SELECTED)throw new IllegalStateException("A selected application cannot be withdrawn.");update(id,Application.Status.WITHDRAWN,"Withdrawn by student");}
    public synchronized Application find(String id){return applications.stream().filter(a->a.getId().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Application not found."));}
    private void update(String id,Application.Status status,String remarks){if(status==null)throw new IllegalArgumentException("Choose a valid application status.");Application a=find(id);a.setStatus(status);a.setRemarks(remarks==null?"":remarks.trim());storage.saveApplications(applications);}
    private void requireStudent(Student student){if(student==null||student.getRole()!=User.Role.STUDENT||!AuthService.isAuthenticated(student))throw new SecurityException("Student login is required.");}
}
