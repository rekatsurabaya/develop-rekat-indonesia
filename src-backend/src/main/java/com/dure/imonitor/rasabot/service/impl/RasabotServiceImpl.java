package com.dure.imonitor.rasabot.service.impl;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.cases.pojo.ResponseExtension;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.cms.repos.ContentDataRepository;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.repos.ServerConfigurationRepo;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.rasabot.model.Botchitchat;
import com.dure.imonitor.rasabot.model.BroadcastNotificationStatus;
import com.dure.imonitor.rasabot.model.CmsTags;
import com.dure.imonitor.rasabot.model.DateRangeValidator;
import com.dure.imonitor.rasabot.model.Events;
import com.dure.imonitor.rasabot.model.ExcelReportData;
import com.dure.imonitor.rasabot.model.ModuleWiseUsage;
import com.dure.imonitor.rasabot.model.ParseData;
import com.dure.imonitor.rasabot.model.RasaConversations;
import com.dure.imonitor.rasabot.model.WeeklyUserUsageChartData;
import com.dure.imonitor.rasabot.repos.BotchitchatRepo;
import com.dure.imonitor.rasabot.repos.BroadcastNotificationStatusRepository;
import com.dure.imonitor.rasabot.repos.CmsTagRepository;
import com.dure.imonitor.rasabot.repos.ModuleWiseUsageRepository;
import com.dure.imonitor.rasabot.repos.RasaConversationsRepository;
import com.dure.imonitor.rasabot.repos.WeeklyUserUsageChartDataRepository;
import com.dure.imonitor.rasabot.request.AddCMSTagsRequest;
import com.dure.imonitor.rasabot.request.CaseFeedbackRequest;
import com.dure.imonitor.rasabot.request.ChangeBroadcastStatusRequest;
import com.dure.imonitor.rasabot.request.ChatAnalysisRequest;
import com.dure.imonitor.rasabot.request.DeactivateReminderRequest;
import com.dure.imonitor.rasabot.request.ExecuteBotDataJobRequest;
import com.dure.imonitor.rasabot.request.GetBubbleDashboardChartsDataRequest;
import com.dure.imonitor.rasabot.request.GetCMSTagsByContentIdRequest;
import com.dure.imonitor.rasabot.request.GetCMSTagsRequest;
import com.dure.imonitor.rasabot.request.GetCaseSurveyInfoRequest;
import com.dure.imonitor.rasabot.request.GetChitChatBotCountRequest;
import com.dure.imonitor.rasabot.request.GetChitChatBotDataRequest;
import com.dure.imonitor.rasabot.request.GetDashboardChartsDataRequest;
import com.dure.imonitor.rasabot.request.GetMonthDashboardChartDataRequest;
import com.dure.imonitor.rasabot.request.GetMontlyModuleWiseUsageDataRequest;
import com.dure.imonitor.rasabot.request.GetReminderRequest;
import com.dure.imonitor.rasabot.request.GetWeeklyDashboardChartDataRequest;
import com.dure.imonitor.rasabot.request.RasaUserListRequest;
import com.dure.imonitor.rasabot.request.UpdateCMSTagsRequest;
import com.dure.imonitor.rasabot.request.UserChatRequest;
import com.dure.imonitor.rasabot.response.CaseListDetailsForServiceRasaBot;
import com.dure.imonitor.rasabot.response.ChatAnalysisResponse;
import com.dure.imonitor.rasabot.response.ChatResponse;
import com.dure.imonitor.rasabot.response.CmsTagData;
import com.dure.imonitor.rasabot.response.GetBubbleDashboardChartsDataResponse;
import com.dure.imonitor.rasabot.response.GetCMSTagsResponse;
import com.dure.imonitor.rasabot.response.GetCaseSurveyInfoResponse;
import com.dure.imonitor.rasabot.response.GetChitChatBotDataResponse;
import com.dure.imonitor.rasabot.response.GetMontlyModuleWiseUsageDataResponse;
import com.dure.imonitor.rasabot.response.GetReminderResponse;
import com.dure.imonitor.rasabot.response.GetWeeklyDashboardChartDataResponse;
import com.dure.imonitor.rasabot.response.GetWeeklyUserUsageResponse;
import com.dure.imonitor.rasabot.response.MasterServiceDetailsResponse;
import com.dure.imonitor.rasabot.response.MasterSurveyDetailsResponse;
import com.dure.imonitor.rasabot.response.NonReportedCasesAndSurvey;
import com.dure.imonitor.rasabot.response.RasaUserChatResponse;
import com.dure.imonitor.rasabot.response.RasaUserListResponse;
import com.dure.imonitor.rasabot.response.ReminderDetails;
import com.dure.imonitor.rasabot.response.ReportedCasesAndSurvey;
import com.dure.imonitor.rasabot.response.SurveyDetailsForRasaBot;
import com.dure.imonitor.rasabot.response.UserChatResponse;
import com.dure.imonitor.rasabot.service.RasabotService;
import com.dure.imonitor.social.model.CalendarReminders;
import com.dure.imonitor.social.model.DaywiseReminders;
import com.dure.imonitor.social.repos.CalendarReminderRepository;
import com.dure.imonitor.social.repos.DaywiseRemindersRepository;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.repos.UserRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.mongodb.BasicDBObject;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class RasabotServiceImpl implements RasabotService{
	
	@Autowired
	CaseSetServiceRepository caseSetServiceRepository;
	
	@Autowired
	CaseSetSurveyRepository caseSetSurveyRepository;
	
	@Autowired
	MasterServiceRepository masterServiceRepository;
	
	@Autowired
	MasterSurveyRepository masterSurveyRepository;
	@Autowired
	BotchitchatRepo botchitchatRepo; 
	
	@Autowired
	UserRepository userRepository;
	
	@Autowired
	AIBotDataJob aIBotDataJob;

	@Autowired
	private BroadcastNotificationStatusRepository broadcastNotificationStatusRepository;
	
	@Autowired
	private CalendarReminderRepository calendarReminderRepository;
	
	@Autowired
	private DaywiseRemindersRepository daywiseRemindersRepository;

	@Autowired
	private CmsTagRepository cmsTagRepository;
	
	@Autowired
	private ContentDataRepository contentDataRepository;
	
	@Autowired
	private MasterChannelTypeRepository masterChannelTypeRepository;
	
	@Autowired
	private RasaConversationsRepository rasaConversationsRepository;
	
	@Autowired
	private CommunityRepository communityRepository;
	
	@Value("${rasa.chat.report:null}")
	private String rasapath;
	
	@Autowired
	private WeeklyUserUsageChartDataRepository weeklyUserUsageChartDataRepository;
	
	@Autowired
	private FileToByteArray fileToByteArray;
	
	@Autowired
	MongoTemplate mongoTemplate;
	
	@Value("${firebase.rasabot.serviceAccount:null}")
	private String firebaseBotServiceAccount;
	
	@Value("${firebase.rasabot.serviceURL:null}")
	private String firebaseBotServiceURL;
	
	@Autowired
	private ModuleWiseUsageRepository moduleWiseUsageRepository;
	
	@Autowired
	private ServerConfigurationRepo serverConfigurationRepo;

	@Autowired
	private CaseSetService caseSetService;
	
	private static final Logger logger = LogManager.getLogger(RasabotServiceImpl.class);
	
	@Override
	public GetCaseSurveyInfoResponse getCaseSurveyInfo(@Valid GetCaseSurveyInfoRequest getCaseSurveyInfoRequest,
			UserDTO userDTO) {
	
		logger.info("RasabotServiceImpl - Inside getCaseSurveyInfo method");
	 	
		try {
	 		GetCaseSurveyInfoResponse getCaseSurveyInfoResponse = new GetCaseSurveyInfoResponse();
	 		List<CaseSetForService> casesList = new ArrayList<CaseSetForService>();
	 		List<CaseSetSurvey> surveyList = new ArrayList<CaseSetSurvey>();
	 		List<MasterService> nonReportedCasesList = new ArrayList<MasterService>();
	 		List<MasterSurvey> nonReportedSurveyList = new ArrayList<MasterSurvey>();
	 		List<Long> reportedServiceIds = new ArrayList<Long>();
	 		List<Long> reportedSurveyIds = new ArrayList<Long>();
	 		
	 		ReportedCasesAndSurvey reportedList = new ReportedCasesAndSurvey();
	 		
	 		NonReportedCasesAndSurvey nonReportedList = new NonReportedCasesAndSurvey();
	 		
	 		if(getCaseSurveyInfoRequest.getCommunityId() != null && !getCaseSurveyInfoRequest.getCommunityId().isEmpty()){
	 			
	 			if(getCaseSurveyInfoRequest.getUserId() != null)
	 				getCaseSurveyInfoResponse.setUserId(getCaseSurveyInfoRequest.getUserId());
	 			
	 			getCaseSurveyInfoResponse.setCommunityId(getCaseSurveyInfoRequest.getCommunityId());
	 			
	 			if(getCaseSurveyInfoRequest.getSocialUID() != null)
	 				getCaseSurveyInfoResponse.setSocialUID(getCaseSurveyInfoRequest.getSocialUID());
	 			
	 				if(getCaseSurveyInfoRequest.getSocialUID() != null)
		 				casesList = caseSetServiceRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(getCaseSurveyInfoRequest.getCommunityId(),getCaseSurveyInfoRequest.getSocialUID());
	 				else	
	 					casesList = caseSetServiceRepository.findByCommunityIdAndUserIdAndIsActiveTrue(getCaseSurveyInfoRequest.getCommunityId(),getCaseSurveyInfoRequest.getUserId());
	 				
	 				if(Objects.nonNull(casesList)) {
	 					
	 					Map<String,List<CaseListDetailsForServiceRasaBot>> caseStatusMap = new HashMap<String,List<CaseListDetailsForServiceRasaBot>>();

	 					List<CaseListDetailsForServiceRasaBot> caseListDetailsForServiceList = new ArrayList<CaseListDetailsForServiceRasaBot>();
	 					
	 					List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndIsActiveTrue(getCaseSurveyInfoRequest.getCommunityId());


	 					Map<Long,String> serviceNameMapping = new HashMap<Long,String>();

	 					for(MasterService masterService : masterServiceList) {
	 						serviceNameMapping.put(masterService.getServiceId(), masterService.getName());
	 					}
	 					
	 					for (CaseSetForService caseSet : casesList) {
	 						
	 						if (caseStatusMap.containsKey(caseSet.getCaseStatus().getStatus()))
	 							caseListDetailsForServiceList = caseStatusMap.get(caseSet.getCaseStatus().getStatus());
	 						else
	 							caseListDetailsForServiceList = new ArrayList<CaseListDetailsForServiceRasaBot>();

	 						CaseListDetailsForServiceRasaBot caseListDetailsForServiceRasaBot = new CaseListDetailsForServiceRasaBot();
	 						caseListDetailsForServiceRasaBot.setCaseId(caseSet.getId());
	 						caseListDetailsForServiceRasaBot.setStatus(caseSet.getCaseStatus().getStatus());
	 						caseListDetailsForServiceRasaBot.setCreatedDate(caseSet.getCaseStatus().getCreatedDate());
	 						caseListDetailsForServiceRasaBot.setServiceId(caseSet.getServiceId());
	 						caseListDetailsForServiceRasaBot.setServiceName(serviceNameMapping.get(caseSet.getServiceId()));
	 						caseListDetailsForServiceRasaBot.setUserName(caseSet.getUserDetails() != null ? caseSet.getUserDetails().getUserName() : null);
	 						caseListDetailsForServiceRasaBot.setCaseReadByAdmin(caseSet.getCaseReadByAdmin());
	 						caseListDetailsForServiceRasaBot.setLanguageId(caseSet.getLanguageId());
	 						caseListDetailsForServiceRasaBot.setCaseStatusResponse(caseSet.getCaseStatus().getCaseStatusResponse() != null ? caseSet.getCaseStatus().getCaseStatusResponse().getComments() : "");
	 				        
	 						// Added by Aniket on 2906

	 						caseListDetailsForServiceRasaBot.setCaseStatus(caseSet.getCaseStatus());
	 						caseListDetailsForServiceRasaBot.setCaseHistory(caseSet.getCaseHistory() != null ? caseSet.getCaseHistory() : null);
	 						caseListDetailsForServiceRasaBot.setQuestionResponseList(questionResponseAnalysis(caseSet.getQuestionResponse()));
	 						caseListDetailsForServiceRasaBot.setCommunicationDetails(caseSet.getCommunicationDetails() != null ? caseSet.getCommunicationDetails() : null);
	 						caseListDetailsForServiceList.add(caseListDetailsForServiceRasaBot);
	 						caseStatusMap.put(caseSet.getCaseStatus().getStatus(), caseListDetailsForServiceList);
	 						
	 						if(!reportedServiceIds.contains(caseSet.getServiceId()))
	 							reportedServiceIds.add(caseSet.getServiceId());
	 					}
	 					reportedList.setCases(caseStatusMap);
	 				}
	 			
	 				if(getCaseSurveyInfoRequest.getSocialUID() != null)
		 				surveyList = caseSetSurveyRepository.findByCommunityIdAndSocialUIDAndIsActiveTrueAndUserIdIsNotNull(getCaseSurveyInfoRequest.getCommunityId(), getCaseSurveyInfoRequest.getSocialUID());
	 				else
	 					surveyList = caseSetSurveyRepository.findByCommunityIdAndUserIdAndIsActiveTrue(getCaseSurveyInfoRequest.getCommunityId(), getCaseSurveyInfoRequest.getUserId());
	 				
	 				
	 				List<SurveyDetailsForRasaBot> responseList = new ArrayList<SurveyDetailsForRasaBot>();
	 				for(CaseSetSurvey surveyInfo : surveyList) {
	 					
	 					SurveyDetailsForRasaBot SurveyDetailsForRasaBot = new SurveyDetailsForRasaBot(
	 							surveyInfo.getId(),surveyInfo.getLanguageId(),surveyInfo.getSurveyId(),
	 							surveyInfo.getSurveyName(),surveyInfo.getSurveyStatus(),surveyInfo.getCommunicationDetails());
	 					responseList.add(SurveyDetailsForRasaBot);
	 					
	 					if(!reportedSurveyIds.contains(surveyInfo.getId()))
	 						reportedSurveyIds.add(surveyInfo.getId());
	 				}
	 				reportedList.setSurvey(responseList);
	 				
	 			
	 			nonReportedCasesList = masterServiceRepository.findByCommunityIdAndServiceIdNotInAndIsActiveTrueOrderByCreatedDateDesc(getCaseSurveyInfoRequest.getCommunityId(),reportedServiceIds);
	 			
	 			List<MasterServiceDetailsResponse> masterServiceList = new ArrayList<MasterServiceDetailsResponse>();
	 			for(MasterService masterService : nonReportedCasesList) {
	 				
	 				MasterServiceDetailsResponse masterServiceDetailsResponse = new MasterServiceDetailsResponse(
	 						masterService.getServiceId(),masterService.getLanguageId(),masterService.getName(),masterService.getDescription(),
	 						masterService.getChannelType(),masterService.getIconUrl(),masterService.getSequenceId()
	 						);

	 				masterServiceList.add(masterServiceDetailsResponse);
	 			}
	 			
	 			nonReportedSurveyList = masterSurveyRepository.findByCommunityIdAndSurveyIdNotInAndIsActiveTrueOrderByCreatedDateDesc(getCaseSurveyInfoRequest.getCommunityId(),reportedSurveyIds);
	 			
	 			List<MasterSurveyDetailsResponse> masterSurveyList = new ArrayList<MasterSurveyDetailsResponse>();
	 			for(MasterSurvey masterSurvey : nonReportedSurveyList) {
	 				
	 				MasterSurveyDetailsResponse masterSurveyDetailsResponse = new MasterSurveyDetailsResponse(
	 						masterSurvey.getSurveyId(), masterSurvey.getLanguageId(),masterSurvey.getName(),masterSurvey.getDescription(),
	 						masterSurvey.getIconUrl(),masterSurvey.getSequenceId());

	 				masterSurveyList.add(masterSurveyDetailsResponse);
	 			}
	 			
	 			nonReportedList.setCases(masterServiceList);
	 			nonReportedList.setSurvey(masterSurveyList);
	 			
	 			getCaseSurveyInfoResponse.setReported(reportedList);
	 			getCaseSurveyInfoResponse.setNonReported(nonReportedList);
	 		}
	 		
	 		return getCaseSurveyInfoResponse;
        } catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
	}


	@Override
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public List<RasaUserChatResponse> userChatDetails(UserChatRequest userChatRequest, UserDTO userDTO) {

		logger.info("RasabotServiceImpl - Inside userChatDetails method");

		try {
			List<RasaUserChatResponse> userChatRepsonseList = new ArrayList<RasaUserChatResponse>();

			List<RasaConversations> rasaDetails = new ArrayList<RasaConversations>();

			if (userChatRequest.getUserId() != null)
				rasaDetails = rasaConversationsRepository.findBySenderId(userChatRequest.getUserId());
			else if(userChatRequest.getCommunityId() != null && rasaConversationsRepository.existsByCommunityId(userChatRequest.getCommunityId())) 
				rasaDetails = rasaConversationsRepository.findByCommunityId(userChatRequest.getCommunityId());
			else
				rasaDetails = rasaConversationsRepository.findAll();

			if (rasaDetails != null && rasaDetails.size() > 0) {
				
				for (RasaConversations rasaChatDetails : rasaDetails) {

					RasaUserChatResponse rasaUserChatResponse = new RasaUserChatResponse();

					rasaUserChatResponse.setUserId(rasaChatDetails.getSenderId());

					List<ChatResponse> chatResponseList = new ArrayList<ChatResponse>();
					for (Events event : rasaChatDetails.getEvents()) {
						ChatResponse chatResponse = new ChatResponse();

						if (event.getParse_data() != null && "user".equalsIgnoreCase(event.getEvent())) {
							ParseData parseData = event.getParse_data();
							chatResponse.setUserMessage(parseData.getText());
							chatResponse.setMessageId(parseData.getMessage_id());

							if (event.getTimestamp() != null) {

								Date dateFormat = new Date((long) (event.getTimestamp() * 1000L));
								// format of the date
								SimpleDateFormat jdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z");
								jdf.setTimeZone(TimeZone.getTimeZone("GMT"));
								String date = jdf.format(dateFormat);
								chatResponse.setTimeStamp(date);
							}
							if (parseData.getResponse_selector() != null) {

								HashMap<Object, Object> responseSelectorObj = (HashMap<Object, Object>) parseData
										.getResponse_selector();

								if (responseSelectorObj.containsKey("default")) {
									HashMap<Object, Object> defaultObject = (HashMap<Object, Object>) responseSelectorObj
											.get("default");
									if (defaultObject.containsKey("response")) {
										HashMap<Object, Object> responseObj = (HashMap<Object, Object>) defaultObject
												.get("response");

										if (responseObj.containsKey("response_templates")) {
											List responseArray = (List) responseObj.get("response_templates");

											HashMap<Object, Object> responseText = (HashMap<Object, Object>) responseArray
													.get(0);
											if (responseText.containsKey("text"))
												chatResponse.setBotResponse(responseText.get("text").toString());
										}

									}

								}

								chatResponseList.add(chatResponse);

							}
						}
					}

					rasaUserChatResponse.setChatResponse(chatResponseList);
					userChatRepsonseList.add(rasaUserChatResponse);
				}
			}
			return userChatRepsonseList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		} 
	}

	@Override
	public String saveCaseFeedback(CaseFeedbackRequest caseFeedbackRequest,UserDTO userDTO) {
	
		logger.info("RasabotServiceImpl - Inside saveCaseFeedback method");
		
		try {
			
			if(caseSetServiceRepository.existsByCommunityIdAndId(caseFeedbackRequest.getCommunityId(), caseFeedbackRequest.getCaseId())) {
			
			CaseSetForService caseSetForService = caseSetServiceRepository.findByIdAndCommunityId(caseFeedbackRequest.getCaseId(),caseFeedbackRequest.getCommunityId());

			CaseStatus caseStatus = caseSetForService.getCaseStatus();
			
			ResponseExtension responseExtension = new ResponseExtension();
			if(caseStatus.getCaseStatusResponse() != null)
				 responseExtension = caseStatus.getCaseStatusResponse();
			
			responseExtension.setReviews(caseFeedbackRequest.getReview());
			
			caseStatus.setCaseStatusResponse(responseExtension);
			
			caseSetForService.setCaseStatus(caseStatus);
			
			caseSetService.save(caseSetForService);
			
			return "Review submitted successfully";
			}

			throw new NotFoundException(ErrorMessages.CASE_FOR_SERVICE_NOT_FOUND);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<RasaUserListResponse> rasaUserList(RasaUserListRequest rasaUserListRequest, UserDTO userDTO) {
		
		logger.info("RasabotServiceImpl - Inside rasaUserList method");
		
		try {
			
			List<RasaConversations> rasaDetails = new ArrayList<RasaConversations>();
			
			if(rasaUserListRequest.getCommunityId() != null && rasaConversationsRepository.existsByCommunityId(rasaUserListRequest.getCommunityId())) 
				rasaDetails = rasaConversationsRepository.findByCommunityId(rasaUserListRequest.getCommunityId());
			else
				rasaDetails = rasaConversationsRepository.findAll();
			
			List<RasaUserListResponse> rasaUserList = new ArrayList<RasaUserListResponse>();
			
			for(RasaConversations rasaChatDetails : rasaDetails) {
			
				User user = new User();
				
			if(isNumber(rasaChatDetails.getSenderId())  && userRepository.existsById(Long.valueOf(rasaChatDetails.getSenderId()))) 
				 user = userRepository.findById(Long.valueOf(rasaChatDetails.getSenderId())).get();
			else if(userRepository.existsByCommunityIdAndSocialUID(rasaUserListRequest.getCommunityId(), rasaChatDetails.getSenderId())) 
				user = userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(rasaUserListRequest.getCommunityId(), rasaChatDetails.getSenderId());
			
			if(user != null && user.getId() != null) {
				RasaUserListResponse rasaUserListResponse = new RasaUserListResponse(rasaChatDetails.getSenderId(),user.getUserName() != null ? user.getUserName() : "",
						user.getProfile() != null ? user.getProfile() : null);
				
				rasaUserList.add(rasaUserListResponse);
				}
			}
			
			
			return rasaUserList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String ChangeBroadcastStatus(ChangeBroadcastStatusRequest changeBraodcastStatusRequest, UserDTO userDTO) {
		
		logger.info("RasabotServiceImpl - Inside ChangeBroadcastStatus method");
		
		try {
			BroadcastNotificationStatus broadcastNotificationStatus = new BroadcastNotificationStatus();
			
			
			if((changeBraodcastStatusRequest.getApplicantId() != null && broadcastNotificationStatusRepository.existsByCommunityIdAndUserIdAndApplicantIdAndBroadcastId(
					changeBraodcastStatusRequest.getCommunityId(),changeBraodcastStatusRequest.getUserId(),changeBraodcastStatusRequest.getApplicantId(),
					changeBraodcastStatusRequest.getBroadCastId())) || (changeBraodcastStatusRequest.getSocialUID() != null &&
							broadcastNotificationStatusRepository.existsByCommunityIdAndUserIdAndSocialUIDAndBroadcastId(
									changeBraodcastStatusRequest.getCommunityId(),changeBraodcastStatusRequest.getUserId(),changeBraodcastStatusRequest.getSocialUID(),
									changeBraodcastStatusRequest.getBroadCastId()))) {
			
				if(changeBraodcastStatusRequest.getApplicantId() != null)
				broadcastNotificationStatus = broadcastNotificationStatusRepository.findByCommunityIdAndUserIdAndApplicantIdAndBroadcastId(
						changeBraodcastStatusRequest.getCommunityId(),changeBraodcastStatusRequest.getUserId(),changeBraodcastStatusRequest.getApplicantId(),changeBraodcastStatusRequest.getBroadCastId());
				else if(changeBraodcastStatusRequest.getSocialUID() != null)
					broadcastNotificationStatus = broadcastNotificationStatusRepository.findByCommunityIdAndUserIdAndSocialUIDAndBroadcastId(
							changeBraodcastStatusRequest.getCommunityId(),changeBraodcastStatusRequest.getUserId(),changeBraodcastStatusRequest.getSocialUID(),changeBraodcastStatusRequest.getBroadCastId());
				
				broadcastNotificationStatus.setReadStatus(changeBraodcastStatusRequest.getReadStatus());
			
			
			}else {
				
				 broadcastNotificationStatus = new BroadcastNotificationStatus(SequenceGenerator.generateSequence(BroadcastNotificationStatus.SEQUENCE_NAME),
						 changeBraodcastStatusRequest.getCommunityId(),changeBraodcastStatusRequest.getUserId(),changeBraodcastStatusRequest.getApplicantId() != null ? changeBraodcastStatusRequest.getApplicantId() : null,
								 changeBraodcastStatusRequest.getSocialUID() != null ? changeBraodcastStatusRequest.getSocialUID() : null,changeBraodcastStatusRequest.getBroadCastId(),
						 changeBraodcastStatusRequest.getReadStatus());
			}
			
			broadcastNotificationStatusRepository.save(broadcastNotificationStatus);	
			
			return "Status changed successfully";
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	@Override
	public List<ChatAnalysisResponse> chatAnalysis(ChatAnalysisRequest chatAnalysisRequest,UserDTO userDTO) {
		
		logger.info("RasabotServiceImpl - Inside chatAnalysis method");
		
		try {
			List<ChatAnalysisResponse> chatAnalysisResponseList = new ArrayList<ChatAnalysisResponse>();		
			
			Set<String> userSet = new HashSet<String>();

			List<RasaConversations> rasaDetails = new ArrayList<RasaConversations>();

			if(chatAnalysisRequest.getCommunityId() != null && rasaConversationsRepository.existsByCommunityId(chatAnalysisRequest.getCommunityId())) 
				rasaDetails = rasaConversationsRepository.findByCommunityId(chatAnalysisRequest.getCommunityId());
			else
				rasaDetails = rasaConversationsRepository.findAll();
			
			Map<String,Set<String>> datewiseDetails = new HashMap<String,Set<String>>();
			
			if(rasaDetails != null && rasaDetails.size() > 0) {
		  
			 for(RasaConversations rasaChatDetails : rasaDetails) {
			 
			  for(Events event : rasaChatDetails.getEvents()) {
				 
				  
					Date dateFormat = new Date((long) (event.getTimestamp() *1000L)); 
					// format of the date
					SimpleDateFormat jdf = new SimpleDateFormat("yyyy-MM-dd");
					jdf.setTimeZone(TimeZone.getTimeZone("GMT"));
					String date = jdf.format(dateFormat);
					

				  if(datewiseDetails.containsKey(date)) 
					  userSet = datewiseDetails.get(date);
				  else
					  userSet = new HashSet<String>();

				  userSet.add(rasaChatDetails.getSenderId());
				  datewiseDetails.put(date,userSet);
			  }  
			 }

			 datewiseDetails.forEach((key,value)-> { chatAnalysisResponseList.add(new ChatAnalysisResponse((long) value.size(),key));});
		   		
		  }
			return chatAnalysisResponseList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public UserChatResponse reportGeneration(UserChatRequest userChatRequest, UserDTO userDTO) {
		
		logger.info("RasabotServiceImpl - Inside userChatDetails method");
		UserChatResponse userChatResponse = new UserChatResponse();
		
		
		try {
			List<ExcelReportData> excelReportDataList = new ArrayList<ExcelReportData>();

			List<RasaConversations> rasaDetails = new ArrayList<RasaConversations>();

			if (userChatRequest.getUserId() != null)
				rasaDetails = rasaConversationsRepository.findBySenderId(userChatRequest.getUserId());
			else if(userChatRequest.getCommunityId() != null && rasaConversationsRepository.existsByCommunityId(userChatRequest.getCommunityId())) 
				rasaDetails = rasaConversationsRepository.findByCommunityId(userChatRequest.getCommunityId());
			else
				rasaDetails = rasaConversationsRepository.findAll();
			

			if (rasaDetails != null && rasaDetails.size() > 0) {

				for (RasaConversations rasaChatDetails : rasaDetails) {

					for (Events event : rasaChatDetails.getEvents()) {

						ExcelReportData excelReportData = new ExcelReportData();

						excelReportData.setApplicantId(rasaChatDetails.getSenderId());

						if (event.getParse_data() != null && "user".equalsIgnoreCase(event.getEvent())) {
							ParseData parseData = event.getParse_data();

							excelReportData.setMessageId(parseData.getMessage_id());
							excelReportData.setUserMessage(parseData.getText());

							if (event.getTimestamp() != null) {

								Date dateFormat = new Date((long) (event.getTimestamp() * 1000L));
								// format of the date
								SimpleDateFormat jdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z");
								jdf.setTimeZone(TimeZone.getTimeZone("GMT"));
								String date = jdf.format(dateFormat);
								excelReportData.setTimeStamp(date);
							}
							if (parseData.getResponse_selector() != null) {

								HashMap<Object, Object> responseSelectorObj = (HashMap<Object, Object>) parseData
										.getResponse_selector();

								if (responseSelectorObj.containsKey("default")) {
									HashMap<Object, Object> defaultObject = (HashMap<Object, Object>) responseSelectorObj
											.get("default");
									if (defaultObject.containsKey("response")) {
										HashMap<Object, Object> responseObj = (HashMap<Object, Object>) defaultObject
												.get("response");

										if (responseObj.containsKey("response_templates")) {
											List responseArray = (List) responseObj.get("response_templates");

											HashMap<Object, Object> responseText = (HashMap<Object, Object>) responseArray
													.get(0);
											if (responseText.containsKey("text"))
												excelReportData.setBotResponse(responseText.get("text").toString());
										}

									}

								}

								excelReportDataList.add(excelReportData);

							}
						}
					}

				}
			}
			
			String filePath = excelGeneration(excelReportDataList);
			userChatResponse.setFilePath(filePath);
			userChatResponse.setFilePath(filePath != null ? fileToByteArray.encoder(filePath) : null);
			return userChatResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}}

	@Override
	public GetReminderResponse getReminderList(GetReminderRequest getReminderRequest,
			UserDTO userDTO) {
		
		logger.info("RasabotServiceImpl - Inside getReminderList method");
		
	 	
		try {
	 		
			List<CalendarReminders> reminderList = new ArrayList<CalendarReminders>();
			
			if(getReminderRequest.getSocialUID() != null && !getReminderRequest.getSocialUID().isEmpty())
				reminderList = calendarReminderRepository.findByCommunityIdAndSocialUIDAndIsactiveTrue(getReminderRequest.getCommunityId(),
						getReminderRequest.getSocialUID());
			else
				reminderList = calendarReminderRepository.findByCommunityIdAndUserIdAndIsactiveTrue(getReminderRequest.getCommunityId(),
								getReminderRequest.getUserId());
	 		
	 		GetReminderResponse getReminderResponse = new GetReminderResponse();
	 		
	 		List<Long> reminderIds =  new ArrayList<Long>();
	 		
	 		reminderList.stream().forEach(reminder -> reminderIds.add(reminder.getId()));
			
			List<DaywiseReminders> dayWiseReminders = daywiseRemindersRepository.findByReminderIdInAndIsactive(reminderIds,Boolean.TRUE);
			
			List<ReminderDetails> missedReminderList = new ArrayList<ReminderDetails>();
			
			List<ReminderDetails> upcomingReminderList = new ArrayList<ReminderDetails>();
			
			for(DaywiseReminders dayWiseReminder : dayWiseReminders) {
				
				CalendarReminders calendarReminder = calendarReminderRepository.findById(dayWiseReminder.getReminderId()).get();
				
				ReminderDetails reminderDetails = new ReminderDetails(calendarReminder.getId(), calendarReminder.getTitle(), calendarReminder.getDescription(),
						calendarReminder.getQuery(), dayWiseReminder.getTimeDuration(),calendarReminder.getUnit(),dayWiseReminder.getDate());
				
				if((dayWiseReminder.getIsTriggered() && !dayWiseReminder.getIsExecuted()) || (
						checkIfDateIsBeforeCurrentDate(reminderDetails.getDate(),reminderDetails.getTriggerTime(), calendarReminder.getCommunityId())))
					missedReminderList.add(reminderDetails);
				else
					upcomingReminderList.add(reminderDetails);
/*
				
				if(!dayWiseReminder.getIsTriggered() && !dayWiseReminder.getIsExecuted())
					upcomingReminderList.add(reminderDetails);*/
				
				
			}
			getReminderResponse.setMissedReminders(missedReminderList);
			getReminderResponse.setUpcomingReminders(upcomingReminderList);
			
	 		return getReminderResponse;
	 	
		} catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }

	 	}


	@Override
	public String deactivateReminder(DeactivateReminderRequest deactivateReminderRequest, UserDTO userDTO) {
		
		logger.info("RasabotServiceImpl - Inside deactivateReminder method");
	 	
		try {
			
			if(calendarReminderRepository.existsById(deactivateReminderRequest.getReminderId())) {
				
				CalendarReminders calendarReminder = calendarReminderRepository.findById(deactivateReminderRequest.getReminderId()).get();
				
				calendarReminder.setIsactive(deactivateReminderRequest.getIsactive());

				calendarReminderRepository.save(calendarReminder);
				
				List<DaywiseReminders> daywiseReminders = daywiseRemindersRepository.findByReminderId(deactivateReminderRequest.getReminderId());
				
				List<DaywiseReminders> updatedReminderList = new ArrayList<>();
				for(DaywiseReminders daywiseReminder : daywiseReminders) {
					daywiseReminder.setIsactive(deactivateReminderRequest.getIsactive());
					updatedReminderList.add(daywiseReminder);
				}
				daywiseRemindersRepository.saveAll(updatedReminderList);
				
				return DashboardMessages.DEACTIVATE_REMINDER;
				
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
			
		} catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }

	 	}
	
	@Override
	public String addCMSTags(AddCMSTagsRequest addCMSTagsRequest, UserDTO userDTO) {
		try {
			if(addCMSTagsRequest.getCommunityId() != null && addCMSTagsRequest.getContentId()!=0L && addCMSTagsRequest.getContentName() != null && (addCMSTagsRequest.getTags() != null && addCMSTagsRequest.getTags().size()>0)) {
//				if(contentDataRepository.existsByCommunityIdAndContentIdAndLanguageId(addCMSTagsRequest.getCommunityId(),addCMSTagsRequest.getContentId(), addCMSTagsRequest.getLanguageId() != null ? addCMSTagsRequest.getLanguageId() : 1)) {
					if(cmsTagRepository.existsByCommunityIdAndContentIdAndLanguageIdAndIsactiveTrue(addCMSTagsRequest.getCommunityId(),addCMSTagsRequest.getContentId(), addCMSTagsRequest.getLanguageId() != null ? addCMSTagsRequest.getLanguageId() : 1)) {
						CmsTags getCmsTags = cmsTagRepository.findByCommunityIdAndContentIdAndLanguageIdAndIsactiveTrue(addCMSTagsRequest.getCommunityId(),addCMSTagsRequest.getContentId(), addCMSTagsRequest.getLanguageId() != null ? addCMSTagsRequest.getLanguageId() : 1);
						CmsTags cmsTagsForUpdate = new CmsTags();
						cmsTagsForUpdate.setId(getCmsTags.getId());
						cmsTagsForUpdate.setCommunityId(addCMSTagsRequest.getCommunityId());
						cmsTagsForUpdate.setContentId(addCMSTagsRequest.getContentId());
						cmsTagsForUpdate.setContentName(addCMSTagsRequest.getContentName());
						if(addCMSTagsRequest.getTags() != null && addCMSTagsRequest.getTags().size()>0) {
							for(String tag : addCMSTagsRequest.getTags())
								if(!getCmsTags.getTags().contains(tag)) 
									getCmsTags.getTags().add(tag);
						}
						cmsTagsForUpdate.setTags(getCmsTags.getTags());
						cmsTagsForUpdate.setLanguageId(addCMSTagsRequest.getLanguageId() != null ? addCMSTagsRequest.getLanguageId() : 1);
						cmsTagsForUpdate.setIsactive(addCMSTagsRequest.getIsactive());
						cmsTagsForUpdate.setCreatedDate(getCmsTags.getCreatedDate());
						cmsTagsForUpdate.setLastModifiedDate(new Date());
						cmsTagRepository.save(cmsTagsForUpdate);
						return DashboardMessages.UPDATE_CMS_TAGS;
					}
					else {
						CmsTags cmsTags = new CmsTags(
								SequenceGenerator.generateSequence(CmsTags.SEQUENCE_NAME),
								addCMSTagsRequest.getCommunityId(), addCMSTagsRequest.getContentId(), addCMSTagsRequest.getContentName(), addCMSTagsRequest.getTags(),addCMSTagsRequest.getLanguageId() != null ? addCMSTagsRequest.getLanguageId() : 1, addCMSTagsRequest.getIsactive(), 
								new Date(), new Date());
						cmsTagRepository.save(cmsTags);
						return DashboardMessages.ADD_CMS_TAGS;
					}
					
				}
//				throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
	//		}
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
	public String updateCMSTags(UpdateCMSTagsRequest updateCMSTagsRequest, UserDTO userDTO) {
		try {
			if(updateCMSTagsRequest.getId() != 0L && updateCMSTagsRequest.getCommunityId() != null && updateCMSTagsRequest.getContentId()!=0L && updateCMSTagsRequest.getContentName() != null && (updateCMSTagsRequest.getTags() != null && updateCMSTagsRequest.getTags().size()>0)) {
//				if(contentDataRepository.existsByCommunityIdAndContentIdAndLanguageId(updateCMSTagsRequest.getCommunityId(),updateCMSTagsRequest.getContentId(), updateCMSTagsRequest.getLanguageId() != null ? updateCMSTagsRequest.getLanguageId() : 1)) {
					if(cmsTagRepository.existsByIdAndCommunityIdAndContentIdAndLanguageId(updateCMSTagsRequest.getId(),updateCMSTagsRequest.getCommunityId(),updateCMSTagsRequest.getContentId(), updateCMSTagsRequest.getLanguageId() != null ? updateCMSTagsRequest.getLanguageId() : 1)) {
						CmsTags cmsTags = cmsTagRepository.findByIdAndCommunityIdAndContentIdAndLanguageIdAndIsactiveTrue(updateCMSTagsRequest.getId(),updateCMSTagsRequest.getCommunityId(),updateCMSTagsRequest.getContentId(), updateCMSTagsRequest.getLanguageId() != null ? updateCMSTagsRequest.getLanguageId() : 1);
						List<String> tags= cmsTags.getTags();
						if(updateCMSTagsRequest.getTags() != null && updateCMSTagsRequest.getTags().size()>0) {
							for(String tag : updateCMSTagsRequest.getTags())
								if(!tags.contains(tag)) 
									tags.add(tag);
						}
						cmsTags = new CmsTags(updateCMSTagsRequest.getId(),
								updateCMSTagsRequest.getCommunityId(), updateCMSTagsRequest.getContentId(), updateCMSTagsRequest.getContentName(), tags,updateCMSTagsRequest.getLanguageId() != null ? updateCMSTagsRequest.getLanguageId() : 1, updateCMSTagsRequest.getIsactive(), 
								new Date(), new Date());
						cmsTagRepository.save(cmsTags);
						return DashboardMessages.UPDATE_CMS_TAGS;
					}
					throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
//				}
//				throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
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
	public GetCMSTagsResponse getCMSTags(GetCMSTagsRequest getCMSTagsRequest, UserDTO userDTO) {
		GetCMSTagsResponse getCMSTagsData = new GetCMSTagsResponse();
		List<CmsTagData> getCMSTagsResponse = new ArrayList<CmsTagData>();
		Map<Long,String> tagMap = new HashMap<Long,String>();
		List<String> relevantTag = new ArrayList<String>();
		List<String> sourceTag = new ArrayList<String>();
		try {
			if(getCMSTagsRequest.getCommunityId() != null) {
				CmsTags responseTags = cmsTagRepository.findByCommunityIdAndContentIdAndLanguageIdAndIsactiveTrue(getCMSTagsRequest.getCommunityId(),getCMSTagsRequest.getContentId(),getCMSTagsRequest.getLanguageId() != null ? getCMSTagsRequest.getLanguageId() : 1);
				if(responseTags != null) {
					getCMSTagsData.setSourceContentId(getCMSTagsRequest.getContentId());
					getCMSTagsData.setSourceContentName(responseTags.getContentName());
					for(String tag : responseTags.getTags()) {
						if(tag != null && !tag.isEmpty()) {
							sourceTag.add(tag);
							List<CmsTags> getCmsTags = cmsTagRepository.findByCommunityIdAndLanguageIdAndTagsRegexAndAndContentIdNotInAndIsactiveTrue(getCMSTagsRequest.getCommunityId(), getCMSTagsRequest.getLanguageId() != null ? getCMSTagsRequest.getLanguageId() : 1, tag,getCMSTagsRequest.getContentId());
								if(getCmsTags != null && getCmsTags.size() > 0) {
									for(CmsTags tagForResponse : getCmsTags) {
										if(!tagMap.containsKey(tagForResponse.getContentId())) {
												CmsTagData cmsTags = new CmsTagData();
												cmsTags.setContentId(tagForResponse.getContentId());
												cmsTags.setContentName(tagForResponse.getContentName());
												relevantTag = new ArrayList<String>();
												relevantTag.add(tag);
												cmsTags.setTags(relevantTag);
												tagMap.put(tagForResponse.getContentId(), tagForResponse.getContentName());
												getCMSTagsResponse.add(cmsTags);
										}
										else {
											for(CmsTagData cmsTags : getCMSTagsResponse) {
												if(cmsTags.getContentId().equals(tagForResponse.getContentId()) && !cmsTags.getTags().contains(tag)) {
													cmsTags.getTags().add(tag);
													int index = getIndexOfCMSTags(getCMSTagsResponse,cmsTags);
													getCMSTagsResponse.set(index, cmsTags);
												}
											}
										}
									}	
								}
							}
						}
					}
					getCMSTagsData.setSourceCmsTags(sourceTag);
					getCMSTagsData.setContentData(getCMSTagsResponse);
					return getCMSTagsData;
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


	private int getIndexOfCMSTags(List<CmsTagData> getCMSTagsResponse,CmsTagData cmsTags) {
		int index = 0;
		try {
			for(int i=0;i<getCMSTagsResponse.size();i++) {
				if(getCMSTagsResponse.get(i).getContentId().equals(cmsTags.getContentId())) {
					index = i;
					return index;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return index;
	}


	@Override
	public List<CmsTags> getAllCMSTagsByCommunityId(GetCMSTagsByContentIdRequest getCMSTagsByContentIdRequest,
			UserDTO userDTO) {
		List<CmsTags> responseTags = new ArrayList<CmsTags>();
		try {
			if(getCMSTagsByContentIdRequest.getCommunityId() != null) {
				List <CmsTags>listOfCmsTags = cmsTagRepository.findByCommunityIdAndLanguageIdAndIsactiveTrue(getCMSTagsByContentIdRequest.getCommunityId(),getCMSTagsByContentIdRequest.getLanguageId() != null ? getCMSTagsByContentIdRequest.getLanguageId():1);
				for(CmsTags cmsTags : listOfCmsTags) {
					responseTags.add(cmsTags);
				}
				return responseTags;
			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseTags;
	}
	

	@Override
	public JSONArray getDashboardChartsData(@Valid GetDashboardChartsDataRequest getDashboardChartsDataRequest,
			UserDTO userDTO) {
		JSONArray responseArray = new JSONArray();
		JSONArray jsonArray = new JSONArray();
		JSONObject jsonObject = new JSONObject();
		JSONObject responseObject = new JSONObject();
		JSONObject channelWiseRegistrationMonthObject = new JSONObject();
		JSONObject channelWiseRegistrationYearObject = new JSONObject();
		JSONObject regVsRepoUserMonthObject = new JSONObject();
		JSONObject regVsRepoUserYearObject = new JSONObject();
		JSONObject channelWiseUserRegistrationMonthObject = new JSONObject();
		JSONObject channelWiseUserRegistrationYearObject = new JSONObject();
		JSONObject yearMonthWise = new JSONObject();
		LocalDate curr=		LocalDate.now();
		int year = curr.getYear();
		LocalDate last=LocalDate.now().minusYears(1);
		

		try {
			if (getDashboardChartsDataRequest.getCommunityId() != null) {
				List<CaseSetForService> caseSetForServiceList = caseSetServiceRepository
						.findByCommunityIdAndIsActiveIsTrue(getDashboardChartsDataRequest.getCommunityId());
				if (caseSetForServiceList != null && caseSetForServiceList.size() > 0) {
					Set<String> socialChannels = new HashSet<String>();
					Set<Integer> uniqueYears = new HashSet<Integer>();
					Map<String, String> socialChannelMap = new HashMap<String, String>();
					for (CaseSetForService casesetService : caseSetForServiceList) {
						if (casesetService.getLastModifiedDate() != null) {
							uniqueYears.add(getYear(casesetService.getLastModifiedDate()));
						}
						boolean condition = casesetService.getCommunicationDetails() != null && casesetService.getCommunicationDetails().getChannel() != null
								&& !"".equalsIgnoreCase(casesetService.getCommunicationDetails().getChannel());
						if (condition) {
if (masterChannelTypeRepository.existsByChannelShortName(
							casesetService.getCommunicationDetails().getChannel())) {
						MasterChannelType masterChannelType = masterChannelTypeRepository
								.findByChannelShortName(
										casesetService.getCommunicationDetails().getChannel());
						socialChannels.add(masterChannelType.getChannelShortName());
						socialChannelMap.put(masterChannelType.getChannelShortName(),
								masterChannelType.getChannelName());
} else {
						socialChannels.add(casesetService.getCommunicationDetails().getChannel());
						socialChannelMap.put(casesetService.getCommunicationDetails().getChannel(),
								casesetService.getCommunicationDetails().getChannel());
}

}
					}
					String fromDate = "";
					String toDate = "";
					// if(socialChannels != null && socialChannels.size()>0) {
					List<Integer> month = new ArrayList<Integer>();
					month.add(Integer.valueOf("01"));
					month.add(Integer.valueOf("02"));
					month.add(Integer.valueOf("03"));
					month.add(Integer.valueOf("04"));
					month.add(Integer.valueOf("05"));
					month.add(Integer.valueOf("06"));
					month.add(Integer.valueOf("07"));
					month.add(Integer.valueOf("08"));
					month.add(Integer.valueOf("09"));
					month.add(Integer.valueOf("10"));
					month.add(Integer.valueOf("11"));
					month.add(Integer.valueOf("12"));
					/*				for (Integer reportingYear : uniqueYears) {
					channelWiseRegistrationMonthObject = new JSONObject();
						for (Integer monthInt : month) {
							fromDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt) + "-" + "01" + " "
									+ String.valueOf("00") + ":" + String.valueOf("00") + ":" + String.valueOf("00");
							DateFormat fromDateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							Date startDate = fromDateFormatter.parse(fromDate);
							if (monthInt.equals(Integer.valueOf("02")))
								toDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt) + "-" + "28"
										+ " " + String.valueOf("23") + ":" + String.valueOf("59") + ":"
										+ String.valueOf("59");
							else if (!monthInt.equals(Integer.valueOf("02")))
								toDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt) + "-" + "31"
										+ " " + String.valueOf("23") + ":" + String.valueOf("59") + ":"
										+ String.valueOf("59");

							DateFormat toDateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							Date endDate = toDateFormatter.parse(toDate);
							Iterator<String> values = socialChannels.iterator();
							jsonArray = new JSONArray();
							while (values.hasNext()) {
								String channel = values.next();
								jsonObject = new JSONObject();
								List<CaseSetForService> casesByChannelWiseList = caseSetServiceRepository
										.findByCommunityIdAndCommunicationDetails_ChannelAndAndIsActiveIsTrueAndLastModifiedDateBetween(
												getDashboardChartsDataRequest.getCommunityId(), channel, startDate,
												endDate);
								if (casesByChannelWiseList != null && casesByChannelWiseList.size() > 0)
									jsonObject.put(socialChannelMap.get(channel), casesByChannelWiseList.size());
								else
									jsonObject.put(socialChannelMap.get(channel), 0);

								jsonArray.add(jsonObject);
							}
							channelWiseRegistrationMonthObject.put(getMonthName(monthInt), jsonArray);
						}
						channelWiseRegistrationYearObject.put(reportingYear, channelWiseRegistrationMonthObject);
					}*/

					// Registration vs Reported User
					for (Integer reportingYear : uniqueYears) {
						regVsRepoUserMonthObject = new JSONObject();
						for (Integer monthInt : month) {
							
							fromDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt) + "-" + "01" + " "
									+ String.valueOf("00") + ":" + String.valueOf("00") + ":" + String.valueOf("00");
							DateFormat fromDateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							Date startDate = fromDateFormatter.parse(fromDate);
							if (monthInt.equals(Integer.valueOf("02")))
								toDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt+1) + "-" + "01"
										+ " " + String.valueOf("00") + ":" + String.valueOf("00") + ":"
										+ String.valueOf("00");
							else if (!monthInt.equals(Integer.valueOf("02")) && !monthInt.equals(Integer.valueOf("12")))
								toDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt+1) + "-" + "01"
										+ " " + String.valueOf("00") + ":" + String.valueOf("00") + ":"
										+ String.valueOf("00");
							else if (!monthInt.equals(Integer.valueOf("02")) && monthInt.equals(Integer.valueOf("12")))
								toDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt) + "-" + "31"
										+ " " + String.valueOf("23") + ":" + String.valueOf("59") + ":"
										+ String.valueOf("59");

							DateFormat toDateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							Date endDate = toDateFormatter.parse(toDate);
							jsonArray = new JSONArray();

							jsonObject = new JSONObject();

							if (getDashboardChartsDataRequest.getChannel() != null) {
								List<User> userList = userRepository
										.findByCommunityIdAndIsActiveTrueAndRoleTypeInAndCreatedDateBetween(
												getDashboardChartsDataRequest.getCommunityId(), Constants.APPLICANT_GUESTUSER_TYPE, startDate, endDate);
								List<CaseSetForService> casesByChannelWiseList = caseSetServiceRepository
										.findByCommunityIdAndCommunicationDetails_ChannelAndAndIsActiveIsTrueAndCreatedDateBetween(
												getDashboardChartsDataRequest.getCommunityId(),
												getDashboardChartsDataRequest.getChannel(), startDate, endDate);
								jsonObject.put("registrationCount",
										(userList != null && userList.size() > 0) ? userList.size() : 0);
								Set<Long> countOfReportedCount = new HashSet<>();
								for (CaseSetForService css : casesByChannelWiseList) {
									countOfReportedCount.add(css.getUserId());
								}
								jsonObject.put("reportedCount",
										(countOfReportedCount != null && countOfReportedCount.size() > 0)
												? countOfReportedCount.size()
												: 0);
								jsonArray.add(jsonObject);
							} else if (getDashboardChartsDataRequest.getChannel() == null) {
								List<User> userList = new LinkedList<>();
								
								if("6b35af9c8d47f9beebc5d0535dc09cd5".equals(getDashboardChartsDataRequest.getCommunityId()))
								{
									Query query = new Query(Criteria.where("communityId").is(getDashboardChartsDataRequest.getCommunityId()).and("isActive").is(true)
											.and("roleType").in(Constants.APPLICANT_GUESTUSER_TYPE).and("createdDate").gt(startDate).lt(endDate)
											.and("communicationDetails.channel").ne("whatsapp"));
									userList = mongoTemplate.find(query,User.class);
								}
								else
								{
									userList = userRepository
									.findByCommunityIdAndIsActiveTrueAndRoleTypeInAndCreatedDateBetween(
											getDashboardChartsDataRequest.getCommunityId(), Constants.APPLICANT_GUESTUSER_TYPE, startDate, endDate);
								}
								List<CaseSetForService> casesByChannelWiseList = caseSetServiceRepository
										.findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetween(
												getDashboardChartsDataRequest.getCommunityId(), startDate, endDate);
								jsonObject.put("registrationCount",
										(userList != null && userList.size() > 0) ? userList.size() : 0);
								Set<Long> countOfReportedCount = new HashSet<>();
								for (CaseSetForService css : casesByChannelWiseList) {
									countOfReportedCount.add(css.getUserId());
								}
								jsonObject.put("reportedCount",
										(countOfReportedCount != null && countOfReportedCount.size() > 0)
												? countOfReportedCount.size()
												: 0);
								jsonArray.add(jsonObject);
							}

							regVsRepoUserMonthObject.put(getMonthName(monthInt), jsonArray);
							LocalDate checkDate = LocalDate.of(reportingYear, monthInt, 01);				
							if(checkDate.isBefore(curr)&&checkDate.isAfter(last))
							{
							yearMonthWise.put(getMonthName(monthInt)+" "+reportingYear, jsonArray);
							}
							
						}
						regVsRepoUserYearObject.put(reportingYear, regVsRepoUserMonthObject);
					}
for(int i=1;i<=12;i++)
{
	LocalDate currDate = LocalDate.of(last.getYear(), i, 01);
	// LocalDate prevDate = LocalDate.of(last.getYear()-1, i, 01);
	jsonArray=new JSONArray();
	jsonObject=new JSONObject();
	jsonObject.put("registrationCount", 0);
	jsonObject.put("reportedCount", 0);
	jsonArray.add(jsonObject);
	if (currDate.isBefore(curr) && currDate.isAfter(last)) {
	
		if (!yearMonthWise.containsKey(getMonthName(i) + " " + last.getYear())) {
			yearMonthWise.put(getMonthName(i) + " " + last.getYear(), jsonArray);
		}
	} else {
		if (!yearMonthWise.containsKey(getMonthName(i) + " " + curr.getYear())) {
			yearMonthWise.put(getMonthName(i) + " " + curr.getYear(), jsonArray);

		}
	}

}

responseObject.put("channelwiseregistration", channelWiseRegistrationYearObject);
					responseObject.put("registrationvsregistration", regVsRepoUserYearObject);
					responseObject.put("socialChannels", socialChannelMap != null ? socialChannelMap : "");
					responseObject.put("monthYearWiseregistrationvsregistration", yearMonthWise);
					// }
				}
				/// User Registraion Using AI BOT

				/*List<User> userRegListUsingChannelName = new ArrayList<User>();
				List<User> userRegListUsingChannelShortName = new ArrayList<User>();
				List<User> userRegList = new ArrayList<User>();
				List<User> userRegWithChannelList = new ArrayList<User>();
				List<MasterChannelType> channelTypeList = masterChannelTypeRepository.findByIsactive(true);
				userRegList = userRepository
						.findByCommunityIdAndIsActiveIsTrue(getDashboardChartsDataRequest.getCommunityId());
				Set<Integer> userRegUniqueYears = new HashSet<Integer>();
				String fromDate = "";
				String toDate = "";
				if (userRegList != null && userRegList.size() > 0) {
					for (User userData : userRegList) {
						if (userData.getLastModifiedDate() != null)
							userRegUniqueYears.add(getYear(userData.getLastModifiedDate()));
					}
					List<Integer> month = new ArrayList<Integer>();
					month.add(Integer.valueOf("01"));
					month.add(Integer.valueOf("02"));
					month.add(Integer.valueOf("03"));
					month.add(Integer.valueOf("04"));
					month.add(Integer.valueOf("05"));
					month.add(Integer.valueOf("06"));
					month.add(Integer.valueOf("07"));
					month.add(Integer.valueOf("08"));
					month.add(Integer.valueOf("09"));
					month.add(Integer.valueOf("10"));
					month.add(Integer.valueOf("11"));
					month.add(Integer.valueOf("12"));
					for (Integer reportingYear : userRegUniqueYears) {
						channelWiseUserRegistrationMonthObject = new JSONObject();
						for (Integer monthInt : month) {
							fromDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt) + "-" + "01" + " "
									+ String.valueOf("00") + ":" + String.valueOf("00") + ":" + String.valueOf("00");
							DateFormat fromDateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							Date startDate = fromDateFormatter.parse(fromDate);
							if (monthInt.equals(Integer.valueOf("02")))
								toDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt) + "-" + "28"
										+ " " + String.valueOf("23") + ":" + String.valueOf("59") + ":"
										+ String.valueOf("59");
							else if (!monthInt.equals(Integer.valueOf("02")))
								toDate = String.valueOf(reportingYear) + "-" + String.valueOf(monthInt) + "-" + "31"
										+ " " + String.valueOf("23") + ":" + String.valueOf("59") + ":"
										+ String.valueOf("59");

							DateFormat toDateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							Date endDate = toDateFormatter.parse(toDate);
							jsonArray = new JSONArray();

							for (MasterChannelType channelType : channelTypeList) {
								jsonObject = new JSONObject();
								userRegWithChannelList = new ArrayList<User>();
								userRegListUsingChannelName = userRepository
										.findByCommunityIdAndCommunicationDetailLst_ChannelAndIsActiveIsTrueAndLastModifiedDateBetween(
												getDashboardChartsDataRequest.getCommunityId(),
												channelType.getChannelName(), startDate, endDate);

								if (userRegListUsingChannelName != null && userRegListUsingChannelName.size() > 0)
									userRegWithChannelList.addAll(userRegListUsingChannelName);

								userRegListUsingChannelShortName = userRepository
										.findByCommunityIdAndCommunicationDetailLst_ChannelAndIsActiveIsTrueAndLastModifiedDateBetween(
												getDashboardChartsDataRequest.getCommunityId(),
												channelType.getChannelShortName(), startDate, endDate);

								if (userRegListUsingChannelShortName != null
										&& userRegListUsingChannelShortName.size() > 0)
									userRegWithChannelList.addAll(userRegListUsingChannelShortName);

								if (userRegWithChannelList != null && userRegWithChannelList.size() > 0)
									jsonObject.put(channelType.getChannelName(), userRegWithChannelList.size());
								else
									jsonObject.put(channelType.getChannelName(), 0);

								jsonArray.add(jsonObject);

								channelWiseUserRegistrationMonthObject.put(getMonthName(monthInt), jsonArray);
							}
							channelWiseUserRegistrationYearObject.put(reportingYear,
									channelWiseUserRegistrationMonthObject);
						}
					}
				}
				responseObject.put("userchannelwiseregistration", channelWiseUserRegistrationYearObject);*/
				responseArray.add(responseObject);
				return responseArray;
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

	public String getMonthName(Integer month) {
		String monthName = "";
		Map<Integer, String> monthMap = monthNames();
		try {
			monthName = monthMap.get(month);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return monthName;
	}
	
	public Map<Integer,String> monthNames(){
		Map <Integer,String> month = new HashMap<Integer,String> ();
		try {
			month.put(1, "JAN");
			month.put(2, "FEB");
			month.put(3, "MAR");
			month.put(4, "APR");
			month.put(5, "MAY");
			month.put(6, "JUN");
			month.put(7, "JUL");
			month.put(8, "AUG");
			month.put(9, "SEP");
			month.put(10, "OCT");
			month.put(11, "NOV");
			month.put(12, "DEC");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return month;
	}
	
	
	public Integer getYear(Date lastModifiedDate) {
		Integer year = 0;
		try {
			year =Integer.parseInt(new SimpleDateFormat("yyyy").format(lastModifiedDate));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return year;
	}


	@Override
	public GetBubbleDashboardChartsDataResponse getBubbleDashboardChartsData(GetBubbleDashboardChartsDataRequest getBubbleDashboardChartsDataRequest ,
			UserDTO userDTO) {
		
	    logger.info("RasabotServiceImpl - Inside getBubbleDashboardChartsData method");

	    GetBubbleDashboardChartsDataResponse getBubbleDashboardChartsDataResponse = new GetBubbleDashboardChartsDataResponse();
		
	    try {
			HashMap<String, HashMap<String,Integer>> categoryWiseResponseData = new LinkedHashMap<String, HashMap<String,Integer>>();

			List<RasaConversations> rasaDetails = new ArrayList<RasaConversations>();
			
			if(getBubbleDashboardChartsDataRequest.getCommunityId() != null && rasaConversationsRepository.existsByCommunityId(getBubbleDashboardChartsDataRequest.getCommunityId())) 
				rasaDetails = rasaConversationsRepository.findByCommunityId(getBubbleDashboardChartsDataRequest.getCommunityId());
				
			HashMap<String,List<RasaConversations>> channelWiseDetails = new LinkedHashMap<String,List<RasaConversations>>();
			
			for(RasaConversations rasaConversations : rasaDetails) {
				
				User user = null;
				if(isNumber(rasaConversations.getSenderId())  && userRepository.existsById(Long.valueOf(rasaConversations.getSenderId()))) 
					 user = userRepository.findById(Long.valueOf(rasaConversations.getSenderId())).get();
				else if(userRepository.existsByCommunityIdAndSocialUID(rasaConversations.getCommunityId(), rasaConversations.getSenderId())) 
					user = userRepository.findByCommunityIdAndSocialUIDAndIsActiveTrue(rasaConversations.getCommunityId(), rasaConversations.getSenderId());
				
				String channel = "WebApp";
				
				if(user != null && user.getCommunicationDetails() != null && user.getCommunicationDetails().getChannel() != null)
					channel = user.getCommunicationDetails().getChannel();
				
				List<RasaConversations> conversationList = new ArrayList<RasaConversations>();
				
				if(channelWiseDetails.containsKey(channel))
					conversationList = channelWiseDetails.get(channel);
				
					conversationList.add(rasaConversations);
					channelWiseDetails.put(channel, conversationList);
					
			}
			
			for (Map.Entry<String, List<RasaConversations>> channelEntry : channelWiseDetails.entrySet()) {

				List<String> reportData = new ArrayList<String>();

				HashMap<String, Integer> responseData = new LinkedHashMap<String, Integer>();

				List<RasaConversations> rasaConversationDetails = channelEntry.getValue();

				if (rasaConversationDetails != null && rasaConversationDetails.size() > 0) {
					
					for (RasaConversations rasaChatDetails : rasaConversationDetails) {
						for (Events event : rasaChatDetails.getEvents()) {
							if (event.getParse_data() != null && "user".equalsIgnoreCase(event.getEvent())) {
								ParseData parseData = event.getParse_data();
								if (parseData != null && parseData.getIntent().getName() != null
										&& "report".equalsIgnoreCase(parseData.getIntent().getName())) {
									reportData.add(parseData.getText());
								}
							}
						}
					}
				}
				responseData = getBubbleChartData(reportData);
				categoryWiseResponseData.put(channelEntry.getKey(), responseData);
			}
			getBubbleDashboardChartsDataResponse.setCategoryWiseResponseData(categoryWiseResponseData);
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return getBubbleDashboardChartsDataResponse;
	}

	
	public static <K,V extends Comparable<? super V>> 
    List<Entry<K, V>> entriesSortedByValues(Map<K,V> map) {

		List<Entry<K,V>> sortedEntries = new ArrayList<Entry<K,V>>(map.entrySet());

	    Collections.sort(sortedEntries, 
	            new Comparator<Entry<K,V>>() {
	                @Override
	                public int compare(Entry<K,V> e1, Entry<K,V> e2) {
	                    return e2.getValue().compareTo(e1.getValue());
	                }
	            }
	    );

	    return sortedEntries;

	}
	
	public static boolean onlyDigits(String str)
    {
        String regex = "[0-9]+";
  
        Pattern p = Pattern.compile(regex);
  
        if (str == null) {
            return false;
        }
  
        Matcher m = p.matcher(str);
  
       return m.matches();
    }


	@Override
	public GetWeeklyDashboardChartDataResponse getWeeklyDashboardChartData(
			GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest, UserDTO userDTO) {
		GetWeeklyDashboardChartDataResponse getWeeklyDashboardChartDataResponse = new GetWeeklyDashboardChartDataResponse();
		SimpleDateFormat dayNameFormat = new SimpleDateFormat("EEEE");
		SimpleDateFormat hourNameFormat = new SimpleDateFormat("H");
		List<User> userList = new ArrayList<User>();
		try {
			if(getWeeklyDashboardChartDataRequest.getCommunityId() != null) {
				if(getWeeklyDashboardChartDataRequest.getDateFlag())
					userList = userRepository.findByCommunityIdAndIsActiveTrueAndLastModifiedDateBetweenOrderByLastModifiedDateAsc(getWeeklyDashboardChartDataRequest.getCommunityId(),getWeeklyDashboardChartDataRequest.getStartDate(),getWeeklyDashboardChartDataRequest.getEndDate());
				else
					userList = userRepository.findByCommunityIdAndIsActiveTrueOrderByLastModifiedDateAsc(getWeeklyDashboardChartDataRequest.getCommunityId());
				
				if(userList != null && userList.size()>0) {
					String hour = "";
					JSONObject dailyData = new JSONObject();
					JSONObject hourlyData = new JSONObject();
					for(User userData : userList) {
						dayNameFormat.format(userData.getLastModifiedDate());// returns Full Day Name
						hour = getHourData(Integer.parseInt(hourNameFormat.format(userData.getLastModifiedDate()))); //get Hour from here
						hourlyData = new JSONObject();
						if(dailyData.containsKey(dayNameFormat.format(userData.getLastModifiedDate()))) {
							hourlyData = dailyData.getJSONObject(dayNameFormat.format(userData.getLastModifiedDate()));
							if(hourlyData.containsKey(hour)) {
								int tempCount = hourlyData.getInt(hour);
								hourlyData.put(hour,tempCount +1);
							}else {
								hourlyData.put(hour,1);
							}
						}else {
							hourlyData.put(hour,1);							
						}
						dailyData.put(dayNameFormat.format(userData.getLastModifiedDate()),hourlyData);
					}
					getWeeklyDashboardChartDataResponse.setWeeklyData(dailyData);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getWeeklyDashboardChartDataResponse;
	}
	
	public String getHourData(Integer hour) {
		String hourName = "";
		Map<Integer,String> hourMap= hourMap();
		try {
			hourName = hourMap.get(hour);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return hourName;
	}
	
	public Map<Integer,String> hourMap(){
		Map <Integer,String> hour = new HashMap<Integer,String> ();
		try {
			hour.put(0, "0-1 am");
			hour.put(1, "1-2 am");
			hour.put(2, "2-3 am");
			hour.put(3, "3-4 am");
			hour.put(4, "4-5 am");
			hour.put(5, "5-6 am");
			hour.put(6, "6-7 am");
			hour.put(7, "7-8 am");
			hour.put(8, "8-9 am");
			hour.put(9, "9-10 am");
			hour.put(10, "10-11 am");
			hour.put(11, "11-12 pm");
			hour.put(12, "12 -1 pm");
			hour.put(13, "1-2 pm");
			hour.put(14, "2-3 pm");
			hour.put(15, "3-4 pm");
			hour.put(16, "4-5 pm");
			hour.put(17, "5-6 pm");
			hour.put(18, "6-7 pm");
			hour.put(19, "7-8 pm");
			hour.put(20, "8-9 pm");
			hour.put(21, "9-10 pm");
			hour.put(22, "10-11 pm");
			hour.put(23, "11-12 am");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return hour;
	}

	private HashMap<String, Integer> getBubbleChartData(List<String> reportData) {
		HashMap<String, Integer> sortedMap = new LinkedHashMap<String, Integer>();
		HashMap<String,Integer> bubbleChartData = new HashMap<String, Integer>();
		try {
			if(reportData != null && reportData.size()>0) {
				for(String data : reportData) {
					String stream[] = data.split( " " );
					for(String word : stream) {
						boolean condition = word.length()>4 && !onlyDigits(word);
						if(condition) {
							int count = 0;
							if(bubbleChartData.containsKey(word)) {
								count = bubbleChartData.get(word);
							}
							count++;
							bubbleChartData.put(word, count);
						}
					}
				}
				List<Entry<String, Integer>> descCountList = entriesSortedByValues(bubbleChartData);
				sortedMap = new LinkedHashMap<String, Integer>();int count = 0;
				for (Entry<String, Integer> entry : descCountList) {
					if(count<20)
						sortedMap.put(entry.getKey(), entry.getValue());
					
					count++;
				}
			}
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return sortedMap;
	}

	private List<QuestionResponseAnalysis> questionResponseAnalysis(List<QuestionResponse> questionResponse) {
		List<QuestionResponseAnalysis> questionResponseList = new ArrayList<QuestionResponseAnalysis>();

		for(QuestionResponse response : questionResponse) {
			QuestionResponseAnalysis questionResponseAnalysis = new QuestionResponseAnalysis();
			questionResponseAnalysis.setQuestionId(response.getId());
			questionResponseAnalysis.setQuestionName(response.getQuestion());
			List<String> responseString = new ArrayList<String>();

			if(response.getResponse() != null) {
				
				JSONArray arr = response.getResponse().getValue();

				if(arr.iterator().hasNext() && response.getOptionMap().containsKey(arr.iterator().next()))
					responseString.add(response.getOptionMap().get(arr.iterator().next()));
				else
					responseString.add(arr.iterator().next().toString());
			}
			questionResponseAnalysis.setResponse(responseString);
			
			if(response.getDependentQuestionResponse() != null && response.getDependentQuestionResponse().size() > 0)
				questionResponseAnalysis.setDependentQuestionResponse(questionResponseAnalysis(response.getDependentQuestionResponse()));
			
			questionResponseList.add(questionResponseAnalysis);
		
		}
		return questionResponseList;
		}
	
	private static boolean isNumber(String s)
    {
        for (int i = 0; i < s.length(); i++)
            if (Character.isDigit(s.charAt(i)) == false)
                return false;
 
        return true;
    }

	@SuppressWarnings("unused")
	private String excelGeneration(List<ExcelReportData> excelReportDataList) throws IOException {

		SXSSFWorkbook workbook = new SXSSFWorkbook();
		SXSSFSheet sheet = null;
		SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy-HH-mm-ss"); 
		String fileName = "report-"+formatter.format(new Date())+".xlsx";
		sheet = workbook.createSheet("Report");
		SXSSFRow rowhead = sheet.createRow(0);
		rowhead.createCell(0).setCellValue("ApplicantId");
		rowhead.createCell(1).setCellValue("MessageId");
		rowhead.createCell(2).setCellValue("userMessage");
		rowhead.createCell(3).setCellValue("botResponse");
		rowhead.createCell(4).setCellValue("timeStamp");
		
		for (int i = 0; i < excelReportDataList.size(); i++) {
			SXSSFRow rows = sheet.createRow(i + 1);
			rows.createCell(0).setCellValue(excelReportDataList.get(i).getApplicantId());
			rows.createCell(1).setCellValue(excelReportDataList.get(i).getMessageId());
			rows.createCell(2).setCellValue(excelReportDataList.get(i).getUserMessage());
			rows.createCell(3).setCellValue(excelReportDataList.get(i).getBotResponse());
			rows.createCell(4).setCellValue(excelReportDataList.get(i).getTimeStamp());
		}
		
		File file = new File(rasapath.concat(fileName));
		File directory = new File(rasapath);
		if(!directory.exists())
			directory.mkdir();
		
		FileOutputStream fileOut = new FileOutputStream(rasapath.concat(fileName));
		workbook.write(fileOut);
		fileOut.close();
		workbook.dispose();
		workbook.close();
		new PermissionConfig(rasapath.concat(fileName));
		return rasapath.concat(fileName);

	}


	private Boolean checkIfDateIsBeforeCurrentDate(String date, String triggerTime, String communityId) throws ParseException  {
		
		SimpleDateFormat gmtDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		Community community = communityRepository.findById(communityId).get();
		
		
		if(community.getTimezone() != null)
			gmtDateFormat.setTimeZone(TimeZone.getTimeZone(community.getTimezone()));
		else
			gmtDateFormat.setTimeZone(TimeZone.getTimeZone("IST"));
		
        String dateString = gmtDateFormat.format(new Date());
        
		SimpleDateFormat localTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        Date currentDate = localTimeFormat.parse(dateString);
		
		   int index = 0;
			int hour = 0;
			String minutes = "00";
			
			if(triggerTime.contains(":")) {

			 index = triggerTime.indexOf(":");
			 hour = Integer.valueOf(triggerTime.substring(0,index));
			 minutes = triggerTime.substring(index + 1);
			 if("00".equals(minutes))
				 minutes = "00";
			
			}else {
				hour = Integer.valueOf(triggerTime);
			}
		
		String dateConversion = date+" "+hour+":"+minutes;
		
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy hh:mm");
    	 
		Date reminderDate = format.parse(dateConversion);
	
		Boolean ifBefore = Boolean.FALSE;
		
		if(!reminderDate.equals(currentDate) && reminderDate.before(currentDate))
			ifBefore = Boolean.TRUE;
		
		return ifBefore;
	
	
	}



	@Override
	public String executeBotDataJob(ExecuteBotDataJobRequest executeBotDataJobRequest, UserDTO userDTO) {
		
		logger.info("RasabotServiceImpl - Inside executeBotDataJob method");

		
		try {
			aIBotDataJob.botConversationsFetch(executeBotDataJobRequest.getCommunityId(), executeBotDataJobRequest.getSendEmail() );
			return "success";
		} 
		catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public GetWeeklyDashboardChartDataResponse getWeeklyDashboardChartDataChannelWise(
			GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest, UserDTO userDTO) {
		GetWeeklyDashboardChartDataResponse getWeeklyDashboardChartDataResponse = new GetWeeklyDashboardChartDataResponse();
		SimpleDateFormat dayNameFormat = new SimpleDateFormat("EEEE");
		SimpleDateFormat hourNameFormat = new SimpleDateFormat("H");
		
		List<User> userList = new ArrayList<User>();
		try {
			if(getWeeklyDashboardChartDataRequest.getCommunityId() != null) {
				if(getWeeklyDashboardChartDataRequest.getDateFlag())
					userList = userRepository.findByCommunityIdAndIsActiveTrueAndLastModifiedDateBetweenOrderByLastModifiedDateAsc(getWeeklyDashboardChartDataRequest.getCommunityId(),
							getWeeklyDashboardChartDataRequest.getStartDate(),getWeeklyDashboardChartDataRequest.getEndDate());
				else
					userList = userRepository.findByCommunityIdAndIsActiveTrueOrderByLastModifiedDateAsc(getWeeklyDashboardChartDataRequest.getCommunityId());
				
				if(userList != null && userList.size()>0) {
					String hour = "";
					JSONObject dailyData = new JSONObject();
					JSONObject hourlyData = new JSONObject();
					Map<String,Integer> channelCount = new HashMap<>();
					Integer totalCount = 0;
					for(User userData : userList) {
							dayNameFormat.format(userData.getLastModifiedDate());// returns Full Day Name
							hour = getHourData(Integer.parseInt(hourNameFormat.format(userData.getLastModifiedDate()))); //get Hour from here
							hourlyData = new JSONObject();
							channelCount = new HashMap<>();
							totalCount = 0;
							if(dailyData.containsKey(dayNameFormat.format(userData.getLastModifiedDate()))) {
								hourlyData = dailyData.getJSONObject(dayNameFormat.format(userData.getLastModifiedDate()));
								if(hourlyData.containsKey(hour)) {
									JSONObject tempCount = hourlyData.getJSONObject(hour);
									//hourlyData.put(hour,tempCount +1);
									if(userData.getCommunicationDetails() != null && userData.getCommunicationDetails().getChannel() != null) {
										if("whatsapp".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()) && tempCount.containsKey("whatsapp"))
											channelCount.put("whatsapp", (tempCount.containsKey("whatsapp") ? tempCount.getInt("whatsapp") : 0) +1);
										if("telegram".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()) && tempCount.containsKey("telegram"))
											channelCount.put("telegram", (tempCount.containsKey("telegram") ? tempCount.getInt("telegram") : 0)+1);
										if("facebook".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()) && tempCount.containsKey("facebook"))
											channelCount.put("facebook", (tempCount.containsKey("facebook") ? tempCount.getInt("facebook") : 0)+1);
										if("bot".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()) && tempCount.containsKey("bot"))
											channelCount.put("bot", (tempCount.containsKey("bot") ? tempCount.getInt("bot") : 0)+1);
										if(tempCount.containsKey("app"))
											channelCount.put("app", (tempCount.containsKey("app") ? tempCount.getInt("app") : 0));
									}
									else {
										channelCount.put("whatsapp", (tempCount.containsKey("whatsapp") ? tempCount.getInt("whatsapp") : 0));
										channelCount.put("telegram", (tempCount.containsKey("telegram") ? tempCount.getInt("telegram") : 0));
										channelCount.put("facebook", (tempCount.containsKey("facebook") ? tempCount.getInt("facebook") : 0));
										channelCount.put("bot", (tempCount.containsKey("bot") ? tempCount.getInt("bot") : 0));
										channelCount.put("app", (tempCount.containsKey("app") ? tempCount.getInt("app")+1 : 0));
									}
									totalCount = (channelCount.get("whatsapp") != null ? channelCount.get("whatsapp") : 0) + (channelCount.get("telegram") != null ? channelCount.get("telegram") : 0)+(channelCount.get("facebook") != null ? channelCount.get("facebook") : 0)+(channelCount.get("bot") != null ? channelCount.get("bot"):0)+(channelCount.get("app") != null ? channelCount.get("app"):0); 
									channelCount.put("total", totalCount);
									hourlyData.put(hour,channelCount);
								}else {
									if(userData.getCommunicationDetails() != null && userData.getCommunicationDetails().getChannel() != null) {
										if("whatsapp".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
											channelCount.put("whatsapp", 1);
										else if("telegram".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
											channelCount.put("telegram", 1);
										else if("facebook".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
											channelCount.put("facebook", 1);
										else if("bot".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
											channelCount.put("bot", 1);
										
										if(channelCount.containsKey("whatsapp") || channelCount.containsKey("telegram") || channelCount.containsKey("facebook") || channelCount.containsKey("bot"))
											channelCount.put("app", 0);	
										else
											channelCount.put("app", 1);
											
									}
									else{
										channelCount.put("whatsapp", 0);
										channelCount.put("telegram", 0);
										channelCount.put("facebook", 0);
										channelCount.put("bot", 0);
										channelCount.put("app", 1);
									}
									
									totalCount = (channelCount.get("whatsapp") != null ? channelCount.get("whatsapp") : 0) + (channelCount.get("telegram") != null ? channelCount.get("telegram") : 0)+(channelCount.get("facebook") != null ? channelCount.get("facebook") : 0)+(channelCount.get("bot") != null ? channelCount.get("bot"):0)+(channelCount.get("app") != null ? channelCount.get("app"):0); 
									channelCount.put("total", totalCount);
									hourlyData.put(hour,channelCount);
								}
							}else {
								if(userData.getCommunicationDetails() != null && userData.getCommunicationDetails().getChannel() != null) {
									if("whatsapp".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
										channelCount.put("whatsapp", 1);
									else if("telegram".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
										channelCount.put("telegram", 1);
									else if("facebook".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
										channelCount.put("facebook", 1);
									else if("bot".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
										channelCount.put("bot", 1);
									else
										channelCount.put("app", 1);	
								}
								else{
									channelCount.put("whatsapp", 0);
									channelCount.put("telegram", 0);
									channelCount.put("facebook", 0);
									channelCount.put("bot", 0);
									channelCount.put("app", 1);
								}
								totalCount = (channelCount.get("whatsapp") != null ? channelCount.get("whatsapp") : 0) + (channelCount.get("telegram") != null ? channelCount.get("telegram") : 0)+(channelCount.get("facebook") != null ? channelCount.get("facebook") : 0)+(channelCount.get("bot") != null ? channelCount.get("bot"):0)+(channelCount.get("app") != null ? channelCount.get("app"):0);
								channelCount.put("total", totalCount);
								hourlyData.put(hour,channelCount);
								//hourlyData.put(hour,1);							
							}
							dailyData.put(dayNameFormat.format(userData.getLastModifiedDate()),hourlyData);	
					}
					getWeeklyDashboardChartDataResponse.setWeeklyData(dailyData);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getWeeklyDashboardChartDataResponse;
	}


	@Override
	public GetWeeklyDashboardChartDataResponse synchWeeklyDashboardChartDataChannelWiseUsingFirebase(
			GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest, UserDTO userDTO) {
		GetWeeklyDashboardChartDataResponse getWeeklyDashboardChartDataResponse = new GetWeeklyDashboardChartDataResponse();
		try {
			if(getWeeklyDashboardChartDataRequest.getCommunityId() != null) {
				JSONObject responseObject = new JSONObject();
				Long l1=System.currentTimeMillis();
				Long l2=System.currentTimeMillis();
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				
				Instant now = Instant.now(); //current date
				Instant before = now.minus(Duration.ofDays(6));
				Date dateBefore = Date.from(before);
				Date datenow = Date.from(now);
				
				Date startDate = getWeeklyDashboardChartDataRequest.getStartDate() != null ? getWeeklyDashboardChartDataRequest.getStartDate() : dateBefore;
				Date endDate = getWeeklyDashboardChartDataRequest.getEndDate() != null ? getWeeklyDashboardChartDataRequest.getEndDate() : datenow;
				JSONArray ja = new JSONArray();
				
				BufferedReader reader = new BufferedReader(new InputStreamReader(((HttpURLConnection) (new URL(
						"https://oneimpact-uat-default-rtdb.firebaseio.com/" + getWeeklyDashboardChartDataRequest.getCommunityId()
								+ "/user_usage" + ".json"))
										.openConnection()).getInputStream(),
						Charset.forName("UTF-8")));
				StringBuilder sb = new StringBuilder();
				for (int c; (c = reader.read()) >= 0;)
					sb.append((char) c);
				
				
				JSONObject userUsageJson = JSONObject.fromObject(sb.toString());
				if(userUsageJson != null) {
					Iterator <?> userIdKey =  userUsageJson.keys();
					while(userIdKey.hasNext()) {
						JSONObject uniqueKeyOfUserUsageObject = userUsageJson.getJSONObject(String.valueOf(userIdKey.next()));
						Iterator <?> uniqueKeyOfUserUsage =  uniqueKeyOfUserUsageObject.keys();
						while(uniqueKeyOfUserUsage.hasNext()) {
							JSONObject userUsageObject = uniqueKeyOfUserUsageObject.getJSONObject(String.valueOf(uniqueKeyOfUserUsage.next()));
							for(int i=0;i<userUsageObject.size();i++) {
								Date userUsageDate = sdf.parse(String.valueOf(new Timestamp(userUsageObject.getLong("timestamp"))));
								boolean dateCheck = checkTimestampDateOfUser(userUsageDate,startDate,endDate);
								if(dateCheck) {
									userUsageObject.put("dateTime", sdf.format(userUsageDate));
									ja.add(userUsageObject);
								}
							}	
						}
						  
					}
					logger.info("Time Taken for first loop:"+((System.currentTimeMillis()-l1)/1000f)+" Secs");
					JSONObject weeklyData = getWeeklyData(ja);
					logger.info("Time Taken for first loop:"+((System.currentTimeMillis()-l2)/1000f)+" Secs");
					
					if(weeklyUserUsageChartDataRepository.existsByCommunityId(getWeeklyDashboardChartDataRequest.getCommunityId())) {
						// flush data
						WeeklyUserUsageChartData deleteWeeklyUserUsageData = weeklyUserUsageChartDataRepository.findByCommunityId(getWeeklyDashboardChartDataRequest.getCommunityId());
						weeklyUserUsageChartDataRepository.delete(deleteWeeklyUserUsageData);
					}
					WeeklyUserUsageChartData insertWeeklyUserUsageChartData = new WeeklyUserUsageChartData(SequenceGenerator.generateSequence(WeeklyUserUsageChartData.SEQUENCE_NAME)
							, getWeeklyDashboardChartDataRequest.getCommunityId(), weeklyData,new Date());
					weeklyUserUsageChartDataRepository.save(insertWeeklyUserUsageChartData);
					
					responseObject.put("status", "Data has been updated");
				}
				
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getWeeklyDashboardChartDataResponse;
	}


	private boolean checkTimestampDateOfUser(Date userDate, Date startDate, Date endDate) {
		boolean flag = false;
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

			Date requestedStartDate = sdf.parse((sdf.format(startDate)));
			Date requestedEndDate = sdf.parse((sdf.format(endDate)));
			DateRangeValidator checker = new DateRangeValidator(requestedStartDate, requestedEndDate);
			Date testDate = sdf.parse((sdf.format(userDate)));
			if (checker.isWithinRange(testDate)) {
				flag = true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return flag;

	}
	
	private JSONObject getWeeklyData(JSONArray ja) {
		SimpleDateFormat dayNameFormat = new SimpleDateFormat("EEEE");
		SimpleDateFormat hourNameFormat = new SimpleDateFormat("H");
		String hour = "";
		JSONObject dailyData = new JSONObject();
		JSONObject hourlyData = new JSONObject();
		Map<String,Integer> channelCount = new HashMap<>();
		Integer totalCount = 0;
		User userData = new User();
		try {
			for(int i=0;i<ja.size();i++) {
				JSONObject object = ja.getJSONObject(i);
				try {
					userData = userRepository.findById(object.getLong("userId")).get();
				} catch (Exception e) {
					continue;
				}
				if(userData != null) {
					Date userDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(object.getString("dateTime"));
					dayNameFormat.format(userDateTime);// returns Full Day Name
					hour = getHourData(Integer.parseInt(hourNameFormat.format(userDateTime))); //get Hour from here
					hourlyData = new JSONObject();
					channelCount = new HashMap<>();
					totalCount = 0;
					if(dailyData.containsKey(dayNameFormat.format(userDateTime))) {
						hourlyData = dailyData.getJSONObject(dayNameFormat.format(userDateTime));
						if(hourlyData.containsKey(hour)) {
							JSONObject tempCount = hourlyData.getJSONObject(hour);
							//hourlyData.put(hour,tempCount +1);
							if(userData.getCommunicationDetails() != null && userData.getCommunicationDetails().getChannel() != null) {
								if("whatsapp".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
									channelCount.put("whatsapp", (tempCount.containsKey("whatsapp") ? tempCount.getInt("whatsapp") : 0) +1);
								else if("telegram".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
									channelCount.put("telegram", (tempCount.containsKey("telegram") ? tempCount.getInt("telegram") : 0)+1);
								else if("facebook".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
									channelCount.put("facebook", (tempCount.containsKey("facebook") ? tempCount.getInt("facebook") : 0)+1);
								else
									channelCount.put("app", (tempCount.containsKey("app") ? tempCount.getInt("app") : 0)+1);
							}
							else {
								channelCount.put("whatsapp", 0);
								channelCount.put("telegram", 0);
								channelCount.put("facebook", 0);
								channelCount.put("app", (tempCount.containsKey("app") ? tempCount.getInt("app") : 0) +1);
							}
							totalCount = (channelCount.get("whatsapp") != null ? channelCount.get("whatsapp") : 0) + (channelCount.get("telegram") != null ? channelCount.get("telegram") : 0)+(channelCount.get("facebook") != null ? channelCount.get("facebook") : 0)+(channelCount.get("app") != null ? channelCount.get("app"):0); 
							channelCount.put("total", totalCount);
							hourlyData.put(hour,channelCount);
						}else {
							if(userData.getCommunicationDetails() != null && userData.getCommunicationDetails().getChannel() != null) {
								if("whatsapp".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
									channelCount.put("whatsapp", 1);
								else if("telegram".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
									channelCount.put("telegram", 1);
								else if("facebook".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
									channelCount.put("facebook", 1);
								else
									channelCount.put("app", 1);	
							}
							else{
								channelCount.put("whatsapp", 0);
								channelCount.put("telegram", 0);
								channelCount.put("facebook", 0);
								channelCount.put("app", 1);
							}
							
							totalCount = (channelCount.get("whatsapp") != null ? channelCount.get("whatsapp") : 0) + (channelCount.get("telegram") != null ? channelCount.get("telegram") : 0)+(channelCount.get("facebook") != null ? channelCount.get("facebook") : 0)+(channelCount.get("app") != null ? channelCount.get("app"):0); 
							channelCount.put("total", totalCount);
							hourlyData.put(hour,channelCount);
						}
					}else {
						if(userData.getCommunicationDetails() != null && userData.getCommunicationDetails().getChannel() != null) {
							if("whatsapp".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
								channelCount.put("whatsapp", 1);
							else if("telegram".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
								channelCount.put("telegram", 1);
							else if("facebook".equalsIgnoreCase(userData.getCommunicationDetails().getChannel()))
								channelCount.put("facebook", 1);
							else
								channelCount.put("app", 1);	
						}
						else{
							channelCount.put("whatsapp", 0);
							channelCount.put("telegram", 0);
							channelCount.put("facebook", 0);
							channelCount.put("app", 1);
						}
						totalCount = (channelCount.get("whatsapp") != null ? channelCount.get("whatsapp") : 0) + (channelCount.get("telegram") != null ? channelCount.get("telegram") : 0)+(channelCount.get("facebook") != null ? channelCount.get("facebook") : 0)+(channelCount.get("app") != null ? channelCount.get("app"):0);
						channelCount.put("total", totalCount);
						hourlyData.put(hour,channelCount);
						//hourlyData.put(hour,1);							
					}
					dailyData.put(dayNameFormat.format(userData.getLastModifiedDate()),hourlyData);	
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dailyData;
		
	}


	@Override
	public GetWeeklyUserUsageResponse getWeeklyUserUsageData(
			GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest, UserDTO userDTO) {
		GetWeeklyUserUsageResponse getWeeklyUserUsageResponse = new GetWeeklyUserUsageResponse();
		try {
			boolean condition = getWeeklyDashboardChartDataRequest.getCommunityId() != null && weeklyUserUsageChartDataRepository.existsByCommunityId(getWeeklyDashboardChartDataRequest.getCommunityId());
			if(condition) {
				WeeklyUserUsageChartData weeklyUserUsageChartData = weeklyUserUsageChartDataRepository.findByCommunityId(getWeeklyDashboardChartDataRequest.getCommunityId());
				getWeeklyUserUsageResponse.setWeeklyUserUsageObject(weeklyUserUsageChartData.getWeeklyUserUsageData());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getWeeklyUserUsageResponse;
	}
	

	@Override
	public Map<String, List<Map<String,Integer>>> getDayWiseData(
			GetMonthDashboardChartDataRequest getMonthDashboardChartDataRequest, UserDTO userDTO) {

		Map<String, List<Map<String,Integer>>> dayCount = new LinkedHashMap<>();
		try {

			//Converting String of Month and Year to Date Format
			String monthYear = getMonthDashboardChartDataRequest.getMonth() + " "
					+ getMonthDashboardChartDataRequest.getYear();
			String hyphenDate= getMonthDashboardChartDataRequest.getMonth() + "-"
					+ getMonthDashboardChartDataRequest.getYear();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM yyyy");
			YearMonth date = YearMonth.parse(monthYear, formatter);
			
			//getting first and Last date of the Month 
			LocalDate startMonth = date.atDay(1);
			LocalDate endMonth = date.atEndOfMonth();
			logger.info("startMonth {} endMonth {}", startMonth, endMonth);
			
			//Converting to Date Format
			Date date1 = Date.from(startMonth.atStartOfDay(ZoneId.systemDefault()).toInstant());
			Date date2 = Date.from(endMonth.atStartOfDay(ZoneId.systemDefault()).toInstant());

			Map<String, Integer> channelMap = new HashMap<>();
			//setting Default hours
			date1.setHours(0);
			date2.setHours(0);
			date1.setMinutes(0);
			date2.setMinutes(0);
			date1.setSeconds(0);
			date2.setSeconds(0);
			Map<String, Integer> roleMap = new HashMap<>();
			Map<String, Integer> applicantRoleMap = new HashMap<>();
			List<Map<String, Integer>> consolidatedMap = new LinkedList<>();
			logger.info("date1 {} date2 {}", date1, date2);
			
			//Setting for loop day wise 
			for (int i = 01; i <= date2.getDate(); i++) {
				Date dateWise1 = new Date();
				dateWise1.setHours(0);
				dateWise1.setMinutes(0);
				dateWise1.setSeconds(0);
				dateWise1.setDate(i);
				dateWise1.setMonth(date2.getMonth());
				dateWise1.setYear(date2.getYear());
				Date dateWise2 = new Date();
				dateWise2.setHours(0);
				dateWise2.setMinutes(0);
				dateWise2.setSeconds(0);
				dateWise2.setDate(i + 1);
				dateWise2.setMonth(date2.getMonth());
				dateWise2.setYear(date2.getYear());
				channelMap = new HashMap<>();
				channelMap.put("whatsapp", 0);
				channelMap.put("telegram", 0);
				channelMap.put("facebook", 0);
				channelMap.put("bot", 0);
				channelMap.put("app", 0);

				//Flag based - getReportedUser(who raised Case)
				if (Boolean.TRUE.equals(getMonthDashboardChartDataRequest.getReportedUser())) {
					//getting CaseSet Service Day Wise 
					List<CaseSetForService> caseSetServiceMonth = caseSetServiceRepository
							.findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateAsc(
									getMonthDashboardChartDataRequest.getCommunityId(), dateWise1, dateWise2);
					for (CaseSetForService caseSetForService : caseSetServiceMonth) {
						String channel = (null != caseSetForService.getCommunicationDetails() 
								&& null != caseSetForService.getCommunicationDetails().getChannel()
								&& !"".equals(caseSetForService.getCommunicationDetails().getChannel()))
										? caseSetForService.getCommunicationDetails().getChannel()
										: "app";
						//Setting Counter Channel Wise - if channel is null then it will be app
						if (channelMap.containsKey(channel)) {
							channelMap.put(channel, channelMap.get(channel) + 1);
						} else {
							channelMap.put(channel, 1);
						}
						

					}
					//Setting Map in List to have a return type as Map<String,List<Map>>
					consolidatedMap = new LinkedList<>();
					consolidatedMap.add(channelMap);
					dayCount.put(i+"-"+ hyphenDate, consolidatedMap);
					logger.info("caseSetServiceMonth size {}", caseSetServiceMonth.size());
				} else {
					//filter user Collection Day wise and Setting according to Channel in a Separate Map
					Query query = new Query(Criteria.where("createdDate").gt(dateWise1).lt(dateWise2))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("communityId")
									.is(getMonthDashboardChartDataRequest.getCommunityId()))
							.with(Sort.by(Sort.Direction.ASC, "createdDate"));
					List<User> userList = mongoTemplate.find(query, User.class);
					for (User user : userList) {
						String channel = (null != user.getCommunicationDetails() 
								&& null != user.getCommunicationDetails().getChannel()
								&& !"".equals(user.getCommunicationDetails().getChannel()))
										? user.getCommunicationDetails().getChannel()
										: "app";
						if (channelMap.containsKey(channel)) {
							channelMap.put(channel, channelMap.get(channel) + 1);
						} else {
							channelMap.put(channel, 1);
						}
					}
					
					//filter user Collection Day wise and RoleWise and Setting count in NoOfOnboardedUsers in separate map (roleMap)
					Query query1 = new Query(Criteria.where("createdDate").gt(dateWise1).lt(dateWise2))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("roleType").in(getMonthDashboardChartDataRequest.getRoleType()))
							.addCriteria(Criteria.where("communityId").is(getMonthDashboardChartDataRequest.getCommunityId()))
							.with(Sort.by(Sort.Direction.ASC, "createdDate"));
					
					List<User> userRoleWiseList = mongoTemplate.find(query1, User.class);
					roleMap= new HashMap<>();
					roleMap.put("NoOfOnboardedUsers", userRoleWiseList.size());
					
					
					//filter user Collection Day wise and ApplicantWise and Setting count in NoOfApplicant in separate map (applicantRoleMap)
					Query query2 = new Query(Criteria.where("createdDate").gt(dateWise1).lt(dateWise2))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("roleType").is("Applicant"))
							.addCriteria(Criteria.where("communityId").is(getMonthDashboardChartDataRequest.getCommunityId()))
							.with(Sort.by(Sort.Direction.ASC, "createdDate"));
					
					List<User> applicantRoleWiseList = mongoTemplate.find(query2, User.class);
					applicantRoleMap= new HashMap<>();
					applicantRoleMap.put("NoOfApplicant", applicantRoleWiseList.size());
					
					
					consolidatedMap = new LinkedList<>();
					//Adding all map in List and setting in Main  Response Map
					consolidatedMap.add(roleMap);
					consolidatedMap.add(applicantRoleMap);
					consolidatedMap.add(channelMap);
					dayCount.put(i+"-"+ hyphenDate, consolidatedMap);
					
					logger.info("userList size {}", userList.size());
				}
			}
			logger.info("dayCount {}", dayCount);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dayCount;

	}


	@Override
	public GetChitChatBotDataResponse getChitChatBotData(GetChitChatBotDataRequest getChitChatBotDataRequest,
			UserDTO userDTO) {
		GetChitChatBotDataResponse gs=new GetChitChatBotDataResponse();
		List<String> listofchats=new ArrayList<>();
		List<Botchitchat> listofbotchitchat=new ArrayList<>();
		try {
			if(Objects.nonNull(getChitChatBotDataRequest.getCommunityId())) {
Boolean dataExists = botchitchatRepo.existsByCommunityId(getChitChatBotDataRequest.getCommunityId());
                
                if(dataExists) {
                	botchitchatRepo.deleteByCommunityId(getChitChatBotDataRequest.getCommunityId());
                }
				List<String> channelNames = new ArrayList<>();
				List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findByIsactiveAndChannelType(true,"social");
				for(MasterChannelType masterChannelType : masterChannelTypeList)
					channelNames.add(masterChannelType.getChannelShortName());
				
				List<User> userList = userRepository.findByCommunityIdAndCommunicationDetails_ChannelInAndIsActiveIsTrueOrderByIdDesc(getChitChatBotDataRequest.getCommunityId(),channelNames);
				

				if(Objects.nonNull(userList) && userList.size()>0) {

					for(User user : userList) {
						boolean condition = Objects.nonNull(user.getSocialUID()) && getAccessToken() != null && !"".equalsIgnoreCase(getAccessToken());
						if(condition) {
							BufferedReader reader = new BufferedReader(new InputStreamReader(((HttpURLConnection) (new URL(
									firebaseBotServiceURL + getChitChatBotDataRequest.getCommunityId()
											+ "/bot_chitchat/" + String.valueOf(user.getSocialUID()) + ".json"+"?access_token="+getAccessToken()))
													.openConnection()).getInputStream(),
									Charset.forName("UTF-8")));
							StringBuilder sb = new StringBuilder();
							for (int c; (c = reader.read()) >= 0;)
								sb.append((char) c);
							String response = sb.toString();

							if(Objects.nonNull(response)&&!"null".equalsIgnoreCase(response)) {
								JSONObject json = JSONObject.fromObject(response);
								
								for(Object key:json.keySet()){
									JSONObject obj=json.getJSONObject((String) key);
								    listofchats.add((String) obj.get("chat"));
								    Botchitchat botchitchat=new Botchitchat();
								    botchitchat.setId(SequenceGenerator.generateSequence(Botchitchat.SEQUENCE_NAME));
								    botchitchat.setCommunityId(getChitChatBotDataRequest.getCommunityId());
								    botchitchat.setChannel(obj.getString("channel"));
								    botchitchat.setChat(obj.getString("chat"));
								    botchitchat.setTimestamp(obj.getString("timestamp"));
								    botchitchat.setUserId(obj.getLong("userId"));
								    LocalDate localDate = Instant.ofEpochMilli(obj.getLong("timestamp")).atZone(ZoneId.systemDefault()).toLocalDate();
								    botchitchat.setCreatedDate(Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()));
								    botchitchat.setLastModifiedDate(Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()));
						            listofbotchitchat.add(botchitchat);
								   
								    
								}
								//System.out.println(li.toString());

							}
							
						}
					}	
				}
				botchitchatRepo.saveAll(listofbotchitchat);
				
//				HashMap<String, Integer> responseData = new LinkedHashMap<String, Integer>();
//
//				responseData = getBubbleChartData(listofchats);
//				HashMap<String,List<String>> categoryWiseResponseData=new HashMap<String, List<String>>();
//				
//				
//				categoryWiseResponseData.put("whatsapp", responseData);
				
				
			}
			else
			{
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	 gs.setDataResponse("Succesfully Data Updated and Store in BotChitChat");
	 return gs;
	}


	private String getAccessToken() {
		String getAccessToken = "";
		try {
			FileInputStream serviceAccount = new FileInputStream(firebaseBotServiceAccount);
			
			GoogleCredential googleCred = GoogleCredential.fromStream(serviceAccount);

			// Add the required scopes to the Google credential
			GoogleCredential scoped = googleCred.createScoped(
			    Arrays.asList(
			      "https://www.googleapis.com/auth/firebase.database",
			      "https://www.googleapis.com/auth/userinfo.email"
			    )
			);

			// Use the Google credential to generate an access token
			scoped.refreshToken();
			
			getAccessToken = scoped.getAccessToken();
			
			logger.info("Access Token ------------>>>>" + getAccessToken);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getAccessToken;
	}


	@Override

	public List<BasicDBObject> getChannelWiseChatCount(GetChitChatBotCountRequest getChitChatBotCountRequest,
			UserDTO userDTO) {
		try {
			/*Boolean dataExists = botchitchatRepo.existsByCommunityId(getChitChatBotCountRequest.getCommunityId());

			if (!dataExists) {
				GetChitChatBotDataRequest getChitChatBotDataRequest = new GetChitChatBotDataRequest();
				getChitChatBotDataRequest.setCommunityId(getChitChatBotCountRequest.getCommunityId());
				getChitChatBotData(getChitChatBotDataRequest, new UserDTO());
			}*/
			
			GetChitChatBotDataRequest getChitChatBotDataRequest = new GetChitChatBotDataRequest();
			getChitChatBotDataRequest.setCommunityId(getChitChatBotCountRequest.getCommunityId());
			getChitChatBotData(getChitChatBotDataRequest, new UserDTO());

			if (Objects.nonNull(getChitChatBotCountRequest.getCommunityId())) {

				return botchitchatRepo.getChannelWiseChatCount(getChitChatBotCountRequest.getCommunityId());
			}

			else {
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
	public Map<String, Integer> getChannelwiseCountusingMap() {
		List<Botchitchat> listofchitchats=botchitchatRepo.findAll();
		 Map<String, Integer> map=new HashMap();
		int count=1;
		for(Botchitchat bi:listofchitchats)
		{
			if(map.containsKey(bi.getChannel()))
			{
				//System.out.println(map.get(bi.getChannel()));
				map.put(bi.getChannel(),map.get(bi.getChannel()) + 1);
			}
			else
			{
				map.put(bi.getChannel(),count);
			}
			
			
		}
		return map;
	}


	/*@Scheduled(cron = "0 0 * * * *")*/
	public void getModuleUsageBotData() {
		try {
			List<ServerConfiguration> urls = serverConfigurationRepo.findAll();
			
			for(ServerConfiguration serverConfiguration : urls) {
				if(serverConfiguration.getId() != null) {
					List<String> channelNames = new ArrayList<>();
					List<ModuleWiseUsage> moduleWiseUsageList = new LinkedList<>();
					
					Boolean dataExists = moduleWiseUsageRepository.existsByCommunityId(serverConfiguration.getId());
					
					if(dataExists) {
						moduleWiseUsageRepository.deleteByCommunityId(serverConfiguration.getId());
					}
					
					
					List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findByIsactiveAndChannelType(true,"social");
					for(MasterChannelType masterChannelType : masterChannelTypeList)
						channelNames.add(masterChannelType.getChannelShortName());
					
					List<User> userList = userRepository.findByCommunityIdAndCommunicationDetails_ChannelInAndIsActiveIsTrueOrderByIdDesc(serverConfiguration.getId(),channelNames);
					
					if(Objects.nonNull(userList) && userList.size()>0) {
						for(User user : userList) {
							boolean condition = Objects.nonNull(user.getSocialUID()) && getAccessToken() != null && !"".equalsIgnoreCase(getAccessToken());
							if(condition) {
								BufferedReader reader = new BufferedReader(new InputStreamReader(((HttpURLConnection) (new URL(
										firebaseBotServiceURL + serverConfiguration.getId()
												+ "/bot_usage/" + String.valueOf(user.getSocialUID()) + ".json"+"?access_token="+getAccessToken()))
														.openConnection()).getInputStream(),
										Charset.forName("UTF-8")));
								StringBuilder sb = new StringBuilder();
								for (int c; (c = reader.read()) >= 0;)
									sb.append((char) c);
								String response = sb.toString();
								if(response != null && !"null".equalsIgnoreCase(response)) {
									JSONObject json = JSONObject.fromObject(response);
									//userModuleUsageArray.add(json);	
									for(Object key: json.keySet()) {
										JSONObject dataObj = json.getJSONObject((String) key);
										ModuleWiseUsage moduleWiseUsage = new ModuleWiseUsage();
										moduleWiseUsage.setId(SequenceGenerator.generateSequence(ModuleWiseUsage.SEQUENCE_NAME));
										moduleWiseUsage.setChannel(dataObj.getString("channel"));
										moduleWiseUsage.setModule(dataObj.getString("module"));
										moduleWiseUsage.setSubmodule(dataObj.getString("submodule"));
										moduleWiseUsage.setUserId(dataObj.getLong("userId"));
										LocalDate localDate = Instant.ofEpochMilli(dataObj.getLong("timestamp")).atZone(ZoneId.systemDefault()).toLocalDate();
										moduleWiseUsage.setCreatedDate(Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()));
										moduleWiseUsage.setLastModifiedDate(Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()));
										moduleWiseUsage.setCommunityId(serverConfiguration.getId());
										moduleWiseUsageList.add(moduleWiseUsage);
									}
								}
							}
						}
						moduleWiseUsageRepository.saveAll(moduleWiseUsageList);
					}
				}	
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}


	@Override
	public GetMontlyModuleWiseUsageDataResponse getMontlyModuleWiseUsageData(
			GetMontlyModuleWiseUsageDataRequest getMontlyModuleWiseUsageDataRequest, UserDTO userDTO) {
		GetMontlyModuleWiseUsageDataResponse getMontlyModuleWiseUsageDataResponse = new GetMontlyModuleWiseUsageDataResponse();
		try {
			
			/*Boolean dataExists = moduleWiseUsageRepository.existsByCommunityId(getMontlyModuleWiseUsageDataRequest.getCommunityId());
			
			if(!dataExists) {
				GetModuleUsageBotDataRequest getModuleUsageBotDataRequest = new GetModuleUsageBotDataRequest();
				getModuleUsageBotDataRequest.setCommunityId(getMontlyModuleWiseUsageDataRequest.getCommunityId());
				getModuleUsageBotData(getModuleUsageBotDataRequest,new UserDTO());
			}*/
			
			/*GetModuleUsageBotDataRequest getModuleUsageBotDataRequest = new GetModuleUsageBotDataRequest();
			getModuleUsageBotDataRequest.setCommunityId(getMontlyModuleWiseUsageDataRequest.getCommunityId());
			getModuleUsageBotData(getModuleUsageBotDataRequest,new UserDTO());*/
			
			
			if(getMontlyModuleWiseUsageDataRequest.getCommunityId() != null && !getMontlyModuleWiseUsageDataRequest.getModuleWiseData()) {
				getMontlyModuleWiseUsageDataResponse = getMonthlyBotUsageData(getMontlyModuleWiseUsageDataRequest);
				return getMontlyModuleWiseUsageDataResponse;
			}
			else if(getMontlyModuleWiseUsageDataRequest.getCommunityId() != null && getMontlyModuleWiseUsageDataRequest.getModuleWiseData()) {
				getMontlyModuleWiseUsageDataResponse = getMonthlyModuleWiseBotUsageData(getMontlyModuleWiseUsageDataRequest);
				return getMontlyModuleWiseUsageDataResponse;
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);
		} catch (BaseException e) {
            logger.error(e);
            throw e;

        } catch (Exception e) {
            logger.error(e);
            throw new InternalServerException();
        }
	}


	private Map<String,String> getMonthlyNames() {
		Map<String,String> monthlyMapData = new LinkedHashMap<>();
		try {
			monthlyMapData.put("01", "Jan");
			monthlyMapData.put("02", "Feb");
			monthlyMapData.put("03", "Mar");
			monthlyMapData.put("04", "Apr");
			monthlyMapData.put("05", "May");
			monthlyMapData.put("06", "Jun");
			monthlyMapData.put("07", "Jul");
			monthlyMapData.put("08", "Aug");
			monthlyMapData.put("09", "Sep");
			monthlyMapData.put("10", "Oct");
			monthlyMapData.put("11", "Nov");
			monthlyMapData.put("12", "Dec");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return monthlyMapData;
	}
	
	private GetMontlyModuleWiseUsageDataResponse getMonthlyBotUsageData(
			GetMontlyModuleWiseUsageDataRequest getMontlyModuleWiseUsageDataRequest) {
		GetMontlyModuleWiseUsageDataResponse getMontlyModuleWiseUsageData = new GetMontlyModuleWiseUsageDataResponse();
		try {
			Map<String,Integer> monthlyChannelWiseMap = new LinkedHashMap<>();
			//Map<String,Integer> monthlyMapCount = new LinkedHashMap<>();
			
			//List<Map<String,Integer>> monthlyMapCountList = new LinkedList<>();
			
			Date today = new Date();
			Calendar cal = new GregorianCalendar();
			cal.setTime(today);
			cal.add(Calendar.DAY_OF_MONTH, -30);
			Date today30 = cal.getTime();

			String todayFormattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(today);
			String today30FormattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(today30);
			
			List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findByIsactiveAndChannelType(true,"social");
			
			for(MasterChannelType masterChannelType : masterChannelTypeList) {
				
				//monthlyMapCountList= new LinkedList<>();
				
				//Map<String,String> monthlyNames = getMonthlyNames();
				
				/*for(String month : monthlyNames.keySet()) {
					
					monthlyMapCount = new LinkedHashMap<>();
					
					//String startingDate = getMontlyModuleWiseUsageDataRequest.getYear() + "-" + month + "-01 00:00:00";

					Date strDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(today30FormattedDate);

					//String endingDate = getMontlyModuleWiseUsageDataRequest.getYear() + "-" + month + "-31 23:59:59";

					Date endDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(todayFormattedDate);
				    
				    List<ModuleWiseUsage> moduleWiseUsageList = moduleWiseUsageRepository.findByCommunityIdAndChannelAndCreatedDateBetween(getMontlyModuleWiseUsageDataRequest.getCommunityId(),masterChannelType.getChannelShortName(),strDate,endDate);
					
				    Integer uniqueUsers = getDistinctUserCount(moduleWiseUsageList);
				    
				    if(uniqueUsers != null && uniqueUsers>0)
						monthlyMapCount.put(monthlyNames.get(String.valueOf(month)),uniqueUsers);
					else
						monthlyMapCount.put(monthlyNames.get(String.valueOf(month)),0);
					
					monthlyMapCountList.add(monthlyMapCount);
					
				}*/
				Date strDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(today30FormattedDate);

				//String endingDate = getMontlyModuleWiseUsageDataRequest.getYear() + "-" + month + "-31 23:59:59";

				Date endDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(todayFormattedDate);
			    
			    List<ModuleWiseUsage> moduleWiseUsageList = moduleWiseUsageRepository.findByCommunityIdAndChannelAndCreatedDateBetween(getMontlyModuleWiseUsageDataRequest.getCommunityId(),masterChannelType.getChannelShortName(),strDate,endDate);
				
			    Integer uniqueUsers = getDistinctUserCount(moduleWiseUsageList);
			    
			    
				monthlyChannelWiseMap.put(masterChannelType.getChannelShortName(), uniqueUsers);
			}
			getMontlyModuleWiseUsageData.setMonthlyModuleWiseUsage(monthlyChannelWiseMap);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getMontlyModuleWiseUsageData;
	}
	
	
	private GetMontlyModuleWiseUsageDataResponse getMonthlyModuleWiseBotUsageData(
			GetMontlyModuleWiseUsageDataRequest getMontlyModuleWiseUsageDataRequest) {
		GetMontlyModuleWiseUsageDataResponse getMontlyModuleWiseUsageData = new GetMontlyModuleWiseUsageDataResponse();
		try {
			Map<String, Integer> moduleMonthWiseData = new LinkedHashMap<>();
			
			Map<String,List<Map<String, Integer>>> channelModuleMonthWiseDataList = new LinkedHashMap<>();

			List<Map<String, Integer>> monthlyMapCountList = new LinkedList<>();

			List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findByIsactiveAndChannelType(true, "social");

			List<String> moduleNameList = moduleWiseUsageRepository.findDistinctModule();
			
			Date today = new Date();
			Calendar cal = new GregorianCalendar();
			cal.setTime(today);
			cal.add(Calendar.DAY_OF_MONTH, -30);
			Date today30 = cal.getTime();

			String todayFormattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(today);
			String today30FormattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(today30);
			

			if (moduleNameList != null && moduleNameList.size() > 0) {

				for (MasterChannelType masterChannelType : masterChannelTypeList) {
					
					monthlyMapCountList = new LinkedList<>();
					
					for (String moduleName : moduleNameList) {
						
							moduleMonthWiseData = new LinkedHashMap<>();
							
							Date strDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(today30FormattedDate);

							Date endDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(todayFormattedDate);

							List<ModuleWiseUsage> moduleWiseUsageList = moduleWiseUsageRepository.findByCommunityIdAndModuleAndChannelAndCreatedDateBetween(
											getMontlyModuleWiseUsageDataRequest.getCommunityId(), moduleName,
											masterChannelType.getChannelShortName(), strDate, endDate);
							
							if (moduleWiseUsageList != null && moduleWiseUsageList.size() > 0)
								moduleMonthWiseData.put(moduleName, moduleWiseUsageList.size());
							else
								moduleMonthWiseData.put(moduleName, 0);
							
							monthlyMapCountList.add(moduleMonthWiseData);

						}
						channelModuleMonthWiseDataList.put(masterChannelType.getChannelShortName(), monthlyMapCountList);
					}
					getMontlyModuleWiseUsageData.setMonthlyModuleWiseChitCatUsage(channelModuleMonthWiseDataList);
				}
				
		} catch (Exception e) {
			e.printStackTrace();
		}
		return getMontlyModuleWiseUsageData;
	}
	
	
	private Integer getDistinctUserCount(List<ModuleWiseUsage> moduleWiseUsageList) {
		Integer uniqueUserCount = 0;
		try {
			Set<Long> uniqueUserNumber = new HashSet<>();
			for(ModuleWiseUsage moduleWiseUsageUsers : moduleWiseUsageList) {
				uniqueUserNumber.add(moduleWiseUsageUsers.getUserId());
			}
			uniqueUserCount = uniqueUserNumber.size();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return uniqueUserCount;
	}






	
		
	

}