package com.dure.imonitor.cms.response;

import java.util.List;

import com.dure.imonitor.cms.pojo.Content;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContentHierarchyResponse {
	
	private Long ParentId;
	
	private Long contentId;

	private String contentName;

	private Boolean haschild;

	List<ContentHierarchyResponse> childContents;
	private List<Content> contentList;
	private Long totalViews;
	private Long totalLikes;
	private Long totalComments; 


}
