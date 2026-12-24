package com.dure.imonitor.project.pojo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectGeography implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Optional numeric master/communitywise province id */
	private Long stateId;
	/** Optional ISO from location tree middle segment (Name@#ISO@#Alias) */
	private String stateIsoCode;
	/** Required for matching reporter locationDetails.province */
	private String stateName;
	/**
	 * Optional raw tree key from getMasterLocationDataUsingCommunityId,
	 * e.g. "Lagos@#LA@#Lagos". Backend will parse name/ISO if provided.
	 */
	private String stateKey;
	/** Canonical name + aliases + ISO, lowercased */
	private List<String> stateMatchNames = new ArrayList<>();
	/** ALL or SELECTED */
	private String lgaMode;
	private List<ProjectLga> lgas = new ArrayList<>();
}
