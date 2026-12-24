package com.dure.imonitor.getconnected.response;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class GetForumChatGroupByCommunityIdResponse {
	
	private Long id;

    private String communityId;

    private String groupName;
    
    private String label;
    
    private String urlOfIcon;
    
    private Boolean isModeratorRequired;
    
    private Boolean isactive;
    
    private Integer moderatorRoleId;
	
	private String moderatorRoleType;
	
	private String moderatorName;
	
	private Long moderatorUserId;
	
	private Boolean isForumOpen;
	
	private String forumDescription;
	
	private String organisation;
	
	private Boolean isPinned;
	
	private Boolean isVoiceNoteEnabled = Boolean.FALSE;
	
	private Boolean pollEnable = Boolean.FALSE;

}
