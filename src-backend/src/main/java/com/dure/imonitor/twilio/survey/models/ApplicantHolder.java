package com.dure.imonitor.twilio.survey.models;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApplicantHolder {
	
//	private List<User> users;
	
	private List<String> phoneNumbers=new ArrayList<String>();
	private String template;
}
