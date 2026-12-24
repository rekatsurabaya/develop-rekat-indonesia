package com.dure.imonitor.twilio.survey.controllers;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.pojo.VASConfigDetails;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.twilio.survey.models.IVRCallRequestResponse;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.twilio.survey.util.QuestionResponseTwiMLUtil;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.service.UserService;
import com.twilio.Twilio;
import com.twilio.http.HttpMethod;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.rest.api.v2010.account.Message;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RestController
public class TwilioServiceController {

	@Autowired
	private CaseSetService caseSetService;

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
	private MasterDataService masterDataService;

	/**
	 * Calls endpoint; Welcomes a user and redirects to the question controller if
	 * there is a service to be answered. Otherwise it plays a message and hang up
	 * the call if there is no service available.
	 */
	@PostMapping("/v1.0/braodcastCallService")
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
										+ request.getContextPath() + "/service/ivrService?from=" + phoneNumber))
								.setMethod(HttpMethod.POST)
								.setStatusCallback(URI.create(request.getScheme() + "://" + request.getServerName()
										+ ":" + request.getServerPort() + request.getContextPath()
										+ "/service/ivrService?from=" + phoneNumber))
								.setStatusCallbackMethod(HttpMethod.POST).create();

						/*
						 * Call.creator(new com.twilio.type.PhoneNumber(phoneNumber), new
						 * com.twilio.type.PhoneNumber(vasConfigDetail.getIvrFromNumber()), URI.create(
						 * "http://00cc419a46c0.ngrok.io/nextgendevservice/service/ivrSurvey?surveyFrom="
						 * + twilioRequest.getSurveyFrom() + "&from=" + URLEncoder.encode(phoneNumber,
						 * StandardCharsets.UTF_8))) .setStatusCallbackMethod(HttpMethod.POST).create();
						 */ });
				}
			}
		});
		// Create inactive surveys
		List<CaseSetForService> surveys = new ArrayList<CaseSetForService>();
		twilioRequest.getPhoneNumbers().forEach(phoneNumber -> {

			Optional<CaseSetForService> lastServiceOptional = caseSetService.getCaseSetServiceByFromNumber(phoneNumber,
					"IVR");
			twilioRequest.setFrom(phoneNumber);
			CaseSetForService lastSurvey = lastServiceOptional.isPresent() ? lastServiceOptional.get() : null;
			twilioRequest.setSurveyType("IVR");
			if (lastSurvey == null) {
				lastSurvey = insertSurveyIntoDbTest(twilioRequest,
						lastSurvey != null ? lastSurvey : (CaseSetForService) new CaseSetForService());
			}
			lastSurvey.setFromNumber(phoneNumber);
			lastSurvey.setServiceType("IVR");
			surveys.add(lastSurvey);
		});
		// Save all to database
		caseSetService.SaveAll(surveys);

	}

	@PostMapping("/v1.0/braodcastWhatsAppService")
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
								"Thank you for your trust in completing the first service. We would be grateful if you could spare 5 mins or less to answer a short service. By answering you may be eligible for a prize. Press 1 to continue.")
								.create();
					});
				}
			}
		});
		// Create inactive surveys
		List<CaseSetForService> surveys = new ArrayList<CaseSetForService>();
		twilioRequest.getPhoneNumbers().forEach(phoneNumber -> {
			Optional<CaseSetForService> lastServiceOptional = caseSetService
					.getCaseSetServiceByFromNumber("whatsapp:" + phoneNumber, "WHATSAPP");
			CaseSetForService lastSurvey = lastServiceOptional.isPresent() ? lastServiceOptional.get() : null;
			twilioRequest.setSurveyType("WHATSAPP");
			twilioRequest.setFrom("whatsapp:" + phoneNumber);
			if (lastSurvey == null) {
				lastSurvey = insertSurveyIntoDbTest(twilioRequest,
						lastSurvey != null ? lastSurvey : (CaseSetForService) new CaseSetForService());
			}
			lastSurvey.setFromNumber("whatsapp:" + phoneNumber);
			lastSurvey.setServiceType("WHATSAPP");
			surveys.add(lastSurvey);
		});
		// Save all to database
		caseSetService.SaveAll(surveys);
	}

	@PostMapping("/v1.0/aboutToCompleteService")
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
						"Please press any key to continue").create();

			}
		});

	}

	/**
	 * SMS endpoint; Welcomes a user and redirects to the question controller if
	 * there is a service to be answered. As SMS is just a message instead of a long
	 * running call, we store state by mapping a Twilio's Cookie to a Session
	 */
	@RequestMapping(value = "/service/whatsAppService", method = { RequestMethod.GET, RequestMethod.POST })
	public void whatsApp(HttpServletRequest request, HttpServletResponse response, TwilioRequestResponse twilioRequest)
			throws Exception {

		String phoneNumber = twilioRequest.getFrom();

		Optional<CaseSetForService> lastServiceOptional = caseSetService.getCaseSetServiceByFromNumber(phoneNumber,
				"INCOMPLETE","WHATSAPP");
		CaseSetForService lastSurvey = lastServiceOptional.isPresent() ? lastServiceOptional.get() : null;

		if (lastSurvey == null) {
			lastSurvey = insertSurveyIntoDbTest(twilioRequest,
					lastSurvey != null ? lastSurvey : (CaseSetForService) new CaseSetForService());
			caseSetService.create(lastSurvey);
		}
		HttpSession session = request.getSession(false);
		if (lastSurvey != null) {
			if (session == null || session.isNew()) {
				// New session,
				response.getWriter().print(getFirstQuestionRedirect(lastSurvey, twilioRequest));
			} else {

				response.getWriter().print(getSaveResponseRedirectWhatsApp(lastSurvey, request));
			}
		} else {
			// No service
			response.getWriter().print(getHangupResponse(twilioRequest, lastSurvey));
		}
		response.setContentType("application/xml");
	}

