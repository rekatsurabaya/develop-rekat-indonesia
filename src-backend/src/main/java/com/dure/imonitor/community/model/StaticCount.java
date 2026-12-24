package com.dure.imonitor.community.model;

import java.util.Date;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "static_count")
public class StaticCount {

    @Id
    private String id;
    private String communityId;
    private Map<String, Long> counter;
    private Map<String, Boolean> enableStaticCount;
    
    
	 private Map<String, Boolean> enableChart;
	 
	 private Map<String,Object> translateChart;
	 
	 private Map<String,Long> orderChart;
	 
    private String surveyCategory;
    
    private Map<String,Object> resetTranslateChart; 
    
    private Map<String, Boolean> enableResetedTranlate;
	 
	 private String lastCounterUpdatedBy;

	 private String lastEnableStaticCountUpdatedBy;
	 
	 private String lastEnableChartUpdatedBy;
	 
	 private String lastTranslateChartUpdatedBy;
	 
	 private String lastOrderChartUpdatedBy;
	 
	 
	 //Archive'
	 private Map<String, Long> archivedCounter;
	 private Map<String, Boolean> archivedEnableStaticCount;
	 private Map<String, Boolean> archivedEnableChart;
	 private Map<String, Object> archivedTranslateChart;
	 private Map<String, Long> archivedOrderChart;
	 private Map<String, Boolean> archivedEnableResetedTranlate;
	 private Map<String,Object> archivedResetedTranlateChart;
	 
	 private Map<String,String> keyDeletedBy;
	 private Map<String,Date> keyDeletedOn;	
    

}