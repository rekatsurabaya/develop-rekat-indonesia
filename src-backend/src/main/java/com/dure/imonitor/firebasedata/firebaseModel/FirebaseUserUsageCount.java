package com.dure.imonitor.firebasedata.firebaseModel;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONObject;
@Document(collection = "firebase_userUsage")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FirebaseUserUsageCount {
	@Transient
    public static final String SEQUENCE_NAME = "firebase_UserUsage_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	private String communityId;
	private String communityName;
	private Long last30daysUsersCount;
	private Long allActiveMembers ;
	private Date batchRunAt;
	private String exception;
	private JSONObject userUsageCount;
	public FirebaseUserUsageCount(Long id, String communityId, String communityName, Date batchRunAt,
			String exception) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.communityName = communityName;
		this.batchRunAt = batchRunAt;
		this.exception = exception;
	}
	public FirebaseUserUsageCount(Long id, String communityId, String communityName, Long last30daysUsersCount,
			Long allActiveMembers, Date batchRunAt) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.communityName = communityName;
		this.last30daysUsersCount = last30daysUsersCount;
		this.allActiveMembers = allActiveMembers;
		this.batchRunAt = batchRunAt;
	}
	public FirebaseUserUsageCount(long generateSequence, String id2, String communityName2, JSONObject op, Date date) {
		this.id = generateSequence;
		this.communityId = id2;
		this.communityName = communityName2;
        this.userUsageCount=op;
		this.batchRunAt = date;

	}

}
