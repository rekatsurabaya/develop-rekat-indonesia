package com.dure.imonitor.community.pojo;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class ServiceInfoFilter {
	
    private Long serviceId;
	
	private Long questionId;
	
	private String option;
	
	private String question;
	
	//Filter 
	private String questionTitle;
	private String questionName;
	private List<Long> questionIds;
	private Map<String, String> optionMap;
	
	private List<String> optionSelected;
	

}
