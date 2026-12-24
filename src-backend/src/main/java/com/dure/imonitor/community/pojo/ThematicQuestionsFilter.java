package com.dure.imonitor.community.pojo;

import lombok.Data;

@Data
public class ThematicQuestionsFilter {
	
    private Integer serviceQuestionId;
	
	private String selectedOption;
	
	private SelectedThematic selectedThematic;

}


