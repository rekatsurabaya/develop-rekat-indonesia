package com.dure.imonitor.nearme.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "community_nearme_configuration")
public class CommunityNearmeConfiguration extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "community_nearme_configuration_sequence";

	@Id
	@Indexed(unique = true)
	private long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	private List<String> communityNearmeConfig;
	private Integer distance;
	
	public CommunityNearmeConfiguration() {
	}

	public CommunityNearmeConfiguration(long id, String communityId, List<String> communityNearmeConfig,
			Integer distance,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.communityNearmeConfig = communityNearmeConfig;
		this.distance = distance;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	

	
	
}

