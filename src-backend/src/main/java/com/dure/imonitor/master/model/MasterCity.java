package com.dure.imonitor.master.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "master_city")
public class MasterCity extends BaseDocument {
	@Transient
	public static final String SEQUENCE_NAME = "master_city_sequence";

	@Id
	@Indexed(unique = true)
	private long id;

	@NotNull
	private String name;

	private String label;
	
	private Long countryId;
	
	private List<Long> stateId;

	private Boolean isactive;
	
	public MasterCity(long id, String name, String label, Long countryId, List<Long> stateId, Boolean isactive,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.name = name;
		this.label = label;
		this.countryId = countryId;
		this.stateId = stateId;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
}
