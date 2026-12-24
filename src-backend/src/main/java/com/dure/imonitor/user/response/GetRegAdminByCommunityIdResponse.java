package com.dure.imonitor.user.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.community.pojo.Region;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.NotificationIndicator;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.UserLocationDetails;

import lombok.Data;
@Data
public class GetRegAdminByCommunityIdResponse {
	 private Long id;
	    private String userName;
	    private String nickName;
	    private String avtaar;
	    private Long roleId;
	    private String roleType;
	    private String communityId;
	    private String deviceSerialNumber;
	    private String phoneNumber;
	    private String fcmId;
	    private Profile profile;
	    private Boolean isactive;
	    private Boolean locationFlag;
	    private UserLocationDetails userLocationDetails;
	    private Boolean networkFlag;
	    private Long questionId;
	    private String networkId;
	    private Map<String,String> socialChannelDetails;
	    private List<Region> communityRegionList;
	    private Boolean regionFlag ;
	    private Boolean socialMediaFlag ;
	    private NearmeDetails nearmeDetails;
	    private Long healthWorkerId;
	    private Boolean isUserBlocked;
	    private UserRegistrationInfo registrationInfoList; 
	    private Boolean isUserApproved = Boolean.FALSE;
	    private Boolean isUserDecline = Boolean.FALSE;
	    private NotificationIndicator notificationIndicator;
	    
	    public GetRegAdminByCommunityIdResponse(Long id, String userName, String roleType, String communityId,
				String phoneNumber, Profile profile,Boolean isUserBlocked,UserRegistrationInfo registrationInfoList, Boolean isUserApproved, Boolean isUserDecline) {
			super();
			this.id = id;
			this.userName = userName;
			this.roleType = roleType;
			this.communityId = communityId;
			this.phoneNumber = phoneNumber;
			this.profile = profile;
			this.isUserBlocked = isUserBlocked;
			this.registrationInfoList = registrationInfoList;
			this.isUserApproved = isUserApproved;
			this.isUserDecline = isUserDecline;
		}

}
