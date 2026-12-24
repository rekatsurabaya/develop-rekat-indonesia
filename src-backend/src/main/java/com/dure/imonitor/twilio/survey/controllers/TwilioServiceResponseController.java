package com.dure.imonitor.twilio.survey.controllers;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.twilio.survey.models.Response;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.twilio.survey.models.TwilioSelectOption;
import com.dure.imonitor.twilio.survey.services.TwilioSurveyService;
import com.dure.imonitor.twilio.survey.util.QuestionResponseParser;
import com.dure.imonitor.twilio.survey.util.QuestionResponseServiceTwiMLUtil;
import com.dure.imonitor.twilio.survey.util.QuestionResponseTwiMLUtil;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.service.UserService;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.sf.json.JSONArray;

@RestController
public class TwilioServiceResponseController {
	@Autowired
	private TwilioSurveyService twilioService;
	@Autowired
	CaseSetService caseSetSurveyService;

	@Value("${server.servlet.contextPath}")
	private String contextPath;
	@Autowired
	private MasterDataService masterDataService;
	@Autowired
	private UserService userService;
	public TwilioServiceResponseController() {
	}

	/**
	 * End point that saves a question response and redirects the call to the next
	 * question, if one is available.
	 */
	@PostMapping("/saveResponseService")
	public void save(HttpServletResponse response, HttpServletRequest request, TwilioRequestResponse twilioRequest)
			throws Exception {
		PrintWriter responseWriter = response.getWriter();
		CaseSetForService service = caseSetSurveyService
				.getCaseSetServiceById(Long.parseLong(request.getParameter("serviceId"))).get();

		QuestionResponse currentQuestion = service.getQuestionResponse()
				.get(Integer.parseInt(request.getParameter("qid")));
//		if(service.getIsAboutToFinish()) {
//			currentQuestion = service.getQuestionResponse()
//					.get(Integer.parseInt(request.getParameter("qid"))-1);
//			twilioRequest.setBody(currentQuestion.getResponse().getValue()!=null && currentQuestion.getResponse().getValue().size()>0? currentQuestion.getResponse().getValue().getString(0):"");
//		}
		if (!service.getIsAboutToFinish() && !(service.getQuestionIndex() >= service.getQuestionResponse().size()))
			service = persistResponse(service, currentQuestion,
					new QuestionResponseParser(currentQuestion, twilioRequest).parse(),
					Integer.parseInt(request.getParameter("qid")));
		else {
			if (!(service.getQuestionIndex() >= service.getQuestionResponse().size())) {
				// service.setQuestionIndex(service.getQuestionIndex() + 1);
				service.setIsAboutToFinish(false);
				service = caseSetSurveyService.create(service);
			}
		}

		if (service.getQuestionIndex() >= service.getQuestionResponse().size()) {
			// Update select option to inactive
			TwilioSelectOption selectOption = twilioService.findSelectedOption(twilioRequest.getFrom(), "WHATSAPP");
			selectOption.setIsActive(false);
			twilioService.createSelectedOption(selectOption);
			String message = "Thank you for completing the service";

			if (request.getParameter("MessageSid") != null) {
				responseWriter.print(QuestionResponseTwiMLUtil.messagingResponse(message));
			} else {
				responseWriter.print(QuestionResponseTwiMLUtil.voiceResponse(message, service.getServiceFrom()));
			}
		} else {

			CountDownLatch siteWasRenderedLatch = new CountDownLatch(1);
			if (Integer.parseInt(request.getParameter("qid")) == 9) {

				siteWasRenderedLatch.await(30, TimeUnit.SECONDS);
				RequestDispatcher dispatcher = request.getServletContext()
						.getRequestDispatcher("/v1.0/aboutToCompleteSurvey?communityId="+twilioRequest.getCommunityId());
				dispatcher.forward(request, response);
			} else {
				siteWasRenderedLatch.await(4, TimeUnit.SECONDS);
				responseWriter
						.print(QuestionResponseServiceTwiMLUtil.redirect(service.getQuestionIndex(), service, contextPath));
			}
		}

		response.setContentType("application/xml");
	}

