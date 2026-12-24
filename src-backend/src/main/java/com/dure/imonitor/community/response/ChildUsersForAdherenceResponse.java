package com.dure.imonitor.community.response;

import java.util.Date;

import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.user.pojo.Profile;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChildUsersForAdherenceResponse {

	
	private Long childUserId;
	private String childSocialUID;
	private String userName;
	private String relation;
	private Profile profile;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date userEnrolledDate;

}
