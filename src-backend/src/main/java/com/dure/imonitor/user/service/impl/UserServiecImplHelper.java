package com.dure.imonitor.user.service.impl;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DateFormatSymbols;
import java.text.Normalizer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TimeZone;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.dure.imonitor.async.service.impl.UserServiceAsyncImpl;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.UserServiceIndicatorData;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.UserServiceIndicatorRepository;
import com.dure.imonitor.cases.request.AddCaseForServiceRequest;
import com.dure.imonitor.cases.request.AddCaseSetSurveyRequest;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.response.GetReportLineListDataResponse;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.cases.service.impl.CaseSetSurveyServiceImpl;
import com.dure.imonitor.cases.util.GlobalFiltersUtil;
import com.dure.imonitor.cms.model.ContentComments;
import com.dure.imonitor.cms.model.ContentData;
import com.dure.imonitor.cms.model.ContentLikes;
import com.dure.imonitor.cms.pojo.FormQuestions;
import com.dure.imonitor.cms.repos.ContentActionsRepository;
import com.dure.imonitor.cms.repos.ContentCommentsRepository;
import com.dure.imonitor.cms.repos.ContentLikesRepository;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.MD5Utils;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getconnected.model.ForumChat;
import com.dure.imonitor.getconnected.model.ReportedUsers;
import com.dure.imonitor.getconnected.repos.ForumChatRepository;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.getinvolved.request.CheckSurveyBasedOnRegistration;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsAppResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionAppResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.getinvolved.service.impl.RegistrationServiceImpl;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterFacilitySurveyLinking;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.nearme.model.GeoCodeParser;
import com.dure.imonitor.rasabot.model.BroadcastNotificationStatus;
import com.dure.imonitor.rasabot.repos.BroadcastNotificationStatusRepository;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.ApplicantBroadCastMessages;
import com.dure.imonitor.user.model.ChannelCountForUser;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.RoleSpecificContent;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserExtensionData;
import com.dure.imonitor.user.model.UserForLiveChat;
import com.dure.imonitor.user.model.UserIndicatorQuestionLinking;
import com.dure.imonitor.user.model.UserQuestionLinking;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.model.UserRelationLinking;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.ContentDataIndicatorInfo;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.ExternalUser;
import com.dure.imonitor.user.pojo.ForumApprovalDetails;
import com.dure.imonitor.user.pojo.HealthWorkerDetails;
import com.dure.imonitor.user.pojo.LiveUserDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.NotificationIndicator;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistratioMappingInfo;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoAnalysis;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.pojo.ResponseForumList;
import com.dure.imonitor.user.pojo.ResponsePendingForumUserList;
import com.dure.imonitor.user.pojo.ServiceIndicatorInfo;
import com.dure.imonitor.user.pojo.SurveyIndicatorInfo;
import com.dure.imonitor.user.pojo.UserIndicatorInfo;
import com.dure.imonitor.user.pojo.UserIndicatorQuestionMapping;
import com.dure.imonitor.user.pojo.UserIndicatorQuestions;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.repos.UserAggregatedDataRepository;
import com.dure.imonitor.user.repos.UserExtensionRepository;
import com.dure.imonitor.user.repos.UserForLiveChatRepository;
import com.dure.imonitor.user.repos.UserIndicatorQuestionLinkingRepository;
import com.dure.imonitor.user.repos.UserQuestionLinkingRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRelationLinkingRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.request.AddUpdateUserIndicatorQuestionMappingRequest;
import com.dure.imonitor.user.request.AddUserForCommunityRequest;
import com.dure.imonitor.user.request.AddUserForLiveChatRequest;
import com.dure.imonitor.user.request.ApplicantIfExistRequest;
import com.dure.imonitor.user.request.BroadcastUserList;
import com.dure.imonitor.user.request.ChangeUserRegistrationMappingRequest;
import com.dure.imonitor.user.request.CheckForumChatIsApprovedRequest;
import com.dure.imonitor.user.request.CommunityExcelGenerationRequest;
import com.dure.imonitor.user.request.ForgotPasswordRequest;
import com.dure.imonitor.user.request.GetAllIndicatorInfoByCommunityIdRequest;
import com.dure.imonitor.user.request.GetApplicantByCommunityIdRequest;
import com.dure.imonitor.user.request.GetApplicantByCommunityIdWithRegistrationFilterRequest;
import com.dure.imonitor.user.request.GetApplicantByFilterRequest;
import com.dure.imonitor.user.request.GetBroadcastMessagesByCommunityIdAndUserIdRequest;
import com.dure.imonitor.user.request.GetCohortCountRequest;
import com.dure.imonitor.user.request.GetCohortCountUserWiseRequest;
import com.dure.imonitor.user.request.GetFacilityListRequest;
import com.dure.imonitor.user.request.GetRegAdminByCommunityRequest;
import com.dure.imonitor.user.request.GetRoleDetailsRequest;
import com.dure.imonitor.user.request.GetTrendSummaryChartRequest;
import com.dure.imonitor.user.request.GetUniqueUserDataChannelWiseRequest;
import com.dure.imonitor.user.request.GetUserCountForDashboardRequest;
import com.dure.imonitor.user.request.GetUserDetailsForBotRequest;
import com.dure.imonitor.user.request.GetUserProfileRequest;
import com.dure.imonitor.user.request.GetUserRegistrationInfoByUserIdRequest;
import com.dure.imonitor.user.request.GetUsersByCommunityIdWithRegistrationFilterRequest;
import com.dure.imonitor.user.request.InactiveUserRequest;
import com.dure.imonitor.user.request.ListApplicantChatApprovalRequest;
import com.dure.imonitor.user.request.OfflineServiceData;
import com.dure.imonitor.user.request.OfflineSurveyData;
import com.dure.imonitor.user.request.ResetPasswordRequest;
import com.dure.imonitor.user.request.UpdateCalenderRemainderForUserRequest;
import com.dure.imonitor.user.request.UpdateProfileRequest;
import com.dure.imonitor.user.request.UpdateUserDetailsForBotRequest;
import com.dure.imonitor.user.request.UpdateUserRoleRequest;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;
import com.dure.imonitor.user.response.AddApplicantResponse;
import com.dure.imonitor.user.response.CommunityExcelGenerationResponse;
import com.dure.imonitor.user.response.GetApplicantByCommunityIdResponse;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import com.dure.imonitor.user.response.GetBroadcastMessagesByCommunityIdAndUserIdResponse;
import com.dure.imonitor.user.response.GetCohortCountResponse;
import com.dure.imonitor.user.response.GetCohortCountUserWiseResponse;
import com.dure.imonitor.user.response.GetRegAdminByCommunityIdResponse;
import com.dure.imonitor.user.response.GetReportedUserListResponse;
import com.dure.imonitor.user.response.GetUserProfileResponse;
import com.dure.imonitor.user.response.GetUserRegistrationAnalysisByChannelTypeResponse;
import com.dure.imonitor.user.response.RegistrationResponse;
import com.dure.imonitor.user.response.SearchUserByNameResponse;
import com.dure.imonitor.userserviceindicator.service.impl.UserServiceIndicatorServiceImpl;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.io.IOException;
import com.mongodb.internal.connection.Time;

import net.sf.json.JSONArray;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;

@Service
public class UserServiecImplHelper {
	
	@Autowired
	private SendGridMailUtility sendgridMailUtility;
	
	@Value("${email.passwordreset.subject}")
	private String registrationSubject;

	@Value("${email.register.from}")
	private String mailFrom;
	
	@Value("${email.reister.from.family:null}")
	private String mailFromFamily;

	@Value("${email.register.footer}")
	private String mailFooter;

	@Value("${email.passwordreset.body}")
	private String mailBody;

	@Value("${email.passwordreset.mailbody:null}")
	private String gnpResetMailBody;
	
	@Value("${email.passwordreset.body.family:null}")
	private String resetPassWordMailBodyFamily;
	
	@Value("${email.passwordreset.kenya.mailbody:null}")
	private String kenyaMailBody;

	@Value("${email.register.mailbody:null}")
	private String gnpRegisterMailBody;
	
	@Value("${email.register.body.family:null}")
	private String emailRegMailBodyFamily;

	@Value("${email.register.gnpsubject:null}")
	private String gnpregistrationSubject;

	@Value("${email.register.gnpfrom:null}")
	private String gnpmailFrom;
	
	@Value("${email.register.subject.family:null}")
	private String emailRegSubjectFamily;
	
	@Value("${email.register.subject:null}")
	private String emailRegSubject;

	@Value("${email.passwordreset.gnpsubject:null}")
	private String gnpResetMailSubject;
	
	@Value("${email.passwordreset.subject.family:null}")
	private String restPassWordFamily;

	@Value("${email.passwordreset.mobileapp.body}")
	private String mobileAppMailBody;
	
	@Value("${email.register.mobileapp.footer}")
	private String mobileAppMailFooter;
	
	@Value("${email.register.body.kenya}")
	private String mailBodyKenya;
	
	@Value("${email.register.body}")
	private String regMailBody;
	
	@Value("${dure.reversegeocode.apikey}")
	private String apikey;
	
	@Value("${dure.communityWithReport.linelist.excel.path}")
	private String communityWithReportlinelistpath;
	
	@Value("${survey.ids.Health-update:232}")
    private Integer healthUpdateSurveyId;

    @Value("${survey.ids.Headache:233}")
    private Integer headacheSurveyId;
    
    @Value("${service.ids.Medical-complaint:474}")
    private Integer medicalComplaintServiceId;

    @Value("${service.ids.Other-complaint:494}")
    private Integer otherComplaintServiceId;
    
	@Value("${firebase.rasabot.serviceURLUserUsage}")
	private String firebaseBotServiceURL;
	
	@Value("${dure.community.linelist.excel.path}")
	private String communitylinelistpath;

	@Autowired
	private FileToByteArray fileToByteArray;
	
	@Autowired
	private UserQuestionLinkingRepository userQuestionLinkingRepository ;
	
	@Autowired
	private RegistrationQuestionsRepository registrationQuestionsRepository;
	
	@Autowired
	private UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	@Autowired
	private MasterCommunityRoleRepository communityRoleRepository;
	
	@Autowired
	private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;
	
	@Autowired
	private MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;
	
	@Autowired
	private MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private MongoTemplate mongoTemplate;
	
	@Autowired
	private RoleAuthorityServiceImpl roleAuthorityServiceImpl;
	
	@Autowired
	private RegistrationServiceImpl registrationService;
	
	
	@Autowired
	private CaseSetSurveyServiceImpl caseSetSurveyService;
	
	
	@Autowired
	private BroadcastNotificationStatusRepository broadcastNotificationStatusRepository;
	
	@Autowired
	private ForumChatRepository forumChatRepository;
	
	@Autowired
	private RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;
	
	@Autowired
	private UserForLiveChatRepository userForLiveChatRepository; 
	
	@Autowired
	private UserExtensionRepository userExtensionRepository;
	
	@Autowired
	private ContentLikesRepository contentLikesRepository;
	
	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;
	
	@Autowired
	private ContentCommentsRepository contentCommentRepository;
	
	@Autowired
	private CaseSetSurveyRepository caseSetSurveyRepository;
	
	@Autowired
	private UserServiceIndicatorRepository userServiceIndicatorRepository;
	
	@Autowired
	private UserAggregatedDataRepository userAggregatedDataRepository;
	
	@Autowired
	private MasterCommunityRoleRepository masterCommunityRoleRepo;
	
	@Autowired
	private UserRelationLinkingRepository userRelationLinkingRepository;
	
	@Autowired
	private UserIndicatorQuestionLinkingRepository userIndicatorQuestionLinkingRepository;
	
	@Autowired
	private MasterSurveyRepository masterSurveyRepository;
	
	@Autowired
	private MasterServiceRepository masterServiceRepository;
	
	@Autowired
	private ContentActionsRepository contentActionsRepository ;
	
	@Autowired
	private MasterChannelTypeRepository masterChannelTypeRepository;
	
	@Autowired
	private RoleSpecificContentRepository roleSpecificContentRepository;

	@Autowired
	private CaseSetServiceImpl caseSetServiceImpl;

	@Autowired
	private CommunityServiceImpl communityServiceImpl;

	@Autowired
	private UserServiceAsyncImpl userServiceAsyncImpl;

	@Autowired
	private UserServiceIndicatorServiceImpl userServiceIndicatorServiceImpl;
	
	@Autowired
	private RedisKeyUtils redisKeyUtils;
	
	@Autowired
	private GlobalFiltersUtil globalFiltersUtil;
	
	@Autowired
	 private MasterDataService masterDataService;
	
	
	public User save(User user) {
		// Delete data from Redis
		redisKeyUtils.delete(RedisKeyUtils.USER_KEY,user.getId().toString());
		return userRepository.save(user);
	}

	private Query addDataSourceCriteriasInQuery(Query query, GetApplicantByFilterRequest getApplicantByFilterRequest) {
		if (null != getApplicantByFilterRequest) {
			if (null != getApplicantByFilterRequest.getDataSourceFilter() && null != getApplicantByFilterRequest.getDataSourceFilter().getService() && !getApplicantByFilterRequest.getDataSourceFilter().getService().isEmpty()){
				query.addCriteria(Criteria.where("dataSourceId").in(getApplicantByFilterRequest.getDataSourceFilter().getService()));
			}
		}
		return query;
	}


