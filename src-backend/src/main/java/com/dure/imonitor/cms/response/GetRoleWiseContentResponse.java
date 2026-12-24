package com.dure.imonitor.cms.response;

import java.util.List;

import com.dure.imonitor.cms.pojo.Content;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class GetRoleWiseContentResponse {

	private Long id;
	private String communityId;
	private Long contentId;
	private String contentName;
//	private String componentType;
//	private String componentStyle;
	private List<Content> contentList;
	private List<ChildContentResponse> childs;
	private Integer languageid;
	private Long totalViews;
	private Long totalLikes;
	private Long totalComments; 
	private String parentName;
	private Boolean isLiked;
	private Boolean likeEnable;
	private Boolean commentEnable;
	private Boolean enableAdminElearning;
	
}
