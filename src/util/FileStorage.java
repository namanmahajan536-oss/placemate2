package util;

import model.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Typed file persistence. Writes go to a temporary file before replacing the saved file. */
public class FileStorage {
    private final Path dataDirectory;
    public FileStorage(){this(Paths.get("data"));}
    public FileStorage(Path directory){dataDirectory=directory.toAbsolutePath().normalize();try{Files.createDirectories(dataDirectory);}catch(IOException ex){throw new IllegalStateException("Cannot create data directory: "+dataDirectory,ex);}}
    private synchronized <T> List<T> load(String filename,Class<T> type){
        Path file=dataDirectory.resolve(filename);if(!Files.exists(file))return new ArrayList<>();
        try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(file))){Object value=in.readObject();if(!(value instanceof List<?> records))throw new IOException("Stored data is not a list.");List<T> result=new ArrayList<>();for(Object record:records){if(!type.isInstance(record))throw new IOException("Unexpected record in "+filename);result.add(type.cast(record));}return result;}
        catch(EOFException ex){throw new IllegalStateException("Saved data is incomplete: "+file,ex);}catch(IOException|ClassNotFoundException ex){throw new IllegalStateException("Cannot load saved data: "+file,ex);}
    }
    private synchronized <T> void save(String filename,List<T> records){
        Path target=dataDirectory.resolve(filename),temp=dataDirectory.resolve(filename+".tmp");
        try{Files.createDirectories(dataDirectory);try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(temp,StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING))){out.writeObject(new ArrayList<>(records));out.flush();}try{Files.move(temp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException ex){Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);}}
        catch(IOException ex){try{Files.deleteIfExists(temp);}catch(IOException ignored){}throw new IllegalStateException("Cannot save data: "+target,ex);}
    }
    public List<Student> loadStudents(){return load("students.dat",Student.class);} public void saveStudents(List<Student> v){save("students.dat",v);}
    public List<Admin> loadAdmins(){return load("admins.dat",Admin.class);} public void saveAdmins(List<Admin> v){save("admins.dat",v);}
    public List<Employee> loadEmployees(){return load("employees.dat",Employee.class);} public void saveEmployees(List<Employee> v){save("employees.dat",v);}
    public List<Company> loadCompanies(){return load("companies.dat",Company.class);} public void saveCompanies(List<Company> v){save("companies.dat",v);}
    public List<Job> loadJobs(){return load("jobs.dat",Job.class);} public void saveJobs(List<Job> v){save("jobs.dat",v);}
    public List<Application> loadApplications(){return load("applications.dat",Application.class);} public void saveApplications(List<Application> v){save("applications.dat",v);}
    public List<Interview> loadInterviews(){return load("interviews.dat",Interview.class);} public void saveInterviews(List<Interview> v){save("interviews.dat",v);}
    public List<InterviewExperience> loadExperiences(){return load("experiences.dat",InterviewExperience.class);} public void saveExperiences(List<InterviewExperience> v){save("experiences.dat",v);}
    public List<PlacementResult> loadResults(){return load("results.dat",PlacementResult.class);} public void saveResults(List<PlacementResult> v){save("results.dat",v);}
}
