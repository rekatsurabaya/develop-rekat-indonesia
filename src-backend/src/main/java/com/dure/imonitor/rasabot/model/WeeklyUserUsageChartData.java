package com.dure.imonitor.rasabot.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONObject;

@Data
@Document(collection = "weeklyUserUsageData")
@AllArgsConstructor
@NoArgsConstructor
public class WeeklyUserUsageChartData {
	@Transient
    public static final String SEQUENCE_NAME = "weekly_user_usage_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String communityId;
	
	private JSONObject weeklyUserUsageData;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date modifiedDate;
}
