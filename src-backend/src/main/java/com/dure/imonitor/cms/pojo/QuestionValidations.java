package com.dure.imonitor.cms.pojo;


import java.util.Map;

import lombok.Data;

@Data	

public class QuestionValidations {

	private String validationType;
	private String validationName;
	private Integer selectedOption;
    private Map<Integer, String> validationValues;
    private String regExpression;
    private Boolean isactive = Boolean.TRUE;
    
}

