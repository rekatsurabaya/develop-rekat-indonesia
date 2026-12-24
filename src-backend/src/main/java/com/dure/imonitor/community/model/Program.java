package com.dure.imonitor.community.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.dto.ProgramDTO;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "program")
public class Program extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "program_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String programName;
	
	@NotNull
	private Boolean isactive = Boolean.TRUE;

	@NotNull
	private Object communityList;
	
	public ProgramDTO getProgramDTO() {
		return new ProgramDTO(id, programName, isactive,communityList, createdDate,
				lastModifiedDate, createdBy, lastModifiedBy);
	}

	public Program(Long id, String programName,Boolean isactive,
			Object communityList , Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.programName = programName;
		this.isactive = isactive;
		this.communityList = communityList;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}

}
