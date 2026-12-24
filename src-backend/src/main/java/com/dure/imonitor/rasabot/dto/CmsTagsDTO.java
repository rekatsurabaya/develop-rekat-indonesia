package com.dure.imonitor.rasabot.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class CmsTagsDTO extends BaseDTO{

	private Long id;
	
	private String communityId;
	
	public long contentId;
	
	public String contentName;
	
	public String tags;
	
	private Integer languageId;

	private Boolean isactive;

	public CmsTagsDTO(Long id, String communityId, long contentId, String contentName, String tags, Integer languageId, Boolean isactive,
			 Date createdDate, Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.contentId = contentId;
		this.contentName = contentName;
		this.tags = tags;
		this.languageId = languageId;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}

	public CmsTagsDTO() {
	}
	
	
	
	
}
