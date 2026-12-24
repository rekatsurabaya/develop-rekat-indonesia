package com.dure.imonitor.community.request;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.community.pojo.LayoutDetails;
import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class AddCommunitySectionLinkingRequest {
	private Long id;
	private String communityId;
	private Long sectionId;
	private String sectionName;
	private Map<String,List<LayoutDetails>> layoutMap = new LinkedHashMap<>();
	private LinkedHashMap<String,String> keyValueMap = new LinkedHashMap<>();
	private Boolean isActive = Boolean.TRUE;
	private Boolean userConsentFlag = Boolean.TRUE;
	private Boolean feedbackMobileFlag = Boolean.TRUE;
	private Boolean feedbackDesktopFlag = Boolean.TRUE;
	private Long templateId;
	private String appVersion = Constants.APP_VERSION;
	private Boolean forceUpdate = Boolean.FALSE;
	private Boolean softUpdate = Boolean.FALSE;
	private Long userReportingThreshold;
	private String forceUpdateText;
	private Integer imageSize;
	private Integer videoSize;
}
