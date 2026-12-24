package com.dure.imonitor.getinvolved.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FlatServiceQuestions {
	
	private Integer questionId;
	private String questionName;
	private String title;
	private String description;
	private String name;
	private String questionType;
	private Map<String, String> optionMap;
    private List<String> selectedOption = new ArrayList<String>();
    private Long parentId;
    private String questionHeirarchy;
    JSONArray value;
}
