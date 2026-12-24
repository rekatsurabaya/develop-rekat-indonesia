package com.dure.imonitor.cms.request;

import java.util.List;

import com.dure.imonitor.cms.pojo.ChildContent;
import com.dure.imonitor.cms.pojo.Content;

import lombok.Data;

@Data
public class AddContentFromDashboardRequest {

	private Long id;
	private String communityId;
	private Long contentId;
	private Long parentId;
	private String parentName;
	private String contentName;
	private String contentType;
	private List<Content> contentList;
	private List<ChildContent> childs;
	private Boolean hasChild;
	private Integer languageId;
	private Boolean copyToOtherLanguages = Boolean.FALSE;
	private Boolean socialEnable = Boolean.TRUE;
	private Boolean dateWiseData = Boolean.FALSE;
	private Boolean isPinData = Boolean.FALSE;
	private Boolean likeEnable = Boolean.FALSE;
	private Boolean commentEnable = Boolean.FALSE;
	private Boolean enableAdminElearning = Boolean.FALSE;
}