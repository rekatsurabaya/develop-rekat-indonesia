package com.dure.imonitor.community.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import lombok.Data;

@Data
@Document(collection = "applicant_job_entry")
public class ApplicantJobEntry extends BaseDocument{

	private static final long serialVersionUID = 1L;

	@Transient
    public static final String SEQUENCE_NAME = "applicant_jobentry_sequence";
	
	@Transient
    public static final String JOB_SEQUENCE_NAME = "applicant_CoreJobID_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	private Long adherenceJobId; 
 	
	private String communityId;
	
	private Long userId;
	
	private String socialUID;
	//private String fcmId;
	
	private String channel;
	
	private Long regimenId;
	
	private String startDate;
	
	private String endDate;
	
	private Long numberOfDays;
	
	private String frequency;
	
	private List<String> days;
	
	private Boolean isactive;

	public ApplicantJobEntry(Long id, Long adherenceJobId, String communityId, Long userId,/* String fcmId,*/
			String channel, Long regimenId, String startDate, Boolean isactive) {
		super();
		this.id = id;
		this.adherenceJobId = adherenceJobId;
		this.communityId = communityId;
		this.userId = userId;
		//this.fcmId = fcmId;
		this.channel = channel;
		this.regimenId = regimenId;
		this.startDate = startDate;
		this.isactive = isactive;
	}
	
	public ApplicantJobEntry() {}
}