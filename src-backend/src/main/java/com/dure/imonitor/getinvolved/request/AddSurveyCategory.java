package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class AddSurveyCategory {
	
	private Long id;
    private String communityId;	
    private String category;
    private Boolean isActive;
    private String description;
    private String imageURL;

}
