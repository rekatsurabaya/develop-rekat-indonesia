package com.dure.imonitor.cases.response;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetCaseListUsingStatusForDashboardResponse {
	private long id;
	private String status;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date date;
	
	private long applicantId;
	private String location;
	private String category;
	private String gender;
	private String age;
	private String keyPop;
	private String township;
}
