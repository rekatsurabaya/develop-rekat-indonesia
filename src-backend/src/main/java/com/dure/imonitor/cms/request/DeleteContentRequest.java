package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class DeleteContentRequest {

	private String communityId;
	private Long contentId;
	private Long parentId;
	private Integer languageId;
	private Boolean dateWiseData = Boolean.FALSE;
	
	public DeleteContentRequest(String communityId, Long contentId, Long parentId, Integer languageId,Boolean dateWiseData) {
		this.communityId = communityId;
		this.contentId = contentId;
		this.parentId = parentId;
		this.languageId = languageId;
		this.dateWiseData = dateWiseData;
	}
	
	public DeleteContentRequest(String communityId, Long contentId, Long parentId, Integer languageId) {
		this.communityId = communityId;
		this.contentId = contentId;
		this.parentId = parentId;
		this.languageId = languageId;
	}
	
	public DeleteContentRequest() {}
	
	
}
