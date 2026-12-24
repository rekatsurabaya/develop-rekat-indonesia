package com.dure.imonitor.mongocharts.service.impl;

import java.util.Date;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.mongocharts.model.MongochartsConfiguration;
import com.dure.imonitor.mongocharts.repos.MongochartsConfigurationRepository;
import com.dure.imonitor.mongocharts.request.AddMongoChartConfigurationRequest;
import com.dure.imonitor.mongocharts.request.GetMongochartsConfigurationRequest;
import com.dure.imonitor.mongocharts.request.UpdateMongoChartConfigurationRequest;
import com.dure.imonitor.mongocharts.response.GetMongochartsConfigurationResponse;
import com.dure.imonitor.mongocharts.service.MongochartsService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.transaction.Transactional;


@Service
@Transactional
public class MongochartsServiceImpl implements MongochartsService {

	private static final Logger logger = LogManager.getLogger(MongochartsServiceImpl.class);
	
	@Autowired
	private MongochartsConfigurationRepository mongochartsConfigurationRepository;

	@Override
	public String addMongoChartConfiguration(AddMongoChartConfigurationRequest addMongoChartConfigurationRequest,
			UserDTO userDTO) {
		logger.info("MongochartsServiceImpl - Inside addMongoChartConfiguration method");
		try {
			if(addMongoChartConfigurationRequest.getCommunityId() != null && addMongoChartConfigurationRequest.getBaseUrl() != null) {
				if (!mongochartsConfigurationRepository.existsByCommunityId(addMongoChartConfigurationRequest.getCommunityId())) {
					MongochartsConfiguration mongochartsConfiguration = new MongochartsConfiguration(
							SequenceGenerator.generateSequence(MongochartsConfiguration.SEQUENCE_NAME),
							addMongoChartConfigurationRequest.getCommunityId(), addMongoChartConfigurationRequest.getBaseUrl(),
							addMongoChartConfigurationRequest.getMongoChartsList(),new Date(),new Date());

					mongochartsConfigurationRepository.save(mongochartsConfiguration);
					return DashboardMessages.MSG_MONGO_CHARTS_CONFIGURATION;
				}
				throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updateMongoChartConfiguration(
			UpdateMongoChartConfigurationRequest updateMongoChartConfigurationRequest, UserDTO userDTO) {
		logger.info("MongochartsServiceImpl - Inside addMongoChartConfiguration method");
		try {
			if(updateMongoChartConfigurationRequest.getId() != 0L && updateMongoChartConfigurationRequest.getCommunityId() != null) {
				if (mongochartsConfigurationRepository.existsByIdAndCommunityId(updateMongoChartConfigurationRequest.getId(),updateMongoChartConfigurationRequest.getCommunityId())) {
					MongochartsConfiguration mongochartsConfiguration = mongochartsConfigurationRepository.findByIdAndCommunityId(updateMongoChartConfigurationRequest.getId(),updateMongoChartConfigurationRequest.getCommunityId());
					mongochartsConfiguration = new MongochartsConfiguration(
							mongochartsConfiguration.getId(),
							mongochartsConfiguration.getCommunityId(), updateMongoChartConfigurationRequest.getBaseUrl(),
							updateMongoChartConfigurationRequest.getMongoChartsList(),mongochartsConfiguration.getCreatedDate(),new Date());

					mongochartsConfigurationRepository.save(mongochartsConfiguration);
					return DashboardMessages.MSG_MONGO_CHARTS_CONFIGURATION;
				}
				throw new BadRequestException(ErrorMessages.DUPLICATE_ENTRY);
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	

	@Override
	public GetMongochartsConfigurationResponse getMongochartsConfiguration(
			GetMongochartsConfigurationRequest getMongochartsConfigurationRequest, UserDTO userDTO) {
		logger.info("MongochartsServiceImpl - Inside getMongochartsConfiguration method");
		try {
			if(getMongochartsConfigurationRequest.getCommunityId() != null) {
				if (mongochartsConfigurationRepository.existsByCommunityId(getMongochartsConfigurationRequest.getCommunityId())) {
					GetMongochartsConfigurationResponse getMongochartsConfigurationResponse = new GetMongochartsConfigurationResponse();
					MongochartsConfiguration mongochartsConfiguration = mongochartsConfigurationRepository.findByCommunityId(getMongochartsConfigurationRequest.getCommunityId());
					getMongochartsConfigurationResponse.setMongochartsConfiguration(mongochartsConfiguration);
					return getMongochartsConfigurationResponse;
				}
				throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
}
