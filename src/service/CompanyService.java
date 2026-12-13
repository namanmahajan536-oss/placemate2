package service;

import model.*;
import util.FileStorage;
import util.IdGenerator;
import util.ValidationUtil;
import java.util.*;

/** Company directory and protected company administration. */
public class CompanyService {
    private final FileStorage storage; private final List<Company> companies;
    public CompanyService(FileStorage storage){this.storage=storage;companies=storage.loadCompanies();}
    public synchronized List<Company> getAllCompanies(){return companies.stream().filter(Company::isActive).toList();}
    public synchronized List<Company> getAllForAdmin(Admin admin){requireAdmin(admin);return new ArrayList<>(companies);}
    public synchronized boolean isActive(String id){return companies.stream().anyMatch(c->c.getId().equals(id)&&c.isActive());}
    public synchronized Company findCompany(String id){return companies.stream().filter(c->c.getId().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Company not found."));}
    public synchronized Company requireActiveCompany(String id){Company c=findCompany(id);if(!c.isActive())throw new IllegalArgumentException("Company is inactive.");return c;}
    public synchronized Company addCompany(Admin admin,String name,String industry,String location,String website,String email){requireAdmin(admin);ValidationUtil.requireText(name,"Company name");ValidationUtil.email(email);if(companies.stream().anyMatch(c->c.getName().equalsIgnoreCase(name.trim())))throw new IllegalArgumentException("Company already exists.");Company c=new Company(IdGenerator.nextId("COMP"),name.trim(),industry.trim(),location.trim(),website.trim(),email.trim());companies.add(c);storage.saveCompanies(companies);return c;}
    public synchronized void updateCompany(Admin admin,String id,String name,String industry,String location,String website,String email){requireAdmin(admin);Company c=findCompany(id);String cleanName=ValidationUtil.requireText(name,"Name");if(companies.stream().anyMatch(other->!other.getId().equals(id)&&other.getName().equalsIgnoreCase(cleanName)))throw new IllegalArgumentException("Another company already uses that name.");ValidationUtil.email(email);c.setName(cleanName);c.setIndustry(ValidationUtil.requireText(industry,"Industry"));c.setLocation(ValidationUtil.requireText(location,"Location"));c.setWebsite(website==null?"":website.trim());c.setContactEmail(email.trim());storage.saveCompanies(companies);}
    public synchronized void deleteCompany(Admin admin,String id){requireAdmin(admin);Company c=findCompany(id);c.setActive(false);storage.saveCompanies(companies);}
    private void requireAdmin(Admin a){AdminService.requireAdmin(a);}
}
