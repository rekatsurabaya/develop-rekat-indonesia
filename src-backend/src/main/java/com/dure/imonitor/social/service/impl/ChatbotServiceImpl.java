package com.dure.imonitor.social.service.impl;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.CaseSetSurveySubmissionType;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.Response;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveySubmissionTypeRepository;
import com.dure.imonitor.cases.request.AddCaseForServiceRequest;
import com.dure.imonitor.cases.request.AddCaseSetSurveyRequest;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.cms.model.ContentData;
import com.dure.imonitor.cms.pojo.ChildContent;
import com.dure.imonitor.cms.repos.ContentDataRepository;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.repos.TranslationsRepository;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.core.utils.analytics.CaseSetSurveyAnalyticsUtils;
import com.dure.imonitor.getinvolved.dto.RegistrationQuestionsDTO;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.model.SurveySection;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionRepository;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.master.model.MasterTriggerWordsForBot;
import com.dure.imonitor.master.repos.MasterTriggerWordsForBotRepository;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.social.model.CalendarReminders;
import com.dure.imonitor.social.model.ParentChildCommunityTemplateLinking;
import com.dure.imonitor.social.model.VoicebotPhrases;
import com.dure.imonitor.social.model.VoicebotTriggerWords;
import com.dure.imonitor.social.repos.CalendarReminderRepository;
import com.dure.imonitor.social.repos.ChatBotRepository;
import com.dure.imonitor.social.repos.ParentChildCommunityTemplateLinkingRepository;
import com.dure.imonitor.social.repos.VoicebotPhrasesRepository;
import com.dure.imonitor.social.repos.VoicebotTriggerWordsRepository;
import com.dure.imonitor.social.request.AddCalendarReminderForRasaBotRequest;
import com.dure.imonitor.social.request.AddPhrasesForVoiceBotRequest;
import com.dure.imonitor.social.request.AddTriggerWordsForVoiceBotRequest;
import com.dure.imonitor.social.request.ChatbotConfiguration;
import com.dure.imonitor.social.request.GetCalendarReminderForRasaBotByApplicantIdRequest;
import com.dure.imonitor.social.request.GetCommunityListUsingTemplateRequest;
import com.dure.imonitor.social.request.GetPhrasesForVoiceBotRequest;
import com.dure.imonitor.social.request.GetTriggerWordsForVoiceBotRequest;
import com.dure.imonitor.social.request.RemainderNotificationUsingWhatsappRequest;
import com.dure.imonitor.social.request.SnatchbotQuestionAnswer;
import com.dure.imonitor.social.request.SnatchbotRequest;
import com.dure.imonitor.social.request.UpdatePhrasesForVoiceBotRequest;
import com.dure.imonitor.social.request.UpdateTriggerWordsForVoiceBotRequest;
import com.dure.imonitor.social.response.ChatServiceResponse;
import com.dure.imonitor.social.response.GetCalendarReminderForRasaBotByApplicantIdResponse;
import com.dure.imonitor.social.response.GetChildDataForContentForBotResponse;
import com.dure.imonitor.social.response.GetCommunityListForBotResponse;
import com.dure.imonitor.social.response.GetCommunityListUsingTemplateResponse;
import com.dure.imonitor.social.response.GetComponentDetailsForBotResponse;
import com.dure.imonitor.social.response.GetContentDataUsingComponentForBotResponse;
import com.dure.imonitor.social.response.GetExtensionDataForContentForBotResponse;
import com.dure.imonitor.social.response.GetLanguageListUsingCommunityForBotResponse;
import com.dure.imonitor.social.response.GetPhrasesForVoiceBotResponse;
import com.dure.imonitor.social.response.GetQuestionListUsingSurveySectionNameResponse;
import com.dure.imonitor.social.response.GetRegistrationOnboardingQuestionResponse;
import com.dure.imonitor.social.response.GetRegistrationOnboardingSingleQuestionResponse;
import com.dure.imonitor.social.response.GetSectionListUsingSurveyNameResponse;
import com.dure.imonitor.social.response.GetServiceListUsingCommunityidResponse;
import com.dure.imonitor.social.response.GetServiceSingleQuestionResponse;
import com.dure.imonitor.social.response.GetSurveyListUsingCommunityidResponse;
import com.dure.imonitor.social.response.GetSurveySingleQuestionResponse;
import com.dure.imonitor.social.response.GetTriggerWordsForVoiceBotResponse;
import com.dure.imonitor.social.service.ChatbotService;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.ComponentVariables;
import com.dure.imonitor.user.pojo.Location;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.service.UserService;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import net.sf.json.JSONSerializer;

@Service
public class ChatbotServiceImpl implements ChatbotService {

	private static final Logger logger = LogManager.getLogger(ChatbotServiceImpl.class);
	
	@Autowired
	private CaseSetSurveyRepository caseSetSurveyRepository;
	
	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;
	
    @Autowired
    private CaseSetSurveySubmissionTypeRepository caseSetSurveySubmissionTypeRepository;

	@Autowired
	private CaseSetSurveyAnalyticsUtils caseSetSurveyAnalyticsUtils;
	
	@Autowired
	private CaseSetService caseSetService;
	
	@Autowired
	private MasterSurveyRepository masterSurveyRepository;
	
	@Autowired
	private MasterServiceRepository masterServiceRepository;
	
	@Autowired
	private MasterCommunityRoleRepository communityRoleRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired 
	private VoicebotPhrasesRepository voicebotPhrasesRepository;
	
	@Autowired 
	private VoicebotTriggerWordsRepository voicebotTriggerWordsRepository;
	
	@Autowired 
	private ParentChildCommunityTemplateLinkingRepository parentChildCommunityTemplateLinkingRepository;
	
	@Autowired 
	private SurveySectionRepository surveySectionRepository;
	
	@Autowired 
	private SurveySectionQuestionsRepository surveySectionQuestionsRepository;
	
	@Autowired
	ChatBotRepository chatbotRepo;
	
	@Autowired
	private ServiceQuestionsRepository serviceQuestionsRepository;
	
	@Autowired
	private MasterTriggerWordsForBotRepository masterTriggerWordsForBotRepository;
	
	@Autowired
	private MasterCommunityRoleRepository masterCommunityRoleRepository;
	
	@Autowired
	private ContentDataRepository contentDataRepository;
	
	@Autowired
	private CommunityRepository communityRepository;
	
	@Autowired
	private TranslationsRepository translationsRepository;
	
	@Autowired
	private RegistrationQuestionsRepository registrationQuestionsRepository; 
	
	@Autowired
	private RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;
	
	@Autowired
	private UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	@Autowired
	private CalendarReminderRepository calendarReminderRepository;

	@Autowired
	private RedisKeyUtils redisKeyUtils;

	@Autowired
	@Lazy
	private UserService userService;

	@Autowired
	private CommunityService communityService;
	
