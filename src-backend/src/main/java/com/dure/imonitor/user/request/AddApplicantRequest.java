package com.dure.imonitor.user.request;

import java.util.Date;

import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.ExternalUser;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class AddApplicantRequest {

    private String userName;
    private String userType;
    private String communityId;
    private Profile profile;
    private DeviceDetails deviceDetails;
    private CommunicationDetails communicationDetails;
    private Long preferredLanguageId;
    private String verificationCode;
    private String socialUID;
    private String serviceType;
    private RegistrationInfoList registrationInfoList;
    private Boolean geoLocation = Boolean.FALSE;
    private Boolean externalUserFlag = Boolean.FALSE;
    private ExternalUser externalUser;
	private String relation;
	private Boolean isSelfEnrollment = Boolean.TRUE;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date reqCreatedDate;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date reqLastModifiedDate;
	private String password;
	private Boolean healthWorkerFlag = Boolean.FALSE;
	private Long healthWorkerId;
	private Long surveyId;  // added for UNAIDS
    private Boolean laporTBUserFlag=Boolean.FALSE;
    private String dataSourceId;
    private boolean skip= Boolean.FALSE;
    private String globalForumCountry;
    private Long indexUserId;
    private Long roleId;
	
}
