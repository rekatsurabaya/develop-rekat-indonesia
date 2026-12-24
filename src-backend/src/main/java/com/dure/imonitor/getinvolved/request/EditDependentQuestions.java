package com.dure.imonitor.getinvolved.request;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EditDependentQuestions {

	private Long id;
	private String title;
	private String selectedOption;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Boolean isMandatory = Boolean.FALSE;

}