	private CaseSetForService persistResponse(CaseSetForService service, QuestionResponse question, Response questionResponse,
			int currentquetionIndex) {
		if (questionResponse != null && questionResponse.getResponse() != null) {
			JSONArray array = new JSONArray();
			array.add(questionResponse.getResponse());
			service.setIsActive(true);

			if (service.getQuestionIndex() <= service.getQuestionResponse().size()) {
				service.getQuestionResponse().get(service.getQuestionIndex())
						.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
				service.getQuestionResponse().get(service.getQuestionIndex())
						.getSelectedOption().add("option_" + questionResponse.getResponse());
			}

			List<ServiceQuestions> surveyQuestions = masterDataService
					.getServiceQuestionsByServiceQuestionId(service.getCommunityId(), service.getServiceId(),
							 question.getId());

			if (surveyQuestions != null && !surveyQuestions.isEmpty())
				for (ServiceQuestions surQuestion : surveyQuestions)
					for (Map.Entry<String, String> entry : surQuestion.getOptionMap().entrySet())
						
						if (service.getQuestionResponse().get(service.getQuestionIndex()).getSelectedOption().size()>0 && service.getQuestionResponse().get(service.getQuestionIndex()).getSelectedOption().get(0)
								.equalsIgnoreCase(entry.getKey())) {
							array = new JSONArray();
							array.add(entry.getValue());
							service.getQuestionResponse().get(service.getQuestionIndex())
									.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
						}
			service.setQuestionIndex(service.getQuestionIndex() + 1);
			/** creates the question response on the db */
			if (question.getSurveySectionQuestionId() != null) {
				List<ServiceDependentQuestions> serviceDependentQuestions = masterDataService.getServiceDependentQuestionsByQuestionId(question.getSurveySectionQuestionId());

				for (ServiceDependentQuestions deptQuestion : serviceDependentQuestions) {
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
						response.setId(deptQuestion.getSubQuestionId());
						response.setQuestion(serviceStr);
						response.setTitle(deptQuestion.getTitle());
						response.setType(deptQuestion.getType());
						//response.setSurveySectionQuestionId(deptQuestion.getQuestionId());

						service.getQuestionResponse().add(service.getQuestionIndex(), response);
					}
				}
			}
			
			if (currentquetionIndex == 9)
				service.setIsAboutToFinish(true);

			service.setEndTime(LocalDateTime.now().toString());
			
			// if user is null
			// add user id
			if (service.getUserId() == null) {
				User user = userService.getUserByPhoneNumber(service.getCommunityId(),"WHATSAPP".equalsIgnoreCase(service.getServiceType())
						? service.getFromNumber().replace("whatsapp:", "")
						: service.getFromNumber());
				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setChannel("WhatsApp");
				if (user == null) {
					user = new User();
					user.setCommunityId(service.getCommunityId());
					user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));

					user.setCommunicationDetails(communicationDetails);
					Profile profile = new Profile();
					profile.setPhoneNumber("WHATSAPP".equalsIgnoreCase(service.getServiceType())
							? service.getFromNumber().replace("whatsapp:", "")
							: service.getFromNumber());
					user.setProfile(profile);
					// need to make it dynamic.. this is temp code
					user.setRoleId(Long.valueOf(4));
					user.setRoleType("GuestUser");
					userService.updateUser(user);

				} else {
					if (!user.getCommunicationDetailLst().stream().filter(o -> "WhatsApp".equals(o.getChannel()))
							.findFirst().isPresent()) {
						user.getCommunicationDetailLst().add(communicationDetails);
						userService.updateUser(user);
					}
				}
				service.setUserId(
						user != null ? user.getId() : Long.valueOf(service.getFromNumber().replace("whatsapp:+", "")));
			}
			
			service = caseSetSurveyService.create(service);
		}
		return service;

	}
}
