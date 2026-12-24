package com.dure.imonitor.user.pojo;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LiveUserDetails {
	
	@Transient
	public static final String SEQUENCE_NAME_UserId = "users_sequence";
	
	private Long userId;
	
	private String userName;
	private String email;
	private String phoneNo;
	private String msgDesc;
	private Boolean smsFlag=Boolean.FALSE;
	private Boolean emailFlag=Boolean.FALSE;
	private Boolean isActive=Boolean.TRUE;
	private Long languageId;
}
