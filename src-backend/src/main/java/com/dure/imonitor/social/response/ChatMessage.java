package com.dure.imonitor.social.response;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@SuppressWarnings("serial")
@JsonIgnoreProperties(ignoreUnknown = true, value = { "hibernateLazyInitializer", "handler" })
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class ChatMessage implements Serializable {

	private String From;
	private String To;
	private String Body;
	private String MessageSid;
	private String SmsMessageSid;
	private String NumMedia;
	private String SmsSid;
	private String SmsStatus;
	private String NumSegments;
	private String AccountSid;
	private String ApiVersion;
	private String Latitude;
	private String Longitude;

	@JsonProperty("Latitude")
	public String getLatitude() {
		return Latitude;
	}

	public void setLatitude(String latitude) {
		Latitude = latitude;
	}

	@JsonProperty("Longitude")
	public String getLongitude() {
		return Longitude;
	}

	public void setLongitude(String longitude) {
		Longitude = longitude;
	}

	@JsonProperty("MessageSid")
	public String getMessageSid() {
		return MessageSid;
	}

	public void setMessageSid(String messageSid) {
		MessageSid = messageSid;
	}

	@JsonProperty("From")
	public String getFrom() {
		return From;
	}

	public void setFrom(String from) {
		From = from;
	}

	@JsonProperty("Body")
	public String getBody() {
		return Body;
	}

	public void setBody(String body) {
		Body = body;
	}

	@JsonProperty("To")
	public String getTo() {
		return To;
	}

	public void setTo(String to) {
		To = to;
	}

	@JsonProperty("SmsMessageSid")
	public String getSmsMessageSid() {
		return SmsMessageSid;
	}

	public void setSmsMessageSid(String smsMessageSid) {
		SmsMessageSid = smsMessageSid;
	}

	@JsonProperty("NumMedia")
	public String getNumMedia() {
		return NumMedia;
	}

	public void setNumMedia(String numMedia) {
		NumMedia = numMedia;
	}

	@JsonProperty("SmsSid")
	public String getSmsSid() {
		return SmsSid;
	}

	public void setSmsSid(String smsSid) {
		SmsSid = smsSid;
	}

	@JsonProperty("SmsStatus")
	public String getSmsStatus() {
		return SmsStatus;
	}

	public void setSmsStatus(String smsStatus) {
		SmsStatus = smsStatus;
	}

	@JsonProperty("NumSegments")
	public String getNumSegments() {
		return NumSegments;
	}

	public void setNumSegments(String numSegments) {
		NumSegments = numSegments;
	}

	@JsonProperty("AccountSid")
	public String getAccountSid() {
		return AccountSid;
	}

	public void setAccountSid(String accountSid) {
		AccountSid = accountSid;
	}

	@JsonProperty("ApiVersion")
	public String getApiVersion() {
		return ApiVersion;
	}

	public void setApiVersion(String apiVersion) {
		ApiVersion = apiVersion;
	}

	public String getFromPhoneNumber() {
		String phoneNumber = "";
		if (getFrom() != null && getFrom().length() > 0) {
			phoneNumber = getFrom().replace("whatsapp:", "");
		}
		return phoneNumber;
	}

	public String getToPhoneNumber() {
		String phoneNumber = "";
		if (getTo() != null && getTo().length() > 0) {
			phoneNumber = getTo().replace("whatsapp:", "");
		}
		return phoneNumber;
	}
}
