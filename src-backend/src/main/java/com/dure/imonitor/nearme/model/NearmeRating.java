package com.dure.imonitor.nearme.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.nearme.dto.NearmeRatingDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "nearme_rating")
public class NearmeRating extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "nearme_rating_sequence";

	@Id
	@Indexed(unique = true)
	private long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	private Integer applicantId;
	private Integer rate;
	private long nearmeId;
	private String scope;
	
	public NearmeRating() {
	}
	
	public NearmeRatingDTO getNearmeRatingDTO() {
		return new NearmeRatingDTO(id,communityId,applicantId,rate,nearmeId,scope);
	}

	public NearmeRating(long id, String communityId, Integer applicantId, Integer rate,long nearmeId, String scope) {
		this.id = id;
		this.communityId = communityId;
		this.applicantId = applicantId;
		this.rate = rate;
		this.nearmeId = nearmeId;
		this.scope = scope;
	}
	
}
