package service;

import model.*;
import util.FileStorage;
import util.ValidationUtil;
import java.util.*;

/** Employee/recruiter profile management and company ownership checks. */
public class EmployeeService {
    private final FileStorage storage; private final List<Employee> employees; private final CompanyService companies;
    public EmployeeService(FileStorage storage,CompanyService companies){this.storage=storage;this.companies=companies;employees=storage.loadEmployees();}
    private void refresh(){employees.clear();employees.addAll(storage.loadEmployees());}
    public synchronized List<Employee> getAll(){refresh();return new ArrayList<>(employees);}
    public synchronized Employee getById(String id){refresh();return employees.stream().filter(e->e.getId().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Employee not found."));}
    public synchronized Employee requireEmployee(String id){return getById(id);}
    public synchronized void updateOwnProfile(Employee actor,String name,String email,String designation){requireEmployeeSession(actor);Employee e=getById(actor.getId());ValidationUtil.email(email);e.setFullName(ValidationUtil.requireText(name,"Name"));e.setEmail(email.trim());e.setDesignation(ValidationUtil.requireText(designation,"Designation"));storage.saveEmployees(employees);}
    public synchronized void selectCompany(Employee actor,String companyId){requireEmployeeSession(actor);Employee e=getById(actor.getId());if(e.getEmployeeType()==Employee.EmployeeType.RECRUITER)throw new SecurityException("Recruiter company assignment can only be changed by an admin.");companies.requireActiveCompany(companyId);e.setCompanyId(companyId);storage.saveEmployees(employees);}
    public synchronized Employee addEmployee(Admin admin,String username,String hash,String name,String email,String companyId,String designation,Employee.EmployeeType type){requireAdmin(admin);refresh();companies.requireActiveCompany(companyId);ValidationUtil.requireText(username,"Username");ValidationUtil.requireText(hash,"Password hash");ValidationUtil.email(email);ValidationUtil.requireText(name,"Name");ValidationUtil.requireText(designation,"Designation");if(type==null)throw new IllegalArgumentException("Choose an employee type.");Employee e=new Employee(util.IdGenerator.nextId("EMP"),username.trim(),hash,name.trim(),email.trim(),companyId,designation.trim(),type);employees.add(e);storage.saveEmployees(employees);return e;}
    public synchronized void updateEmployee(Admin admin,String id,String name,String email,String companyId,String designation,Employee.EmployeeType type){requireAdmin(admin);Employee employee=getById(id);companies.requireActiveCompany(companyId);ValidationUtil.email(email);ValidationUtil.requireText(name,"Name");ValidationUtil.requireText(designation,"Designation");if(type==null)throw new IllegalArgumentException("Choose an employee type.");employee.setFullName(name.trim());employee.setEmail(email.trim());employee.setCompanyId(companyId);employee.setDesignation(designation.trim());employee.setEmployeeType(type);storage.saveEmployees(employees);}
    public synchronized void deleteEmployee(Admin admin,String id){requireAdmin(admin);employees.remove(getById(id));storage.saveEmployees(employees);}
    public synchronized boolean ownsCompany(Employee actor,String companyId){Employee e=getById(actor.getId());return e.getCompanyId().equals(companyId);}
    public synchronized void requireRecruiterForCompany(Employee actor,String companyId){requireEmployeeSession(actor);Employee e=getById(actor.getId());if(e.getEmployeeType()!=Employee.EmployeeType.RECRUITER||!e.getCompanyId().equals(companyId))throw new SecurityException("Recruiter access for this company is required.");companies.requireActiveCompany(companyId);}
    private void requireAdmin(Admin a){AdminService.requireAdmin(a);}
    private void requireEmployeeSession(Employee e){if(e==null||!AuthService.isAuthenticated(e)||(e.getRole()!=User.Role.EMPLOYEE&&e.getRole()!=User.Role.RECRUITER))throw new SecurityException("Employee login is required.");}
}
