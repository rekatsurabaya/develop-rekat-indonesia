package com.dure.imonitor.cases.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "indicatorQuestionLinking")
public class IndicatorQuestionLinking extends BaseDocument implements Serializable {

	@Transient
    public static final String SEQUENCE_NAME = "indicator_question_linking_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	
	private List<IndicatorQuestionMapping> indicatorQuestionMapping;

	public IndicatorQuestionLinking(Long id, @NotBlank @Size(max = 20) String communityId,
			List<IndicatorQuestionMapping> indicatorQuestionMapping,String createdBy,String lastModifiedBy,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.indicatorQuestionMapping = indicatorQuestionMapping;
		this.createdBy = createdBy;
		this.lastModifiedBy= lastModifiedBy;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
	
	
	
	
}
