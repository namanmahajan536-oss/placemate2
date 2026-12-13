package service;

import model.*;
import util.FileStorage;
import util.IdGenerator;
import util.ValidationUtil;
import java.time.LocalDate;
import java.util.*;

/** Employee-owned experience editing and approved experience search for students. */
public class ExperienceService {
    private final FileStorage storage;
    private final List<InterviewExperience> experiences;
    private final EmployeeService employees;
    private final CompanyService companies;

    public ExperienceService(FileStorage storage,EmployeeService employees,CompanyService companies){this.storage=storage;this.employees=employees;this.companies=companies;experiences=storage.loadExperiences();}

    public synchronized InterviewExperience submitExperience(Employee actor,String companyId,String role,String interviewPeriod,
            String difficulty,String description,String tips,List<String> technical,List<String> hr,List<String> rounds){
        requireEmployee(actor);
        Employee owner=employees.requireEmployee(actor.getId());
        if(!owner.getCompanyId().equals(companyId))throw new SecurityException("Submit an experience for your assigned company.");
        Company company=companies.requireActiveCompany(companyId);
        validate(role,interviewPeriod,difficulty,description,tips,technical,hr,rounds);
        if(isDuplicate(owner.getId(),companyId,role,interviewPeriod,null))throw new IllegalArgumentException("You already submitted an experience for this company, role, and interview period.");
        InterviewExperience experience=new InterviewExperience(IdGenerator.nextId("EXP"),owner.getId(),companyId,company.getName(),
                role.trim(),LocalDate.now().toString(),interviewPeriod.trim(),difficulty.toUpperCase(Locale.ROOT),description.trim(),
                tips.trim(),technical,hr,rounds);
        experiences.add(experience);storage.saveExperiences(experiences);return experience;
    }

    public synchronized List<InterviewExperience> getOwnExperiences(Employee actor){
        requireEmployee(actor);
        return experiences.stream().filter(e->e.getEmployeeId().equals(actor.getId())).toList();
    }

    public synchronized void updateOwnExperience(Employee actor,String id,String role,String interviewPeriod,String difficulty,
            String description,String tips,List<String> technical,List<String> hr,List<String> rounds){
        requireEmployee(actor);
        InterviewExperience experience=find(id);
        requireOwner(actor,experience);
        validate(role,interviewPeriod,difficulty,description,tips,technical,hr,rounds);
        if(isDuplicate(actor.getId(),experience.getCompanyId(),role,interviewPeriod,id))throw new IllegalArgumentException("Another submission already has this company, role, and interview period.");
        experience.setJobRole(role.trim());experience.setInterviewPeriod(interviewPeriod.trim());experience.setDifficulty(difficulty.toUpperCase(Locale.ROOT));
        experience.setExperienceDescription(description.trim());experience.setPreparationTips(tips.trim());
        experience.setTechnicalQuestions(technical);experience.setHrQuestions(hr);experience.setRounds(rounds);
        // Edited content must be reviewed again before students can see it.
        experience.setModerationStatus(InterviewExperience.ModerationStatus.PENDING);experience.setModerationNote("");
        storage.saveExperiences(experiences);
    }

    public synchronized void deleteOwnExperience(Employee actor,String id){
        requireEmployee(actor);InterviewExperience experience=find(id);requireOwner(actor,experience);
        experiences.remove(experience);storage.saveExperiences(experiences);
    }

    public synchronized List<InterviewExperience> searchApproved(Student student,String companyQuery,String role){
        if(student==null||student.getRole()!=User.Role.STUDENT||!AuthService.isAuthenticated(student))throw new SecurityException("Only logged-in students can view experiences.");
        String company=companyQuery==null?"":companyQuery.trim().toLowerCase(Locale.ROOT);
        String jobRole=role==null?"":role.trim().toLowerCase(Locale.ROOT);
        return experiences.stream().filter(e->e.getModerationStatus()==InterviewExperience.ModerationStatus.APPROVED)
                .filter(e->company.isEmpty()||e.getCompanyId().equalsIgnoreCase(company)||(e.getCompanyName()!=null&&e.getCompanyName().toLowerCase(Locale.ROOT).contains(company)))
                .filter(e->jobRole.isEmpty()||e.getJobRole().toLowerCase(Locale.ROOT).contains(jobRole)).toList();
    }

    public synchronized List<InterviewExperience> getPending(Admin admin){AdminService.requireAdmin(admin);return experiences.stream().filter(e->e.getModerationStatus()==InterviewExperience.ModerationStatus.PENDING).toList();}
    public synchronized List<InterviewExperience> getApproved(Admin admin){AdminService.requireAdmin(admin);return experiences.stream().filter(e->e.getModerationStatus()==InterviewExperience.ModerationStatus.APPROVED).toList();}

    public synchronized void moderate(Admin admin,String id,InterviewExperience.ModerationStatus status,String note){
        AdminService.requireAdmin(admin);
        if(status!=InterviewExperience.ModerationStatus.APPROVED&&status!=InterviewExperience.ModerationStatus.REJECTED)throw new IllegalArgumentException("Choose approve or reject.");
        InterviewExperience experience=find(id);experience.setModerationStatus(status);experience.setModerationNote(note==null?"":note.trim());storage.saveExperiences(experiences);
    }

    public synchronized InterviewExperience find(String id){return experiences.stream().filter(e->e.getId().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Experience not found."));}

    private boolean isDuplicate(String employeeId,String companyId,String role,String period,String excludingId){
        return experiences.stream().anyMatch(e->!Objects.equals(e.getId(),excludingId)&&e.getEmployeeId().equals(employeeId)
                &&e.getCompanyId().equals(companyId)&&e.getJobRole().equalsIgnoreCase(role.trim())
                &&e.getInterviewPeriod()!=null&&e.getInterviewPeriod().equalsIgnoreCase(period.trim()));
    }
    private void validate(String role,String period,String difficulty,String description,String tips,List<String> technical,List<String> hr,List<String> rounds){
        ValidationUtil.requireText(role,"Job role");String cleanPeriod=ValidationUtil.requireText(period,"Interview date or approximate period");
        if(cleanPeriod.length()>100)throw new IllegalArgumentException("Interview period must be 100 characters or fewer.");
        ValidationUtil.oneOf(difficulty,"difficulty","EASY","MEDIUM","HARD");ValidationUtil.requireText(description,"Experience description");
        ValidationUtil.requireText(tips,"Preparation tips");ValidationUtil.listHasText(technical,"technical question");ValidationUtil.listHasText(hr,"HR question");
        ValidationUtil.listHasText(rounds,"interview round");if(rounds.size()>20)throw new IllegalArgumentException("An experience can contain at most 20 rounds.");
    }
    private void requireOwner(Employee actor,InterviewExperience experience){if(!experience.getEmployeeId().equals(actor.getId()))throw new SecurityException("Employees can only change their own experiences.");}
    private void requireEmployee(Employee employee){if(employee==null||!AuthService.isAuthenticated(employee)||(employee.getRole()!=User.Role.EMPLOYEE&&employee.getRole()!=User.Role.RECRUITER))throw new SecurityException("Employee login is required.");}
}
