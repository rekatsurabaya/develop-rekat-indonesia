package com.dure.imonitor.nearme.response;

import java.util.List;

import com.dure.imonitor.nearme.model.NearmeExtensionCategoryData;

import lombok.Data;

@Data
public class GetNearmeExtensionDataResponse {
	private List<NearmeExtensionCategoryData> getNearmeExtensionDataList;
}
