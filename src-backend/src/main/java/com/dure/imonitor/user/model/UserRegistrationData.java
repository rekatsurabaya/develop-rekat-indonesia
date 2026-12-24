package com.dure.imonitor.user.model;

import java.util.List;

import lombok.Data;

@Data
public class UserRegistrationData {
	private String question;
	private List<String> response;
}
