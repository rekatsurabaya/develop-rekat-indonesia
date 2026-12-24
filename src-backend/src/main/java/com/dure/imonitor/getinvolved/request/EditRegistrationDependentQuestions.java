package com.dure.imonitor.getinvolved.request;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EditRegistrationDependentQuestions {

	private Long id;
	private String title;
	private String selectedOption;
	private String question;
	private String type;
	private Map<Integer, String> optionMap;
	private Boolean isMandatory = Boolean.FALSE;

}
