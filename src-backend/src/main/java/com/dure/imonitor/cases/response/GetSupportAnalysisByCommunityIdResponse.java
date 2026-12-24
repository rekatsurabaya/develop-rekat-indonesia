package com.dure.imonitor.cases.response;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetSupportAnalysisByCommunityIdResponse {

	Map<String, List<GetServiceSupportAnalysisByCommunityIdResponse>> supportAnalysisMap;
}
