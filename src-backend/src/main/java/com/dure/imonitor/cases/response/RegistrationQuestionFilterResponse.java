package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.pojo.FormQuestionForFilter;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegistrationQuestionFilterResponse {
	private String communityId;
	private List<FormQuestionForFilter> formQuestionForFilterList;
	private Integer languageid;
}
