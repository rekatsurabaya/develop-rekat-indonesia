package com.dure.imonitor.core.utils;

public enum CacheMap {

	// Map Names
	MAP_GET_SERVICE_BY_COMMUNITY_ID("getServiceByCommunityId"),
	MAP_GET_SERVICE_BY_ID("getServiceById"),
	MAP_GET_QUESTIONS_BY_SERVICE_ID("getQuestionsByServiceId"),
	MAP_GET_DEPENDENT_QUESTIONS_BY_SERVICE_QUESTION_ID("getDependentQuestionsByServiceQuestionId"),
	MAP_GET_SERVICE_QUESTIONS_BY_ID("getServiceQuestionsById"),
	
	MAP_GET_SURVEY_BY_COMMUNITY_ID("getSurveyByCommunityId"),
	MAP_GET_SURVEY_BY_ID("getSurveyById"),
	MAP_GET_SECTION_BY_SURVEY_ID("getSectionBySurveyId"),
	MAP_GET_SECTION_BY_ID("getSectionById"),
	MAP_GET_SURVEY_SECTION_QUESTIONS_BY_SECTION_ID("getSurveySectionQuestionsBySectionId"),
	MAP_GET_DEPENDENT_QUESTIONS_BY_SURVEY_SECTION_QUESTION_ID("getDependentQuestionsBySurveySectionQuestionId"),
	MAP_GET_SURVEY_SECTION_QUESTIONS_BY_ID("getSurveySectionQuestionsById"),
	
	MAP_GET_CONTENT_DATA("getContentData"),
	MAP_GET_ROLE_WISE_CONTENT("getRoleWiseContent");

	private String mapName;

	CacheMap(String mapName) {

		this.mapName = mapName;
	}

	/**
	 * Gets map name.
	 *
	 * @return the map name
	 */
	public String getMapName() {

		return mapName;
	}
}