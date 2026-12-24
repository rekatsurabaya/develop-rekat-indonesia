package com.dure.imonitor.cms.pojo;

import com.dure.imonitor.core.constants.Constants;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ContentType {

	private Long contentId;
	private String contentType;
	private String contentName;
	private Long viewId = Constants.DEFAULT_VIEW_TYPE_ID;
	private String viewType = Constants.DEFAULT_VIEW_TYPE;
	private Boolean isactive;
}
