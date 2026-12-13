package model;

import java.io.Serializable;
public class Company implements Serializable {
    private static final long serialVersionUID=1L;
    private String id,name,industry,location,website,contactEmail;
    private boolean active=true;
    public Company(String id,String name,String industry,String location,String website,String contactEmail){this.id=id;this.name=name;this.industry=industry;this.location=location;this.website=website;this.contactEmail=contactEmail;}
    public String getId(){return id;} public void setId(String v){id=v;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getIndustry(){return industry;} public void setIndustry(String v){industry=v;} public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getWebsite(){return website;} public void setWebsite(String v){website=v;} public String getContactEmail(){return contactEmail;} public void setContactEmail(String v){contactEmail=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
    @Override public String toString(){return id+" | "+name+" | "+industry+" | "+location;}
}
