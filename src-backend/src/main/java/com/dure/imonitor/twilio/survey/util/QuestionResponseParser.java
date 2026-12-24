package com.dure.imonitor.twilio.survey.util;

import java.util.Date;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.twilio.survey.models.Response;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.user.pojo.RegistrationInfo;

/**
 * Class returns the appropriate Response model when you call the parse() method
 */
public class QuestionResponseParser {
	private QuestionResponse question;
	private RegistrationInfo registrationInfoQuestion;
	private TwilioRequestResponse twilioRequest;

	public QuestionResponseParser(QuestionResponse question, TwilioRequestResponse twilioRequest) {
		this.question = question;
		this.twilioRequest = twilioRequest;
	}

	public QuestionResponseParser(RegistrationInfo registrationInfoQuestion, TwilioRequestResponse twilioRequest) {
		this.registrationInfoQuestion = registrationInfoQuestion;
		this.twilioRequest = twilioRequest;
	}
	
	public Response parse() {
		String content = "";
		if (hasTextContent()) {
			if (isValidTranscription())
				content = twilioRequest.getRecordingUrl();
			else
				content = twilioRequest.getTranscriptionText();
		} else {
			content = twilioRequest.getDigits();
		}

	
		if (isSMS()) {
			content = twilioRequest.getBody();
		}

		return new Response((content==""||content==null)?twilioRequest.getBody():content,  isSMS() ? twilioRequest.getMessageSid() : twilioRequest.getCallSid(), question.getId(), new Date());
		// return buildResponse(contentKey);
	}

	public Response parseRegistrationQuestion() {
		String content = "";
		if (hasTextContentRegistrationQuestion()) {
			if (isValidTranscription())
				content = twilioRequest.getRecordingUrl();
			else
				content = twilioRequest.getTranscriptionText();
		} else {
			content = twilioRequest.getDigits();
		}

	
		if (isSMSRegistrationQuestion()) {
			content = twilioRequest.getBody();
		}

		return new Response((content==""||content==null)?twilioRequest.getBody():content,  isSMS() ? twilioRequest.getMessageSid() : twilioRequest.getCallSid(), Long.valueOf(String.valueOf(registrationInfoQuestion.getQuestionId())), new Date());
		// return buildResponse(contentKey);
	}

	private boolean isValidTranscription() {
		return twilioRequest.getTranscriptionText() == null;
	}

	private boolean hasTextContentRegistrationQuestion() {
		return "text".equals(registrationInfoQuestion.getQuestionType());
	}

	private boolean isSMS() {
		return twilioRequest.getMessageSid() != null || twilioRequest.getMessagingServiceSid()!=null;
	}
	
	private boolean hasTextContent() {
		return "text".equals(question.getType());
	}
	
	private boolean isSMSRegistrationQuestion() {
		return twilioRequest.getMessageSid() != null || twilioRequest.getMessagingServiceSid()!=null;
	}
	
	



}
