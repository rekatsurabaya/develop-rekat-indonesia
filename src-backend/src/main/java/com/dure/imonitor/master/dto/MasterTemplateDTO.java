package com.dure.imonitor.master.dto;

import java.util.List;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class MasterTemplateDTO extends BaseDTO{


	private Long id;

	private String templateName;

	private String label;
	
	private String description;
	
	private String logo;
	
	private List<String> images;
	
	private Boolean isactive = Boolean.TRUE;

	public MasterTemplateDTO(Long id, String templateName, String label, String description, String logo,
			List<String> images, Boolean isactive) {
		super();
		this.id = id;
		this.templateName = templateName;
		this.label = label;
		this.description = description;
		this.logo = logo;
		this.images = images;
		this.isactive = isactive;
	}
		
}