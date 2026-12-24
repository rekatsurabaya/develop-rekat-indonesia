package com.dure.imonitor.getinvolved.pojo;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class ServiceDetails {

    private Long languageId;
    private String name;
    private String description;
    private String status;
    private String channelType;
	private Location location;
	private String iconUrl;
	private Boolean isTransferEnabled = Boolean.FALSE;
	private Boolean sectionEnabled = Boolean.FALSE;
	private String orientationLevel;
	private Boolean isAIspecific = Boolean.FALSE;
	private String serviceInfo;
	private Boolean communityService = Boolean.FALSE;
	private Boolean isMapLegendsDynamic = Boolean.FALSE;
    private Map<String,Integer> mapLegendInfo;
    private List<String> audioURL;
    private Boolean visibleOnApp = Boolean.TRUE;
    private Boolean isPopUpEnable = Boolean.FALSE;
    private String iconUrlMobile;
    private String colourCode;
    private Boolean isPopUpEnableForQues = Boolean.FALSE;
    private Boolean specialService = Boolean.FALSE;//
    private UserRegistrationQuestionOptionData userRegistrationFilterData;
	
	
	
}
