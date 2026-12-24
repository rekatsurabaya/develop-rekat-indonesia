package com.dure.imonitor.user.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.community.pojo.Region;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.ExternalUser;
import com.dure.imonitor.user.pojo.ForumApprovalDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.NotificationIndicator;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.UserLocationDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Document(collection = "user")
@AllArgsConstructor
public class User extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "user_sequence";
	
	@Transient
	 public static final String SERIAL_ID = "serial_id_sequence";  //generating seq for UNAIDS functionality of registering users from excel
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private String userName;

	@NotNull
	private String userType;

	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	
	private String password;
	
	LocalDate passwordDate;
	
	private String pin;
	
	private String mobilePin;
	
	private Boolean firstMobileLogin = Boolean.TRUE;
	
	private int loginCount;
	
	private LocalDate loginPinDate;
	
	private Boolean firstPinLogin = Boolean.TRUE;
	
	private Boolean dashBoardLogin = Boolean.FALSE;
	
	private Boolean pinExpired = Boolean.FALSE;
	private LinkedList<String> oldPasswordList;
	

	@NotNull
	private Profile profile;

	@NotNull
	private Long roleId;

	@NotNull
	private String roleType;

	@NotNull
	private Boolean isRegistered;

	private String verificationCode;
	
	 private String socialUID;
	 
	 private String serviceType;
	
	private DeviceDetails deviceDetails;
	
	private CommunicationDetails communicationDetails; //map
	
	private Long preferredLangugeId = Constants.DEFAULT_LANGUAGE_ID;
	
	private Boolean isActive = Boolean.TRUE;

    private LocationDetails locationDetails;

    private List<ForumApprovalDetails> forumDetails; 
	
	private Boolean firstTimeLogin = Boolean.TRUE;
	
	private Integer countOfMsgs = 0;
	
	private Boolean externalUserFlag = Boolean.FALSE;
	
    private ExternalUser externalUser;
    
    private Long imonProviderId;
    
    private List<CommunicationDetails> communicationDetailLst = new ArrayList<CommunicationDetails>(); // added to handle multiple channels
    
    private Boolean locationFlag = Boolean.FALSE;
    
    private UserLocationDetails userLocationDetails;
    
    private Map<String,String> socialChannelDetails;
    
    private List<Region> communityRegionList;
    
    private Boolean regionFlag = Boolean.FALSE;
    
    private Boolean socialMediaFlag = Boolean.FALSE;
    
    private Boolean deleteAccountFlag=Boolean.FALSE;    //added for account deleted feature
    
    private NearmeDetails nearmeDetails;
    
    private Long healthWorkerId;
    
    private Boolean isUserBlocked = Boolean.FALSE;
    
    private Boolean isUserApproved = Boolean.FALSE; 		// gnp plus specific changes
    
    private NotificationIndicator notificationIndicator;
    
    private Boolean isUserDeclined = Boolean.FALSE;			// gnp plus specific changes
    
    private String cihrStatus;                               //cihr specific changes
    
    private Boolean laporTBUserFlag=Boolean.FALSE;			//added this flag to recognize users created by excel upload functionality of LaporTb
    
    @JsonFormat(pattern = Constants.DATE_FORMAT)
    private Date lastModifiedDateCihr;
    
    private List<CaseStatus> cihrStatusHistory;
    
    private String dataSourceId;
    
    private boolean skip;
    
    private String globalForumCountry;
    
    private Set<Long> reportedUsers;
    
    private Long indexUserId;
    
    private boolean isIndexUser;
    
    private boolean selfOnboardedHousehold;
    
    private String surveyDistrict;// for AMR 
    
    private String surveyFacility; // for AMR 
    
    public User(Long id, String userName, String userType, String communityId, Profile profile, Long roleId, String roleType, String verificationCode,
				DeviceDetails deviceDetails,CommunicationDetails communicationDetails,Long preferredLangugeId,LocationDetails locationDetails,String createdBy) {

    	this.id = id;
		this.userName = userName;
		this.userType = userType;
    	this.communityId = communityId;
    	this.profile = profile;
    	this.roleId = roleId;
    	this.roleType = roleType;
    	this.verificationCode = verificationCode;
    	this.deviceDetails = deviceDetails;
    	this.communicationDetails = communicationDetails;
    	this.preferredLangugeId = preferredLangugeId;
    	this.locationDetails = locationDetails;
    	this.createdBy = createdBy;
    	this.lastModifiedBy = createdBy;
    	this.isRegistered = Boolean.TRUE;
    }

	public User(long id, String email, String communityId, Long roleId, String roleType,
			String generateRandomPassword,LinkedList<String> oldPasswordList) {

		this.id = id;
		this.userName = email;
		this.communityId = communityId;
		this.roleId = roleId;
		this.roleType = roleType;
		this.password = generateRandomPassword;
		this.oldPasswordList = oldPasswordList;
	}
	
	public User(long id, String email, String communityId, Long roleId, String roleType,
			String generateRandomPassword,LinkedList<String> oldPasswordList,Boolean locationFlag,UserLocationDetails userLocationDetails) {

		this.id = id;
		this.userName = email;
		this.communityId = communityId;
		this.roleId = roleId;
		this.roleType = roleType;
		this.password = generateRandomPassword;
		this.oldPasswordList = oldPasswordList;
		this.locationFlag = locationFlag;
		this.userLocationDetails = userLocationDetails;
	}

	public User(Long id, String userName, String userType, String communityId, Profile profile, Long roleId, String roleType, String verificationCode,
			DeviceDetails deviceDetails,CommunicationDetails communicationDetails,Long preferredLangugeId,LocationDetails locationDetails,Boolean externalUserFlag,ExternalUser externalUser,String createdBy, boolean skip) {

	this.id = id;
	this.userName = userName;
	this.userType = userType;
	this.communityId = communityId;
	this.profile = profile;
	this.roleId = roleId;
	this.roleType = roleType;
	this.verificationCode = verificationCode;
	this.deviceDetails = deviceDetails;
	this.communicationDetails = communicationDetails;
	this.preferredLangugeId = preferredLangugeId;
	this.locationDetails = locationDetails;
	this.createdBy = createdBy;
	this.lastModifiedBy = createdBy;
	this.isRegistered = Boolean.TRUE;
	this.externalUserFlag = externalUserFlag;
	this.externalUser = externalUser;
	this.skip = skip;
	}
	
	public UserDTO getUserDTO() {
		return new UserDTO(id, userName, userType, communityId, password, profile, roleId, roleType, isRegistered, verificationCode, deviceDetails,
				locationDetails,forumDetails,communicationDetails,isActive,countOfMsgs,externalUserFlag,externalUser,imonProviderId,locationFlag,userLocationDetails,socialChannelDetails,communityRegionList,regionFlag,socialMediaFlag,nearmeDetails,healthWorkerId,isUserBlocked,isUserApproved,isUserDeclined,createdDate, lastModifiedDate, createdBy, lastModifiedBy,notificationIndicator);
	}
	
	
