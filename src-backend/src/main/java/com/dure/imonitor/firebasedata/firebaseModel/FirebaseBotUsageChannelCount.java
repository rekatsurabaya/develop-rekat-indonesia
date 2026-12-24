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

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "firebase_bot_usage")
public class FirebaseBotUsageChannelCount {
	@Transient
    public static final String SEQUENCE_NAME = "firebase_bot_usage_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	private String communityId;
	private String communityName;
	private Long countOfmonthlyActiveUsers ;
	private Long countOfWhatsApp_Information ;
	private Long countOfWhatsApp_Registration;
	private Long countOfWhatsApp_Nearme;

	private Long countOffacebook_Information;
	private Long countOffacebook_Registration ;
	private Long countOffacebook_Nearme ;

	private Long countOfTelegram_Information;
	private Long countOfTelegram_Registration;
	private Long countOfTelegram_Nearme ;
	private Date batchRunAt;
	private String exception;
	private JSONObject botUsageModulesCount;
	public FirebaseBotUsageChannelCount(Long id, String communityId, String communityName,
			Long countOfmonthlyActiveUsers, Long countOfWhatsApp_Information, Long countOfWhatsApp_Registration,
			Long countOfWhatsApp_Nearme, Long countOffacebook_Information, Long countOffacebook_Registration,
			Long countOffacebook_Nearme, Long countOfTelegram_Information, Long countOfTelegram_Registration,
			Long countOfTelegram_Nearme, Date batchRunAt) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.communityName = communityName;
		this.countOfmonthlyActiveUsers = countOfmonthlyActiveUsers;
		this.countOfWhatsApp_Information = countOfWhatsApp_Information;
		this.countOfWhatsApp_Registration = countOfWhatsApp_Registration;
		this.countOfWhatsApp_Nearme = countOfWhatsApp_Nearme;
		this.countOffacebook_Information = countOffacebook_Information;
		this.countOffacebook_Registration = countOffacebook_Registration;
		this.countOffacebook_Nearme = countOffacebook_Nearme;
		this.countOfTelegram_Information = countOfTelegram_Information;
		this.countOfTelegram_Registration = countOfTelegram_Registration;
		this.countOfTelegram_Nearme = countOfTelegram_Nearme;
		this.batchRunAt = batchRunAt;
	}
	public FirebaseBotUsageChannelCount(Long id, String communityId, String communityName, Date batchRunAt,
			String exception) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.communityName = communityName;
		this.batchRunAt = batchRunAt;
		this.exception = exception;
	}
	public FirebaseBotUsageChannelCount(long generateSequence, String id2, String communityName2, JSONObject array,
			Date date) {
		this.id = generateSequence;
		this.communityId = id2;
		this.communityName = communityName2;
		this.botUsageModulesCount=array;
		this.batchRunAt = date;

	}
	

}
