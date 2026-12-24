package com.dure.imonitor.cms.response;

import java.util.List;

import lombok.Data;
@Data
public class ContentHierarchyFilerListResponse {
	private Long ParentId;

	private Long contentId;

	private String contentName;

	private Boolean haschild;

	List<ContentHierarchyFilerListResponse> childContents;
}
