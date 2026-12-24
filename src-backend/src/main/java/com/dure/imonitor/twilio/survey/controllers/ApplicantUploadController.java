package com.dure.imonitor.twilio.survey.controllers;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.pojo.VASConfigDetails;
import com.dure.imonitor.community.repos.NotificationConfigurationRepository;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.utils.NotificationsViaSocialChannelsUtility;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.twilio.survey.models.ApplicantHolder;
import com.dure.imonitor.twilio.survey.models.IVRCallRequestResponse;
import com.dure.imonitor.twilio.survey.services.ApplicantUploadService;
import com.dure.imonitor.twilio.survey.util.ApplicantExcelHelper;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.twilio.Twilio;
import com.twilio.http.HttpMethod;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.rest.api.v2010.account.Message;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/v1.0/surveyUpload/")
public class ApplicantUploadController {
	private static final Logger logger = LogManager.getLogger(ApplicantUploadController.class);
	@Autowired
	ApplicantUploadService fileService;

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
	private CommunityService communityService;
	
	@Autowired
	private NotificationConfigurationRepository notificationConfigurationRepository;
	
	@Autowired
	private NotificationsViaSocialChannelsUtility notificationsViaSocialChannelsUtility;

	@PostMapping(path = "broadcastUploadSurveys", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
	public ResponseEntity<String> uploadFile(@RequestParam MultipartFile file, HttpServletRequest request,
			@RequestParam String communityId, @RequestParam Long sectionId, @RequestParam Long surveyId,
			@RequestParam String channelType, @RequestParam(defaultValue = "1", required = false) Long languageId) {
		logger.info("ApplicantUploadController - Inside broadcastUploadSurveys method");
		String message = ErrorMessages.BAD_REQUEST;
		ResponseDTO<IVRCallRequestResponse> responseDTO = new ResponseDTO<IVRCallRequestResponse>();
		responseDTO.setMessage(ErrorMessages.INTERNAL_SERVER);
		if (ApplicantExcelHelper.hasExcelFormat(file)) {
			try {
				ApplicantHolder holder = fileService.save(file);
				List<String> users = holder.getPhoneNumbers();
				if (languageId == null)
					languageId = Long.valueOf("1");
				// Start surveys
				CommunityChannelLinking channelLinking = communityService.getCommunityChannelLinking(communityId);

				if (channelLinking == null)
					channelLinking = new CommunityChannelLinking();
				List<VASConfigDetails> vasConfigDetails = channelLinking.getVASConfigDetails();
				AtomicReference<VASConfigDetails> vasConfigaut = new AtomicReference<VASConfigDetails>();
				VASConfigDetails vasConfigDetail = vasConfigaut.get();
				vasConfigDetail = getVasCongig(channelType, vasConfigDetails, vasConfigDetail);
				vasConfigaut.set(vasConfigDetail);
				List<CaseSetSurvey> surveys = new ArrayList<CaseSetSurvey>();
				if ("WHATSAPP".equalsIgnoreCase(channelType) && vasConfigDetail.getSmsAccountSid() != null
						&& vasConfigDetail.getSmsAuthToken() != null)
					surveys = extractedWhasappSurveys(communityId, sectionId, surveyId, users, vasConfigaut,
							vasConfigDetail, surveys, channelType, languageId, holder.getTemplate());
				else if ("IVR".equalsIgnoreCase(channelType) && vasConfigDetail.getIvrAccountSid() != null
						&& vasConfigDetail.getIvrAuthToken() != null)
					surveys = extractedIvrSurveys(communityId, sectionId, surveyId, users, vasConfigaut,
							vasConfigDetail, surveys, channelType, request, languageId);
				// Save all to database
				if (surveys.size() > 0)
					caseSetSurveyService.SaveAll(surveys);
				message = "Uploaded the file successfully: " + file.getOriginalFilename();
				return ResponseEntity.status(HttpStatus.OK).body(message);
			} catch (Exception e) {

				return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(message);

			}
		}

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);

	}

