package com.dure.imonitor.community.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OverviewResponseWithGlobalFilters {

	private long numberOfUsersWhoRaiseCase;
	private long numberOfApplicants;
	private long numberOfApplicantAndGuestUsers;
	private long totalCaseRaised;
	private long totalCaseResolved;
	private long numberOfApplicantsDateWise;
	private long numberOfApplicantAndGuestUsersDateWise;
	private long numberOfIndexUsers;
	private long numberOfHCCUsers;
	private Map<String, Integer> totalCaseRaisedIndicatorWise;
	private Map<String, Integer> totalCaseResolvedIndicatorWise;
	private Map<String, Integer> totalCaseRaisedIndicatorDateWise;
	private Map<String, Integer> totalCaseResolvedIndicatorDateWise;

}
