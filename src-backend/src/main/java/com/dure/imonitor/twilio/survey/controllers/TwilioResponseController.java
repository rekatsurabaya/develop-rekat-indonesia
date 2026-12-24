package com.dure.imonitor.twilio.survey.controllers;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.twilio.survey.models.Response;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.twilio.survey.models.TwilioSelectOption;
import com.dure.imonitor.twilio.survey.services.TwilioSurveyService;
import com.dure.imonitor.twilio.survey.util.QuestionResponseParser;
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
public class TwilioResponseController {

	@Autowired
	CaseSetSurveyService caseSetSurveyService;
	@Autowired
	SurveyService surveyService;
	@Value("${server.servlet.contextPath}")
	private String contextPath;
	@Autowired
	private TwilioSurveyService twilioService;
	@Autowired
	private UserService userService;

	public TwilioResponseController() {
	}

	/**
	 * End point that saves a question response and redirects the call to the next
	 * question, if one is available.
	 */
	@PostMapping("/save_response")
	public void save(HttpServletResponse response, HttpServletRequest request, TwilioRequestResponse twilioRequest)
			throws Exception {
		PrintWriter responseWriter = response.getWriter();
		CaseSetSurvey survey = caseSetSurveyService
				.getCaseSetSurveyById(Long.parseLong(request.getParameter("surveyId"))).get();
		
		System.out.println("Method 1");

		QuestionResponse currentQuestion = survey.getQuestionResponse()
				.get(Integer.parseInt(request.getParameter("qid")));
//		if(survey.getIsAboutToFinish()) {
//			currentQuestion = survey.getQuestionResponse()
//					.get(Integer.parseInt(request.getParameter("qid"))-1);
//			twilioRequest.setBody(currentQuestion.getResponse().getValue()!=null && currentQuestion.getResponse().getValue().size()>0? currentQuestion.getResponse().getValue().getString(0):"");
//		}
		if (!survey.getIsAboutToFinish() && !(survey.getQuestionIndex() >= survey.getQuestionResponse().size()))
			survey = persistResponse(survey, currentQuestion,
					new QuestionResponseParser(currentQuestion, twilioRequest).parse(),
					Integer.parseInt(request.getParameter("qid")));
		else {
			if (!(survey.getQuestionIndex() >= survey.getQuestionResponse().size())) {
				// survey.setQuestionIndex(survey.getQuestionIndex() + 1);
				survey.setIsAboutToFinish(false);
				survey = caseSetSurveyService.create(survey);
			}
		}

		if (survey.getQuestionIndex() >= survey.getQuestionResponse().size()) {
			// Update select option to inactive
			TwilioSelectOption selectOption = twilioService.findSelectedOption(twilioRequest.getFrom(), "WHATSAPP");
			if (selectOption != null) {
				selectOption.setIsActive(false);
				twilioService.createSelectedOption(selectOption);
			}
			String message = "Thank you! We have already received your response for the day.";

			if (request.getParameter("MessageSid") != null) {
				responseWriter.print(QuestionResponseTwiMLUtil.messagingResponse(message));
			} else {
				responseWriter.print(QuestionResponseTwiMLUtil.voiceResponse(message, survey.getSurveyFrom()));
			}
		} else {

			CountDownLatch siteWasRenderedLatch = new CountDownLatch(1);
			if (Integer.parseInt(request.getParameter("qid")) == 9) {

				siteWasRenderedLatch.await(30, TimeUnit.SECONDS);
				RequestDispatcher dispatcher = request.getServletContext().getRequestDispatcher(
						"/v1.0/aboutToCompleteSurvey?communityId=" + twilioRequest.getCommunityId());
				dispatcher.forward(request, response);
			} else {
				siteWasRenderedLatch.await(4, TimeUnit.SECONDS);
				responseWriter
						.print(QuestionResponseTwiMLUtil.redirect(survey.getQuestionIndex(), survey, contextPath));
			}
		}

		response.setContentType("application/xml");
	}

