package service;

import model.*;
import util.FileStorage;
import util.IdGenerator;
import util.ValidationUtil;
import java.time.LocalDate;
import java.util.*;

/** Admin declaration and student retrieval of final placement outcomes. */
public class ResultService {
    private final FileStorage storage;private final List<PlacementResult> results;private final StudentService students;private final JobService jobs;private final CompanyService companies;private final ApplicationService applications;
    public ResultService(FileStorage storage,StudentService students,JobService jobs,CompanyService companies,ApplicationService applications){this.storage=storage;this.students=students;this.jobs=jobs;this.companies=companies;this.applications=applications;results=storage.loadResults();}
    public synchronized PlacementResult declareResult(Admin admin,String studentId,String jobId,String position,double packageLpa,PlacementResult.Status status){AdminService.requireAdmin(admin);students.getById(studentId);Job job=jobs.getById(jobId);companies.findCompany(job.getCompanyId());ValidationUtil.positive(packageLpa,"Package");if(status==null)throw new IllegalArgumentException("Choose a result status.");if(results.stream().anyMatch(r->r.getStudentId().equals(studentId)&&r.getJobId().equals(jobId)))throw new IllegalArgumentException("A result already exists for this student and job.");PlacementResult result=new PlacementResult(IdGenerator.nextId("RES"),studentId,jobId,job.getCompanyId(),ValidationUtil.requireText(position,"Position"),packageLpa,LocalDate.now().toString(),status);results.add(result);if(status==PlacementResult.Status.SELECTED)students.markPlaced(admin,studentId,true);List<Application> matching=applications.getAllApplications(admin).stream().filter(a->a.getStudentId().equals(studentId)&&a.getJobId().equals(jobId)).toList();if(!matching.isEmpty()){Application.Status applicationStatus=status==PlacementResult.Status.SELECTED?Application.Status.SELECTED:status==PlacementResult.Status.REJECTED?Application.Status.REJECTED:matching.get(0).getStatus();applications.updateStatus(admin,matching.get(0).getId(),applicationStatus,"Placement result: "+status);}storage.saveResults(results);return result;}
    public synchronized List<PlacementResult> getForStudent(Student student){if(student==null||student.getRole()!=User.Role.STUDENT||!AuthService.isAuthenticated(student))throw new SecurityException("Student login is required.");return results.stream().filter(r->r.getStudentId().equals(student.getId())).toList();}
    public synchronized List<PlacementResult> getAll(Admin admin){AdminService.requireAdmin(admin);return new ArrayList<>(results);}
}
