package com.dure.imonitor.opendashboard.survey.impl;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.aggregation.ConvertOperators;
import org.springframework.data.mongodb.core.aggregation.CountOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.LookupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.aggregation.ReplaceRootOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.SurveyAggregatedData;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.opendashboard.pojo.GenderCount;
import com.dure.imonitor.opendashboard.pojo.GlobalFilter;
import com.dure.imonitor.opendashboard.request.DistrictOptionRequest;
import com.dure.imonitor.opendashboard.request.DistrictSurveyRequest;
import com.dure.imonitor.opendashboard.request.GlobalCountersRequest;
import com.dure.imonitor.opendashboard.request.HealthFacilityOptionRequest;
import com.dure.imonitor.opendashboard.request.OpenDashboardRequest;
import com.dure.imonitor.opendashboard.request.SurveyRequest;
import com.dure.imonitor.opendashboard.response.CasesOptionResponseDetails;
import com.dure.imonitor.opendashboard.response.DistrictOptionResponse;
import com.dure.imonitor.opendashboard.response.DistrictSurveyResponse;
import com.dure.imonitor.opendashboard.response.HealthFacilityOptionResponse;
import com.dure.imonitor.opendashboard.survey.OpenDashboardSurvey;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.request.GetMonthWiseUsersCountRequest;

@Service
public class OpenDashboardSurveyImpl  implements OpenDashboardSurvey{
	
	@Autowired
	private CommunityServiceImpl communityServiceImpl;
	
	@Autowired
	MongoTemplate mongoTemplate;
	
	@Autowired
	MasterSurveyRepository masterSurveyRepository;
	
	
	@Override
	public Map<String, Long> getGlobalCounters(GlobalCountersRequest globalCountersRequest, UserDTO userDTO) {
		Map<String, Long> globalCounters = new HashMap<>();
		if (globalCountersRequest.getCommunityId() == null) {
			return globalCounters;
		}

		String communityId = globalCountersRequest.getCommunityId();
		GlobalFilter globalFilters = globalCountersRequest.getGlobalFilters();

		List<Long> surveyIds = fetchSurveyIds(globalCountersRequest);
		Date startDate = null;
		Date endDate = null;
		if (globalFilters != null && globalFilters.getDateFilter() != null) {
			startDate = globalFilters != null && globalFilters.getDateFilter().getFrom() != null
					? globalFilters.getDateFilter().getFrom()
					: null;
			endDate = globalFilters != null && globalFilters.getDateFilter().getTo() != null
					? globalFilters.getDateFilter().getTo()
					: null;
		}
		

		if (globalFilters != null
				&& communityServiceImpl.nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
			handleUserRegistrationFilters(globalCounters, globalCountersRequest);
		} else {
			Query userQuery = new Query(Criteria.where("communityId").is(communityId).and("isActive").is(true).and("roleType").in("GuestUser","Applicant"));
			if (startDate != null && endDate != null) {
				userQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
			}
			globalCounters.put("numberOfGuestUsersAndApplicants", mongoTemplate.count(userQuery, User.class));
			Query applicantQuery = new Query(Criteria.where("communityId").is(communityId).and("isActive").is(true).and("roleType").is("Applicant"));
			if (startDate != null && endDate != null) {
				applicantQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
			}
			globalCounters.put("numberOfAndApplicants", mongoTemplate.count(applicantQuery, User.class));
		}
		countTotalNumberOfSurveySubmitted(globalCounters, globalCountersRequest, surveyIds);
		handleSurveysSubmittedLastMonth(globalCounters, globalCountersRequest, surveyIds);

		return globalCounters;
	}

	private void countTotalNumberOfSurveySubmitted(Map<String, Long> globalCounters,
			GlobalCountersRequest globalCountersRequest, List<Long> surveyIds) {
		String communityId = globalCountersRequest.getCommunityId();
		GlobalFilter globalFilters = globalCountersRequest.getGlobalFilters();
		Date startDate = null;
		Date endDate = null;
		if (globalFilters != null && globalFilters.getDateFilter() != null) {
			startDate = globalFilters != null && globalFilters.getDateFilter().getFrom() != null
					? globalFilters.getDateFilter().getFrom()
					: null;
			endDate = globalFilters != null && globalFilters.getDateFilter().getTo() != null
					? globalFilters.getDateFilter().getTo()
					: null;
		}
		if (globalFilters != null
				&& communityServiceImpl.nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
			Query userQuery = new Query();
			communityServiceImpl.createCriteria(globalCountersRequest.getGlobalFilters().getUserRegistrationFilterData()
					.getUserRegQuestionOptionData(), userQuery);
			userQuery.addCriteria(Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
					.and("isActive").is(true));
			userQuery.fields().include("userId");
			List<Long> userIds = mongoTemplate.find(userQuery, UserAggregatedData.class).stream()
					.map(UserAggregatedData::getUserId).collect(Collectors.toList());
			
			Query surveyQuery = new Query();

			surveyQuery.addCriteria(Criteria.where("communityId").is(communityId).and("isActive").is(true).and("surveyStatus").ne("Draft").and("userId").in(userIds));

			if (startDate != null && endDate != null) {
				surveyQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
			}
			if (!surveyIds.isEmpty()) {
				surveyQuery.addCriteria(Criteria.where("surveyId").in(surveyIds));
			}
			surveyQuery.addCriteria(Criteria.where("sectionRefId").is(null));
			Long sectionWiseUniqueCount = (long) new HashSet<>(mongoTemplate.findDistinct(surveyQuery, "sectionRefId", "caseset_survey", Long.class)).size();
			surveyQuery.addCriteria(Criteria.where("sectionRefId").is(null));
			Long nonSectionOverAll = mongoTemplate.count(surveyQuery, CaseSetSurvey.class);
			globalCounters.put("TotalNumberOfSurveys",sectionWiseUniqueCount+nonSectionOverAll);
			return;
		}
		
		Criteria surveyCriteria = Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
				.and("isActive").is(true).and("surveyStatus").nin("Draft");
		if (!surveyIds.isEmpty()) {
			surveyCriteria.and("surveyId").in(surveyIds);
		}
		if (startDate != null && endDate != null) {
			surveyCriteria.and("createdDate").gte(startDate).lte(endDate);
		}
		Query surveyQuery=new Query(surveyCriteria);
		if ("e35272e4e1c3a84cf32dc071240d80b6".equals(communityId)) {
		 
		Long sectionWiseUniqueCount = (long) new HashSet<>(mongoTemplate.findDistinct(surveyQuery, "sectionRefId", "caseset_survey", Long.class)).size();
		surveyQuery.addCriteria(Criteria.where("sectionRefId").is(null));
		Long nonSectionOverAll = mongoTemplate.count(surveyQuery, CaseSetSurvey.class);
		globalCounters.put("TotalNumberOfSurveys",sectionWiseUniqueCount+nonSectionOverAll);
		}else {
			
				if(globalFilters!=null) {
		        Long questionId = globalCountersRequest.getGlobalFilters().getQuestionId();
		        String districtFilter = globalCountersRequest.getGlobalFilters().getDistrictFilter();
		        Long depQuestionId = globalCountersRequest.getGlobalFilters().getDepQuestionId();
		        String healthFacilityFilter = globalCountersRequest.getGlobalFilters().getHealthFacilityFilter();

		        List<Criteria> surveyCriterias = new ArrayList<>();

			    if (questionId != null && districtFilter != null) {
			        surveyCriterias.add(Criteria.where("surveyQuestionsList")
			                .elemMatch(Criteria.where("questionId").is(questionId).and("response").is(districtFilter)));
			    }

			    if (depQuestionId != null && healthFacilityFilter != null) {
			        surveyCriterias.add(Criteria.where("surveyQuestionsList")
			                .elemMatch(Criteria.where("questionId").is(depQuestionId).and("response").is(healthFacilityFilter)));
			    }
			    if (!surveyCriterias.isEmpty()) {
			    	surveyQuery.addCriteria(new Criteria().andOperator(surveyCriterias.toArray(new Criteria[0])));
			    }

			    surveyQuery.addCriteria(Criteria.where("socialUID").regex("^whatsapp_"));
		        System.out.println(surveyQuery);
		        globalCounters.put("TotalNumberOfSurveys", mongoTemplate.count(surveyQuery, SurveyAggregatedData.class));
		    }else {	
		    	surveyQuery.addCriteria(Criteria.where("socialUID").regex("^whatsapp_"));
				globalCounters.put("TotalNumberOfSurveys", mongoTemplate.count(surveyQuery, CaseSetSurvey.class));
		    }
		}
		
	}

