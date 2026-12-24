package com.dure.imonitor.twilio.survey.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.twilio.survey.util.QuestionBuilder;
import com.dure.imonitor.twilio.survey.util.TwilioSMSQuestionBuilder;
import com.dure.imonitor.twilio.survey.util.TwilioVoiceQuestionBuilder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RestController
public class TwilioQuestionController {
	@Autowired
	private CaseSetSurveyService surveyService;

	@Value("${server.servlet.contextPath}")
	 String contextPath;
	/**
	 * End point that returns the appropriate question response based on the
	 * parameters it receives
	 */
	@RequestMapping(value = "/survey/question", method = { RequestMethod.GET,
			RequestMethod.POST }, produces = "application/xml")
	public void show(HttpServletRequest request, HttpServletResponse response) throws Exception {

		CaseSetSurvey survey = surveyService.getCaseSetSurveyById(Long.parseLong(request.getParameter("survey"))).get();
		
			QuestionResponse currentQuestion = survey.getQuestionResponse()
					.get(Integer.parseInt(request.getParameter("question")));

			// survey.getQuestionByNumber(Integer.parseInt(request.getParameter("question")));
			QuestionBuilder builder = getQuestionHandler(survey, currentQuestion, request);

			if (currentQuestion != null) {
				response.getWriter().print(builder.build());
			} else {
				response.getWriter().print(builder.buildNoMoreQuestions());
			}
		
		response.setContentType("application/xml");
	}

	private void createSessionForQuestion(HttpServletRequest request, QuestionResponse currentQuestion) {
		if (currentQuestion == null) {
			return;
		}
		HttpSession session = request.getSession(true);
		session.setAttribute("questionId", currentQuestion.getId());
	}

	private QuestionBuilder getQuestionHandler(CaseSetSurvey survey, QuestionResponse currentQuestion,
			HttpServletRequest request) {
		if (isVoiceRequest(request)) {
			return new TwilioVoiceQuestionBuilder(survey, currentQuestion,contextPath);
		} else {
			createSessionForQuestion(request, currentQuestion);
			return new TwilioSMSQuestionBuilder(currentQuestion);
		}
	}

	private boolean isVoiceRequest(HttpServletRequest request) {
		return request.getParameter("MessageSid") == null;
	}
}
