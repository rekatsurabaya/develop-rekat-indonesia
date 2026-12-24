package com.dure.imonitor.user.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.pojo.UserIndicatorQuestionMapping;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection="userIndicatorQuestionLinking")
public class UserIndicatorQuestionLinking extends BaseDocument {
	@Transient
    public static final String SEQUENCE_NAME = "user_indicator_question_linking_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	
	private List<UserIndicatorQuestionMapping> userIndicatorQuestionMapping;

	public UserIndicatorQuestionLinking(Long id, @NotBlank @Size(max = 20) String communityId,
			List<UserIndicatorQuestionMapping> userIndicatorQuestionMapping,String createdBy,String lastModifiedBy,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.userIndicatorQuestionMapping = userIndicatorQuestionMapping;
		this.createdBy = createdBy;
		this.lastModifiedBy= lastModifiedBy;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
}
