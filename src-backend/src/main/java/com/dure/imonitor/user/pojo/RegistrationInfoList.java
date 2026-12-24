package com.dure.imonitor.user.pojo;

import java.util.Date;
import java.util.List;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONObject;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationInfoList {
	
	private Long languageId;
	private List<RegistrationInfo> registrationInfo;
	
	@Transient
	private List<JSONObject> questionAnswerList;
	
	private String uuid;

	private Date createdDate;

	public RegistrationInfoList(Long languageId, List<RegistrationInfo> registrationInfo) {
		this.languageId = languageId;
		this.registrationInfo = registrationInfo;
	}

}

