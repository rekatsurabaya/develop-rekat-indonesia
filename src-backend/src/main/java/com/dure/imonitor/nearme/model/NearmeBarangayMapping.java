package com.dure.imonitor.nearme.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "nearme_barangay_mapping")
public class NearmeBarangayMapping extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "nearme_barangay_mapping";

	@Id
	@Indexed(unique = true)
	private long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	@NotNull
	private String communityId;

	@NotNull
	private long nearmeId;

	private Object barangays;

	public NearmeBarangayMapping(long id, @NotBlank @Size(max = 20) @NotNull String communityId, @NotNull long nearmeId,
			Object barangays,Date createdDate,Date lastModifiedDate,String createdBy,String lastModifiedBy ) {
		this.id = id;
		this.communityId = communityId;
		this.nearmeId = nearmeId;
		this.barangays = barangays;
		this.createdDate =createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy =createdBy;
		this.lastModifiedBy = createdBy;
	}
	
	public NearmeBarangayMapping() {
		
	}
	
	
	

}