	public void sendPasswordResetEmail(ForgotPasswordRequest forgotPasswordRequest, String userName, String password) throws Exception {
	    String body = buildEmailBody(forgotPasswordRequest, userName, password);
	    String mailFrom = determineMailFrom(forgotPasswordRequest);
	    String subject = determineMailSubject(forgotPasswordRequest);

	    MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, userName, null, subject, body);
	    sendgridMailUtility.sendEmail(mailUtilityDTO);
	}

	public String buildEmailBody(ForgotPasswordRequest forgotPasswordRequest, String userName, String password) {
	    String body = "";

	    if (!forgotPasswordRequest.getIsgnpUser()) {
	        if (forgotPasswordRequest.getMobileRequest()) {
	            body = mobileAppMailBody.replace("{0}", userName).replace("{1}", password) + mobileAppMailFooter;
	        } else if (forgotPasswordRequest.getCommunityId()!=null && forgotPasswordRequest.getCommunityId().get(0).equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d")) {
	            body = resetPassWordMailBodyFamily.replace("{0}", userName).replace("{1}", password);
	        } else {
	            body = mailBody.replace("{0}", userName).replace("{1}", password) + mailFooter;
	        }
	    } else {
	        if (forgotPasswordRequest.getMobileRequest()) {
	            body = gnpRegisterMailBody.replace("{0}", userName).replace("{1}", password);
	        } else {
	            body = gnpResetMailBody.replace("{0}", userName).replace("{1}", password);
	        }
	    }

	    return body;
	}

	public String determineMailFrom(ForgotPasswordRequest forgotPasswordRequest) {
	    if (forgotPasswordRequest.getCommunityId().get(0).equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d")) {
	        return mailFromFamily;
	    } else {
	        return mailFrom;
	    }
	}

	public String determineMailSubject(ForgotPasswordRequest forgotPasswordRequest) {
	    if (forgotPasswordRequest.getCommunityId().get(0).equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d")) {
	        return restPassWordFamily;
	    } else {
	        return registrationSubject;
	    }
	}
	

	public void sendRegistrationEmail(AddUserForCommunityRequest request, String password) {
		String body = generateEmailBody(request, password);
		String subject = request.getCommunityId().equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d")
				? emailRegSubjectFamily
				: emailRegSubject;

		String from = request.getCommunityId().equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d") ? mailFromFamily
				: mailFrom;

		MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(from, request.getUserName(), null, subject, body);
		try {
			sendgridMailUtility.sendEmail(mailUtilityDTO);
		} catch (Exception e) {

			e.printStackTrace();
		}
	}

	public String generateEmailBody(AddUserForCommunityRequest request, String password) {
		if (request.getCommunityId().equalsIgnoreCase("fee5c0c217af285485abb2e583cb806c")) {
			return mailBodyKenya.replace("{0}", request.getUserName()).replace("{1}", password) + mailFooter;
		} else if (request.getCommunityId().equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d")) {
			return emailRegMailBodyFamily.replace("{0}", request.getUserName()).replace("{1}", password).replace("{2}",
					request.getRedirectionLink() != null ? request.getRedirectionLink() : "");
		} else {
			return regMailBody.replace("{0}", request.getUserName()).replace("{1}", password).replace("{2}",
					request.getRedirectionLink() != null ? request.getRedirectionLink() : "") + mailFooter;
		}
	}

	
	
	public void handleRegistrationInfo(AddUserForCommunityRequest request, User user) {
		if (request.getNetworkFlag() && request.getQuestionId() != null) {
			RegistrationQuestions regQuestions = fetchRegistrationQuestions(request);
			if (regQuestions != null) {
				UserRegistrationInfo registrationInfo = createUserRegistrationInfo(request, user, regQuestions);
				userRegistrationInfoRepository.save(registrationInfo);

				linkUserToQuestion(request.getQuestionId());
			}
		}
	}

	public RegistrationQuestions fetchRegistrationQuestions(AddUserForCommunityRequest request) {
		return registrationQuestionsRepository.findByCommunityIdAndQuestionIdAndLanguageId(request.getCommunityId(),
				request.getQuestionId(), request.getLanguageId() != null ? request.getLanguageId() : 1);
	}

	public UserRegistrationInfo createUserRegistrationInfo(AddUserForCommunityRequest request, User user,
			RegistrationQuestions regQuestions) {
		RegistrationInfo registrationInfo = new RegistrationInfo();

		// Convert Long to Integer for setQuestionId
		registrationInfo.setQuestionId(Math.toIntExact(regQuestions.getQuestionId()));
		registrationInfo.setQuestionName(regQuestions.getQuestion());
		registrationInfo.setName(regQuestions.getName());
		registrationInfo.setQuestionType(regQuestions.getType());
		registrationInfo.setOptionMap(regQuestions.getOptionMap());

		// Ensure response is a List<String>
		List<String> responseList = new ArrayList<>();
		responseList.add(request.getNetworkId()); // Assuming getNetworkId() returns a String
		registrationInfo.setResponse(responseList);

		// Set RegistrationInfoList
		RegistrationInfoList regInfoList = new RegistrationInfoList();
		regInfoList.setLanguageId(request.getLanguageId() != null ? request.getLanguageId() : 1L);
		regInfoList.setRegistrationInfo(Collections.singletonList(registrationInfo));

		// Return new UserRegistrationInfo
		return new UserRegistrationInfo(SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME),
				user.getId(), user.getUserName(), user.getUserType(), user.getCommunityId(), regInfoList,
				new LocationDetails(), Boolean.TRUE);
	}

	public void linkUserToQuestion(Long questionId) {
		if (!userQuestionLinkingRepository.existsByQuestionId(questionId)) {
			UserQuestionLinking linking = new UserQuestionLinking(
					SequenceGenerator.generateSequence(UserQuestionLinking.SEQUENCE_NAME), questionId);
			userQuestionLinkingRepository.save(linking);
		}
	}

	
	
	public void setOptionalDetails(User user, AddUserForCommunityRequest request) {
		if (request.getFcmId() != null) {
			CommunicationDetails communicationDetails = new CommunicationDetails();
			communicationDetails.setFcmId(request.getFcmId());
			user.setCommunicationDetails(communicationDetails);
		}

		if (request.getName() != null || request.getPhoneNumber() != null) {
			Profile profile = new Profile();
			profile.setFirstName(request.getName());
			profile.setPhoneNumber(request.getPhoneNumber());
			user.setProfile(profile);
		}

		user.setSocialChannelDetails(request.getSocialChannelDetails());
		user.setRegionFlag(request.getRegionFlag());
		user.setSocialMediaFlag(request.getSocialMediaFlag());
		user.setNearmeDetails(request.getNearmeDetails());
	}

	
	public MasterCommunityRole fetchCommunityRole(AddUserForCommunityRequest request) {
		return communityRoleRepository.findByIdAndCommunityId(request.getRoleId(), request.getCommunityId());
	}

	public LinkedList<String> preparePasswordList(String password) {
		LinkedList<String> passwordList = new LinkedList<>();
		passwordList.add(MD5Utils.md5Hex(password));
		return passwordList;
	}
	
	
	public User createUser(AddUserForCommunityRequest request, MasterCommunityRole role,
			LinkedList<String> passwordList, String password) {
		return new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME), request.getUserName(),
				request.getCommunityId(), role.getId(), role.getMasterRoleType().getRoleType(),
				MD5Utils.md5Hex(password), passwordList, request.getLocationFlag(), request.getUserLocationDetails());
	}
	
	
	public  List<Integer> getMissingMonths(Set<Integer> monthList, Date date, Integer startMon, Integer endMon) {
	    // Get the current year and month
	    Calendar calendar = Calendar.getInstance();
	    calendar.setTime(new Date()); // Current date
	    int currentYear = calendar.get(Calendar.YEAR);
	    int currentMonth = calendar.get(Calendar.MONTH); // Current month (0-11)

	    // Get the year and month from the input date
	    Calendar cal = Calendar.getInstance();
	    cal.setTime(date);
	    int inputYear = cal.get(Calendar.YEAR);
	    int inputMonth = cal.get(Calendar.MONTH);

	    // Create a list to store the missing months
	    List<Integer> missingMonths = new ArrayList<>();

	    // Loop through the years starting from the input year until the current year
	    for (int year = inputYear; year <= currentYear; year++) {
	        // Determine the start and end months for the current year
	        int startMonth = (year == inputYear && startMon != null) ? startMon : (year == currentYear ? 0 : inputMonth);
	        int endMonth = (year == currentYear && endMon != null) ? endMon : (year == currentYear ? currentMonth : 11);

	        // Loop through the months within the start and end months range
	        for (int month = startMonth; month <= endMonth; month++) {
	            if (!monthList.contains(month)) {
	                missingMonths.add(month);
	            }
	        }
	    }

	    return missingMonths;
	}

	
	public void processUserRegistrations(List<UserRegistrationInfo> userRegistrationDataList,
			String userReferredDataQuestionId, Map<Long, String> userIdReferredNameMap) {
		for (UserRegistrationInfo userRegInfo : userRegistrationDataList) {
			boolean referredFlag = false;

			if (userRegInfo.getRegistrationInfoList() != null
					&& userRegInfo.getRegistrationInfoList().getRegistrationInfo() != null) {
				for (RegistrationInfo regInfo : userRegInfo.getRegistrationInfoList().getRegistrationInfo()) {
					if (isValidReferral(regInfo, userReferredDataQuestionId)) {
						String referredUserName = extractReferredUserName(regInfo);
						userIdReferredNameMap.put(userRegInfo.getUserId(), referredUserName);
						referredFlag = true;
						break;
					}
				}
			}
			if (!referredFlag) {
				userIdReferredNameMap.put(userRegInfo.getUserId(), "");
			}
		}
	}
	
	public boolean isValidReferral(RegistrationInfo regInfo, String userReferredDataQuestionId) {
		return regInfo.getQuestionId().equals(Integer.valueOf(userReferredDataQuestionId))
				&& regInfo.getResponse() != null && !regInfo.getResponse().isEmpty()
				&& regInfo.getDependentQuestionsList() != null && !regInfo.getDependentQuestionsList().isEmpty();
	}

	public String extractReferredUserName(RegistrationInfo regInfo) {
		for (RegistrationInfo dependentRegInfo : regInfo.getDependentQuestionsList()) {
			if (dependentRegInfo.getResponse() != null && !dependentRegInfo.getResponse().isEmpty()) {
				String responseValue = dependentRegInfo.getResponse().get(0);
				return isNumeric(responseValue)
						? dependentRegInfo.getOptionMap().get(Integer.valueOf(responseValue))
						: "[Invalid Value]";
			}
		}
		return "";
	}

	public boolean isNumeric(String str) {
		if (str == null)
			return false;
		try {
			Integer.parseInt(str);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}
	
	
	public List<RegistrationInfo> updateRegistrationInfo(List<RegistrationInfo> registrationInfoList, List<Integer> updateQuestionIds) {
	    List<RegistrationInfo> updatedRegistrationInfoList = new ArrayList<>();
	    for (RegistrationInfo regInfo : registrationInfoList) {
	        if (regInfo.getDependentQuestionsList() != null && !regInfo.getDependentQuestionsList().isEmpty() &&
	                !regInfo.getResponse().isEmpty() && isNumeric(regInfo.getResponse().get(0))) {
	            int index = Integer.parseInt(regInfo.getResponse().get(0)) - 1;
	            if (index >= 0 && index < updateQuestionIds.size()) {
	                for (RegistrationInfo regInfoDep : regInfo.getDependentQuestionsList()) {
	                    regInfoDep.setQuestionId(updateQuestionIds.get(index));
	                }
	            }
	        }
	        updatedRegistrationInfoList.add(regInfo);
	    }
	    return updatedRegistrationInfoList;
	}


	public List<User> applyPagination(List<User> userList, GetUsersByCommunityIdWithRegistrationFilterRequest request) {
	    if (request.getLimitTo() == null || request.getLimitFrom() == null) {
	        return userList;
	    }
	    int fromIndex = request.getLimitFrom();
	    int toIndex = Math.min(request.getLimitTo(), userList.size());
	    return userList.subList(fromIndex, toIndex);
	}
	
	
	public List<User> fetchUsers(GetUsersByCommunityIdWithRegistrationFilterRequest request) {
	    return request.getNewFilter() ? fetchUsersUsingMongoQuery(request)
	            : fetchUsersUsingJpaRepository(request);
	}
	
	
	public List<User> fetchUsersUsingJpaRepository(GetUsersByCommunityIdWithRegistrationFilterRequest request) {
	    if (request.getGender() != null) {
	        return userRepository.findByCommunityIdAndRoleTypeInAndProfile_GenderInAndIsActiveTrueOrderByLastModifiedDateDesc(
	                request.getCommunityId(), request.getRoleType(), request.getGender());
	    } else if (request.getSearchUserId() != null) {
	        return userRepository.findByCommunityIdAndRoleTypeInAndIdAndIsActiveTrueOrderByLastModifiedDateDesc(
	                request.getCommunityId(), request.getRoleType(), request.getSearchUserId());
	    } else if (request.getRoleType() == null) {
	        return userRepository.findByCommunityIdAndIsActiveTrueOrderByLastModifiedDateDesc(request.getCommunityId());
	    } else {
	        return userRepository.findByCommunityIdAndRoleTypeInAndIsActiveTrueOrderByLastModifiedDateDesc(
	                request.getCommunityId(), request.getRoleType());
	    }
	}
	
	
	public List<User> fetchUsersUsingMongoQuery(GetUsersByCommunityIdWithRegistrationFilterRequest request) {
	    Query query = new Query(Criteria.where("communityId").is(request.getCommunityId())
	            .and("isActive").is(true));
	    Optional.ofNullable(request.getRoleType()).ifPresent(roleType -> query.addCriteria(Criteria.where("roleType").in(roleType)));
	    Optional.ofNullable(request.getSearchUserId()).ifPresent(searchUserId -> query.addCriteria(Criteria.where("_id").in(searchUserId)));
	    if (request.getLimitFrom() != null && request.getLimitTo() != null) {
	        query.skip(request.getLimitFrom()).limit(request.getLimitTo() - request.getLimitFrom());
	    }
	    query.with(Sort.by(Sort.Direction.DESC, "_id"));
	    return mongoTemplate.find(query, User.class);
	}
	
	
	public void updateUserRole(User user, UpdateUserRoleRequest updateUserRoleRequest) {
		user.setRoleId(
				updateUserRoleRequest.getRoleId() != null ? updateUserRoleRequest.getRoleId() : user.getRoleId());

		MasterCommunityRole masterCommunityRole = communityRoleRepository
				.findByIdAndCommunityId(updateUserRoleRequest.getRoleId(), updateUserRoleRequest.getCommunityId());

		if (masterCommunityRole != null && masterCommunityRole.getMasterRoleType() != null
				&& masterCommunityRole.getMasterRoleType().getRoleType() != null) {
			user.setRoleType(masterCommunityRole.getMasterRoleType().getRoleType());
		}
	}

	public void updateCommunicationDetails(User user, UpdateUserRoleRequest updateUserRoleRequest) {
		if (updateUserRoleRequest.getFcmId() != null && !updateUserRoleRequest.getFcmId().isEmpty()) {
			CommunicationDetails communicationDetails = user.getCommunicationDetails() != null
					? user.getCommunicationDetails()
					: new CommunicationDetails();
			communicationDetails.setFcmId(updateUserRoleRequest.getFcmId());
			user.setCommunicationDetails(communicationDetails);
		}
	}

	public void updateProfile(User user, UpdateUserRoleRequest updateUserRoleRequest) {
		if (updateUserRoleRequest.getName() != null || updateUserRoleRequest.getPhoneNumber() != null) {
			Profile profile = user.getProfile() != null ? user.getProfile() : new Profile();
			profile.setFirstName(updateUserRoleRequest.getName() != null ? updateUserRoleRequest.getName() : null);
			profile.setPhoneNumber(
					updateUserRoleRequest.getPhoneNumber() != null ? updateUserRoleRequest.getPhoneNumber() : null);
			user.setProfile(profile);
		}
	}

	public void updateLocationDetails(User user, UpdateUserRoleRequest updateUserRoleRequest) {
		if (updateUserRoleRequest.getLocationFlag()) {
			user.setLocationFlag(updateUserRoleRequest.getLocationFlag());
			user.setUserLocationDetails(updateUserRoleRequest.getUserLocationDetails() != null
					? updateUserRoleRequest.getUserLocationDetails()
					: null);
		}
	}

	public void updateSocialChannelDetails(User user, UpdateUserRoleRequest updateUserRoleRequest) {
		if (updateUserRoleRequest.getSocialChannelDetails() != null) {
			user.setSocialChannelDetails(updateUserRoleRequest.getSocialChannelDetails());
		}

		if (updateUserRoleRequest.getRegionFlag() != null) {
			user.setRegionFlag(updateUserRoleRequest.getRegionFlag());
		}

		if (updateUserRoleRequest.getSocialMediaFlag() != null) {
			user.setSocialMediaFlag(updateUserRoleRequest.getSocialMediaFlag());
		}

		if (updateUserRoleRequest.getNearmeDetails() != null) {
			user.setNearmeDetails(updateUserRoleRequest.getNearmeDetails());
		}
	}

	public void updateNetworkDetails(User user, UpdateUserRoleRequest updateUserRoleRequest) {
		if (updateUserRoleRequest.getNetworkFlag()) {
			List<RegistrationInfo> updateRegistrationInfoList = new ArrayList<>();

			UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByUserIdAndCommunityId(
					updateUserRoleRequest.getUserId(), updateUserRoleRequest.getCommunityId());

			if (userRegistrationInfo != null) {
				RegistrationInfoList regInfoList = userRegistrationInfo.getRegistrationInfoList();
				List<RegistrationInfo> registrationInfoList = regInfoList.getRegistrationInfo();

				if (updateUserRoleRequest.getQuestionId() != null) {
					for (RegistrationInfo registrationInfo : registrationInfoList) {
						if (registrationInfo.getQuestionId()
								.equals(Integer.valueOf(String.valueOf(updateUserRoleRequest.getQuestionId())))) {
							updateRegistrationInfoList
									.add(createRegistrationInfo(updateUserRoleRequest, registrationInfo));
						}
					}
					regInfoList.setLanguageId(
							updateUserRoleRequest.getLanguageId() != null ? updateUserRoleRequest.getLanguageId() : 1L);
					regInfoList.setRegistrationInfo(updateRegistrationInfoList);
				}

				userRegistrationInfo.setRegistrationInfoList(regInfoList);
				userRegistrationInfoRepository.save(userRegistrationInfo);
			}

			if (!userQuestionLinkingRepository.existsByQuestionId(updateUserRoleRequest.getQuestionId())) {
				UserQuestionLinking userQuestionLinking = new UserQuestionLinking(
						SequenceGenerator.generateSequence(UserQuestionLinking.SEQUENCE_NAME),
						updateUserRoleRequest.getQuestionId());

				userQuestionLinkingRepository.save(userQuestionLinking);
			}
		}
	}

	public RegistrationInfo createRegistrationInfo(UpdateUserRoleRequest updateUserRoleRequest,
			RegistrationInfo registrationInfo) {
		RegistrationInfo newRegInfo = new RegistrationInfo();
		newRegInfo.setQuestionId(Integer.valueOf(String.valueOf(updateUserRoleRequest.getQuestionId())));
		newRegInfo.setQuestionName(registrationInfo.getQuestionName());
		newRegInfo.setName(registrationInfo.getName());
		newRegInfo.setQuestionType(registrationInfo.getQuestionType());
		newRegInfo.setOptionMap(registrationInfo.getOptionMap());
		JSONArray response = new JSONArray();
		response.add(updateUserRoleRequest.getNetworkId());
		newRegInfo.setResponse(response);
		return newRegInfo;
	}
	
	
	// Validate old password
	public boolean isOldPasswordValid(User user, ResetPasswordRequest resetPasswordRequest) {
			return user.getPassword().equalsIgnoreCase(MD5Utils.md5Hex(resetPasswordRequest.getOldPassword()));
		}

		// Check if the new password has been used recently
		public boolean isNewPasswordUsedRecently(User user, String newPassword) {
			if (user.getOldPasswordList() != null) {
				List<String> recentPasswords = user.getOldPasswordList()
						.subList(Math.max(user.getOldPasswordList().size() - 3, 0), user.getOldPasswordList().size());
				return recentPasswords.contains(MD5Utils.md5Hex(newPassword));
			}
			return false;
		}

		// Update user password and password history
		public void updateUserPassword(User user, ResetPasswordRequest resetPasswordRequest) {
			String newPasswordHash = MD5Utils.md5Hex(resetPasswordRequest.getNewPassword());

			if (user.getOldPasswordList() == null) {
				user.setOldPasswordList(new LinkedList<>());
			}

			user.getOldPasswordList().add(newPasswordHash);
			user.setPassword(newPasswordHash);
			user.setPasswordDate(LocalDate.now());
		}

		// Prepare and send the password reset email
		public void sendPasswordResetEmail(ResetPasswordRequest resetPasswordRequest, User user) {
			String body = prepareEmailBody(resetPasswordRequest, user);

			MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(getMailFrom(resetPasswordRequest),
					resetPasswordRequest.getUserName(), null, getSubject(resetPasswordRequest), body);

			try {
				sendgridMailUtility.sendEmail(mailUtilityDTO);
			} catch (Exception e) {
				throw new InternalServerException("Failed to send email.");
			}

		}

		// Prepare email body based on the community and mobile request
		public String prepareEmailBody(ResetPasswordRequest resetPasswordRequest, User user) {
			String body = "";

			if (!resetPasswordRequest.getIsgnpUser()) {
				body = getRegularEmailBody(resetPasswordRequest);
			} else {
				body = getGnpEmailBody(resetPasswordRequest);
			}

			return body;
		}

		// Get the regular email body
		public String getRegularEmailBody(ResetPasswordRequest resetPasswordRequest) {
			if (resetPasswordRequest.getCommunityId().equalsIgnoreCase("fee5c0c217af285485abb2e583cb806c")
					&& resetPasswordRequest.getMobileRequest()) {
				return kenyaMailBody.replace("{0}", resetPasswordRequest.getUserName()).replace("{1}",
						resetPasswordRequest.getNewPassword()) + mobileAppMailFooter;
			} else if (resetPasswordRequest.getCommunityId().equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d")) {
				return resetPassWordMailBodyFamily.replace("{0}", resetPasswordRequest.getUserName()).replace("{1}",
						resetPasswordRequest.getNewPassword());
			} else if (resetPasswordRequest.getMobileRequest()) {
				return mobileAppMailBody.replace("{0}", resetPasswordRequest.getUserName()).replace("{1}",
						resetPasswordRequest.getNewPassword()) + mobileAppMailFooter;
			} else {
				return mailBody.replace("{0}", resetPasswordRequest.getUserName()).replace("{1}",
						resetPasswordRequest.getNewPassword()) + mailFooter;
			}
		}

		// Get the GNP email body
		public String getGnpEmailBody(ResetPasswordRequest resetPasswordRequest) {
			if (resetPasswordRequest.getMobileRequest()) {
				return gnpResetMailBody.replace("{0}", resetPasswordRequest.getUserName()).replace("{1}",
						resetPasswordRequest.getNewPassword());
			} else if (resetPasswordRequest.getCommunityId().equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d")) {
				return resetPassWordMailBodyFamily.replace("{0}", resetPasswordRequest.getUserName()).replace("{1}",
						resetPasswordRequest.getNewPassword());
			} else {
				return gnpRegisterMailBody.replace("{0}", resetPasswordRequest.getUserName()).replace("{1}",
						resetPasswordRequest.getNewPassword());
			}
		}

		// Determine the sender email based on community
		public String getMailFrom(ResetPasswordRequest resetPasswordRequest) {
			return resetPasswordRequest.getCommunityId().equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d")
					? mailFromFamily
					: mailFrom;
		}

		// Get the subject of the email
		public String getSubject(ResetPasswordRequest resetPasswordRequest) {
			return resetPasswordRequest.getCommunityId().equalsIgnoreCase("e4046e1ad325efd4a63441a12465cc6d")
					? restPassWordFamily
					: registrationSubject;
		}

		// Method to fetch users based on the applied filters
		public List<User> fetchUsersBasedOnFilters(GetApplicantByFilterRequest getApplicantByFilterRequest) {
			if (getApplicantByFilterRequest.getCommunityId() == null || getApplicantByFilterRequest.getRoleType() == null) {
				return new ArrayList<>();
			}

			// Simplify the multiple `if-else` branches by using helper methods
			if (getApplicantByFilterRequest.getProvince() == null && getApplicantByFilterRequest.getDistrict() == null) {
				return fetchUsersBySimpleCriteria(getApplicantByFilterRequest);
			}

			// Handle more complex filters with location-based conditions
			return fetchUsersWithLocationCriteria(getApplicantByFilterRequest);
		}

		// Simplified method to fetch users with simple criteria
		public List<User> fetchUsersBySimpleCriteria(GetApplicantByFilterRequest getApplicantByFilterRequest) {
			return userRepository.findByCommunityIdAndRoleTypeInAndIsActiveOrderByIdDesc(
					getApplicantByFilterRequest.getCommunityId(), getApplicantByFilterRequest.getRoleType(),
					getApplicantByFilterRequest.getIsactive());
		}

		// Method to fetch users with location-based criteria
		public List<User> fetchUsersWithLocationCriteria(GetApplicantByFilterRequest getApplicantByFilterRequest) {
			if (getApplicantByFilterRequest.getDistrict() == null) {
				return userRepository.findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndIsActiveOrderByIdDesc(
						getApplicantByFilterRequest.getCommunityId(), getApplicantByFilterRequest.getRoleType(),
						getApplicantByFilterRequest.getProvince(), getApplicantByFilterRequest.getIsactive());
			}

			// Other location-based filters...
			return userRepository
					.findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndLocationDetails_DistrictInAndIsActiveOrderByIdDesc(
							getApplicantByFilterRequest.getCommunityId(), getApplicantByFilterRequest.getRoleType(),
							getApplicantByFilterRequest.getProvince(), getApplicantByFilterRequest.getDistrict(),
							getApplicantByFilterRequest.getIsactive());
		}
		
		
		public boolean isExternalUserInvalid(ApplicantIfExistRequest applicantIfExists) {
			return applicantIfExists.getCommunityId() == null || applicantIfExists.getExternalUser() == null
					|| applicantIfExists.getExternalUser().getUserUUID() == null
					|| !applicantIfExists.getExternalUserFlag();
		}

		public User getUserIfExists(ApplicantIfExistRequest applicantIfExists) {
			if (userRepository.existsByCommunityIdAndExternalUser_UserUUIDAndIsActive(applicantIfExists.getCommunityId(),
					applicantIfExists.getExternalUser().getUserUUID(), Boolean.TRUE)) {

				return userRepository.findByCommunityIdAndExternalUser_UserUUIDAndExternalUserFlagAndIsActive(
						applicantIfExists.getCommunityId(), applicantIfExists.getExternalUser().getUserUUID(),
						applicantIfExists.getExternalUserFlag(), Boolean.TRUE);
			}
			return null;
		}

		public AddApplicantResponse buildResponseForExistingUser(User user) {
			MasterCommunityRole masterCommunityRole = communityRoleRepository.findByIdAndCommunityId(user.getRoleId(),
					user.getCommunityId());
			GetRoleDetailsRequest getRoleDetailsRequest = new GetRoleDetailsRequest();
			getRoleDetailsRequest.setComponentId(1L);

			return new AddApplicantResponse(user.getId(), user.getCommunityId(),
					user.getCommunicationDetails() != null ? user.getCommunicationDetails() : null,
					user.getPreferredLangugeId(), user.getRoleId(), masterCommunityRole.getRoleName(), user.getRoleType(),
					user.getUserType(),
					roleAuthorityServiceImpl.customizedComponentList(getRoleDetailsRequest, masterCommunityRole,
							Boolean.FALSE, Boolean.FALSE).getComponentList(),
					user.getLocationDetails() != null ? user.getLocationDetails() : null,
					user.getExternalUser() != null ? user.getExternalUser() : null, user.getExternalUserFlag(),
					user.isSkip());
		}

		public AddApplicantRequest prepareAddApplicantRequest(ApplicantIfExistRequest applicantIfExists) {
			AddApplicantRequest addApplicantRequest = new AddApplicantRequest();

			if (applicantIfExists.getExternalUser().getProviderFlag()) {
				addApplicantRequest.setUserType(Constants.PROVIDER_ROLE);
			} else {
				addApplicantRequest.setUserType(Constants.PATIENT_ROLE);
			}

			boolean userUUIDExists = userRepository.existsByCommunityIdAndExternalUser_UserUUID(
					applicantIfExists.getCommunityId(), applicantIfExists.getExternalUser().getUserUUID());
			if (userUUIDExists) {
				addApplicantRequest.setExternalUser(applicantIfExists.getExternalUser());
			} else {
				addExternalUserIfNotExists(applicantIfExists, addApplicantRequest);
			}

			return addApplicantRequest;
		}

		public void addExternalUserIfNotExists(ApplicantIfExistRequest applicantIfExists,
				AddApplicantRequest addApplicantRequest) {
			ExternalUser externalUser = new ExternalUser();
			externalUser.setQrCode(applicantIfExists.getExternalUser().getQrCode());
			externalUser.setRtmUUID(applicantIfExists.getExternalUser().getRtmUUID());
			externalUser.setProviderFlag(applicantIfExists.getExternalUser().getProviderFlag());
			externalUser.setRtmProviderId(applicantIfExists.getExternalUser().getRtmProviderId());
			externalUser.setUserUUID(applicantIfExists.getExternalUser().getUserUUID());
			addApplicantRequest.setExternalUser(externalUser);
		}

	

		public void saveUserRegistrationInfo(User user, AddApplicantRequest addApplicantRequest) {
			UserRegistrationInfo userRegistrationInfo = new UserRegistrationInfo(
					SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME), user.getId(),
					user.getUserName(), user.getUserType(), user.getCommunityId(),
					addApplicantRequest.getRegistrationInfoList(), new LocationDetails(), Boolean.TRUE);

			userRegistrationInfoRepository.save(userRegistrationInfo);
		}

		public AddApplicantResponse buildResponseForNewUser(User user, AddApplicantRequest addApplicantRequest) {
			MasterCommunityRole masterCommunityRole = communityRoleRepository
					.findByCommunityIdAndRoleNameAndMasterRoleType_RoleType(user.getCommunityId(), user.getRoleType(),
							user.getRoleType());
			GetRoleDetailsRequest getRoleDetailsRequest = new GetRoleDetailsRequest();
			getRoleDetailsRequest.setComponentId(1L);

			return new AddApplicantResponse(user.getId(), user.getCommunityId(),
					user.getCommunicationDetails() != null ? user.getCommunicationDetails() : null,
					user.getPreferredLangugeId(), user.getRoleId(), masterCommunityRole.getRoleName(), user.getRoleType(),
					user.getUserType(),
					roleAuthorityServiceImpl.customizedComponentList(getRoleDetailsRequest, masterCommunityRole,
							Boolean.FALSE, Boolean.FALSE).getComponentList(),
					user.getLocationDetails() != null ? user.getLocationDetails() : null, user.getExternalUser(),
					user.getExternalUserFlag(), addApplicantRequest.isSkip());
		}

	
		public boolean isUserExistBySocialUID(AddApplicantRequest request) {
			return request.getSocialUID() != null && userRepository.existsByCommunityIdAndSocialUIDAndIsActive(
					request.getCommunityId(), request.getSocialUID(), Boolean.TRUE);
		}

		public boolean isUserExistByDeviceSerialNumber(AddApplicantRequest request) {
			return !userRepository.existsByCommunityIdAndDeviceDetails_SerialNumberAndIsActive(request.getCommunityId(),
					request.getDeviceDetails().getSerialNumber(), Boolean.TRUE);
		}

		public void handleExternalUserFlags(AddApplicantRequest request) {
			if (request.getExternalUserFlag()) {
				if (request.getExternalUser().getProviderFlag()) {
					request.setUserType(Constants.PROVIDER_ROLE);
				} else {
					request.setUserType(Constants.PATIENT_ROLE);
				}

				boolean qrCodeExists = userRepository.existsByCommunityIdAndExternalUser_QrCode(request.getCommunityId(),
						request.getExternalUser().getQrCode());

				if (!qrCodeExists) {
					ExternalUser externalUser = request.getExternalUser();
					externalUser.setRtmProviderId(
							externalUser.getRtmProviderId() != null ? externalUser.getRtmProviderId() : null);
					request.setExternalUser(externalUser);
				}
			} else {
				request.setUserType(request.getUserType() != null ? request.getUserType() : Constants.APPLICANT_ROLE);
			}
		}

		public MasterCommunityRole getMasterCommunityRole(AddApplicantRequest request) {
			
			if ((request.getUserType() == null || request.getUserType().isEmpty()) && request.getRegistrationInfoList() != null) {
		        request.setUserType(Constants.APPLICANT_ROLE);
		    }

			MasterCommunityRole masterCommunityRole = communityRoleRepository
					.findByCommunityIdAndRoleNameAndMasterRoleType_RoleType(request.getCommunityId(), request.getUserType(),
							request.getUserType());

			if (masterCommunityRole == null) {
				List<MasterCommunityRole> roleList = communityRoleRepository
						.findByCommunityIdAndMasterRoleType_RoleType(request.getCommunityId(), Constants.GUEST_ROLE);

				masterCommunityRole = roleList.isEmpty() ? null : roleList.get(0);
			}
			return masterCommunityRole;
		}

		public LocationDetails getLocationDetails(AddApplicantRequest request) {
			if (request.getGeoLocation()) {
				try {
					Query query = new Query(Criteria.where("_id").is(request.getCommunityId()));
					ServerConfiguration serverConfiguration = mongoTemplate.findOne(query, ServerConfiguration.class);
					return new GeoCodeParser().getLocationInfo(
							request.getProfile().getLocation().getCoordinates().get(0).toString(),
							request.getProfile().getLocation().getCoordinates().get(1).toString(), apikey,
							serverConfiguration);
				} catch (Exception e) {
				}
			}
			return new LocationDetails();
		}

		public User createUser(AddApplicantRequest request, MasterCommunityRole masterCommunityRole,
				LocationDetails locationDetails) {
			return new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME), request.getUserName(),
					request.getUserType() != null ? request.getUserType() : Constants.GUEST_ROLE, request.getCommunityId(),
					request.getProfile(), masterCommunityRole.getId(),
					masterCommunityRole.getMasterRoleType().getRoleType(), request.getVerificationCode(),
					request.getDeviceDetails(), request.getCommunicationDetails(),
					request.getPreferredLanguageId() != null ? request.getPreferredLanguageId()
							: Constants.DEFAULT_LANGUAGE_ID,
					locationDetails, request.getExternalUserFlag(),
					request.getExternalUser() != null ? request.getExternalUser() : null, "admin", request.isSkip());
		}

		public void saveUserRegistrationInfo(User user, RegistrationInfoList registrationInfoList,
				LocationDetails locationDetails) {
			UserRegistrationInfo userRegistrationInfo = new UserRegistrationInfo(
					SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME), user.getId(),
					user.getUserName(), user.getUserType(), user.getCommunityId(), registrationInfoList,
					locationDetails, Boolean.TRUE);
			userRegistrationInfoRepository.save(userRegistrationInfo);
		}

		public AddApplicantResponse createResponseFromExistingUser(User existingUser, AddApplicantRequest request) {
			return new AddApplicantResponse(existingUser.getId(), existingUser.getCommunityId(),
					existingUser.getCommunicationDetails() != null ? existingUser.getCommunicationDetails() : null,
					existingUser.getPreferredLangugeId(), existingUser.getRoleId(), null, null,
					existingUser.getUserType(), null,
					existingUser.getLocationDetails() != null ? existingUser.getLocationDetails() : null, null, null,
					request.isSkip());
		}

		public AddApplicantResponse createAddApplicantResponse(User user, MasterCommunityRole masterCommunityRole,
				AddApplicantRequest request) {
			GetRoleDetailsRequest getRoleDetailsRequest = new GetRoleDetailsRequest();
			getRoleDetailsRequest.setComponentId(1L);

			return new AddApplicantResponse(user.getId(), user.getCommunityId(),
					user.getCommunicationDetails() != null ? user.getCommunicationDetails() : null,
					user.getPreferredLangugeId(), user.getRoleId(), masterCommunityRole.getRoleName(),
					user.getRoleType(), user.getUserType(),
					roleAuthorityServiceImpl.customizedComponentList(getRoleDetailsRequest, masterCommunityRole,
							Boolean.FALSE, Boolean.FALSE).getComponentList(),
					user.getLocationDetails() != null ? user.getLocationDetails() : null, null, null, request.isSkip());
		}

		public User findUser(ApplicantIfExistRequest applicantIfExists) {
			User user = null;

			if (applicantIfExists.getSocialUID() != null) {
				user = findUserBySocialUID(applicantIfExists);
			} else if (applicantIfExists.getSerialNumber() != null) {
				user = findUserBySerialNumber(applicantIfExists);
			}

			if (user == null) {
				throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
			}

			return user;
		}

		public User findUserBySocialUID(ApplicantIfExistRequest applicantIfExists) {
			if (userRepository.existsByCommunityIdAndSocialUIDAndIsActive(applicantIfExists.getCommunityId(),
					applicantIfExists.getSocialUID(), Boolean.TRUE)) {

				if (applicantIfExists.getExternalUserFlag() != null && applicantIfExists.getExternalUserFlag()) {
					return findUserWithQRCode(applicantIfExists);
				} else {
					return findUserWithoutQRCode(applicantIfExists);
				}
			}
			return null;
		}

		public User findUserBySerialNumber(ApplicantIfExistRequest applicantIfExists) {
			if (userRepository.existsByCommunityIdAndDeviceDetails_SerialNumberAndIsActive(
					applicantIfExists.getCommunityId(), applicantIfExists.getSerialNumber(), Boolean.TRUE)) {

				if (applicantIfExists.getExternalUserFlag() != null && applicantIfExists.getExternalUserFlag()) {
					return findUserWithQRCode(applicantIfExists);
				} else {
					return findUserWithoutQRCode(applicantIfExists);
				}
			}
			return null;
		}

		public User findUserWithQRCode(ApplicantIfExistRequest applicantIfExists) {
			if (applicantIfExists.getExternalUser() != null
					&& applicantIfExists.getExternalUser().getQrCode() != null) {
				return userRepository.findByCommunityIdAndSocialUIDAndExternalUser_QrCodeAndExternalUserFlagAndIsActive(
						applicantIfExists.getCommunityId(), applicantIfExists.getSocialUID(),
						applicantIfExists.getExternalUser().getQrCode(), applicantIfExists.getExternalUserFlag(),
						Boolean.TRUE);
			}
			return null;
		}

		public User findUserWithoutQRCode(ApplicantIfExistRequest applicantIfExists) {
			Query query = new Query(Criteria.where("communityId").is(applicantIfExists.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("socialUID").is(applicantIfExists.getSocialUID()));
			query.with(Sort.by(Direction.DESC, "createdDate"));
			return mongoTemplate.findOne(query, User.class);
		}

		public AddApplicantResponse buildApplicantResponse(User user, MasterCommunityRole masterCommunityRole,
				GetRoleDetailsRequest getRoleDetailsRequest) {
			return new AddApplicantResponse(user.getId(), user.getUserName(), user.getCommunityId(),
					user.getCommunicationDetails() != null ? user.getCommunicationDetails() : null,
					user.getPreferredLangugeId(), user.getRoleId(), masterCommunityRole.getRoleName(),
					user.getRoleType(), user.getUserType(),
					roleAuthorityServiceImpl.customizedComponentList(getRoleDetailsRequest, masterCommunityRole,
							Boolean.FALSE, Boolean.FALSE).getComponentList(),
					user.getLocationDetails() != null ? user.getLocationDetails() : null, null, null, user.isSkip());
		}

		public User fetchUser(ApplicantIfExistRequest applicantIfExists) {
			if (applicantIfExists.getExternalUserFlag() != null
					&& Boolean.TRUE.equals(applicantIfExists.getExternalUserFlag())) {
				if (applicantIfExists.getExternalUser() != null
						&& applicantIfExists.getExternalUser().getQrCode() != null) {
					return userRepository
							.findByCommunityIdAndSocialUIDAndExternalUser_QrCodeAndExternalUserFlagAndIsActive(
									applicantIfExists.getCommunityId(), applicantIfExists.getSocialUID(),
									applicantIfExists.getExternalUser().getQrCode(),
									applicantIfExists.getExternalUserFlag(), Boolean.TRUE);
				}
			}

			Query query = new Query(Criteria.where("communityId").is(applicantIfExists.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria
							.where(applicantIfExists.getSerialNumber() != null ? "deviceDetails.serialNumber"
									: "socialUID")
							.is(applicantIfExists.getSerialNumber() != null ? applicantIfExists.getSerialNumber()
									: applicantIfExists.getSocialUID()));
			query.with(Sort.by(Direction.DESC, "createdDate"));

			return mongoTemplate.findOne(query, User.class);
		}

		// Helper method to check if a user matches the request criteria
		public boolean isMatchingUser(BroadcastUserList user,
				GetBroadcastMessagesByCommunityIdAndUserIdRequest request) {
			return (request.getUserId() != null && request.getUserId().equals(user.getApplicantId()))
					|| (request.getSocialUID() != null && request.getSocialUID().equalsIgnoreCase(user.getSocialUID()));
		}

		// Helper method to build the response object
		public GetBroadcastMessagesByCommunityIdAndUserIdResponse buildBroadcastResponse(
				ApplicantBroadCastMessages message, BroadcastUserList user,
				GetBroadcastMessagesByCommunityIdAndUserIdRequest request) {

			GetBroadcastMessagesByCommunityIdAndUserIdResponse response = new GetBroadcastMessagesByCommunityIdAndUserIdResponse();
			response.setId(message.getId());
			response.setCommunityId(message.getCommunityId());
			response.setUserId(user.getApplicantId());
			response.setSocialUID(user.getSocialUID());
			response.setBroadCastNotifications(message.getBroadcastMessage());
			response.setSenderUserId(message.getUserId());

			// Fetch read status from the repository
			BroadcastNotificationStatus notificationStatus = getNotificationStatus(request, message);
			response.setReadStatus(
					notificationStatus != null && Boolean.TRUE.equals(notificationStatus.getReadStatus()));

			return response;
		}

		// Helper method to get broadcast notification status
		public BroadcastNotificationStatus getNotificationStatus(
				GetBroadcastMessagesByCommunityIdAndUserIdRequest request, ApplicantBroadCastMessages message) {

			if (request.getUserId() != null) {
				return broadcastNotificationStatusRepository.findByCommunityIdAndUserIdAndApplicantIdAndBroadcastId(
						request.getCommunityId(), message.getUserId(), request.getUserId(), message.getId());
			} else if (request.getSocialUID() != null) {
				return broadcastNotificationStatusRepository.findByCommunityIdAndUserIdAndSocialUIDAndBroadcastId(
						request.getCommunityId(), message.getUserId(), request.getSocialUID(), message.getId());
			}
			return null;
		}
		
		
		// Helper method to check if content data has valid content
		public boolean contentDataHasValidContentList(ContentData contentData) {
			return contentData.getContentList() != null && !contentData.getContentList().isEmpty()
					&& contentData.getContentList().get(0) != null;
		}

		// Process and transform content data into registration info analysis
		public List<RegistrationInfoAnalysis> processContentData(ContentData contentData,
				Map<Integer, Map<Integer, Integer>> questionAnsCount) {
			List<RegistrationInfoAnalysis> analysisList = new ArrayList<>();

			contentData.getContentList().get(0).getQuestionList().forEach(formQuestions -> {
				RegistrationInfoAnalysis analysis = createRegistrationInfoAnalysis(formQuestions, questionAnsCount);
				analysisList.add(analysis);
			});

			return analysisList;
		}

		// Fallback to external service to fetch registration questions and process them
		public List<RegistrationInfoAnalysis> fetchQuestionsFromService(GetUserCountForDashboardRequest request,
				Map<Integer, Map<Integer, Integer>> questionAnsCount) {
			GetRegistrationQuestionsRequest serviceRequest = new GetRegistrationQuestionsRequest(request.getCommunityId(),
					Long.valueOf(request.getLanguageId()));

			List<GetRegistrationQuestionsAppResponse> serviceResponse = registrationService
					.getRegistrationQuestions(serviceRequest, null);

			if (serviceResponse == null || serviceResponse.isEmpty()) {
				return Collections.emptyList();
			}

			List<RegistrationInfoAnalysis> analysisList = new ArrayList<>();
			serviceResponse.forEach(response -> {
				response.getQuestionList().forEach(registrationQuestion -> {
					RegistrationInfoAnalysis analysis = createRegistrationInfoAnalysis(registrationQuestion,
							questionAnsCount);
					analysisList.add(analysis);
				});
			});

			return analysisList;
		}

		// Create RegistrationInfoAnalysis object from form question or registration
		// question
		public RegistrationInfoAnalysis createRegistrationInfoAnalysis(FormQuestions formQuestions,
				Map<Integer, Map<Integer, Integer>> questionAnsCount) {
			RegistrationInfoAnalysis registrationInfoAnalysis = new RegistrationInfoAnalysis();
			registrationInfoAnalysis.setQuestionId(formQuestions.getQuestionId());
			registrationInfoAnalysis.setQuestionName(formQuestions.getQuestionName());
			registrationInfoAnalysis.setName(formQuestions.getName());

			Map<Integer, Integer> optionSpecificCount = questionAnsCount.get(formQuestions.getQuestionId());
			if (optionSpecificCount != null && formQuestions.getOptionMap() != null) {
				Map<String, Integer> answerCount = new LinkedHashMap<>();
				formQuestions.getOptionMap().forEach((key, value) -> {
					Integer count = optionSpecificCount.get(key);
					if (count != null) {
						answerCount.put(value, count);
					}
				});
				registrationInfoAnalysis.setAnswerCount(answerCount);
			}

			return registrationInfoAnalysis;
		}

		public RegistrationInfoAnalysis createRegistrationInfoAnalysis(
				RegistrationQuestionAppResponse registrationQuestion,
				Map<Integer, Map<Integer, Integer>> questionAnsCount) {
			RegistrationInfoAnalysis registrationInfoAnalysis = new RegistrationInfoAnalysis();
			registrationInfoAnalysis.setQuestionId(registrationQuestion.getQuestionId().intValue());
			registrationInfoAnalysis.setQuestionName(registrationQuestion.getQuestion());
			registrationInfoAnalysis.setName(registrationQuestion.getName());

			Map<Integer, Integer> optionSpecificCount = questionAnsCount
					.get(registrationQuestion.getQuestionId().intValue());
			if (optionSpecificCount != null && registrationQuestion.getOptionMap() != null) {
				Map<String, Integer> answerCount = new LinkedHashMap<>();
				registrationQuestion.getOptionMap().forEach((key, value) -> {
					Integer count = optionSpecificCount.get(key);
					if (count != null) {
						answerCount.put(value, count);
					}
				});
				registrationInfoAnalysis.setAnswerCount(answerCount);
			}

			return registrationInfoAnalysis;
		}

		
		
		// Helper Method 1: Populate groupInfo map
		public Map<String, Boolean> getGroupInfo(String communityId) {
			List<ForumChat> forumDetails = forumChatRepository.findByCommunityIdAndIsactiveTrue(communityId);
			Map<String, Boolean> groupInfo = new HashMap<>();
			forumDetails.forEach(forum -> groupInfo.put(forum.getGroupName(),
					forum.getIsModeratorRequired() != null ? forum.getIsModeratorRequired() : Boolean.FALSE));
			return groupInfo;
		}

		// Helper Method 2: Collect all reported user IDs
		public List<Long> collectReportedUserIds(List<ReportedUsers> reportedUsersList) {
			List<Long> userIds = new ArrayList<>();
			reportedUsersList.forEach(reportedUser -> {
				userIds.add(reportedUser.getUserId());
				if (reportedUser.getUserReporterIdsWithMessages() != null) {
					reportedUser.getUserReporterIdsWithMessages().values()
							.forEach(reportedMessage -> reportedMessage.values().forEach(userIds::addAll));
				}
			});
			return userIds;
		}

		// Helper Method 3: Get userIdWithName mapping
		public Map<Long, String> getUserIdWithName(List<Long> userIds) {
			List<User> userList = userRepository.findByIdIn(userIds);
			Map<Long, String> userIdWithName = new HashMap<>();
			userList.forEach(user -> {
				if (user.getUserName() != null) {
					userIdWithName.put(user.getId(), user.getUserName());
				}
			});
			return userIdWithName;
		}

		// Helper Method 4: Create GetReportedUserListResponse for each reported user
		// and their messages
		public GetReportedUserListResponse createReportedUserResponse(ReportedUsers reportedUser, String reportedMessage,
				Map<String, Set<Long>> groupMessages, Map<Long, String> userIdWithName, Map<String, Boolean> groupInfo) {
			GetReportedUserListResponse response = new GetReportedUserListResponse();
			List<String> reportedByList = new ArrayList<>();

			response.setUserId(reportedUser.getUserId());
			response.setReportedMessage(reportedMessage);
			response.setUserName(userIdWithName.getOrDefault(reportedUser.getUserId(), null));

			// Iterate through reported messages for group-related info
			groupMessages.forEach((groupName, userIdsInGroup) -> {
				response.setReportedCount(userIdsInGroup.size());
				response.setGroupName(groupName);
				response.setGroupStatus(groupInfo.getOrDefault(groupName, Boolean.FALSE) ? "Moderated" : "Open");

				// Add reported users to the reportedByList
				userIdsInGroup.forEach(ids -> reportedByList.add(userIdWithName.getOrDefault(ids, String.valueOf(ids))));
			});

			response.setReportedByList(reportedByList);
			return response;
		}



		// Helper Method 2: Process offline services
		public Long processOfflineServices(List<OfflineServiceData> offlineServices, Long userId, UserDTO userDTO) {
		    long serviceCount = 0;

		    for (OfflineServiceData service : offlineServices) {
		        AddCaseForServiceRequest caseRequest = new AddCaseForServiceRequest();
		        caseRequest.setUserId(userId);
		        caseRequest.setServiceId(service.getServiceId());
		        caseRequest.setServiceName(service.getServiceName());
		        caseRequest.setCommunityId(service.getCommunityId());
		        caseRequest.setHealthWorkerId(service.getHealthWorkerId());
		        caseRequest.setHealthWorkerUsername(service.getHealthWorkerUserName());
		        caseRequest.setLanguageId(service.getLanguageId());
		        caseRequest.setOfflineDate(service.getOfflineDate());
		        caseRequest.setUserDetails(service.getUserDetails());
		        caseRequest.setQuestionResponse(service.getQuestionResponse());
		        caseRequest.setCaseStatus(service.getCaseStatus());
		        caseRequest.setNearmeCaseIdDetails(service.getNearmeCaseIdDetails());
		        caseRequest.setNearmeDetails(service.getNearmeDetails());
		        caseRequest.setCaseIdStatus(service.getCaseIdStatus());

		        caseSetServiceImpl.addCaseForService(caseRequest, userDTO);
		        serviceCount++;
		    }
		    
		    return serviceCount;
		}

		// Helper Method 3: Process offline surveys
		public Long processOfflineSurveys(List<OfflineSurveyData> offlineSurveys, Long userId, UserDTO userDTO) {
		    long surveyCount = 0;

		    for (OfflineSurveyData survey : offlineSurveys) {
		        AddCaseSetSurveyRequest surveyRequest = new AddCaseSetSurveyRequest();
		        surveyRequest.setUserId(userId);
		        surveyRequest.setSurveyId(survey.getSurveyId());
		        surveyRequest.setSectionId(survey.getSectionId());
		        surveyRequest.setCommunityId(survey.getCommunityId());
		        surveyRequest.setHealthWorkerId(survey.getHealthWorkerId());
		        surveyRequest.setHealthWorkerUserName(survey.getHealthWorkerUserName());
		        surveyRequest.setLanguageId(survey.getLanguageId());
		        surveyRequest.setOfflineDate(survey.getOfflineDate());
		        surveyRequest.setUserDetails(survey.getUserDetails());
		        surveyRequest.setQuestionResponse(survey.getQuestionResponse());
		        surveyRequest.setNearmeCaseIdDetails(survey.getNearmeCaseIdDetails());
		        surveyRequest.setSurveyStatus(survey.getSurveyStatus());

		        caseSetSurveyService.addCaseSetForSurvey(surveyRequest, userDTO);
		        surveyCount++;
		    }
		    
		    return surveyCount;
		}

		
		
		

		public void updateExistingUsers(UserForLiveChat existingUserForLiveChat, AddUserForLiveChatRequest request) {
			for (LiveUserDetails lud : request.getUsersList()) {
				if (lud.getUserId() != null) {
					if (Boolean.TRUE.equals(lud.getIsActive())) {
						updateActiveUser(existingUserForLiveChat, lud);
					} else {
						deactivateUser(existingUserForLiveChat, lud);
					}
				} else {
					addNewUser(existingUserForLiveChat, lud);
				}
			}
			userForLiveChatRepository.save(existingUserForLiveChat);
		}

		public void updateActiveUser(UserForLiveChat existingUserForLiveChat, LiveUserDetails lud) {
			List<LiveUserDetails> usersList = existingUserForLiveChat.getUsersList();

			usersList.stream().filter(user -> user.getUserId().equals(lud.getUserId())).findFirst().ifPresent(user -> {
				user.setEmail(lud.getEmail());
				user.setEmailFlag(lud.getEmailFlag());
				user.setPhoneNo(lud.getPhoneNo());
				user.setSmsFlag(lud.getSmsFlag());
				user.setMsgDesc(lud.getMsgDesc());
				user.setUserName(lud.getUserName());
				user.setIsActive(lud.getIsActive());
				user.setLanguageId(lud.getLanguageId());
			});
		}

		public void deactivateUser(UserForLiveChat existingUserForLiveChat, LiveUserDetails lud) {
			List<LiveUserDetails> usersList = existingUserForLiveChat.getUsersList();

			usersList.stream().filter(user -> user.getUserId().equals(lud.getUserId())).findFirst()
					.ifPresent(user -> user.setIsActive(lud.getIsActive()));
		}

		public void addNewUser(UserForLiveChat existingUserForLiveChat, LiveUserDetails lud) {
			LiveUserDetails newUser = new LiveUserDetails();
			newUser.setUserId(SequenceGenerator.generateSequence(LiveUserDetails.SEQUENCE_NAME_UserId));
			newUser.setEmail(lud.getEmail());
			newUser.setEmailFlag(lud.getEmailFlag());
			newUser.setPhoneNo(lud.getPhoneNo());
			newUser.setSmsFlag(lud.getSmsFlag());
			newUser.setMsgDesc(lud.getMsgDesc());
			newUser.setUserName(lud.getUserName());
			newUser.setIsActive(lud.getIsActive());
			newUser.setLanguageId(lud.getLanguageId());

			existingUserForLiveChat.getUsersList().add(newUser);
		}

		public void createNewUserForLiveChat(AddUserForLiveChatRequest request) {
			UserForLiveChat userForLiveChat = new UserForLiveChat();
			userForLiveChat.setCommunityId(request.getCommunityId());
			userForLiveChat.setId(SequenceGenerator.generateSequence(UserForLiveChat.SEQUENCE_NAME_ID));

			List<LiveUserDetails> detailsList = request.getUsersList().stream().map(this::mapToLiveUserDetails)
					.collect(Collectors.toList());

			userForLiveChat.setUsersList(detailsList);
			userForLiveChatRepository.save(userForLiveChat);
		}

		public LiveUserDetails mapToLiveUserDetails(LiveUserDetails lud) {
			LiveUserDetails liveUserDetails = new LiveUserDetails();
			liveUserDetails.setUserId(SequenceGenerator.generateSequence(LiveUserDetails.SEQUENCE_NAME_UserId));
			liveUserDetails.setEmail(lud.getEmail());
			liveUserDetails.setEmailFlag(lud.getEmailFlag());
			liveUserDetails.setPhoneNo(lud.getPhoneNo());
			liveUserDetails.setSmsFlag(lud.getSmsFlag());
			liveUserDetails.setMsgDesc(lud.getMsgDesc());
			liveUserDetails.setUserName(lud.getUserName());
			liveUserDetails.setIsActive(lud.getIsActive());
			liveUserDetails.setLanguageId(lud.getLanguageId());
			return liveUserDetails;
		}
		
		
		public User fetchUser(GetUserProfileRequest request) {
			if (request.getSocialUID() != null) {
				return userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(request.getCommunityId(),
						request.getSocialUID());
			} else if (request.getUserId() != null) {
				return userRepository.findByIdAndCommunityId(request.getUserId(), request.getCommunityId());
			}
			return null;
		}

		public UserRegistrationInfo fetchUserRegistrationInfo(GetUserProfileRequest request, User user) {
			if (request.getSocialUID() != null) {
				return userRegistrationInfoRepository.findBySocialUIDAndCommunityId(request.getSocialUID(),
						request.getCommunityId());
			}
			return userRegistrationInfoRepository.findByUserIdAndCommunityId(user.getId(), request.getCommunityId());
		}

		public NotificationIndicator initializeNotificationIndicator(User user) {
			if (user.getNotificationIndicator() != null) {
				return user.getNotificationIndicator();
			}

			NotificationIndicator notificationIndicator = new NotificationIndicator();
			notificationIndicator.setCms(true);
			notificationIndicator.setAdmin(true);
			notificationIndicator.setDicussionBoard(true);
			notificationIndicator.setGroup(true);
			notificationIndicator.setPeer(true);

			return notificationIndicator;
		}

		public Map<Integer, RegistrationQuestions> getRegistrationQuestions(User user, GetUserProfileRequest request) {
			List<RegistrationQuestions> registrationQuestionList = registrationQuestionsRepository
					.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(request.getCommunityId(),
							user.getPreferredLangugeId() != null ? user.getPreferredLangugeId() : 1L);

			return registrationQuestionList.stream()
					.collect(Collectors.toMap(q -> q.getQuestionId().intValue(), q -> q));
		}

		public GetUserProfileResponse buildUserProfileResponse(User user, UserRegistrationInfo userRegistrationInfo,
				RegistrationInfoList infoList, NotificationIndicator notificationIndicator) {
			return new GetUserProfileResponse(user.getId(), user.getSocialUID(), user.getUserName(), user.getUserType(),
					user.getRoleId(), user.getRoleType(), user.getCommunityId(), user.getCommunicationDetails(),
					user.getProfile(), user.getPreferredLangugeId() != null ? user.getPreferredLangugeId() : 1L,
					infoList, user.getLocationDetails(), user.getGlobalForumCountry(), notificationIndicator);
		}

		public User fetchUser(UpdateUserDetailsForBotRequest request) {
			if (request.getUserId() != null && userRepository.existsById(request.getUserId())) {
				return userRepository.findByIdAndCommunityId(request.getUserId(), request.getCommunityId());
			} else if (request.getSocialUID() != null && userRepository.existsByCommunityIdAndSocialUIDAndIsActive(
					request.getCommunityId(), request.getSocialUID(), Boolean.TRUE)) {
				return userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(request.getCommunityId(),
						request.getSocialUID());
			}
			return null;
		}

		public void updateIfNotEmpty(String value, Consumer<String> setter) {
			if (value != null && !value.isEmpty()) {
				setter.accept(value);
			}
		}

		public void updateUserExtensionData(User user, Map<String, Object> extensionData) {
			if (extensionData == null || extensionData.isEmpty()) {
				return;
			}

			UserExtensionData userExtensionData = userExtensionRepository.findByUserIdAndCommunityId(user.getId(),
					user.getCommunityId());

			JSONObject extensionObj = (userExtensionData != null && userExtensionData.getExtensionData() != null)
					? userExtensionData.getExtensionData()
					: new JSONObject();

			extensionObj.putAll(extensionData);

			if (userExtensionData == null) {
				userExtensionData = new UserExtensionData(
						SequenceGenerator.generateSequence(UserExtensionData.SEQUENCE_NAME), user.getId(),
						user.getSocialUID(), user.getCommunityId(), extensionObj, Boolean.TRUE);
			} else {
				userExtensionData.setExtensionData(extensionObj);
			}

			userExtensionRepository.save(userExtensionData);
		}

		public void updateContentLikes(InactiveUserRequest request) {
			List<ContentLikes> contentLikesList = contentLikesRepository
					.findByCommunityIdAndUserId(request.getCommunityId(), request.getUserId());

			contentLikesList.forEach(cl -> cl.setIsActive(request.getIsactive()));
			contentLikesRepository.saveAll(contentLikesList);
		}

		public void updateUserRegistrationInfo(InactiveUserRequest request) {
			UserRegistrationInfo userRegInfo = userRegistrationInfoRepository
					.findByCommunityIdAndUserId(request.getCommunityId(), request.getUserId());

			if (userRegInfo != null) {
				userRegInfo.setIsActive(request.getIsactive());
				userRegistrationInfoRepository.save(userRegInfo);
			}
		}

		public void updateCaseSetForService(InactiveUserRequest request) {
			List<CaseSetForService> casesList = caseSetServiceRepository
					.findByCommunityIdAndUserId(request.getCommunityId(), request.getUserId());

			casesList.forEach(cases -> cases.setIsActive(request.getIsactive()));
			caseSetServiceImpl.saveAll(casesList);
		}

		public void updateContentComments(InactiveUserRequest request) {
			List<ContentComments> contentCommentsList = contentCommentRepository
					.findByCommunityIdAndUserId(request.getCommunityId(), request.getUserId());

			contentCommentsList.forEach(comment -> comment.setIsactive(request.getIsactive()));
			contentCommentRepository.saveAll(contentCommentsList);
		}

		public void updateCaseSetSurveys(InactiveUserRequest request) {
			List<CaseSetSurvey> caseSurveyList = caseSetSurveyRepository
					.findByCommunityIdAndUserId(request.getCommunityId(), request.getUserId());

			caseSurveyList.forEach(survey -> survey.setIsActive(request.getIsactive()));
			caseSetSurveyRepository.saveAll(caseSurveyList);
		}

		public void updateUserServiceIndicator(InactiveUserRequest request) {
			if (userServiceIndicatorRepository.existsByCommunityIdAndUserId(request.getCommunityId(),
					request.getUserId())) {
				UserServiceIndicatorData userServiceIndicator = userServiceIndicatorRepository
						.findByCommunityIdAndUserId(request.getCommunityId(), request.getUserId());

				userServiceIndicator.setIsActive(request.getIsactive());
				userServiceIndicatorRepository.save(userServiceIndicator);
			}
		}

		public void updateUserAggregatedData(InactiveUserRequest request) {
			UserAggregatedData userAggregatedData = userAggregatedDataRepository
					.findByCommunityIdAndUserId(request.getCommunityId(), request.getUserId());

			if (userAggregatedData != null) {
				userAggregatedData.setIsActive(request.getIsactive());
				userAggregatedDataRepository.save(userAggregatedData);
			}
		}

		public List<User> applyPagination(GetApplicantByCommunityIdRequest request, List<User> userList) {
			if (Objects.nonNull(userList) && request.getLimitToApply()) {
				int fromIndex = request.getLimitFrom();
				int toIndex = Math.min(request.getLimitTo(), userList.size());

				return userList.subList(fromIndex, toIndex);
			}
			return userList;
		}

		public List<UserRegistrationInfo> fetchUserRegistrationInfo(GetApplicantByCommunityIdRequest request,
				List<User> userList) {

			if (!request.getRegistrationInfoFlag()) {
				return Collections.emptyList();
			}

			return userList.stream().map(user -> userRegistrationInfoRepository.findByUserId(user.getId()))
					.filter(Objects::nonNull).collect(Collectors.toList());
		}
		
		public GetApplicantByFilterRequest createFilterRequest(CommunityExcelGenerationRequest request) {
			GetApplicantByFilterRequest filterRequest = new GetApplicantByFilterRequest();
			filterRequest.setCommunityId(request.getCommunityId());
			filterRequest.setIsactive(Boolean.TRUE);
			filterRequest.setLanguageId(request.getLanguageId() != null ? request.getLanguageId() : 1L);
			filterRequest.setRoleType(request.getRoleType());

			if ("0af5b9b6bd80899082419998cb3bf18b".equalsIgnoreCase(request.getCommunityId())) {
				filterRequest.setIsCIHR(true);
			}

			if (request.getRoleId() != null && roleSpecificContentRepository
					.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {
				filterRequest.setRoleId(request.getRoleId());
			}

			return filterRequest;
		}	
		
		public void updateUserBasicDetails(User user, UpdateProfileRequest request) {
			if (Objects.nonNull(request.getUserType()) && !request.getUserType().isEmpty()) {
				user.setUserType(request.getUserType());
			}
			if (Objects.nonNull(request.getIndexId())) {
				user.setIndexUserId(request.getIndexId());
			}
			user.setSkip(request.isSkip());
			if (Objects.nonNull(request.getCommunicationDetails())
					&& Objects.nonNull(request.getCommunicationDetails().getFcmId())
					&& !request.getCommunicationDetails().getFcmId().isEmpty()) {
				user.setCommunicationDetails(request.getCommunicationDetails());
			}
		}

		public void updateUserRole(User user, UpdateProfileRequest request) {
			MasterCommunityRole masterCommunityRole;
			if (Objects.nonNull(request.getRoleId())) {
				user.setRoleId(request.getRoleId());
				masterCommunityRole = mongoTemplate.findOne(new Query(Criteria.where("_id").is(request.getRoleId())),
						MasterCommunityRole.class);
			} else {
				masterCommunityRole = communityRoleRepository.findByCommunityIdAndRoleName(request.getCommunityId(),
						user.getUserType());
				user.setRoleId(masterCommunityRole.getId());
			}
			user.setRoleType(masterCommunityRole.getMasterRoleType().getRoleType());
		}

		public void updateUserProfileDetails(User user, UpdateProfileRequest request) {
			String nickname = (user.getProfile() != null) ? user.getProfile().getNickName() : null;

			user.setUserName(Objects.nonNull(request.getUserName()) ? request.getUserName() : user.getUserName());
			user.setPreferredLangugeId(
					Objects.nonNull(request.getPreferredLanguageId()) ? request.getPreferredLanguageId()
							: user.getPreferredLangugeId());
			user.setProfile(Objects.nonNull(request.getProfile()) ? request.getProfile() : user.getProfile());

			if (user.getProfile() != null && Objects.isNull(user.getProfile().getNickName()) && nickname != null) {
				user.getProfile().setNickName(nickname);
			}
			user.setDeviceDetails(request.getDeviceDetails()!= null ? request.getDeviceDetails()
					: user.getDeviceDetails());
		}

		public void updateUserRegistrationInfo(User user, UpdateProfileRequest request) {
			UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository
					.findByUserId(request.getUserId());
			if (userRegistrationInfo == null) {
				userRegistrationInfo = createNewUserRegistrationInfo(user, request);
			}

			if (Objects.nonNull(request.getRegistrationInfoList())
					&& Objects.nonNull(request.getRegistrationInfoList().getRegistrationInfo())) {
				mergeRegistrationInfo(user, userRegistrationInfo, request);
			}

			userRegistrationInfo = userRegistrationInfoRepository.save(userRegistrationInfo);
			userRegistrationInfo.setLocationDetails(null);
			userServiceAsyncImpl.addUserAggregatedData(user, userRegistrationInfo);
		}

		public UserRegistrationInfo createNewUserRegistrationInfo(User user, UpdateProfileRequest request) {
			UserRegistrationInfo userRegistrationInfo = new UserRegistrationInfo();
			userRegistrationInfo.setId(SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME));
			userRegistrationInfo.setUserId(user.getId());
			userRegistrationInfo.setUserName(user.getUserName());
			userRegistrationInfo.setUserType(user.getUserType());
			userRegistrationInfo.setCommunityId(user.getCommunityId());
			userRegistrationInfo.setLocationDetails(new LocationDetails());
			return userRegistrationInfo;
		}

		public void mergeRegistrationInfo(User user, UserRegistrationInfo userRegistrationInfo,
				UpdateProfileRequest request) {
			List<RegistrationInfo> existingInfoList = Optional
					.ofNullable(userRegistrationInfo.getRegistrationInfoList())
					.map(RegistrationInfoList::getRegistrationInfo).orElse(new ArrayList<>());
			List<Integer> existingIds = existingInfoList.stream().map(RegistrationInfo::getQuestionId)
					.collect(Collectors.toList());

			for (RegistrationInfo newInfo : request.getRegistrationInfoList().getRegistrationInfo()) {
				if (existingIds.contains(newInfo.getQuestionId())) {
					int index = existingIds.indexOf(newInfo.getQuestionId());
					existingInfoList.set(index, newInfo);
				} else {
					existingInfoList.add(newInfo);
				}
			}

			RegistrationInfoList registrationInfoList = new RegistrationInfoList();
			registrationInfoList.setRegistrationInfo(existingInfoList);
			userRegistrationInfo.setRegistrationInfoList(registrationInfoList);

		}

		public void updateUserServiceIndicator(User user, UpdateProfileRequest request) {
			if (userServiceIndicatorRepository.existsByCommunityIdAndUserId(request.getCommunityId(),
					request.getUserId())) {
				UserServiceIndicatorData indicatorData = userServiceIndicatorRepository
						.findByCommunityIdAndUserId(request.getCommunityId(), request.getUserId());
				userServiceIndicatorServiceImpl.buildRegistrationDataList(indicatorData,
						userRegistrationInfoRepository.findByUserId(user.getId()));
				userServiceIndicatorRepository.save(indicatorData);
			}
		}

		public GetUserProfileResponse buildUserProfileResponse(User user, UpdateProfileRequest request) {
			return new GetUserProfileResponse(user.getId(), user.getSocialUID(), user.getUserName(), user.getUserType(),
					user.getRoleId(), user.getRoleType(), user.getCommunityId(), user.getCommunicationDetails(),
					user.getProfile(), user.getPreferredLangugeId(),
					userRegistrationInfoRepository.findByUserId(user.getId()).getRegistrationInfoList(),
					user.getLocationDetails(), user.getGlobalForumCountry(), user.getNotificationIndicator());
		}
		
		public GetApplicantByFilterRequest createApplicantFilterRequest(CommunityExcelGenerationRequest request) {
		    GetApplicantByFilterRequest filterRequest = new GetApplicantByFilterRequest();
		    filterRequest.setCommunityId(request.getCommunityId());
		    filterRequest.setIsactive(true);
		    filterRequest.setLanguageId(request.getLanguageId() != null ? request.getLanguageId() : 1L);
		    filterRequest.setRoleType(request.getRoleType());

		    if ("0af5b9b6bd80899082419998cb3bf18b".equalsIgnoreCase(request.getCommunityId())) {
		        filterRequest.setIsCIHR(true);
		    }

		    if (request.getRoleId() != null && masterCommunityRoleRepo.existsByCommunityIdAndId(
		            request.getCommunityId(), request.getRoleId())) {
		        filterRequest.setRoleId(request.getRoleId());
		    }
		    return filterRequest;
		}

		public String generateExcelFileName(GetApplicantByFilterRequest filterRequest) {
		    return (filterRequest.getRoleId() != null)
		            ? "/" + filterRequest.getCommunityId() + "-" + filterRequest.getLanguageId() + "-" + filterRequest.getRoleId() + ".xlsx"
		            : "/" + filterRequest.getCommunityId() + "-" + filterRequest.getLanguageId() + ".xlsx";
		}

		
		public void saveExcelFile(SXSSFWorkbook workbook, String filePath) throws IOException, FileNotFoundException, java.io.IOException {
		    File directory = new File(communityWithReportlinelistpath);
		    if (!directory.exists()) directory.mkdir();

		    try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
		        workbook.write(fileOut);
		        workbook.dispose(); // ✅ Free up memory
		    }

		    new PermissionConfig(filePath);
		}

		
		public CommunityExcelGenerationResponse loadExistingExcelFile(GetApplicantByFilterRequest filterRequest, String filePath) {
		    CommunityExcelGenerationResponse response = new CommunityExcelGenerationResponse();

		    File file = new File(filePath);
		    if (file.exists() && file.isFile()) {
		        response.setPath(filePath);
		        response.setFileData(fileToByteArray.encoder(filePath));
		        return response;
		    }

		    filePath = communityWithReportlinelistpath + "/" + filterRequest.getCommunityId() + "-" + filterRequest.getLanguageId() + ".xlsx";
		    file = new File(filePath);
		    if (file.exists() && file.isFile()) {
		        response.setPath(filePath);
		        response.setFileData(fileToByteArray.encoder(filePath));
		        return response;
		    }

		    throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
		}

		
		public void sortExcelReportData(List<GetApplicantByFilterResponse> dataList) {
		    dataList.sort(Comparator.comparing(GetApplicantByFilterResponse::getOnboardingDate, 
		            Comparator.nullsLast(Comparator.reverseOrder())));
		}

		
		public Map<String, String> fetchTranslations(String communityId, Long languageId) {
			  Query query = new Query(Criteria.where("communityId").is(communityId))
		                .addCriteria(Criteria.where("languageId").is(languageId))
		                .addCriteria(Criteria.where("labelType").is("Dashboard"))
		                .addCriteria(Criteria.where("isactive").is(true));
		        query.fields().include("label");

		    try {
		        Translations translations = mongoTemplate.findOne(query, Translations.class);
		        return (translations != null) ? translations.getLabel() : new HashMap<>();
		    } catch (Exception e) {
		        return new HashMap<>();
		    }
		}

		
		public String generateFileName(String communityId, Long languageId) {
		    SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yy");
		    return "/" + communityId + "-" + languageId + ".xlsx";
		}

		public void createHeaderRow(SXSSFSheet sheet, Map<String, String> translations, String communityId) {
		    SXSSFRow rowhead = sheet.createRow(0);
		    String[] headers = {
		            "UserId", "NickName", "OnboardingDate", "OnboardingTime",
		            "IssuesReported", "LastUpdateDate", "TypeOfUser", "Channel Type",
		            "Phone number", "GPS/Registration Province", "GPS/Registration District"
		    };

		    for (int i = 0; i < headers.length; i++) {
		        rowhead.createCell(i).setCellValue(translations.getOrDefault(headers[i], headers[i]));
		    }

		    if (communityId.equalsIgnoreCase("0af5b9b6bd80899082419998cb3bf18b")) {
		        rowhead.createCell(11).setCellValue(translations.getOrDefault("Active/InActive", "Active/InActive"));
		        rowhead.createCell(12).setCellValue(translations.getOrDefault("Daily Reminders Answered", "Daily Reminders Answered"));
		        rowhead.createCell(13).setCellValue(translations.getOrDefault("Fortnightly Reminders", "Fortnightly Reminders"));
		    } else if (communityId.equalsIgnoreCase("46a21c34d7461fd0e8c5041e48e3eb07")) {
		        rowhead.createCell(11).setCellValue(translations.getOrDefault("Type Of Patient", "Type Of Patient"));
		        rowhead.createCell(12).setCellValue(translations.getOrDefault("No.Of Household Contacts", "No.Of Household Contacts"));
		        rowhead.createCell(13).setCellValue(translations.getOrDefault("IndexUserId", "IndexUserId"));
		    } else if (communityId.equalsIgnoreCase("fee5c0c217af285485abb2e583cb806c")) {
		        rowhead.createCell(11).setCellValue(translations.getOrDefault("Device IMEI", "Device IMEI"));
		    }
		}

		
		public void populateDataRows(SXSSFSheet sheet, List<GetApplicantByFilterResponse> dataList,
				Map<String, String> translations, CellStyle cellStyle, String communityId) {
			SimpleDateFormat fullUtcFormatter = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
			SimpleDateFormat utcDateFormatter = new SimpleDateFormat("dd-MMM-yyyy");
			SimpleDateFormat utcTimeFormatter = new SimpleDateFormat("HH:mm:ss");
			utcDateFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
			utcTimeFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));


			int currentRow = 1;

			for (int i = 0; i < dataList.size(); i++) {
				GetApplicantByFilterResponse data = dataList.get(i);
				SXSSFRow row = sheet.createRow(currentRow++);
				row.createCell(0).setCellValue(data.getUserId());

				if (data.getProfile() != null) {
					row.createCell(1).setCellValue(data.getProfile().getNickName());
				}

		        String utcDateStr = data.getOnboardingDate() != null ? utcDateFormatter.format(data.getOnboardingDate()) : "";
		        String utcTimeStr = data.getOnboardingDate() != null ? utcTimeFormatter.format(data.getOnboardingDate()) : "";

		        SXSSFCell cellDate = row.createCell(2);
		        String fullDateTime = fullUtcFormatter.format(data.getOnboardingDate());
		        row.createCell(2).setCellValue(fullDateTime);

				row.createCell(4).setCellValue(data.getNoOfIssuesRaised());

				if (data.getLastIssueReportingDate() != null) {
					SXSSFCell cell = row.createCell(5);
					cell.setCellStyle(cellStyle);
					cell.setCellValue(data.getLastIssueReportingDate());
				}

				if (data.getRoleType() != null) {
					row.createCell(6).setCellValue(translations.getOrDefault(data.getRoleType(), data.getRoleType()));
				}

				if (data.getPhoneNumber() != null) {
					row.createCell(8).setCellValue(data.getPhoneNumber());
				}

				if (data.getLocationDetails() != null) {
					row.createCell(9).setCellValue(data.getLocationDetails().getProvince());
					row.createCell(10).setCellValue(data.getLocationDetails().getDistrict());
				}

				if (communityId.equalsIgnoreCase("0af5b9b6bd80899082419998cb3bf18b")) {
					row.createCell(11).setCellValue(data.getIsActive() ? "Active" : "Not Active");
					row.createCell(12).setCellValue(data.getReminderSurveyRaisedCount());
					row.createCell(13).setCellValue(data.getFortnightlyReminders());
				}

// Efficient memory handling for large data
				if (i % 100 == 0) {
					try {
						sheet.flushRows();
					} catch (java.io.IOException e) {
						e.printStackTrace();
					}
				}
			}
		}

		
		public void createHeaderRow(SXSSFSheet sheet, Map<String, String> translations) {
		    SXSSFRow rowhead = sheet.createRow(0);
		    String[] headers = {
		            "caseId", "userId", "reportedDate", "caseStatus", "validationDate", 
		            "caseClosureDate", "channeltype", "reportedChallenge", "indicatorName", 
		            "aaaqIndicator", "tbIndicator", "Cascade Indicators", "indicatorCount", 
		            "facility", "Raised Cased Province", "Raised Cased District", 
		            "GPS/Registration Province", "GPS/Registration District"
		    };

		    for (int i = 0; i < headers.length; i++) {
		        rowhead.createCell(i).setCellValue(translations.getOrDefault(headers[i], headers[i]));
		    }
		}

		public Map<String, String> fetchLocationMappings(String communityId) {
		    Query locationQuery = new Query(Criteria.where("communityId").is(communityId))
		            .addCriteria(Criteria.where("isActive").is(true));

		    List<MasterProvinceCommunitywise> masterProvinces = mongoTemplate.find(locationQuery, MasterProvinceCommunitywise.class);
		    List<MasterDistrictCommunitywise> masterDistricts = mongoTemplate.find(locationQuery, MasterDistrictCommunitywise.class);

		    Map<String, String> locationMasterMap = new HashMap<>();

		    for (MasterProvinceCommunitywise province : masterProvinces) {
		        String provinceAlias = convertJsonArrayToString(province.getProvincealiasname());
		        locationMasterMap.put(provinceAlias, province.getProvincename());
		    }

		    for (MasterDistrictCommunitywise district : masterDistricts) {
		        String districtAlias = convertJsonArrayToString(district.getDistrictaliasname());
		        locationMasterMap.put(districtAlias, district.getDistrictname());
		    }

		    return locationMasterMap;
		}


		
		public void populateDataRows(
		        SXSSFSheet sheet, List<GetReportLineListDataResponse> dataList, 
		        Map<String, String> translations, CellStyle cellStyle, 
		        Map<String, String> locationMasterMap, Map<String, Long> columnMappings, 
		        int lastColumnIndex) {

		    int currentRow = 1;
		    for (GetReportLineListDataResponse data : dataList) {
		        SXSSFRow row = sheet.createRow(currentRow++);

		        row.createCell(0).setCellValue(data.getCaseId());
		        row.createCell(1).setCellValue(data.getUserId() != null ? data.getUserId() : null);
		        row.createCell(2).setCellValue(data.getReportedDate() != null ? data.getReportedDate().toString() : "");
		        row.createCell(3).setCellValue(translations.getOrDefault(data.getCaseStatus(), data.getCaseStatus()));
		        row.createCell(6).setCellValue(data.getChanneltype() != null ? translations.getOrDefault(data.getChanneltype(), data.getChanneltype()) : "Mobile App");
		        row.createCell(7).setCellValue(data.getReportedChallenge());

		        if (data.getUserRegLocationDetails() != null) {
		            row.createCell(lastColumnIndex - 1).setCellValue(data.getUserRegLocationDetails().getProvince());
		            row.createCell(lastColumnIndex).setCellValue(data.getUserRegLocationDetails().getDistrict());
		        }

		        if (currentRow % 100 == 0) {
		            try {
						sheet.flushRows();
					} catch (java.io.IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
		        }
		    }
		}

		
		private String convertJsonArrayToString(Object jsonArrayObject) {
		    if (jsonArrayObject instanceof JSONArray) {
		        JSONArray jsonArray = (JSONArray) jsonArrayObject;
		        return jsonArray.toString().replace("[", "").replace("]", "").replace("\"", ""); // Convert to String
		    } else if (jsonArrayObject instanceof String) {
		        return (String) jsonArrayObject; // If it's already a String, return it
		    }
		    return ""; // Return empty string if null or unknown type
		}

		public void sortExcelnewReportData(List<GetReportLineListDataResponse> dataList) {
		    dataList.sort(Comparator.comparing(GetReportLineListDataResponse::getReportedDate, 
		            Comparator.nullsLast(Comparator.reverseOrder())));
		}

		
		public Date getStartDate(Date endDate) throws ParseException {
			
			

		    Date tempDate = CommonUtils.getStartDateForLastGivenMonth(365, endDate);
		    Calendar calendar = new GregorianCalendar();
		    calendar.setTime(tempDate);
		    String startDateStr = "01-" + (tempDate.getMonth() + 2) + "-" + calendar.get(Calendar.YEAR);
		    return new SimpleDateFormat("dd-MM-yyyy").parse(startDateStr);
		}

		public List<User> fetchActiveUsers(String communityId) {
		    return userRepository.findByCommunityIdAndIsActiveTrueAndRoleTypeIn(communityId, Constants.APPLICANT_ROLE_LIST);
		}

		public List<CaseSetSurvey> fetchSurveys(String communityId, Date startDate, Date endDate) {
			
		    return caseSetSurveyRepository.findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenAndSurveyIdIn(
		            communityId, startDate, endDate, Arrays.asList(healthUpdateSurveyId, headacheSurveyId));
		}

		public List<CaseSetForService> fetchcaseList(String communityId, Date startDate, Date endDate){
			return caseSetServiceRepository
		    .findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenAndServiceIdIn(
		    		communityId,startDate, endDate,
			        Arrays.asList(medicalComplaintServiceId, otherComplaintServiceId));
		}
		
		
		
		public void processUserSurveys(List<CaseSetSurvey> surveyList, Map<Long, List<Date>> userWiseSurveyList) {
		    for (CaseSetSurvey survey : surveyList) {
		        userWiseSurveyList.computeIfAbsent(survey.getUserId(), k -> new ArrayList<>()).add(survey.getLastModifiedDate());
		    }
		}

		
		public void processUserCases(List<CaseSetForService> casesList, Map<Long, List<Date>> userWiseCaseList) {
		    for (CaseSetForService service : casesList) {
		        userWiseCaseList.computeIfAbsent(service.getUserId(), k -> new ArrayList<>()).add(service.getLastModifiedDate());
		    }
		}

		public void processUserActivity(Long userId, Map<Long, List<Date>> userActivityMap,
				Map<Integer, Set<Long>> activeUserMonthWise, Set<Integer> monthList) {
			if (userActivityMap.containsKey(userId) && userActivityMap.get(userId) != null) {
				for (Date date : userActivityMap.get(userId)) {
					int month = date.getMonth();

					activeUserMonthWise.computeIfAbsent(month, k -> new HashSet<>()).add(userId);
					monthList.add(month);
				}
			}
		}

		public void processCihrStatusHistory(User user, Map<Integer, Set<Long>> activeUsers,
				Map<Integer, Set<Long>> inactiveUsers, Set<Integer> monthList) {
			if (user.getCihrStatusHistory() == null || user.getCihrStatusHistory().isEmpty()) {
				return; // Exit early if no history is available
			}

			for (CaseStatus status : user.getCihrStatusHistory()) {
				int month = status.getCreatedDate().getMonth();
				boolean isInactive = "Not able to contact".equalsIgnoreCase(status.getStatus());

				Map<Integer, Set<Long>> targetMap = isInactive ? inactiveUsers : activeUsers;

				targetMap.computeIfAbsent(month, k -> new HashSet<>()).add(user.getId());

				if (!isInactive) {
					monthList.add(month);
				}
			}
		}

		public void processMonthlyInactiveUsers(LocalDate startDate, LocalDate endDate, String communityId,
				Map<Integer, Set<Long>> activeUsers, Map<Integer, Set<Long>> inactiveUsers) {
			while (startDate.isBefore(endDate) || startDate.isEqual(endDate)) {
// Fetch users who were active up to the current month
				List<User> users = userRepository
						.findByCommunityIdAndIsActiveTrueAndCreatedDateLessThanEqualAndRoleTypeIn(communityId,
								startDate.plusDays(30), Constants.APPLICANT_ROLE_LIST);

// Extract user IDs
				Set<Long> userIds = users.stream().map(User::getId).collect(Collectors.toSet());

// Determine the month index (zero-based)
				int monthIndex = startDate.getMonthValue() - 1;

// Remove users who are already active in this month
				if (activeUsers.containsKey(monthIndex)) {
					userIds.removeAll(activeUsers.get(monthIndex));
				}

// Add remaining users to the inactive users list for the month
				inactiveUsers.merge(monthIndex, userIds, (existing, newUsers) -> {
					existing.addAll(newUsers);
					return existing;
				});

// Move to the next month
				startDate = startDate.plusMonths(1);
			}
		}

		public void mapUsersToMonths(Map<Integer, Set<Long>> activeUsers, Map<Integer, Set<Long>> inactiveUsers,
				Map<String, Set<Long>> activeUsersByMonth, Map<String, Set<Long>> inactiveUsersByMonth, int startMonth,
				int endMonth) {

			DateFormatSymbols dfs = new DateFormatSymbols();

// Process months from startMonth to December (11)
			for (int month = startMonth; month <= 11; month++) {
				String monthName = dfs.getMonths()[month];

				Set<Long> activeUsersSet = activeUsers.get(month);
				Set<Long> inactiveUsersSet = inactiveUsers.get(month);

				if (activeUsersSet != null && !activeUsersSet.isEmpty()) {
					activeUsersByMonth.put(monthName, activeUsersSet);
				}

				if (inactiveUsersSet != null && !inactiveUsersSet.isEmpty()) {
					inactiveUsersByMonth.put(monthName, inactiveUsersSet);
				}
			}

// Process months from January (0) to endMonth
			for (int month = 0; month <= endMonth; month++) {
				String monthName = dfs.getMonths()[month];

				Set<Long> activeUsersSet = activeUsers.get(month);
				Set<Long> inactiveUsersSet = inactiveUsers.get(month);

				if (activeUsersSet != null && !activeUsersSet.isEmpty()) {
					activeUsersByMonth.put(monthName, activeUsersSet);
				}

				if (inactiveUsersSet != null && !inactiveUsersSet.isEmpty()) {
					inactiveUsersByMonth.put(monthName, inactiveUsersSet);
				}
			}
		}

		public String normalizeProvinceName(String provinceName) {
		    String cleanedName = Normalizer.normalize(provinceName, Normalizer.Form.NFD)
		        .replaceAll("\\p{M}", "") 
		        .replaceAll("region\\s*[IVXLCDM]+", "") 
		        .replaceAll("[^a-zA-Z\\s]", "") 
		        .trim()
		        .toLowerCase();

		    String[] words = cleanedName.split("\\s+");
		    Arrays.sort(words);
		    return String.join(" ", words);
		}
		
		public int createExcelHeaders(
		        SXSSFSheet sheet,
		        String communityId,
		        Long languageId,
		        Map<String, String> translations,
		        Map<String, Long> column,
		        Set<String> columnName,
		        RegistrationService registrationService
		) {
		    // ✅ Ensure headers are written only once
		    if (sheet.getPhysicalNumberOfRows() > 0) {
		        return sheet.getRow(0).getLastCellNum(); // Exit early if Row 0 already exists
		    }

		    // Create header row (Row 0)
		    Row rowhead = sheet.createRow(0);
		    int count = 0;

		    // --- Default headers ---
		    String[] defaultHeaders = {
		            "UserId", "NickName", "healthWorkerUsername", "healthWorkerId",
		            "OnboardingDate", "OnboardingTime", "IssuesReported", "LastUpdateDate",
		            "TypeOfUser", "Channel Type", "Phone number",
		            "GPS/Registration Province", "GPS/Registration District"
		    };

		    Set<String> excludedHeaders = new HashSet<>();

		    // Case 1: Exclude headers for communityId = "f1da0889727ed417e806f579076f1ea8"
		    if ("f1da0889727ed417e806f579076f1ea8".equalsIgnoreCase(communityId)) {
		        excludedHeaders.add("NickName");
		        excludedHeaders.add("Phone number");
		        excludedHeaders.add("healthWorkerUsername");
		        excludedHeaders.add("healthWorkerId");
		    }

		    // Case 2: Exclude headers for communityId = "6b35af9c8d47f9beebc5d0535dc09cd5"
		    if ("6b35af9c8d47f9beebc5d0535dc09cd5".equalsIgnoreCase(communityId)) {
		        excludedHeaders.add("NickName");
		        excludedHeaders.add("healthWorkerUsername");
		        excludedHeaders.add("healthWorkerId");
		        excludedHeaders.add("TypeOfUser");
		        excludedHeaders.add("GPS/Registration Province");
		        excludedHeaders.add("GPS/Registration District");
		    }

		    boolean isTargetCommunity =
		            "6beb409d6437a8c5946b59cdbcf36bdc".equalsIgnoreCase(communityId);
		    boolean insertedActiveUsage = false;

		    for (String header : defaultHeaders) {
		        if (excludedHeaders.contains(header)) continue;

		        // write the default header
		        rowhead.createCell(count++).setCellValue(translations.getOrDefault(header, header));

		        // Immediately after "TypeOfUser", inject these two headers only for the target community
		        if (isTargetCommunity && !insertedActiveUsage && "TypeOfUser".equals(header)) {
		            // Active/Inactive
		            rowhead.createCell(count++)
		                   .setCellValue(translations.getOrDefault("Active/Inactive", "Active/Inactive"));

		            // Usage in minutes
		            rowhead.createCell(count++)
		                   .setCellValue(translations.getOrDefault("Usage in minutes", "Usage in minutes"));

		            insertedActiveUsage = true;
		        }
		    }

		    // --- Community-specific extra headers (keep your existing logic) ---
		    if (communityId.equalsIgnoreCase("0af5b9b6bd80899082419998cb3bf18b")) {
		        rowhead.createCell(count++)
		                .setCellValue(translations.getOrDefault("Active/InActive", "Active/InActive"));
		        rowhead.createCell(count++)
		                .setCellValue(translations.getOrDefault("Daily Reminders Answered", "Daily Reminders Answered"));
		        rowhead.createCell(count++)
		                .setCellValue(translations.getOrDefault("Fortnightly Reminders", "Fortnightly Reminders"));
		    } else if (communityId.equalsIgnoreCase("46a21c34d7461fd0e8c5041e48e3eb07")) {
		        rowhead.createCell(count++)
		                .setCellValue(translations.getOrDefault("Type Of Patient", "Type Of Patient"));
		        rowhead.createCell(count++)
		                .setCellValue(translations.getOrDefault("No.Of Household Contacts", "No.Of Household Contacts"));
		        rowhead.createCell(count++)
		                .setCellValue(translations.getOrDefault("IndexUserId", "IndexUserId"));
		    } else if (communityId.equalsIgnoreCase("fee5c0c217af285485abb2e583cb806c")) {
		        rowhead.createCell(count++)
		                .setCellValue(translations.getOrDefault("Device IMEI", "Device IMEI"));
		    }

		    // --- Registration Questions (unchanged) ---
		    GetRegistrationQuestionsRequest registrationQuestionsRequest = new GetRegistrationQuestionsRequest();
		    registrationQuestionsRequest.setCommunityId(communityId);
		    registrationQuestionsRequest.setLanguageId(languageId);
		    UserDTO userDTO = new UserDTO();

		    List<GetRegistrationQuestionsResponse> questionsList =
		            registrationService.getRegistrationQuestionsForDashboard(registrationQuestionsRequest, userDTO);

		    Set<String> uniqueQuestions = new HashSet<>();

		    for (GetRegistrationQuestionsResponse question : questionsList) {
		        RegistrationQuestionResponse parentQuestion = question.getQuestionList().get(0);
		        String parentQuestionName = parentQuestion.getName();

		        if (parentQuestionName != null
		                && Boolean.TRUE.equals(parentQuestion.getIsActive())
		                && !"Image".equalsIgnoreCase(parentQuestion.getType())) {

		            if (uniqueQuestions.add(parentQuestionName)) {
		                rowhead.createCell(count).setCellValue(parentQuestionName);
		                column.put(parentQuestionName, (long) count);
		                columnName.add(parentQuestionName);
		                count++;
		            }
		        }

		        for (RegistrationDependentQuestionsResponse dependentQuestion
		                : parentQuestion.getDependentQuestionsList()) {
		            count = processDependentQuestions(
		                    dependentQuestion, 1, column, columnName, rowhead, count, uniqueQuestions
		            );
		        }
		    }

		    count = addDeviceDetailsHeaders(rowhead, translations, count);

		    return count; // Return last column index + 1
		}



		public static int processDependentQuestions(RegistrationDependentQuestionsResponse dependentQuestion,
				int depth, Map<String, Long> column, Set<String> columnName, Row rowhead, int count,
				Set<String> uniqueQuestions) {
			if (dependentQuestion.getIsActive() != null && dependentQuestion.getIsActive()) {
				String dependentQuestionName = dependentQuestion.getName().trim();

				if (!uniqueQuestions.contains(dependentQuestionName)) {
					rowhead.createCell(count).setCellValue(dependentQuestionName);
					uniqueQuestions.add(dependentQuestionName);
					columnName.add(dependentQuestionName);
					column.put(dependentQuestionName, (long) count);
					count++;
				}

				for (RegistrationDependentQuestionsResponse subDependentQuestion : dependentQuestion
						.getDependentQuestionsList()) {
					count = processDependentQuestions(subDependentQuestion, depth + 1, column, columnName,
							rowhead, count, uniqueQuestions);
				}
			}
			return count;
		}

		public void writeExcelRows(
		        SXSSFSheet sheet,
		        List<GetApplicantByFilterResponse> excelReportDataList,
		        Map<String, String> translations,
		        Map<String, Long> column,
		        Set<String> columnName,
		        List<MasterProvinceCommunitywise> masterProvinces,
		        String communityId,
		        CellStyle cellStyle
		) {

		    SimpleDateFormat utcDateFormatter = new SimpleDateFormat("dd-MMM-yyyy");
		    SimpleDateFormat utcTimeFormatter = new SimpleDateFormat("HH:mm:ss");
		    SimpleDateFormat utcDateTimeFormatter = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
		    utcDateFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
		    utcTimeFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
		    utcDateTimeFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));

		    int currentRow = sheet.getPhysicalNumberOfRows(); // Ensures appending

		    SXSSFSheet sxssfSheet = (SXSSFSheet) sheet;
		    sxssfSheet.setRandomAccessWindowSize(200); // Prevents excessive flushing

		    boolean isRestrictedCommunity =
		            "f1da0889727ed417e806f579076f1ea8".equalsIgnoreCase(communityId)
		         || "6b35af9c8d47f9beebc5d0535dc09cd5".equalsIgnoreCase(communityId);

		   //firebase call
		    boolean isUsageCommunity = "6beb409d6437a8c5946b59cdbcf36bdc".equalsIgnoreCase(communityId);

		    Map<String, Map<String, Object>> usageByUserId = Collections.emptyMap();
		    if (isUsageCommunity) {
		        try {
		            List<Map<String, Object>> usageList = masterDataService.fetchUserwiseUsageFromFirebase(communityId);
		            Map<String, Map<String, Object>> tmp = new HashMap<>(usageList != null ? usageList.size() : 16);
		            if (usageList != null) {
		                for (Map<String, Object> rec : usageList) {
		                    if (rec == null) continue;
		                    Object idObj = rec.get("id");
		                    if (idObj != null) {
		                        String id = idObj.toString();
		                        tmp.put(id, rec); 
		                    }
		                }
		            }
		            usageByUserId = tmp;
		        } catch (Exception e) {
		            usageByUserId = Collections.emptyMap();
		        }
		    }

		    Map<Long, DeviceDetails> deviceDetailsByUserId =
		            fetchDeviceDetailsByUserIds(excelReportDataList, communityId);
		    int deviceDetailsStartColumn = getDeviceDetailsStartColumn(sheet);

		    for (GetApplicantByFilterResponse data : excelReportDataList) {
		        Row row = sheet.getRow(currentRow);
		        if (row == null) {
		            row = sheet.createRow(currentRow);
		        }

		        int columnIndex = 0;

		        row.createCell(columnIndex++).setCellValue(data.getUserId());

		        if (!isRestrictedCommunity)
		            row.createCell(columnIndex++).setCellValue(
		                    data.getProfile() != null ? data.getProfile().getNickName() : "");

		        if (!isRestrictedCommunity)
		            row.createCell(columnIndex++).setCellValue(
		                    data.getHealthWorkerUserName() != null ? data.getHealthWorkerUserName() : "");

		        if (!isRestrictedCommunity) {
		            Cell healthWorkerIdCell = row.createCell(columnIndex);
		            Optional.ofNullable(data.getHealthWorkerId()).ifPresentOrElse(
		                    healthWorkerIdCell::setCellValue,
		                    healthWorkerIdCell::setBlank
		            );
		            columnIndex++;
		        }

		        // Onboarding Details 
		        Cell onboardingDateCell = row.createCell(columnIndex++);
		        onboardingDateCell.setCellStyle(cellStyle);
		        if (data.getOnboardingDate() != null) {
		            onboardingDateCell.setCellValue(compensateForExcelShift(data.getOnboardingDate()));
		        }

		        Cell onboardingTimeCell = row.createCell(columnIndex++);
		        onboardingTimeCell.setCellStyle(cellStyle);
		        if (data.getOnboardingDate() != null) {
		            if ("f1da0889727ed417e806f579076f1ea8".equalsIgnoreCase(communityId)) {
		                onboardingTimeCell.setCellValue(convertTimeToPST(data.getOnboardingDate()));
		            } else {
		                onboardingTimeCell.setCellValue(compensateForExcelShift(data.getOnboardingDate()));
		            }
		        }

		        row.createCell(columnIndex++).setCellValue(data.getNoOfIssuesRaised());

		        Cell lastIssueDateCell = row.createCell(columnIndex);
		        Optional.ofNullable(data.getLastIssueReportingDate()).ifPresent(value -> {
		            lastIssueDateCell.setCellStyle(cellStyle);
		            lastIssueDateCell.setCellValue(value);
		        });
		        columnIndex++;

		        if (!"6b35af9c8d47f9beebc5d0535dc09cd5".equalsIgnoreCase(communityId)) {
		            row.createCell(columnIndex++)
		                    .setCellValue(translations.getOrDefault(data.getRoleType(), data.getRoleType()));
		        }

		     
		        if (isUsageCommunity) {
		            Map<String, Object> usageRec = usageByUserId.get(String.valueOf(data.getUserId()));

		            Cell activeCell = row.createCell(columnIndex++);
		            if (usageRec != null && usageRec.get("active") != null) {
		                Object a = usageRec.get("active");
		                boolean active = (a instanceof Boolean) ? (Boolean) a : Boolean.parseBoolean(a.toString());
		                activeCell.setCellValue(active ? "Active" : "Inactive");
		            } else {
		                activeCell.setBlank();
		            }

		            Cell usageCell = row.createCell(columnIndex++);
		            if (usageRec != null && usageRec.get("usage") != null) {
		                Object u = usageRec.get("usage");
		                try {
		                    double minutes = Double.parseDouble(u.toString());
		                    usageCell.setCellValue(minutes);
		                } catch (NumberFormatException nfe) {
		                    usageCell.setBlank();
		                }
		            } else {
		                usageCell.setBlank();
		            }
		        }

		        String channel = (data.getCommunicationDetails() != null
		                && data.getCommunicationDetails().getChannel() != null)
		                ? translations.getOrDefault(data.getCommunicationDetails().getChannel(),
		                data.getCommunicationDetails().getChannel())
		                : "Mobile App";
		        row.createCell(columnIndex++).setCellValue(channel);

		        if (!isRestrictedCommunity)
		            row.createCell(columnIndex++).setCellValue(
		                    data.getPhoneNumber() != null ? data.getPhoneNumber() : "");

		        if (!isRestrictedCommunity) {
		            String provinceName = resolveProvinceName(data, masterProvinces);
		            row.createCell(columnIndex++).setCellValue(provinceName);
		        }

		        if (!isRestrictedCommunity) {
		            row.createCell(columnIndex++).setCellValue(
		                    (data.getLocationDetails() != null && data.getLocationDetails().getDistrict() != null)
		                            ? data.getLocationDetails().getDistrict()
		                            : "");
		        }

		        if (communityId.equalsIgnoreCase("0af5b9b6bd80899082419998cb3bf18b")) {
		            row.createCell(columnIndex++)
		                    .setCellValue(data.getIsActive() != null ? (data.getIsActive() ? "Active" : "Not Active") : "");

		            if (data.getReminderSurveyRaisedCount() != null) {
		                row.createCell(columnIndex).setCellValue(data.getReminderSurveyRaisedCount());
		            } else {
		                row.createCell(columnIndex).setBlank();
		            }
		            columnIndex++;

		            if (data.getFortnightlyReminders() != null) {
		                row.createCell(columnIndex).setCellValue(data.getFortnightlyReminders());
		            } else {
		                row.createCell(columnIndex).setBlank();
		            }
		            columnIndex++;

		        } else if (communityId.equalsIgnoreCase("46a21c34d7461fd0e8c5041e48e3eb07")) {
		            if (data.isIndexUser()) {
		                row.createCell(columnIndex++).setCellValue("Index User");
		                row.createCell(columnIndex++).setCellValue(getCountOfChildUser(communityId, data.getUserId()));
		            } else if (data.getIndexUserId() != null) {
		                row.createCell(columnIndex++).setCellValue("Household contact");
		                row.createCell(columnIndex++).setCellValue(data.getIndexUserId());
		            } else {
		                row.createCell(columnIndex++).setCellValue("");
		            }
		        } else if (communityId.equalsIgnoreCase("fee5c0c217af285485abb2e583cb806c")) {
		            row.createCell(columnIndex++)
		                    .setCellValue(data.getSerialNumber() != null ? data.getSerialNumber() : "");
		        }

		        if (data.getRegistrationInfoList() != null
		                && data.getRegistrationInfoList().getQuestionAnswerList() != null) {
		            writeRegistrationAnswers(data, row, column, columnName, columnIndex);
		        }

		        populateDeviceDetailsCells(row, data, deviceDetailsByUserId, deviceDetailsStartColumn);

		        currentRow++;
		    }
		}

		private static final String[] DEVICE_DETAIL_HEADERS = {
				"Device Version",
				"Cordova Version",
				"Device Model",
				"Device Manufacturer",
				"Device Serial Number",
				"Device UUID",
				"Device Platform"
		};

		private int addDeviceDetailsHeaders(Row rowhead, Map<String, String> translations, int startColumn) {
			int count = startColumn;
			for (String header : DEVICE_DETAIL_HEADERS) {
				rowhead.createCell(count++)
						.setCellValue(translations.getOrDefault(header, header));
			}
			return count;
		}

		private int getDeviceDetailsStartColumn(SXSSFSheet sheet) {
			Row headerRow = sheet.getRow(0);
			if (headerRow == null || headerRow.getLastCellNum() < DEVICE_DETAIL_HEADERS.length) {
				return -1;
			}
			return headerRow.getLastCellNum() - DEVICE_DETAIL_HEADERS.length;
		}

		private Map<Long, DeviceDetails> fetchDeviceDetailsByUserIds(
				List<GetApplicantByFilterResponse> excelReportDataList, String communityId) {
			Set<Long> userIds = excelReportDataList.stream()
					.map(GetApplicantByFilterResponse::getUserId)
					.filter(Objects::nonNull)
					.collect(Collectors.toSet());
			if (userIds.isEmpty()) {
				return Collections.emptyMap();
			}
			Query userQuery = new Query(Criteria.where("_id").in(userIds).and("communityId").is(communityId));
			userQuery.fields().include("deviceDetails");
			List<User> users = mongoTemplate.find(userQuery, User.class);
			Map<Long, DeviceDetails> deviceDetailsByUserId = new HashMap<>();
			for (User user : users) {
				deviceDetailsByUserId.put(user.getId(), user.getDeviceDetails());
			}
			return deviceDetailsByUserId;
		}

		private void populateDeviceDetailsCells(Row row, GetApplicantByFilterResponse reportRow,
				Map<Long, DeviceDetails> deviceDetailsByUserId, int startColumn) {
			if (startColumn < 0) {
				return;
			}
			DeviceDetails deviceDetails = null;
			if (reportRow.getUserId() != null) {
				deviceDetails = deviceDetailsByUserId.get(reportRow.getUserId());
			}
			row.createCell(startColumn).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getVersion() : null));
			row.createCell(startColumn + 1).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getCordova() : null));
			row.createCell(startColumn + 2).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getModel() : null));
			row.createCell(startColumn + 3).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getManufacturer() : null));
			row.createCell(startColumn + 4).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getSerialNumber() : null));
			row.createCell(startColumn + 5).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getUuid() : null));
			row.createCell(startColumn + 6).setCellValue(safeDeviceField(deviceDetails != null ? deviceDetails.getPlatform() : null));
		}

		private String safeDeviceField(String value) {
			return value != null ? value : "";
		}

		private Date compensateForExcelShift(Date utcDate) {
		    long offsetMillis = TimeZone.getDefault().getOffset(utcDate.getTime());
		    return new Date(utcDate.getTime() - offsetMillis); 
		}
		
	    public static String convertTimeToPST(Date utcDate) {
	        // Create a formatter for PST time only
	        SimpleDateFormat pstTimeFormat = new SimpleDateFormat("HH:mm:ss");
	        pstTimeFormat.setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));

	        // Format the time
	        return pstTimeFormat.format(utcDate);
	    }


		
		public String resolveProvinceName(GetApplicantByFilterResponse data, List<MasterProvinceCommunitywise> masterProvinces) {
		    String provinceFromCases = (data.getLocationDetails() != null && data.getLocationDetails().getProvince() != null)
		            ? data.getLocationDetails().getProvince().trim()
		            : "";

		    String normalizedProvince = normalizeProvinceName(provinceFromCases);

		    for (MasterProvinceCommunitywise masterProvince : masterProvinces) {
		        if (normalizeProvinceName(masterProvince.getProvincename()).equalsIgnoreCase(normalizedProvince)) {
		            return masterProvince.getProvincename();
		        }
		    }

		    for (MasterProvinceCommunitywise masterProvince : masterProvinces) {
		        Object aliasNames = masterProvince.getProvincealiasname(); // Store as Object

		        if (aliasNames instanceof List<?>) { // Ensure it's a List
		            for (Object alias : (List<?>) aliasNames) {
		                if (alias instanceof String) { // Ensure each item is a String
		                    if (normalizeProvinceName((String) alias).equalsIgnoreCase(normalizedProvince)) {
		                        return masterProvince.getProvincename();
		                    }
		                }
		            }
		        }
		    }


		    return provinceFromCases; // Default to original province if no match is found
		}

		public void writeRegistrationAnswers(GetApplicantByFilterResponse data, Row row, Map<String, Long> column,
				Set<String> columnName, int columnIndex) {

			List<JSONObject> regQuestionAnswerList = data.getRegistrationInfoList().getQuestionAnswerList();

			Map<String, String> answerMap = new HashMap<>();

			for (JSONObject regQuesAnswers : regQuestionAnswerList) {
				try {
					String questionName = regQuesAnswers.optString("name", "");
					JSONArray responseArray = regQuesAnswers.optJSONArray("responseList");

					if (responseArray == null || responseArray.isEmpty()) {
						responseArray = regQuesAnswers.optJSONArray("selectedOption");
					}

					if (responseArray != null && !responseArray.isEmpty()) {
						String cleanResponse = responseArray.toString().replace("[", "").replace("]", "").replace("\"",
								"");
						answerMap.put(questionName, cleanResponse);
					}
				} catch (JSONException e) {
					e.printStackTrace();
				}
			}

			for (String question : columnName) {
				int colIndex = column.getOrDefault(question, (long) columnIndex).intValue();
				String response = answerMap.getOrDefault(question, ""); // or use "" if you prefer blank
				row.createCell(colIndex).setCellValue(response);
			}
		}



		
		public Long getCountOfChildUser(String communityId,Long userId) {
			try {
				if(communityId!=null && userId!=null)
				{
							Query query= new Query(Criteria.where("communityId").is(communityId))
									.addCriteria(Criteria.where("isActive").is(true))
									.addCriteria(Criteria.where("indexUserId").is(userId));
							return mongoTemplate.count(query, User.class);
				}
				throw new BadRequestException(ErrorMessages.BAD_REQUEST); 
			}
			catch(Exception ex)
			{
				throw ex;
			}
		}

		
		public void validateDuplicateUser(AddApplicantRequest request) {
		    boolean isDuplicateUser = (request.getSocialUID() != null && 
		        userRepository.existsByCommunityIdAndSocialUIDAndIsActive(request.getCommunityId(), request.getSocialUID(), true)) 
		        || (request.getDeviceDetails().getSerialNumber() != null && 
		        userRepository.existsByCommunityIdAndDeviceDetails_SerialNumberAndIsActive(request.getCommunityId(), request.getDeviceDetails().getSerialNumber(), true));

		    if (isDuplicateUser) {
		        throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
		    }
		}

		public AddApplicantResponse processHealthWorkerApplicant(AddApplicantRequest request) {
		    if (!userRepository.existsByCommunityIdAndIdAndIsActive(request.getCommunityId(), request.getHealthWorkerId(), true)) {
		        throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		    }
		    
		   
		    User user = createUser(request, getMasterCommunityRole(request), new LocationDetails());
		    user.setHealthWorkerId(request.getHealthWorkerId());
		    user = save(user);
		    
		    UserRegistrationInfo userRegistrationInfo = new UserRegistrationInfo(
					SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME), user.getId(),
					user.getUserName(), user.getUserType(), user.getCommunityId(),
					request.getRegistrationInfoList(), user.getLocationDetails(), Boolean.TRUE);
		    
		    userRegistrationInfoRepository.save(userRegistrationInfo);

			userServiceAsyncImpl.addUserAggregatedData(user, userRegistrationInfo);
		    
		    return buildResponse(user, getMasterCommunityRole(request), request);
		}

	
		public MasterCommunityRole getMasterCommunityRoleforAddApplicant(AddApplicantRequest request) {
			
			if ((request.getUserType() == null || request.getUserType().isEmpty()) && request.getRegistrationInfoList() != null) {
		        request.setUserType(Constants.APPLICANT_ROLE);
		    }
		    MasterCommunityRole role = communityRoleRepository.findByCommunityIdAndRoleNameAndMasterRoleType_RoleType(
		            request.getCommunityId(), request.getUserType(), request.getUserType());

		    if (role == null) {
		        List<MasterCommunityRole> roles = communityRoleRepository.findByCommunityIdAndMasterRoleType_RoleType(
		                request.getCommunityId(), Constants.GUEST_ROLE);
		        return roles.get(0);
		    }
		    return role;
		}

		public LocationDetails fetchLocationDetails(AddApplicantRequest request) {
		    try {
		        if (!request.getGeoLocation()) {
		            return new LocationDetails();
		        }
		        Query query = new Query(Criteria.where("_id").is(request.getCommunityId()));
		        ServerConfiguration serverConfig = mongoTemplate.findOne(query, ServerConfiguration.class);

		        return new GeoCodeParser().getLocationInfo(
		            request.getProfile().getLocation().getCoordinates().get(0).toString(),
		            request.getProfile().getLocation().getCoordinates().get(1).toString(),
		            apikey, serverConfig);
		    } catch (Exception e) {
		        return new LocationDetails();
		    }
		}

		
		public User createUserforAddApllicant(AddApplicantRequest request, MasterCommunityRole role, LocationDetails location) {
		    return new User(
		        SequenceGenerator.generateSequence(User.SEQUENCE_NAME),
		        request.getUserName(),
		        request.getUserType() != null ? request.getUserType() : Constants.GUEST_ROLE,
		        request.getCommunityId(),
		        request.getProfile(),
		        role.getId(),
		        role.getMasterRoleType().getRoleType(),
		        request.getVerificationCode(),
		        request.getDeviceDetails(),
		        request.getCommunicationDetails(),
		        request.getPreferredLanguageId() != null ? request.getPreferredLanguageId() : Constants.DEFAULT_LANGUAGE_ID,
		        location,
		        request.getExternalUserFlag(),
		        request.getExternalUser(),
		        "admin",
		        request.isSkip()
		    );
		}
		
		public void processHealthWorker(User user, AddApplicantRequest request) {
		    if (request.getHealthWorkerFlag()) {
		        user.setHealthWorkerId(request.getHealthWorkerId());
		        save(user);
		    }
		}

		public void processExternalUser(User user, AddApplicantRequest request) {
		    if (request.getExternalUserFlag() && request.getExternalUser().getProviderFlag()) {
		        user.setImonProviderId(user.getId());
		        save(user);
		    }
		}

		public void processChildUser(User user, AddApplicantRequest request, MasterCommunityRole role, LocationDetails location) {
		    if (!request.getIsSelfEnrollment() && request.getRelation() != null && !request.getRelation().isEmpty()) {
		        User childUser = createUserforAddApllicant(request, role, location);
		        childUser = save(childUser);

		        UserRelationLinking relation = new UserRelationLinking(
		            SequenceGenerator.generateSequence(UserRelationLinking.SEQUENCE_NAME),
		            request.getCommunityId(), user.getId(),
		            user.getSocialUID(),
		            childUser.getId(), null,
		            request.getRelation(), true);
		        userRelationLinkingRepository .save(relation);

		        UserRegistrationInfo registrationInfo = new UserRegistrationInfo(
		            SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME),
		            childUser.getId(), childUser.getUserName(),
		            childUser.getUserType(),
		            childUser.getCommunityId(),
		            request.getRegistrationInfoList(), location, true);
		        userRegistrationInfoRepository.save(registrationInfo);
		    }
		}

		public AddApplicantResponse buildResponse(User user, MasterCommunityRole role, AddApplicantRequest request) {
		    GetRoleDetailsRequest roleRequest = new GetRoleDetailsRequest();
		    roleRequest.setComponentId(1L);

		    return new AddApplicantResponse(
		        user.getId(),
		        user.getCommunityId(),
		        user.getCommunicationDetails(),
		        user.getPreferredLangugeId(),
		        user.getRoleId(),
		        role.getRoleName(),
		        user.getRoleType(),
		        user.getUserType(),
		        roleAuthorityServiceImpl.customizedComponentList(roleRequest, role, false, false).getComponentList(),
		        user.getLocationDetails(),
		        user.getExternalUser(),
		        user.getExternalUserFlag(),
		        request.isSkip()
		    );
		}

		public void saveUserRegistrationInfo(User user, AddApplicantRequest request, LocationDetails location) {
			if (request.getRegistrationInfoList() != null) {
		        
		        UserRegistrationInfo userRegistrationInfo = new UserRegistrationInfo(
		            SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME),
		            user.getId(),
		            user.getUserName(),
		            user.getUserType(),
		            user.getCommunityId(),
		            request.getRegistrationInfoList(),
		            location,
		            true // ✅ Mark active
		        );

		        UserRegistrationInfo savedRegistrationInfo = userRegistrationInfoRepository.save(userRegistrationInfo);

		        if (savedRegistrationInfo.getId() == null) {
		            throw new InternalServerException("UserRegistrationInfo save failed for user: " + user.getId());
		        }

		        userServiceAsyncImpl.addUserAggregatedData(user, savedRegistrationInfo);
		    } else {
		    }
		}


		public List<GetApplicantByFilterResponse> getCachedApplicantData(GetApplicantByFilterRequest request) {
		    ObjectMapper objectMapper = new ObjectMapper();
		    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		    
		 // ✅ Skip cache entirely when userIds is set
		    // This is the Excel path — userIds is set to only the users in the case list
		    // Caching this would pollute the cache with partial results
		    if (request.getUserIds() != null ) {
		        return Collections.emptyList(); // force fresh DB fetch
		    }

		    try {
		        String jsonString = objectMapper.writeValueAsString(request);
		        Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getApplicantByFilter"))
		                .addCriteria(Criteria.where("key").is(jsonString));

		        List<CommunityCacheData> cachedData = mongoTemplate.find(cacheQuery, CommunityCacheData.class);

		        return cachedData.stream()
		                .flatMap(data -> data.getGetApplicantByFilterResponse().stream())
		                .collect(Collectors.toList());
		    } catch (Exception e) {
		        return Collections.emptyList();
		    }
		}
		
		
		public void initializeGlobalFilters(GetApplicantByFilterRequest request) {
		    if (request.getGlobalFilters() == null) {
		        request.setGlobalFilters(new GlobalFilters());
		    }

		    if (request.getGlobalFilters().getUserRegistrationFilterData() == null) {
		        request.getGlobalFilters().setUserRegistrationFilterData(new UserRegistrationQuestionOptionData());
		    }
		}

		