//	private String getSaveResponseRedirect(Survey question) throws Exception {
//		String saveURL = "/"+contextPath+"/malaviSurvey/save_response?surveyId=" + question.getId() + "&qid="
//				+ question.getQuestionIndex();
//		return TwiMLUtil.redirectPost(saveURL);
//	}

	private String getSaveResponseRedirectWhatsApp(CaseSetForService service, HttpServletRequest request)
			throws Exception {
		String saveURL = request.getContextPath() + "/saveResponseService?serviceId=" + service.getId() + "&qid="
				+ service.getQuestionIndex();

		return QuestionResponseTwiMLUtil.redirectPost(saveURL);
	}

	/**
	 * Calls endpoint; Welcomes a user and redirects to the question controller if
	 * there is a service to be answered. Otherwise it plays a message and hang up
	 * the call if there is no service available.
	 */
	@PostMapping("/service/ivrService")
	public void callTest(HttpServletRequest request, HttpServletResponse response, TwilioRequestResponse twilioRequest)
			throws Exception {

		String phoneNumber = twilioRequest.getTemp()!=null ?  "+"+twilioRequest.getTemp().trim():twilioRequest.getFrom();
		Optional<CaseSetForService> lastServiceOptional = caseSetService.getCaseSetServiceByFromNumber(phoneNumber,
				"INCOMPLETE","IVR");
		CaseSetForService service = lastServiceOptional.isPresent() ? lastServiceOptional.get() : null;

		if (service == null) {
			service = insertSurveyIntoDbTest(twilioRequest,
					service != null ? service : (CaseSetForService) new CaseSetForService());
			service.setServiceType("IVR");
			caseSetService.create(service);
		}

//			if (lastSurvey != null) {
		response.getWriter().print(getFirstQuestionRedirectIvr(service, twilioRequest));
//			} else {
//				response.getWriter().print(getHangupResponse(twilioRequest, lastSurvey));
//			}
		response.setContentType("application/xml");

	}

	private CaseSetForService insertSurveyIntoDbTest(TwilioRequestResponse twilioRequest, CaseSetForService service) {
		service.setCommunityId(twilioRequest.getCommunityId() != null ? twilioRequest.getCommunityId() : "");
//		service.setSectionId(
//				twilioRequest.getSectionId() != null ? Long.valueOf(twilioRequest.getSectionId()) : Long.valueOf(0));
		service.setServiceId(twilioRequest.getCaseSurveyId() != null ? Long.valueOf(twilioRequest.getCaseSurveyId())
				: Long.valueOf(0));
		service.setFromNumber(twilioRequest.getFrom());
		service.setLanguageId(twilioRequest.getLanguage() != null ? twilioRequest.getLanguage() : Long.valueOf(1));
		service.setStartTime(LocalDateTime.now().toString());
		service.setIsActive(false);
		service.setFromNumber(twilioRequest.getFrom());
		List<MasterService> masterServices = masterDataService
				.getMasterServiceListByCommunityId(twilioRequest.getCommunityId(), twilioRequest.getLanguage());
		LinkedList<QuestionResponse> questions = new LinkedList<QuestionResponse>();

		for (MasterService sectionQuestions : masterServices) {
			if (sectionQuestions.getName() != null && sectionQuestions.getIsActive()) {
				QuestionResponse response = new QuestionResponse();
				response.setDescription(sectionQuestions.getDescription());
				String serviceStr = sectionQuestions.getName();
				AtomicLong ordinal = new AtomicLong(1);
				for (MasterService masterService : masterServices) {
					ordinal.set(ordinal.incrementAndGet());
					serviceStr = serviceStr != null
							? serviceStr + " \n" + ordinal.get() + ". " + masterService.getName()
							: ordinal.get() + ". " + masterService.getName();

				}
				response.setQuestion(serviceStr);
				response.setTitle(serviceStr);
				response.setType("numeric");
				response.setSurveySectionQuestionId(sectionQuestions.getServiceId());

				questions.add(response);
			}
		}
		User user = userService.getUserByPhoneNumber(service.getCommunityId(),"WHATSAPP".equalsIgnoreCase(twilioRequest.getSurveyType())
				? twilioRequest.getFrom().replace("whatsapp:", "")
				: twilioRequest.getFrom());

		service.setUserId(
				user != null ? user.getId() : Long.valueOf(twilioRequest.getFrom().replace("whatsapp:+", "")));
		service.setQuestionIndex(0);
		service.setQuestionResponse(questions);

		service.setServiceType(twilioRequest.getSurveyType());
		service.setId(SequenceGenerator.generateSequence(CaseSetForService.SEQUENCE_NAME));
		return service;
	}

	/**
	 * Creates the TwiMLResponse for the first question of the service
	 *
	 * @param service Survey entity
	 * @param request HttpServletRequest request
	 * @return TwiMLResponse
	 */
	private String getFirstQuestionRedirect(CaseSetForService service, TwilioRequestResponse twilioRequest)
			throws Exception {
		// add user id
		User user = userService.getUserByPhoneNumber(service.getCommunityId(),
				"WHATSAPP".equalsIgnoreCase(service.getServiceType()) ? twilioRequest.getFrom().replace("whatsapp:", "")
						: twilioRequest.getFrom());
		if (user == null) {
			user = new User();
			user.setCommunityId(service.getCommunityId());
			user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));
			Profile profile = new Profile();
			profile.setPhoneNumber("WHATSAPP".equalsIgnoreCase(twilioRequest.getSurveyType())
					? twilioRequest.getFrom().replace("whatsapp:", "")
					: twilioRequest.getFrom());
			user.setProfile(profile);
			// need to make it dynamic.. this is temp code
			user.setRoleId(Long.valueOf(4));
			user.setRoleType("GuestUser");
			userService.updateUser(user);

		}
		service.setUserId(
				user != null ? user.getId() : Long.valueOf(twilioRequest.getFrom().replace("whatsapp:+", "")));
		caseSetService.create(service);
		String questionURL = contextPath + "/service/question?service=" + service.getId() + "&question="
				+ service.getQuestionIndex();
		if (twilioRequest.getMessageSid() != null) {

			return QuestionResponseTwiMLUtil.messagingResponseWithRedirect(questionURL);
		} else {
			return QuestionResponseTwiMLUtil.voiceResponseWithRedirect(questionURL, null);
		}
	}

	/**
	 * Creates the TwiMLResponse for the first question of the survey
	 *
	 * @param service Survey entity
	 * @param request HttpServletRequest request
	 * @return TwiMLResponse
	 */
	private String getFirstQuestionRedirectIvr(CaseSetForService service, TwilioRequestResponse twilioRequest)
			throws Exception {
		// add user id
		User user = userService.getUserByPhoneNumber(service.getCommunityId(),
				"WHATSAPP".equalsIgnoreCase(service.getServiceType()) ? twilioRequest.getTo().replace("whatsapp:", "")
						: twilioRequest.getTo());
		if (user == null) {
			user = new User();
			user.setCommunityId(service.getCommunityId());
			user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));
			Profile profile = new Profile();
			profile.setPhoneNumber("WHATSAPP".equalsIgnoreCase(twilioRequest.getSurveyType())
					? twilioRequest.getTo().replace("whatsapp:", "")
					: twilioRequest.getTo());
			user.setProfile(profile);
			// need to make it dynamic.. this is temp code
			user.setRoleId(Long.valueOf(4));
			user.setRoleType("GuestUser");
			userService.updateUser(user);

		}
		service.setUserId(
				user != null ? user.getId() : Long.valueOf(twilioRequest.getFrom().replace("whatsapp:+", "")));
		caseSetService.create(service);
		String questionURL = contextPath + "/service/question?service=" + service.getId() + "&question="
				+ service.getQuestionIndex();
		if (twilioRequest.getMessageSid() != null) {

			return QuestionResponseTwiMLUtil.messagingResponseWithRedirect(questionURL);
		} else {
			return QuestionResponseTwiMLUtil.voiceResponseWithRedirect(questionURL, service.getCommunityId());
		}
	}

	/**
	 * Creates a TwiMLResponse if no surveys are found on the database For SMS, it's
	 * just a message For Voice it should also send a Hangup to the ongoing call
	 *
	 * @return TwiMLResponse
	 */
	private String getHangupResponse(TwilioRequestResponse request, CaseSetForService service) throws Exception {
		String errorMessage = "No record found";
		// cleanSession(request);
		if (request.getMessageSid() != null) {
			return QuestionResponseTwiMLUtil.messagingResponse(errorMessage);
		} else {
			return QuestionResponseTwiMLUtil.voiceResponse(errorMessage, null);
		}
	}

}
