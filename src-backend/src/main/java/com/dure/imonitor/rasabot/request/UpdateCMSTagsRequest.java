package com.dure.imonitor.rasabot.request;

import java.util.List;

import lombok.Data;

@Data
public class UpdateCMSTagsRequest {
	private Long id;
	private String communityId;
	private long contentId;
	private String contentName;
	private List<String> tags;
	private Integer languageId;
	private Boolean isactive = Boolean.TRUE;
}
