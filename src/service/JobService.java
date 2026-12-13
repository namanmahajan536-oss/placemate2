package service;

import model.*;
import util.FileStorage;
import util.IdGenerator;
import util.ValidationUtil;
import java.time.LocalDate;
import java.util.*;

/** Job vacancies, eligibility criteria, and recruiter-scoped vacancy management. */
public class JobService {
    private final FileStorage storage;private final List<Job> jobs;private final CompanyService companies;private final EmployeeService employees;
    public JobService(FileStorage storage,CompanyService companies,EmployeeService employees){this.storage=storage;this.companies=companies;this.employees=employees;jobs=storage.loadJobs();}
    public synchronized List<Job> getAvailableJobs(){return jobs.stream().filter(Job::isActive).filter(j->companies.isActive(j.getCompanyId())).filter(j->!LocalDate.parse(j.getDeadline()).isBefore(LocalDate.now())).toList();}
    public synchronized List<Job> getAll(){return new ArrayList<>(jobs);}
    public synchronized Job getById(String id){return jobs.stream().filter(j->j.getId().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Job not found."));}
    public synchronized List<Job> getJobsByCompany(String companyId){return jobs.stream().filter(j->j.getCompanyId().equals(companyId)).toList();}
    public synchronized Job addJob(Admin admin,String companyId,String title,String description,String role,String location,double pkg,double minCgpa,List<String> branches,int maxBacklogs,int year,String deadline){requireAdmin(admin);return create(companyId,title,description,role,location,pkg,minCgpa,branches,maxBacklogs,year,deadline);}
    public synchronized Job addVacancy(Employee recruiter,String companyId,String title,String description,String role,String location,double pkg,double minCgpa,List<String> branches,int maxBacklogs,int year,String deadline){employees.requireRecruiterForCompany(recruiter,companyId);return create(companyId,title,description,role,location,pkg,minCgpa,branches,maxBacklogs,year,deadline);}
    private Job create(String companyId,String title,String description,String role,String location,double pkg,double minCgpa,List<String> branches,int maxBacklogs,int year,String deadline){companies.requireActiveCompany(companyId);ValidationUtil.requireText(title,"Job title");ValidationUtil.cgpa(minCgpa);ValidationUtil.positive(pkg,"Package");ValidationUtil.nonNegative(maxBacklogs,"Backlog limit");ValidationUtil.date(deadline);ValidationUtil.listHasText(branches,"branch");Job j=new Job(IdGenerator.nextId("JOB"),companyId,title.trim(),description.trim(),role.trim(),location.trim(),pkg,minCgpa,branches,maxBacklogs,year,deadline);jobs.add(j);storage.saveJobs(jobs);return j;}
    public synchronized void updateJob(Admin admin,String id,String title,String description,String role,String location,double pkg,double minCgpa,List<String> branches,int maxBacklogs,int year,String deadline){requireAdmin(admin);update(getById(id),title,description,role,location,pkg,minCgpa,branches,maxBacklogs,year,deadline);storage.saveJobs(jobs);}
    public synchronized void updateVacancy(Employee recruiter,String id,String title,String description,String role,String location,double pkg,double minCgpa,List<String> branches,int maxBacklogs,int year,String deadline){Job j=getById(id);employees.requireRecruiterForCompany(recruiter,j.getCompanyId());if(!j.isActive())throw new IllegalArgumentException("Vacancy is closed.");update(j,title,description,role,location,pkg,minCgpa,branches,maxBacklogs,year,deadline);storage.saveJobs(jobs);}
    private void update(Job j,String title,String description,String role,String location,double pkg,double cgpa,List<String> branches,int backlogs,int year,String deadline){ValidationUtil.date(deadline);ValidationUtil.cgpa(cgpa);ValidationUtil.listHasText(branches,"branch");j.setTitle(ValidationUtil.requireText(title,"Title"));j.setDescription(description.trim());j.setRole(role.trim());j.setLocation(location.trim());j.setPackageLpa(pkg);j.setMinCgpa(cgpa);j.setAllowedBranches(branches);j.setMaxActiveBacklogs(backlogs);j.setGraduationYear(year);j.setDeadline(deadline);}
    public synchronized void deleteJob(Admin admin,String id){requireAdmin(admin);getById(id).setActive(false);storage.saveJobs(jobs);}
    public synchronized void deleteVacancy(Employee recruiter,String id){Job j=getById(id);employees.requireRecruiterForCompany(recruiter,j.getCompanyId());j.setActive(false);storage.saveJobs(jobs);}
    public synchronized void setEligibility(Admin admin,String id,double cgpa,List<String> branches,int backlogs,int year){requireAdmin(admin);Job j=getById(id);ValidationUtil.cgpa(cgpa);ValidationUtil.listHasText(branches,"branch");ValidationUtil.nonNegative(backlogs,"Backlogs");j.setMinCgpa(cgpa);j.setAllowedBranches(branches);j.setMaxActiveBacklogs(backlogs);j.setGraduationYear(year);storage.saveJobs(jobs);}
    private void requireAdmin(Admin a){AdminService.requireAdmin(a);}
}
