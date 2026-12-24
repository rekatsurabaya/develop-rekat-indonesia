package com.dure.imonitor.twilio.survey.models;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
public class TwilioRequestResponse {
	@JsonInclude(Include.NON_NULL)
	private String ErrorCode;
	@JsonInclude(Include.NON_NULL)
	private String SmsSid;
	@JsonInclude(Include.NON_NULL)
	private String SmsStatus;
	@JsonInclude(Include.NON_NULL)
	private String MessageStatus;
	@JsonInclude(Include.NON_NULL)
	private String To;
	@JsonInclude(Include.NON_NULL)
	private String MessagingServiceSid;
	@JsonInclude(Include.NON_NULL)
	private String MessageSid;
	@JsonInclude(Include.NON_NULL)
	private String AccountSid;
	@JsonInclude(Include.NON_NULL)
	private String From;
	@JsonInclude(Include.NON_NULL)
	private String TranscriptionText;
	@JsonInclude(Include.NON_NULL)
	private String Body;
	@JsonInclude(Include.NON_NULL)
	private String Digits;
	@JsonInclude(Include.NON_NULL)
	private String RecordingUrl;
	@JsonInclude(Include.NON_NULL)
	private String text;
	@JsonInclude(Include.NON_NULL)
	private String CallSid;
	@JsonInclude(Include.NON_NULL)
	private String surveyFrom;
	@JsonInclude(Include.NON_NULL)
	private Long userId;
	@JsonInclude(Include.NON_NULL)
	private Long caseSurveyId;
	@JsonInclude(Include.NON_NULL)
	private String communityId;
	@JsonInclude(Include.NON_NULL)
	private Long sectionId;
	@JsonInclude(Include.NON_NULL)
	private List<String> phoneNumbers;
	@JsonInclude(Include.NON_NULL)
	private String surveyType;
	@JsonInclude(Include.NON_NULL)
	private Long language = 1L;
	@JsonInclude(Include.NON_NULL)
	MultipartFile file;
	@JsonInclude(Include.NON_NULL)
	private String temp;
	@JsonInclude(Include.NON_NULL)
	private String channel;
	@JsonInclude(Include.NON_NULL)
	private Long serviceId;
	@JsonInclude(Include.NON_NULL)
	private String serviceType;
	@JsonInclude(Include.NON_NULL)
	private Long questionId;
	@JsonInclude(Include.NON_NULL)
	private String longitude;
	@JsonInclude(Include.NON_NULL)
	private String latitude;

}
