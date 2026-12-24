package com.dure.imonitor.mongocharts.response;

import com.dure.imonitor.mongocharts.model.MongochartsConfiguration;

import lombok.Data;

@Data
public class GetMongochartsConfigurationResponse {

	private MongochartsConfiguration mongochartsConfiguration;
}
