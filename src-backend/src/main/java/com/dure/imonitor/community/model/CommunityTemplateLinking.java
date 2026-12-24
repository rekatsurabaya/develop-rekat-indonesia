package com.dure.imonitor.community.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.CommunityWiseTemplates;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "community_templateLinking")
public class CommunityTemplateLinking extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "communitytemplatelinking_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	
	private List<CommunityWiseTemplates> templateList;
	
	private Boolean isactive = Boolean.TRUE;

	public CommunityTemplateLinking(Long id, @NotBlank @Size(max = 20) String communityId,
			List<CommunityWiseTemplates> templateList) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.templateList = templateList;
		this.createdDate = new Date();
	}

	public CommunityTemplateLinking() {
	}
}
