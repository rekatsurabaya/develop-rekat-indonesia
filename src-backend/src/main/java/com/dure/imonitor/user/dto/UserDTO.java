package com.dure.imonitor.user.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.community.pojo.Region;
import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.ExternalUser;
import com.dure.imonitor.user.pojo.ForumApprovalDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.NotificationIndicator;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.UserLocationDetails;

import lombok.Data;

@Datapublic class UserDTO extends BaseDTO {

    private Long id;
    private String userName;
    private String userType;
    private String communityId;
    private String password;
    private Profile profile;
    private Long roleId;
    private String roleType;
    private Boolean isRegistered;
    private String verificationCode;
    private String socialUID;
	private String serviceType;
    private DeviceDetails deviceDetails;
    private LocationDetails locationDetails;
    private CommunicationDetails communicationDetails;
    private Boolean isActive;
    private List<ForumApprovalDetails> forumDetails; 
	private Integer preferredLangugeId;
	private Integer countOfMsgs;
	private Boolean externalUserFlag;
	private ExternalUser externalUser;
	private Long imonProviderId;
	private Boolean locationFlag;
    private UserLocationDetails userLocationDetails;
    private Map<String,String> socialChannelDetails;
    private List<Region> communityRegionList;
    private Boolean regionFlag ;
    private Boolean socialMediaFlag ;
    private NearmeDetails nearmeDetails;
    private Long healthWorkerId;
    private Boolean isUserBlocked;
    private Boolean isUserApproved;
    private Boolean isUserDeclined;
    private NotificationIndicator notificationIndicator;
    
