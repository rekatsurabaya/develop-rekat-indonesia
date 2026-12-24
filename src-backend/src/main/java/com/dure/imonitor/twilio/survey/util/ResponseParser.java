package com.dure.imonitor.twilio.survey.util;

import java.util.Date;

import com.dure.imonitor.twilio.survey.models.Question;
import com.dure.imonitor.twilio.survey.models.Response;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;

/**
 * Class returns the appropriate Response model when you call the parse() method
 */
public class ResponseParser {
	private Question question;
	private TwilioRequestResponse twilioRequest;

	public ResponseParser(Question question, TwilioRequestResponse twilioRequest) {
		this.question = question;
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

		return new Response(content,  isSMS() ? twilioRequest.getMessageSid() : twilioRequest.getCallSid(), question.getId(), new Date());
		// return buildResponse(contentKey);
	}

	private boolean isValidTranscription() {
		return twilioRequest.getTranscriptionText() == null;
	}

	private boolean hasTextContent() {
		return "text".equals(question.getType());
	}

	private boolean isSMS() {
		return twilioRequest.getMessageSid() != null || twilioRequest.getMessagingServiceSid()!=null;
	}



}
