package com.dure.imonitor.community.pojo;


import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CommunityWiseTemplates{

	private Long templateId;
	private String templateName;
	private String label;
	private String description;
	private String logo;
	private List<String> images;
	private Boolean isDefault = Boolean.FALSE;
	
	public CommunityWiseTemplates(Long templateId, String templateName,String label, String description,
			String logo,
			List<String> images,Boolean isDefault) {
		this.templateId = templateId;
		this.templateName = templateName;
		this.label = label;
		this.description = description;
		this.logo = logo;
		this.images = images;
		this.isDefault = isDefault;
	}

	
}
