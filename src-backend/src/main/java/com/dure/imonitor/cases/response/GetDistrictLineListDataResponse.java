package com.dure.imonitor.cases.response;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDistrictLineListDataResponse {
	
	private String district;
	
	private Integer noOfissuesReported;
	
	private Integer noOfPeopleReported;
	
	private Date lastReportedDate;

}
