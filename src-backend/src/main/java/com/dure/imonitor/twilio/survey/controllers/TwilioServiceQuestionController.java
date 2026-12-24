package com.dure.imonitor.twilio.survey.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.twilio.survey.util.QuestionBuilder;
import com.dure.imonitor.twilio.survey.util.TwilioSMSQuestionServiceBuilder;
import com.dure.imonitor.twilio.survey.util.TwilioVoiceQuestionServiceBuilder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RestController
public class TwilioServiceQuestionController {
	@Autowired
	private CaseSetService caseSetService;

	@Value("${server.servlet.contextPath}")
	 String contextPath;
	/**
	 * End point that returns the appropriate question response based on the
	 * parameters it receives
	 */
	@RequestMapping(value = "/service/question", method = { RequestMethod.GET,
			RequestMethod.POST }, produces = "application/xml")
	public void show(HttpServletRequest request, HttpServletResponse response) throws Exception {

		CaseSetForService service = caseSetService.getCaseSetServiceById(Long.parseLong(request.getParameter("service"))).get();
		
			QuestionResponse currentQuestion = service.getQuestionResponse()
					.get(Integer.parseInt(request.getParameter("question")));

			// survey.getQuestionByNumber(Integer.parseInt(request.getParameter("question")));
			QuestionBuilder builder = getQuestionHandler(service, currentQuestion, request);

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

	private QuestionBuilder getQuestionHandler(CaseSetForService service, QuestionResponse currentQuestion,
			HttpServletRequest request) {
		if (isVoiceRequest(request)) {
			return new TwilioVoiceQuestionServiceBuilder(service, currentQuestion,contextPath);
		} else {
			createSessionForQuestion(request, currentQuestion);
			return new TwilioSMSQuestionServiceBuilder(currentQuestion);
		}
	}

	private boolean isVoiceRequest(HttpServletRequest request) {
		return request.getParameter("MessageSid") == null;
	}
}
