package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfoList;

import lombok.Data;

@Data
public class AssistedUsersFromPayloadRequest {

       
		private Boolean alreadyRegistered= Boolean.FALSE;
	    private Long userId;
	    
	    private Long id;
	    
	    private String communityId;
	    
	    private Long preferredLanguageId;
	    
	    private Boolean healthWorkerFlag;
	    
	    private Long healthWorkerId;
	    
	    private Boolean geoLocation;
	    
	    private String userType;
	    
	    private List<OfflineSurveyData> offlineSurvey;
	    
	    private List<OfflineServiceData> offlineService;
	    
	    private RegistrationInfoList registrationInfoList;
	    
	    private Profile profile;
	    
	    private DeviceDetails deviceDetails;
	    
	    private CommunicationDetails communicationDetails;

	
}