	@Autowired
	private CommunityCacheDataRepository communityCacheDataRepository;
	
	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asyncServiceImpl;
	
	
	/*
	 * @Autowired private MasterLanguageRepository masterLanguageRepository;
	 */
	
	
	@Override
	public String surveyWhatsapp(String requestParameters, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside surveySubmissionUsingWhatsapp method");
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			
			AddCaseSetSurveyRequest addCaseSetSurveyRequest = getRequestParametersFromValues(parameters);
			
			if (masterSurveyRepository.existsBySurveyIdAndLanguageId(addCaseSetSurveyRequest.getSurveyId(),
					addCaseSetSurveyRequest.getLanguageId())) {

				MasterSurvey masterSurvey = masterSurveyRepository.findBySurveyIdAndLanguageId(
						addCaseSetSurveyRequest.getSurveyId(), addCaseSetSurveyRequest.getLanguageId());
				
				masterSurvey.setChannelType("WHATSAPP");

				if (caseSetSurveySubmissionTypeRepository.existsByName(addCaseSetSurveyRequest.getSubmissionType())) {
					CaseSetSurveySubmissionType caseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
							.findByName(addCaseSetSurveyRequest.getSubmissionType());
					addCaseSetSurveyRequest.setSubmissionTypeId(caseSetSurveySubmissionType.getId());
				} else {
					CaseSetSurveySubmissionType caseSetSurveySubmissionType = new CaseSetSurveySubmissionType(
							SequenceGenerator.generateSequence(CaseSetSurveySubmissionType.SEQUENCE_NAME),
							addCaseSetSurveyRequest.getSubmissionType());
					caseSetSurveySubmissionType.setCreatedDate(CommonUtils.getCurrentDate());
					CaseSetSurveySubmissionType savedCaseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
							.save(caseSetSurveySubmissionType);
					addCaseSetSurveyRequest.setSubmissionTypeId(savedCaseSetSurveySubmissionType.getId());
				}

				Date offlineDate = null;
				if(Objects.nonNull(addCaseSetSurveyRequest.getOfflineDate()) && !addCaseSetSurveyRequest.getOfflineDate().isEmpty()) {
					offlineDate = CommonUtils.getDate(addCaseSetSurveyRequest.getOfflineDate());
				}
				
				CaseSetSurvey caseSetSurvey = new CaseSetSurvey(
						SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME),null,
						addCaseSetSurveyRequest.getCommunityId(), addCaseSetSurveyRequest.getLanguageId(),
						addCaseSetSurveyRequest.getUserId(), addCaseSetSurveyRequest.getSocialUID() != null ?addCaseSetSurveyRequest.getSocialUID() : null,
								addCaseSetSurveyRequest.getSurveyId(),
						masterSurvey.getName(), addCaseSetSurveyRequest.getSectionId(),
						addCaseSetSurveyRequest.getSubmissionTypeId(), addCaseSetSurveyRequest.getSubmissionType(),
						addCaseSetSurveyRequest.getUserDetails(), addCaseSetSurveyRequest.getQuestionResponse(),
						offlineDate,addCaseSetSurveyRequest.getSnatchbotUserId(), true, null, null, null, null, 0,null,null,false,null,null,null,null,null,null);
				caseSetSurvey.setCreatedDate(CommonUtils.getCurrentDate());
				caseSetSurveyRepository.save(caseSetSurvey);

				caseSetSurveyAnalyticsUtils.addCaseSetSurveyAnalytics(addCaseSetSurveyRequest, masterSurvey.getName());
				
				masterSurveyRepository.save(masterSurvey);
				// Delete data from redis
				redisKeyUtils.delete(RedisKeyUtils.MASTER_SURVEY_KEY,masterSurvey.getCommunityId());
				
				return AppMessages.MSG_ADDED_CASESET_SURVEY;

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
	
	public Map<String, Object> splitValues(String query) throws UnsupportedEncodingException {
	    Map<String, Object> query_pairs = new LinkedHashMap<String, Object>();
	    String[] pairs = query.split("&");
	    for (String pair : pairs) {
	        int idx = pair.indexOf("=");
	        query_pairs.put(URLDecoder.decode(pair.substring(0, idx), "UTF-8"), URLDecoder.decode(pair.substring(idx + 1), "UTF-8"));
	    }
	    return query_pairs;
	}
	
	public AddCaseSetSurveyRequest getRequestParametersFromValues(Map<String, Object> requestParameters)
	{
		AddCaseSetSurveyRequest addCaseSetSurveyRequest = new AddCaseSetSurveyRequest();
		AddApplicantRequest addApplicantRequest = new AddApplicantRequest();
		
		try {
			if(requestParameters !=null && !requestParameters.isEmpty())
			{

				if(Integer.parseInt(requestParameters.get("communityId").toString()) == 1)
					addCaseSetSurveyRequest.setCommunityId("f4399405dc48e9bf94bd06b3f06bbe2f");
				else if(Integer.parseInt(requestParameters.get("communityId").toString()) == 2)
					addCaseSetSurveyRequest.setCommunityId("88d06ddd6bd6728cc4a8cef0ef69b028");
				else if(Integer.parseInt(requestParameters.get("communityId").toString()) == 3)
					addCaseSetSurveyRequest.setCommunityId("81f07a2f7e176e0c0df17bffb4250ca1");
				else
					addCaseSetSurveyRequest.setCommunityId("f4399405dc48e9bf94bd06b3f06bbe2f");
				

				JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(0).getChildCommunities().getJSONObject(Integer.parseInt(String.valueOf(requestParameters.get("communityId")))-1);
				addCaseSetSurveyRequest.setCommunityId(dataOfCommunity.getString("communityId"));

				addCaseSetSurveyRequest.setLanguageId(Long.valueOf(String.valueOf(requestParameters.get("languageId"))));
				//sendPost(addCaseSetSurveyRequest);
				addCaseSetSurveyRequest.setSectionId(Long.valueOf(String.valueOf(requestParameters.get("sectionId"))));
				addCaseSetSurveyRequest.setSurveyId(Long.valueOf(String.valueOf(requestParameters.get("surveyId"))));
				Object questionResponse = requestParameters.get("questionResponse");
				QuestionResponse qr = new QuestionResponse();
				QuestionResponse dqr = new QuestionResponse();
				Map <String,String> optionMap = new HashMap<String,String>();
				Map <String,String> optiondqrMap = new HashMap<String,String>();
				JSONArray jsonArray = new JSONArray();
				Response answer = new Response();
				Response answerdqr = new Response();
				LinkedList <QuestionResponse> dependentQuestionList = new LinkedList<QuestionResponse>();
				LinkedList <QuestionResponse> questionAnswerList = new LinkedList<QuestionResponse>();
				JSONObject options = new JSONObject();
				JSONObject optionsdqr = new JSONObject();
				
				if(questionResponse instanceof String string)
					jsonArray.add(string);
				
			   for(int j=0;j<jsonArray.size();j++)
				{
					JSONArray innerArray = jsonArray.getJSONArray(j);
					for(int k=0;k<innerArray.size();k++)
					{
						JSONObject objectOfQuestionAnswers = innerArray.getJSONObject(k);
						qr = new QuestionResponse();
						qr.setId(Long.valueOf(String.valueOf(objectOfQuestionAnswers.get("_id"))));
						qr.setTitle(String.valueOf(objectOfQuestionAnswers.get("title")));
						qr.setDescription(String.valueOf(objectOfQuestionAnswers.get("description")));
						qr.setQuestion(String.valueOf(objectOfQuestionAnswers.get("question")));
						qr.setType(String.valueOf(objectOfQuestionAnswers.get("type")));
						options = (JSONObject) objectOfQuestionAnswers.get("optionMap");
						for(int z=0;z<options.size();z++)
							optionMap.put(String.valueOf(z+1), options.getString(String.valueOf(z+1)));
						qr.setOptionMap(optionMap);
						answer.setValue(objectOfQuestionAnswers.getJSONArray("response"));
						qr.setResponse(answer);
						JSONArray innerDependantQuestionsArray = objectOfQuestionAnswers.getJSONArray("dependentQuestionResponse");
						for(int m=0;m<innerDependantQuestionsArray.size();m++)
						{
							JSONObject innerDependantQuestions = innerDependantQuestionsArray.getJSONObject(m);
							dqr = new QuestionResponse();
							answerdqr = new Response();
							dqr.setId(Long.valueOf(String.valueOf(innerDependantQuestions.get("_id"))));
							dqr.setTitle(String.valueOf(innerDependantQuestions.get("title")));
							dqr.setDescription(String.valueOf(innerDependantQuestions.get("description")));
							dqr.setQuestion(String.valueOf(innerDependantQuestions.get("question")));
							dqr.setType(String.valueOf(innerDependantQuestions.get("type")));
							optionsdqr = (JSONObject) innerDependantQuestions.get("optionMap");
							for(int n=0;n<optionsdqr.size();n++)
								optiondqrMap.put(String.valueOf(n+1), optionsdqr.getString(String.valueOf(n+1)));
							dqr.setOptionMap(optiondqrMap);
							answerdqr.setValue(innerDependantQuestions.getJSONArray("response"));
							dqr.setResponse(answerdqr);
							dependentQuestionList.add(dqr);
						}
						qr.setDependentQuestionResponse(dependentQuestionList);
					}
					questionAnswerList.add(qr);
				}
				
				if(questionAnswerList.size()>0)
					addCaseSetSurveyRequest.setQuestionResponse(questionAnswerList);
				if(requestParameters.containsKey("user_id"))
					addCaseSetSurveyRequest.setSnatchbotUserId(String.valueOf(requestParameters.get("user_id")));
				CaseSetSurvey caseSetSurvey = caseSetSurveyRepository.findByCommunityIdAndSnatchbotUserId(addCaseSetSurveyRequest.getCommunityId(),addCaseSetSurveyRequest.getSnatchbotUserId());
				if(caseSetSurvey != null){
					addCaseSetSurveyRequest.setUserId(caseSetSurvey.getUserId());
				}
				else {
					addApplicantRequest.setCommunityId(addCaseSetSurveyRequest.getCommunityId());
					addApplicantRequest.setPreferredLanguageId(addCaseSetSurveyRequest.getLanguageId());
					
					LocationDetails locationDetails = new LocationDetails();
					MasterCommunityRole masterCommunityRole = communityRoleRepository.findByCommunityIdAndRoleNameAndMasterRoleType_RoleType(addCaseSetSurveyRequest.getCommunityId(),
									addApplicantRequest.getUserType() != null ? Constants.APPLICANT_ROLE : Constants.GUEST_ROLE,addApplicantRequest.getUserType() != null ? Constants.APPLICANT_ROLE : Constants.GUEST_ROLE);
					User user = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME),
							addApplicantRequest.getUserName() != null ? addApplicantRequest.getUserName() :  null ,addApplicantRequest.getUserType() != null ? addApplicantRequest.getUserType() : Constants.GUEST_ROLE,
							addApplicantRequest.getCommunityId(), addApplicantRequest.getProfile() != null ? addApplicantRequest.getProfile() :  null,
							masterCommunityRole.getId(), masterCommunityRole.getMasterRoleType().getRoleType() ,
							addApplicantRequest.getVerificationCode(), addApplicantRequest.getDeviceDetails(),addApplicantRequest.getCommunicationDetails(), addApplicantRequest.getPreferredLanguageId() != null ? addApplicantRequest.getPreferredLanguageId() : Constants.DEFAULT_LANGUAGE_ID,locationDetails,"admin");
					
					user = userService.save(user);
					addCaseSetSurveyRequest.setUserId(user.getId());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return addCaseSetSurveyRequest;
	}
	
	@Override
	public String surveySubmission(String requestParameters, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside surveySubmissionUsingMessanger method");

		try {

			if (requestParameters != null) {
				logger.info("service layer request parameters : " + requestParameters);

				Map<String, Object> parameters = splitValues(requestParameters);

				if (parameters.get("communityId") != null) {
				AddCaseSetSurveyRequest addCaseSetSurveyRequest = getRequestParametersFromValues(parameters);

				logger.info("service layer addCaseSetSurveyRequest parameters : " + addCaseSetSurveyRequest);
				

					if (masterSurveyRepository.existsBySurveyIdAndLanguageId(addCaseSetSurveyRequest.getSurveyId(),
							addCaseSetSurveyRequest.getLanguageId())) {

						MasterSurvey masterSurvey = masterSurveyRepository.findBySurveyIdAndLanguageId(
								addCaseSetSurveyRequest.getSurveyId(), addCaseSetSurveyRequest.getLanguageId());

						masterSurvey.setChannelType("MESSENGER");

						if (caseSetSurveySubmissionTypeRepository
								.existsByName(addCaseSetSurveyRequest.getSubmissionType())) {
							CaseSetSurveySubmissionType caseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
									.findByName(addCaseSetSurveyRequest.getSubmissionType());
							addCaseSetSurveyRequest.setSubmissionTypeId(caseSetSurveySubmissionType.getId());
						} else {
							CaseSetSurveySubmissionType caseSetSurveySubmissionType = new CaseSetSurveySubmissionType(
									SequenceGenerator.generateSequence(CaseSetSurveySubmissionType.SEQUENCE_NAME),
									addCaseSetSurveyRequest.getSubmissionType());
							caseSetSurveySubmissionType.setCreatedDate(CommonUtils.getCurrentDate());
							CaseSetSurveySubmissionType savedCaseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
									.save(caseSetSurveySubmissionType);
							addCaseSetSurveyRequest.setSubmissionTypeId(savedCaseSetSurveySubmissionType.getId());
						}

						Date offlineDate = null;
						if (Objects.nonNull(addCaseSetSurveyRequest.getOfflineDate())
								&& !addCaseSetSurveyRequest.getOfflineDate().isEmpty()) {
							offlineDate = CommonUtils.getDate(addCaseSetSurveyRequest.getOfflineDate());
						}

						CaseSetSurvey caseSetSurvey = new CaseSetSurvey(
								SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME),null,
								addCaseSetSurveyRequest.getCommunityId(), addCaseSetSurveyRequest.getLanguageId(),
								addCaseSetSurveyRequest.getUserId(), addCaseSetSurveyRequest.getSocialUID() != null ?addCaseSetSurveyRequest.getSocialUID() : null, addCaseSetSurveyRequest.getSurveyId(),
								masterSurvey.getName(), addCaseSetSurveyRequest.getSectionId(),
								addCaseSetSurveyRequest.getSubmissionTypeId(),
								addCaseSetSurveyRequest.getSubmissionType(), addCaseSetSurveyRequest.getUserDetails(),
								addCaseSetSurveyRequest.getQuestionResponse(), offlineDate,
								addCaseSetSurveyRequest.getSnatchbotUserId() != null
										? addCaseSetSurveyRequest.getSnatchbotUserId()
										: "", true, null,null, null, null, 0,null,null,false,null,null,null,null,null,null);
						caseSetSurvey.setCreatedDate(CommonUtils.getCurrentDate());
						caseSetSurveyRepository.save(caseSetSurvey);

						caseSetSurveyAnalyticsUtils.addCaseSetSurveyAnalytics(addCaseSetSurveyRequest,
								masterSurvey.getName());

						masterSurveyRepository.save(masterSurvey);
						// Delete data from redis
						redisKeyUtils.delete(RedisKeyUtils.MASTER_SURVEY_KEY,masterSurvey.getCommunityId());

						return AppMessages.MSG_ADDED_CASESET_SURVEY;

					}
					logger.info("");
					return new String("Data Not Found");
				}
				logger.info("Input Parameters are wrong");
				return new String("Input Parameters are wrong");
			}
			logger.info("verify api");
			return new String("verify api");
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetPhrasesForVoiceBotResponse> getPhrasesForVoiceBot(
			GetPhrasesForVoiceBotRequest getPhrasesForVoiceBotRequest, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getPhrasesForVoiceBot method");
		
		try {
			if(voicebotPhrasesRepository.existsByCommunityIdAndLanguageId(getPhrasesForVoiceBotRequest.getCommunityId(),getPhrasesForVoiceBotRequest.getLanguageId()))
			{
			
				List <VoicebotPhrases> listVoicebotPhrases = new ArrayList<VoicebotPhrases>();
			if(getPhrasesForVoiceBotRequest.getComponentId() != null) {
				VoicebotPhrases voicebotPhrases = voicebotPhrasesRepository.findByCommunityIdAndComponentIdAndLanguageId(getPhrasesForVoiceBotRequest.getCommunityId(),getPhrasesForVoiceBotRequest.getComponentId(),
						getPhrasesForVoiceBotRequest.getLanguageId());
				listVoicebotPhrases.add(voicebotPhrases);
			}else	
			   listVoicebotPhrases = voicebotPhrasesRepository.findByCommunityIdAndLanguageId(getPhrasesForVoiceBotRequest.getCommunityId(),
					   getPhrasesForVoiceBotRequest.getLanguageId());
			
			if (Objects.nonNull(listVoicebotPhrases) && listVoicebotPhrases.size() > 0)
				return ResponseUtils.getPhrasesForVoiceBotResponse(listVoicebotPhrases.stream().map(VoicebotPhrases::getVoicebotPhrasesDTO).collect(Collectors.toList()));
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
	public String addPhrasesForVoiceBot(@Valid AddPhrasesForVoiceBotRequest addPhrasesForVoiceBotRequest,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside addPhrasesForVoiceBot method");
		try {
			if(!voicebotPhrasesRepository.existsByCommunityIdAndComponentIdAndLanguageId(addPhrasesForVoiceBotRequest.getCommunityId(), addPhrasesForVoiceBotRequest.getComponentId(),
					addPhrasesForVoiceBotRequest.getLanguageId()))
			{
			VoicebotPhrases voicebotPhrases = new VoicebotPhrases(SequenceGenerator.generateSequence(VoicebotPhrases.SEQUENCE_NAME),
					addPhrasesForVoiceBotRequest.getCommunityId(), addPhrasesForVoiceBotRequest.getComponentId(), addPhrasesForVoiceBotRequest.getComponentName(),
					addPhrasesForVoiceBotRequest.getPhrases(),addPhrasesForVoiceBotRequest.getFreeText(),addPhrasesForVoiceBotRequest.getTalkBackBasedOnQuestions(),
					addPhrasesForVoiceBotRequest.getLanguageId());
			
			voicebotPhrases = voicebotPhrasesRepository.save(voicebotPhrases);
			
			return DashboardMessages.ADD_PHRASES;
			}
			return ErrorMessages.DUPLICATE_ENTRY;
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updatePhrasesForVoiceBot(@Valid UpdatePhrasesForVoiceBotRequest updatePhrasesForVoiceBotRequest,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside updatePhrasesForVoiceBot method");
		try {

			if (voicebotPhrasesRepository.existsById(updatePhrasesForVoiceBotRequest.getId())) {

				VoicebotPhrases voicebotPhrases = voicebotPhrasesRepository.findById(updatePhrasesForVoiceBotRequest.getId()).get();
				
				voicebotPhrases = new VoicebotPhrases(
						voicebotPhrases.getId(),
						updatePhrasesForVoiceBotRequest.getCommunityId(), updatePhrasesForVoiceBotRequest.getComponentId(),
						updatePhrasesForVoiceBotRequest.getComponentName() != null ? updatePhrasesForVoiceBotRequest.getComponentName() : voicebotPhrases.getComponentName(),
						updatePhrasesForVoiceBotRequest.getPhrases(),
						updatePhrasesForVoiceBotRequest.getFreeText() != null ? updatePhrasesForVoiceBotRequest.getFreeText() : voicebotPhrases.getFreeText(),
						updatePhrasesForVoiceBotRequest.getTalkBackBasedOnQuestions() != null ? updatePhrasesForVoiceBotRequest.getTalkBackBasedOnQuestions() : voicebotPhrases.getTalkBackBasedOnQuestions(),
								updatePhrasesForVoiceBotRequest.getLanguageId());

				voicebotPhrases = voicebotPhrasesRepository.save(voicebotPhrases);
				
				return DashboardMessages.UPDATE_PHRASES;
			}
			return ErrorMessages.INCORRECT_INPUT_PARAMETERS;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetTriggerWordsForVoiceBotResponse getTriggerWordsForVoiceBot(
			@Valid GetTriggerWordsForVoiceBotRequest getTriggerWordsForVoiceBotRequest, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getTriggerWordsForVoiceBot method");
		
		String redisKey = "";
		try {
			

			if (!StringUtils.isEmpty(getTriggerWordsForVoiceBotRequest.getCommunityId())){
				Community communitynew = communityRepository.findByIsactiveTrueAndId(getTriggerWordsForVoiceBotRequest.getCommunityId());
				if (Objects.nonNull(communitynew)){

			 ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				String jsonString = objectMapper.writeValueAsString(getTriggerWordsForVoiceBotRequest);
					redisKey = RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY + jsonString;
					if (Constants.REDIS.equalsIgnoreCase(communitynew.getCacheProvider()) && communitynew.getFromCache()){
						GetTriggerWordsForVoiceBotResponse cacheData = redisKeyUtils.getDataFromRedis(redisKey,GetTriggerWordsForVoiceBotResponse.class);
						if(Objects.nonNull(cacheData)){
						return cacheData;
						}
					}

					if(communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY) && !Constants.REDIS.equalsIgnoreCase(communitynew.getCacheProvider()) && communitynew.getFromCache()) {
						logger.error("Fetching Cache data from database getTriggerWordsForVoiceBot");
						CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY);
						return communityCacheData.getTriggerWordsForVoiceBotResponse();					}
					else {

			if((getTriggerWordsForVoiceBotRequest.getCommunityId() != null && !getTriggerWordsForVoiceBotRequest.getCommunityId().isEmpty()))
			{
				logger.info("ChatbotServiceImpl - Get data from DB for getTriggerWordsForVoiceBot()");
			VoicebotTriggerWords voicebotTriggerWords = new VoicebotTriggerWords();
			if(voicebotTriggerWordsRepository.existsByCommunityIdAndLanguageId(getTriggerWordsForVoiceBotRequest.getCommunityId(),getTriggerWordsForVoiceBotRequest.getLanguageId())) {	
				voicebotTriggerWords = voicebotTriggerWordsRepository.findByCommunityIdAndLanguageId(getTriggerWordsForVoiceBotRequest.getCommunityId(),
						getTriggerWordsForVoiceBotRequest.getLanguageId());
			}else {
				MasterTriggerWordsForBot masterTriggerWords = masterTriggerWordsForBotRepository.findByLanguageIdAndIsActive(getTriggerWordsForVoiceBotRequest.getLanguageId(),Boolean.TRUE);
				 voicebotTriggerWords = new VoicebotTriggerWords(
						SequenceGenerator.generateSequence(VoicebotTriggerWords.SEQUENCE_NAME),getTriggerWordsForVoiceBotRequest.getCommunityId(),
						masterTriggerWords.getTriggerWords(),masterTriggerWords.getLanguageId());
				
				voicebotTriggerWords = voicebotTriggerWordsRepository.save(voicebotTriggerWords);
				// Delete data from redis
				logger.info("ChatbotServiceImpl - Delete data from redis for getTriggerWordsForVoiceBot()");
				redisKeyUtils.delete(RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY,voicebotTriggerWords.getCommunityId());
			}
			GetTriggerWordsForVoiceBotResponse response = new GetTriggerWordsForVoiceBotResponse(voicebotTriggerWords.getId(), voicebotTriggerWords.getCommunityId(),
						voicebotTriggerWords.getTriggerWords(), voicebotTriggerWords.getLanguageId());
			if (communitynew.getFromCache()) {
				if (Objects.nonNull(response) && Constants.REDIS.equalsIgnoreCase(communitynew.getCacheProvider())) {
					String data = redisKeyUtils.objectToString(response);
					redisKeyUtils.save(redisKey, data);
				} else {
					asyncServiceImpl.saveDataInMobileTriggerWordsForVoiceBot(jsonString, response,  RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY);
				}
			}
			
			return response;
			
					}else {
						throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
					}
					}		
		        }else {
					throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
				}

			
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
	public String addUpdateTriggerWordsForVoiceBot(@Valid AddTriggerWordsForVoiceBotRequest request, UserDTO userDTO) {
		logger.info("Entering addTriggerWordsForVoiceBot - CommunityId: {}, LanguageId: {}", request.getCommunityId(),
				request.getLanguageId());

		if (request.getCommunityId() == null || request.getCommunityId().isEmpty() || request.getLanguageId() == null) {
			return ErrorMessages.INCORRECT_INPUT_PARAMETERS;
		}
		try {
			VoicebotTriggerWords existingWords = voicebotTriggerWordsRepository
					.findByCommunityIdAndLanguageId(request.getCommunityId(), request.getLanguageId());

			if (existingWords != null) {
				existingWords.setTriggerWords(request.getTriggerWords());
				voicebotTriggerWordsRepository.save(existingWords);
				logger.info("Updated trigger words for CommunityId: {}, LanguageId: {}", request.getCommunityId(),
						request.getLanguageId());
			} else {
				VoicebotTriggerWords newTriggerWords = new VoicebotTriggerWords(
						SequenceGenerator.generateSequence(VoicebotTriggerWords.SEQUENCE_NAME),
						request.getCommunityId(), request.getTriggerWords(), request.getLanguageId());
				voicebotTriggerWordsRepository.save(newTriggerWords);
				logger.info("Added new trigger words for CommunityId: {}, LanguageId: {}", request.getCommunityId(),
						request.getLanguageId());
			}

			redisKeyUtils.deleteDataFromCache(request.getCommunityId(), RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY,
					RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY);
			return DashboardMessages.ADD_TRIGGER_WORDS;
		} catch (BaseException e) {
			logger.error("Error in addTriggerWordsForVoiceBot: {}", e.getMessage(), e);
			throw e;
		} catch (Exception e) {
			logger.error("Unexpected error in addTriggerWordsForVoiceBot: {}", e.getMessage(), e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updateTriggerWordsforVoiceBot(
			@Valid UpdateTriggerWordsForVoiceBotRequest updateTriggerWordsForVoiceBotRequest, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside updateTriggerWordsforVoiceBot method");
		try {

			if ((updateTriggerWordsForVoiceBotRequest.getCommunityId() != null && !updateTriggerWordsForVoiceBotRequest.getCommunityId().isEmpty())) {
				VoicebotTriggerWords voicebotTriggerWords = voicebotTriggerWordsRepository.findByCommunityIdAndLanguageId(updateTriggerWordsForVoiceBotRequest.getCommunityId(),
						updateTriggerWordsForVoiceBotRequest.getLanguageId());
				
				voicebotTriggerWords = new VoicebotTriggerWords(
						voicebotTriggerWords.getId(),
						updateTriggerWordsForVoiceBotRequest.getCommunityId(), updateTriggerWordsForVoiceBotRequest.getTriggerWords(),
						updateTriggerWordsForVoiceBotRequest.getLanguageId());

				// Delete data from Redis
				redisKeyUtils.deleteDataFromCache(voicebotTriggerWords.getCommunityId(), RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY, RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY);
				voicebotTriggerWords = voicebotTriggerWordsRepository.save(voicebotTriggerWords);
				//redisKeyUtils.deleteDataFromCache(updateTriggerWordsForVoiceBotRequest.getCommunityId(), RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY, RedisKeyUtils.TRIGGER_WORDS_FOR_VOICE_BOT_KEY);

				return DashboardMessages.UPDATE_TRIGGER_WORDS;
			}
			return ErrorMessages.INCORRECT_INPUT_PARAMETERS;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetCommunityListForBotResponse getCommunityListForBot(String requestParameters,UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getCommunityListForBot method");
		GetCommunityListForBotResponse getCommunityListForBotResponse = new GetCommunityListForBotResponse();
		List<String> communityList = new ArrayList<String>();
		String result = "";
		JSONArray suggRepliesIndex = new JSONArray();
		JSONObject communityName = new JSONObject();
		try {

			List<String> linkedCommunities = new ArrayList<String>();
			linkedCommunities.add("1" + "-" + "OneImpact");
			linkedCommunities.add("2" + "-" + "Mozambique");
			linkedCommunities.add("3" + "-" + "Ukraine");
			String returnData = "";
			String newline = System.lineSeparator();
			for (String linkedCommunitie : linkedCommunities)
				returnData += linkedCommunitie + newline;
			// System.out.println(returnData);
			getCommunityListForBotResponse.setGetCommunityList(returnData);

			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking = parentChildCommunityTemplateLinkingRepository
					.findByCommunityId(String.valueOf(parameters.get("communityId")));

			for (int i = 0; i < parentChildCommunityTemplateLinking.getChildCommunities().size(); i++) {
				communityName = (JSONObject) parentChildCommunityTemplateLinking.getChildCommunities().get(i);
				communityList
						.add(String.valueOf(i + 1) + " - " + String.valueOf(communityName.get("communityName") + "\n"));
				suggRepliesIndex.add(String.valueOf(i + 1));
				
			}
			for (String aCommunityList : communityList) {
				result += aCommunityList + System.lineSeparator();
			}
			getCommunityListForBotResponse.setGetCommunityList(result);
			getCommunityListForBotResponse.setCountOfCommunities(suggRepliesIndex);

			return getCommunityListForBotResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetCommunityListUsingTemplateResponse getCommunityListUsingTemplate(
			@Valid GetCommunityListUsingTemplateRequest getCommunityListUsingTemplateRequest, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getCommunityListUsingTemplate method");
		GetCommunityListUsingTemplateResponse getCommunityListUsingTemplateResponse = new GetCommunityListUsingTemplateResponse();
		ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking  = new ParentChildCommunityTemplateLinking();
		try {
			if(getCommunityListUsingTemplateRequest.getCommunityId() != null)
			{
				if ((getCommunityListUsingTemplateRequest.getCommunityId() != null && !getCommunityListUsingTemplateRequest.getCommunityId().isEmpty()) && (getCommunityListUsingTemplateRequest.getTemplateType() == null)) 
					parentChildCommunityTemplateLinking = parentChildCommunityTemplateLinkingRepository.findByCommunityId(getCommunityListUsingTemplateRequest.getCommunityId());
				else if((getCommunityListUsingTemplateRequest.getCommunityId() != null && !getCommunityListUsingTemplateRequest.getCommunityId().isEmpty()) && (getCommunityListUsingTemplateRequest.getTemplateType() != null && !getCommunityListUsingTemplateRequest.getTemplateType().isEmpty()))
					parentChildCommunityTemplateLinking = parentChildCommunityTemplateLinkingRepository.findByCommunityIdAndTemplateType(getCommunityListUsingTemplateRequest.getCommunityId(),getCommunityListUsingTemplateRequest.getTemplateType());
			
				getCommunityListUsingTemplateResponse.setResponseObject(parentChildCommunityTemplateLinking);
				
				return getCommunityListUsingTemplateResponse;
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
	public GetSurveyListUsingCommunityidResponse getSurveyListUsingCommunityidForBot(String requestParameters,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getSurveyListUsingCommunityidForBot method");
		GetSurveyListUsingCommunityidResponse getSurveyListUsingCommunityidResponse = new GetSurveyListUsingCommunityidResponse();
		List<String> surveyNameList = new ArrayList<String>();
		String result = "";
		MasterSurvey masterSurvey = null;
		JSONArray surveyArray = new JSONArray();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);
			List<MasterSurvey> masterSurveyList = masterSurveyRepository
					.findByCommunityIdAndLanguageId(dataOfCommunity.getString("communityId"), Long.valueOf(
							String.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : "1")));
			for (int i = 0; i < masterSurveyList.size(); i++) {
				masterSurvey = masterSurveyList.get(i);
				surveyNameList.add(String.valueOf(i + 1) + " - " + masterSurvey.getName() + "\n");
				surveyArray.add(masterSurvey.getName());
			}
			for (String aSurveyNameList : surveyNameList) {
				result += aSurveyNameList + System.lineSeparator();
			}
			getSurveyListUsingCommunityidResponse.setResponseString(result);
			getSurveyListUsingCommunityidResponse.setSurveyNames(surveyArray);
			
			// to register user
			if (!userRepository.existsByCommunityIdAndCommunicationDetails_SnatchbotUserId(
					dataOfCommunity.getString("communityId"), String.valueOf(parameters.get("user_id")))) {
				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setSnatchbotUserId(String.valueOf(parameters.get("user_id")));
				if (String.valueOf(parameters.get("channel")) != null)
					communicationDetails.setChannel(String.valueOf(parameters.get("channel")));

				User user = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME), null, Constants.GUEST_ROLE,
						dataOfCommunity.getString("communityId"), null, Long.parseLong("26"), "GuestUser", null, null,
						communicationDetails, Constants.DEFAULT_LANGUAGE_ID, null, "admin");

				user = userService.save(user);
			}
			
			
			return getSurveyListUsingCommunityidResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetSectionListUsingSurveyNameResponse getSectionListUsingSurveyName(String requestParameters,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getSectionListUsingSurveyName method");
		GetSectionListUsingSurveyNameResponse getSectionListUsingSurveyNameResponse = new GetSectionListUsingSurveyNameResponse();
		List<String> sectionNameList = new ArrayList<String>();
		String result = "";
		SurveySection surveySection = null;
		JSONArray surveySectionArray = new JSONArray();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);
			MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndNameAndLanguageId(dataOfCommunity.getString("communityId"),String.valueOf(parameters.get("surveyId")), Long.valueOf(String.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : "1")));
			List<SurveySection> surveySectionList = surveySectionRepository.findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(dataOfCommunity.getString("communityId"),masterSurvey.getSurveyId(),Long.valueOf(String.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : "1")));
			for(int i=0;i<surveySectionList.size();i++)
			{
				surveySection = surveySectionList.get(i);
				sectionNameList.add(String.valueOf(i+1)+" - "+surveySection.getName()+"\n");
				surveySectionArray.add(surveySection.getName());
			}
			for (String aSectionNameList : sectionNameList) {
				result+=aSectionNameList+System.lineSeparator();
			}
			getSectionListUsingSurveyNameResponse.setResponseString(result);
			getSectionListUsingSurveyNameResponse.setSectionNames(surveySectionArray);
			return getSectionListUsingSurveyNameResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetQuestionListUsingSurveySectionNameResponse getQuestionListUsingSurveySectionName(String requestParameters,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getQuestionListUsingSurveySectionName method");
		GetQuestionListUsingSurveySectionNameResponse getQuestionListUsingSurveySectionNameResponse = new GetQuestionListUsingSurveySectionNameResponse();
		List<String> getQuestionList = new ArrayList<String>();
		String result = "";
		SurveySectionQuestions surveySectionQuestions = null;
		JSONArray surveySectionQuestionsArray = new JSONArray();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);
			
			MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndNameAndLanguageIdAndIsActiveTrue(
					dataOfCommunity.getString("communityId"), String.valueOf(parameters.get("surveyId")), Long.valueOf(
							String.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : "1")));
			
			SurveySection surveySection = surveySectionRepository.findByCommunityIdAndSurveyIdAndName(
					dataOfCommunity.getString("communityId"), masterSurvey.getSurveyId(),
					String.valueOf(parameters.get("sectionId")));
			
			List<SurveySectionQuestions> surveySectionQuestionList = surveySectionQuestionsRepository
					.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(dataOfCommunity.getString("communityId"),
							masterSurvey.getSurveyId(), surveySection.getSectionId(), Long.valueOf(String.valueOf(
									parameters.get("languageId") != null ? parameters.get("languageId") : "1")));

			for (int i = 0; i < surveySectionQuestionList.size(); i++) {
				surveySectionQuestions = surveySectionQuestionList.get(i);
				getQuestionList
						.add(String.valueOf(i + 1) + " - " + surveySectionQuestionList.get(i).getQuestion() + "\n");
				surveySectionQuestionsArray.add(surveySectionQuestionList.get(i).getQuestion());
			}
			
			for (String aGetQuestionList : getQuestionList) {
				result += aGetQuestionList + System.lineSeparator();
			}
			getQuestionListUsingSurveySectionNameResponse.setResponseString(result);
			getQuestionListUsingSurveySectionNameResponse.setQuestionNames(surveySectionQuestionsArray);
			return getQuestionListUsingSurveySectionNameResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String remainderNotificationUsingWhatsapp(
			RemainderNotificationUsingWhatsappRequest remainderNotificationUsingWhatsappRequest, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside remainderNotificationUsingWhatsapp method");
		String responseString = null;
		try {
			if(remainderNotificationUsingWhatsappRequest.getPillDates() != null && remainderNotificationUsingWhatsappRequest.getPillDates().size()>0)
			{
				for(int i=0;i<remainderNotificationUsingWhatsappRequest.getPillDates().size();i++)
				{
					SimpleDateFormat parser = new SimpleDateFormat("EEE MMM d yyyy");
					Date date = parser.parse(remainderNotificationUsingWhatsappRequest.getPillDates().getString(i));
					SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
					String formattedDate = formatter.format(date);
					
					Date todaysDate = new Date();
					String formattedTodaysDate = formatter.format(todaysDate);
					 
					if(formattedDate.equals(formattedTodaysDate))
					{
					
						ChatbotConfiguration configDetails = chatbotRepo.findAll().get(0);
						String ACCOUNT_SID = configDetails.getTwilio_new_sid();
						String AUTH_TOKEN = configDetails.getTwilio_auth_token_new();

						Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
						Message message = Message.creator(new com.twilio.type.PhoneNumber("whatsapp:"+remainderNotificationUsingWhatsappRequest.getUserNo()),
								new com.twilio.type.PhoneNumber("whatsapp:"+configDetails.getTwillio_account_mobile_no()),
								"""
								Dear Nina,
								
								Today is your Ormalin pill day!!!
								
								Please take your pill and confirm the same on your calendar in the Ormalin app to stay on track with your schedule.\
								""")
								.create();
						responseString = message.getSid();
						logger.info(responseString);
					}	
				}
				
				
			}
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return responseString;
	}

	@Override
	public String submitResponse(String messageString, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside remainderNotificationUsingWhatsapp method");
		String responseString = null;
		try {
			System.out.println("CaseReport Input\n" + messageString);
			ObjectMapper objectMapper = new ObjectMapper();
			ChatServiceResponse response = new ChatServiceResponse();
			boolean surveySaved = false;

			String message = "Your response has been submitted. \nEnter 0 to continue";
			String communityId = "";
			System.out.println("messageString: " + messageString);

			Map<String, Object> parameters = splitValues(messageString);

			if (parameters != null && parameters.size() > 0) {
				response.setBotID((String) parameters.get("bot_id"));
				response.setModuleID((String) parameters.get("module_id"));
				communityId = (String) parameters.get("communityId");
				SnatchbotRequest snatchbotRequest = new SnatchbotRequest();

				snatchbotRequest.setServiceId((String) parameters.get("serviceId"));
				snatchbotRequest.setCommunityId(communityId);

				// register User
				User user = null;
				if (!userRepository.existsByCommunityIdAndCommunicationDetails_SnatchbotUserId(communityId,
						(String) parameters.get("user_id"))) {

					AddApplicantRequest addApplicantRequest = new AddApplicantRequest();

					addApplicantRequest.setCommunityId(communityId);
					addApplicantRequest.setPreferredLanguageId((long) 1);

					CommunicationDetails communicationDetails = new CommunicationDetails();
					if (parameters.containsKey("channel"))
						communicationDetails.setChannel(((String) parameters.get("channel")).trim());
					communicationDetails.setSnatchbotUserId(((String) parameters.get("user_id")).trim());
					addApplicantRequest.setCommunicationDetails(communicationDetails);

					Profile profile = new Profile();
					if (parameters.containsKey("first_name"))
						profile.setFirstName((String) parameters.get("first_name"));
					if (parameters.containsKey("last_name"))
						profile.setLastName((String) parameters.get("last_name"));
					addApplicantRequest.setProfile(profile);
					
					LocationDetails locationDetails = new LocationDetails();
					MasterCommunityRole masterCommunityRole = communityRoleRepository
							.findByCommunityIdAndRoleNameAndMasterRoleType_RoleType(communityId,
									addApplicantRequest.getUserType() != null ? Constants.APPLICANT_ROLE
											: Constants.GUEST_ROLE,
									addApplicantRequest.getUserType() != null ? Constants.APPLICANT_ROLE
											: Constants.GUEST_ROLE);
					
					user = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME),
							addApplicantRequest.getUserName() != null ? addApplicantRequest.getUserName() : null,
							addApplicantRequest.getUserType() != null ? addApplicantRequest.getUserType()
									: Constants.GUEST_ROLE,
							communityId,
							addApplicantRequest.getProfile() != null ? addApplicantRequest.getProfile() : null,
							masterCommunityRole.getId(), masterCommunityRole.getMasterRoleType().getRoleType(),
							addApplicantRequest.getVerificationCode(), addApplicantRequest.getDeviceDetails(),
							addApplicantRequest.getCommunicationDetails(),
							addApplicantRequest.getPreferredLanguageId() != null
									? addApplicantRequest.getPreferredLanguageId()
									: Constants.DEFAULT_LANGUAGE_ID,
							locationDetails, "admin");

					user = userService.save(user);
				} else {
					user = userRepository.findByCommunityIdAndCommunicationDetails_SnatchbotUserId(communityId,
							(String) parameters.get("user_id"));
				}

				SnatchbotQuestionAnswer qa = null;

				if (parameters.get("rq1") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq1"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq2") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq2"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq3") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq3"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq4") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq4"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq5") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq5"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq6") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq6"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq7") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq7"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq8") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq8"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq9") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq9"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq10") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq10"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}
				if (parameters.get("rq11") != null) {
					qa = objectMapper.readValue((String) parameters.get("rq11"), SnatchbotQuestionAnswer.class);
					(snatchbotRequest.getQuestionnaire()).add(qa);
				}

				// saving the case-service
				if (snatchbotRequest.getQuestionnaire().size() > 0) {

					long serviceId = Long.parseLong(String.valueOf(parameters.get("serviceId")));

					AddCaseForServiceRequest addCaseForServiceRequest = new AddCaseForServiceRequest();
					addCaseForServiceRequest.setCommunityId(communityId);
					addCaseForServiceRequest.setUserId(user.getId());
					addCaseForServiceRequest.setServiceId(serviceId);
					addCaseForServiceRequest.setLanguageId((long) 1);
					
					if (parameters.containsKey("channel")) {
						CommunicationDetails communicationDetails = new CommunicationDetails();
						communicationDetails.setChannel(String.valueOf(parameters.get("channel")));
						addCaseForServiceRequest.setCommunicationDetails(communicationDetails);
					}
						
					CaseStatus caseStatus = new CaseStatus();
					caseStatus.setStatus("Open");
					addCaseForServiceRequest.setCaseStatus(caseStatus);

					List<QuestionResponse> questionResponseList = new ArrayList<QuestionResponse>();
					for (SnatchbotQuestionAnswer questionItr : snatchbotRequest.getQuestionnaire()) {
						QuestionResponse questionResponse = new QuestionResponse();

						ServiceQuestions serviceQuestions = serviceQuestionsRepository
								.findByCommunityIdAndServiceIdAndServiceQuestionId(communityId, serviceId,
										Long.parseLong(questionItr.getServiceQuestionId()))
								.get(0);

						questionResponse.setQuestion(serviceQuestions.getQuestion());
						questionResponse.setTitle(serviceQuestions.getTitle());
						questionResponse.setDescription(serviceQuestions.getTitle());
						questionResponse.setOptionMap(serviceQuestions.getOptionMap());
						questionResponse.setType(serviceQuestions.getType());

						JSONArray responseJsonarray = new JSONArray();
						responseJsonarray.add(questionItr.getAnswerValue());
						Response responseObj = new Response();
						responseObj.setValue(responseJsonarray);
						questionResponse.setResponse(responseObj);

						questionResponseList.add(questionResponse);
					}
					addCaseForServiceRequest.setQuestionResponse(questionResponseList);
					
					Location location = new Location();
					UserDetails userDetails = new UserDetails();
					userDetails.setLocation(location);
					addCaseForServiceRequest.setUserDetails(userDetails);
					
					caseSetService.addCaseForService(addCaseForServiceRequest, userDTO);
					surveySaved = true;
				}

				if (!surveySaved) {
					message = "Failed to Save Survey. Please inform support. \nEnter 0 to continue";
				}
				response.setMessage(message);
			}

			responseString = objectMapper.writeValueAsString(response);
			// System.out.println("Chat Service Response\n" + responseString);
			return responseString;

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetSurveySingleQuestionResponse getSurveySingleQuestion(String requestParameters, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getSurveySingleQuestion method");
		GetSurveySingleQuestionResponse getSurveySingleQuestionResponse = new GetSurveySingleQuestionResponse();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);

			MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndNameAndLanguageIdAndIsActiveTrue(
					dataOfCommunity.getString("communityId"), String.valueOf(parameters.get("surveyId")), Long.valueOf(
							String.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : "1")));

			SurveySection surveySection = surveySectionRepository.findByCommunityIdAndSurveyIdAndNameAndIsActiveTrue(
					dataOfCommunity.getString("communityId"), masterSurvey.getSurveyId(),
					String.valueOf(parameters.get("sectionId")));

			List<SurveySectionQuestions> surveySectionQuestionList = surveySectionQuestionsRepository
					.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(dataOfCommunity.getString("communityId"),
							masterSurvey.getSurveyId(), surveySection.getSectionId(), Long.valueOf(String.valueOf(
									parameters.get("languageId") != null ? parameters.get("languageId") : "1")));

			int inputQuestionNo = Integer.parseInt(String.valueOf(parameters.get("questionNo")));

			if (inputQuestionNo <= surveySectionQuestionList.size()) {

				SurveySectionQuestions surveySectionQuestion = surveySectionQuestionList.get(inputQuestionNo - 1);
				String questionTag = surveySectionQuestion.getQuestion();

				// returning the question & suggested replies
				getSurveySingleQuestionResponse
						.setResponseString(String.valueOf(inputQuestionNo) + " - " + questionTag + "\n");
				if("radio".equalsIgnoreCase(surveySectionQuestion.getType()))
				{
					Map<String, String> optionMap = surveySectionQuestionList.get(inputQuestionNo - 1).getOptionMap();
					JSONArray suggestedReplies = new JSONArray();
					if ((optionMap.values() != null)) {
						optionMap.values().forEach((i) -> {
							suggestedReplies.add(String.valueOf(i));
						});
					}
					getSurveySingleQuestionResponse.setSuggestedReplies(suggestedReplies);
				}
				
			} else {

				LinkedList<QuestionResponse> questionResponseList = new LinkedList<QuestionResponse>();

				JSONObject responseJsonObj = (JSONObject) JSONSerializer
						.toJSON(String.valueOf(parameters.get("response")));
				Iterator responseObjKeyItr = responseJsonObj.keys();
				while (responseObjKeyItr.hasNext()) {

					int questionKey = Integer.parseInt(String.valueOf(responseObjKeyItr.next()));
					
					if(questionKey <= surveySectionQuestionList.size())
					{
						SurveySectionQuestions surveySectionQuestion = surveySectionQuestionList.get(questionKey - 1);
						String questionTag = surveySectionQuestion.getQuestion();

						QuestionResponse questionResponse = new QuestionResponse();
						questionResponse.setQuestion(questionTag);
						questionResponse.setDescription(questionTag);
						questionResponse.setTitle(questionTag);
						questionResponse.setOptionMap(surveySectionQuestion.getOptionMap());
						questionResponse.setType(surveySectionQuestion.getType());

						JSONArray responseArray = new JSONArray();
						responseArray.add(responseJsonObj.getString(String.valueOf(questionKey)));
						Response response = new Response();
						response.setValue(responseArray);
						questionResponse.setResponse(response);

						questionResponseList.add(questionResponse);	
					}
				}

				String communityId = dataOfCommunity.getString("communityId");
				User user = userRepository.findByCommunityIdAndCommunicationDetails_SnatchbotUserId(communityId,
						String.valueOf(parameters.get("user_id")));

				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setChannel(String.valueOf(parameters.get("channel")));
				communicationDetails.setSnatchbotUserId(String.valueOf(parameters.get("user_id")));

				UserDetails userDetails = new UserDetails();

				CaseSetSurvey caseSetSurvey = new CaseSetSurvey(
						SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME),null, communityId,
						Long.valueOf(String
								.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : "1")),
						user.getId(), null, surveySection.getSurveyId(), null, surveySection.getSectionId(), null, null,
						userDetails, questionResponseList, null, String.valueOf(parameters.get("user_id")), true,
						communicationDetails,null, null, null, 0,null,null,false,null,null,null,null,null,null);
				caseSetSurveyRepository.save(caseSetSurvey);

				getSurveySingleQuestionResponse.setResponseString("""
						Thank you! Your response has been submitted.
						Click Restart to go back to the main menu.\
						""");

				JSONArray suggestedReplies = new JSONArray();
				suggestedReplies.add("Restart");
				suggestedReplies.add("Back To Main Menu");
				getSurveySingleQuestionResponse.setSuggestedReplies(suggestedReplies);

			}

			return getSurveySingleQuestionResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public GetServiceSingleQuestionResponse getServiceSingleQuestion(String requestParameters, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getServiceSingleQuestion method");
		GetServiceSingleQuestionResponse getServiceSingleQuestionResponse = new GetServiceSingleQuestionResponse();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);

			MasterService masterService = masterServiceRepository.findByCommunityIdAndNameAndLanguageIdAndIsActiveTrue(
					dataOfCommunity.getString("communityId"), String.valueOf(parameters.get("serviceId")), Long.valueOf(
							String.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : "1")));

			List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
					.findByServiceIdAndIsActiveTrue(masterService.getServiceId());

			int inputQuestionNo = Integer.parseInt(String.valueOf(parameters.get("serviceQuestionNo")));

			System.out.println("inputQuestionNo: " + inputQuestionNo);
			System.out.println("serviceResponse: " + parameters.get("serviceResponse"));
			System.out.println("serviceQuestionsList.size(): " + serviceQuestionsList.size());

			if (inputQuestionNo <= serviceQuestionsList.size()) {

				ServiceQuestions serviceQuestion = serviceQuestionsList.get(inputQuestionNo - 1);
				String questionTag = serviceQuestion.getQuestion();

				// returning the question & suggested replies
				getServiceSingleQuestionResponse
						.setResponseString(String.valueOf(inputQuestionNo) + " - " + questionTag + "\n");
			
				if("radio".equalsIgnoreCase(serviceQuestion.getType()))
				{
					Map<String, String> optionMap = serviceQuestionsList.get(inputQuestionNo - 1).getOptionMap();
					JSONArray suggestedReplies = new JSONArray();
					if ((optionMap.values() != null)) {
						optionMap.values().forEach((i) -> {
							suggestedReplies.add(String.valueOf(i));
						});
					}
					getServiceSingleQuestionResponse.setSuggestedReplies(suggestedReplies);
				}
				
				

			} else {

				List<QuestionResponse> questionResponseList = new ArrayList<QuestionResponse>();

				JSONObject responseJsonObj = (JSONObject) JSONSerializer
						.toJSON(String.valueOf(parameters.get("serviceResponse")));
				
				for(int i = serviceQuestionsList.size()+1; i<20;i++)
					if (responseJsonObj.has(String.valueOf(i)))
						responseJsonObj.remove(String.valueOf(i));
				
				Iterator responseObjKeyItr = responseJsonObj.keys();
				while (responseObjKeyItr.hasNext()) {

					int questionKey = Integer.parseInt(String.valueOf(responseObjKeyItr.next()));

					ServiceQuestions serviceQuestion = serviceQuestionsList.get(questionKey - 1);
					String questionTag = serviceQuestion.getQuestion();

					QuestionResponse questionResponse = new QuestionResponse();
					questionResponse.setQuestion(questionTag);
					questionResponse.setDescription(questionTag);
					questionResponse.setTitle(questionTag);
					if (serviceQuestion.getOptionMap() != null)
						questionResponse.setOptionMap(serviceQuestion.getOptionMap());
					questionResponse.setType(serviceQuestion.getType());

					JSONArray responseArray = new JSONArray();
					responseArray.add(responseJsonObj.getString(String.valueOf(questionKey)));
					Response response = new Response();
					response.setValue(responseArray);
					questionResponse.setResponse(response);

					questionResponseList.add(questionResponse);
				}
				
				String communityId = dataOfCommunity.getString("communityId");
				User user = userRepository.findByCommunityIdAndCommunicationDetails_SnatchbotUserId(communityId,
						String.valueOf(parameters.get("user_id")));

				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setChannel(String.valueOf(parameters.get("channel")));
				communicationDetails.setSnatchbotUserId(String.valueOf(parameters.get("user_id")));

				UserDetails userDetails = new UserDetails();

				CaseStatus caseStatus = new CaseStatus();
				caseStatus.setId((int) 1);
				caseStatus.setStatus("Open");
				caseStatus.setCaseResponderId(user.getId());

				CaseSetForService caseSetForService = new CaseSetForService(
						SequenceGenerator.generateSequence(CaseSetForService.SEQUENCE_NAME), communityId, user.getId(),
						communicationDetails, masterService.getServiceId(), masterService.getName(),
						Long.valueOf(String
								.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : "1")),
						userDetails, caseStatus, questionResponseList, null);
				caseSetService.save(caseSetForService);
				
				getServiceSingleQuestionResponse.setResponseString("""
						Thank you! Your response has been submitted.
						Click Restart to go back to the main menu.\
						""");

				JSONArray suggestedReplies = new JSONArray();
				suggestedReplies.add("Restart");
				suggestedReplies.add("Back To Main Menu");
				getServiceSingleQuestionResponse.setSuggestedReplies(suggestedReplies);

			}

			return getServiceSingleQuestionResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetServiceListUsingCommunityidResponse getServiceListUsingCommunityidForBot(String requestParameters,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getServiceListUsingCommunityidForBot method");
		GetServiceListUsingCommunityidResponse getServiceListUsingCommunityidResponse = new GetServiceListUsingCommunityidResponse();
		List<String> serviceNameList = new ArrayList<String>();
		String result = "";
		MasterService masterService = null;
		JSONArray surveyArray = new JSONArray();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);

			List<MasterService> masterServiceList = masterServiceRepository
					.findByCommunityIdAndLanguageIdAndIsActiveTrue(dataOfCommunity.getString("communityId"), Long.valueOf(
							String.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : "1")));
			for (int i = 0; i < masterServiceList.size(); i++) {
				masterService = masterServiceList.get(i);
				serviceNameList.add(String.valueOf(i + 1) + " - " + masterService.getName() + "\n");
				surveyArray.add(masterService.getName());
			}
			for (String aServiceNameList : serviceNameList) {
				result += aServiceNameList + System.lineSeparator();
			}
			
			getServiceListUsingCommunityidResponse.setResponseString(result);
			getServiceListUsingCommunityidResponse.setSurveyNames(surveyArray);

			// to register user
			if (!userRepository.existsByCommunityIdAndCommunicationDetails_SnatchbotUserId(
					dataOfCommunity.getString("communityId"), String.valueOf(parameters.get("user_id")))) {
				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setSnatchbotUserId(String.valueOf(parameters.get("user_id")));
				if (String.valueOf(parameters.get("channel")) != null)
					communicationDetails.setChannel(String.valueOf(parameters.get("channel")));

				User user = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME), null, Constants.GUEST_ROLE,
						dataOfCommunity.getString("communityId"), null, Long.parseLong("26"), "GuestUser", null, null,
						communicationDetails, Constants.DEFAULT_LANGUAGE_ID, null, "admin");

				user = userService.save(user);
			}

			return getServiceListUsingCommunityidResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetComponentDetailsForBotResponse getComponentDetailsForBot(String requestParameters, UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getComponentDetailsForBot method");
		GetComponentDetailsForBotResponse componentList = new GetComponentDetailsForBotResponse();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);
			MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository.findByCommunityIdAndMasterRoleType_Id(dataOfCommunity.getString("communityId"),Long.parseLong(String.valueOf(parameters.get("roleId") != null ? parameters.get("roleId") : 4)));

			if(Objects.nonNull(masterCommunityRole))
				componentList = customizedComponentList(parameters, masterCommunityRole,dataOfCommunity);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return componentList;
	}
	
	
	public GetComponentDetailsForBotResponse customizedComponentList(Map<String, Object> parameters,MasterCommunityRole masterCommunityRole,JSONObject dataOfCommunity) {
		/*if(masterCommunityRole.getComponentList().getDashboardSections() != null) 
				masterCommunityRole.getComponentList().setDashboardSections(componentHirearchy(getRoleDetailsRequest.getComponentId(),masterCommunityRole.getComponentList().getDashboardSections()));
		*/
		
		
		
		GetComponentDetailsForBotResponse getComponentDetailsForBotResponse = new GetComponentDetailsForBotResponse();
		
		JSONArray componentList = new JSONArray();
		
		if(masterCommunityRole.getComponentList().getDashboardSections() != null) 
			masterCommunityRole.getComponentList().setDashboardSections(null);
		
		if(masterCommunityRole.getComponentList().getMobileSections() != null) 
				masterCommunityRole.getComponentList().setMobileSections(masterCommunityRole.getComponentList().getMobileSections());
		
		if(masterCommunityRole.getComponentList().getMobileSections().size()>0)
		{
			Translations translations = translationsRepository.findByCommunityIdAndLanguageIdAndLabelType(String.valueOf(dataOfCommunity.get("communityId")),Integer.parseInt(String.valueOf(parameters.get("languageId") != null ? parameters.get("languageId") : 1)) , "Mobile");
			for(int i=0;i< masterCommunityRole.getComponentList().getMobileSections().size();i++){
				ComponentVariables componentVariables =  masterCommunityRole.getComponentList().getMobileSections().get(i);
				
				if(!componentVariables.getVisible()){
					for(int j=i;j<componentVariables.getChilds().size();j++){
						ComponentVariables childComponentVariables = componentVariables.getChilds().get(j);
						if(translations.getLabel().containsKey(childComponentVariables.getLabel()))
							componentList.add(translations.getLabel().get(childComponentVariables.getLabel()));
					}
				}
				else
				{
					if(translations.getLabel().containsKey(componentVariables.getLabel()))
						componentList.add(translations.getLabel().get(componentVariables.getLabel()));
				}
					
			}
			getComponentDetailsForBotResponse.setSuggestedReplies(componentList);	
		}
			
		return getComponentDetailsForBotResponse;
	}

	@Override
	public GetContentDataUsingComponentForBotResponse getContentDataUsingComponentForBot(String requestParameters,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getContentDataUsingComponentForBot method");
		GetContentDataUsingComponentForBotResponse contentDatatList = new GetContentDataUsingComponentForBotResponse();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);
			
			ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentNameIgnoreCaseAndIsactive(
					dataOfCommunity.getString("communityId"), Integer.valueOf(String.valueOf(parameters.get("languageId") != null ?  parameters.get("languageId") : 1)),
					String.valueOf(parameters.get("contentName")),Boolean.TRUE);

			if(Objects.nonNull(contentData))
				contentDatatList = customizedContentDataUsingComponent(parameters, contentData);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return contentDatatList;
	}
	
	
	public GetContentDataUsingComponentForBotResponse customizedContentDataUsingComponent(Map<String, Object> parameters,ContentData contentData) {
		GetContentDataUsingComponentForBotResponse getContentDataUsingComponentForBotResponse = new GetContentDataUsingComponentForBotResponse();
		
		List<String> componentList = new ArrayList<String>();
		String result = "";
		JSONArray suggRepliesIndex = new JSONArray();
		ChildContent childContent = new ChildContent();
		
		for (int i = 0; i < contentData.getChild().size(); i++) {
			childContent = contentData.getChild().get(i);
			componentList.add(String.valueOf(i + 1) + " - " + childContent.getContentName() + "\n");
			suggRepliesIndex.add(childContent.getContentName());
		}
		
		for (String aComponentList : componentList) {
			result += aComponentList + System.lineSeparator();
		}
		getContentDataUsingComponentForBotResponse.setResponseString(result);
		getContentDataUsingComponentForBotResponse.setSuggestedReplies(suggRepliesIndex);
		
		return getContentDataUsingComponentForBotResponse;
		
	}
	
	
	@Override
	public GetExtensionDataForContentForBotResponse getExtensionDataForContentForBot(String requestParameters,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getExtensionDataForContentForBot method");
		GetExtensionDataForContentForBotResponse extensionDataList = new GetExtensionDataForContentForBotResponse();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);
			ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentNameIgnoreCaseAndIsactive(
					dataOfCommunity.getString("communityId"), Integer.valueOf(String.valueOf(parameters.get("languageId") != null ?  parameters.get("languageId") : 1)),
					String.valueOf(parameters.get("contentName")),Boolean.TRUE);

			if(Objects.nonNull(contentData))
				extensionDataList = extensionDataForContent(parameters, contentData);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return extensionDataList;
	}
	
	
	public GetExtensionDataForContentForBotResponse extensionDataForContent(Map<String, Object> parameters,ContentData contentData) {
		GetExtensionDataForContentForBotResponse getContentDataUsingComponentForBotResponse = new GetExtensionDataForContentForBotResponse();
		String description = "";
		boolean condition = Objects.nonNull(contentData) && String.valueOf(parameters.get("contentName")).equals(contentData.getContentName()) && contentData.getContentList().size()>0;
		if(condition) {
			for(int a=0;a<contentData.getContentList().size();a++)
			{
				if("".equalsIgnoreCase(contentData.getContentList().get(a).getShortDesc()) || contentData.getContentList().get(a).getShortDesc() == null) 
					description = contentData.getContentList().get(a).getLongDesc();
				else
					description = contentData.getContentList().get(a).getShortDesc();
				getContentDataUsingComponentForBotResponse.setResponseString(description);
			}
		}
		return getContentDataUsingComponentForBotResponse;
	}

	@Override
	public GetChildDataForContentForBotResponse getChildDataForContentForBot(String requestParameters,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getExtensionDataForContentForBot method");
		GetChildDataForContentForBotResponse childContentDataList = new GetChildDataForContentForBotResponse();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);
			ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentNameIgnoreCaseAndIsactive(
					dataOfCommunity.getString("communityId"), Integer.valueOf(String.valueOf(parameters.get("languageId") != null ?  parameters.get("languageId") : 1)),
					String.valueOf(parameters.get("parentContentName")),Boolean.TRUE);

			if(Objects.nonNull(contentData))
				childContentDataList = childContentData(parameters, contentData);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return childContentDataList;
	}
	
	
	public GetChildDataForContentForBotResponse childContentData(Map<String, Object> parameters,ContentData contentData) {
		GetChildDataForContentForBotResponse getChildDataForContentForBotResponse = new GetChildDataForContentForBotResponse();
		JSONArray responseArray = new JSONArray();
		String description = "";
		if(Objects.nonNull(contentData) && String.valueOf(parameters.get("parentContentName")).equals(contentData.getContentName()))
		{
			if(contentData.getChild().size()>0)
			{
				for(int j=0;j<contentData.getChild().size();j++)
				{
					ChildContent childContent = contentData.getChild().get(j);
					
					if(String.valueOf(parameters.get("childContentName")).equals(childContent.getContentName()))
					{
						for(int k=0;k<childContent.getContentList().size();k++)
						{
							if(childContent.getContentList().get(k).getShortDesc() == null && childContent.getContentList().get(k).getLongDesc() == null)
								description = "Data Not Available , Thank You For Your Response";
							if(childContent.getContentList().get(k).getShortDesc() != null && childContent.getContentList().get(k).getLongDesc() != null) 
								description = childContent.getContentList().get(k).getLongDesc();
							if(childContent.getContentList().get(k).getShortDesc() != null && childContent.getContentList().get(k).getLongDesc() == null)
								description = childContent.getContentList().get(k).getShortDesc();
							if(childContent.getContentList().get(k).getLongDesc() != null && childContent.getContentList().get(k).getShortDesc() == null)
								description = childContent.getContentList().get(k).getLongDesc();
								
							getChildDataForContentForBotResponse.setResponseString(description);
						}
						
					}
				}
			}
			responseArray.add("Restart");
			responseArray.add("Main Menu");
			getChildDataForContentForBotResponse.setReplies(responseArray);
		}
		return getChildDataForContentForBotResponse;
	}

	@Override
	public GetLanguageListUsingCommunityForBotResponse getLanguageListUsingCommunityForBot(String requestParameters,
			UserDTO userDTO) {
		logger.info("ChatbotServiceImpl - Inside getLanguageListUsingCommunityForBot method");
		GetLanguageListUsingCommunityForBotResponse languageCommunityList = new GetLanguageListUsingCommunityForBotResponse();
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(0).getChildCommunities().getJSONObject(Integer.parseInt(String.valueOf(parameters.get("communityId")))-1);
			Community community  = communityRepository.findById(String.valueOf(dataOfCommunity.getString("communityId"))).get();
			if(Objects.nonNull(community))
				languageCommunityList = languageForCommunity(parameters, community);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return languageCommunityList;
	}
	
	
	public GetLanguageListUsingCommunityForBotResponse languageForCommunity(Map<String, Object> parameters,Community community) {
		GetLanguageListUsingCommunityForBotResponse getLanguageListUsingCommunityForBotResponse = new GetLanguageListUsingCommunityForBotResponse();
		JSONArray languageArray = new JSONArray();
		boolean condition = Objects.nonNull(community) && community.getCommunityLanguageLinking().size()>0;
		if(condition) {
			for(int j=0;j<community.getCommunityLanguageLinking().size();j++)
			{
				CommunityLanguageLinking communityLanguageLinking = community.getCommunityLanguageLinking().get(j);
				languageArray.add(String.valueOf(communityLanguageLinking.getLanguageName()));
			}
			getLanguageListUsingCommunityForBotResponse.setLanguageList(languageArray);
		}
		return getLanguageListUsingCommunityForBotResponse;
	}

	@Override
	public GetRegistrationOnboardingQuestionResponse getRegistrationQuestions(String requestParameters,
			UserDTO userDTO) {
		logger.info("RegistrationServiceImpl - Inside getRegistrationQuestions method");
		GetRegistrationOnboardingQuestionResponse getRegistrationOnboardingQuestionResponse = new GetRegistrationOnboardingQuestionResponse();
		RegistrationQuestions registrationQuestions = null;
		List<String> onboardingQuestionList = new ArrayList<String>();
		JSONArray onboardingQuestionsArray = new JSONArray();
		String result = "";
		
		try {
			Map<String, Object> parameters = splitValues(requestParameters);
			ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
			JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
					.getChildCommunities()
					.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);
			List<RegistrationQuestions> registrationQuestionList = registrationQuestionsRepository
					.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							dataOfCommunity.getString("communityId"),
							Long.valueOf(String.valueOf(parameters.get("languageId") != null ?  parameters.get("languageId") : 1l)));

			/*
			 * List <GetRegistrationQuestionsResponse> getRegistrationQuestionsResponse =
			 * getRegistrationQuestionnair(registrationQuestionList.stream()
			 * .map(RegistrationQuestions::getRegistrationQuestionsDTO).collect(Collectors.
			 * toList()));
			 */
			
			
		
		for (int i = 0; i < registrationQuestionList.size(); i++) {
			registrationQuestions = registrationQuestionList.get(i);
			onboardingQuestionList.add(String.valueOf(i + 1) + " - " + registrationQuestions.getName() + "\n");
			onboardingQuestionsArray.add(registrationQuestions.getQuestion());
		}
		for (String anOnboardingQuestionList : onboardingQuestionList) {
			result += anOnboardingQuestionList + System.lineSeparator();
		}
		
		getRegistrationOnboardingQuestionResponse.setMessage(result);
		getRegistrationOnboardingQuestionResponse.setSuggestion_replies(onboardingQuestionsArray);

		// to register user
		if (!userRepository.existsByCommunityIdAndCommunicationDetails_SnatchbotUserId(
				dataOfCommunity.getString("communityId"), String.valueOf(parameters.get("user_id")))) {
			CommunicationDetails communicationDetails = new CommunicationDetails();
			communicationDetails.setSnatchbotUserId(String.valueOf(parameters.get("user_id")));
			if (String.valueOf(parameters.get("channel")) != null)
				communicationDetails.setChannel(String.valueOf(parameters.get("channel")));
			
			RegistrationInfoList regitrationInfoList  = new RegistrationInfoList();
			List<RegistrationInfo> regitrationInfoData = new ArrayList<>();
			regitrationInfoList.setLanguageId(Long.valueOf(String.valueOf(parameters.get("languageId") != null ?  parameters.get("languageId") : 1)));
			
			for (RegistrationQuestions aRegistrationQuestionList : registrationQuestionList) {
				RegistrationInfo regitrationInfo = new RegistrationInfo();
				regitrationInfo.setQuestionId(Integer.valueOf(String.valueOf(aRegistrationQuestionList.getQuestionId())));
				regitrationInfo.setQuestionName(aRegistrationQuestionList.getQuestion());
				regitrationInfo.setName(aRegistrationQuestionList.getName());
				regitrationInfo.setQuestionType(aRegistrationQuestionList.getType());
				regitrationInfo.setOptionMap(aRegistrationQuestionList.getOptionMap());
				regitrationInfoData.add(regitrationInfo);
			}
			regitrationInfoList.setRegistrationInfo(regitrationInfoData);

			User user = new User(SequenceGenerator.generateSequence(User.SEQUENCE_NAME), null, Constants.GUEST_ROLE,
					dataOfCommunity.getString("communityId"), null, Long.parseLong("26"), "GuestUser", null, null,
					communicationDetails, Constants.DEFAULT_LANGUAGE_ID, null, "admin");

			user = userService.save(user);
			
			UserRegistrationInfo userRegistrationInfo = new UserRegistrationInfo(
					SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME), user.getId(),
					user.getUserName(), user.getUserType(), user.getCommunityId(),
					regitrationInfoList,new LocationDetails(),Boolean.TRUE);
			
			userRegistrationInfoRepository.save(userRegistrationInfo);
		}
		
		return getRegistrationOnboardingQuestionResponse;
				
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	
private List<GetRegistrationQuestionsResponse> getRegistrationQuestionnair(List<RegistrationQuestionsDTO> registrationQuestionsDTOList) {
		
		List<GetRegistrationQuestionsResponse> getRegistrationQuestionsResponseList = new LinkedList();

		for (RegistrationQuestionsDTO registrationQuestionsDTO : registrationQuestionsDTOList) {
			
			List<RegistrationQuestionResponse> registrationQuestionsResponseList = new LinkedList();
			
			List<RegistrationDependentQuestions> registrationDependentQuestions = getDependentQuestionsByQuestionId(
					registrationQuestionsDTO);
			
			List<RegistrationDependentQuestionsResponse> registrationDependentQuestionsResponse = new LinkedList();
			
			for(RegistrationDependentQuestions dependentQuestion : registrationDependentQuestions) {
				
				if (dependentQuestion.getDependentSubQuestionId() == null || (dependentQuestion.getDependentSubQuestionId() != null && dependentQuestion.getDependentSubQuestionId().intValue() ==  0) ) {
					
					RegistrationDependentQuestionsResponse dependentQuestionsResponse = new RegistrationDependentQuestionsResponse(
							dependentQuestion.getId(), dependentQuestion.getQuestionId(),
							registrationQuestionsDTO.getLanguageId(),
							dependentQuestion.getSubQuestionId() != null ? dependentQuestion.getSubQuestionId() : 0l,
							dependentQuestion.getDependentSubQuestionId() != null
									? dependentQuestion.getDependentSubQuestionId()
									: 0l,
							dependentQuestion.getTitle(), dependentQuestion.getSelectedOption(),
							dependentQuestion.getQuestion(),dependentQuestion.getName(), dependentQuestion.getType(),
							dependentQuestion.getOptionMap(), dependentQuestion.getIsValidation(), dependentQuestion.getValidations(), dependentQuestion.getIsMandatory(),
							registrationDependentQuestionsResponse, dependentQuestion.getSequenceId(),dependentQuestion.getIsActive(),dependentQuestion.getCommonIdentifier(),
							dependentQuestion.getImageTags() != null ? dependentQuestion.getImageTags() : null , dependentQuestion.getIsVisibleforApp());
							dependentQuestionsResponse.setOptionLabelMap(dependentQuestion.getOptionLabelMap()!=null?dependentQuestion.getOptionLabelMap():null);
					dependentQuestionsResponse = getChildSubQuestions(registrationQuestionsDTO, dependentQuestionsResponse);
					
					registrationDependentQuestionsResponse.add(dependentQuestionsResponse);
				}
			}
					
			RegistrationQuestionResponse registrationQuestionResponse = new RegistrationQuestionResponse(registrationQuestionsDTO.getId(),registrationQuestionsDTO.getQuestionId(),
					registrationQuestionsDTO.getTitle(), registrationQuestionsDTO.getDescription(), registrationQuestionsDTO.getQuestion(),registrationQuestionsDTO.getName(),
					registrationQuestionsDTO.getType(), registrationQuestionsDTO.getOptionMap(),null, registrationQuestionsDTO.getOptionLabelMap()!=null?registrationQuestionsDTO.getOptionLabelMap():null, registrationQuestionsDTO.getIsValidation(), registrationQuestionsDTO.getValidations(), registrationQuestionsDTO.getIsMandatory(),
					registrationQuestionsDTO.getIsActive(), registrationQuestionsDTO.getLanguageId(),registrationQuestionsDTO.getSequenceId(), 
					registrationQuestionsDTO.getQuestionCategory() != null ? registrationQuestionsDTO.getQuestionCategory() : null,
							registrationDependentQuestionsResponse,registrationQuestionsDTO.getCommonIdentifier() != null ? registrationQuestionsDTO.getCommonIdentifier() : null,
									registrationQuestionsDTO.getImageTags() != null ? registrationQuestionsDTO.getImageTags() : null , registrationQuestionsDTO.getIsVisibleforApp());

			registrationQuestionsResponseList.add(registrationQuestionResponse);

			GetRegistrationQuestionsResponse getRegistrationQuestionsResponse = new GetRegistrationQuestionsResponse(
					registrationQuestionsDTO.getCommunityId(), 
					registrationQuestionsDTO.getLanguageId(), 
					registrationQuestionsResponseList);

			getRegistrationQuestionsResponseList.add(getRegistrationQuestionsResponse);

		}
		return getRegistrationQuestionsResponseList;
	}


