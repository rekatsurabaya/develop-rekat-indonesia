//package com.dure.imonitor.twilio.survey.controllers;
//
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.dure.imonitor.core.utils.SequenceGenerator;
//import com.dure.imonitor.twilio.survey.models.Question;
//import com.dure.imonitor.twilio.survey.models.Response;
//import com.dure.imonitor.twilio.survey.models.Survey;
//import com.dure.imonitor.twilio.survey.models.USSDRequestResponse;
//import com.dure.imonitor.twilio.survey.services.TwilioSurveyService;
//
//@RestController
//public class USSDMalawiController {
//	@Autowired
//	private TwilioSurveyService surveyService;
//
//
//	/**
//	 * Calls endpoint; Welcomes a user and redirects to the question controller if
//	 * there is a survey to be answered. Otherwise it plays a message and hang up
//	 * the call if there is no survey available.
//	 */
//	@PostMapping(path = "/v1.0/survey/ussdMalawi", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
//	public String call(HttpServletRequest req, HttpServletResponse res, USSDRequestResponse ussdRequest)
//			throws Exception {
//
//		String sessionId = ussdRequest.getSessionId();
//		String serviceCode = ussdRequest.getServiceCode();
//		String phoneNumber = ussdRequest.getPhoneNumber();
//		String text = ussdRequest.getText();
//
//		StringBuilder response = new StringBuilder("");
//
//		if (text.isEmpty()) {
//			// This is the first request. Note how we start the response with CON
//
//			Survey lastSurvey = surveyService.findByFromNumber(phoneNumber, "USSD", "MALAWI");
//
//			lastSurvey = insertSurveyIntoDb(lastSurvey != null ? lastSurvey
//					: new Survey("Test survey", new Date(), phoneNumber, "USSD", serviceCode));
//
//			response.append("CON " + lastSurvey.getQuestions().get(lastSurvey.getQuestionIndex()).getBody());
//			lastSurvey.setQuestionIndex(1);
//			surveyService.create(lastSurvey);
//
//		} else {
//			// Business logic for first level response
//			Survey survey = surveyService.findByFromNumber(phoneNumber, "USSD", "MALAWI");
//
//			getUSSDResponse(response, survey, text);
//
//		}
//
//		return response.toString();
//	}
//
//	private void getUSSDResponse(StringBuilder response, Survey survey, String text) {
//		survey.getQuestions().get(survey.getQuestionIndex()).getResponses()
//				.add(new Response(text, survey.getSessionId(), null, null));
//		if (survey.getQuestions().size() < survey.getQuestionIndex()
//				&& survey.getQuestions().get(survey.getQuestionIndex()).getBody() == null
//				&& !"numeric".equalsIgnoreCase(survey.getQuestions().get(survey.getQuestionIndex()).getType()))
//			response.append("END Thank you for completing the survey");
//		else {
//			response.append("CON " + survey.getQuestions().get(survey.getQuestionIndex()).getBody());
//			survey.setQuestionIndex(survey.getQuestionIndex() + 1);
//			surveyService.create(survey);
//		}
//	}
//
//
//	private Survey insertSurveyIntoDb(Survey survey) {
//		List<Question> questions = new ArrayList<Question>();
//
//		if (survey.getId() == 0)
//			survey.setId(SequenceGenerator.generateSequence(Survey.SEQUENCE_NAME));
//
//		questions.add(new Question(
//				"Takulandirani ku kafukufuku wa Smartnet – tathokoza kaamba kotenga nawo gawo mu kafukufuku woyambilira yemwenso takwaniritsa kupereka mphoto zoposa 1000. Chonde tsatirani malangizo otsatirawa.  Dziwani kuti potenganawo gawo mu kafukufukuyi muli ndi mwai opata mphoto. Pamodzi titha kugonjetsa malungo. Sindikizani 1 kuti mupitirize",
//				"numeric", survey.getId(), new Date()));
//		questions.add(new Question(
//				". Chonde lembani ma nambala anai omwe ali pamwamba, kumanja kwa ka pepala komwe kali pa neti yanu.\r\n"
//						+ "Mukatero, sindikizani #",
//				"numeric", survey.getId(), new Date()));
//		questions.add(new Question("Chonde lembani zaka zanu.\r\n" + "Mukatero, sindikizani #.", "numeric",
//				survey.getId(), new Date()));
//		questions.add(
//				new Question("Ngati ndinu wa mamuna sindikizani 1, ndipo ngati muli wa mkazi sindikizani 2\r\n" + "",
//						"numeric", survey.getId(), new Date()));
//
//		questions.forEach(newQuestion -> {
//			newQuestion.setId(SequenceGenerator.generateSequence(Question.SEQUENCE_NAME));
//		});
//		survey.setQuestionIndex(0);
//		survey.setQuestions(questions);
//		surveyService.create(survey);
//		return survey;
//	}
//}