	private void handleSurveysSubmittedLastMonth(Map<String, Long> globalCounters,
			GlobalCountersRequest globalCountersRequest, List<Long> surveyIds) {
		String communityId = globalCountersRequest.getCommunityId();
		GlobalFilter globalFilters = globalCountersRequest.getGlobalFilters();

//		LocalDate now = LocalDate.now();
//		Date startOfLastMonth = Date
//				.from(now.minusMonths(1).withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
//		Date endOfLastMonth = Date
//				.from(now.withDayOfMonth(1).minusDays(1).atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant());

		LocalDate now = LocalDate.now();

		// Start date = 30 days before today
		Date startOfLast30Days = Date
		        .from(now.minusDays(30).atStartOfDay(ZoneId.systemDefault()).toInstant());

		// End date = current date with time set to end of the day (23:59:59)
		Date endOfLast30Days = Date
		        .from(now.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant());
		Query surveyQuery = new Query(Criteria.where("communityId").is(communityId).and("isActive").is(true)
				.and("surveyStatus").nin("Draft").and("createdDate").gte(startOfLast30Days).lte(endOfLast30Days));

		if (globalFilters != null
				&& communityServiceImpl.nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
			Query userQuery = new Query();
			communityServiceImpl.createCriteria(globalCountersRequest.getGlobalFilters().getUserRegistrationFilterData()
					.getUserRegQuestionOptionData(), userQuery);
			userQuery.addCriteria(Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
					.and("isActive").is(true).and("createdDate").gte(startOfLast30Days).lte(endOfLast30Days));
			userQuery.fields().include("userId");
			List<Long> userIds = mongoTemplate.find(userQuery, UserAggregatedData.class).stream()
					.map(UserAggregatedData::getUserId).collect(Collectors.toList());
			
			surveyQuery.addCriteria(Criteria.where("userId").in(userIds));
			
			if (!surveyIds.isEmpty()) {
				surveyQuery.addCriteria(Criteria.where("surveyId").in(surveyIds));
			}
			
			Long sectionWiseUniqueCount = (long) new HashSet<>(mongoTemplate.findDistinct(surveyQuery, "sectionRefId", "caseset_survey", Long.class)).size();
			surveyQuery.addCriteria(Criteria.where("sectionRefId").is(null));
			Long nonSectionOverAll = mongoTemplate.count(surveyQuery, CaseSetSurvey.class);

			globalCounters.put("surveysSubmittedLastMonth",sectionWiseUniqueCount+nonSectionOverAll);
			return;
		} 
		if (!surveyIds.isEmpty()) {
			surveyQuery.addCriteria(Criteria.where("surveyId").in(surveyIds));
		}
		Long sectionWiseUniqueCount = (long) new HashSet<>(mongoTemplate.findDistinct(surveyQuery, "sectionRefId", "caseset_survey", Long.class)).size();
		surveyQuery.addCriteria(Criteria.where("sectionRefId").is(null));
		Long nonSectionOverAll = mongoTemplate.count(surveyQuery, CaseSetSurvey.class);
		globalCounters.put("surveysSubmittedLastMonth",sectionWiseUniqueCount+nonSectionOverAll );
		
	}

	private List<Long> fetchSurveyIds(GlobalCountersRequest globalCountersRequest) {
	    if (globalCountersRequest == null || globalCountersRequest.getCommunityId() == null) {
	        return Collections.emptyList();
	    }

	    Query surveyQuery;
	    GlobalFilter globalFilters = globalCountersRequest.getGlobalFilters();
	    String communityId = globalCountersRequest.getCommunityId();

	    if ("e35272e4e1c3a84cf32dc071240d80b6".equals(communityId)) {
	        if (globalFilters == null || globalFilters.getSurveyCategory() == null) {
	            return Collections.emptyList();
	        }
	        surveyQuery = new Query(Criteria.where("communityId").is(communityId)
	                .and("categoryName").in(globalFilters.getSurveyCategory()));
	    } else {
	        surveyQuery = new Query(Criteria.where("communityId").is(communityId)
	                .and("isActive").is(true));
	    }

	    return mongoTemplate.find(surveyQuery, MasterSurvey.class)
	            .stream()
	            .map(MasterSurvey::getSurveyId)
	            .collect(Collectors.toList());
	}

