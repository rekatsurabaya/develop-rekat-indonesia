package com.dure.imonitor.project.request;

import java.util.List;

import lombok.Data;

@Data
public class MigrateProjectsRequest {

	/**
	 * When provided, migrate only these communities.
	 * When null/empty, migrate all active communities from the community collection.
	 */
	private List<String> communityIds;
}