private List<RegistrationDependentQuestions> getDependentQuestionsByQuestionId(
		RegistrationQuestionsDTO registrationQuestionsDTO){
	
	List<RegistrationDependentQuestions> registrationDependentQuestions = new LinkedList();

	registrationDependentQuestions = registrationDependentQuestionsRepository
				.findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(registrationQuestionsDTO.getQuestionId(),
						registrationQuestionsDTO.getLanguageId());
			
		
	return registrationDependentQuestions;
		
	}


private RegistrationDependentQuestionsResponse getChildSubQuestions(RegistrationQuestionsDTO registrationQuestionsDTO,
		RegistrationDependentQuestionsResponse dependentQuestionsResponse) {
	
	List<RegistrationDependentQuestionsResponse> childResponseList = new ArrayList<RegistrationDependentQuestionsResponse>();

	if (registrationDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
			registrationQuestionsDTO.getQuestionId(),
			registrationQuestionsDTO.getLanguageId(), dependentQuestionsResponse.getSubQuestionId())) {

		List<RegistrationDependentQuestions> childQuestionList = registrationDependentQuestionsRepository
				.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
						registrationQuestionsDTO.getQuestionId(),
						registrationQuestionsDTO.getLanguageId(),
						dependentQuestionsResponse.getSubQuestionId());
		for (RegistrationDependentQuestions childQuestion : childQuestionList) {

			RegistrationDependentQuestionsResponse registrationQuestion = new RegistrationDependentQuestionsResponse(
					childQuestion.getId(), childQuestion.getQuestionId(),
					registrationQuestionsDTO.getLanguageId(),
					childQuestion.getSubQuestionId() != null ? childQuestion.getSubQuestionId() : 0l,
							childQuestion.getDependentSubQuestionId() != null
							? childQuestion.getDependentSubQuestionId()
							: 0l,
							childQuestion.getTitle(), childQuestion.getSelectedOption(),
							childQuestion.getQuestion(),childQuestion.getName(), childQuestion.getType(),
					childQuestion.getOptionMap(), childQuestion.getIsValidation(), childQuestion.getValidations(), childQuestion.getIsMandatory(),
					null, childQuestion.getSequenceId(),childQuestion.getIsActive(),
					childQuestion.getCommonIdentifier() != null ? childQuestion.getCommonIdentifier() : null,
							childQuestion.getImageTags() != null ? 	childQuestion.getImageTags() : null , childQuestion.getIsVisibleforApp());
			registrationQuestion.setOptionLabelMap(childQuestion.getOptionLabelMap()!=null?childQuestion.getOptionLabelMap():null);		
			if(registrationDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
					registrationQuestionsDTO.getQuestionId(),
					registrationQuestionsDTO.getLanguageId(), childQuestion.getSubQuestionId())) {
				registrationQuestion = getChildSubQuestions(registrationQuestionsDTO,registrationQuestion);
			}
			
			childResponseList.add(registrationQuestion);
		}
	}
	dependentQuestionsResponse.setDependentQuestionsList(childResponseList);

	return dependentQuestionsResponse;
}

