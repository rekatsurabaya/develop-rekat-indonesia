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
public class ProjectLga implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Optional numeric master/communitywise district id */
	private Long lgaId;
	/** Optional ISO from location tree middle segment (Name@#ISO@#Alias) */
	private String lgaIsoCode;
	/** Required for matching reporter locationDetails.district */
	private String lgaName;
	/**
	 * Optional raw tree key from getMasterLocationDataUsingCommunityId,
	 * e.g. "Ikeja@#IKE@#Ikeja". Backend will parse name/ISO if provided.
	 */
	private String lgaKey;
	/** Canonical name + aliases + ISO, lowercased, for response matching */
	private List<String> lgaMatchNames = new ArrayList<>();
}