    public UserDTO(Long id, String userName, String userType, String communityId, String password, Profile profile, Long roleId, String roleType,
                   Boolean isRegistered, String verificationCode, DeviceDetails deviceDetails,LocationDetails locationDetails,List<ForumApprovalDetails> forumDetails,CommunicationDetails communicationDetails, Boolean isActive,Integer countOfMsgs,
                   Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {

        this.id = id;
        this.userName = userName;
        this.userType = userType;
        this.communityId = communityId;
        this.password = password;
        this.profile = profile;
        this.roleId = roleId;
        this.roleType = roleType;
        this.isRegistered = isRegistered;
        this.verificationCode = verificationCode;
        this.deviceDetails = deviceDetails;
        this.locationDetails= locationDetails;
        this.forumDetails = forumDetails;
        this.communicationDetails = communicationDetails;
        this.isActive = isActive;
        this.countOfMsgs = countOfMsgs;
        this.createdDate = createdDate;
        this.lastModifiedDate = lastModifiedDate;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
    }
    
    public UserDTO(Long id, String userName, String userType, String communityId, String password, Profile profile, Long roleId, String roleType,
            Boolean isRegistered, String verificationCode, DeviceDetails deviceDetails,LocationDetails locationDetails,List<ForumApprovalDetails> forumDetails,CommunicationDetails communicationDetails, Boolean isActive,Integer countOfMsgs,
            Boolean externalUserFlag,ExternalUser externalUser,Long imonProviderId,Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {

		 this.id = id;
		 this.userName = userName;
		 this.userType = userType;
		 this.communityId = communityId;
		 this.password = password;
		 this.profile = profile;
		 this.roleId = roleId;
		 this.roleType = roleType;
		 this.isRegistered = isRegistered;
		 this.verificationCode = verificationCode;
		 this.deviceDetails = deviceDetails;
		 this.locationDetails= locationDetails;
		 this.forumDetails = forumDetails;
		 this.communicationDetails = communicationDetails;
		 this.isActive = isActive;
		 this.countOfMsgs = countOfMsgs;
		 this.externalUserFlag = externalUserFlag;
		 this.externalUser = externalUser;
		 this.imonProviderId = imonProviderId;
		 this.createdDate = createdDate;
		 this.lastModifiedDate = lastModifiedDate;
		 this.createdBy = createdBy;
		 this.lastModifiedBy = lastModifiedBy;
    }
    
    public UserDTO(Long id, String userName, String userType, String communityId, String password, Profile profile, Long roleId, String roleType,
            Boolean isRegistered, String verificationCode, DeviceDetails deviceDetails,LocationDetails locationDetails,List<ForumApprovalDetails> forumDetails,CommunicationDetails communicationDetails, Boolean isActive,Integer countOfMsgs,
            Boolean externalUserFlag,ExternalUser externalUser,Long imonProviderId,Boolean locationFlag,UserLocationDetails userLocationDetails,Map<String,String> socialChannelDetails,List<Region> communityRegionList,
            Boolean regionFlag,Boolean socialMediaFlag,NearmeDetails nearmeDetails,Long healthWorkerId,
            Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {

		 this.id = id;
		 this.userName = userName;
		 this.userType = userType;
		 this.communityId = communityId;
		 this.password = password;
		 this.profile = profile;
		 this.roleId = roleId;
		 this.roleType = roleType;
		 this.isRegistered = isRegistered;
		 this.verificationCode = verificationCode;
		 this.deviceDetails = deviceDetails;
		 this.locationDetails= locationDetails;
		 this.forumDetails = forumDetails;
		 this.communicationDetails = communicationDetails;
		 this.isActive = isActive;
		 this.countOfMsgs = countOfMsgs;
		 this.externalUserFlag = externalUserFlag;
		 this.externalUser = externalUser;
		 this.imonProviderId = imonProviderId;
		 this.locationFlag = locationFlag;
		 this.userLocationDetails = userLocationDetails;
		 this.socialChannelDetails = socialChannelDetails;
		 this.communityRegionList = communityRegionList;
		 this.regionFlag = regionFlag;
		 this.socialMediaFlag = socialMediaFlag;
		 this.nearmeDetails = nearmeDetails;
		 this.healthWorkerId = healthWorkerId;
		 this.createdDate = createdDate;
		 this.lastModifiedDate = lastModifiedDate;
		 this.createdBy = createdBy;
		 this.lastModifiedBy = lastModifiedBy;
		 
    }
    
    public UserDTO(Long id, String userName, String userType, String communityId, String password, Profile profile, Long roleId, String roleType,
            Boolean isRegistered, String verificationCode, DeviceDetails deviceDetails,LocationDetails locationDetails,List<ForumApprovalDetails> forumDetails,CommunicationDetails communicationDetails, Boolean isActive,Integer countOfMsgs,
            Boolean externalUserFlag,ExternalUser externalUser,Long imonProviderId,Boolean locationFlag,UserLocationDetails userLocationDetails,Map<String,String> socialChannelDetails,List<Region> communityRegionList,
            Boolean regionFlag,Boolean socialMediaFlag,NearmeDetails nearmeDetails,Long healthWorkerId,Boolean isUserBlocked,Boolean isUserApproved,Boolean isUserDeclined,
            Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy,NotificationIndicator notificationIndicator) {

		 this.id = id;
		 this.userName = userName;
		 this.userType = userType;
		 this.communityId = communityId;
		 this.password = password;
		 this.profile = profile;
		 this.roleId = roleId;
		 this.roleType = roleType;
		 this.isRegistered = isRegistered;
		 this.verificationCode = verificationCode;
		 this.deviceDetails = deviceDetails;
		 this.locationDetails= locationDetails;
		 this.forumDetails = forumDetails;
		 this.communicationDetails = communicationDetails;
		 this.isActive = isActive;
		 this.countOfMsgs = countOfMsgs;
		 this.externalUserFlag = externalUserFlag;
		 this.externalUser = externalUser;
		 this.imonProviderId = imonProviderId;
		 this.locationFlag = locationFlag;
		 this.userLocationDetails = userLocationDetails;
		 this.socialChannelDetails = socialChannelDetails;
		 this.communityRegionList = communityRegionList;
		 this.regionFlag = regionFlag;
		 this.socialMediaFlag = socialMediaFlag;
		 this.nearmeDetails = nearmeDetails;
		 this.healthWorkerId = healthWorkerId;
		 this.isUserBlocked = isUserBlocked;
		 this.isUserApproved = isUserApproved;
		 this.isUserDeclined = isUserDeclined;
		 this.createdDate = createdDate;
		 this.lastModifiedDate = lastModifiedDate;
		 this.createdBy = createdBy;
		 this.lastModifiedBy = lastModifiedBy;
		 this.notificationIndicator = notificationIndicator;
		 
    }
    
    public UserDTO() {
	}
   
}