@Override
public GetRegistrationOnboardingSingleQuestionResponse getRegistrationOnboardingSingleQuestion(String requestParameters,
		UserDTO userDTO) {
	logger.info("ChatbotServiceImpl - Inside getRegistrationOnboardingSingleQuestion method");
	GetRegistrationOnboardingSingleQuestionResponse getRegistrationOnboardingSingleQuestionResponse = new GetRegistrationOnboardingSingleQuestionResponse();
	try {
		Map<String, Object> parameters = splitValues(requestParameters);
		ParentChildCommunityTemplateLinking parentChildCommunityTemplateLinking= parentChildCommunityTemplateLinkingRepository.findByCommunityId(String.valueOf(parameters.get("communityId")));
		JSONObject dataOfCommunity = parentChildCommunityTemplateLinkingRepository.findAll().get(Integer.parseInt(String.valueOf(parentChildCommunityTemplateLinking.getId()))-1)
				.getChildCommunities()
				.getJSONObject(Integer.parseInt(String.valueOf(parameters.get("linkingCommunityId"))) - 1);
		
		List<RegistrationQuestions> registrationQuestionList = registrationQuestionsRepository
				.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
						dataOfCommunity.getString("communityId"),
						Long.valueOf(String.valueOf(parameters.get("languageId") != null ?  parameters.get("languageId") : 1l)));
		
		RegistrationQuestions registrationQuestions= registrationQuestionsRepository
				.findByCommunityIdAndQuestionIdAndLanguageId(
						dataOfCommunity.getString("communityId"),Long.valueOf(String.valueOf(parameters.get("questionId"))),
						Long.valueOf(String.valueOf(parameters.get("languageId") != null ?  parameters.get("languageId") : 1l)));

		int inputQuestionNo = Integer.parseInt(String.valueOf(parameters.get("registrationQuestionNo")));

		if (inputQuestionNo <= registrationQuestionList.size()) {

			RegistrationQuestions registrationSingleQuestions = registrationQuestionList.get(inputQuestionNo - 1);
			String questionTag = registrationSingleQuestions.getQuestion();

			// returning the question & suggested replies
			getRegistrationOnboardingSingleQuestionResponse
					.setResponseString(String.valueOf(inputQuestionNo) + " - " + questionTag + "\n");

			Map<Integer, String> optionMap = registrationQuestionList.get(inputQuestionNo - 1).getOptionMap();
			JSONArray suggestedReplies = new JSONArray();
			if ((optionMap.values() != null)) {
				optionMap.values().forEach((i) -> {
					suggestedReplies.add(String.valueOf(i));
				});
			}
			getRegistrationOnboardingSingleQuestionResponse.setSuggestedReplies(suggestedReplies);

		} else {

			List<RegistrationInfo> questionResponseList = new ArrayList<RegistrationInfo>();
			
			RegistrationInfoList questionOptionResponse = new RegistrationInfoList();
			
			JSONObject responseJsonObj = (JSONObject) JSONSerializer
					.toJSON(String.valueOf(parameters.get("registrationQuestionResponse")));
			
			for(int i = registrationQuestionList.size()+1; i<20;i++)
				if (responseJsonObj.has(String.valueOf(i)))
					responseJsonObj.remove(String.valueOf(i));
			
			Iterator responseObjKeyItr = responseJsonObj.keys();
			while (responseObjKeyItr.hasNext()) {

				int questionKey = Integer.parseInt(String.valueOf(responseObjKeyItr.next()));

				RegistrationQuestions registrationSingleQuestions = registrationQuestionList.get(questionKey - 1);
				String questionTag = registrationSingleQuestions.getQuestion();

				RegistrationInfo registrationInfo = new RegistrationInfo();
				registrationInfo.setName(questionTag);
				registrationInfo.setQuestionName(questionTag);
				registrationInfo.setQuestionId(Integer.parseInt(String.valueOf(registrationSingleQuestions.getQuestionId())));
					
				registrationInfo.setOptionMap(registrationSingleQuestions.getOptionMap());
				registrationInfo.setQuestionType(registrationSingleQuestions.getType());

				JSONArray responseArray = new JSONArray();
				responseArray.add(responseJsonObj.getString(String.valueOf(questionKey)));
				registrationInfo.setResponse(responseArray);

				questionResponseList.add(registrationInfo);
				
				questionOptionResponse.setRegistrationInfo(questionResponseList);
				
				User user = userRepository.findByCommunityIdAndCommunicationDetails_SnatchbotUserId(dataOfCommunity.getString("communityId"), String.valueOf(parameters.get("user_id")));
				
				UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByUserIdAndCommunityId(user.getId(), dataOfCommunity.getString("communityId"));
				userRegistrationInfo.setRegistrationInfoList(questionOptionResponse);
				userRegistrationInfoRepository.save(userRegistrationInfo);
			}
			
			
			
			getRegistrationOnboardingSingleQuestionResponse.setResponseString("""
					Thank you! Your response has been submitted.
					Click Next To Proceed\
					""");

			JSONArray suggestedReplies = new JSONArray();
			suggestedReplies.add("Next");
			getRegistrationOnboardingSingleQuestionResponse.setSuggestedReplies(suggestedReplies);

		}

		return getRegistrationOnboardingSingleQuestionResponse;
	} catch (BaseException e) {
		logger.error(e);
		throw e;
	} catch (Exception e) {
		logger.error(e);
		throw new InternalServerException();
	}
}

