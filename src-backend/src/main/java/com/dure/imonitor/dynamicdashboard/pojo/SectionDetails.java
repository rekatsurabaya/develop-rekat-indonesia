package com.dure.imonitor.dynamicdashboard.pojo;

import java.util.List;

import lombok.Data;

@Data
public class SectionDetails {

	private Long sectionId;
	private Long languageId;
	private List<SectionQuestionDetails> sectionQuestionDetailsList;
}
