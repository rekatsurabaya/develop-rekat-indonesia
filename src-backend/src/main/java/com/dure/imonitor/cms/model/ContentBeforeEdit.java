package com.dure.imonitor.cms.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cms.pojo.ChildContent;
import com.dure.imonitor.cms.pojo.Content;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "cms_backup_data")
public class ContentBeforeEdit extends BaseDocument{

	@Id
	@Indexed(unique = true)
	private Long id;
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	private Long contentId;
	private Long parentId;
	private String parentName;
	private String contentType;
	private String contentName;
	private List<Content> contentList;
	private List<ChildContent> child;
	private Boolean hasChild;
	private Integer languageId;
	private String locale;
}