@Override
public String addCalendarReminderForRasaBot(List<AddCalendarReminderForRasaBotRequest> addCalendarReminderForRasaBotRequestList,
		UserDTO userDTO) {
	logger.info("GetConnectedServiceImpl - Inside saveCalendarReminderForRasaBot method");

	try {/*
		
		for(AddCalendarReminderForRasaBotRequest addCalendarReminderForRasaBotRequest : addCalendarReminderForRasaBotRequestList) {

		if (addCalendarReminderForRasaBotRequest.getCommunityId() != null  && addCalendarReminderForRasaBotRequest.getStartDate() != null && addCalendarReminderForRasaBotRequest.getEndDate() != null ) {
				
			
			CalendarReminders calendarReminders = new CalendarReminders(SequenceGenerator.generateSequence(CalendarReminders.SEQUENCE_NAME),
						addCalendarReminderForRasaBotRequest.getCommunityId(),addCalendarReminderForRasaBotRequest.getApplicantId() != null ? addCalendarReminderForRasaBotRequest.getApplicantId() : 0 ,

						addCalendarReminderForRasaBotRequest.getSocialUID() != null ? addCalendarReminderForRasaBotRequest.getSocialUID() : null,
								addCalendarReminderForRasaBotRequest.getSocialType() != null ? addCalendarReminderForRasaBotRequest.getSocialType() : "Webapp",
						addCalendarReminderForRasaBotRequest.getTitle(),
						addCalendarReminderForRasaBotRequest.getStartDate(),addCalendarReminderForRasaBotRequest.getEndDate(),
						addCalendarReminderForRasaBotRequest.getInterval(),addCalendarReminderForRasaBotRequest.getUnit(),
						addCalendarReminderForRasaBotRequest.getDescription(),
						addCalendarReminderForRasaBotRequest.getQuery(),addCalendarReminderForRasaBotRequest.getTriggerTime(),
						addCalendarReminderForRasaBotRequest.getCronExpression(),
						addCalendarReminderForRasaBotRequest.getIsactive(), Boolean.FALSE,
						new Date(), new Date());
				
			calendarReminders = calenderReminderRepository.save(calendarReminders);
			
			// adding individual entries in daywise reminders
			
			saveDaywiseReminders(calendarReminders);
		}
		}
		throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	*/
		
		return DashboardMessages.MSG_CALENDER_REMINDER_ADD_FOR_BOT;
	} catch (BaseException e) {
		logger.error(e);
		throw e;

	} catch (Exception e) {
		logger.error(e);
		throw new InternalServerException();
	}
}

