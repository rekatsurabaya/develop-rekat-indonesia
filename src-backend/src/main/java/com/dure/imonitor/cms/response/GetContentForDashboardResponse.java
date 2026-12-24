package com.dure.imonitor.cms.response;

import java.util.List;

import com.dure.imonitor.cms.pojo.ChildContent;
import com.dure.imonitor.cms.pojo.Content;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetContentForDashboardResponse {
	
	private Long id;
	private String communityId;
	private Long contentId;
	private Long parentId;
	private String contentName;
	private List<Content> contentList;
	private List<ChildContent> childs;
	private Integer languageId;
	private Boolean isactive;
	private Boolean socialEnable;
	private Boolean isPinData;
	private Boolean likeEnable;
	private Boolean commentEnable;

}

