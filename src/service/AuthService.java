package service;

import model.*;
import util.FileStorage;
import util.IdGenerator;
import util.ValidationUtil;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.*;

/** Registration, password verification, and role-aware authentication. */
public class AuthService {
    private final FileStorage storage;
    private final List<Student> students;
    private final List<Admin> admins;
    private final List<Employee> employees;
    private final Map<String,User> sessions=new HashMap<>();
    private static final Set<User> ACTIVE_USERS=Collections.newSetFromMap(new IdentityHashMap<>());
    public AuthService(FileStorage storage){this.storage=storage;students=storage.loadStudents();admins=storage.loadAdmins();employees=storage.loadEmployees();if(admins.isEmpty()){admins.add(new Admin(IdGenerator.nextId("ADM"),"admin",hash("admin123"),"Placement Admin","admin@campus.local","Training & Placement"));storage.saveAdmins(admins);}}
    public synchronized User login(String username,String password,User.Role role){ValidationUtil.requireText(username,"Username");ValidationUtil.requireText(password,"Password");if(role==null)throw new IllegalArgumentException("Choose an account type.");students.clear();students.addAll(storage.loadStudents());employees.clear();employees.addAll(storage.loadEmployees());admins.clear();admins.addAll(storage.loadAdmins());List<? extends User> pool=switch(role){case STUDENT->students;case ADMIN->admins;case EMPLOYEE,RECRUITER->employees;};for(User user:pool)if(user.getUsername().equalsIgnoreCase(username.trim())&&verify(password,user.getPasswordHash())&&user.getRole()==role){synchronized(ACTIVE_USERS){ACTIVE_USERS.add(user);}sessions.put(UUID.randomUUID().toString(),user);return user;}throw new SecurityException("Invalid username, password, or account type.");}
    public synchronized Student registerStudent(String username,String password,String name,String email,String roll,String branch,double cgpa,int year,int backlogs){
        uniqueUsername(username);ValidationUtil.requireText(password,"Password");if(password.length()<8)throw new IllegalArgumentException("Password must have at least 8 characters.");ValidationUtil.requireText(name,"Name");ValidationUtil.email(email);ValidationUtil.requireText(roll,"Roll number");ValidationUtil.requireText(branch,"Branch");ValidationUtil.cgpa(cgpa);ValidationUtil.nonNegative(backlogs,"Backlogs");
        if(students.stream().anyMatch(s->s.getRollNumber().equalsIgnoreCase(roll.trim())))throw new IllegalArgumentException("Roll number already exists.");Student student=new Student(IdGenerator.nextId("STU"),username.trim(),hash(password),name.trim(),email.trim(),roll.trim(),branch.trim().toUpperCase(),cgpa,year,backlogs);students.add(student);storage.saveStudents(students);return student;
    }
    public synchronized Employee registerEmployee(String username,String password,String name,String email,String companyId,String designation,Employee.EmployeeType type,CompanyService companies){
        uniqueUsername(username);ValidationUtil.requireText(password,"Password");if(password.length()<8)throw new IllegalArgumentException("Password must have at least 8 characters.");if(type!=Employee.EmployeeType.EMPLOYEE)throw new SecurityException("Recruiter accounts must be registered by an admin.");ValidationUtil.email(email);companies.requireActiveCompany(companyId);Employee employee=new Employee(IdGenerator.nextId("EMP"),username.trim(),hash(password),ValidationUtil.requireText(name,"Name"),email.trim(),companyId,ValidationUtil.requireText(designation,"Designation"),type);employees.add(employee);storage.saveEmployees(employees);return employee;
    }
    public synchronized void logout(User user){if(user!=null)synchronized(ACTIVE_USERS){ACTIVE_USERS.remove(user);}sessions.values().removeIf(value->value==user);}
    public synchronized boolean isActive(User user){return isAuthenticated(user);}
    public static boolean isAuthenticated(User user){synchronized(ACTIVE_USERS){return user!=null&&ACTIVE_USERS.contains(user);}}
    public synchronized List<Admin> getAdmins(){return new ArrayList<>(admins);}
    public static String hashPassword(String password){ValidationUtil.requireText(password,"Password");if(password.length()<8)throw new IllegalArgumentException("Password must have at least 8 characters.");return hash(password);}
    private void uniqueUsername(String name){ValidationUtil.requireText(name,"Username");students.clear();students.addAll(storage.loadStudents());admins.clear();admins.addAll(storage.loadAdmins());employees.clear();employees.addAll(storage.loadEmployees());if(students.stream().anyMatch(u->u.getUsername().equalsIgnoreCase(name.trim()))||admins.stream().anyMatch(u->u.getUsername().equalsIgnoreCase(name.trim()))||employees.stream().anyMatch(u->u.getUsername().equalsIgnoreCase(name.trim())))throw new IllegalArgumentException("Username already exists.");}
    private static String hash(String password){try{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);byte[] key=derive(password.toCharArray(),salt);return Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(key);}catch(Exception ex){throw new IllegalStateException("Password hashing failed.",ex);}}
    private static boolean verify(String password,String stored){try{String[] parts=stored.split(":");return parts.length==2&&java.security.MessageDigest.isEqual(Base64.getDecoder().decode(parts[1]),derive(password.toCharArray(),Base64.getDecoder().decode(parts[0])));}catch(Exception ex){return false;}}
    private static byte[] derive(char[] password,byte[] salt)throws Exception{PBEKeySpec spec=new PBEKeySpec(password,salt,120000,256);try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}finally{spec.clearPassword();Arrays.fill(password,'\0');}}
}
