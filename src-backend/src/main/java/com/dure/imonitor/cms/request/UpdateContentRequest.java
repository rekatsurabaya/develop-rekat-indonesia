package com.dure.imonitor.cms.request;

import java.util.List;

import com.dure.imonitor.cms.pojo.Content;

import lombok.Data;

@Data
public class UpdateContentRequest {

	private String communityId;
	private Long contentId;
	private Long parentId;
	private String parentName;
	private String contentName;
	private List<Content> contentList;
	private Boolean hasChild;
	private Integer languageId;
	private Boolean socialEnable = Boolean.TRUE;
	private Boolean dateWiseData = Boolean.FALSE;
	private Boolean isPinData = Boolean.FALSE;
	private String organisationName;
	private String country;
	private Boolean likeEnable = Boolean.TRUE;
	private Boolean commentEnable = Boolean.TRUE;
}
