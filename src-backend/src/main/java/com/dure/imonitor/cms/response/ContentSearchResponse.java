package com.dure.imonitor.cms.response;

import java.util.List;

import com.dure.imonitor.cms.pojo.Content;

import lombok.Data;

@Data
public class ContentSearchResponse {
	private Long contentId;
	private Long parentId;
	private String contentName;
	private List<Content> contentList;
}
