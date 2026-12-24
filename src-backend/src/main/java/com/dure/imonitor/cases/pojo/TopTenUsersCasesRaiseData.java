package com.dure.imonitor.cases.pojo;

import java.util.Date;

import lombok.Data;

@Data
public class TopTenUsersCasesRaiseData {

	private Long userId;
	private Date onboardingDate;
	private Integer casesRaise;
	private Date lastCaseRaised;
}