//		public Query buildUserQuery(GetApplicantByFilterRequest request, Set<Long> filteredUsers) {
//		    Query query = new Query();
//
//		    if (request.getLimitToApply() && request.getLimitFrom() != null && request.getLimitTo() != null) {
//		        query.skip(request.getLimitFrom()).limit(request.getLimitTo() - request.getLimitFrom());
//		    }
//
//		    if (request.getRoleType() != null) {
//		        query.addCriteria(Criteria.where("roleType").in(request.getRoleType()));
//		    }
//		 // ✅ ADD THESE 4 LINES — filter by specific userIds when provided
//		    // This prevents loading ALL 50k community users when we only need a subset
//		    if (request.getUserIds() != null) {
//		        query.addCriteria(Criteria.where("_id").in(request.getUserIds()));
//		    }
//
//		    // Convert GetApplicantByFilterRequest to GetIndicatorCountQuestionWiseRequest
//		    GetIndicatorCountQuestionWiseRequest indicatorRequest = new GetIndicatorCountQuestionWiseRequest();
//		    indicatorRequest.setCommunityId(request.getCommunityId());
//		    indicatorRequest.setDateFilter(request.getGlobalFilters() != null ? request.getGlobalFilters().getDateFilter() : null);
//		    indicatorRequest.setLocationFilters(request.getGlobalFilters() != null ? request.getGlobalFilters().getLocationFilters() : null);
//		    
//		    if (request.getGlobalFilters() != null && request.getGlobalFilters().getDataSourceFilter() != null &&
//		        request.getGlobalFilters().getDataSourceFilter().getService() != null &&
//		        !request.getGlobalFilters().getDataSourceFilter().getService().isEmpty()) {
//		        indicatorRequest.setDataSourceFilter(request.getGlobalFilters().getDataSourceFilter());
//		    }
//		    
//		    if (request.getGlobalFilters() != null && request.getGlobalFilters().getServiceIds() != null &&
//		        !request.getGlobalFilters().getServiceIds().isEmpty()) {
//		        indicatorRequest.setServiceIds(request.getGlobalFilters().getServiceIds());
//		    }
//
//		    return communityServiceImpl.guerywithFiltersforUsersGetApplicantByFilter(indicatorRequest, filteredUsers, query)
//		            .with(Sort.by(Sort.Direction.DESC, "_id"));
//		}

		public Query buildUserQuery(GetApplicantByFilterRequest request, Set<Long> filteredUsers) {
		    Query query = new Query();

		    // FIX: REMOVE this block — skip/limit is now applied in the batch loop only
		    // if (request.getLimitToApply() && request.getLimitFrom() != null...) { ... }

		    if (request.getRoleType() != null) {
		        query.addCriteria(Criteria.where("roleType").in(request.getRoleType()));
		    }

		    if (request.getUserIds() != null) {
		        query.addCriteria(Criteria.where("_id").in(request.getUserIds()));
		    }

		    GetIndicatorCountQuestionWiseRequest indicatorRequest =
		            new GetIndicatorCountQuestionWiseRequest();
		    indicatorRequest.setCommunityId(request.getCommunityId());
		    indicatorRequest.setDateFilter(request.getGlobalFilters() != null
		            ? request.getGlobalFilters().getDateFilter() : null);
		    indicatorRequest.setLocationFilters(request.getGlobalFilters() != null
		            ? request.getGlobalFilters().getLocationFilters() : null);

		    if (request.getGlobalFilters() != null
		            && request.getGlobalFilters().getDataSourceFilter() != null
		            && request.getGlobalFilters().getDataSourceFilter().getService() != null
		            && !request.getGlobalFilters().getDataSourceFilter().getService().isEmpty()) {
		        indicatorRequest.setDataSourceFilter(
		                request.getGlobalFilters().getDataSourceFilter());
		    }

		    if (request.getGlobalFilters() != null
		            && request.getGlobalFilters().getServiceIds() != null
		            && !request.getGlobalFilters().getServiceIds().isEmpty()) {
		        indicatorRequest.setServiceIds(request.getGlobalFilters().getServiceIds());
		    }

		    return communityServiceImpl
		            .guerywithFiltersforUsersGetApplicantByFilter(
		                    indicatorRequest, filteredUsers, query)
		            .with(Sort.by(Sort.Direction.DESC, "_id"));
		}
		
		public List<UserRegistrationInfo> fetchUserRegistrationData(GetApplicantByFilterRequest request, List<User> users) {
		    Set<Long> userIds = users.stream().map(User::getId).collect(Collectors.toSet());
		    return userRegistrationInfoRepository.findByUserIdIn(userIds);
		}
		
	
		
		

		public List<CaseSetForService> fetchCaseData(GetApplicantByFilterRequest request, List<User> users) {
		    Set<Long> userIds = users.stream().map(User::getId).collect(Collectors.toSet());
		    
		    //return mongoTemplate.find(new Query(Criteria.where("userId").in(userIds)), CaseSetForService.class);
		    

		    // ✅ Add field projection — only fetch userId and serviceId
		    // The original loads ENTIRE case documents including questionResponse which is huge
		    Query query = new Query(Criteria.where("userId").in(userIds));
		    query.fields().include("userId").include("serviceId"); // only what groupCaseDataByUser needs

		    return mongoTemplate.find(query, CaseSetForService.class);
		}
		
		
		

