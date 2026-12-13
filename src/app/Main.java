package app;

import model.*;
import service.*;
import util.*;

/** Application composition root. */
public class Main {
    public static void main(String[] args){
        try {
            FileStorage storage=new FileStorage();
            CompanyService companies=new CompanyService(storage);
            EmployeeService employees=new EmployeeService(storage,companies);
            StudentService students=new StudentService(storage);
            JobService jobs=new JobService(storage,companies,employees);
            EligibilityService eligibility=new EligibilityService();
            ApplicationService applications=new ApplicationService(storage,students,jobs,employees,eligibility);
            InterviewService interviews=new InterviewService(storage,applications,jobs);
            ExperienceService experiences=new ExperienceService(storage,employees,companies);
            ExperienceModerationService moderation=new ExperienceModerationService(experiences);
            ResultService results=new ResultService(storage,students,jobs,companies,applications);
            StatisticsService statistics=new StatisticsService(students,applications,results,companies,jobs);
            AuthService auth=new AuthService(storage);
            AdminService admin=new AdminService(storage,students,companies,employees,jobs);
            new ConsoleMenu(storage,auth,students,admin,employees,companies,jobs,eligibility,applications,interviews,experiences,moderation,results,statistics).run();
        } catch (RuntimeException ex) {
            System.err.println("Application could not start: "+ex.getMessage());
        }
    }
}
