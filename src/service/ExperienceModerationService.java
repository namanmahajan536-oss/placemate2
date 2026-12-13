package service;

import model.*;
import java.util.List;

/** Admin review entry point for pending employee experiences. */
public class ExperienceModerationService {
    private final ExperienceService experiences;
    public ExperienceModerationService(ExperienceService experiences){this.experiences=experiences;}
    public List<InterviewExperience> getPending(Admin admin){AdminService.requireAdmin(admin);return experiences.getPending(admin);}
    public List<InterviewExperience> getApproved(Admin admin){AdminService.requireAdmin(admin);return experiences.getApproved(admin);}
    public void approve(Admin admin,String id,String note){AdminService.requireAdmin(admin);experiences.moderate(admin,id,InterviewExperience.ModerationStatus.APPROVED,note);}
    public void reject(Admin admin,String id,String reason){AdminService.requireAdmin(admin);if(reason==null||reason.isBlank())throw new IllegalArgumentException("Please provide a rejection reason.");experiences.moderate(admin,id,InterviewExperience.ModerationStatus.REJECTED,reason);}
}
