package com.dure.imonitor.user.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.apache.commons.lang.RandomStringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.bson.conversions.Bson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.async.service.impl.UserAggeratedAsyncImpl;
import com.dure.imonitor.async.service.impl.UserServiceAsyncImpl;
import com.dure.imonitor.cases.model.AnalyticCaseSetServiceQuestionAnswers;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceQuestionAnswersRepostiory;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.UserServiceIndicatorRepository;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.cases.response.GetReportLineListDataResponse;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.cms.model.ContentComments;
import com.dure.imonitor.cms.model.ContentData;
import com.dure.imonitor.cms.model.ContentLikes;
import com.dure.imonitor.cms.repos.ContentActionsRepository;
import com.dure.imonitor.cms.repos.ContentCommentsRepository;
import com.dure.imonitor.cms.repos.ContentDataRepository;
import com.dure.imonitor.cms.repos.ContentLikesRepository;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.ChannelDetails;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityChannelLinkingRepository;
import com.dure.imonitor.community.repos.CommunityRegionRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.repos.TranslationsRepository;
import com.dure.imonitor.community.request.LoginRequest;
import com.dure.imonitor.community.response.LoginResponse;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.MD5Utils;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getconnected.model.ForumChat;
import com.dure.imonitor.getconnected.model.ReportedUsers;
import com.dure.imonitor.getconnected.repos.ForumChatRepository;
import com.dure.imonitor.getconnected.repos.ReportedUsersRepository;
import com.dure.imonitor.getinvolved.model.CommunityCategoryQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.repos.CommunityCategoryQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.getinvolved.request.CheckSurveyBasedOnRegistration;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.response.CommunityQuestionDetails;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsAppResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.globaldiscussionforum.model.CommentStructure;
import com.dure.imonitor.globaldiscussionforum.model.PostStructure;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.model.MasterCity;
import com.dure.imonitor.master.model.MasterCountry;
import com.dure.imonitor.master.model.MasterFacilitySurveyLinking;
import com.dure.imonitor.master.model.MasterProvince;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.master.repos.MasterCityRepository;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterCountryRepository;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterFacilitySurveyLinkingRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceRepository;
import com.dure.imonitor.master.repos.MasterRoleTypeRepository;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.rasabot.repos.BroadcastNotificationStatusRepository;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.user.controller.UpdateUserStatusCIHRRequest;
import com.dure.imonitor.user.dto.BulkUserUploadResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.dto.UserUploadResult;
import com.dure.imonitor.user.model.AIMailStatus;
import com.dure.imonitor.user.model.ApplicantBroadCastMessages;
import com.dure.imonitor.user.model.LuckydrawUser;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.MigratedApplicantDetails;
import com.dure.imonitor.user.model.RoleSpecificContent;
import com.dure.imonitor.user.model.TrackDailyData;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserCalenderRemainder;
import com.dure.imonitor.user.model.UserForLiveChat;
import com.dure.imonitor.user.model.UserIndicatorQuestionLinking;
import com.dure.imonitor.user.model.UserQuestionLinking;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.model.UserRelationLinking;
import com.dure.imonitor.user.pojo.BulkRegistrationData;
import com.dure.imonitor.user.pojo.CihrUser;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.ForumApprovalDetails;
import com.dure.imonitor.user.pojo.HealthWorkerDetails;
import com.dure.imonitor.user.pojo.LiveUserDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.NotificationIndicator;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoAnalysis;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.pojo.ResponseForumList;
import com.dure.imonitor.user.pojo.UserList;
import com.dure.imonitor.user.pojo.UserRegInfoWrapper;
import com.dure.imonitor.user.pojo.UserRegQuestionOptionData;
import com.dure.imonitor.user.pojo.UserRegistrationQuestion;
import com.dure.imonitor.user.repos.AIMailStatusRepository;
import com.dure.imonitor.user.repos.ApplicantBroadCastMessagesRepository;
import com.dure.imonitor.user.repos.LuckyDrawUsersRepository;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.MigratedApplicantDetailsRepository;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.repos.TrackDailyDataRepository;
import com.dure.imonitor.user.repos.UserActivityDataRepository;
import com.dure.imonitor.user.repos.UserAggregatedDataRepository;
import com.dure.imonitor.user.repos.UserAppVersionRepository;
import com.dure.imonitor.user.repos.UserCalenderRemainderRepostiory;
import com.dure.imonitor.user.repos.UserChatHistoryRepository;
import com.dure.imonitor.user.repos.UserExtensionRepository;
import com.dure.imonitor.user.repos.UserForLiveChatRepository;
import com.dure.imonitor.user.repos.UserIndicatorQuestionLinkingRepository;
import com.dure.imonitor.user.repos.UserQuestionLinkingRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRelationLinkingRepository;
import com.dure.imonitor.user.repos.UserRemainderInfoRepository;
import com.dure.imonitor.user.repos.UserRemainderSetPredefinedRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.AddApplicantForBroadcastMessageRequest;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.request.AddCalenderRemainderForUserRequest;
import com.dure.imonitor.user.request.AddChatHistoryOnGroupUsingUserIdRequest;
import com.dure.imonitor.user.request.AddChatHistoryUsingUserIdRequest;
import com.dure.imonitor.user.request.AddOfflineAssistedUsersRequest;
import com.dure.imonitor.user.request.AddUpdateUserIndicatorQuestionMappingRequest;
import com.dure.imonitor.user.request.AddUserForCommunityRequest;
import com.dure.imonitor.user.request.AddUserForLiveChatRequest;
import com.dure.imonitor.user.request.ApplicantIfExistRequest;
import com.dure.imonitor.user.request.ApproveApplicantForForumChatRequest;
import com.dure.imonitor.user.request.ApproveUserRequest;
import com.dure.imonitor.user.request.AssistedUsersFromPayloadRequest;
import com.dure.imonitor.user.request.BulkApplicantRegistrationRequest;
import com.dure.imonitor.user.request.ChangeRoleTypeUsingCommunityIdRequest;
import com.dure.imonitor.user.request.ChangeUserRegistrationMappingRequest;
import com.dure.imonitor.user.request.CheckForumChatIsApprovedRequest;
import com.dure.imonitor.user.request.CommunityExcelGenerationRequest;
import com.dure.imonitor.user.request.DataAggregationForUserRequest;
import com.dure.imonitor.user.request.DeclineUserRequest;
import com.dure.imonitor.user.request.DeleteUserRequest;
import com.dure.imonitor.user.request.ForgotPasswordRequest;
import com.dure.imonitor.user.request.GetAllIndicatorInfoByCommunityIdRequest;
import com.dure.imonitor.user.request.GetApplicantByCommunityIdRequest;
import com.dure.imonitor.user.request.GetApplicantByCommunityIdWithRegistrationFilterRequest;
import com.dure.imonitor.user.request.GetApplicantByFilterRequest;
import com.dure.imonitor.user.request.GetApplicantsByHealthWorkerIdRequest;
import com.dure.imonitor.user.request.GetBroadcastMessagesByCommunityIdAndUserIdRequest;
import com.dure.imonitor.user.request.GetCalenderRemaindersForUserAppRequest;
import com.dure.imonitor.user.request.GetCalenderRemaindersForUserRequest;
import com.dure.imonitor.user.request.GetChatHistoryUsingUserIdRequest;
import com.dure.imonitor.user.request.GetCihrUserDataTableRequest;
import com.dure.imonitor.user.request.GetCihrUserTrendChartRequest;
import com.dure.imonitor.user.request.GetCohortCountRequest;
import com.dure.imonitor.user.request.GetCohortCountUserWiseRequest;
import com.dure.imonitor.user.request.GetCommunityListForUserRequest;
import com.dure.imonitor.user.request.GetCountryListRequest;
import com.dure.imonitor.user.request.GetFacilityListRequest;
import com.dure.imonitor.user.request.GetForumGroupMsgCountForUserByCommunityIdRequest;
import com.dure.imonitor.user.request.GetHealthWorkerByCommunityIdRequest;
import com.dure.imonitor.user.request.GetMasterCityNamesRequest;
import com.dure.imonitor.user.request.GetMasterProvinceNamesRequest;
import com.dure.imonitor.user.request.GetMonthWiseUsersCountRequest;
import com.dure.imonitor.user.request.GetPatientByUserIdRequest;
import com.dure.imonitor.user.request.GetProvinceDistrictListRequest;
import com.dure.imonitor.user.request.GetRegAdminByCommunityRequest;
import com.dure.imonitor.user.request.GetReportedUserListRequest;
import com.dure.imonitor.user.request.GetRoleDetailsRequest;
import com.dure.imonitor.user.request.GetRoleTypeListforVoiceBotRequest;
import com.dure.imonitor.user.request.GetTrendSummaryChartRequest;
import com.dure.imonitor.user.request.GetUnaidsDashboarOverviewCounterseRequest;
import com.dure.imonitor.user.request.GetUniqueUserDataChannelWiseRequest;
import com.dure.imonitor.user.request.GetUserAppVersionRequest;
import com.dure.imonitor.user.request.GetUserCountForDashboardRequest;
import com.dure.imonitor.user.request.GetUserDetailsForBotRequest;
import com.dure.imonitor.user.request.GetUserForLiveChatListRequest;
import com.dure.imonitor.user.request.GetUserIdReferredDataRequest;
import com.dure.imonitor.user.request.GetUserIndicatorQuestionMappingRequest;
import com.dure.imonitor.user.request.GetUserListByHealthWorkerIdRequest;
import com.dure.imonitor.user.request.GetUserProfileRequest;
import com.dure.imonitor.user.request.GetUserRegistrationAnalysisByChannelTypeRequest;
import com.dure.imonitor.user.request.GetUserRegistrationInfoByUserIdRequest;
import com.dure.imonitor.user.request.GetUserRegistrationListRequest;
import com.dure.imonitor.user.request.GetUserStatusRequest;
import com.dure.imonitor.user.request.GetUsersByCommunityIdRequest;
import com.dure.imonitor.user.request.GetUsersByCommunityIdWithRegistrationFilterRequest;
import com.dure.imonitor.user.request.GetVoiceBotInfoForUserRequest;
import com.dure.imonitor.user.request.InactiveUserRequest;
import com.dure.imonitor.user.request.LastActive30DaysRequest;
import com.dure.imonitor.user.request.ListApplicantChatApprovalRequest;
import com.dure.imonitor.user.request.LuckyDrawRequest;
import com.dure.imonitor.user.request.MailBodyRequest;
import com.dure.imonitor.user.request.ProfileRequest;
import com.dure.imonitor.user.request.ResetPasswordRequest;
import com.dure.imonitor.user.request.ResetPinRequest;
import com.dure.imonitor.user.request.SearchUserByNameRequest;
import com.dure.imonitor.user.request.SelectRoleTypeforCustomRequest;
import com.dure.imonitor.user.request.SelectRoleTypeforProductRequest;
import com.dure.imonitor.user.request.SetUserAppVersionRequest;
import com.dure.imonitor.user.request.SkippedFlagUpdate;
import com.dure.imonitor.user.request.UnblockUserForCommunityRequest;
import com.dure.imonitor.user.request.UpdateCalenderRemainderForUserRequest;
import com.dure.imonitor.user.request.UpdateChatHistoryOnGroupUsingUserIdRequest;
import com.dure.imonitor.user.request.UpdateChatHistoryUsingUserIdRequest;
import com.dure.imonitor.user.request.UpdateGLobalForumUserRequest;
import com.dure.imonitor.user.request.UpdateIsActiveFlagsRequest;
import com.dure.imonitor.user.request.UpdateProfileRequest;
import com.dure.imonitor.user.request.UpdateQuestionResponsesRequest;
import com.dure.imonitor.user.request.UpdateUserDetailsForBotRequest;
import com.dure.imonitor.user.request.UpdateUserProfileCompletionStatusRequest;
import com.dure.imonitor.user.request.UpdateUserRegistrationQuestionIdsRequest;
import com.dure.imonitor.user.request.UpdateUserRoleRequest;
import com.dure.imonitor.user.request.UpdatefcmIdForUserRequest;
import com.dure.imonitor.user.request.UserApprovalStatusRequest;
import com.dure.imonitor.user.response.AddApplicantForBroadcastMessageResponse;
import com.dure.imonitor.user.response.AddApplicantResponse;
import com.dure.imonitor.user.response.AddCalenderRemainderForUserResponse;
import com.dure.imonitor.user.response.AddChatHistoryOnGroupUsingUserIdResponse;
import com.dure.imonitor.user.response.AddChatHistoryUsingUserIdResponse;
import com.dure.imonitor.user.response.AssistedUsersFromPayloadResponse;
import com.dure.imonitor.user.response.ChannelSpecificCount;
import com.dure.imonitor.user.response.CheckIfForumChatIsApprovedResponse;
import com.dure.imonitor.user.response.CommunityExcelGenerationResponse;
import com.dure.imonitor.user.response.GetAllIndicatorInfoByCommunityIdResponse;
import com.dure.imonitor.user.response.GetApplicantByCommunityIdResponse;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import com.dure.imonitor.user.response.GetBroadcastMessagesByCommunityIdAndUserIdResponse;
import com.dure.imonitor.user.response.GetCalenderRemaindersForUserAppResponse;
import com.dure.imonitor.user.response.GetCalenderRemaindersForUserResponse;
import com.dure.imonitor.user.response.GetChatHistoryUsingUserIdResponse;
import com.dure.imonitor.user.response.GetCihrUserDataTableResponse;
import com.dure.imonitor.user.response.GetCihrUserTrendChartResponse;
import com.dure.imonitor.user.response.GetCohortCountResponse;
import com.dure.imonitor.user.response.GetCohortCountUserWiseResponse;
import com.dure.imonitor.user.response.GetCommunityListForUserResponse;
import com.dure.imonitor.user.response.GetCountryListResponse;
import com.dure.imonitor.user.response.GetFacilityListResponse;
import com.dure.imonitor.user.response.GetForumGroupMsgCountForUserByCommunityIdResponse;
import com.dure.imonitor.user.response.GetProvinceDistrictListResponse;
import com.dure.imonitor.user.response.GetRegAdminByCommunityIdResponse;
import com.dure.imonitor.user.response.GetReportedUserListResponse;
import com.dure.imonitor.user.response.GetRoleTypeListforVoiceBotCustomResponse;
import com.dure.imonitor.user.response.GetRoleTypeListforVoiceBotProductResponse;
import com.dure.imonitor.user.response.GetTrendChartSummaryResponse;
import com.dure.imonitor.user.response.GetUnaidsDashboarOverviewCounterseResponse;
import com.dure.imonitor.user.response.GetUniqueUserDataChannelWiseResponse;
import com.dure.imonitor.user.response.GetUserCountForDashboardResponse;
import com.dure.imonitor.user.response.GetUserDetailsForBotResponse;
import com.dure.imonitor.user.response.GetUserIdReferredDataResponse;
import com.dure.imonitor.user.response.GetUserIndicatorQuestionMappingResponse;
import com.dure.imonitor.user.response.GetUserListByHealthWorkerIdResponse;
import com.dure.imonitor.user.response.GetUserProfileResponse;
import com.dure.imonitor.user.response.GetUserRegistrationAnalysisByChannelTypeResponse;
import com.dure.imonitor.user.response.GetUserRegistrationInfoByUserIdResponse;
import com.dure.imonitor.user.response.GetUserRegistrationListResponse;
import com.dure.imonitor.user.response.GetUserStatusResponse;
import com.dure.imonitor.user.response.GetUsersByCommunityIdResponse;
import com.dure.imonitor.user.response.GetVoiceBotInfoForUserResponse;
import com.dure.imonitor.user.response.ListApplicantChatApprovalResponse;
import com.dure.imonitor.user.response.LuckyDrawResponse;
import com.dure.imonitor.user.response.RegistrationResponse;
import com.dure.imonitor.user.response.SearchUserByNameResponse;
import com.dure.imonitor.user.response.UpdateCalenderRemainderForUserResponse;
import com.dure.imonitor.user.response.UpdateChatHistoryOnGroupUsingUserIdResponse;
import com.dure.imonitor.user.response.UpdateChatHistoryUsingUserIdResponse;
import com.dure.imonitor.user.response.UpdateUserStatusCIHRResponse;
import com.dure.imonitor.user.service.UserService;
import com.dure.imonitor.userserviceindicator.service.impl.UserServiceIndicatorServiceImpl;
import com.mongodb.client.DistinctIterable;
import com.mongodb.client.model.Filters;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class UserServiceImpl implements UserService {

	private static final Logger logger = LogManager.getLogger(UserServiceImpl.class);

	@Value("${mailutility.from}")
	private String from;

	@Value("${mailutility.subject}")
	private String subject;

	@Value("${dure.reversegeocode.apikey}")
	private String apikey;

	@Value("${email.twofactorauthentication.subject}")
	private String pinMailSubject;

	@Value("${email.twofactorauthentication.body}")
	private String pinMailBody;
	
	@Value("${email.register.body.kenya}")
	private String mailBodyKenya;
	
	@Value("${email.register.body}")
	private String regMailBody;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private MasterCommunityRoleRepository communityRoleRepository;

	@Autowired
	private UserRegistrationInfoRepository userRegistrationInfoRepository;

	@Autowired
	private ContentDataRepository contentDataRepository;

	@Autowired
	private RoleAuthorityServiceImpl roleAuthorityServiceImpl;

	@Autowired
	private UserChatHistoryRepository userChatHistoryRepository;

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	private SendGridMailUtility sendgridMailUtility;

	@Autowired
	private CommunityRepository communityRepository;

	@Autowired
	private ContentActionsRepository contentActionsRepository;

	@Autowired
	private MasterSurveyRepository masterSurveyRepository;

	@Autowired
	private MasterServiceRepository masterServiceRepository;

	@Autowired
	private ApplicantBroadCastMessagesRepository applicantBroadCastMessagesRepository;

	@Autowired
	private MigratedApplicantDetailsRepository migratedApplicantDetailsRepository;

	@Autowired
	private ForumChatRepository forumChatRepository;

	@Autowired
	private RegistrationService registrationService;

	@Autowired
	private MasterChannelTypeRepository masterChannelTypeRepository;

	@Autowired
	CommunityChannelLinkingRepository communityChannelLinkingRepository;

	@Autowired
	CaseSetServiceRepository caseSetServiceRepository;

	@Autowired
	CaseSetSurveyRepository caseSetSurveyRepository;

	@Autowired
	ContentCommentsRepository contentCommentRepository;

	@Autowired
	ContentLikesRepository contentLikesRepository;

	@Autowired
	AnalyticCaseSetServiceQuestionAnswersRepostiory analyticCaseSetServiceQuestionAnswersRepository;

	@Autowired
	UserCalenderRemainderRepostiory userCalenderRemainderRepostiory;

	@Autowired
	UserRemainderInfoRepository userRemainderInfoRepository;

	@Autowired
	UserRemainderSetPredefinedRepository userRemainderSetPredefinedRepostiory;

	@Autowired
	CommunityCategoryQuestionsRepository communityCategoryQuestionsRepository;

	@Autowired
	BroadcastNotificationStatusRepository broadcastNotificationStatusRepository;

	@Autowired
	private MasterCountryRepository masterCountryRepository;

	@Autowired
	private MasterProvinceRepository masterProvinceRepository;

	@Autowired
	private MasterCityRepository masterCityRepository;

	@Autowired
	private UserRelationLinkingRepository userRelationLinkingRepository;

	@Autowired
	private UserQuestionLinkingRepository userQuestionLinkingRepository;

	@Autowired
	RegistrationQuestionsRepository registrationQuestionsRepository;

	@Autowired
	UserExtensionRepository userExtensionRepository;

	@Autowired
	AIMailStatusRepository aIMailStatusRepository;

	@Autowired
	CommunityRegionRepository communityRegionRepository;

	@Autowired
	MasterRoleTypeRepository masterRoleTypeRepository;

	@Autowired
	MasterCommunityRoleRepository masterCommunityRoleRepository;

	@Autowired
	UserAppVersionRepository userAppVersionRepository;

	@Autowired
	UserForLiveChatRepository userForLiveChatRepository;

	@Autowired
	private CaseSetServiceImpl caseSetServiceImpl;

	@Autowired
	RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;

	@Autowired
	MasterFacilitySurveyLinkingRepository masterFacilitySurveyLinkingRepository;

	@Autowired
	NearmeRepository nearmeRepository;

	@Autowired
	private RoleSpecificContentRepository roleSpecificContentRepository;

	@Autowired
	private UserAggeratedAsyncImpl userAggeratedAsyncImpl;

	@Autowired
	MasterCommunityRoleRepository masterCommunityRoleRepo;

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

	@Value("${dure.community.linelist.excel.path}")
	private String communitylinelistpath;
	
	@Value("${dure.communityWithReport.linelist.excel.path}")
	private String communityWithReportlinelistpath;

	@Autowired
	private FileToByteArray fileToByteArray;

	@Autowired
	UserServiceIndicatorRepository userServiceIndicatorRepository;

	@Autowired
	UserServiceIndicatorServiceImpl userServiceIndicatorServiceImpl;

	@Value("${firebase.rasabot.serviceURLUserUsage}")
	private String firebaseBotServiceURL;

	@Autowired
	private MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;

	@Autowired
	private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;

	@Autowired
	private MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;

	@Autowired
	private UserAggregatedDataRepository userAggregatedDataRepository;

	@Autowired
	private UserIndicatorQuestionLinkingRepository userIndicatorQuestionLinkingRepository;

	@Autowired
	private UserServiceAsyncImpl userServiceAsyncImpl;

	@Autowired
	private ReportedUsersRepository reportedUsersRepository;

	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asynImpl;

	@Autowired
	private RedisKeyUtils redisKeyUtils;

	@Autowired
	private CommunityService communityService;

	@Autowired
	private UserActivityDataRepository userActivityDataRepository;

	@Value("${email.web.passwordreset.body}")
	private String webMailBody;
	
	@Value("${survey.ids.Health-update:232}")
    private Integer healthUpdateSurveyId;

    @Value("${survey.ids.Headache:233}")
    private Integer headacheSurveyId;

    @Value("${service.ids.Medical-complaint:474}")
    private Integer medicalComplaintServiceId;

    @Value("${service.ids.Other-complaint:494}")
    private Integer otherComplaintServiceId;
    
    @Autowired
	private CaseSetSurveyService caseSetSurveyService;
    
    @Autowired
   	private CaseSetService caseSetService;

    @Value("${dure.isScheduled:true}")
	private boolean isScheduled;
    
    @Autowired
    private LuckyDrawUsersRepository luckydrawUsersRepository;
    
    @Autowired
	private TranslationsRepository translationsRepository;
    
    @Autowired
    private TrackDailyDataRepository trackDailyDataRepository;
    
    @Autowired
    private UserServiecImplHelper userServiecImplHelper;
    
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB limit
    
    // Excel column indices
    private static final int USERNAME_COLUMN = 0;
    private static final int PASSWORD_COLUMN = 1;
    private static final int ROLENAME_COLUMN = 2;
    
    // Batch processing configuration
    private static final int BATCH_SIZE = 100; // Process 100 users at a time
    private static final int MAX_RESULTS_IN_MEMORY = 1000; // Keep only summary for large files

	@Override
	public AddApplicantResponse addApplicant(AddApplicantRequest addApplicantRequest, UserDTO userDTO) {
	    logger.info("UserServiceImpl - Inside addApplicant method");

	    try {
	    	userServiecImplHelper.validateDuplicateUser(addApplicantRequest); // ✅ Helper to check duplicates

	        if (addApplicantRequest.getHealthWorkerFlag()) {
	            return userServiecImplHelper.processHealthWorkerApplicant(addApplicantRequest);
	        }

	        MasterCommunityRole masterCommunityRole = userServiecImplHelper.getMasterCommunityRoleforAddApplicant(addApplicantRequest); // ✅ Helper to fetch role

	        LocationDetails locationDetails = userServiecImplHelper.fetchLocationDetails(addApplicantRequest); // ✅ Helper for location

	        User user = userServiecImplHelper.createUserforAddApllicant(addApplicantRequest, masterCommunityRole, locationDetails); // ✅ User creation helper

	        user = save(user); // ✅ Save the user

	        // Additional processing
	        userServiecImplHelper.processHealthWorker(user, addApplicantRequest);
	        userServiecImplHelper.processExternalUser(user, addApplicantRequest);
	        userServiecImplHelper.processChildUser(user, addApplicantRequest, masterCommunityRole, locationDetails);
	        userServiecImplHelper.saveUserRegistrationInfo(user, addApplicantRequest, locationDetails);


	        return userServiecImplHelper.buildResponse(user, masterCommunityRole, addApplicantRequest); // ✅ Response helper
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	
	
	
	@Override
	public List<GetApplicantByCommunityIdResponse> getApplicantByCommunityId(
	        GetApplicantByCommunityIdRequest getApplicantByCommunityIdRequest, UserDTO userDTO) {

	    logger.info("UserServiceImpl - Inside getApplicantByCommunityId method");

	    try {
	        List<User> userList = fetchUsersByCriteria(getApplicantByCommunityIdRequest);
	        if (userList.isEmpty()) {
	            throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
	        }

	        userList = userServiecImplHelper.applyPagination(getApplicantByCommunityIdRequest, userList);

	        if (getApplicantByCommunityIdRequest.getNetworkFlag()) {
	            return processNetworkFlag(userList, getApplicantByCommunityIdRequest);
	        }

	        List<UserRegistrationInfo> userRegistrationInfoList = userServiecImplHelper.fetchUserRegistrationInfo(getApplicantByCommunityIdRequest, userList);

	        return ResponseUtils.getApplicantByCommunityIdResponse(
	                userList.stream().map(User::getUserDTO).collect(Collectors.toList()),
	                getApplicantByCommunityIdRequest.getRegistrationInfoFlag() ? userRegistrationInfoList : null);

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	
	public List<User> fetchUsersByCriteria(GetApplicantByCommunityIdRequest request) {
	    if (!request.getShowAllUser()) {
	        if (Objects.nonNull(request.getGender())) {
	            return userRepository.findByCommunityIdAndRoleTypeInAndProfile_GenderInAndIsActiveIsTrueOrderByIdDesc(
	                    request.getCommunityId(), request.getRoleType(), request.getGender());
	        } else if (Objects.nonNull(request.getUserId())) {
	            return userRepository.findByCommunityIdAndRoleTypeInAndIdNot(
	                    request.getCommunityId(), request.getRoleType(), request.getUserId());
	        } else if (Objects.isNull(request.getRoleType())) {
	            return userRepository.findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(request.getCommunityId());
	        } else if (communityServiceImpl.nullCheckUserRegQuestions(request.getUserRegistrationFilterData())) {
	            return fetchUsersByRegistrationFilter(request);
	        } else {
	            return userRepository.findByCommunityIdAndRoleTypeInAndIsActiveIsTrueOrderByIdDesc(
	                    request.getCommunityId(), request.getRoleType());
	        }
	    } else {
	        if (Objects.nonNull(request.getGender())) {
	            return userRepository.findByCommunityIdAndRoleTypeInAndProfile_GenderInOrderByIdDesc(
	                    request.getCommunityId(), request.getRoleType(), request.getGender());
	        } else if (Objects.nonNull(request.getUserId())) {
	            return userRepository.findByCommunityIdAndRoleTypeInAndIdNot(
	                    request.getCommunityId(), request.getRoleType(), request.getUserId());
	        } else if (Objects.isNull(request.getRoleType())) {
	            return userRepository.findByCommunityIdOrderByIdDesc(request.getCommunityId());
	        } else if (communityServiceImpl.nullCheckUserRegQuestions(request.getUserRegistrationFilterData())) {
	            return fetchUsersByRegistrationFilter(request);
	        } else {
	            return userRepository.findByCommunityIdAndRoleTypeInOrderByIdDesc(
	                    request.getCommunityId(), request.getRoleType());
	        }
	    }
	}

	
	
	
	private List<User> fetchUsersByRegistrationFilter(GetApplicantByCommunityIdRequest request) {
	    Query query = new Query();
	    createCriteria(request.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
	    query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()).and("isActive").is(true));
	    query.fields().include("userId");

	    Set<Long> userIds = mongoTemplate.find(query, UserAggregatedData.class)
	            .stream()
	            .map(UserAggregatedData::getUserId)
	            .collect(Collectors.toSet());

	    return userRepository.findByIdIn(userIds);
	}
	
	private List<GetApplicantByCommunityIdResponse> processNetworkFlag(
	        List<User> userList, GetApplicantByCommunityIdRequest request) {

	    UserQuestionLinking userQuestionLinking = userQuestionLinkingRepository.findById(1L).orElse(null);
	    if (userQuestionLinking != null) {
	        return userServiecImplHelper.getApplicantByCommunityIdAndNetworkWiseResponse(userList, request, userQuestionLinking);
	    }
	    return Collections.emptyList();
	}

	
	@Override
	public AddApplicantResponse checkIfApplicantExists(ApplicantIfExistRequest applicantIfExists,UserDTO userDTO) {
	    logger.info("UserServiceImpl - Inside checkIfApplicantExists method");

	    try {
	        if (applicantIfExists.getCommunityId() == null) {
	            throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	        }

	        User user = userServiecImplHelper.fetchUser(applicantIfExists);

	        if (user == null) {
	            throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
	        }

	        // Fetch the user's role details
	        MasterCommunityRole masterCommunityRole = communityRoleRepository
	                .findByIdAndCommunityId(user.getRoleId(), user.getCommunityId());

	        GetRoleDetailsRequest getRoleDetailsRequest = new GetRoleDetailsRequest();
	        getRoleDetailsRequest.setComponentId(1L);

	        // Return the optimized response
	        return new AddApplicantResponse(
	                user.getId(),
	                user.getUserName(),
	                user.getCommunityId(),
	                user.getCommunicationDetails() != null ? user.getCommunicationDetails() : null,
	                user.getPreferredLangugeId(),
	                user.getRoleId(),
	                masterCommunityRole.getRoleName(),
	                user.getRoleType(),
	                user.getUserType(),
	                roleAuthorityServiceImpl.customizedComponentList(getRoleDetailsRequest, masterCommunityRole, Boolean.FALSE, Boolean.FALSE).getComponentList(),
	                user.getLocationDetails() != null ? user.getLocationDetails() : null,
	                null,
	                null,
	                user.isSkip()
	        );

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}


	@Override
	public GetUserProfileResponse getUserProfile(GetUserProfileRequest getUserProfileRequest, UserDTO userDTO) {
		
			logger.info("UserServiceImpl - Inside getUserProfile method");
	
			try {
				if (Objects.isNull(getUserProfileRequest)) {
					throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
				}
	
				User user = userServiecImplHelper.fetchUser(getUserProfileRequest);
				if (user == null) {
					throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
				}
	
				UserRegistrationInfo userRegistrationInfo = userServiecImplHelper.fetchUserRegistrationInfo(getUserProfileRequest, user);
				NotificationIndicator notificationIndicator = userServiecImplHelper.initializeNotificationIndicator(user);
				Map<Integer, RegistrationQuestions> registrationQuestionMap = userServiecImplHelper.getRegistrationQuestions(user,
						getUserProfileRequest);
	
				RegistrationInfoList infoList = (userRegistrationInfo != null)
						? userServiecImplHelper.sortingResponsesList(userRegistrationInfo.getRegistrationInfoList(), registrationQuestionMap,
								registrationDependentQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(
										user.getCommunityId(),
										user.getPreferredLangugeId() != null ? user.getPreferredLangugeId() : 1L))
						: null;
	
				return userServiecImplHelper.buildUserProfileResponse(user, userRegistrationInfo, infoList, notificationIndicator);
			} catch (BaseException e) {
				logger.error(e);
				throw e;
			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		}
	
		

		@Override
		@Transactional(rollbackOn = Exception.class)
		public GetUserProfileResponse updateUserProfile(UpdateProfileRequest updateProfileRequest, UserDTO userDTO) {
			logger.info("UserServiceImpl - Inside updateUserProfile method");

			try {
				if (Objects.isNull(updateProfileRequest)) {
					throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
				}

				User user = userRepository.findByIdAndCommunityId(updateProfileRequest.getUserId(),
						updateProfileRequest.getCommunityId());
				if (user == null) {
					throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
				}

				userServiecImplHelper.updateUserBasicDetails(user, updateProfileRequest);
				userServiecImplHelper.updateUserRole(user, updateProfileRequest);
				userServiecImplHelper.updateUserProfileDetails(user, updateProfileRequest);
				userServiecImplHelper.updateUserRegistrationInfo(user, updateProfileRequest);
				userServiecImplHelper.updateUserServiceIndicator(user, updateProfileRequest);

				return userServiecImplHelper.buildUserProfileResponse(user, updateProfileRequest);

			} catch (BaseException e) {
				logger.error(e);
				throw e;
			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		}

	@Autowired
	CommunityCacheDataRepository communityCacheDataRepository;

	@Autowired
	CommunityServiceImpl communityServiceImpl;
	
	
	
	private void createCriteria(List<UserRegQuestionOptionData> listRegQuestionsList, Query query) {
		Criteria criteria = new Criteria();
		List<Criteria> mainCriteria = new ArrayList<>();
		for (UserRegQuestionOptionData questionIndicator : listRegQuestionsList) {
			innerCriteria(mainCriteria, questionIndicator);

		}
		criteria.andOperator(mainCriteria.toArray(new Criteria[mainCriteria.size()]));

		query.addCriteria(criteria);
	}


	private void innerCriteria(List<Criteria> mainCriteria, UserRegQuestionOptionData questionIndicator) {
//		Criteria parentCriteria = new Criteria().andOperator(
//				Criteria.where("userRegistrationQuestionList").elemMatch(
//						Criteria.where("questionId").in(questionIndicator.getQuestionIds())
//								.and("response").in(questionIndicator.getOptionMap())));
//		Criteria dependentcriteria = new Criteria();
//		List<Criteria> dependentCriteria = new ArrayList<>();
//		if (null != questionIndicator.getDependentUserRegQuestionOptionData()
//				&& !questionIndicator.getDependentUserRegQuestionOptionData().isEmpty()) {
//			for (UserRegQuestionOptionData dependent : questionIndicator
//					.getDependentUserRegQuestionOptionData()) {
//				dependentCriteria.add(
//						Criteria.where("userRegistrationQuestionList").elemMatch(
//								Criteria.where("questionId").in(dependent.getQuestionIds())
//										.and("response").in(dependent.getOptionMap())));
//				innerCriteria(dependentCriteria,dependent);
//
//			}
//
//			mainCriteria.add(new Criteria().orOperator(parentCriteria, dependentcriteria.andOperator(
//							dependentCriteria.toArray(new Criteria[dependentCriteria.size()]))));
//		} else {
//			mainCriteria.add(Criteria.where("userRegistrationQuestionList")
//					.elemMatch(Criteria.where("questionId").in(questionIndicator.getQuestionIds())
//							.and("response").in(questionIndicator.getOptionMap())));
//		}
		
		if(null!=questionIndicator.getOptionMap() && !questionIndicator.getOptionMap().isEmpty())
		{
		mainCriteria.add(Criteria.where("userRegistrationQuestionList")
				.elemMatch(Criteria.where("questionId").in(questionIndicator.getQuestionIds())
						.and("response").in(questionIndicator.getOptionMap())));
	}
		if (null != questionIndicator.getDependentUserRegQuestionOptionData()
				&& !questionIndicator.getDependentUserRegQuestionOptionData().isEmpty()) {
			for (UserRegQuestionOptionData dependent : questionIndicator
					.getDependentUserRegQuestionOptionData()) {
				if(null!=dependent.getOptionMap() && !dependent.getOptionMap().isEmpty())
				{
				mainCriteria.add(
						Criteria.where("userRegistrationQuestionList").elemMatch(
								Criteria.where("questionId").in(dependent.getQuestionIds())
										.and("response").in(dependent.getOptionMap())));
				}
				if(null != dependent.getDependentUserRegQuestionOptionData()
						&& !dependent.getDependentUserRegQuestionOptionData().isEmpty())
				{
				innerCriteria(mainCriteria,dependent);
				}

			}
		}

	}

	
//	@Override
//	public List<GetApplicantByFilterResponse> getApplicantByFilter(
//	        GetApplicantByFilterRequest request, UserDTO userDTO) {
//
//	    logger.info("UserServiceImpl - Inside getApplicantByFilter method");
//
//	    try {
//	        StopWatch stopWatch = new StopWatch();
//	        stopWatch.start();
//
//	        // Attempt to retrieve cached data
//	        List<GetApplicantByFilterResponse> cachedResponse = userServiecImplHelper.getCachedApplicantData(request);
//	        if (!request.getLimitToApply() && !cachedResponse.isEmpty()) {
//	            logger.info("Fetching Cached Data");
//	            return cachedResponse;
//	        }
//
//	        // Initialize global filters if not already set
//	        userServiecImplHelper.initializeGlobalFilters(request);
//
//	        // Apply role-specific filters if applicable
//	        applyRoleSpecificFilters(request);
//
//	        // Extract user IDs based on user registration filter criteria
//	        Set<Long> filteredUsers = extractFilteredUsers(request);
//
//	        // Build MongoDB Query with filters
//	        Query query = userServiecImplHelper.buildUserQuery(request, filteredUsers);
//
//	        // Fetch Users
////	        List<User> users = mongoTemplate.find(query, User.class);
////
////	        // Fetch additional data for users (Registration, Cases, etc.)
////	        List<UserRegistrationInfo> userRegistrationInfoList = userServiecImplHelper.fetchUserRegistrationData(request, users);
////	        Map<Long, UserRegistrationInfo> userRegMap = userRegistrationInfoList.stream()
////	                .collect(Collectors.toMap(UserRegistrationInfo::getUserId, info -> info));
////
////	        // Fetch Case Data and Group by User  ............................optimize
////	        List<CaseSetForService> caseDataList = userServiecImplHelper.fetchCaseData(request, users);
////	        Map<Long, List<String>> groupedCaseData = userServiecImplHelper.groupCaseDataByUser(caseDataList);
////
////	        // Fetch other dependencies like Health Workers, Services, Registration Questions ..................optimize
////	        Map<Long, String> healthWorkerIdMap = userServiecImplHelper.fetchHealthWorkerData(request);
////	        Map<Long, String> serviceLanguageMap = userServiecImplHelper.fetchServiceData(request);
////	        Map<Integer, RegistrationQuestions> registrationQuestionMap = userServiecImplHelper.fetchRegistrationQuestions(request);
////	        List<RegistrationDependentQuestions> registrationDependentList = userServiecImplHelper.fetchRegistrationDependentData(request);
////
////	        // Construct final response list for each user
////			List<GetApplicantByFilterResponse> responseList = users.parallelStream()
////					.map(user -> userServiecImplHelper.buildApplicantResponse(user, userRegMap, groupedCaseData, healthWorkerIdMap,
////							serviceLanguageMap, registrationQuestionMap, registrationDependentList, request))
////					.filter(Objects::nonNull) 
////					.collect(Collectors.toList());
//	        
//	     // Fetch these ONCE outside the batch loop (they don't depend on users)
//	        Map<Long, String> healthWorkerIdMap = userServiecImplHelper.fetchHealthWorkerData(request);
//	        Map<Long, String> serviceLanguageMap = userServiecImplHelper.fetchServiceData(request);
//	        Map<Integer, RegistrationQuestions> registrationQuestionMap = userServiecImplHelper.fetchRegistrationQuestions(request);
//	        List<RegistrationDependentQuestions> registrationDependentList = userServiecImplHelper.fetchRegistrationDependentData(request);
//
//	        // Batch processing
//	        int batchSize = 200;
//	        int skip = 0;
//	        List<GetApplicantByFilterResponse> responseList = new ArrayList<>();
//
//	        while (true) {
//	            // Build fresh query each iteration with skip/limit
//	            Query batchQuery = userServiecImplHelper.buildUserQuery(request, filteredUsers);
//	            batchQuery.skip(skip).limit(batchSize);
//
//	            List<User> userBatch = mongoTemplate.find(batchQuery, User.class);
//	            if (userBatch.isEmpty()) break;
//
//	            // Fetch registration + case data for this batch only (200 users max)
//	            List<UserRegistrationInfo> regDataBatch = 
//	                userServiecImplHelper.fetchUserRegistrationData(request, userBatch);
//	            Map<Long, UserRegistrationInfo> userRegMap = regDataBatch.stream()
//	                .collect(Collectors.toMap(UserRegistrationInfo::getUserId, info -> info));
//
//	            List<CaseSetForService> caseDataBatch = 
//	                userServiecImplHelper.fetchCaseData(request, userBatch);
//	            Map<Long, List<String>> groupedCaseData = 
//	                userServiecImplHelper.groupCaseDataByUser(caseDataBatch);
//
//	            // Build responses for this batch — sequential stream, not parallel
//	            userBatch.stream()
//	                .map(user -> userServiecImplHelper.buildApplicantResponse(
//	                    user, userRegMap, groupedCaseData,
//	                    healthWorkerIdMap, serviceLanguageMap,
//	                    registrationQuestionMap, registrationDependentList, request))
//	                .filter(Objects::nonNull)
//	                .forEach(responseList::add);
//
//	            // Explicitly clear batch data so GC can collect before next iteration
//	            userBatch.clear();
//	            regDataBatch.clear();
//	            caseDataBatch.clear();
//	            userRegMap.clear();
//	            groupedCaseData.clear();
//
//	            skip += batchSize;
//	        }
//
//	   
//	       
//
//	        stopWatch.stop();
//	        logger.info("Completed getApplicantByFilter in {} ms", stopWatch.getTotalTimeMillis());
//
//	        return responseList;
//
//	    } catch (BaseException e) {
//	        logger.error("BaseException: ", e);
//	        throw e;
//
//	    } catch (Exception e) {
//	        logger.error("Exception: ", e);
//	        throw new InternalServerException();
//	    }
//	}
//
//	
	@Override
	public List<GetApplicantByFilterResponse> getApplicantByFilter(
	        GetApplicantByFilterRequest request, UserDTO userDTO) {

	    logger.info("UserServiceImpl - Inside getApplicantByFilter method");

	    try {
	        StopWatch stopWatch = new StopWatch();
	        stopWatch.start();

	        // Attempt to retrieve cached data
	        List<GetApplicantByFilterResponse> cachedResponse =
	                userServiecImplHelper.getCachedApplicantData(request);
	        if (!request.getLimitToApply() && !cachedResponse.isEmpty()) {
	            logger.info("Fetching Cached Data");
	            return cachedResponse;
	        }

	        // Initialize global filters if not already set
	        userServiecImplHelper.initializeGlobalFilters(request);

	        // Apply role-specific filters if applicable
	        applyRoleSpecificFilters(request);

	        // Extract user IDs based on user registration filter criteria
	        Set<Long> filteredUsers = extractFilteredUsers(request);

	        // FIX 1: Fetch these ONCE outside batch loop
	        Map<Long, String> healthWorkerIdMap =
	                userServiecImplHelper.fetchHealthWorkerData(request);
	        Map<Long, String> serviceLanguageMap =
	                userServiecImplHelper.fetchServiceData(request);
	        Map<Integer, RegistrationQuestions> registrationQuestionMap =
	                userServiecImplHelper.fetchRegistrationQuestions(request);
	        List<RegistrationDependentQuestions> registrationDependentList =
	                userServiecImplHelper.fetchRegistrationDependentData(request);

	        // FIX 2: Fetch health worker details map ONCE upfront
	        // instead of getHealthWorkerDetails() per user inside buildApplicantResponse
	        Map<Long, HealthWorkerDetails> healthWorkerDetailsMap =
	                userServiecImplHelper.fetchHealthWorkerDetailsMap(request);

	        int batchSize = 200;
	        int skip = 0;
	        List<GetApplicantByFilterResponse> responseList = new ArrayList<>();

	        while (true) {
	            // FIX 3: Build query WITHOUT skip/limit inside buildUserQuery
	            // Apply skip/limit HERE in the batch loop only
	            Query batchQuery = userServiecImplHelper.buildUserQuery(request, filteredUsers);
	            batchQuery.skip(skip).limit(batchSize);

	            List<User> userBatch = mongoTemplate.find(batchQuery, User.class);
	            if (userBatch.isEmpty()) break;

	            List<UserRegistrationInfo> regDataBatch =
	                    userServiecImplHelper.fetchUserRegistrationData(request, userBatch);
	            Map<Long, UserRegistrationInfo> userRegMap = regDataBatch.stream()
	                    .collect(Collectors.toMap(
	                            UserRegistrationInfo::getUserId, info -> info));

	            List<CaseSetForService> caseDataBatch =
	                    userServiecImplHelper.fetchCaseData(request, userBatch);
	            Map<Long, List<String>> groupedCaseData =
	                    userServiecImplHelper.groupCaseDataByUser(caseDataBatch);

	            // FIX 4: Pass healthWorkerDetailsMap into buildApplicantResponse
	            userBatch.stream()
	                    .map(user -> userServiecImplHelper.buildApplicantResponse(
	                            user, userRegMap, groupedCaseData,
	                            healthWorkerIdMap, serviceLanguageMap,
	                            registrationQuestionMap, registrationDependentList,
	                            healthWorkerDetailsMap, request))
	                    .filter(Objects::nonNull)
	                    .forEach(responseList::add);

	            userBatch.clear();
	            regDataBatch.clear();
	            caseDataBatch.clear();
	            userRegMap.clear();
	            groupedCaseData.clear();

	            skip += batchSize;
	        }

	        stopWatch.stop();
	        logger.info("Completed getApplicantByFilter in {} ms",
	                stopWatch.getTotalTimeMillis());

	        return responseList;

	    } catch (BaseException e) {
	        logger.error("BaseException: ", e);
	        throw e;
	    } catch (Exception e) {
	        logger.error("Exception: ", e);
	        throw new InternalServerException();
	    }
	}
	
	private void applyRoleSpecificFilters(GetApplicantByFilterRequest request) {
	    if (request.getRoleId() == null || !roleSpecificContentRepository.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {
	        return;
	    }

	    GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(), request.getCommunityId());

	    if (filters.getGeoLocationFilter() != null && !filters.getGeoLocationFilter().isEmpty()) {
	        request.getGlobalFilters().setLocationFilters(userServiecImplHelper.setLocationBasedData(filters.getGeoLocationFilter(), request.getCommunityId()));
	    }

	    if (filters.getDateFilter() != null) {
	        request.getGlobalFilters().setDateFilter(filters.getDateFilter());
	    }

	    if (filters.getUserRegistrationFilterData() != null) {
	        request.getGlobalFilters().setUserRegistrationFilterData(filters.getUserRegistrationFilterData());
	    }
	}
	
	private Set<Long> extractFilteredUsers(GetApplicantByFilterRequest request) {
	    if (!communityServiceImpl.nullCheckUserRegQuestions(request.getGlobalFilters().getUserRegistrationFilterData())) {
	        return Collections.emptySet();
	    }

	    Query filteredQuery = new Query();
	    createCriteria(request.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(), filteredQuery);
	    filteredQuery.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
	    filteredQuery.fields().include("userId");

	    return new HashSet<>(mongoTemplate.findDistinct(filteredQuery, "userId", "userAggregatedData", Long.class));
	}




	@Override
	public List<GetProvinceDistrictListResponse> getProvinceDistrictList(
			GetProvinceDistrictListRequest getProvinceDistrictListRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getProvinceDistrictList method");
		try {

			List<User> userList = new ArrayList<User>();
			if (getProvinceDistrictListRequest.getCommunityId() != null) {
				userList = userRepository.findByCommunityIdAndRoleTypeInAndIsActiveOrderByLocationDetails_ProvinceAsc(
						getProvinceDistrictListRequest.getCommunityId(), getProvinceDistrictListRequest.getRoleType(),
						getProvinceDistrictListRequest.getIsactive());
			}

			if (Objects.nonNull(userList) && userList.size() > 0)
				return ResponseUtils.getProvinceDistrictListResponse(
						userList.stream().map(relation -> relation.getUserDTO()).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.LIST_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public CheckIfForumChatIsApprovedResponse checkIfForumchatIsApproved(
			CheckForumChatIsApprovedRequest request, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside checkIfForumchatIsApproved method");

		try {
			// Validate if user exists
			User user = userRepository.findByIdAndCommunityId(request.getUserId(), request.getCommunityId());
			if (user == null) {
				throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
			}

			// Check if user has forum approval details
			Boolean forumChatApproval = userServiecImplHelper.checkUserForumApproval(user, request.getForumId());

			// If user is not registered for the forum, register with default approval
			if (!userRepository.existsByIdAndCommunityIdAndForumDetails_ForumId(request.getUserId(),
					request.getCommunityId(), request.getForumId())) {
				userServiecImplHelper.addForumApprovalDetails(user, request);
			}

			return new CheckIfForumChatIsApprovedResponse(forumChatApproval);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	

	@Override
	public ListApplicantChatApprovalResponse getListApplicantForChatApproval(
	        ListApplicantChatApprovalRequest request, UserDTO userDTO) {

	    logger.info("UserServiceImpl - Inside getListApplicantForChatApproval method");

	    try {
	        if (!userRepository.existsByIdAndCommunityId(request.getUserId(), request.getCommunityId())) {
	            throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
	        }

	        // Fetch Forum Chats that require moderation
	        List<ForumChat> forumChats = userServiecImplHelper.fetchForumChats(request);

	        // Process each forum chat
	        List<ResponseForumList> responseForumList = forumChats.stream()
	                .map(forumChat -> userServiecImplHelper.buildResponseForumList(forumChat, request))
	                .collect(Collectors.toList());

	        return new ListApplicantChatApprovalResponse(request.getCommunityId(),
	                request.getForumChatApproval(), responseForumList);

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	@Override
	public String approveApplicantForForumChat(ApproveApplicantForForumChatRequest approveApplicantForForumChatRequest,
			UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside approveApplicantForForumChat method");

		try {

			List<User> userList = userRepository.findByCommunityIdAndIdIn(
					approveApplicantForForumChatRequest.getCommunityId(),
					approveApplicantForForumChatRequest.getUserList());

			List<User> userResponseList = new ArrayList<User>();
			List<ForumApprovalDetails> approvalList = new ArrayList<ForumApprovalDetails>();
			List<ForumApprovalDetails> updatedList = new ArrayList<ForumApprovalDetails>();

			for (User user : userList) {

				if (user.getForumDetails() != null && user.getForumDetails().size() > 0) {
					approvalList = user.getForumDetails();
					for (ForumApprovalDetails forumApprovalDetails : approvalList) {

						if (forumApprovalDetails.getForumId().intValue() == approveApplicantForForumChatRequest
								.getForumId().intValue()) {
							forumApprovalDetails
									.setForumChatApproval(approveApplicantForForumChatRequest.getForumChatApproval());
						}
						updatedList.add(forumApprovalDetails);
					}
				}

				user.setForumDetails(updatedList);

				// Delete data from Redis
				redisKeyUtils.delete(RedisKeyUtils.USER_KEY,user.getId().toString());
				userResponseList.add(user);
			}
			userRepository.saveAll(userResponseList);

			return AppMessages.USER_FORUM_CHAT_APPROVED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public GetUserCountForDashboardResponse getUserCountForDashboard(
			GetUserCountForDashboardRequest getDetailsOfDashboardRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getUserCountForDashboard method");
		try {
			GetUserCountForDashboardResponse getUserCountForDashboardResponse = new GetUserCountForDashboardResponse();
			List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
			if (getDetailsOfDashboardRequest.getCommunityId() != null) {

				List<Integer> countOfUserRaiseCases = new ArrayList<Integer>();
				Bson bson = Filters.and(Filters.eq("communityId", getDetailsOfDashboardRequest.getCommunityId()));
				DistinctIterable<Integer> iterable = mongoTemplate.getDb().getCollection("caseset_service")
						.distinct("userId", bson, Integer.class);
				countOfUserRaiseCases = StreamSupport.stream(iterable.spliterator(), false)
						.collect(Collectors.toList());
				getUserCountForDashboardResponse.setNumberOfUsersWhoRaiseCase(countOfUserRaiseCases.size());
				getUserCountForDashboardResponse.setNumberOfApplicants(userRepository
						.findByCommunityIdAndRoleType(getDetailsOfDashboardRequest.getCommunityId(), "Applicant")
						.size());
				getUserCountForDashboardResponse.setNumberOfGuestUsers(userRepository
						.findByCommunityIdAndRoleType(getDetailsOfDashboardRequest.getCommunityId(), "GuestUser")
						.size());
				getUserCountForDashboardResponse.setNumberOfApplicantAndGuestUsers(userRepository
						.findByCommunityIdAndRoleTypeIn(getDetailsOfDashboardRequest.getCommunityId(), roleType)
						.size());
				getUserCountForDashboardResponse.setNumberOfForumChatUsers(
						userRepository.findByCommunityIdAndRoleTypeInAndForumDetails_ForumChatApproval(
								getDetailsOfDashboardRequest.getCommunityId(), roleType, true).size());

				CommunityChannelLinking linkedChannels = communityChannelLinkingRepository
						.findByCommunityId(getDetailsOfDashboardRequest.getCommunityId());

				List<ChannelSpecificCount> channelSpecificCountList = new ArrayList<ChannelSpecificCount>();

				if (linkedChannels != null && linkedChannels.getChannelDetails().size() > 0) {

					for (ChannelDetails channelDetails : linkedChannels.getChannelDetails()) {

						ChannelSpecificCount channelSpecificCounts = new ChannelSpecificCount();

						Long userCount = 0l;

						MasterChannelType masterChannelType = masterChannelTypeRepository
								.findByChannelName(channelDetails.getChannelName());
						if ("whatsapp".contains(masterChannelType.getChannelName().toLowerCase())
								|| "ivr".contains(masterChannelType.getChannelName().toLowerCase())) {
							userCount = userRepository.countByCommunityIdAndCommunicationDetailLst_Channel(
									getDetailsOfDashboardRequest.getCommunityId(), masterChannelType.getChannelName());

// countByCommunityIdAndCommunicationDetailLst_channel not working as there are 2 communicationDetails in user
//							List<User> users = userRepository
//									.findByCommunityId(getDetailsOfDashboardRequest.getCommunityId());
//							for (User user : users) {
//								for (CommunicationDetails communication : user.getCommunicationDetailLst())
//
//									if (masterChannelType.getChannelName().equalsIgnoreCase(communication.getChannel()))
//										userCount = userCount + 1;
//
//							}
						} else
							userCount = userRepository.countByCommunityIdAndCommunicationDetails_Channel(
									getDetailsOfDashboardRequest.getCommunityId(),
									masterChannelType.getChannelShortName());

						channelSpecificCounts.setChannelType(masterChannelType.getChannelType());
						channelSpecificCounts.setChannelName(masterChannelType.getChannelName());
						channelSpecificCounts.setChannelShortName(masterChannelType.getChannelShortName());
						channelSpecificCounts.setChannelCount(userCount);
						channelSpecificCountList.add(channelSpecificCounts);
					}
				}

				getUserCountForDashboardResponse.setChannelSpecificUserCount(channelSpecificCountList);

				getUserCountForDashboardResponse
						.setRegistrationInfoAnalysis(registrationInfoAnalysis(getDetailsOfDashboardRequest));

				return getUserCountForDashboardResponse;
			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<RegistrationInfoAnalysis> registrationInfoAnalysis(
			GetUserCountForDashboardRequest getDetailsOfDashboardRequest) {

		logger.info("UserServiceImpl - Inside registrationInfoAnalysis method");

		Integer languageId = Optional.ofNullable(getDetailsOfDashboardRequest.getLanguageId()).orElse(1);

		ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(
				getDetailsOfDashboardRequest.getCommunityId(), languageId, 73L);

		// Initialize registration info list
		List<RegistrationInfoAnalysis> registrationInfoList = new ArrayList<>();
		// Fetch and sort user registration data
		Map<Integer, Map<Integer, Integer>> questionAnsCount = userServiecImplHelper.sortingResponses(
				userRegistrationInfoRepository.findByCommunityId(getDetailsOfDashboardRequest.getCommunityId()));

		// Process content data or fetch fallback questions from the service
		if (contentData != null && userServiecImplHelper.contentDataHasValidContentList(contentData)) {
			registrationInfoList.addAll(userServiecImplHelper.processContentData(contentData, questionAnsCount));
		} else {
			registrationInfoList.addAll(
					userServiecImplHelper.fetchQuestionsFromService(getDetailsOfDashboardRequest, questionAnsCount));
		}

		return registrationInfoList;
	}

	

	@Override
	public List<GetChatHistoryUsingUserIdResponse> getChatHistoryUsingUserId(
			GetChatHistoryUsingUserIdRequest getChatHistoryUsingUserIdRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getUserCountForDashboard method");
		/*
		 * try { if (userChatHistoryRepository
		 * .existsByMsgRecieverUserIdAndCommunityIdAndType(
		 * getChatHistoryUsingUserIdRequest.getMsgRecieverUserId(),
		 * getChatHistoryUsingUserIdRequest.getCommunityId(),
		 * getChatHistoryUsingUserIdRequest.getType())) { List<UserChatHistory>
		 * userChartHistoryList = userChatHistoryRepository
		 * .findByMsgRecieverUserIdAndCommunityIdAndType(
		 * getChatHistoryUsingUserIdRequest.getMsgRecieverUserId(),
		 * getChatHistoryUsingUserIdRequest.getCommunityId(),
		 * getChatHistoryUsingUserIdRequest.getType()); if (userChartHistoryList != null
		 * && userChartHistoryList.size() > 0) return
		 * ResponseUtils.getChatHistoryUsingUserIdResponse(userChartHistoryList.stream()
		 * .map(relation ->
		 * relation.getUserChatHistoryDTO()).collect(Collectors.toList())); } throw new
		 * NotFoundException(ErrorMessages.USER_NOT_FOUND); } catch (BaseException e) {
		 * logger.error(e); throw e;
		 * 
		 * } catch (Exception e) { logger.error(e); throw new InternalServerException();
		 * }
		 */
		return null;

	}

	@Override
	public AddChatHistoryUsingUserIdResponse addChatHistoryUsingUserId(
			AddChatHistoryUsingUserIdRequest addChatHistoryUsingUserIdRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside addChatHistoryUsingUserId method");

		/*
		 * try { if (!userChatHistoryRepository.
		 * existsByCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndType(
		 * addChatHistoryUsingUserIdRequest.getCommunityId(),
		 * addChatHistoryUsingUserIdRequest.getMsgSenderUserId(),
		 * addChatHistoryUsingUserIdRequest.getMsgRecieverUserId(),
		 * addChatHistoryUsingUserIdRequest.getType())) { if
		 * (addChatHistoryUsingUserIdRequest.getCommunityId() != null &&
		 * addChatHistoryUsingUserIdRequest.getMsgSenderUserId() != null &&
		 * addChatHistoryUsingUserIdRequest.getMsgRecieverUserId() != null &&
		 * addChatHistoryUsingUserIdRequest.getType() != null) {
		 * 
		 * UserChatHistory userChatHistory = new UserChatHistory(
		 * SequenceGenerator.generateSequence(UserChatHistory.SEQUENCE_NAME),
		 * addChatHistoryUsingUserIdRequest.getCommunityId(),
		 * addChatHistoryUsingUserIdRequest.getMsgSenderUserId(),
		 * addChatHistoryUsingUserIdRequest.getMsgRecieverUserId(),
		 * addChatHistoryUsingUserIdRequest.getNoOfMsgsSend(),
		 * addChatHistoryUsingUserIdRequest.getType(),new Date(),new Date());
		 * 
		 * userChatHistory = userChatHistoryRepository.save(userChatHistory);
		 * 
		 * return new AddChatHistoryUsingUserIdResponse(userChatHistory.getId(),
		 * userChatHistory.getCommunityId(), userChatHistory.getMsgSenderUserId(),
		 * userChatHistory.getMsgRecieverUserId(),
		 * userChatHistory.getNoOfMsgsSend(),userChatHistory.getType(),userChatHistory.
		 * getCreatedDate(),userChatHistory.getLastModifiedDate()); } throw new
		 * BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS); } else { if
		 * (addChatHistoryUsingUserIdRequest.getCommunityId() != null &&
		 * addChatHistoryUsingUserIdRequest.getMsgSenderUserId() != null &&
		 * addChatHistoryUsingUserIdRequest.getMsgRecieverUserId() != null &&
		 * addChatHistoryUsingUserIdRequest.getType() != null) {
		 * 
		 * UserChatHistory userChatHistory = userChatHistoryRepository
		 * .findByCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndType(
		 * addChatHistoryUsingUserIdRequest.getCommunityId(),
		 * addChatHistoryUsingUserIdRequest.getMsgSenderUserId(),
		 * addChatHistoryUsingUserIdRequest.getMsgRecieverUserId(),
		 * addChatHistoryUsingUserIdRequest.getType()); Integer countOfMsgs = 0; if
		 * (addChatHistoryUsingUserIdRequest.getNoOfMsgsSend() > 0) countOfMsgs =
		 * userChatHistory.getNoOfMsgsSend() +
		 * addChatHistoryUsingUserIdRequest.getNoOfMsgsSend();
		 * 
		 * userChatHistory = new UserChatHistory(userChatHistory.getId(),
		 * addChatHistoryUsingUserIdRequest.getCommunityId(),
		 * addChatHistoryUsingUserIdRequest.getMsgSenderUserId(),
		 * addChatHistoryUsingUserIdRequest.getMsgRecieverUserId(),
		 * countOfMsgs,addChatHistoryUsingUserIdRequest.getType(),
		 * userChatHistory.getCreatedDate(),new Date());
		 * 
		 * userChatHistory = userChatHistoryRepository.save(userChatHistory);
		 * 
		 * return new AddChatHistoryUsingUserIdResponse(userChatHistory.getId(),
		 * userChatHistory.getCommunityId(), userChatHistory.getMsgSenderUserId(),
		 * userChatHistory.getMsgRecieverUserId(),
		 * countOfMsgs,userChatHistory.getType(),userChatHistory.getCreatedDate(),
		 * userChatHistory.getLastModifiedDate()); } throw new
		 * BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS); } } catch
		 * (BaseException e) { logger.error(e); throw e;
		 * 
		 * } catch (Exception e) { logger.error(e); throw new InternalServerException();
		 * }
		 */
		return null;
	}

	@Override
	public UpdateChatHistoryUsingUserIdResponse updateChatHistoryUsingUserId(
			UpdateChatHistoryUsingUserIdRequest updateChatHistoryUsingUserIdRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside updateChatHistoryUsingUserId method");

		/*
		 * try {
		 * 
		 * if (Objects.nonNull(updateChatHistoryUsingUserIdRequest)) {
		 * 
		 * if (userChatHistoryRepository.
		 * existsByIdAndCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndType(
		 * updateChatHistoryUsingUserIdRequest.getId(),
		 * updateChatHistoryUsingUserIdRequest.getCommunityId(),
		 * updateChatHistoryUsingUserIdRequest.getMsgSenderUserId(),
		 * updateChatHistoryUsingUserIdRequest.getMsgRecieverUserId(),
		 * updateChatHistoryUsingUserIdRequest.getType())) {
		 * 
		 * UserChatHistory userChatHistory = userChatHistoryRepository
		 * .findByIdAndCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndType(
		 * updateChatHistoryUsingUserIdRequest.getId(),
		 * updateChatHistoryUsingUserIdRequest.getCommunityId(),
		 * updateChatHistoryUsingUserIdRequest.getMsgSenderUserId(),
		 * updateChatHistoryUsingUserIdRequest.getMsgRecieverUserId(),
		 * updateChatHistoryUsingUserIdRequest.getType());
		 * 
		 * userChatHistory.setNoOfMsgsSend(0);
		 * 
		 * userChatHistory = userChatHistoryRepository.save(userChatHistory);
		 * 
		 * return new UpdateChatHistoryUsingUserIdResponse(userChatHistory.getId(),
		 * userChatHistory.getCommunityId(), userChatHistory.getMsgSenderUserId(),
		 * userChatHistory.getMsgRecieverUserId(),
		 * userChatHistory.getNoOfMsgsSend(),userChatHistory.getType()); } throw new
		 * NotFoundException(ErrorMessages.USER_NOT_FOUND);
		 * 
		 * } throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		 * 
		 * } catch (BaseException e) { logger.error(e); throw e;
		 * 
		 * } catch (Exception e) { logger.error(e); throw new InternalServerException();
		 * }
		 */
		return null;
	}

	@Override
	public String forgotPassword(ForgotPasswordRequest forgotPasswordRequest, UserDTO userDTO) {

	    try {
	        if (Objects.isNull(forgotPasswordRequest)) {
	            throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	        }

	        if (!userRepository.existsByUserName(forgotPasswordRequest.getUserName())) {
	            throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
	        }

	        User user = userRepository.findByUserName(forgotPasswordRequest.getUserName());
	        String password = CommonUtils.generateRandomPassword(10);

	        // Reset password logic
	        resetUserPassword(user, password);
	        forgotPasswordRequest.setCommunityId(Arrays.asList(user.getCommunityId()));      // Send reset email
	        userServiecImplHelper.sendPasswordResetEmail(forgotPasswordRequest, user.getUserName(), password);

	        return AppMessages.MSG_FORGOT_PASSWORD_EMAIL_LINK;

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;

	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	
	private void resetUserPassword(User user, String password) {
	    if (user.getOldPasswordList() == null) {
	        user.setOldPasswordList(new LinkedList<>());
	    }
	    user.getOldPasswordList().add(MD5Utils.md5Hex(password));
	    user.setPassword(MD5Utils.md5Hex(password));
	    user.setFirstTimeLogin(Boolean.TRUE);
	    user.setLoginCount(0);
	    save(user);
	}
	


	@Override
	public String resetPassword(ResetPasswordRequest resetPasswordRequest, UserDTO userDTO) {
		try {
			if (Objects.isNull(resetPasswordRequest)) {
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			if (!userRepository.existsByUserNameAndCommunityId(resetPasswordRequest.getUserName(),
					resetPasswordRequest.getCommunityId())) {
				throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
			}

			User user = userRepository.findByUserNameAndCommunityId(resetPasswordRequest.getUserName(),
					resetPasswordRequest.getCommunityId());

			if (!userServiecImplHelper.isOldPasswordValid(user, resetPasswordRequest)) {
				throw new BadRequestException(ErrorMessages.PASSWORD_INCORRECT);
			}

			if (userServiecImplHelper.isNewPasswordUsedRecently(user, resetPasswordRequest.getNewPassword())) {
				throw new BadRequestException(ErrorMessages.PASSWORD_ALREADY_USED);
			}

			userServiecImplHelper.updateUserPassword(user, resetPasswordRequest);
			userServiecImplHelper.sendPasswordResetEmail(resetPasswordRequest, user);

			user.setFirstTimeLogin(Boolean.FALSE);
			user.setLoginCount(0);
			save(user);

			return AppMessages.MSG_PASSWORD_RESET;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	

	
	@Override
	public List<GetCountryListResponse> getCountryList(GetCountryListRequest getCountryListRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getCountryList method");
		try {

			List<User> userList = new ArrayList<User>();
			if (getCountryListRequest.getCommunityId() != null) {
				userList = userRepository.findByCommunityIdAndRoleTypeInAndIsActiveOrderByLocationDetails_CountryAsc(
						getCountryListRequest.getCommunityId(), getCountryListRequest.getRoleType(),
						getCountryListRequest.getIsactive());
			}

			if (Objects.nonNull(userList) && userList.size() > 0)
				return ResponseUtils.getCountryListResponse(
						userList.stream().map(relation -> relation.getUserDTO()).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.LIST_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public LoginResponse userLogin(LoginRequest loginRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside userLogin method");
		try {

			if (userRepository.existsByUserNameAndCommunityId(loginRequest.getUserName(),
					loginRequest.getCommunityId())) {

				User user = userRepository.findByUserNameAndCommunityId(loginRequest.getUserName(),
						loginRequest.getCommunityId());

				if (user.getPassword().equalsIgnoreCase(MD5Utils.md5Hex(loginRequest.getPassword()))) {
					MasterCommunityRole masterCommunityRole = communityRoleRepository.findById(user.getRoleId()).get();

					Community community = communityRepository.findById(user.getCommunityId()).get();

					return new LoginResponse(user.getCommunityId(), user.getId(), user.getUserName(),
							masterCommunityRole.getMasterRoleType(), masterCommunityRole.getId(),
							masterCommunityRole.getRoleName(), masterCommunityRole.getComponentList(),
							community.getName(), community.getEmail(), community.getCommunityLanguageLinking(),
							community.getLogo(), user.getFirstTimeLogin(), community.getIsTemplateConfigured(),
							user.getNearmeDetails() != null ? user.getNearmeDetails() : null,
									community.getCommunityMobileUrl(),masterCommunityRole.getLevelBased(),community.getEnableEscalation());

				}
				throw new NotFoundException(ErrorMessages.PASSWORD_INCORRECT);
			}

			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetAllIndicatorInfoByCommunityIdResponse getAllIndicatorInfoByCommunityId(
	        GetAllIndicatorInfoByCommunityIdRequest request, UserDTO userDTO) {

	    logger.info("UserServiceImpl - Inside getAllIndicatorInfoByCommunityId method");
	    try {
	        if (request.getCommunityId() == null) {
	            throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	        }

	        // Fetch required date ranges
	        Date lastWeekDate = userServiecImplHelper.getDateOffset(-7);
	        Date lastMonthDate = userServiecImplHelper.getDateOffset(-30);
	        Date currentDate = userServiecImplHelper.getDateOffset(0);

	        // Populate Response
	        GetAllIndicatorInfoByCommunityIdResponse response = new GetAllIndicatorInfoByCommunityIdResponse();
	        response.setUserIndicatorInfo(userServiecImplHelper.fetchUserIndicatorInfo(request, lastWeekDate, lastMonthDate, currentDate));
	        response.setContentDataIndicatorInfo(userServiecImplHelper.fetchContentDataIndicatorInfo(request));
	        response.setSurveyIndicatorInfo(userServiecImplHelper.fetchSurveyIndicatorInfo(request, lastWeekDate, lastMonthDate, currentDate));
	        response.setServiceIndicatorInfo(userServiecImplHelper.fetchServiceIndicatorInfo(request, lastWeekDate, lastMonthDate, currentDate));

	        return response;

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;

	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}
	
	
	@Override
	public GetFacilityListResponse getFacilityList(GetFacilityListRequest request, UserDTO userDTO) {
	    logger.info("UserServiceImpl - Inside getFacilityList method");

	    try {
	        GetFacilityListResponse response = new GetFacilityListResponse();

	        // Try fetching from ContentData
	        ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(
	                request.getCommunityId(),
	                request.getLanguageId() != null ? request.getLanguageId() : 1, 73L);

	        if (contentData != null && contentData.getContentList() != null) {
	            response.setFacilityNames(userServiecImplHelper.extractFacilitiesFromContentData(contentData));
	        } else {
	            // Fallback to fetching from Registration Questions
	            response.setFacilityNames(userServiecImplHelper.fetchFacilitiesFromRegistration(request));
	        }

	        return response;

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;

	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	@Override
	public AddApplicantForBroadcastMessageResponse addApplicantForBroadcastMessage(
			AddApplicantForBroadcastMessageRequest addApplicantForBroadcastMessageRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside addApplicantForBroadcastMessage method");
		try {
			if (addApplicantForBroadcastMessageRequest.getCommunityId() != null
					&& addApplicantForBroadcastMessageRequest.getUserId() != 0L
					&& addApplicantForBroadcastMessageRequest.getBroadCastMessage() != null
					&& addApplicantForBroadcastMessageRequest.getApplicantsList() != null) {

				ApplicantBroadCastMessages applicantBroadCastMessages = new ApplicantBroadCastMessages(
						SequenceGenerator.generateSequence(ApplicantBroadCastMessages.SEQUENCE_NAME),
						addApplicantForBroadcastMessageRequest.getCommunityId(),
						addApplicantForBroadcastMessageRequest.getUserId(),
						addApplicantForBroadcastMessageRequest.getBroadCastMessage(),
						addApplicantForBroadcastMessageRequest.getApplicantsList(),
						addApplicantForBroadcastMessageRequest.getSocialType(), new Date(), new Date());

				applicantBroadCastMessagesRepository.save(applicantBroadCastMessages);

				return new AddApplicantForBroadcastMessageResponse(applicantBroadCastMessages.getId(),
						applicantBroadCastMessages.getCommunityId(), applicantBroadCastMessages.getUserId(),
						applicantBroadCastMessages.getBroadcastMessage(),
						applicantBroadCastMessages.getApplicantList());

			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetBroadcastMessagesByCommunityIdAndUserIdResponse> getBroadcastMessagesByCommunityIdAndUserId(
			GetBroadcastMessagesByCommunityIdAndUserIdRequest request, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getBroadcastMessagesByCommunityIdAndUserId method");

		try {
			if (request.getCommunityId() == null) {
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			List<ApplicantBroadCastMessages> broadcastMessages = applicantBroadCastMessagesRepository
					.findByCommunityId(request.getCommunityId());

			if (broadcastMessages.isEmpty()) {
				throw new NotFoundException(ErrorMessages.NO_BROADCAST_MESSAGES_FOUND);
			}

			// Stream processing for better readability and performance
			return broadcastMessages.stream()
					.flatMap(message -> message.getApplicantList().stream()
							.filter(user -> userServiecImplHelper.isMatchingUser(user, request))
							.map(user -> userServiecImplHelper.buildBroadcastResponse(message, user, request)))
					.collect(Collectors.toList());

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addUserForCommunity(AddUserForCommunityRequest request, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside addUserForCommunity method");

		try {
			if (userRepository.existsByUserName(request.getUserName())) {
				throw new BadRequestException(ErrorMessages.USER_ALREADY_FOUND);
			}

			// Validate and fetch required data
			MasterCommunityRole communityRole = userServiecImplHelper.fetchCommunityRole(request);
			String generatedPassword = CommonUtils.generateRandomPassword(10);
			LinkedList<String> passwordList = userServiecImplHelper.preparePasswordList(generatedPassword);

			// Create the user
			User user = userServiecImplHelper.createUser(request, communityRole, passwordList, generatedPassword);
			processTwoFactorAuthentication(user, request);
			userServiecImplHelper.setOptionalDetails(user, request);
			user = save(user);

			// Handle registration info and linking
			userServiecImplHelper.handleRegistrationInfo(request, user);

			// Send email based on request and community
			userServiecImplHelper.sendRegistrationEmail(request, generatedPassword);

			return DashboardMessages.MSG_ADD_USER_FOR_COMMUNITY;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}



	

	private void processTwoFactorAuthentication(User user, AddUserForCommunityRequest request) {
		Optional<Community> community = communityRepository.findById(user.getCommunityId());
		if (community.isPresent() && community.get().getEnableTwofactorAuthentcation()) {
			String pin = generateTwoFactorPin();
			user.setLoginPinDate(LocalDate.now());
			user.setFirstTimeLogin(Boolean.TRUE);
			user.setMobilePin(MD5Utils.md5Hex(pin));
			save(user);

			sendTwoFactorAuthenticationEmail(user.getUserName(), pin);
		}
	}

	private String generateTwoFactorPin() {
		return String.format("%04d", new Random().nextInt(10000));
	}

	private void sendTwoFactorAuthenticationEmail(String userName, String pin) {
		String body = pinMailBody.replace("{0}", userName).replace("{1}", pin) + mailFooter;
		MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, userName, null, pinMailSubject, body);
		try {
			sendgridMailUtility.sendEmail(mailUtilityDTO);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	
	
	
	

	@Override
	public String updateUserRole(UpdateUserRoleRequest updateUserRoleRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside updateUserRole method");

		try {
			// Check if the user exists
			if (!userRepository.existsByIdAndCommunityId(updateUserRoleRequest.getUserId(),
					updateUserRoleRequest.getCommunityId())) {
				throw new BadRequestException(ErrorMessages.USER_ALREADY_FOUND);
			}

			User user = userRepository.findByIdAndCommunityId(updateUserRoleRequest.getUserId(),
					updateUserRoleRequest.getCommunityId());

			// Update the user's role
			userServiecImplHelper.updateUserRole(user, updateUserRoleRequest);

			// Update communication details
			userServiecImplHelper.updateCommunicationDetails(user, updateUserRoleRequest);

			// Update profile
			userServiecImplHelper.updateProfile(user, updateUserRoleRequest);

			// Update location details
			userServiecImplHelper.updateLocationDetails(user, updateUserRoleRequest);

			// Update social channel details
			userServiecImplHelper.updateSocialChannelDetails(user, updateUserRoleRequest);

			// Update network details
			userServiecImplHelper.updateNetworkDetails(user, updateUserRoleRequest);

			// Save the updated user
			user = save(user);

			return AppMessages.MS_USER_ROLE_UPDATE;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	

	
	
	@Override
	public String inactiveUser(InactiveUserRequest inactiveUserRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside inactiveUser method");

		try {
			if (!userRepository.existsByIdAndCommunityId(inactiveUserRequest.getUserId(),
					inactiveUserRequest.getCommunityId())) {
				throw new BadRequestException(ErrorMessages.USER_ALREADY_FOUND);
			}

			User user = userRepository.findByIdAndCommunityId(inactiveUserRequest.getUserId(),
					inactiveUserRequest.getCommunityId());
			updateUserStatus(user, inactiveUserRequest);

			userServiecImplHelper.updateContentLikes(inactiveUserRequest);
			userServiecImplHelper.updateUserRegistrationInfo(inactiveUserRequest);
			userServiecImplHelper.updateCaseSetForService(inactiveUserRequest);
			userServiecImplHelper.updateContentComments(inactiveUserRequest);
			userServiecImplHelper.updateCaseSetSurveys(inactiveUserRequest);
			userServiecImplHelper.updateUserServiceIndicator(inactiveUserRequest);
			userServiecImplHelper.updateUserAggregatedData(inactiveUserRequest);

			return inactiveUserRequest.getIsactive() ? AppMessages.USER_ACTIVATION : AppMessages.USER_DEACTIVATION;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void updateUserStatus(User user, InactiveUserRequest request) {
		user.setIsActive(request.getIsactive());
		user.setLoginCount(0);

		if (Boolean.TRUE.equals(request.getDeleteAccountFlag())) {
			user.setDeleteAccountFlag(request.getDeleteAccountFlag());
		}

		save(user);
	}
	
	@Override
	public String bulkUserRegistration(BulkApplicantRegistrationRequest bulkApplicantRegistrationRequest,
			UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside bulkUserRegistration method");

		try {
			if (communityRepository.existsById(bulkApplicantRegistrationRequest.getCommunityId())) {

				for (BulkRegistrationData bulkRegistrationData : bulkApplicantRegistrationRequest
						.getRegistrationData()) {

					AddApplicantResponse addApplicantResponse = addBulkApplicant(bulkRegistrationData.getJson_(),
							userDTO);

					MigratedApplicantDetails migratedApplicantDetails = new MigratedApplicantDetails(
							SequenceGenerator.generateSequence(MigratedApplicantDetails.SEQUENCE_NAME),
							bulkRegistrationData.getId(), bulkRegistrationData.getJson_(),
							addApplicantResponse.getUserId(), bulkApplicantRegistrationRequest.getCommunityId());

					migratedApplicantDetailsRepository.save(migratedApplicantDetails);

				}
				return DashboardMessages.MSG_ADD_USER_FOR_COMMUNITY;
			}
			throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetCommunityListForUserResponse> getCommunityListForUser(
			GetCommunityListForUserRequest getCommunityListForUserRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getCommunityListForUser method");
		try {
			if (getCommunityListForUserRequest.getUserName() != null
					&& !getCommunityListForUserRequest.getUserName().isEmpty()) {
				List<Community> listOfCommunityForUser = communityRepository
						.findByEmail(getCommunityListForUserRequest.getUserName());

				if (Objects.nonNull(listOfCommunityForUser) && listOfCommunityForUser.size() > 0)
					return ResponseUtils.getCommunityListForUser(listOfCommunityForUser.stream()
							.map(relation -> relation.getCommunityDTO()).collect(Collectors.toList()));
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updatefcmIdForUser(UpdatefcmIdForUserRequest updatefcmIdForUserRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside updatefcmIdForUser method");

		try {

			if (userRepository.existsByIdAndCommunityId(updatefcmIdForUserRequest.getUserId(),
					updatefcmIdForUserRequest.getCommunityId())) {

				User user = userRepository.findById(updatefcmIdForUserRequest.getUserId()).get();

				CommunicationDetails communicationDetails = new CommunicationDetails();
				if (user.getCommunicationDetails() != null) {
					communicationDetails = user.getCommunicationDetails();
					communicationDetails.setFcmId(updatefcmIdForUserRequest.getFcmId());
				} else {
					communicationDetails.setFcmId(updatefcmIdForUserRequest.getFcmId());
				}

				user.setCommunicationDetails(communicationDetails);
				save(user);

				return DashboardMessages.MSG_USER_FCMID_UPDATED;
			}
			throw new BadRequestException(ErrorMessages.USER_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetUsersByCommunityIdResponse> getUsersByCommunityId(
			@Valid GetUsersByCommunityIdRequest getUsersByCommunityIdRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getUsersByCommunityId method");

		try {

			List<User> userList = new ArrayList<User>();
			Map<Long, Boolean> isDistrictFlag = new HashMap<>();
			// List<UserChatHistory> userChatData = new ArrayList<UserChatHistory>();
			// List<Long> userOrderList = new ArrayList<Long>();
			// List<User> orderedUserList = new ArrayList<User>();
			// Pageable pageable =
			// PageRequest.of(getUsersByCommunityIdRequest.getLimitFrom(),
			// getUsersByCommunityIdRequest.getLimitTo());

			/*
			 * if (getUsersByCommunityIdRequest.getGender() != null) userList =
			 * userRepository.
			 * findByCommunityIdAndRoleTypeInAndProfile_GenderInAndIsActiveTrueOrderByLastModifiedDateDesc(
			 * getUsersByCommunityIdRequest.getCommunityId(),
			 * getUsersByCommunityIdRequest.getRoleType(),
			 * getUsersByCommunityIdRequest.getGender()); else if
			 * (Objects.nonNull(getUsersByCommunityIdRequest.getSearchUserId())) userList =
			 * userRepository.
			 * findByCommunityIdAndRoleTypeInAndIdAndIsActiveTrueOrderByLastModifiedDateDesc(
			 * getUsersByCommunityIdRequest.getCommunityId(),
			 * getUsersByCommunityIdRequest.getRoleType(),
			 * getUsersByCommunityIdRequest.getSearchUserId()); else if
			 * (getUsersByCommunityIdRequest.getRoleType() == null) userList =
			 * userRepository .findByCommunityIdAndIsActiveTrueOrderByLastModifiedDateDesc(
			 * getUsersByCommunityIdRequest.getCommunityId()); else userList =
			 * userRepository.
			 * findByCommunityIdAndRoleTypeInAndIsActiveTrueOrderByLastModifiedDateDesc(
			 * getUsersByCommunityIdRequest.getCommunityId(),
			 * getUsersByCommunityIdRequest.getRoleType());
			 */
			Query query = new Query();
			if (getUsersByCommunityIdRequest.getIsRHCDistrictFlag()
					&& getUsersByCommunityIdRequest.getIsDistrictFlag()) {
				query.addCriteria(Criteria.where("communityId").is(getUsersByCommunityIdRequest.getCommunityId()))
						.addCriteria(Criteria.where("roleSpecificFilters.registrationInfoFilter")
								.elemMatch(Criteria.where("additionalParam.dependentquestionid")
										.is(getUsersByCommunityIdRequest.getDistrictUserQuestionId()).and("option")
										.in(getUsersByCommunityIdRequest.getDistrictUserResponse())));
				query.fields().include("roleId").include("roleSpecificFilters.registrationInfoFilter");

				RoleSpecificContent districtRoleSpecficContent = mongoTemplate.findOne(query,
						RoleSpecificContent.class);
				List<Long> roleIds = new ArrayList<>();

				districtCheck(roleIds, isDistrictFlag, districtRoleSpecficContent);
				query = new Query();
				query.addCriteria(Criteria.where("communityId").is(getUsersByCommunityIdRequest.getCommunityId()))
						.addCriteria(Criteria.where("roleSpecificFilters.registrationInfoFilter")
								.elemMatch(Criteria.where("additionalParam.dependentquestionid")
										.is(getUsersByCommunityIdRequest.getRhcDistrictUserQuestionId()).and("option")
										.in(getUsersByCommunityIdRequest.getRhcDistrictUserResponse())));
				query.fields().include("roleId").include("roleSpecificFilters.registrationInfoFilter");
				RoleSpecificContent rhcRoleSpecficContent = mongoTemplate.findOne(query, RoleSpecificContent.class);
				districtCheck(roleIds, isDistrictFlag, rhcRoleSpecficContent);

				query = new Query(Criteria.where("communityId").is(getUsersByCommunityIdRequest.getCommunityId()))
						.addCriteria(Criteria.where("roleId").in(roleIds));

			} else {
				Criteria criteria = new Criteria();
				List<Criteria> allCriteria = new ArrayList<>();
				allCriteria.add(Criteria.where("communityId").is(getUsersByCommunityIdRequest.getCommunityId()));
				allCriteria.add(Criteria.where("roleType").in(getUsersByCommunityIdRequest.getRoleType()));
				if (getUsersByCommunityIdRequest.getGender() != null) {
					allCriteria.add(Criteria.where("profile.gender").in(getUsersByCommunityIdRequest.getGender()));
				}
				if (Objects.nonNull(getUsersByCommunityIdRequest.getSearchUserId())) {
					allCriteria.add(Criteria.where("_id").is(getUsersByCommunityIdRequest.getSearchUserId()));
				}
				criteria.andOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
				query.addCriteria(criteria).with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"));
				if (null != getUsersByCommunityIdRequest.getLimitFrom()
						&& null != getUsersByCommunityIdRequest.getLimitTo()) {
					query.skip(getUsersByCommunityIdRequest.getLimitFrom());
					query.limit(getUsersByCommunityIdRequest.getLimitTo() - getUsersByCommunityIdRequest.getLimitFrom()
							+ 1);
				}
			}
			userList = mongoTemplate.find(query, User.class);
			logger.info("User List Size :  ", +userList.size());

			/*
			 * List<UserChatHistory> userChartHistoryList = userChatHistoryRepository
			 * .findByCommunityIdAndMsgRecieverUserIdAndTypeOrderByLastModifiedDateDesc(
			 * getUsersByCommunityIdRequest.getCommunityId(),
			 * getUsersByCommunityIdRequest.getUserId(),getUsersByCommunityIdRequest.
			 * getChatType()); userChatData.addAll(userChartHistoryList);
			 * 
			 * 
			 * ///// if data is present in user chat history collection if
			 * (userChartHistoryList != null && userChartHistoryList.size() > 0) { if
			 * (getUsersByCommunityIdRequest.getLimitFrom() != null &&
			 * getUsersByCommunityIdRequest.getLimitTo() != null) { if
			 * (getUsersByCommunityIdRequest.getLimitTo() > userList.size() ||
			 * getUsersByCommunityIdRequest.getLimitTo() == userList.size()) { for (int i =
			 * getUsersByCommunityIdRequest.getLimitFrom(); i < userList.size(); i++) { if
			 * (!userList.get(i).getId().equals(getUsersByCommunityIdRequest.getUserId())) {
			 * user = userList.get(i); for (int j = 0; j < userChartHistoryList.size(); j++)
			 * { if
			 * (userChartHistoryList.get(j).getMsgSenderUserId().equals(userList.get(i).
			 * getId()) && (Objects.nonNull(userChartHistoryList.get(j).getType())) &&
			 * userChartHistoryList.get(j).getType().equalsIgnoreCase(
			 * getUsersByCommunityIdRequest.getChatType())) {
			 * user.setCountOfMsgs(userChartHistoryList.get(j).getNoOfMsgsSend());
			 * userChartHistoryList.remove(j); break; } else { user.setCountOfMsgs(0); } }
			 * 
			 * userListByLimit.add(user); }
			 * 
			 * } } else { for (int i = getUsersByCommunityIdRequest.getLimitFrom(); i <
			 * getUsersByCommunityIdRequest .getLimitTo(); i++) { if
			 * (!userList.get(i).getId().equals(getUsersByCommunityIdRequest.getUserId())) {
			 * user = userList.get(i); for (int j = 0; j < userChartHistoryList.size(); j++)
			 * { if
			 * (userChartHistoryList.get(j).getMsgSenderUserId().equals(userList.get(i).
			 * getId()) && (Objects.nonNull(userChartHistoryList.get(j).getType())) &&
			 * userChartHistoryList.get(j).getType().equalsIgnoreCase(
			 * getUsersByCommunityIdRequest.getChatType())) {
			 * user.setCountOfMsgs(userChartHistoryList.get(j).getNoOfMsgsSend());
			 * userChartHistoryList.remove(j); break; } else { user.setCountOfMsgs(0); } }
			 * userListByLimit.add(user); } } }
			 * 
			 * } else { for (int i = 0; i < userList.size(); i++) { if
			 * (!userList.get(i).getId().equals(getUsersByCommunityIdRequest.getUserId())) {
			 * user = userList.get(i); for (int j = 0; j < userChartHistoryList.size(); j++)
			 * { if
			 * (userChartHistoryList.get(j).getMsgSenderUserId().equals(userList.get(i).
			 * getId()) && (Objects.nonNull(userChartHistoryList.get(j).getType())) &&
			 * userChartHistoryList.get(j).getType().equalsIgnoreCase(
			 * getUsersByCommunityIdRequest.getChatType())) {
			 * user.setCountOfMsgs(userChartHistoryList.get(j).getNoOfMsgsSend());
			 * userChartHistoryList.remove(j); break; } else { user.setCountOfMsgs(0); }
			 * 
			 * } userListByLimit.add(user); } } } } ///// if data is not present in user
			 * chat history collection else if (getUsersByCommunityIdRequest.getLimitFrom()
			 * != null && getUsersByCommunityIdRequest.getLimitTo() != null) { if
			 * (getUsersByCommunityIdRequest.getLimitTo() > userList.size() ||
			 * getUsersByCommunityIdRequest.getLimitTo() == userList.size()) { for (int i =
			 * getUsersByCommunityIdRequest.getLimitFrom(); i < userList.size(); i++) { if
			 * (!userList.get(i).getId().equals(getUsersByCommunityIdRequest.getUserId())) {
			 * user = userList.get(i); for (int j = 0; j < userChartHistoryList.size(); j++)
			 * { if
			 * (userChartHistoryList.get(j).getMsgSenderUserId().equals(userList.get(i).
			 * getId()) && (Objects.nonNull(userChartHistoryList.get(j).getType())) &&
			 * userChartHistoryList.get(j).getType().equalsIgnoreCase(
			 * getUsersByCommunityIdRequest.getChatType())) {
			 * user.setCountOfMsgs(userChartHistoryList.get(j).getNoOfMsgsSend());
			 * userChartHistoryList.remove(j); break; } else { user.setCountOfMsgs(0); } }
			 * 
			 * userListByLimit.add(user); }
			 * 
			 * } } else { for (int i = getUsersByCommunityIdRequest.getLimitFrom(); i <
			 * getUsersByCommunityIdRequest .getLimitTo(); i++) { if
			 * (!userList.get(i).getId().equals(getUsersByCommunityIdRequest.getUserId())) {
			 * user = userList.get(i); for (int j = 0; j < userChartHistoryList.size(); j++)
			 * { if
			 * (userChartHistoryList.get(j).getMsgSenderUserId().equals(userList.get(i).
			 * getId()) && (Objects.nonNull(userChartHistoryList.get(j).getType())) &&
			 * userChartHistoryList.get(j).getType().equalsIgnoreCase(
			 * getUsersByCommunityIdRequest.getChatType())) {
			 * user.setCountOfMsgs(userChartHistoryList.get(j).getNoOfMsgsSend());
			 * userChartHistoryList.remove(j); break; } else { user.setCountOfMsgs(0); }
			 * 
			 * }
			 * 
			 * userListByLimit.add(user); } } } } else { userListByLimit.addAll(userList); }
			 * 
			 * // lastest user has to shown as per chat timing
			 * 
			 * if(Objects.nonNull(userListByLimit) && userListByLimit.size() > 0) {
			 * Set<Long> uniqueUserChatHistoryCollectionIds = new LinkedHashSet<>();
			 * List<Long> userChatHistoryCollectionIds = new ArrayList<Long>();
			 * for(UserChatHistory userChatHistoryIds : userChatData) {
			 * uniqueUserChatHistoryCollectionIds.add(userChatHistoryIds.getMsgSenderUserId(
			 * )); } Iterator<Long> uniqueUserChatHistoryCollectionIdsIterator =
			 * uniqueUserChatHistoryCollectionIds.iterator();
			 * while(uniqueUserChatHistoryCollectionIdsIterator.hasNext())
			 * userChatHistoryCollectionIds.add(uniqueUserChatHistoryCollectionIdsIterator.
			 * next());
			 * 
			 * 
			 * List<Long> userCollectionIds = new ArrayList<Long>(); for(User userIds :
			 * userList) {
			 * if(!userIds.getId().equals(getUsersByCommunityIdRequest.getUserId()))
			 * userCollectionIds.add(userIds.getId()); }
			 * userChatHistoryCollectionIds.retainAll(userCollectionIds);
			 * userOrderList.addAll(userChatHistoryCollectionIds);
			 * 
			 * userCollectionIds.removeAll(userChatHistoryCollectionIds);
			 * userOrderList.addAll(userCollectionIds);
			 * 
			 * List <Long> userChatList = new ArrayList<Long>();
			 * if(getUsersByCommunityIdRequest.getLimitTo()!=null &&
			 * getUsersByCommunityIdRequest.getLimitFrom()!=null) {
			 * if(getUsersByCommunityIdRequest.getLimitTo()>userOrderList.size())
			 * userChatList =
			 * userOrderList.subList(getUsersByCommunityIdRequest.getLimitFrom(),
			 * getUsersByCommunityIdRequest.getLimitTo()-(getUsersByCommunityIdRequest.
			 * getLimitTo()-userOrderList.size())); else userChatList =
			 * userOrderList.subList(getUsersByCommunityIdRequest.getLimitFrom(),
			 * getUsersByCommunityIdRequest.getLimitTo()); }
			 * //userOrderList.subList(getUsersByCommunityIdRequest.getLimitFrom(),
			 * getUsersByCommunityIdRequest.getLimitTo()); if(userChatList.size()>0) {
			 * for(int b=0;b<userChatList.size();b++) { User identifyChatUserData =
			 * userRepository.findById(userChatList.get(b).longValue()).get();
			 * for(UserChatHistory userChat : userChatData) {
			 * if(userChat.getMsgSenderUserId().equals(identifyChatUserData.getId())) {
			 * identifyChatUserData.setCountOfMsgs(userChat.getNoOfMsgsSend()); break; } }
			 * orderedUserList.add(identifyChatUserData); } } else
			 * if(userOrderList.size()>0) for(int b=0;b<userOrderList.size();b++) { User
			 * identifyChatUserData =
			 * userRepository.findById(userOrderList.get(b).longValue()).get();
			 * for(UserChatHistory userChat : userChatData) {
			 * if(userChat.getMsgSenderUserId().equals(identifyChatUserData.getId())) {
			 * identifyChatUserData.setCountOfMsgs(userChat.getNoOfMsgsSend()); break; } }
			 * orderedUserList.add(identifyChatUserData); } }
			 * 
			 * 
			 * userListByLimit = new ArrayList<>(); userListByLimit.addAll(orderedUserList);
			 */

			/*
			 * if(getUsersByCommunityIdRequest.getLimitTo()!=null &&
			 * getUsersByCommunityIdRequest.getLimitFrom()!=null) {
			 * if(getUsersByCommunityIdRequest.getLimitTo()>userList.size()) userList =
			 * userList.subList(getUsersByCommunityIdRequest.getLimitFrom(),
			 * getUsersByCommunityIdRequest.getLimitTo()-(getUsersByCommunityIdRequest.
			 * getLimitTo()-userList.size())); else userList =
			 * userList.subList(getUsersByCommunityIdRequest.getLimitFrom(),
			 * getUsersByCommunityIdRequest.getLimitTo()); }
			 */

			if (Objects.nonNull(userList) && userList.size() > 0)
				return ResponseUtils.getUsersByCommunityIdRequest(
						userList.stream().map(relation -> relation.getUserDTO()).collect(Collectors.toList()),
						isDistrictFlag);

			throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void districtCheck(List<Long> roleIds, Map<Long, Boolean> isDistrictFlag,
			RoleSpecificContent rhcRoleSpecficContent) {
		if (null != rhcRoleSpecficContent) {
			roleIds.add(rhcRoleSpecficContent.getRoleId());

			for (RegistrationInfoFilter filters : rhcRoleSpecficContent.getRoleSpecificFilters()
					.getRegistrationInfoFilter())

			{
				if (filters.getAdditionalParam().get("dependentquestionid") == (long) filters.getQuestionId()) {
					isDistrictFlag.put(rhcRoleSpecficContent.getRoleId(), Boolean.TRUE);

				} else {
					isDistrictFlag.put(rhcRoleSpecficContent.getRoleId(), Boolean.FALSE);
				}
				break;
			}
		}
	}

	@Override
	public String deleteUser(DeleteUserRequest deleteUserRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside deleteUser method");

		try {

			if (userRepository.existsByIdAndCommunityId(deleteUserRequest.getUserId(),
					deleteUserRequest.getCommunityId())) {

				User user = userRepository.findByIdAndCommunityId(deleteUserRequest.getUserId(),
						deleteUserRequest.getCommunityId());

				user.setIsActive(Boolean.FALSE);

				save(user);

				serviceAndSurveyInactivation(deleteUserRequest);

				cmsDataInactivation(deleteUserRequest);

				return DashboardMessages.USER_DELETION;

			}
			throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void serviceAndSurveyInactivation(DeleteUserRequest deleteUserRequest) {

		List<CaseSetForService> caseServiceList = caseSetServiceRepository
				.findByCommunityIdAndUserId(deleteUserRequest.getCommunityId(), deleteUserRequest.getUserId());

		List<CaseSetForService> tempServiceList = new ArrayList<CaseSetForService>();
		for (CaseSetForService caseSetForService : caseServiceList) {
			caseSetForService.setIsActive(Boolean.FALSE);
			tempServiceList.add(caseSetForService);
		}
		caseSetServiceImpl.saveAll(tempServiceList);

		List<CaseSetSurvey> caseSetSurveyList = caseSetSurveyRepository
				.findByCommunityIdAndUserId(deleteUserRequest.getCommunityId(), deleteUserRequest.getUserId());
		List<CaseSetSurvey> tempSurveyList = new ArrayList<CaseSetSurvey>();

		for (CaseSetSurvey CaseSetSurvey : caseSetSurveyList) {
			CaseSetSurvey.setIsActive(Boolean.FALSE);
			tempSurveyList.add(CaseSetSurvey);
		}
		caseSetSurveyRepository.saveAll(tempSurveyList);

		List<AnalyticCaseSetServiceQuestionAnswers> analyticQuestionList = analyticCaseSetServiceQuestionAnswersRepository
				.findByCommunityIdAndUserId(deleteUserRequest.getCommunityId(), deleteUserRequest.getUserId());

		List<AnalyticCaseSetServiceQuestionAnswers> tempList = new ArrayList<AnalyticCaseSetServiceQuestionAnswers>();

		for (AnalyticCaseSetServiceQuestionAnswers analyticCaseSetServiceQuestionAnswers : analyticQuestionList) {
			analyticCaseSetServiceQuestionAnswers.setIsActive(Boolean.FALSE);
			tempList.add(analyticCaseSetServiceQuestionAnswers);
		}
		analyticCaseSetServiceQuestionAnswersRepository.saveAll(tempList);
	}

	private void cmsDataInactivation(DeleteUserRequest deleteUserRequest) {
		List<ContentComments> contentCommentList = contentCommentRepository
				.findByCommunityIdAndUserId(deleteUserRequest.getCommunityId(), deleteUserRequest.getUserId());

		List<ContentComments> tempCommentList = new ArrayList<ContentComments>();

		for (ContentComments contentComments : contentCommentList) {
			contentComments.setIsactive(Boolean.FALSE);
			tempCommentList.add(contentComments);
		}
		contentCommentRepository.saveAll(tempCommentList);

		List<ContentLikes> contentLikeList = contentLikesRepository
				.findByCommunityIdAndUserId(deleteUserRequest.getCommunityId(), deleteUserRequest.getUserId());
		List<ContentLikes> tempLikeList = new ArrayList<ContentLikes>();

		for (ContentLikes contentLikes : contentLikeList) {
			tempLikeList.add(contentLikes);
		}

		contentLikesRepository.deleteAll(tempLikeList);
	}



	private static boolean isNumber(String s) {
		for (int i = 0; i < s.length(); i++)
			if (Character.isDigit(s.charAt(i)) == false)
				return false;

		return true;
	}

	@Override
	public GetCalenderRemaindersForUserResponse getCalenderRemaindersForUser(
			@Valid GetCalenderRemaindersForUserRequest getCalenderRemaindersForUserRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getCalenderRemaindersForUser method");
		try {
			if (getCalenderRemaindersForUserRequest.getCommunityId() != null) {

				UserCalenderRemainder userCalenderRemainder = userCalenderRemainderRepostiory
						.findByCommunityId(getCalenderRemaindersForUserRequest.getCommunityId());

				if (userCalenderRemainder != null) {
					return new GetCalenderRemaindersForUserResponse(userCalenderRemainder.getId(),
							userCalenderRemainder.getCommunityId(), userCalenderRemainder.getRemainderType(),
							userCalenderRemainder.getRemainderOption(),
							userCalenderRemainder.getRemainderOptionResponse(), userCalenderRemainder.getRemainderFor(),
							userCalenderRemainder.getRemainderIcon(), userCalenderRemainder.getRemainderColor(),
							userCalenderRemainder.getCalenderQuestionRegistrationInfo(),
							userCalenderRemainder.getUserCalenderRemainderInfoList());
				}
				throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public AddCalenderRemainderForUserResponse addCalenderRemainderForUser(
			AddCalenderRemainderForUserRequest addCalenderRemainderForUserRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside addCalenderRemainderForUser method");
		try {
			if (!userCalenderRemainderRepostiory
					.existsByCommunityId(addCalenderRemainderForUserRequest.getCommunityId())) {
				if (addCalenderRemainderForUserRequest.getCommunityId() != null) {

					UserCalenderRemainder userCalenderRemainder = new UserCalenderRemainder(
							SequenceGenerator.generateSequence(UserCalenderRemainder.SEQUENCE_NAME),
							addCalenderRemainderForUserRequest.getCommunityId(),
							addCalenderRemainderForUserRequest.getRemainderType(),
							addCalenderRemainderForUserRequest.getRemainderOption(),
							addCalenderRemainderForUserRequest.getRemainderOptionResponse(),
							addCalenderRemainderForUserRequest.getRemainderFor(),
							addCalenderRemainderForUserRequest.getRemainderIcon(),
							addCalenderRemainderForUserRequest.getRemainderColor(),
							addCalenderRemainderForUserRequest.getCalenderQuestionRegistrationInfo(),
							addCalenderRemainderForUserRequest.getUserCalenderRemainderInfoList());

					userCalenderRemainder = userCalenderRemainderRepostiory.save(userCalenderRemainder);

					return new AddCalenderRemainderForUserResponse(userCalenderRemainder.getId(),
							userCalenderRemainder.getCommunityId(), userCalenderRemainder.getRemainderType(),
							userCalenderRemainder.getRemainderOption(),
							userCalenderRemainder.getRemainderOptionResponse(), userCalenderRemainder.getRemainderFor(),
							userCalenderRemainder.getRemainderIcon(), userCalenderRemainder.getRemainderColor(),
							userCalenderRemainder.getCalenderQuestionRegistrationInfo(),
							userCalenderRemainder.getUserCalenderRemainderInfoList());

				}
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}
			throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public UpdateCalenderRemainderForUserResponse updateCalenderRemainderForUser(
	        UpdateCalenderRemainderForUserRequest request, UserDTO userDTO) {

	    logger.info("UserServiceImpl - Inside updateCalenderRemainderForUser method");

	    try {
	    	userServiecImplHelper.validateUpdateRequest(request);

	    	 UserCalenderRemainder userCalenderRemainder = userCalenderRemainderRepostiory
	                 .findByIdAndCommunityId(request.getId(), request.getCommunityId());

	         if (userCalenderRemainder == null) {
	             throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
	         }

	        // Update the entity fields
	        userCalenderRemainder.setRemainderType(userServiecImplHelper.getUpdatedValue(request.getRemainderType(), userCalenderRemainder.getRemainderType()));
	        userCalenderRemainder.setRemainderOption(userServiecImplHelper.getUpdatedValue(request.getRemainderOption(), userCalenderRemainder.getRemainderOption()));
	        userCalenderRemainder.setRemainderOptionResponse(userServiecImplHelper.getUpdatedValue(request.getRemainderOptionResponse(), userCalenderRemainder.getRemainderOptionResponse()));
	        userCalenderRemainder.setRemainderFor(userServiecImplHelper.getUpdatedValue(request.getRemainderFor(), userCalenderRemainder.getRemainderFor()));
	        userCalenderRemainder.setRemainderIcon(userServiecImplHelper.getUpdatedValue(request.getRemainderIcon(), userCalenderRemainder.getRemainderIcon()));
	        userCalenderRemainder.setRemainderColor(userServiecImplHelper.getUpdatedValue(request.getRemainderColor(), userCalenderRemainder.getRemainderColor()));
	        userCalenderRemainder.setCalenderQuestionRegistrationInfo(userServiecImplHelper.getUpdatedValue(request.getCalenderQuestionRegistrationInfo(), userCalenderRemainder.getCalenderQuestionRegistrationInfo()));
	        userCalenderRemainder.setUserCalenderRemainderInfoList(userServiecImplHelper.getUpdatedValue(request.getUserCalenderRemainderInfoList(), userCalenderRemainder.getUserCalenderRemainderInfoList()));

	        userCalenderRemainder = userCalenderRemainderRepostiory.save(userCalenderRemainder);

	        return new UpdateCalenderRemainderForUserResponse(
	                userCalenderRemainder.getId(),
	                userCalenderRemainder.getCommunityId(),
	                userCalenderRemainder.getRemainderType(),
	                userCalenderRemainder.getRemainderOption(),
	                userCalenderRemainder.getRemainderOptionResponse(),
	                userCalenderRemainder.getRemainderFor(),
	                userCalenderRemainder.getRemainderIcon(),
	                userCalenderRemainder.getRemainderColor(),
	                userCalenderRemainder.getCalenderQuestionRegistrationInfo(),
	                userCalenderRemainder.getUserCalenderRemainderInfoList()
	        );

	    } catch (BaseException e) {
	        logger.error("BaseException: ", e);
	        throw e;
	    } catch (Exception e) {
	        logger.error("Exception: ", e);
	        throw new InternalServerException();
	    }
	}
	
	
	@Override
	public GetCalenderRemaindersForUserAppResponse getCalenderRemaindersForUserApp(
			@Valid GetCalenderRemaindersForUserAppRequest getCalenderRemaindersForUserAppRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside getCalenderRemaindersForUserApp method");

		try {
			if (getCalenderRemaindersForUserAppRequest.getCommunityId() != null) {

				UserCalenderRemainder userCalenderRemainder = userCalenderRemainderRepostiory
						.findByCommunityId(getCalenderRemaindersForUserAppRequest.getCommunityId());

				if (userCalenderRemainder != null) {

					List<CommunityCategoryQuestions> questionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndLanguageIdAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
									getCalenderRemaindersForUserAppRequest.getCommunityId(),
									getCalenderRemaindersForUserAppRequest.getLanguageId() != null
											? getCalenderRemaindersForUserAppRequest.getLanguageId()
											: 1L,
									getCalenderRemaindersForUserAppRequest.getQuestionCategory());

					List<CommunityQuestionDetails> questionDetailsList = new ArrayList<CommunityQuestionDetails>();

					for (CommunityCategoryQuestions communityCategoryQuestions : questionList) {

						CommunityQuestionDetails communityQuestionDetails = new CommunityQuestionDetails(
								communityCategoryQuestions.getId(), communityCategoryQuestions.getQuestionId(),
								communityCategoryQuestions.getTitle(), communityCategoryQuestions.getDescription(),
								communityCategoryQuestions.getQuestionName(),
								communityCategoryQuestions.getQuestionType(),
								communityCategoryQuestions.getQuestionCategory(),
								communityCategoryQuestions.getSubType(), communityCategoryQuestions.getOptionMap(),
								communityCategoryQuestions.getColorMap(), communityCategoryQuestions.getLanguageId());
						questionDetailsList.add(communityQuestionDetails);
					}

					return new GetCalenderRemaindersForUserAppResponse(userCalenderRemainder.getId(),
							userCalenderRemainder.getCommunityId(), userCalenderRemainder.getRemainderType(),
							userCalenderRemainder.getRemainderOption(),
							userCalenderRemainder.getRemainderOptionResponse(), userCalenderRemainder.getRemainderFor(),
							userCalenderRemainder.getRemainderIcon(), userCalenderRemainder.getRemainderColor(),
							questionDetailsList, userCalenderRemainder.getUserCalenderRemainderInfoList());
				}
				throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public User getUserByPhoneNumber(String communityId, String phoneNumber) {
		logger.info("UserServiceImpl - Inside getUserByPhoneNumber method");
		try {
			List<User> users = userRepository.findByCommunityIdAndProfilePhoneNumber(communityId, phoneNumber);
			if (users != null && users.size() > 0)
				return users.get(0);
			else
				return null;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public User getUserById(Long id) {
		logger.info("UserServiceImpl - Inside getUserById method");
		try {
			Optional<User> users = userRepository.findById(id);
			return users.orElse(null);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public void updateUser(User user) {
		logger.info("UserServiceImpl - Inside updateUser method");
		try {
			save(user);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<User> getUsersBycommunity(String communityId) {
		logger.info("UserServiceImpl - Inside getUsersBycommunity method");
		return userRepository.findByCommunityId(communityId);
	}

	@Override
	public List<GetForumGroupMsgCountForUserByCommunityIdResponse> getForumGroupMsgCountForUser(
			GetForumGroupMsgCountForUserByCommunityIdRequest getForumGroupMsgCountForUserByCommunityIdRequest,
			UserDTO userDTO) {
		/*
		 * JSONObject dataObject = new JSONObject(); Set<Long> userIds = new
		 * HashSet<Long>(); List<ForumChat> forumChatGroups = new
		 * ArrayList<ForumChat>(); List<User> forumGroupUserList = new
		 * ArrayList<User>(); List<GetForumGroupMsgCountForUserByCommunityIdResponse>
		 * responseObject = new
		 * ArrayList<GetForumGroupMsgCountForUserByCommunityIdResponse>(); try { if
		 * (getForumGroupMsgCountForUserByCommunityIdRequest.getCommunityId() != null &&
		 * !getForumGroupMsgCountForUserByCommunityIdRequest.getCommunityId().isEmpty())
		 * { if
		 * (getForumGroupMsgCountForUserByCommunityIdRequest.getModeratorApprovedUsers()
		 * ) forumChatGroups =
		 * forumChatRepository.findByCommunityIdAndIsModeratorRequiredAndIsactiveTrue(
		 * getForumGroupMsgCountForUserByCommunityIdRequest.getCommunityId(),
		 * Boolean.TRUE); else forumChatGroups =
		 * forumChatRepository.findByCommunityIdAndIsactiveTrue(
		 * getForumGroupMsgCountForUserByCommunityIdRequest.getCommunityId()); if
		 * (forumChatGroups != null && forumChatGroups.size() > 0) { for (int h = 0; h <
		 * forumChatGroups.size(); h++) { if
		 * (getForumGroupMsgCountForUserByCommunityIdRequest.getModeratorApprovedUsers()
		 * ) forumGroupUserList =
		 * userRepository.findByCommunityIdAndIsActiveTrueAndForumDetails_ForumId(
		 * getForumGroupMsgCountForUserByCommunityIdRequest.getCommunityId(),
		 * forumChatGroups.get(h).getId()); else forumGroupUserList =
		 * userRepository.findByCommunityIdAndIsActiveTrue(
		 * getForumGroupMsgCountForUserByCommunityIdRequest.getCommunityId()); if
		 * (forumGroupUserList != null && forumGroupUserList.size() > 0) { for (int k =
		 * 0; k < forumGroupUserList.size(); k++) { User user =
		 * forumGroupUserList.get(k); if (user != null && user.getForumDetails() != null
		 * && user.getForumDetails().size() > 0) { for (int t = 0; t <
		 * user.getForumDetails().size(); t++) { ForumApprovalDetails
		 * userApprovedForGroups = user.getForumDetails().get(t); if
		 * (getForumGroupMsgCountForUserByCommunityIdRequest
		 * .getModeratorApprovedUsers()) { if
		 * (userApprovedForGroups.getForumChatApproval()) userIds.add(user.getId()); } }
		 * } if
		 * (!getForumGroupMsgCountForUserByCommunityIdRequest.getModeratorApprovedUsers(
		 * )) userIds.add(user.getId()); } }
		 * dataObject.put(forumChatGroups.get(h).getId(), userIds); } }
		 * 
		 * // uniqueIds get as per groupId if (!dataObject.isEmpty()) { for (int p = 0;
		 * p < dataObject.size(); p++) { Iterator<Object> keys = dataObject.keys();
		 * while (keys.hasNext()) { Long key =
		 * Long.valueOf(String.valueOf(keys.next())); if (userChatHistoryRepository.
		 * existsByCommunityIdAndMsgRecieverUserIdAndGroupIdAndType(
		 * getForumGroupMsgCountForUserByCommunityIdRequest.getCommunityId(),
		 * getForumGroupMsgCountForUserByCommunityIdRequest.getUserId(), key, "group"))
		 * { Integer countOfMsgs = 0; Set<Long> primaryId = new HashSet<Long>();
		 * GetForumGroupMsgCountForUserByCommunityIdResponse
		 * getForumGroupMsgCountForUserByCommunityIdResponse = new
		 * GetForumGroupMsgCountForUserByCommunityIdResponse(); List<UserChatHistory>
		 * userChatHistory = userChatHistoryRepository
		 * .findByCommunityIdAndMsgRecieverUserIdAndGroupIdAndType(
		 * getForumGroupMsgCountForUserByCommunityIdRequest.getCommunityId(),
		 * getForumGroupMsgCountForUserByCommunityIdRequest.getUserId(), key, "group");
		 * for (UserChatHistory userChatHistoryData : userChatHistory) { countOfMsgs +=
		 * userChatHistoryData.getNoOfMsgsSend();
		 * getForumGroupMsgCountForUserByCommunityIdResponse.setCountOfMsgs(countOfMsgs)
		 * ; primaryId.add(userChatHistoryData.getId()); } Iterator<Long> uniqueId =
		 * primaryId.iterator(); while (uniqueId.hasNext()) {
		 * getForumGroupMsgCountForUserByCommunityIdResponse.setId(uniqueId.next()); }
		 * getForumGroupMsgCountForUserByCommunityIdResponse.setCommunityId(
		 * getForumGroupMsgCountForUserByCommunityIdRequest.getCommunityId());
		 * getForumGroupMsgCountForUserByCommunityIdResponse
		 * .setUserId(getForumGroupMsgCountForUserByCommunityIdRequest.getUserId());
		 * getForumGroupMsgCountForUserByCommunityIdResponse.setGroupId(key);
		 * responseObject.add(getForumGroupMsgCountForUserByCommunityIdResponse); } }
		 * return responseObject; } } }
		 * 
		 * } catch (Exception e) { e.printStackTrace(); }
		 */
		return null;
	}

	@Override
	public String updateUserDetailsForBot(UpdateUserDetailsForBotRequest updateUserDetailsForBotRequest,
			UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside updateUserProfile method");

		try {
			User user = userServiecImplHelper.fetchUser(updateUserDetailsForBotRequest);
			if (user == null) {
				throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
			}

			updateUserProfile(user, updateUserDetailsForBotRequest.getProfile());
			updateUserPreferredLanguage(user, updateUserDetailsForBotRequest.getPreferredLanguageId());
			userServiecImplHelper.updateUserExtensionData(user,
					new HashMap<>(updateUserDetailsForBotRequest.getExtensionData()));

			return AppMessages.UPDATE_USER_DETAILS_FOR_BOT;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void updateUserProfile(User user, ProfileRequest updateProfile) {
		if (Objects.isNull(updateProfile)) {
			return;
		}

		if (user.getProfile() == null) {
			user.setProfile(
					new Profile(updateProfile.getFirstName(), updateProfile.getLastName(), updateProfile.getNickName(),
							updateProfile.getPhoneNumber(), updateProfile.getAge(), updateProfile.getGender()));
		} else {
			userServiecImplHelper.updateIfNotEmpty(updateProfile.getFirstName(), user.getProfile()::setFirstName);
			userServiecImplHelper.updateIfNotEmpty(updateProfile.getLastName(), user.getProfile()::setLastName);
			userServiecImplHelper.updateIfNotEmpty(updateProfile.getNickName(), user.getProfile()::setNickName);
			userServiecImplHelper.updateIfNotEmpty(updateProfile.getPhoneNumber(), user.getProfile()::setPhoneNumber);
			userServiecImplHelper.updateIfNotEmpty(updateProfile.getAge(), user.getProfile()::setAge);
			userServiecImplHelper.updateIfNotEmpty(updateProfile.getGender(), user.getProfile()::setGender);
		}

		save(user);
	}

	private void updateUserPreferredLanguage(User user, Long preferredLanguageId) {
		if (Objects.nonNull(preferredLanguageId)) {
			user.setPreferredLangugeId(preferredLanguageId);
			save(user);
		}
	}
	
	
	
	@Override
	public List<AddChatHistoryOnGroupUsingUserIdResponse> addChatHistoryOnGroupUsingUserId(
			AddChatHistoryOnGroupUsingUserIdRequest addChatHistoryOnGroupUsingUserIdRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside addChatHistoryOnGroupUsingUserId method");

		List<AddChatHistoryOnGroupUsingUserIdResponse> responseList = new ArrayList<AddChatHistoryOnGroupUsingUserIdResponse>();

		return null;
	}

	@Override
	public List<UpdateChatHistoryOnGroupUsingUserIdResponse> updateChatHistoryOnGroupUsingUserId(
			UpdateChatHistoryOnGroupUsingUserIdRequest updateChatHistoryOnGroupUsingUserIdRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside updateChatHistoryOnGroupUsingUserIdRequest method");
		List<UpdateChatHistoryOnGroupUsingUserIdResponse> responseList = new ArrayList<UpdateChatHistoryOnGroupUsingUserIdResponse>();
		
		return null;
	}

	

	@Override
	public List<GetUserRegistrationListResponse> getUserRegistrationList(
			@Valid GetUserRegistrationListRequest getUserRegistrationListRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside getApplicantByCommunityId method");

		try {

			List<User> userList = new ArrayList<User>();

			if (getUserRegistrationListRequest.getRoleType() == null)
				userList = userRepository.findByCommunityId(getUserRegistrationListRequest.getCommunityId());
			else
				userList = userRepository.findByCommunityIdAndRoleTypeIn(
						getUserRegistrationListRequest.getCommunityId(), getUserRegistrationListRequest.getRoleType());

			List<GetUserRegistrationListResponse> userRegistrationResponseList = new ArrayList<GetUserRegistrationListResponse>();

			GetRegistrationQuestionsRequest getRegistrationQuestionsRequest = new GetRegistrationQuestionsRequest(
					getUserRegistrationListRequest.getCommunityId(), getUserRegistrationListRequest.getLanguageId());

			List<GetRegistrationQuestionsAppResponse> getregistrationQuestionResponseList = registrationService
					.getRegistrationQuestions(getRegistrationQuestionsRequest, null);

			Set<Long> userIds = new HashSet<Long>();

			userList.stream().forEach(user -> userIds.add(user.getId()));

			Map<Long, List<RegistrationResponse>> userRegistrationMap = new HashMap<Long, List<RegistrationResponse>>();

			List<UserRegistrationInfo> registrationInfoList = userRegistrationInfoRepository
					.findByCommunityIdAndUserIdIn(getRegistrationQuestionsRequest.getCommunityId(), userIds);

			userRegistrationMap = userServiecImplHelper.registrationDetails(getregistrationQuestionResponseList, registrationInfoList,
					getRegistrationQuestionsRequest.getCommunityId(), getRegistrationQuestionsRequest.getLanguageId());

			for (User user : userList) {

				GetUserRegistrationListResponse getUserRegistrationListResponse = new GetUserRegistrationListResponse();

				getUserRegistrationListResponse.setId(user.getId());
				getUserRegistrationListResponse.setUserName(user.getUserName());
				getUserRegistrationListResponse.setRoleId(user.getRoleId());
				getUserRegistrationListResponse.setRoleType(user.getRoleType());
				getUserRegistrationListResponse.setDeviceSerialNumber(
						(user.getDeviceDetails() != null && user.getDeviceDetails().getSerialNumber() != null)
								? user.getDeviceDetails().getSerialNumber()
								: null);
				// getUserRegistrationListResponse.setProfile(user.getProfile() != null ?
				// user.getProfile() : null);

				if (userRegistrationMap.containsKey(user.getId()))
					getUserRegistrationListResponse.setRegistrationResponseList(userRegistrationMap.get(user.getId()));
				else
					getUserRegistrationListResponse.setRegistrationResponseList(null);

				userRegistrationResponseList.add(getUserRegistrationListResponse);
			}

			return userRegistrationResponseList;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	
	@Override
	public List<MasterCountry> getMasterCountryName(UserDTO userDTO) {
		List<MasterCountry> masterCountryNames = new ArrayList<MasterCountry>();
		try {
			// masterCountryNames = masterCountryRepository.findByIsactiveTrue();
			masterCountryNames = masterCountryRepository.findAll();
			if (masterCountryNames != null && masterCountryNames.size() > 0)
				return masterCountryNames;

			throw new BadRequestException(ErrorMessages.BAD_REQUEST);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<MasterProvince> getMasterProvinceNames(GetMasterProvinceNamesRequest getMasterProvinceNamesRequest,
			UserDTO userDTO) {
		List<MasterProvince> masterProvinceNames = new ArrayList<MasterProvince>();
		try {
			if (getMasterProvinceNamesRequest.getCountryId() != null) {
				masterProvinceNames = masterProvinceRepository
						.findByCountryid(getMasterProvinceNamesRequest.getCountryId());
				return masterProvinceNames;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<MasterCity> getMasterCityNames(GetMasterCityNamesRequest getMasterCityNamesRequest, UserDTO userDTO) {
		List<MasterCity> masterCityNames = new ArrayList<MasterCity>();
		try {
			if (getMasterCityNamesRequest.getCountryId() != null && getMasterCityNamesRequest.getProvinceId() != null) {
				masterCityNames = masterCityRepository.findByCountryIdAndStateIdInAndIsactiveTrue(
						getMasterCityNamesRequest.getCountryId(), getMasterCityNamesRequest.getProvinceId());
				return masterCityNames;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	
	@Override
	public GetUserDetailsForBotResponse getUserDetailsForBot(GetUserDetailsForBotRequest request, UserDTO userDTO) {
	    logger.info("UserServiceImpl - Inside getUserDetailsForBot method");

	    try {
	        // Validate user existence
	        User user = userServiecImplHelper.fetchUser(request);
	        if (user == null) {
	            throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
	        }

	        // Fetch user extension data if available
	        JSONObject extensionObj = userServiecImplHelper.fetchUserExtensionData(user.getId(), request.getCommunityId());

	        // Construct response
	        return new GetUserDetailsForBotResponse(
	                user.getCommunityId(),
	                user.getId(),
	                user.getSocialUID(),
	                user.getProfile(),
	                extensionObj
	        );

	    } catch (BaseException e) {
	        logger.error("BaseException: ", e);
	        throw e;
	    } catch (Exception e) {
	        logger.error("Exception: ", e);
	        throw new InternalServerException();
	    }
	}



	public AddApplicantResponse addBulkApplicant(AddApplicantRequest addApplicantRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside addApplicant method");

		try {
			LocationDetails locationDetails = new LocationDetails();

			// Set Device Details if not present
			if (Objects.isNull(addApplicantRequest.getDeviceDetails())) {
				DeviceDetails deviceDetails = new DeviceDetails();
				deviceDetails.setSerialNumber(RandomStringUtils.random(36, true, true));
				addApplicantRequest.setDeviceDetails(deviceDetails);
			}

			// Check if user already exists by socialUID
			if (userServiecImplHelper.isUserExistBySocialUID(addApplicantRequest)) {
				User existingUser = userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(
						addApplicantRequest.getCommunityId(), addApplicantRequest.getSocialUID());
				return userServiecImplHelper.createResponseFromExistingUser(existingUser, addApplicantRequest);
			}

			// Check if user already exists by device serial number
			if (userServiecImplHelper.isUserExistByDeviceSerialNumber(addApplicantRequest)) {
				throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
			}

			// Process external user flags and set appropriate user type
			userServiecImplHelper.handleExternalUserFlags(addApplicantRequest);

			// Fetch or create MasterCommunityRole based on user type
			MasterCommunityRole masterCommunityRole = userServiecImplHelper.getMasterCommunityRole(addApplicantRequest);

			// Handle GeoLocation if required
			locationDetails = userServiecImplHelper.getLocationDetails(addApplicantRequest);

			// Create and save the new User object
			User user = userServiecImplHelper.createUser(addApplicantRequest, masterCommunityRole, locationDetails);
			save(user);

			// Handle provider specific logic for external users
			handleProviderSpecificLogic(addApplicantRequest, user);

			// Create child user and relations if needed
			if (!addApplicantRequest.getIsSelfEnrollment() && addApplicantRequest.getRelation() != null) {
				handleChildUserAndRelations(addApplicantRequest, masterCommunityRole, user, locationDetails);
			} else {
				userServiecImplHelper.saveUserRegistrationInfo(user, addApplicantRequest.getRegistrationInfoList(),
						locationDetails);
			}

			// Prepare and return the response
			return userServiecImplHelper.createAddApplicantResponse(user, masterCommunityRole, addApplicantRequest);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void handleProviderSpecificLogic(AddApplicantRequest request, User user) {
		if (request.getExternalUserFlag() && request.getExternalUser().getProviderFlag()) {
			user.setImonProviderId(user.getId());
			save(user);
		}
	}

	private void handleChildUserAndRelations(AddApplicantRequest request, MasterCommunityRole masterCommunityRole,
			User parentUser, LocationDetails locationDetails) {
		User childUser = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME), null,
				Constants.APPLICANT_ROLE, request.getCommunityId(), null, masterCommunityRole.getId(),
				masterCommunityRole.getMasterRoleType().getRoleType(), null, request.getDeviceDetails(), null,
				request.getPreferredLanguageId() != null ? request.getPreferredLanguageId()
						: Constants.DEFAULT_LANGUAGE_ID,
				null, null, null, "admin", false);

		childUser = save(childUser);

		UserRelationLinking userRelationLinking = new UserRelationLinking(
				SequenceGenerator.generateSequence(UserRelationLinking.SEQUENCE_NAME), request.getCommunityId(),
				parentUser.getId(), parentUser.getSocialUID(), childUser.getId(), null, request.getRelation(),
				Boolean.TRUE);

		userRelationLinkingRepository.save(userRelationLinking);

		userServiecImplHelper.saveUserRegistrationInfo(childUser, request.getRegistrationInfoList(), locationDetails);
	}

	@Override
	public String sendMailUtility(MailBodyRequest mailBodyRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside sendMailUtility method");

		try {

			if (mailBodyRequest.getTo() != null && mailBodyRequest.getBody() != null) {

				if (mailBodyRequest.getSubject() == null)
					mailBodyRequest.setSubject(subject);

				if (mailBodyRequest.getFrom() == null)
					mailBodyRequest.setFrom(from);

				MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailBodyRequest.getFrom(), mailBodyRequest.getTo(),
						mailBodyRequest.getCc(), mailBodyRequest.getSubject(), mailBodyRequest.getBody());

				String response = sendgridMailUtility.sendEmail(mailUtilityDTO);

				AIMailStatus aimailStatus = new AIMailStatus(
						SequenceGenerator.generateSequence(AIMailStatus.SEQUENCE_NAME), mailBodyRequest.getTo(),
						mailBodyRequest.getFrom(), mailBodyRequest.getCc(), mailBodyRequest.getBody(),
						mailBodyRequest.getSubject(), response);

				aIMailStatusRepository.save(aimailStatus);

				return AppMessages.USER_SEND_MAIL;

			}

			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String ResetPin(ResetPinRequest resetPinRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
		try {

			if (Objects.nonNull(resetPinRequest)) {

				if (userRepository.existsByUserNameAndIsActive(resetPinRequest.getUserName(), Boolean.TRUE)) {

					User user = userRepository.findByUserName(resetPinRequest.getUserName());

					if (user.getPassword().equalsIgnoreCase(MD5Utils.md5Hex(resetPinRequest.getPassword()))) {

						if (user.getPinExpired()) {
							user.setPinExpired(Boolean.FALSE);
						}
						user.setMobilePin(MD5Utils.md5Hex(resetPinRequest.getPin()));
						LocalDate date = LocalDate.now();
						user.setLoginPinDate(date);
						user.setFirstPinLogin(Boolean.FALSE);
						user.setLoginCount(0);
						save(user);

					} else
						throw new NotFoundException(ErrorMessages.PASSWORD_INCORRECT);
					return DashboardMessages.PIN_RESET;
				}
				throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public User getPatientByUserId(GetPatientByUserIdRequest getPatientByUserIdRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub

		logger.info("UserServiceImpl - Inside getApplicantByCommunityId method");

		try {

			if (userRepository.existsByIdAndIsActiveTrue(getPatientByUserIdRequest.getUserId())) {

				User user = userRepository.findByIdAndIsActiveTrue(getPatientByUserIdRequest.getUserId());

				return user;
			} else {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<User> getApplicantsByHealthWorkerId(
			GetApplicantsByHealthWorkerIdRequest getApplicantsByHealthWorkerIdRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub

		logger.info("UserServiceImpl - Inside getApplicantsByHealthWorkerId method");

		try {

			if (userRepository.existsByIdAndIsActiveTrue(getApplicantsByHealthWorkerIdRequest.getHealthWorkerId())) {

				List<User> userList = userRepository.findByHealthWorkerIdAndCommunityIdAndIsActiveTrue(
						getApplicantsByHealthWorkerIdRequest.getHealthWorkerId(),
						getApplicantsByHealthWorkerIdRequest.getCommunityId());

				return userList;
			} else {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public GetUserRegistrationAnalysisByChannelTypeResponse GetUserRegistrationAnalysisByChannelType(
	        GetUserRegistrationAnalysisByChannelTypeRequest request, UserDTO userDTO) {

	    logger.info("CaseSetSurveyServiceImpl - Inside getSurveyAnalysisByChannelType method");

	    try {
	        // Fetch all master channel types
	        List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findAll();
	        int[] channelCounts = new int[masterChannelTypeList.size() + 1];

	        // Fetch all active users for the given community
	        List<User> userList = userRepository.findByCommunityIdAndIsActiveTrue(request.getCommunityId());

	        // Count user registrations per channel type
	        userServiecImplHelper.processUserChannelCounts(userList, channelCounts);

	        // Build response
	        return userServiecImplHelper.buildUserRegistrationResponse(channelCounts);

	    } catch (BaseException e) {
	        logger.error("BaseException: ", e);
	        throw e;
	    } catch (Exception e) {
	        logger.error("Exception: ", e);
	        throw new InternalServerException();
	    }
	}


	@Override
	public GetVoiceBotInfoForUserResponse GetVoiceBotInfoForUser(
			GetVoiceBotInfoForUserRequest getVoiceBotInfoForUserRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("CaseSetSurveyServiceImpl - Inside GetVoiceBotInfoForUser method");
		try {
			User user = userRepository.findByUserName(getVoiceBotInfoForUserRequest.getUserName());
			GetVoiceBotInfoForUserResponse getVoiceBotInfoForUserResponse = new GetVoiceBotInfoForUserResponse();

			if (masterRoleTypeRepository.existsByRoleType(user.getRoleType())) {
				MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository
						.findByCommunityIdAndRoleName(user.getCommunityId(), user.getRoleType());

				if (masterCommunityRole.getEnableMicForProduct()) {
					getVoiceBotInfoForUserResponse.setMicEnabledforProduct(Boolean.TRUE);
				} else {
					getVoiceBotInfoForUserResponse.setMicEnabledforProduct(Boolean.FALSE);
				}
				if (masterCommunityRole.getEnableMicForCustom()) {
					getVoiceBotInfoForUserResponse.setMicEnabledforCustom(Boolean.TRUE);

				} else {
					getVoiceBotInfoForUserResponse.setMicEnabledforCustom(Boolean.FALSE);
				}
			}

			return getVoiceBotInfoForUserResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetRoleTypeListforVoiceBotProductResponse GetRoleTypeListforVoiceBotProduct(
			GetRoleTypeListforVoiceBotRequest getRoleTypeListforVoiceBotRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("CaseSetSurveyServiceImpl - Inside GetRoleTypeListforVoiceBot method");
		try {
			GetRoleTypeListforVoiceBotProductResponse getRoleTypeListforVoiceBotResponse = new GetRoleTypeListforVoiceBotProductResponse();

			List<MasterCommunityRole> roleList = masterCommunityRoleRepository
					.findByCommunityId(getRoleTypeListforVoiceBotRequest.getCommunityId());
			List<String> list = new ArrayList<>();

			for (MasterCommunityRole masterCommunityRole : roleList) {

				if (masterCommunityRole.getEnableMicForProduct()) {
					list.add(masterCommunityRole.getMasterRoleType().getRoleType());
				}

			}
			getRoleTypeListforVoiceBotResponse.setRoleListForProduct(list);
			return getRoleTypeListforVoiceBotResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String SelectRoleTypeforProduct(SelectRoleTypeforProductRequest request, UserDTO userDTO) {
	    logger.info("CaseSetSurveyServiceImpl - Inside SelectRoleTypeforProduct method");

	    try {
	        if (request.getCommunityId() == null || !masterCommunityRoleRepository.existsByCommunityId(request.getCommunityId())) {
	            throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
	        }

	        List<MasterCommunityRole> roleList = masterCommunityRoleRepository.findByCommunityId(request.getCommunityId());

	        // Reset all roles to disable mic
	        roleList.forEach(role -> {
	            role.setEnableMicForProduct(Boolean.FALSE);
	            masterCommunityRoleRepository.save(role);
	        });

	        // Enable mic for specified role types
	        if (request.getRoleType() != null && !request.getRoleType().isEmpty()) {
	            roleList.forEach(role -> {
	                if (request.getRoleType().contains(role.getMasterRoleType().getRoleType())) {
	                    role.setEnableMicForProduct(Boolean.TRUE);
	                    masterCommunityRoleRepository.save(role);
	                }
	            });
	            return "Enabled flag for users";
	        }

	        return null;

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}


	@Override
	public String SelectRoleTypeforCustom(SelectRoleTypeforCustomRequest request, UserDTO userDTO) {
	    logger.info("CaseSetSurveyServiceImpl - Inside SelectRoleTypeforCustom method");

	    try {
	        if (request.getCommunityId() == null || !masterCommunityRoleRepository.existsByCommunityId(request.getCommunityId())) {
	            throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
	        }

	        List<MasterCommunityRole> roleList = masterCommunityRoleRepository.findByCommunityId(request.getCommunityId());

	        // Reset all roles to disable mic for Custom
	        roleList.forEach(role -> {
	            role.setEnableMicForCustom(Boolean.FALSE);
	            masterCommunityRoleRepository.save(role);
	        });

	        // Enable mic for specified role types
	        if (request.getRoleType() != null && !request.getRoleType().isEmpty()) {
	            roleList.forEach(role -> {
	                if (request.getRoleType().contains(role.getMasterRoleType().getRoleType())) {
	                    role.setEnableMicForCustom(Boolean.TRUE);
	                    masterCommunityRoleRepository.save(role);
	                }
	            });
	            return "Enabled flag for users";
	        }

	        return null;

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}


	@Override
	public GetRoleTypeListforVoiceBotCustomResponse GetRoleTypeListforVoiceBotCustom(
			GetRoleTypeListforVoiceBotRequest getRoleTypeListforVoiceBotRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("CaseSetSurveyServiceImpl - Inside GetRoleTypeListforVoiceBot method");
		try {
			GetRoleTypeListforVoiceBotCustomResponse getRoleTypeListforVoiceBotResponse = new GetRoleTypeListforVoiceBotCustomResponse();

			if (getRoleTypeListforVoiceBotRequest.getCommunityId() != null && masterCommunityRoleRepository
					.existsByCommunityId(getRoleTypeListforVoiceBotRequest.getCommunityId())) {
				List<MasterCommunityRole> roleList = masterCommunityRoleRepository
						.findByCommunityId(getRoleTypeListforVoiceBotRequest.getCommunityId());

				List<String> list = new ArrayList<>();

				for (MasterCommunityRole masterCommunityRole : roleList) {

					if (masterCommunityRole.getEnableMicForCustom()) {
						list.add(masterCommunityRole.getMasterRoleType().getRoleType());
					}

				}
				getRoleTypeListforVoiceBotResponse.setRoleListForCustom(list);
			}
			return getRoleTypeListforVoiceBotResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public User getUserBySocialUUID(String communityId, String socialUUID) {
		logger.info("UserServiceImpl - Inside getUserBySocialUUID method");
		try {
			User users = userRepository.findByCommunityIdAndSocialUIDAndIsActiveIsTrue(communityId, socialUUID);
			if (users != null)
				return users;
			else
				return null;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String getUserDetailsUsingFromNumber(String communityId, String phoneNumber) {
	    logger.info("UserServiceImpl - Inside getUserBySocialUUID method");

	    try {
	        return userRepository.findByCommunityIdAndIsActiveTrue(communityId).stream()
	                .map(User::getSocialUID)
	                .filter(Objects::nonNull)
	                .filter(uid -> uid.contains("_"))
	                .map(uid -> uid.split("_"))
	                .filter(userDetails -> userDetails.length > 1 && userDetails[1].equalsIgnoreCase(phoneNumber))
	                .filter(userDetails -> !userDetails[0].equalsIgnoreCase("BOT"))
	                .map(userDetails -> userDetails[0])
	                .findFirst()
	                .orElse(null);

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}


	@Override
	public String changeRoleTypeUsingCommunityId(
			ChangeRoleTypeUsingCommunityIdRequest changeRoleTypeUsingCommunityIdRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside changeRoleTypeUsingCommunityId method");
		try {
			return null;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<SearchUserByNameResponse> searchUserByName(SearchUserByNameRequest searchUserByNameRequest, UserDTO userDTO) {
	    logger.info("UserServiceImpl - Inside searchUserByName method");

	    try {
	        if (searchUserByNameRequest.getCommunityId() == null) {
	            return Collections.emptyList();
	        }

	        List<SearchUserByNameResponse> userList = new ArrayList<>();

	        // Search by User ID
	        if (searchUserByNameRequest.getUserId() != null) {
	            User user = userRepository.findByIdAndCommunityId(searchUserByNameRequest.getUserId(), searchUserByNameRequest.getCommunityId());
	            if (user != null) {
	                userList.add(userServiecImplHelper.buildSearchUserResponse(user));
	            }
	        } 
	        // Search by Username
	        else if (searchUserByNameRequest.getUsername() != null) {
	            Pattern pattern = Pattern.compile(Pattern.quote(searchUserByNameRequest.getUsername()), Pattern.CASE_INSENSITIVE);

	            Query query = new Query()
	                    .addCriteria(Criteria.where("communityId").is(searchUserByNameRequest.getCommunityId()))
	                    .addCriteria(Criteria.where("isActive").is(true))
	                    .addCriteria(new Criteria().orOperator(
	                            Criteria.where("profile.nickName").regex(pattern),
	                            Criteria.where("userName").regex(pattern)
	                    ));

	            List<User> users = mongoTemplate.find(query, User.class);
	            users.forEach(user -> userList.add(userServiecImplHelper.buildSearchUserResponse(user)));
	        }

	        return userList;
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}


	@Override
	public String updateUserProfileCompletionStatus(
			UpdateUserProfileCompletionStatusRequest updateUserProfileCompletionStatusRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside updateUserProfileCompletionStatus method");
		try {
			if (updateUserProfileCompletionStatusRequest.getCommunityId() != null) {

				List<User> userList = userRepository
						.findByCommunityId(updateUserProfileCompletionStatusRequest.getCommunityId());

				for (User user : userList) {

					UserRegistrationInfo userdetails = userRegistrationInfoRepository.findByUserIdAndCommunityId(
							user.getId(), updateUserProfileCompletionStatusRequest.getCommunityId());

					if (userdetails != null && userdetails.getRegistrationInfoList() != null
							&& userdetails.getRegistrationInfoList().getRegistrationInfo() != null
							&& (userdetails.getRegistrationInfoList().getRegistrationInfo().size() == 3
									|| userdetails.getRegistrationInfoList().getRegistrationInfo().size() >= 5)) {

						if (user.getProfile() != null) {
							user.getProfile().setIsProfileComplete(Boolean.TRUE);
							save(user);
						}
					}
				}

				return "done";
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}
	static int lastColumnIndex=0;

	@Override
	public CommunityExcelGenerationResponse communityExcelGeneration(
			CommunityExcelGenerationRequest communityExcelGenerationRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside communityExcelGeneration method");

		try {
			GetApplicantByFilterRequest getApplicantByFilterRequest = userServiecImplHelper.createFilterRequest(
					communityExcelGenerationRequest);

			if (!communityExcelGenerationRequest.getScheduledFlag()) {
				return generateExcelReport(getApplicantByFilterRequest, communityExcelGenerationRequest, userDTO);
			} else {
				return retrieveScheduledExcelFile(getApplicantByFilterRequest);
			}

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private CommunityExcelGenerationResponse generateExcelReport(GetApplicantByFilterRequest filterRequest,
			CommunityExcelGenerationRequest request, UserDTO userDTO) {

		String fileName = generateFileName(filterRequest);
		SXSSFWorkbook workbook = new SXSSFWorkbook();
		SXSSFSheet sheet = workbook.createSheet("Report");
		SXSSFSheet sxssfSheet = (SXSSFSheet) sheet;
		sxssfSheet.setRandomAccessWindowSize(100);

		CellStyle cellStyle = createCellStyle(workbook);

//		long userListSize = countUsers(filterRequest);
//		int limit = 10000, skip = 0;
		String filePath = "";
//
//		while (skip <= userListSize) {
//			filterRequest.setLimitFrom(skip);
//			filterRequest.setLimitTo(limit);
//			filterRequest.setLimitToApply(true);

			List<GetApplicantByFilterResponse> list = getApplicantByFilter(filterRequest, userDTO);
			try {
				filePath = excelGeneration(list, filterRequest.getCommunityId(), filterRequest.getLanguageId(),
						Boolean.FALSE, filterRequest.getRoleId(), sheet, 0, cellStyle, new HashMap<>(), new HashSet<>(),fileName); // here added 0 for skip
			} catch (IOException e) {
				e.printStackTrace();
			}

//			if (list.isEmpty())
//				break;
//			if (skip % 100 == 0)
//				try {
//					sxssfSheet.flushRows();
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//
//			skip += 10000;
//			limit += 10000;
//		}

		try {
			saveExcelFile(fileName, workbook);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return createExcelResponse(filePath);
	}

	private void saveExcelFile(String fileName, SXSSFWorkbook workbook) throws IOException {
		File directory = new File(communitylinelistpath);
		if (!directory.exists())
			directory.mkdir();

		try (FileOutputStream fileOut = new FileOutputStream(communitylinelistpath.concat(fileName))) {
			workbook.write(fileOut);
		}

		workbook.dispose();
		workbook.close();

		new PermissionConfig(communitylinelistpath.concat(fileName));
	}

	private CommunityExcelGenerationResponse createExcelResponse(String filePath) {
		CommunityExcelGenerationResponse response = new CommunityExcelGenerationResponse();
		response.setPath(filePath);

		if (filePath != null) {
			response.setFileData(fileToByteArray.encoder(filePath));
		}

		return response;
	}

	private CommunityExcelGenerationResponse retrieveScheduledExcelFile(GetApplicantByFilterRequest filterRequest) {
		String filePath = generateFileName(filterRequest);
		File file = new File(communitylinelistpath + filePath);

		if (file.exists() && file.isFile()) {
			return createExcelResponse(communitylinelistpath + filePath);
		} else {
			throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
		}
	}

	private String generateFileName(GetApplicantByFilterRequest request) {
		return request.getRoleId() != null
				? "/" + request.getCommunityId() + "-" + request.getLanguageId() + "-" + request.getRoleId() + ".xlsx"
				: "/" + request.getCommunityId() + "-" + request.getLanguageId() + ".xlsx";
	}

	private CellStyle createCellStyle(SXSSFWorkbook workbook) {
		CellStyle cellStyle = workbook.createCellStyle();
		CreationHelper createHelper = workbook.getCreationHelper();
		cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));
		return cellStyle;
	}

	private long countUsers(GetApplicantByFilterRequest request) {
		Query query = new Query();
		query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()))
				.addCriteria(Criteria.where("roleType").in(request.getRoleType()))
				.addCriteria(Criteria.where("isActive").is(true));

		return mongoTemplate.count(query, User.class);
	}
	
	@Override
	public CommunityExcelGenerationResponse CommunityLineListAndReportLineListExcelGeneration(
	        CommunityExcelGenerationRequest communityExcelGenerationRequest, UserDTO userDTO) {

	    logger.info("UserServiceImpl - Inside communityExcelGeneration method");

	    CommunityExcelGenerationResponse response = new CommunityExcelGenerationResponse();
	    String fileData = null;

	    try {
	        // ✅ Step 1: Create filter request
	        GetApplicantByFilterRequest filterRequest = userServiecImplHelper.createApplicantFilterRequest(communityExcelGenerationRequest);

	        // ✅ Step 2: Generate Excel filename
	        String fileName = userServiecImplHelper.generateExcelFileName(filterRequest);
	        String filePath = communityWithReportlinelistpath.concat(fileName);

	        // ✅ Step 3: If scheduled flag is FALSE, generate Excel
	        if (!communityExcelGenerationRequest.getScheduledFlag()) {
	            try (SXSSFWorkbook workbook = new SXSSFWorkbook()) {
	                workbook.setCompressTempFiles(true); // ✅ Memory Optimization

	                // ✅ Step 4: Generate Community Line List
	                SXSSFSheet communitySheet = workbook.createSheet("CommunityLineList");
	                generateCommunityLineListExcel(workbook, communitySheet, filterRequest, userDTO);

	                // ✅ Step 5: Generate Report Line List
	                SXSSFSheet reportSheet = workbook.createSheet("ReportLineList");
	                generateReportLineList(workbook, reportSheet, communityExcelGenerationRequest, userDTO);

	                // ✅ Step 6: Save the Excel file
	                userServiecImplHelper.saveExcelFile(workbook, filePath);

	                // ✅ Step 7: Convert file to Base64 and return response
	                fileData = fileToByteArray.encoder(filePath);
	            }

	            response.setPath(filePath);
	            response.setFileData(fileData);
	            return response;
	        }

	        // ✅ Step 8: If scheduled, return existing file or throw error
	        return userServiecImplHelper.loadExistingExcelFile(filterRequest, filePath);

	    } catch (BaseException e) {
	        logger.error("BaseException occurred: ", e);
	        throw e;
	    } catch (Exception e) {
	        logger.error("Unexpected Exception: ", e);
	        throw new InternalServerException();
	    }
	}

	

	private void generateCommunityLineListExcel(SXSSFWorkbook workbook, SXSSFSheet sheet,
			GetApplicantByFilterRequest filterRequest, UserDTO userDTO) {

		sheet.setRandomAccessWindowSize(100); // ✅ Memory Efficiency
		CellStyle cellStyle = workbook.createCellStyle();
		cellStyle.setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat("dd-MMM-yy"));

		Query query = new Query().addCriteria(Criteria.where("communityId").is(filterRequest.getCommunityId()))
				.addCriteria(Criteria.where("roleType").in(filterRequest.getRoleType()))
				.addCriteria(Criteria.where("isActive").is(true));

		Long userListSize = mongoTemplate.count(query, User.class);
		int limit = 10000, skip = 0;

		while (skip <= userListSize) {
			filterRequest.setLimitFrom(skip);
			filterRequest.setLimitTo(limit);
			filterRequest.setLimitToApply(true);

			List<GetApplicantByFilterResponse> list = getApplicantByFilter(filterRequest, userDTO);
			if (list.isEmpty())
				break;

			try {
				excelGenerationCommunityLineListAndReportLineList(list, filterRequest.getCommunityId(),
						filterRequest.getLanguageId(), false, filterRequest.getRoleId(), sheet, skip, cellStyle);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			skip += 10000;

			if (skip % 100 == 0)
				try {
					sheet.flushRows();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				} // ✅ Prevent Memory Overflow
		}
	}

	
	private void generateReportLineList(SXSSFWorkbook workbook, SXSSFSheet sheet,
			CommunityExcelGenerationRequest request, UserDTO userDTO) {

		sheet.setRandomAccessWindowSize(100); // ✅ Prevent Memory Issues
		CellStyle cellStyle = workbook.createCellStyle();
		cellStyle.setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat("dd-MMM-yy"));

		GetReportLineListDataRequest reportRequest = new GetReportLineListDataRequest();
		reportRequest.setCommunityId(request.getCommunityId());
		reportRequest.setLanguageId(request.getLanguageId());
		reportRequest.setLoadAllData(true);
		reportRequest.setRoleId((request.getRoleId() == null || !masterCommunityRoleRepo
				.existsByCommunityIdAndId(reportRequest.getCommunityId(), request.getRoleId())) ? null
						: request.getRoleId());

// ✅ Clear Cache
		mongoTemplate.remove(new Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest")),
				CommunityCacheData.class);

		List<GetReportLineListDataResponse> list = caseSetService.getReportLineListData(reportRequest, userDTO);
		try {
			ReportLineListExcelGeneration(list, reportRequest.getCommunityId(), reportRequest.getLanguageId(), false,
					reportRequest.getRoleId(), sheet, cellStyle);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private String excelGenerationCommunityLineListAndReportLineList(
			List<GetApplicantByFilterResponse> excelReportDataList, String communityId, Long languageId,
			Boolean scheduledFlag, Long roleId, SXSSFSheet sheet, Integer skip, CellStyle cellStyle)
			throws IOException {

		// Ensure memory-efficient handling for large data
		sheet.setRandomAccessWindowSize(100);

		// Step 1: Sort Data by Onboarding Date
		userServiecImplHelper.sortExcelReportData(excelReportDataList);

		// Step 2: Fetch Translations
		Map<String, String> translations = userServiecImplHelper.fetchTranslations(communityId, languageId);

		// Step 3: Generate Filename
		String fileName = userServiecImplHelper.generateFileName(communityId, languageId);

		// Step 4: Create Header Row (if skip is 0)
		if (skip == 0) {
			userServiecImplHelper.createHeaderRow(sheet, translations, communityId);
		}

		// Step 5: Populate Data Rows
		userServiecImplHelper.populateDataRows(sheet, excelReportDataList, translations, cellStyle, communityId);

		return communitylinelistpath.concat(fileName);
	}


	
	private String ReportLineListExcelGeneration(
	        List<GetReportLineListDataResponse> excelReportDataList, 
	        String communityId, Long languageId, Boolean scheduledFlag, 
	        Long roleId, SXSSFSheet sheet, CellStyle cellStyle) throws IOException {

	    sheet.setRandomAccessWindowSize(100); // Optimize memory usage

	    // Step 1: Sort Data by Reported Date
	    userServiecImplHelper.sortExcelnewReportData(excelReportDataList);

	    // Step 2: Fetch Translations
	    Map<String, String> translations = userServiecImplHelper.fetchTranslations(communityId, languageId);

	    // Step 3: Create Header Row
	    userServiecImplHelper.createHeaderRow(sheet, translations);

	    // Step 4: Fetch Location Mapping Data
	    Map<String, String> locationMasterMap = userServiecImplHelper.fetchLocationMappings(communityId);

	    // Step 5: Process Registration Questions
	    Map<String, Long> columnMappings = new HashMap<>();
	    Set<String> columnNames = new HashSet<>();
	    int lastColumnIndex = processRegistrationQuestions(sheet, communityId, languageId, columnMappings, columnNames);

	    // Step 6: Populate Data Rows
	    userServiecImplHelper.populateDataRows(sheet, excelReportDataList, translations, cellStyle, locationMasterMap, columnMappings, lastColumnIndex);

	    // Generate and return file path
	    return communitylinelistpath.concat("/" + communityId + "-" + languageId + ".xlsx");
	}

	
	

	
    public int processDependentQuestions(RegistrationDependentQuestionsResponse dependentQuestion, int depth,
			Map<String, Long> column, Set<String> columnName, Row rowhead, int count) {
		if (dependentQuestion.getIsActive() != null && dependentQuestion.getIsActive()) {
			count++;

			String dependentQuestionName = dependentQuestion.getName().trim();
			columnName.add(dependentQuestionName);
			column.put(dependentQuestionName, (long) count);
			rowhead.createCell(count).setCellValue(dependentQuestionName);
			for (RegistrationDependentQuestionsResponse subDependentQuestion : dependentQuestion.getDependentQuestionsList()) {
				count = processDependentQuestions(subDependentQuestion, depth + 1, column, columnName, rowhead, count);
			}
		}
		return count;
	}

    
    private int processRegistrationQuestions(
            SXSSFSheet sheet, String communityId, Long languageId, 
            Map<String, Long> columnMappings, Set<String> columnNames) {

        GetRegistrationQuestionsRequest request = new GetRegistrationQuestionsRequest();
        request.setCommunityId(communityId);
        request.setLanguageId(languageId);
        UserDTO userDTO = new UserDTO();

        List<GetRegistrationQuestionsResponse> questionsList = registrationService.getRegistrationQuestionsForDashboard(request, userDTO);
        int count = 17; // Column index starts after the predefined headers

        for (GetRegistrationQuestionsResponse question : questionsList) {
            RegistrationQuestionResponse parentQuestion = question.getQuestionList().get(0);
            if (parentQuestion.getName() == null || !Boolean.TRUE.equals(parentQuestion.getIsActive()) || "Image".equalsIgnoreCase(parentQuestion.getType())) {
                continue;
            }

            columnMappings.put(parentQuestion.getName(), (long) ++count);
            columnNames.add(parentQuestion.getName());
            sheet.getRow(0).createCell(count).setCellValue(parentQuestion.getName());

            for (RegistrationDependentQuestionsResponse dependentQuestion : parentQuestion.getDependentQuestionsList()) {
                count = processDependentQuestions(dependentQuestion, 1, columnMappings, columnNames, sheet.getRow(0), count);
            }
        }
        return count;
    }

	
    private String excelGeneration(List<GetApplicantByFilterResponse> excelReportDataList, String communityId,
			Long languageId, Boolean scheduledFlag, Long roleId, SXSSFSheet sheet, Integer skip,CellStyle cellStyle , HashMap<String, Long> column , HashSet<String> columnName, String fileName) throws IOException {

		Collections.sort(excelReportDataList, (data1, data2) -> {
 	        if (data1.getOnboardingDate() == null && data2.getOnboardingDate() == null) {
 	            return 0;
 	        } else if (data1.getOnboardingDate() == null) {
 	            return 1;
 	        } else if (data2.getOnboardingDate() == null) {
 	            return -1;
 	        }
 	        return data2.getOnboardingDate().compareTo(data1.getOnboardingDate());
 	    });
		
		Query query = new Query(Criteria.where("communityId").is(communityId))
				.addCriteria(Criteria.where("languageId").is(languageId))
				.addCriteria(Criteria.where("labelType").is("Dashboard"))
				.addCriteria(Criteria.where("isactive").is(true));
			query.fields().include("label");
			Map<String, String> translations=new HashMap<String, String>();
			try {
			translations = mongoTemplate.findOne(query,Translations.class).getLabel();
			}catch(Exception e)
			{
			logger.info("Translation Not found");;
			}
	
		SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy-HH-mm-ss", Locale.ENGLISH);
		SimpleDateFormat time = new SimpleDateFormat("HH:mm:ss");
		formatter = new SimpleDateFormat("dd-MMM-yy");
		int row = skip;
		if (sheet.getPhysicalNumberOfRows() == 0) { 
		    lastColumnIndex = userServiecImplHelper.createExcelHeaders(sheet, communityId, languageId, translations, column, columnName, registrationService);
		}
 

		Query provincequery = new Query();
		provincequery.addCriteria(Criteria.where("communityId").is(communityId).and("isActive").is(true));
		provincequery.fields().include("provincename");
		provincequery.fields().include("provincealiasname");

		List<MasterProvinceCommunitywise> masterProvinces = mongoTemplate.find(provincequery, MasterProvinceCommunitywise.class);

		int currentrow = row + 1;
	
		userServiecImplHelper.writeExcelRows(sheet, excelReportDataList, translations, column, columnName, masterProvinces, communityId, cellStyle);
				
				if (scheduledFlag != true) {
					new PermissionConfig(communitylinelistpath.concat(fileName));
					return communitylinelistpath.concat(fileName);
				}
				
				else {
					new PermissionConfig(communitylinelistpath.concat(fileName));
					return communitylinelistpath.concat(fileName);
				}

				}

				public int processDependentQuestions(RegistrationDependentQuestionsResponse dependentQuestion,
						int depth, Map<String, Long> column, Set<String> columnName, Row rowhead, int count,
						Set<String> uniqueQuestions) {
					if (dependentQuestion.getIsActive() != null && dependentQuestion.getIsActive()) {
						String dependentQuestionName = dependentQuestion.getName().trim();

						if (!uniqueQuestions.contains(dependentQuestionName)) {
							uniqueQuestions.add(dependentQuestionName);
							count++;
							columnName.add(dependentQuestionName);
							column.put(dependentQuestionName, (long) count);
							rowhead.createCell(count).setCellValue(dependentQuestionName);
						}

						for (RegistrationDependentQuestionsResponse subDependentQuestion : dependentQuestion
								.getDependentQuestionsList()) {
							count = processDependentQuestions(subDependentQuestion, depth + 1, column, columnName,
									rowhead, count, uniqueQuestions);
						}
					}
					return count;
				}

//				
//				private String normalizeProvinceName(String provinceName) {
//				    String cleanedName = Normalizer.normalize(provinceName, Normalizer.Form.NFD)
//				        .replaceAll("\\p{M}", "") 
//				        .replaceAll("region\\s*[IVXLCDM]+", "") 
//				        .replaceAll("[^a-zA-Z\\s]", "") 
//				        .trim()
//				        .toLowerCase();
//
//				    String[] words = cleanedName.split("\\s+");
//				    Arrays.sort(words);
//				    return String.join(" ", words);
//				}

			

	@Override
	public String setUserAppVersion(SetUserAppVersionRequest setUserAppVersionRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside setUserAppVersionRequest method");
		try {
			if (setUserAppVersionRequest.getCommunityId() != null && setUserAppVersionRequest.getUserId() != null
					&& setUserAppVersionRequest.getCurrentAppVersion() != null) {

				User user = userRepository.findByIdAndCommunityId(setUserAppVersionRequest.getUserId(),
						setUserAppVersionRequest.getCommunityId());

				if (user != null) {
					if (user.getDeviceDetails() != null) {

						user.getDeviceDetails().setCurrentAppVersion(setUserAppVersionRequest.getCurrentAppVersion());

					}

					else {
						DeviceDetails details = new DeviceDetails();
						details.setCurrentAppVersion(setUserAppVersionRequest.getCurrentAppVersion());
						user.setDeviceDetails(details);
					}
				}

				else {
					throw new BadRequestException(ErrorMessages.USER_NOT_FOUND);

				}
				save(user);

				return "user App version set successfully";

			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String getUserAppVersion(GetUserAppVersionRequest getUserAppVersionRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getUserAppVersionRequest method");
		try {
			if (getUserAppVersionRequest.getCommunityId() != null && getUserAppVersionRequest.getUserId() != null) {

				User user = userRepository.findByIdAndCommunityId(getUserAppVersionRequest.getUserId(),
						getUserAppVersionRequest.getCommunityId());
				;

				String response = null;

				if (user != null) {
					if (user.getDeviceDetails() != null && user.getDeviceDetails().getCurrentAppVersion() != null) {

						response = user.getDeviceDetails().getCurrentAppVersion();

					}

				}

				else {
					throw new BadRequestException(ErrorMessages.USER_NOT_FOUND);

				}

				return response;

			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public GetUserListByHealthWorkerIdResponse getUserListByHealthWorkerId(
	        GetUserListByHealthWorkerIdRequest getUserListByHealthWorkerIdRequest, UserDTO userDTO) {
	    GetUserListByHealthWorkerIdResponse responseData = new GetUserListByHealthWorkerIdResponse();
	    try {
	        List<User> userList = userRepository.findByCommunityIdAndHealthWorkerIdAndIsActiveTrueOrderByIdDesc(
	                getUserListByHealthWorkerIdRequest.getCommunityId(),
	                getUserListByHealthWorkerIdRequest.getHealthWorkerId());

	        if (getUserListByHealthWorkerIdRequest.getLimitFrom() != null
	                && getUserListByHealthWorkerIdRequest.getLimitTo() != null) {
	            if (userList != null && userList.size() > 0) {
	                if (getUserListByHealthWorkerIdRequest.getLimitTo() > userList.size()
	                        || getUserListByHealthWorkerIdRequest.getLimitTo() == userList.size()) {
	                    userList = userList.subList(getUserListByHealthWorkerIdRequest.getLimitFrom(), userList.size());
	                } else {
	                    userList = userList.subList(getUserListByHealthWorkerIdRequest.getLimitFrom(),
	                            getUserListByHealthWorkerIdRequest.getLimitTo());
	                }
	            }
	        }

	        if (getUserListByHealthWorkerIdRequest.getSearchUserId() != null) {
	            userList = userList.stream()
	                    .filter(u -> u.getId().equals(getUserListByHealthWorkerIdRequest.getSearchUserId()))
	                    .collect(Collectors.toList());
	        }

	        List<UserRegInfoWrapper> userWithRegistrationInfoList = new ArrayList<>();
	        for (User user : userList) {
	            UserRegistrationInfo registrationInfoList = userRegistrationInfoRepository.findByUserId(user.getId());
	            UserRegInfoWrapper userWithRegistrationInfo = new UserRegInfoWrapper(user, registrationInfoList);
	            userWithRegistrationInfoList.add(userWithRegistrationInfo);
	        }

	        responseData.setUserList(userWithRegistrationInfoList);

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return responseData;
	}

	@Override
	public GetUserRegistrationInfoByUserIdResponse getUserRegistrationInfoByUserId(
	        @Valid GetUserRegistrationInfoByUserIdRequest request, UserDTO userDTO) {

	    try {
	        if (request.getUserId() == null) {
	            throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	        }

	        // Fetch User
	        User user = userRepository.findByIdAndCommunityId(request.getUserId(), request.getCommunityId());
	        if (user == null) {
	            throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
	        }

	        // Extract phone number
	        String phoneNumber = (user.getSocialUID() != null && user.getSocialUID().contains("_")) 
	                ? user.getSocialUID().split("_", 2)[1] 
	                : "";

	        // Fetch User Registration Info
	        UserRegistrationInfo userRegistrationInfo = userServiecImplHelper.fetchUserRegistrationInfo(request);

	        // Fetch Registration Questions
	        Map<Integer, RegistrationQuestions> registrationQuestionMap = userServiecImplHelper.fetchRegistrationQuestions(request);

	        // Fetch dependent questions
	        List<RegistrationDependentQuestions> dependentQuestions = registrationDependentQuestionsRepository
	                .findByCommunityIdAndLanguageIdAndIsActiveIsTrue(request.getCommunityId(), request.getLanguageId());

	        // **✅ FIX: Call sortingResponsesList from userServiecImplHelper**
	        RegistrationInfoList sortedResponseList = (userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null)
	                ? userServiecImplHelper.sortingResponsesList(
	                        userRegistrationInfo.getRegistrationInfoList(),
	                        new ConcurrentHashMap<>(registrationQuestionMap), // ✅ Convert to ConcurrentHashMap
	                        dependentQuestions)
	                : null;

	        // Build Response
	        return new GetUserRegistrationInfoByUserIdResponse(
	                user.getProfile(),
	                sortedResponseList, // **✅ Fixed sortingResponsesList Call**
	                phoneNumber
	        );

	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	@Override
	public String removeOldUsersChatData(UserDTO userDTO) {
		/*
		 * try { List<String> removeChatTypeList = new ArrayList<>();
		 * removeChatTypeList.add("group");removeChatTypeList.add("peer");
		 * List<UserChatHistory> removeUserChatHistoryList = new ArrayList<>();
		 * removeUserChatHistoryList =
		 * userChatHistoryRepository.findByTypeNotIn(removeChatTypeList);
		 * if(removeUserChatHistoryList != null && removeUserChatHistoryList.size()>0)
		 * userChatHistoryRepository.deleteAll(removeUserChatHistoryList);
		 * 
		 * return AppMessages.MSG_REMOVE_OLD_USERS_CHAT_DATA; } catch (BaseException e)
		 * { logger.error(e); throw e;
		 * 
		 * } catch (Exception e) { logger.error(e); throw new InternalServerException();
		 * }
		 */
		return null;
	}

	

	@Override
	public Integer getApplicantSize(GetApplicantByFilterRequest getApplicantByFilterRequest, UserDTO userDTO) {
		try {
			StopWatch stopWatch = new StopWatch();
			stopWatch.start();

			// Apply default filters if necessary
			userServiecImplHelper.applyDefaultFilters(getApplicantByFilterRequest);

			// Apply custom filters if not using default ones
			userServiecImplHelper.applyCustomFilters(getApplicantByFilterRequest);

			// Fetch users based on the provided filters
			List<User> userList = userServiecImplHelper.fetchUsersBasedOnFilters(getApplicantByFilterRequest);

			// Apply registration info filters
			userList = userServiecImplHelper.applyRegistrationInfoFilters(getApplicantByFilterRequest, userList);

			// Apply location filters
			userList = userServiecImplHelper.applyLocationFilters(getApplicantByFilterRequest, userList);

			return userList.size();
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}



	@Override
	public String addUserForLiveChat(AddUserForLiveChatRequest addUserForLiveChatRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside addUserForLiveChatService method");

		try {
			if (addUserForLiveChatRequest == null || addUserForLiveChatRequest.getCommunityId() == null) {
				return AppMessages.MSG_ADD_LIVE_CHATUSER; // Early return for invalid input
			}

			// Fetch existing user for live chat
			UserForLiveChat existingUserForLiveChat = userForLiveChatRepository
					.findByCommunityId(addUserForLiveChatRequest.getCommunityId());

			if (existingUserForLiveChat != null) {
				userServiecImplHelper.updateExistingUsers(existingUserForLiveChat, addUserForLiveChatRequest);
			} else {
				userServiecImplHelper.createNewUserForLiveChat(addUserForLiveChatRequest);
			}

			return AppMessages.MSG_ADD_LIVE_CHATUSER;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	

	@Override
	public UserForLiveChat getUserForLiveChatList(GetUserForLiveChatListRequest getUserForLiveChatListRequest,
			UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside  getUserForLiveChatService method");
		try {
			if (getUserForLiveChatListRequest.getCommunityId() != null) {

				UserForLiveChat existingUserForLiveChat = userForLiveChatRepository
						.findByCommunityId(getUserForLiveChatListRequest.getCommunityId());
				List<LiveUserDetails> lud = existingUserForLiveChat.getUsersList();
				List<LiveUserDetails> ludTrue = lud.stream().filter(f -> f.getIsActive().equals(Boolean.TRUE))
						.collect(Collectors.toList());

				existingUserForLiveChat.setUsersList(ludTrue);
				return existingUserForLiveChat;
			}

			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public AddApplicantResponse exteralUserLogin(ApplicantIfExistRequest applicantIfExists, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside checkIfApplicantExists method");

		try {
			if (userServiecImplHelper.isExternalUserInvalid(applicantIfExists)) {
				throw new BadRequestException(ErrorMessages.EXTERNAL_USER_NOT_AUTHENTICATED);
			}

			User user = userServiecImplHelper.getUserIfExists(applicantIfExists);

			if (user != null) {
				return userServiecImplHelper.buildResponseForExistingUser(user);
			}

			if (!applicantIfExists.getExternalUserFlag()) {
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			AddApplicantRequest addApplicantRequest = userServiecImplHelper.prepareAddApplicantRequest(applicantIfExists);
			user = createNewUser(applicantIfExists, addApplicantRequest);

			if (applicantIfExists.getExternalUserFlag()) {
				handleProviderUserFlag(user, addApplicantRequest);
			}

			userServiecImplHelper.saveUserRegistrationInfo(user, addApplicantRequest);

			return userServiecImplHelper.buildResponseForNewUser(user, addApplicantRequest);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	public User createNewUser(ApplicantIfExistRequest applicantIfExists, AddApplicantRequest addApplicantRequest) {
		MasterCommunityRole masterCommunityRole = communityRoleRepository
				.findByCommunityIdAndRoleNameAndMasterRoleType_RoleType(applicantIfExists.getCommunityId(),
						addApplicantRequest.getUserType(), addApplicantRequest.getUserType());

		if (masterCommunityRole == null) {
			List<MasterCommunityRole> roleList = communityRoleRepository.findByCommunityIdAndMasterRoleType_RoleType(
					applicantIfExists.getCommunityId(), Constants.GUEST_ROLE);
			masterCommunityRole = roleList.get(0);
		}

		User user = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME), addApplicantRequest.getUserName(),
				addApplicantRequest.getUserType(), applicantIfExists.getCommunityId(), null,
				masterCommunityRole.getId(), masterCommunityRole.getMasterRoleType().getRoleType(), null,
				addApplicantRequest.getDeviceDetails(), addApplicantRequest.getCommunicationDetails(),
				addApplicantRequest.getPreferredLanguageId(), new LocationDetails(),
				applicantIfExists.getExternalUserFlag(), applicantIfExists.getExternalUser(), "admin",
				addApplicantRequest.isSkip());

		user.setCreatedDate(new Date());
		user.setLastModifiedDate(new Date());

		return save(user);
	}

	public void handleProviderUserFlag(User user, AddApplicantRequest addApplicantRequest) {
		if (addApplicantRequest.getExternalUserFlag() && addApplicantRequest.getExternalUser().getProviderFlag()) {
			user = userRepository.findByIdAndCommunityId(user.getId(), addApplicantRequest.getCommunityId());
			user.setImonProviderId(user.getId());
			save(user);
		}
	}
	
	

	@Override
	public List<GetUsersByCommunityIdResponse> getUsersByCommunityIdWithRegistrationFilter(
			@Valid GetUsersByCommunityIdWithRegistrationFilterRequest getUsersByCommunityIdRequest, UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside getUsersByCommunityId method");

		try {
			List<User> userList = userServiecImplHelper.fetchUsers(getUsersByCommunityIdRequest);
			userList = applyRegistrationFilters(userList, getUsersByCommunityIdRequest);
			userList = userServiecImplHelper.applyPagination(userList, getUsersByCommunityIdRequest);

			if (!userList.isEmpty()) {
				return ResponseUtils.getUsersByCommunityIdRequest(
						userList.stream().map(User::getUserDTO).collect(Collectors.toList()), null);
			}

			throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<User> applyRegistrationFilters(List<User> userList,
			GetUsersByCommunityIdWithRegistrationFilterRequest request) {
		if (request.getRegistrationInfoFilter() == null) {
			return userList;
		}
		Map<Long, List<String>> options = request.getRegistrationInfoFilter().stream()
				.filter(filter -> filter.getQuestionId() != null) // Ensure null values are handled
				.collect(Collectors.groupingBy(filter -> (long) filter.getQuestionId(),
						Collectors.mapping(RegistrationInfoFilter::getOption, Collectors.toList())));
		for (Map.Entry<Long, List<String>> entry : options.entrySet()) {
			userList = userServiecImplHelper.getUserListAfterRegistrationGlobalFilter(userList, request.getCommunityId(), entry);
		}
		return userList;
	}


	@Override
	public String updateUserRegistrationQuestionIds(
			@Valid UpdateUserRegistrationQuestionIdsRequest updateUserRegistrationQuestionIdsRequest, UserDTO userDTO) {
		try {
			if (updateUserRegistrationQuestionIdsRequest.getCommunityId() != null) {
				List<UserRegistrationInfo> updateUserRegistrationInfoList = new ArrayList<>();

				List<UserRegistrationInfo> userRegistrationInfoList = userRegistrationInfoRepository
						.findByCommunityId(updateUserRegistrationQuestionIdsRequest.getCommunityId());

				for (UserRegistrationInfo userRegistrationInfo : userRegistrationInfoList) {
					if (userRegistrationInfo.getRegistrationInfoList() != null) {
						List<RegistrationInfo> updatedRegistrationInfoList = userServiecImplHelper
								.updateRegistrationInfo(
										userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo(),
										updateUserRegistrationQuestionIdsRequest.getUpdateQuestionIds());

						RegistrationInfoList updateRegInfoList = new RegistrationInfoList();
						updateRegInfoList.setRegistrationInfo(updatedRegistrationInfoList);
						userRegistrationInfo.setRegistrationInfoList(updateRegInfoList);

						if (!updatedRegistrationInfoList.isEmpty()) {
							updateUserRegistrationInfoList.add(userRegistrationInfo);
						}
					}
				}
				userRegistrationInfoRepository.saveAll(updateUserRegistrationInfoList);
			}
		} catch (Exception e) {
			logger.error("Error updating user registration question IDs", e);
		}
		return "data updated";
	}



	@Override
	public List<GetApplicantByCommunityIdResponse> getApplicantByCommunityIdWithRegistrationFilter(
			@Valid GetApplicantByCommunityIdWithRegistrationFilterRequest getApplicantByCommunityIdWithRegistrationFilterRequest,
			UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside getApplicantByCommunityId method");

		try {
			List<User> userList = userServiecImplHelper.fetchUsersByFilters(getApplicantByCommunityIdWithRegistrationFilterRequest);
			userList = userServiecImplHelper.applyRegistrationFilters(getApplicantByCommunityIdWithRegistrationFilterRequest, userList);

			if (userList != null && !userList.isEmpty()) {
				return ResponseUtils.getApplicantByCommunityIdResponse(
						userList.stream().map(User::getUserDTO).collect(Collectors.toList()), null);
			}

			throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	

	@Override
	public String updateIsActiveFlags(@Valid @NotNull UpdateIsActiveFlagsRequest updateIsActiveFlagsRequest,
			UserDTO userDTO) {

		logger.info("UserServiceImpl - Inside updateIsASctiveFlags method");
		try {
			Map<Long, Boolean> userMap = new HashMap<>();

			List<User> userList = userRepository.findByCommunityId(updateIsActiveFlagsRequest.getCommunityId());

			for (User user : userList) {
				userMap.put(user.getId(), user.getIsActive());
			}

			List<ContentLikes> contentLikesList = contentLikesRepository
					.findByCommunityId(updateIsActiveFlagsRequest.getCommunityId());
			if (contentLikesList != null && contentLikesList.size() > 0) {
				for (ContentLikes cl : contentLikesList) {
					if (userMap.containsKey(cl.getUserId()))
						cl.setIsActive(userMap.get(cl.getUserId()));
					contentLikesRepository.save(cl);
				}
			}
			List<UserRegistrationInfo> userRegInfo = userRegistrationInfoRepository
					.findByCommunityId(updateIsActiveFlagsRequest.getCommunityId());
			for (UserRegistrationInfo regInfo : userRegInfo) {
				if (userMap.containsKey(regInfo.getUserId()))
					regInfo.setIsActive(userMap.get(regInfo.getUserId()));
				userRegistrationInfoRepository.save(regInfo);
			}

			/*
			 * List<CaseSetForService>
			 * casesList=caseSetServiceRepository.findByCommunityIdAndUserId(
			 * inactiveUserRequest.getCommunityId(),inactiveUserRequest.getUserId());
			 * if(casesList!=null && casesList.size()>0) for(CaseSetForService
			 * cases:casesList) {
			 * 
			 * cases.setIsActive(inactiveUserRequest.getIsactive());
			 * caseSetServiceRepository.save(cases); }
			 */
			return "Flags Updated";

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<RegistrationQuestions> getRegistrationQuestionsByRegistrationQuestionId(String communityId,
			Integer questionId, Long languageId) {
		logger.info("UserServiceImpl - Inside getRegistrationQuestionsByRegistrationQuestionId method");

		return registrationQuestionsRepository.findByCommunityIdAndQuestionIdAndLanguageIdAndIsActiveIsTrue(communityId,
				questionId, languageId);
	}

	@Override
	public List<RegistrationDependentQuestions> getRegistrationDependentQuestionsByQuestionId(Long questionId,
			Long languageId) {
		logger.info("UserServiceImpl - Inside getRegistrationDependentQuestionsByQuestionId method");

		try {
			return registrationDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(questionId, languageId);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public UserRegistrationInfo getExistingData(Long userId, TwilioRequestResponse twilioRequest) {
		User getExistingData = new User();
		UserRegistrationInfo userRegistrationInfo = new UserRegistrationInfo();
		try {
			getExistingData = userRepository.findBySocialUIDAndId(twilioRequest.getFrom(), userId);
			if (getExistingData != null) {
				userRegistrationInfo = userRegistrationInfoRepository.findByUserId(getExistingData.getId());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return userRegistrationInfo;
	}

	/*
	 * @Override public RegistrationDependentQuestions
	 * getRegistrationSubQuestionId(Integer questionId, String response, Long
	 * languageId,Long dependentSubQuestionId,UserRegistrationInfo
	 * lastUserRegistration) { RegistrationDependentQuestions responseData = new
	 * RegistrationDependentQuestions(); try { Integer index = 0;
	 * List<RegistrationDependentQuestions> registrationDependentQuestionList =
	 * registrationDependentQuestionsRepository.
	 * findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc
	 * (questionId,Integer.valueOf(response), languageId,dependentSubQuestionId);
	 * /*Integer i=1; for(RegistrationDependentQuestions
	 * registrationDependentQuestions : registrationDependentQuestionList) {
	 * for(RegistrationInfo registrationInfo :
	 * lastUserRegistration.getRegistrationInfoList().getRegistrationInfo()) {
	 * if(registrationDependentQuestions.getId().equals(Long.valueOf(String.valueOf(
	 * registrationInfo.getQuestionId())))) { index=i; break; } } i++; }
	 * 
	 * for(RegistrationDependentQuestions registrationDependentQuestions :
	 * registrationDependentQuestionList) { for(RegistrationInfo registrationInfo :
	 * lastUserRegistration.getRegistrationInfoList().getRegistrationInfo()) {
	 * if(registrationDependentQuestions.getId().equals(Long.valueOf(String.valueOf(
	 * registrationInfo.getQuestionId())))) { index++; index =
	 * registrationDependentQuestionList.size()-index; } } }
	 * if(registrationDependentQuestionList != null &&
	 * registrationDependentQuestionList.size()>0) { responseData =
	 * registrationDependentQuestionsRepository.
	 * findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc
	 * (questionId,Integer.valueOf(response),
	 * languageId,dependentSubQuestionId).get(index); } else { responseData =
	 * registrationDependentQuestionsRepository.
	 * findByCommunityIdAndQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc
	 * (lastUserRegistration.getCommunityId(),questionId,Integer.valueOf(response),
	 * languageId,dependentSubQuestionId); }
	 * 
	 * 
	 * return responseData; } catch (BaseException e) { logger.error(e); throw e;
	 * 
	 * } catch (Exception e) { logger.error(e); throw new InternalServerException();
	 * } }
	 */

	@Override
	public RegistrationDependentQuestions getRegistrationSubQuestionId(Integer questionId, String response,
			Long languageId, Long dependentSubQuestionId) {
		RegistrationDependentQuestions responseData = new RegistrationDependentQuestions();
		try {

			responseData = registrationDependentQuestionsRepository
					.findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc(
							questionId, Integer.valueOf(response), languageId, dependentSubQuestionId);

			return responseData;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public UserRegistrationInfo updateUserRegistrationData(UserRegistrationInfo lastUserRegistration) {
		userRegistrationInfoRepository.save(lastUserRegistration);
		return lastUserRegistration;
	}

	@Override
	public String unblockUserForCommunity(@Valid @NotNull UnblockUserForCommunityRequest unblockUserForCommunityRequest,
			UserDTO userDTO) {

		try {
			if (unblockUserForCommunityRequest.getCommunityId() != null
					&& unblockUserForCommunityRequest.getUserId() != null) {

				User user = userRepository.findByIdAndCommunityId(unblockUserForCommunityRequest.getUserId(),
						unblockUserForCommunityRequest.getCommunityId());

				if (user != null) {
					user.setIsUserBlocked(Boolean.FALSE);
					save(user);
				}

				return "User unblocked successfully";
			}

			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetUserStatusResponse getUserStatus(@Valid @NotNull GetUserStatusRequest getUserStatusRequest,
			UserDTO userDTO) {

		try {
			if (getUserStatusRequest.getCommunityId() != null && getUserStatusRequest.getUserId() != null) {

				User user = userRepository.findByIdAndCommunityId(getUserStatusRequest.getUserId(),
						getUserStatusRequest.getCommunityId());

				GetUserStatusResponse response = new GetUserStatusResponse();

				if (user != null) {
					response = new GetUserStatusResponse(
							user.getIsActive() != null ? user.getIsActive() : Boolean.FALSE,
							user.getIsUserBlocked() != null ? user.getIsUserBlocked() : Boolean.FALSE);
				}
				return response;
			}

			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<RegistrationDependentQuestions> getRegistrationDependentQuestionsByQuestionIdAndDependentSubQuestionIdAndSelectedOption(
			Long questionId, Long dependentSubQuestionId, String response, Long languageId) {
		logger.info(
				"UserServiceImpl - Inside getRegistrationDependentQuestionsByQuestionIdAndDependentSubQuestionIdAndSelectedOption method");
		try {
			return registrationDependentQuestionsRepository
					.findByQuestionIdAndDependentSubQuestionIdAndSelectedOptionAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(
							Long.valueOf(String.valueOf(questionId)), dependentSubQuestionId, Integer.valueOf(response),
							languageId);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetCohortCountResponse> getCohortCount(@Valid @NotNull GetCohortCountRequest getCohortCountRequest,
			UserDTO userDTO) {
		try {
			List<GetCohortCountResponse> responseList = new ArrayList<>();

			List<User> userList = userRepository.findByCommunityIdAndHealthWorkerIdAndIsActiveTrueOrderByIdDesc(
					getCohortCountRequest.getCommunityId(), getCohortCountRequest.getHealthworkerId());

			List<MasterFacilitySurveyLinking> mappingList = masterFacilitySurveyLinkingRepository
					.findByCommunityId(getCohortCountRequest.getCommunityId());

			for (MasterFacilitySurveyLinking survey : mappingList) {
				userServiecImplHelper.processSurvey(getCohortCountRequest, userList, survey, responseList);
			}

			return responseList;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}




	@Override
	public List<GetCohortCountUserWiseResponse> getCohortCountUserWise(
	        @Valid @NotNull GetCohortCountUserWiseRequest request, UserDTO userDTO) {
	    try {
	        List<GetCohortCountUserWiseResponse> responseList = new ArrayList<>();
	        List<Long> userIds = userServiecImplHelper.getSubmittedUserIds(request);
	        List<Long> editSurveyUserIds = userServiecImplHelper.getEditedUserIds(request);

	        List<User> userList = userServiecImplHelper.getUsersByCriteria(request);
	        for (User user : userList) {
	            responseList.add(userServiecImplHelper.buildUserResponse(user, userIds, editSurveyUserIds));
	        }

	        return responseList;
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}
	
	

	@Override
	public GetUnaidsDashboarOverviewCounterseResponse getUnaidsDashboarOverviewCounters(
			@Valid @NotNull GetUnaidsDashboarOverviewCounterseRequest getUnaidsDashboarOverviewCountersRequest,
			UserDTO userDTO) {
		try {
			GetUnaidsDashboarOverviewCounterseResponse response = new GetUnaidsDashboarOverviewCounterseResponse();
			Query query = new Query();
			Criteria criteria = new Criteria();
			List<Criteria> allCriteria = new ArrayList<>();
			allCriteria
					.add(Criteria.where("communityId").is(getUnaidsDashboarOverviewCountersRequest.getCommunityId()));
			allCriteria.add(Criteria.where("isactive").is(1));

			if (null != getUnaidsDashboarOverviewCountersRequest.getFacilityType()) {
				allCriteria.add(Criteria.where("type").is(getUnaidsDashboarOverviewCountersRequest.getFacilityType()));
			}

			if (null != getUnaidsDashboarOverviewCountersRequest.getState()) {
				allCriteria.add(Criteria.where("state").in(getUnaidsDashboarOverviewCountersRequest.getState()));
			}
			if (null != getUnaidsDashboarOverviewCountersRequest.getDistrict()) {
				allCriteria.add(Criteria.where("district").in(getUnaidsDashboarOverviewCountersRequest.getDistrict()));
			}
			criteria.andOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
			query.addCriteria(criteria);
			List<Nearme> nearmeList = mongoTemplate.find(query, Nearme.class);
			response.setFacilityCount(nearmeList.size());
			Set<String> nearme = new HashSet<>();
			Set<Long> userId = new HashSet<>();
			for (Nearme name : nearmeList) {
				nearme.add(name.getName());
			}
			query = new Query();
			query.addCriteria(
					Criteria.where("communityId").is(getUnaidsDashboarOverviewCountersRequest.getCommunityId()))
					.addCriteria(Criteria.where("registrationInfoList.registrationInfo.response.0").in(nearme))
					.addCriteria(Criteria.where("isActive").is(Boolean.TRUE));
			List<UserRegistrationInfo> userList = mongoTemplate.find(query, UserRegistrationInfo.class);
			for (UserRegistrationInfo userRegInfo : userList) {
				userId.add(userRegInfo.getUserId());
			}

			List<CaseSetSurvey> surveyList = caseSetSurveyRepository
					.findByCommunityIdAndUserIdIn(getUnaidsDashboarOverviewCountersRequest.getCommunityId(), userId);

			response.setSubmittedCount(surveyList.size());

			return response;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public Integer getLastActive30Days(LastActive30DaysRequest request, UserDTO userDTO) {
	    logger.info("UserServiceImpl - Inside getLastActive30Days method");
	    
	    try {
	        String response = userServiecImplHelper.fetchUserUsageData(request.getCommunityId());
	        if (response == null || response.isEmpty()) {
	            return 0;
	        }

	        JSONObject inputJSONObject = JSONObject.fromObject(response);
	        return userServiecImplHelper.countActiveUsers(inputJSONObject);
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}
	
	
	@Override
	public List<User> getHealthWorkerByCommunityIdRequest(
			@Valid @NotNull GetHealthWorkerByCommunityIdRequest getHealthWorkerByCommunityIdRequest, UserDTO userDTO) {

		List<User> healthWorkerList = userRepository.findByCommunityIdAndRoleIdAndIsActiveTrue(
				getHealthWorkerByCommunityIdRequest.getCommunityId(), getHealthWorkerByCommunityIdRequest.getRoleId());
		return healthWorkerList;
	}

	
	
	

	//@Scheduled(cron = "0 50 23 * * *")
	@Scheduled(cron = "${cron.userExcel:0 15 22 * * *}")
	public void scheduledCommunityLineListExcelGeneration() {
		if(isScheduled)
		{
		try {
			
			StopWatch stopWatch = new StopWatch();
			stopWatch.start();
			Query cacheQuery= new Query(Criteria.where("keyIdentifier").regex("getApplicantByFilter"));
			mongoTemplate.remove(cacheQuery,CommunityCacheData.class);
			logger.error("Started Schedulor for Community User LineList {} ", System.currentTimeMillis());
			UserDTO userDTO = new UserDTO();
			Boolean scheduledFlag = Boolean.TRUE;
			List<Community> communityList = communityRepository.findAllBySchedulerFlagIsTrue();
			List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
			Map<String, List<Long>> communityWiseLang = new HashMap<String, List<Long>>();
			for (Community com : communityList) {
				List<Long> langIds = new ArrayList<>();
				for (CommunityLanguageLinking lang : com.getCommunityLanguageLinking()) {
					langIds.add(lang.getLanguageId());
				}
				communityWiseLang.put(com.getId(), langIds);
			}

			for (Map.Entry<String, List<Long>> commWiseMap : communityWiseLang.entrySet()) {
				Long roleId=null;
				logger.error("Community LineList Excel Started for communityId {} , Time Started {} ",commWiseMap.getKey(), System.currentTimeMillis());
				communityExcelGeneration(userDTO, scheduledFlag, roleType, commWiseMap,roleId);
				logger.error("Community LineList Excel Ended for communityId {} , Time Ended {} ",commWiseMap.getKey(), System.currentTimeMillis());
			}
			stopWatch.stop();
			logger.error("Ended Schedulor for Community User LineList Time Taken in Milliseconds {} ", stopWatch.getTotalTimeMillis());
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}}
	}

	public void communityExcelGeneration(UserDTO userDTO, Boolean scheduledFlag, List<String> roleType,
			Map.Entry<String, List<Long>> commWiseMap,Long roleId) {
		for (Long langId : commWiseMap.getValue()) {

			GetApplicantByFilterRequest getApplicantByFilterRequest = new GetApplicantByFilterRequest();

			getApplicantByFilterRequest.setCommunityId(commWiseMap.getKey());
			getApplicantByFilterRequest.setIsactive(Boolean.TRUE);
			getApplicantByFilterRequest.setLanguageId(langId != null ? langId : 1L);
			if (commWiseMap.getKey().equalsIgnoreCase("0af5b9b6bd80899082419998cb3bf18b")) {
				getApplicantByFilterRequest.setIsCIHR(true);
			}
			getApplicantByFilterRequest.setRoleType(roleType);

			if (roleId!=null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(commWiseMap.getKey(),roleId)){
				getApplicantByFilterRequest.setRoleId(roleId);
			}
			try {
				String fileName = (getApplicantByFilterRequest.getRoleId()!=null)? "/" + getApplicantByFilterRequest.getCommunityId() + "-" + String.valueOf(getApplicantByFilterRequest.getLanguageId()) +"-"+ getApplicantByFilterRequest.getRoleId()+".xlsx":"/" + getApplicantByFilterRequest.getCommunityId() + "-" + String.valueOf(getApplicantByFilterRequest.getLanguageId()) + ".xlsx";
				SXSSFWorkbook workbook = new SXSSFWorkbook();
				SXSSFSheet sheet = workbook.createSheet("Report");
				SXSSFSheet sxssfSheet = (SXSSFSheet) sheet;
				sxssfSheet.setRandomAccessWindowSize(100);

				HashMap<String, Long> column = new HashMap<>();
				HashSet<String> columnName = new HashSet<>();
				 
				CellStyle cellStyle = workbook.createCellStyle();
				CreationHelper createHelper = workbook.getCreationHelper();
				cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));

				String filePath="";
				Integer limit=10000;
				Integer skip =0 ;

				Query query = new Query();				
				query.addCriteria(Criteria.where("communityId").is(commWiseMap.getKey()))
					.addCriteria(Criteria.where("roleType").in(roleType))
					.addCriteria(Criteria.where("isActive").is(true));

				Long userListSize = mongoTemplate.count(query,User.class);
//
//					for(int i=limit;skip<=userListSize;) {
//					
//						getApplicantByFilterRequest.setLimitFrom(skip);
//						getApplicantByFilterRequest.setLimitTo(limit);
//						getApplicantByFilterRequest.setLimitToApply(true);
//						
//						List<GetApplicantByFilterResponse> list = getApplicantByFilter(getApplicantByFilterRequest, userDTO);
//						filePath = excelGeneration(list, getApplicantByFilterRequest.getCommunityId(),getApplicantByFilterRequest.getLanguageId(), Boolean.FALSE,getApplicantByFilterRequest.getRoleId(), sheet, skip, cellStyle,column,columnName,fileName);
//						if(list.size()==0 || list.size()<10000){
//							break;
//						}
//					
//						
//						skip=skip+10000;
//						limit=limit+10000;
//					}
				
				List<GetApplicantByFilterResponse> list = getApplicantByFilter(getApplicantByFilterRequest, userDTO);
				filePath = excelGeneration(list, getApplicantByFilterRequest.getCommunityId(),
				        getApplicantByFilterRequest.getLanguageId(), Boolean.FALSE,
				        getApplicantByFilterRequest.getRoleId(), sheet, 0, cellStyle, column, columnName, fileName);
			
					
					logger.info("CommunitytLineList Excel Generate for:" + commWiseMap.getKey() + "-" + langId);
					File directory = new File(communitylinelistpath);
					if (!directory.exists())
						directory.mkdir();

					FileOutputStream fileOut = new FileOutputStream(communitylinelistpath.concat(fileName));
					workbook.write(fileOut);
					fileOut.close();
					workbook.dispose();
					workbook.close();
					new PermissionConfig(communitylinelistpath.concat(fileName));
				logger.error("CommunitytLineList Excel Generate for:" + commWiseMap.getKey() + "-" + langId);
			} catch (Exception e) {
				logger.error(e);
				logger.error(
						"CommunitytLineList Excel Not Generated for:" + commWiseMap.getKey() + "-" + langId);
			}

		}
	}

	
	
	
	
	public void communityWithReportExcelGeneration(UserDTO userDTO, Boolean scheduledFlag, List<String> roleType,
			Map.Entry<String, List<Long>> commWiseMap,Long roleId) {
		for (Long langId : commWiseMap.getValue()) {

			GetApplicantByFilterRequest getApplicantByFilterRequest = new GetApplicantByFilterRequest();

			getApplicantByFilterRequest.setCommunityId(commWiseMap.getKey());
			getApplicantByFilterRequest.setIsactive(Boolean.TRUE);
			getApplicantByFilterRequest.setLanguageId(langId != null ? langId : 1L);
			if (commWiseMap.getKey().equalsIgnoreCase("0af5b9b6bd80899082419998cb3bf18b")) {
				getApplicantByFilterRequest.setIsCIHR(true);
			}
			getApplicantByFilterRequest.setRoleType(roleType);

			if (roleId!=null && masterCommunityRoleRepo.existsByCommunityIdAndId(commWiseMap.getKey(),roleId)){
				getApplicantByFilterRequest.setRoleId(roleId);
			}
			try {
				String fileName = (getApplicantByFilterRequest.getRoleId()!=null)? "/" + getApplicantByFilterRequest.getCommunityId() + "-" + String.valueOf(getApplicantByFilterRequest.getLanguageId()) +"-"+ getApplicantByFilterRequest.getRoleId()+".xlsx":"/" + getApplicantByFilterRequest.getCommunityId() + "-" + String.valueOf(getApplicantByFilterRequest.getLanguageId()) + ".xlsx";
				
				SXSSFWorkbook workbook = new SXSSFWorkbook();
				SXSSFSheet sheet = null;
				sheet = workbook.createSheet("CommunityLineList");

				CellStyle cellStyle = workbook.createCellStyle();
				CreationHelper createHelper = workbook.getCreationHelper();
				cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));
						
				Query query = new Query();				
				query.addCriteria(Criteria.where("communityId").is(commWiseMap.getKey()))
					.addCriteria(Criteria.where("roleType").in(roleType))
					.addCriteria(Criteria.where("isActive").is(true));

				Long userListSize = mongoTemplate.count(query,User.class);
				String filePath="";
				Integer limit=10000;
				Integer skip =0 ;
				for(int i=limit;skip<=userListSize;) {
					
						getApplicantByFilterRequest.setLimitFrom(skip);
						getApplicantByFilterRequest.setLimitTo(limit);
						getApplicantByFilterRequest.setLimitToApply(true);
						List<GetApplicantByFilterResponse> list = getApplicantByFilter(getApplicantByFilterRequest, userDTO);
						filePath = excelGenerationCommunityLineListAndReportLineList(list, getApplicantByFilterRequest.getCommunityId(),getApplicantByFilterRequest.getLanguageId(), Boolean.FALSE,getApplicantByFilterRequest.getRoleId(), sheet, skip, cellStyle);
						if(list.size()==0){
							break;
						}
						skip=skip+10000;
						limit=limit+10000;
						filePath = communityWithReportlinelistpath.concat(fileName);
					
				}
				sheet = workbook.createSheet("ReportLineList");
						
				GetReportLineListDataRequest getReportLineListDataRequest = new GetReportLineListDataRequest();
				
				getReportLineListDataRequest.setCommunityId(getApplicantByFilterRequest.getCommunityId());
				getReportLineListDataRequest.setLanguageId(getApplicantByFilterRequest.getLanguageId());
				getReportLineListDataRequest.setLoadAllData(true);
				getReportLineListDataRequest.setRoleId((getApplicantByFilterRequest.getRoleId() == null || !masterCommunityRoleRepo.existsByCommunityIdAndId(getReportLineListDataRequest.getCommunityId(),getApplicantByFilterRequest.getRoleId()))?null:getApplicantByFilterRequest.getRoleId());
				Query cacheQuery= new Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest"));
				mongoTemplate.remove(cacheQuery,CommunityCacheData.class);
				
				List<GetReportLineListDataResponse> list = caseSetService.getReportLineListData(getReportLineListDataRequest, userDTO);
				String filePath1 = ReportLineListExcelGeneration(list,getReportLineListDataRequest.getCommunityId(),getReportLineListDataRequest.getLanguageId(),Boolean.FALSE,getReportLineListDataRequest.getRoleId(),sheet, cellStyle);

				File directory = new File(communityWithReportlinelistpath);
				if (!directory.exists())
					directory.mkdir();

				FileOutputStream fileOut = new FileOutputStream(communityWithReportlinelistpath.concat(fileName));
				workbook.write(fileOut);
				fileOut.close();
				workbook.dispose();
				workbook.close();
				new PermissionConfig(communityWithReportlinelistpath.concat(fileName));

				logger.error("CommunitytLineList Excel Generate for:" + commWiseMap.getKey() + "-" + langId);
			} catch (Exception e) {
				logger.error(e);
				logger.error(
						"CommunitytLineList Excel Not Generated for:" + commWiseMap.getKey() + "-" + langId);
			}

		}
	}


	@Override
	public String approveUser(@Valid @NotNull ApproveUserRequest approveUserRequest, UserDTO userDTO) {
		try {
			if (approveUserRequest.getUserId() != null && approveUserRequest.getUserId() > 0L) {
				User user = userRepository.findById(approveUserRequest.getUserId()).get();

				user.setIsUserApproved(Boolean.TRUE);

				String password = CommonUtils.generateRandomPassword(10);

				LinkedList<String> passwordList = new LinkedList<String>();

				passwordList.add(MD5Utils.md5Hex(password));

				user.setOldPasswordList(passwordList);

				user.setUserName(approveUserRequest.getUserName());
				user.setPassword(MD5Utils.md5Hex(password));

				save(user);

				String body = "";
				if (!approveUserRequest.getIsgnpUser()) {
					body = mailBody.replace("{0}", approveUserRequest.getUserName()).replace("{1}", password)
							+ mailFooter;
					MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, approveUserRequest.getUserName(), null,
							registrationSubject, body);

					sendgridMailUtility.sendEmail(mailUtilityDTO);
				} else {
					body = gnpRegisterMailBody.replace("{0}", approveUserRequest.getUserName()).replace("{1}",
							password);
					MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(gnpmailFrom, approveUserRequest.getUserName(),
							null, gnpregistrationSubject, body);

					sendgridMailUtility.sendEmail(mailUtilityDTO);

				}

				return "User Approval Done";
			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updateNotificationIndicators(@Valid @NotNull GetUserProfileRequest updateNotificationIndicators,
			UserDTO userDTO) {
		User user = userRepository.findById(updateNotificationIndicators.getUserId()).get();
		NotificationIndicator notificationIndicator = new NotificationIndicator();
		if (null != user.getNotificationIndicator())
			notificationIndicator = user.getNotificationIndicator();
		if (null != updateNotificationIndicators.getNotificationIndicator()) {
			if (null != updateNotificationIndicators.getNotificationIndicator().getAdmin())
				notificationIndicator.setAdmin(updateNotificationIndicators.getNotificationIndicator().getAdmin());
			if (null != updateNotificationIndicators.getNotificationIndicator().getPeer())
				notificationIndicator.setPeer(updateNotificationIndicators.getNotificationIndicator().getPeer());
			if (null != updateNotificationIndicators.getNotificationIndicator().getGroup())
				notificationIndicator.setGroup(updateNotificationIndicators.getNotificationIndicator().getGroup());
			if (null != updateNotificationIndicators.getNotificationIndicator().getCms())
				notificationIndicator.setCms(updateNotificationIndicators.getNotificationIndicator().getCms());
			if (null != updateNotificationIndicators.getNotificationIndicator().getDicussionBoard())
				notificationIndicator
						.setDicussionBoard(updateNotificationIndicators.getNotificationIndicator().getDicussionBoard());
			user.setNotificationIndicator(notificationIndicator);
			user = save(user);
			return "Notifications Indicators Updated";
		}
		return "Please send Notification Indicators to be updated";
	}

	@Override
	public String declineUser(@Valid @NotNull DeclineUserRequest declineUserRequest, UserDTO userDTO) {
		try {
			if (declineUserRequest.getUserId() != null && declineUserRequest.getUserId() > 0L) {
				User user = userRepository.findById(declineUserRequest.getUserId()).get();

				if (null != user.getDeviceDetails() && null != user.getDeviceDetails().getSerialNumber()) {
					StringBuilder sb = new StringBuilder();
					String serialId = user.getDeviceDetails().getSerialNumber();
					sb.append(serialId);
					sb.append("_Declined");
					user.getDeviceDetails().setSerialNumber(sb.toString());
				}
				user.setIsUserApproved(Boolean.FALSE);
				user.setIsUserDeclined(Boolean.TRUE);

				save(user);

				return "User Declined";
			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String userApprovalStatus(@Valid @NotNull UserApprovalStatusRequest userApprovalStatusRequest, UserDTO userDTO) {
	    try {
	        if (userApprovalStatusRequest.getUserName() == null) {
	            throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	        }

	        User user = userRepository.findByUserName(userApprovalStatusRequest.getUserName());

	        if (user == null) {
	            return "USERNAME DOES NOT EXIST";
	        }

	        return userServiecImplHelper.determineApprovalStatus(user);
	    } catch (BaseException e) {
	        logger.error(e);
	        throw e;
	    } catch (Exception e) {
	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	
	@Override
	public String userNameCheck(@Valid @NotNull UserApprovalStatusRequest userApprovalStatusRequest, UserDTO userDTO) {
		try {
			if (userApprovalStatusRequest.getUserName() != null) {

				if (userRepository.existsByUserName(userApprovalStatusRequest.getUserName())) {
					return "USERNAME ALREADY EXISTS";
				}
				return "USERNAME DOES NOT EXIST";
			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetUniqueUserDataChannelWiseResponse getUniqueUserDataChannelWise(
			GetUniqueUserDataChannelWiseRequest request, UserDTO userDTO) {
		try {
			userServiecImplHelper.validateRequest(request);

			Map<String, Long> channelWiseUserMap = new HashMap<>();
			List<User> filteredUserList = userServiecImplHelper.getFilteredUserList(request);

			// Get all active channel types
			Set<String> uniqueMasterChannelList = userServiecImplHelper.getActiveChannelTypes();

			if (filteredUserList.isEmpty()) {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			// Process users for each channel
			for (String channelName : uniqueMasterChannelList) {
				List<User> filteredChannelWiseUserList = userServiecImplHelper.filterUsersByChannel(filteredUserList, channelName);
				channelWiseUserMap.put(channelName, userServiecImplHelper.getOnboardedUniqueUserCount(request.getCommunityId(), filteredChannelWiseUserList));
			}

			// Prepare response
			GetUniqueUserDataChannelWiseResponse response = new GetUniqueUserDataChannelWiseResponse();
			response.setChannelWiseUniqueUserMap(channelWiseUserMap);
			response.setMobileAppUniqueUserMap(userServiecImplHelper.getMobileAppUniqueUserMap(request.getCommunityId(), filteredUserList, uniqueMasterChannelList));
			return response;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	

	@Override
	public Integer getApplicantCountByCommunityId(
			@Valid GetApplicantByCommunityIdRequest getApplicantByCommunityIdRequest, UserDTO userDTO) {
		logger.info("UserServiceImpl - Inside getApplicantCountByCommunityId method");

		try {
			List<User> userList = userServiecImplHelper.getFilteredUserList(getApplicantByCommunityIdRequest);
			
			// Apply pagination if necessary
			if (getApplicantByCommunityIdRequest.getLimitToApply()) {
				userList = userServiecImplHelper.paginateUserList(userList, getApplicantByCommunityIdRequest);
			}

			// Return the count of applicants
			if (Objects.nonNull(userList)) {
				return userList.size();
			}

			throw new NotFoundException(ErrorMessages.USER_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	

	@Override
	public String dataAggregationForUser(DataAggregationForUserRequest dataAggregationForUserRequest, UserDTO userDTO) {
		try {
			if (Objects.nonNull(dataAggregationForUserRequest.getCommunityId())) {
				userAggeratedAsyncImpl.asyncUserAggregationDataDump(dataAggregationForUserRequest);
				return "Data Migrated";
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String addUpdateUserIndicatorQuestionMapping(AddUpdateUserIndicatorQuestionMappingRequest request,
			UserDTO userDTO) {
		try {
			if (request.getCommunityId() == null) {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

			if (request.getId() != null) {
				return userServiecImplHelper.updateUserIndicatorQuestionMapping(request);
			} else {
				return userServiecImplHelper.createUserIndicatorQuestionMapping(request);
			}

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	

	@Override
	public GetUserIndicatorQuestionMappingResponse getUserIndicatorQuestionMapping(
			GetUserIndicatorQuestionMappingRequest getUserIndicatorQuestionMappingRequest, UserDTO userDTO) {
		if (getUserIndicatorQuestionMappingRequest.getCommunityId() != null) {
			GetUserIndicatorQuestionMappingResponse getIndicatorQuestionMappingResponse = new GetUserIndicatorQuestionMappingResponse();
			UserIndicatorQuestionLinking userIndicatorQuestionLinking = userIndicatorQuestionLinkingRepository
					.findByCommunityId(getUserIndicatorQuestionMappingRequest.getCommunityId());
			if (userIndicatorQuestionLinking != null) {
				getIndicatorQuestionMappingResponse.setUserIndicatorQuestionLinking(userIndicatorQuestionLinking);
				return getIndicatorQuestionMappingResponse;
			}
		}
		throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	}

	@Async
	public void addUserAggregatedData(User user, UserRegistrationInfo userRegistrationInfo) {
		try {
			if (Objects.nonNull(user.getCommunityId())) {
				DataAggregationForUserRequest dataAggregationForUserRequest = new DataAggregationForUserRequest();
				dataAggregationForUserRequest.setCommunityId(user.getCommunityId());
				List<UserAggregatedData> userAggregatedDataList = new ArrayList<>();
				if (userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null
						&& userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null) {
					List<UserRegistrationQuestion> userRegistrationInfoList = userAggeratedAsyncImpl
							.getRegistrationQuestionList(dataAggregationForUserRequest,
									userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo());
					UserAggregatedData userAggregatedData = new UserAggregatedData(
							SequenceGenerator.generateSequence(UserAggregatedData.SEQUENCE_NAME), user.getId(),
							dataAggregationForUserRequest.getCommunityId(), user.getLocationDetails(),
							userRegistrationInfoList,
							user.getCommunicationDetails() != null
									&& user.getCommunicationDetails().getChannel() != null
											? user.getCommunicationDetails().getChannel()
											: "Mobile App",
							Boolean.TRUE, user.getCreatedDate(), user.getLastModifiedDate(), new Date(), new Date());
					userAggregatedDataList.add(userAggregatedData);
					userAggregatedDataRepository.saveAll(userAggregatedDataList);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	public UpdateUserStatusCIHRResponse updateUserStatusCIHR(UpdateUserStatusCIHRRequest updateUserStatusCIHRRequest,
			UserDTO userDTO) {
		try {
			UpdateUserStatusCIHRResponse response = new UpdateUserStatusCIHRResponse();
			CaseStatus status = new CaseStatus();
			List<CaseStatus> statusList = new ArrayList<>();
			User user = userRepository.findByIdAndCommunityId(updateUserStatusCIHRRequest.getUserId(),
					updateUserStatusCIHRRequest.getCommunityId());
			if (user.getCihrStatusHistory() != null && !user.getCihrStatusHistory().isEmpty()) {
				statusList = user.getCihrStatusHistory();
			}
			Instant now = Instant.now();
			Date datenow = Date.from(now);

			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			user.setCihrStatus(updateUserStatusCIHRRequest.getSelectedStatus());
			user.setLastModifiedDateCihr(sdf.parse(sdf.format(datenow)));
			status.setCreatedDate(new Date());
			status.setLastModifiedDate(new Date());
			status.setStatus(updateUserStatusCIHRRequest.getSelectedStatus());
			statusList.add(status);
			user.setCihrStatusHistory(statusList);
			save(user);
			if (updateUserStatusCIHRRequest.getSelectedStatus().equalsIgnoreCase("Not able to contact")) {
				response.setUserStatus(Boolean.FALSE);

			} else {
				response.setUserStatus(Boolean.TRUE);

			}
			response.setUserId(updateUserStatusCIHRRequest.getUserId());
			Query cacheQuery= new Query(Criteria.where("keyIdentifier").regex("getApplicantByFilter"));
			mongoTemplate.remove(cacheQuery,CommunityCacheData.class);
			return response;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public GetCihrUserDataTableResponse getCihrUserDataTable(GetCihrUserDataTableRequest getCihrUserDataTableRequest,
			UserDTO userDTO) {
		List<User> userList = userRepository
				.findByCommunityIdAndIsActiveAndCihrStatusNotNull(getCihrUserDataTableRequest.getCommunityId(),true);

		GetCihrUserDataTableResponse response = new GetCihrUserDataTableResponse();
		List<CihrUser> responseList = new ArrayList<CihrUser>();
		for (User user : userList) {

			if (user.getCihrStatusHistory() != null && !user.getCihrStatusHistory().isEmpty()) {

				for (CaseStatus status : user.getCihrStatusHistory()) {
					CihrUser cihrUser = new CihrUser();

					cihrUser.setUserId(user.getId());
					cihrUser.setPreviousStatus(Boolean.FALSE);
					cihrUser.setOnBoardingDate(user.getCreatedDate());
					cihrUser.setReason(status.getStatus());
					cihrUser.setLastModifiedDate(status.getCreatedDate());
					if (status.getStatus().equalsIgnoreCase("Not able to contact")) {
						cihrUser.setCurrentStatus(Boolean.FALSE);

					} else {
						cihrUser.setCurrentStatus(Boolean.TRUE);

					}
					responseList.add(cihrUser);
				}

			}
		}
		response.setUserList(responseList);
		return response;
	}

	@Override
	public GetCihrUserTrendChartResponse getCihrUserTrendChart(
			GetCihrUserTrendChartRequest getCihrUserTrendChartRequest, UserDTO userDTO) {	try {
				GetCihrUserTrendChartResponse resposne = new GetCihrUserTrendChartResponse();

				Date endDate = new Date();

				Date tempdate = CommonUtils.getStartDateForLastGivenMonth(365, endDate);
				Calendar calendar = new GregorianCalendar();
				calendar.setTime(tempdate);
				// //System.out.println(calendar.get(Calendar.YEAR));
				String end = "01-" + (tempdate.getMonth() + 2) + "-" + calendar.get(Calendar.YEAR) + "";
				Date startDate = new SimpleDateFormat("dd-MM-yyyy").parse(end);
				LocalDate endDate1 = LocalDate.now();
				endDate1=LocalDate.of(endDate1.getYear(),endDate1.getMonth(),endDate1.lengthOfMonth());
		        LocalDate startDate1 = LocalDate.of(endDate1.getYear(),endDate1.getMonth(), 1);
		        startDate1=startDate1.minusMonths(11);
				// //System.out.println("StartDate:"+startDate+":endDate:"+endDate);
				List<User> userList = userRepository.findByCommunityIdAndIsActiveTrueAndRoleTypeIn(
						getCihrUserTrendChartRequest.getCommunityId(),Constants.APPLICANT_ROLE_LIST);
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM");
			int startMonth=startDate.getMonth();
			int endMonth=endDate.getMonth();
			//System.out.println(startMonth+" "+endMonth);
			

				
			 List<CaseSetSurvey> surveyList = userServiecImplHelper.fetchSurveys(getCihrUserTrendChartRequest.getCommunityId(), startDate, endDate);

			 List<CaseSetForService> casesList =userServiecImplHelper.fetchcaseList(getCihrUserTrendChartRequest.getCommunityId(), startDate, endDate);
			
				Map<Integer, Set<Long>> activeUserMothWise = new HashMap<>();
				Map<Integer, Set<Long>> inActiveUserMothWise = new HashMap<>();
				Map<Long, List<Date>> userWiseSurveyList = new HashMap<>();
				Map<Long, List<Date>> userWiseCaseList = new HashMap<>();
				
				userServiecImplHelper.processUserSurveys(surveyList, userWiseSurveyList);

				userServiecImplHelper.processUserCases(casesList, userWiseCaseList);

				for (User user : userList) {

					Set<Integer> monthList = new HashSet<>();

					// Process user activity from surveys
					userServiecImplHelper.processUserActivity(user.getId(), userWiseSurveyList, activeUserMothWise, monthList);

					// Process user activity from cases
					userServiecImplHelper.processUserActivity(user.getId(), userWiseCaseList, activeUserMothWise, monthList);

					userServiecImplHelper.processCihrStatusHistory(user, activeUserMothWise, inActiveUserMothWise, monthList);


					calendar.setTime(new Date());
					Integer startMon = null;
					Integer endMon = null;
					List<Integer> totalMissingMonths = new ArrayList<Integer>();
					if (calendar.get(Calendar.YEAR) == user.getCreatedDate().getYear() + 1900) {
						startMon = null;
						endMon = null;
						List<Integer> missingMonths = userServiecImplHelper.getMissingMonths(monthList, user.getCreatedDate(), startMon, endMon);
						totalMissingMonths.addAll(missingMonths);
					} else {
						startMon = 0;// calendar.get(Calendar.JANUARY)
						endMon = calendar.get(Calendar.MONTH);

						List<Integer> missingMonths1 = userServiecImplHelper.getMissingMonths(monthList, user.getCreatedDate(), startMon, endMon);
						totalMissingMonths.addAll(missingMonths1);
						startMon = null;
						endMon = null;
						List<Integer> missingMonths2 = userServiecImplHelper.getMissingMonths(monthList, user.getCreatedDate(), startMon, endMon);
						totalMissingMonths.addAll(missingMonths2);

					}


				}
				for(Integer active:activeUserMothWise.keySet())
				{
				if (inActiveUserMothWise.containsKey(active) ) {
					    inActiveUserMothWise.get(active).removeAll(activeUserMothWise.get(active));
				}
				}
			
				userServiecImplHelper.processMonthlyInactiveUsers(startDate1, endDate1,
						getCihrUserTrendChartRequest.getCommunityId(), activeUserMothWise, inActiveUserMothWise);

				Map<String, Set<Long>> activeUserMothWise1 = new LinkedHashMap<>();//sort by months
				Map<String, Set<Long>> inActiveUserMothWise1 = new LinkedHashMap<>();

				userServiecImplHelper.mapUsersToMonths(activeUserMothWise, inActiveUserMothWise, activeUserMothWise1,
						inActiveUserMothWise1, startMonth, endMonth);

				resposne.setActiveUserMonthWise(activeUserMothWise1);
				resposne.setInActiveUserMonthWise(inActiveUserMothWise1);
				return resposne;
			} catch (BaseException e) {
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}}




	@Override
	public List<GetReportedUserListResponse> getReportedUserList(GetReportedUserListRequest getReportedUserListtRequest,
			UserDTO userDTO) {
		try {
			List<GetReportedUserListResponse> responseList = new ArrayList<>();
			Map<String, Boolean> groupInfo = userServiecImplHelper.getGroupInfo(getReportedUserListtRequest.getCommunityId());
			List<ReportedUsers> reportedUsersList = reportedUsersRepository
					.findByCommunityId(getReportedUserListtRequest.getCommunityId());
			List<Long> userIds = userServiecImplHelper.collectReportedUserIds(reportedUsersList);

			// Get user names mapping
			Map<Long, String> userIdWithName = userServiecImplHelper.getUserIdWithName(userIds);

			// Process each reported user and their messages
			reportedUsersList.forEach(reportedUser -> {
				if (reportedUser.getUserReporterIdsWithMessages() != null) {
					reportedUser.getUserReporterIdsWithMessages().forEach((reportedMessage, groupMessages) -> {
						GetReportedUserListResponse response = userServiecImplHelper.createReportedUserResponse(reportedUser, reportedMessage,
								groupMessages, userIdWithName, groupInfo);
						responseList.add(response);
					});
				}
			});

			return responseList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	
	
	
	@Override
	public String changeUserRegistrationMapping(
			ChangeUserRegistrationMappingRequest changeUserRegistrationMappingRequest, UserDTO userDTO) {
		try {
			List<UserRegistrationInfo> userInfoList = userRegistrationInfoRepository
					.findByCommunityId(changeUserRegistrationMappingRequest.getCommunityId());

			for (UserRegistrationInfo info : userInfoList) {
				if (info != null && info.getRegistrationInfoList() != null) {
					userServiecImplHelper.processRegistrationInfoList(info, changeUserRegistrationMappingRequest);
				}
			}

			return "Data Updated";
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	
	
	
	
	private Query addCriteriasInQuery(Query query, FilterCriteriaBasedOnLocations locationFilter) {
		if (null != locationFilter) {
			if (null != locationFilter.getDistrict()) {
				query.addCriteria(Criteria.where("locationDetails.district").in(locationFilter.getDistrict()));
			} else if (null != locationFilter.getProvince()) {
				query.addCriteria(Criteria.where("locationDetails.province").in(locationFilter.getProvince()));
			} else if (null != locationFilter.getCountry()) {
				query.addCriteria(Criteria.where("locationDetails.country").in(locationFilter.getCountry()));
			}
		}
		return query;
	}

	public Map<String, Integer> getMonthWiseUsersCount(GetMonthWiseUsersCountRequest getMonthWiseUsersCountRequest) {
		if (getMonthWiseUsersCountRequest.getCommunityId() != null && getMonthWiseUsersCountRequest.getGlobalfilters().getDateFilter().getTo() != null
				&& getMonthWiseUsersCountRequest.getGlobalfilters().getDateFilter().getFrom()!=null) {
			Map<String, Integer> responseMap = new HashMap<>();
			Map<String, Integer> responseMap2 = new LinkedHashMap<>();
			DateFormatSymbols dateFormatSymbols = new DateFormatSymbols();
			Query q1 = new Query(
				    Criteria.where("communityId").is(getMonthWiseUsersCountRequest.getCommunityId())
				        .and("createdDate").gte(getMonthWiseUsersCountRequest.getGlobalfilters().getDateFilter().getFrom())
				        .lte(getMonthWiseUsersCountRequest.getGlobalfilters().getDateFilter().getTo())
				        .and("roleType").in("HealthWorker", "Applicant", "GuestUser")
				        .and("communicationDetails.channel").ne(null) 
				        .and("isActive").is(true)
				);

			q1.fields().include("createdDate");
			List<User> userList = mongoTemplate.find(q1, User.class);
			for (User userDate : userList) {
				String month = dateFormatSymbols.getShortMonths()[userDate.getCreatedDate().getMonth()];
				if (responseMap.containsKey(month)) {
					responseMap.put(month, responseMap.get(month) + 1);
				} else {
					responseMap.put(month, 1);
				}
			}
				for (String remainMonths : dateFormatSymbols.getShortMonths()) {
					if (!responseMap.containsKey(remainMonths)) {
						responseMap2.put(remainMonths, 0);
					} else {
						responseMap2.put(remainMonths, responseMap.get(remainMonths));
					}
				}
			responseMap2.remove("");
			return responseMap2;
		}
		throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

	}

	@Override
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


	@Override
	public GetTrendChartSummaryResponse getTrendChartSummary(GetTrendSummaryChartRequest getTrendSummaryChartRequest) {

	    GetTrendChartSummaryResponse getTrendChartSummaryResponse = new GetTrendChartSummaryResponse();
	    Map<String, Long> fortnightly = new TreeMap<>();
	    Map<String, Long> daily = new TreeMap<>();
	    if (getTrendSummaryChartRequest.getDaily()) {

	    	userServiecImplHelper.getCounterforUsers(getTrendSummaryChartRequest, daily, true);
	    }
	    else
	    {
	    	userServiecImplHelper.getCounterforUsers(getTrendSummaryChartRequest, fortnightly, false);
	    }

	    getTrendChartSummaryResponse.setDaily(daily);
	    getTrendChartSummaryResponse.setFortnightly(fortnightly);
	    return  getTrendChartSummaryResponse;
	}

	
	@Override
	public JSONArray getUserByUsername(AddUserForCommunityRequest addUserForCommunityRequest) {
		JSONArray responseArray = new JSONArray();
		try {
			User user = userRepository.findByUserName(addUserForCommunityRequest.getUserName());
			if(user != null)
				responseArray.add(user.getId());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseArray;
	}

	@Override
	public String skippedFlagUpdate(SkippedFlagUpdate skippedFlagUpdate) {
		// TODO Auto-generated method stub
		Query query = new Query(Criteria.where("_id").is(skippedFlagUpdate.getUserId()))
				.addCriteria(Criteria.where("communityId").is(skippedFlagUpdate.getCommunityId()));
		Update update = new Update();

		update.set("skip",true);

		mongoTemplate.updateMulti(query,update,User.class); 
		return "Skipped Flag Updated for User " ;
	}

	@Override
	public AssistedUsersFromPayloadResponse addAssistedUsersFromPayload(
	        AddOfflineAssistedUsersRequest addOfflineAssistedUsersRequest, UserDTO userDTO) {

	    AssistedUsersFromPayloadResponse response = new AssistedUsersFromPayloadResponse();
	    Long surveyCount = 0L;
	    Long serviceCount = 0L;

	    try {
	        if (addOfflineAssistedUsersRequest == null 
	                || addOfflineAssistedUsersRequest.getAssistedUsersFromPayloadRequestList() == null
	                || addOfflineAssistedUsersRequest.getAssistedUsersFromPayloadRequestList().isEmpty()) {
	            return response;
	        }

	        for (AssistedUsersFromPayloadRequest userPayload : addOfflineAssistedUsersRequest.getAssistedUsersFromPayloadRequestList()) {
	            Long userId = addApplicantIfNotRegistered(userPayload, userDTO);

	            // Process offline services
	            if (userId != null && userPayload.getOfflineService() != null && !userPayload.getOfflineService().isEmpty()) {
	                serviceCount += userServiecImplHelper.processOfflineServices(userPayload.getOfflineService(), userId, userDTO);
	            }

	            // Process offline surveys
	            if (userId != null && userPayload.getOfflineSurvey() != null && !userPayload.getOfflineSurvey().isEmpty()) {
	                surveyCount += userServiecImplHelper.processOfflineSurveys(userPayload.getOfflineSurvey(), userId, userDTO);
	            }
	        }

	        response.setMessage("Data Uploaded");
	        response.setSurveyCount(surveyCount);
	        response.setServiceCount(serviceCount);

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    
	    return response;
	}
	
	
	

	// Helper Method 1: Add an applicant if not already registered
	public Long addApplicantIfNotRegistered(AssistedUsersFromPayloadRequest userPayload, UserDTO userDTO) {
	    if (userPayload.getAlreadyRegistered()) {
	        return userPayload.getUserId();
	    }

	    AddApplicantRequest applicantRequest = new AddApplicantRequest();
	    applicantRequest.setCommunityId(userPayload.getCommunityId());
	    applicantRequest.setDeviceDetails(userPayload.getDeviceDetails());
	    applicantRequest.setProfile(userPayload.getProfile());
	    applicantRequest.setPreferredLanguageId(userPayload.getPreferredLanguageId());
	    applicantRequest.setHealthWorkerId(userPayload.getHealthWorkerId());

	    // Determine User Type based on registration info
	    if (userPayload.getRegistrationInfoList() != null 
	            && userPayload.getRegistrationInfoList().getRegistrationInfo() != null
	            && !userPayload.getRegistrationInfoList().getRegistrationInfo().isEmpty()) {
	        applicantRequest.setUserType(Constants.APPLICANT_ROLE);
	        applicantRequest.setRegistrationInfoList(userPayload.getRegistrationInfoList());
	    } else {
	        applicantRequest.setUserType(Constants.GUEST_ROLE);
	    }

	    applicantRequest.setCommunicationDetails(userPayload.getCommunicationDetails());

	    // Call the addApplicant method
	    AddApplicantResponse applicantResponse = addApplicant(applicantRequest, userDTO);
	    return (applicantResponse != null) ? applicantResponse.getUserId() : null;
	}
	

	@Override
	public LuckyDrawResponse selectLuckyDrawUser(LuckyDrawRequest luckydrawRequest) {
	    List<Long> userIds = luckydrawRequest.getUserIds();

	    LuckydrawUser luckydrawUser = luckydrawUsersRepository.findByCommunityId(luckydrawRequest.getCommunityId())
	            .orElse(new LuckydrawUser());

	    UserList userList = luckydrawUser.getUserIds();
	    if (userList == null) {
	        userList = new UserList();
	        userList.setSelectedUsers(new ArrayList<>()); 
	        userList.setNonSelectedUsers(new ArrayList<>()); 
	        luckydrawUser.setUserIds(userList);
	    }
	    List<Long> selectedUsers = userList.getSelectedUsers();
	    List<Long> nonSelectedUsers = userList.getNonSelectedUsers();

	    userIds.forEach(userId -> {
	        if (!nonSelectedUsers.contains(userId) && !selectedUsers.contains(userId)) {
	            nonSelectedUsers.add(userId);
	        }
	    });

	    nonSelectedUsers.removeAll(selectedUsers);

	    List<Long> luckyWinners = performRandomLuckyDraw(new ArrayList<>(nonSelectedUsers), 3);

	    selectedUsers.addAll(luckyWinners);
	    nonSelectedUsers.removeAll(luckyWinners);

	    luckydrawUsersRepository.save(luckydrawUser);

	    LuckyDrawResponse luckyDrawResponse = new LuckyDrawResponse(null);
	    luckyDrawResponse.setCommunityId(luckydrawRequest.getCommunityId());
	    luckyDrawResponse.setLuckyDrawUsers(selectedUsers);

	    return luckyDrawResponse;
	}

	 private List<Long> performRandomLuckyDraw(List<Long> users, int numberOfWinners) {
	        if (numberOfWinners >= users.size()) {
	            return users; 
	        }

	        List<Long> luckyWinners = new ArrayList<>();
	        Random random = new Random();

	        while (luckyWinners.size() < numberOfWinners) {
	            int randomIndex = random.nextInt(users.size());
	            Long selectedUser = users.get(randomIndex);

	            if (!luckyWinners.contains(selectedUser)) {
	                luckyWinners.add(selectedUser);
	            }
	        }

	        return luckyWinners;
	    }
	 
	 
		@Override
		public String updateGlobalForumUser(UpdateGLobalForumUserRequest updateUserRequest, UserDTO userDTO) {

			logger.info("UserServiceImpl - Inside updateGlobalForumUser method");

			try {

				if (userRepository.existsById(updateUserRequest.getUserId())) {

					User user = userRepository.findByIdAndCommunityId(updateUserRequest.getUserId(),
							updateUserRequest.getCommunityId());

					//user.setUserName(updateUserRequest.getUserName());
					user.setGlobalForumCountry(updateUserRequest.getCommunityCountry());
					Profile profile = new Profile();
					if (Objects.nonNull(user.getProfile())) {
						profile = user.getProfile();
					}
					if (updateUserRequest.getAvatar() != null) {
						profile.setAvtaar(updateUserRequest.getAvatar());
						// user.getProfile().setAvtaar(updateUserRequest.getAvatar());
					}
					
					if (updateUserRequest.getNickName() != null) {
						profile.setNickName(updateUserRequest.getNickName());
						// user.getProfile().setAvtaar(updateUserRequest.getAvatar());
					}
					user.setProfile(profile);
					save(user);

					Query updateQuery=new Query();
					updateQuery.addCriteria(new Criteria().andOperator(Criteria.where("userId").is(updateUserRequest.getUserId()),
							Criteria.where("communityId").is(updateUserRequest.getCommunityId())));
					Update update = new Update();
					
					if(updateUserRequest.getNickName() != null)
						update.set("userName",updateUserRequest.getNickName());
						//post.setUserName(updateUserForCountryRequest.getUserName());
					if(updateUserRequest.getAvatar() != null)
						update.set("avatar",updateUserRequest.getAvatar());
					if(updateUserRequest.getCommunityCountry() != null)
						update.set("country",updateUserRequest.getCommunityCountry());
					
					//for post
					mongoTemplate.updateMulti(updateQuery,update,PostStructure.class);
					//for Comments
					mongoTemplate.updateMulti(updateQuery,update,CommentStructure.class);
					
					return "User details Updated";
				}
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);

			} catch (BaseException e) {
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		}

		@Override
		public GetUserIdReferredDataResponse getUserIdReferredData(
				GetUserIdReferredDataRequest getUserIdReferredDataRequest, UserDTO userDTO) {
			logger.info("UserServiceImpl - Inside getUserIdReferredData method");
			GetUserIdReferredDataResponse response = new GetUserIdReferredDataResponse();
			Map<Long, String> userIdReferredNameMap = new HashMap<>();

			try {
				if (getUserIdReferredDataRequest.getCommunityId() == null) {
					throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
				}

				Translations translationsData = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(
						getUserIdReferredDataRequest.getCommunityId(), getUserIdReferredDataRequest.getLanguageId(),
						"Dashboard");

				if (translationsData == null
						|| !translationsData.getLabel().containsKey("UserReferredDataQuestionId")) {
					throw new BadRequestException("Label Not Found");
				}

				String userReferredDataQuestionId = translationsData.getLabel().get("UserReferredDataQuestionId");
				if (userReferredDataQuestionId == null || userReferredDataQuestionId.isEmpty()) {
					throw new BadRequestException("Data Not Found");
				}

				List<UserRegistrationInfo> userRegistrationDataList = userRegistrationInfoRepository
						.findByCommunityIdAndIsActiveIsTrue(getUserIdReferredDataRequest.getCommunityId());

				if (userRegistrationDataList.isEmpty()) {
					throw new BadRequestException("Data Not Found");
				}

				userServiecImplHelper.processUserRegistrations(userRegistrationDataList, userReferredDataQuestionId, userIdReferredNameMap);

				response.setUserIdReferredData(userIdReferredNameMap);
				return response;
			} catch (BaseException e) {
				logger.error(e);
				throw e;
			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		}

		@Override
		public JSONObject checkIfIndexUser(CheckSurveyBasedOnRegistration userCheckForIndexUser) {
		    try {
		        if (!userServiecImplHelper.isValidUserCheck(userCheckForIndexUser)) {
		            throw new BadRequestException(ErrorMessages.BAD_REQUEST);
		        }

		        JSONObject response = new JSONObject();
		        RoleSpecificContent role = userServiecImplHelper.getRoleForCommunity(userCheckForIndexUser.getCommunityId());
		        Map<String, List<String>> registrationQuestionSelectedOption = new HashMap<>();
		        userServiecImplHelper.getUserIndicatorData(userCheckForIndexUser.getCommunityId(), registrationQuestionSelectedOption);

		        for (String questionId : registrationQuestionSelectedOption.keySet()) {
		        	userServiecImplHelper.processQuestion(userCheckForIndexUser, registrationQuestionSelectedOption, questionId, response);
		        }

		        response.put("childIndexUserRoleId", role != null ? role.getRoleId() : null);
		        return response;
		    } catch (Exception ex) {
		        logger.error("Exception while checking index user {}", ex);
		        throw ex;
		    }
		}
		

		@Override
		public List<User> getChildUserofIndexUser(CheckSurveyBasedOnRegistration userCheckForIndexUser, UserDTO userDTO) {
			try {
				if(userCheckForIndexUser!=null && userCheckForIndexUser.getCommunityId()!=null && userCheckForIndexUser.getIndexUserId()!=null)
				{
							Query query= new Query(Criteria.where("communityId").is(userCheckForIndexUser.getCommunityId()))
									.addCriteria(Criteria.where("isActive").is(true))
									.addCriteria(Criteria.where("indexUserId").is(userCheckForIndexUser.getIndexUserId()));
							return mongoTemplate.find(query, User.class);
				}
				throw new BadRequestException(ErrorMessages.BAD_REQUEST); 
			}
			catch(Exception ex)
			{
				logger.error("Exception while Get Category Call {}",ex);
				throw ex;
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
				logger.error("Exception while Get Category Call {}",ex);
				throw ex;
			}
		}

		@Override
		public JSONObject validateIndexUser(CheckSurveyBasedOnRegistration userCheckForIndexUser) {
			try {
				if(userCheckForIndexUser!=null && userCheckForIndexUser.getCommunityId()!=null && userCheckForIndexUser.getUserId()!=null
						&& null != userCheckForIndexUser.getIndexUserId())
				{
					JSONObject response = new JSONObject();
					
					Query checkIndexUser =new Query(Criteria.where("communityId").is(userCheckForIndexUser.getCommunityId()))
							.addCriteria(Criteria.where("_id").is(userCheckForIndexUser.getIndexUserId()))
							.addCriteria(Criteria.where("isIndexUser").is(true))
							.addCriteria(Criteria.where("isActive").is(true));
					if(mongoTemplate.exists(checkIndexUser, User.class))
					{
						
						Query getRegistrationQuestion = new Query(Criteria.where("commonIdentifier").is("TBRegistrationNo"))
								.addCriteria(Criteria.where("communityId").is(userCheckForIndexUser.getCommunityId()))
								.addCriteria(Criteria.where("isActive").is(true));
						RegistrationQuestions registrationQuestion = mongoTemplate.findOne(getRegistrationQuestion,RegistrationQuestions.class);
						Long questionId = registrationQuestion.getQuestionId();
						
						
						Query getRoleId = new Query(Criteria.where("communityId").is(userCheckForIndexUser.getCommunityId()))
								.addCriteria(Criteria.where("roleName").is("Household Applicant"));
						RoleSpecificContent role = mongoTemplate.findOne(getRoleId,RoleSpecificContent.class);
						
							Query checkTBNumber= new Query(Criteria.where("communityId").is(userCheckForIndexUser.getCommunityId()))
									.addCriteria(Criteria.where("userId").is(userCheckForIndexUser.getIndexUserId()))
									.addCriteria(Criteria.where("registrationInfoList.registrationInfo")
											.elemMatch(Criteria.where("questionId").is(questionId).and("response").in(
													userCheckForIndexUser.getTbNumber()))
											);
							
							if(mongoTemplate.exists(checkTBNumber, UserRegistrationInfo.class))
							{
								response.put("isIndexUser", true);
								response.put("childIndexUserRoleId",role!=null? role.getRoleId():null);
								
								Query userSearch = new Query(Criteria.where("_id").is(userCheckForIndexUser.getUserId()))
										.addCriteria(Criteria.where("communityId").is(userCheckForIndexUser.getCommunityId()));
								Update update = new Update();

								update.set("selfOnboardedHousehold",true);

								mongoTemplate.updateMulti(userSearch,update,User.class); 
							}
							else
							{
								response.put("isIndexUser", false);
								response.put("errorMessage","Provided user Id is Index user but his TB Number didn't match");
							}
							return response;
					}
					else
					{
						response.put("isIndexUser", false);
					}
					return response;
				}
				throw new BadRequestException(ErrorMessages.BAD_REQUEST); 
			}
			catch(Exception ex)
			{
				logger.error("Exception while Get Category Call {}",ex);
				throw ex;
			}
		}
		
		@Override
		public List<GetRegAdminByCommunityIdResponse> getRegAdminByCommunityId(GetRegAdminByCommunityRequest getRegAdminByCommunityRequest, ResponseDTO<List<GetRegAdminByCommunityIdResponse>> responseDTO) {
		    try {
		        // Validate the request object
		        if (userServiecImplHelper.isValidRequest(getRegAdminByCommunityRequest)) {
		            List<Long> roleIds = userServiecImplHelper.getRoleIdsByCommunityId(getRegAdminByCommunityRequest.getCommunityId());
		            List<User> userList = userServiecImplHelper.getUsersByRoleIdsAndCommunity(roleIds, getRegAdminByCommunityRequest);
		            responseDTO.setDataSize(userList.size());

		            if (userServiecImplHelper.shouldApplyLimit(getRegAdminByCommunityRequest)) {
		            	userServiecImplHelper.applyPagination(getRegAdminByCommunityRequest);
		            }

		            userList = userServiecImplHelper.fetchUsersWithPagination(getRegAdminByCommunityRequest, roleIds);

		            // Get user registration info
		            Map<Long, UserRegistrationInfo> userRegMap = userServiecImplHelper.getUserRegistrationInfo(userList);

		            // Map users to response objects
		            List<GetRegAdminByCommunityIdResponse> responseList = userServiecImplHelper.mapUsersToResponse(userList, userRegMap);

		            responseDTO.setData(responseList);
		            return responseList;
		        }
		        throw new BadRequestException(ErrorMessages.BAD_REQUEST);
		    } catch (Exception ex) {
		        logger.error("Exception while fetching registration admin data {}", ex);
		        throw ex;
		    }
		}
		
		
		@Override
		public String updateQuestionResponses(UpdateQuestionResponsesRequest request) {
//			List<UserRegistrationInfo> registrationInfoList = userRegistrationInfoRepository
//					.findByCommunityId(request.getCommunityId());
			userAggeratedAsyncImpl.updateQuestionResponse(request);
						return "Responses updated successfully for communityId: " + request.getCommunityId();
		}

	    @Scheduled(cron = "0 0 0 * * ?")
	    public void resetDailyFlags() {
	    	if(isScheduled) {
	        List<TrackDailyData> dailyDataList = trackDailyDataRepository.findAll();

	        for (TrackDailyData dailyData : dailyDataList) {
	            dailyData.setIsCaseRaised(false);
	            dailyData.setIsUserOnboarded(false);
	            dailyData.setIsSurveyRaised(false);
	            dailyData.setLastUserUpdated(LocalDateTime.now()); 
	            dailyData.setLastCaseUpdated(LocalDateTime.now()); 
	            dailyData.setLastSurveyUpdated(LocalDateTime.now()); 
	            trackDailyDataRepository.save(dailyData);
	        }

	        //System.out.println("Daily flags reset completed at " + LocalDateTime.now());
	    }
	    }
		                       
	    @Override
	    public String resetAllDailyFlags(String communityId) {
	        String message = "Flags Reset";
	        List<TrackDailyData> trackDataList;

	        if (communityId != null && !communityId.isEmpty()) {
	            Optional<TrackDailyData> optionalTrackData = trackDailyDataRepository.findByCommunityId(communityId);
	            
	            if (optionalTrackData.isPresent()) {
	                trackDataList = Collections.singletonList(optionalTrackData.get()); 
	            } else {
	                return "No data found for the specified community";
	            }
	        } else {
	            trackDataList = trackDailyDataRepository.findAll();
	        }

	        if (trackDataList.isEmpty()) {
	            message = "No data found";
	        } else {
	            for (TrackDailyData trackDailyData : trackDataList) {
	                trackDailyData.setIsCaseRaised(false);
	                trackDailyData.setIsUserOnboarded(false);
	                trackDailyData.setIsSurveyRaised(false);
	                trackDailyData.setLastCaseUpdated(LocalDateTime.now());
	                trackDailyData.setLastUserUpdated(LocalDateTime.now());
	                trackDailyData.setLastSurveyUpdated(LocalDateTime.now());
	                
	                trackDailyDataRepository.save(trackDailyData);
	            }
	            message = "Flags Reset Successfully";
	        }

	        return message;
	    }

	    
		@Override
		public JSONObject updateUserRoleBasedonRegistration(CheckSurveyBasedOnRegistration userCheck) {
			try {
				if (userCheck != null && userCheck.getCommunityId() != null && userCheck.getUserId() != null) {
					JSONObject response = new JSONObject();
					Query getRoleId = new Query(Criteria.where("communityId").is(userCheck.getCommunityId()))
							.addCriteria(Criteria.where("comorbidRole").is(true));
					List<RoleSpecificContent> roles = mongoTemplate.find(getRoleId, RoleSpecificContent.class);

					for (RoleSpecificContent role : roles) {

						Query query = new Query();
						if (communityServiceImpl.nullCheckUserRegQuestions(
								role.getRoleSpecificFilters().getUserRegistrationFilterData())) {
							createCriteria(role.getRoleSpecificFilters().getUserRegistrationFilterData()
									.getUserRegQuestionOptionData(), query);
							query.addCriteria(Criteria.where("communityId").is(userCheck.getCommunityId()));
							query.addCriteria(Criteria.where("userId").is(userCheck.getUserId()));
							query.fields().include("userId");

							if (mongoTemplate.exists(query, UserAggregatedData.class)) {
								Query findUser = new Query(Criteria.where("_id").is(userCheck.getUserId()));
								response.put("updatedRoleId", role.getRoleId());
								Update update = new Update();

								update.set("roleId", role.getRoleId());

								mongoTemplate.updateMulti(findUser, update, User.class);
								break;
							}
						}

					}

					return response;
				}
				throw new BadRequestException(ErrorMessages.BAD_REQUEST);
			} catch (Exception ex) {
				logger.error("Exception while Get Category Call {}", ex);
				throw ex;
			}
		}
		
		@Override
		public BulkUserUploadResponse processUserUpload(
	            MultipartFile file, 
	            String communityId) {
	        
	        logger.info("Starting memory-optimized bulk user upload for communityId: {}", communityId);
	        
	        List<UserUploadResult> results = new ArrayList<>();
	        AtomicInteger successCount = new AtomicInteger(0);
	        AtomicInteger failureCount = new AtomicInteger(0);
	        
	        // Role cache to avoid repeated DB queries
	        Map<String, MasterCommunityRole> roleCache = new HashMap<>();
	        
	        // Batch buffer for users
	        List<User> userBatch = new ArrayList<>(BATCH_SIZE);
	        
	        boolean isLargeFile = false;
	        
	        try (InputStream inputStream = file.getInputStream();
	             Workbook workbook = WorkbookFactory.create(inputStream)) {
	            
	            Sheet sheet = workbook.getSheetAt(0);
	            int totalRows = sheet.getPhysicalNumberOfRows();
	            
	            logger.info("Processing {} rows from Excel", totalRows);
	            
	            // For large files, don't store all results in memory
	            if (totalRows > MAX_RESULTS_IN_MEMORY) {
	                isLargeFile = true;
	                logger.warn("Large file detected ({} rows). Only storing summary data.", totalRows);
	            }
	            
	            // Skip header row, start from row 1
	            for (int i = 1; i < totalRows; i++) {
	                Row row = sheet.getRow(i);
	                
	                if (row == null) {
	                    continue;
	                }
	                
	                // Process row and get result
	                UserUploadResult result = processRowOptimized(
	                    row, i + 1, communityId, roleCache, userBatch);
	                
	                if (result.isSuccess()) {
	                    successCount.incrementAndGet();
	                } else {
	                    failureCount.incrementAndGet();
	                }
	                
	                // Store result only for small files or if failed
	                if (!isLargeFile || !result.isSuccess()) {
	                    results.add(result);
	                } else {
	                    // For large files, only keep failed results to save memory
	                    result = null; // Allow GC to collect
	                }
	                
	                // Batch insert when batch is full
	                if (userBatch.size() >= BATCH_SIZE) {
	                    saveBatch(userBatch);
	                    userBatch.clear(); // Clear for next batch
	                    
	                    // Log progress
	                    if (i % 500 == 0) {
	                        logger.info("Processed {} rows. Success: {}, Failed: {}", 
	                            i, successCount.get(), failureCount.get());
	                    }
	                }
	            }
	            
	            // Save remaining users in batch
	            if (!userBatch.isEmpty()) {
	                saveBatch(userBatch);
	                userBatch.clear();
	            }
	            
	            logger.info("Bulk upload completed. Success: {}, Failed: {}", 
	                successCount.get(), failureCount.get());
	            
	            // Send email report asynchronously to avoid blocking
	                sendUploadReportAsync(results, communityId, file.getOriginalFilename(), successCount.get(), failureCount.get(), isLargeFile);
	            
	            boolean allSuccess = failureCount.get() == 0;
	            String message = String.format("Processed %d users. Success: %d, Failed: %d", 
	                successCount.get() + failureCount.get(), successCount.get(), failureCount.get());
	            
	            // Clear results for large files after processing
	            if (isLargeFile && allSuccess) {
	                results.clear();
	                results.add(createSummaryResult(successCount.get(), failureCount.get()));
	            }
	            
	            return new BulkUserUploadResponse(allSuccess, message, results, 
	                Map.of("total", successCount.get() + failureCount.get(), 
	                       "success", successCount.get(), 
	                       "failed", failureCount.get()));
	            
	        } catch (Exception e) {
	            logger.error("Error processing Excel file", e);
	            return new BulkUserUploadResponse(false, "Error processing file: " + e.getMessage(), 
	                results, null);
	        } finally {
	            // Explicit cleanup
	            userBatch.clear();
	            roleCache.clear();
	            System.gc(); // Suggest garbage collection
	        }
	    }
	    
	    /**
	     * Optimized row processing with role caching
	     */
	    private UserUploadResult processRowOptimized(
	            Row row, 
	            int rowNumber, 
	            String communityId,
	            Map<String, MasterCommunityRole> roleCache,
	            List<User> userBatch) {
	        
	        UserUploadResult result = new UserUploadResult();
	        result.setRowNumber(rowNumber);
	        
	        try {
	            // Extract data from cells efficiently
	            String userName = getCellValueAsString(row.getCell(USERNAME_COLUMN));
	            String password = getCellValueAsString(row.getCell(PASSWORD_COLUMN));
	            String roleName = getCellValueAsString(row.getCell(ROLENAME_COLUMN));
	            
	            result.setUserName(userName);
	            result.setRoleName(roleName);
	            
	            // Quick validation
	            if (userName == null || userName.trim().isEmpty()) {
	                result.setSuccess(false);
	                result.setErrorMessage("Username is required");
	                return result;
	            }
	            
	            if (password == null || password.trim().isEmpty()) {
	                result.setSuccess(false);
	                result.setErrorMessage("Password is required");
	                return result;
	            }
	            
	            if (roleName == null || roleName.trim().isEmpty()) {
	                result.setSuccess(false);
	                result.setErrorMessage("Role name is required");
	                return result;
	            }
	            
	            // Check if user already exists (in-memory check first if possible)
	            if (userRepository.existsByUserNameAndCommunityId(userName, communityId)) {
	                result.setSuccess(false);
	                result.setErrorMessage("User already exists");
	                return result;
	            }
	            
	            // Get role from cache or fetch from DB
	            MasterCommunityRole role = roleCache.get(roleName);
	            if (role == null) {
	                role = masterCommunityRoleRepository.findByCommunityIdAndRoleName(communityId, roleName);
	                if (role == null) {
	                    result.setSuccess(false);
	                    result.setErrorMessage("Role not found: " + roleName);
	                    return result;
	                }
	                roleCache.put(roleName, role); // Cache for future use
	            }
	            
	            // Create user object and add to batch
	            User user = createUserOptimized(userName, password, communityId, role);
	            userBatch.add(user);
	            user.setFirstTimeLogin(false);
	            result.setUserId(user.getId());
	            result.setSuccess(true);
	            result.setErrorMessage("Queued for creation");
	            
	        } catch (Exception e) {
	            logger.error("Error processing row {}", rowNumber, e);
	            result.setSuccess(false);
	            result.setErrorMessage("Error: " + e.getMessage());
	        }
	        
	        return result;
	    }
	    
	    /**
	     * Batch save users to database
	     */
	    private void saveBatch(List<User> userBatch) {
	        if (userBatch.isEmpty()) {
	            return;
	        }
	        
	        try {
	            userRepository.saveAll(userBatch);
	            logger.debug("Saved batch of {} users", userBatch.size());
	        } catch (Exception e) {
	            logger.error("Error saving batch of users", e);
	            // Fallback: save one by one
	            for (User user : userBatch) {
	                try {
	                    userRepository.save(user);
	                } catch (Exception ex) {
	                    logger.error("Failed to save user: {}", user.getUserName(), ex);
	                }
	            }
	        }
	    }
	    
	    /**
	     * Create user object with minimal memory footprint
	     */
	    private User createUserOptimized(String userName, String password, 
	                                    String communityId, MasterCommunityRole role) {
	        LinkedList<String> passwordList = new LinkedList<>();
	        String hashedPassword = MD5Utils.md5Hex(password);
	        passwordList.add(hashedPassword);
	        
	        return new User(
	            SequenceGenerator.generateSequence(User.SEQUENCE_NAME),
	            userName,
	            communityId,
	            role.getId(),
	            role.getMasterRoleType().getRoleType(),
	            hashedPassword,
	            passwordList
	        );
	    }
	    
	    /**
	     * Extract cell value efficiently
	     */
	    private String getCellValueAsString(Cell cell) {
	        if (cell == null) {
	            return null;
	        }
	        
	        CellType cellType = cell.getCellType();
	        
	        if (cellType == CellType.STRING) {
	            return cell.getStringCellValue().trim();
	        } else if (cellType == CellType.NUMERIC) {
	            return String.valueOf((long) cell.getNumericCellValue());
	        } else if (cellType == CellType.BOOLEAN) {
	            return String.valueOf(cell.getBooleanCellValue());
	        } else if (cellType == CellType.FORMULA) {
	            return cell.getCellFormula();
	        }
	        
	        return null;
	    }
	    
	    /**
	     * Create summary result for large files
	     */
	    private UserUploadResult createSummaryResult(int successCount, int failureCount) {
	        UserUploadResult summary = new UserUploadResult();
	        summary.setRowNumber(0);
	        summary.setUserName("SUMMARY");
	        summary.setRoleName("N/A");
	        summary.setSuccess(true);
	        summary.setErrorMessage(String.format("Total: %d, Success: %d, Failed: %d (Detailed results not stored due to large file size)", 
	            successCount + failureCount, successCount, failureCount));
	        return summary;
	    }
	    
	    /**
	     * Async email sending to not block the response
	     */
	    @Async
	    public void sendUploadReportAsync(
	            List<UserUploadResult> results,
	            String communityId,
	            String filename,
	            int successCount,
	            int failureCount,
	            boolean isLargeFile) {
	        
	        try {
	            
	            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	            dateFormat.setTimeZone(TimeZone.getTimeZone("Africa/Johannesburg"));
	            String currentDate = dateFormat.format(new Date());
	            
	            StringBuilder bodyBuilder = new StringBuilder(8192); // Pre-allocate buffer
	            
	            // Email Header
	            bodyBuilder.append("<div style='font-family: Arial, sans-serif;'>");
	            bodyBuilder.append("<h2 style='color: #2c3e50;'>Bulk User Upload Report</h2>");
	            
	            bodyBuilder.append("<div style='background-color: #f8f9fa; padding: 15px; margin: 20px 0; border-radius: 5px;'>");
	            bodyBuilder.append("<p><b>Community ID:</b> ").append(communityId).append("</p>");
	            bodyBuilder.append("<p><b>File Name:</b> ").append(filename).append("</p>");
	            bodyBuilder.append("<p><b>Upload Date:</b> ").append(currentDate).append("</p>");
	            bodyBuilder.append("</div>");
	            
	            // Summary Statistics
	            bodyBuilder.append("<div style='background-color: #e8f4f8; padding: 15px; margin: 20px 0; border-radius: 5px;'>");
	            bodyBuilder.append("<h3 style='margin-top: 0;'>Summary</h3>");
	            bodyBuilder.append("<p><b>Total Rows Processed:</b> ").append(successCount + failureCount).append("</p>");
	            bodyBuilder.append("<p style='color: #28a745;'><b>✅ Successfully Created:</b> ").append(successCount).append("</p>");
	            bodyBuilder.append("<p style='color: #dc3545;'><b>❌ Failed:</b> ").append(failureCount).append("</p>");
	            
	            if (isLargeFile) {
	                bodyBuilder.append("<p style='color: #856404; background-color: #fff3cd; padding: 10px; border-radius: 3px;'>");
	                bodyBuilder.append("<b>Note:</b> Large file detected. Only failed entries are shown below.");
	                bodyBuilder.append("</p>");
	            }
	            bodyBuilder.append("</div>");
	            
	            // Only show detailed table if not too large
	            if (!results.isEmpty() && results.size() < 500) {
	                appendDetailedTable(bodyBuilder, results);
	            }
	            
	            // Failed Users Section (always show if any)
	            if (failureCount > 0) {
	                appendFailedUsers(bodyBuilder, results);
	            }
	            
	            // Footer
	            bodyBuilder.append("<div style='margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd;'>");
	            bodyBuilder.append("<p style='color: #6c757d; font-size: 12px;'>");
	            bodyBuilder.append("This is an automated email. Please do not reply.");
	            bodyBuilder.append("</p>");
	            bodyBuilder.append("</div>");
	            bodyBuilder.append("</div>");
	            
	            // Send Email
	            MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(
		                "imonitor@duretechnologies.com",
		                "ivan.rodriques@duretechnologies.com,anil.kumar@duretechnologies.com",
		                null,
		                "Bulk User Upload Report - " + communityId,
		                bodyBuilder.toString()
		            );
	            
	            sendgridMailUtility.sendEmail(mailUtilityDTO);
	            logger.info("Bulk user upload report email sent successfully");
	            
	        } catch (Exception e) {
	            logger.error("Failed to send bulk user upload report email", e);
	        }
	    }
	    
	    /**
	     * Append detailed table to email (memory efficient)
	     */
	    private void appendDetailedTable(StringBuilder bodyBuilder, List<UserUploadResult> results) {
	        bodyBuilder.append("<h3>Detailed Results</h3>");
	        bodyBuilder.append("<table border='1' cellpadding='8' cellspacing='0' style='border-collapse: collapse; width: 100%;'>");
	        
	        bodyBuilder.append("<tr style='background-color:#2c3e50; color: white;'>")
	            .append("<th>Row #</th>")
	            .append("<th>Username</th>")
	            .append("<th>Role Name</th>")
	            .append("<th>Status</th>")
	            .append("<th>Message</th>")
	            .append("</tr>");
	        
	        for (UserUploadResult result : results) {
	            String rowColor = result.isSuccess() ? "#d4edda" : "#f8d7da";
	            String statusIcon = result.isSuccess() ? "✅" : "❌";
	            
	            bodyBuilder.append("<tr style='background-color:").append(rowColor).append(";'>")
	                .append("<td>").append(result.getRowNumber()).append("</td>")
	                .append("<td>").append(result.getUserName() != null ? result.getUserName() : "-").append("</td>")
	                .append("<td>").append(result.getRoleName() != null ? result.getRoleName() : "-").append("</td>")
	                .append("<td>").append(statusIcon).append("</td>")
	                .append("<td>").append(result.getErrorMessage()).append("</td>")
	                .append("</tr>");
	        }
	        
	        bodyBuilder.append("</table>");
	    }
	    
	    /**
	     * Append failed users section
	     */
	    private void appendFailedUsers(StringBuilder bodyBuilder, List<UserUploadResult> results) {
	        bodyBuilder.append("<div style='margin-top: 20px; padding: 15px; background-color: #f8d7da; border-radius: 5px;'>");
	        bodyBuilder.append("<h3 style='color: #721c24; margin-top: 0;'>Failed Entries</h3>");
	        bodyBuilder.append("<ul>");
	        
	        results.stream()
	            .filter(r -> !r.isSuccess())
	            .limit(100) // Limit to first 100 failures
	            .forEach(result -> {
	                bodyBuilder.append("<li>Row ")
	                    .append(result.getRowNumber())
	                    .append(" - <b>")
	                    .append(result.getUserName() != null ? result.getUserName() : "N/A")
	                    .append("</b>: ")
	                    .append(result.getErrorMessage())
	                    .append("</li>");
	            });
	        
	        bodyBuilder.append("</ul>");
	        bodyBuilder.append("</div>");
	    }
		
		
		
		
		
		
}
	