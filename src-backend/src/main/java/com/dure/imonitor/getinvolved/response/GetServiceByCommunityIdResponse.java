package com.dure.imonitor.getinvolved.response;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.Location;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetServiceByCommunityIdResponse {

    
	private Long id;
    private String communityId;
    private String name;
    private String status;
    private String channelType;
	private Location location;
	private String description;
	private String iconUrl;
	private Long sequenceId;
	private Boolean isActive;
	private Boolean timeActive;
	private Long timeValue;
	private String timeUnit;
	private Boolean isTransferEnabled = Boolean.FALSE;
	private Long openCount=0l;
	private Long resolvedCount=0l;
	private Boolean isEnableResponderNotificaions = Boolean.FALSE;
	private Boolean isSectionEnable = Boolean.FALSE;
	private Boolean isAIspecific = Boolean.FALSE;
	private String serviceInfo;
	private Boolean communityService = Boolean.FALSE;
	private List<String>audioURL;
	private Boolean visibleOnApp = Boolean.TRUE;
	private Boolean isPopUpEnable = Boolean.FALSE;
    private Boolean isPopUpEnableForQues;
    private Boolean specialService;
    private String colourCode;
}
