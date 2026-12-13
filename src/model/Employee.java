package model;

/** Employee account; RECRUITER employees can manage their company's vacancies. */
public class Employee extends User {
    private static final long serialVersionUID = 1L;
    public enum EmployeeType { EMPLOYEE, RECRUITER }
    private String companyId, designation;
    private EmployeeType employeeType;
    public Employee(String id,String username,String hash,String name,String email,String companyId,String designation,EmployeeType type){super(id,username,hash,name,email,type==EmployeeType.RECRUITER?Role.RECRUITER:Role.EMPLOYEE);this.companyId=companyId;this.designation=designation;employeeType=type;}
    public String getCompanyId(){return companyId;} public void setCompanyId(String v){companyId=v;}
    public String getDesignation(){return designation;} public void setDesignation(String v){designation=v;}
    public EmployeeType getEmployeeType(){return employeeType;} public void setEmployeeType(EmployeeType v){employeeType=v;setRole(v==EmployeeType.RECRUITER?Role.RECRUITER:Role.EMPLOYEE);}
    @Override public String getDisplayName(){return getFullName()+" - "+designation;}
}
