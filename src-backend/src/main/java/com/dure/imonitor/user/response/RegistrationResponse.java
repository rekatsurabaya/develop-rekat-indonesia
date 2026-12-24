package com.dure.imonitor.user.response;

import java.util.List;

import lombok.Data;

@Data
public class RegistrationResponse {
	private Integer questionId;
	private String questionName;
	private List<Object> response;
}
