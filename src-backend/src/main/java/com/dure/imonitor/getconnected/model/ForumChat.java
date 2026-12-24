package com.dure.imonitor.getconnected.model;

import java.util.Date;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getconnected.dto.ForumChatDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
@NoArgsConstructor
@Data
@Document(collection = "forum_chat")
public class ForumChat extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "forum_chat_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	@NotNull
	private String groupName;
	
	private String label;

	private String iconUrl;

	private Integer languageId;

	private Boolean isModeratorRequired;
	
	private Boolean isactive = Boolean.TRUE;
	
	private Integer moderatorRoleId;
	
	private String moderatorRoleType;
	
	private String moderatorName;
	
	private Long moderatorUserId;
	
	private Boolean isForumOpen = Boolean.TRUE;
	
	private String forumDescription;
	private String organisation;
	private Boolean isPinned=Boolean.FALSE;
	private Boolean isVoiceNoteEnabled = Boolean.FALSE;
	
	private Boolean pollEnable = Boolean.FALSE;

	public ForumChatDTO getForumChatDTO() {
		return new ForumChatDTO(id, communityId, groupName, label, iconUrl, languageId, isModeratorRequired, isactive,
				moderatorRoleId,moderatorRoleType,moderatorName,moderatorUserId,isForumOpen,
				createdDate, lastModifiedDate,createdBy, lastModifiedBy, forumDescription,organisation,isPinned,isVoiceNoteEnabled,pollEnable);
	}

	public ForumChat(Long id, String communityId, String groupName, String label, String iconUrl, Integer languageId, Boolean isModeratorRequired, Boolean isactive,
			Boolean isForumOpen,String forumDescription, String organisation, Date createdDate,Date lastModifiedDate,Boolean isPinned,Boolean isVoiceNoteEnabled,
			Boolean pollEnable) {
		this.id = id;
		this.communityId = communityId;
		this.groupName = groupName;
		this.label = label;
		this.iconUrl = iconUrl;
		this.languageId = languageId;
		this.isModeratorRequired = isModeratorRequired;
		this.isactive = isactive;
		this.isForumOpen = isForumOpen;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.forumDescription = forumDescription;
		this.organisation=organisation;
		this.isPinned=isPinned;
		this.isVoiceNoteEnabled = isVoiceNoteEnabled;
		this.pollEnable = pollEnable;
		
	}
	public ForumChat(Long id, String communityId, String groupName, String label, String iconUrl, Integer languageId, Boolean isModeratorRequired, Boolean isactive,
			Boolean isForumOpen,String forumDescription, String organisation, Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.groupName = groupName;
		this.label = label;
		this.iconUrl = iconUrl;
		this.languageId = languageId;
		this.isModeratorRequired = isModeratorRequired;
		this.isactive = isactive;
		this.isForumOpen = isForumOpen;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.forumDescription = forumDescription;
		this.organisation=organisation;
		
		
	}

}
