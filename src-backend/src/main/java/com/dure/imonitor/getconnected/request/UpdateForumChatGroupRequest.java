package com.dure.imonitor.getconnected.request;

import java.util.List;

import com.dure.imonitor.user.model.User;

import lombok.Data;


@Data
public class UpdateForumChatGroupRequest {
	private Long id;
	private String communityId;
	private String groupName;
	private String label;
	private String iconUrl;
	private Long groupCreatedBy;
	private List<User> forumChatGroupUsers;
	private Integer languageId;
	private Boolean isModeratorRequired = Boolean.FALSE;
	private Boolean isactive;
	private Integer moderatorRoleId;
	private String moderatorRoleType;
	private String moderatorName;
	private Long moderatorUserId;
	private Boolean isForumOpen = Boolean.TRUE;
	private String forumDescription;
	private String organisation;
	private Boolean isVoiceNoteEnabled = Boolean.FALSE;
	private Boolean pollEnable = Boolean.FALSE;
		
	
}
