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

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.pojo.VASConfigDetails;
import com.dure.imonitor.community.service.CommunityService;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.master.service.MasterDataService;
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
@RequestMapping("/v1.0/serviceUpload/")
public class ApplicantUploadServicesController {
	private static final Logger logger = LogManager.getLogger(ApplicantUploadServicesController.class);
	@Autowired
	ApplicantUploadService fileService;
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
	private MasterDataService masterDataService;
	@Autowired
	private CommunityService communityService;

	@PostMapping(path = "broadcastUploadServices", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
	public ResponseEntity<String> uploadFile(@RequestParam MultipartFile file, HttpServletRequest request,
			@RequestParam String communityId, @RequestParam Long serviceId, @RequestParam String channelType,
			@RequestParam Long languageId) {
		logger.info("ApplicantUploadController - Inside broadcastUploadSurveys method");
		String message = ErrorMessages.BAD_REQUEST;
		ResponseDTO<IVRCallRequestResponse> responseDTO = new ResponseDTO<IVRCallRequestResponse>();
		responseDTO.setMessage(ErrorMessages.INTERNAL_SERVER);
		if (ApplicantExcelHelper.hasExcelFormat(file)) {
			try {
				List<String> users = fileService.save(file).getPhoneNumbers();

				// Start surveys
				CommunityChannelLinking channelLinking = communityService.getCommunityChannelLinking(communityId);

				if (channelLinking == null)
					channelLinking = new CommunityChannelLinking();
				List<VASConfigDetails> vasConfigDetails = channelLinking.getVASConfigDetails();
				AtomicReference<VASConfigDetails> vasConfigaut = new AtomicReference<VASConfigDetails>();
				VASConfigDetails vasConfigDetail = vasConfigaut.get();
				vasConfigDetail = getVasCongig(channelType, vasConfigDetails, vasConfigDetail);
				vasConfigaut.set(vasConfigDetail);
				List<CaseSetForService> services = new ArrayList<CaseSetForService>();
				if ("WHATSAPP".equalsIgnoreCase(channelType) && vasConfigDetail.getSmsAccountSid() != null
						&& vasConfigDetail.getSmsAuthToken() != null)
					services = extractedWhasappSurveys(communityId, serviceId, users, vasConfigaut, vasConfigDetail,
							services, channelType, languageId);
				else if ("IVR".equalsIgnoreCase(channelType) && vasConfigDetail.getIvrAccountSid() != null
						&& vasConfigDetail.getIvrAuthToken() != null)
					services = extractedIvrSurveys(communityId, serviceId, users, vasConfigaut, vasConfigDetail,
							services, channelType, request, languageId);
				// Save all to database
				if (services.size() > 0)
					caseSetService.SaveAll(services);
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

	private List<CaseSetForService> extractedWhasappSurveys(String communityId, Long sectionId, List<String> users,
			AtomicReference<VASConfigDetails> vasConfigaut, VASConfigDetails vasConfigDetail,
			List<CaseSetForService> surveys, String channelType, Long languageId) {
		Twilio.init(vasConfigDetail.getSmsAccountSid(), vasConfigDetail.getSmsAuthToken());
		if (vasConfigDetail.getSmsFromNumber() != null)
			users.forEach(phoneNumber -> {
				// Send message
				Message.creator(new com.twilio.type.PhoneNumber("whatsapp:" + phoneNumber),
						new com.twilio.type.PhoneNumber(vasConfigaut.get().getSmsFromNumber()),
						"Thank you for your trust in completing the first service. We would be grateful if you could spare 5 mins or less to answer a short service. By answering you may be eligible for a prize. Press 1 to continue.")
						.create();
				// Create surveys
				Optional<CaseSetForService> lastServiceOptional = caseSetService
						.getCaseSetServiceByFromNumber("whatsapp:" + phoneNumber,"INCOMPLETE");
				CaseSetForService lastSurvey = lastServiceOptional.isPresent() ? lastServiceOptional.get() : null;

				if (lastSurvey == null) {
					lastSurvey = insertSurveyIntoDbTest(communityId, sectionId,
							lastSurvey != null ? lastSurvey : (CaseSetForService) new CaseSetForService(),
							"whatsapp:" + phoneNumber, channelType, languageId);

				} else {
					lastSurvey.setServiceStatus("COMPLETED");
					caseSetService.create(lastSurvey);
					lastSurvey = insertSurveyIntoDbTest(communityId, sectionId,
							(CaseSetForService) new CaseSetForService(),
							"whatsapp:" + phoneNumber, channelType, languageId);
				}
				lastSurvey.setFromNumber("whatsapp:" + phoneNumber);
				lastSurvey.setServiceType("WHATSAPP");
				// lastSurvey.setUserId(user.getId());
				surveys.add(lastSurvey);

			});
		return surveys;
	}

	private List<CaseSetForService> extractedIvrSurveys(String communityId, Long sectionId, List<String> users,
			AtomicReference<VASConfigDetails> vasConfigaut, VASConfigDetails vasConfigDetail,
			List<CaseSetForService> surveys, String channelType, HttpServletRequest request, Long languageId) {
		Twilio.init(vasConfigDetail.getIvrAccountSid(), vasConfigDetail.getIvrAuthToken());
		if (vasConfigDetail.getIvrFromNumber() != null)
			users.forEach(phoneNumber -> {
				// Create surveys
				Optional<CaseSetForService> lastServiceOptional = caseSetService
						.getCaseSetServiceByFromNumber(phoneNumber,"INCOMPLETE", "IVR");
				CaseSetForService lastSurvey = lastServiceOptional.isPresent() ? lastServiceOptional.get() : null;

				if (lastSurvey == null) {
					lastSurvey = insertSurveyIntoDbTest(communityId, sectionId,
							lastSurvey != null ? lastSurvey : (CaseSetForService) new CaseSetForService(), phoneNumber,
							channelType, languageId);
				} else {
					lastSurvey.setServiceStatus("COMPLETED");
					caseSetService.create(lastSurvey);
					lastSurvey = insertSurveyIntoDbTest(communityId, sectionId,
							(CaseSetForService) new CaseSetForService(), phoneNumber, channelType, languageId);
				}
				lastSurvey.setFromNumber(phoneNumber);
				lastSurvey.setServiceType("IVR");
				// lastSurvey.setUserId(user.getId());
				surveys.add(lastSurvey);

				// Send message
				Call.creator(new com.twilio.type.PhoneNumber(phoneNumber),
						new com.twilio.type.PhoneNumber(vasConfigDetail.getIvrFromNumber()),
						URI.create(request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
								+ request.getContextPath() + "/service/ivrService?temp=" + phoneNumber))
						.setMethod(HttpMethod.POST)
						.setStatusCallback(URI.create(
								request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
										+ request.getContextPath() + "/service/ivrService?temp=" + phoneNumber))
						.setStatusCallbackMethod(HttpMethod.POST).create();

//									Call.creator(new com.twilio.type.PhoneNumber(phoneNumber),
//				new com.twilio.type.PhoneNumber(vasConfigDetail.getIvrFromNumber()),
//				URI.create(
//						"http://56612b0a63c9.ngrok.io/nextgendevservice/service/ivrSurvey?To=+"+phoneNumber))
//				.setStatusCallbackMethod(HttpMethod.POST).create();

			});
		return surveys;
	}

	private CaseSetForService insertSurveyIntoDbTest(String communityId, Long sectionId, CaseSetForService service,
			String fromNumber, String channelType, Long languageId) {
		service.setServiceStatus("INCOMPLETE");
		service.setCommunityId(communityId != null ? communityId : "");
		service.setServiceId(sectionId != null ? Long.valueOf(sectionId) : Long.valueOf(0));
		// service.setSurveyId(surveyId != null ? Long.valueOf(surveyId) :
		// Long.valueOf(0));
		service.setFromNumber(fromNumber);
		service.setLanguageId(Long.valueOf(1));
		service.setStartTime(LocalDateTime.now().toString());
		service.setIsActive(false);
		service.setFromNumber(fromNumber);
		List<ServiceQuestions> serviceQuestionsList = masterDataService
				.getServiceQuestionsByCommunityAndServiceId(communityId, sectionId, languageId);
		LinkedList<QuestionResponse> questions = new LinkedList<QuestionResponse>();

		for (ServiceQuestions sectionQuestions : serviceQuestionsList) {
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
				response.setId(sectionQuestions.getServiceQuestionId());
				response.setQuestion(serviceStr);
				response.setOptionMap(sectionQuestions.getOptionMap());
				response.setTitle(sectionQuestions.getTitle());
				response.setType("numeric");
				response.setSurveySectionQuestionId(sectionQuestions.getServiceQuestionId());

				questions.add(response);
			}
		}
		CommunicationDetails communicationDetails = new CommunicationDetails();
		communicationDetails.setChannel("WHATSAPP".equalsIgnoreCase(channelType) ? "WhatsApp" : "Ivr");
		service.setCommunicationDetails(communicationDetails);
		service.setQuestionIndex(0);
		// service.setServiceName(channelType);
		service.setCreatedDate(new Date());
		service.setQuestionResponse(questions);
		service.setServiceFrom(communityId);
		service.setServiceType(channelType);
		service.setId(SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME));
		return service;
	}

}
