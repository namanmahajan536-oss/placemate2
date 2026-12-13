package service;

import model.*;
import java.util.*;

/** Calculates concise placement summaries from persisted domain records. */
public class StatisticsService {
    private final StudentService students;private final ApplicationService applications;private final ResultService results;private final CompanyService companies;private final JobService jobs;
    public StatisticsService(StudentService students,ApplicationService applications,ResultService results,CompanyService companies,JobService jobs){this.students=students;this.applications=applications;this.results=results;this.companies=companies;this.jobs=jobs;}
    public Map<String,Object> calculateSummary(Admin admin){AdminService.requireAdmin(admin);List<Student> all=students.getAll();List<PlacementResult> placements=results.getAll(admin);Set<String> placed=new HashSet<>();Map<String,Integer> companyCounts=new TreeMap<>();double sum=0,high=0;int offers=0;for(PlacementResult r:placements)if(r.getStatus()==PlacementResult.Status.SELECTED){placed.add(r.getStudentId());offers++;sum+=r.getPackageLpa();high=Math.max(high,r.getPackageLpa());Company c=companies.findCompany(r.getCompanyId());companyCounts.merge(c.getName(),1,Integer::sum);}int applicationCount=applications.getAllApplications(admin).size();Map<String,Object> out=new LinkedHashMap<>();out.put("Total registered students",all.size());out.put("Total companies",companies.getAllForAdmin(admin).size());out.put("Total jobs",jobs.getAll().size());out.put("Total applications",applicationCount);out.put("Total selected students",placed.size());out.put("Placement percentage",all.isEmpty()?"0.0%":String.format(Locale.ROOT,"%.1f%%",placed.size()*100.0/all.size()));out.put("Unplaced students",Math.max(0,all.size()-placed.size()));out.put("Selected offers",offers);out.put("Average package LPA",offers==0?0.0:Math.round(sum/offers*100.0)/100.0);out.put("Highest package LPA",high);out.put("Selections by company",companyCounts);return out;}
}
