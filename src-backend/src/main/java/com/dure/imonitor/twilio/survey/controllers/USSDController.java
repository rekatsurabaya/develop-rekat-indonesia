package com.dure.imonitor.twilio.survey.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.twilio.survey.models.ChannelUserRecords;
import com.dure.imonitor.twilio.survey.models.USSDRequestResponse;
import com.dure.imonitor.twilio.survey.services.ChannelUserRecordsService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
public class USSDController {
	@Autowired
	private ChannelUserRecordsService channelUserRecordsService;

	/**
	 * Calls endpoint; Welcomes a user and redirects to the question controller if
	 * there is a survey to be answered. Otherwise it plays a message and hang up
	 * the call if there is no survey available.
	 */
	@PostMapping(path = "/v1.0/survey/ussd", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
	public void ussd(HttpServletRequest req, HttpServletResponse res, USSDRequestResponse ussdRequest)
			throws Exception {

		String sessionId = ussdRequest.getSessionId();
		String serviceCode = ussdRequest.getServiceCode();
		String phoneNumber = ussdRequest.getPhoneNumber();
		String text = ussdRequest.getText();

		StringBuilder response = new StringBuilder("");

		ChannelUserRecords channelUserRecords = channelUserRecordsService.findByPhoneNumber(phoneNumber,
				ussdRequest.getCommunityId());

		if (channelUserRecords == null) {
			channelUserRecords = new ChannelUserRecords();
			channelUserRecords.setPhoneNumber(phoneNumber);
			channelUserRecords.getChannels().add("USSD");
			channelUserRecords.setCommunityId(ussdRequest.getCommunityId());
			channelUserRecords.setId(SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME));
			channelUserRecords = channelUserRecordsService.save(channelUserRecords);
		} else if (channelUserRecords != null && !channelUserRecords.getChannels().contains("USSD")) {
			channelUserRecords.getChannels().add("USSD");
			channelUserRecords = channelUserRecordsService.save(channelUserRecords);
		}

	}
}
