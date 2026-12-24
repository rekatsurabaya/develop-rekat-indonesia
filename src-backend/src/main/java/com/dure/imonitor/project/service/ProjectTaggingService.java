package com.dure.imonitor.project.service;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.project.model.Project;
import com.dure.imonitor.project.response.BackfillProjectIdsResponse;
import com.dure.imonitor.user.pojo.LocationDetails;

public interface ProjectTaggingService {

	/**
	 * Returns matching live-eligible project IDs for a new response.
	 * Uses createdDate, assignment, and geography. Never includes archived or
	 * non-live-taggable (Legacy Approach A) projects.
	 */
	List<Long> resolveProjectIds(String communityId, Long itemId, String itemType, Date createdDate,
			LocationDetails primaryLocation, LocationDetails fallbackLocation);

	/**
	 * Stamps projectId onto historical cases/surveys/aggregated docs that match
	 * this Project's assignment + date window + geography.
	 */
	BackfillProjectIdsResponse backfillProjectIds(Project project);

	/**
	 * Removes projectId from all response/aggregated documents in the community
	 * (used when deleting a Project).
	 */
	long removeProjectIdFromResponses(String communityId, Long projectId);
}
