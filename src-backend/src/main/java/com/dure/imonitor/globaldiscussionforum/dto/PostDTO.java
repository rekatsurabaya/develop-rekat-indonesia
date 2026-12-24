
package com.dure.imonitor.globaldiscussionforum.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class PostDTO extends BaseDTO {

	private Long id;
	
	private Long globalForumId;

	private String communityId;
	
	private Long userId;

	private String userName;

	private Long languageId;

	private Boolean isactive;

	private String content;

	public PostDTO(Long id, Long globalForumId, String communityId, Long userId, String userName, Long languageId, Boolean isactive,
			String content, Date createdDate) {
		this.globalForumId = globalForumId;
		this.communityId = communityId;
		this.userId = userId;
		this.userName = userName;
		this.languageId = languageId;
		this.isactive = isactive;
		this.content = content;
		this.createdDate = createdDate;
	}

}
