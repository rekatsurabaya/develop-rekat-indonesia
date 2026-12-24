package com.dure.imonitor.getinvolved.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FlatRegistrationQuestion {
	
	private Integer questionId;
	private String questionName;
	private String name;
	private String questionType;
    private Map<Integer, String> optionMap;
    private List<String> selectedOption = new ArrayList<String>();
    private Long parentId;
    private String questionHeirarchy;
    private List<String> response = new ArrayList<String>();
    private String title;

}
