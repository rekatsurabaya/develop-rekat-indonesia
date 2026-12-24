package com.dure.imonitor.community.model;

import java.time.LocalDateTime;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Document(collection = "excelgeneration_dates")
public class ExcelGenerationDates {
	@Transient
    public static final String SEQUENCE_NAME = "excelgenerationdates_Sequence";
	
	    @Id
	    @Indexed(unique = true)
	    private Long id;
	    private String communityId;
	    private LocalDateTime lastCommunityExcelGenerationDate;
	    private LocalDateTime lastReportExcelGenerationDate;
	    private LocalDateTime lastServiceExcelGenerationDate;
	    private LocalDateTime lastSurveyExcelGenerationDate;
	    private LocalDateTime lastFacilityExcelGenerationDate;
	    private LocalDateTime lastDistrictExcelGenerationDate;

}
