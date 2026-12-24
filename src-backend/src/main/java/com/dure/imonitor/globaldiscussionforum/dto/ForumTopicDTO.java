package com.dure.imonitor.globaldiscussionforum.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ForumTopicDTO extends BaseDTO {

	private Long id;

	private String communityId;

	private String groupName;

	private String label;

	private Long languageId;

	private Boolean isactive;

	private String forumDescription;

	public ForumTopicDTO(Long id, String communityId, String groupName, String label,
			Long languageId, Boolean isactive, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy, String forumDescription) {
		this.id = id;
		this.communityId = communityId;
		this.groupName = groupName;
		this.label = label;
		this.languageId = languageId;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.forumDescription = forumDescription;
	}

}
