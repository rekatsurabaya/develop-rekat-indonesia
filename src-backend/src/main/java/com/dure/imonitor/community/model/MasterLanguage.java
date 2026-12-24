package com.dure.imonitor.community.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.dto.MasterLanguageDTO;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "master_language")
public class MasterLanguage extends BaseDocument{

	private static final long serialVersionUID = 1L;

	@Transient
    public static final String SEQUENCE_NAME = "language_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String name;
	private String locale;
	private String iconUrl;
	private Boolean isactive = true;
	
	public MasterLanguageDTO getLanguageDTO() {
		return new MasterLanguageDTO(id, name,locale,iconUrl,isactive, createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

	public MasterLanguage(Long id, @NotBlank @Size(max = 20) String name, String locale, String iconUrl,
			Boolean isactive,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.name = name;
		this.locale = locale;
		this.iconUrl = iconUrl;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
	
}
