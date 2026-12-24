package com.dure.imonitor.community.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@SuppressWarnings("serial")
@Data
public class MasterLanguageDTO extends BaseDTO {

		public MasterLanguageDTO(Long id, @NotBlank @Size(max = 20) String name, String locale, String iconUrl,Boolean isactive,
			Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.name = name;
		this.locale = locale;
		this.iconUrl = iconUrl;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;

	}
		
		public MasterLanguageDTO(Long id, @NotBlank @Size(max = 20) String name, String locale, String iconUrl,Boolean isactive
				) {
			this.id = id;
			this.name = name;
			this.locale = locale;
			this.iconUrl = iconUrl;
			this.isactive = isactive;
		}

	private Long id;

	private String name;
	
	private String locale;
	
	private String iconUrl;
	
	private Boolean isactive;
	
	

}
