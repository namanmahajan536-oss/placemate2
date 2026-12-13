package service;

import model.*;
import util.FileStorage;
import util.IdGenerator;
import util.ValidationUtil;
import java.util.*;

/** Admin account maintenance and facade for the placement office's CRUD actions. */
public class AdminService {
    private final FileStorage storage;private final List<Admin> admins;private final StudentService students;private final CompanyService companies;private final EmployeeService employees;private final JobService jobs;
    public AdminService(FileStorage storage,StudentService students,CompanyService companies,EmployeeService employees,JobService jobs){this.storage=storage;this.students=students;this.companies=companies;this.employees=employees;this.jobs=jobs;admins=storage.loadAdmins();}
    public synchronized List<Admin> getAdmins(Admin actor){requireAdmin(actor);return new ArrayList<>(admins);}
    public synchronized Admin addAdmin(Admin actor,String username,String hash,String name,String email,String department){requireAdmin(actor);ValidationUtil.email(email);if(admins.stream().anyMatch(a->a.getUsername().equalsIgnoreCase(username)))throw new IllegalArgumentException("Admin username already exists.");Admin a=new Admin(IdGenerator.nextId("ADM"),username,hash,name,email,department);admins.add(a);storage.saveAdmins(admins);return a;}
    public synchronized void deleteAdmin(Admin actor,String id){requireAdmin(actor);if(admins.size()<2)throw new IllegalStateException("The last admin cannot be deleted.");if(actor.getId().equals(id))throw new IllegalArgumentException("You cannot delete your own admin account.");admins.removeIf(a->a.getId().equals(id));storage.saveAdmins(admins);}
    public List<Student> viewStudents(Admin a){requireAdmin(a);return students.getAll();}
    public Student addStudent(Admin a,String username,String hash,String name,String email,String roll,String branch,double cgpa,int year,int backlogs){requireAdmin(a);ensureUniqueUsername(username);return students.addStudent(a,username,hash,name,email,roll,branch,cgpa,year,backlogs);}
    public void updateStudent(Admin a,String id,String name,String email,String branch,double cgpa,int year,int backlogs){requireAdmin(a);students.updateStudent(a,id,name,email,branch,cgpa,year,backlogs);}
    public void deleteStudent(Admin a,String id){requireAdmin(a);students.deleteStudent(a,id);}
    public Company addCompany(Admin a,String name,String industry,String location,String website,String email){requireAdmin(a);return companies.addCompany(a,name,industry,location,website,email);}
    public void updateCompany(Admin a,String id,String name,String industry,String location,String website,String email){requireAdmin(a);companies.updateCompany(a,id,name,industry,location,website,email);}
    public void deleteCompany(Admin a,String id){requireAdmin(a);companies.deleteCompany(a,id);}
    public Employee addEmployee(Admin a,String username,String hash,String name,String email,String company,String title,Employee.EmployeeType type){requireAdmin(a);ensureUniqueUsername(username);return employees.addEmployee(a,username,hash,name,email,company,title,type);}
    public void deleteEmployee(Admin a,String id){requireAdmin(a);employees.deleteEmployee(a,id);}
    public void updateEmployee(Admin a,String id,String name,String email,String company,String title,Employee.EmployeeType type){requireAdmin(a);employees.updateEmployee(a,id,name,email,company,title,type);}
    public List<Company> viewCompanies(Admin a){requireAdmin(a);return companies.getAllForAdmin(a);}
    public Job addJob(Admin a,String company,String title,String desc,String role,String location,double pkg,double cgpa,List<String> branches,int backlogs,int year,String deadline){requireAdmin(a);return jobs.addJob(a,company,title,desc,role,location,pkg,cgpa,branches,backlogs,year,deadline);}
    public void updateJob(Admin a,String id,String title,String desc,String role,String location,double pkg,double cgpa,List<String> branches,int backlogs,int year,String deadline){requireAdmin(a);jobs.updateJob(a,id,title,desc,role,location,pkg,cgpa,branches,backlogs,year,deadline);}
    public void deleteJob(Admin a,String id){requireAdmin(a);jobs.deleteJob(a,id);}
    public void setEligibility(Admin a,String id,double cgpa,List<String> branches,int backlogs,int year){requireAdmin(a);jobs.setEligibility(a,id,cgpa,branches,backlogs,year);}
    public static void requireAdmin(Admin actor){if(actor==null||actor.getRole()!=User.Role.ADMIN||!AuthService.isAuthenticated(actor))throw new SecurityException("An authenticated admin account is required.");}
    private void ensureUniqueUsername(String username){String value=ValidationUtil.requireText(username,"Username");if(students.getByUsername(value)!=null||employees.getAll().stream().anyMatch(e->e.getUsername().equalsIgnoreCase(value))||admins.stream().anyMatch(e->e.getUsername().equalsIgnoreCase(value)))throw new IllegalArgumentException("Username already exists.");}
}
