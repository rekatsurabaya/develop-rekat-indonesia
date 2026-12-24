package com.dure.imonitor.user.response;

import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;

import lombok.Data;

@Data
public class GetCohortCountUserWiseResponse {
	private User user;
	private Boolean isSubmmittedFlag=Boolean.FALSE;
	private UserRegistrationInfo userRegistrationInfo;
	private Boolean isEditted;
}
