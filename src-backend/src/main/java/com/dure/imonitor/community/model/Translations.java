
package com.dure.imonitor.community.model;

import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.dto.TranslationsDTO;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONArray;

@Data
@ToString
@Document(collection = "translations")
public class Translations extends BaseDocument {
	@Transient
    public static final String SEQUENCE_NAME = "translation_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	private String domain;
	private String page;
	private String description;
	private String pageComponent;
	private String subComponent;
	private String labelType = Constants.DEFAULT_LABEL_TYPE;
	@Transient
	private Map<String,String> label; 
	private Integer languageId;
	@Transient
	private JSONArray languages;
	private String locale;
	private Boolean isactive = Boolean.TRUE;
	
	

	public TranslationsDTO getTranslationDto() {
		return new TranslationsDTO(id,communityId,domain,page,description,pageComponent,subComponent,labelType,
				label,languageId,locale,isactive,createdDate,createdBy,lastModifiedDate,lastModifiedBy);
	}



	public Translations(Long id, @NotBlank @Size(max = 20) String communityId, String domain, String page,String labelType,
			@NotNull Map<String,String> label, Integer languageId, String locale) {
		this.id = id;
		this.communityId = communityId;
		this.domain = domain;
		this.page = page;
		this.labelType = labelType;
		this.label = label;
		this.languageId = languageId;
		this.locale = locale;
	}



	public Translations() {
	}




	public Translations(Long id, @NotBlank @Size(max = 20) String communityId, String domain, String page,
			String description, String pageComponent, String subComponent, String labelType, @NotNull Map<String,String> label,
			Integer languageId, String locale) {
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
	}
	
}
