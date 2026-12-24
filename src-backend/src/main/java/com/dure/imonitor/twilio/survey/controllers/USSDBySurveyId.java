package com.dure.imonitor.twilio.survey.controllers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.service.SurveyService;
import com.dure.imonitor.twilio.survey.models.USSDRequestResponse;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.sf.json.JSONArray;

@RestController
public class USSDBySurveyId {
	private static final Logger logger = LogManager.getLogger(USSDBySurveyId.class);
	@Autowired
	private CaseSetSurveyService caseSetSurveyService;
	@Autowired
	SurveyService surveyService;
	@Autowired
	private SurveyService service;
	@Autowired
	private UserService userService;

	/**
	 * Calls endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. Otherwise it plays a message and hang up
	 * the call if there is no survey available.
	 */
	@PostMapping(path = "/v1.0/survey/ussdBySurveyId", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
	public String call(HttpServletRequest req, HttpServletResponse res, USSDRequestResponse ussdRequest)
			throws Exception {
		//logger.info("Request ----->>>>>>>>>" + ussdRequest);
		logger.info("USSDBySurveyId call");
		String serviceCode = ussdRequest.getServiceCode();
		String phoneNumber = ussdRequest.getPhoneNumber();
		String text = ussdRequest.getText();
		ussdRequest.setSurveyFrom(serviceCode);
		StringBuilder response = new StringBuilder("");
		List<CaseSetSurvey> lastServiceOptional = caseSetSurveyService.getCaseSetSurveyByFromNumber(phoneNumber,
				"USSD", "INCOMPLETE");
		CaseSetSurvey survey = lastServiceOptional.size()>0 ? lastServiceOptional.get(0) : null;
		if (text.isEmpty()) {
			// This is the first request. Note how we start the response with CON

			if (survey == null) {
				survey = insertSurveyIntoDbTest(ussdRequest,
						survey != null ? survey : (CaseSetSurvey) new CaseSetSurvey());
			}

			response.append("CON " + survey.getQuestionResponse().get(survey.getQuestionIndex()).getQuestion());

			// getUSSDResponse(response, survey, text);

		} else {
//			logger.info("question index"+survey.getQuestionIndex());
//			logger.info("question size"+ survey.getQuestionResponse().size());
			if (survey.getQuestionResponse().size() > survey.getQuestionIndex()) {
				survey.getQuestionResponse().get(survey.getQuestionIndex());

				JSONArray array = new JSONArray();
				array.add(StringUtils.substringAfterLast(text, "*"));
				survey.setIsActive(true);

				if (survey.getQuestionIndex() <= survey.getQuestionResponse().size()) {
					survey.getQuestionResponse().get(survey.getQuestionIndex())
							.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
					survey.getQuestionResponse().get(survey.getQuestionIndex()).getSelectedOption()
							.add("option_" + (text.contains("*") ? StringUtils.substringAfterLast(text, "*") : text));
				}

//			List<SurveySectionQuestions> surveyQuestions = surveyService
//					.getSurveySectionQuestionsBySurveySectionQuestionId(survey.getCommunityId(), survey.getSectionId(),
//							survey.getSurveyId(), survey.getQuestionResponse().get(survey.getQuestionIndex()).getSurveySectionQuestionId());

				if (survey.getQuestionResponse().get(survey.getQuestionIndex()).getOptionMap() != null
						&& !survey.getQuestionResponse().get(survey.getQuestionIndex()).getOptionMap().isEmpty())
					for (Map.Entry<String, String> entry : survey.getQuestionResponse().get(survey.getQuestionIndex())
							.getOptionMap().entrySet())
						if (survey.getQuestionResponse().get(survey.getQuestionIndex()).getSelectedOption().size() > 0
								&& survey.getQuestionResponse().get(survey.getQuestionIndex()).getSelectedOption()
										.get(0).equalsIgnoreCase(entry.getKey())) {
							array = new JSONArray();
							array.add(entry.getKey());
							survey.getQuestionResponse().get(survey.getQuestionIndex())
									.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
						}

				List<QuestionResponse> dependentQuestions = new ArrayList<QuestionResponse>();

				/** creates the question response on the db */
				if (survey.getQuestionResponse().get(survey.getQuestionIndex()).getSurveySectionQuestionId() != null) {
					List<SurveyDependentQuestions> surveyDependentQuestions = caseSetSurveyService
							.getSurveyDependentQuestionsByQuestionId(survey.getQuestionResponse()
									.get(survey.getQuestionIndex()).getSurveySectionQuestionId(),
									survey.getLanguageId());

					for (SurveyDependentQuestions deptQuestion : surveyDependentQuestions) {
						if ((deptQuestion.getSelectedOption().toString()).contains(survey.getQuestionResponse()
								.get(survey.getQuestionIndex()).getSelectedOption().get(0))) {
							QuestionResponse qstResponse = new QuestionResponse();
							qstResponse.setDescription(deptQuestion.getQuestion());
							String serviceStr = deptQuestion.getQuestion();
							AtomicLong ordinal = new AtomicLong(1);
							for (Map.Entry<String, String> entry : deptQuestion.getOptionMap().entrySet()) {
								serviceStr = serviceStr != null
										? serviceStr + " \n" + ordinal.getAndIncrement() + " " + entry.getValue()
										: ordinal.getAndIncrement() + " " + entry.getValue();
							}
							qstResponse.setId(deptQuestion.getSubQuestionId());
							qstResponse.setQuestion(serviceStr);
							qstResponse.setOptionMap(deptQuestion.getOptionMap());
							qstResponse.setTitle(deptQuestion.getTitle());
							qstResponse.setType(deptQuestion.getType());
							// response.setSurveySectionQuestionId(deptQuestion.getQuestionId());
							dependentQuestions.add(qstResponse);
							survey.getQuestionResponse().add(survey.getQuestionIndex() + 1, qstResponse);
						}
					}

				}

				survey.setEndTime(LocalDateTime.now().toString());
				survey = caseSetSurveyService.create(survey);
			}
			survey.setQuestionIndex(survey.getQuestionIndex() + 1);
			caseSetSurveyService.create(survey);
			getUSSDResponse(response, survey, text);

		}

		return response.toString();
	}

	private void getUSSDResponse(StringBuilder response, CaseSetSurvey survey, String text) {
//		logger.info("question index"+survey.getQuestionIndex());
//		logger.info("question size"+ survey.getQuestionResponse().size());
		if (survey.getQuestionResponse().size() <= survey.getQuestionIndex()) {

			JSONArray array = new JSONArray();
			array.add(StringUtils.substringAfterLast(text, "*"));
			survey.setIsActive(true);

			survey.getQuestionResponse().get(survey.getQuestionIndex() - 1)
					.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
			survey.getQuestionResponse().get(survey.getQuestionIndex() - 1).getSelectedOption()
					.add("option_" + (text.contains("*") ? StringUtils.substringAfterLast(text, "*") : text));

//		List<SurveySectionQuestions> surveyQuestions = surveyService
//				.getSurveySectionQuestionsBySurveySectionQuestionId(survey.getCommunityId(), survey.getSectionId(),
//						survey.getSurveyId(), survey.getQuestionResponse().get(survey.getQuestionIndex()).getSurveySectionQuestionId());

			if (survey.getQuestionResponse().get(survey.getQuestionIndex() - 1).getOptionMap() != null
					&& !survey.getQuestionResponse().get(survey.getQuestionIndex() - 1).getOptionMap().isEmpty())
				for (Map.Entry<String, String> entry : survey.getQuestionResponse().get(survey.getQuestionIndex() - 1)
						.getOptionMap().entrySet())
					if (survey.getQuestionResponse().get(survey.getQuestionIndex() - 1).getSelectedOption().size() > 0
							&& survey.getQuestionResponse().get(survey.getQuestionIndex() - 1).getSelectedOption()
									.get(0).equalsIgnoreCase(entry.getKey())) {
						array = new JSONArray();
						array.add(entry.getKey());
						survey.getQuestionResponse().get(survey.getQuestionIndex() - 1)
								.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
					}
			survey.setSurveyStatus("COMPLETED");
			survey.setQuestionIndex(survey.getQuestionIndex() + 1);
			caseSetSurveyService.create(survey);
			response.append("END Thank you for your responses. Our team will get in touch with you shortly.");
		} else {
			response.append("CON " + survey.getQuestionResponse().get(survey.getQuestionIndex()).getQuestion());

		}
	}

	private CaseSetSurvey insertSurveyIntoDbTest(USSDRequestResponse ussdRequest, CaseSetSurvey survey) {

		String surveyName = caseSetSurveyService
				.getMasterSurveyById(ussdRequest.getCaseSurveyId(),
						ussdRequest.getLanguageId() != null ? ussdRequest.getLanguageId() : 1L)
				.get().getName();
		survey.setSurveyName(surveyName != null ? surveyName : "");
		survey.setCommunityId(ussdRequest.getCommunityId());
		survey.setSectionId(ussdRequest.getSectionId());
		survey.setSurveyId(ussdRequest.getCaseSurveyId());
		survey.setFromNumber(ussdRequest.getPhoneNumber());
		survey.setLanguageId(ussdRequest.getLanguageId() != null ? ussdRequest.getLanguageId() : 1L);
		survey.setStartTime(LocalDateTime.now().toString());
		survey.setIsActive(true);

		List<SurveySectionQuestions> surveySectionQuestionsList = service.getSurveySectionQuestionsBySurvey(
				ussdRequest.getCommunityId(), ussdRequest.getSectionId(), survey.getSurveyId(),survey.getLanguageId());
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
				response.setType((sectionQuestions.getOptionMap() != null && sectionQuestions.getOptionMap().size() > 0)
						? "radio"
						: "text");
				response.setSurveySectionQuestionId(sectionQuestions.getSurveySectionQuestionId());

				questions.add(response);
			}
		}
		CommunicationDetails communicationDetails = new CommunicationDetails();
		communicationDetails.setChannel("USSD");
		User user = userService.getUserByPhoneNumber(survey.getCommunityId(),ussdRequest.getPhoneNumber());
		if (user == null) {
			user = new User();
			user.setCommunityId(survey.getCommunityId());
			user.setCommunicationDetails(communicationDetails);
			user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));
			Profile profile = new Profile();
			profile.setPhoneNumber(ussdRequest.getPhoneNumber());
			user.setProfile(profile);
			// need to make it dynamic.. this is temp code
			user.setRoleId(Long.valueOf(4));
			user.setRoleType("GuestUser");
			userService.updateUser(user);

		} else {
			if (!user.getCommunicationDetailLst().stream().filter(o -> "USSD".equals(o.getChannel())).findFirst()
					.isPresent()) {
				user.getCommunicationDetailLst().add(communicationDetails);
				userService.updateUser(user);
			}
		}
		survey.setSurveyStatus("INCOMPLETE");
		survey.setCreatedDate(new Date());
		survey.setQuestionIndex(0);
		survey.setQuestionResponse(questions);
		survey.setSurveyFrom(ussdRequest.getCommunityId());
		survey.setServiceType("USSD");
		survey.setCommunicationDetails(communicationDetails);
		survey.setUserId(user.getId());
		survey.setId(SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME));
		return caseSetSurveyService.create(survey);
	}

}
