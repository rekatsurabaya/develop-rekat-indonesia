package com.dure.imonitor.twilio.survey.controllers;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.pojo.VASConfigDetails;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.twilio.survey.models.IVRCallRequestResponse;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.twilio.survey.models.TwilioSelectOption;
import com.dure.imonitor.twilio.survey.services.TwilioSurveyService;
import com.dure.imonitor.twilio.survey.util.QuestionResponseTwiMLUtil;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.service.UserService;
import com.twilio.Twilio;
import com.twilio.http.HttpMethod;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.rest.api.v2010.account.Message;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RestController
public class TwilioSurveyController {

	@Autowired
	private CaseSetSurveyService caseSetSurveyService;

	@Autowired
	private SurveyService service;

	@Value("${server.servlet.contextPath}")
	String contextPath;

	@Value("${twilio.sid}")
	String twilioSid;
	@Value("${twilio.pwd}")
	String twilioPwd;
	@Value("${twilio.phonenumber}")
	String twilioPhoneNumber;
	@Value("${twilio.whasappnumber}")
	String twilioWhatsappNumber;

	@Autowired
	private UserService userService;

	@Autowired
	private CommunityService communityService;

	@Autowired
	private TwilioSurveyService twilioService;

	/**
	 * Calls endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. Otherwise it plays a message and hang up
	 * the call if there is no survey available.
	 */
	@PostMapping("/v1.0/braodcastCallSurvey")
	public void callSurvey(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		ResponseDTO<IVRCallRequestResponse> responseDTO = new ResponseDTO<IVRCallRequestResponse>();
		responseDTO.setMessage("Please add IVR configuration and phone number");

		Twilio.init(twilioSid, twilioPwd);

		CommunityChannelLinking channelLinking = communityService
				.getCommunityChannelLinking(twilioRequest.getCommunityId());
		if (channelLinking == null)
			channelLinking = new CommunityChannelLinking();
		List<VASConfigDetails> vasConfigDetails = channelLinking.getVASConfigDetails();
		if (vasConfigDetails == null || vasConfigDetails.size() == 0) {
			vasConfigDetails = new ArrayList<VASConfigDetails>();
			VASConfigDetails vasConfigDetail = new VASConfigDetails();
			vasConfigDetail.setIvrAccountSid(twilioSid);
			vasConfigDetail.setIvrAuthToken(twilioPwd);
			vasConfigDetail.setIvrFromNumber(twilioPhoneNumber);
			vasConfigDetails.add(vasConfigDetail);
		}

		vasConfigDetails.forEach(vasConfigDetail -> {
			if (vasConfigDetail.getIvrAccountSid() != null && vasConfigDetail.getIvrAuthToken() != null) {

				Twilio.init(vasConfigDetail.getIvrAccountSid(), vasConfigDetail.getIvrAuthToken());
				if (vasConfigDetail.getIvrFromNumber() != null) {

					twilioRequest.getPhoneNumbers().forEach(phoneNumber -> {
						responseDTO.setMessage("Success");
						Call.creator(new com.twilio.type.PhoneNumber(phoneNumber),
								new com.twilio.type.PhoneNumber(vasConfigDetail.getIvrFromNumber()),
								URI.create(request.getScheme()
										+ "://" + request.getServerName() + ":" + request.getServerPort()
										+ request.getContextPath() + "/survey/ivrSurvey?from=" + phoneNumber))
								.setMethod(HttpMethod.POST)
								.setStatusCallback(URI.create(request.getScheme() + "://" + request.getServerName()
										+ ":" + request.getServerPort() + request.getContextPath()
										+ "/survey/ivrSurvey?from=" + phoneNumber))
								.setStatusCallbackMethod(HttpMethod.POST).create();

						/*
						 * Call.creator(new com.twilio.type.PhoneNumber(phoneNumber), new
						 * com.twilio.type.PhoneNumber(vasConfigDetail.getIvrFromNumber()), URI.create(
						 * "http://00cc419a46c0.ngrok.io/nextgendevservice/survey/ivrSurvey?surveyFrom="
						 * + twilioRequest.getSurveyFrom() + "&from=" + URLEncoder.encode(phoneNumber,
						 * StandardCharsets.UTF_8))) .setStatusCallbackMethod(HttpMethod.POST).create();
						 */ });
				}
			}
		});
		// Create inactive surveys
		List<CaseSetSurvey> surveys = new ArrayList<CaseSetSurvey>();
		twilioRequest.getPhoneNumbers().forEach(phoneNumber -> {
			List<CaseSetSurvey> lastServiceOptional = caseSetSurveyService.getCaseSetSurveyByFromNumber(phoneNumber,
					"IVR", "INCOMPLETE");
			twilioRequest.setFrom(phoneNumber);
			CaseSetSurvey lastSurvey = lastServiceOptional.size() > 0 ? lastServiceOptional.get(0) : null;
			twilioRequest.setSurveyType("IVR");
			if (lastSurvey == null) {
				lastSurvey = insertSurveyIntoDbTest(twilioRequest,
						lastSurvey != null ? lastSurvey : (CaseSetSurvey) new CaseSetSurvey());
			}
			lastSurvey.setFromNumber(phoneNumber);
			lastSurvey.setServiceType("IVR");
			surveys.add(lastSurvey);
		});
		// Save all to database
		caseSetSurveyService.SaveAll(surveys);

	}

