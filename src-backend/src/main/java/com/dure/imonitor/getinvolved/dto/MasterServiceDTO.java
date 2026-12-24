package com.dure.imonitor.getinvolved.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.getinvolved.pojo.Location;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class MasterServiceDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Long serviceId;
	private Long languageId;
	private String name;
	private String description;
	private String status;
	private String channelType;
	private Location location;
	private String iconUrl;
    private Boolean isActive;
    private Long sequenceId;
	private Boolean isTransferEnabled = Boolean.FALSE;
	private Boolean isSectionEnabled = Boolean.FALSE;
	private String orientationLevel;
	private Boolean isAIspecific = Boolean.FALSE;
	private String serviceInfo;
	private Boolean communityService = Boolean.FALSE;
	private Boolean isMapLegendsDynamic = Boolean.FALSE;
    private Map<String,Integer> mapLegendInfo;
    private List<String> audioURL;
    private Boolean visibleOnApp= Boolean.TRUE;
    private Boolean isPopUpEnable = Boolean.FALSE;
    private Boolean isPopUpEnableForQues;
    private Boolean specialService;
    private String iconUrlMobile;
    private String colourCode;
    private List<RegistrationInfoFilter> registrationInfoFilter;
	private UserRegistrationQuestionOptionData userRegistrationFilterData;

	public MasterServiceDTO(Long id, String communityId, Long serviceId, Long languageId, String name,
			String description, String status, String channelType, Location location, String iconUrl, Boolean isActive, Long sequenceId
			,Boolean isTransferEnabled,Boolean isSectionEnabled,String orientationLevel,Boolean isAIspecific,String serviceInfo,Boolean communityService,
			Boolean isMapLegendsDynamic,Map<String,Integer> mapLegendInfo,Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy,List<String>audioURL,Boolean visibleOnApp,Boolean isPopUpEnable,Boolean isPopUpEnableForQues,Boolean specialService,String iconUrlMobile,String colourCode,
			 List<RegistrationInfoFilter> registrationInfoFilter,UserRegistrationQuestionOptionData userRegistrationFilterData) {
		this.id = id;
		this.communityId = communityId;
		this.serviceId = serviceId;
		this.languageId = languageId;
		this.name = name;
		this.description = description;
		this.status = status;
		this.channelType = channelType;
		this.location = location;
		this.iconUrl = iconUrl;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.isTransferEnabled = isTransferEnabled;
		this.isSectionEnabled = isSectionEnabled;
		this.orientationLevel = orientationLevel;
		this.isAIspecific = isAIspecific;
		this.serviceInfo = serviceInfo;
		this.communityService = communityService;
		this.isMapLegendsDynamic = isMapLegendsDynamic;
		this.mapLegendInfo = mapLegendInfo;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.audioURL = audioURL;
		this.visibleOnApp = visibleOnApp;
		this.isPopUpEnable = isPopUpEnable;
		this.isPopUpEnableForQues = isPopUpEnableForQues;
		this.specialService = specialService;
		this.iconUrlMobile = iconUrlMobile;
		this.colourCode = colourCode;
		this.registrationInfoFilter= registrationInfoFilter;
		this.userRegistrationFilterData = userRegistrationFilterData;
	}
}
