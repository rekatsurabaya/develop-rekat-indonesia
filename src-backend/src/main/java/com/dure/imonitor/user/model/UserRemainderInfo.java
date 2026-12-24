package com.dure.imonitor.user.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.user.pojo.UserCalenderRemainderInfoList;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document(collection = "userRemainderInfo")
public class UserRemainderInfo {
	
	@Transient
    public static final String SEQUENCE_NAME = "user_remainder_info_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	@NotNull
	private String communityId;
	
	private Long userId;
	
	private UserCalenderRemainderInfoList userCalenderRemainderInfoList;
	
	
    public UserRemainderInfo() {
		
	}

	public UserRemainderInfo(Long id, @NotNull String communityId, Long userId, @NotNull UserCalenderRemainderInfoList userCalenderRemainderInfoList) {
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.userCalenderRemainderInfoList = userCalenderRemainderInfoList;
	}

	public UserRemainderInfo(Long id, @NotNull String communityId,
			UserCalenderRemainderInfoList userCalenderRemainderInfoList) {
		this.id = id;
		this.communityId = communityId;
		this.userCalenderRemainderInfoList = userCalenderRemainderInfoList;
	}
	
	
}

