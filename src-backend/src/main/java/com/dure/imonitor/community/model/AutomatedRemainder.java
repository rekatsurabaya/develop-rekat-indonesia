package com.dure.imonitor.community.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.RemainderQuestionnaire;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "automatedRemainder")
public class AutomatedRemainder extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "automated_remainder_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	
	private String remainderType;
	
	private String remainderDescription;
	
	private List<String> timezone;
	
	private String time;
	
	private Date fromDate;
	
	private Date toDate;
	
	private RemainderQuestionnaire remainderQuestionnaire;
	
	private Long languageId;
	
	private Boolean isActive;

	public AutomatedRemainder(Long id, @NotBlank @Size(max = 20) String communityId,String remainderType,String remainderDescription,  List<String> timezone,String time, Date fromDate,
			Date toDate, RemainderQuestionnaire remainderQuestionnaire, Long languageId, Boolean isActive,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.remainderType = remainderType;
		this.remainderDescription = remainderDescription;
		this.timezone = timezone;
		this.time = time;
		this.fromDate = fromDate;
		this.toDate = toDate;
		this.remainderQuestionnaire = remainderQuestionnaire;
		this.languageId = languageId;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
	
	
}