private void saveDaywiseReminders(CalendarReminders calendarReminders) throws ParseException {/*
	
	Date startDate = new SimpleDateFormat("dd/MM/yyyy").parse(calendarReminders.getStartDate());

	Date endDate = new SimpleDateFormat("dd/MM/yyyy").parse(calendarReminders.getEndDate());
	
	List<Date> datesBetweenList = getDatesBetween(startDate,endDate);
	
	List<DaywiseReminders> daywiseReminderList = new ArrayList<DaywiseReminders>();
	for(Date date : datesBetweenList) {
		
		DaywiseReminders day = new DaywiseReminders(
				SequenceGenerator.generateSequence(DaywiseReminders.SEQUENCE_NAME),
				calendarReminders.getId(), new SimpleDateFormat("dd/MM/yyyy").format(date), calendarReminders.getCronExpression(),
				calendarReminders.getIsactive(),false,false);
		daywiseReminderList.add(day);
		
	}

	DaywiseReminders lastDate = new DaywiseReminders(
			SequenceGenerator.generateSequence(DaywiseReminders.SEQUENCE_NAME),
			calendarReminders.getId(), calendarReminders.getEndDate(), calendarReminders.getCronExpression(),
			calendarReminders.getIsactive(),false,false);
	
	daywiseReminderList.add(lastDate);
	
	daywiseRemindersRepository.saveAll(daywiseReminderList);
*/}