	private VASConfigDetails getVasCongig(String channelType, List<VASConfigDetails> vasConfigDetails,
			VASConfigDetails vasConfigDetail) {
		for (VASConfigDetails vas : vasConfigDetails) {
			if ("WHATSAPP".equalsIgnoreCase(channelType) && "SMS".equalsIgnoreCase(vas.getServiceType())) {
				vasConfigDetail = new VASConfigDetails();
				vasConfigDetail.setSmsAccountSid(vas.getSmsAccountSid() != null ? vas.getSmsAccountSid() : twilioSid);
				vasConfigDetail.setSmsAuthToken(vas.getSmsAuthToken() != null ? vas.getSmsAuthToken() : twilioPwd);
				vasConfigDetail.setSmsFromNumber(
						vas.getSmsFromNumber() != null ? "whatsapp:" + vas.getSmsFromNumber() : twilioWhatsappNumber);

			} else if ("IVR".equalsIgnoreCase(channelType) && "IVR".equalsIgnoreCase(vas.getServiceType())) {
				vasConfigDetail = new VASConfigDetails();
				vasConfigDetail.setIvrAccountSid(vas.getIvrAccountSid() != null ? vas.getIvrAccountSid() : twilioSid);
				vasConfigDetail.setIvrAuthToken(vas.getIvrAuthToken() != null ? vas.getIvrAuthToken() : twilioPwd);
				vasConfigDetail
						.setIvrFromNumber(vas.getIvrFromNumber() != null ? vas.getIvrFromNumber() : twilioPhoneNumber);
			}
		}

		if ("WHATSAPP".equalsIgnoreCase(channelType) && vasConfigDetail == null) {
			vasConfigDetail = new VASConfigDetails();
			vasConfigDetail.setSmsAccountSid(twilioSid);
			vasConfigDetail.setSmsAuthToken(twilioPwd);
			vasConfigDetail.setSmsFromNumber(twilioWhatsappNumber);

		} else if ("IVR".equalsIgnoreCase(channelType) && vasConfigDetail == null) {
			vasConfigDetail = new VASConfigDetails();
			vasConfigDetail.setIvrAccountSid(twilioSid);
			vasConfigDetail.setIvrAuthToken(twilioPwd);
			vasConfigDetail.setIvrFromNumber(twilioPhoneNumber);
		}
		return vasConfigDetail;
	}

	private List<CaseSetSurvey> extractedWhasappSurveys(String communityId, Long sectionId, Long surveyId,
			List<String> users, AtomicReference<VASConfigDetails> vasConfigaut, VASConfigDetails vasConfigDetail,
			List<CaseSetSurvey> surveys, String channelType, Long languageId, String template) {
		logger.info("ApplicantUploadController - Inside extractedWhasappSurveys method");
		Twilio.init(vasConfigDetail.getSmsAccountSid(), vasConfigDetail.getSmsAuthToken());

		if (vasConfigDetail.getSmsFromNumber() != null)
			users.forEach(phoneNumber -> {
				// Send message
				if (template != null)
					Message.creator(new com.twilio.type.PhoneNumber("whatsapp:" + phoneNumber),
							new com.twilio.type.PhoneNumber(vasConfigDetail.getSmsFromNumber()), template).create();
				else
					Message.creator(new com.twilio.type.PhoneNumber("whatsapp:" + phoneNumber),
							new com.twilio.type.PhoneNumber(vasConfigDetail.getSmsFromNumber()),
							"Thank you for your trust in completing the first survey. We would be grateful if you could spare 5 mins or less to answer a short survey. By answering you may be eligible for a prize. Press 1 to continue.")
							.create();
				// Create surveys
				List<CaseSetSurvey> lastServiceOptional = caseSetSurveyService
						.getCaseSetSurveyByFromNumber("whatsapp:" + phoneNumber, "WHATSAPP", "INCOMPLETE");
				CaseSetSurvey lastSurvey = null;

				lastServiceOptional.forEach(survey -> {
					survey.setSurveyStatus("COMPLETE");
					caseSetSurveyService.create(survey);

				});
				lastSurvey = insertSurveyIntoDbTest(communityId, surveyId, sectionId, new CaseSetSurvey(),
						"whatsapp:" + phoneNumber, channelType, languageId);
				lastSurvey.setFromNumber("whatsapp:" + phoneNumber);
				lastSurvey.setServiceType("WHATSAPP");
				// lastSurvey.setUserId(user.getId());
				surveys.add(lastSurvey);

			});
		return surveys;
	}

