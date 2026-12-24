package com.dure.imonitor.getinvolved.pojo;

import lombok.Data;

@Data
public class SectionDetails {

    private Long languageId;
    private String name;
    private String description;
    private Boolean attachmentFlag= Boolean.FALSE;
    private Boolean sectionNameVisible= Boolean.FALSE;
	private Boolean sectionScoreFlag=Boolean.FALSE;
}