@Override
public List<GetCalendarReminderForRasaBotByApplicantIdResponse> getCalendarReminderForRasaBotByApplicantId(
		GetCalendarReminderForRasaBotByApplicantIdRequest getCalendarReminderForRasaBotByApplicantIdRequest,
		UserDTO userDTO) {
	
	logger.info("GetConnectedServiceImpl - Inside getCalendarReminderForRasaBotByApplicantId method");
	List<CalendarReminders> listOfCalendarReminderForRasaBot = new ArrayList<CalendarReminders>();

	try {
		if (getCalendarReminderForRasaBotByApplicantIdRequest.getApplicantId()!= null) {
				listOfCalendarReminderForRasaBot = calendarReminderRepository.findByCommunityIdAndUserIdAndIsactiveTrue(getCalendarReminderForRasaBotByApplicantIdRequest.getCommunityId(),getCalendarReminderForRasaBotByApplicantIdRequest.getApplicantId());
			
			if (Objects.nonNull(listOfCalendarReminderForRasaBot) && listOfCalendarReminderForRasaBot.size() > 0)
                return ResponseUtils.getCalendarReminderForRasaBotByApplicantIdResponse(listOfCalendarReminderForRasaBot.stream().map(CalendarReminders::getCalendarRemindersDTO).collect(Collectors.toList()));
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

	public static List<Date> getDatesBetween(Date startDate, Date endDate) {

		List<Date> datesInRange = new ArrayList<>();
		Calendar calendar = new GregorianCalendar();
		calendar.setTime(startDate);
		
		

		Calendar endCalendar = new GregorianCalendar();
		endCalendar.setTime(endDate);

		while (calendar.before(endCalendar)) {
			Date result = calendar.getTime();
			datesInRange.add(result);
			calendar.add(Calendar.DATE, 1);
		}
		return datesInRange;
	}	


}