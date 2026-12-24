package com.dure.imonitor.project.response;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class MigrateProjectsResponse {

	private List<CommunityMigrationResult> results = new ArrayList<>();

	@Data
	public static class CommunityMigrationResult {
		private String communityId;
		private Long legacyProjectId;
		private Integer servicesAssigned;
		private Integer surveysAssigned;
		private Long serviceResponsesBackfilled;
		private Long surveyResponsesBackfilled;
		private Long casesAggregatedBackfilled;
		private Long surveyAggregatedBackfilled;
		private String status;
		private String message;
	}
}