	private void handleUserRegistrationFilters(Map<String, Long> globalCounters,
			GlobalCountersRequest globalCountersRequest) {
		String communityId = globalCountersRequest.getCommunityId();
		GlobalFilter globalFilters = globalCountersRequest.getGlobalFilters();
		Date startDate = null;
		Date endDate = null;
		if (globalFilters != null && globalFilters.getDateFilter() != null) {
			startDate = globalFilters != null && globalFilters.getDateFilter().getFrom() != null
					? globalFilters.getDateFilter().getFrom()
					: null;
			endDate = globalFilters != null && globalFilters.getDateFilter().getTo() != null
					? globalFilters.getDateFilter().getTo()
					: null;
		}
		
		Query userQuery = new Query(Criteria.where("communityId").is(communityId).and("isActive").is(true));
		Query applicantQuery = new Query(Criteria.where("communityId").is(communityId));
		
		if (globalFilters != null
					&& communityServiceImpl.nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
		communityServiceImpl.createCriteria(
				globalCountersRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(),
				userQuery);
		
		if (startDate != null && endDate != null) {
			userQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
		}
		globalCounters.put("numberOfGuestUsersAndApplicants", mongoTemplate.count(userQuery, UserAggregatedData.class));

		userQuery.fields().include("userId");
		List<Long> userList = mongoTemplate.find(userQuery, UserAggregatedData.class).stream()
				.map(UserAggregatedData::getUserId).collect(Collectors.toList());

		applicantQuery.addCriteria(Criteria.where("communityId").is(communityId).and("_id").in(userList).and("userType").is("Applicant"));
		
		if (startDate != null && endDate != null) {
			applicantQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
		}
		globalCounters.put("numberOfAndApplicants", mongoTemplate.count(applicantQuery, User.class));
		return;
		}
			if("e35272e4e1c3a84cf32dc071240d80b6".equals(communityId)) {
				if (startDate != null && endDate != null) {
			applicantQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate).and("userType").is("Applicant"));
			userQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
			globalCounters.put("numberOfGuestUsersAndApplicants", mongoTemplate.count(userQuery, User.class));
			globalCounters.put("numberOfAndApplicants", mongoTemplate.count(applicantQuery, User.class));
				}
			}else {
				
				if (startDate != null && endDate != null) {
				applicantQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate).and("isActive").is(true).and("communicationDetails.channel").in("whatsapp"));
				globalCounters.put("numberOfGuestUsersAndApplicants", mongoTemplate.count(applicantQuery, User.class));
				}
				else {
							
					Long questionId = globalCountersRequest.getGlobalFilters().getQuestionId();
					String districtFilter = globalCountersRequest.getGlobalFilters().getDistrictFilter();
					Long depQuestionId = globalCountersRequest.getGlobalFilters().getDepQuestionId();
					String healthFacilityFilter = globalCountersRequest.getGlobalFilters().getHealthFacilityFilter();
					userQuery.addCriteria(Criteria.where("communicationDetails.channel").in("whatsapp"));
					List<Long> userIds = mongoTemplate.find(userQuery, User.class).stream().map(User::getId).collect(Collectors.toList());
					List<Criteria> surveyCriterias = new ArrayList<>();
					Query surveyQuery=new Query();
					if (questionId != null && districtFilter != null) {
						surveyCriterias.add(Criteria.where("surveyQuestionsList")
				                .elemMatch(Criteria.where("questionId").is(questionId).and("response").is(districtFilter)));
				    }

				    if (depQuestionId != null && healthFacilityFilter != null) {
				        surveyCriterias.add(Criteria.where("surveyQuestionsList")
				                .elemMatch(Criteria.where("questionId").is(depQuestionId).and("response").is(healthFacilityFilter)));
				    }
				    if (startDate != null && endDate != null) {
				    	applicantQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
				    
				    }
				    if (!surveyCriterias.isEmpty()) {
				    	surveyQuery.addCriteria(new Criteria().andOperator(surveyCriterias.toArray(new Criteria[0])));
				    }
				    
			        surveyQuery.addCriteria(Criteria.where("socialUID").regex("whatsapp_").and("communityId").is(communityId).and("isActive").is(true).and("userId").in(userIds));
			        globalCounters.put("numberOfGuestUsersAndApplicants", mongoTemplate.count(surveyQuery, SurveyAggregatedData.class));
					
				}
			}
		
	}
	@Override
	public Map<String,Map<String, Integer>> getSurveyCategoryMonthWiseChart(GlobalCountersRequest globalCountersRequest,
			UserDTO userDTO) {
		List<Long> surveyIdsList = new ArrayList<>();
		Query caseSurveyQuery = new Query(Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
	            .and("isActive").is(true)
	            .and("surveyStatus").nin("Draft"));
	    caseSurveyQuery.fields().include("createdDate").include("userId").include("surveyId");
	    List<CaseSetSurvey> allSurveys = mongoTemplate.find(caseSurveyQuery, CaseSetSurvey.class);
        
        Map<Long, String> surveyNameMapping = getSurveyList(globalCountersRequest, surveyIdsList);
        Map<String, List<Long>> categoryToSurveysMap = surveyNameMapping.entrySet().stream().filter(entry->entry.getValue()!=null).collect(Collectors.groupingBy(Map.Entry::getValue,Collectors.mapping(Map.Entry::getKey, Collectors.toList())));
       Map<String,Map<String,Integer>> monthWiseIndicators= new HashMap<String, Map<String,Integer>>();
        for (Map.Entry<String, List<Long>> entry:categoryToSurveysMap.entrySet()) {
        	String categoryName = entry.getKey();
        	List<Long> surveyIds = entry.getValue();
        	List<CaseSetSurvey> categorySurveys = allSurveys.stream()
                    .filter(survey -> surveyIds.contains(survey.getSurveyId()))
                    .collect(Collectors.toList());

            Map<String, Integer> monthlyData = monthWiseIndicator(categorySurveys);
            monthWiseIndicators.put(categoryName, monthlyData);
            
        }
		return monthWiseIndicators;
		
	}

	public Map<String, Integer> monthWiseIndicator(List<CaseSetSurvey> cases) {
		Map<String, Integer> monthlyCases = new LinkedHashMap<>();
		Set<Long> janCount = new HashSet<>();
		Set<Long> febCount = new HashSet<>();
		Set<Long> marCount = new HashSet<>();
		Set<Long> aprCount = new HashSet<>();
		Set<Long> mayCount = new HashSet<>();
		Set<Long> junCount = new HashSet<>();
		Set<Long> julCount = new HashSet<>();
		Set<Long> augCount = new HashSet<>();
		Set<Long> sepCount = new HashSet<>();
		Set<Long> octCount = new HashSet<>();
		Set<Long> novCount = new HashSet<>();
		Set<Long> decCount = new HashSet<>();
		Set<Long> yearWiseCount = new HashSet<>();
		for (CaseSetSurvey caseSet : cases) {
			yearWiseCount.add(caseSet.getUserId());
			if (caseSet.getCreatedDate().getMonth() == 0) {
				janCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 1) {
				febCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 2) {
				marCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 3) {
				aprCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 4) {
				mayCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 5) {
				junCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 6) {
				julCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 7) {
				augCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 8) {
				sepCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 9) {
				octCount.add(caseSet.getUserId());
			} else if (caseSet.getCreatedDate().getMonth() == 10) {
				novCount.add(caseSet.getUserId());
			} else {
				decCount.add(caseSet.getUserId());
			}
		}
		monthlyCases.put("Jan", janCount.size());
		monthlyCases.put("Feb", febCount.size());
		monthlyCases.put("Mar", marCount.size());
		monthlyCases.put("Apr", aprCount.size());
		monthlyCases.put("May", mayCount.size());
		monthlyCases.put("Jun", junCount.size());
		monthlyCases.put("Jul", julCount.size());
		monthlyCases.put("Aug", augCount.size());
		monthlyCases.put("Sep", sepCount.size());
		monthlyCases.put("Oct", octCount.size());
		monthlyCases.put("Nov", novCount.size());
		monthlyCases.put("Dec", decCount.size());
		return monthlyCases;
	}

	@Override
	public Map<String, Integer> getSurveyCategoryDistributionChart(GlobalCountersRequest globalCountersRequest, UserDTO userDTO) {
	    Map<String, Integer> caseSurveyCount = new LinkedHashMap<>();

	    String communityId = globalCountersRequest.getCommunityId();
	    GlobalFilter globalFilters = globalCountersRequest.getGlobalFilters();
	    Date startDate = null;
		Date endDate = null;
		if (globalFilters != null && globalFilters.getDateFilter() != null) {
			startDate = globalFilters != null && globalFilters.getDateFilter().getFrom() != null
					? globalFilters.getDateFilter().getFrom()
					: null;
			endDate = globalFilters != null && globalFilters.getDateFilter().getTo() != null
					? globalFilters.getDateFilter().getTo()
					: null;
			
		}
	    if (communityId != null) {
	    	Set<Long> userIds = new HashSet<Long>();
	    	if (globalFilters != null
    				&& communityServiceImpl.nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
    			Query userQuery = new Query();
    			communityServiceImpl.createCriteria(globalCountersRequest.getGlobalFilters().getUserRegistrationFilterData()
    					.getUserRegQuestionOptionData(), userQuery);
    			userQuery.addCriteria(Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
    					.and("isActive").is(true));
    			userQuery.fields().include("userId");
    			 userIds = mongoTemplate.find(userQuery, UserAggregatedData.class).stream()
    					.map(UserAggregatedData::getUserId).collect(Collectors.toSet());
    			
    		}
	        List<Long> surveyIdsList = new ArrayList<>();
	        Map<Long, String> surveyNameMapping = getSurveyList(globalCountersRequest, surveyIdsList);
	        Map<String, List<Long>> categoryToSurveysMap = surveyNameMapping.entrySet().stream().filter(entry->entry.getValue()!=null).collect(Collectors.groupingBy(Map.Entry::getValue,Collectors.mapping(Map.Entry::getKey, Collectors.toList())));
	        for (Map.Entry<String, List<Long>> entry:categoryToSurveysMap.entrySet()) {
	        	String categoryName = entry.getKey();
	        	List<Long> surveyIds = entry.getValue();
	            Query caseSurveyQuery = new Query(Criteria.where("communityId").is(communityId)
	                    .and("surveyId").in(surveyIds)
	                    .and("isActive").is(true));
	            if(globalFilters != null && globalFilters.getUserRegistrationFilterData() != null)
		    		caseSurveyQuery.addCriteria(Criteria.where("userId").in(userIds));
	            if(globalFilters != null && globalFilters.getDateFilter() != null)
	            	caseSurveyQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
	            Long sectionWiseUniqueCount = (long) new HashSet<>(
						mongoTemplate.findDistinct(caseSurveyQuery, "sectionRefId", "caseset_survey", Long.class)).size();
	            caseSurveyQuery.addCriteria(Criteria.where("sectionRefId").is(null));
				Long nonSectionOverAll = mongoTemplate.count(caseSurveyQuery, CaseSetSurvey.class);
	                caseSurveyCount.put(categoryName,(int) (sectionWiseUniqueCount+nonSectionOverAll));
	        }
	    }

	    return caseSurveyCount;
	}

	private Map<Long, String> getSurveyList(GlobalCountersRequest globalCountersRequest, List<Long> surveyIdsList) {
		GlobalFilter globalFilters = globalCountersRequest.getGlobalFilters();
		Map<Long, String> surveyNameMapping = new HashMap<>();
		List<String> surveyCategory=new ArrayList<String>();
		if (globalFilters != null && globalFilters.getSurveyCategory() != null) {
			 surveyCategory = globalCountersRequest.getGlobalFilters().getSurveyCategory();
		}

		Query masterSurveyQuery = new Query(
				Criteria.where("communityId").is(globalCountersRequest.getCommunityId()).and("isActive").is(true));
		if (surveyCategory != null &&!surveyCategory.isEmpty()) {
			masterSurveyQuery.addCriteria(Criteria.where("categoryName").in(surveyCategory));
		}
		if(globalCountersRequest.getCategoryName()!=null) {
			masterSurveyQuery.addCriteria(Criteria.where("categoryName").in(globalCountersRequest.getCategoryName()));
		masterSurveyQuery.fields().include("surveyId").include("name");
		List<MasterSurvey> masterSurveyList = mongoTemplate.find(masterSurveyQuery, MasterSurvey.class);
		masterSurveyList.forEach(masterSurvey -> {
			surveyNameMapping.put(masterSurvey.getSurveyId(), masterSurvey.getName());
			surveyIdsList.add(masterSurvey.getSurveyId());
		});
		}
		else {
		masterSurveyQuery.fields().include("surveyId").include("categoryName");

		List<MasterSurvey> masterSurveyList = mongoTemplate.find(masterSurveyQuery, MasterSurvey.class);

		masterSurveyList.forEach(masterSurvey -> {
			surveyNameMapping.put(masterSurvey.getSurveyId(), masterSurvey.getCategoryName());
			surveyIdsList.add(masterSurvey.getSurveyId());
		});
		}

		return surveyNameMapping;
	}
	
	@Override
	public Map<String,Map<String,Integer>> getSurveyCategoryDistributionBasedOnGenderChart(GlobalCountersRequest globalCountersRequest, UserDTO userDTO) {
		Map<String,Map<String,Integer>> caseSurveyCount = new LinkedHashMap<>();
		GlobalFilter globalFilters = globalCountersRequest.getGlobalFilters();
	    String communityId = globalCountersRequest.getCommunityId();
	    if (communityId != null) {
	    	Set<Long> initialUserIds = new HashSet<Long>();
	        List<Long> surveyIdsList = new ArrayList<>();
	        Map<Long, String> surveyNameMapping = getSurveyList(globalCountersRequest, surveyIdsList);
	        Map<String, List<Long>> categoryToSurveysMap = surveyNameMapping.entrySet().stream().filter(entry->entry.getValue()!=null).collect(Collectors.groupingBy(Map.Entry::getValue,Collectors.mapping(Map.Entry::getKey, Collectors.toList())));
	        if (globalFilters != null
    				&& communityServiceImpl.nullCheckUserRegQuestions(globalFilters.getUserRegistrationFilterData())) {
    			Query userQuery = new Query();
    			communityServiceImpl.createCriteria(globalCountersRequest.getGlobalFilters().getUserRegistrationFilterData()
    					.getUserRegQuestionOptionData(), userQuery);
    			userQuery.addCriteria(Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
    					.and("isActive").is(true));
    			userQuery.fields().include("userId");
    			initialUserIds = mongoTemplate.find(userQuery, UserAggregatedData.class).stream()
    					.map(UserAggregatedData::getUserId).collect(Collectors.toSet());
    			
    		}
	        for (Map.Entry<String, List<Long>> entry:categoryToSurveysMap.entrySet()) {
	        	Map<String, Integer> genderCounts =new LinkedHashMap<String, Integer>();
	        	String categoryName = entry.getKey();
	        	List<Long> surveyIds = entry.getValue();
	            Query caseSurveyQuery = new Query(Criteria.where("communityId").is(communityId)
	                    .and("surveyId").in(surveyIds)
	                    .and("isActive").is(true));
	    		if (globalFilters != null && globalFilters.getDateFilter() != null) {
	                Date startDate = globalFilters.getDateFilter().getFrom();
	                Date endDate = globalFilters.getDateFilter().getTo();
	                if (startDate != null && endDate != null) {
	                    caseSurveyQuery.addCriteria(Criteria.where("createdDate").gte(startDate).lte(endDate));
	                }
	            }

	            if (globalFilters != null && globalFilters.getUserRegistrationFilterData() != null) {
	                caseSurveyQuery.addCriteria(Criteria.where("userId").in(initialUserIds));
	            }

	            caseSurveyQuery.fields().include("userId");

	            Set<Long> caseSurveyUserIds = mongoTemplate.find(caseSurveyQuery, CaseSetSurvey.class).stream()
	                    .map(CaseSetSurvey::getUserId).collect(Collectors.toSet());
	           
	            if (caseSurveyUserIds.isEmpty()) {
	                caseSurveyCount.put(categoryName, genderCounts);
	                continue;
	            }
	            Aggregation aggregation = Aggregation.newAggregation(
	            	    Aggregation.match(Criteria.where("communityId").is(communityId)
	            	        .and("isActive").is(true)
	            	        .and("userId").in(caseSurveyUserIds)),

	            	    Aggregation.unwind("userRegistrationQuestionList"),

	            	    Aggregation.match(
	                            Criteria.where("userRegistrationQuestionList.questionId").is(428)
	                    ),
	            	    Aggregation.unwind("userRegistrationQuestionList.response"),
	            	    
	            	    Aggregation.match(
	                            Criteria.where("userRegistrationQuestionList.response").in("1", "2","3")
	                    ),

	            	    Aggregation.group("userRegistrationQuestionList.response")
	            	        .count().as("responseCount"),

	            	    Aggregation.project("responseCount")
	            	        .and("_id").as("response")
	            	);
	            AggregationResults<GenderCount> results = mongoTemplate.aggregate(aggregation,"userAggregatedData",GenderCount.class);
	            for (GenderCount coun : results) {
	            	genderCounts.put(coun.getResponse(),coun.getResponseCount());				    
				}
	            if (genderCounts.isEmpty()) {
	                genderCounts.put("1", 0);
	                genderCounts.put("2", 0);
	                genderCounts.put("3", 0);
	            }
	            caseSurveyCount.put(categoryName, genderCounts);  
	        }
	        
	    }
	    return caseSurveyCount;
	}

	@Override
	public Map<Long, String> getSurveyDetailsBasedOnCategory(GlobalCountersRequest globalCountersRequest, UserDTO userDTO) {
	    if (globalCountersRequest.getCommunityId() != null && globalCountersRequest.getCategoryName() != null) {
	        return masterSurveyRepository.findByCommunityIdAndIsActiveTrueAndCategoryName(
	                globalCountersRequest.getCommunityId(),
	                globalCountersRequest.getCategoryName()
	            ).stream()
	            .collect(Collectors.toMap(
	                masterSurvey -> masterSurvey.getSurveyId(),
	                masterSurvey -> masterSurvey.getName() 
	            ));
	    }else {
	    	return masterSurveyRepository.findByCommunityIdAndIsActiveTrue(globalCountersRequest.getCommunityId()).stream()
		            .collect(Collectors.toMap(
			                masterSurvey -> masterSurvey.getSurveyId(),
			                masterSurvey -> masterSurvey.getDescription()!=null?masterSurvey.getDescription():masterSurvey.getName() 
			            ));
	    	
	    }
	}

