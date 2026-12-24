package com.dure.imonitor.community.dto;

import java.util.List;

import com.dure.imonitor.community.pojo.CommunityWiseTemplates;
import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.master.model.MasterTemplate;

import lombok.Data;

@Data
public class CommunityTemplateLinkingDTO extends BaseDTO {

	private Long id;
	
	private String communityId;
	
	private List<CommunityWiseTemplates> templateList;
	
	private Boolean isactive = Boolean.TRUE;
	List<MasterTemplate> masterTemplateList;
	public CommunityTemplateLinkingDTO(Long id, String communityId, List<CommunityWiseTemplates> templateList) {
		this.id = id;
		this.communityId = communityId;
		this.templateList = templateList;
	}
	public CommunityTemplateLinkingDTO(Long id, String communityId, List<CommunityWiseTemplates> templateList, List<MasterTemplate> masterTemplateList) {
		this.id = id;
		this.communityId = communityId;
		this.templateList = templateList;
		this.masterTemplateList = masterTemplateList;
	}
	
	
	
}
