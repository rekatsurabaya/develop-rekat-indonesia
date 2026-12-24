package com.dure.imonitor.getconnected.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class ForumChatGroupUsersDTO extends BaseDTO {

	private Long id;

    private String communityId;

    private Long forumchatid;
    
    private JSONArray forumChatGroupUsers;
    
   public ForumChatGroupUsersDTO(Long id, String communityId, Long forumchatid, JSONArray forumChatGroupUsers, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.forumchatid = forumchatid;
		this.forumChatGroupUsers = forumChatGroupUsers;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
