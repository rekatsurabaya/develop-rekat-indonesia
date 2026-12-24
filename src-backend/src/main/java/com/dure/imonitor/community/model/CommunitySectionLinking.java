package com.dure.imonitor.community.model;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.LayoutDetails;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "community_section_linking")
public class CommunitySectionLinking extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "community_section_linking_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@Indexed
	private String communityId;

	private Long sectionId;

	private String sectionName;

	private Map<String, List<LayoutDetails>> layoutMap = new LinkedHashMap<>();

	private LinkedHashMap<String, String> keyValueMap = new LinkedHashMap<String, String>();

	private Boolean isActive;

	private Boolean userConsentFlag;

	private Boolean feedbackMobileFlag;

	private Boolean feedbackDesktopFlag;

	private Long templateId;

	private String appVersion = Constants.APP_VERSION;

	private Boolean forceUpdate = Boolean.FALSE;

	private Boolean softUpdate = Boolean.FALSE;

	private Boolean isImageCapture = Boolean.TRUE;

	private Boolean isCameraCapture = Boolean.TRUE;

	private Boolean isVideoCapture = Boolean.TRUE;

	private Boolean isAudioCapture = Boolean.TRUE;

	private Long userReportingThreshold;

	private String forceUpdateText;
	private Integer imageSize;

	private Integer videoSize;

	public CommunitySectionLinking() {
	}

	public CommunitySectionLinking(Long id, String communityId, Long sectionId, String sectionName,
			Map<String, List<LayoutDetails>> layoutMap, LinkedHashMap<String, String> keyValueMap, Boolean isActive,
			Boolean userConsentFlag, Boolean feedbackMobileFlag, Boolean feedbackDesktopFlag, Long templateId,
			String appVersion, Boolean forceUpdate, Boolean softUpdate, Long userReportingThreshold, Date createdDate,
			Date lastModifiedDate, String forceUpdateText, Integer imageSize, Integer videoSize) {
		this.id = id;
		this.communityId = communityId;
		this.sectionId = sectionId;
		this.sectionName = sectionName;
		this.layoutMap = layoutMap;
		this.keyValueMap = keyValueMap;
		this.isActive = isActive;
		this.userConsentFlag = userConsentFlag;
		this.feedbackMobileFlag = feedbackMobileFlag;
		this.feedbackDesktopFlag = feedbackDesktopFlag;
		this.templateId = templateId;
		this.appVersion = appVersion;
		this.forceUpdate = forceUpdate;
		this.softUpdate = softUpdate;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.forceUpdateText = forceUpdateText;
		this.imageSize = imageSize;
		this.videoSize = videoSize;

	}

}
