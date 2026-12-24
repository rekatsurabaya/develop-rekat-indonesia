package com.dure.imonitor.user.request;

import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfoList;

import lombok.Data;

@Data
public class UpdateProfileRequest {

	private Long userId;
	private String userName;
	private String userType;
	private String communityId;
	private Long preferredLanguageId;
	private CommunicationDetails communicationDetails;
	private Profile profile;
	private Boolean geoLocation = Boolean.FALSE;
	private LocationDetails locationDetails;
	private RegistrationInfoList registrationInfoList;
	private boolean skip;
	private Long roleId;
	 private Long indexId;
	 private DeviceDetails deviceDetails;
}