public User() {}

public User(Long id, @NotNull String userName, @NotNull String userType, @NotBlank @Size(max = 20) String communityId,
		String password, LocalDate passwordDate, String pin, String mobilePin, Boolean firstMobileLogin, int loginCount,
		LocalDate loginPinDate, Boolean firstPinLogin, Boolean dashBoardLogin, Boolean pinExpired,
		LinkedList<String> oldPasswordList, @NotNull Profile profile, @NotNull Long roleId, @NotNull String roleType,
		@NotNull Boolean isRegistered, String verificationCode, String socialUID, String serviceType,
		DeviceDetails deviceDetails, CommunicationDetails communicationDetails, Long preferredLangugeId,
		Boolean isActive, LocationDetails locationDetails, List<ForumApprovalDetails> forumDetails,
		Boolean firstTimeLogin, Integer countOfMsgs, Boolean externalUserFlag, ExternalUser externalUser,
		Long imonProviderId, List<CommunicationDetails> communicationDetailLst, Boolean locationFlag,
		UserLocationDetails userLocationDetails, Map<String, String> socialChannelDetails) {
	super();
	this.id = id;
	this.userName = userName;
	this.userType = userType;
	this.communityId = communityId;
	this.password = password;
	this.passwordDate = passwordDate;
	this.pin = pin;
	this.mobilePin = mobilePin;
	this.firstMobileLogin = firstMobileLogin;
	this.loginCount = loginCount;
	this.loginPinDate = loginPinDate;
	this.firstPinLogin = firstPinLogin;
	this.dashBoardLogin = dashBoardLogin;
	this.pinExpired = pinExpired;
	this.oldPasswordList = oldPasswordList;
	this.profile = profile;
	this.roleId = roleId;
	this.roleType = roleType;
	this.isRegistered = isRegistered;
	this.verificationCode = verificationCode;
	this.socialUID = socialUID;
	this.serviceType = serviceType;
	this.deviceDetails = deviceDetails;
	this.communicationDetails = communicationDetails;
	this.preferredLangugeId = preferredLangugeId;
	this.isActive = isActive;
	this.locationDetails = locationDetails;
	this.forumDetails = forumDetails;
	this.firstTimeLogin = firstTimeLogin;
	this.countOfMsgs = countOfMsgs;
	this.externalUserFlag = externalUserFlag;
	this.externalUser = externalUser;
	this.imonProviderId = imonProviderId;
	this.communicationDetailLst = communicationDetailLst;
	this.locationFlag = locationFlag;
	this.userLocationDetails = userLocationDetails;
	this.socialChannelDetails = socialChannelDetails;
	
}


}
