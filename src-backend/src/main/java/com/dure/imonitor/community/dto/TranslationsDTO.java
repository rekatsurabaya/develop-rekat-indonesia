package com.dure.imonitor.community.dto;

import java.util.Date;
import java.util.Map;

import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class TranslationsDTO extends BaseDTO{

	
	private static final long serialVersionUID = 1L;
	private Long id;
	private String communityId;
	private String domain;
	private String page;
	private String description;
	private String pageComponent;
	private String subComponent;
	private String labelType = Constants.DEFAULT_LABEL_TYPE;
	private Map<String,String> label;
	private Integer languageId;
	private String locale;
	private Boolean isactive;
	private JSONArray languages;
	
	public TranslationsDTO() {
		
	}
	public TranslationsDTO(long id, @NotBlank @Size(max = 20) String communityId, String domain, String page,
			String description, String pageComponent, String subComponent, String labelType, @NotNull Map<String,String> label,
			Integer languageId, String locale, Boolean isactive, Date createdDate, String createdBy,
			Date lastModifiedDate, String lastModifiedBy) {

		this.id = id;
		this.communityId = communityId;
		this.domain = domain;
		this.page = page;
		this.description = description;
		this.pageComponent = pageComponent;
		this.subComponent = subComponent;
		this.labelType = labelType;
		this.label = label;
		this.languageId = languageId;
		this.locale = locale;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.createdBy = createdBy;
		this.lastModifiedDate = lastModifiedDate;
		this.lastModifiedBy = lastModifiedBy;

	}
}
