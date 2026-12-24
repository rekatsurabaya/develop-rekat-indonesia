package com.dure.imonitor.async.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CasesAggregatedData;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.user.model.TrackDailyData;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.UserRegistrationQuestion;
import com.dure.imonitor.user.repos.TrackDailyDataRepository;
import com.dure.imonitor.user.repos.UserAggregatedDataRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.DataAggregationForUserRequest;
import com.dure.imonitor.user.service.impl.UserServiceImpl;

@Service
public class UserServiceAsyncImpl {

	private static final Logger logger = LogManager.getLogger(UserServiceAsyncImpl.class);

	@Autowired
	MongoTemplate mongoTemplate;
	
	@Lazy
	@Autowired
	UserServiceImpl userServiceImpl;
	
	@Autowired
	UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	
	@Autowired
	private UserAggregatedDataRepository userAggregatedDataRepository;
	
	@Autowired
	private TrackDailyDataRepository trackDailyDataRepository;
	
	@Autowired
	private UserAggeratedAsyncImpl userAggeratedAsyncImpl;
	
	@Autowired
	private UserRepository userRepository;
	
	@Value("${dure.reversegeocode.apikey}")
	private String apikey;
	
	@Async
	public void addUserAggregatedData(User user, UserRegistrationInfo userRegistrationInfo ) {
		try {
			if (Objects.nonNull(user.getCommunityId())) {
				DataAggregationForUserRequest dataAggregationForUserRequest = new DataAggregationForUserRequest();
				dataAggregationForUserRequest.setCommunityId(user.getCommunityId());
				List<UserAggregatedData> userAggregatedDataList = new ArrayList<>();
				List<User> userList = new ArrayList<>();
				List<UserRegistrationInfo> userRegistrationInfolist = new ArrayList<>();
				LocationDetails locationDetails = new LocationDetails();
				
				if(user.getLocationDetails() !=null)
				{
					locationDetails = user.getLocationDetails();
				}
				if (userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null
						&& userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null) {
					List<UserRegistrationQuestion> userRegistrationInfoList = userAggeratedAsyncImpl
							.getRegistrationQuestionList(dataAggregationForUserRequest,
									userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo());
					UserAggregatedData userAggregatedData = new UserAggregatedData();
					
					Query userQuery = new Query(Criteria.where("communityId").is(user.getCommunityId()))
							.addCriteria(Criteria.where("userId").is(user.getId()))
							.addCriteria(Criteria.where("isActive").is(true));
					
					userAggregatedData = mongoTemplate.findOne(userQuery,UserAggregatedData.class);
					if(userAggregatedData== null)
					{
						userAggregatedData = new UserAggregatedData(
								SequenceGenerator.generateSequence(UserAggregatedData.SEQUENCE_NAME), user.getId(),
								dataAggregationForUserRequest.getCommunityId(), user.getLocationDetails(),
								userRegistrationInfoList,
								user.getCommunicationDetails() != null
										&& user.getCommunicationDetails().getChannel() != null
												? user.getCommunicationDetails().getChannel()
												: "Mobile App",Boolean.TRUE, user.getCreatedDate(), user.getLastModifiedDate(), new Date(),new Date());
					}
					
						
					userAggregatedData.setUserRegistrationQuestionList(userRegistrationInfoList);

					Query countryQuery = new Query(Criteria.where("communityId").is(user.getCommunityId()))
							.addCriteria(Criteria.where("languageId").is(1))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("commonIdentifier").is("Country"));
					RegistrationQuestions countryQuestion = mongoTemplate.findOne(countryQuery,
							RegistrationQuestions.class);
					if(countryQuestion!=null)
					{
						Long countryID = countryQuestion.getQuestionId();
						Map<Integer, String> optionMap = countryQuestion.getOptionMap();

					

					HashMap<Long, UserRegistrationQuestion> userQuestionResponseMap = new HashMap<>();
						for (UserRegistrationQuestion userRegistrationQuestion : userRegistrationInfoList) {

							if (!userQuestionResponseMap
									.containsKey(userRegistrationQuestion.getQuestionId().longValue())) {
								userQuestionResponseMap.put(userRegistrationQuestion.getQuestionId().longValue(),
										userRegistrationQuestion);
							}
		 						}
						UserRegistrationQuestion country_Question = new UserRegistrationQuestion();
												country_Question = userQuestionResponseMap.get(countryID);

						
												if (country_Question != null && country_Question.getResponse() != null
														&& country_Question.getResponse().get(0) != null) {
													locationDetails.setCountry(optionMap
															.get(Integer.parseInt(country_Question.getResponse().get(0))));


													Query provinceQuery = new Query(Criteria.where("communityId").is(user.getCommunityId()))
															.addCriteria(Criteria.where("languageId").is(1))
															.addCriteria(Criteria.where("isActive").is(true))
															.addCriteria(Criteria.where("questionId").is(countryID))
															.addCriteria(
																	new Criteria().orOperator(Criteria.where("dependentSubQuestionId").is(0),
																			Criteria.where("dependentSubQuestionId").exists(false)))
															.addCriteria(Criteria.where("selectedOption")
																	.in(Integer.parseInt(country_Question.getResponse().get(0))));

													if (user.getCommunityId().equalsIgnoreCase("3c35b319ad2795a295017910efc48270")) {
														provinceQuery.addCriteria(Criteria.where("commonIdentifier").in("Province"));
													}

													RegistrationDependentQuestions provinceDepQuestion = mongoTemplate.findOne(provinceQuery,
															RegistrationDependentQuestions.class);

													try {
														if (provinceDepQuestion != null) {
															Map<Integer, String> provinceOptionMap = provinceDepQuestion.getOptionMap();
															String provinceName = provinceOptionMap.get(Integer.parseInt(userQuestionResponseMap
																	.get(provinceDepQuestion.getSubQuestionId()).getResponse().get(0)));
															locationDetails.setProvince(provinceName);
															try {
																Long provinceId = provinceDepQuestion.getSubQuestionId();
																UserRegistrationQuestion provinceQuestion = new UserRegistrationQuestion();
																provinceQuestion = userQuestionResponseMap.get(provinceId);
																Query districtQuery = new Query(Criteria.where("communityId").is(user.getCommunityId()))
																		.addCriteria(Criteria.where("languageId").is(1))
																		.addCriteria(Criteria.where("isActive").is(true))
																		.addCriteria(Criteria.where("dependentSubQuestionId").is(provinceId))
																		.addCriteria(Criteria.where("selectedOption")
																				.in(Integer.parseInt(provinceQuestion.getResponse().get(0))));

																if (user.getCommunityId().equalsIgnoreCase("3c35b319ad2795a295017910efc48270")) {
																	provinceQuery.addCriteria(Criteria.where("commonIdentifier").in("District"));
																}

																RegistrationDependentQuestions districtDepQuestion = mongoTemplate.findOne(districtQuery,
																		RegistrationDependentQuestions.class);
																if (districtDepQuestion != null) {
																	Map<Integer, String> districtOptionMap = districtDepQuestion.getOptionMap();
																	String districtName = districtOptionMap.get(Integer.parseInt(userQuestionResponseMap
																			.get(districtDepQuestion.getSubQuestionId()).getResponse().get(0)));
																	locationDetails.setDistrict(districtName);
																}
															} catch (Exception ex) {
																logger.error("Exception while Province {} userId {} ", ex.toString(), user.getId());
															}
														}
													} catch (Exception ex) {
														logger.error("Exception while Province {} userId {} ", ex.toString(), user.getId());
													}
													
													userRepository.save(user);
													Query caseUpdateQuery = new Query(Criteria.where("communityId").is(user.getCommunityId()))
												 									.addCriteria(Criteria.where("userId").is(user.getId()))
												 									.addCriteria(Criteria.where("isActive").is(true));
							
							

										if (locationDetails.getCountry() != null) {
											Update update = new Update();
											update.set("userRegLocationDetails", locationDetails);
											
																			mongoTemplate.updateMulti(caseUpdateQuery, update, CaseSetForService.class);
											
																			mongoTemplate.updateMulti(caseUpdateQuery, update, CasesAggregatedData.class);
							}
					
							
						
						}

					}
										else {
										generateLocationDetailsBasedOnRegistration(user, userRegistrationInfo, locationDetails,
												userRegistrationInfoList, userAggregatedData);
									}
					
					userAggregatedDataList.add(userAggregatedData);
					userList.add(user);
					userRegistrationInfolist.add(userRegistrationInfo);
				}
					userAggregatedDataRepository.saveAll(userAggregatedDataList);
					userList.forEach(userServiceImpl::save);
					userRegistrationInfoRepository.saveAll(userRegistrationInfolist);
			
				}
		
		
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
		
		private void generateLocationDetailsBasedOnRegistration(User user, UserRegistrationInfo userRegistrationInfo,
				LocationDetails locationDetails, List<UserRegistrationQuestion> userRegistrationInfoList,
				UserAggregatedData userAggregatedData) {
			Query query1 = new Query(Criteria.where("communityId").is(user.getCommunityId()))
					.addCriteria(Criteria.where("languageId").is(1))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(Criteria.where("commonIdentifier").is("Province"));

			RegistrationQuestions registrationQuestions = mongoTemplate.findOne(query1,
					RegistrationQuestions.class);
			if (registrationQuestions != null) {

				Long provienceId = registrationQuestions.getQuestionId();
				Map<Integer, String> optionMap = registrationQuestions.getOptionMap();

				

				HashMap<Long, UserRegistrationQuestion> userQuestionResponseMap = new HashMap<>();
				for (UserRegistrationQuestion userRegistrationQuestion : userRegistrationInfoList) {

					if (!userQuestionResponseMap
							.containsKey(userRegistrationQuestion.getQuestionId().longValue())) {
						userQuestionResponseMap.put(userRegistrationQuestion.getQuestionId().longValue(),
								userRegistrationQuestion);
					}
				}
				UserRegistrationQuestion provinceQuestion = new UserRegistrationQuestion();
				provinceQuestion = userQuestionResponseMap.get(provienceId);
				if (provinceQuestion != null && provinceQuestion.getResponse() != null
						&& provinceQuestion.getResponse().get(0) != null) {
					Query query = new Query(Criteria.where("communityId").is(user.getCommunityId()))
							.addCriteria(Criteria.where("languageId").is(user.getPreferredLangugeId()))
							.addCriteria(Criteria.where("labelType").is("Dashboard"))
							.addCriteria(Criteria.where("isactive").is(true));
					query.fields().include("label");

					Translations translations = mongoTemplate.findOne(query, Translations.class);
					locationDetails.setCountry(translations.getLabel().get("mobile_country"));

					String provinceName = optionMap
							.get(Integer.parseInt(provinceQuestion.getResponse().get(0)));

					locationDetails.setProvince(provinceName);

					Query districtQuery = new Query(Criteria.where("communityId").is(user.getCommunityId()))
							.addCriteria(Criteria.where("languageId").is(1))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("questionId").is(provienceId))
							.addCriteria(
									new Criteria().orOperator(Criteria.where("dependentSubQuestionId").is(0),
											Criteria.where("dependentSubQuestionId").exists(false)))
							.addCriteria(Criteria.where("selectedOption")
									.in(Integer.parseInt(provinceQuestion.getResponse().get(0))));

					if (user.getCommunityId().equalsIgnoreCase("3c35b319ad2795a295017910efc48270")) {
						districtQuery.addCriteria(Criteria.where("commonIdentifier").in("District"));
					}

					RegistrationDependentQuestions depQuestion = mongoTemplate.findOne(districtQuery,
							RegistrationDependentQuestions.class);

					try {
						if (depQuestion != null) {
							Map<Integer, String> districtoptionMap = depQuestion.getOptionMap();
							String districtName = districtoptionMap.get(Integer.parseInt(userQuestionResponseMap
									.get(depQuestion.getSubQuestionId().longValue()).getResponse().get(0)));
							locationDetails.setDistrict(districtName);
						}
					} catch (Exception ex) {
						logger.error("Exception while District {} userId {} ", ex, user.getId());
					}
					userRepository.save(user);
					Query caseUpdateQuery = new Query(Criteria.where("communityId").is(user.getCommunityId()))
							.addCriteria(Criteria.where("userId").is(user.getId()))
							.addCriteria(Criteria.where("isActive").is(true));

					if (locationDetails.getProvince() != null) {
						Update update = new Update();

						update.set("userRegLocationDetails", locationDetails);

						mongoTemplate.updateMulti(caseUpdateQuery, update, CaseSetForService.class);

						mongoTemplate.updateMulti(caseUpdateQuery, update, CasesAggregatedData.class);
					}
				} 
				userAggregatedData.setLocationDetails(locationDetails);
				user.setLocationDetails(locationDetails);
				userRegistrationInfo.setLocationDetails(locationDetails);
			}
		}
		
