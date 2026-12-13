package service;

import model.*;
import util.FileStorage;
import util.IdGenerator;
import util.ValidationUtil;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Schedules interviews without overlapping interview times for the same student. */
public class InterviewService {
    private final FileStorage storage;private final List<Interview> interviews;private final ApplicationService applications;private final JobService jobs;
    public InterviewService(FileStorage storage,ApplicationService applications,JobService jobs){this.storage=storage;this.applications=applications;this.jobs=jobs;interviews=storage.loadInterviews();}
    public synchronized Interview schedule(Admin admin,String applicationId,String date,String time,String round,String mode,String location){AdminService.requireAdmin(admin);Application app=applications.find(applicationId);validateDateTime(date,time);ensureNoConflict(app.getStudentId(),null,date,time);Interview i=new Interview(IdGenerator.nextId("INT"),app.getId(),app.getStudentId(),app.getJobId(),date,time,ValidationUtil.requireText(round,"Round"),ValidationUtil.requireText(mode,"Mode"),ValidationUtil.requireText(location,"Location"));interviews.add(i);storage.saveInterviews(interviews);applications.updateStatus(admin,app.getId(),Application.Status.INTERVIEW,"Interview scheduled: "+date+" "+time);return i;}
    public synchronized List<Interview> getForStudent(Student student){if(student==null||student.getRole()!=User.Role.STUDENT||!AuthService.isAuthenticated(student))throw new SecurityException("Student login is required.");return interviews.stream().filter(i->i.getStudentId().equals(student.getId())).toList();}
    public synchronized List<Interview> getAll(Admin admin){AdminService.requireAdmin(admin);return new ArrayList<>(interviews);}
    public synchronized void update(Admin admin,String id,String status,String feedback){AdminService.requireAdmin(admin);Interview i=find(id);ValidationUtil.oneOf(status,"interview status","SCHEDULED","COMPLETED","CANCELLED");i.setStatus(status.toUpperCase());i.setFeedback(feedback.trim());storage.saveInterviews(interviews);}
    public synchronized void updateDetails(Admin admin,String id,String date,String time,String round,String mode,String location,String status,String feedback){AdminService.requireAdmin(admin);Interview interview=find(id);ValidationUtil.oneOf(status,"interview status","SCHEDULED","COMPLETED","CANCELLED");if("SCHEDULED".equalsIgnoreCase(status)){validateDateTime(date,time);ensureNoConflict(interview.getStudentId(),interview.getId(),date,time);}else{ValidationUtil.date(date);validateTime(time);}String cleanRound=ValidationUtil.requireText(round,"Round"),cleanMode=ValidationUtil.requireText(mode,"Mode"),cleanLocation=ValidationUtil.requireText(location,"Location");interview.setDate(date);interview.setTime(time);interview.setRoundName(cleanRound);interview.setMode(cleanMode);interview.setLocation(cleanLocation);interview.setStatus(status.toUpperCase(Locale.ROOT));interview.setFeedback(feedback==null?"":feedback.trim());storage.saveInterviews(interviews);}
    public synchronized Interview find(String id){return interviews.stream().filter(i->i.getId().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Interview not found."));}
    private void validateDateTime(String date,String time){ValidationUtil.date(date);if(LocalDate.parse(date).isBefore(LocalDate.now()))throw new IllegalArgumentException("Interview date cannot be in the past.");validateTime(time);}
    private void validateTime(String time){ValidationUtil.requireText(time,"Time");try{LocalTime.parse(time,DateTimeFormatter.ofPattern("HH:mm"));}catch(RuntimeException ex){throw new IllegalArgumentException("Time must use 24-hour HH:MM format.");}}
    private void ensureNoConflict(String studentId,String excludeId,String date,String time){if(interviews.stream().anyMatch(i->!i.getId().equals(excludeId)&&i.getStudentId().equals(studentId)&&i.getDate().equals(date)&&i.getTime().equals(time)&&"SCHEDULED".equals(i.getStatus())))throw new IllegalArgumentException("Student already has an interview at that time.");}
}
