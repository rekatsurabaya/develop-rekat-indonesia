package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.getinvolved.pojo.Location;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetServiceByIdResponse {

	private Long id;
	private String communityId;
	private Long langugageId;
	private String name;
	private String status;
	private String channelType;
	private Location location;
	private String description;
	private String iconUrl;
	private Long sequenceId;
	private Boolean isTransferEnabled = Boolean.FALSE;
	private Boolean isSectionEnabled  = Boolean.FALSE;
	private Boolean isAIspecific = Boolean.FALSE;
	private String serviceInfo;
	private Boolean communityService = Boolean.FALSE;
	private Boolean isMapLegendsDynamic = Boolean.FALSE;
    private Map<String,Integer> mapLegendInfo;
    private List<String> audioURL;
    private Boolean visibleOnApp;
    private Boolean isPopUpEnable = Boolean.FALSE;
    private Boolean isPopUpEnableForQues;
    private Boolean specialService;
    private String iconUrlMobile;
    private String colourCode;
    private List<RegistrationInfoFilter> registrationInfoFilter;
    private UserRegistrationQuestionOptionData userRegistrationFilterData;
}
