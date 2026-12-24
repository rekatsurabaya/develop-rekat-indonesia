package com.dure.imonitor.mongocharts.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.mongocharts.pojo.ChartsConfiguration;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;



@Data
@ToString
@Document(collection = "mongochartConfiguration")
public class MongochartsConfiguration extends BaseDocument {

	@Transient
    public static final String SEQUENCE_NAME = "mongochart_configuration_sequence";

	@Id
	@Indexed(unique = true)
	private long id;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	private String baseUrl;
	private List<ChartsConfiguration> mongoChartsList;
	
	public MongochartsConfiguration() {
	}

	public MongochartsConfiguration(long id, @NotBlank @Size(max = 20) String communityId, String baseUrl,
			List<ChartsConfiguration> mongoChartsList,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.baseUrl = baseUrl;
		this.mongoChartsList = mongoChartsList;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
	
}

