package com.dure.imonitor.user.pojo;

import java.util.Map;

import lombok.Data;

@Data
public class RegistrationInfoAnalysis {

	private Integer questionId;
	private String questionName;
	private String name;
    private Map<String, Integer> answerCount;

}
