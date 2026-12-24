package com.dure.imonitor.getinvolved.service.impl;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.dto.CommunityCategoryQuestionsDTO;
import com.dure.imonitor.getinvolved.dto.RegistrationQuestionsDTO;
import com.dure.imonitor.getinvolved.model.CommunityCategoryQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.repos.CommunityCategoryQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.getinvolved.request.AddCommunityQuestionList;
import com.dure.imonitor.getinvolved.request.AddCommunityQuestionsRequest;
import com.dure.imonitor.getinvolved.request.AddRegistrationDependentQuestionsRequest;
import com.dure.imonitor.getinvolved.request.AddRegistrationQuestionRequest;
import com.dure.imonitor.getinvolved.request.CloneMultipleRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.CloneRegistrationQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditCommunityQuestionByCategoryRequest;
import com.dure.imonitor.getinvolved.request.EditCommunityQuestionList;
import com.dure.imonitor.getinvolved.request.EditRegistrationDependentQuestion;
import com.dure.imonitor.getinvolved.request.EditRegistrationDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditRegistrationQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditRegistrationQuestionnaireRequest;
import com.dure.imonitor.getinvolved.request.GetCommunityCategoryQuestionByIdRequest;
import com.dure.imonitor.getinvolved.request.GetCommunityQuestionRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsByQuestionIdRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsForAllLanguageRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.InactiveRegistrationDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.InactiveRegistrationQuestionRequest;
import com.dure.imonitor.getinvolved.request.QuestionListForCloning;
import com.dure.imonitor.getinvolved.request.RearrangeRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.RegistrationDependentQuestionsRequest;
import com.dure.imonitor.getinvolved.request.RegistrationQuestionSequence;
import com.dure.imonitor.getinvolved.request.RegistrationQuestionnaireRequest;
import com.dure.imonitor.getinvolved.response.CommunityCategoryQuestionsResponse;
import com.dure.imonitor.getinvolved.response.CommunityQuestionDetails;
import com.dure.imonitor.getinvolved.response.GetCommunityCategoryQuestionByIdList;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsAppResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsByIdResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsByQuestionIdResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsForAllLanguageResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsAppResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionAppResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class RegistrationServiceImpl implements RegistrationService {

	private static final Logger logger = LogManager.getLogger(RegistrationServiceImpl.class);

	@Autowired
	RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;

	@Autowired
	RegistrationQuestionsRepository registrationQuestionsRepository;

	@Autowired
	CommunityCategoryQuestionsRepository communityCategoryQuestionsRepository;

	@Autowired
	MongoTemplate mongoTemplate;

	@Autowired
	private RedisKeyUtils redisKeyUtils;

	@Override
	public String addRegistrationQuestion(AddRegistrationQuestionRequest addRegistrationQuestionRequest,
			UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside addRegistrationQuestion method");

		try {

			Long questionId = SequenceGenerator
					.generateSequence(RegistrationQuestions.REGISTRATION_QUESTIONS_ID_SEQUENCE_NAME);

			Long sequenceId = 0l;

			for (RegistrationQuestionnaireRequest registrationQuestionnaireRequest : addRegistrationQuestionRequest
					.getRegistrationQuestionnaireList()) {

				sequenceId = registrationQuestionsRepository.countByCommunityIdAndLanguageId(
						addRegistrationQuestionRequest.getCommunityId(),
						registrationQuestionnaireRequest.getLanguageId());

				RegistrationQuestions registrationQuestions = new RegistrationQuestions(
						SequenceGenerator.generateSequence(RegistrationQuestions.SEQUENCE_NAME),
						addRegistrationQuestionRequest.getCommunityId(), questionId,
						registrationQuestionnaireRequest.getLanguageId(), registrationQuestionnaireRequest.getTitle(),
						registrationQuestionnaireRequest.getDescription(),
						registrationQuestionnaireRequest.getQuestion(), registrationQuestionnaireRequest.getName(),
						registrationQuestionnaireRequest.getType(), registrationQuestionnaireRequest.getOptionMap(),
						registrationQuestionnaireRequest.getHiddenOptions(),
						registrationQuestionnaireRequest.getValidations() != null
								? registrationQuestionnaireRequest.getValidations()
								: null,
						registrationQuestionnaireRequest.getIsValidation(),
						registrationQuestionnaireRequest.getIsMandatory(), Boolean.TRUE, (sequenceId + 1l),
						registrationQuestionnaireRequest.getDependentQuestion(),
						registrationQuestionnaireRequest.getDependentOption(),
						registrationQuestionnaireRequest.getIsVisibleforApp());

				registrationQuestions.setCreatedDate(CommonUtils.getCurrentDate());
				registrationQuestions.setCommonIdentifier(registrationQuestionnaireRequest.getCommonIdentifier());
				if(registrationQuestionnaireRequest.getQuestionCategory() != null)
					registrationQuestions.setQuestionCategory(registrationQuestionnaireRequest.getQuestionCategory());
				registrationQuestions.setIsExtensionChatQuestion(registrationQuestionnaireRequest.getIsExtensionChatQuestion()!=null?registrationQuestionnaireRequest.getIsExtensionChatQuestion():Boolean.FALSE);
				if(registrationQuestionnaireRequest.getOptionLabelMap()!=null)
				{
					registrationQuestions.setOptionLabelMap(registrationQuestionnaireRequest.getOptionLabelMap());
				}
				registrationQuestions.setImageTags(registrationQuestionnaireRequest.getImageTags() != null ? registrationQuestionnaireRequest.getImageTags() : null);

				registrationQuestionsRepository.save(registrationQuestions);

			}
			redisKeyUtils.deleteDataFromCache(addRegistrationQuestionRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return DashboardMessages.MSG_REGISTRATION_QUESTION_ADDITION;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String addRegistrationDependentQuestions(
			@Valid AddRegistrationDependentQuestionsRequest addRegistrationDependentQuestionsRequest, UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside addRegistrationDependentQuestions method");
		try {
			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			if (Objects.nonNull(addRegistrationDependentQuestionsRequest.getDependentQuestionsList())) {

				Long sequenceId = 0l;

				Long subQuestionId = SequenceGenerator
						.generateSequence(RegistrationDependentQuestions.REGISTRATION_SUBQUESTION_ID_SEQUENCE_NAME);

				for (RegistrationDependentQuestionsRequest registrationDependentQuestionsRequest : addRegistrationDependentQuestionsRequest
						.getDependentQuestionsList()) {

					if (addRegistrationDependentQuestionsRequest.getSubQuestionId() != null
							&& addRegistrationDependentQuestionsRequest.getSubQuestionId().intValue() != 0)
						sequenceId = registrationDependentQuestionsRepository
								.countByLanguageIdAndQuestionIdAndDependentSubQuestionId(
										registrationDependentQuestionsRequest.getLanguageId(),
										addRegistrationDependentQuestionsRequest.getQuestionId(),
										addRegistrationDependentQuestionsRequest.getSubQuestionId());
					else
						sequenceId = registrationDependentQuestionsRepository
								.countByLanguageIdAndQuestionIdAndSubQuestionId(
										registrationDependentQuestionsRequest.getLanguageId(),
										addRegistrationDependentQuestionsRequest.getQuestionId(),
										SequenceGenerator.generateSequence(
												RegistrationDependentQuestions.REGISTRATION_SUBQUESTION_ID_SEQUENCE_NAME));

					RegistrationDependentQuestions registrationDependentQuestions = new RegistrationDependentQuestions(
							SequenceGenerator.generateSequence(RegistrationDependentQuestions.SEQUENCE_NAME),
							registrationDependentQuestionsRequest.getLanguageId(),
							addRegistrationDependentQuestionsRequest.getQuestionId(), subQuestionId,
							addRegistrationDependentQuestionsRequest.getSubQuestionId() != null
									? addRegistrationDependentQuestionsRequest.getSubQuestionId()
									: 0L,
							registrationDependentQuestionsRequest.getTitle(),
							registrationDependentQuestionsRequest.getSelectedOption(),
							registrationDependentQuestionsRequest.getQuestion(),
							registrationDependentQuestionsRequest.getName(),
							registrationDependentQuestionsRequest.getType(),
							registrationDependentQuestionsRequest.getOptionMap(),
							registrationDependentQuestionsRequest.getHiddenOptions(),
							registrationDependentQuestionsRequest.getValidations() != null
									? registrationDependentQuestionsRequest.getValidations()
									: null,
							registrationDependentQuestionsRequest.getIsValidations() != null
									? registrationDependentQuestionsRequest.getIsValidations()
									: null,
							registrationDependentQuestionsRequest.getIsMandatory(), Boolean.TRUE, (sequenceId + 1l),
							null,
							addRegistrationDependentQuestionsRequest.getCommunityId() != null
									? addRegistrationDependentQuestionsRequest.getCommunityId()
									: null,
							registrationDependentQuestionsRequest.getIsVisibleforApp());

					registrationDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());
					registrationDependentQuestions.setCommonIdentifier(registrationDependentQuestionsRequest.getCommonIdentifier());
					if (registrationDependentQuestionsRequest.getOptionLabelMap() != null) {
						registrationDependentQuestions.setOptionLabelMap(registrationDependentQuestionsRequest.getOptionLabelMap());
					}
					registrationDependentQuestions.setImageTags(registrationDependentQuestionsRequest.getImageTags() != null
									? registrationDependentQuestionsRequest.getImageTags()
									: null);
					registrationDependentQuestionsRepository.save(registrationDependentQuestions);
				}
			}
			redisKeyUtils.deleteDataFromCache(addRegistrationDependentQuestionsRequest.getCommunityId(),RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return DashboardMessages.MSG_REGISTRATION_DEPENDENT_QUESTION_ADDITION;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String rearrangeRegistrationQuestions(
			@Valid RearrangeRegistrationQuestionsRequest rearrangeRegistrationQuestionsRequest, UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside rearrangeRegistrationQuestions method");

		try {

			// TODO: Need to Update UpdatedBy Fields

			for (RegistrationQuestionSequence registrationQuestionSequence : rearrangeRegistrationQuestionsRequest
					.getRegistrationQuestionSequenceList()) {

				if (rearrangeRegistrationQuestionsRequest.getQuestionId().intValue() == 0) {

					List<RegistrationQuestions> registrationQuestionList = registrationQuestionsRepository
							.findByCommunityId(rearrangeRegistrationQuestionsRequest.getCommunityId());
					List<RegistrationQuestions> saveRegistrationList = new ArrayList<RegistrationQuestions>();
					for (RegistrationQuestions registrationQuestions : registrationQuestionList) {
						if (registrationQuestions.getQuestionId().intValue() == registrationQuestionSequence
								.getQuestionId().intValue()) {
							registrationQuestions.setSequenceId(registrationQuestionSequence.getSequenceId());
							saveRegistrationList.add(registrationQuestions);
						}
					}
					registrationQuestionsRepository.saveAll(saveRegistrationList);

				} else {
					childQuestionSequenceChange(rearrangeRegistrationQuestionsRequest, registrationQuestionSequence);
				}
			}

			return DashboardMessages.MSG_REGISTRATION_REARRAGE_QUESTIONS;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String inactiveRegistrationQuestion(
			@Valid InactiveRegistrationQuestionRequest inactiveRegitrationQuestionRequest, UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside inactiveRegistrationQuestion method");

		try {

			if (registrationQuestionsRepository.existsByCommunityIdAndQuestionId(
					inactiveRegitrationQuestionRequest.getCommunityId(),
					inactiveRegitrationQuestionRequest.getQuestionId())) {

				List<RegistrationQuestions> registrationQuestionsList = registrationQuestionsRepository
						.findByCommunityIdAndQuestionId(inactiveRegitrationQuestionRequest.getCommunityId(),
								inactiveRegitrationQuestionRequest.getQuestionId());

				List<RegistrationQuestions> tempRegistrationQuestionsList = new ArrayList<RegistrationQuestions>();
				for (RegistrationQuestions registrationQuestions : registrationQuestionsList) {
					registrationQuestions.setIsActive(inactiveRegitrationQuestionRequest.getIsActive());
					tempRegistrationQuestionsList.add(registrationQuestions);
				}
				registrationQuestionsRepository.saveAll(tempRegistrationQuestionsList);

				List<RegistrationDependentQuestions> registrationDepedentQuestionList = registrationDependentQuestionsRepository
						.findByQuestionId(inactiveRegitrationQuestionRequest.getQuestionId());

				List<RegistrationDependentQuestions> tempDependentList = new ArrayList<RegistrationDependentQuestions>();

				for (RegistrationDependentQuestions registrationDependentQuestions : registrationDepedentQuestionList) {

					registrationDependentQuestions.setIsActive(inactiveRegitrationQuestionRequest.getIsActive());
					tempDependentList.add(registrationDependentQuestions);
				}
				registrationDependentQuestionsRepository.saveAll(tempDependentList);

				return DashboardMessages.MSG_REGISTRATION_QUESTION_UPDATE;
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String inactiveRegistrationDependentQuestion(
			@Valid InactiveRegistrationDependentQuestionRequest inactiveRegistrationDependentQuestionRequest,
			UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside inactiveRegistrationDependentQuestion method");

		try {

			if (registrationDependentQuestionsRepository
					.existsBySubQuestionId(inactiveRegistrationDependentQuestionRequest.getSubQuestionId())) {

				List<RegistrationDependentQuestions> registrationDependentQuestionList = registrationDependentQuestionsRepository
						.findBySubQuestionId(inactiveRegistrationDependentQuestionRequest.getSubQuestionId());

				List<RegistrationDependentQuestions> tempRegistrationQuestionsList = new ArrayList<RegistrationDependentQuestions>();
				for (RegistrationDependentQuestions registrationDependentQuestions : registrationDependentQuestionList) {
					registrationDependentQuestions
							.setIsActive(inactiveRegistrationDependentQuestionRequest.getIsActive());
					tempRegistrationQuestionsList.add(registrationDependentQuestions);
				}
				registrationDependentQuestionsRepository.saveAll(tempRegistrationQuestionsList);

				List<RegistrationDependentQuestions> childDependentQuestionList = registrationDependentQuestionsRepository
						.findByDependentSubQuestionId(inactiveRegistrationDependentQuestionRequest.getSubQuestionId());
				if (childDependentQuestionList != null && childDependentQuestionList.size() > 0) {
					tempRegistrationQuestionsList = new ArrayList<RegistrationDependentQuestions>();
					for (RegistrationDependentQuestions registrationDependentQuestions : childDependentQuestionList) {
						registrationDependentQuestions
								.setIsActive(inactiveRegistrationDependentQuestionRequest.getIsActive());
						tempRegistrationQuestionsList.add(registrationDependentQuestions);
					}
					registrationDependentQuestionsRepository.saveAll(tempRegistrationQuestionsList);
				}

				return DashboardMessages.MSG_REGISTRATION_DEPENDENT_QUESTION_INACTIVE;
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetRegistrationQuestionsAppResponse> getRegistrationQuestions(
			@Valid GetRegistrationQuestionsRequest getRegistrationQuestionsRequest, UserDTO userDTO) {

		
		
		logger.info("RegistrationServiceImpl - Inside getRegistrationQuestions method");

		try {

			List<RegistrationQuestions> registrationQuestionList = new ArrayList<RegistrationQuestions>();
			if (getRegistrationQuestionsRequest.getIsExtensionChatQuestion()) {
				if (getRegistrationQuestionsRequest.getQuestionCategory() != null) {
					registrationQuestionList = registrationQuestionsRepository
							.findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsTrueAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
									getRegistrationQuestionsRequest.getCommunityId(),
									getRegistrationQuestionsRequest.getLanguageId(),
									getRegistrationQuestionsRequest.getQuestionCategory());
				} else {
					registrationQuestionList = registrationQuestionsRepository
							.findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsTrueAndIsActiveIsTrueOrderBySequenceIdAsc(
									getRegistrationQuestionsRequest.getCommunityId(),
									getRegistrationQuestionsRequest.getLanguageId());
				}
				return getRegistrationQuestionnair(registrationQuestionList.stream()
						.map(RegistrationQuestions::getRegistrationQuestionsDTO).collect(Collectors.toList()));
			} else {
//				Query query= new Query(Criteria.where("communityId").is(getRegistrationQuestionsRequest.getCommunityId())).
//						addCriteria(Criteria.where("languageId").is(getRegistrationQuestionsRequest.getLanguageId())).
//						addCriteria(Criteria.where("isExtensionChatQuestion").is(false).orOperator().exists(Criteria.where("isExtensionChatQuestion").is())).
//						addCriteria(Criteria.where("isActive").is(true));
//				registrationQuestionList=mp.find(query,RegistrationQuestions.class);
//System.out.println(registrationQuestionList);

				Query query = new Query(
						Criteria.where("communityId").is(getRegistrationQuestionsRequest.getCommunityId()))
						.addCriteria(Criteria.where("languageId").is(getRegistrationQuestionsRequest.getLanguageId()))
						.addCriteria(Criteria.where("isActive").is(true))
						 .addCriteria(Criteria.where("isVisibleforApp").ne(false)) //new 
						.addCriteria(new Criteria().orOperator(Criteria.where("isExtensionChatQuestion").exists(false),			
								Criteria.where("isExtensionChatQuestion").is(false)));

				query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

				registrationQuestionList = mongoTemplate.find(query, RegistrationQuestions.class);
//System.out.println(registrationQuestionList.size());

//if (getRegistrationQuestionsRequest.getQuestionCategory() != null) {
//					registrationQuestionList = registrationQuestionsRepository
//							.findByCommunityIdAndLanguageIdAndQuestionCategoryAndIsExtensionChatQuestionExistsAndIsActiveIsTrueOrderBySequenceIdAsc(
//									getRegistrationQuestionsRequest.getCommunityId(),
//									getRegistrationQuestionsRequest.getLanguageId(),
//									getRegistrationQuestionsRequest.getQuestionCategory(),Boolean.FALSE);
//				} else {
//					registrationQuestionList = registrationQuestionsRepository
//							.findByCommunityIdAndLanguageIdAndIsActiveIsTrueAndIsExtensionChatQuestionExistsAndOrderBySequenceIdAsc(
//									getRegistrationQuestionsRequest.getCommunityId(),
//									getRegistrationQuestionsRequest.getLanguageId(),Boolean.FALSE);
//				}
				return getRegistrationQuestionnair(registrationQuestionList.stream()
						.map(RegistrationQuestions::getRegistrationQuestionsDTO).collect(Collectors.toList()));
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<GetRegistrationQuestionsByQuestionIdResponse> getRegistrationQuestionsByQuestionId(
			@Valid GetRegistrationQuestionsByQuestionIdRequest getRegistrationQuestionsByQuestionIdRequest,
			UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside getRegistrationQuestionsByQuestionId method");

		try {

			List<RegistrationQuestions> registrationQuestionsList = registrationQuestionsRepository
					.findByCommunityIdAndQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							getRegistrationQuestionsByQuestionIdRequest.getCommunityId(),
							getRegistrationQuestionsByQuestionIdRequest.getQuestionId());

			return getRegistrationDependentQuestionsByQuestionId(registrationQuestionsList.stream()
					.map(RegistrationQuestions::getRegistrationQuestionsDTO).collect(Collectors.toList()));

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String editRegistrationQuestions(@Valid EditRegistrationQuestionRequest editRegistrationQuestionRequest,
			UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside editRegistrationQuestions method");

		try {

			for (EditRegistrationQuestionnaireRequest questionRequest : editRegistrationQuestionRequest
					.getRegistrationQuestionnaireList()) {

				if (registrationQuestionsRepository.existsByCommunityIdAndQuestionIdAndLanguageId(
						editRegistrationQuestionRequest.getCommunityId(), questionRequest.getId(),
						questionRequest.getLanguageId())) {

					RegistrationQuestions registrationQuestions = registrationQuestionsRepository
							.findByCommunityIdAndQuestionIdAndLanguageId(
									editRegistrationQuestionRequest.getCommunityId(), questionRequest.getId(),
									questionRequest.getLanguageId());

					registrationQuestions.setTitle(questionRequest.getTitle());
					registrationQuestions.setDescription(questionRequest.getDescription());
					registrationQuestions.setQuestion(questionRequest.getQuestion());
					registrationQuestions.setName(questionRequest.getName());
					registrationQuestions.setType(questionRequest.getType());
				    registrationQuestions.setOptionMap(questionRequest.getOptionMap());
				    registrationQuestions.setHiddenOptions(questionRequest.getHiddenOptions()); // new
					if (questionRequest.getOptionLabelMap() != null) {
						registrationQuestions.setOptionLabelMap(questionRequest.getOptionLabelMap());
					}
					registrationQuestions.setIsMandatory(questionRequest.getIsMandatory());
					registrationQuestions.setValidations(questionRequest.getValidations());
					registrationQuestions.setDependentQuestion(questionRequest.getDependentQuestion());
					registrationQuestions.setDependentOption(questionRequest.getDependentOption());
					registrationQuestions.setCommonIdentifier(questionRequest.getCommonIdentifier());
					registrationQuestions.setIsVisibleforApp(questionRequest.getIsVisibleforApp());
					
					
					
					if (questionRequest.getQuestionCategory() != null)
						registrationQuestions.setQuestionCategory(questionRequest.getQuestionCategory());
					registrationQuestions.setImageTags(
							questionRequest.getImageTags() != null ? questionRequest.getImageTags() : null);

					registrationQuestionsRepository.save(registrationQuestions);

				} else
					addExtraQuestionsWithDifferentLanguageId(editRegistrationQuestionRequest, questionRequest);

			}
			redisKeyUtils.deleteDataFromCache(editRegistrationQuestionRequest.getCommunityId(),
					RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return DashboardMessages.MSG_REGISTRATION_QUESTION_UPDATE;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String editRegistrationDependentQuestions(
			@Valid EditRegistrationDependentQuestionRequest editRegistrationDependentQuestionRequest, UserDTO userDTO) {

		logger.info("SurveyServiceImpl - Inside editSurveyDependentQuestions method");

		try {

			for (EditRegistrationDependentQuestion editRegistrationQuestion : editRegistrationDependentQuestionRequest
					.getDependentQuestionsList()) {

				if (registrationDependentQuestionsRepository.existsByQuestionIdAndSubQuestionIdAndLanguageId(
						editRegistrationDependentQuestionRequest.getQuestionId(),
						editRegistrationDependentQuestionRequest.getSubQuestionId(),
						editRegistrationQuestion.getLanguageId())) {

					RegistrationDependentQuestions registrationDependentQuestions = registrationDependentQuestionsRepository
							.findByQuestionIdAndSubQuestionIdAndLanguageIdAndCommunityId(
									editRegistrationDependentQuestionRequest.getQuestionId(),
									editRegistrationDependentQuestionRequest.getSubQuestionId(),
									editRegistrationQuestion.getLanguageId(),
									editRegistrationDependentQuestionRequest.getCommunityId());
					if (Objects.isNull(registrationDependentQuestions.getDependentSubQuestionId()))
						registrationDependentQuestions.setDependentSubQuestionId(0L);
					registrationDependentQuestions.setTitle(editRegistrationQuestion.getTitle());
					registrationDependentQuestions.setName(editRegistrationQuestion.getName());
					registrationDependentQuestions.setQuestion(editRegistrationQuestion.getQuestion());
					registrationDependentQuestions.setType(editRegistrationQuestion.getType());
					registrationDependentQuestions.setOptionMap(editRegistrationQuestion.getOptionMap());
					registrationDependentQuestions.setHiddenOptions(editRegistrationQuestion.getHiddenOptions());					
					registrationDependentQuestions.setIsMandatory(editRegistrationQuestion.getIsMandatory());
					registrationDependentQuestions.setValidations(editRegistrationQuestion.getValidations());
					registrationDependentQuestions.setSelectedOption(editRegistrationQuestion.getSelectedOption());
					registrationDependentQuestions.setCommonIdentifier(editRegistrationQuestion.getCommonIdentifier());
					registrationDependentQuestions.setIsVisibleforApp(editRegistrationQuestion.getIsVisibleforApp());
					registrationDependentQuestions
							.setCommunityId(editRegistrationDependentQuestionRequest.getCommunityId());
					registrationDependentQuestions.setImageTags(
							editRegistrationQuestion.getImageTags() != null ? editRegistrationQuestion.getImageTags()
									: null);
					registrationDependentQuestionsRepository.save(registrationDependentQuestions);
				} else {
					Long sequenceId = 0l;

					if (editRegistrationDependentQuestionRequest.getDependentSubQuestionId() != null)
						sequenceId = registrationDependentQuestionsRepository
								.countByLanguageIdAndQuestionIdAndDependentSubQuestionId(
										editRegistrationQuestion.getLanguageId(),
										editRegistrationDependentQuestionRequest.getQuestionId(),
										editRegistrationDependentQuestionRequest.getSubQuestionId());
					else
						sequenceId = registrationDependentQuestionsRepository
								.countByLanguageIdAndQuestionIdAndSubQuestionId(
										editRegistrationQuestion.getLanguageId(),
										editRegistrationDependentQuestionRequest.getQuestionId(),
										editRegistrationDependentQuestionRequest.getSubQuestionId());

					RegistrationDependentQuestions registrationDependentQuestions = new RegistrationDependentQuestions(
							SequenceGenerator.generateSequence(RegistrationDependentQuestions.SEQUENCE_NAME),
							editRegistrationQuestion.getLanguageId(),
							editRegistrationDependentQuestionRequest.getQuestionId(),
							editRegistrationDependentQuestionRequest.getSubQuestionId(),
							editRegistrationDependentQuestionRequest.getDependentSubQuestionId() != null
									? editRegistrationDependentQuestionRequest.getDependentSubQuestionId()
									: 0L,
							editRegistrationQuestion.getTitle(), editRegistrationQuestion.getSelectedOption(),
							editRegistrationQuestion.getQuestion(),
							editRegistrationQuestion.getName() != null ? editRegistrationQuestion.getName() : null,
							editRegistrationQuestion.getType(), editRegistrationQuestion.getOptionMap(),
							editRegistrationQuestion.getHiddenOptions(),
							editRegistrationQuestion.getValidations() != null
									? editRegistrationQuestion.getValidations()
									: null,
							editRegistrationQuestion.getIsValidation() != null
									? editRegistrationQuestion.getIsValidation()
									: null,
							editRegistrationQuestion.getIsMandatory(), Boolean.TRUE, (sequenceId + 1l), null,
							editRegistrationDependentQuestionRequest.getCommunityId() != null
									? editRegistrationDependentQuestionRequest.getCommunityId()
									: null,
							editRegistrationQuestion.getIsVisibleforApp());

					registrationDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());
					registrationDependentQuestions.setCommonIdentifier(editRegistrationQuestion.getCommonIdentifier());
					if (editRegistrationQuestion.getOptionLabelMap() != null) {
						registrationDependentQuestions.setOptionLabelMap(editRegistrationQuestion.getOptionLabelMap());
					}
					registrationDependentQuestions.setImageTags(
							editRegistrationQuestion.getImageTags() != null ? editRegistrationQuestion.getImageTags()
									: null);
					registrationDependentQuestions = registrationDependentQuestionsRepository
							.save(registrationDependentQuestions);
				}
			}
			redisKeyUtils.deleteDataFromCache(editRegistrationDependentQuestionRequest.getCommunityId(),
					RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return DashboardMessages.MSG_REGISTRATION_QUESTION_UPDATE;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<GetRegistrationQuestionsResponse> getRegistrationQuestionsForDashboard(
			@Valid GetRegistrationQuestionsRequest getRegistrationQuestionsRequest, UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside getRegistrationQuestionsForDashboard method");

		try {

			List<RegistrationQuestions> registrationQuestionList = new ArrayList<RegistrationQuestions>();
			if (getRegistrationQuestionsRequest.getIsExtensionChatQuestion()) {

				if (getRegistrationQuestionsRequest.getQuestionCategory() != null) {
					/*
					 * registrationQuestionList = registrationQuestionsRepository
					 * .findByCommunityIdAndLanguageIdAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
					 * getRegistrationQuestionsRequest.getCommunityId(),
					 * getRegistrationQuestionsRequest.getLanguageId(),
					 * getRegistrationQuestionsRequest.getQuestionCategory());
					 */

					if (!getRegistrationQuestionsRequest.getIsFilters()) {
						registrationQuestionList = registrationQuestionsRepository
								.findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsTrueAndQuestionCategoryOrderBySequenceIdAsc(
										getRegistrationQuestionsRequest.getCommunityId(),
										getRegistrationQuestionsRequest.getLanguageId(),
										getRegistrationQuestionsRequest.getQuestionCategory());
					}

					else {
						registrationQuestionList = registrationQuestionsRepository
								.findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsTrueAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
										getRegistrationQuestionsRequest.getCommunityId(),
										getRegistrationQuestionsRequest.getLanguageId(),
										getRegistrationQuestionsRequest.getQuestionCategory());
					}
				} else {
					/*
					 * registrationQuestionList = registrationQuestionsRepository
					 * .findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
					 * getRegistrationQuestionsRequest.getCommunityId(),
					 * getRegistrationQuestionsRequest.getLanguageId());
					 */

					if (!getRegistrationQuestionsRequest.getIsFilters()) {
						registrationQuestionList = registrationQuestionsRepository
								.findByCommunityIdAndIsExtensionChatQuestionIsTrueAndLanguageIdOrderBySequenceIdAsc(
										getRegistrationQuestionsRequest.getCommunityId(),
										getRegistrationQuestionsRequest.getLanguageId());
					}

					else {
						registrationQuestionList = registrationQuestionsRepository
								.findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsTrueAndIsActiveIsTrueOrderBySequenceIdAsc(
										getRegistrationQuestionsRequest.getCommunityId(),
										getRegistrationQuestionsRequest.getLanguageId());
					}

				}

				// check for archive
				List<RegistrationQuestions> registrationQuestions = new ArrayList<RegistrationQuestions>();
				registrationQuestionList.forEach(registrationQuestion -> {
					if (!"archived".equalsIgnoreCase(registrationQuestion.getManagingStatus()))
						registrationQuestions.add(registrationQuestion);
				});

				return getRegistrationQuestionnairForDashboard(registrationQuestions.stream()
						.map(RegistrationQuestions::getRegistrationQuestionsDTO).collect(Collectors.toList()),
						getRegistrationQuestionsRequest.getIsFilters());

			} else {
				if (getRegistrationQuestionsRequest.getQuestionCategory() != null) {
					/*
					 * registrationQuestionList = registrationQuestionsRepository
					 * .findByCommunityIdAndLanguageIdAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
					 * getRegistrationQuestionsRequest.getCommunityId(),
					 * getRegistrationQuestionsRequest.getLanguageId(),
					 * getRegistrationQuestionsRequest.getQuestionCategory());
					 */

					if (!getRegistrationQuestionsRequest.getIsFilters()) {
						Query query = new Query(
								Criteria.where("communityId").is(getRegistrationQuestionsRequest.getCommunityId()))
								.addCriteria(Criteria.where("languageId")
										.is(getRegistrationQuestionsRequest.getLanguageId()))
								// .addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(Criteria.where("questionCategory")
										.is(getRegistrationQuestionsRequest.getQuestionCategory()))
								.addCriteria(new Criteria().orOperator(
										Criteria.where("isExtensionChatQuestion").exists(false),
										Criteria.where("isExtensionChatQuestion").is(false)));

						query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

						registrationQuestionList = mongoTemplate.find(query, RegistrationQuestions.class);
					}

					else {
						Query query = new Query(
								Criteria.where("communityId").is(getRegistrationQuestionsRequest.getCommunityId()))
								.addCriteria(Criteria.where("languageId")
										.is(getRegistrationQuestionsRequest.getLanguageId()))
								.addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(Criteria.where("questionCategory")
										.is(getRegistrationQuestionsRequest.getQuestionCategory()))
								.addCriteria(new Criteria().orOperator(
										Criteria.where("isExtensionChatQuestion").exists(false),
										Criteria.where("isExtensionChatQuestion").is(false)));

						query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

						registrationQuestionList = mongoTemplate.find(query, RegistrationQuestions.class);
					}
				} else {
					/*
					 * registrationQuestionList = registrationQuestionsRepository
					 * .findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
					 * getRegistrationQuestionsRequest.getCommunityId(),
					 * getRegistrationQuestionsRequest.getLanguageId());
					 */

					if (!getRegistrationQuestionsRequest.getIsFilters()) {

						Query query = new Query(
								Criteria.where("communityId").is(getRegistrationQuestionsRequest.getCommunityId()))
								.addCriteria(Criteria.where("languageId")
										.is(getRegistrationQuestionsRequest.getLanguageId()))
								// .addCriteria(Criteria.where("isActive").is(true)))
								.addCriteria(new Criteria().orOperator(
										Criteria.where("isExtensionChatQuestion").exists(false),
										Criteria.where("isExtensionChatQuestion").is(false)));

						query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

						registrationQuestionList = mongoTemplate.find(query, RegistrationQuestions.class);

					}

					else {
						Query query = new Query(
								Criteria.where("communityId").is(getRegistrationQuestionsRequest.getCommunityId()))
								.addCriteria(Criteria.where("languageId")
										.is(getRegistrationQuestionsRequest.getLanguageId()))
								.addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(new Criteria().orOperator(
										Criteria.where("isExtensionChatQuestion").exists(false),
										Criteria.where("isExtensionChatQuestion").is(false)));

						query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

						registrationQuestionList = mongoTemplate.find(query, RegistrationQuestions.class);
					}

				}
				/*
				 * registrationQuestionList=registrationQuestionsRepository.
				 * findByCommunityIdAndLanguageIdAndIsExtensionChatQuestionIsNullAndIsActiveIsTrueOrIsExtensionChatQuestionIsFalseAndIsActiveIsTrueOrderBySequenceIdAsc(
				 * getRegistrationQuestionsRequest.getCommunityId(),
				 * getRegistrationQuestionsRequest.getLanguageId());
				 * System.out.println(registrationQuestionList.size());
				 */

				// check for archive
				List<RegistrationQuestions> registrationQuestions = new ArrayList<RegistrationQuestions>();
				registrationQuestionList.forEach(registrationQuestion -> {
					if (!"archived".equalsIgnoreCase(registrationQuestion.getManagingStatus()))
						registrationQuestions.add(registrationQuestion);
				});

				return getRegistrationQuestionnairForDashboard(registrationQuestions.stream()
						.map(RegistrationQuestions::getRegistrationQuestionsDTO).collect(Collectors.toList()),
						getRegistrationQuestionsRequest.getIsFilters());
			}
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetRegistrationQuestionsByIdResponse> getRegistrationQuestionsById(
			@Valid GetRegistrationQuestionsByQuestionIdRequest getRegistrationQuestionsByQuestionIdRequest,
			UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside getRegistrationQuestionsById method");

		try {
			List<GetRegistrationQuestionsByIdResponse> responseList = new ArrayList<GetRegistrationQuestionsByIdResponse>();

			if (getRegistrationQuestionsByQuestionIdRequest.getSubQuestionId() != null
					&& getRegistrationQuestionsByQuestionIdRequest.getSubQuestionId().intValue() != 0) {
				responseList = dependentQuestionById(getRegistrationQuestionsByQuestionIdRequest);
			} else {
				responseList = questionById(getRegistrationQuestionsByQuestionIdRequest);
			}
			return responseList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String cloneRegistrationQuestions(@Valid CloneRegistrationQuestionRequest cloneRegistrationQuestionRequest,
			UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside cloneRegistrationQuestions method");

		try {

			List<RegistrationQuestions> registrationQuestionList = registrationQuestionsRepository
					.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							cloneRegistrationQuestionRequest.getCommunityId(),
							cloneRegistrationQuestionRequest.getLanguageId());

			for (RegistrationQuestions registrationQuestion : registrationQuestionList) {
				Long clonedRegistrationQuestionId = SequenceGenerator
						.generateSequence(RegistrationQuestions.REGISTRATION_QUESTIONS_ID_SEQUENCE_NAME);
				RegistrationQuestions targetRegistrationQuestion = new RegistrationQuestions(
						SequenceGenerator.generateSequence(RegistrationQuestions.SEQUENCE_NAME),
						cloneRegistrationQuestionRequest.getTargetCommunityId(), clonedRegistrationQuestionId,
						cloneRegistrationQuestionRequest.getLanguageId(), registrationQuestion.getTitle(),
						registrationQuestion.getDescription(), registrationQuestion.getQuestion(),
						registrationQuestion.getName(), registrationQuestion.getType(),
						registrationQuestion.getOptionMap(),registrationQuestion.getHiddenOptions(),
						registrationQuestion.getValidations() != null ? registrationQuestion.getValidations() : null,
						registrationQuestion.getIsValidation(), registrationQuestion.getIsMandatory(), Boolean.TRUE,
						registrationQuestion.getSequenceId(), registrationQuestion.getIsVisibleforApp());

				if (registrationQuestion.getQuestionCategory() != null)
					targetRegistrationQuestion.setQuestionCategory(registrationQuestion.getQuestionCategory());

				registrationQuestionsRepository.save(targetRegistrationQuestion);

				if (registrationDependentQuestionsRepository.existsByQuestionIdAndLanguageId(
						registrationQuestion.getQuestionId(), cloneRegistrationQuestionRequest.getLanguageId())) {

					List<RegistrationDependentQuestions> registrationDependentQuestionList = registrationDependentQuestionsRepository
							.findByQuestionIdAndLanguageIdOrderBySequenceIdAsc(registrationQuestion.getQuestionId(),
									registrationQuestion.getLanguageId());

					for (RegistrationDependentQuestions registrationDependentQuestions : registrationDependentQuestionList) {

						Long subQuestionId = SequenceGenerator.generateSequence(
								RegistrationDependentQuestions.REGISTRATION_SUBQUESTION_ID_SEQUENCE_NAME);

						RegistrationDependentQuestions targetRegistrationDependentQuestion = new RegistrationDependentQuestions(
								SequenceGenerator.generateSequence(RegistrationDependentQuestions.SEQUENCE_NAME),
								registrationDependentQuestions.getLanguageId(), clonedRegistrationQuestionId,
								subQuestionId, 0l, registrationDependentQuestions.getTitle(),
								registrationDependentQuestions.getSelectedOption(),
								registrationDependentQuestions.getQuestion(), registrationDependentQuestions.getName(),
								registrationDependentQuestions.getType(), registrationDependentQuestions.getOptionMap(),
								registrationDependentQuestions.getHiddenOptions(),
								registrationDependentQuestions.getValidations() != null
										? registrationDependentQuestions.getValidations()
										: null,
								registrationDependentQuestions.getIsValidation(),
								registrationDependentQuestions.getIsMandatory(), Boolean.TRUE,
								registrationDependentQuestions.getSequenceId(), null,
								cloneRegistrationQuestionRequest.getTargetCommunityId(),
								registrationDependentQuestions.getIsVisibleforApp());
						registrationDependentQuestionsRepository.save(targetRegistrationDependentQuestion);

						childQuestionCloning(registrationDependentQuestions, subQuestionId,
								clonedRegistrationQuestionId, cloneRegistrationQuestionRequest.getTargetCommunityId());

					}
				}
			}
			redisKeyUtils.deleteDataFromCache(cloneRegistrationQuestionRequest.getCommunityId(),
					RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return DashboardMessages.CLONE_REGISTRATION_QUESTIONS;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addCommunityQuestionsBasedOnCategory(AddCommunityQuestionsRequest addCommunityQuestionsRequest,
			UserDTO userDTO) {
		logger.info("RegistrationServiceImpl - Inside addCommunityQuestionsBasedOnCategory method");

		try {

			Long questionId = SequenceGenerator
					.generateSequence(CommunityCategoryQuestions.COMMUNITY_QUESTION_ID_SEQUENCE_NAME);

			Long sequenceId = 0l;

			for (AddCommunityQuestionList registrationQuestionnaireRequest : addCommunityQuestionsRequest
					.getQuestionList()) {

				sequenceId = communityCategoryQuestionsRepository.countByCommunityIdAndLanguageId(
						addCommunityQuestionsRequest.getCommunityId(),
						registrationQuestionnaireRequest.getLanguageId());

				CommunityCategoryQuestions calenderRemainderRegistrationQuestions = new CommunityCategoryQuestions(
						SequenceGenerator.generateSequence(CommunityCategoryQuestions.SEQUENCE_NAME),
						addCommunityQuestionsRequest.getCommunityId(), questionId,
						registrationQuestionnaireRequest.getLanguageId(),
						registrationQuestionnaireRequest.getTitle() != null
								? registrationQuestionnaireRequest.getTitle()
								: null,
						registrationQuestionnaireRequest.getDescription() != null
								? registrationQuestionnaireRequest.getDescription()
								: null,
						registrationQuestionnaireRequest.getQuestionName(),
						registrationQuestionnaireRequest.getQuestionType(),
						registrationQuestionnaireRequest.getQuestionCategory(),
						registrationQuestionnaireRequest.getSubType(), registrationQuestionnaireRequest.getOptionMap(),
						registrationQuestionnaireRequest.getHiddenOptions(),
						registrationQuestionnaireRequest.getColorMap(),  Boolean.TRUE, (sequenceId + 1l), registrationQuestionnaireRequest.getIsVisibleforApp());

				calenderRemainderRegistrationQuestions.setCreatedDate(CommonUtils.getCurrentDate());

				communityCategoryQuestionsRepository.save(calenderRemainderRegistrationQuestions);

			}
			redisKeyUtils.deleteDataFromCache(addCommunityQuestionsRequest.getCommunityId(),
					RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return DashboardMessages.COMMUNITY_QUESTION_ADDITION;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String editCommunityQuestionByCategory(
			@Valid EditCommunityQuestionByCategoryRequest editCommunityQuestionByCategoryRequest, UserDTO userDTO) {
		logger.info("RegistrationServiceImpl - Inside editCommunityQuestionByCategory method");

		try {

			for (EditCommunityQuestionList questionRequest : editCommunityQuestionByCategoryRequest.getQuestionList()) {

				if (communityCategoryQuestionsRepository.existsByCommunityIdAndQuestionIdAndLanguageId(
						editCommunityQuestionByCategoryRequest.getCommunityId(), questionRequest.getId(),
						questionRequest.getLanguageId())) {

					CommunityCategoryQuestions calenderRemainderRegistrationQuestions = communityCategoryQuestionsRepository
							.findByCommunityIdAndQuestionIdAndLanguageId(
									editCommunityQuestionByCategoryRequest.getCommunityId(), questionRequest.getId(),
									questionRequest.getLanguageId());

					calenderRemainderRegistrationQuestions.setQuestionName(questionRequest.getQuestionName());
					calenderRemainderRegistrationQuestions.setQuestionType(questionRequest.getQuestionType());
					if (questionRequest.getQuestionCategory() != null)
						calenderRemainderRegistrationQuestions
								.setQuestionCategory(questionRequest.getQuestionCategory());
					if (questionRequest.getSubType() != null)
						calenderRemainderRegistrationQuestions.setSubType(questionRequest.getSubType());

					calenderRemainderRegistrationQuestions.setOptionMap(questionRequest.getOptionMap());
					calenderRemainderRegistrationQuestions.setColorMap(questionRequest.getColorMap());
					communityCategoryQuestionsRepository.save(calenderRemainderRegistrationQuestions);

				} else
					addExtraCalenderRemainderQuestionsWithDifferentLanguageId(editCommunityQuestionByCategoryRequest,
							questionRequest);

			}
			redisKeyUtils.deleteDataFromCache(editCommunityQuestionByCategoryRequest.getCommunityId(),
					RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return DashboardMessages.COMMUNITY_QUESTION_UPDATE;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public CommunityCategoryQuestionsResponse getCommunityCategoryQuestions(
			@Valid GetCommunityQuestionRequest getCommunityQuestionRequest, UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside getCommunityCategoryQuestions method");

		try {

			List<CommunityCategoryQuestions> calenderRemainderRegistrationQuestionList = new ArrayList<CommunityCategoryQuestions>();

			if (getCommunityQuestionRequest.getFetchType() == null) {
				if (getCommunityQuestionRequest.getQuestionCategory() != null
						&& getCommunityQuestionRequest.getSubType() != null
						&& getCommunityQuestionRequest.getLanguageId() != null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndLanguageIdAndQuestionCategoryAndSubTypeAndIsActiveIsTrueOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getLanguageId(),
									getCommunityQuestionRequest.getQuestionCategory(),
									getCommunityQuestionRequest.getSubType());
				else if (getCommunityQuestionRequest.getQuestionCategory() != null
						&& getCommunityQuestionRequest.getSubType() != null
						&& getCommunityQuestionRequest.getLanguageId() == null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndQuestionCategoryAndSubTypeAndIsActiveIsTrueOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getQuestionCategory(),
									getCommunityQuestionRequest.getSubType());
				else if (getCommunityQuestionRequest.getQuestionCategory() != null
						&& getCommunityQuestionRequest.getLanguageId() != null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndLanguageIdAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getLanguageId(),
									getCommunityQuestionRequest.getQuestionCategory());
				else if (getCommunityQuestionRequest.getQuestionCategory() != null
						&& getCommunityQuestionRequest.getLanguageId() == null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndQuestionCategoryAndIsActiveIsTrueOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getQuestionCategory());
				else if (getCommunityQuestionRequest != null && getCommunityQuestionRequest.getLanguageId() != null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getLanguageId());
				else
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndIsActiveIsTrueOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId());

			} else if (getCommunityQuestionRequest.getFetchType() != null
					&& "Dashboard".equalsIgnoreCase(getCommunityQuestionRequest.getFetchType())) {

				if (getCommunityQuestionRequest.getQuestionCategory() != null
						&& getCommunityQuestionRequest.getSubType() != null
						&& getCommunityQuestionRequest.getLanguageId() != null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndLanguageIdAndQuestionCategoryAndSubTypeOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getLanguageId(),
									getCommunityQuestionRequest.getQuestionCategory(),
									getCommunityQuestionRequest.getSubType());
				else if (getCommunityQuestionRequest.getQuestionCategory() != null
						&& getCommunityQuestionRequest.getSubType() != null
						&& getCommunityQuestionRequest.getLanguageId() == null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndQuestionCategoryAndSubTypeOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getQuestionCategory(),
									getCommunityQuestionRequest.getSubType());
				else if (getCommunityQuestionRequest.getQuestionCategory() != null
						&& getCommunityQuestionRequest.getLanguageId() != null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndLanguageIdAndQuestionCategoryOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getLanguageId(),
									getCommunityQuestionRequest.getQuestionCategory());
				else if (getCommunityQuestionRequest.getQuestionCategory() != null
						&& getCommunityQuestionRequest.getLanguageId() == null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndQuestionCategoryOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getQuestionCategory());
				else if (getCommunityQuestionRequest.getLanguageId() != null)
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(
									getCommunityQuestionRequest.getCommunityId(),
									getCommunityQuestionRequest.getLanguageId());
				else
					calenderRemainderRegistrationQuestionList = communityCategoryQuestionsRepository
							.findByCommunityIdOrderBySequenceIdAsc(getCommunityQuestionRequest.getCommunityId());

			}

			List<CommunityQuestionDetails> questionDetailsList = getCalenderRemainderRegistrationQuestionnair(
					calenderRemainderRegistrationQuestionList.stream()
							.map(CommunityCategoryQuestions::getCommunityCategoryQuestionsDTO)
							.collect(Collectors.toList()));

			return new CommunityCategoryQuestionsResponse(getCommunityQuestionRequest.getCommunityId(),
					getCommunityQuestionRequest.getLanguageId(), questionDetailsList);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetCommunityCategoryQuestionByIdList> getCommunityCategoryQuestionsById(
			@Valid GetCommunityCategoryQuestionByIdRequest getCommunityCategoryQuestionByIdRequest, UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside getCommunityCategoryQuestionsById method");

		try {
			List<GetCommunityCategoryQuestionByIdList> responseList = new ArrayList<GetCommunityCategoryQuestionByIdList>();

			List<CommunityCategoryQuestions> communityCategoryQuestionsList = new ArrayList<CommunityCategoryQuestions>();

			communityCategoryQuestionsList = communityCategoryQuestionsRepository
					.findByCommunityIdAndQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							getCommunityCategoryQuestionByIdRequest.getCommunityId(),
							getCommunityCategoryQuestionByIdRequest.getQuestionId());

			for (CommunityCategoryQuestions communityCategoryQuestions : communityCategoryQuestionsList) {

				GetCommunityCategoryQuestionByIdList getCommunityCategoryQuestionByIdList = new GetCommunityCategoryQuestionByIdList(
						communityCategoryQuestions.getId(), communityCategoryQuestions.getQuestionId(),
						communityCategoryQuestions.getTitle(), communityCategoryQuestions.getDescription(),
						communityCategoryQuestions.getQuestionName(), communityCategoryQuestions.getQuestionType(),
						communityCategoryQuestions.getQuestionCategory(), communityCategoryQuestions.getSubType(),
						communityCategoryQuestions.getOptionMap(), communityCategoryQuestions.getColorMap(),
						communityCategoryQuestions.getIsActive(), communityCategoryQuestions.getLanguageId(),
						communityCategoryQuestions.getSequenceId());

				responseList.add(getCommunityCategoryQuestionByIdList);
			}
			return responseList;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetRegistrationQuestionsForAllLanguageResponse getRegistrationQuestionsForAllLanguage(
			@Valid GetRegistrationQuestionsForAllLanguageRequest getRegistrationQuestionsForAllLanguageRequest,
			UserDTO userDTO) {
		logger.info("RegistrationServiceImpl - Inside getRegistrationQuestionsForAllLanguage method");
		GetRegistrationQuestionsForAllLanguageResponse responseObject = new GetRegistrationQuestionsForAllLanguageResponse();
		JSONObject registrationQuestionObject = new JSONObject();
		JSONObject questionObject = new JSONObject();
		JSONArray registrationQuestionArray = new JSONArray();
		Map<String, String> hashMap = new HashMap<String, String>();
		try {
			List<RegistrationQuestions> registrationQuestionsList = registrationQuestionsRepository
					.findByCommunityIdAndIsActiveTrue(getRegistrationQuestionsForAllLanguageRequest.getCommunityId());
			for (RegistrationQuestions aRegistrationQuestionsList : registrationQuestionsList) {

				if (registrationQuestionObject
						.containsKey(String.valueOf(aRegistrationQuestionsList.getQuestionId()))) {
					registrationQuestionArray = registrationQuestionObject
							.getJSONArray(String.valueOf(aRegistrationQuestionsList.getQuestionId()));
					questionObject = new JSONObject();
					questionObject.put("id", aRegistrationQuestionsList.getId());
					questionObject.put("questionId", aRegistrationQuestionsList.getQuestionId());
					questionObject.put("languageId", aRegistrationQuestionsList.getLanguageId());
					questionObject.put("title", aRegistrationQuestionsList.getTitle());
					questionObject.put("description", aRegistrationQuestionsList.getDescription());
					questionObject.put("question", aRegistrationQuestionsList.getQuestion());
					questionObject.put("type", aRegistrationQuestionsList.getType());
					if (aRegistrationQuestionsList.getOptionMap() != null)
						hashMap = aRegistrationQuestionsList.getOptionMap().entrySet().stream()
								.collect(Collectors.toMap(entry -> String.valueOf(entry.getKey()),
										entry -> String.valueOf(entry.getValue())));

					questionObject.put("optionMap", hashMap != null ? hashMap : null);
					
					if (aRegistrationQuestionsList.getHiddenOptions() != null)
						hashMap = aRegistrationQuestionsList.getHiddenOptions().entrySet().stream()
								.collect(Collectors.toMap(entry -> String.valueOf(entry.getKey()),
										entry -> String.valueOf(entry.getValue())));

					questionObject.put("hiddenOptions", hashMap != null ? hashMap : null);
					
				//	questionObject.put("hiddenOptions", aRegistrationQuestionsList.getHiddenOptions() != null ? aRegistrationQuestionsList.getHiddenOptions() : null);
					
					questionObject.put("isMandatory", aRegistrationQuestionsList.getIsMandatory());
					questionObject.put("sequenceId", aRegistrationQuestionsList.getSequenceId());
					questionObject.put("dependentQuestions",
							aRegistrationQuestionsList.getDependentQuestion() != null
									? aRegistrationQuestionsList.getDependentQuestion()
									: null);
					questionObject.put("dependentOptions",
							aRegistrationQuestionsList.getDependentOption() != null
									? aRegistrationQuestionsList.getDependentOption()
									: null);
					questionObject.put("commonIdentifier",
							aRegistrationQuestionsList.getCommonIdentifier() != null
									? aRegistrationQuestionsList.getCommonIdentifier()
									: null);
					questionObject.put("imageTags",
							aRegistrationQuestionsList.getImageTags() != null
									? aRegistrationQuestionsList.getImageTags()
									: null);

				} else {
					registrationQuestionArray = new JSONArray();
					questionObject = new JSONObject();
					questionObject.put("id", aRegistrationQuestionsList.getId());
					questionObject.put("questionId", aRegistrationQuestionsList.getQuestionId());
					questionObject.put("languageId", aRegistrationQuestionsList.getLanguageId());
					questionObject.put("title", aRegistrationQuestionsList.getTitle());
					questionObject.put("description", aRegistrationQuestionsList.getDescription());
					questionObject.put("question", aRegistrationQuestionsList.getQuestion());
					questionObject.put("type", aRegistrationQuestionsList.getType());
					if (aRegistrationQuestionsList.getOptionMap() != null)
						hashMap = aRegistrationQuestionsList.getOptionMap().entrySet().stream()
								.collect(Collectors.toMap(entry -> String.valueOf(entry.getKey()),
										entry -> String.valueOf(entry.getValue())));

					questionObject.put("optionMap", hashMap != null ? hashMap : null);
					
					
					if (aRegistrationQuestionsList.getHiddenOptions() != null)
						hashMap = aRegistrationQuestionsList.getHiddenOptions().entrySet().stream()
								.collect(Collectors.toMap(entry -> String.valueOf(entry.getKey()),
										entry -> String.valueOf(entry.getValue())));

					questionObject.put("hiddenOptions", hashMap != null ? hashMap : null);
					
				//	questionObject.put("hiddenOptions", aRegistrationQuestionsList.getHiddenOptions() != null ? aRegistrationQuestionsList.getHiddenOptions() : null);

					questionObject.put("isMandatory", aRegistrationQuestionsList.getIsMandatory());
					questionObject.put("sequenceId", aRegistrationQuestionsList.getSequenceId());
					questionObject.put("dependentQuestions",
							aRegistrationQuestionsList.getDependentQuestion() != null
									? aRegistrationQuestionsList.getDependentQuestion()
									: null);
					questionObject.put("dependentOptions",
							aRegistrationQuestionsList.getDependentOption() != null
									? aRegistrationQuestionsList.getDependentOption()
									: null);
					questionObject.put("commonIdentifier",
							aRegistrationQuestionsList.getCommonIdentifier() != null
									? aRegistrationQuestionsList.getCommonIdentifier()
									: null);
					questionObject.put("imageTags",
							aRegistrationQuestionsList.getImageTags() != null
									? aRegistrationQuestionsList.getImageTags()
									: null);
				}
				registrationQuestionArray.add(questionObject);
				registrationQuestionObject.put(String.valueOf(aRegistrationQuestionsList.getQuestionId()),
						registrationQuestionArray);
			}
			responseObject.setResponseObject(registrationQuestionObject);

			return responseObject;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	/*
	 * Archive registration questions
	 */
	@Override
	public void archiveRegistrationQuestions(List<Long> questionIds) {
		logger.info("RegistrationServiceImpl - Inside archiveRegistrationQuestions method");
		// archive registration questions
		List<RegistrationQuestions> registrationQuestions = registrationQuestionsRepository
				.findByQuestionIdIn(questionIds);
		registrationQuestions.forEach(question -> {
			question.setManagingStatus("archived");
			question.setIsActive(Boolean.FALSE);
		});
		registrationQuestionsRepository.saveAll(registrationQuestions);

		// archive registration dependent questions
		List<RegistrationDependentQuestions> registrationDependentQuestions = registrationDependentQuestionsRepository
				.findByQuestionIdIn(questionIds);
		registrationDependentQuestions.forEach(question -> {
			question.setManagingStatus("archived");
			question.setIsActive(Boolean.FALSE);
		});
		registrationDependentQuestionsRepository.saveAll(registrationDependentQuestions);

	}

	private List<CommunityQuestionDetails> getCalenderRemainderRegistrationQuestionnair(
			List<CommunityCategoryQuestionsDTO> communityCategoryQuestionsDTOList) {

		List<CommunityQuestionDetails> questionDetailsList = new LinkedList<CommunityQuestionDetails>();

		for (CommunityCategoryQuestionsDTO communityCategoryQuestionsDTO : communityCategoryQuestionsDTOList) {

			CommunityQuestionDetails questionDetails = new CommunityQuestionDetails(
					communityCategoryQuestionsDTO.getId(), communityCategoryQuestionsDTO.getQuestionId(),
					communityCategoryQuestionsDTO.getTitle(), communityCategoryQuestionsDTO.getDescription(),
					communityCategoryQuestionsDTO.getQuestionName(), communityCategoryQuestionsDTO.getQuestionType(),
					communityCategoryQuestionsDTO.getQuestionCategory(), communityCategoryQuestionsDTO.getSubType(),
					communityCategoryQuestionsDTO.getOptionMap(), communityCategoryQuestionsDTO.getColorMap(),
					communityCategoryQuestionsDTO.getLanguageId());

			questionDetailsList.add(questionDetails);

		}
		return questionDetailsList;
	}

	private void cloneRegistrationQuestions(
			CloneMultipleRegistrationQuestionsRequest cloneMultipleRegistrationQuestionsRequest,
			List<RegistrationQuestions> registrationQuestionList) {
		for (RegistrationQuestions registrationQuestion : registrationQuestionList) {

			Long clonedRegistrationQuestionId = SequenceGenerator
					.generateSequence(RegistrationQuestions.REGISTRATION_QUESTIONS_ID_SEQUENCE_NAME);

			RegistrationQuestions targetRegistrationQuestion = new RegistrationQuestions(
					SequenceGenerator.generateSequence(RegistrationQuestions.SEQUENCE_NAME),
					cloneMultipleRegistrationQuestionsRequest.getTargetCommunityId(), clonedRegistrationQuestionId,
					cloneMultipleRegistrationQuestionsRequest.getLanguageId(), registrationQuestion.getTitle(),
					registrationQuestion.getDescription(), registrationQuestion.getQuestion(),
					registrationQuestion.getName(), registrationQuestion.getType(), registrationQuestion.getOptionMap(), registrationQuestion.getHiddenOptions(),
					registrationQuestion.getValidations() != null ? registrationQuestion.getValidations() : null,
					registrationQuestion.getIsValidation(), registrationQuestion.getIsMandatory(), Boolean.TRUE,
					registrationQuestion.getSequenceId(), registrationQuestion.getIsVisibleforApp());

			registrationQuestionsRepository.save(targetRegistrationQuestion);

			checkAndCloneChildQuestions(cloneMultipleRegistrationQuestionsRequest, registrationQuestion,
					clonedRegistrationQuestionId);

		}
	}

	private void checkAndCloneChildQuestions(
			CloneMultipleRegistrationQuestionsRequest cloneMultipleRegistrationQuestionsRequest,
			RegistrationQuestions registrationQuestion, Long clonedRegistrationQuestionId) {
		if (registrationDependentQuestionsRepository.existsByQuestionIdAndLanguageId(
				registrationQuestion.getQuestionId(), cloneMultipleRegistrationQuestionsRequest.getLanguageId())) {

			List<RegistrationDependentQuestions> registrationDependentQuestionList = registrationDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdOrderBySequenceIdAsc(registrationQuestion.getQuestionId(),
							registrationQuestion.getLanguageId());

			for (RegistrationDependentQuestions registrationDependentQuestions : registrationDependentQuestionList) {

				Long subQuestionId = SequenceGenerator
						.generateSequence(RegistrationDependentQuestions.REGISTRATION_SUBQUESTION_ID_SEQUENCE_NAME);

				RegistrationDependentQuestions targetRegistrationDependentQuestion = new RegistrationDependentQuestions(
						SequenceGenerator.generateSequence(RegistrationDependentQuestions.SEQUENCE_NAME),
						registrationDependentQuestions.getLanguageId(), clonedRegistrationQuestionId, subQuestionId, 0l,
						registrationDependentQuestions.getTitle(), registrationDependentQuestions.getSelectedOption(),
						registrationDependentQuestions.getQuestion(), registrationDependentQuestions.getName(),
						registrationDependentQuestions.getType(), registrationDependentQuestions.getOptionMap(),
						registrationDependentQuestions.getValidations() != null
								? registrationDependentQuestions.getValidations()
								: null,
						registrationDependentQuestions.getIsValidation(),
						registrationDependentQuestions.getIsMandatory(), Boolean.TRUE,
						registrationDependentQuestions.getSequenceId(), null,
						cloneMultipleRegistrationQuestionsRequest.getTargetCommunityId(),
						registrationDependentQuestions.getIsVisibleforApp());
				registrationDependentQuestionsRepository.save(targetRegistrationDependentQuestion);

				childQuestionCloning(registrationDependentQuestions, subQuestionId, clonedRegistrationQuestionId,
						cloneMultipleRegistrationQuestionsRequest.getTargetCommunityId());

			}
		}
	}

	private void addExtraCalenderRemainderQuestionsWithDifferentLanguageId(
			@Valid EditCommunityQuestionByCategoryRequest editCommunityQuestionByCategoryRequest,
			EditCommunityQuestionList questionRequest) throws ParseException {

		Long sequenceId = communityCategoryQuestionsRepository.countByCommunityIdAndLanguageId(
				editCommunityQuestionByCategoryRequest.getCommunityId(), questionRequest.getLanguageId());

		CommunityCategoryQuestions calenderRemainderRegistrationQuestions = new CommunityCategoryQuestions(
				SequenceGenerator.generateSequence(CommunityCategoryQuestions.SEQUENCE_NAME),
				editCommunityQuestionByCategoryRequest.getCommunityId(), questionRequest.getId(),
				questionRequest.getLanguageId(), questionRequest.getTitle() != null ? questionRequest.getTitle() : null,
				questionRequest.getDescription() != null ? questionRequest.getDescription() : null,
				questionRequest.getQuestionName(), questionRequest.getQuestionType(),
		questionRequest.getQuestionCategory(), questionRequest.getSubType(), questionRequest.getOptionMap(), questionRequest.getHiddenOptions(),
				questionRequest.getColorMap(), Boolean.TRUE, (sequenceId + 1l), questionRequest.getIsVisibleforApp() );

		calenderRemainderRegistrationQuestions.setCreatedDate(CommonUtils.getCurrentDate());
		communityCategoryQuestionsRepository.save(calenderRemainderRegistrationQuestions);

	}

	private void childQuestionCloning(RegistrationDependentQuestions registrationDependentQuestions,
			Long dependentSubQuestionId, Long clonedRegistrationQuestionId, String targetCommunityId) {

		if (registrationDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(
				registrationDependentQuestions.getQuestionId(), registrationDependentQuestions.getSubQuestionId(),
				registrationDependentQuestions.getLanguageId())) {

			List<RegistrationDependentQuestions> registrationDependentQuestionList = registrationDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							registrationDependentQuestions.getQuestionId(),
							registrationDependentQuestions.getLanguageId(),
							registrationDependentQuestions.getSubQuestionId());

			for (RegistrationDependentQuestions childQuestion : registrationDependentQuestionList) {

				Long subQuestionId = SequenceGenerator
						.generateSequence(RegistrationDependentQuestions.REGISTRATION_SUBQUESTION_ID_SEQUENCE_NAME);

				RegistrationDependentQuestions targetRegistrationDependentQuestion = new RegistrationDependentQuestions(
						SequenceGenerator.generateSequence(RegistrationDependentQuestions.SEQUENCE_NAME),
						childQuestion.getLanguageId(), clonedRegistrationQuestionId, subQuestionId,
						dependentSubQuestionId, childQuestion.getTitle(), childQuestion.getSelectedOption(),
						childQuestion.getQuestion(), childQuestion.getName(), childQuestion.getType(),
						childQuestion.getOptionMap(),
						childQuestion.getValidations() != null ? childQuestion.getValidations() : null,
						childQuestion.getIsValidation(), childQuestion.getIsMandatory(), Boolean.TRUE,
						childQuestion.getSequenceId(), null, targetCommunityId, childQuestion.getIsVisibleforApp());

				registrationDependentQuestionsRepository.save(targetRegistrationDependentQuestion);

				childQuestionCloning(childQuestion, subQuestionId, clonedRegistrationQuestionId, targetCommunityId);

			}
		}
	}

	private List<GetRegistrationQuestionsResponse> getRegistrationQuestionnairForDashboard(
			List<RegistrationQuestionsDTO> registrationQuestionsDTOList, Boolean isFilters) {

		List<GetRegistrationQuestionsResponse> getRegistrationQuestionsResponseList = new ArrayList<GetRegistrationQuestionsResponse>();

		for (RegistrationQuestionsDTO registrationQuestionsDTO : registrationQuestionsDTOList) {

			List<RegistrationQuestionResponse> registrationQuestionsResponseList = new ArrayList<RegistrationQuestionResponse>();

			List<RegistrationDependentQuestions> registrationDependentQuestions = getDependentQuestionsByQuestionIdForDashboard(
					registrationQuestionsDTO, isFilters);

			List<RegistrationDependentQuestionsResponse> registrationDependentQuestionsResponse = new ArrayList<RegistrationDependentQuestionsResponse>();

			for (RegistrationDependentQuestions dependentQuestion : registrationDependentQuestions) {

				if (dependentQuestion.getDependentSubQuestionId() == null
						|| (dependentQuestion.getDependentSubQuestionId() != null
								&& dependentQuestion.getDependentSubQuestionId().intValue() == 0)) {

					RegistrationDependentQuestionsResponse dependentQuestionsResponse = new RegistrationDependentQuestionsResponse(
							dependentQuestion.getId(), dependentQuestion.getQuestionId(),
							registrationQuestionsDTO.getLanguageId(),
							dependentQuestion.getSubQuestionId() != null ? dependentQuestion.getSubQuestionId() : 0l,
							dependentQuestion.getDependentSubQuestionId() != null
									? dependentQuestion.getDependentSubQuestionId()
									: 0l,
							dependentQuestion.getTitle(), dependentQuestion.getSelectedOption(),
							dependentQuestion.getQuestion(), dependentQuestion.getName(), dependentQuestion.getType(),
							dependentQuestion.getOptionMap(), dependentQuestion.getHiddenOptions(), dependentQuestion.getIsValidation(),
							dependentQuestion.getValidations(), dependentQuestion.getIsMandatory(),
							registrationDependentQuestionsResponse, dependentQuestion.getSequenceId(),
							dependentQuestion.getIsActive(),
							dependentQuestion.getCommonIdentifier() != null ? dependentQuestion.getCommonIdentifier()
									: null,
							dependentQuestion.getImageTags() != null ? dependentQuestion.getImageTags() : null,
							dependentQuestion.getIsVisibleforApp());
					dependentQuestionsResponse.setOptionLabelMap(
							dependentQuestion.getOptionLabelMap() != null ? dependentQuestion.getOptionLabelMap()
									: null);

					/*
					 * if (registrationDependentQuestionsRepository.
					 * existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
					 * registrationQuestionsDTO.getQuestionId(),
					 * registrationQuestionsDTO.getLanguageId(),
					 * dependentQuestionsResponse.getSubQuestionId())) {
					 */	
					dependentQuestionsResponse = getChildSubQuestionsForDashboard(registrationQuestionsDTO,
							dependentQuestionsResponse, isFilters);

					registrationDependentQuestionsResponse.add(dependentQuestionsResponse);

				}
			}

			RegistrationQuestionResponse registrationQuestionResponse = new RegistrationQuestionResponse(
					registrationQuestionsDTO.getId(), registrationQuestionsDTO.getQuestionId(),
					registrationQuestionsDTO.getTitle(), registrationQuestionsDTO.getDescription(),
					registrationQuestionsDTO.getQuestion(), registrationQuestionsDTO.getName(),
					registrationQuestionsDTO.getType(), registrationQuestionsDTO.getOptionMap(),registrationQuestionsDTO.getHiddenOptions(),
					registrationQuestionsDTO.getOptionLabelMap(), registrationQuestionsDTO.getIsValidation(),
					registrationQuestionsDTO.getValidations(), registrationQuestionsDTO.getIsMandatory(),
					registrationQuestionsDTO.getIsActive(), registrationQuestionsDTO.getLanguageId(),
					registrationQuestionsDTO.getSequenceId(),
					registrationQuestionsDTO.getQuestionCategory() != null
							? registrationQuestionsDTO.getQuestionCategory()
							: null,

					registrationDependentQuestionsResponse,
					registrationQuestionsDTO.getCommonIdentifier() != null
							? registrationQuestionsDTO.getCommonIdentifier()
							: null,
					registrationQuestionsDTO.getImageTags() != null ? registrationQuestionsDTO.getImageTags() : null,
							registrationQuestionsDTO.getIsVisibleforApp());
			// registrationQuestionResponse.setOptionMap(registrationQuestionsDTO.getOptionLabelMap());
			
			registrationQuestionsResponseList.add(registrationQuestionResponse);

			GetRegistrationQuestionsResponse getRegistrationQuestionsResponse = new GetRegistrationQuestionsResponse(
					registrationQuestionsDTO.getCommunityId(), registrationQuestionsDTO.getLanguageId(),
					registrationQuestionsResponseList);

			getRegistrationQuestionsResponseList.add(getRegistrationQuestionsResponse);

		}
		return getRegistrationQuestionsResponseList;
	}

	private RegistrationDependentQuestionsResponse getChildSubQuestionsForDashboard(
			RegistrationQuestionsDTO registrationQuestionsDTO,
			RegistrationDependentQuestionsResponse dependentQuestionsResponse, Boolean isFilters) {

		List<RegistrationDependentQuestionsResponse> childResponseList = new ArrayList<RegistrationDependentQuestionsResponse>();

		if (registrationDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
				registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getLanguageId(),
				dependentQuestionsResponse.getSubQuestionId())) {

			List<RegistrationDependentQuestions> childQuestionList = new ArrayList<RegistrationDependentQuestions>();
			if (!isFilters) {
				childQuestionList = registrationDependentQuestionsRepository
						.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdOrderBySequenceIdAsc(
								registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getLanguageId(),
								dependentQuestionsResponse.getSubQuestionId());
			} else {
				childQuestionList = registrationDependentQuestionsRepository
						.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
								registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getLanguageId(),
								dependentQuestionsResponse.getSubQuestionId());
			}
			for (RegistrationDependentQuestions childQuestion : childQuestionList) {

				RegistrationDependentQuestionsResponse registrationQuestion = new RegistrationDependentQuestionsResponse(
						childQuestion.getId(), childQuestion.getQuestionId(), registrationQuestionsDTO.getLanguageId(),
						childQuestion.getSubQuestionId() != null ? childQuestion.getSubQuestionId() : 0l,
						childQuestion.getDependentSubQuestionId() != null ? childQuestion.getDependentSubQuestionId()
								: 0l,
						childQuestion.getTitle(), childQuestion.getSelectedOption(), childQuestion.getQuestion(),
						childQuestion.getName(), childQuestion.getType(), childQuestion.getOptionMap(),childQuestion.getHiddenOptions(),					childQuestion.getIsValidation(), childQuestion.getValidations(), childQuestion.getIsMandatory(),
						null, childQuestion.getSequenceId(), childQuestion.getIsActive(),
						childQuestion.getCommonIdentifier() != null ? childQuestion.getCommonIdentifier() : null,
						childQuestion.getImageTags() != null ? childQuestion.getImageTags() : null,
						childQuestion.getIsVisibleforApp());
				registrationQuestion.setOptionLabelMap(
						childQuestion.getOptionLabelMap() != null ? childQuestion.getOptionLabelMap() : null);
				/*
				 * if (registrationDependentQuestionsRepository.
				 * existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
				 * registrationQuestionsDTO.getQuestionId(),
				 * registrationQuestionsDTO.getLanguageId(), childQuestion.getSubQuestionId()))
				 * {
				 */
				
   			registrationQuestion = getChildSubQuestions(registrationQuestionsDTO, registrationQuestion);
				// }

				childResponseList.add(registrationQuestion);
			}
		}
		dependentQuestionsResponse.setDependentQuestionsList(childResponseList);

		return dependentQuestionsResponse;
	}

	private List<RegistrationDependentQuestions> getDependentQuestionsByQuestionIdForDashboard(
			RegistrationQuestionsDTO registrationQuestionsDTO, Boolean isFilters) {

		List<RegistrationDependentQuestions> registrationDependentQuestions = new LinkedList<RegistrationDependentQuestions>();
		if (!isFilters) {
			registrationDependentQuestions = registrationDependentQuestionsRepository
					.findByQuestionIdAndCommunityIdAndLanguageIdOrderBySequenceIdAsc(
							registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getCommunityId(),
							registrationQuestionsDTO.getLanguageId());
		} else {
			registrationDependentQuestions = registrationDependentQuestionsRepository
					.findByQuestionIdAndCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getCommunityId(),
							registrationQuestionsDTO.getLanguageId());
		}

		return registrationDependentQuestions;

	}

	private void childQuestionSequenceChange(
			RearrangeRegistrationQuestionsRequest rearrangeRegistrationQuestionsRequest,
			RegistrationQuestionSequence registrationQuestionSequence) {

		List<RegistrationDependentQuestions> registrationDependentQuestionList = new ArrayList<RegistrationDependentQuestions>();
		List<RegistrationDependentQuestions> saveRegistrationDependentQuestionList = new ArrayList<RegistrationDependentQuestions>();

		if (rearrangeRegistrationQuestionsRequest.getSubQuestionId() != null
				&& rearrangeRegistrationQuestionsRequest.getSubQuestionId().intValue() != 0) {
			registrationDependentQuestionList = registrationDependentQuestionsRepository
					.findByQuestionIdAndDependentSubQuestionId(rearrangeRegistrationQuestionsRequest.getQuestionId(),
							rearrangeRegistrationQuestionsRequest.getSubQuestionId());

			for (RegistrationDependentQuestions childQuestion : registrationDependentQuestionList) {

				if (childQuestion.getSubQuestionId().intValue() == registrationQuestionSequence.getQuestionId()
						.intValue()) {
					childQuestion.setSequenceId(registrationQuestionSequence.getSequenceId());
					saveRegistrationDependentQuestionList.add(childQuestion);
				}
			}

		} else {

			registrationDependentQuestionList = registrationDependentQuestionsRepository
					.findByQuestionId(rearrangeRegistrationQuestionsRequest.getQuestionId());

			for (RegistrationDependentQuestions childQuestion : registrationDependentQuestionList) {
				boolean condition = (childQuestion.getDependentSubQuestionId() == null
						|| (childQuestion.getDependentSubQuestionId() != null
								&& childQuestion.getDependentSubQuestionId().intValue() == 0))
						&& childQuestion.getSubQuestionId().intValue() == registrationQuestionSequence.getQuestionId()
								.intValue();
				if (condition) {
					childQuestion.setSequenceId(registrationQuestionSequence.getSequenceId());
					saveRegistrationDependentQuestionList.add(childQuestion);
				}
			}
		}
		registrationDependentQuestionsRepository.saveAll(saveRegistrationDependentQuestionList);
	}

	private List<GetRegistrationQuestionsAppResponse> getRegistrationQuestionnair(
			List<RegistrationQuestionsDTO> registrationQuestionsDTOList) {

		List<GetRegistrationQuestionsAppResponse> getRegistrationQuestionsResponseList = new ArrayList<GetRegistrationQuestionsAppResponse>();

		for (RegistrationQuestionsDTO registrationQuestionsDTO : registrationQuestionsDTOList) {

			List<RegistrationQuestionAppResponse> registrationQuestionsResponseList = new ArrayList<RegistrationQuestionAppResponse>();

			List<RegistrationDependentQuestions> registrationDependentQuestions = getDependentQuestionsByQuestionId(
					registrationQuestionsDTO);

			List<RegistrationDependentQuestionsAppResponse> registrationDependentQuestionsResponse = new ArrayList<RegistrationDependentQuestionsAppResponse>();

			for (RegistrationDependentQuestions dependentQuestion : registrationDependentQuestions) {

				if (dependentQuestion.getDependentSubQuestionId() == null
						|| (dependentQuestion.getDependentSubQuestionId() != null
								&& dependentQuestion.getDependentSubQuestionId().intValue() == 0)) {
					
					// Filter dependent optionMap based on hiddenOptions
					Map<Integer, String> depOptionMap = dependentQuestion.getOptionMap();
					Map<Integer, Boolean> depHiddenOptions = dependentQuestion.getHiddenOptions();

					if (depHiddenOptions != null && !depHiddenOptions.isEmpty()) {
						depOptionMap = depOptionMap.entrySet().stream()
					        .filter(entry -> !Boolean.TRUE.equals(depHiddenOptions.get(entry.getKey())))
					        .collect(Collectors.toMap(
					            Map.Entry::getKey,
					            Map.Entry::getValue,
					            (e1, e2) -> e1,
					            LinkedHashMap::new
					        ));
					}

					RegistrationDependentQuestionsAppResponse dependentQuestionsResponse = new RegistrationDependentQuestionsAppResponse(
							dependentQuestion.getId(),
							dependentQuestion.getDependentSubQuestionId() != null
									? dependentQuestion.getDependentSubQuestionId()
									: dependentQuestion.getQuestionId(),
							dependentQuestion.getSubQuestionId(), registrationQuestionsDTO.getLanguageId(),
							dependentQuestion.getTitle(), dependentQuestion.getSelectedOption(),
							dependentQuestion.getQuestion(), dependentQuestion.getName(), dependentQuestion.getType(),
							depOptionMap, depHiddenOptions,
							//dependentQuestion.getOptionMap(),
							dependentQuestion.getIsValidation(),
							dependentQuestion.getValidations(), dependentQuestion.getIsMandatory(),
							registrationDependentQuestionsResponse, dependentQuestion.getSequenceId(),
							dependentQuestion.getIsActive(), dependentQuestion.getCommonIdentifier(),
							dependentQuestion.getImageTags() != null ? dependentQuestion.getImageTags() : null,
							dependentQuestion.getIsVisibleforApp());

					/*
					 * if (registrationDependentQuestionsRepository.
					 * existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
					 * registrationQuestionsDTO.getQuestionId(),
					 * registrationQuestionsDTO.getLanguageId(),
					 * dependentQuestionsResponse.getQuestionId())) {
					 */
					dependentQuestionsResponse = getChildSubQuestionsAppResponse(registrationQuestionsDTO,
							dependentQuestionsResponse);
					// }
					registrationDependentQuestionsResponse.add(dependentQuestionsResponse);
				}
			}
			
			Map<Integer, String> optionMap = registrationQuestionsDTO.getOptionMap();
			Map<Integer, Boolean> hiddenOptions = registrationQuestionsDTO.getHiddenOptions();

			// Filter optionMap - remove false options
			if (hiddenOptions != null && !hiddenOptions.isEmpty()) {
			    optionMap = optionMap.entrySet().stream()
			        .filter(entry -> !Boolean.TRUE.equals(hiddenOptions.get(entry.getKey())))
			        .collect(Collectors.toMap(
			            Map.Entry::getKey,
			            Map.Entry::getValue,
			            (e1, e2) -> e1,
			            LinkedHashMap::new
			        ));
			}
			
			RegistrationQuestionAppResponse registrationQuestionResponse = new RegistrationQuestionAppResponse(
					registrationQuestionsDTO.getId(), registrationQuestionsDTO.getQuestionId(),
					registrationQuestionsDTO.getTitle(), registrationQuestionsDTO.getDescription(),
					registrationQuestionsDTO.getQuestion(), registrationQuestionsDTO.getName(),
					registrationQuestionsDTO.getType(), optionMap, registrationQuestionsDTO.getHiddenOptions(),           // registrationQuestionsDTO.OptionMap
					registrationQuestionsDTO.getIsValidation(), registrationQuestionsDTO.getValidations(),
					registrationQuestionsDTO.getIsMandatory(), registrationQuestionsDTO.getIsActive(),
					registrationQuestionsDTO.getLanguageId(), registrationQuestionsDTO.getSequenceId(),
					registrationQuestionsDTO.getQuestionCategory() != null
							? registrationQuestionsDTO.getQuestionCategory()
							: null,
					registrationDependentQuestionsResponse, registrationQuestionsDTO.getCommonIdentifier(),
					registrationQuestionsDTO.getImageTags() != null ? registrationQuestionsDTO.getImageTags() : null,
					registrationQuestionsDTO.getIsVisibleforApp());

			registrationQuestionsResponseList.add(registrationQuestionResponse);

			GetRegistrationQuestionsAppResponse getRegistrationQuestionsResponse = new GetRegistrationQuestionsAppResponse(
					registrationQuestionsDTO.getCommunityId(), registrationQuestionsDTO.getLanguageId(),
					registrationQuestionsResponseList);

			getRegistrationQuestionsResponseList.add(getRegistrationQuestionsResponse);

		}
		return getRegistrationQuestionsResponseList;
	}

	private RegistrationDependentQuestionsAppResponse getChildSubQuestionsAppResponse(
			RegistrationQuestionsDTO registrationQuestionsDTO,
			RegistrationDependentQuestionsAppResponse dependentQuestionsResponse) {
//mobile child dependent
		List<RegistrationDependentQuestionsAppResponse> childResponseList = new ArrayList<RegistrationDependentQuestionsAppResponse>();

		if (registrationDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
				registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getLanguageId(),
				dependentQuestionsResponse.getQuestionId())) {

			List<RegistrationDependentQuestions> childQuestionList = registrationDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getLanguageId(),
							dependentQuestionsResponse.getQuestionId());

			for (RegistrationDependentQuestions childQuestion : childQuestionList) {
				
				// Filter child optionMap based on hiddenOptions
				Map<Integer, String> childOptionMap = childQuestion.getOptionMap();
				Map<Integer, Boolean> childHiddenOptions = childQuestion.getHiddenOptions();

				if (childHiddenOptions != null && !childHiddenOptions.isEmpty()) {
				    childOptionMap = childOptionMap.entrySet().stream()
				        .filter(entry -> !Boolean.TRUE.equals(childHiddenOptions.get(entry.getKey())))
				        .collect(Collectors.toMap(
				            Map.Entry::getKey,
				            Map.Entry::getValue,
				            (e1, e2) -> e1,
				            LinkedHashMap::new
				        ));
				}

				RegistrationDependentQuestionsAppResponse registrationQuestion = new RegistrationDependentQuestionsAppResponse(
						childQuestion.getId(), childQuestion.getDependentSubQuestionId(),
						childQuestion.getSubQuestionId(), registrationQuestionsDTO.getLanguageId(),
						childQuestion.getTitle(), childQuestion.getSelectedOption(), childQuestion.getQuestion(),
						childQuestion.getName(), childQuestion.getType(),childOptionMap, childHiddenOptions, //childQuestion.getOptionMap(),
						childQuestion.getIsValidation(), childQuestion.getValidations(), childQuestion.getIsMandatory(),
						null, childQuestion.getSequenceId(), childQuestion.getIsActive(),
						childQuestion.getCommonIdentifier(),
						childQuestion.getImageTags() != null ? childQuestion.getImageTags() : null,
						childQuestion.getIsVisibleforApp());
				/*
				 * if (registrationDependentQuestionsRepository.
				 * existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
				 * registrationQuestionsDTO.getQuestionId(),
				 * registrationQuestionsDTO.getLanguageId(), childQuestion.getSubQuestionId()))
				 * {
				 */
				registrationQuestion = getChildSubQuestionsAppResponse(registrationQuestionsDTO, registrationQuestion);
//				/}

				childResponseList.add(registrationQuestion);
			}
		}
		dependentQuestionsResponse.setDependentQuestionsList(childResponseList);

		return dependentQuestionsResponse;
	}

	private RegistrationDependentQuestionsResponse getChildSubQuestions(
			RegistrationQuestionsDTO registrationQuestionsDTO,
			RegistrationDependentQuestionsResponse dependentQuestionsResponse) {

		List<RegistrationDependentQuestionsResponse> childResponseList = new ArrayList<RegistrationDependentQuestionsResponse>();

		if (registrationDependentQuestionsRepository.existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
				registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getLanguageId(),
				dependentQuestionsResponse.getSubQuestionId())) {

			List<RegistrationDependentQuestions> childQuestionList = registrationDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getLanguageId(),
							dependentQuestionsResponse.getSubQuestionId());
			for (RegistrationDependentQuestions childQuestion : childQuestionList) {

				RegistrationDependentQuestionsResponse registrationQuestion = new RegistrationDependentQuestionsResponse(
						childQuestion.getId(), childQuestion.getQuestionId(), registrationQuestionsDTO.getLanguageId(),
						childQuestion.getSubQuestionId() != null ? childQuestion.getSubQuestionId() : 0l,
						childQuestion.getDependentSubQuestionId() != null ? childQuestion.getDependentSubQuestionId()
								: 0l,
						childQuestion.getTitle(), childQuestion.getSelectedOption(), childQuestion.getQuestion(),
						childQuestion.getName(), childQuestion.getType(), childQuestion.getOptionMap(), childQuestion.getHiddenOptions(),					childQuestion.getIsValidation(), childQuestion.getValidations(), childQuestion.getIsMandatory(),
						null, childQuestion.getSequenceId(), childQuestion.getIsActive(),
						childQuestion.getCommonIdentifier() != null ? childQuestion.getCommonIdentifier() : null,
						childQuestion.getImageTags() != null ? childQuestion.getImageTags() : null,
						childQuestion.getIsVisibleforApp());
				/*
				 * if (registrationDependentQuestionsRepository.
				 * existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
				 * registrationQuestionsDTO.getQuestionId(),
				 * registrationQuestionsDTO.getLanguageId(), childQuestion.getSubQuestionId()))
				 * {
				 */
				registrationQuestion = getChildSubQuestions(registrationQuestionsDTO, registrationQuestion);
				// }

				childResponseList.add(registrationQuestion);
			}
		}
		dependentQuestionsResponse.setDependentQuestionsList(childResponseList);

		return dependentQuestionsResponse;
	}

	private List<RegistrationDependentQuestions> getDependentQuestionsByQuestionId(
			RegistrationQuestionsDTO registrationQuestionsDTO) {
//mobile dependent
		List<RegistrationDependentQuestions> registrationDependentQuestions = new LinkedList<RegistrationDependentQuestions>();

		registrationDependentQuestions = registrationDependentQuestionsRepository
				.findByQuestionIdAndCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
						registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getCommunityId(),
						registrationQuestionsDTO.getLanguageId());

		return registrationDependentQuestions;

	}

	private List<GetRegistrationQuestionsByQuestionIdResponse> getRegistrationDependentQuestionsByQuestionId(
			List<RegistrationQuestionsDTO> registrationQUestionsDTOList) {

		List<GetRegistrationQuestionsByQuestionIdResponse> getRegistrationQuestionsResponseList = new LinkedList<GetRegistrationQuestionsByQuestionIdResponse>();

		for (RegistrationQuestionsDTO registrationQuestionsDTO : registrationQUestionsDTOList) {

			List<RegistrationDependentQuestions> registrationDependentQuestions = getDependentQuestionsByQuestionId(
					registrationQuestionsDTO);

			List<RegistrationDependentQuestionsResponse> registrationDependentQuestionsResponse = new LinkedList<RegistrationDependentQuestionsResponse>();

			for (RegistrationDependentQuestions dependentQuestion : registrationDependentQuestions) {

				if (dependentQuestion.getDependentSubQuestionId() == null
						|| (dependentQuestion.getDependentSubQuestionId() != null
								&& dependentQuestion.getDependentSubQuestionId().intValue() == 0)) {
                            
					RegistrationDependentQuestionsResponse dependentQuestionsResponse = new RegistrationDependentQuestionsResponse(
							dependentQuestion.getId(), dependentQuestion.getQuestionId(),
							registrationQuestionsDTO.getLanguageId(),
							dependentQuestion.getSubQuestionId() != null ? dependentQuestion.getSubQuestionId() : 0l,
							dependentQuestion.getDependentSubQuestionId() != null
									? dependentQuestion.getDependentSubQuestionId()
									: 0l,
							dependentQuestion.getTitle(), dependentQuestion.getSelectedOption(),
							dependentQuestion.getQuestion(), dependentQuestion.getName(), dependentQuestion.getType(),
							dependentQuestion.getOptionMap(), dependentQuestion.getHiddenOptions(), dependentQuestion.getIsValidation(),
							dependentQuestion.getValidations(), dependentQuestion.getIsMandatory(),
							registrationDependentQuestionsResponse, dependentQuestion.getSequenceId(),
							dependentQuestion.getIsActive(), 
							dependentQuestion.getCommonIdentifier() != null ? dependentQuestion.getCommonIdentifier()
									: null,
							dependentQuestion.getImageTags() != null ? dependentQuestion.getImageTags() : null,
							dependentQuestion.getIsVisibleforApp());

					/*
					 * if (registrationDependentQuestionsRepository.
					 * existsByQuestionIdAndLanguageIdAndDependentSubQuestionId(
					 * registrationQuestionsDTO.getQuestionId(),
					 * registrationQuestionsDTO.getLanguageId(),
					 * dependentQuestionsResponse.getSubQuestionId())) {
					 */
					dependentQuestionsResponse = getChildSubQuestions(registrationQuestionsDTO,
							dependentQuestionsResponse);
					// }
					registrationDependentQuestionsResponse.add(dependentQuestionsResponse);

				}
			}
			GetRegistrationQuestionsByQuestionIdResponse getRegistrationQuestionsByQuestionIdResponse = new GetRegistrationQuestionsByQuestionIdResponse(
					registrationQuestionsDTO.getQuestionId(), registrationQuestionsDTO.getTitle(),
					registrationQuestionsDTO.getDescription(), registrationQuestionsDTO.getQuestion(),
					registrationQuestionsDTO.getName(), registrationQuestionsDTO.getType(),
					registrationQuestionsDTO.getOptionMap(),registrationQuestionsDTO.getHiddenOptions(), registrationQuestionsDTO.getIsValidation(),
					registrationQuestionsDTO.getValidations(), registrationQuestionsDTO.getIsMandatory(),
					registrationQuestionsDTO.getIsActive(), registrationQuestionsDTO.getLanguageId(),
					registrationQuestionsDTO.getSequenceId(),
					registrationQuestionsDTO.getQuestionCategory() != null
							? registrationQuestionsDTO.getQuestionCategory()
							: null,
					registrationDependentQuestionsResponse,
					registrationQuestionsDTO.getImageTags() != null ? registrationQuestionsDTO.getImageTags() : null , registrationQuestionsDTO.getIsVisibleforApp());

			getRegistrationQuestionsResponseList.add(getRegistrationQuestionsByQuestionIdResponse);

		}

		return getRegistrationQuestionsResponseList;
	}

	private void addExtraQuestionsWithDifferentLanguageId(
			@Valid EditRegistrationQuestionRequest editRegistrationQuestionRequest,
			EditRegistrationQuestionnaireRequest questionRequest) throws ParseException {

		Long sequenceId = registrationQuestionsRepository.countByCommunityIdAndLanguageId(
				editRegistrationQuestionRequest.getCommunityId(), questionRequest.getLanguageId());

		RegistrationQuestions registrationQuestions = new RegistrationQuestions(
				SequenceGenerator.generateSequence(RegistrationQuestions.SEQUENCE_NAME),
				editRegistrationQuestionRequest.getCommunityId(), questionRequest.getId(),
				questionRequest.getLanguageId(), questionRequest.getTitle(), questionRequest.getDescription(),
				questionRequest.getQuestion(), questionRequest.getName(), questionRequest.getType(),
				questionRequest.getOptionMap(),questionRequest.getHiddenOptions(),  questionRequest.getValidations(), questionRequest.getIsValidation(),
				questionRequest.getIsMandatory(), Boolean.TRUE, (sequenceId + 1l),
				questionRequest.getDependentQuestion(), questionRequest.getDependentOption(),
				questionRequest.getIsVisibleforApp());

		registrationQuestions.setCreatedDate(CommonUtils.getCurrentDate());
		if (questionRequest.getCommonIdentifier() != null)
			registrationQuestions.setCommonIdentifier(questionRequest.getCommonIdentifier());
		if (questionRequest.getQuestionCategory() != null)
			registrationQuestions.setQuestionCategory(questionRequest.getQuestionCategory());

		registrationQuestions
				.setImageTags(questionRequest.getImageTags() != null ? questionRequest.getImageTags() : null);

		registrationQuestionsRepository.save(registrationQuestions);

	}

	private List<GetRegistrationQuestionsByIdResponse> questionById(
			GetRegistrationQuestionsByQuestionIdRequest getRegistrationQuestionsByQuestionIdRequest) {

		List<GetRegistrationQuestionsByIdResponse> responseList = new ArrayList<GetRegistrationQuestionsByIdResponse>();

		List<RegistrationQuestions> registrationQuestionsList = new ArrayList<RegistrationQuestions>();

		GetRegistrationQuestionsByIdResponse getRegistrationQuestionsByIdResponse = new GetRegistrationQuestionsByIdResponse();

		registrationQuestionsList = registrationQuestionsRepository
				.findByCommunityIdAndQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
						getRegistrationQuestionsByQuestionIdRequest.getCommunityId(),
						getRegistrationQuestionsByQuestionIdRequest.getQuestionId());

		for (RegistrationQuestions registrationQuestions : registrationQuestionsList) {

		
			getRegistrationQuestionsByIdResponse = new GetRegistrationQuestionsByIdResponse(
					registrationQuestions.getId(), registrationQuestions.getTitle(), registrationQuestions.getTitle(),
					registrationQuestions.getQuestionId(), null, null, registrationQuestions.getQuestion(), null,
					registrationQuestions.getName(), registrationQuestions.getType(),
					registrationQuestions.getOptionMap(), registrationQuestions.getHiddenOptions(),
					registrationQuestions.getIsValidation(),
					registrationQuestions.getValidations(), registrationQuestions.getIsMandatory(),
					registrationQuestions.getIsActive(), registrationQuestions.getLanguageId(),
					registrationQuestions.getSequenceId(), registrationQuestions.getDependentQuestion(),
					registrationQuestions.getDependentOption(),
					registrationQuestions.getQuestionCategory() != null ? registrationQuestions.getQuestionCategory()
							: null,
					registrationQuestions.getCommonIdentifier(),
					registrationQuestions.getImageTags() != null ? registrationQuestions.getImageTags() : null, registrationQuestions.getIsVisibleforApp());


			responseList.add(getRegistrationQuestionsByIdResponse);
		}
		return responseList;
	}

	private List<GetRegistrationQuestionsByIdResponse> dependentQuestionById(
			GetRegistrationQuestionsByQuestionIdRequest getRegistrationQuestionsByQuestionIdRequest) {

		List<RegistrationDependentQuestions> dependentQuestionList = new ArrayList<RegistrationDependentQuestions>();

		GetRegistrationQuestionsByIdResponse getRegistrationQuestionsByIdResponse = new GetRegistrationQuestionsByIdResponse();

		List<GetRegistrationQuestionsByIdResponse> responseList = new ArrayList<GetRegistrationQuestionsByIdResponse>();

		dependentQuestionList = registrationDependentQuestionsRepository.findByQuestionIdAndSubQuestionIdAndCommunityId(
				getRegistrationQuestionsByQuestionIdRequest.getQuestionId(),
				getRegistrationQuestionsByQuestionIdRequest.getSubQuestionId(),
				getRegistrationQuestionsByQuestionIdRequest.getCommunityId());

		for (RegistrationDependentQuestions registrationDependentQuestions : dependentQuestionList) {
			
			getRegistrationQuestionsByIdResponse = new GetRegistrationQuestionsByIdResponse(
					registrationDependentQuestions.getId(), registrationDependentQuestions.getTitle(), null,
					registrationDependentQuestions.getQuestionId(), registrationDependentQuestions.getSubQuestionId(),
					registrationDependentQuestions.getDependentSubQuestionId(),
					registrationDependentQuestions.getQuestion(), registrationDependentQuestions.getSelectedOption(),
					registrationDependentQuestions.getName(), registrationDependentQuestions.getType(),
					registrationDependentQuestions.getOptionMap(),registrationDependentQuestions.getHiddenOptions(),
					registrationDependentQuestions.getIsValidation(),
					registrationDependentQuestions.getValidations(), registrationDependentQuestions.getIsMandatory(),
					registrationDependentQuestions.getIsActive(), registrationDependentQuestions.getLanguageId(),
					registrationDependentQuestions.getSequenceId(), null, null, null,
					registrationDependentQuestions.getCommonIdentifier(),
					registrationDependentQuestions.getImageTags() != null
							? registrationDependentQuestions.getImageTags()
							: null , registrationDependentQuestions.getIsVisibleforApp());

			responseList.add(getRegistrationQuestionsByIdResponse);
		}

		return responseList;
	}

	@Override
	public String cloneMultipleRegistrationQuestions(
			CloneMultipleRegistrationQuestionsRequest cloneMultipleRegistrationQuestionsRequest, UserDTO userDTO) {

		logger.info("RegistrationServiceImpl - Inside cloneMultipleRegistrationQuestions method");

		try {

			for (QuestionListForCloning questionListForCloning : cloneMultipleRegistrationQuestionsRequest
					.getQuestionList()) {

				List<RegistrationQuestions> registrationQuestionList = registrationQuestionsRepository
						.findByCommunityIdAndLanguageIdAndQuestionIdInAndIsActiveIsTrueOrderBySequenceIdAsc(
								questionListForCloning.getCommunityId(),
								cloneMultipleRegistrationQuestionsRequest.getLanguageId(),
								questionListForCloning.getQuestions());

				cloneRegistrationQuestions(cloneMultipleRegistrationQuestionsRequest, registrationQuestionList);

				redisKeyUtils.deleteDataFromCache(questionListForCloning.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS,
						RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			}
			return DashboardMessages.CLONE_REGISTRATION_QUESTIONS;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

}