	@PostMapping("/v1.0/braodcastWhatsAppSurvey")
	public void whatsAppMalawiSurvey(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		ResponseDTO<IVRCallRequestResponse> responseDTO = new ResponseDTO<IVRCallRequestResponse>();
		responseDTO.setMessage("Please add IVR configuration and phone number");

		CommunityChannelLinking channelLinking = communityService
				.getCommunityChannelLinking(twilioRequest.getCommunityId());
		if (channelLinking == null)
			channelLinking = new CommunityChannelLinking();
		List<VASConfigDetails> vasConfigDetails = channelLinking.getVASConfigDetails();
		if (vasConfigDetails == null || vasConfigDetails.size() == 0) {
			vasConfigDetails = new ArrayList<VASConfigDetails>();
			VASConfigDetails vasConfigDetail = new VASConfigDetails();
			vasConfigDetail.setIvrAccountSid(twilioSid);
			vasConfigDetail.setIvrAuthToken(twilioPwd);
			vasConfigDetail.setIvrFromNumber(twilioWhatsappNumber);
			vasConfigDetails.add(vasConfigDetail);
		}
		vasConfigDetails.forEach(vasConfigDetail -> {
			if (vasConfigDetail.getIvrAccountSid() != null && vasConfigDetail.getIvrAuthToken() != null) {

				Twilio.init(vasConfigDetail.getIvrAccountSid(), vasConfigDetail.getIvrAuthToken());
				if (vasConfigDetail.getIvrFromNumber() != null) {

					twilioRequest.getPhoneNumbers().forEach(phoneNumber -> {
						responseDTO.setMessage("Success");
						Message message = Message.creator(new com.twilio.type.PhoneNumber("whatsapp:" + phoneNumber),
								new com.twilio.type.PhoneNumber(vasConfigDetail.getIvrFromNumber()),
								"Thank you for your trust in completing the first survey. We would be grateful if you could spare 5 mins or less to answer a short survey. By answering you may be eligible for a prize. Press 1 to continue.")
								.create();
					});
				}
			}
		});
		// Create inactive surveys
		List<CaseSetSurvey> surveys = new ArrayList<CaseSetSurvey>();
		twilioRequest.getPhoneNumbers().forEach(phoneNumber -> {
			List<CaseSetSurvey> lastServiceOptional = caseSetSurveyService
					.getCaseSetSurveyByFromNumber("whatsapp:" + phoneNumber, "WHATSAPP", "INCOMPLETE");
			CaseSetSurvey lastSurvey = lastServiceOptional.size() > 0 ? lastServiceOptional.get(0) : null;
			twilioRequest.setSurveyType("WHATSAPP");
			twilioRequest.setFrom("whatsapp:" + phoneNumber);
			if (lastSurvey == null) {
				lastSurvey = insertSurveyIntoDbTest(twilioRequest,
						lastSurvey != null ? lastSurvey : (CaseSetSurvey) new CaseSetSurvey());
			}
			lastSurvey.setFromNumber("whatsapp:" + phoneNumber);
			lastSurvey.setServiceType("WHATSAPP");
			surveys.add(lastSurvey);
		});
		// Save all to database
		caseSetSurveyService.SaveAll(surveys);
	}

