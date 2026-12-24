package com.dure.imonitor.twilio.survey.util;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.twilio.twiml.Gather;
import com.twilio.twiml.Method;
import com.twilio.twiml.Record;

public class RecordFactory {


	public static Record record(CaseSetSurvey question, String contextPath) {
		if ("MALAWI".equalsIgnoreCase(question.getSurveyFrom()))
			return new Record.Builder()
					.action(contextPath + "/save_response?surveyId=" + question.getId() + "&qid="
							+ question.getId())
					.method(Method.POST).transcribe(true).transcribeCallback(contextPath
							+ "/save_response?surveyId=" + question.getId() + "&qid=" + question.getQuestionIndex())
					.maxLength(60).build();
		else
			return new Record.Builder()
					.action(contextPath + "/save_response?surveyId=" + question.getId() + "&qid="
							+ question.getId())
					.method(Method.POST).transcribe(true).transcribeCallback(contextPath
							+ "/save_response?surveyId=" + question.getId() + "&qid=" + question.getQuestionIndex())
					.maxLength(60).build();
	}

	public static Gather gather(CaseSetSurvey question, String contextPath) {
		if ("MALAWI".equalsIgnoreCase(question.getSurveyFrom()))
			return new Gather.Builder().action(contextPath + "/save_response?surveyId=" + question.getId()
					+ "&qid=" + question.getQuestionIndex()).method(Method.POST).finishOnKey("#").build();
		else
			return new Gather.Builder().action(contextPath + "/save_response?surveyId=" + question.getId()
					+ "&qid=" + question.getQuestionIndex()).method(Method.POST).finishOnKey("#").build();
	}

}
