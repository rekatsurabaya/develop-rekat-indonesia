package com.dure.imonitor.master.model;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.master.dto.MasterTemplateDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document (collection = "master_template")
public class MasterTemplate extends BaseDocument {
	
	@Transient
	public static final String SEQUENCE_NAME = "mastertemplate_sequence";
	
	@Id
	private Long id;

	@NotNull
	private String templateName;
	
	private String label;
	
	private String description;
	
	private String logo;
	
	private List<String> images;

	private Boolean isactive = Boolean.TRUE;
	
	public MasterTemplateDTO getMasterTemplateDTO() {
		return new MasterTemplateDTO(id, templateName, label, description, logo, images, isactive);
	}

	

}