	@PostMapping("/v1.0/aboutToCompleteSurvey")
	public void aboutToCompleteSurvey(HttpServletRequest request, HttpServletResponse response,
			TwilioRequestResponse twilioRequest) throws Exception {
		ResponseDTO<IVRCallRequestResponse> responseDTO = new ResponseDTO<IVRCallRequestResponse>();
		responseDTO.setMessage("Please add IVR configuration and phone number");

		CommunityChannelLinking channelLinking = communityService
				.getCommunityChannelLinking(twilioRequest.getCommunityId());
		if (channelLinking == null)
			channelLinking = new CommunityChannelLinking();
		List<VASConfigDetails> vasConfigDetails = channelLinking.getVASConfigDetails();
		if (vasConfigDetails == null || vasConfigDetails.size() == 0) {
			vasConfigDetails = new ArrayList<VASConfigDetails>();
			VASConfigDetails vasConfigDetail = new VASConfigDetails();
			vasConfigDetail.setIvrAccountSid(twilioSid);
			vasConfigDetail.setIvrAuthToken(twilioPwd);
			vasConfigDetail.setIvrFromNumber(twilioWhatsappNumber);
			vasConfigDetails.add(vasConfigDetail);
		}
		vasConfigDetails.forEach(vasConfigDetail -> {
			if (vasConfigDetail.getIvrAccountSid() != null && vasConfigDetail.getIvrAuthToken() != null) {

				Twilio.init(vasConfigDetail.getIvrAccountSid(), vasConfigDetail.getIvrAuthToken());
				responseDTO.setMessage("Success");
				Message message = Message.creator(new com.twilio.type.PhoneNumber(twilioRequest.getFrom()),
						new com.twilio.type.PhoneNumber(vasConfigDetail.getIvrFromNumber()),
						"Chonde sindikizani batani lirironse kuti mupitirire").create();

			}
		});

	}

	/**
	 * SMS endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. As SMS is just a message instead of a long
	 * running call, we store state by mapping a Twilio's Cookie to a Session
	 */
	@RequestMapping(value = "/survey/whatsApp", method = { RequestMethod.GET, RequestMethod.POST })
	public void whatsApp(HttpServletRequest request, HttpServletResponse response, TwilioRequestResponse twilioRequest)
			throws Exception {

		String phoneNumber = twilioRequest.getFrom();
		
		System.out.println("Method 3");	
		List<CaseSetSurvey> lastSurveyOptional = caseSetSurveyService.getCaseSetSurveyByFromNumber(phoneNumber,
				"WHATSAPP", "INCOMPLETE");
		CaseSetSurvey lastSurvey = lastSurveyOptional.size() > 0 ? lastSurveyOptional.get(0) : null;
		String countryCode = phoneNumber.substring(10, 13);

		if ((countryCode.contains("91") || countryCode.contains("265"))  && lastSurvey!=null &&  !lastSurvey.getSurveyId().equals(205L)) {
			List<CaseSetSurvey> lastServiceOptional = caseSetSurveyService.getCaseSetSurveyByFromNumber(phoneNumber,
					"WHATSAPP", "INCOMPLETE");
			lastServiceOptional.forEach(survey -> {
				survey.setSurveyStatus("COMPLETE");
				caseSetSurveyService.create(survey);
			});
			lastSurvey = insertSurveyIntoDbTest("4820f0b7aed307f0143c2107922164c9", 205L, 327L, new CaseSetSurvey(),
					  phoneNumber, "WHATSAPP", 1L);
			caseSetSurveyService.create(lastSurvey);
		}
		if (lastSurvey == null) {
			if (countryCode.contains("91") || countryCode.contains("265")){
				lastSurvey = insertSurveyIntoDbTest("4820f0b7aed307f0143c2107922164c9", 205L, 327L, new CaseSetSurvey(),
						 phoneNumber, "WHATSAPP", 1L);
			}else {
			lastSurvey = insertSurveyIntoDbTest(twilioRequest,
					lastSurvey != null ? lastSurvey : (CaseSetSurvey) new CaseSetSurvey());}
			caseSetSurveyService.create(lastSurvey);
		}
		twilioRequest.setSurveyType("WHATSAPP");
		HttpSession session = request.getSession(false);

		 if (lastSurvey != null) {
			if ((session == null || session.isNew() )) {
				// New session,
				response.getWriter().print(getFirstQuestionRedirect(lastSurvey, twilioRequest));
			} else {

				response.getWriter().print(getSaveResponseRedirectWhatsApp(lastSurvey, request));
			}
		} else {
			// No survey
			response.getWriter().print(getHangupResponse(twilioRequest, lastSurvey));
		}
		response.setContentType("application/xml");
	}

