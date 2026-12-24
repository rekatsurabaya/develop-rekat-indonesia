package com.dure.imonitor.cms.request;

import java.util.List;

import com.dure.imonitor.cms.pojo.Content;

import lombok.Data;

@Data
public class AddUpdatePinnedCmsDataRequest {
	private String communityId;
	private Long contentId;
	private String contentName;
	private Integer languageId;
	private Boolean isPin = Boolean.FALSE;
	private List<Content> contentList;
	private Boolean hasChild;
	private Long parentId;
	private Boolean isActive = Boolean.TRUE;
	private Boolean likeEnable = Boolean.TRUE ;
	private Boolean commentEnable = Boolean.TRUE ; 
	private Boolean enableAdminElearning = Boolean.FALSE ; 
	
}
