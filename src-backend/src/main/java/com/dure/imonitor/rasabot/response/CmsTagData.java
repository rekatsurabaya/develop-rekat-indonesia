package com.dure.imonitor.rasabot.response;

import java.util.List;

import lombok.Data;

@Data
public class CmsTagData {
	private Long contentId;
	private String contentName;
	private List<String> tags;
}