	// private String getSaveResponseRedirect(Survey question) throws Exception {
	// String saveURL = "/"+contextPath+"/malaviSurvey/save_response?surveyId=" +
	// question.getId() + "&qid="
	// + question.getQuestionIndex();
	// return TwiMLUtil.redirectPost(saveURL);
	// }
	private CaseSetSurvey insertSurveyIntoDbTest(String communityId, Long surveyId, Long sectionId,
			CaseSetSurvey survey, String fromNumber, String channelType, Long languageId) {
		String surveyName = caseSetSurveyService.getMasterSurveyById(surveyId, languageId).get().getName();
		System.out.println("Method 2");
		survey.setSurveyName(surveyName != null ? surveyName : "");
		survey.setCommunityId(communityId != null ? communityId : "");
		survey.setSectionId(sectionId != null ? Long.valueOf(sectionId) : Long.valueOf(0));
		survey.setSurveyId(surveyId != null ? Long.valueOf(surveyId) : Long.valueOf(0));
		survey.setFromNumber(fromNumber);
		survey.setLanguageId(languageId == null ? 1L : languageId);
		survey.setStartTime(LocalDateTime.now().toString());
		survey.setIsActive(false);
		survey.setFromNumber(fromNumber);
		List<SurveySectionQuestions> surveySectionQuestionsList = service.getSurveySectionQuestionsBySurvey(communityId,
				sectionId, survey.getSurveyId() != null ? Long.valueOf(survey.getSurveyId()) : Long.valueOf(0),
				survey.getLanguageId());
		LinkedList<QuestionResponse> questions = new LinkedList<QuestionResponse>();
		// Add question to select survey or service

//		Optional<CaseSetSurvey> lastServiceOptional = caseSetSurveyService
//				.getCaseSetSurveyByFromNumber(fromNumber,
//						"INCOMPLETE",channelType);
//		CaseSetSurvey lastSurvey = lastServiceOptional.isPresent() ? lastServiceOptional.get() : null;
//		
//		QuestionResponse selectChoice = new QuestionResponse();
//		selectChoice.setDescription("Please select your choice");
//		String selectChoiceStr = "Please select your choice";
//		AtomicLong selectChoiceordinal = new AtomicLong(1);
//		Map<String, String> optionMap = new HashMap<>();
//		optionMap.put("option_1", "Survey");
//		optionMap.put("option_2", "Service");
//		for (Map.Entry<String, String> entry : optionMap.entrySet()) {
//
//			selectChoiceStr = selectChoiceStr != null
//					? selectChoiceStr + " \n" + selectChoiceordinal.getAndIncrement() + " " + entry.getValue()
//					: selectChoiceordinal.getAndIncrement() + " " + entry.getValue();
//		}
//		selectChoice.setId(Long.valueOf("0"));
//		selectChoice.setQuestion("Please select your choice");
//		selectChoice.setTitle("Please select your choice");
//		selectChoice.setOptionMap(optionMap);
//		selectChoice.setType(
//				 "numeric"
//				);
//		selectChoice.setSurveySectionQuestionId(Long.valueOf("0"));
//
//		questions.add(selectChoice);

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
				//response.setType("numeric");
				response.setType(sectionQuestions.getType());
				response.setSurveySectionQuestionId(sectionQuestions.getSurveySectionQuestionId());

				questions.add(response);
			}
		}
		survey.setCreatedDate(new Date());
		survey.setQuestionIndex(0);
		survey.setQuestionResponse(questions);
		survey.setSurveyFrom(communityId);
		survey.setSurveyStatus("INCOMPLETE");
		survey.setServiceType(channelType);
		CommunicationDetails communicationDetails = new CommunicationDetails();
		communicationDetails.setChannel("WHATSAPP".equalsIgnoreCase(channelType) ? "WhatsApp" : "Ivr");
		survey.setCommunicationDetails(communicationDetails);
		survey.setId(SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME));
		return survey;
	}

	private String getSaveResponseRedirectWhatsApp(CaseSetSurvey survey, HttpServletRequest request) throws Exception {
		String saveURL = request.getContextPath() + "/save_response?surveyId=" + survey.getId() + "&qid="
				+ survey.getQuestionIndex();

		return QuestionResponseTwiMLUtil.redirectPost(saveURL);
	}

	/**
	 * Calls endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. Otherwise it plays a message and hang up
	 * the call if there is no survey available.
	 */
	@PostMapping("/survey/ivrSurvey")
	public void callTest(HttpServletRequest request, HttpServletResponse response, TwilioRequestResponse twilioRequest)
			throws Exception {

		String phoneNumber = twilioRequest.getTemp() != null ? "+" + twilioRequest.getTemp().trim()
				: twilioRequest.getFrom();
		List<CaseSetSurvey> lastServiceOptional = caseSetSurveyService.getCaseSetSurveyByFromNumber(phoneNumber, "IVR",
				"INCOMPLETE");
		CaseSetSurvey lastSurvey = lastServiceOptional.size() > 0 ? lastServiceOptional.get(0) : null;

		if (lastSurvey == null) {
			lastSurvey = insertSurveyIntoDbTest(twilioRequest,
					lastSurvey != null ? lastSurvey : (CaseSetSurvey) new CaseSetSurvey());
			lastSurvey.setServiceType("IVR");
			caseSetSurveyService.create(lastSurvey);
		}
		twilioRequest.setSurveyType("IVR");
		// if (lastSurvey != null) {
		response.getWriter().print(getFirstQuestionRedirectIvr(lastSurvey, twilioRequest));
		// } else {
		// response.getWriter().print(getHangupResponse(twilioRequest, lastSurvey));
		// }
		response.setContentType("application/xml");

	}

	private CaseSetSurvey insertSurveyIntoDbTest(TwilioRequestResponse twilioRequest, CaseSetSurvey survey) {
		survey.setCommunityId(twilioRequest.getCommunityId() != null ? twilioRequest.getCommunityId() : "");
		survey.setSectionId(
				twilioRequest.getSectionId() != null ? Long.valueOf(twilioRequest.getSectionId()) : Long.valueOf(0));
		survey.setSurveyId(twilioRequest.getCaseSurveyId() != null ? Long.valueOf(twilioRequest.getCaseSurveyId())
				: Long.valueOf(0));
		survey.setFromNumber(twilioRequest.getFrom());
		survey.setLanguageId(twilioRequest.getLanguage() != null ? twilioRequest.getLanguage() : Long.valueOf(1));
		survey.setStartTime(LocalDateTime.now().toString());
		survey.setIsActive(false);
		survey.setFromNumber(twilioRequest.getFrom());
		List<SurveySectionQuestions> surveySectionQuestionsList = service.getSurveySectionQuestionsBySurvey(
				twilioRequest.getCommunityId(), twilioRequest.getSectionId(),
				survey.getSurveyId() != null ? Long.valueOf(survey.getSurveyId()) : Long.valueOf(0),
				twilioRequest.getLanguage());
		LinkedList<QuestionResponse> questions = new LinkedList<QuestionResponse>();
		
		System.out.println("Method 4");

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
				response.setType((sectionQuestions.getOptionMap() != null && sectionQuestions.getOptionMap().size() > 0)
						? "numeric"
						: "text");
				response.setSurveySectionQuestionId(sectionQuestions.getSurveySectionQuestionId());

				questions.add(response);
			}
		}
		// User user =
		// userService.getUserByPhoneNumber("WHATSAPP".equalsIgnoreCase(twilioRequest.getSurveyType())
		// ? twilioRequest.getFrom().replace("whatsapp:", "")
		// : twilioRequest.getFrom());
		//
		// survey.setUserId(user != null ? user.getId() :
		// Long.valueOf(twilioRequest.getFrom().replace("whatsapp:+", "")));
		survey.setQuestionIndex(0);
		survey.setQuestionResponse(questions);
		survey.setSurveyFrom(twilioRequest.getSurveyFrom());
		survey.setServiceType(twilioRequest.getSurveyType());
		survey.setId(SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME));
		return survey;
	}

	/**
	 * Creates the TwiMLResponse for the first question of the survey
	 *
	 * @param survey
	 *            Survey entity
	 * @param request
	 *            HttpServletRequest request
	 * @return TwiMLResponse
	 */
	private String getFirstQuestionRedirect(CaseSetSurvey survey, TwilioRequestResponse twilioRequest)
			throws Exception {
		// add user id
		User user = userService.getUserByPhoneNumber(survey.getCommunityId(),
				"WHATSAPP".equalsIgnoreCase(survey.getServiceType()) ? twilioRequest.getFrom().replace("whatsapp:", "")
						: twilioRequest.getFrom());
		CommunicationDetails communicationDetails = new CommunicationDetails();
		communicationDetails.setChannel("WhatsApp");
		if (user == null) {
			user = new User();
			user.setCommunityId(survey.getCommunityId());
			user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));

			user.setCommunicationDetails(communicationDetails);
			Profile profile = new Profile();
			profile.setPhoneNumber("WHATSAPP".equalsIgnoreCase(twilioRequest.getSurveyType())
					? twilioRequest.getFrom().replace("whatsapp:", "")
					: twilioRequest.getFrom());
			user.setProfile(profile);
			// need to make it dynamic.. this is temp code
			user.setRoleId(Long.valueOf(4));
			user.setRoleType("GuestUser");
			userService.updateUser(user);

		} else {
			if (!user.getCommunicationDetailLst().stream().filter(o -> "WhatsApp".equals(o.getChannel())).findFirst()
					.isPresent()) {
				user.getCommunicationDetailLst().add(communicationDetails);
				userService.updateUser(user);
			}
		}
		survey.setUserId(user != null ? user.getId() : Long.valueOf(twilioRequest.getFrom().replace("whatsapp:+", "")));

		String questionURL = contextPath + "/survey/question?survey=" + survey.getId() + "&question="
				+ survey.getQuestionIndex();
		if (twilioRequest.getMessageSid() != null) {

			return QuestionResponseTwiMLUtil.messagingResponseWithRedirect(questionURL);
		} else {
			return QuestionResponseTwiMLUtil.voiceResponseWithRedirect(questionURL, survey.getSurveyFrom());
		}
	}

	/**
	 * Creates the TwiMLResponse for the first question of the survey
	 *
	 * @param survey
	 *            Survey entity
	 * @param request
	 *            HttpServletRequest request
	 * @return TwiMLResponse
	 */
	private String getFirstQuestionRedirectIvr(CaseSetSurvey survey, TwilioRequestResponse twilioRequest)
			throws Exception {
		// add user id
		User user = userService.getUserByPhoneNumber(survey.getCommunityId(),
				"WHATSAPP".equalsIgnoreCase(survey.getServiceType()) ? twilioRequest.getTo().replace("whatsapp:", "")
						: twilioRequest.getTo());
		CommunicationDetails communicationDetails = new CommunicationDetails();
		communicationDetails.setChannel("Ivr");
		if (user == null) {
			user = new User();
			user.setCommunityId(survey.getCommunityId());
			user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));

			user.setCommunicationDetails(communicationDetails);
			Profile profile = new Profile();
			profile.setPhoneNumber("WHATSAPP".equalsIgnoreCase(twilioRequest.getSurveyType())
					? twilioRequest.getTo().replace("whatsapp:", "")
					: twilioRequest.getTo());
			user.setProfile(profile);
			// need to make it dynamic.. this is temp code
			user.setRoleId(Long.valueOf(4));
			user.setRoleType("GuestUser");
			userService.updateUser(user);

		} else {
			if (!user.getCommunicationDetailLst().stream().filter(o -> "Ivr".equals(o.getChannel())).findFirst()
					.isPresent()) {
				user.getCommunicationDetailLst().add(communicationDetails);
				userService.updateUser(user);
			}
		}
		survey.setUserId(user != null ? user.getId() : Long.valueOf(twilioRequest.getFrom().replace("whatsapp:+", "")));
		caseSetSurveyService.create(survey);
		String questionURL = contextPath + "/survey/question?survey=" + survey.getId() + "&question="
				+ survey.getQuestionIndex();
		if (twilioRequest.getMessageSid() != null) {

			return QuestionResponseTwiMLUtil.messagingResponseWithRedirect(questionURL);
		} else {
			return QuestionResponseTwiMLUtil.voiceResponseWithRedirect(questionURL, survey.getSurveyFrom());
		}
	}

	/**
	 * Creates a TwiMLResponse if no surveys are found on the database For SMS, it's
	 * just a message For Voice it should also send a Hangup to the ongoing call
	 *
	 * @return TwiMLResponse
	 */
	private String getHangupResponse(TwilioRequestResponse request, CaseSetSurvey survey) throws Exception {
		String errorMessage = "No record found";
		// cleanSession(request);
		if (request.getMessageSid() != null) {
			return QuestionResponseTwiMLUtil.messagingResponse(errorMessage);
		} else {
			return QuestionResponseTwiMLUtil.voiceResponse(errorMessage, null);
		}
	}

	@PostMapping("/survey/selectWhatsAppService")
	public void sendMediaMsg(HttpServletRequest request, HttpServletResponse response,
			TwilioRequestResponse twilioRequest) throws Exception {
		TwilioSelectOption selectedOption = twilioService.findSelectedOption(twilioRequest.getFrom(), "WHATSAPP");
		if (selectedOption == null)
			twilioService.createSelectedOption(
					new TwilioSelectOption(SequenceGenerator.generateSequence(TwilioSelectOption.SEQUENCE_NAME),
							twilioRequest.getFrom(), new Date(), twilioRequest.getBody(), "WHATSAPP", true));
		RequestDispatcher dispatcher = request.getServletContext().getRequestDispatcher("/survey/whatsApp");

		/*
		 * if ("2".equalsIgnoreCase(selectedOption.getOptionSelected())) dispatcher =
		 * request.getServletContext().getRequestDispatcher("/service/whatsAppService");
		 */

		dispatcher.forward(request, response);

	}

	/**
	 * SMS endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. As SMS is just a message instead of a long
	 * running call, we store state by mapping a Twilio's Cookie to a Session
	 */
	@RequestMapping(value = "/survey/whatsAIApp", method = { RequestMethod.GET, RequestMethod.POST })
	public void whatsAIApp(HttpServletRequest request, HttpServletResponse response,
			TwilioRequestResponse twilioRequest) throws Exception {

		String phoneNumber = twilioRequest.getFrom();

		Optional<CaseSetSurvey> lastSurveyOptional = caseSetSurveyService.getCaseSetSurveyByCommunityFromNumber(
				twilioRequest.getCommunityId(), twilioRequest.getSectionId(), twilioRequest.getCaseSurveyId(),
				twilioRequest.getLanguage(), twilioRequest.getFrom(), "WHATSAPP", "INCOMPLETE");
		CaseSetSurvey lastSurvey = lastSurveyOptional.isPresent() ? lastSurveyOptional.get() : null;

		if (lastSurvey == null) {
			lastSurvey = insertSurveyIntoDbTest(twilioRequest,
					lastSurvey != null ? lastSurvey : (CaseSetSurvey) new CaseSetSurvey());
			caseSetSurveyService.create(lastSurvey);
		}
		twilioRequest.setSurveyType("WHATSAPP");

		if (lastSurvey != null) {
			if ((twilioRequest.getTemp() == null)) {
				// New session,
				response.getWriter().print(getFirstQuestionRedirect(lastSurvey, twilioRequest));
			} else {

				response.getWriter().print(getSaveResponseRedirectWhatsApp(lastSurvey, request));
			}
		} else {
			// No survey
			response.getWriter().print(getHangupResponse(twilioRequest, lastSurvey));
		}
		response.setContentType("application/xml");
	}

	/**
	 * SMS endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. As SMS is just a message instead of a long
	 * running call, we store state by mapping a Twilio's Cookie to a Session
	 */
	@PostMapping("/survey/sms")
	public void sms(HttpServletRequest request, HttpServletResponse response,
			@RequestBody TwilioRequestResponse twilioRequest) throws Exception {
		if (twilioRequest.getText() != null && twilioRequest.getPhoneNumbers() != null
				&& twilioRequest.getPhoneNumbers().size() > 0) {
			Twilio.init(twilioSid, twilioPwd);

			twilioRequest.getPhoneNumbers().forEach(phoneNumber -> {
				Message.creator(new com.twilio.type.PhoneNumber(phoneNumber),
						new com.twilio.type.PhoneNumber(twilioPhoneNumber), twilioRequest.getText()).create();
			});
		}
	}
}
