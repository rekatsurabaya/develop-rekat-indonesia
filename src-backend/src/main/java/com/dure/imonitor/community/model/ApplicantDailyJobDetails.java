package com.dure.imonitor.community.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.MedicineDetails;
import com.dure.imonitor.core.dto.BaseDocument;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "applicant_daily_jobDetails")
@AllArgsConstructor
@NoArgsConstructor
public class ApplicantDailyJobDetails extends BaseDocument{
	

	private static final long serialVersionUID = 1L;

	@Transient
	public static final String SEQUENCE_NAME = "applicant_daily_jobDetails_sequence";


	@Id
	@Indexed(unique = true)
	private Long id;

	private Long userId;
	
	private String socialUID;

	//private String fcmId;

	private Long jobId;
	
	private Long treatmentId;
	
	private String treatmentName;
	
	private Long adherenceJobId;  
	
	private List<MedicineDetails> medicineDetails;

	private String comments;
	
	private String timeDuration;
	
	private String executionDate;

	private Boolean isTriggered;
	
	private Boolean isExecuted;
	
	private Boolean isactive;
	
	private String communityId;

	public ApplicantDailyJobDetails(Long id, Long userId,/* String fcmId,*/ Long treatmentId, String treatmentName,
			Long adherenceJobId, String timeDuration, String executionDate, Boolean isTriggered, Boolean isExecuted,
			Boolean isactive) {
		super();
		this.id = id;
		this.userId = userId;
		//this.fcmId = fcmId;
		this.treatmentId = treatmentId;
		this.treatmentName = treatmentName;
		this.adherenceJobId = adherenceJobId;
		this.timeDuration = timeDuration;
		this.executionDate = executionDate;
		this.isTriggered = isTriggered;
		this.isExecuted = isExecuted;
		this.isactive = isactive;
	}
	

}