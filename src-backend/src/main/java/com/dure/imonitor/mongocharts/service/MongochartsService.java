package com.dure.imonitor.mongocharts.service;

import com.dure.imonitor.mongocharts.request.AddMongoChartConfigurationRequest;
import com.dure.imonitor.mongocharts.request.GetMongochartsConfigurationRequest;
import com.dure.imonitor.mongocharts.request.UpdateMongoChartConfigurationRequest;
import com.dure.imonitor.mongocharts.response.GetMongochartsConfigurationResponse;
import com.dure.imonitor.user.dto.UserDTO;

public interface MongochartsService {

	String addMongoChartConfiguration(AddMongoChartConfigurationRequest addMongoChartConfigurationRequest,
			UserDTO userDTO);

	String updateMongoChartConfiguration(UpdateMongoChartConfigurationRequest updateMongoChartConfigurationRequest,
			UserDTO userDTO);

	GetMongochartsConfigurationResponse getMongochartsConfiguration(
			GetMongochartsConfigurationRequest getMongochartsConfigurationRequest, UserDTO userDTO);

}
