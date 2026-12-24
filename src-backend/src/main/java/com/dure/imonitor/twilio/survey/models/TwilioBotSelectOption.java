package com.dure.imonitor.twilio.survey.models;

import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.response.CommunityListResponse;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.SurveySection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Document(collection = "Bot_Select_Option")
public class TwilioBotSelectOption {

	@Transient
	public static final String SEQUENCE_NAME = "Bot_Select_Option";
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;
	@Indexed
	private String fromNumber;
    private String communityId;
    private String communityName;
    private String languageName;
	private String botUrl;
	private List<CommunityListResponse> communities;
	private List<MasterSurvey> surveys;
	private List<SurveySection> sections;
	private List<CommunityLanguageLinking> languages;
//	private Map<String, String> responses = new HashedMap();
	private Long languageId;
	private Long surveyId;
	private Long sectionId;
    private int questionIndex;
    private String lastSelectedOption;

}
