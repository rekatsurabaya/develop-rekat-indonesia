package com.dure.imonitor.getconnected.request;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.user.model.User;

import lombok.Data;

@Data
public class AddForumChatGroupRequest {
	private String communityId;
	private String groupName;
	private String iconUrl;
	private Long groupCreatedBy;
	private List<User> forumChatGroupUsers;
	private Integer languageId = Constants.DEFAULT_LANGUAGE_ID.intValue();
	private String label;
	private Boolean isactive;
	private Boolean isModeratorRequired = Boolean.FALSE;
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
}
