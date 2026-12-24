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

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "firebase_moduleChart")
public class FirebaseModuleChart {
	@Transient
    public static final String SEQUENCE_NAME = "firebase_UserUsage_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	private String communityId;
	private String communityName;
	private Map<String,Integer> parentUniqueModules;
	private Map<String,Integer> parentOverAllModules;
	private Map<String,Integer> submodulesunique;
	private Date batchRunAt;
	private String exception;
	public FirebaseModuleChart(Long id, String communityId, String communityName, Map<String, Integer> uniquemodulemap,
			Map<String, Integer> overallmodulemap, Map<String, Integer> submodulemap, Date batchRunAt) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.communityName = communityName;
		this.parentUniqueModules = uniquemodulemap;
		this.parentOverAllModules = overallmodulemap;
		this.submodulesunique = submodulemap;
		this.batchRunAt = batchRunAt;
	}
	public FirebaseModuleChart(long generateSequence, String id2, String communityName2, Date date, String string) {
		this.id = generateSequence;
		this.communityId = id2;
		this.communityName = communityName2;
		this.exception = string;
		this.batchRunAt = date;
	}
	

}
