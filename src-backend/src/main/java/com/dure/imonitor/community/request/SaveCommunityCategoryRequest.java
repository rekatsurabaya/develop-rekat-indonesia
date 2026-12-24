package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.cases.model.CommunityCaseCategory;

import lombok.Data;

@Data
public class SaveCommunityCategoryRequest {

	private String communityId;
	
	private List<CommunityCaseCategory> categoryList;
}
