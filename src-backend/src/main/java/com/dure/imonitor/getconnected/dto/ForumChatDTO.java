package com.dure.imonitor.getconnected.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ForumChatDTO extends BaseDTO{
	
	private Long id;

    private String communityId;

    private String groupName;
    
    private String label;
    
    private String iconUrl;
    
    private Integer languageId;
    
    private Boolean isModeratorRequired = Boolean.TRUE;
    
    private Boolean isactive;
    
    private Integer moderatorRoleId;
	
	private String moderatorRoleType;
	
	private String moderatorName;
	
	private Long moderatorUserId;
	
	private Boolean isForumOpen;
	
	private String forumDescription;
	private String organisation;
	private Boolean isPinned=Boolean.FALSE;
	private Boolean isVoiceNoteEnabled;
	private Boolean pollEnable = Boolean.FALSE;
    
    public ForumChatDTO(Long id, String communityId, String groupName, String label, String iconUrl, Integer languageId, Boolean isModeratorRequired, Boolean isactive ,
    		Integer moderatorRoleId,String moderatorRoleType,String moderatorName,Long moderatorUserId,Boolean isForumOpen,Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy,String forumDescription,String organisation2,Boolean isPinned,Boolean isVoiceNoteEnabled,Boolean pollEnable) {
		this.id = id;
		this.communityId = communityId;
		this.groupName = groupName;
		this.label = label;
		this.iconUrl = iconUrl;
		this.languageId = languageId;
		this.isModeratorRequired = isModeratorRequired;
		this.isactive = isactive;
		this.moderatorRoleId = moderatorRoleId;
		this.moderatorRoleType = moderatorRoleType;
		this.moderatorName = moderatorName;
		this.moderatorUserId = moderatorUserId;
		this.isForumOpen = isForumOpen;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.forumDescription = forumDescription;
		this.organisation=organisation2;
		this.isPinned=isPinned;
		this.isVoiceNoteEnabled = isVoiceNoteEnabled;
		this.pollEnable = pollEnable;
	}
    
    

}
