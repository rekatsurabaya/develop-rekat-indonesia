package com.dure.imonitor.cases.response;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetReportLineListDataResponse {


	@JsonProperty
	private Long caseId;

	@JsonProperty
	private Long userId;
	
	private String healthWorkerUsername;
	
	private Long healthWorkerId;
	
	@JsonFormat(pattern = "dd-MMM-yyyy")
	private Date reportedDate;
	
	private String caseStatus;
	
	private Date validationDate;
	
	private Date caseClosureDate;
	
	private String reportedChallenge;
	
	private List<String> indicatorName;
	
	private List<String> aaaqIndicator;
	
	private List<String> socialIndicator;
	
	private String cascadeIndicator;
	
	private Long indicatorCount;
	
	private String facility;
	
	private String channeltype;
	
	private RegistrationInfoList registrationInfoList;
	
	private LocationDetails locationDetails;
	
	private LocationDetails userRegLocationDetails;

}
