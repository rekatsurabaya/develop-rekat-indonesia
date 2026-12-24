package com.dure.imonitor.getinvolved.pojo;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
public class DependentQuestions {
	private Long id;
	private String title;
	private JSONArray selectedOption;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String, String> optionLabelMap;
    private Long languageId;
	private Boolean isMandatory = Boolean.FALSE;
	private String commonIdentifier;
	private List<String> imageTags;
    private List<String>audioURL;
    private String chartTitle;
    private String iconUrL;
	private String colourCode;
	private Boolean isVisibleforApp = Boolean.TRUE;

}
