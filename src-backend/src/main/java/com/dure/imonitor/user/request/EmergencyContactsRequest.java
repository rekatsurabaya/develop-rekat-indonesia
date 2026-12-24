package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.user.pojo.EmergencyContacts;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmergencyContactsRequest {
	@JsonInclude(Include.NON_NULL)
	private Long userId;
	@JsonInclude(Include.NON_NULL)
	private List<EmergencyContacts> emergencyContacts;
	

}
