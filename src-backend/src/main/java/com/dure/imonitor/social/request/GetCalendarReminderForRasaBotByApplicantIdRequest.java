package com.dure.imonitor.social.request;

import lombok.Data;

@Data
public class GetCalendarReminderForRasaBotByApplicantIdRequest {

	private String communityId;
	private Long applicantId;
}