	private CaseSetSurvey persistResponse(CaseSetSurvey survey, QuestionResponse question, Response questionResponse,
			int currentquetionIndex) {
		if (questionResponse != null && questionResponse.getResponse() != null) {
			JSONArray array = new JSONArray();
			array.add(questionResponse.getResponse());
			survey.setIsActive(true);

			if (survey.getQuestionIndex() <= survey.getQuestionResponse().size()) {
				survey.getQuestionResponse().get(survey.getQuestionIndex())
						.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
				survey.getQuestionResponse().get(survey.getQuestionIndex()).getSelectedOption()
						.add("option_" + questionResponse.getResponse());
			}

			List<SurveySectionQuestions> surveyQuestions = surveyService
					.getSurveySectionQuestionsBySurveySectionQuestionId(survey.getCommunityId(), survey.getSectionId(),
							survey.getSurveyId(), question.getSurveySectionQuestionId());

			if (surveyQuestions != null && !surveyQuestions.isEmpty())
				for (SurveySectionQuestions surQuestion : surveyQuestions)
					for (Map.Entry<String, String> entry : surQuestion.getOptionMap().entrySet())

						if (survey.getQuestionResponse().get(survey.getQuestionIndex()).getSelectedOption().size() > 0
								&& survey.getQuestionResponse().get(survey.getQuestionIndex()).getSelectedOption()
										.get(0).equalsIgnoreCase(entry.getKey())) {
							array = new JSONArray();
							array.add(entry.getKey());
							survey.getQuestionResponse().get(survey.getQuestionIndex())
									.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
						}
			survey.setQuestionIndex(survey.getQuestionIndex() + 1);
			List<QuestionResponse> dependentQuestions = new ArrayList<QuestionResponse>();

			/** creates the question response on the db */
			if (question.getSurveySectionQuestionId() != null) {
				List<SurveyDependentQuestions> surveyDependentQuestions = caseSetSurveyService
						.getSurveyDependentQuestionsByQuestionId(question.getSurveySectionQuestionId(),
								survey.getLanguageId());

				for (SurveyDependentQuestions deptQuestion : surveyDependentQuestions) {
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
						response.setOptionMap(deptQuestion.getOptionMap());
						response.setTitle(deptQuestion.getTitle());
						response.setType("numeric");
						// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
						dependentQuestions.add(response);
						survey.getQuestionResponse().add(survey.getQuestionIndex(), response);
					}
				}
//				if (dependentQuestions.size() > 0)
//					survey.getQuestionResponse().get(survey.getQuestionIndex())
//							.setDependentQuestionResponse(dependentQuestions);
			}

			if (currentquetionIndex == 9)
				survey.setIsAboutToFinish(true);

			survey.setEndTime(LocalDateTime.now().toString());

			// if user is null
			// add user id
			if (survey.getUserId() == null) {
				User user = userService.getUserByPhoneNumber(survey.getCommunityId(),
						"WHATSAPP".equalsIgnoreCase(survey.getServiceType())
								? survey.getFromNumber().replace("whatsapp:", "")
								: survey.getFromNumber());
				CommunicationDetails communicationDetails = new CommunicationDetails();
				communicationDetails.setChannel("WhatsApp");
				if (user == null) {
					user = new User();
					user.setCommunityId(survey.getCommunityId());
					user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));

					user.setCommunicationDetails(communicationDetails);
					Profile profile = new Profile();
					profile.setPhoneNumber("WHATSAPP".equalsIgnoreCase(survey.getServiceType())
							? survey.getFromNumber().replace("whatsapp:", "")
							: survey.getFromNumber());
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
				survey.setUserId(
						user != null ? user.getId() : Long.valueOf(survey.getFromNumber().replace("whatsapp:+", "")));
			}
			survey = caseSetSurveyService.create(survey);
		}
		return survey;

	}
}