//		public GetApplicantByFilterResponse buildApplicantResponse(
//		        User user,
//		        Map<Long, UserRegistrationInfo> userRegMap,
//		        Map<Long, List<String>> groupedCaseData,
//		        Map<Long, String> healthWorkerIdMap, 
//		        Map<Long, String> serviceLanguageMap,
//		        Map<Integer, RegistrationQuestions> registrationQuestionMap,
//		        List<RegistrationDependentQuestions> registrationDependentList,
//		        GetApplicantByFilterRequest request) {
//
//		    // ✅ Ensure user is not null
//		    if (user == null) {
//		        return new GetApplicantByFilterResponse();
//		    }
//
//		    // ✅ Extract Registration Info & Issues Reported (Avoid Nulls)
//		    UserRegistrationInfo userRegInfo = userRegMap.get(user.getId());
//		    List<String> issuesReported = groupedCaseData.getOrDefault(user.getId(), Collections.emptyList());
//
//		    // ✅ Extract Health Worker Details
//		    Long healthWorkerId = user.getHealthWorkerId();
//		    HealthWorkerDetails healthWorkerDetails = null;
//		    String healthWorkerUserName = null;
//
//		    
//		    if (healthWorkerId != null) {
//		       //  Check if healthWorkerIdMap contains the ID
//		        healthWorkerUserName = healthWorkerIdMap.getOrDefault(healthWorkerId, "Unknown");
//		    	//new
//		    	
//
//		        // Fetch detailed Health Worker Info
//		       healthWorkerDetails = getHealthWorkerDetails(healthWorkerId);
//		   }
//
//		    // ✅ Extract Serial Number
//		    String serialNumber = Optional.ofNullable(user.getDeviceDetails())
//		                                  .map(DeviceDetails::getSerialNumber)
//		                                  .orElse(" ");
//
//		    // ✅ Extract Phone Number (Safe Splitting)
//		    String phoneNumber = Optional.ofNullable(user.getSocialUID())
//		                                 .filter(uid -> uid.contains("_"))
//		                                 .map(uid -> uid.split("_", 2))
//		                                 .filter(parts -> parts.length == 2)
//		                                 .map(parts -> parts[1])
//		                                 .orElse(" ");
//
//		    // ✅ Process Registration Data
//		    RegistrationInfoList registrationInfoList = null;
//		    if (request.getRegistrationInfoFlag() && userRegInfo != null && userRegInfo.getRegistrationInfoList() != null) {
//		        registrationInfoList = request.getIsDashboard()
//		                ? userRegInfo.getRegistrationInfoList()
//		                : sortingResponsesList(userRegInfo.getRegistrationInfoList(), registrationQuestionMap, registrationDependentList);
//		    }
//
//		    // ✅ Return Constructed Response
//		    return new GetApplicantByFilterResponse(
//		            user.getId(),
//		            user.getUserName(),
//		            user.getRoleType(),
//		            user.getUserType(),
//		            user.getProfile(),
//		            user.getLocationDetails(),
//		            user.getCreatedDate(),
//		            registrationInfoList,
//		            issuesReported.size(), 
//		            user.getCommunicationDetails(),
//		            user.getLastModifiedDate(),
//		            phoneNumber, 
//		            healthWorkerDetails, 
//		            healthWorkerId, 
//		            healthWorkerUserName, 
//		            serialNumber, 
//		            user.getIndexUserId(),
//		            user.isIndexUser()
//		    );
//		}
		
		
		public GetApplicantByFilterResponse buildApplicantResponse(
		        User user,
		        Map<Long, UserRegistrationInfo> userRegMap,
		        Map<Long, List<String>> groupedCaseData,
		        Map<Long, String> healthWorkerIdMap,
		        Map<Long, String> serviceLanguageMap,
		        Map<Integer, RegistrationQuestions> registrationQuestionMap,
		        List<RegistrationDependentQuestions> registrationDependentList,
		        Map<Long, HealthWorkerDetails> healthWorkerDetailsMap, // ← NEW PARAM
		        GetApplicantByFilterRequest request) {

		    if (user == null) {
		        return new GetApplicantByFilterResponse();
		    }

		    UserRegistrationInfo userRegInfo = userRegMap.get(user.getId());
		    List<String> issuesReported = groupedCaseData.getOrDefault(
		            user.getId(), Collections.emptyList());

		    Long healthWorkerId = user.getHealthWorkerId();
		    HealthWorkerDetails healthWorkerDetails = null;
		    String healthWorkerUserName = null;

		    if (healthWorkerId != null) {
		        healthWorkerUserName = healthWorkerIdMap.getOrDefault(healthWorkerId, "Unknown");
		        // FIX: use pre-built map — no DB call
		        healthWorkerDetails = healthWorkerDetailsMap.get(healthWorkerId);
		    }

		    String serialNumber = Optional.ofNullable(user.getDeviceDetails())
		            .map(DeviceDetails::getSerialNumber)
		            .orElse(" ");

		    String phoneNumber = Optional.ofNullable(user.getSocialUID())
		            .filter(uid -> uid.contains("_"))
		            .map(uid -> uid.split("_", 2))
		            .filter(parts -> parts.length == 2)
		            .map(parts -> parts[1])
		            .orElse(" ");

		    RegistrationInfoList registrationInfoList = null;
		    if (request.getRegistrationInfoFlag() && userRegInfo != null
		            && userRegInfo.getRegistrationInfoList() != null) {
		        registrationInfoList = request.getIsDashboard()
		                ? userRegInfo.getRegistrationInfoList()
		                : sortingResponsesList(userRegInfo.getRegistrationInfoList(),
		                        registrationQuestionMap, registrationDependentList);
		    }

		    return new GetApplicantByFilterResponse(
		            user.getId(),
		            user.getUserName(),
		            user.getRoleType(),
		            user.getUserType(),
		            user.getProfile(),
		            user.getLocationDetails(),
		            user.getCreatedDate(),
		            registrationInfoList,
		            issuesReported.size(),
		            user.getCommunicationDetails(),
		            user.getLastModifiedDate(),
		            phoneNumber,
		            healthWorkerDetails,
		            healthWorkerId,
		            healthWorkerUserName,
		            serialNumber,
		            user.getIndexUserId(),
		            user.isIndexUser()
		    );
		}

		
		public Map<Long, HealthWorkerDetails> fetchHealthWorkerDetailsMap(
		        GetApplicantByFilterRequest request) {

		    Query query = new Query(Criteria.where("communityId").is(request.getCommunityId())
		            .and("roleType").is("Health Worker")   // only health workers, not all users
		            .and("userName").ne(null));

		    query.fields()
		            .include("_id")
		            .include("userName")
		            .include("profile")
		            .include("locationDetails");  // adjust to whatever HealthWorkerDetails needs

		    List<User> healthWorkers = mongoTemplate.find(query, User.class);

		    Map<Long, HealthWorkerDetails> map = new HashMap<>();
		    for (User hw : healthWorkers) {
		        HealthWorkerDetails details = getHealthWorkerDetails(hw); // build from object, no DB call
		        map.put(hw.getId(), details);
		    }
		    healthWorkers = null; // free after building map
		    return map;
		}

		public Map<Long, List<String>> groupCaseDataByUser(List<CaseSetForService> cases) {
		    return cases.stream()
		            .collect(Collectors.groupingBy(CaseSetForService::getUserId,
		                    Collectors.mapping(caseSet -> caseSet.getServiceId() != null ? caseSet.getServiceId().toString() : null,
		                            Collectors.toList())));
		}



		public Map<Long, String> fetchHealthWorkerData(GetApplicantByFilterRequest request) {
		    Query query = new Query(Criteria.where("communityId").is(request.getCommunityId())
		            .and("userName").ne(null));

		   // query.fields().include("userId").include("userName");

		    // ✅ FIX: was including "userId" which doesn't exist on User — should be "_id"
		    query.fields().include("_id").include("userName");

		    List<User> healthWorkers = mongoTemplate.find(query, User.class);

		    return healthWorkers.stream()
		            .collect(Collectors.toMap(User::getId, User::getUserName));
		}


		
		public Map<Long, String> fetchServiceData(GetApplicantByFilterRequest request) {
		    Query query = new Query(Criteria.where("communityId").is(request.getCommunityId())
		            .and("languageId").is(request.getLanguageId())
		            .and("isActive").is(true));

		    query.fields().include("serviceId").include("name");

		    List<MasterService> services = mongoTemplate.find(query, MasterService.class);

		    return services.stream().collect(Collectors.toMap(MasterService::getServiceId, MasterService::getName));
		}


		
		public Map<Integer, RegistrationQuestions> fetchRegistrationQuestions(GetApplicantByFilterRequest request) {
		    List<RegistrationQuestions> questions = registrationQuestionsRepository
		            .findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(request.getCommunityId(), request.getLanguageId());

		    return questions.stream()
		            .collect(Collectors.toMap(q -> q.getQuestionId().intValue(), q -> q));
		}

		
		public List<RegistrationDependentQuestions> fetchRegistrationDependentData(GetApplicantByFilterRequest request) {
		    return registrationDependentQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(request.getCommunityId(), request.getLanguageId());
		}


		public RegistrationInfoList sortingResponsesList(RegistrationInfoList registrationInfoList,
				Map<Integer, RegistrationQuestions> registrationQuestionMap, List<RegistrationDependentQuestions> depQuesList) {

			RegistrationInfoList registrationInfoResponseList = new RegistrationInfoList();
			try {

				if (registrationInfoList != null && registrationInfoList.getRegistrationInfo() != null
						&& registrationInfoList.getRegistrationInfo().size() > 0) {

					List<JSONObject> userRegistrationReponseList = new ArrayList<JSONObject>();
					
					Map<Integer, RegistrationDependentQuestions> dependentRegistrationQuestionMap = new HashMap<Integer, RegistrationDependentQuestions>();
					for (RegistrationDependentQuestions registrationDependentQuestions : depQuesList) {
						dependentRegistrationQuestionMap.put(
								registrationDependentQuestions.getSubQuestionId().intValue(),
								registrationDependentQuestions);
						
						
					}

					flatAnswerResponse(registrationInfoList, registrationQuestionMap, userRegistrationReponseList,
							dependentRegistrationQuestionMap);

					registrationInfoResponseList.setLanguageId(
							registrationInfoList.getLanguageId() != null ? registrationInfoList.getLanguageId() : 0);

					registrationInfoResponseList.setQuestionAnswerList(userRegistrationReponseList);
					registrationInfoResponseList.setRegistrationInfo(registrationInfoList.getRegistrationInfo());
				}

				return registrationInfoResponseList;

			} catch (BaseException e) {
				throw e;

			} catch (Exception e) {
				throw new InternalServerException();
			}

		}

		
		

		public void flatAnswerResponse(RegistrationInfoList registrationInfoList,
				Map<Integer, RegistrationQuestions> registrationQuestionMap, List<JSONObject> userRegistrationReponseList,
				Map<Integer, RegistrationDependentQuestions> dependentRegistrationQuestionMap) {
			JSONObject questionAnswerList;
			JSONArray responseList;
			for (RegistrationInfo registrationInfo : registrationInfoList.getRegistrationInfo()) {
				if(registrationInfo.getResponse() !=null && !registrationInfo.getResponse().isEmpty())
				{
				questionAnswerList = new JSONObject();

				responseList = new JSONArray();


				questionAnswerList.put("questionId", registrationInfo.getQuestionId());

				if (registrationQuestionMap.containsKey(registrationInfo.getQuestionId())) {
					RegistrationQuestions registrationQuestions = registrationQuestionMap
							.get(registrationInfo.getQuestionId());
					questionAnswerList.put("questionName", registrationQuestions.getQuestion());
					questionAnswerList.put("name", registrationQuestions.getName());
					questionAnswerList.put("title", registrationQuestions.getTitle());
					registrationInfo.setCommonIdentifier(registrationQuestions.getCommonIdentifier());
					questionAnswerList.put("commonIdentifier", registrationQuestions.getCommonIdentifier()!=null?registrationQuestions.getCommonIdentifier():"");
					registrationInfo.setOptionMap(registrationQuestions.getOptionMap());
					for (Object obj : registrationInfo.getResponse()) {

						if (obj != null && !String.valueOf(obj).equalsIgnoreCase("")) {
							if (obj.toString().length() < 4 && isNumber(obj.toString())
									&& registrationInfo.getOptionMap() != null
									&& registrationInfo.getOptionMap().containsKey(Integer.valueOf(obj.toString()))) {
								responseList.add(registrationQuestions.getOptionMap().get(Integer.valueOf(obj.toString())));
							} else
								responseList.add(obj);
						}
					}
				} else {
					questionAnswerList.put("questionName", registrationInfo.getQuestionName());
					questionAnswerList.put("name",
							registrationInfo.getName() != null ? registrationInfo.getName() : null);
					for (Object obj : registrationInfo.getResponse()) {

						if (obj != null && !String.valueOf(obj).equalsIgnoreCase("")) {
							if (obj.toString().length() < 4 && isNumber(obj.toString())
									&& registrationInfo.getOptionMap() != null
									&& registrationInfo.getOptionMap().containsKey(Integer.valueOf(obj.toString()))) {
								responseList.add(registrationInfo.getOptionMap().get(Integer.valueOf(obj.toString())));
							} else
								responseList.add(obj);
						}
					}
				}

				
				questionAnswerList.put("responseList", responseList);

				userRegistrationReponseList.add(questionAnswerList);
				
				if (registrationInfo.getDependentQuestionsList() != null
						&& registrationInfo.getDependentQuestionsList().size() > 0) {
					
					
						flatDependentAnswerResponse(registrationInfo.getDependentQuestionsList(),registrationQuestionMap,userRegistrationReponseList,
							dependentRegistrationQuestionMap) ;
					/*
					 * dependantQuestionResponseList = getDependentQuestionAnswerList(
					 * registrationInfo.getDependentQuestionsList(),
					 * dependentRegistrationQuestionMap);
					 * questionAnswerList.put("dependentQuestionsList",
					 * dependantQuestionResponseList);
					 */
					
				}
			}
			}
		}
		
		
		public void flatDependentAnswerResponse(List<RegistrationInfo> dependentQuestion,
				Map<Integer, RegistrationQuestions> registrationQuestionMap, List<JSONObject> userRegistrationReponseList,
				Map<Integer, RegistrationDependentQuestions> dependentRegistrationQuestionMap) {
			JSONObject questionAnswerList;
			JSONArray responseList;
			JSONArray dependantQuestionResponseList;
			for (RegistrationInfo registrationInfo : dependentQuestion) {
				if(registrationInfo.getResponse() !=null && !registrationInfo.getResponse().isEmpty())
				{
				questionAnswerList = new JSONObject();

				responseList = new JSONArray();

				dependantQuestionResponseList = new JSONArray();

				questionAnswerList.put("questionId", registrationInfo.getQuestionId());

				if (dependentRegistrationQuestionMap.containsKey(registrationInfo.getQuestionId())) {
					RegistrationDependentQuestions registrationQuestions = dependentRegistrationQuestionMap
							.get(registrationInfo.getQuestionId());
					questionAnswerList.put("questionName", registrationQuestions.getQuestion());
					questionAnswerList.put("name", registrationQuestions.getName());
					questionAnswerList.put("title", registrationQuestions.getTitle());
					registrationInfo.setCommonIdentifier(registrationQuestions.getCommonIdentifier());
					questionAnswerList.put("commonIdentifier", registrationQuestions.getCommonIdentifier()!=null?registrationQuestions.getCommonIdentifier():"");
					registrationInfo.setOptionMap(registrationQuestions.getOptionMap());
					for (Object obj : registrationInfo.getResponse()) {

						if (obj != null && !String.valueOf(obj).equalsIgnoreCase("")) {
							if (obj.toString().length() < 4 && isNumber(obj.toString())
									&& registrationInfo.getOptionMap() != null
									&& registrationInfo.getOptionMap().containsKey(Integer.valueOf(obj.toString()))) {
								responseList.add(registrationQuestions.getOptionMap().get(Integer.valueOf(obj.toString())));
							} else
								responseList.add(obj);
						}
					}
				} else {
					questionAnswerList.put("questionName", registrationInfo.getQuestionName());
					questionAnswerList.put("name",
							registrationInfo.getName() != null ? registrationInfo.getName() : null);
					for (Object obj : registrationInfo.getResponse()) {

						if (obj != null && !String.valueOf(obj).equalsIgnoreCase("")) {
							if (obj.toString().length() < 4 && isNumber(obj.toString())
									&& registrationInfo.getOptionMap() != null
									&& registrationInfo.getOptionMap().containsKey(Integer.valueOf(obj.toString()))) {
								responseList.add(registrationInfo.getOptionMap().get(Integer.valueOf(obj.toString())));
							} else
								responseList.add(obj);
						}
					}
				}

				
				questionAnswerList.put("responseList", responseList);

				
					userRegistrationReponseList.add(questionAnswerList);
				
				if (registrationInfo.getDependentQuestionsList() != null
						&& registrationInfo.getDependentQuestionsList().size() > 0) {
					
						flatDependentAnswerResponse(registrationInfo.getDependentQuestionsList(),registrationQuestionMap,userRegistrationReponseList,
							dependentRegistrationQuestionMap) ;
					/*
					 * dependantQuestionResponseList = getDependentQuestionAnswerList(
					 * registrationInfo.getDependentQuestionsList(),
					 * dependentRegistrationQuestionMap);
					 * questionAnswerList.put("dependentQuestionsList",
					 * dependantQuestionResponseList);
					 */
					
				}
				}
				
			}
		}

		
		public static boolean isNumber(String s) {
			for (int i = 0; i < s.length(); i++)
				if (Character.isDigit(s.charAt(i)) == false)
					return false;

			return true;
		}
		
		
		public HealthWorkerDetails getHealthWorkerDetails(Long healthWorkerId) {
			HealthWorkerDetails healthWorkerData = new HealthWorkerDetails();
			try {
				User user = userRepository.findByIdAndIsActiveTrue(healthWorkerId);
				if (user != null) {
					healthWorkerData.setUserName(user.getUserName() != null ? user.getUserName() : null);
					healthWorkerData
							.setLocationDetails(user.getLocationDetails() != null ? user.getLocationDetails() : null);
				}
				return healthWorkerData;

			} catch (BaseException e) {
				throw e;

			} catch (Exception e) {
				throw new InternalServerException();
			}
		}
		
		
		// NEW overload — builds HealthWorkerDetails from already-fetched User object
		// No DB call — used by fetchHealthWorkerDetailsMap
		public HealthWorkerDetails getHealthWorkerDetails(User user) {
		    HealthWorkerDetails healthWorkerData = new HealthWorkerDetails();
		    try {
		        if (user != null) {
		            healthWorkerData.setUserName(
		                    user.getUserName() != null ? user.getUserName() : null);
		            healthWorkerData.setLocationDetails(
		                    user.getLocationDetails() != null ? user.getLocationDetails() : null);
		        }
		        return healthWorkerData;
		    } catch (BaseException e) {
		        throw e;
		    } catch (Exception e) {
		        throw new InternalServerException();
		    }
		}
		
		
		/**
		 * Helper method to check if user has forum chat approval.
		 */
		public Boolean checkUserForumApproval(User user, Long forumId) {
			if (user.getForumDetails() == null) return Boolean.FALSE;

			return user.getForumDetails().stream()
					.filter(details -> details.getForumId().equals(forumId))
					.map(ForumApprovalDetails::getForumChatApproval)
					.findFirst()
					.orElse(Boolean.FALSE);
		}

		/**
		 * Helper method to add forum approval details if missing.
		 */
		public void addForumApprovalDetails(User user, CheckForumChatIsApprovedRequest request) {
			if (user.getForumDetails() == null) {
				user.setForumDetails(new ArrayList<>());
			}

			user.getForumDetails().add(new ForumApprovalDetails(
					request.getForumId(),
					request.getForumLabel(),
					Boolean.FALSE
			));

			save(user);
		}

		/**
		 * Fetches the list of forums requiring moderator approval.
		 */
		public List<ForumChat> fetchForumChats(ListApplicantChatApprovalRequest request) {
		    return forumChatRepository.findByCommunityIdAndIsModeratorRequired(request.getCommunityId(), Boolean.TRUE);
		}

		/**
		 * Builds a response for each forum chat with its list of pending users.
		 */
		public ResponseForumList buildResponseForumList(ForumChat forumChat, ListApplicantChatApprovalRequest request) {
		    List<User> eligibleUsers = fetchEligibleUsers(request, forumChat);
		    List<ResponsePendingForumUserList> pendingUserList = filterUsersByApproval(eligibleUsers, forumChat, request);

		    return new ResponseForumList(forumChat.getId(), forumChat.getLabel(), pendingUserList);
		}

		/**
		 * Fetches eligible users who belong to the community, have the required role,
		 * and are not the requesting user.
		 */
		public List<User> fetchEligibleUsers(ListApplicantChatApprovalRequest request, ForumChat forumChat) {
		    return userRepository.findByCommunityIdAndRoleTypeInAndIdNotAndForumDetails_ForumId(
		            request.getCommunityId(), request.getRoleType(), request.getUserId(), forumChat.getId());
		}

		/**
		 * Filters users based on forum chat approval status.
		 */
		public List<ResponsePendingForumUserList> filterUsersByApproval(List<User> userList, ForumChat forumChat,
		        ListApplicantChatApprovalRequest request) {

		    return userList.stream()
		            .flatMap(user -> user.getForumDetails().stream()
		                    .filter(forum -> forum.getForumId().equals(forumChat.getId())
		                            && request.getForumChatApproval().equals(forum.getForumChatApproval()))
		                    .map(forum -> new ResponsePendingForumUserList(
		                            user.getId(),
		                            user.getUserName(),
		                            user.getUserType(),
		                            user.getRoleType(),
		                            (user.getProfile() != null) ? user.getProfile().getAvtaar() : null)))
		            .collect(Collectors.toList());
		}
		
		
		
		public Map<Integer, Map<Integer, Integer>> sortingResponses(List<UserRegistrationInfo> userRegistrationInfoList) {
		    Map<Integer, Map<Integer, Integer>> questionAnswer = new LinkedHashMap<>();

		    for (UserRegistrationInfo userRegInfo : userRegistrationInfoList) {
		        processUserRegistrationInfo(userRegInfo, questionAnswer);
		    }

		    return questionAnswer;
		}

		/**
		 * Processes each UserRegistrationInfo and updates the questionAnswer map.
		 */
		public void processUserRegistrationInfo(UserRegistrationInfo userRegInfo, Map<Integer, Map<Integer, Integer>> questionAnswer) {
		    if (userRegInfo == null || userRegInfo.getRegistrationInfoList() == null) {
		        return;
		    }

		    List<RegistrationInfo> registrationInfos = userRegInfo.getRegistrationInfoList().getRegistrationInfo();
		    if (registrationInfos == null || registrationInfos.isEmpty()) {
		        return;
		    }

		    for (RegistrationInfo registrationInfo : registrationInfos) {
		        if (registrationInfo == null || registrationInfo.getResponse() == null || registrationInfo.getResponse().isEmpty()) {
		            continue;
		        }

		        Map<Integer, Integer> optionCount = questionAnswer.computeIfAbsent(registrationInfo.getQuestionId(), k -> new LinkedHashMap<>());

		        for (String response : registrationInfo.getResponse()) {
		            updateOptionCount(response, optionCount, registrationInfo);
		        }
		    }
		}

		/**
		 * Updates option count for a given response.
		 */
		public void updateOptionCount(String response, Map<Integer, Integer> optionCount, RegistrationInfo registrationInfo) {
		    if (isInteger(response)) {
		        int responseValue = Integer.parseInt(response);
		        if (registrationInfo.getOptionMap() != null && registrationInfo.getOptionMap().containsKey(responseValue)) {
		            optionCount.put(responseValue, optionCount.getOrDefault(responseValue, 0) + 1);
		        }
		    }
		}

		
		public static boolean isInteger(String s) {
			try {
				Integer.parseInt(s);
			} catch (NumberFormatException e) {
				return false;
			} catch (NullPointerException e) {
				return false;
			}
			return true;
		}	
		
		
		/**
		 * Fetch user indicator information.
		 */
		public UserIndicatorInfo fetchUserIndicatorInfo(GetAllIndicatorInfoByCommunityIdRequest request, 
		                                                 Date lastWeek, Date lastMonth, Date current) {
		    UserIndicatorInfo userIndicatorInfo = new UserIndicatorInfo();

		    int totalUsers = userRepository.findByCommunityIdAndRoleTypeIn(request.getCommunityId(),
		            Constants.APPLICANT_ROLE_TYPE).size();

		    userIndicatorInfo.setCountOfUsers(totalUsers);
		    userIndicatorInfo.setCountOfUsersPerWeek(userRepository.findByCommunityIdAndRoleTypeInAndCreatedDateBetween(
		            request.getCommunityId(), Constants.APPLICANT_ROLE_TYPE, lastWeek, current).size());
		    userIndicatorInfo.setCountOfUsersPerMonth(userRepository.findByCommunityIdAndRoleTypeInAndCreatedDateBetween(
		            request.getCommunityId(), Constants.APPLICANT_ROLE_TYPE, lastMonth, current).size());
		    userIndicatorInfo.setCountOfUsersUsingApp(totalUsers);
		    userIndicatorInfo.setCountOfUsersUsingWhatsapp(0);

		    return userIndicatorInfo;
		}

		/**
		 * Fetch content data indicator information.
		 */
		public ContentDataIndicatorInfo fetchContentDataIndicatorInfo(GetAllIndicatorInfoByCommunityIdRequest request) {
		    ContentDataIndicatorInfo contentDataIndicatorInfo = new ContentDataIndicatorInfo();

		    int totalContent = contentActionsRepository.findByCommunityId(request.getCommunityId()).size();
		    int viewedContent = contentActionsRepository
		            .findByCommunityIdOrderByTotalViewsAsc(request.getCommunityId()).size();

		    contentDataIndicatorInfo.setCountOfContentData(totalContent);
		    contentDataIndicatorInfo.setCountOfViewContentDataPerWeek(viewedContent);
		    contentDataIndicatorInfo.setCountOfViewContentDataPerMonth(viewedContent);
		    contentDataIndicatorInfo.setCountOfViewContentDataUsingApp(totalContent);
		    contentDataIndicatorInfo.setCountOfViewContentDataUsingWhatsapp(0);

		    return contentDataIndicatorInfo;
		}

		/**
		 * Fetch survey indicator information.
		 */
		public SurveyIndicatorInfo fetchSurveyIndicatorInfo(GetAllIndicatorInfoByCommunityIdRequest request,
		                                                     Date lastWeek, Date lastMonth, Date current) {
		    SurveyIndicatorInfo surveyIndicatorInfo = new SurveyIndicatorInfo();
		    Long languageId = request.getLanguageId() != null ? request.getLanguageId() : 1L;

		    surveyIndicatorInfo.setCountOfSurveys(masterSurveyRepository
		            .findByCommunityIdAndLanguageId(request.getCommunityId(), languageId).size());
		    surveyIndicatorInfo.setCountOfSurveysOfLastWeek(
		            masterSurveyRepository.findByCommunityIdAndLanguageIdAndCreatedDateBetween(
		                    request.getCommunityId(), languageId, lastWeek, current).size());
		    surveyIndicatorInfo.setCountOfSurveysOfLastMonth(
		            masterSurveyRepository.findByCommunityIdAndLanguageIdAndCreatedDateBetween(
		                    request.getCommunityId(), languageId, lastMonth, current).size());
		    surveyIndicatorInfo.setCountOfAppRegister(masterSurveyRepository
		            .findByCommunityIdAndLanguageIdAndChannelType(request.getCommunityId(), languageId, "APP").size());
		    surveyIndicatorInfo.setCountOfWhatsappRegister(masterSurveyRepository
		            .findByCommunityIdAndLanguageIdAndChannelType(request.getCommunityId(), languageId, "WHATSAPP").size());

		    return surveyIndicatorInfo;
		}

		/**
		 * Fetch service indicator information.
		 */
		public ServiceIndicatorInfo fetchServiceIndicatorInfo(GetAllIndicatorInfoByCommunityIdRequest request,
		                                                       Date lastWeek, Date lastMonth, Date current) {
		    ServiceIndicatorInfo serviceIndicatorInfo = new ServiceIndicatorInfo();
		    Long languageId = request.getLanguageId() != null ? request.getLanguageId() : 1L;

		    serviceIndicatorInfo.setCountOfServices(masterServiceRepository
		            .findByCommunityIdAndLanguageId(request.getCommunityId(), languageId).size());
		    serviceIndicatorInfo.setCountOfServicesOfLastWeek(
		            masterServiceRepository.findByCommunityIdAndLanguageIdAndCreatedDateBetween(
		                    request.getCommunityId(), languageId, lastWeek, current).size());
		    serviceIndicatorInfo.setCountOfServicesOfLastMonth(
		            masterServiceRepository.findByCommunityIdAndLanguageIdAndCreatedDateBetween(
		                    request.getCommunityId(), languageId, lastMonth, current).size());
		    serviceIndicatorInfo.setCountOfAppRegister(masterServiceRepository
		            .findByCommunityIdAndLanguageIdAndChannelType(request.getCommunityId(), languageId, "APP").size());
		    serviceIndicatorInfo.setCountOfWhatsappRegister(masterServiceRepository
		            .findByCommunityIdAndLanguageIdAndChannelType(request.getCommunityId(), languageId, "WHATSAPP").size());

		    return serviceIndicatorInfo;
		}

		/**
		 * Helper method to calculate date offsets.
		 */
		public Date getDateOffset(int days) {
		    return Date.from(LocalDateTime.now().plusDays(days).atZone(ZoneId.systemDefault()).toInstant());
		}
		
		
		/**
		 * Extract facilities from ContentData.
		 */
		public List<String> extractFacilitiesFromContentData(ContentData contentData) {
		    return contentData.getContentList().stream()
		            .flatMap(content -> content.getQuestionList().stream())
		            .filter(question -> "Facility".equalsIgnoreCase(question.getName()))
		            .flatMap(question -> question.getOptionMap().values().stream())
		            .collect(Collectors.toList());
		}

		/**
		 * Fetch facilities from Registration Questions.
		 */
		public List<String> fetchFacilitiesFromRegistration(GetFacilityListRequest request) {
		    GetRegistrationQuestionsRequest regRequest = new GetRegistrationQuestionsRequest(
		            request.getCommunityId(), 
		            request.getLanguageId() != null ? request.getLanguageId() : 1L);

		    List<GetRegistrationQuestionsAppResponse> registrationResponses = 
		            registrationService.getRegistrationQuestions(regRequest, null);

		    return registrationResponses.stream()
		            .flatMap(resp -> resp.getQuestionList().stream())
		            .filter(question -> "Facility".equalsIgnoreCase(question.getName()))
		            .flatMap(question -> question.getOptionMap().values().stream())
		            .collect(Collectors.toList());
		}
		
		
		public List<UserRegistrationInfo> getListOfSelectedFacility(Set<Long> userIds, String facilityName) {
		    try {
		        return userRegistrationInfoRepository.findByUserIdIn(userIds).stream()
		                .filter(Objects::nonNull)
		                .filter(userRegInfo -> userRegInfo.getRegistrationInfoList() != null)
		                .filter(userRegInfo -> hasFacilityMatch(userRegInfo, facilityName))
		                .collect(Collectors.toList());
		    } catch (Exception e) {
		        return Collections.emptyList();
		    }
		}
		
		/**
		 * Helper method to check if user has the selected facility.
		 */
		public boolean hasFacilityMatch(UserRegistrationInfo userRegInfo, String facilityName) {
		    return userRegInfo.getRegistrationInfoList().getRegistrationInfo().stream()
		            .filter(regInfo -> "Facility".equalsIgnoreCase(regInfo.getName()))
		            .flatMap(regInfo -> regInfo.getResponse().stream()
		                    .map(response -> regInfo.getOptionMap().getOrDefault(Integer.parseInt(response.toString()), "")))
		            .anyMatch(facility -> facility.equalsIgnoreCase(facilityName));
		}
		
		public JSONArray getDependentInsideDependentQuestionAnswerList(
		        List<RegistrationInfo> dependentQuestionsList,
		        Map<Integer, RegistrationQuestions> dependentRegistrationQuestionMap) {

		    try {
		        return dependentQuestionsList.stream()
		                .filter(Objects::nonNull)
		                .map(registrationInfo -> buildDependentQuestionObject(registrationInfo, dependentRegistrationQuestionMap))
		                .collect(JSONArray::new, JSONArray::add, JSONArray::addAll);

		    } catch (BaseException e) {
		        throw e;

		    } catch (Exception e) {
		        throw new InternalServerException();
		    }
		}

		/**
		 * Helper method to build the JSONObject for each dependent question.
		 */
		private JSONObject buildDependentQuestionObject(
		        RegistrationInfo registrationInfo, 
		        Map<Integer, RegistrationQuestions> dependentRegistrationQuestionMap) {

		    JSONObject questionObject = new JSONObject();
		    JSONArray responseList = new JSONArray();

		    questionObject.put("questionId", registrationInfo.getQuestionId());

		    if (dependentRegistrationQuestionMap.containsKey(registrationInfo.getQuestionId())) {
		        RegistrationQuestions registrationQuestions = dependentRegistrationQuestionMap.get(registrationInfo.getQuestionId());
		        questionObject.put("questionName", registrationQuestions.getQuestion());
		        questionObject.put("name", registrationQuestions.getName());
		        questionObject.put("title", registrationQuestions.getTitle());
		        registrationInfo.setOptionMap(registrationQuestions.getOptionMap());
		    } else {
		        questionObject.put("questionName", registrationInfo.getQuestionName());
		        questionObject.put("name", registrationInfo.getName() != null ? registrationInfo.getName() : null);
		    }

		    responseList.addAll(
		            registrationInfo.getResponse().stream()
		                    .filter(obj -> obj != null && !String.valueOf(obj).isEmpty())
		                    .map(obj -> isNumericAndValid(obj, registrationInfo.getOptionMap()) ?
		                            registrationInfo.getOptionMap().get(Integer.valueOf(obj.toString())) : obj)
		                    .collect(Collectors.toList()));

		    questionObject.put("responseList", responseList);

		    // Recursively add dependent questions if present
		    if (registrationInfo.getDependentQuestionsList() != null && !registrationInfo.getDependentQuestionsList().isEmpty()) {
		        JSONArray nestedResponses = getDependentInsideDependentQuestionAnswerList(
		                registrationInfo.getDependentQuestionsList(), dependentRegistrationQuestionMap);
		        questionObject.put("dependentResponses", nestedResponses);
		    }

		    return questionObject;
		}

		/**
		 * Helper method to check if the object is a valid numeric option.
		 */
		private boolean isNumericAndValid(Object obj, Map<Integer, String> optionMap) {
		    return obj.toString().length() < 3 && isNumber(obj.toString()) && optionMap.containsKey(Integer.valueOf(obj.toString()));
		}

		
		/**
		 * Helper method to validate the request parameters.
		 */
		public void validateUpdateRequest(UpdateCalenderRemainderForUserRequest request) {
		    if (request.getId() == 0L || request.getCommunityId() == null) {
		        throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		    }
		}

		/**
		 * Generic helper method to update values only if they are non-null.
		 */
		public <T> T getUpdatedValue(T newValue, T oldValue) {
		    return newValue != null ? newValue : oldValue;
		}
		
		
		public List<Long> getUniqueUserIds(String communityId, Long groupId, Long msgSenderUserId, Boolean moderatorApprovedUser) {
		    List<Long> uniqueUserIds = new ArrayList<>();
		    try {
		        if (communityId == null || communityId.isEmpty() || groupId == null) {
		            return uniqueUserIds;
		        }

		        List<User> forumGroupUserList = moderatorApprovedUser
		                ? userRepository.findByCommunityIdAndIsActiveTrueAndForumDetails_ForumId(communityId, groupId)
		                : userRepository.findByCommunityIdAndIsActiveTrue(communityId);

		        if (forumGroupUserList.isEmpty()) {
		            return uniqueUserIds;
		        }

		        Set<Long> userIds = new HashSet<>();

		        for (User user : forumGroupUserList) {
		            if (user == null || msgSenderUserId.equals(user.getId())) {
		                continue;
		            }

		            if (!moderatorApprovedUser) {
		                userIds.add(user.getId());
		                continue;
		            }

		            if (user.getForumDetails() != null) {
		                for (ForumApprovalDetails forumDetails : user.getForumDetails()) {
		                    if (forumDetails.getForumChatApproval()) {
		                        userIds.add(user.getId());
		                        break; // No need to check further forum details for the same user
		                    }
		                }
		            }
		        }

		        uniqueUserIds.addAll(userIds);

		    } catch (Exception e) {
		    }
		    return uniqueUserIds;
		}


		public Map<Long, List<RegistrationResponse>> registrationDetails(
		        List<GetRegistrationQuestionsAppResponse> getregistrationQuestionResponseList,
		        List<UserRegistrationInfo> registrationInfoList, String communityId, Long languageId) {

		    Map<Long, List<RegistrationResponse>> userResponseMap = new HashMap<>();

		    for (UserRegistrationInfo userRegistrationInfo : registrationInfoList) {
		        if (userResponseMap.containsKey(userRegistrationInfo.getUserId())) {
		            continue;
		        }

		        List<RegistrationResponse> registrationResponseList = new ArrayList<>();
		        Map<Integer, List<Object>> responseMap = new HashMap<>();

		        if (userRegistrationInfo != null 
		                && userRegistrationInfo.getRegistrationInfoList() != null 
		                && userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null) {

		            for (RegistrationInfo registrationInfo : userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo()) {
		                List<Object> responseObj = new ArrayList<>();

		                for (String response : registrationInfo.getResponse()) {
		                    if (response != null && !response.isEmpty() && response.length() < 4 
		                            && isNumber(response) && registrationInfo.getOptionMap().containsKey(Integer.valueOf(response))) {
		                        responseObj.add(registrationInfo.getOptionMap().get(Integer.valueOf(response)));
		                    } else {
		                        responseObj.add(response);
		                    }
		                }
		                responseMap.put(registrationInfo.getQuestionId(), responseObj);
		            }

		            for (GetRegistrationQuestionsAppResponse regQuestionResponse : getregistrationQuestionResponseList) {
		                for (RegistrationQuestionAppResponse registrationQuestion : regQuestionResponse.getQuestionList()) {
		                    RegistrationResponse registrationResponse = new RegistrationResponse();
		                    registrationResponse.setQuestionId(registrationQuestion.getQuestionId().intValue());
		                    registrationResponse.setQuestionName(registrationQuestion.getQuestion());

		                    registrationResponse.setResponse(responseMap.getOrDefault(registrationQuestion.getQuestionId().intValue(), null));

		                    registrationResponseList.add(registrationResponse);
		                }
		            }
		        }

		        userResponseMap.put(userRegistrationInfo.getUserId(), registrationResponseList);
		    }

		    return userResponseMap;
		}

		
		
		public List<GetApplicantByCommunityIdResponse> getApplicantByCommunityIdAndNetworkWiseResponse(
		        List<User> userList,
		        GetApplicantByCommunityIdRequest getApplicantByCommunityIdRequest,
		        UserQuestionLinking userQuestionLinking) {

		    List<GetApplicantByCommunityIdResponse> responseList = new LinkedList<>();

		    for (User user : userList) {
		        String userResponse = null;
		        
		        // Fetch user registration info
		        UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository
		                .findByUserIdAndCommunityId(user.getId(), user.getCommunityId());

		        // Extract user response if registration info exists
		        if (userRegistrationInfo != null 
		                && userRegistrationInfo.getRegistrationInfoList() != null
		                && userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null) {

		            for (RegistrationInfo regInfo : userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo()) {
		                if (regInfo.getQuestionId().equals(userQuestionLinking.getQuestionId())) {
		                    userResponse = regInfo.getResponse().isEmpty() ? null : regInfo.getResponse().get(0);
		                    break; // Exit loop early once response is found
		                }
		            }
		        }

		        // Build response object
		        GetApplicantByCommunityIdResponse applicantResponse = new GetApplicantByCommunityIdResponse(
		                user.getId(),
		                user.getUserName(),
		                user.getProfile() != null ? user.getProfile().getNickName() : null,
		                user.getProfile() != null ? user.getProfile().getAvtaar() : null,
		                user.getRoleId(),
		                user.getRoleType(),
		                user.getCommunityId(),
		                user.getDeviceDetails() != null ? user.getDeviceDetails().getSerialNumber() : null,
		                user.getProfile() != null ? user.getProfile().getPhoneNumber() : null,
		                user.getCommunicationDetails() != null ? user.getCommunicationDetails().getFcmId() : null,
		                user.getProfile(),
		                user.getIsActive(),
		                Boolean.TRUE.equals(user.getLocationFlag()),
		                user.getUserLocationDetails(),
		                userResponse != null,
		                userResponse != null ? userQuestionLinking.getQuestionId() : null,
		                userResponse,
		                null, // Reserved for future data
		                user.getCommunityRegionList(),
		                user.getRegionFlag(),
		                user.getSocialMediaFlag(),
		                user.getNearmeDetails(),
		                user.getHealthWorkerId(),
		                Boolean.TRUE.equals(user.getIsUserBlocked()),
		                null, // Reserved for future data
		                Boolean.TRUE.equals(user.getIsUserApproved()),
		                Boolean.TRUE.equals(user.getIsUserDeclined()),
		                user.getNotificationIndicator()
		        );

		        responseList.add(applicantResponse);
		    }

		    return responseList;
		}
		
		
		public User fetchUser(GetUserDetailsForBotRequest request) {
		    if (request.getUserId() != null && userRepository.existsById(request.getUserId())) {
		        return userRepository.findByIdAndCommunityId(request.getUserId(), request.getCommunityId());
		    }
		    if (request.getSocialUID() != null &&
		            userRepository.existsByCommunityIdAndSocialUIDAndIsActive(
		                    request.getCommunityId(), request.getSocialUID(), Boolean.TRUE)) {
		        return userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(
		                request.getCommunityId(), request.getSocialUID());
		    }
		    return null;
		}

		public JSONObject fetchUserExtensionData(Long userId, String communityId) {
		    if (!userExtensionRepository.existsByUserIdAndCommunityId(userId, communityId)) {
		        return null;
		    }

		    UserExtensionData userExtensionData = userExtensionRepository.findByUserIdAndCommunityId(userId, communityId);
		    return userExtensionData != null ? userExtensionData.getExtensionData() : null;
		}

		
		public void processUserChannelCounts(List<User> userList, int[] channelCounts) {
		    for (User user : userList) {
		        if (user.getCommunicationDetails() != null && 
		            user.getCommunicationDetails().getChannel() != null && 
		            !user.getCommunicationDetails().getChannel().isEmpty()) {

		            MasterChannelType masterChannelType = fetchMasterChannelType(user.getCommunicationDetails().getChannel());

		            if (masterChannelType != null) {
		                int index = masterChannelType.getId().intValue();
		                channelCounts[index]++;
		            }
		        }
		    }
		}

		public MasterChannelType fetchMasterChannelType(String channel) {
		    MasterChannelType masterChannelType = masterChannelTypeRepository.findByChannelName(channel);
		    if (masterChannelType == null) {
		        masterChannelType = masterChannelTypeRepository.findByChannelShortName(channel);
		    }
		    return masterChannelType;
		}

		public GetUserRegistrationAnalysisByChannelTypeResponse buildUserRegistrationResponse(int[] channelCounts) {
		    GetUserRegistrationAnalysisByChannelTypeResponse response = new GetUserRegistrationAnalysisByChannelTypeResponse();
		    List<ChannelCountForUser> channelCountList = new ArrayList<>();

		    for (int i = 0; i < channelCounts.length; i++) {
		        if (masterChannelTypeRepository.existsById(i)) {
		            MasterChannelType masterChannelType = masterChannelTypeRepository.findById(i).get();
		            if (masterChannelType.getIsactive()) {
		                channelCountList.add(new ChannelCountForUser(
		                        masterChannelType.getId(),
		                        masterChannelType.getChannelName(),
		                        channelCounts[i]
		                ));
		            }
		        }
		    }

		    response.setChannelCount(channelCountList);
		    return response;
		}

		public SearchUserByNameResponse buildSearchUserResponse(User user) {
		    return new SearchUserByNameResponse(
		            user.getId(),
		            Optional.ofNullable(user.getUserName()).orElse(null),
		            Optional.ofNullable(user.getProfile()).map(Profile::getNickName).orElse(null),
		            Optional.ofNullable(user.getProfile()).map(Profile::getAvtaar).orElse(null),
		            user.getRoleId(),
		            user.getRoleType(),
		            user.getCommunityId(),
		            Optional.ofNullable(user.getDeviceDetails()).map(DeviceDetails::getSerialNumber).orElse(null),
		            Optional.ofNullable(user.getCommunicationDetails()).map(CommunicationDetails::getFcmId).orElse(null),
		            user.getIsActive()
		    );
		}

		
		/**
		 * Fetches user registration info based on facility criteria.
		 */
		public UserRegistrationInfo fetchUserRegistrationInfo(GetUserRegistrationInfoByUserIdRequest request) {
		    Set<Long> userIds = Collections.singleton(request.getUserId());

		    if (request.getFacility() != null) {
		        List<UserRegistrationInfo> facilityUsers = getListOfSelectedFacility(userIds, request.getFacility());
		        return !facilityUsers.isEmpty() ? facilityUsers.get(0) : null;
		    }

		    return userRegistrationInfoRepository.findByUserIdAndCommunityId(request.getUserId(), request.getCommunityId());
		}

		/**
		 * Fetches registration questions and builds a map.
		 */
		public Map<Integer, RegistrationQuestions> fetchRegistrationQuestions(GetUserRegistrationInfoByUserIdRequest request) {
		    return registrationQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
		            request.getCommunityId(), request.getLanguageId())
		            .stream()
		            .collect(Collectors.toMap(q -> q.getQuestionId().intValue(), q -> q));  // ✅ Explicitly define key as Integer
		}
	
		
		public List<User> filterUserListByLocations(String communityId,
		        FilterCriteriaBasedOnLocations filterCriteria, List<User> users) {

		    if (users == null || users.isEmpty() || filterCriteria == null) {
		        return Collections.emptyList();
		    }

		    return users.stream()
		        .filter(user -> {
		            LocationDetails location = user.getLocationDetails();
		            if (location == null) return false;

		            boolean matchesCountry = matchesCriteria(filterCriteria.getCountry(), location.getCountry());
		            boolean matchesProvince = matchesCriteria(filterCriteria.getProvince(), location.getProvince());
		            boolean matchesDistrict = matchesCriteria(filterCriteria.getDistrict(), location.getDistrict());

		            return (filterCriteria.getCountry().isEmpty() || matchesCountry) &&
		                   (filterCriteria.getProvince().isEmpty() || matchesProvince) &&
		                   (filterCriteria.getDistrict().isEmpty() || matchesDistrict);
		        })
		        .collect(Collectors.toList());
		}

		/**
		 * Helper method to check if a location detail matches the given criteria.
		 */
		private boolean matchesCriteria(List<String> criteriaList, String value) {
		    return criteriaList != null && !criteriaList.isEmpty() && value != null && criteriaList.contains(value);
		}

		
		
		public List<User> getUserListAfterRegistrationGlobalFilter(
		        List<User> userList, String communityId, Map.Entry<Long, List<String>> currentFilter) {

		    List<User> usersAfterFilters = new ArrayList<>();

		    for (User currentUser : userList) {
		        UserRegistrationInfo info = userRegistrationInfoRepository.findByUserIdAndCommunityId(currentUser.getId(), communityId);
		        
		        if (info == null || info.getRegistrationInfoList() == null || info.getRegistrationInfoList().getRegistrationInfo() == null) {
		            continue; // Skip users with missing registration info
		        }

		        boolean userMatches = info.getRegistrationInfoList().getRegistrationInfo()
		                .stream()
		                .anyMatch(currentInfo -> isMatchingRegistration(currentInfo, currentFilter));

		        if (userMatches) {
		            usersAfterFilters.add(currentUser);
		        }
		    }

		    return usersAfterFilters;
		}
		
		/**
		 * Checks if a given registration info matches the filter criteria.
		 */
		public boolean isMatchingRegistration(RegistrationInfo currentInfo, Map.Entry<Long, List<String>> currentFilter) {
		    if ((long) currentInfo.getQuestionId() != (long) currentFilter.getKey()) {
		        return false;
		    }

		    return currentFilter.getValue().stream().anyMatch(currentOption ->
		            (isOptionMapMatch(currentInfo, currentOption) || hasMatchingDependentResponse(currentInfo, currentOption))
		    );
		}

		/**
		 * Checks if the response is in the option map.
		 */
		public boolean isOptionMapMatch(RegistrationInfo currentInfo, String currentOption) {
		    return currentInfo.getOptionMap() != null 
		            && !currentInfo.getOptionMap().isEmpty()
		            && currentInfo.getResponse() != null
		            && !currentInfo.getResponse().isEmpty()
		            && currentInfo.getResponse().get(0) != null
		            && currentInfo.getOptionMap().containsKey(Integer.parseInt(currentInfo.getResponse().get(0)))
		            && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0)))
		                    .equalsIgnoreCase(currentOption);
		    
		}

		/**
		 * Checks if the dependent questions list contains the response.
		 */
		public boolean hasMatchingDependentResponse(RegistrationInfo currentInfo, String currentOption) {
		    return currentInfo.getDependentQuestionsList() != null
		            && !currentInfo.getDependentQuestionsList().isEmpty()
		            && caseSetServiceImpl.containsDependentResponse(currentInfo.getDependentQuestionsList(), currentOption);
		}

		
		/**
		 * Processes each survey and builds the response list.
		 */
		public void processSurvey(GetCohortCountRequest request, List<User> userList, MasterFacilitySurveyLinking survey,
				List<GetCohortCountResponse> responseList) {
			for (Long surveyId : survey.getSurveyId()) {
				long surveyCount = caseSetSurveyRepository.countByCommunityIdAndSurveyIdAndHealthWorkerIdAndIsActiveTrue(
						request.getCommunityId(), surveyId, request.getHealthworkerId());

				List<Long> usersInCohort = userList.stream()
						.filter(user -> survey.getCohortName() != null
								&& survey.getCohortName().equalsIgnoreCase(user.getRoleType()))
						.map(User::getId).collect(Collectors.toList());

				responseList.add(buildCohortResponse(survey, surveyId, usersInCohort.size(), surveyCount));
			}
		}

		/**
		 * Builds and returns a GetCohortCountResponse object.
		 */
		public GetCohortCountResponse buildCohortResponse(MasterFacilitySurveyLinking survey, Long surveyId,
				int totalUsers, long surveyCount) {
			return new GetCohortCountResponse(survey.getCohortName() != null ? survey.getCohortName() : "",
					(long) totalUsers, surveyCount, totalUsers - surveyCount, survey.getId(), surveyId);
		}
		
		
		/**
		 * Fetches users based on query criteria.
		 */
		public List<User> getUsersByCriteria(GetCohortCountUserWiseRequest request) {
		    Query query = new Query(Criteria.where("communityId").is(request.getCommunityId()))
		            .addCriteria(Criteria.where("healthWorkerId").is(request.getHealthworkerId()))
		            .addCriteria(Criteria.where("roleId").is(request.getRoleId()))
		            .with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"));

		    if (request.getLimitFrom() != null && request.getLimitTo() != null) {
		        query.skip(request.getLimitFrom());
		        query.limit(request.getLimitTo() - request.getLimitFrom() + 1);
		    }
		    
		    return mongoTemplate.find(query, User.class);
		}

		/**
		 * Fetches user IDs for users who have submitted surveys.
		 */
		public List<Long> getSubmittedUserIds(GetCohortCountUserWiseRequest request) {
		    return caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndHealthWorkerIdAndIsActiveTrue(
		            request.getCommunityId(), request.getSurveyId(), request.getHealthworkerId())
		            .stream().map(CaseSetSurvey::getUserId).collect(Collectors.toList());
		}

		/**
		 * Fetches user IDs for users who have edited surveys.
		 */
		public List<Long> getEditedUserIds(GetCohortCountUserWiseRequest request) {
		    return caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndHealthWorkerIdAndIsActiveTrueAndIsEdittedTrue(
		            request.getCommunityId(), request.getSurveyId(), request.getHealthworkerId())
		            .stream().map(CaseSetSurvey::getUserId).collect(Collectors.toList());
		}

		/**
		 * Builds the response for a given user.
		 */
		public GetCohortCountUserWiseResponse buildUserResponse(User user, List<Long> userIds, List<Long> editSurveyUserIds) {
		    GetCohortCountUserWiseResponse response = new GetCohortCountUserWiseResponse();
		    response.setUser(user);
		    response.setUserRegistrationInfo(userRegistrationInfoRepository.findByUserId(user.getId()));
		    
		    boolean isSubmitted = userIds.contains(user.getId());
		    boolean isEdited = editSurveyUserIds.contains(user.getId());

		    response.setIsSubmmittedFlag(isSubmitted);
		    response.setIsEditted(isEdited);

		    return response;
		}
		
		/**
		 * Fetches user usage data from Firebase.
		 * @throws java.io.IOException 
		 */
		public String fetchUserUsageData(String communityId) throws java.io.IOException {
		    StringBuilder sb = new StringBuilder();
		    try {
		        URL url = new URL(firebaseBotServiceURL + communityId + "/user_usage.json");
		        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		        connection.setRequestMethod("GET");

		        // Get the InputStream from the connection
		        try (InputStream inputStream = connection.getInputStream();
		             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

		            int c;
		            while ((c = reader.read()) >= 0) {
		                sb.append((char) c);
		            }
		        }
		    } catch (IOException e) {
		        return null;
		    }
		    return sb.toString();
		}

		/**
		 * Counts users active in the last 30 days.
		 */
		public int countActiveUsers(JSONObject inputJSONObject) {
		    int latestCounter = 0;
		    ZonedDateTime now = ZonedDateTime.now().plusDays(1).withZoneSameInstant(ZoneId.systemDefault());
		    ZonedDateTime monthBefore = ZonedDateTime.now().minusMonths(1).minusDays(1).withZoneSameInstant(ZoneId.systemDefault());

		    for (Object key : inputJSONObject.keySet()) {
		        JSONObject innerJSONObject = inputJSONObject.getJSONObject((String) key);

		        for (Object innerKey : innerJSONObject.keySet()) {
		            JSONObject lastJSONObject = innerJSONObject.getJSONObject((String) innerKey);
		            if (lastJSONObject.containsKey("timestamp")) {
		                ZonedDateTime ld = Instant.ofEpochMilli(lastJSONObject.getLong("timestamp")).atZone(ZoneId.systemDefault());
		                if (ld.isAfter(monthBefore) && ld.isBefore(now)) {
		                    latestCounter++;
		                }
		            }
		        }
		    }
		    return latestCounter;
		}
		
		
		public FilterCriteriaBasedOnLocations setLocationBasedData(JSONArray geoLocationFilterData, String communityId) {
		    FilterCriteriaBasedOnLocations filterCriteria = new FilterCriteriaBasedOnLocations();
		    
		    if (geoLocationFilterData == null || geoLocationFilterData.isEmpty()) {
		        return null;
		    }

		    List<String> countryData = new ArrayList<>();
		    List<String> provinceData = new ArrayList<>();
		    List<String> districtData = new ArrayList<>();

		    try {
		        for (int i = 0; i < geoLocationFilterData.size(); i++) {
		            JSONObject countryObject = geoLocationFilterData.getJSONObject(i);
		            extractCountryData(countryObject, communityId, countryData, provinceData, districtData);
		        }

		        filterCriteria.setCountry(countryData);
		        filterCriteria.setProvince(provinceData);
		        filterCriteria.setDistrict(districtData);
		        return filterCriteria;

		    } catch (BaseException e) {
		        throw e;
		    } catch (Exception e) {
		        throw new InternalServerException();
		    }
		}

		/**
		 * Extracts country, province, and district data.
		 */
		private void extractCountryData(JSONObject countryObject, String communityId, List<String> countryData,
				List<String> provinceData, List<String> districtData) {
			for (Object countryKeyObject : countryObject.keySet()) {
				String countryKey = (String) countryKeyObject; // Cast Object to String

				MasterCountryCommunitywise country = masterCountryCommunitywiseRepository
						.findByCommunityIdAndCountryname(communityId, countryKey);

				countryData
						.addAll(getAliasOrDefault(countryKey, country != null ? country.getCountryaliasname() : null));

				JSONObject provinceObject = countryObject.getJSONObject(countryKey);
				extractProvinceData(provinceObject, communityId, provinceData, districtData);
			}
		}


		/**
		 * Extracts province and district data.
		 */
		private void extractProvinceData(JSONObject provinceObject, String communityId, List<String> provinceData,
				List<String> districtData) {
			for (Object provinceKeyObject : provinceObject.keySet()) {
				String provinceKey = (String) provinceKeyObject; // Cast Object to String

				MasterProvinceCommunitywise province = masterProvinceCommunitywiseRepository
						.findByCommunityIdAndProvincename(communityId, provinceKey);

				provinceData.addAll(
						getAliasOrDefault(provinceKey, province != null ? province.getProvincealiasname() : null));

				JSONArray districtArray = provinceObject.getJSONArray(provinceKey);
				extractDistrictData(districtArray, communityId, province, districtData);
			}
		}

		/**
		 * Extracts district data.
		 */
		private void extractDistrictData(JSONArray districtArray, String communityId,
		                                 MasterProvinceCommunitywise province, List<String> districtData) {
		    for (int i = 0; i < districtArray.size(); i++) {
		        String districtName = districtArray.getString(i);

		        MasterDistrictCommunitywise district = masterDistrictCommunitywiseRepository
		                .findByCommunityIdAndDistrictnameAndProvinceid(communityId, districtName,
		                        province != null ? province.getProvinceid() : null);

		        districtData.addAll(getAliasOrDefault(districtName, district != null ? district.getDistrictaliasname() : null));
		    }
		}

		/**
		 * Returns alias names if available, otherwise returns the original name as a list.
		 */
		private List<String> getAliasOrDefault(String originalName, List<String> aliasList) {
		    return (aliasList != null && !aliasList.isEmpty()) ? aliasList : Collections.singletonList(originalName);
		}

		
		public List<RegistrationInfoFilter> getFilterRegistrationList(
				List<RegistrationInfoFilter> globalFiltersAssignedForRole,
				List<RegistrationInfoFilter> selectedRegistrationInfoFilter) {

			List<RegistrationInfoFilter> mainRegistrationInfoList = new ArrayList<>();
			Set<String> globalFiltersAssignedForRoleQuestionIdsData = new HashSet<>();
			Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData = new HashSet<>();
			Set<Long> globalFiltersAssignedForRoleQuestionIds = new HashSet<>();
			Set<Long> selectedRegistrationInfoFilterForRoleQuestionIds = new HashSet<>();

			try {
				if (globalFiltersAssignedForRole != null && selectedRegistrationInfoFilter != null) {

					populateQuestionIdsAndData(globalFiltersAssignedForRole, globalFiltersAssignedForRoleQuestionIds,
						globalFiltersAssignedForRoleQuestionIdsData);

					populateQuestionIdsAndData(selectedRegistrationInfoFilter, selectedRegistrationInfoFilterForRoleQuestionIds,
						selectedRegistrationInfoFilterForRoleQuestionIdsData);

					Set<String> commonData = getCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData, selectedRegistrationInfoFilterForRoleQuestionIdsData);
					Set<String> unCommonData = getUnCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData, selectedRegistrationInfoFilterForRoleQuestionIdsData);

					// Process common and uncommon data
					processFilterData(commonData, mainRegistrationInfoList);
					processFilterData(unCommonData, mainRegistrationInfoList, selectedRegistrationInfoFilterForRoleQuestionIds);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			return mainRegistrationInfoList;
		}

		private void populateQuestionIdsAndData(List<RegistrationInfoFilter> filters, Set<Long> questionIds, Set<String> questionData) {
			for (RegistrationInfoFilter filter : filters) {
				Long questionId = Long.valueOf(Integer.valueOf(filter.getQuestionId()));
				questionIds.add(questionId);
				questionData.add(questionId + "@#%" + filter.getOption());
			}
		}

		private void processFilterData(Set<String> data, List<RegistrationInfoFilter> mainList) {
			for (String element : data) {
				RegistrationInfoFilter filterData = new RegistrationInfoFilter();
				String[] elementArray = element.split("@#%");
				filterData.setQuestionId(Integer.valueOf(elementArray[0]));
				filterData.setOption(elementArray[1]);
				mainList.add(filterData);
			}
		}

		private void processFilterData(Set<String> data, List<RegistrationInfoFilter> mainList, Set<Long> selectedQuestionIds) {
			for (String element : data) {
				RegistrationInfoFilter filterData = new RegistrationInfoFilter();
				String[] elementArray = element.split("@#%");
				Integer questionId = Integer.valueOf(elementArray[0]);
				
				if (!selectedQuestionIds.contains(Long.valueOf(questionId))) {
					filterData.setQuestionId(questionId);
					filterData.setOption(elementArray[1]);
					mainList.add(filterData);
				}

				if (selectedQuestionIds.contains(Long.valueOf(questionId))) {
					filterData.setQuestionId(questionId);
					filterData.setOption(elementArray[1]);
					mainList.add(filterData);
				}
			}
		}

		private Set<String> getUnCommonDataSet(Set<String> globalData, Set<String> selectedData) {
			Set<String> unCommonDataSet = new HashSet<>();
			try {
				addUnCommonData(globalData, selectedData, unCommonDataSet);
				addUnCommonData(selectedData, globalData, unCommonDataSet);
			} catch (Exception e) {
				e.printStackTrace();
			}
			return unCommonDataSet;
		}

		private void addUnCommonData(Set<String> source, Set<String> target, Set<String> result) {
			for (String element : source) {
				if (!target.contains(element)) {
					result.add(element);
				}
			}
		}

		private Set<String> getCommonDataSet(Set<String> globalData, Set<String> selectedData) {
			Set<String> commonDataSet = new HashSet<>();
			try {
				addCommonData(globalData, selectedData, commonDataSet);
				addCommonData(selectedData, globalData, commonDataSet);
			} catch (Exception e) {
				e.printStackTrace();
			}
			return commonDataSet;
		}

		private void addCommonData(Set<String> source, Set<String> target, Set<String> result) {
			for (String element : source) {
				if (target.contains(element)) {
					result.add(element);
				}
			}
		}

		
		
		// Method to apply default filters
		public void applyDefaultFilters(GetApplicantByFilterRequest getApplicantByFilterRequest) {
			if (getApplicantByFilterRequest.getRoleId() != null && getApplicantByFilterRequest.getIsDefaultFilters()) {
				GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
						getApplicantByFilterRequest.getRoleId(), getApplicantByFilterRequest.getCommunityId());

				if (filters != null) {
					if (filters.getRegistrationInfoFilter() != null) {
						getApplicantByFilterRequest.setRegistrationInfoFilter(filters.getRegistrationInfoFilter());
					}

					// Apply location filters
					applyLocationBasedFilters(filters, getApplicantByFilterRequest);
				}
			}
		}

		// Method to apply location-based filters
		public void applyLocationBasedFilters(GlobalFilters filters,
				GetApplicantByFilterRequest getApplicantByFilterRequest) {
			JSONArray geoLocationFilterData = filters.getGeoLocationFilter();
			if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
				FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = setLocationBasedData(geoLocationFilterData,
						getApplicantByFilterRequest.getCommunityId());
				filters.setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
			}
			if (filters.getLocationFilters() != null) {
				getApplicantByFilterRequest.setLocationFilters(filters.getLocationFilters());
			}
		}

		// Method to apply custom filters if not using default ones
		public void applyCustomFilters(GetApplicantByFilterRequest getApplicantByFilterRequest) {
			if (getApplicantByFilterRequest.getRoleId() != null && !getApplicantByFilterRequest.getIsDefaultFilters()) {
				GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(
						getApplicantByFilterRequest.getRoleId(), getApplicantByFilterRequest.getCommunityId());

				if (filters != null) {
					if (filters.getRegistrationInfoFilter() != null) {
						List<RegistrationInfoFilter> registrationInfoFilterList =getFilterRegistrationList(
								filters.getRegistrationInfoFilter(),
								getApplicantByFilterRequest.getRegistrationInfoFilter());
						getApplicantByFilterRequest.setRegistrationInfoFilter(registrationInfoFilterList);
					}
					if (filters.getLocationFilters() != null) {
						getApplicantByFilterRequest.setLocationFilters(filters.getLocationFilters());
					}
				}
			}
		}

		// Method to apply registration info filters
		public List<User> applyRegistrationInfoFilters(GetApplicantByFilterRequest getApplicantByFilterRequest,
				List<User> userList) {
			Map<Long, List<String>> options = buildOptionsMap(getApplicantByFilterRequest);

			for (Map.Entry<Long, List<String>> currentFilter : options.entrySet()) {
				userList = getUserListAfterRegistrationGlobalFilter(userList, getApplicantByFilterRequest.getCommunityId(),
						currentFilter);
			}

			return userList;
		}

		// Helper method to build options map
		public Map<Long, List<String>> buildOptionsMap(GetApplicantByFilterRequest getApplicantByFilterRequest) {
			Map<Long, List<String>> options = new HashMap<>();
			if (getApplicantByFilterRequest.getRegistrationInfoFilter() != null) {
				for (RegistrationInfoFilter currentFilter : getApplicantByFilterRequest.getRegistrationInfoFilter()) {
					options.computeIfAbsent((long) currentFilter.getQuestionId(), k -> new ArrayList<>())
							.add(currentFilter.getOption());
				}
			}
			return options;
		}

		// Method to apply location filters
		public List<User> applyLocationFilters(GetApplicantByFilterRequest getApplicantByFilterRequest,
				List<User> userList) {
			if (getApplicantByFilterRequest.getLocationFilters() != null) {
				return filterUserListByLocations(getApplicantByFilterRequest.getCommunityId(),
						getApplicantByFilterRequest.getLocationFilters(), userList);
			}
			return userList;
		}
		
		public String determineApprovalStatus(User user) {
		    if (user.getIsUserApproved()) {
		        return user.getIsUserDeclined() ? "UNDEFINED" : "APPROVED";
		    } else if (user.getIsUserDeclined()) {
		        return "DECLINED";
		    } else {
		        return "UNDER REVIEW";
		    }
		}
		
		
		
		public void validateRequest(GetUniqueUserDataChannelWiseRequest request) {
			if (Objects.isNull(request.getCommunityId())) {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}
		}

		public List<User> getFilteredUserList(GetUniqueUserDataChannelWiseRequest request) {
			if (Objects.nonNull(request.getRoleId()) && roleSpecificContentRepository.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {
				GlobalFilters globalFilters = getGlobalFilters(request);
				request.setGlobalFilters(globalFilters);
			}

			// Retrieve filtered users based on date range
			if (Objects.nonNull(request.getGlobalFilters()) && Objects.nonNull(request.getGlobalFilters().getDateFilter())) {
				return userRepository.findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(
					request.getCommunityId(), request.getGlobalFilters().getDateFilter().getFrom(),
					request.getGlobalFilters().getDateFilter().getTo());
			} else {
				return userRepository.findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(request.getCommunityId());
			}
		}

		public GlobalFilters getGlobalFilters(GetUniqueUserDataChannelWiseRequest request) {
			GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(), request.getCommunityId());
			if (request.getIsDefaultFilters()) {
				JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				if (Objects.nonNull(geoLocationFilterData) && !geoLocationFilterData.isEmpty()) {
					FilterCriteriaBasedOnLocations locationFilters = setLocationBasedData(geoLocationFilterData, request.getCommunityId());
					globalFilters.setLocationFilters(locationFilters);
				} else {
					globalFilters.setLocationFilters(null);
				}
			} else {
				globalFilters = globalFiltersUtil.globalFiltersAggregation(globalFilters, request.getGlobalFilters());
			}
			return globalFilters;
		}

		public Set<String> getActiveChannelTypes() {
			return masterChannelTypeRepository.findByIsactive(true).stream()
					.map(MasterChannelType::getChannelShortName)
					.collect(Collectors.toSet());
		}

		public List<User> filterUsersByChannel(List<User> filteredUserList, String channelName) {
			return filteredUserList.stream()
					.filter(user -> Objects.nonNull(user.getCommunicationDetails())
							&& Objects.nonNull(user.getCommunicationDetails().getChannel())
							&& channelName.equalsIgnoreCase(user.getCommunicationDetails().getChannel()))
					.collect(Collectors.toList());
		}

		public Long getOnboardedUniqueUserCount(String communityId, List<User> users) {
			if (users.isEmpty()) return 0L;
			Set<Long> userIds = users.stream().map(User::getId).collect(Collectors.toSet());
			return (long) userRegistrationInfoRepository.findByCommunityIdAndUserIdIn(communityId, userIds).size();
		}

		public Map<String, Long> getMobileAppUniqueUserMap(String communityId, List<User> filteredUsers, Set<String> uniqueMasterChannelList) {
			Map<String, Long> mobileAppUniqueUserCount = new HashMap<>();
			List<User> mobileAppUsers = filteredUsers.stream()
					.filter(user -> Objects.isNull(user.getCommunicationDetails()) || Objects.isNull(user.getCommunicationDetails().getChannel()) || !uniqueMasterChannelList.contains(user.getCommunicationDetails().getChannel()))
					.collect(Collectors.toList());

			mobileAppUniqueUserCount.put("mobileapp", getOnboardedUniqueUserCount(communityId, mobileAppUsers));
			return mobileAppUniqueUserCount;
		}
		
		
		public List<User> getFilteredUserList(GetApplicantByCommunityIdRequest request) {
			if (!request.getShowAllUser()) {
				if (request.getGender() != null) {
					return userRepository.findByCommunityIdAndRoleTypeInAndProfile_GenderInAndIsActiveIsTrueOrderByIdDesc(
							request.getCommunityId(), request.getRoleType(), request.getGender());
				} else if (Objects.nonNull(request.getUserId())) {
					return userRepository.findByCommunityIdAndRoleTypeInAndIdNot(
							request.getCommunityId(), request.getRoleType(), request.getUserId());
				} else if (request.getRoleType() == null) {
					return userRepository.findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(request.getCommunityId());
				} else {
					return userRepository.findByCommunityIdAndRoleTypeInAndIsActiveIsTrueOrderByIdDesc(
							request.getCommunityId(), request.getRoleType());
				}
			} else {
				if (request.getGender() != null) {
					return userRepository.findByCommunityIdAndRoleTypeInAndProfile_GenderInOrderByIdDesc(
							request.getCommunityId(), request.getRoleType(), request.getGender());
				} else if (Objects.nonNull(request.getUserId())) {
					return userRepository.findByCommunityIdAndRoleTypeInAndIdNot(
							request.getCommunityId(), request.getRoleType(), request.getUserId());
				} else if (request.getRoleType() == null) {
					return userRepository.findByCommunityIdOrderByIdDesc(request.getCommunityId());
				} else {
					return userRepository.findByCommunityIdAndRoleTypeInOrderByIdDesc(
							request.getCommunityId(), request.getRoleType());
				}
			}
		}

		public List<User> paginateUserList(List<User> userList, GetApplicantByCommunityIdRequest request) {
			if (request.getLimitTo() > userList.size() || request.getLimitTo() == userList.size()) {
				return userList.subList(request.getLimitFrom(), userList.size());
			} else {
				return userList.subList(request.getLimitFrom(), request.getLimitTo());
			}
		}
		
		
		public String updateUserIndicatorQuestionMapping(AddUpdateUserIndicatorQuestionMappingRequest request) {
			UserIndicatorQuestionLinking userIndicatorQuestionLinking = userIndicatorQuestionLinkingRepository
					.findById(request.getId())
					.orElseThrow(() -> new NotFoundException(ErrorMessages.DATA_NOT_FOUND));

			UserIndicatorQuestionLinking updatedMapping = new UserIndicatorQuestionLinking(
					userIndicatorQuestionLinking.getId(),
					userIndicatorQuestionLinking.getCommunityId(),
					request.getUserIndicatorQuestionMapping(),
					"Admin", "Admin",
					(userIndicatorQuestionLinking.getCreatedDate() != null
							? userIndicatorQuestionLinking.getCreatedDate()
							: new Date()),
					(userIndicatorQuestionLinking.getLastModifiedDate() != null
							? userIndicatorQuestionLinking.getLastModifiedDate()
							: new Date())
			);

			userIndicatorQuestionLinkingRepository.save(updatedMapping);
			return "Data Updated.";
		}

		public String createUserIndicatorQuestionMapping(AddUpdateUserIndicatorQuestionMappingRequest request) {
			UserIndicatorQuestionLinking newMapping = new UserIndicatorQuestionLinking(
					SequenceGenerator.generateSequence(UserIndicatorQuestionLinking.SEQUENCE_NAME),
					request.getCommunityId(),
					request.getUserIndicatorQuestionMapping(),
					"Admin", "Admin",
					new Date(), new Date()
			);

			userIndicatorQuestionLinkingRepository.save(newMapping);
			return "Data Added.";
		}
		
		
		
		public void processRegistrationInfoList(UserRegistrationInfo info, ChangeUserRegistrationMappingRequest request) {
			if (info.getRegistrationInfoList().getLanguageId() != null
					&& info.getRegistrationInfoList().getRegistrationInfo() != null
					&& !info.getRegistrationInfoList().getRegistrationInfo().isEmpty()) {
				Long languageId = info.getRegistrationInfoList().getLanguageId();
				if (isValidLanguage(languageId)) {
					processRegistrationQuestions(info, request, languageId);
				}
			}
		}

		public boolean isValidLanguage(Long languageId) {
			return languageId == 1L || languageId == 104L || languageId == 129L || languageId == 82L;
		}

		public void processRegistrationQuestions(UserRegistrationInfo info, ChangeUserRegistrationMappingRequest request, Long languageId) {
			for (RegistrationInfo currentQuestion : info.getRegistrationInfoList().getRegistrationInfo()) {
				if (currentQuestion != null && isMatchingQuestion(currentQuestion)) {
					updateRegistrationQuestion(currentQuestion, info, request, languageId);
				}
			}
		}

		public boolean isMatchingQuestion(RegistrationInfo currentQuestion) {
			return currentQuestion.getQuestionId() == 89 && currentQuestion.getResponse() != null
					&& !currentQuestion.getResponse().isEmpty();
		}

		public void updateRegistrationQuestion(RegistrationInfo currentQuestion, UserRegistrationInfo info, ChangeUserRegistrationMappingRequest request, Long languageId) {
			String option = currentQuestion.getOptionMap().get(Integer.parseInt(currentQuestion.getResponse().get(0)));
			RegistratioMappingInfo newInfo = findMapping(request.getCommunityId(), languageId, option);

			if (newInfo != null) {
				setParentMapping(currentQuestion, newInfo);
				setDependentMapping(currentQuestion, newInfo);
				userRegistrationInfoRepository.save(info);
			}
		}

		public void setParentMapping(RegistrationInfo currentQuestion, RegistratioMappingInfo newInfo) {
			currentQuestion.setQuestionId(252);
			currentQuestion.setName(newInfo.getParentQuestionTitle());
			currentQuestion.setOptionMap(newInfo.getParentOptionMap());

			List<String> parentResponse = new ArrayList<>();
			parentResponse.add(newInfo.getParentResponse());

			currentQuestion.setResponse(parentResponse);
		}

		public void setDependentMapping(RegistrationInfo currentQuestion, RegistratioMappingInfo newInfo) {
			RegistrationInfo dependentResponse = new RegistrationInfo();
			dependentResponse.setQuestionId(newInfo.getDependentQuestionId().intValue());
			dependentResponse.setName(newInfo.getDependentQuestionTitle());
			dependentResponse.setOptionMap(newInfo.getDependentOptionMap());

			List<String> deptResponse = new ArrayList<>();
			deptResponse.add(newInfo.getDependantResponse());

			dependentResponse.setResponse(deptResponse);
			dependentResponse.setSelectedOption(deptResponse);

			List<RegistrationInfo> depResponseList = new ArrayList<>();
			dependentResponse.setDependentQuestionsList(depResponseList);

			List<RegistrationInfo> dresponse = new ArrayList<>();
			dresponse.add(dependentResponse);

			currentQuestion.setDependentQuestionsList(dresponse);
		}

		public RegistratioMappingInfo findMapping(String communityId, Long languageId, String option) {
			RegistrationQuestions parentQuestion = registrationQuestionsRepository
					.findByCommunityIdAndQuestionIdAndLanguageId(communityId, 252L, languageId);

			List<RegistrationDependentQuestions> dependantQuestions = registrationDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdOrderBySequenceIdAsc(252L, languageId);

			return findMappingForOption(dependantQuestions, option, parentQuestion);
		}

		public RegistratioMappingInfo findMappingForOption(List<RegistrationDependentQuestions> dependantQuestions, String option, RegistrationQuestions parentQuestion) {
			for (RegistrationDependentQuestions deptQuestion : dependantQuestions) {
				if (deptQuestion.getOptionMap() != null) {
					for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
						if (option.equals(entry.getValue())) {
							return createMappingInfo(parentQuestion, deptQuestion, entry);
						}
					}
				}
			}
			return null;
		}

		public RegistratioMappingInfo createMappingInfo(RegistrationQuestions parentQuestion, RegistrationDependentQuestions deptQuestion, Map.Entry<Integer, String> entry) {
			return new RegistratioMappingInfo(
					parentQuestion.getOptionMap().get(deptQuestion.getSelectedOption().get(0)),
					parentQuestion.getName(),
					parentQuestion.getOptionMap(),
					deptQuestion.getSelectedOption().get(0).toString(),
					deptQuestion.getSubQuestionId(),
					deptQuestion.getName(),
					deptQuestion.getOptionMap(),
					entry.getKey().toString());
		}
		
		
		public void getUserIndicatorData(String communityId, Map<String, List<String>> registrationQuestionSelectedOption) {
		    UserIndicatorQuestionLinking userIndicatorQuestions = getUserIndicatorQuestions(communityId);

		    if (userIndicatorQuestions != null) {
		        processUserIndicatorQuestions(userIndicatorQuestions, registrationQuestionSelectedOption);
		    }
		}

		public UserIndicatorQuestionLinking getUserIndicatorQuestions(String communityId) {
		    Query query = new Query(Criteria.where("communityId").is(communityId));
		    return mongoTemplate.findOne(query, UserIndicatorQuestionLinking.class);
		}

		public void processUserIndicatorQuestions(UserIndicatorQuestionLinking userIndicatorQuestions, Map<String, List<String>> registrationQuestionSelectedOption) {
		    List<UserIndicatorQuestionMapping> indicatorsList = userIndicatorQuestions.getUserIndicatorQuestionMapping();
		    
		    for (UserIndicatorQuestionMapping indicator : indicatorsList) {
		        if ("Index Patient".equalsIgnoreCase(indicator.getIndicatorName())) {
		            processIndicatorQuestions(indicator.getIndicatorQuestionList(), registrationQuestionSelectedOption);
		        }
		    }
		}

		public void processIndicatorQuestions(List<UserIndicatorQuestions> indicatorQuestions, Map<String, List<String>> registrationQuestionSelectedOption) {
		    for (UserIndicatorQuestions questions : indicatorQuestions) {
		        if (questions.getParentQuestionId() == 0) {
		            registrationQuestionSelectedOption.put(Long.toString(questions.getQuestionId()) + "_Parent", questions.getSelectedOptions());
		        } else {
		            registrationQuestionSelectedOption.put(Long.toString(questions.getSubQuestionId()) + "_Dependent", questions.getSelectedOptions());
		        }
		        break;
		    }
		}
		
		
		public boolean isValidUserCheck(CheckSurveyBasedOnRegistration userCheckForIndexUser) {
		    return userCheckForIndexUser != null && userCheckForIndexUser.getCommunityId() != null && userCheckForIndexUser.getUserId() != null;
		}

		public RoleSpecificContent getRoleForCommunity(String communityId) {
		    Query getRoleId = new Query(Criteria.where("communityId").is(communityId))
		            .addCriteria(Criteria.where("roleName").is("Household Applicant"));
		    return mongoTemplate.findOne(getRoleId, RoleSpecificContent.class);
		}

		public boolean isParentQuestion(String[] questionCheck) {
		    return "Parent".equals(questionCheck[1]);
		}

		public boolean isParentIndexUser(CheckSurveyBasedOnRegistration userCheckForIndexUser, String[] questionCheck, Map<String, List<String>> registrationQuestionSelectedOption) {
		    Query query = new Query(Criteria.where("communityId").is(userCheckForIndexUser.getCommunityId()))
		            .addCriteria(Criteria.where("userId").is(userCheckForIndexUser.getUserId()))
		            .addCriteria(Criteria.where("registrationInfoList.registrationInfo")
		                    .elemMatch(Criteria.where("questionId").is(Long.parseLong(questionCheck[0])).and("response").in(
		                            registrationQuestionSelectedOption.get(questionCheck[0]))));
		    return mongoTemplate.exists(query, UserRegistrationInfo.class);
		}

		public boolean isDependentIndexUser(CheckSurveyBasedOnRegistration userCheckForIndexUser, String[] questionCheck, Map<String, List<String>> registrationQuestionSelectedOption) {
		    Query query = new Query(Criteria.where("communityId").is(userCheckForIndexUser.getCommunityId()))
		            .addCriteria(Criteria.where("userId").is(userCheckForIndexUser.getUserId()))
		            .addCriteria(Criteria.where("registrationInfoList.registrationInfo.dependentQuestionsList")
		                    .elemMatch(Criteria.where("questionId").is(Long.parseLong(questionCheck[0])).and("response").in(
		                            registrationQuestionSelectedOption.get(questionCheck[0]))));
		    return mongoTemplate.exists(query, UserRegistrationInfo.class);
		}

		public void updateIndexUserStatus(CheckSurveyBasedOnRegistration userCheckForIndexUser) {
		    Query userSearch = new Query(Criteria.where("_id").is(userCheckForIndexUser.getUserId()))
		            .addCriteria(Criteria.where("communityId").is(userCheckForIndexUser.getCommunityId()));
		    Update update = new Update();
		    update.set("isIndexUser", true);
		    mongoTemplate.updateMulti(userSearch, update, User.class);
		}

		
		public boolean isValidRequest(GetRegAdminByCommunityRequest request) {
		    return request != null && request.getCommunityId() != null;
		}

		public List<Long> getRoleIdsByCommunityId(String communityId) {
		    List<MasterCommunityRole> masterCommunityRoles = communityRoleRepository.findByCommunityIdAndAdminRegRoleIsTrue(communityId);
		    return masterCommunityRoles.stream()
		            .map(MasterCommunityRole::getId)
		            .collect(Collectors.toList());
		}

		public List<User> getUsersByRoleIdsAndCommunity(List<Long> roleIds, GetRegAdminByCommunityRequest request) {
		    Query query = new Query();
		    query.addCriteria(Criteria.where("roleId").in(roleIds))
		            .addCriteria(Criteria.where("communityId").in(request.getCommunityId()))
		            .addCriteria(Criteria.where("isActive").is(true));

		    return mongoTemplate.find(query, User.class);
		}

		public boolean shouldApplyLimit(GetRegAdminByCommunityRequest request) {
		    return request.getLimitToApply() && Objects.nonNull(request.getLimitFrom()) && Objects.nonNull(request.getLimitTo());
		}

		public void applyPagination(GetRegAdminByCommunityRequest request) {
		    Query query = new Query();
		    query.skip(request.getLimitFrom());
		    query.limit(request.getLimitTo() - request.getLimitFrom());
		}

		public List<User> fetchUsersWithPagination(GetRegAdminByCommunityRequest request, List<Long> roleIds) {
		    Query query = new Query();
		    query.addCriteria(Criteria.where("roleId").in(roleIds))
		            .addCriteria(Criteria.where("communityId").in(request.getCommunityId()))
		            .addCriteria(Criteria.where("isActive").is(true))
		            .with(Sort.by(Sort.Direction.DESC, "_id"));

		    return mongoTemplate.find(query, User.class);
		}

		public Map<Long, UserRegistrationInfo> getUserRegistrationInfo(List<User> userList) {
		    Set<Long> userIds = userList.stream().map(User::getId).collect(Collectors.toSet());
		    List<UserRegistrationInfo> userRegList = userRegistrationInfoRepository.findByUserIdIn(userIds);

		    return userRegList.stream()
		            .collect(Collectors.toMap(UserRegistrationInfo::getUserId, info -> info));
		}

		public List<GetRegAdminByCommunityIdResponse> mapUsersToResponse(List<User> userList, Map<Long, UserRegistrationInfo> userRegMap) {
		    List<GetRegAdminByCommunityIdResponse> responseList = new ArrayList<>();

		    for (User user : userList) {
		        GetRegAdminByCommunityIdResponse response = new GetRegAdminByCommunityIdResponse(
		                user.getId(),
		                user.getUserName(),
		                user.getRoleType(),
		                user.getCommunityId(),
		                user.getProfile() != null ? user.getProfile().getPhoneNumber() : null,
		                user.getProfile(),
		                user.getIsUserBlocked() != null ? user.getIsUserBlocked() : Boolean.FALSE,
		                userRegMap.get(user.getId()),
		                user.getIsUserApproved() != null ? user.getIsUserApproved() : Boolean.FALSE,
		                user.getIsUserDeclined() != null ? user.getIsUserDeclined() : Boolean.FALSE
		        );

		        responseList.add(response);
		    }

		    return responseList;
		}
		
		public JSONArray getDependentQuestionAnswerList(List<RegistrationInfo> dependentQuestionsList,
		        Map<Integer, RegistrationDependentQuestions> dependentRegistrationQuestionMap) {
		    JSONArray dependantQuestionResponseList = new JSONArray();
		    try {
		        for (RegistrationInfo registrationInfo : dependentQuestionsList) {
		            if (registrationInfo != null) {
		                JSONObject dependantQuestionAnswerList = new JSONObject();
		                JSONArray responseList = new JSONArray();

		                addBasicQuestionInfo(dependantQuestionAnswerList, registrationInfo, dependentRegistrationQuestionMap);

		                // Add the response list for the question
		                populateResponseList(responseList, registrationInfo);

		                dependantQuestionAnswerList.put("responseList", responseList);

		                // Process dependent questions if they exist
		                if (hasDependentQuestions(registrationInfo)) {
		                    JSONArray dependantQuestions = getDependentQuestionAnswerList(registrationInfo.getDependentQuestionsList(),
		                            dependentRegistrationQuestionMap);
		                    dependantQuestionAnswerList.put("dependentQuestionsList", dependantQuestions);
		                }

		                dependantQuestionResponseList.add(dependantQuestionAnswerList);
		            }
		        }
		        return dependantQuestionResponseList;
		    } catch (BaseException e) {
		        throw e;
		    } catch (Exception e) {
		        throw new InternalServerException();
		    }
		}

		private void addBasicQuestionInfo(JSONObject dependantQuestionAnswerList, RegistrationInfo registrationInfo,
		        Map<Integer, RegistrationDependentQuestions> dependentRegistrationQuestionMap) {
		    dependantQuestionAnswerList.put("questionId", registrationInfo.getQuestionId());

		    if (dependentRegistrationQuestionMap.containsKey(registrationInfo.getQuestionId())) {
		        RegistrationDependentQuestions registrationQuestions = dependentRegistrationQuestionMap
		                .get(registrationInfo.getQuestionId());
		        dependantQuestionAnswerList.put("questionName", registrationQuestions.getQuestion());
		        dependantQuestionAnswerList.put("name", registrationQuestions.getName());
		        dependantQuestionAnswerList.put("title", registrationQuestions.getTitle());
		        dependantQuestionAnswerList.put("commonIdentifier", getCommonIdentifier(registrationQuestions));

		        // Update registration info with common identifier and options map
		        registrationInfo.setCommonIdentifier(getCommonIdentifier(registrationQuestions));
		        registrationInfo.setOptionMap(registrationQuestions.getOptionMap());
		    } else {
		        dependantQuestionAnswerList.put("questionName", registrationInfo.getQuestionName());
		        dependantQuestionAnswerList.put("name", registrationInfo.getName() != null ? registrationInfo.getName() : null);
		    }
		}

		private String getCommonIdentifier(RegistrationDependentQuestions registrationQuestions) {
		    return registrationQuestions.getCommonIdentifier() != null ? registrationQuestions.getCommonIdentifier() : "";
		}

		private void populateResponseList(JSONArray responseList, RegistrationInfo registrationInfo) {
		    for (Object obj : registrationInfo.getResponse()) {
		        if (obj != null && !String.valueOf(obj).equalsIgnoreCase("")) {
		            if (isShortNumber(obj) && hasOptionMap(registrationInfo)) {
		                addOptionResponse(responseList, registrationInfo, obj);
		            } else {
		                responseList.add(obj);
		            }
		        }
		    }
		}

		private boolean isShortNumber(Object obj) {
		    return obj.toString().length() < 3 && isNumber(obj.toString());
		}

		private boolean hasOptionMap(RegistrationInfo registrationInfo) {
		    return registrationInfo.getOptionMap() != null;
		}

		private void addOptionResponse(JSONArray responseList, RegistrationInfo registrationInfo, Object obj) {
		    Integer optionKey = Integer.valueOf(obj.toString());
		    if (registrationInfo.getOptionMap().containsKey(optionKey)) {
		        responseList.add(registrationInfo.getOptionMap().get(optionKey));
		    }
		}

		private boolean hasDependentQuestions(RegistrationInfo registrationInfo) {
		    return registrationInfo.getDependentQuestionsList() != null && !registrationInfo.getDependentQuestionsList().isEmpty();
		}
	
		
		
		public List<User> fetchUsersByFilters(GetApplicantByCommunityIdWithRegistrationFilterRequest request) {
			if (request.getGender() != null) {
				return userRepository.findByCommunityIdAndRoleTypeInAndProfile_GenderIn(
						request.getCommunityId(), request.getRoleType(), request.getGender());
			} else if (Objects.nonNull(request.getUserId())) {
				return userRepository.findByCommunityIdAndRoleTypeInAndIdNot(
						request.getCommunityId(), request.getRoleType(), request.getUserId());
			} else if (request.getRoleType() == null) {
				return userRepository.findByCommunityId(request.getCommunityId());
			} else {
				return userRepository.findByCommunityIdAndRoleTypeIn(
						request.getCommunityId(), request.getRoleType());
			}
		}

		public List<User> applyRegistrationFilters(
				GetApplicantByCommunityIdWithRegistrationFilterRequest request, List<User> userList) {

			if (request.getRegistrationInfoFilter() == null) {
				return userList;
			}

			Map<Long, List<String>> options = buildRegistrationFilterOptions(request.getRegistrationInfoFilter());

			for (Map.Entry<Long, List<String>> entry : options.entrySet()) {
				userList = getUserListAfterRegistrationGlobalFilter(
						userList, request.getCommunityId(), entry);
			}

			return userList;
		}

		public Map<Long, List<String>> buildRegistrationFilterOptions(List<RegistrationInfoFilter> filters) {
			Map<Long, List<String>> options = new HashMap<>();
			for (RegistrationInfoFilter filter : filters) {
				options.computeIfAbsent((long) filter.getQuestionId(), k -> new ArrayList<>()).add(filter.getOption());
			}
			return options;
		}
		
		
		public void getCounterforUsers(GetTrendSummaryChartRequest getTrendSummaryChartRequest, Map<String, Long> counters, Boolean checkDailyFlag) {
		    if (getTrendSummaryChartRequest.getEndDate() == null) {
		        getTrendSummaryChartRequest.setEndDate(LocalDate.now(ZoneId.of("GMT")));
		    }

		    LocalDate startDateRange = determineStartDateRange(getTrendSummaryChartRequest, checkDailyFlag);

		    while (startDateRange.isBefore(getTrendSummaryChartRequest.getEndDate().plusDays(1))) {
		        if (checkDailyFlag) {
		            processDailyCounter(getTrendSummaryChartRequest, counters, startDateRange);
		        } else {
		            processMonthlyCounter(getTrendSummaryChartRequest, counters, startDateRange);
		        }

		        // Update the start date for the next iteration
		        getTrendSummaryChartRequest.setEndDate(startDateRange);
		    }
		}

		private LocalDate determineStartDateRange(GetTrendSummaryChartRequest getTrendSummaryChartRequest, Boolean checkDailyFlag) {
		    if (checkDailyFlag) {
		        return getTrendSummaryChartRequest.getStartDate() != null ?
		                getTrendSummaryChartRequest.getStartDate() : getTrendSummaryChartRequest.getEndDate().minusDays(15);
		    } else {
		        return getTrendSummaryChartRequest.getStartDate() != null ?
		                getTrendSummaryChartRequest.getStartDate() : getTrendSummaryChartRequest.getEndDate().minusMonths(6);
		    }
		}

		private void processDailyCounter(GetTrendSummaryChartRequest getTrendSummaryChartRequest, Map<String, Long> counters, LocalDate startDateRange) {
		    LocalDate endDate = getTrendSummaryChartRequest.getEndDate();
		    Long userCount = userRepository.countByCommunityIdAndIsActiveTrueAndCreatedDateLessThanEqualAndRoleTypeEquals(
		            getTrendSummaryChartRequest.getCommunityId(), endDate.plusDays(1), "Applicant");
		    counters.put(endDate.toString(), userCount);

		    // Set start date for next iteration
		    getTrendSummaryChartRequest.setEndDate(endDate.minusDays(1));
		}

		private void processMonthlyCounter(GetTrendSummaryChartRequest getTrendSummaryChartRequest, Map<String, Long> counters, LocalDate startDateRange) {
		    LocalDate endDate = getTrendSummaryChartRequest.getEndDate();
		    LocalDate startDate;
		    if (endDate.getDayOfMonth() > 14) {
		        startDate = LocalDate.of(endDate.getYear(), endDate.getMonth(), 1);
		        endDate = LocalDate.of(endDate.getYear(), endDate.getMonth(), 14);
		    } else {
		        startDate = LocalDate.of(endDate.getYear(), endDate.getMonth().minus(1), 15);
		        endDate = LocalDate.of(endDate.getYear(), endDate.getMonth(), 1).minusDays(1);
		    }

		    Long userCount = userRepository.countByCommunityIdAndIsActiveTrueAndCreatedDateLessThanEqualAndRoleTypeEquals(
		            getTrendSummaryChartRequest.getCommunityId(), endDate.plusDays(1), "Applicant");
		    counters.put(startDate.toString(), userCount);

		    // Set start date for next iteration
		    getTrendSummaryChartRequest.setEndDate(startDate);
		}

		
		public void processQuestion(CheckSurveyBasedOnRegistration userCheckForIndexUser,
				Map<String, List<String>> registrationQuestionSelectedOption, String questionId, JSONObject response) {
			String[] questionCheck = questionId.split("_");

			boolean isParentQuestion = isParentQuestion(questionCheck);
			boolean isIndexUser = isParentQuestion
					? isParentIndexUser(userCheckForIndexUser, questionCheck,
							registrationQuestionSelectedOption)
					: isDependentIndexUser(userCheckForIndexUser, questionCheck,
							registrationQuestionSelectedOption);

			response.put("isIndexUser", isIndexUser);
			if (isIndexUser) {
				updateIndexUserStatus(userCheckForIndexUser);
			}
		}


		
		
}



