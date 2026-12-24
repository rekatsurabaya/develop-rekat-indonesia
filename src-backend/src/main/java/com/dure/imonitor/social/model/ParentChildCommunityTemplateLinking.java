package com.dure.imonitor.social.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONArray;

@Data
@ToString
@Document(collection = "parentChild_CommunityTemplateLinking")
public class ParentChildCommunityTemplateLinking{

	@Transient
	public static final String SEQUENCE_NAME = "parentchild_community_template_linking_sequence";

	@Id
	@Indexed(unique = true)
	private long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	@NotNull
	private String communityId;

	private String communityName;

	private String templateType;
	
	private JSONArray childCommunities;
	
	private Boolean isactive = Boolean.FALSE;

	public ParentChildCommunityTemplateLinking(long id, @NotBlank @Size(max = 20) @NotNull String communityId,
			String communityName, String templateType, JSONArray childCommunities, Boolean isactive) {
		this.id = id;
		this.communityId = communityId;
		this.communityName = communityName;
		this.templateType = templateType;
		this.childCommunities = childCommunities;
		this.isactive = isactive;
	}
	
	public ParentChildCommunityTemplateLinking() {
		
	}
	
	
	
}