	private List<CaseSetSurvey> extractedIvrSurveys(String communityId, Long sectionId, Long surveyId,
			List<String> users, AtomicReference<VASConfigDetails> vasConfigaut, VASConfigDetails vasConfigDetail,
			List<CaseSetSurvey> surveys, String channelType, HttpServletRequest request, Long languageId) {
		logger.info("ApplicantUploadController - Inside extractedIvrSurveys method");
		Twilio.init(vasConfigDetail.getIvrAccountSid(), vasConfigDetail.getIvrAuthToken());
		if (vasConfigDetail.getIvrFromNumber() != null)
			users.forEach(phoneNumber -> {
				// Create surveys
				List<CaseSetSurvey> lastServiceOptional = caseSetSurveyService
						.getCaseSetSurveyByFromNumber("whatsapp:" + phoneNumber, "WHATSAPP", "INCOMPLETE");
				CaseSetSurvey lastSurvey = null;

				lastServiceOptional.forEach(survey -> {
					survey.setSurveyStatus("COMPLETED");
					caseSetSurveyService.create(survey);

				});

				lastSurvey = insertSurveyIntoDbTest(communityId, surveyId, sectionId,
						lastSurvey != null ? lastSurvey : (CaseSetSurvey) new CaseSetSurvey(), phoneNumber, channelType,
						languageId);

				lastSurvey.setFromNumber(phoneNumber);
				lastSurvey.setServiceType("IVR");
				// lastSurvey.setUserId(user.getId());
				surveys.add(lastSurvey);

				// Send message
				Call.creator(new com.twilio.type.PhoneNumber(phoneNumber),
						new com.twilio.type.PhoneNumber(vasConfigDetail.getIvrFromNumber()),
						URI.create(request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
								+ request.getContextPath() + "/survey/ivrSurvey?temp=" + phoneNumber))
						.setMethod(HttpMethod.POST)
						.setStatusCallback(URI.create(
								request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
										+ request.getContextPath() + "/survey/ivrSurvey?temp=" + phoneNumber))
						.setStatusCallbackMethod(HttpMethod.POST).create();

				logger.info("ApplicantUploadController - Inside extractedIvrSurveys method url" + request.getScheme()
						+ "://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath()
						+ "/survey/ivrSurvey");

			});
		return surveys;
	}

	private CaseSetSurvey insertSurveyIntoDbTest(String communityId, Long surveyId, Long sectionId,
			CaseSetSurvey survey, String fromNumber, String channelType, Long languageId) {
		System.out.println("Method 5");
		String surveyName = caseSetSurveyService.getMasterSurveyById(surveyId, languageId).get().getName();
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
	
	
	@PostMapping(path = "broadcastBotMessage", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
	public ResponseEntity<String> uploadNumberFile(@RequestParam MultipartFile file, HttpServletRequest request,
			@RequestParam String communityId, @RequestParam(defaultValue = "1", required = false) Long languageId) {
		logger.info("ApplicantUploadController - Inside broadcastBotMessage method");
		String message = ErrorMessages.BAD_REQUEST;
		ResponseDTO<IVRCallRequestResponse> responseDTO = new ResponseDTO<IVRCallRequestResponse>();
		responseDTO.setMessage(ErrorMessages.INTERNAL_SERVER);
		if (ApplicantExcelHelper.hasExcelFormat(file)) {
			try {
				ApplicantHolder holder = fileService.save(file);
				List<String> users = holder.getPhoneNumbers();
				
				users.forEach(phoneNumber -> {
					 try {
                         notificationsViaSocialChannelsUtility.sendNotificationViaDialogue360Template(phoneNumber, communityId,languageId);
                     } catch (Exception e) {
                         logger.error(e);

                     }});
				message = "Uploaded the file successfully: " + file.getOriginalFilename();
				return ResponseEntity.status(HttpStatus.OK).body(message);
			} catch (Exception e) {

				return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(message);

			}
		}

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);

	}
	

		

}
