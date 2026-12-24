package com.dure.imonitor.cases.model;

import java.util.List;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "masterIndicatorMapping")
public class MasterIndicatorMapping extends BaseDocument {
	
	
	@Transient
    public static final String SEQUENCE_NAME = "master_indicator_mapping_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private String indicatorLabel;

	private Boolean isActive;
	
	private List<String> socialIndicator;
	
	private List<String> tBIndicator;
	
	private Set<String> activatedCommunityId;
	
	private Set<String> deactivatedCommunityId;
	
	private String communityId;
	
	private String sttIndicators;
	
	 public MasterIndicatorMapping(Long id, String indicatorLabel, Boolean isActive,
             List<String> socialIndicator, List<String> tBIndicator, Set<String> activatedCommunityId, Set<String> deactivatedCommunityId,String sttIndicators) {
         this.id = id;
         this.indicatorLabel = indicatorLabel;
         this.isActive = isActive;
         this.socialIndicator = socialIndicator;
         this.tBIndicator = tBIndicator;
         this.sttIndicators = sttIndicators;
         }

	
	
}
