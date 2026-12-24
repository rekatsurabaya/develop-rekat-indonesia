package com.dure.imonitor.user.response;

import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfoList;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetUserRegistrationInfoByUserIdResponse {
	private Profile profile;
	private RegistrationInfoList registrationInfoList; 
	private String phoneNumber;
}
