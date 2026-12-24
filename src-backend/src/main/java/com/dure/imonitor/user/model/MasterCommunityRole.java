package com.dure.imonitor.user.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.pojo.ComponentList;
import com.dure.imonitor.user.pojo.MasterRoleType;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Document (collection = "master_communityRole")
public class MasterCommunityRole extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "communityRole_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	@Indexed
	private String communityId;
	
	private String roleName;

	private MasterRoleType masterRoleType;
	
	private ComponentList componentList;
	
	private Boolean isactive = Boolean.TRUE;
	
	private Boolean enableMicForProduct = Boolean.FALSE;
	private Boolean enableMicForCustom = Boolean.FALSE;
	
	private Boolean adminRegRole = Boolean.FALSE;
	
	private Boolean levelBased = Boolean.FALSE;
	 
	private Boolean applicantRegistrationRole=Boolean.FALSE;
	
	private List<String> caseStatusFiltersforadmins ;

	public MasterCommunityRole(Long id, String communityId, String roleName, MasterRoleType masterRoleType,
			ComponentList componentList) {
		this.id = id;
		this.communityId = communityId;
		this.roleName = roleName;
		this.masterRoleType = masterRoleType;
		this.componentList = componentList;
	}
	
	public MasterCommunityRole() {}

}
