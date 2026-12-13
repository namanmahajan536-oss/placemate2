package service;

import model.*;
import util.FileStorage;
import util.ValidationUtil;
import java.util.*;

/** Student profile lookup, updates, and admin CRUD. */
public class StudentService {
    private final FileStorage storage; private final List<Student> students;
    public StudentService(FileStorage storage){this.storage=storage;students=storage.loadStudents();}
    private void refresh(){students.clear();students.addAll(storage.loadStudents());}
    public synchronized List<Student> getAll(){refresh();return new ArrayList<>(students);}
    public synchronized Student getById(String id){refresh();return students.stream().filter(s->s.getId().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Student not found."));}
    public synchronized Student getByUsername(String name){refresh();return students.stream().filter(s->s.getUsername().equalsIgnoreCase(name)).findFirst().orElse(null);}
    public synchronized void updateProfile(Student actor,String email,String branch,double cgpa,int year,int backlogs){if(actor==null||actor.getRole()!=User.Role.STUDENT||!AuthService.isAuthenticated(actor))throw new SecurityException("Student login is required.");Student s=getById(actor.getId());ValidationUtil.email(email);ValidationUtil.requireText(branch,"Branch");ValidationUtil.cgpa(cgpa);ValidationUtil.nonNegative(backlogs,"Backlogs");s.setEmail(email.trim());s.setBranch(branch.trim().toUpperCase());s.setCgpa(cgpa);s.setGraduationYear(year);s.setActiveBacklogs(backlogs);storage.saveStudents(students);}
    public synchronized Student addStudent(Admin admin,String username,String hash,String name,String email,String roll,String branch,double cgpa,int year,int backlogs){requireAdmin(admin);refresh();if(students.stream().anyMatch(s->s.getRollNumber().equalsIgnoreCase(roll)))throw new IllegalArgumentException("Roll number already exists.");ValidationUtil.email(email);ValidationUtil.cgpa(cgpa);Student s=new Student(util.IdGenerator.nextId("STU"),username,hash,name,email,roll,branch,cgpa,year,backlogs);students.add(s);storage.saveStudents(students);return s;}
    public synchronized void deleteStudent(Admin admin,String id){requireAdmin(admin);Student s=getById(id);students.remove(s);storage.saveStudents(students);}
    public synchronized void markPlaced(Admin admin,String id,boolean placed){requireAdmin(admin);getById(id).setPlaced(placed);storage.saveStudents(students);}
    public synchronized void updateStudent(Admin admin,String id,String name,String email,String branch,double cgpa,int year,int backlogs){requireAdmin(admin);Student s=getById(id);ValidationUtil.email(email);ValidationUtil.cgpa(cgpa);s.setFullName(ValidationUtil.requireText(name,"Name"));s.setEmail(email);s.setBranch(ValidationUtil.requireText(branch,"Branch").toUpperCase());s.setCgpa(cgpa);s.setGraduationYear(year);s.setActiveBacklogs(backlogs);storage.saveStudents(students);}
    private void requireAdmin(Admin a){AdminService.requireAdmin(a);}
}
