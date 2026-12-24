package com.dure.imonitor.nearme.request;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.nearme.model.Nearme;

import lombok.Data;

@Data
public class CloneNearmeDataForMultipleCommunityIdRequest {
	private List<Nearme> nearmeList;
	private Integer targetLanguageId = Constants.DEFAULT_LANGUAGE_ID.intValue();
	private String targetCommunityId;
	
}
