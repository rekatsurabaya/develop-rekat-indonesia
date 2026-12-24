package com.dure.imonitor.firebasedata.firebaseModel;

import java.util.Date;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Document(collection = "firebase_Durationofmodulechart")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FirebaseDurationModuleChart {
	
	@Transient
    public static final String SEQUENCE_NAME = "firebase_Durationofmodulechart_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	private String communityId;
	private String communityName;
    private Map<String,Long> durationMap;
	private Date batchRunAt;
	private String exception;
	public FirebaseDurationModuleChart(long generateSequence, String id2, String communityName2, Map<String,Long> durationMap,Date date) {
		super();
		this.id = generateSequence;
		this.communityId = id2;
		this.communityName = communityName2;
	this.durationMap=durationMap;
	this.batchRunAt=date;
		
		
	}
	public FirebaseDurationModuleChart(long generateSequence, String id2, String communityName2,Date date,String e) {
		super();
		this.id = generateSequence;
		this.communityId = id2;
		this.communityName = communityName2;

	this.batchRunAt=date;
	this.exception=e;
		
		
	}
}
