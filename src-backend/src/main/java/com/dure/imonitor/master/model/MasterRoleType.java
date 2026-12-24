package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.master.dto.MasterRoleTypeDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "master_roleType")
public class MasterRoleType extends BaseDocument{

	@Transient
	public static final String SEQUENCE_NAME = "masterRoleType_sequence";
	
	@Id
	private Long id;

	@NotNull
	private String roleType;

	private Boolean isactive;
	
	
	public MasterRoleTypeDTO getMasterRoleTypeDTO() {
		return new MasterRoleTypeDTO(id, roleType, isactive);
	}

	public MasterRoleType(long id, String roleType, Boolean isactive) {

		this.id = id;
		this.roleType = roleType;
		this.isactive = isactive;

	}

}
