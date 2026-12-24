package com.dure.imonitor.twilio.survey.controllers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.dure.imonitor.async.service.impl.CaseServiceAsyncImpl;
import com.dure.imonitor.async.service.impl.CasesetSurveyAsyncImpl;
import com.dure.imonitor.async.service.impl.MasterBotAsyncImpl;
import com.dure.imonitor.async.service.impl.UserServiceAsyncImpl;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.CasesAggregatedData;
import com.dure.imonitor.cases.model.ServiceIndicatorQuestionData;
import com.dure.imonitor.cases.model.SurveyAggregatedData;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.CasesQuestions;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.SurveyQuestions;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.request.GetCommunityChannelConfigurationRequest;
import com.dure.imonitor.community.response.CommunityListResponse;
import com.dure.imonitor.community.response.GetCommunityChannelConfigurationResponse;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.FlatRegistrationQuestion;
import com.dure.imonitor.getinvolved.model.FlatRegistrationQuestionModel;
import com.dure.imonitor.getinvolved.model.FlatRegistrationQuestionUserWiseModel;
import com.dure.imonitor.getinvolved.model.FlatServiceQuestionModel;
import com.dure.imonitor.getinvolved.model.FlatServiceQuestionUserWiseModel;
import com.dure.imonitor.getinvolved.model.FlatServiceQuestions;
import com.dure.imonitor.getinvolved.model.FlatSurveyQuestionModel;
import com.dure.imonitor.getinvolved.model.FlatSurveyQuestionUserWiseModel;
import com.dure.imonitor.getinvolved.model.FlatSurveyQuestions;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySection;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveyDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionQuestionsRepository;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.master.model.MasterCaseStatus;
import com.dure.imonitor.master.request.NextQuestionRequest;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.twilio.survey.models.BotRequestResponse;
import com.dure.imonitor.twilio.survey.models.Response;
import com.dure.imonitor.twilio.survey.models.TwilioBotSelectOption;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.twilio.survey.services.TwilioSurveyService;
import com.dure.imonitor.twilio.survey.util.QuestionResponseParser;
import com.dure.imonitor.twilio.survey.util.QuestionResponseTwiMLUtil;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.pojo.UserRegistrationQuestion;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@RestController
@RequestMapping("/v1.0/botmaster")
public class MasterBotController {

	private static final Logger logger = LogManager.getLogger(MasterBotController.class);

	@Autowired
	private TwilioSurveyService twilioService;
	@Autowired
	CommunityService communityService;
	@Autowired
	SurveyService surveyService;
	@Autowired
	private CaseSetSurveyService caseSetSurveyService;
	@Autowired
	private CaseSetService caseSetService;
	@Autowired
	private CaseSetSurveyRepository repo;
	@Autowired
	private NearmeRepository nearmeRepo;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;
	
	@Value("${server.servlet.contextPath}")
	String contextPath;
	
	@Autowired
	private MasterCommunityRoleRepository masterCommunityRoleRepository;
	
	@Autowired
	private UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	
	@Autowired
	private RegistrationQuestionsRepository registrationQuestionsRepository;
	
	@Autowired
	SurveySectionQuestionsRepository surveySectionQuestionsRepository;

	@Autowired
	SurveyDependentQuestionsRepository surveyDependentQuestionsRepository;
	
	@Autowired
	private CaseServiceAsyncImpl caseServiceAsyncImpl;
	
	@Autowired
	MasterBotAsyncImpl masterBotAsyncImpl;
	
	@Autowired
	CasesetSurveyAsyncImpl casesetSurveyAsyncImpl;

	@Autowired
	private UserServiceAsyncImpl userServiceAsyncImpl;
	
	@Autowired
	private CommunityRepository communityRepository;
	
	@Autowired
	private RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;
	
	@Autowired
	MongoTemplate mongoTemplate;
	/**
	 * SMS endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. As SMS is just a message instead of a long
	 * running call, we store state by mapping a Twilio's Cookie to a Session
	 */
	@RequestMapping(value = "/bot/whatsApp", method = { RequestMethod.GET, RequestMethod.POST })
	public void whatsApp(HttpServletRequest request, HttpServletResponse response, TwilioRequestResponse twilioRequest)
			throws Exception {

		String phoneNumber = twilioRequest.getFrom();

		TwilioBotSelectOption selectedOption = twilioService.findBotByFromNumber(phoneNumber);
		AtomicLong ordinal = new AtomicLong(1);
		AtomicReference<String> msgStr = new AtomicReference<String>();
		if (selectedOption == null) {
			List<CommunityListResponse> communities = communityService.getBotConfigComminities();

			msgStr.set("Hi, Please select a community number from below list ");
			communities.forEach(community -> {
				msgStr.set(msgStr.get() + " \n" + ordinal.getAndIncrement() + " " + community.getCommunityName());
			});
			selectedOption = new TwilioBotSelectOption();
			selectedOption.setFromNumber(phoneNumber);
			selectedOption.setCommunities(communities);
			selectedOption.setQuestionIndex(1);
			selectedOption.setLastSelectedOption("selectCommunity");
			selectedOption.setId(SequenceGenerator.generateSequence(TwilioBotSelectOption.SEQUENCE_NAME));
			twilioService.saveBotConfig(selectedOption);
			response.getWriter().print(QuestionResponseTwiMLUtil.messagingBotResponse(msgStr.get()));
		} else if ("selectCommunity".equalsIgnoreCase(selectedOption.getLastSelectedOption())) {
			if (selectedOption.getCommunities().size() >= Integer.parseInt(twilioRequest.getBody())) {
				msgStr.set("Please select language ");
				selectedOption.setCommunityId(selectedOption.getCommunities()
						.get(Integer.parseInt(twilioRequest.getBody()) - 1).getCommunityId());
				selectedOption.setCommunityName(selectedOption.getCommunities()
						.get(Integer.parseInt(twilioRequest.getBody()) - 1).getCommunityName());
				List<CommunityLanguageLinking> languageList = communityService
						.getCommunityLinkedLanguages(selectedOption.getCommunityId());
				languageList.forEach(community -> {
					msgStr.set(msgStr.get() + " \n" + ordinal.getAndIncrement() + " " + community.getLanguageName());
				});
				selectedOption.setLanguages(languageList);
				selectedOption.setQuestionIndex(selectedOption.getQuestionIndex() + 1);
				selectedOption.setLastSelectedOption("selectLanguage");
				twilioService.saveBotConfig(selectedOption);
			} else {
				msgStr.set(" Please select community number from below list ");
				selectedOption.setQuestionIndex(selectedOption.getQuestionIndex() - 1);

				selectedOption.getCommunities().forEach(community -> {
					msgStr.set(msgStr.get() + " \n" + ordinal.getAndIncrement() + " " + community.getCommunityName());
				});
			}
			response.getWriter().print(QuestionResponseTwiMLUtil.messagingBotResponse(msgStr.get()));
		}

		else
			response.getWriter()
					.print(getSaveResponseRedirectWhatsApp(selectedOption, twilioRequest, request, response));

		response.setContentType("application/xml");
	}

	private List<BotRequestResponse> messageFromBot(TwilioRequestResponse twilioRequest,
			TwilioBotSelectOption selectedOption) throws JsonProcessingException {
		// request url
		String url = selectedOption.getBotUrl();

		// create headers
		HttpHeaders headers = new HttpHeaders();
		// set `content-type` header
		headers.setContentType(MediaType.APPLICATION_JSON);
		// set `accept` header
		headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

		// request body parameters
		Map<String, Object> map = new HashMap<>();
		map.put("sender", selectedOption.getFromNumber());
		map.put("message", twilioRequest.getBody());

		// build the request
		HttpEntity<Map<String, Object>> entity = new HttpEntity<>(map, headers);

		// send POST request
//		CloseableHttpClient httpClient = HttpClients.custom().setSSLHostnameVerifier(new NoopHostnameVerifier())
//				.build();
//		HttpComponentsClientHttpRequestFactory reqFactory = new HttpComponentsClientHttpRequestFactory();
//		reqFactory.setHttpClient(httpClient);
//
//		ResponseEntity<String> botResponse = new RestTemplate(reqFactory).exchange(url, HttpMethod.POST, entity,
//				String.class);// restTemplate.postForEntity(url, entity, String.class);

		
		CloseableHttpClient httpClient = HttpClients.custom().setSSLHostnameVerifier(new NoopHostnameVerifier())
				.build();
		HttpComponentsClientHttpRequestFactory reqFactory = new HttpComponentsClientHttpRequestFactory();
		reqFactory.setHttpClient((HttpClient) httpClient);

		ResponseEntity<String> botResponse = new RestTemplate(reqFactory).exchange(url, HttpMethod.POST, entity,
				String.class);
		
		// check response
		if (botResponse.getStatusCode() == HttpStatus.OK) {
			System.out.println("Request Successful");
			System.out.println(botResponse.getBody());
		} else {
			System.out.println("Request Failed");
			System.out.println(botResponse.getStatusCode());
		}

		ObjectMapper mapper = new ObjectMapper();
		return mapper.readValue(botResponse.getBody(), new TypeReference<ArrayList<BotRequestResponse>>() {
		});
	}

	private String getSaveResponseRedirectWhatsApp(TwilioBotSelectOption selectedOption,
			TwilioRequestResponse twilioRequest, HttpServletRequest request, HttpServletResponse response)
			throws Exception {
		AtomicLong ordinal = new AtomicLong(1);
		AtomicReference<String> msgStr = new AtomicReference<String>("");
		if (twilioRequest.getBody() != null && (twilioRequest.getBody().toUpperCase().contains("SWITCH COMMUNITY")
				|| twilioRequest.getBody().toUpperCase().contains("SWITCH BOT"))) {
			List<CommunityListResponse> communities = communityService.getBotConfigComminities();

			msgStr.set("Hi, Please select a community ");
			communities.forEach(community -> {
				msgStr.set(msgStr.get() + " \n" + ordinal.getAndIncrement() + " " + community.getCommunityName());
			});
			selectedOption.setLastSelectedOption("selectCommunity");
			selectedOption.setSurveys(null);
			selectedOption.setCommunities(communities);
			selectedOption.setSurveyId(null);
			selectedOption.setQuestionIndex(1);

		} else if (twilioRequest.getBody() != null
				&& (twilioRequest.getBody().toUpperCase().contains("TAKE A SURVEY"))) {

			List<MasterSurvey> masterSurveys = surveyService.getSurveysByCommunityIdAndLanguage(
					selectedOption.getCommunityId(), selectedOption.getLanguageId());
			if (masterSurveys != null && masterSurveys.size() > 0) {
				msgStr.set("Hi, Please select survey ");
				masterSurveys.forEach(survey -> {
					msgStr.set(msgStr.get() + " \n" + ordinal.getAndIncrement() + " " + survey.getName());
				});
				selectedOption.setSurveys(masterSurveys);
				selectedOption.setLastSelectedOption("selectSurvey");
			} else
				msgStr.set("Surveys not available");
		} else {
			if ("selectSurvey".equalsIgnoreCase(selectedOption.getLastSelectedOption())) {
				selectedOption.setSurveyId(
						selectedOption.getSurveys().get(Integer.parseInt(twilioRequest.getBody()) - 1).getSurveyId());

				// select section
				List<SurveySection> surveySections = surveyService.getSurveySectionBySurveyWithLang(
						selectedOption.getCommunityId(), selectedOption.getLanguageId(), selectedOption.getSurveyId());

				// message to select section
				if (surveySections != null && surveySections.size() > 0) {
					msgStr.set("Hi, Please select survey section ");
					surveySections.forEach(section -> {
						msgStr.set(msgStr.get() + " \n" + ordinal.getAndIncrement() + " " + section.getName());
					});
					selectedOption.setSections(surveySections);

					selectedOption.setLastSelectedOption("selectSection");
				} else
					msgStr.set("No data available");
			} else if ("selectSurveyQuestions".equalsIgnoreCase(selectedOption.getLastSelectedOption())) {
				Optional<CaseSetSurvey> lastServiceOptional = caseSetSurveyService
						.getCaseSetSurveyByCommunityFromNumber(selectedOption.getCommunityId(),
								selectedOption.getSectionId(), selectedOption.getSurveyId(),
								selectedOption.getLanguageId(), selectedOption.getFromNumber(), "WHATSAPP",
								"INCOMPLETE");
				CaseSetSurvey lastSurvey = lastServiceOptional.isPresent() ? lastServiceOptional.get() : null;

				if (lastSurvey.getQuestionIndex() >= lastSurvey.getQuestionResponse().size()) {
					msgStr.set("Survey is completed ");
				} else {
					RequestDispatcher dispatcher = request.getServletContext()
							.getRequestDispatcher("/survey/whatsAIApp?" + "temp=test&communityId="
									+ selectedOption.getCommunityId() + "&language=" + selectedOption.getLanguageId()
									+ "&caseSurveyId=" + selectedOption.getSurveyId() + "&sectionId="
									+ selectedOption.getSectionId());
					dispatcher.forward(request, response);
				}
			} else if ("selectSection".equalsIgnoreCase(selectedOption.getLastSelectedOption())) {
				selectedOption.setLastSelectedOption("selectSurveyQuestions");
				selectedOption.setSectionId(
						selectedOption.getSections().get(Integer.parseInt(twilioRequest.getBody()) - 1).getSectionId());
				twilioService.saveBotConfig(selectedOption);
				// Create surveys
				Optional<CaseSetSurvey> lastServiceOptional = caseSetSurveyService
						.getCaseSetSurveyByCommunityFromNumber(selectedOption.getCommunityId(),
								selectedOption.getSectionId(), selectedOption.getSurveyId(),
								selectedOption.getLanguageId(), selectedOption.getFromNumber(), "WHATSAPP",
								"INCOMPLETE");
				CaseSetSurvey lastSurvey = lastServiceOptional.isPresent() ? lastServiceOptional.get() : null;

				if (lastSurvey == null) {
					lastSurvey = insertSurveyIntoDbTest(selectedOption.getCommunityId(), selectedOption.getSectionId(),
							selectedOption.getSurveyId(),
							lastSurvey != null ? lastSurvey : (CaseSetSurvey) new CaseSetSurvey(),
							selectedOption.getFromNumber(), "WHATSAPP", selectedOption.getLanguageId());
					lastSurvey.setFromNumber(selectedOption.getFromNumber());
					lastSurvey.setServiceType("WHATSAPP");
					// lastSurvey.setUserId(user.getId());
					caseSetSurveyService.create(lastSurvey);
				}
				// else {
				// lastSurvey.setSurveyStatus("COMPLETED");
				//
				// lastSurvey = insertSurveyIntoDbTest(selectedOption.getCommunityId(),
				// selectedOption.getSectionId(),
				// selectedOption.getSurveyId(), (CaseSetSurvey) new CaseSetSurvey(),
				// selectedOption.getFromNumber(), "WHATSAPP", selectedOption.getLanguageId());

				// }

				if (lastSurvey.getQuestionIndex() >= lastSurvey.getQuestionResponse().size()) {
					msgStr.set("Survey is completed ");
				} else {
					RequestDispatcher dispatcher = request.getServletContext()
							.getRequestDispatcher("/survey/whatsAIApp?" + "communityId="
									+ selectedOption.getCommunityId() + "&language=" + selectedOption.getLanguageId()
									+ "&caseSurveyId=" + selectedOption.getSurveyId() + "&sectionId="
									+ selectedOption.getSectionId());
					dispatcher.forward(request, response);
				}
			} else {
				selectedOption.setQuestionIndex(selectedOption.getQuestionIndex() + 1);

				if (selectedOption.getQuestionIndex() > 3) {
					messageFromBot(twilioRequest, selectedOption).forEach(botMessage -> {
						msgStr.set(msgStr.get() == null ? botMessage.getText()
								: msgStr.get() + " \n" + botMessage.getText());
					});
				} else {
					GetCommunityChannelConfigurationRequest getCommunityChannelConfigurationRequest = new GetCommunityChannelConfigurationRequest();
					getCommunityChannelConfigurationRequest.setCommunityId(selectedOption.getCommunityId());
					GetCommunityChannelConfigurationResponse link = communityService
							.getCommunityChannelConfiguration(getCommunityChannelConfigurationRequest, null);

					if (selectedOption.getLanguages().size() >= Integer.parseInt(twilioRequest.getBody())) {

						selectedOption.setLanguageId(selectedOption.getLanguages()
								.get(Integer.parseInt(twilioRequest.getBody()) - 1).getLanguageId());
						selectedOption.setLanguageName(selectedOption.getLanguages()
								.get(Integer.parseInt(twilioRequest.getBody()) - 1).getLanguageName());

						link.getVoiceBotEnabledLanguages().forEach(languageUrls -> {
							if (languageUrls.getLanguageId().equals(selectedOption.getLanguageId()))
								selectedOption.setBotUrl(languageUrls.getRasaBotLanguageUrls());
						});
						msgStr.set("You have selected community " + selectedOption.getCommunityName() + " and language "
								+ selectedOption.getLanguageName() + " You can ask questions now");

					} else {
						msgStr.set("Please select correct language ");
						selectedOption.getLanguages().forEach(community -> {
							msgStr.set(msgStr.get() + " \n" + ordinal.getAndIncrement() + " "
									+ community.getLanguageName());
						});

					}
				}
			}
		}
		twilioService.saveBotConfig(selectedOption);
		return QuestionResponseTwiMLUtil.messagingBotResponse(msgStr.get());
	}

