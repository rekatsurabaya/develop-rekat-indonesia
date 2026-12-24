package com.dure.imonitor.user.pojo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.community.pojo.Region;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegInfoWrapper extends BaseDocument {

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

    private LocalDate passwordDate;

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

    private Map<String, String> socialChannelDetails;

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

    private UserRegistrationInfo registrationInfoList;

    public UserRegInfoWrapper(User user, UserRegistrationInfo registrationInfoList) {
        this.id = user.getId();
        this.userName = user.getUserName();
        this.userType = user.getUserType();
        this.communityId = user.getCommunityId();
        this.password = user.getPassword();
        this.passwordDate = user.getPasswordDate();
        this.pin = user.getPin();
        this.mobilePin = user.getMobilePin();
        this.firstMobileLogin = user.getFirstMobileLogin();
        this.loginCount = user.getLoginCount();
        this.loginPinDate = user.getLoginPinDate();
        this.firstPinLogin = user.getFirstPinLogin();
        this.dashBoardLogin = user.getDashBoardLogin();
        this.pinExpired = user.getPinExpired();
        this.oldPasswordList = user.getOldPasswordList();
        this.profile = user.getProfile();
        this.roleId = user.getRoleId();
        this.roleType = user.getRoleType();
        this.isRegistered = user.getIsRegistered();
        this.verificationCode = user.getVerificationCode();
        this.socialUID = user.getSocialUID();
        this.serviceType = user.getServiceType();
        this.deviceDetails = user.getDeviceDetails();
        this.communicationDetails = user.getCommunicationDetails();
        this.preferredLangugeId = user.getPreferredLangugeId();
        this.isActive = user.getIsActive();
        this.locationDetails = user.getLocationDetails();
        this.forumDetails = user.getForumDetails();
        this.firstTimeLogin = user.getFirstTimeLogin();
        this.countOfMsgs = user.getCountOfMsgs();
        this.externalUserFlag = user.getExternalUserFlag();
        this.externalUser = user.getExternalUser();
        this.imonProviderId = user.getImonProviderId();
        this.communicationDetailLst = user.getCommunicationDetailLst();
        this.locationFlag = user.getLocationFlag();
        this.userLocationDetails = user.getUserLocationDetails();
        this.socialChannelDetails = user.getSocialChannelDetails();
        this.communityRegionList = user.getCommunityRegionList();
        this.regionFlag = user.getRegionFlag();
        this.socialMediaFlag = user.getSocialMediaFlag();
        this.deleteAccountFlag = user.getDeleteAccountFlag();
        this.nearmeDetails = user.getNearmeDetails();
        this.healthWorkerId = user.getHealthWorkerId();
        this.isUserBlocked = user.getIsUserBlocked();
        this.isUserApproved = user.getIsUserApproved();
        this.notificationIndicator = user.getNotificationIndicator();
        this.isUserDeclined = user.getIsUserDeclined();
        this.cihrStatus = user.getCihrStatus();
        this.laporTBUserFlag = user.getLaporTBUserFlag();
        this.lastModifiedDateCihr = user.getLastModifiedDateCihr();
        this.cihrStatusHistory = user.getCihrStatusHistory();
        this.dataSourceId = user.getDataSourceId();
        this.skip = user.isSkip();
        this.globalForumCountry = user.getGlobalForumCountry();
        this.reportedUsers = user.getReportedUsers();
        this.indexUserId = user.getIndexUserId();
        this.createdDate = user.getCreatedDate(); 
        this.lastModifiedDate = user.getLastModifiedDate();
        this.createdBy = user.getCreatedBy();
        this.lastModifiedBy = user.getLastModifiedBy();
        this.registrationInfoList = registrationInfoList;
    }
}