//	@Override
//	public Map<String, Long> getUsersCounters(GlobalCountersRequest globalCountersRequest, UserDTO userDTO) {
//		
//		Map<String, Long> globalCounters = new HashMap<>();
//		if (globalCountersRequest.getCommunityId() == null) {
//			return globalCounters;
//		}
//
//		String communityId = globalCountersRequest.getCommunityId();
//		String districtValue = globalCountersRequest.getGlobalFilters() != null &&
//				globalCountersRequest.getGlobalFilters().getDistrictValue() != null
//	            ? globalCountersRequest.getGlobalFilters().getDistrictValue()
//	            : null;
//	    
//		String facilityValue = globalCountersRequest.getGlobalFilters() != null
//				&& globalCountersRequest.getGlobalFilters().getHealthFacilityValue() != null
//						? globalCountersRequest.getGlobalFilters().getHealthFacilityValue()
//						: null;
//
//		List<Long> userIds = new LinkedList<>();
//		boolean applyFilter = false;
//		Query userQuery = new Query(Criteria.where("communityId").is(communityId).and("isActive").is(true).and("communicationDetails.channel").in("whatsapp"));
//		if (facilityValue != null) {
//		    Criteria facilityCriteria = Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
//		            .and("socialUID").regex("^whatsapp_")
//		            .and("isActive").is(true)
//		            .and("surveyFacility").is(facilityValue);
//
//		    userIds.addAll(mongoTemplate.find(new Query(facilityCriteria), User.class)
//		            .stream().map(User::getId)
//		            .collect(Collectors.toList()));
//		    userQuery.addCriteria(Criteria.where("_id").in(userIds));
//		    applyFilter = true;
//
//		} else if (districtValue != null) {
//		    Criteria districtCriteria = Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
//		            .and("socialUID").regex("^whatsapp_")
//		            .and("isActive").is(true)
//		            .and("surveyDistrict").regex(districtValue);
//
//		    userIds.addAll(mongoTemplate.find(new Query(districtCriteria), User.class)
//		            .stream().map(User::getId)
//		            .collect(Collectors.toList()));
//		    userQuery.addCriteria(Criteria.where("_id").in(userIds));
//		    applyFilter = true;
//		}
//		globalCounters.put("numberOfGuestUsersAndApplicants", mongoTemplate.count(userQuery, User.class));
//		globalCounters.put("TotalNumberOfSurveys",countTotalNumberOfSurveyNotSubmitted(globalCountersRequest,false,applyFilter, userIds ) );
//		handleUserOnboardedLastMonth(globalCounters, globalCountersRequest,applyFilter, userIds );
//		getdashboardSurveyData(globalCounters, globalCountersRequest,applyFilter, userIds);
//		
//
//		return globalCounters;
//	}
	
	
	@Override
	public Map<String, Long> getUsersCounters(GlobalCountersRequest req, UserDTO userDTO) {
	    Map<String, Long> out = new HashMap<>();
	    if (req.getCommunityId() == null) return out;

	    // same facility/district semantics you used before
	    List<Long> filteredUserIds = resolveFilteredUserIds(req);
	    boolean applyFilter = !filteredUserIds.isEmpty();

	    long numberOfGuestUsersAndApplicants = countWhatsappUsers(req, applyFilter, filteredUserIds);

	    long nonResponsive = countNonResponsiveUsers(req, applyFilter, filteredUserIds);
	    long noSurveyUsers = countUsersWithoutAnySurvey(req.getCommunityId());
	    long totalNumberOfSurveys = nonResponsive + noSurveyUsers;

	    out.put("numberOfGuestUsersAndApplicants", numberOfGuestUsersAndApplicants);
	    out.put("TotalNumberOfSurveys", totalNumberOfSurveys);

	    // keep your existing logic for the other two counters (so output matches previous API)
	    handleUserOnboardedLastMonth(out, req, applyFilter, filteredUserIds);
	    getdashboardSurveyData(out, req, applyFilter, filteredUserIds);

	    return out;
	}
	
	private List<Long> resolveFilteredUserIds(GlobalCountersRequest req) {
	    GlobalFilter gf = req.getGlobalFilters();
	    String facilityValue = (gf != null) ? gf.getHealthFacilityValue() : null;
	    String districtValue = (gf != null) ? gf.getDistrictValue() : null;

	    if (facilityValue == null && districtValue == null) return Collections.emptyList();

	    Criteria c = Criteria.where("communityId").is(req.getCommunityId())
	            .and("isActive").is(true)
	            .and("socialUID").regex("^whatsapp_");
	    if (facilityValue != null) c.and("surveyFacility").is(facilityValue);
	    if (districtValue != null) c.and("surveyDistrict").regex(districtValue);

	    Query q = new Query(c);
	    q.fields().include("_id"); // ⚡ only fetch ids
	    return mongoTemplate.find(q, User.class)
	            .stream().map(User::getId).collect(Collectors.toList());
	}

	
	private long countNonResponsiveUsers(GlobalCountersRequest req, boolean applyFilter, List<Long> userIds) {
	    List<Criteria> cs = new ArrayList<>();
	    cs.add(Criteria.where("communityId").is(req.getCommunityId()));
	    cs.add(Criteria.where("isActive").is(true));
	    cs.add(Criteria.where("surveyStatus").ne("Draft"));

	    GlobalFilter gf = req.getGlobalFilters();
	    if (gf != null && gf.getDateFilter() != null
	            && gf.getDateFilter().getFrom() != null && gf.getDateFilter().getTo() != null) {
	        cs.add(Criteria.where("createdDate").gte(gf.getDateFilter().getFrom())
	                .lte(gf.getDateFilter().getTo()));
	    }
	    if (applyFilter && userIds != null && !userIds.isEmpty()) {
	        cs.add(Criteria.where("userId").in(userIds));
	    }

	    Criteria matchCriteria = new Criteria().andOperator(cs.toArray(new Criteria[0]));
	    MatchOperation match = Aggregation.match(matchCriteria);

	    // has2118Answered = size(filter(surveyQuestionsList, qid=2118 && response not in ["", null"])) > 0
	    AggregationOperation projectHas2118 = ctx -> new org.bson.Document("$project",
	        new org.bson.Document("userId", 1)
	            .append("has2118Answered",
	                new org.bson.Document("$gt", Arrays.asList(
	                    new org.bson.Document("$size",
	                        new org.bson.Document("$filter", new org.bson.Document("input", "$surveyQuestionsList")
	                            .append("as", "q")
	                            .append("cond", new org.bson.Document("$and", Arrays.asList(
	                                new org.bson.Document("$eq", Arrays.asList("$$q.questionId", 2118)),
	                                new org.bson.Document("$not", Arrays.asList(
	                                    new org.bson.Document("$in", Arrays.asList("$$q.response", Arrays.asList("", null)))
	                                ))
	                            )))
	                        )
	                    ),
	                    0
	                ))
	            )
	    );

	    GroupOperation groupByUser = Aggregation.group("userId")
	        .max("has2118Answered").as("answered");

	    MatchOperation notAnswered = Aggregation.match(Criteria.where("answered").is(false));
	    CountOperation count = Aggregation.count().as("c");

	    Aggregation agg = Aggregation.newAggregation(match, projectHas2118, groupByUser, notAnswered, count)
	                                 .withOptions(Aggregation.newAggregationOptions().allowDiskUse(true).build());

	    org.springframework.data.mongodb.core.aggregation.AggregationResults<org.bson.Document> res =
	        mongoTemplate.aggregate(agg, "surveyAggregatedData", org.bson.Document.class);

	    org.bson.Document doc = res.getUniqueMappedResult();
	    return (doc != null && doc.get("c") instanceof Number) ? ((Number) doc.get("c")).longValue() : 0L;
	}


	private long countWhatsappUsers(GlobalCountersRequest req, boolean applyFilter, List<Long> userIds) {
	    Criteria c = Criteria.where("communityId").is(req.getCommunityId())
	            .and("isActive").is(true)
	            .and("communicationDetails.channel").is("whatsapp");

	    if (applyFilter && userIds != null && !userIds.isEmpty()) {
	        c = c.and("_id").in(userIds);
	    }

	    return mongoTemplate.count(new Query(c), User.class);
	}

	private long countUsersWithoutAnySurvey(String communityId) {
	    MatchOperation matchUsers = Aggregation.match(
	        Criteria.where("communityId").is(communityId)
	            .and("isActive").is(true)
	            .and("roleType").in("Applicant", "GuestUser")
	            .and("socialUID").regex("^whatsapp_")
	    );

	    LookupOperation lookup = LookupOperation.newLookup()
	        .from("caseset_survey")
	        .localField("_id")
	        .foreignField("userId")
	        .as("userSurvey");

	    // keep only users where userSurvey is empty
	    AggregationOperation matchNoSurvey = ctx -> new org.bson.Document("$match",
	        new org.bson.Document("$expr",
	            new org.bson.Document("$eq", Arrays.asList(
	                new org.bson.Document("$size", "$userSurvey"), 0
	            ))
	        )
	    );

	    CountOperation count = Aggregation.count().as("c");

	    Aggregation agg = Aggregation.newAggregation(matchUsers, lookup, matchNoSurvey, count)
	                                 .withOptions(Aggregation.newAggregationOptions().allowDiskUse(true).build());

	    org.springframework.data.mongodb.core.aggregation.AggregationResults<org.bson.Document> res =
	        mongoTemplate.aggregate(agg, "user", org.bson.Document.class);

	    org.bson.Document doc = res.getUniqueMappedResult();
	    return (doc != null && doc.get("c") instanceof Number) ? ((Number) doc.get("c")).longValue() : 0L;
	}

	
	private long countTotalNumberOfSurveyNotSubmitted(GlobalCountersRequest globalCountersRequest,boolean responsive, boolean applyFilter, List<Long> userIds) {
		  GlobalFilter globalFilters = globalCountersRequest.getGlobalFilters();
		    Date startDate = null;
		    Date endDate = null;

		    if (globalFilters != null && globalFilters.getDateFilter() != null) {
		        startDate = globalFilters.getDateFilter().getFrom();
		        endDate = globalFilters.getDateFilter().getTo();
		    }

		    // Base criteria for $match
		    List<Criteria> criteriaList = new ArrayList<>();
		    criteriaList.add(Criteria.where("communityId").is(globalCountersRequest.getCommunityId()));
		    criteriaList.add(Criteria.where("isActive").is(true));
		    criteriaList.add(Criteria.where("surveyStatus").ne("Draft"));

		    if (startDate != null && endDate != null) {
		        criteriaList.add(Criteria.where("createdDate").gte(startDate).lte(endDate));
		    }
		    
		    if(applyFilter)
		    {
		    	criteriaList.add(Criteria.where("userId").in(userIds));
		    }
		    

		    //new Logic

		    long count = getNonResponsiveAndResponsive(criteriaList,responsive);
		    if(responsive)
		    	return count;
		    else
		    	return count + getSurveyUserCountByCommunity(globalCountersRequest.getCommunityId());
		    
	}
	
	
	
	private long getNonResponsiveAndResponsive(List<Criteria> criteriaList,boolean responsive) {
		Criteria matchCriteria = new Criteria().andOperator(criteriaList.toArray(new Criteria[0]));

		MatchOperation matchStage = Aggregation.match(matchCriteria);

		GroupOperation groupStage = Aggregation.group("userId")
		    .addToSet("surveyId").as("surveysFilled")
		    .push(new Document("surveyId", "$surveyId")
		            .append("surveyQuestionsList", "$surveyQuestionsList"))
		    .as("questionResponses");
		
		MatchOperation matchCondition;

		if (responsive) {
		    // ✅ responsive = true → must have 2118 and response != null / ""
		    matchCondition = Aggregation.match(
		        Criteria.where("questionResponses.surveyQuestionsList")
		            .elemMatch(
		                Criteria.where("questionId").is(2118)
		                    .and("response").nin("", null)
		            )
		    );
		} else {
		    // ✅ responsive = false → exclude docs where 2118 has response != null / ""
		    matchCondition = Aggregation.match(
		        new Criteria().norOperator(
		            Criteria.where("questionResponses.surveyQuestionsList")
		                .elemMatch(
		                    Criteria.where("questionId").is(2118)
		                        .and("response").nin("", null)
		                )
		        )
		    );
		}

		CountOperation countStage = Aggregation.count().as("TotalNumberOfSurveys");

		Aggregation aggregation = Aggregation.newAggregation(
		    matchStage,
		    groupStage,
		    matchCondition,  // <-- this is fine now
		    countStage
		);


		AggregationResults<Document> results = mongoTemplate.aggregate(
		    aggregation,
		    "surveyAggregatedData",  // your collection name
		    Document.class
		);

		Document result = results.getUniqueMappedResult();
		long count = result != null && result.containsKey("TotalNumberOfSurveys")
		    ? ((Integer) result.get("TotalNumberOfSurveys")).longValue() 
		    : 0L;
		return count;
	}
	
	public void getdashboardSurveyData(Map<String, Long> globalCounters,
			GlobalCountersRequest globalCountersRequest, boolean applyFilter, List<Long> userIds) {
	    String communityId = globalCountersRequest.getCommunityId();
	    int[] surveyIds = {242, 243};

	    for (int surveyId : surveyIds) {
	        Query userQuery = new Query(Criteria.where("communityId").is(communityId)
	                .and("isActive").is(true)
	                .and("surveyId").is(surveyId));
	        if(applyFilter)
	        {
	        	userQuery.addCriteria(Criteria.where("userId").in(userIds));
	        }

	        long count = mongoTemplate.count(userQuery, SurveyAggregatedData.class);

	        String key;
	        if (surveyId == 242) {
	            key = "patient_seven_day";
	        } else if (surveyId == 243) {
	            key = "patient_fourteen_day";
	        } else {
	            key = "Survey ID " + surveyId; // fallback for future IDs
	        }

	        globalCounters.put(key, count);
	        System.out.println(key + ": " + count);
	    }
    }
			
		
	

		
	
	
	private void handleUserOnboardedLastMonth(Map<String, Long> globalCounters,
			GlobalCountersRequest globalCountersRequest, boolean applyFilter, List<Long> userIds){
		String communityId = globalCountersRequest.getCommunityId();

		 LocalDate now = LocalDate.now();
	        
	        YearMonth currentMonth = YearMonth.from(now);
	        LocalDate startOfMonthDate;
	        LocalDate endOfMonthDate;
	        
	        if (currentMonth.getMonthValue() == 2) {
	            startOfMonthDate = LocalDate.of(now.getYear(), 1, 1);  
	            endOfMonthDate = LocalDate.of(now.getYear(), 1, 31);  
	        } else {
	            startOfMonthDate = currentMonth.atDay(1); 
	            endOfMonthDate = currentMonth.atEndOfMonth();  
	        }
	        
	        Date startOfMonth = Date.from(startOfMonthDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	        Date endOfMonth = Date.from(endOfMonthDate.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant());
	        startOfMonthDate = startOfMonthDate.plusDays(1);

		Query userQuery = new Query(Criteria.where("communityId").is(communityId).and("isActive").is(true)
				.and("createdDate").gte(startOfMonth).lte(endOfMonth).and("communicationDetails.channel").in("whatsapp"));

		if(applyFilter)
		{
			userQuery.addCriteria(Criteria.where("_id").in(userIds));
		}
		 long count = mongoTemplate.count(userQuery, User.class);
		globalCounters.put("userOnboardedLastMonth",count);
		
	}	
	
	@Override
	public Map<String, Integer> getMonthWiseOnboardedUsersCount(GetMonthWiseUsersCountRequest request) {
	    if (request.getCommunityId() != null) {

	        ZoneId zoneId = ZoneId.of("UTC");

	        // End date = now
	        Date endDate = Date.from(ZonedDateTime.now(zoneId).toInstant());

	        // Start date = start of month, 11 months back (total 12 months)
	        Date startDate = Date.from(
	                LocalDate.now(zoneId)
	                        .minusMonths(11)
	                        .withDayOfMonth(1)
	                        .atStartOfDay(zoneId)
	                        .toInstant()
	        );

	        Query query = new Query(
	                Criteria.where("communityId").is(request.getCommunityId())
	                        .and("createdDate").gte(startDate).lte(endDate)
	                        .and("communicationDetails.channel").is("whatsapp")
	                        .and("isActive").is(true)
	        );
	        query.fields().include("createdDate");

	        List<User> userList = mongoTemplate.find(query, User.class);

	        Map<String, Integer> responseMap = new LinkedHashMap<>();
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM-yyyy", Locale.ENGLISH);

	        // Initialize last 12 months in order (e.g. Feb-2025 ... Jan-2026)
	        LocalDate cursor = startDate.toInstant()
	                                    .atZone(zoneId)
	                                    .toLocalDate()
	                                    .withDayOfMonth(1);

	        for (int i = 0; i < 12; i++) {
	            String key = cursor.format(formatter);
	            responseMap.put(key, 0);
	            cursor = cursor.plusMonths(1);
	        }

	        for (User user : userList) {
	            LocalDate createdDate = user.getCreatedDate()
	                                        .toInstant()
	                                        .atZone(zoneId)
	                                        .toLocalDate();

	            String key = createdDate.withDayOfMonth(1).format(formatter);
	            responseMap.merge(key, 1, Integer::sum);
	        }

	        return responseMap;
	    }

	    throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
	}



	
	@Override
	public List<DistrictSurveyResponse> getSurveyCountDistrictWiseForMap(DistrictSurveyRequest districtSurveyRequest) {
	    Query questionQuery = new Query();
	    questionQuery.addCriteria(Criteria.where("commonIdentifier").is("District")
	            .and("communityId").is(districtSurveyRequest.getCommunityId()));

	    SurveySectionQuestions questionData = mongoTemplate.findOne(questionQuery, SurveySectionQuestions.class);
	    if (questionData == null) {
	        throw new RuntimeException("Survey question not found for communityId: " + districtSurveyRequest.getCommunityId());
	    }
	    Long questionId = questionData.getSurveySectionQuestionId();
	    
	    final Date startDate = (districtSurveyRequest.getGlobalFilters() != null && districtSurveyRequest.getGlobalFilters().getDateFilter() != null)
	            ? districtSurveyRequest.getGlobalFilters().getDateFilter().getFrom()
	            : null;

	    final Date endDate = (districtSurveyRequest.getGlobalFilters() != null && districtSurveyRequest.getGlobalFilters().getDateFilter() != null)
	            ? districtSurveyRequest.getGlobalFilters().getDateFilter().getTo()
	            : null;

	    String selectedDistrict = districtSurveyRequest.getGlobalFilters() != null &&
	    		districtSurveyRequest.getGlobalFilters().getDistrictFilter() != null
	            ? districtSurveyRequest.getGlobalFilters().getDistrictFilter()
	            : null;
	    
		String selectedFacility = districtSurveyRequest.getGlobalFilters() != null
				&& districtSurveyRequest.getGlobalFilters().getHealthFacilityFilter() != null
						? districtSurveyRequest.getGlobalFilters().getHealthFacilityFilter()
						: null;

//	    Query surveyQuery = new Query();
//	    surveyQuery.addCriteria(Criteria.where("questionResponse._id").is(questionId))
//	    .addCriteria(Criteria.where("isActive").is(true));
	    
	    Criteria criteria = Criteria.where("communityId").is(districtSurveyRequest.getCommunityId())
                .and("socialUID").regex("^whatsapp_")
                .and("isActive").is(true)
                .and("questionResponse._id").is(questionId);
	    if(selectedFacility!= null)
    	{

            Criteria surveyQuestionCriteria = Criteria.where("surveyQuestionsList").elemMatch(
                Criteria.where("questionId").in(districtSurveyRequest.getGlobalFilters().getDepQuestionId())
                        .and("response").is(selectedFacility)
            );
            criteria.andOperator(surveyQuestionCriteria);
        	
    	}
    	else if (selectedDistrict != null) {
        Criteria surveyQuestionCriteria = Criteria.where("surveyQuestionsList").elemMatch(
            Criteria.where("questionId").in(districtSurveyRequest.getGlobalFilters().getQuestionId())
                    .and("response").is(selectedDistrict)
        );
        criteria.andOperator(surveyQuestionCriteria);
    	}
	    if (startDate != null && endDate != null) {
            criteria.and("caseRaisedDate").gte(startDate).lte(endDate);
        }
	    Query surveyQuery = new Query(criteria);
	    List<CaseSetSurvey> surveys = mongoTemplate.find(surveyQuery, CaseSetSurvey.class);

	     Map<String, Long> optionCounts = (Map<String, Long>) surveys.stream()
		    	    .flatMap(survey -> survey.getQuestionResponse().stream()) 
		    	    .filter(response -> response.getId().equals(questionId))
		    	    .flatMap(response -> response.getResponse().getValue().stream() 
		    	        .map(option -> response.getOptionMap().get(option))) 
		    	    .filter(Objects::nonNull) 
		    	    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

	    Query translationQuery = new Query();
	    translationQuery.addCriteria(Criteria.where("communityId").is(districtSurveyRequest.getCommunityId())
	            .and("labelType").is("Dashboard"));
	    
	    Translations translationData = mongoTemplate.findOne(translationQuery, Translations.class);
	    
	    Map<String, List<Double>> coordinatesMap = new HashMap<>();
	    if (translationData != null && translationData.getLabel() != null) {
	        Map<String, String> labels = translationData.getLabel();
	        
	        Map<String, String> cleanedLabels = new HashMap<>();
	        for (Map.Entry<String, String> entry : labels.entrySet()) {
	            String cleanKey = entry.getKey().replaceAll("_$", ""); 
	            cleanedLabels.put(cleanKey, entry.getValue());
	        }

	        for (String district : optionCounts.keySet()) {
	            if (cleanedLabels.containsKey(district)) {
	                String[] latLong = cleanedLabels.get(district).split(",");
	                if (latLong.length == 2) {
	                    coordinatesMap.put(district, Arrays.asList(Double.parseDouble(latLong[0]), Double.parseDouble(latLong[1])));
	                }
	            }
	        }
	    }

	    List<DistrictSurveyResponse> responseList = new ArrayList<>();
	    for (Map.Entry<String, Long> entry : optionCounts.entrySet()) {
	        List<Double> coordinates = coordinatesMap.getOrDefault(entry.getKey(), Arrays.asList(0.0, 0.0));
	        responseList.add(new DistrictSurveyResponse(entry.getKey(), entry.getValue(), coordinates));
	    }

	    return responseList;
	}


	
	@Override
	public Map<String, Long> getSurveyResponseCountsForDiagnosedUsers(DistrictSurveyRequest districtSurveyRequest) {
//		
//		final Date startDate = (districtSurveyRequest.getGlobalFilters() != null && districtSurveyRequest.getGlobalFilters().getDateFilter() != null)
//	            ? districtSurveyRequest.getGlobalFilters().getDateFilter().getFrom()
//	            : null;
//
//	    final Date endDate = (districtSurveyRequest.getGlobalFilters() != null && districtSurveyRequest.getGlobalFilters().getDateFilter() != null)
//	            ? districtSurveyRequest.getGlobalFilters().getDateFilter().getTo()
//	            : null;
//	    Query query = new Query();
//	    query.addCriteria(Criteria.where("communityId").is(districtSurveyRequest.getCommunityId()).and("isActive").is(true));
//	    if (startDate != null && endDate != null) {
//	    	query.addCriteria(Criteria.where("caseRaisedDate").gte(startDate).lte(endDate));
//        }
//	    List<Criteria> surveyCriteria = new ArrayList<>();
//	    if(districtSurveyRequest.getGlobalFilters()!=null) {
//	    	Long questionId = districtSurveyRequest.getGlobalFilters().getQuestionId();
//			String districtFilter = districtSurveyRequest.getGlobalFilters().getDistrictFilter();
//			Long depQuestionId = districtSurveyRequest.getGlobalFilters().getDepQuestionId();
//			String healthFacilityFilter = districtSurveyRequest.getGlobalFilters().getHealthFacilityFilter();
//	    if (questionId != null && districtFilter != null) {
//	        surveyCriteria.add(Criteria.where("surveyQuestionsList")
//	                .elemMatch(Criteria.where("questionId").is(questionId).and("response").is(districtFilter)));
//	    }
//
//	    if (depQuestionId != null && healthFacilityFilter != null) {
//	        surveyCriteria.add(Criteria.where("surveyQuestionsList")
//	                .elemMatch(Criteria.where("questionId").is(depQuestionId).and("response").is(healthFacilityFilter)));
//	    }
//	    }
//
//	    if (!surveyCriteria.isEmpty()) {
//	        query.addCriteria(new Criteria().andOperator(surveyCriteria.toArray(new Criteria[0])));
//	    }
//	    System.out.println(query);
//	    List<SurveyAggregatedData> surveys = mongoTemplate.find(query, SurveyAggregatedData.class);
//
//	    Map<Long, Long> userSurveyCounts = surveys.stream()
//	            .collect(Collectors.groupingBy(SurveyAggregatedData::getUserId, Collectors.counting()));
//
//	    long responsiveUsers = userSurveyCounts.values().stream().filter(count -> count > 1).count();
	    GlobalCountersRequest globalCountersRequest = new GlobalCountersRequest(districtSurveyRequest.getCommunityId(),districtSurveyRequest.getGlobalFilters(),null);
	   
		String districtValue = globalCountersRequest.getGlobalFilters() != null &&
				globalCountersRequest.getGlobalFilters().getDistrictValue() != null
	            ? globalCountersRequest.getGlobalFilters().getDistrictValue()
	            : null;
	    
		String facilityValue = globalCountersRequest.getGlobalFilters() != null
				&& globalCountersRequest.getGlobalFilters().getHealthFacilityValue() != null
						? globalCountersRequest.getGlobalFilters().getHealthFacilityValue()
						: null;

		List<Long> userIds = new LinkedList<>();
		boolean applyFilter = false;
		
		if (facilityValue != null) {
		    Criteria facilityCriteria = Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
		            .and("socialUID").regex("^whatsapp_")
		            .and("isActive").is(true)
		            .and("surveyFacility").is(facilityValue);

		    userIds.addAll(mongoTemplate.find(new Query(facilityCriteria), User.class)
		            .stream().map(User::getId)
		            .collect(Collectors.toList()));
		    applyFilter = true;

		} else if (districtValue != null) {
		    Criteria districtCriteria = Criteria.where("communityId").is(globalCountersRequest.getCommunityId())
		            .and("socialUID").regex("^whatsapp_")
		            .and("isActive").is(true)
		            .and("surveyDistrict").regex(districtValue);

		    userIds.addAll(mongoTemplate.find(new Query(districtCriteria), User.class)
		            .stream().map(User::getId)
		            .collect(Collectors.toList()));
		    applyFilter = true;
		}
//test
	    Map<String, Long> responseCounts = new HashMap<>();
	    responseCounts.put("Responsive Users", countTotalNumberOfSurveyNotSubmitted(globalCountersRequest,true,applyFilter,userIds));
	    responseCounts.put("Unresponsive Users", countTotalNumberOfSurveyNotSubmitted(globalCountersRequest,false,applyFilter,userIds));

	    return responseCounts;
	}
	
	@Override
	public Map<String, Map<String, Integer>> surveyDependentCountForOpenDashboard(SurveyRequest surveyRequest, UserDTO userDTO) {
	    Map<String, Map<String, Integer>> caseSurveyCount = new ConcurrentHashMap<>();

	    // Extract filter values
	    GlobalFilter globalFilters = surveyRequest.getGlobalFilters();
	    Long questionId = globalFilters != null ? globalFilters.getDepQuestionId() : null;
	    Long filterQuestionParent = globalFilters != null ? globalFilters.getQuestionId() : null;
	    String filterOptionParent = globalFilters != null ? globalFilters.getDistrictFilter() : null;
	    String healthFacilityFilter = globalFilters != null ? globalFilters.getHealthFacilityFilter() : null;
	    String communityId = surveyRequest.getCommunityId();
	    Long languageId = surveyRequest.getLanguageId() != null ? surveyRequest.getLanguageId() : 1L;

	    Date startDate = (globalFilters != null && globalFilters.getDateFilter() != null) 
	            ? globalFilters.getDateFilter().getFrom() 
	            : null;
	    Date endDate = (globalFilters != null && globalFilters.getDateFilter() != null) 
	            ? globalFilters.getDateFilter().getTo() 
	            : null;

	    Query questionQuery = new Query(Criteria.where("communityId").is(communityId));
	    if (questionId != null) {
	        questionQuery.addCriteria(Criteria.where("_id").is(questionId));
	    }
	    if(filterQuestionParent!=null && filterOptionParent!=null)
	    {
	    	 questionQuery.addCriteria(Criteria.where("questionId").is(filterQuestionParent).and("selectedOption").in(filterOptionParent));
	    }
	    
	    List<SurveyDependentQuestions> surveyDependentQuestions = mongoTemplate.find(questionQuery, SurveyDependentQuestions.class);

	    Map<String, List<Long>> surveyQuestionIdMap = surveyDependentQuestions.stream()
	        .filter(q -> q.getCommonIdentifier() != null && q.getId() != null && languageId.equals(q.getLanguageId()))
	        .collect(Collectors.groupingBy(
	            SurveyDependentQuestions::getCommonIdentifier,
	            LinkedHashMap::new,
	            Collectors.mapping(SurveyDependentQuestions::getId, Collectors.toList())
	        ));

	    surveyQuestionIdMap.forEach((commonIdentifier, questionIds) -> {
	        List<SurveyDependentQuestions> filteredQuestions = surveyDependentQuestions.stream()
	            .filter(q -> commonIdentifier.equals(q.getCommonIdentifier()) && questionIds.contains(q.getId()))
	            .collect(Collectors.toList());

	        filteredQuestions.forEach(question -> {
	            if (healthFacilityFilter != null) {
	                List<Criteria> criteriaList = new ArrayList<>();

	                criteriaList.add(Criteria.where("communityId").is(communityId));
	                criteriaList.add(Criteria.where("socialUID").regex("^whatsapp_"));

	                criteriaList.add(Criteria.where("surveyQuestionsList")
	                        .elemMatch(Criteria.where("questionId").is(questionId).and("response").is(healthFacilityFilter)));

	                if (startDate != null && endDate != null) {
	                    criteriaList.add(Criteria.where("caseRaisedDate").gte(startDate).lte(endDate));
	                }

	                Criteria criteria = new Criteria().andOperator(criteriaList.toArray(new Criteria[0]));
	                
	                long count = mongoTemplate.count(new Query(criteria), "surveyAggregatedData");

	                caseSurveyCount
	                        .computeIfAbsent(commonIdentifier, k -> new ConcurrentHashMap<>())
	                        .merge(healthFacilityFilter, (int) count, Integer::sum);
	            } else {
	                question.getOptionMap().forEach((optionKey, optionValue) -> {
	                    List<Criteria> criteriaList = new ArrayList<>();

	                    criteriaList.add(Criteria.where("communityId").is(communityId));
	                    criteriaList.add(Criteria.where("socialUID").regex("^whatsapp_"));

	                    criteriaList.add(Criteria.where("surveyQuestionsList")
	                            .elemMatch(Criteria.where("questionId").in(questionIds).and("response").is(optionKey)));

	                    if (startDate != null && endDate != null) {
	                        criteriaList.add(Criteria.where("caseRaisedDate").gte(startDate).lte(endDate));
	                    }

	                    Criteria criteria = new Criteria().andOperator(criteriaList.toArray(new Criteria[0]));
	                    long count = mongoTemplate.count(new Query(criteria), "surveyAggregatedData");

	                    caseSurveyCount
	                            .computeIfAbsent(commonIdentifier, k -> new ConcurrentHashMap<>())
	                            .merge(optionValue, (int) count, Integer::sum);
	                });
	            }
	        });
	    });

	    return caseSurveyCount;
	}


	@Override
	public List<CasesOptionResponseDetails> surveyCountForOpenDashboard(SurveyRequest surveyRequest, UserDTO userDTO) {
	    List<CasesOptionResponseDetails> cases = new ArrayList<>();

	    List<String> commonIdentifierList = Arrays.asList("District", "Diagnosed", "Medical complaint",
	            "Symtoms 7days", "Symtoms 14days");

	    Long languageId = surveyRequest.getLanguageId() != null ? surveyRequest.getLanguageId() : 1L;

	    Query query = new Query(Criteria.where("communityId").is(surveyRequest.getCommunityId())
	            .and("commonIdentifier").in(commonIdentifierList)
	            .and("surveyId").in(surveyRequest.getSurveyId())
	            .and("isActive").is(true).and("languageId").is(languageId));
	    

	    List<SurveySectionQuestions> surveyQuestionList = mongoTemplate.find(query, SurveySectionQuestions.class);

	    Map<String, Long> commonIdentifierQueMap = surveyQuestionList.stream()
	            .collect(Collectors.toMap(
	                    SurveySectionQuestions::getCommonIdentifier,
	                    SurveySectionQuestions::getSurveySectionQuestionId,
	                    (existing, replacement) -> existing,
	                    LinkedHashMap::new
	            ));

	    final Date startDate = (surveyRequest.getGlobalFilters() != null && surveyRequest.getGlobalFilters().getDateFilter() != null)
	            ? surveyRequest.getGlobalFilters().getDateFilter().getFrom()
	            : null;

	    final Date endDate = (surveyRequest.getGlobalFilters() != null && surveyRequest.getGlobalFilters().getDateFilter() != null)
	            ? surveyRequest.getGlobalFilters().getDateFilter().getTo()
	            : null;

	    String selectedDistrict = surveyRequest.getGlobalFilters() != null &&
	                              surveyRequest.getGlobalFilters().getDistrictFilter() != null
	            ? surveyRequest.getGlobalFilters().getDistrictFilter()
	            : null;
	    
		String selectedFacility = surveyRequest.getGlobalFilters() != null
				&& surveyRequest.getGlobalFilters().getHealthFacilityFilter() != null
						? surveyRequest.getGlobalFilters().getHealthFacilityFilter()
						: null;
		
		
		String districtValue = surveyRequest.getGlobalFilters() != null
				&& surveyRequest.getGlobalFilters().getDistrictValue() != null
						? surveyRequest.getGlobalFilters().getDistrictValue()
						: null;

		String facilityValue = surveyRequest.getGlobalFilters() != null
				&& surveyRequest.getGlobalFilters().getHealthFacilityValue() != null
						? surveyRequest.getGlobalFilters().getHealthFacilityValue()
						: null;
		
		List<Long> userIds = new LinkedList<>();
		if (facilityValue != null) {
		    Criteria facilityCriteria = Criteria.where("communityId").is(surveyRequest.getCommunityId())
		            .and("socialUID").regex("^whatsapp_")
		            .and("isActive").is(true)
		            .and("surveyFacility").is(facilityValue);

		    userIds.addAll(mongoTemplate.find(new Query(facilityCriteria), User.class)
		            .stream().map(User::getId)
		            .collect(Collectors.toList()));

		} else if (districtValue != null) {
		    Criteria districtCriteria = Criteria.where("communityId").is(surveyRequest.getCommunityId())
		            .and("socialUID").regex("^whatsapp_")
		            .and("isActive").is(true)
		            .and("surveyDistrict").regex(districtValue);

		    userIds.addAll(mongoTemplate.find(new Query(districtCriteria), User.class)
		            .stream().map(User::getId)
		            .collect(Collectors.toList()));
		}

	    commonIdentifierQueMap.forEach((commonIdentifier, questionId) -> {
	        Map<String, Long> optionCounts = new LinkedHashMap<>();

	        SurveySectionQuestions question = surveyQuestionList.stream()
	                .filter(q -> q.getSurveySectionQuestionId().equals(questionId))
	                .findFirst()
	                .orElse(null);

	        if (question != null && question.getOptionMap() != null) {
	            question.getOptionMap().forEach((optionKey, optionValue) -> {
	            	Criteria criteria = Criteria.where("communityId").is(surveyRequest.getCommunityId())
	                        .and("socialUID").regex("^whatsapp_")
	                        .and("isActive").is(true)
	                        .and("surveyQuestionsList").elemMatch(
	                                Criteria.where("questionId").is(questionId)
	                                        .and("response").is(optionKey));
	            	if(selectedFacility!= null)
	            	{

//		                Criteria surveyQuestionCriteria = Criteria.where("surveyQuestionsList").elemMatch(
//		                    Criteria.where("questionId").in(surveyRequest.getGlobalFilters().getDepQuestionId())
//		                            .and("response").is(selectedFacility)
//		                );
	            		 Criteria surveyQuestionCriteria = Criteria.where("userId").in(userIds);
		                criteria.andOperator(surveyQuestionCriteria);
		            	
	            	}
	            	else if (selectedDistrict != null) {
//	                Criteria surveyQuestionCriteria = Criteria.where("surveyQuestionsList").elemMatch(
//	                    Criteria.where("questionId").in(surveyRequest.getGlobalFilters().getQuestionId())
//	                            .and("response").is(selectedDistrict)
//	                );
	            		Criteria surveyQuestionCriteria = Criteria.where("userId").in(userIds);
	                criteria.andOperator(surveyQuestionCriteria);
	            	}

	                if (startDate != null && endDate != null) {
	                    criteria.and("caseRaisedDate").gte(startDate).lte(endDate);
	                }
	                long count = mongoTemplate.count(new Query(criteria), "surveyAggregatedData");
	                optionCounts.merge(optionValue, count, Long::sum);
	            });
	        }

	        CasesOptionResponseDetails responseDetails = new CasesOptionResponseDetails();
	        responseDetails.setQuestionId(questionId);
	        responseDetails.setName(question.getTitle());
	        responseDetails.setOptionCounts(optionCounts);
	        responseDetails.setChartType("Barchart");
	        cases.add(responseDetails);
	    });

	    return cases;
	}
	@Override
	public DistrictOptionResponse getDistrictOptions(DistrictOptionRequest districtOptionRequest) {
		DistrictOptionResponse districtOptionResponse = new DistrictOptionResponse();
		try {

			Query questionQuery = new Query(Criteria.where("communityId").is(districtOptionRequest.getCommunityId())
					.and("commonIdentifier").is("District").and("isActive").is(true));

			List<SurveySectionQuestions> surveyQuestions = mongoTemplate.find(questionQuery,
					SurveySectionQuestions.class);
			Set<Long> questionIds = new HashSet<>();
			if (!surveyQuestions.isEmpty()) {

				questionIds = surveyQuestions.stream().map(question -> question.getSurveySectionQuestionId())
						.collect(Collectors.toSet());
				districtOptionResponse.setQuestionIds(questionIds);
				surveyQuestions = surveyQuestions.stream()
						.filter(question -> question.getLanguageId() == (districtOptionRequest.getLanguageId() != null
								? districtOptionRequest.getLanguageId()
								: 1))
						.collect(Collectors.toList());
				if (!surveyQuestions.isEmpty()) {
					districtOptionResponse.setOptionMap(surveyQuestions.get(0).getOptionMap());
				}

			}

			return districtOptionResponse;
		} catch (Exception e) {
			throw new InternalServerException();
		}

	}
	@Override
	public HealthFacilityOptionResponse getHealthFacilityOptions(HealthFacilityOptionRequest healthFacilityOptionRequest) {
		HealthFacilityOptionResponse healthFacilityOptionResponse = new HealthFacilityOptionResponse();
		try {

			Query questionQuery = new Query(Criteria.where("questionId").in(healthFacilityOptionRequest.getQuestionIds())
					.and("communityId").is(healthFacilityOptionRequest.getCommunityId()).and("selectedOption")
					.in(healthFacilityOptionRequest.getSelectedOptions()).and("isActive").is(true));

			List<SurveyDependentQuestions> surveyDepQuestions = mongoTemplate.find(questionQuery,
					SurveyDependentQuestions.class);
			Set<Long> questionIds = new HashSet<>();
			if (!surveyDepQuestions.isEmpty()) {

				questionIds = surveyDepQuestions.stream().map(question -> question.getId())
						.collect(Collectors.toSet());
				healthFacilityOptionResponse.setQuestionId(questionIds);
				surveyDepQuestions = surveyDepQuestions.stream()
						.filter(question -> question.getLanguageId() == (healthFacilityOptionRequest.getLanguageId() != null
								? healthFacilityOptionRequest.getLanguageId()
								: 1))
						.collect(Collectors.toList());
				if (!surveyDepQuestions.isEmpty()) {
					healthFacilityOptionResponse.setOptionMap(surveyDepQuestions.get(0).getOptionMap());
				}

			}

			return healthFacilityOptionResponse;
		} catch (Exception e) {
			throw new InternalServerException();
		}
	}

	@Override
	public List<Map<String, String>> getWhatsAppUsers(OpenDashboardRequest openDashboardRequest) {
	    List<Map<String, String>> response = new LinkedList<>();

	    final Date startDate = (openDashboardRequest.getGlobalFilters() != null
	            && openDashboardRequest.getGlobalFilters().getDateFilter() != null)
	                    ? openDashboardRequest.getGlobalFilters().getDateFilter().getFrom()
	                    : null;

	    final Date endDate = (openDashboardRequest.getGlobalFilters() != null
	            && openDashboardRequest.getGlobalFilters().getDateFilter() != null)
	                    ? openDashboardRequest.getGlobalFilters().getDateFilter().getTo()
	                    : null;

	    Criteria criteria = Criteria.where("communityId").is(openDashboardRequest.getCommunityId())
	            .and("socialUID").regex("^whatsapp_")
	            .and("isActive").is(true);

	    if (startDate != null && endDate != null) {
	        criteria.and("createdDate").gte(startDate).lte(endDate);
	    }
	    SimpleDateFormat fullUtcFormatter = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");

	    Query query = new Query(criteria);
	    query.with(Sort.by(Sort.Direction.ASC, "_id"));
	    query.fields()
	         .include("_id")
	         .include("createdDate")
	         .include("socialUID")
	         .include("communicationDetails.channel");
	    
	    List<Document> users = mongoTemplate.find(query, Document.class, "user");

	    for (Document doc : users) {
	        Map<String, String> userMap = new LinkedHashMap<>();
	        userMap.put("id", String.valueOf(doc.get("_id")));
	        userMap.put("createdDate",  doc.getDate("createdDate").toString());
	       
	        userMap.put("phoneNo", doc.getString("socialUID").replace("whatsapp_",""));
	        Document communicationDetails = (Document) doc.get("communicationDetails");
	        if (communicationDetails != null && communicationDetails.get("channel") != null) {
	            userMap.put("channel", communicationDetails.getString("channel"));
	        } 
	        // Extract nested field safely

	        response.add(userMap);
	    }

	    return response;
	}
	
	
	
	public Long getSurveyUserCountByCommunity(String communityId) {
        // Stage 1: $match
        MatchOperation matchStage = Aggregation.match(Criteria.where("communityId").is(communityId)
                .and("isActive").is(true)
                .and("roleType").in("Applicant", "GuestUser")
        		.and("socialUID").regex("^whatsapp_"));
        // Stage 2: $lookup
        LookupOperation lookupStage = LookupOperation.newLookup()
                .from("caseset_survey")
                .localField("_id")
                .foreignField("userId")
                .as("userSurvey");

        // Stage 3: $project
        ProjectionOperation projectStage = Aggregation.project()
                .and(ConditionalOperators.when(
                        ComparisonOperators.Gt.valueOf(ArrayOperators.Size.lengthOfArray("userSurvey")).greaterThanValue(0)
                ).then(true).otherwise(false)).as("hasSurvey");

        // Stage 4: $group by hasSurvey
        GroupOperation groupByHasSurvey = Aggregation.group("hasSurvey")
                .count().as("userCount");

        // Stage 5: $group to array of key-value pairs
        GroupOperation groupAsArray = Aggregation.group()
        		.push(new Document("k", new Document("$toString", "$_id"))
        		        .append("v", "$userCount"))
                .as("data");

        // Stage 6: $replaceRoot with $arrayToObject merging defaults with actual
        Document defaultArray = new Document("$literal",
                Arrays.asList(
                        new Document("k", "true").append("v", 0),
                        new Document("k", "false").append("v", 0)
                ));

        Document concatArrays = new Document("$concatArrays", Arrays.asList(defaultArray, "$data"));
        
        AggregationOperation replaceRootStage = context -> new Document("$replaceRoot",
                new Document("newRoot", new Document("$arrayToObject", concatArrays))
        );

        Aggregation aggregation = Aggregation.newAggregation(
                matchStage,
                lookupStage,
                projectStage,
                groupByHasSurvey,
                groupAsArray,
                replaceRootStage
        );

        AggregationResults<Document> result = mongoTemplate.aggregate(aggregation, "user", Document.class);
        Document doc = result.getUniqueMappedResult();

        long count = 0L;
        if (doc != null && doc.containsKey("false")) {
            Object val = doc.get("false");
            if (val instanceof Number) {
                count = ((Number) val).longValue();
            }
        }

        return count; // Contains keys "true" and "false"
    }

}
