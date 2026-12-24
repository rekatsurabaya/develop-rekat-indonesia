package com.dure.imonitor.project.response;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class AssignableItemsResponse {

	private List<AssignableServiceItem> services = new ArrayList<>();
	private List<AssignableSurveyItem> surveys = new ArrayList<>();

	@Data
	public static class AssignableServiceItem {
		private Long serviceId;
		private String name;
		private String status;
		private List<AlsoInProject> alsoInProjects = new ArrayList<>();
	}

	@Data
	public static class AssignableSurveyItem {
		private Long surveyId;
		private String name;
		private String status;
		private List<AlsoInProject> alsoInProjects = new ArrayList<>();
	}

	@Data
	public static class AlsoInProject {
		private Long id;
		private String projectCode;
		private String name;
	}
}
