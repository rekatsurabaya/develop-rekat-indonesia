package com.dure.imonitor.nearme.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.nearme.dto.NearmeTypeDTO;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;


@Data
@ToString
@Document(collection = "nearme_type")
public class NearmeType extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "nearme_type_sequence";
	
	@Id
	@Indexed(unique = true)
	private long id;
	
	@Transient
	private String communityId;

	@NotNull
	private String type;
	
	@NotNull
	private String label;
	
	@NotNull
	private String code;
	
	@NotNull
	private String iconUrl;
	
	private Boolean isactive = Boolean.TRUE;
	
	@Transient
	private Boolean isExist = Boolean.FALSE;
	
	public NearmeTypeDTO getNearmeTypeDTO() {
		return new NearmeTypeDTO(id, type,label,code,iconUrl,isactive,isExist);
	}

	public NearmeType() {
		
	}

	public NearmeType(long id,String type,String label,String code,String iconUrl,Boolean isactive) {
		this.id = id;
		this.type = type;
		this.label = label;
		this.code = code;
		this.iconUrl = iconUrl;
		this.isactive = isactive;
	}
	
	public NearmeType(long id,String type,String label,String code,String iconUrl,Boolean isactive,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.type = type;
		this.label = label;
		this.code = code;
		this.iconUrl = iconUrl;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		
	}
	
}
