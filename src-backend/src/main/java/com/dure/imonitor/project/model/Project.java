package com.dure.imonitor.project.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.project.pojo.AssignedItem;
import com.dure.imonitor.project.pojo.ProjectGeography;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "projects")
@CompoundIndexes({
		@CompoundIndex(name = "community_projectCode_unique", def = "{'communityId': 1, 'projectCode': 1}", unique = true),
		@CompoundIndex(name = "community_nameLower_unique", def = "{'communityId': 1, 'nameLower': 1}", unique = true),
		@CompoundIndex(name = "community_archived_dates", def = "{'communityId': 1, 'isArchived': 1, 'startDate': 1, 'endDate': 1}"),
		@CompoundIndex(name = "community_assigned_items", def = "{'communityId': 1, 'assignedItems.itemId': 1, 'assignedItems.itemType': 1}"),
		@CompoundIndex(name = "community_stateName", def = "{'communityId': 1, 'geographies.stateName': 1}")
})
public class Project extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "projects_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 50)
	@Indexed
	private String communityId;

	@NotBlank
	@Size(min = 3, max = 20)
	private String projectCode;

	@NotBlank
	@Size(min = 3, max = 120)
	private String name;

	@Indexed
	private String nameLower;

	private Date startDate;
	private Date endDate;

	/** Optional funding organisation name */
	private String fundingOrganisation;

	/** Optional funding amount */
	private Double fundingAmount;

	private Boolean isArchived = Boolean.FALSE;
	private Boolean isLegacy = Boolean.FALSE;
	/** Approach A: Legacy has false so new responses are not tagged to Legacy */
	private Boolean eligibleForLiveTagging = Boolean.TRUE;

	private List<ProjectGeography> geographies = new ArrayList<>();
	private List<AssignedItem> assignedItems = new ArrayList<>();
}
