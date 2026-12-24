package com.dure.imonitor.community.response;

import java.util.List;

import com.dure.imonitor.community.pojo.MedicineDetails;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApplicantDailyJobDetailsResponse {


	private Long dailyJobId;
	
	private Long userId;
	
	private Long adherenceJobId;  
	
	//private String fcmId;

	//private Long treatmentId;
	
	private String treatmentName;
	
	private List<MedicineDetails> medicineDetails;

	private String comment;
	
	private String timeDuration;
	
	private String executionDate;

	//private Boolean isTriggered;
	
	//private Boolean isExecuted;
}
