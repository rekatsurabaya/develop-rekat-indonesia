package com.dure.imonitor.user.pojo;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class UserRegistrationQuestion {

	private Integer questionId;
	private String questionName;
	private Map<Integer,String> optionMap;
	private List<String> response;
	private Long subQuestionId;
	
}