		/*@Async
		public void trackNewCase(String communityId) {
		    Optional<TrackDailyData> analyticsData = trackDailyDataRepository.findByCommunityId(communityId);
		    TrackDailyData trackDailyData;

		    if (analyticsData.isPresent()) {
		    	trackDailyData = analyticsData.get();
		    } else {
		    	trackDailyData = new TrackDailyData();
		    	trackDailyData.setId(SequenceGenerator.generateSequence(TrackDailyData.SEQUENCE_NAME));
		    	trackDailyData.setCommunityId(communityId);
		    }
		    trackDailyData.setIsCaseRaised(true);
		    trackDailyData.setLastCaseUpdated(LocalDateTime.now());
		    trackDailyDataRepository.save(trackDailyData);
		}

		@Async
		public void trackNewUserOnboarding(String communityId) {
		    Optional<TrackDailyData> analyticsData = trackDailyDataRepository.findByCommunityId(communityId);
		    TrackDailyData trackDailyData;

		    if (analyticsData.isPresent()) {
		    	trackDailyData = analyticsData.get();
		    } else {
		    	trackDailyData = new TrackDailyData();
		        trackDailyData.setId(SequenceGenerator.generateSequence(TrackDailyData.SEQUENCE_NAME)); 
		        trackDailyData.setCommunityId(communityId);
		    }
		    trackDailyData.setIsUserOnboarded(true);
		    trackDailyData.setLastUserUpdated(LocalDateTime.now());
		    trackDailyDataRepository.save(trackDailyData);
		}

		@Async
		public void trackNewSurvey(String communityId) {
		    Optional<TrackDailyData> analyticsData = trackDailyDataRepository.findByCommunityId(communityId);
		    TrackDailyData trackDailyData;

		    if (analyticsData.isPresent()) {
		    	trackDailyData = analyticsData.get();
		    } else {
		    	trackDailyData = new TrackDailyData();
		    	trackDailyData.setId(SequenceGenerator.generateSequence(TrackDailyData.SEQUENCE_NAME)); 
		    	trackDailyData.setCommunityId(communityId);
		    }
		    trackDailyData.setIsSurveyRaised(true);
		    trackDailyData.setLastSurveyUpdated(LocalDateTime.now());
		    trackDailyDataRepository.save(trackDailyData);
		}*/
		
		
//		@Async
//		public void generateCommunityExcelOnLogin(String communityId) {
//		    UserDTO userDTO = new UserDTO();
//		    Boolean scheduledFlag = Boolean.TRUE;
//		    List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
//		    CommunityDetailsRequest communityDetailsRequest = new CommunityDetailsRequest();
//		    communityDetailsRequest.setId(communityId);
//		    CommunityDetailsResponse communityDetailsResponse = communityServiceImpl.getCommunityDetails(communityDetailsRequest, userDTO);
//		    
//		    List<Long> languageIds = getCommunityLanguageIds(communityDetailsRequest);
//		    
//		    for (Long langId : languageIds) {
//		        Long roleId = null;
//		        
//		        Map.Entry<String, List<Long>> commWiseMap = Map.entry(communityDetailsResponse.getId(), List.of(langId));
//		        
//		        userServiceImpl.communityExcelGeneration(userDTO, scheduledFlag, roleType, commWiseMap, roleId);
//		    }
//		}
	//
//		private List<Long> getCommunityLanguageIds(CommunityDetailsRequest communityDetailsRequest) {
//		    Optional<Community> community = communityRepository.findById(communityDetailsRequest.getId());
//		    if (community.isPresent()) {
//		        List<Long> langIds = new ArrayList<>();
//		        for (CommunityLanguageLinking lang : community.get().getCommunityLanguageLinking()) {
//		            langIds.add(lang.getLanguageId());
//		        }
//		        return langIds;
//		    }
	//
//		    return Collections.emptyList();
//		}
		
	 


}