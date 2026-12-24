package com.dure.imonitor.user.response;

import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.NotificationIndicator;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfoList;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetUserProfileResponse {

	private Long userId;
	private String socialUID;
	private String userName;
	private String userType;
	private Long roleId;
	private String roleType;
	private String communityId;
	private CommunicationDetails communicationDetails;
	private Profile profile;
	private Long preferredLanguageId;
	private RegistrationInfoList registrationInfoList;
	private LocationDetails locationDetails;
	private String globalForumCountry;
	private NotificationIndicator notificationIndicator;
}
