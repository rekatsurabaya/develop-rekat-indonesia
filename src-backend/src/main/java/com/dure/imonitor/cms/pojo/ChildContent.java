package com.dure.imonitor.cms.pojo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.dure.imonitor.core.dto.BaseDocument;

import lombok.Data;

@Data
public class ChildContent extends BaseDocument implements Serializable {

	
	private Long contentId;
	private Long parentId;
	private String parentName;
	private String contentName;
	private List<Content> contentList;
	private Boolean hasChild = Boolean.FALSE;
	private Boolean isactive = Boolean.TRUE;
	private Boolean socialEnable = Boolean.TRUE;
	private Boolean isPinData = Boolean.FALSE;
	private Boolean likeEnable = Boolean.TRUE;
	private Boolean commentEnable = Boolean.TRUE;
	
	public ChildContent() {
		
	}



	public ChildContent(Long contentId, Long parentId, String parentName, String contentName, List<Content> contentList,
			Boolean hasChild, Boolean isactive, Boolean socialEnable,Boolean isPinData,Boolean likeEnable,Boolean commentEnable, Date createdDate,Date lastModifiedDate) {
		this.contentId = contentId;
		this.parentId = parentId;
		this.parentName = parentName;
		this.contentName = contentName;
		this.contentList = contentList;
		this.hasChild = hasChild;
		this.isactive = isactive;
		this.socialEnable = socialEnable;
		this.isPinData = isPinData;
		this.likeEnable = likeEnable;
		this.commentEnable = commentEnable;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
	
}
