package com.dure.imonitor.getinvolved.model;

import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.dto.CommunityCategoryQuestionsDTO;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "community_category_questions")
public class CommunityCategoryQuestions extends BaseDocument {

	private static final long serialVersionUID = 1L;

	@Transient
    public static final String SEQUENCE_NAME = "community_category_question_sequence";
    
    @Transient
    public static final String COMMUNITY_QUESTION_ID_SEQUENCE_NAME = "community_category_question_id_sequence";

    @Id
    @Indexed(unique = true)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Indexed
    private String communityId;
    
    @Indexed
    private Long questionId;
    
    @Indexed
    private Long languageId;
    private String title;
	private String description;
	private String questionName;
	private String questionType;
	private String questionCategory;
	private String subType;
	private Map<Integer, String> optionMap;
	private Map<Integer , Boolean> hiddenOptions;
	private Map<Integer, String> colorMap;
	private Boolean isActive = Boolean.TRUE;
	private Long sequenceId;
	private Boolean isVisibleforApp = Boolean.TRUE;
	
    public CommunityCategoryQuestionsDTO getCommunityCategoryQuestionsDTO() {
        return new CommunityCategoryQuestionsDTO(id, communityId, questionId, languageId, title, description,
        	questionName, questionType, questionCategory,subType,optionMap, hiddenOptions,colorMap,
        		isActive, sequenceId, createdDate, lastModifiedDate, createdBy, lastModifiedBy , isVisibleforApp);
    }
    
}

