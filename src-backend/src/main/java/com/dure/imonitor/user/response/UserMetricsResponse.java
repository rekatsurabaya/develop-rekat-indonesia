package com.dure.imonitor.user.response;

import lombok.Data;

@Data
public class UserMetricsResponse {
	  private long onboardedCount;     // GuestUser + Applicant
	    private long registeredCount;    // Applicant
	    private long resolvedCaseCount;  

}
