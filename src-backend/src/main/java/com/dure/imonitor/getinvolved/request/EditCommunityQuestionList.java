package com.dure.imonitor.getinvolved.request;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EditCommunityQuestionList {

	private Long id;
	private Long languageId;
	private String title;
	private String description;
	private String questionName;
	private String questionType;
	private String questionCategory;
	private String subType;
	private Map<Integer, String> optionMap;
	private Map<Integer , Boolean> hiddenOptions;
	private Map<Integer, String> colorMap;
	private Boolean isActive = Boolean.TRUE;
	private Boolean isVisibleforApp = Boolean.TRUE;
}
