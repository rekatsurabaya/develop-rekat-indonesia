package com.dure.imonitor.community.request;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class EnrollUserQuestionRequest {

	private Integer questionId;
	private String questionName;
    private JSONArray response;
    private Boolean isDependent;
    private Integer parentQuestionId;
  //  private List<EnrollUserQuestionRequest> dependentQuestionsList;
}
