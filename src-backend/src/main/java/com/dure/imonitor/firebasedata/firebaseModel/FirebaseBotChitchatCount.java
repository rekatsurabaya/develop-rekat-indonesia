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

@Document(collection = "firebase_botchit_chat")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FirebaseBotChitchatCount {

	@Transient
    public static final String SEQUENCE_NAME = "firebase_botchit_chat_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	private String communityId;
	private String communityName;
	private Long countOfFacebook_Users;
	private Long countOfTelegram_Users;
	private Long countOfWhatsApp_Users;
	private Date batchRunAt;
	private String exception;
	private JSONObject botchitchatCount;
	public FirebaseBotChitchatCount(Long id, String communityId, String communityName, Long countOfFacebook_Users,
			Long countOfTelegram_Users, Long countOfWhatsApp_Users, Date batchRunAt) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.communityName = communityName;
		this.countOfFacebook_Users = countOfFacebook_Users;
		this.countOfTelegram_Users = countOfTelegram_Users;
		this.countOfWhatsApp_Users = countOfWhatsApp_Users;
		this.batchRunAt = batchRunAt;
	}
	public FirebaseBotChitchatCount(Long id, String communityId, String communityName, Date batchRunAt,
			String exception) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.communityName = communityName;
		this.batchRunAt = batchRunAt;
		this.exception = exception;
	}
	public FirebaseBotChitchatCount(long generateSequence, String id2, String communityName2, JSONObject op,
			Date date) {
		this.id = generateSequence;
		this.communityId = id2;
		this.communityName = communityName2;
        this.botchitchatCount=op;
		this.batchRunAt = date;

		

	}
	
	

}
