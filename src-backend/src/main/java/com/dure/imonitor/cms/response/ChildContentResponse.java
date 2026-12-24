package com.dure.imonitor.cms.response;

import java.util.List;

import com.dure.imonitor.cms.pojo.Content;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChildContentResponse {

	private Long contentId;
	private String contentName;
	private List<Content> contentList;
	private Boolean hasChild = Boolean.FALSE;
	private Long totalViews;
	private Long totalLikes;
	private Long totalComments; 
	private Boolean isLiked;

}