	private CaseSetSurvey insertSurveyIntoDbTest(String communityId, Long sectionId, Long surveyId,
			CaseSetSurvey survey, String fromNumber, String channelType, Long languageId) {
		String surveyName = caseSetSurveyService.getMasterSurveyById(surveyId, languageId).get().getName();
		survey.setSurveyName(surveyName != null ? surveyName : "");
		survey.setCommunityId(communityId != null ? communityId : "");
		survey.setSectionId(sectionId != null ? Long.valueOf(sectionId) : Long.valueOf(0));
		survey.setSurveyId(surveyId != null ? Long.valueOf(surveyId) : Long.valueOf(0));
		survey.setFromNumber(fromNumber);
		survey.setLanguageId(languageId == null ? Long.valueOf(1) : languageId);
		survey.setStartTime(LocalDateTime.now().toString());
		survey.setIsActive(false);
		survey.setFromNumber(fromNumber);
		List<SurveySectionQuestions> tempSurveySectionQuestionsList = surveyService.getSurveySectionQuestionsBySurvey(
				communityId, sectionId,
				survey.getSurveyId() != null ? Long.valueOf(survey.getSurveyId()) : Long.valueOf(0), languageId);
		
		List<SurveySectionQuestions> surveySectionQuestionsList = new ArrayList<SurveySectionQuestions>();
		for(SurveySectionQuestions questionData : tempSurveySectionQuestionsList) {
			if(!"facility".equalsIgnoreCase(questionData.getType()) && !"nearme".equalsIgnoreCase(questionData.getType())) {
				surveySectionQuestionsList.add(questionData);
				}
		}
		
		LinkedList<QuestionResponse> questions = new LinkedList<QuestionResponse>();

		for (SurveySectionQuestions sectionQuestions : surveySectionQuestionsList) {
			if (sectionQuestions.getQuestion() != null && sectionQuestions.getIsActive()) {
				QuestionResponse response = new QuestionResponse();
				response.setDescription(sectionQuestions.getDescription());
				String serviceStr = sectionQuestions.getQuestion();
				AtomicLong ordinal = new AtomicLong(1);
				for (Map.Entry<String, String> entry : sectionQuestions.getOptionMap().entrySet()) {

					serviceStr = serviceStr != null
							? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
							: ordinal.getAndIncrement() + " " + entry.getValue();
				}
				response.setId(sectionQuestions.getSurveySectionQuestionId());
				response.setQuestion(serviceStr);
				response.setTitle(sectionQuestions.getTitle());
				response.setOptionMap(sectionQuestions.getOptionMap());
				response.setType(sectionQuestions.getType());   // earlier was numeric
				response.setSurveySectionQuestionId(sectionQuestions.getSurveySectionQuestionId());

				questions.add(response);
			}
		}
		String channel[] = fromNumber.split("_");
		survey.setCreatedDate(new Date());
		survey.setQuestionIndex(0);
		survey.setQuestionResponse(questions);
		survey.setSurveyFrom(communityId);
		survey.setSurveyStatus("INCOMPLETE");
		survey.setServiceType(String.valueOf(channel[0]));
		CommunicationDetails communicationDetails = new CommunicationDetails();
		communicationDetails.setChannel(String.valueOf(channel[0]));
		survey.setCommunicationDetails(communicationDetails);
		survey.setId(SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME));
		return survey;
	}

	/**
	 * SMS endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. As SMS is just a message instead of a long
	 * running call, we store state by mapping a Twilio's Cookie to a Session
	 */
	@PostMapping("/survey/listOfSurveys")
	public ResponseDTO<List<MasterSurvey>> listOfSurveys(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<List<MasterSurvey>> responseDTO = new ResponseDTO<List<MasterSurvey>>();
		if (Objects.nonNull(twilioRequest)) {

			List<MasterSurvey> masterSurveys = caseSetSurveyService.getmasterSurveysByCommunityId(
					twilioRequest.getCommunityId(),
					twilioRequest.getLanguage() == null ? 1L : twilioRequest.getLanguage());

			if (masterSurveys != null && masterSurveys.size() > 0) {
				responseDTO.setData(masterSurveys);
				responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.BAD_REQUEST.value();
				responseDTO.setMessage(ErrorMessages.NO_DATA_FOUND);
			}
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;

	}

	@PostMapping("/survey/listOfSurveySection")
	public ResponseDTO<List<SurveySection>> listOfSurveySection(HttpServletRequest request,
			HttpServletResponse response, @RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<List<SurveySection>> responseDTO = new ResponseDTO<List<SurveySection>>();
		if (Objects.nonNull(twilioRequest)) {

			List<SurveySection> surveySections = surveyService.getSurveySectionBySurveyWithLang(
					twilioRequest.getCommunityId(), twilioRequest.getLanguage(), twilioRequest.getCaseSurveyId());

			if (surveySections != null && surveySections.size() > 0) {
				responseDTO.setData(surveySections);
				responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.BAD_REQUEST.value();
				responseDTO.setMessage(ErrorMessages.NO_DATA_FOUND);
			}
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;

	}

	/**
	 * SMS endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. As SMS is just a message instead of a long
	 * running call, we store state by mapping a Twilio's Cookie to a Session
	 */
	@PostMapping("/survey/takeASurvey")
	public ResponseDTO<TwilioRequestResponse> takeASurvey(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<TwilioRequestResponse> responseDTO = new ResponseDTO<TwilioRequestResponse>();
		if (Objects.nonNull(twilioRequest)) {

			String phoneNumber = twilioRequest.getFrom();
			logger.info("SurveyId :"+twilioRequest.getCaseSurveyId()+"CommunityId: "+twilioRequest.getCommunityId()+ " FromNumber: "+twilioRequest.getFrom() + " Request Channel:"+twilioRequest.getChannel()+"languageId :"+twilioRequest.getLanguage());
			
			String channelData = userService.getUserDetailsUsingFromNumber(twilioRequest.getCommunityId(),phoneNumber);
			
			if(channelData != null && !"BOT".equalsIgnoreCase(channelData)) {
				twilioRequest.setChannel(channelData);
			}
			
			logger.info("Channel Type From User Details: "+channelData);
			
			if(twilioRequest.getChannel()==null)
				twilioRequest.setChannel("BOT");
			
			List<CaseSetSurvey> lastSurveyOptional = new ArrayList<CaseSetSurvey>();
			LinkedList<QuestionResponse> questionResponseList = new LinkedList<QuestionResponse>();
			
			
			List<CaseSetSurvey> tempLastSurveyOptional = caseSetSurveyService
					.getCaseSetSurveyByFromNumberUsingLanguageId(phoneNumber, twilioRequest.getChannel(), "INCOMPLETE", twilioRequest);
			
			for(CaseSetSurvey caseSetSurvey : tempLastSurveyOptional) {
				for(QuestionResponse questionData : caseSetSurvey.getQuestionResponse()) {
					/*if(!questionData.getType().equalsIgnoreCase("facility") && !questionData.getType().equalsIgnoreCase("nearme")) {*/
						questionResponseList.add(questionData);
						/*}*/
				}
				caseSetSurvey.setQuestionResponse(questionResponseList);
				lastSurveyOptional.add(caseSetSurvey);
			}
			
			CaseSetSurvey lastSurvey = lastSurveyOptional.size() > 0 ? lastSurveyOptional.get(0) : null;
			
			

			if (lastSurvey == null) {
				lastSurvey = insertSurveyIntoDbTest(twilioRequest.getCommunityId(), twilioRequest.getSectionId(),
						twilioRequest.getCaseSurveyId(),
						lastSurvey != null ? lastSurvey : (CaseSetSurvey) new CaseSetSurvey(), twilioRequest.getFrom(),
						twilioRequest.getChannel(), twilioRequest.getLanguage());
				lastSurvey.setFromNumber(twilioRequest.getFrom());
				caseSetSurveyService.create(lastSurvey);
			}
			twilioRequest.setSurveyType(twilioRequest.getChannel());
			if (lastSurvey != null) {
				twilioRequest.setBody(getSaveResponseRedirectWhatsApp(lastSurvey, twilioRequest));
			}
			
			
			//logger.info("Response Body : "+twilioRequest.getBody());
			
			responseDTO.setData(twilioRequest);
			responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;
	}
	

	private String getSaveResponseRedirectWhatsApp(CaseSetSurvey survey, TwilioRequestResponse twilioRequest)
			throws Exception {
		
		if (survey.getQuestionIndex() >= survey.getQuestionResponse().size()) {
			survey.setSurveyStatus("COMPLETE");
			LinkedList<QuestionResponse> questionResponseList= rearrangeSurveyData(survey);
			survey.setQuestionResponse(questionResponseList);
			survey.setLocationDetails(null);
			survey = caseSetSurveyService.create(survey);
		} else {
			QuestionResponse currentQuestion = survey.getQuestionResponse().get(survey.getQuestionIndex());
			if (twilioRequest.getBody() == null || twilioRequest.getBody().isEmpty()) {
				return currentQuestion.getQuestion();
			} else {
				if (!survey.getIsAboutToFinish() && !(survey.getQuestionIndex() >= survey.getQuestionResponse().size()))
					survey = persistResponse(survey, currentQuestion,
							new QuestionResponseParser(currentQuestion, twilioRequest).parse(),
							survey.getQuestionIndex(),twilioRequest);
				else {
					if (!(survey.getQuestionIndex() >= survey.getQuestionResponse().size())) {
						// survey.setQuestionIndex(survey.getQuestionIndex() + 1);
						survey.setIsAboutToFinish(false);
						survey = caseSetSurveyService.create(survey);
					}
				}

				if (survey.getQuestionIndex() < survey.getQuestionResponse().size()) {
					currentQuestion = survey.getQuestionResponse().get(survey.getQuestionIndex());
					
					Map<String,String> optionMap = new HashMap<>();
					if("facility".equalsIgnoreCase(currentQuestion.getType())) {
						if(survey.getQuestionResponse().get(survey.getQuestionIndex()).getReferenceSurveySectionQuestionId() == null || Objects.equals(survey.getQuestionResponse().get(survey.getQuestionIndex()).getReferenceSurveySectionQuestionId(), 0L)) {
							optionMap =createFacilityTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
							currentQuestion.setOptionMap(optionMap);
							AtomicLong ordinal = new AtomicLong(1);
							String serviceStr = "";
							for (Map.Entry<String, String> entry : currentQuestion.getOptionMap().entrySet()) {
								serviceStr = serviceStr != null
										? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
										: ordinal.getAndIncrement() + " " + entry.getValue();
							}
							return currentQuestion.getQuestion().concat(serviceStr);
						}
					}
					else if("nearme".equalsIgnoreCase(currentQuestion.getType())) {
						if(survey.getQuestionResponse().get(survey.getQuestionIndex()).getReferenceSurveySectionQuestionId() == null ||  Objects.equals(survey.getQuestionResponse().get(survey.getQuestionIndex()).getReferenceSurveySectionQuestionId(), 0L)) {
						optionMap =createSurveyNearmeTypeMap(survey.getQuestionIndex(),twilioRequest.getCommunityId(),twilioRequest.getLanguage(),survey.getQuestionResponse());
						currentQuestion.setOptionMap(optionMap);
						AtomicLong ordinal = new AtomicLong(1);
						String serviceStr = "";
						for (Map.Entry<String, String> entry : currentQuestion.getOptionMap().entrySet()) {
							serviceStr = serviceStr != null
									? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
									: ordinal.getAndIncrement() + " " + entry.getValue();
						}
						return currentQuestion.getQuestion().concat(serviceStr);
					}
					}
					return currentQuestion.getQuestion();

				}
			}
		}
		return String.valueOf(survey.getId())+"_"+DashboardMessages.SURVEY_COMPLETED;
	}

	private CaseSetSurvey persistResponse(CaseSetSurvey survey, QuestionResponse question, Response questionResponse,
			int currentquetionIndex,TwilioRequestResponse twilioRequest) {
		if (questionResponse != null && questionResponse.getResponse() != null) {
			JSONArray array = new JSONArray();
			array.add(questionResponse.getResponse());
			survey.setIsActive(true);
			
			Boolean flag = false;
			if (survey.getQuestionIndex() <= survey.getQuestionResponse().size()) {
				survey.getQuestionResponse().get(survey.getQuestionIndex())
						.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
				flag = false;
				Map<String,String> questionOptionMap = new HashMap<>();
				if("facility".equalsIgnoreCase(question.getType())) {
					questionOptionMap=createFacilityTypeMap(twilioRequest.getCommunityId(), twilioRequest.getLanguage());
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					JSONArray arr = new JSONArray();
					arr.add(questionOptionMap.get("option_".concat(questionResponse.getResponse())));
					res.setValue(arr);
					survey.getQuestionResponse().get(survey.getQuestionIndex()).setResponse(res);
				}
				else if("nearme".equalsIgnoreCase(question.getType())) {
					questionOptionMap=createNearmeTypeMap(twilioRequest.getCommunityId(), twilioRequest.getLanguage(), survey.getQuestionResponse());
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					JSONArray arr = new JSONArray();
					arr.add(questionOptionMap.get("option_".concat(questionResponse.getResponse())));
					res.setValue(arr);
					survey.getQuestionResponse().get(survey.getQuestionIndex()).setResponse(res);
				}
				else {
					questionOptionMap=survey.getQuestionResponse().get(survey.getQuestionIndex()).getOptionMap();
				}
				
				
				for (String name : questionOptionMap.keySet()) {
					if(name.contains("option_")) {
						flag = true;
		            }
				}
		        
		        	survey.getQuestionResponse().get(survey.getQuestionIndex()).getSelectedOption()
					.add(flag ? "option_" + questionResponse.getResponse() : questionResponse.getResponse());
		        
				
			}

			if(survey.getQuestionResponse().get(survey.getQuestionIndex()).getReferenceSurveySectionQuestionId() != null && survey.getQuestionResponse().get(survey.getQuestionIndex()).getReferenceSurveySectionQuestionId()>0L) {
				if("Text".equalsIgnoreCase(survey.getQuestionResponse().get(survey.getQuestionIndex()).getType()) || 
						"nearme".equalsIgnoreCase(survey.getQuestionResponse().get(survey.getQuestionIndex()).getType()) ||	
						"facility".equalsIgnoreCase(survey.getQuestionResponse().get(survey.getQuestionIndex()).getType())) {
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					JSONArray arrayData= new JSONArray();
					arrayData.add(getResponseValue(questionResponse.getResponse(),survey,survey.getQuestionIndex()));
					res.setValue(arrayData);
					survey.getQuestionResponse().get(survey.getQuestionIndex()).setResponse(res);
				}
				else {
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					JSONArray arrayData= new JSONArray();
					arrayData.add(flag ? "option_" + questionResponse.getResponse() : questionResponse.getResponse());
					res.setValue(arrayData);
					survey.getQuestionResponse().get(survey.getQuestionIndex()).setResponse(res);
				}
			}
			
			if(Objects.isNull(question.getSurveySectionQuestionId())) {
				question.setSurveySectionQuestionId(question.getReferenceSurveySectionQuestionId());
			}
			
			List<SurveySectionQuestions> surveyQuestions = surveyService
					.getSurveySectionQuestionsBySurveySectionQuestionId(survey.getCommunityId(), survey.getSectionId(),
							survey.getSurveyId(), question.getSurveySectionQuestionId(),twilioRequest.getLanguage());

			if (surveyQuestions != null && !surveyQuestions.isEmpty())
				for (SurveySectionQuestions surQuestion : surveyQuestions)
					for (Map.Entry<String, String> entry : surQuestion.getOptionMap().entrySet())

						if (survey.getQuestionResponse().get(survey.getQuestionIndex()).getSelectedOption().size() > 0
								&& survey.getQuestionResponse().get(survey.getQuestionIndex()).getSelectedOption()
										.get(0).equalsIgnoreCase(entry.getKey())) {
							array = new JSONArray();
							if("Text".equalsIgnoreCase(survey.getQuestionResponse().get(survey.getQuestionIndex()).getType()) || 
									"nearme".equalsIgnoreCase(survey.getQuestionResponse().get(survey.getQuestionIndex()).getType()) ||	
									"facility".equalsIgnoreCase(survey.getQuestionResponse().get(survey.getQuestionIndex()).getType()))
								array.add(entry.getValue());
							else
								array.add(entry.getKey());
							survey.getQuestionResponse().get(survey.getQuestionIndex())
									.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
						}
			survey.setQuestionIndex(survey.getQuestionIndex() + 1);
			LinkedList<QuestionResponse> dependentQuestions = new LinkedList<QuestionResponse>();

			if (question.getSurveySectionQuestionId() != null) {
				List<SurveyDependentQuestions> tempSurveySectionDependentQuestionsList = caseSetSurveyService
						.getSurveyDependentQuestionsByQuestionId(question.getSurveySectionQuestionId(),
								survey.getLanguageId());
				tempSurveySectionDependentQuestionsList = rearrangeSurveySectionQuestionData(question.getSurveySectionQuestionId(),survey.getLanguageId());
				
				List<SurveyDependentQuestions> surveyDependentQuestionsList = new ArrayList<>();
				if(tempSurveySectionDependentQuestionsList != null && tempSurveySectionDependentQuestionsList.size()>0) {
					for(SurveyDependentQuestions dependentQuestionsData : tempSurveySectionDependentQuestionsList) {
						surveyDependentQuestionsList.add(dependentQuestionsData);
					}
				}
				
				// remove data which present in db
				List<SurveyDependentQuestions> extratedSurveySectionDependentQuestionsList  = removeSurveyExistingData(survey.getId(),surveyDependentQuestionsList,twilioRequest);
				for(SurveyDependentQuestions  depques: extratedSurveySectionDependentQuestionsList) {
					surveyDependentQuestionsList.remove(depques);
				}

				Integer index = getIndexDataOfQuestionResponse(survey.getQuestionResponse(),question.getId());
				SurveyDependentQuestions getSubQuestionId = caseSetSurveyService.getSurveySectionSubQuestionId(question.getSurveySectionQuestionId(),String.valueOf(survey.getQuestionResponse().get(index).getResponse().getValue().get(0)),survey.getLanguageId(),survey.getQuestionResponse().get(index).getReferenceSurveySectionSubQuestionId() != null ? survey.getQuestionResponse().get(index).getReferenceSurveySectionSubQuestionId() : 0L);
				
				//Integer index = getIndexDataOfQuestionResponse(service.getQuestionResponse(),question.getId());
				//ServiceDependentQuestions getSubQuestionId = caseSetService.getServiceSubQuestionId(question.getServiceQuestionId(),String.valueOf(service.getQuestionResponse().get(index).getResponse().getValue().get(0)),service.getLanguageId(),service.getQuestionResponse().get(index).getReferenceServiceSubQuestionId() != null ? service.getQuestionResponse().get(index).getReferenceServiceSubQuestionId() : 0L);
				
				for (SurveyDependentQuestions deptQuestion : surveyDependentQuestionsList) {
					
					boolean condition = getSubQuestionId != null && deptQuestion.getId().equals(getSubQuestionId.getId());
					if(condition) {
						JSONArray selectedOptions = deptQuestion.getSelectedOption();
						if(array.size()>0){
							boolean condition1 = ("dropdown".equalsIgnoreCase(deptQuestion.getType()) || "radio".equalsIgnoreCase(deptQuestion.getType()) || "checkbox".equalsIgnoreCase(deptQuestion.getType())) && !array.get(0).toString().contains("option_");
							if(condition1 ) {
								array.set(0, "option_"+array.get(0));
							}
							if(selectedOptions.contains(array.get(0))){
							
							if("Facility".equalsIgnoreCase(deptQuestion.getType())) {
								Map<String,String> facilityQuestionMap = createFacilityTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
								deptQuestion.setOptionMap(facilityQuestionMap);
							}
							if("Nearme".equalsIgnoreCase(deptQuestion.getType())) {
								Map<String,String> nearmeQuestionMap = createNearmeTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),survey.getQuestionResponse());
								deptQuestion.setOptionMap(nearmeQuestionMap);
							}
							if ((deptQuestion.getSelectedOption().toString()).contains(question.getSelectedOption().get(0))) {
								QuestionResponse response = new QuestionResponse();
								response.setDescription(deptQuestion.getQuestion());
								String serviceStr = deptQuestion.getQuestion();
								AtomicLong ordinal = new AtomicLong(1);
								for (Map.Entry<String, String> entry : deptQuestion.getOptionMap().entrySet()) {
									serviceStr = serviceStr != null
											? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
											: ordinal.getAndIncrement() + " " + entry.getValue();
								}
								response.setId(deptQuestion.getId());
								response.setQuestion(serviceStr);
								response.setOptionMap(deptQuestion.getOptionMap());
								response.setTitle(deptQuestion.getTitle());
								response.setType(deptQuestion.getType()); // earlier was numeric
								response.setReferenceSurveySectionQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
								if(deptQuestion.getSubQuestionId() != null)
									response.setReferenceSurveySectionSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
								if(deptQuestion.getDependentSubQuestionId() != null)
									response.setReferenceSurveySectionDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
								// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
								dependentQuestions.add(response);
								survey.getQuestionResponse().add(survey.getQuestionIndex(), response);
								break;
							}
								
							}
						}
						else if(array.size()==0){
							break;
						}

					}
					/*else if(deptQuestion.getDependentSubQuestionId().equals(getSubQuestionId.getDependentSubQuestionId())) {
						JSONArray selectedOptions = deptQuestion.getSelectedOption();
						if(array.size()>0 && selectedOptions.contains(array.get(0))){
if(deptQuestion.getType().equalsIgnoreCase("Facility")) {
					Map<String,String> facilityQuestionMap = createFacilityTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
					deptQuestion.setOptionMap(facilityQuestionMap);
}
if(deptQuestion.getType().equalsIgnoreCase("Nearme")) {
					Map<String,String> nearmeQuestionMap = createNearmeTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),survey.getQuestionResponse());
					deptQuestion.setOptionMap(nearmeQuestionMap);
}
if ((deptQuestion.getSelectedOption().toString()).contains(question.getSelectedOption().get(0))) {
					QuestionResponse response = new QuestionResponse();
					response.setDescription(deptQuestion.getQuestion());
					String serviceStr = deptQuestion.getQuestion();
					AtomicLong ordinal = new AtomicLong(1);
					for (Map.Entry<String, String> entry : deptQuestion.getOptionMap().entrySet()) {
						serviceStr = serviceStr != null
								? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
								: ordinal.getAndIncrement() + " " + entry.getValue();
					}
					response.setId(deptQuestion.getId());
					response.setQuestion(serviceStr);
					response.setOptionMap(deptQuestion.getOptionMap());
					response.setTitle(deptQuestion.getTitle());
					response.setType(deptQuestion.getType()); // earlier was numeric
					response.setReferenceSurveySectionQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
					if(deptQuestion.getSubQuestionId() != null)
						response.setReferenceSurveySectionSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
					if(deptQuestion.getDependentSubQuestionId() != null)
						response.setReferenceSurveySectionDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
					// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
					dependentQuestions.add(response);
					survey.getQuestionResponse().add(survey.getQuestionIndex(), response);
					break;
					
}
}
						else if(array.size()==0){
							break;
						}
					}*/
				}
				// if (dependentQuestions.size() > 0)
				// survey.getQuestionResponse().get(survey.getQuestionIndex())
				// .setDependentQuestionResponse(dependentQuestions);
			}

			// if (currentquetionIndex == 9)
			// survey.setIsAboutToFinish(true);

			survey.setEndTime(LocalDateTime.now().toString());
			String[] fromNumber = survey.getFromNumber().split("_");
			survey.setServiceType(String.valueOf(fromNumber[0]));
			CommunicationDetails communicationDetailsForSurvey = new CommunicationDetails();
			communicationDetailsForSurvey.setChannel(String.valueOf(fromNumber[0]));
			survey.setCommunicationDetails(communicationDetailsForSurvey);
			
			String channelType = String.valueOf(fromNumber[0]);

			// if user is null
			// add user id
			if (survey.getUserId() == null) {
/*				User user = userService.getUserByPhoneNumber(survey.getCommunityId(),
						"WHATSAPP".equalsIgnoreCase(survey.getServiceType())
								? survey.getFromNumber().replace("whatsapp:", "")
								: survey.getFromNumber()); */
				
				User user = userService.getUserBySocialUUID(survey.getCommunityId(),survey.getFromNumber());
				
				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setChannel(channelType);
				if (user == null) {
					user = new User();
					user.setCommunityId(survey.getCommunityId());
					user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));

					user.setCommunicationDetails(communicationDetails);
					/*						Profile profile = new Profile();
					profile.setPhoneNumber("WHATSAPP".equalsIgnoreCase(survey.getServiceType())
							? survey.getFromNumber().replace("whatsapp:", "")
							: survey.getFromNumber());
					user.setProfile(profile);*/
					// need to make it dynamic.. this is temp code
					user.setSocialUID(survey.getFromNumber());
					user.setServiceType(channelType);
					if(caseSetServiceRepository.findByCommunityIdAndUserId(survey.getCommunityId(),user.getId()).size()>0) {
						user.setRoleId(Long.valueOf(String.valueOf(masterCommunityRoleRepository.findByCommunityIdAndRoleName(survey.getCommunityId(), "Applicant").getMasterRoleType().getId())));
						user.setRoleType("Applicant");
						user.setUserType("Applicant");
					}
					else {
						user.setRoleId(Long.valueOf(String.valueOf(masterCommunityRoleRepository.findByCommunityIdAndRoleName(survey.getCommunityId(), "GuestUser").getMasterRoleType().getId())));
						user.setRoleType("GuestUser");
						user.setUserType("GuestUser");
					}
					userService.updateUser(user);

				}
				if (!user.getCommunicationDetailLst().stream().filter(o -> o.getChannel().equals(channelType))
						.findFirst().isPresent()) {
					user.getCommunicationDetailLst().add(communicationDetails);
					userService.updateUser(user);
				}
				survey.setUserId(user.getId());
			}
			else if(survey.getUserId() != null) {
				User user = userService.getUserById(survey.getUserId());
				
				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setChannel(channelType);
				if (user != null) {
					user.setCommunityId(survey.getCommunityId());
					user.setId(user.getId());

					user.setCommunicationDetails(communicationDetails);
					/*						Profile profile = new Profile();
					profile.setPhoneNumber("WHATSAPP".equalsIgnoreCase(survey.getServiceType())
							? survey.getFromNumber().replace("whatsapp:", "")
							: survey.getFromNumber());
					user.setProfile(profile);*/
					// need to make it dynamic.. this is temp code
					user.setSocialUID(twilioRequest.getFrom());
					user.setServiceType(channelType);
					if(caseSetServiceRepository.findByCommunityIdAndUserId(survey.getCommunityId(),user.getId()).size()>0) {
						user.setRoleId(Long.valueOf(String.valueOf(masterCommunityRoleRepository.findByCommunityIdAndRoleName(survey.getCommunityId(), "Applicant").getMasterRoleType().getId())));
						user.setRoleType("Applicant");
						user.setUserType("Applicant");
					}
					else {
						user.setRoleId(Long.valueOf(String.valueOf(masterCommunityRoleRepository.findByCommunityIdAndRoleName(survey.getCommunityId(), "GuestUser").getMasterRoleType().getId())));
						user.setRoleType("GuestUser");
						user.setUserType("GuestUser");
					}
					
					userService.updateUser(user);

				}
				if (!user.getCommunicationDetailLst().stream().filter(o -> o.getChannel().equals(channelType))
						.findFirst().isPresent()) {
					user.getCommunicationDetailLst().add(communicationDetails);
					userService.updateUser(user);
				}
				survey.setUserId(user.getId());
			}
			if(survey.getQuestionIndex()>=survey.getQuestionResponse().size()) {
				survey.setSurveyStatus("COMPLETE");
				LinkedList<QuestionResponse> questionResponseList= rearrangeSurveyData(survey);
				survey.setQuestionResponse(questionResponseList);
				survey.setLocationDetails(null);
				try {
					masterBotAsyncImpl.addBotSurveyIndicatorData(survey);
					masterBotAsyncImpl.updateInactiveSurveysForIncompleteCasesStatus();
					casesetSurveyAsyncImpl.addSurveysAggregatedData(survey);
				} catch (Exception e) {
					// TODO: handle exception
				}
				
			}
			survey = caseSetSurveyService.create(survey);
		}
		return survey;

	}

	
	private LinkedList<QuestionResponse> rearrangeSurveyData(CaseSetSurvey survey) {
		LinkedList<QuestionResponse> responseList = new LinkedList<>();
		try {
			for (QuestionResponse question : survey.getQuestionResponse()) {

				if (!responseList.isEmpty()) {

					if (question.getReferenceSurveySectionQuestionId() != null) {

						int index = 0;

						for (QuestionResponse questionRes : responseList) {

							if (questionRes.getId().equals(question.getReferenceSurveySectionQuestionId())) {

								if (question.getReferenceSurveySectionDependentSubQuestionId() != null && question.getReferenceSurveySectionDependentSubQuestionId() != 0L) {

									questionRes = rearrangeData(questionRes, question);

								} else {
									List<QuestionResponse> getdepQ = new ArrayList<>();
									if (questionRes.getDependentQuestionResponse() != null) {
										getdepQ = questionRes.getDependentQuestionResponse();
									}
									getdepQ.add(question);
									questionRes.setDependentQuestionResponse(getdepQ);
								}

								responseList.set(index, questionRes);

							}
							index++;
						}

					} else {
						responseList.add(question);
					}

				} else {
					responseList.add(question);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseList;
	}

	private LinkedList<QuestionResponse>  rearrangeData(CaseSetSurvey survey) {
		LinkedList<QuestionResponse> questionResponseList = new LinkedList<>();
		try {
			if(survey != null && survey.getQuestionResponse() != null && survey.getQuestionResponse().size()>0) {
				Integer dependentQuestionIndex = 0;
				Integer parentQuestionIndex = 0;
				Integer mergeQuestionIndex = 0;
				for(QuestionResponse responses : survey.getQuestionResponse()) {
					questionResponseList.add(responses);
					if(responses.getReferenceSurveySectionQuestionId() != null && responses.getReferenceSurveySectionQuestionId() > 0L) {
						dependentQuestionIndex = survey.getQuestionResponse().indexOf(responses);
						questionResponseList.remove(survey.getQuestionResponse().get(dependentQuestionIndex));
						parentQuestionIndex = getParentQuestionIndex(questionResponseList,responses.getReferenceSurveySectionQuestionId());
						mergeQuestionIndex = getMergeQuestionIndex(questionResponseList,responses.getReferenceSurveySectionQuestionId());
						QuestionResponse dataToArrange = survey.getQuestionResponse().get(dependentQuestionIndex);
						for(QuestionResponse parentData : survey.getQuestionResponse()) {
							if(parentData.getId().equals(Long.valueOf(String.valueOf(parentQuestionIndex)))) {
								if(parentData.getDependentQuestionResponse().isEmpty()) {
									parentData.setDependentQuestionResponse(new ArrayList<QuestionResponse>(Arrays.asList(dataToArrange)));
								}
								else {
									List<QuestionResponse> dependentQuestionList = parentData.getDependentQuestionResponse();
									dependentQuestionList.add(dataToArrange);
									parentData.setDependentQuestionResponse(dependentQuestionList);
								}
								questionResponseList.set(mergeQuestionIndex, parentData);
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return questionResponseList;
	}

	
	
	
	
	
	private Integer getMergeQuestionIndex(LinkedList<QuestionResponse> questionResponseList,
			Long referenceSurveySectionQuestionId) {
		Integer mergeIndex = 0;
		try {
			for(QuestionResponse response : questionResponseList) {
				if(response.getId().equals(referenceSurveySectionQuestionId)) {
					mergeIndex = questionResponseList.indexOf(response);
					break;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return mergeIndex;
	}

	private Integer getParentQuestionIndex(LinkedList<QuestionResponse> questionResponseList,
			Long referenceSurveySectionQuestionId) {
		Integer parentIndex = 0;
		try {
			for(QuestionResponse response : questionResponseList) {
				if(response.getId().equals(referenceSurveySectionQuestionId)) {
					parentIndex = Integer.valueOf(String.valueOf(response.getId()));
					break;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return parentIndex;
	}

	private String getResponseValue(String response, CaseSetSurvey survey,int index) {
		String returnData = "";
		try {
			if(survey != null) {
				Map<String,String> optionData = survey.getQuestionResponse().get(index).getOptionMap();
				if(optionData.isEmpty() && ("Text".equalsIgnoreCase(survey.getQuestionResponse().get(index).getType()) || 
						"facility".equalsIgnoreCase(survey.getQuestionResponse().get(index).getType()) || "nearme".equalsIgnoreCase(survey.getQuestionResponse().get(index).getType()))) {
					returnData = response;
				}
				else {
					for (String name : optionData.keySet()) {
						if(name.equalsIgnoreCase(response))
							returnData = optionData.get(name);
					}
				}	
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return returnData;
	}
	
	
	@PostMapping("/rearrangeData")
	public ResponseDTO<CaseSetSurvey> listOfSurvey(HttpServletRequest request,
			HttpServletResponse response, @RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<CaseSetSurvey> responseDTO = new ResponseDTO<CaseSetSurvey>();
		if (Objects.nonNull(twilioRequest)) {

			CaseSetSurvey surveyData = getData(twilioRequest.getFrom());

			if (surveyData != null) {
				responseDTO.setData(surveyData);
				responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.BAD_REQUEST.value();
				responseDTO.setMessage(ErrorMessages.NO_DATA_FOUND);
			}
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;

	}

	private CaseSetSurvey getData(String from) {
		CaseSetSurvey surveyData = repo.findByFromNumber(from).get(0);

		List<QuestionResponse> responseData = new ArrayList<>();

		for (QuestionResponse question : surveyData.getQuestionResponse()) {

			if (!responseData.isEmpty()) {

				if (question.getReferenceSurveySectionQuestionId() != null) {

					int index = 0;

					for (QuestionResponse questionRes : responseData) {

						if (questionRes.getId().equals(question.getReferenceSurveySectionQuestionId())) {

							if (question.getReferenceSurveySectionDependentSubQuestionId() != null) {

								questionRes = rearrangeData(questionRes, question);

							} else {
								List<QuestionResponse> getdepQ = new ArrayList<>();
								if (questionRes.getDependentQuestionResponse() != null) {
									getdepQ = questionRes.getDependentQuestionResponse();
								}
								getdepQ.add(question);
								questionRes.setDependentQuestionResponse(getdepQ);
							}

							responseData.set(index, questionRes);

						}
						index++;
					}

				} else {
					responseData.add(question);
				}

			} else {
				responseData.add(question);
			}
		}
		return surveyData;
	}
	
	
	QuestionResponse rearrangeData(QuestionResponse questionRes, QuestionResponse question) {
		List<QuestionResponse> depQList = questionRes.getDependentQuestionResponse();
		int i = 0;
		for (QuestionResponse depQ : depQList) {
			if (depQ.getReferenceSurveySectionSubQuestionId().equals(question.getReferenceSurveySectionDependentSubQuestionId())) {
				List<QuestionResponse> getdepQ = new ArrayList<>();
				if (depQ.getDependentQuestionResponse() != null) {
					getdepQ = depQ.getDependentQuestionResponse();
				}
				getdepQ.add(question);
				depQ.setDependentQuestionResponse(getdepQ);
			} else {
				depQ = rearrangeData(depQ, question);
			}
			depQList.set(i, depQ);
			i++;
		}
		questionRes.setDependentQuestionResponse(depQList);
		return questionRes;
	}
	
	
	
	@PostMapping("/survey/takeAService")
	public ResponseDTO<TwilioRequestResponse> takeAService(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<TwilioRequestResponse> responseDTO = new ResponseDTO<TwilioRequestResponse>();
		if (Objects.nonNull(twilioRequest)) {

			String phoneNumber = twilioRequest.getFrom();
			logger.info("ServiceId: "+twilioRequest.getServiceId()+"CommunityId: "+twilioRequest.getCommunityId()+ " FromNumber: "+twilioRequest.getFrom() + " Request Channel:"+twilioRequest.getChannel() + "body: "+twilioRequest.getBody()+"languageId :"+twilioRequest.getLanguage());
			
			String channelData = userService.getUserDetailsUsingFromNumber(twilioRequest.getCommunityId(),phoneNumber);
			
			if(channelData != null && !"BOT".equalsIgnoreCase(channelData)) {
				twilioRequest.setChannel(channelData);
			}
			
			logger.info("Channel Type From User Details: "+channelData);
			
			if(twilioRequest.getChannel()==null)
				twilioRequest.setChannel("BOT");
			
			List<CaseSetForService> lastServiceOptional = new ArrayList<CaseSetForService>();
			LinkedList<QuestionResponse> questionResponseList = new LinkedList<QuestionResponse>();
			
			
			List<CaseSetForService> tempLastServiceOptional = caseSetService
					.getCaseSetServiceByFromNumberUsingLanguageId(phoneNumber, twilioRequest.getChannel(), "INCOMPLETE", twilioRequest);
			
			if(tempLastServiceOptional != null) {
				for(CaseSetForService caseSetForService : tempLastServiceOptional) {
					for(QuestionResponse questionData : caseSetForService.getQuestionResponse()) {
						/*if(!questionData.getType().equalsIgnoreCase("facility") && !questionData.getType().equalsIgnoreCase("nearme")) {
							questionResponseList.add(questionData);
						}*/
						questionResponseList.add(questionData);
					}
					caseSetForService.setQuestionResponse(questionResponseList);
					lastServiceOptional.add(caseSetForService);
				}
			}
			
			
			CaseSetForService lastService = lastServiceOptional.size() > 0 ? lastServiceOptional.get(0) : null;
			
			

			if (lastService == null) {
				lastService = insertServiceIntoDbTest(twilioRequest.getCommunityId(),
						twilioRequest.getServiceId(),
						lastService != null ? lastService : (CaseSetForService) new CaseSetForService(), twilioRequest.getFrom(),
						twilioRequest.getChannel(), twilioRequest.getLanguage());
				lastService.setFromNumber(twilioRequest.getFrom());
				caseSetService.create(lastService);
			}
			twilioRequest.setServiceType(twilioRequest.getChannel());
			if (lastService != null) {
				twilioRequest.setBody(getSaveResponseRedirectWhatsApp(lastService, twilioRequest));
			}
			//updateInactiveCasesForIncompleteCasesStatus();
			logger.info("Response Body : "+twilioRequest.getBody());
			responseDTO.setData(twilioRequest);
			responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;
	}
	



	private String getSaveResponseRedirectWhatsApp(CaseSetForService service, TwilioRequestResponse twilioRequest) {
		if (service.getQuestionIndex() >= service.getQuestionResponse().size()) {
			service.setServiceStatus("COMPLETE");
			if(twilioRequest.getLatitude() != null && twilioRequest.getLongitude() != null) {
				NearmeCaseIdDetails nearmeCaseIdDetails = checkNearmeQuestion(service,twilioRequest.getLongitude(),twilioRequest.getLatitude());
				if(Objects.nonNull(nearmeCaseIdDetails)) {
					service.setNearmeCaseIdDetails(nearmeCaseIdDetails);
				}
			}
			LinkedList<QuestionResponse> questionResponseList= rearrangeServiceData(service);
			service.setQuestionResponse(questionResponseList);
			try {
				masterBotAsyncImpl.addBotServiceIndicatorData(service);
				masterBotAsyncImpl.updateInactiveCasesForIncompleteCasesStatus();
				caseServiceAsyncImpl.addCasesAggregatedData(service);
				
			} catch (Exception e) {
				// TODO: handle exception
			}
			service = caseSetService.create(service);
			
		} else {
			QuestionResponse currentQuestion = service.getQuestionResponse().get(service.getQuestionIndex());
			if (twilioRequest.getBody() == null || twilioRequest.getBody().isEmpty()) {
				return currentQuestion.getQuestion();
			} else {
				if (!service.getIsAboutToFinish() && !(service.getQuestionIndex() >= service.getQuestionResponse().size()))
					service = persistResponse(service, currentQuestion,
							new QuestionResponseParser(currentQuestion, twilioRequest).parse(),
							service.getQuestionIndex(),twilioRequest);
				else {
					if (!(service.getQuestionIndex() >= service.getQuestionResponse().size())) {
						// survey.setQuestionIndex(survey.getQuestionIndex() + 1);
						service.setIsAboutToFinish(false);
						service = caseSetService.create(service);
					}
				}

				if (service.getQuestionIndex() < service.getQuestionResponse().size()) {
					currentQuestion = service.getQuestionResponse().get(service.getQuestionIndex());
					return currentQuestion.getQuestion();

				}
			}
		}
		return String.valueOf(service.getId())+"_"+DashboardMessages.SURVEY_COMPLETED;
	}

	private CaseSetForService persistResponse(CaseSetForService service, QuestionResponse question,
			Response questionResponse, int questionIndex, TwilioRequestResponse twilioRequest) {
		if (questionResponse != null && questionResponse.getResponse() != null) {
			JSONArray array = new JSONArray();
			array.add(questionResponse.getResponse());
			service.setIsActive(true);
			
			Boolean flag = false;
			if (service.getQuestionIndex() <= service.getQuestionResponse().size()) {
				service.getQuestionResponse().get(service.getQuestionIndex())
						.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
				flag = false;
				
				Map<String,String> questionOptionMap = service.getQuestionResponse().get(service.getQuestionIndex()).getOptionMap();
				for (String name : questionOptionMap.keySet()) {
					if(name.contains("option_")) {
						flag = true;
		            }
				}
		        
				service.getQuestionResponse().get(service.getQuestionIndex()).getSelectedOption().add(flag ? "option_" + questionResponse.getResponse() : questionResponse.getResponse());
		        
				
			}

			if(service.getQuestionResponse().get(service.getQuestionIndex()).getReferenceServiceQuestionId() != null && service.getQuestionResponse().get(service.getQuestionIndex()).getReferenceServiceQuestionId()>0L) {
				if("Text".equalsIgnoreCase(service.getQuestionResponse().get(service.getQuestionIndex()).getType()) || "nearme".equalsIgnoreCase(service.getQuestionResponse().get(service.getQuestionIndex()).getType()) || "facility".equalsIgnoreCase(service.getQuestionResponse().get(service.getQuestionIndex()).getType())) {
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					JSONArray arrayData= new JSONArray();
					arrayData.add(getResponseValue(questionResponse.getResponse(),service,service.getQuestionIndex(),flag));
					res.setValue(arrayData);
					service.getQuestionResponse().get(service.getQuestionIndex()).setResponse(res);
				}
				else {
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					JSONArray arrayData= new JSONArray();
					arrayData.add(flag ? "option_" + questionResponse.getResponse() : questionResponse.getResponse());
					res.setValue(arrayData);
					service.getQuestionResponse().get(service.getQuestionIndex()).setResponse(res);
				}
			}
			
			if(question.getServiceQuestionId() == null) {
				question.setServiceQuestionId(question.getReferenceServiceQuestionId());
			}
			
			List<ServiceQuestions> serviceQuestions = caseSetService
					.getServiceQuestionsByServiceQuestionId(service.getCommunityId(), 
							service.getServiceId(), question.getServiceQuestionId(),twilioRequest.getLanguage());

			if (serviceQuestions != null && !serviceQuestions.isEmpty())
				for (ServiceQuestions serQuestion : serviceQuestions)
					for (Map.Entry<String, String> entry : serQuestion.getOptionMap().entrySet())

						if (service.getQuestionResponse().get(service.getQuestionIndex()).getSelectedOption().size() > 0
								&& service.getQuestionResponse().get(service.getQuestionIndex()).getSelectedOption()
										.get(0).equalsIgnoreCase(entry.getKey())) {
							array = new JSONArray();
							if("Text".equalsIgnoreCase(service.getQuestionResponse().get(service.getQuestionIndex()).getType()) || 
									"nearme".equalsIgnoreCase(service.getQuestionResponse().get(service.getQuestionIndex()).getType()) || 
									"Facility".equalsIgnoreCase(service.getQuestionResponse().get(service.getQuestionIndex()).getType())) {
								if(service.getQuestionResponse().get(service.getQuestionIndex()).getResponse() == null) {
									array.add(entry.getValue());
								}
							}
							else {
								array.add(entry.getKey());
							}
							
							if("Text".equalsIgnoreCase(service.getQuestionResponse().get(service.getQuestionIndex()).getType()) || 
									"nearme".equalsIgnoreCase(service.getQuestionResponse().get(service.getQuestionIndex()).getType()) || 
									"Facility".equalsIgnoreCase(service.getQuestionResponse().get(service.getQuestionIndex()).getType())) {
								service.getQuestionResponse().get(service.getQuestionIndex())
								.setResponse(new com.dure.imonitor.cases.pojo.Response(service.getQuestionResponse().get(service.getQuestionIndex()).getResponse() == null ? array : service.getQuestionResponse().get(service.getQuestionIndex()).getResponse().getValue()));
							}
							else {
								service.getQuestionResponse().get(service.getQuestionIndex())
								.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
							}
							
						}
			service.setQuestionIndex(service.getQuestionIndex() + 1);
			LinkedList<QuestionResponse> dependentQuestions = new LinkedList<QuestionResponse>();
			
			

			/** creates the question response on the db */
			if (question.getServiceQuestionId() != null) {
				List<ServiceDependentQuestions> tempServiceDependentQuestionsList = caseSetService
						.getServiceDependentQuestionsByQuestionId(question.getServiceQuestionId(),
								service.getLanguageId());
				
				tempServiceDependentQuestionsList = rearrangeServiceQuestionData(question.getServiceQuestionId(),service.getLanguageId());
				
				List<ServiceDependentQuestions> serviceDependentQuestionsList = new ArrayList<>();
				if(tempServiceDependentQuestionsList != null && tempServiceDependentQuestionsList.size()>0) {
					for(ServiceDependentQuestions dependentQuestionsData : tempServiceDependentQuestionsList) {
						serviceDependentQuestionsList.add(dependentQuestionsData);
					}
				}
				
				// remove data which present in db
				List<ServiceDependentQuestions> extratedServiceDependentQuestionsList  = removeExistingData(service.getId(),serviceDependentQuestionsList,twilioRequest);
				for(ServiceDependentQuestions  depques: extratedServiceDependentQuestionsList) {
					serviceDependentQuestionsList.remove(depques);
				}
				Integer index = getIndexDataOfQuestionResponse(service.getQuestionResponse(),question.getId());
				ServiceDependentQuestions getSubQuestionId = caseSetService.getServiceSubQuestionId(question.getServiceQuestionId(),String.valueOf(service.getQuestionResponse().get(index).getResponse().getValue().get(0)),service.getLanguageId(),service.getQuestionResponse().get(index).getReferenceServiceSubQuestionId() != null ? service.getQuestionResponse().get(index).getReferenceServiceSubQuestionId() : 0L);
				for (ServiceDependentQuestions deptQuestion : serviceDependentQuestionsList) {
					boolean condition = getSubQuestionId != null && deptQuestion.getId().equals(getSubQuestionId.getId());
					//if((deptQuestion.getDependentSubQuestionId().equals(0L) && deptQuestion.getSubQuestionId().equals(getSubQuestionId.getSubQuestionId())) || deptQuestion.getDependentSubQuestionId().equals(question.getReferenceServiceSubQuestionId() != null ? question.getReferenceServiceSubQuestionId() : getSubQuestionId.getSubQuestionId() ) ) {
					if(condition) {	
						JSONArray selectedOptions = deptQuestion.getSelectedOption();
						if(!array.getString(0).contains("option_")) {
							array.set(0, "option_"+array.getString(0));
						}
						if(array.size()>0 && selectedOptions.contains(array.get(0))){
							if("Facility".equalsIgnoreCase(deptQuestion.getType())) {
								Map<String,String> facilityQuestionMap = createFacilityTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
								deptQuestion.setOptionMap(facilityQuestionMap);
							}
							if("Nearme".equalsIgnoreCase(deptQuestion.getType())) {
								if(communityRepository.findById(twilioRequest.getCommunityId()).get().getFacilityDataUserRegistrationWise()) {
									Long stateQuestionId = null;Long districtQuestionId=null;
									RegistrationQuestions  registrationQuestions= registrationQuestionsRepository.findByCommunityIdAndQuestionAndLanguageId(service.getCommunityId(),"State",1L);
									if(registrationQuestions != null)
										stateQuestionId = registrationQuestions.getQuestionId();
									RegistrationDependentQuestions registrationDependentQuestions = registrationDependentQuestionsRepository.findByQuestionIdAndQuestionAndLanguageId(stateQuestionId,"District", 1L);
									if(registrationDependentQuestions != null)
										districtQuestionId = registrationDependentQuestions.getId();
									
									if(stateQuestionId != null && districtQuestionId != null) {
										UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findBySocialUIDAndCommunityId(service.getFromNumber(),service.getCommunityId());
										Map<String,String> stateAndDistrictName = getStateAndDistrictNameFromRegistration(userRegistrationInfo,stateQuestionId,districtQuestionId);
										Map<String,String> nearmeQuestionMap = createNearmeTypeForStateAndDistrictMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),stateAndDistrictName);
										deptQuestion.setOptionMap(nearmeQuestionMap);
									}
									else {
										Map<String,String> nearmeQuestionMap = createNearmeTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),service.getQuestionResponse());
										deptQuestion.setOptionMap(nearmeQuestionMap);
									}
								}else {
									Map<String,String> nearmeQuestionMap = createNearmeTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),service.getQuestionResponse());
									deptQuestion.setOptionMap(nearmeQuestionMap);	
								}
								
								
							}
							if ((deptQuestion.getSelectedOption().toString()).contains("option_")) {
								QuestionResponse response = new QuestionResponse();
								response.setDescription(deptQuestion.getQuestion());
								String serviceStr = deptQuestion.getQuestion();
								AtomicLong ordinal = new AtomicLong(1);
								for (Map.Entry<String, String> entry : deptQuestion.getOptionMap().entrySet()) {
									serviceStr = serviceStr != null
											? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
											: ordinal.getAndIncrement() + " " + entry.getValue();
								}
								response.setId(deptQuestion.getId());
								response.setQuestion(serviceStr);
								response.setOptionMap(deptQuestion.getOptionMap());
								response.setTitle(deptQuestion.getTitle());
								response.setType(deptQuestion.getType()); // earlier was numeric
								response.setReferenceServiceQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
								if(deptQuestion.getSubQuestionId() != null)
									response.setReferenceServiceSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
								if(deptQuestion.getDependentSubQuestionId() != null)
									response.setReferenceServiceDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
								// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
								dependentQuestions.add(response);
								service.getQuestionResponse().add(service.getQuestionIndex(), response);
								break;
								
							}
							else if(!(deptQuestion.getSelectedOption().toString()).contains("option_")) {
								QuestionResponse response = new QuestionResponse();
								response.setDescription(deptQuestion.getQuestion());
								String serviceStr = deptQuestion.getQuestion();
								AtomicLong ordinal = new AtomicLong(1);
								for (Map.Entry<String, String> entry : deptQuestion.getOptionMap().entrySet()) {
									serviceStr = serviceStr != null
											? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
											: ordinal.getAndIncrement() + " " + entry.getValue();
								}
								response.setId(deptQuestion.getId());
								response.setQuestion(serviceStr);
								response.setOptionMap(deptQuestion.getOptionMap());
								response.setTitle(deptQuestion.getTitle());
								response.setType(deptQuestion.getType()); // earlier was numeric
								response.setReferenceServiceQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
								if(deptQuestion.getSubQuestionId() != null)
									response.setReferenceServiceSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
								if(deptQuestion.getDependentSubQuestionId() != null)
									response.setReferenceServiceDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
								dependentQuestions.add(response);
								service.getQuestionResponse().add(service.getQuestionIndex(), response);
								break;
							}
						}
						else if(array.size()==0){
							break;
						}
					}
					/*
					else if(!deptQuestion.getDependentSubQuestionId().equals(0L) && deptQuestion.getDependentSubQuestionId().equals(getSubQuestionId.getDependentSubQuestionId())) {
						JSONArray selectedOptions = deptQuestion.getSelectedOption();
						if(array.size()>0 && selectedOptions.contains(array.get(0))){
							if(deptQuestion.getType().equalsIgnoreCase("Facility")) {
								Map<String,String> facilityQuestionMap = createFacilityTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
								deptQuestion.setOptionMap(facilityQuestionMap);
							}
							if(deptQuestion.getType().equalsIgnoreCase("Nearme")) {
								Map<String,String> nearmeQuestionMap = createNearmeTypeMap(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),service.getQuestionResponse());
								deptQuestion.setOptionMap(nearmeQuestionMap);
							}
							if ((deptQuestion.getSelectedOption().toString()).contains("option_")) {
								QuestionResponse response = new QuestionResponse();
								response.setDescription(deptQuestion.getQuestion());
								String serviceStr = deptQuestion.getQuestion();
								AtomicLong ordinal = new AtomicLong(1);
								for (Map.Entry<String, String> entry : deptQuestion.getOptionMap().entrySet()) {
									serviceStr = serviceStr != null
											? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
											: ordinal.getAndIncrement() + " " + entry.getValue();
								}
								response.setId(deptQuestion.getId());
								response.setQuestion(serviceStr);
								response.setOptionMap(deptQuestion.getOptionMap());
								response.setTitle(deptQuestion.getTitle());
								response.setType(deptQuestion.getType()); // earlier was numeric
								response.setReferenceServiceQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
								if(deptQuestion.getSubQuestionId() != null)
									response.setReferenceServiceSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
								if(deptQuestion.getDependentSubQuestionId() != null)
									response.setReferenceServiceDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
								// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
								dependentQuestions.add(response);
								service.getQuestionResponse().add(service.getQuestionIndex(), response);
								break;
								
							}
							else if(!(deptQuestion.getSelectedOption().toString()).contains("option_")) {
								QuestionResponse response = new QuestionResponse();
								response.setDescription(deptQuestion.getQuestion());
								String serviceStr = deptQuestion.getQuestion();
								AtomicLong ordinal = new AtomicLong(1);
								for (Map.Entry<String, String> entry : deptQuestion.getOptionMap().entrySet()) {
									serviceStr = serviceStr != null
											? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
											: ordinal.getAndIncrement() + " " + entry.getValue();
								}
								response.setId(deptQuestion.getId());
								response.setQuestion(serviceStr);
								response.setOptionMap(deptQuestion.getOptionMap());
								response.setTitle(deptQuestion.getTitle());
								response.setType(deptQuestion.getType()); // earlier was numeric
								response.setReferenceServiceQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
								if(deptQuestion.getSubQuestionId() != null)
									response.setReferenceServiceSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
								if(deptQuestion.getDependentSubQuestionId() != null)
									response.setReferenceServiceDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
								dependentQuestions.add(response);
								service.getQuestionResponse().add(service.getQuestionIndex(), response);
								break;
							}
						}
						else if(array.size()==0){
							break;
						}
					}*/
					
				}
			}
			service.setEndTime(LocalDateTime.now().toString());
			String[] fromNumber = service.getFromNumber().split("_");
			service.setServiceType(String.valueOf(fromNumber[0]));
			CommunicationDetails communicationDetailsForSurvey = new CommunicationDetails();
			communicationDetailsForSurvey.setChannel(String.valueOf(fromNumber[0]));
			service.setCommunicationDetails(communicationDetailsForSurvey);
			
			String channelType = String.valueOf(fromNumber[0]);
			
			if (service.getUserId() == null) {
				User user = userService.getUserBySocialUUID(service.getCommunityId(),
						service.getFromNumber());
				
				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setChannel(channelType);
				if (user == null) {
					user = new User();
					user.setCommunityId(service.getCommunityId());
					user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));
					user.setCommunicationDetails(communicationDetails);
					//user.setSocialUID(twilioRequest.getChannel()+"_"+twilioRequest.getFrom());
					user.setSocialUID(twilioRequest.getFrom());
					user.setServiceType(channelType);
					user.setRoleId(Long.valueOf(String.valueOf(masterCommunityRoleRepository.findByCommunityIdAndRoleName(service.getCommunityId(), "Applicant").getMasterRoleType().getId())));
					user.setRoleType("Applicant");
					user.setUserType("Applicant");
					userService.updateUser(user);

				}
				if (!user.getCommunicationDetailLst().stream().filter(o -> o.getChannel().equals(channelType))
						.findFirst().isPresent()) {
					user.getCommunicationDetailLst().add(communicationDetails);
					userService.updateUser(user);
				}
				service.setUserId(user.getId());
				CaseStatus caseStatus = new CaseStatus();
				caseStatus.setId(1);
				caseStatus.setStatus("Open");
				caseStatus.setCreatedDate(new Date());
				caseStatus.setLastModifiedDate(new Date());
				caseStatus.setCaseResponderId(service.getUserId());
				service.setCaseStatus(caseStatus);
			}
			else if(service.getUserId() != null) {
				User user = userService.getUserById(service.getUserId());
				
				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setChannel(channelType);
				if (user != null) {
					user.setCommunityId(service.getCommunityId());
					user.setId(user.getId());
					user.setCommunicationDetails(communicationDetails);
					//user.setSocialUID(twilioRequest.getChannel()+"_"+twilioRequest.getFrom());
					user.setSocialUID(twilioRequest.getFrom());
					user.setServiceType(channelType);
					user.setRoleId(Long.valueOf(String.valueOf(masterCommunityRoleRepository.findByCommunityIdAndRoleName(service.getCommunityId(), "Applicant").getMasterRoleType().getId())));
					user.setRoleType("Applicant");
					user.setUserType("Applicant");
					userService.updateUser(user);
				}
				if (!user.getCommunicationDetailLst().stream().filter(o -> o.getChannel().equals(channelType))
						.findFirst().isPresent()) {
					user.getCommunicationDetailLst().add(communicationDetails);
					userService.updateUser(user);
				}
				service.setUserId(user.getId());
				CaseStatus caseStatus = new CaseStatus();
				caseStatus.setId(1);
				caseStatus.setStatus("Open");
				caseStatus.setCreatedDate(new Date());
				caseStatus.setLastModifiedDate(new Date());
				caseStatus.setCaseResponderId(service.getUserId());
				service.setCaseStatus(caseStatus);
			}
			if(service.getQuestionIndex()>=service.getQuestionResponse().size()) {
				service.setServiceStatus("COMPLETE");
				if(twilioRequest.getLatitude() != null && twilioRequest.getLongitude() != null) {
					NearmeCaseIdDetails nearmeCaseIdDetails = checkNearmeQuestion(service,twilioRequest.getLongitude(),twilioRequest.getLatitude());
					if(Objects.nonNull(nearmeCaseIdDetails)) {
						service.setNearmeCaseIdDetails(nearmeCaseIdDetails);
					}
				}
				LinkedList<QuestionResponse> questionResponseList= rearrangeServiceData(service);
				service.setQuestionResponse(questionResponseList);
				try {
					masterBotAsyncImpl.addBotServiceIndicatorData(service);
					caseServiceAsyncImpl.addCasesAggregatedData(service);
				} catch (Exception e) {
					// TODO: handle exception
				}
				
			}
			service = caseSetService.create(service);
		}
		return service;
	}

	

	private Map<String, String> createNearmeTypeForStateAndDistrictMap(String communityId, Long language,
			Map<String, String> stateAndDistrictName) {
		Map<String, String> responseMap = new LinkedHashMap<>();
		List<Nearme> filterNearmeList = new ArrayList<Nearme>();
		try {
			if (stateAndDistrictName != null) {
				filterNearmeList = nearmeRepo.findByCommunityIdAndStateAndDistrictAndLanguageIdAndIsactive(communityId,stateAndDistrictName.get("state"),stateAndDistrictName.get("district"),Integer.parseInt(String.valueOf(language)), 1);
				
				if(filterNearmeList != null && filterNearmeList.size()==0) {
					filterNearmeList = nearmeRepo.findByCommunityIdAndLanguageIdAndIsactive(communityId,Integer.parseInt(String.valueOf(language)), 1);
				}
				
			}
			for (int k = 0; k < filterNearmeList.size(); k++) {
				if (filterNearmeList.get(k).getName() != null && !"".equalsIgnoreCase(filterNearmeList.get(k).getName())) {
					responseMap.put("option_".concat(String.valueOf(k + 1)), filterNearmeList.get(k).getName());
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseMap;
	}

	private Map<String, String> getStateAndDistrictNameFromRegistration(UserRegistrationInfo userRegistrationInfo,
			Long stateQuestionId, Long districtQuestionId) {
		Map<String,String> stateAndDistrictName = new HashMap<>();
		try {
			if(userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() !=null && userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null) {
				for(RegistrationInfo registrationInfo :  userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo()) {
					if(registrationInfo.getQuestionId().equals(Integer.valueOf(String.valueOf(stateQuestionId)))) {
						stateAndDistrictName.put("state", registrationInfo.getOptionMap().get(Integer.valueOf(registrationInfo.getResponse().get(0))));
						if(registrationInfo.getDependentQuestionsList() != null) {
							for(RegistrationInfo registrationDependentInfo :  registrationInfo.getDependentQuestionsList()) {
								if(registrationDependentInfo.getQuestionId().equals(Integer.valueOf(String.valueOf(districtQuestionId)))) {
									stateAndDistrictName.put("district", registrationDependentInfo.getOptionMap().get(Integer.valueOf(registrationDependentInfo.getResponse().get(0))));
								}
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return stateAndDistrictName;
	}

	private Integer getIndexDataOfQuestionResponse(List<QuestionResponse> questionResponse, Long questionId) {
		Integer index = 0;
		try {
			for(QuestionResponse quesRes : questionResponse) {
				if(Long.valueOf(String.valueOf(quesRes.getId())).equals(questionId)) {
					return index;
				}
				index++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return index;
	}

	private List<ServiceDependentQuestions> removeExistingData(Long serviceId,
			List<ServiceDependentQuestions> serviceDependentQuestionsList,TwilioRequestResponse twilioRequest) {
		List<ServiceDependentQuestions> modifiedServiceQuesList = new ArrayList<>();
		try {
			CaseSetForService existingQuesCasesData = caseSetService.getExistingData(serviceId,twilioRequest);
			for(ServiceDependentQuestions dependentQuestion : serviceDependentQuestionsList ) {
				for(QuestionResponse ques : existingQuesCasesData.getQuestionResponse()) {
					if(dependentQuestion.getSubQuestionId().equals(ques.getReferenceServiceSubQuestionId())) {
						modifiedServiceQuesList.add(dependentQuestion);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return modifiedServiceQuesList;
	}

	private String getResponseValue(String response, CaseSetForService service, int questionIndex,boolean flag) {
		String returnData = "";
		try {
			if(service != null) {
				Map<String,String> optionData = service.getQuestionResponse().get(questionIndex).getOptionMap();
				
				if(flag) {
					for (String name : optionData.keySet()) {
						if(name.equalsIgnoreCase("option_".concat(response)))
							returnData = optionData.get(name);
					}
				}
				else {
					if(optionData.isEmpty() && ("Text".equalsIgnoreCase(service.getQuestionResponse().get(questionIndex).getType()) || 
							"facility".equalsIgnoreCase(service.getQuestionResponse().get(questionIndex).getType()) || "nearme".equalsIgnoreCase(service.getQuestionResponse().get(questionIndex).getType()))) {
						returnData = response;
					}
					else {
						for (String name : optionData.keySet()) {
							if(name.equalsIgnoreCase(response))
								returnData = optionData.get(name);
						}
					}	
				}
				
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return returnData;
	}
	
	private String getResponseValueOfUserReg(String response, UserRegistrationInfo userRegistrationInfo, int questionIndex,boolean flag) {
		String returnData = "";
		try {
			if(userRegistrationInfo != null) {
				Map<Integer,String> optionData = userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().get(questionIndex).getOptionMap();
				if(flag) {
					for (Integer name : optionData.keySet()) {
						if(name.equals(Integer.valueOf(response)))
							returnData = optionData.get(name);
					}
				}
				else {
					if(optionData != null && optionData.size()>0) {
						for (Integer name : optionData.keySet()) {
							if(name.equals(Integer.valueOf(response)))
								returnData = optionData.get(name);
						}
					}
					else {
						returnData = response;
					}
					
				}
				
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return returnData;
	}

	private LinkedList<QuestionResponse> rearrangeServiceData(CaseSetForService service) {
		LinkedList<QuestionResponse> responseList = new LinkedList<>();
		try {
			for (QuestionResponse question : service.getQuestionResponse()) {

				if (!responseList.isEmpty()) {

					if (question.getReferenceServiceQuestionId() != null) {

						int index = 0;

						for (QuestionResponse questionRes : responseList) {

							if (questionRes.getId().equals(question.getReferenceServiceQuestionId())) {

								if (question.getReferenceServiceDependentSubQuestionId() != null && question.getReferenceServiceDependentSubQuestionId() != 0L) {

									questionRes = rearrangeServiceQuestionData(questionRes, question);

								} else {
									List<QuestionResponse> getdepQ = new ArrayList<>();
									if (questionRes.getDependentQuestionResponse() != null) {
										getdepQ = questionRes.getDependentQuestionResponse();
									}
									getdepQ.add(question);
									questionRes.setDependentQuestionResponse(getdepQ);
								}

								responseList.set(index, questionRes);

							}
							index++;
						}

					} else {
						responseList.add(question);
					}

				} else {
					responseList.add(question);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseList;
	}

	private QuestionResponse rearrangeServiceQuestionData(QuestionResponse questionRes, QuestionResponse question) {
		List<QuestionResponse> depQList = questionRes.getDependentQuestionResponse();
		int i = 0;
		for (QuestionResponse depQ : depQList) {
			if (depQ.getReferenceServiceSubQuestionId().equals(question.getReferenceServiceDependentSubQuestionId())) {
				List<QuestionResponse> getdepQ = new ArrayList<>();
				if (depQ.getDependentQuestionResponse() != null) {
					getdepQ = depQ.getDependentQuestionResponse();
				}
				getdepQ.add(question);
				depQ.setDependentQuestionResponse(getdepQ);
			} else {
				depQ = rearrangeServiceQuestionData(depQ, question);
			}
			depQList.set(i, depQ);
			i++;
		}
		questionRes.setDependentQuestionResponse(depQList);
		return questionRes;
	}

	private CaseSetForService insertServiceIntoDbTest(String communityId, Long serviceId,CaseSetForService service, String fromNumber,
			String channel, Long languageId) {
		String serviceName = caseSetService.getMasterServiceById(serviceId, languageId).get().getName();
		service.setServiceName(serviceName != null ? serviceName : "");
		service.setCommunityId(communityId != null ? communityId : "");
		service.setServiceId(serviceId != null ? Long.valueOf(serviceId) : Long.valueOf(0));
		service.setFromNumber(fromNumber);
		service.setLanguageId(languageId == null ? Long.valueOf(1) : languageId);
		service.setStartTime(LocalDateTime.now().toString());
		service.setIsActive(false);
		service.setFromNumber(fromNumber);
		List<ServiceQuestions> tempServiceQuestionsList = caseSetService.getServiceQuestionsByService(
				communityId, serviceId, languageId);
		
		List<ServiceQuestions> serviceQuestionsList = new ArrayList<ServiceQuestions>();
		for(ServiceQuestions questionData : tempServiceQuestionsList) {
			if(!"facility".equalsIgnoreCase(questionData.getType()) && !"nearme".equalsIgnoreCase(questionData.getType())) {
				serviceQuestionsList.add(questionData);
			}
		}
		
		LinkedList<QuestionResponse> questions = new LinkedList<QuestionResponse>();

		for (ServiceQuestions serviceQuestions : serviceQuestionsList) {
			if (serviceQuestions.getQuestion() != null && serviceQuestions.getIsActive()) {
				QuestionResponse response = new QuestionResponse();
				response.setDescription(serviceQuestions.getDescription());
				String serviceStr = serviceQuestions.getQuestion();
				AtomicLong ordinal = new AtomicLong(1);
				if("Facility".equalsIgnoreCase(serviceQuestions.getType())) {
					Map<String,String> facilityQuestionMap = createFacilityTypeMap(communityId,languageId);
					serviceQuestions.setOptionMap(facilityQuestionMap);
				}
				if("Nearme".equalsIgnoreCase(serviceQuestions.getType())) {
					Map<String,String> nearmeQuestionMap = createNearmeTypeMap(communityId,languageId,service.getQuestionResponse());
					serviceQuestions.setOptionMap(nearmeQuestionMap);
				}
				for (Map.Entry<String, String> entry : serviceQuestions.getOptionMap().entrySet()) {

					serviceStr = serviceStr != null
							? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
							: ordinal.getAndIncrement() + " " + entry.getValue();
				}
				response.setId(serviceQuestions.getServiceQuestionId());
				response.setQuestion(serviceStr);
				response.setTitle(serviceQuestions.getTitle());
				response.setOptionMap(serviceQuestions.getOptionMap());
				response.setType(serviceQuestions.getType());   // earlier was numeric
				response.setServiceQuestionId(serviceQuestions.getServiceQuestionId());
				questions.add(response);
			}
		}
		String[] serviceTypeNumber = fromNumber.split("_");
		service.setCreatedDate(new Date());
		service.setQuestionIndex(0);
		service.setQuestionResponse(questions);
		service.setServiceFrom(communityId);
		service.setServiceStatus("INCOMPLETE");
		service.setServiceType(serviceTypeNumber[0]);
		CommunicationDetails communicationDetails = new CommunicationDetails();
		communicationDetails.setChannel(serviceTypeNumber[0]);
		service.setCommunicationDetails(communicationDetails);
		service.setId(SequenceGenerator.generateSequence(CaseSetForService.SEQUENCE_NAME));
		return service;
	}
	
	@PostMapping("/survey/takeServiceData")
	public ResponseDTO<TwilioRequestResponse> takeService(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<TwilioRequestResponse> responseDTO = new ResponseDTO<TwilioRequestResponse>();
		if (Objects.nonNull(twilioRequest)) {

			String phoneNumber = twilioRequest.getFrom();
			logger.info("CommunityId: "+twilioRequest.getCommunityId()+ " FromNumber: "+twilioRequest.getFrom() + " Request Channel:"+twilioRequest.getChannel());
			
			String channelData = userService.getUserDetailsUsingFromNumber(twilioRequest.getCommunityId(),phoneNumber);
			
			if(channelData != null && !"BOT".equalsIgnoreCase(channelData)) {
				twilioRequest.setChannel(channelData);
			}
			
			logger.info("Channel Type From User Details: "+channelData);
			
			if(twilioRequest.getChannel()==null)
				twilioRequest.setChannel("BOT");
			
			List<CaseSetForService> lastServiceOptional = new ArrayList<CaseSetForService>();
			LinkedList<QuestionResponse> questionResponseList = new LinkedList<QuestionResponse>();
			
			
			List<CaseSetForService> tempLastServiceOptional = caseSetService
					.getCaseSetServiceByFromNumberUsingLanguageId(phoneNumber, twilioRequest.getChannel(), "INCOMPLETE", twilioRequest);
			
			if(tempLastServiceOptional != null) {
				for(CaseSetForService caseSetForService : tempLastServiceOptional) {
					for(QuestionResponse questionData : caseSetForService.getQuestionResponse()) {
						if(!"facility".equalsIgnoreCase(questionData.getType()) && !"nearme".equalsIgnoreCase(questionData.getType())) {
							questionResponseList.add(questionData);
						}
					}
					caseSetForService.setQuestionResponse(questionResponseList);
					lastServiceOptional.add(caseSetForService);
				}
			}
			
			
			CaseSetForService lastService = lastServiceOptional.size() > 0 ? lastServiceOptional.get(0) : null;
			
			if (lastService == null) {
				lastService = insertServiceIntoDbTest(twilioRequest.getCommunityId(),
						twilioRequest.getServiceId(),
						lastService != null ? lastService : (CaseSetForService) new CaseSetForService(), twilioRequest.getFrom(),
						twilioRequest.getChannel(), twilioRequest.getLanguage());
				lastService.setFromNumber(twilioRequest.getFrom());
				caseSetService.create(lastService);
			}
			twilioRequest.setServiceType(twilioRequest.getChannel());
			if (lastService != null) {
				twilioRequest.setBody(getSaveResponseRedirectWhatsApp(lastService, twilioRequest));
			}

			responseDTO.setData(twilioRequest);
			responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;
	}
	
	
	@PostMapping("/rearrangeServiceQuestionData")
	public ResponseDTO<List<ServiceDependentQuestions>> rearrangeServiceQuestionData(HttpServletRequest request,
			HttpServletResponse response, @RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<List<ServiceDependentQuestions>> responseDTO = new ResponseDTO<>();
		if (Objects.nonNull(twilioRequest)) {

			List<ServiceDependentQuestions> serviceDependentQuestions = rearrangeServiceQuestionData(twilioRequest.getQuestionId(),twilioRequest.getLanguage());

			if (serviceDependentQuestions != null) {
				responseDTO.setData(serviceDependentQuestions);
				responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
				httpStatusCode = HttpStatus.OK.value();

			} else {
				httpStatusCode = HttpStatus.BAD_REQUEST.value();
				responseDTO.setMessage(ErrorMessages.NO_DATA_FOUND);
			}
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;

	}

	private List<ServiceDependentQuestions> rearrangeServiceQuestionData(Long questionId,Long languageId) {
		List<ServiceDependentQuestions> reindexingData = new ArrayList<>();
		try {
			List<ServiceDependentQuestions> data = caseSetService.getServiceDependentQuestionsByQuestionId(questionId, languageId);
			
			reindexingData = new ArrayList<>();
			for(ServiceDependentQuestions questionData : data) {
				/*if(!questionData.getType().equalsIgnoreCase("nearme") && !questionData.getType().equalsIgnoreCase("facility")) {*/
					if(questionData.getDependentSubQuestionId()>1) {
						for(int i=reindexingData.size()-1;i>=0;i--) {
							ServiceDependentQuestions que = reindexingData.get(i);
							if(que.getSubQuestionId().equals(questionData.getDependentSubQuestionId()) || que.getDependentSubQuestionId().equals(questionData.getDependentSubQuestionId())) {
								reindexingData.add(i+1,questionData);
								break;
							}						
						}
					}else {
						reindexingData.add(questionData);
					}
					/*}*/
								
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return reindexingData;
	}
	
	private Map<String, String> createFacilityTypeMap(String communityId,Long languageId) {
		Map<String,String> responseMap = new LinkedHashMap<>();
		try {
			List<Nearme> nearmeList = nearmeRepo.findByCommunityIdAndLanguageIdAndIsactive(communityId,Integer.parseInt(String.valueOf(languageId)),1);
			List<String> response = new ArrayList<String>();
			for(Nearme nearme : nearmeList) {
				boolean condition = nearme.getExtensionData() != null && nearme.getExtensionData()!=null;
				if(condition) {
					for(int j=0;j<nearme.getExtensionData().size();j++) {
						boolean condition1 = nearme.getExtensionData().getJSONObject(j).containsKey("Region") && !response.contains(nearme.getExtensionData().getJSONObject(j).getString("Region"));
						if(condition1) {
							response.add(nearme.getExtensionData().getJSONObject(j).getString("Region"));
						}
					}
				}
			}
			for(int k=0;k<response.size();k++) {
				responseMap.put("option_".concat(String.valueOf(k+1)), response.get(k));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseMap;
	}
	
	
	private Map<String, String> createNearmeTypeMap(String communityId, Long languageId,
			List<QuestionResponse> questionResponse) {
		Map<String,String> responseMap = new LinkedHashMap<>();
		List<Nearme> filterNearmeList = new ArrayList<Nearme>();
		List<Nearme> nearmeList = new ArrayList<>();
		try {
			if(questionResponse != null && questionResponse.size()>0) {
				if("facility".equalsIgnoreCase(questionResponse.get(questionResponse.size()-1).getType())) {
					nearmeList = nearmeRepo.findByCommunityIdAndLanguageIdAndIsactive(communityId,Integer.parseInt(String.valueOf(languageId)),1);
					filterNearmeList = new ArrayList<Nearme>();
					for(Nearme nearme : nearmeList) {
						if(nearme.getExtensionData() != null && nearme.getExtensionData().size()>0) {
							for(int j=0;j<nearme.getExtensionData().size();j++) {
								if(nearme.getExtensionData().getJSONObject(j).containsKey("Region")) {
									if(Objects.nonNull(questionResponse.get(questionResponse.size()-1).getResponse())) {
										if(nearme.getExtensionData().getJSONObject(j).getString("Region").equalsIgnoreCase(questionResponse.get(questionResponse.size()-1).getResponse().getValue().getString(0))) {
											filterNearmeList.add(nearme);
										}
									}
									else {
										filterNearmeList.add(nearme);
									}
								}
							}
						}
					}
				}
				else {
					filterNearmeList = nearmeRepo.findByCommunityIdAndLanguageIdAndIsactive(communityId,Integer.parseInt(String.valueOf(languageId)),1);
				}
				for(int k=0;k<filterNearmeList.size();k++) {
					if(filterNearmeList.get(k).getName() != null && !"".equalsIgnoreCase(filterNearmeList.get(k).getName())) {
						responseMap.put("option_".concat(String.valueOf(k+1)), filterNearmeList.get(k).getName());	
					}
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseMap;
	}
	
	
	private Map<String, String> createSurveyNearmeTypeMap(int questionIndex, String communityId, Long language,
			LinkedList<QuestionResponse> questionResponse) {
		Map<String,String> responseMap = new LinkedHashMap<>();
		List<Nearme> filterNearmeList = new ArrayList<Nearme>();
		List<Nearme> nearmeList = new ArrayList<>();
		try {
			if(questionResponse != null && questionResponse.size()>0) {
				if("facility".equalsIgnoreCase(questionResponse.get(questionIndex-1).getType())) {
					nearmeList = nearmeRepo.findByCommunityIdAndLanguageIdAndIsactive(communityId,Integer.parseInt(String.valueOf(language)),1);
					filterNearmeList = new ArrayList<Nearme>();
					for(Nearme nearme : nearmeList) {
						if(nearme.getExtensionData() != null && nearme.getExtensionData().size()>0) {
							for(int j=0;j<nearme.getExtensionData().size();j++) {
								boolean condition = nearme.getExtensionData().getJSONObject(j).containsKey("Region") && nearme.getExtensionData().getJSONObject(j).getString("Region").equalsIgnoreCase(questionResponse.get(questionIndex-1).getResponse().getValue().getString(0));
								if(condition) {
									filterNearmeList.add(nearme);
								}
							}
						}
					}
				}
				else {
					filterNearmeList = nearmeRepo.findByCommunityIdAndLanguageIdAndIsactive(communityId,Integer.parseInt(String.valueOf(language)),1);
				}
				for(int k=0;k<filterNearmeList.size();k++) {
					if(filterNearmeList.get(k).getName() != null && !"".equalsIgnoreCase(filterNearmeList.get(k).getName())) {
						responseMap.put("option_".concat(String.valueOf(k+1)), filterNearmeList.get(k).getName());	
					}
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseMap;
	}

	private JSONArray rearrangeServiceQuestionDataList(JSONArray mainDataArray,
			List<ServiceIndicatorQuestionData> serviceIndicatorQuestionData) {
		JSONArray dataArray = new JSONArray();
		List<JSONObject> dataObjectList = new ArrayList<>();
		JSONObject mainDataObject = new JSONObject();
		try {
			dataArray = mainDataArray;
			for(int j=0;j<mainDataArray.size();j++) {
				dataObjectList.add(mainDataArray.getJSONObject(j));
			}
			for(int i=0;i<dataObjectList.size();i++) {
				mainDataObject = dataObjectList.get(i);
				if(Long.valueOf(mainDataObject.getLong("serviceQuestionId")).equals(serviceIndicatorQuestionData.get(i).getQuestionId())
						|| Long.valueOf(mainDataObject.getLong("serviceSubQuestionId")).equals(serviceIndicatorQuestionData.get(i).getSubQuestionId())) {
					dataArray.set(i, mainDataObject);
				}
				else {
					Integer index = getIndexData(serviceIndicatorQuestionData,mainDataObject);
					dataArray.set(index, mainDataObject);
				}
				 
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dataArray;
	}

	private Integer getIndexData(List<ServiceIndicatorQuestionData> serviceIndicatorQuestionData,
			JSONObject mainDataObject) {
		Integer index = 0;
		try {
			if(serviceIndicatorQuestionData != null && serviceIndicatorQuestionData.size()>0) {
				for(ServiceIndicatorQuestionData serviceQuesData : serviceIndicatorQuestionData) {
					if(Long.valueOf(mainDataObject.getLong("serviceQuestionId")).equals(serviceQuesData.getQuestionId())
							|| Long.valueOf(mainDataObject.getLong("serviceSubQuestionId")).equals(serviceQuesData.getSubQuestionId())) {
						return index;
					}
					index++;
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return index;
	}
	
	
	private List<SurveyDependentQuestions> rearrangeSurveySectionQuestionData(Long questionId,Long languageId) {
		List<SurveyDependentQuestions> reindexingData = new ArrayList<>();
		try {
			List<SurveyDependentQuestions> data = caseSetSurveyService.getSurveySectionDependentQuestionsByQuestionId(questionId, languageId);
			
			reindexingData = new ArrayList<>();
			for(SurveyDependentQuestions questionData : data) {
				/*if(!questionData.getType().equalsIgnoreCase("nearme") && !questionData.getType().equalsIgnoreCase("facility")) {*/
					if(questionData.getDependentSubQuestionId() != null && questionData.getDependentSubQuestionId()>1) {
						for(int i=reindexingData.size()-1;i>=0;i--) {
							SurveyDependentQuestions que = reindexingData.get(i);
							if(que.getSubQuestionId().equals(questionData.getDependentSubQuestionId()) || que.getDependentSubQuestionId().equals(questionData.getDependentSubQuestionId())) {
								reindexingData.add(i+1,questionData);
								break;
							}						
						}
					}else {
						reindexingData.add(questionData);
					}
					/*}*/
								
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return reindexingData;
	}
	
	
	private List<SurveyDependentQuestions> removeSurveyExistingData(Long surveyId,
			List<SurveyDependentQuestions> surveySectionDependentQuestionsList,TwilioRequestResponse twilioRequest) {
		List<SurveyDependentQuestions> modifiedServiceQuesList = new ArrayList<>();
		try {
			CaseSetSurvey existingQuesCasesData = caseSetSurveyService.getExistingData(surveyId,twilioRequest);
			for(SurveyDependentQuestions dependentSurveySectionQuestion : surveySectionDependentQuestionsList ) {
				for(QuestionResponse ques : existingQuesCasesData.getQuestionResponse()) {
					if(dependentSurveySectionQuestion.getSubQuestionId().equals(ques.getReferenceSurveySectionSubQuestionId())) {
						modifiedServiceQuesList.add(dependentSurveySectionQuestion);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return modifiedServiceQuesList;
	}
	
	
	@PostMapping("/survey/takeARegistrationQuestions")
	public ResponseDTO<TwilioRequestResponse> takeARegistrationQuestions(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<TwilioRequestResponse> responseDTO = new ResponseDTO<TwilioRequestResponse>();
		if (Objects.nonNull(twilioRequest)) {

			String phoneNumber = twilioRequest.getFrom();
			logger.info("CommunityId: "+twilioRequest.getCommunityId()+ " FromNumber: "+twilioRequest.getFrom() + " Request Channel:"+twilioRequest.getChannel() + "body: "+twilioRequest.getBody()+"languageId :"+twilioRequest.getLanguage());
			
			String channelData = userService.getUserDetailsUsingFromNumber(twilioRequest.getCommunityId(),phoneNumber);
			
			if(channelData != null && !"BOT".equalsIgnoreCase(channelData)) {
				twilioRequest.setChannel(channelData);
			}
			
			logger.info("Channel Type From User Details: "+channelData);
			
			if(twilioRequest.getChannel()==null)
				twilioRequest.setChannel("BOT");
			
			List<UserRegistrationInfo> lastUserRegistrationInfo = new ArrayList<UserRegistrationInfo>();
			LinkedList<RegistrationInfo> questionResponseList = new LinkedList<RegistrationInfo>();
			
			User userInfo = userService.getUserBySocialUUID(twilioRequest.getCommunityId(), twilioRequest.getFrom());
			
			UserRegistrationInfo tempLastUserRegistrationQuestionOptional = null;
			
			if(userInfo != null)
				tempLastUserRegistrationQuestionOptional=userRegistrationInfoRepository.findByUserId(userInfo.getId());
			
			if(tempLastUserRegistrationQuestionOptional != null) {
				if(tempLastUserRegistrationQuestionOptional.getRegistrationInfoList() != null) {
					for(RegistrationInfo userRegistrationInfoList : tempLastUserRegistrationQuestionOptional.getRegistrationInfoList().getRegistrationInfo()) {
						questionResponseList.add(userRegistrationInfoList);
				}
				}
				lastUserRegistrationInfo.add(tempLastUserRegistrationQuestionOptional);
				
			}
			
			
			UserRegistrationInfo lastUserRegistration = lastUserRegistrationInfo.size() > 0 ? lastUserRegistrationInfo.get(0) : null;
			
			if((lastUserRegistration != null && Objects.isNull(lastUserRegistration.getSocialUID())) || Objects.isNull(twilioRequest.getBody())) {
				if(lastUserRegistration != null)
					userRegistrationInfoRepository.delete(lastUserRegistration);
				lastUserRegistration = null;
			}

			if (lastUserRegistration == null) {
				lastUserRegistration = insertUserRegistrationIntoDbTest(twilioRequest.getCommunityId(),
						lastUserRegistration != null ? lastUserRegistration : (UserRegistrationInfo) new UserRegistrationInfo(), twilioRequest.getFrom(),
						twilioRequest.getChannel(), twilioRequest.getLanguage());
				userService.updateUserRegistrationData(lastUserRegistration);
			}
			twilioRequest.setServiceType(twilioRequest.getChannel());
			if (lastUserRegistration != null) {
				twilioRequest.setBody(getSaveResponseRedirectWhatsApp(lastUserRegistration, twilioRequest));
			}
			logger.info("Response Body : "+twilioRequest.getBody());
			responseDTO.setData(twilioRequest);
			responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;
	}

	private UserRegistrationInfo insertUserRegistrationIntoDbTest(String communityId, UserRegistrationInfo userRegistrationInfo, String from,
			String channel, Long languageId) {
		User userData = userService.getUserBySocialUUID(communityId, from);
		userRegistrationInfo.setCommunityId(communityId != null ? communityId : "");
		userRegistrationInfo.setUserId(userData.getId());
		userRegistrationInfo.setUserType(userData.getUserType());
		List<RegistrationQuestions> tempUserRegistrationQuestionList = registrationQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(communityId, languageId);
		
		List<RegistrationQuestions> registrationQuestionsList = new ArrayList<RegistrationQuestions>();
		for(RegistrationQuestions registrationQuestion : tempUserRegistrationQuestionList) {
			if(!"facility".equalsIgnoreCase(registrationQuestion.getType()) && !"nearme".equalsIgnoreCase(registrationQuestion.getType())) {
				registrationQuestionsList.add(registrationQuestion);
			}
		}
		
		LinkedList<RegistrationInfo> questions = new LinkedList<RegistrationInfo>();

		for (RegistrationQuestions registrationQuestions : registrationQuestionsList) {
			if (registrationQuestions.getQuestion() != null && registrationQuestions.getIsActive()) {
				RegistrationInfo regitrationInfo = new RegistrationInfo();
				regitrationInfo.setQuestionId(Integer.valueOf(String.valueOf(registrationQuestions.getQuestionId())));
				regitrationInfo.setName(registrationQuestions.getQuestion());
				String regQuestionOptionStr = registrationQuestions.getQuestion();
				AtomicLong ordinal = new AtomicLong(1);
				if("Facility".equalsIgnoreCase(registrationQuestions.getType())) {
					Map<Integer,String> facilityQuestionMap = createFacilityTypeMapForUserRegQues(communityId,languageId);
					regitrationInfo.setOptionMap(facilityQuestionMap);
				}
				if("Nearme".equalsIgnoreCase(registrationQuestions.getType())) {
					Map<Integer,String> nearmeQuestionMap = createNearmeTypeMapForUserRegQues(communityId,languageId,userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo());
					regitrationInfo.setOptionMap(nearmeQuestionMap);
				}
				for (Map.Entry<Integer, String> entry : registrationQuestions.getOptionMap().entrySet()) {

					regQuestionOptionStr = regQuestionOptionStr != null
							? regQuestionOptionStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
							: ordinal.getAndIncrement() + " " + entry.getValue();
				}
				regitrationInfo.setQuestionCategory("Registration");
				regitrationInfo.setOptionMap(registrationQuestions.getOptionMap());
				regitrationInfo.setBotQuestionName(regQuestionOptionStr);
				regitrationInfo.setQuestionType(registrationQuestions.getType());
				
			   /* response.setType(serviceQuestions.getType());   // earlier was numeric
				response.setServiceQuestionId(serviceQuestions.getServiceQuestionId());*/
				questions.add(regitrationInfo);
			}
		}
		userRegistrationInfo.setQuestionIndex(0);
		RegistrationInfoList registrationInfoList = new RegistrationInfoList();
		registrationInfoList.setLanguageId(languageId);
		registrationInfoList.setRegistrationInfo(questions);
		userRegistrationInfo.setRegistrationInfoList(registrationInfoList);
		userRegistrationInfo.setSocialUID(from);
		userRegistrationInfo.setUserRegistrationStatus("INCOMPLETE");
		userRegistrationInfo.setId(SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME));
		return userRegistrationInfo;

	}

	private Map<Integer, String> createNearmeTypeMapForUserRegQues(String communityId, Long languageId,
			List<RegistrationInfo> registrationInfo) {
		Map<Integer,String> responseMap = new LinkedHashMap<>();
		List<Nearme> filterNearmeList = new ArrayList<Nearme>();
		List<Nearme> nearmeList = new ArrayList<>();
		try {
			if(registrationInfo != null && registrationInfo.size()>0) {
				
				if("facility".equalsIgnoreCase(registrationInfo.get(registrationInfo.size()-1).getQuestionType())) {
					nearmeList = nearmeRepo.findByCommunityIdAndLanguageIdAndIsactive(communityId,Integer.parseInt(String.valueOf(languageId)),1);
					filterNearmeList = new ArrayList<Nearme>();
					for(Nearme nearme : nearmeList) {
						if(nearme.getExtensionData() != null && nearme.getExtensionData().size()>0) {
							for(int j=0;j<nearme.getExtensionData().size();j++) {
								if(nearme.getExtensionData().getJSONObject(j).containsKey("Region")) {
									if(Objects.nonNull(registrationInfo.get(registrationInfo.size()-1).getResponse())) {
										if(nearme.getExtensionData().getJSONObject(j).getString("Region").equalsIgnoreCase(registrationInfo.get(registrationInfo.size()-1).getResponse().get(0))) {
											filterNearmeList.add(nearme);
										}
									}
									else {
										filterNearmeList.add(nearme);
									}
								}
							}
						}
					}
				}
				else {
					filterNearmeList = nearmeRepo.findByCommunityIdAndLanguageIdAndIsactive(communityId,Integer.parseInt(String.valueOf(languageId)),1);
				}
				for(int k=0;k<filterNearmeList.size();k++) {
					if(filterNearmeList.get(k).getName() != null && !"".equalsIgnoreCase(filterNearmeList.get(k).getName())) {
						responseMap.put(k+1, filterNearmeList.get(k).getName());	
					}
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseMap;
	
	}

	private Map<Integer, String> createFacilityTypeMapForUserRegQues(String communityId, Long languageId) {
		Map<Integer,String> responseMap = new LinkedHashMap<>();
		try {
			List<Nearme> nearmeList = nearmeRepo.findByCommunityIdAndLanguageIdAndIsactive(communityId,Integer.parseInt(String.valueOf(languageId)),1);
			List<String> response = new ArrayList<String>();
			for(Nearme nearme : nearmeList) {
				boolean condition = nearme.getExtensionData() != null && nearme.getExtensionData()!=null;
				if(condition) {
					for(int j=0;j<nearme.getExtensionData().size();j++) {
						boolean condition1 = nearme.getExtensionData().getJSONObject(j).containsKey("Region") && !response.contains(nearme.getExtensionData().getJSONObject(j).getString("Region"));
						if(condition1) {
							response.add(nearme.getExtensionData().getJSONObject(j).getString("Region"));
						}
					}
				}
			}
			for(int k=0;k<response.size();k++) {
				responseMap.put(Integer.valueOf(k+1), response.get(k));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseMap;
	}

	private String getSaveResponseRedirectWhatsApp(UserRegistrationInfo lastUserRegistration,
			TwilioRequestResponse twilioRequest) {
		if (lastUserRegistration.getQuestionIndex() >= lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().size()) {
			lastUserRegistration.setUserRegistrationStatus("COMPLETE");
			LinkedList<RegistrationInfo> regQuestionResponseList= rearrangeUserRegistrationData(lastUserRegistration);
			lastUserRegistration.getRegistrationInfoList().setRegistrationInfo(regQuestionResponseList);
			lastUserRegistration = userService.updateUserRegistrationData(lastUserRegistration);
			User user = userService.getUserById(lastUserRegistration.getUserId());
            user.setRoleId(Long.valueOf(String.valueOf(masterCommunityRoleRepository.findByCommunityIdAndRoleName(lastUserRegistration.getCommunityId(), "Applicant").getMasterRoleType().getId())));
            user.setRoleType("Applicant");
            userService.updateUser(user);
		} else {
			RegistrationInfo currentQuestion = lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex());
			if (twilioRequest.getBody() == null || twilioRequest.getBody().isEmpty()) {
				return currentQuestion.getBotQuestionName();
			} else {
				if (!lastUserRegistration.getIsAboutToFinish() && !(lastUserRegistration.getQuestionIndex() >= lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().size()))
					lastUserRegistration = persistResponse(lastUserRegistration, currentQuestion,
							new QuestionResponseParser(currentQuestion, twilioRequest).parseRegistrationQuestion(),
							lastUserRegistration.getQuestionIndex(),twilioRequest);
				else {
					if (!(lastUserRegistration.getQuestionIndex() >= lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().size())) {
						// survey.setQuestionIndex(survey.getQuestionIndex() + 1);
						lastUserRegistration.setIsAboutToFinish(false);
						lastUserRegistration = userService.updateUserRegistrationData(lastUserRegistration);
					}
				}

				if (lastUserRegistration.getQuestionIndex() < lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().size()) {
					currentQuestion = lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex());
					return currentQuestion.getBotQuestionName();

				}
			}
		}
		return DashboardMessages.USER_REGISTRATION_COMPLETED;

	}



	private LinkedList<RegistrationInfo> rearrangeUserRegistrationData(UserRegistrationInfo lastUserRegistration) {
		LinkedList<RegistrationInfo> responseList = new LinkedList<>();
		try {
			for (RegistrationInfo registrationInfo : lastUserRegistration.getRegistrationInfoList().getRegistrationInfo()) {

				if (!responseList.isEmpty()) {

					if (registrationInfo.getReferenceRegistrationQuestionId() != null) {

						int index = 0;

						for (RegistrationInfo questionRes : responseList) {

							if (questionRes.getQuestionId().equals(Integer.parseInt(String.valueOf(registrationInfo.getReferenceRegistrationQuestionId())))) {

								if (registrationInfo.getReferenceRegistrationDependentSubQuestionId() != null && registrationInfo.getReferenceRegistrationDependentSubQuestionId() != 0L) {

									questionRes = rearrangeRegistrationQuestionData(questionRes, registrationInfo);

								} else {
									List<RegistrationInfo> getdepQ = new ArrayList<>();
									if (questionRes.getDependentQuestionsList() != null) {
										getdepQ = questionRes.getDependentQuestionsList();
									}
									getdepQ.add(registrationInfo);
									questionRes.setDependentQuestionsList(getdepQ);
								}

								responseList.set(index, questionRes);

							}
							index++;
						}

					} else {
						responseList.add(registrationInfo);
					}

				} else {
					responseList.add(registrationInfo);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseList;

	}
	
	private RegistrationInfo rearrangeRegistrationQuestionData(RegistrationInfo questionRes, RegistrationInfo regQuestion) {
		List<RegistrationInfo> depQList = questionRes.getDependentQuestionsList();
		int i = 0;
		if(depQList != null) {
			for (RegistrationInfo depQ : depQList) {
				if (depQ.getReferenceRegistrationSubQuestionId().equals(regQuestion.getReferenceRegistrationDependentSubQuestionId())) {
					List<RegistrationInfo> getdepQ = new ArrayList<>();
					if (depQ.getDependentQuestionsList() != null) {
						getdepQ = depQ.getDependentQuestionsList();
					}
					getdepQ.add(regQuestion);
					depQ.setDependentQuestionsList(getdepQ);
				} else {
					depQ = rearrangeRegistrationQuestionData(depQ, regQuestion);
				}
				depQList.set(i, depQ);
				i++;
			}
		}
		
		questionRes.setDependentQuestionsList(depQList);
		return questionRes;
	}
	
	
	/*private UserRegistrationInfo persistResponse(UserRegistrationInfo lastUserRegistration,
			RegistrationInfo currentQuestion, Response questionResponse, Integer questionIndex,
			TwilioRequestResponse twilioRequest) {
		if (questionResponse != null && questionResponse.getResponse() != null) {
			List<String> array = new ArrayList<>();
			array.add(questionResponse.getResponse());
			lastUserRegistration.setIsActive(true);
			
			Boolean flag = false;
			if (lastUserRegistration.getQuestionIndex() <= lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().size()) {
				lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex())
						.setResponse(array);
				flag = false;
				
				Map<Integer,String> questionOptionMap = lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getOptionMap();
				for (Integer optionKey : questionOptionMap.keySet()) {
					if(optionKey != null) {
						flag = true;
		            }
				}
		        
				lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getSelectedOption().add(questionResponse.getResponse());
		        
				
			}

			if(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getReferenceRegistrationQuestionId() != null && lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getReferenceRegistrationQuestionId()>0L) {
				if(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType().equalsIgnoreCase("Text") || lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType().equalsIgnoreCase("nearme") || lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType().equalsIgnoreCase("facility")) {
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					List<String> arrayData= new ArrayList<>();
					arrayData.add(getResponseValueOfUserReg(questionResponse.getResponse(),lastUserRegistration,lastUserRegistration.getQuestionIndex(),flag));
					lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).setResponse(arrayData);
				}
				else {
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					List<String> arrayData= new ArrayList<>();
					//arrayData.add(flag ? "option_" + questionResponse.getResponse() : questionResponse.getResponse());
					arrayData.add(questionResponse.getResponse());
					lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).setResponse(arrayData);
				}
			}
			
			if(currentQuestion.getQuestionId() == null) {
				currentQuestion.setQuestionId(Integer.parseInt(String.valueOf(currentQuestion.getReferenceRegistrationQuestionId())));
			}
			
			List<RegistrationQuestions> registrationQuestionsList = userService
					.getRegistrationQuestionsByRegistrationQuestionId(lastUserRegistration.getCommunityId(),
							currentQuestion.getReferenceRegistrationQuestionId() != null ? Integer.valueOf(String.valueOf(currentQuestion.getReferenceRegistrationQuestionId())) : currentQuestion.getQuestionId(),twilioRequest.getLanguage());

			if (registrationQuestionsList != null && !registrationQuestionsList.isEmpty())
				for (RegistrationQuestions registrationQuestions : registrationQuestionsList)
					for (Map.Entry<Integer, String> entry : registrationQuestions.getOptionMap().entrySet())

						if (lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getSelectedOption().size() > 0
								&& lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getSelectedOption()
										.get(0).equals(String.valueOf(entry.getKey()))) {
							array = new ArrayList<>();
							if(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType().equalsIgnoreCase("Text") || 
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType().equalsIgnoreCase("nearme") || 
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType().equalsIgnoreCase("Facility")) {
								if(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getResponse() == null) {
									array.add(entry.getValue());
								}
								else {
									array.add(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getResponse().get(0));
								}
							}
							else {
								array.add(String.valueOf(entry.getKey()));
							}
							
							if(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType().equalsIgnoreCase("Text") || 
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType().equalsIgnoreCase("nearme") || 
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType().equalsIgnoreCase("Facility")) {
								lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex())
								.setResponse(array != null ? array : null);
							}
							else {
								lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex())
								.setResponse(array != null ? array : null);
							}
							
						}
			lastUserRegistration.setQuestionIndex(lastUserRegistration.getQuestionIndex()+1);
			LinkedList<RegistrationInfo> dependentQuestions = new LinkedList<RegistrationInfo>();
			
			

			
			if (currentQuestion.getQuestionId() != null) {
				List<RegistrationDependentQuestions> tempRegistrationDependentQuestionsList = userService
						.getRegistrationDependentQuestionsByQuestionId(currentQuestion.getReferenceRegistrationQuestionId() != null ? currentQuestion.getReferenceRegistrationQuestionId() : currentQuestion.getQuestionId(),
								lastUserRegistration.getRegistrationInfoList().getLanguageId());
				
				
				
				
					tempRegistrationDependentQuestionsList = rearrangeRegistrationQuestionData(currentQuestion.getReferenceRegistrationQuestionId() != null ? currentQuestion.getReferenceRegistrationQuestionId() : currentQuestion.getQuestionId(),
						lastUserRegistration.getRegistrationInfoList().getLanguageId());
				
				List<RegistrationDependentQuestions> registrationDependentQuestionsList = new ArrayList<>();
				if(tempRegistrationDependentQuestionsList != null && tempRegistrationDependentQuestionsList.size()>0) {
					for(RegistrationDependentQuestions dependentQuestionsData : tempRegistrationDependentQuestionsList) {
						registrationDependentQuestionsList.add(dependentQuestionsData);
					}
				}
				
				// remove data which present in db
				List<RegistrationDependentQuestions> extratedRegistrationDependentQuestionsList  = removeExistingRegistrationQuestionData(lastUserRegistration.getUserId(),registrationDependentQuestionsList,twilioRequest,array);
				for(RegistrationDependentQuestions  depques: extratedRegistrationDependentQuestionsList) {
					registrationDependentQuestionsList.remove(depques);
				}
				
				for (RegistrationDependentQuestions deptQuestion : registrationDependentQuestionsList) {
					Integer index = getIndexDataOfRegistrationQuestionResponse(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo(),currentQuestion.getReferenceRegistrationQuestionId() != null ? currentQuestion.getReferenceRegistrationQuestionId() : currentQuestion.getQuestionId());
					RegistrationDependentQuestions getSubQuestionId = userService.getRegistrationSubQuestionId(currentQuestion.getReferenceRegistrationQuestionId() != null ? Integer.valueOf(String.valueOf(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()-1).getReferenceRegistrationQuestionId())) : lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()-1).getQuestionId() ,String.valueOf(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(index).getResponse().get(0)),lastUserRegistration.getRegistrationInfoList().getLanguageId(),Objects.nonNull(deptQuestion.getDependentSubQuestionId()) ? deptQuestion.getDependentSubQuestionId() : 0L,lastUserRegistration);
					if(getSubQuestionId != null) {
						//if((deptQuestion.getDependentSubQuestionId().equals(0L) && deptQuestion.getSubQuestionId().equals(getSubQuestionId.getSubQuestionId())) || deptQuestion.getDependentSubQuestionId().equals(getSubQuestionId.getSubQuestionId())) {
							JSONArray selectedOptions = deptQuestion.getSelectedOption();
							if(array.size()>0 && selectedOptions.contains(Integer.valueOf(array.get(0)))){
								if(deptQuestion.getType().equalsIgnoreCase("Facility")) {
									Map<Integer,String> facilityQuestionMap = createFacilityTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
									deptQuestion.setOptionMap(facilityQuestionMap);
								}
								if(deptQuestion.getType().equalsIgnoreCase("Nearme")) {
									Map<Integer,String> nearmeQuestionMap = createNearmeTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),lastUserRegistration.getRegistrationInfoList().getRegistrationInfo());
									deptQuestion.setOptionMap(nearmeQuestionMap);
								}
								if ((deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setBotQuestionName(serviceStr);
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
									
								}
								else if(!(deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setBotQuestionName(serviceStr);
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
								}
							}
							else if(selectedOptions.size() > 0 && array.size() == 0) {
								if(deptQuestion.getType().equalsIgnoreCase("Facility")) {
									Map<Integer,String> facilityQuestionMap = createFacilityTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
									deptQuestion.setOptionMap(facilityQuestionMap);
								}
								if(deptQuestion.getType().equalsIgnoreCase("Nearme")) {
									Map<Integer,String> nearmeQuestionMap = createNearmeTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),lastUserRegistration.getRegistrationInfoList().getRegistrationInfo());
									deptQuestion.setOptionMap(nearmeQuestionMap);
								}
								if ((deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setBotQuestionName(serviceStr);
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
									
								}
								else if(!(deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setBotQuestionName(serviceStr);
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
								}
							}
							else if(array.size()==0){
								break;
							}
						}
						else if(!deptQuestion.getDependentSubQuestionId().equals(0L) && deptQuestion.getDependentSubQuestionId().equals(getSubQuestionId.getDependentSubQuestionId())){
							JSONArray selectedOptions = deptQuestion.getSelectedOption();
							if(array.size()>0 && selectedOptions.contains(Integer.valueOf(array.get(0)))){
								if(deptQuestion.getType().equalsIgnoreCase("Facility")) {
									Map<Integer,String> facilityQuestionMap = createFacilityTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
									deptQuestion.setOptionMap(facilityQuestionMap);
								}
								if(deptQuestion.getType().equalsIgnoreCase("Nearme")) {
									Map<Integer,String> nearmeQuestionMap = createNearmeTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),lastUserRegistration.getRegistrationInfoList().getRegistrationInfo());
									deptQuestion.setOptionMap(nearmeQuestionMap);
								}
								if ((deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setBotQuestionName(serviceStr);
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
									
								}
								else if(!(deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setBotQuestionName(serviceStr);
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
								}
							}
							else if(selectedOptions.size() > 0 && array.size() == 0) {
								if(deptQuestion.getType().equalsIgnoreCase("Facility")) {
									Map<Integer,String> facilityQuestionMap = createFacilityTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
									deptQuestion.setOptionMap(facilityQuestionMap);
								}
								if(deptQuestion.getType().equalsIgnoreCase("Nearme")) {
									Map<Integer,String> nearmeQuestionMap = createNearmeTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),lastUserRegistration.getRegistrationInfoList().getRegistrationInfo());
									deptQuestion.setOptionMap(nearmeQuestionMap);
								}
								if ((deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setBotQuestionName(serviceStr);
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
									
								}
								else if(!(deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setBotQuestionName(serviceStr);
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
								}
							}
							else if(array.size()==0){
								break;
							}
						}
					}
					
				}
			}
			
			
			if(lastUserRegistration.getUserId() != null) {
				User user = userService.getUserById(lastUserRegistration.getUserId());
				UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByUserId(user.getId());
				if (userRegistrationInfo != null) {
					userRegistrationInfo.setCommunityId(twilioRequest.getCommunityId());
					userRegistrationInfo.setUserId(user.getId());
					userRegistrationInfo.setUserType("Applicant");
					userRegistrationInfo.setIsActive(true);
					userService.updateUserRegistrationData(userRegistrationInfo);
				}
				else {
					userRegistrationInfo.setId(SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME));
					userRegistrationInfo.setCommunityId(twilioRequest.getCommunityId());
					userRegistrationInfo.setUserId(user.getId());
					userRegistrationInfo.setUserType("Applicant");
					userRegistrationInfo.setIsActive(true);
					userService.updateUserRegistrationData(userRegistrationInfo);
				}
			}
			if(lastUserRegistration.getQuestionIndex()>=lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().size()) {
				lastUserRegistration.setQuestionIndex(lastUserRegistration.getQuestionIndex());
				LinkedList<RegistrationInfo> questionResponseList= rearrangeUserRegistrationData(lastUserRegistration);
				lastUserRegistration.getRegistrationInfoList().setRegistrationInfo(questionResponseList);
				lastUserRegistration.setUserRegistrationStatus("COMPLETED");
			}
			lastUserRegistration = userService.updateUserRegistrationData(lastUserRegistration);
		}
		return lastUserRegistration;

	}*/
	
	private UserRegistrationInfo persistResponse(UserRegistrationInfo lastUserRegistration,
			RegistrationInfo currentQuestion, Response questionResponse, Integer questionIndex,
			TwilioRequestResponse twilioRequest) {
		if (questionResponse != null && questionResponse.getResponse() != null) {
			List<String> array = new ArrayList<>();
			array.add(questionResponse.getResponse());
			lastUserRegistration.setIsActive(true);
			
			Boolean flag = false;
			if (lastUserRegistration.getQuestionIndex() <= lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().size()) {
				lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex())
						.setResponse(array);
				flag = false;
				
				Map<Integer,String> questionOptionMap = lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getOptionMap();
				for (Integer optionKey : questionOptionMap.keySet()) {
					if(optionKey != null) {
						flag = true;
		            }
				}
		        
				lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getSelectedOption().add(questionResponse.getResponse());
		        
				
			}

			if(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getReferenceRegistrationQuestionId() != null && lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getReferenceRegistrationQuestionId()>0L) {
				if("Text".equalsIgnoreCase(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType()) || "nearme".equalsIgnoreCase(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType()) || "facility".equalsIgnoreCase(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType())) {
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					List<String> arrayData= new ArrayList<>();
					arrayData.add(getResponseValueOfUserReg(questionResponse.getResponse(),lastUserRegistration,lastUserRegistration.getQuestionIndex(),flag));
					lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).setResponse(arrayData);
				}
				else {
					com.dure.imonitor.cases.pojo.Response res = new com.dure.imonitor.cases.pojo.Response();
					List<String> arrayData= new ArrayList<>();
					//arrayData.add(flag ? "option_" + questionResponse.getResponse() : questionResponse.getResponse());
					arrayData.add(questionResponse.getResponse());
					lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).setResponse(arrayData);
				}
			}
			
			if(currentQuestion.getQuestionId() == null) {
				currentQuestion.setQuestionId(Integer.parseInt(String.valueOf(currentQuestion.getReferenceRegistrationQuestionId())));
			}
			
			List<RegistrationQuestions> registrationQuestionsList = userService
					.getRegistrationQuestionsByRegistrationQuestionId(lastUserRegistration.getCommunityId(),
							currentQuestion.getReferenceRegistrationQuestionId() != null ? Integer.valueOf(String.valueOf(currentQuestion.getReferenceRegistrationQuestionId())) : currentQuestion.getQuestionId(),twilioRequest.getLanguage());

			if (registrationQuestionsList != null && !registrationQuestionsList.isEmpty())
				for (RegistrationQuestions registrationQuestions : registrationQuestionsList)
					for (Map.Entry<Integer, String> entry : registrationQuestions.getOptionMap().entrySet())

						if (lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getSelectedOption().size() > 0
								&& lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getSelectedOption()
										.get(0).equals(String.valueOf(entry.getKey()))) {
							array = new ArrayList<>();
							if("Text".equalsIgnoreCase(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType()) || 
									"nearme".equalsIgnoreCase(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType()) || 
									"Facility".equalsIgnoreCase(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType())) {
								if(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getResponse() == null) {
									array.add(entry.getValue());
								}
							}
							else {
								array.add(String.valueOf(entry.getKey()));
							}
							
							if("Text".equalsIgnoreCase(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType()) || 
									"nearme".equalsIgnoreCase(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType()) || 
									"Facility".equalsIgnoreCase(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()).getQuestionType())) {
								lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex())
								.setResponse(array != null ? array : null);
							}
							else {
								lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex())
								.setResponse(array != null ? array : null);
							}
							
						}
			lastUserRegistration.setQuestionIndex(lastUserRegistration.getQuestionIndex()+1);
			LinkedList<RegistrationInfo> dependentQuestions = new LinkedList<RegistrationInfo>();
			
			

			/** creates the question response on the db */
			if (currentQuestion.getQuestionId() != null) {
				List<RegistrationDependentQuestions> tempRegistrationDependentQuestionsList = userService
						.getRegistrationDependentQuestionsByQuestionId(currentQuestion.getReferenceRegistrationQuestionId() != null ? currentQuestion.getReferenceRegistrationQuestionId() : currentQuestion.getQuestionId(),
								lastUserRegistration.getRegistrationInfoList().getLanguageId());
				
				tempRegistrationDependentQuestionsList = rearrangeRegistrationQuestionData(currentQuestion.getReferenceRegistrationQuestionId() != null ? currentQuestion.getReferenceRegistrationQuestionId() : currentQuestion.getQuestionId(),lastUserRegistration.getRegistrationInfoList().getLanguageId());
				
				List<RegistrationDependentQuestions> registrationDependentQuestionsList = new ArrayList<>();
				if(tempRegistrationDependentQuestionsList != null && tempRegistrationDependentQuestionsList.size()>0) {
					for(RegistrationDependentQuestions dependentQuestionsData : tempRegistrationDependentQuestionsList) {
						registrationDependentQuestionsList.add(dependentQuestionsData);
					}
				}
				
				// remove data which present in db
				List<RegistrationDependentQuestions> extratedRegistrationDependentQuestionsList  = removeExistingRegistrationQuestionData(lastUserRegistration.getUserId(),registrationDependentQuestionsList,twilioRequest);
				for(RegistrationDependentQuestions  depques: extratedRegistrationDependentQuestionsList) {
					registrationDependentQuestionsList.remove(depques);
				}
				
				for (RegistrationDependentQuestions deptQuestion : registrationDependentQuestionsList) {
					Integer index = getIndexDataOfRegistrationQuestionResponse(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo(),currentQuestion.getReferenceRegistrationQuestionId() != null ? currentQuestion.getReferenceRegistrationQuestionId() : currentQuestion.getQuestionId());
					RegistrationDependentQuestions getSubQuestionId = userService.getRegistrationSubQuestionId(currentQuestion.getReferenceRegistrationQuestionId() != null ? Integer.valueOf(String.valueOf(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()-1).getReferenceRegistrationQuestionId())) : lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(lastUserRegistration.getQuestionIndex()-1).getQuestionId() ,String.valueOf(lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().get(index).getResponse().get(0)),lastUserRegistration.getRegistrationInfoList().getLanguageId(),Objects.nonNull(deptQuestion.getDependentSubQuestionId()) ? deptQuestion.getDependentSubQuestionId() : 0L);
					if(getSubQuestionId != null) {
						if((deptQuestion.getDependentSubQuestionId().equals(0L) && deptQuestion.getSubQuestionId().equals(getSubQuestionId.getSubQuestionId()) || deptQuestion.getDependentSubQuestionId().equals(getSubQuestionId.getSubQuestionId()))) {
							JSONArray selectedOptions = deptQuestion.getSelectedOption();
							if(array.size()>0 && selectedOptions.contains(Integer.valueOf(array.get(0)))){
								if("Facility".equalsIgnoreCase(deptQuestion.getType())) {
									Map<Integer,String> facilityQuestionMap = createFacilityTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
									deptQuestion.setOptionMap(facilityQuestionMap);
								}
								if("Nearme".equalsIgnoreCase(deptQuestion.getType())) {
									Map<Integer,String> nearmeQuestionMap = createNearmeTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),lastUserRegistration.getRegistrationInfoList().getRegistrationInfo());
									deptQuestion.setOptionMap(nearmeQuestionMap);
								}
								if ((deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setBotQuestionName(serviceStr);
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
									
								}
								else if(!(deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setBotQuestionName(serviceStr);
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
								}
							}
							else if(array.size()==0){
								break;
							}
						}
						else if(!deptQuestion.getDependentSubQuestionId().equals(0L) && deptQuestion.getDependentSubQuestionId().equals(getSubQuestionId.getDependentSubQuestionId())){
							JSONArray selectedOptions = deptQuestion.getSelectedOption();
							if(array.size()>0 && selectedOptions.contains(Integer.valueOf(array.get(0)))){
								if("Facility".equalsIgnoreCase(deptQuestion.getType())) {
									Map<Integer,String> facilityQuestionMap = createFacilityTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage());
									deptQuestion.setOptionMap(facilityQuestionMap);
								}
								if("Nearme".equalsIgnoreCase(deptQuestion.getType())) {
									Map<Integer,String> nearmeQuestionMap = createNearmeTypeMapForUserRegQues(twilioRequest.getCommunityId(),twilioRequest.getLanguage(),lastUserRegistration.getRegistrationInfoList().getRegistrationInfo());
									deptQuestion.setOptionMap(nearmeQuestionMap);
								}
								if ((deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setBotQuestionName(serviceStr);
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
									
								}
								else if(!(deptQuestion.getSelectedOption().toString()).contains("option_")) {
									RegistrationInfo response = new RegistrationInfo();
									response.setName(deptQuestion.getQuestion());
									String serviceStr = deptQuestion.getQuestion();
									AtomicLong ordinal = new AtomicLong(1);
									for (Map.Entry<Integer, String> entry : deptQuestion.getOptionMap().entrySet()) {
										serviceStr = serviceStr != null
												? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
												: ordinal.getAndIncrement() + " " + entry.getValue();
									}
									response.setQuestionId(Integer.valueOf(String.valueOf(deptQuestion.getId())));
									response.setBotQuestionName(serviceStr);
									response.setOptionMap(deptQuestion.getOptionMap());
									response.setQuestionType(deptQuestion.getType()); // earlier was numeric
									response.setReferenceRegistrationQuestionId(Long.valueOf(String.valueOf(deptQuestion.getQuestionId())));
									if(deptQuestion.getSubQuestionId() != null)
										response.setReferenceRegistrationSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getSubQuestionId())));
									if(deptQuestion.getDependentSubQuestionId() != null)
										response.setReferenceRegistrationDependentSubQuestionId(Long.valueOf(String.valueOf(deptQuestion.getDependentSubQuestionId())));
									// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
									dependentQuestions.add(response);
									lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().add(lastUserRegistration.getQuestionIndex(), response);
									break;
								}
							}
							else if(array.size()==0){
								break;
							}
						}
					}
					
				}
			}
			
			
			if(lastUserRegistration.getUserId() != null) {
				User user = userService.getUserById(lastUserRegistration.getUserId());
				UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByUserId(user.getId());
				if (userRegistrationInfo != null) {
					userRegistrationInfo.setCommunityId(twilioRequest.getCommunityId());
					userRegistrationInfo.setUserId(user.getId());
					userRegistrationInfo.setUserType("Applicant");
					userRegistrationInfo.setIsActive(true);
					userService.updateUserRegistrationData(userRegistrationInfo);
				}
				else {
					userRegistrationInfo.setId(SequenceGenerator.generateSequence(UserRegistrationInfo.SEQUENCE_NAME));
					userRegistrationInfo.setCommunityId(twilioRequest.getCommunityId());
					userRegistrationInfo.setUserId(user.getId());
					userRegistrationInfo.setUserType("Applicant");
					userRegistrationInfo.setIsActive(true);
					userService.updateUserRegistrationData(userRegistrationInfo);
				}
			}
			if(lastUserRegistration.getQuestionIndex()>=lastUserRegistration.getRegistrationInfoList().getRegistrationInfo().size()) {
				lastUserRegistration.setQuestionIndex(lastUserRegistration.getQuestionIndex());
				LinkedList<RegistrationInfo> questionResponseList= rearrangeUserRegistrationData(lastUserRegistration);
				lastUserRegistration.getRegistrationInfoList().setRegistrationInfo(questionResponseList);
				lastUserRegistration.setUserRegistrationStatus("COMPLETED");
				User user = userService.getUserById(lastUserRegistration.getUserId());
	            user.setRoleId(Long.valueOf(String.valueOf(masterCommunityRoleRepository.findByCommunityIdAndRoleName(lastUserRegistration.getCommunityId(), "Applicant").getMasterRoleType().getId())));
	            user.setRoleType("Applicant");
	            userService.updateUser(user);
	            userServiceAsyncImpl.addUserAggregatedData(user, lastUserRegistration);
			}
			lastUserRegistration = userService.updateUserRegistrationData(lastUserRegistration);
		}
		return lastUserRegistration;

	}

	private Integer getIndexDataOfRegistrationQuestionResponse(List<RegistrationInfo> registrationInfo, Long questionId) {
		Integer index = 0;
		try {
			for(RegistrationInfo quesRes : registrationInfo) {
				if(Long.valueOf(String.valueOf(quesRes.getQuestionId())).equals(questionId)) {
					return index;
				}
				index++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return index;
	}

	private List<RegistrationDependentQuestions> rearrangeRegistrationQuestionData(Long questionId,
			Long languageId) {
		List<RegistrationDependentQuestions> reindexingData = new ArrayList<>();
		try {
			List<RegistrationDependentQuestions> data = userService.getRegistrationDependentQuestionsByQuestionId(questionId,languageId);
			
			reindexingData = new ArrayList<>();
			for(RegistrationDependentQuestions questionData : data) {
				/*if(!questionData.getType().equalsIgnoreCase("nearme") && !questionData.getType().equalsIgnoreCase("facility")) {*/
				if(questionData.getDependentSubQuestionId() != null) {
					if(questionData.getDependentSubQuestionId()>1) {
						for(int i=reindexingData.size()-1;i>=0;i--) {
							RegistrationDependentQuestions que = reindexingData.get(i);
							if(que.getSubQuestionId().equals(questionData.getDependentSubQuestionId()) || que.getDependentSubQuestionId().equals(questionData.getDependentSubQuestionId())) {
								reindexingData.add(i+1,questionData);
								break;
							}						
						}
					}else {
						reindexingData.add(questionData);
					}
				}
				else {
					reindexingData.add(questionData);
				}
				
					/*}*/
								
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return reindexingData;
	}
	
	private List<RegistrationDependentQuestions> removeExistingRegistrationQuestionData(Long userId,
			List<RegistrationDependentQuestions> registrationDependentQuestionsList,TwilioRequestResponse twilioRequest) {
		List<RegistrationDependentQuestions> modifiedServiceQuesList = new ArrayList<>();
		try {
			UserRegistrationInfo existingRegQuestData = userService.getExistingData(userId,twilioRequest);
			for(RegistrationDependentQuestions dependentQuestion : registrationDependentQuestionsList ) {
				for(RegistrationInfo ques : existingRegQuestData.getRegistrationInfoList().getRegistrationInfo()) {
					if(dependentQuestion.getSubQuestionId().equals(ques.getReferenceRegistrationSubQuestionId())) {
						modifiedServiceQuesList.add(dependentQuestion);
					}
					/*else if(dependentQuestion.getDependentSubQuestionId().equals(ques.getReferenceRegistrationSubQuestionId())) {
						modifiedServiceQuesList.add(dependentQuestion);
					}*/
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return modifiedServiceQuesList;
	}
	
	
	
	
	
	
	
	
	
	private NearmeCaseIdDetails checkNearmeQuestion(CaseSetForService service,String longitude,String latitude) {
		NearmeCaseIdDetails nearmeCaseIdDetails = new NearmeCaseIdDetails();
		try {
			if(service != null && service.getQuestionResponse() != null && 
					service.getQuestionResponse().size()>0) {
				String nearmeName = null;
				for(QuestionResponse questionResponse : service.getQuestionResponse()) {
					if("Nearme".equalsIgnoreCase(questionResponse.getType())) {
						nearmeName = questionResponse.getResponse().getValue().getString(0);
						Nearme nearme = nearmeRepo.findByCommunityIdAndName(service.getCommunityId(),nearmeName);
						nearmeCaseIdDetails.setId(nearme.getId());
						nearmeCaseIdDetails.setName(nearme.getName());
						nearmeCaseIdDetails.setLatitude(latitude != null ? latitude : null);
						nearmeCaseIdDetails.setLongitude(longitude != null ? longitude : null);
						nearmeCaseIdDetails.setAddress(null);
						nearmeCaseIdDetails.setNearmeConfiguration("Imonitor");
						nearmeCaseIdDetails.setCaseRaisedUserDetails(null);
						nearmeCaseIdDetails.setRegionNearmeList(null);
						return nearmeCaseIdDetails;
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return nearmeCaseIdDetails;
	}
	
	@PostMapping("/bot/makeServiceFlatStructure")
	public ResponseDTO<String> makeServiceFlatStructure(HttpServletRequest request,
			@RequestBody NextQuestionRequest  nextQuestionRequest) throws Exception {
		ResponseDTO<String> response = new ResponseDTO<>();
		if(nextQuestionRequest.getCommunityId()!=null)
		{
			
			Query query = new Query(Criteria.where("communityId").is(nextQuestionRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()));
            query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
            List<MasterService> masterServices = mongoTemplate.find(query,MasterService.class);
            
            for(MasterService services:masterServices)
            {
            	FlatServiceQuestionModel flatQuestions = new FlatServiceQuestionModel();
            	query = new Query(Criteria.where("communityId").is(nextQuestionRequest.getCommunityId()))
//    					
    					.addCriteria(Criteria.where("serviceId").is(services.getServiceId()))
    					.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()));
               // query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
    			flatQuestions = mongoTemplate.findOne(query,FlatServiceQuestionModel.class);
    			if(flatQuestions==null)
    			{
    				flatQuestions = new FlatServiceQuestionModel();
    			}
    	
                query.addCriteria(Criteria.where("isActive").is(true));
            	List<ServiceQuestions> serviceQuestionQuestion = mongoTemplate.find(query,ServiceQuestions.class);
    			if(serviceQuestionQuestion==null || serviceQuestionQuestion.isEmpty())
    			{
    				throw new Exception("Service questions Not Found for {}");
    			}
    			List<FlatServiceQuestions> serviceInfoList = new LinkedList<>();
    			for(ServiceQuestions parentQuestions:serviceQuestionQuestion)
    			{
    				FlatServiceQuestions serviceInfo = new FlatServiceQuestions();
    				serviceInfo.setQuestionId((int)(long)parentQuestions.getServiceQuestionId());
    				serviceInfo.setQuestionName(parentQuestions.getQuestion());
    				serviceInfo.setOptionMap(parentQuestions.getOptionMap());
    				serviceInfo.setParentId(0L);
    				serviceInfo.setTitle(parentQuestions.getTitle());
    				serviceInfo.setDescription(parentQuestions.getDescription());
    				serviceInfo.setQuestionHeirarchy(null);
    				serviceInfoList.add(serviceInfo);
    				dependentServiceQuestions(nextQuestionRequest, serviceInfoList, parentQuestions);
    			//	dependentQuestions(nextQuestionRequest, registrationInfoList, parentQuestions);
    				   				
    			}
    			flatQuestions.setCommunityId(nextQuestionRequest.getCommunityId());
				flatQuestions.setLanguageId(nextQuestionRequest.getLanguageId());
				flatQuestions.setServiceQuestions(serviceInfoList);
				flatQuestions.setServiceId(services.getServiceId()); 
				flatQuestions.setServiceName(services.getName());
    			mongoTemplate.save(flatQuestions);
    			response.setData("SucessFullySaved");
    			response.setMessage("SucessFullySaved");
            }
			
			
		}
		return response;
		
	}
	
	private void dependentServiceQuestions(NextQuestionRequest nextQuestionRequest,
			List<FlatServiceQuestions> serviceInfoList, ServiceQuestions parentQuestions) {

		Query query;
		FlatServiceQuestions flatServiceQuestions;
		query = new Query(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()))
				.addCriteria(Criteria.where("questionId").is((int)(long)parentQuestions.getServiceQuestionId()))
				.addCriteria(new Criteria().orOperator(Criteria.where("dependentSubQuestionId").is(null),
                        Criteria.where("dependentSubQuestionId").is(0)));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		List<ServiceDependentQuestions> dependentQuestionList = mongoTemplate.find(query,ServiceDependentQuestions.class);
		for(ServiceDependentQuestions dependentQuestion :dependentQuestionList)
		{
		String questionHeirarchy = dependentQuestion.getQuestionId().toString();
		flatServiceQuestions = new FlatServiceQuestions();
		flatServiceQuestions.setQuestionId((int)(long)dependentQuestion.getId());
		flatServiceQuestions.setQuestionName(dependentQuestion.getQuestion());
		flatServiceQuestions.setOptionMap(dependentQuestion.getOptionMap());
		flatServiceQuestions.setParentId(dependentQuestion.getQuestionId());
		flatServiceQuestions.setTitle(dependentQuestion.getTitle());
		flatServiceQuestions.setQuestionHeirarchy(dependentQuestion.getQuestionId().toString());
		flatServiceQuestions.setSelectedOption(dependentQuestion.getSelectedOption());
		flatServiceQuestions.setQuestionType(dependentQuestion.getType());
		serviceInfoList.add(flatServiceQuestions);
		dependentServiceQuestion(nextQuestionRequest, serviceInfoList, dependentQuestion,
				questionHeirarchy);
		}
	
	}

	private void dependentServiceQuestion(NextQuestionRequest nextQuestionRequest,
			List<FlatServiceQuestions> serviceInfoList, ServiceDependentQuestions dependentQuestion,
			String questionHeirarchy) {
		
		

		try {
		Query query;
		FlatServiceQuestions serviceQuestion;
		List<ServiceDependentQuestions> dependentQuestionList;
		
		query = new Query(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("questionId").is(dependentQuestion.getQuestionId()))
				.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()))
				.addCriteria(Criteria.where("dependentSubQuestionId").is((int)(long)dependentQuestion.getSubQuestionId()));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		dependentQuestionList = mongoTemplate.find(query,ServiceDependentQuestions.class);
		for(ServiceDependentQuestions interDependentdependentQuestion :dependentQuestionList)
		{
		String dependentQuestionHeirarchy = questionHeirarchy+"_"+dependentQuestion.getId().toString();
		serviceQuestion = new FlatServiceQuestions();
		serviceQuestion.setQuestionId((int)(long)interDependentdependentQuestion.getId());
		serviceQuestion.setQuestionName(interDependentdependentQuestion.getQuestion());
		serviceQuestion.setOptionMap(interDependentdependentQuestion.getOptionMap());
		serviceQuestion.setParentId(dependentQuestion.getId());
		serviceQuestion.setQuestionHeirarchy(dependentQuestionHeirarchy);
		serviceQuestion.setTitle(interDependentdependentQuestion.getTitle());
		
		serviceQuestion.setSelectedOption(interDependentdependentQuestion.getSelectedOption());
		serviceQuestion.setQuestionType(interDependentdependentQuestion.getType());
		serviceInfoList.add(serviceQuestion);
		try {
			nthServiceDependentQuestions(nextQuestionRequest, serviceInfoList, interDependentdependentQuestion,dependentQuestionHeirarchy);
		}
		catch(Exception ex)
		{
			logger.error("Exception for : {}",dependentQuestion.getId());
		}
		}}
		catch(Exception ex)
		{
			logger.error("Exception for : {}",dependentQuestion.getId());
		}
	
	}

	private void nthServiceDependentQuestions(NextQuestionRequest nextQuestionRequest,
			List<FlatServiceQuestions> serviceInfoList, ServiceDependentQuestions interDependentdependentQuestion,
			String questionHeirarchy2) {
		
		Query query;
		FlatServiceQuestions flatServiceQuestion;
		query = new Query(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()))
				.addCriteria(Criteria.where("questionId").is((int)(long)interDependentdependentQuestion.getQuestionId()))
				.addCriteria(Criteria.where("dependentSubQuestionId").is(interDependentdependentQuestion.getSubQuestionId()));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		List<ServiceDependentQuestions> dependentQuestionList = mongoTemplate.find(query,ServiceDependentQuestions.class);
		for(ServiceDependentQuestions dependentQuestion :dependentQuestionList)
		{
		String questionHeirarchy = questionHeirarchy2+"_"+dependentQuestion.getId().toString();
		flatServiceQuestion = new FlatServiceQuestions();
		flatServiceQuestion.setQuestionId((int)(long)dependentQuestion.getSubQuestionId());
		flatServiceQuestion.setQuestionName(dependentQuestion.getQuestion());
		flatServiceQuestion.setOptionMap(dependentQuestion.getOptionMap());
		flatServiceQuestion.setParentId(interDependentdependentQuestion.getId());
		flatServiceQuestion.setQuestionHeirarchy(questionHeirarchy);
		flatServiceQuestion.setSelectedOption(dependentQuestion.getSelectedOption());
		flatServiceQuestion.setQuestionType(dependentQuestion.getType());
		serviceInfoList.add(flatServiceQuestion);
		nthServiceDependentQuestions(nextQuestionRequest, serviceInfoList, dependentQuestion,questionHeirarchy);
		}
	
	}

	@PostMapping("/bot/makeRegistrationFlatStructure")
	public ResponseDTO<String> makeFlatStructure(HttpServletRequest request,
			@RequestBody NextQuestionRequest  nextQuestionRequest) throws Exception {
		ResponseDTO<String> response = new ResponseDTO<>();
		if(nextQuestionRequest.getCommunityId()!=null)
		{
			FlatRegistrationQuestionModel flatQuestions = new FlatRegistrationQuestionModel();
			Query query = new Query(Criteria.where("communityId").is(nextQuestionRequest.getCommunityId()))
					.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()));
			flatQuestions = mongoTemplate.findOne(query,FlatRegistrationQuestionModel.class);
			if(flatQuestions==null)
			{
				flatQuestions = new FlatRegistrationQuestionModel();
			}
			query = new Query(Criteria.where("communityId").is(nextQuestionRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()));
            query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
            
			List<RegistrationQuestions> registrationQuestion = mongoTemplate.find(query,RegistrationQuestions.class);
			if(registrationQuestion==null || registrationQuestion.isEmpty())
			{
				throw new Exception("Registration questions Not Found");
			}
			List<FlatRegistrationQuestion> registrationInfoList = new LinkedList<>();
			for(RegistrationQuestions parentQuestions:registrationQuestion)
			{
				FlatRegistrationQuestion registrationInfo = new FlatRegistrationQuestion();
				registrationInfo.setQuestionId((int)(long)parentQuestions.getQuestionId());
				registrationInfo.setQuestionName(parentQuestions.getName());
				registrationInfo.setOptionMap(parentQuestions.getOptionMap());
				registrationInfo.setParentId(0L);
				registrationInfo.setQuestionHeirarchy(null);
				registrationInfoList.add(registrationInfo);
				dependentQuestions(nextQuestionRequest, registrationInfoList, parentQuestions);
				flatQuestions.setCommunityId(nextQuestionRequest.getCommunityId());
				flatQuestions.setLanguageId(nextQuestionRequest.getLanguageId());
				flatQuestions.setRegistrationQuestions(registrationInfoList);
				
			}
			mongoTemplate.save(flatQuestions);
			response.setData("SucessFullySaved");
			response.setMessage("SucessFullySaved");
			
		}
		return response;
		
	}

	private void dependentQuestions(NextQuestionRequest nextQuestionRequest,
			List<FlatRegistrationQuestion> registrationInfoList, RegistrationQuestions parentQuestions) {
		Query query;
		FlatRegistrationQuestion registrationInfo;
		query = new Query(Criteria.where("communityId").is(nextQuestionRequest.getCommunityId()))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()))
				.addCriteria(Criteria.where("questionId").is((int)(long)parentQuestions.getQuestionId()))
				.addCriteria(Criteria.where("dependentSubQuestionId").is(0));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		List<RegistrationDependentQuestions> dependentQuestionList = mongoTemplate.find(query,RegistrationDependentQuestions.class);
		for(RegistrationDependentQuestions dependentQuestion :dependentQuestionList)
		{
		String questionHeirarchy = dependentQuestion.getQuestionId().toString();
		registrationInfo = new FlatRegistrationQuestion();
		registrationInfo.setQuestionId((int)(long)dependentQuestion.getSubQuestionId());
		registrationInfo.setQuestionName(dependentQuestion.getName());
		registrationInfo.setOptionMap(dependentQuestion.getOptionMap());
		registrationInfo.setParentId(dependentQuestion.getQuestionId());
		registrationInfo.setQuestionHeirarchy(dependentQuestion.getQuestionId().toString());
		registrationInfo.setSelectedOption(dependentQuestion.getSelectedOption());
		registrationInfo.setQuestionType(dependentQuestion.getType());
		registrationInfoList.add(registrationInfo);
		dependentRegistrationQuestion(nextQuestionRequest, registrationInfoList, dependentQuestion,
				questionHeirarchy);
		}
	}
	
	
	
	private void nthdependentQuestions(NextQuestionRequest nextQuestionRequest,
			List<FlatRegistrationQuestion> registrationInfoList, RegistrationDependentQuestions dependentQuestions, String questionHeirarchy2) {
		
		logger.info("Dep {}",dependentQuestions );
		Query query;
		FlatRegistrationQuestion registrationInfo;
		query = new Query(Criteria.where("communityId").is(nextQuestionRequest.getCommunityId()))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()))
				.addCriteria(Criteria.where("questionId").is((int)(long)dependentQuestions.getQuestionId()))
				.addCriteria(Criteria.where("dependentSubQuestionId").is(dependentQuestions.getSubQuestionId()));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		List<RegistrationDependentQuestions> dependentQuestionList = mongoTemplate.find(query,RegistrationDependentQuestions.class);
		for(RegistrationDependentQuestions dependentQuestion :dependentQuestionList)
		{
		String questionHeirarchy = questionHeirarchy2+"_"+dependentQuestion.getSubQuestionId().toString();
		registrationInfo = new FlatRegistrationQuestion();
		registrationInfo.setQuestionId((int)(long)dependentQuestion.getSubQuestionId());
		registrationInfo.setQuestionName(dependentQuestion.getName());
		registrationInfo.setOptionMap(dependentQuestion.getOptionMap());
		registrationInfo.setParentId(dependentQuestion.getQuestionId());
		registrationInfo.setQuestionHeirarchy(questionHeirarchy);
		registrationInfo.setSelectedOption(dependentQuestion.getSelectedOption());
		registrationInfo.setQuestionType(dependentQuestion.getType());
		registrationInfoList.add(registrationInfo);
		nthdependentQuestions(nextQuestionRequest, registrationInfoList, dependentQuestion,questionHeirarchy);
		}
	}

	private void dependentRegistrationQuestion(NextQuestionRequest nextQuestionRequest,
			List<FlatRegistrationQuestion> registrationInfoList, RegistrationDependentQuestions dependentQuestion,
			String questionHeirarchy) {
		try {
		Query query;
		FlatRegistrationQuestion registrationInfo;
		List<RegistrationDependentQuestions> dependentQuestionList;
		
		query = new Query(Criteria.where("communityId").is(nextQuestionRequest.getCommunityId()))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()))
				.addCriteria(Criteria.where("dependentSubQuestionId").is((int)(long)dependentQuestion.getSubQuestionId()));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		dependentQuestionList = mongoTemplate.find(query,RegistrationDependentQuestions.class);
		for(RegistrationDependentQuestions interDependentdependentQuestion :dependentQuestionList)
		{
		String dependentQuestionHeirarchy = questionHeirarchy+"_"+dependentQuestion.getSubQuestionId().toString();
		registrationInfo = new FlatRegistrationQuestion();
		registrationInfo.setQuestionId((int)(long)interDependentdependentQuestion.getSubQuestionId());
		registrationInfo.setQuestionName(interDependentdependentQuestion.getName());
		registrationInfo.setOptionMap(interDependentdependentQuestion.getOptionMap());
		registrationInfo.setParentId(interDependentdependentQuestion.getDependentSubQuestionId());
		registrationInfo.setQuestionHeirarchy(dependentQuestionHeirarchy);
		registrationInfo.setSelectedOption(interDependentdependentQuestion.getSelectedOption());
		registrationInfo.setQuestionType(interDependentdependentQuestion.getType());
		registrationInfoList.add(registrationInfo);
		try {
			nthdependentQuestions(nextQuestionRequest, registrationInfoList, interDependentdependentQuestion,dependentQuestionHeirarchy);
		}
		catch(Exception ex)
		{
			logger.error("Exception for : {}",dependentQuestion.getId());
		}
		}}
		catch(Exception ex)
		{
			logger.error("Exception for : {}",dependentQuestion.getId());
		}
	}


	
	@PostMapping("/bot/takeAFlatRegistrationQuestions")
	public ResponseDTO<TwilioRequestResponse> takeAFlatRegistrationQuestions(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<TwilioRequestResponse> responseDTO = new ResponseDTO<TwilioRequestResponse>();
		if (Objects.nonNull(twilioRequest)) {

			String phoneNumber = twilioRequest.getFrom();
			logger.info("CommunityId: " + twilioRequest.getCommunityId() + " FromNumber: " + twilioRequest.getFrom()
					+ " Request Channel:" + twilioRequest.getChannel() + "body: " + twilioRequest.getBody()
					+ "languageId :" + twilioRequest.getLanguage());

			twilioRequest.setChannel("BOT");


			Query query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()));
			query.with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"));
//			UserRegistrationInfo userRegistration = mongoTemplate.findOne(query, UserRegistrationInfo.class);
//
//			if (userRegistration != null) {
//
//				twilioRequest.setUserId(userRegistration.getUserId());
//				mongoTemplate.remove(userRegistration);
//				return askRegistrationQuestions(twilioRequest, responseDTO);
//
//			} else {
			
			if(twilioRequest.getBody()==null)
			{
				query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
						.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()))
						.addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage()));
				mongoTemplate.remove(query, FlatRegistrationQuestionUserWiseModel.class);
				mongoTemplate.remove(query,FlatRegistrationQuestionModel.class);
				firstQuestion(twilioRequest,responseDTO);
				return responseDTO;
			}
			else {
				User user = mongoTemplate.findOne(query,User.class);
				twilioRequest.setUserId(null!= user ? user.getId():null);
				return askRegistrationQuestions(twilioRequest, responseDTO,user);
			}
//			}
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;
	}

	private ResponseDTO<TwilioRequestResponse> askRegistrationQuestions(TwilioRequestResponse twilioRequest,
			ResponseDTO<TwilioRequestResponse> responseDTO, User user) {
		int httpStatusCode;
		Query query;
		query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()))
				.addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage()));
		FlatRegistrationQuestionUserWiseModel flatRegistrationQuestionUserWiseModel = mongoTemplate
				.findOne(query, FlatRegistrationQuestionUserWiseModel.class);
		FlatRegistrationQuestionModel flatQuestions = mongoTemplate.findOne(query,
				FlatRegistrationQuestionModel.class);
		if (flatRegistrationQuestionUserWiseModel != null && flatQuestions.getRegistrationQuestions().isEmpty()) {
			
				twilioRequest.setBody("Thank you for completing User Registration");
				responseDTO.setData(twilioRequest);
				responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
				httpStatusCode = HttpStatus.OK.value();

		} else {
			
			if (flatQuestions != null && flatQuestions.getRegistrationQuestions() != null
					&& !flatQuestions.getRegistrationQuestions().isEmpty()) {

				List<FlatRegistrationQuestion> upcommingRegistrationQuestion = flatQuestions
						.getRegistrationQuestions();

				Integer questionSelect = upcommingRegistrationQuestion.get(0).getQuestionId();
				List<FlatRegistrationQuestion> updatedUpcommingQuestions = new LinkedList<>();
				List<FlatRegistrationQuestion> answeredList =flatRegistrationQuestionUserWiseModel.getRegistrationQuestions();
				List<String> response = new ArrayList<>();
				response.add(twilioRequest.getBody());
				upcommingRegistrationQuestion.get(0).setResponse(response);	
				answeredList.add(upcommingRegistrationQuestion.get(0));
				
				flatRegistrationQuestionUserWiseModel.setCommunityId(twilioRequest.getCommunityId());
				flatRegistrationQuestionUserWiseModel.setLanguageId(twilioRequest.getLanguage());
				flatRegistrationQuestionUserWiseModel.setRegistrationQuestions(answeredList);
				flatRegistrationQuestionUserWiseModel.setSocialUID(twilioRequest.getFrom());
				flatRegistrationQuestionUserWiseModel.setUserId(twilioRequest.getUserId());
				
				mongoTemplate.save(flatRegistrationQuestionUserWiseModel);
				upcommingRegistrationQuestion.remove(0);
				
				List<Integer> removedId = new ArrayList<>();
				for (FlatRegistrationQuestion questionswithDependent : upcommingRegistrationQuestion) {
					if (questionswithDependent.getParentId().equals((long) (int) questionSelect)
							&& !questionswithDependent.getSelectedOption().isEmpty()) {
						if (questionswithDependent.getSelectedOption().toString()
								.contains(twilioRequest.getBody())) {
							updatedUpcommingQuestions.add(questionswithDependent);
						} else {
							removedId.add(questionswithDependent.getQuestionId());
						}
					} else {
						updatedUpcommingQuestions.add(questionswithDependent);
					}
				}

				List<FlatRegistrationQuestion> tempListnextQuestionAsked = new LinkedList<>();
				tempListnextQuestionAsked.addAll(updatedUpcommingQuestions);
				if (removedId != null && !removedId.isEmpty()) {
					for (FlatRegistrationQuestion questionswithDependent : tempListnextQuestionAsked) {
						for (Integer removedQuestionId : removedId) {
							if (questionswithDependent.getQuestionHeirarchy() != null && questionswithDependent
									.getQuestionHeirarchy().contains(removedQuestionId.toString())) {
								updatedUpcommingQuestions.remove(questionswithDependent);
							}
						}

					}
				}

				if (!updatedUpcommingQuestions.isEmpty()) {
					
					String registrationString = updatedUpcommingQuestions.get(0).getQuestionName();
					AtomicLong ordinal = new AtomicLong(1);
					for (Map.Entry<Integer, String> entry : updatedUpcommingQuestions.get(0).getOptionMap().entrySet()) {

						registrationString = registrationString != null
								? registrationString + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
								: ordinal.getAndIncrement() + " " + entry.getValue();
					}
//							twilioRequest.setBody(updatedUpcommingQuestions.get(0).getQuestionName() + " \n"
//									+ updatedUpcommingQuestions.get(0).getOptionMap());
					twilioRequest.setBody(registrationString);
					flatQuestions.setRegistrationQuestions(updatedUpcommingQuestions);
					mongoTemplate.save(flatQuestions);
					responseDTO.setData(twilioRequest);
					responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
					httpStatusCode = HttpStatus.OK.value();
					
				} else {
					twilioRequest.setBody("Thank you for completing User Registration");
					// Code to Move Flat to Dependent - @Async 
					query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
							.addCriteria(Criteria.where("roleName").is("Applicant"));
					Long applicantRoleId = mongoTemplate.findOne(query,MasterCommunityRole.class).getId();
					
					//To be added in Async
					LocationDetails locationDetails = new LocationDetails();
					flatToDependentStructure(flatRegistrationQuestionUserWiseModel,twilioRequest,locationDetails);
					
					user.setRoleType("Applicant");
					user.setRoleId(applicantRoleId);
					user.setUserType("Applicant");
					user.setLocationDetails(locationDetails);
					mongoTemplate.save(user);
					mongoTemplate.remove(flatQuestions);
					responseDTO.setData(twilioRequest);
					responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
					httpStatusCode = HttpStatus.OK.value();
					
				}

			} else {
				firstQuestion(twilioRequest, responseDTO);
				

			}
		}
		return responseDTO;
	}

	private void firstQuestion(TwilioRequestResponse twilioRequest, ResponseDTO<TwilioRequestResponse> responseDTO) {
		int httpStatusCode;
		Query query;
		FlatRegistrationQuestionUserWiseModel flatRegistrationQuestionUserWiseModel;
		FlatRegistrationQuestionModel flatQuestions;
		query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage()));
		flatQuestions = mongoTemplate.findOne(query, FlatRegistrationQuestionModel.class);
		List<FlatRegistrationQuestion> commingRegistrationQuestion = flatQuestions
				.getRegistrationQuestions();
		String registrationString = commingRegistrationQuestion.get(0).getQuestionName();
		AtomicLong ordinal = new AtomicLong(1);
		for (Map.Entry<Integer, String> entry : commingRegistrationQuestion.get(0).getOptionMap().entrySet()) {

			registrationString = registrationString != null
					? registrationString + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
					: ordinal.getAndIncrement() + " " + entry.getValue();
		}
//						twilioRequest.setBody(commingRegistrationQuestion.get(0).getQuestionName() + " \n"
//								+ commingRegistrationQuestion.get(0).getOptionMap());
		twilioRequest.setBody(registrationString);

		FlatRegistrationQuestionModel userWise = new FlatRegistrationQuestionModel();
		userWise.setLanguageId(twilioRequest.getLanguage());
		userWise.setCommunityId(twilioRequest.getCommunityId());
		userWise.setRegistrationQuestions(commingRegistrationQuestion);
		userWise.setSocialUID(twilioRequest.getFrom());
		userWise.setUserId(twilioRequest.getUserId());
		
		//New Entry
		List<FlatRegistrationQuestion> blankListFirstEntry =new LinkedList<>();
		flatRegistrationQuestionUserWiseModel = new FlatRegistrationQuestionUserWiseModel();
		flatRegistrationQuestionUserWiseModel.setCommunityId(twilioRequest.getCommunityId());
		flatRegistrationQuestionUserWiseModel.setLanguageId(twilioRequest.getLanguage());
		flatRegistrationQuestionUserWiseModel.setRegistrationQuestions(blankListFirstEntry);
		flatRegistrationQuestionUserWiseModel.setSocialUID(twilioRequest.getFrom());
		flatRegistrationQuestionUserWiseModel.setUserId(twilioRequest.getUserId());
		
		mongoTemplate.save(flatRegistrationQuestionUserWiseModel);
		mongoTemplate.save(userWise);
		responseDTO.setData(twilioRequest);
		responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
		httpStatusCode = HttpStatus.OK.value();
	}

	private void flatToDependentStructure(FlatRegistrationQuestionUserWiseModel flatRegistrationQuestionUserWiseModel,
			TwilioRequestResponse twilioRequest, LocationDetails locationDetails) {
		
		Map<String,String> location = new HashMap<>();
		masterBotAsyncImpl.asyncTranslation(flatRegistrationQuestionUserWiseModel, location);
		List<RegistrationInfo> registrationInfo = new LinkedList<>();
		Query query= new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()));
		
		UserRegistrationInfo userRegistrationInfo = mongoTemplate.findOne(query,UserRegistrationInfo.class);
		
		if(userRegistrationInfo == null)
		{
			userRegistrationInfo = new UserRegistrationInfo();
			userRegistrationInfo.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));
		}
		userRegistrationInfo.setCommunityId(twilioRequest.getCommunityId());
		userRegistrationInfo.setIsActive(true);
		userRegistrationInfo.setSocialUID(twilioRequest.getFrom());
		userRegistrationInfo.setUserId(twilioRequest.getUserId());
		userRegistrationInfo.setIsAboutToFinish(true);
		userRegistrationInfo.setUserType("Applicant");
		
		
		List<RegistrationInfo> dependentregistrationInfo = new LinkedList<>();
		
		locationDetails.setCountry(location.get("Bot_Country"));
		for(FlatRegistrationQuestion savedRegistrationQuestion :flatRegistrationQuestionUserWiseModel.getRegistrationQuestions())
		{
			try {
			if(savedRegistrationQuestion.getParentId()==0)
			{
			RegistrationInfo registration = new RegistrationInfo();
			registration.setQuestionId(savedRegistrationQuestion.getQuestionId());
			registration.setName(savedRegistrationQuestion.getQuestionName());
			registration.setQuestionType(savedRegistrationQuestion.getQuestionType());
			registration.setOptionMap(savedRegistrationQuestion.getOptionMap());
			registration.setResponse(savedRegistrationQuestion.getResponse());
			if(null!= location.get("Bot_Province") && Long.parseLong(location.get("Bot_Province"))==savedRegistrationQuestion.getQuestionId())
			{
				locationDetails.setProvince(savedRegistrationQuestion.getOptionMap().get(Integer.parseInt(savedRegistrationQuestion.getResponse().get(0))));
				
			}
			registrationInfo.add(registration);
			}
			else
			{
				
				for(RegistrationInfo getDependent:registrationInfo)
				{
					if(savedRegistrationQuestion.getParentId()==(int)(long)getDependent.getQuestionId())
					{
						dependentregistrationInfo = new LinkedList<>();
						RegistrationInfo registration = new RegistrationInfo();
						registration.setQuestionId(savedRegistrationQuestion.getQuestionId());
						registration.setName(savedRegistrationQuestion.getQuestionName());
						registration.setQuestionType(savedRegistrationQuestion.getQuestionType());
						registration.setOptionMap(savedRegistrationQuestion.getOptionMap());
						registration.setResponse(savedRegistrationQuestion.getResponse());
						getDependent.setDependentQuestionFlag(true);
						if(null!= location.get("Bot_Province") && Long.parseLong(location.get("Bot_Province"))==savedRegistrationQuestion.getParentId()) {
							locationDetails.setDistrict(savedRegistrationQuestion.getOptionMap().get(Integer.parseInt(savedRegistrationQuestion.getResponse().get(0))));
							
						}
						if(getDependent.getDependentQuestionsList()!=null)
						{
							getDependent.getDependentQuestionsList().add(registration);
							continue;
						}
						else
						{
							dependentregistrationInfo.add(registration);
							getDependent.setDependentQuestionsList(dependentregistrationInfo);
							continue;
						}
						}
					else
					{
						if(null!=getDependent.getDependentQuestionsList())
						{
						dependentLevelQuestion(savedRegistrationQuestion, getDependent);
						
					}
						
					}
				}
				
			}
		}catch(Exception ex)
		{
			logger.error("Exception for {} ",savedRegistrationQuestion.getQuestionId());
		}
		}
		RegistrationInfoList registrationInfoList = new RegistrationInfoList();
		registrationInfoList.setRegistrationInfo(registrationInfo);
		registrationInfoList.setLanguageId(twilioRequest.getLanguage());
		userRegistrationInfo.setRegistrationInfoList(registrationInfoList);
		userRegistrationInfo.setLocationDetails(locationDetails);
		userRegistrationInfo.setUserRegistrationStatus("COMPLETED");
		mongoTemplate.save(userRegistrationInfo);
		//Code to Add in AggregatedData
		query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("userId").is(twilioRequest.getUserId()))
				.addCriteria(Criteria.where("isActive").is(true));
		UserAggregatedData userAggregatedData = mongoTemplate.findOne(query,UserAggregatedData.class);
		if(userAggregatedData == null)
		{
			userAggregatedData = new UserAggregatedData();
			userAggregatedData.setId(SequenceGenerator.generateSequence(UserAggregatedData.SEQUENCE_NAME));
		}
		userAggregatedData.setChannel("whatsapp");
		userAggregatedData.setCommunityId(twilioRequest.getCommunityId());
		userAggregatedData.setUserCreatedDate(userAggregatedData!=null?userAggregatedData.getCreatedDate():new Date());
		userAggregatedData.setUserLastModifiedDate(new Date());
		userAggregatedData.setLastModifiedDate(new Date());
		userAggregatedData.setUserId(twilioRequest.getUserId());					
		List<UserRegistrationQuestion> registrationDetails = new LinkedList<>();
		for(FlatRegistrationQuestion questionsAnswered: flatRegistrationQuestionUserWiseModel.getRegistrationQuestions())
		{
			UserRegistrationQuestion questions= new UserRegistrationQuestion();
			questions.setQuestionId(questionsAnswered.getQuestionId());
			questions.setQuestionName(questionsAnswered.getQuestionName());
			questions.setOptionMap(questionsAnswered.getOptionMap());
			questions.setResponse(questionsAnswered.getResponse());
			questions.setSubQuestionId(questionsAnswered.getParentId());
			registrationDetails.add(questions);
		}
		userAggregatedData.setUserRegistrationQuestionList(registrationDetails);
		userAggregatedData.setCommunityId(twilioRequest.getCommunityId());
		userAggregatedData.setLocationDetails(locationDetails);
		
		mongoTemplate.save(userAggregatedData);
		mongoTemplate.remove(flatRegistrationQuestionUserWiseModel);
		
	}

	private void dependentLevelQuestion(FlatRegistrationQuestion savedRegistrationQuestion,
			RegistrationInfo getDependent) {
		List<RegistrationInfo> dependentregistrationInfo;
		for(RegistrationInfo getDependentLevel:getDependent.getDependentQuestionsList())
		{
			if(savedRegistrationQuestion.getParentId()==(int)(long)getDependentLevel.getQuestionId())
			{
				dependentregistrationInfo = new LinkedList<>();
				RegistrationInfo registration = new RegistrationInfo();
				registration.setQuestionId(savedRegistrationQuestion.getQuestionId());
				registration.setName(savedRegistrationQuestion.getQuestionName());
				registration.setQuestionType(savedRegistrationQuestion.getQuestionType());
				registration.setOptionMap(savedRegistrationQuestion.getOptionMap());
				registration.setResponse(savedRegistrationQuestion.getResponse());
				getDependentLevel.setDependentQuestionFlag(true);
				if(getDependentLevel.getDependentQuestionsList()!=null)
				{
					getDependentLevel.getDependentQuestionsList().add(registration);
					continue;
				}
				else
				{
					dependentregistrationInfo.add(registration);
					getDependentLevel.setDependentQuestionsList(dependentregistrationInfo);
					continue;
				}
				}
			else
			{
				if(getDependentLevel !=null && null!=getDependentLevel.getDependentQuestionsList())
				{
				dependentLevelQuestion(savedRegistrationQuestion,getDependentLevel);
				}
			}
		}
	}
	
	//Bot_Survey_Specific to WhatsApp
	@PostMapping("/bot/takeAServiceQuestions")
	public ResponseDTO<TwilioRequestResponse> takeAServiceQuestions(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<TwilioRequestResponse> responseDTO = new ResponseDTO<TwilioRequestResponse>();
		if (Objects.nonNull(twilioRequest)) {

			String phoneNumber = twilioRequest.getFrom();
			logger.info("CommunityId: " + twilioRequest.getCommunityId() + " FromNumber: " + twilioRequest.getFrom()
					+ " Request Channel:" + twilioRequest.getChannel() + "body: " + twilioRequest.getBody()
					+ "languageId :" + twilioRequest.getLanguage());

			twilioRequest.setChannel("BOT");


			Query query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()));
			query.with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"));
			
			if(twilioRequest.getBody()==null)
			{
				query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
						.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()))
						.addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage()));
				mongoTemplate.remove(query, FlatServiceQuestionUserWiseModel.class);
				mongoTemplate.remove(query,FlatServiceQuestionModel.class);
				firstServiceQuestion(twilioRequest,responseDTO);
				return responseDTO;
			}
			else {
				User user = mongoTemplate.findOne(query,User.class);
				twilioRequest.setUserId(null!= user ? user.getId():null);
				return askServiceQuestions(twilioRequest, responseDTO,user);
			}
		} else {
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;
	}

	private ResponseDTO<TwilioRequestResponse> askServiceQuestions(TwilioRequestResponse twilioRequest,
			ResponseDTO<TwilioRequestResponse> responseDTO, User user) {
		int httpStatusCode;
		Query query;
		query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()))
				.addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage()));
		FlatServiceQuestionUserWiseModel flatServiceQuestionUserWiseModel = mongoTemplate
				.findOne(query, FlatServiceQuestionUserWiseModel.class);
		FlatServiceQuestionModel flatServiceQuestions = mongoTemplate.findOne(query,
				FlatServiceQuestionModel.class);
		if (flatServiceQuestionUserWiseModel != null && flatServiceQuestions.getServiceQuestions().isEmpty()) {
			
				twilioRequest.setBody("Your Case has been Captured");
				responseDTO.setData(twilioRequest);
				responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
				httpStatusCode = HttpStatus.OK.value();

		} else {
			
			if (flatServiceQuestions != null && flatServiceQuestions.getServiceQuestions() != null
					&& !flatServiceQuestions.getServiceQuestions().isEmpty()) {

				List<FlatServiceQuestions> upcommingServiceQuestion = flatServiceQuestions
						.getServiceQuestions();

				Integer questionSelect = upcommingServiceQuestion.get(0).getQuestionId();
				List<FlatServiceQuestions> updatedUpcommingQuestions = new LinkedList<>();
				List<FlatServiceQuestions> answeredList =flatServiceQuestionUserWiseModel.getServiceQuestions();
				JSONArray value  = new JSONArray(); 
				value.add("option_"+twilioRequest.getBody());
				upcommingServiceQuestion.get(0).setValue(value);	
				answeredList.add(upcommingServiceQuestion.get(0));
				
				flatServiceQuestionUserWiseModel.setCommunityId(twilioRequest.getCommunityId());
				flatServiceQuestionUserWiseModel.setLanguageId(twilioRequest.getLanguage());
				flatServiceQuestionUserWiseModel.setServiceQuestions(answeredList);
				flatServiceQuestionUserWiseModel.setSocialUID(twilioRequest.getFrom());
				flatServiceQuestionUserWiseModel.setUserId(twilioRequest.getUserId());
				
				mongoTemplate.save(flatServiceQuestionUserWiseModel);
				upcommingServiceQuestion.remove(0);
				
				List<Integer> removedId = new ArrayList<>();
				for (FlatServiceQuestions questionswithDependent : upcommingServiceQuestion) {
					if (questionswithDependent.getParentId().equals((long) (int) questionSelect)
							&& !questionswithDependent.getSelectedOption().isEmpty()) {
						if (questionswithDependent.getSelectedOption().toString()
								.contains(twilioRequest.getBody())) {
							updatedUpcommingQuestions.add(questionswithDependent);
						} else {
							removedId.add(questionswithDependent.getQuestionId());
						}
					} else {
						updatedUpcommingQuestions.add(questionswithDependent);
					}
				}

				List<FlatServiceQuestions> tempListnextQuestionAsked = new LinkedList<>();
				tempListnextQuestionAsked.addAll(updatedUpcommingQuestions);
				if (removedId != null && !removedId.isEmpty()) {
					for (FlatServiceQuestions questionswithDependent : tempListnextQuestionAsked) {
						for (Integer removedQuestionId : removedId) {
							if (questionswithDependent.getQuestionHeirarchy() != null && questionswithDependent
									.getQuestionHeirarchy().contains(removedQuestionId.toString())) {
								updatedUpcommingQuestions.remove(questionswithDependent);
							}
						}

					}
				}

				if (!updatedUpcommingQuestions.isEmpty()) {
					
					String serviceString = updatedUpcommingQuestions.get(0).getQuestionName();
					AtomicLong ordinal = new AtomicLong(1);
					for (Map.Entry<String, String> entry : updatedUpcommingQuestions.get(0).getOptionMap().entrySet()) {

						serviceString = serviceString != null
								? serviceString + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
								: ordinal.getAndIncrement() + " " + entry.getValue();
					}
//							twilioRequest.setBody(updatedUpcommingQuestions.get(0).getQuestionName() + " \n"
//									+ updatedUpcommingQuestions.get(0).getOptionMap());
					twilioRequest.setBody(serviceString);
					flatServiceQuestions.setServiceQuestions(updatedUpcommingQuestions);
					mongoTemplate.save(flatServiceQuestions);
					responseDTO.setData(twilioRequest);
					responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
					httpStatusCode = HttpStatus.OK.value();
					
				} else {
					
					// Code to Move Flat to Dependent - @Async 
					query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
							.addCriteria(Criteria.where("roleName").is("Applicant"));
					Long applicantRoleId = mongoTemplate.findOne(query,MasterCommunityRole.class).getId();
					query = new Query(Criteria.where("status").is("Open"))
							.addCriteria(Criteria.where("isactive").is(true));
					MasterCaseStatus masterStatus= mongoTemplate.findOne(query,MasterCaseStatus.class);
					CaseStatus caseStatus = new CaseStatus();
					caseStatus.setId((int)(long)masterStatus.getId());
					caseStatus.setStatus("Open");
					caseStatus.setCreatedDate(new Date());
					caseStatus.setLastModifiedDate(new Date());
					CaseSetForService casesetService = new CaseSetForService();
					casesetService.setId(SequenceGenerator.generateSequence(CaseSetForService.SEQUENCE_NAME));
					casesetService.setLocationDetails(user.getLocationDetails());
					casesetService.setCaseStatus(caseStatus);
					mongoTemplate.save(casesetService);
					//To be added in Async
					flatToDependentServiceStructure(flatServiceQuestionUserWiseModel,twilioRequest,casesetService);
					twilioRequest.setBody("Your Service Id is : "+ casesetService.getId());
					user.setRoleType("Applicant");
					user.setRoleId(applicantRoleId);
					user.setUserType("Applicant");
					
					mongoTemplate.save(user);
					mongoTemplate.remove(flatServiceQuestions);
					responseDTO.setData(twilioRequest);
					responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
					httpStatusCode = HttpStatus.OK.value();
					
				}

			} else {
				firstServiceQuestion(twilioRequest, responseDTO);
				

			}
		}
		return responseDTO;
	}

	private void flatToDependentServiceStructure(FlatServiceQuestionUserWiseModel flatServiceQuestionUserWiseModel,
			TwilioRequestResponse twilioRequest, CaseSetForService casesetService) {
		
		
		casesetService.setCommunityId(flatServiceQuestionUserWiseModel.getCommunityId());
		casesetService.setIsActive(true);
		casesetService.setSocialUID(flatServiceQuestionUserWiseModel.getSocialUID());
		casesetService.setUserId(flatServiceQuestionUserWiseModel.getUserId());
		casesetService.setIsAboutToFinish(true);
		casesetService.setServiceId(flatServiceQuestionUserWiseModel.getServiceId());
		casesetService.setServiceName(flatServiceQuestionUserWiseModel.getServiceName());
		
		
		List<QuestionResponse> questionResponseList = new LinkedList<>();
		List<QuestionResponse> dependentQuestionResponseList = new LinkedList<>();
		for(FlatServiceQuestions savedServiceQuestion :flatServiceQuestionUserWiseModel.getServiceQuestions())
		{
			try {
			if(savedServiceQuestion.getParentId()==0)
			{
			QuestionResponse questionResponse = new QuestionResponse();
			questionResponse.setId((long)(int)savedServiceQuestion.getQuestionId());
			questionResponse.setTitle(savedServiceQuestion.getTitle());
			questionResponse.setDescription(savedServiceQuestion.getDescription());
			questionResponse.setQuestion(savedServiceQuestion.getQuestionName());
			questionResponse.setType(savedServiceQuestion.getQuestionType());
			questionResponse.setOptionMap(savedServiceQuestion.getOptionMap());
			com.dure.imonitor.cases.pojo.Response response = new com.dure.imonitor.cases.pojo.Response();
			response.setValue(savedServiceQuestion.getValue());
			questionResponse.setResponse(response);
			questionResponseList.add(questionResponse);
			}
			else
			{
				
				for(QuestionResponse getDependent:questionResponseList)
				{
					if(savedServiceQuestion.getParentId()==(int)(long)getDependent.getId())
					{
						dependentQuestionResponseList = new LinkedList<>();
						QuestionResponse questionResponse = new QuestionResponse();
						questionResponse.setId((long)(int)savedServiceQuestion.getQuestionId());
						questionResponse.setTitle(savedServiceQuestion.getTitle());
						questionResponse.setDescription(savedServiceQuestion.getDescription());
						questionResponse.setQuestion(savedServiceQuestion.getQuestionName());
						questionResponse.setType(savedServiceQuestion.getQuestionType());
						questionResponse.setOptionMap(savedServiceQuestion.getOptionMap());
						com.dure.imonitor.cases.pojo.Response response = new com.dure.imonitor.cases.pojo.Response();
						response.setValue(savedServiceQuestion.getValue());
						questionResponse.setResponse(response);
						getDependent.setDependentQuestionFlag(true);
						if(getDependent.getDependentQuestionResponse()!=null)
						{
							getDependent.getDependentQuestionResponse().add(questionResponse);
							continue;
						}
						else
						{
							dependentQuestionResponseList.add(questionResponse);
							getDependent.setDependentQuestionResponse(dependentQuestionResponseList);
							continue;
						}
						}
					else
					{
						if(null!=getDependent.getDependentQuestionResponse())
						{
						dependentLevelQuestion(savedServiceQuestion, getDependent);
						
					}
						
					}
				}
				
			}
		}catch(Exception ex)
		{
			logger.error("Exception for {} ",savedServiceQuestion.getQuestionId());
		}
		}
		logger.info("Question Response {}", questionResponseList);
		casesetService.setQuestionResponse(questionResponseList);
		mongoTemplate.save(casesetService);
		//Code to Add in AggregatedData
		Query query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("userId").is(twilioRequest.getUserId()))
				.addCriteria(Criteria.where("isActive").is(true));
		UserAggregatedData userAggregatedData = mongoTemplate.findOne(query,UserAggregatedData.class);
		List<CasesQuestions> casesQuestionsList = new LinkedList<>();
		for(FlatServiceQuestions questionsAnswered: flatServiceQuestionUserWiseModel.getServiceQuestions())
		{
			CasesQuestions questions= new CasesQuestions();
			questions.setQuestionId((long)(int)questionsAnswered.getQuestionId());
			questions.setQuestionName(questionsAnswered.getQuestionName());
			questions.setOptionMap(questionsAnswered.getOptionMap());
			questions.setResponse(questionsAnswered.getValue());
			casesQuestionsList.add(questions);
		}
		
		CasesAggregatedData casesAggregatedData = new CasesAggregatedData(SequenceGenerator.generateSequence(CasesAggregatedData.SEQUENCE_NAME),casesetService.getCommunityId(),casesetService.getId(),casesetService.getServiceId(),userAggregatedData,casesetService.getLocationDetails(), casesQuestionsList,
				casesetService.getCaseStatus() != null ? casesetService.getCaseStatus() : null,casesetService.getNearmeCaseIdDetails() != null ? casesetService.getNearmeCaseIdDetails(): null,
				casesetService.getHealthWorkerId() != null ? casesetService.getHealthWorkerId() : null,
				casesetService.getHealthWorkerUsername() != null ? casesetService.getHealthWorkerUsername() : null,		
				casesetService.getCommunicationDetails() != null && casesetService.getCommunicationDetails().getChannel() != null ? casesetService.getCommunicationDetails().getChannel():"Mobile App",Boolean.TRUE,casesetService.getCreatedDate(), casesetService.getLastModifiedDate(),new Date(),new Date());
		
		
		mongoTemplate.save(casesAggregatedData);
		mongoTemplate.remove(flatServiceQuestionUserWiseModel);
	}

	private void dependentLevelQuestion(FlatServiceQuestions savedServiceQuestion, QuestionResponse getDependent) {
		
		

		List<QuestionResponse> dependentQuestionInfo;
		for(QuestionResponse getDependentLevel:getDependent.getDependentQuestionResponse())
		{
			if(savedServiceQuestion.getParentId()==(int)(long)getDependentLevel.getId())
			{
				dependentQuestionInfo = new LinkedList<>();
				QuestionResponse questionResponse = new QuestionResponse();
				questionResponse.setId((long)(int)savedServiceQuestion.getQuestionId());
				questionResponse.setTitle(savedServiceQuestion.getTitle());
				questionResponse.setDescription(savedServiceQuestion.getDescription());
				questionResponse.setQuestion(savedServiceQuestion.getQuestionName());
				questionResponse.setType(savedServiceQuestion.getQuestionType());
				questionResponse.setOptionMap(savedServiceQuestion.getOptionMap());
				com.dure.imonitor.cases.pojo.Response response = new com.dure.imonitor.cases.pojo.Response();
				response.setValue(savedServiceQuestion.getValue());
				questionResponse.setResponse(response);
				getDependentLevel.setDependentQuestionFlag(true);
				if(getDependentLevel.getDependentQuestionResponse()!=null)
				{
					getDependentLevel.getDependentQuestionResponse().add(questionResponse);
					continue;
				}
				else
				{
					dependentQuestionInfo.add(questionResponse);
					getDependentLevel.setDependentQuestionResponse(dependentQuestionInfo);
					continue;
				}
				}
			else
			{
				if(getDependentLevel !=null && null!=getDependentLevel.getDependentQuestionResponse())
				{
				dependentLevelQuestion(savedServiceQuestion,getDependentLevel);
				}
			}
		}
	
	}

	private void firstServiceQuestion(TwilioRequestResponse twilioRequest,
			ResponseDTO<TwilioRequestResponse> responseDTO) {
		int httpStatusCode;
		Query query;
		FlatServiceQuestionUserWiseModel flatServiceQuestionUserWiseModel;
		FlatServiceQuestionModel flatQuestions;
		query = new Query(Criteria.where("communityId"). is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage()))
				.addCriteria(Criteria.where("serviceId").is(twilioRequest.getServiceId()));
		flatQuestions = mongoTemplate.findOne(query, FlatServiceQuestionModel.class);
		List<FlatServiceQuestions> commingServiceQuestion = flatQuestions
				.getServiceQuestions();
		String serviceString = commingServiceQuestion.get(0).getQuestionName();
		AtomicLong ordinal = new AtomicLong(1);
		for (Map.Entry<String, String> entry : commingServiceQuestion.get(0).getOptionMap().entrySet()) {

			serviceString = serviceString != null
					? serviceString + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
					: ordinal.getAndIncrement() + " " + entry.getValue();
		}
//						twilioRequest.setBody(commingRegistrationQuestion.get(0).getQuestionName() + " \n"
//								+ commingRegistrationQuestion.get(0).getOptionMap());
		twilioRequest.setBody(serviceString);

		FlatServiceQuestionModel userWise = new FlatServiceQuestionModel();
		userWise.setLanguageId(twilioRequest.getLanguage());
		userWise.setCommunityId(twilioRequest.getCommunityId());
		userWise.setServiceQuestions(commingServiceQuestion);
		userWise.setSocialUID(twilioRequest.getFrom());
		userWise.setServiceId(flatQuestions.getServiceId());
		userWise.setServiceName(flatQuestions.getServiceName());
		userWise.setUserId(twilioRequest.getUserId());
		
		//New Entry
		List<FlatServiceQuestions> blankListFirstEntry =new LinkedList<>();
		flatServiceQuestionUserWiseModel = new FlatServiceQuestionUserWiseModel();
		flatServiceQuestionUserWiseModel.setCommunityId(twilioRequest.getCommunityId());
		flatServiceQuestionUserWiseModel.setLanguageId(twilioRequest.getLanguage());
		flatServiceQuestionUserWiseModel.setServiceQuestions(blankListFirstEntry);
		flatServiceQuestionUserWiseModel.setSocialUID(twilioRequest.getFrom());
		flatServiceQuestionUserWiseModel.setServiceId(flatQuestions.getServiceId());
		flatServiceQuestionUserWiseModel.setServiceName(flatQuestions.getServiceName());
		flatServiceQuestionUserWiseModel.setUserId(twilioRequest.getUserId());
		
		mongoTemplate.save(flatServiceQuestionUserWiseModel);
		mongoTemplate.save(userWise);
		responseDTO.setData(twilioRequest);
		responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
		httpStatusCode = HttpStatus.OK.value();
		
	}

	
	
	//Below for Survey
	@PostMapping("/bot/makeSurveyFlatStructure")
	public ResponseDTO<String> makeSurveyFlatStructure(HttpServletRequest request,
			@RequestBody NextQuestionRequest  nextQuestionRequest) throws Exception {
		ResponseDTO<String> response = new ResponseDTO<>();
		if(nextQuestionRequest.getCommunityId()!=null)
		{
			
			Query query = new Query(Criteria.where("communityId").is(nextQuestionRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()));
            query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
            List<SurveySection> masterSurvey = mongoTemplate.find(query,SurveySection.class);
            
            for(SurveySection survey:masterSurvey)
            {
            	FlatSurveyQuestionModel flatQuestions = new FlatSurveyQuestionModel();
            	query = new Query(Criteria.where("communityId").is(nextQuestionRequest.getCommunityId()))
    					.addCriteria(Criteria.where("surveyId").is(survey.getSurveyId()))
    					.addCriteria(Criteria.where("sectionId").is(survey.getSectionId()))
    					.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()));
                query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
    			flatQuestions = mongoTemplate.findOne(query,FlatSurveyQuestionModel.class);
    			if(flatQuestions==null)
    			{
    				flatQuestions = new FlatSurveyQuestionModel();
    			}
    	//Survey is based on Section 
                
            	List<SurveySectionQuestions> surveyQuestionQuestion = mongoTemplate.find(query,SurveySectionQuestions.class);
    			if(surveyQuestionQuestion==null || surveyQuestionQuestion.isEmpty())
    			{
    				throw new Exception("Survey questions Not Found for {}");
    			}
    			List<FlatSurveyQuestions> surveyInfoList = new LinkedList<>();
    			for(SurveySectionQuestions parentQuestions:surveyQuestionQuestion)
    			{
    				FlatSurveyQuestions surveyInfo = new FlatSurveyQuestions();
    				surveyInfo.setQuestionId((int)(long)parentQuestions.getSurveySectionQuestionId());
    				surveyInfo.setQuestionName(parentQuestions.getQuestion());
    				surveyInfo.setOptionMap(parentQuestions.getOptionMap());
    				surveyInfo.setParentId(0L);
    				surveyInfo.setTitle(parentQuestions.getTitle());
    				surveyInfo.setDescription(parentQuestions.getDescription());
    				surveyInfo.setQuestionHeirarchy(null);
    				surveyInfoList.add(surveyInfo);
    				dependentSurveyQuestions(nextQuestionRequest, surveyInfoList, parentQuestions);
    			//	dependentQuestions(nextQuestionRequest, registrationInfoList, parentQuestions);
    				   				
    			}
    			flatQuestions.setCommunityId(nextQuestionRequest.getCommunityId());
				flatQuestions.setLanguageId(nextQuestionRequest.getLanguageId());
				flatQuestions.setSurveyQuestions(surveyInfoList);
				flatQuestions.setSurveyId(survey.getSurveyId());
				flatQuestions.setSectionId(survey.getSectionId());
				flatQuestions.setSurveyName(survey.getName());
    			mongoTemplate.save(flatQuestions);
    			response.setData("SucessFullySaved");
    			response.setMessage("SucessFullySaved");
            }
			
			
		}
		return response;
		
	}

	private void dependentSurveyQuestions(NextQuestionRequest nextQuestionRequest,
			List<FlatSurveyQuestions> surveyInfoList, SurveySectionQuestions parentQuestions) {

		Query query;
		FlatSurveyQuestions flatSurveyQuestions;
		query = new Query(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()))
				.addCriteria(Criteria.where("questionId").is((int)(long)parentQuestions.getSurveySectionQuestionId()))
				.addCriteria(new Criteria().orOperator(Criteria.where("dependentSubQuestionId").is(null),
                        Criteria.where("dependentSubQuestionId").is(0)));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		List<SurveyDependentQuestions> dependentQuestionList = mongoTemplate.find(query,SurveyDependentQuestions.class);
		for(SurveyDependentQuestions dependentQuestion :dependentQuestionList)
		{
		String questionHeirarchy = dependentQuestion.getQuestionId().toString();
		flatSurveyQuestions = new FlatSurveyQuestions();
		flatSurveyQuestions.setQuestionId((int)(long)dependentQuestion.getId());
		flatSurveyQuestions.setQuestionName(dependentQuestion.getQuestion());
		flatSurveyQuestions.setOptionMap(dependentQuestion.getOptionMap());
		flatSurveyQuestions.setParentId(dependentQuestion.getQuestionId());
		flatSurveyQuestions.setTitle(dependentQuestion.getTitle());
		flatSurveyQuestions.setQuestionHeirarchy(dependentQuestion.getQuestionId().toString());
		flatSurveyQuestions.setSelectedOption(dependentQuestion.getSelectedOption());
		flatSurveyQuestions.setQuestionType(dependentQuestion.getType());
		surveyInfoList.add(flatSurveyQuestions);
		dependentSurveyQuestion(nextQuestionRequest, surveyInfoList, dependentQuestion,
				questionHeirarchy);
		}
	
	}

	private void dependentSurveyQuestion(NextQuestionRequest nextQuestionRequest,
			List<FlatSurveyQuestions> surveyInfoList, SurveyDependentQuestions dependentQuestion,
			String questionHeirarchy) {
		try {
		Query query;
		FlatSurveyQuestions surveyQuestion;
		List<SurveyDependentQuestions> dependentQuestionList;
		
		query = new Query(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("questionId").is(dependentQuestion.getQuestionId()))
				.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()))
				.addCriteria(Criteria.where("dependentSubQuestionId").is((int)(long)dependentQuestion.getSubQuestionId()));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		dependentQuestionList = mongoTemplate.find(query,SurveyDependentQuestions.class);
		for(SurveyDependentQuestions interDependentdependentQuestion :dependentQuestionList)
		{
		String dependentQuestionHeirarchy = questionHeirarchy+"_"+dependentQuestion.getId().toString();
		surveyQuestion = new FlatSurveyQuestions();
		surveyQuestion.setQuestionId((int)(long)interDependentdependentQuestion.getId());
		surveyQuestion.setQuestionName(interDependentdependentQuestion.getQuestion());
		surveyQuestion.setOptionMap(interDependentdependentQuestion.getOptionMap());
		surveyQuestion.setParentId(dependentQuestion.getId());
		surveyQuestion.setQuestionHeirarchy(dependentQuestionHeirarchy);
		surveyQuestion.setTitle(interDependentdependentQuestion.getTitle());
		
		surveyQuestion.setSelectedOption(interDependentdependentQuestion.getSelectedOption());
		surveyQuestion.setQuestionType(interDependentdependentQuestion.getType());
		surveyInfoList.add(surveyQuestion);
		try {
			nthSurveyDependentQuestions(nextQuestionRequest, surveyInfoList, interDependentdependentQuestion,dependentQuestionHeirarchy);
		}
		catch(Exception ex)
		{
			logger.error("Exception for : {}",dependentQuestion.getId());
		}
		}}
		catch(Exception ex)
		{
			logger.error("Exception for : {}",dependentQuestion.getId());
		}
	
	
	}

	private void nthSurveyDependentQuestions(NextQuestionRequest nextQuestionRequest,
			List<FlatSurveyQuestions> surveyInfoList, SurveyDependentQuestions interDependentdependentQuestion,
			String questionHeirarchy2) {
		

		
		Query query;
		FlatSurveyQuestions flatSurveyQuestion;
		query = new Query(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(nextQuestionRequest.getLanguageId()))
				.addCriteria(Criteria.where("questionId").is((int)(long)interDependentdependentQuestion.getQuestionId()))
				.addCriteria(Criteria.where("dependentSubQuestionId").is(interDependentdependentQuestion.getSubQuestionId()));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		List<SurveyDependentQuestions> dependentQuestionList = mongoTemplate.find(query,SurveyDependentQuestions.class);
		for(SurveyDependentQuestions dependentQuestion :dependentQuestionList)
		{
		String questionHeirarchy = questionHeirarchy2+"_"+dependentQuestion.getId().toString();
		flatSurveyQuestion = new FlatSurveyQuestions();
		flatSurveyQuestion.setQuestionId((int)(long)dependentQuestion.getSubQuestionId());
		flatSurveyQuestion.setQuestionName(dependentQuestion.getQuestion());
		flatSurveyQuestion.setOptionMap(dependentQuestion.getOptionMap());
		flatSurveyQuestion.setParentId(interDependentdependentQuestion.getId());
		flatSurveyQuestion.setQuestionHeirarchy(questionHeirarchy);
		flatSurveyQuestion.setSelectedOption(dependentQuestion.getSelectedOption());
		flatSurveyQuestion.setQuestionType(dependentQuestion.getType());
		surveyInfoList.add(flatSurveyQuestion);
		nthSurveyDependentQuestions(nextQuestionRequest, surveyInfoList, dependentQuestion,questionHeirarchy);
		}
	
	
	}

	
	
	@PostMapping("/bot/takeASurveyQuestions")
	public ResponseDTO<TwilioRequestResponse> takeASurveyQuestions(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		int httpStatusCode;
		ResponseDTO<TwilioRequestResponse> responseDTO = new ResponseDTO<TwilioRequestResponse>();
		if (Objects.nonNull(twilioRequest)) {

			String phoneNumber = twilioRequest.getFrom();
			logger.info("CommunityId: " + twilioRequest.getCommunityId() + " FromNumber: " + twilioRequest.getFrom()
					+ " Request Channel:" + twilioRequest.getChannel() + "body: " + twilioRequest.getBody()
					+ "languageId :" + twilioRequest.getLanguage());

			twilioRequest.setChannel("BOT");


			Query query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()));
			query.with(Sort.by(Sort.Direction.DESC, "lastModifiedDate"));
			
			if(twilioRequest.getBody()==null)
			{
				query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
						.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()))
						.addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage()));
				mongoTemplate.remove(query, FlatSurveyQuestionUserWiseModel.class);
				mongoTemplate.remove(query,FlatSurveyQuestionModel.class);
				firstSurveyQuestion(twilioRequest,responseDTO);
				return responseDTO;
			}
			else {
				User user = mongoTemplate.findOne(query,User.class);
				twilioRequest.setUserId(null!= user ? user.getId():null);
				return askSurveyQuestions(twilioRequest, responseDTO,user);
			}
		} else { 
			httpStatusCode = HttpStatus.BAD_REQUEST.value();
			responseDTO.setMessage(ErrorMessages.BAD_REQUEST);
		}
		response.setStatus(httpStatusCode);
		return responseDTO;
	}

	private ResponseDTO<TwilioRequestResponse> askSurveyQuestions(TwilioRequestResponse twilioRequest,
			ResponseDTO<TwilioRequestResponse> responseDTO, User user) {
		int httpStatusCode;
		Query query;
		query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("socialUID").is(twilioRequest.getFrom()))
				.addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage()));
		FlatSurveyQuestionUserWiseModel flatSurveyQuestionUserWiseModel = mongoTemplate
				.findOne(query, FlatSurveyQuestionUserWiseModel.class);
		FlatSurveyQuestionModel flatSurveyQuestions = mongoTemplate.findOne(query,
				FlatSurveyQuestionModel.class);
		if (flatSurveyQuestionUserWiseModel != null && flatSurveyQuestions.getSurveyQuestions().isEmpty()) {
			
				twilioRequest.setBody("Your Case has been Captured");
				responseDTO.setData(twilioRequest);
				responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
				httpStatusCode = HttpStatus.OK.value();

		} else {
			
			if (flatSurveyQuestions != null && flatSurveyQuestions.getSurveyQuestions() != null
					&& !flatSurveyQuestions.getSurveyQuestions().isEmpty()) {

				List<FlatSurveyQuestions> upcommingSurveyQuestion = flatSurveyQuestions
						.getSurveyQuestions();

				Integer questionSelect = upcommingSurveyQuestion.get(0).getQuestionId();
				List<FlatSurveyQuestions> updatedUpcommingQuestions = new LinkedList<>();
				List<FlatSurveyQuestions> answeredList =flatSurveyQuestionUserWiseModel.getSurveyQuestions();
				JSONArray value  = new JSONArray(); 
				value.add("option_"+twilioRequest.getBody());
				upcommingSurveyQuestion.get(0).setValue(value);	
				answeredList.add(upcommingSurveyQuestion.get(0));
				
				flatSurveyQuestionUserWiseModel.setCommunityId(twilioRequest.getCommunityId());
				flatSurveyQuestionUserWiseModel.setLanguageId(twilioRequest.getLanguage());
				flatSurveyQuestionUserWiseModel.setSurveyQuestions(answeredList);
				flatSurveyQuestionUserWiseModel.setSocialUID(twilioRequest.getFrom());
				flatSurveyQuestionUserWiseModel.setUserId(twilioRequest.getUserId());
				
				mongoTemplate.save(flatSurveyQuestionUserWiseModel);
				upcommingSurveyQuestion.remove(0);
				
				List<Integer> removedId = new ArrayList<>();
				for (FlatSurveyQuestions questionswithDependent : upcommingSurveyQuestion) {
					if (questionswithDependent.getParentId().equals((long) (int) questionSelect)
							&& !questionswithDependent.getSelectedOption().isEmpty()) {
						if (questionswithDependent.getSelectedOption().toString()
								.contains(twilioRequest.getBody())) {
							updatedUpcommingQuestions.add(questionswithDependent);
						} else {
							removedId.add(questionswithDependent.getQuestionId());
						}
					} else {
						updatedUpcommingQuestions.add(questionswithDependent);
					}
				}

				List<FlatSurveyQuestions> tempListnextQuestionAsked = new LinkedList<>();
				tempListnextQuestionAsked.addAll(updatedUpcommingQuestions);
				if (removedId != null && !removedId.isEmpty()) {
					for (FlatSurveyQuestions questionswithDependent : tempListnextQuestionAsked) {
						for (Integer removedQuestionId : removedId) {
							if (questionswithDependent.getQuestionHeirarchy() != null && questionswithDependent
									.getQuestionHeirarchy().contains(removedQuestionId.toString())) {
								updatedUpcommingQuestions.remove(questionswithDependent);
							}
						}

					}
				}

				if (!updatedUpcommingQuestions.isEmpty()) {
					
					String surveyString = updatedUpcommingQuestions.get(0).getQuestionName();
					AtomicLong ordinal = new AtomicLong(1);
					for (Map.Entry<String, String> entry : updatedUpcommingQuestions.get(0).getOptionMap().entrySet()) {

						surveyString = surveyString != null
								? surveyString + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
								: ordinal.getAndIncrement() + " " + entry.getValue();
					}
//							twilioRequest.setBody(updatedUpcommingQuestions.get(0).getQuestionName() + " \n"
//									+ updatedUpcommingQuestions.get(0).getOptionMap());
					twilioRequest.setBody(surveyString);
					flatSurveyQuestions.setSurveyQuestions(updatedUpcommingQuestions);
					mongoTemplate.save(flatSurveyQuestions);
					responseDTO.setData(twilioRequest);
					responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
					httpStatusCode = HttpStatus.OK.value();
					
				} else {
					
					// Code to Move Flat to Dependent - @Async 
					CaseSetSurvey casesetSurvey = new CaseSetSurvey();
					casesetSurvey.setId(SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME));
					mongoTemplate.save(casesetSurvey);
					//To be added in Async
					flatToDependentSurveyStructure(flatSurveyQuestionUserWiseModel,twilioRequest,casesetSurvey);
					twilioRequest.setBody("Thank you for completing our survey : "+ casesetSurvey.getId());
					mongoTemplate.remove(flatSurveyQuestions);
					responseDTO.setData(twilioRequest);
					responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
					httpStatusCode = HttpStatus.OK.value();
					
				}

			} else {
				firstSurveyQuestion(twilioRequest, responseDTO);
				

			}
		}
		return responseDTO;
	}

	private void flatToDependentSurveyStructure(FlatSurveyQuestionUserWiseModel flatSurveyQuestionUserWiseModel,
			TwilioRequestResponse twilioRequest, CaseSetSurvey casesetSurvey) {
		
		

		
		
		casesetSurvey.setCommunityId(flatSurveyQuestionUserWiseModel.getCommunityId());
		casesetSurvey.setIsActive(true);
		casesetSurvey.setSocialUID(flatSurveyQuestionUserWiseModel.getSocialUID());
		casesetSurvey.setUserId(flatSurveyQuestionUserWiseModel.getUserId());
		casesetSurvey.setIsAboutToFinish(true);
		casesetSurvey.setSurveyId(flatSurveyQuestionUserWiseModel.getSurveyId());
		casesetSurvey.setSurveyName(flatSurveyQuestionUserWiseModel.getSurveyName());
		casesetSurvey.setSectionId(flatSurveyQuestionUserWiseModel.getSectionId());	
		LinkedList<QuestionResponse> questionResponseList = new LinkedList<>();
		List<QuestionResponse> dependentQuestionResponseList = new LinkedList<>();
		for(FlatSurveyQuestions savedSurveyQuestion :flatSurveyQuestionUserWiseModel.getSurveyQuestions())
		{
			try {
			if(savedSurveyQuestion.getParentId()==0)
			{
			QuestionResponse questionResponse = new QuestionResponse();
			questionResponse.setId((long)(int)savedSurveyQuestion.getQuestionId());
			questionResponse.setTitle(savedSurveyQuestion.getTitle());
			questionResponse.setDescription(savedSurveyQuestion.getDescription());
			questionResponse.setQuestion(savedSurveyQuestion.getQuestionName());
			questionResponse.setType(savedSurveyQuestion.getQuestionType());
			questionResponse.setOptionMap(savedSurveyQuestion.getOptionMap());
			com.dure.imonitor.cases.pojo.Response response = new com.dure.imonitor.cases.pojo.Response();
			response.setValue(savedSurveyQuestion.getValue());
			questionResponse.setResponse(response);
			questionResponseList.add(questionResponse);
			}
			else
			{
				
				for(QuestionResponse getDependent:questionResponseList)
				{
					if(savedSurveyQuestion.getParentId()==(int)(long)getDependent.getId())
					{
						dependentQuestionResponseList = new LinkedList<>();
						QuestionResponse questionResponse = new QuestionResponse();
						questionResponse.setId((long)(int)savedSurveyQuestion.getQuestionId());
						questionResponse.setTitle(savedSurveyQuestion.getTitle());
						questionResponse.setDescription(savedSurveyQuestion.getDescription());
						questionResponse.setQuestion(savedSurveyQuestion.getQuestionName());
						questionResponse.setType(savedSurveyQuestion.getQuestionType());
						questionResponse.setOptionMap(savedSurveyQuestion.getOptionMap());
						com.dure.imonitor.cases.pojo.Response response = new com.dure.imonitor.cases.pojo.Response();
						response.setValue(savedSurveyQuestion.getValue());
						questionResponse.setResponse(response);
						getDependent.setDependentQuestionFlag(true);
						if(getDependent.getDependentQuestionResponse()!=null)
						{
							getDependent.getDependentQuestionResponse().add(questionResponse);
							continue;
						}
						else
						{
							dependentQuestionResponseList.add(questionResponse);
							getDependent.setDependentQuestionResponse(dependentQuestionResponseList);
							continue;
						}
						}
					else
					{
						if(null!=getDependent.getDependentQuestionResponse())
						{
						dependentSurveyLevelQuestion(savedSurveyQuestion, getDependent);
						
					}
						
					}
				}
				
			}
		}catch(Exception ex)
		{
			logger.error("Exception for {} ",savedSurveyQuestion.getQuestionId());
		}
		}
		logger.info("Question Response {}", questionResponseList);
		casesetSurvey.setQuestionResponse(questionResponseList);
		mongoTemplate.save(casesetSurvey);
		//Code to Add in AggregatedData
		Query query = new Query(Criteria.where("communityId").is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("userId").is(twilioRequest.getUserId()))
				.addCriteria(Criteria.where("isActive").is(true));
		UserAggregatedData userAggregatedData = mongoTemplate.findOne(query,UserAggregatedData.class);
		List<SurveyQuestions> surveyQuestionsList = new LinkedList<>();
		for(FlatSurveyQuestions questionsAnswered: flatSurveyQuestionUserWiseModel.getSurveyQuestions())
		{
			SurveyQuestions questions= new SurveyQuestions();
			questions.setQuestionId((long)(int)questionsAnswered.getQuestionId());
			questions.setQuestionName(questionsAnswered.getQuestionName());
			questions.setOptionMap(questionsAnswered.getOptionMap());
			questions.setResponse(questionsAnswered.getValue());
			surveyQuestionsList.add(questions);
		}
		
		SurveyAggregatedData surveyAggregatedData = new SurveyAggregatedData(SequenceGenerator.generateSequence(SurveyAggregatedData.SEQUENCE_NAME),twilioRequest.getCommunityId(),casesetSurvey.getId(),casesetSurvey.getSurveyId(),casesetSurvey.getSectionId() != null ? casesetSurvey.getSectionId() : null ,userAggregatedData, surveyQuestionsList,
				casesetSurvey.getCommunicationDetails() != null && casesetSurvey.getCommunicationDetails().getChannel() != null ? casesetSurvey.getCommunicationDetails().getChannel():"Mobile App",Boolean.TRUE,casesetSurvey.getCreatedDate(), casesetSurvey.getLastModifiedDate(),casesetSurvey.getLocationDetails() != null ? casesetSurvey.getLocationDetails() : null ,new Date(),new Date(),casesetSurvey.getHealthWorkerId() != null ?casesetSurvey.getHealthWorkerId():null,casesetSurvey.getSurveyStatus());
		
		
		mongoTemplate.save(surveyAggregatedData);
		mongoTemplate.remove(flatSurveyQuestionUserWiseModel);
	
	}

	private void dependentSurveyLevelQuestion(FlatSurveyQuestions savedSurveyQuestion, QuestionResponse getDependent) {
		

		
		

		List<QuestionResponse> dependentQuestionInfo;
		for(QuestionResponse getDependentLevel:getDependent.getDependentQuestionResponse())
		{
			if(savedSurveyQuestion.getParentId()==(int)(long)getDependentLevel.getId())
			{
				dependentQuestionInfo = new LinkedList<>();
				QuestionResponse questionResponse = new QuestionResponse();
				questionResponse.setId((long)(int)savedSurveyQuestion.getQuestionId());
				questionResponse.setTitle(savedSurveyQuestion.getTitle());
				questionResponse.setDescription(savedSurveyQuestion.getDescription());
				questionResponse.setQuestion(savedSurveyQuestion.getQuestionName());
				questionResponse.setType(savedSurveyQuestion.getQuestionType());
				questionResponse.setOptionMap(savedSurveyQuestion.getOptionMap());
				com.dure.imonitor.cases.pojo.Response response = new com.dure.imonitor.cases.pojo.Response();
				response.setValue(savedSurveyQuestion.getValue());
				questionResponse.setResponse(response);
				getDependentLevel.setDependentQuestionFlag(true);
				if(getDependentLevel.getDependentQuestionResponse()!=null)
				{
					getDependentLevel.getDependentQuestionResponse().add(questionResponse);
					continue;
				}
				else
				{
					dependentQuestionInfo.add(questionResponse);
					getDependentLevel.setDependentQuestionResponse(dependentQuestionInfo);
					continue;
				}
				}
			else
			{
				if(getDependentLevel !=null && null!=getDependentLevel.getDependentQuestionResponse())
				{
					dependentSurveyLevelQuestion(savedSurveyQuestion,getDependentLevel);
				}
			}
		}
	
	
	}

	private void firstSurveyQuestion(TwilioRequestResponse twilioRequest,
			ResponseDTO<TwilioRequestResponse> responseDTO) {
		
		
		

		int httpStatusCode;
		Query query;
		FlatSurveyQuestionUserWiseModel flatServiceQuestionUserWiseModel;
		FlatSurveyQuestionModel flatQuestions;
		query = new Query(Criteria.where("communityId"). is(twilioRequest.getCommunityId()))
				.addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage()))
				.addCriteria(Criteria.where("surveyId").is(twilioRequest.getCaseSurveyId()));
		flatQuestions = mongoTemplate.findOne(query, FlatSurveyQuestionModel.class);
		List<FlatSurveyQuestions> commingServiceQuestion = flatQuestions
				.getSurveyQuestions();
		String serviceString = commingServiceQuestion.get(0).getQuestionName();
		AtomicLong ordinal = new AtomicLong(1);
		for (Map.Entry<String, String> entry : commingServiceQuestion.get(0).getOptionMap().entrySet()) {

			serviceString = serviceString != null
					? serviceString + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
					: ordinal.getAndIncrement() + " " + entry.getValue();
		}
//						twilioRequest.setBody(commingRegistrationQuestion.get(0).getQuestionName() + " \n"
//								+ commingRegistrationQuestion.get(0).getOptionMap());
		twilioRequest.setBody(serviceString);

		FlatSurveyQuestionModel userWise = new FlatSurveyQuestionModel();
		userWise.setLanguageId(twilioRequest.getLanguage());
		userWise.setCommunityId(twilioRequest.getCommunityId());
		userWise.setSurveyQuestions(commingServiceQuestion);
		userWise.setSocialUID(twilioRequest.getFrom());
		userWise.setSurveyId(flatQuestions.getSurveyId());
		userWise.setSurveyName(flatQuestions.getSurveyName());
		userWise.setUserId(twilioRequest.getUserId());
		userWise.setSectionId(flatQuestions.getSectionId());
		//New Entry
		List<FlatSurveyQuestions> blankListFirstEntry =new LinkedList<>();
		flatServiceQuestionUserWiseModel = new FlatSurveyQuestionUserWiseModel();
		flatServiceQuestionUserWiseModel.setCommunityId(twilioRequest.getCommunityId());
		flatServiceQuestionUserWiseModel.setLanguageId(twilioRequest.getLanguage());
		flatServiceQuestionUserWiseModel.setSurveyQuestions(blankListFirstEntry);
		flatServiceQuestionUserWiseModel.setSocialUID(twilioRequest.getFrom());
		flatServiceQuestionUserWiseModel.setSurveyId(flatQuestions.getSurveyId());
		flatServiceQuestionUserWiseModel.setSectionId(flatQuestions.getSectionId());
		flatServiceQuestionUserWiseModel.setSurveyName(flatQuestions.getSurveyName());
		flatServiceQuestionUserWiseModel.setUserId(twilioRequest.getUserId());
		
		mongoTemplate.save(flatServiceQuestionUserWiseModel);
		mongoTemplate.save(userWise);
		responseDTO.setData(twilioRequest);
		responseDTO.setMessage(DashboardMessages.MSG_CHANNEL_NOTIFICATION);
		httpStatusCode = HttpStatus.OK.value();
		
	
	}

		
}