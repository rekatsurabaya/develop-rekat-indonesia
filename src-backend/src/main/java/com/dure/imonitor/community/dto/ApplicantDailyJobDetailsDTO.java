package com.dure.imonitor.community.dto;

import java.util.List;

import com.dure.imonitor.community.pojo.MedicineDetails;
import com.dure.imonitor.core.dto.BaseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApplicantDailyJobDetailsDTO extends BaseDTO{
	

	private Long id;

	private Long userId;
	
	private String fcmId;

	private Long jobId;
	
	private Long treatmentId;
	
	private String treatmentName;
	
	private Long adherenceJobId;  
	
	private List<MedicineDetails> medicineDetails;

	private String comments;
	
	private Double timeDuration;
	
	private String executionDate;

	private Boolean isTriggered;
	
	private Boolean isExecuted;
	
	private Boolean isactive;

}