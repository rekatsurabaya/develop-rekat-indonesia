package com.dure.imonitor.opendashboard.service.impl;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.sort;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.opendashboard.controller.OpenDashboardController;
import com.dure.imonitor.opendashboard.request.OpenDashboardRequest;
import com.dure.imonitor.opendashboard.response.OpenDashboardResponse;
import com.dure.imonitor.opendashboard.service.DashboardChartService;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

@Service
public class DashboardChartServiceImpl implements DashboardChartService {

	@Autowired
	MongoTemplate mongoTemplate;

	@Autowired
	CommunityServiceImpl communityServiceImpl;

	private static final Logger logger = LogManager.getLogger(OpenDashboardController.class);

	private void checkforFilter(OpenDashboardRequest openDashboardRequest) {

		if (openDashboardRequest.getQuestionIds() != null && !openDashboardRequest.getQuestionIds().isEmpty()
				&& openDashboardRequest.getSelectedOption() != null
				&& !openDashboardRequest.getSelectedOption().isEmpty()) {
			openDashboardRequest.setFilteredUser(filteredUserIds(openDashboardRequest.getCommunityId(),
					openDashboardRequest.getQuestionIds(), openDashboardRequest.getSelectedOption(), true));
			openDashboardRequest.setCheckFilter(true);
		} else if (openDashboardRequest.getSubQuestionIds() != null
				&& !openDashboardRequest.getSubQuestionIds().isEmpty()
				&& openDashboardRequest.getSelectedOption() != null
				&& !openDashboardRequest.getSelectedOption().isEmpty()) {

			openDashboardRequest.setFilteredUser(filteredUserIds(openDashboardRequest.getCommunityId(),
					openDashboardRequest.getSubQuestionIds(), openDashboardRequest.getSelectedOption(), false));
			openDashboardRequest.setCheckFilter(true);
		}
	}

	public static HashMap<String, Long> sortByCount(Map<String, Long> orderCount) {
		List<Map.Entry<String, Long>> list = new LinkedList<Map.Entry<String, Long>>(orderCount.entrySet());

		Collections.sort(list, new Comparator<Map.Entry<String, Long>>() {
			public int compare(Map.Entry<String, Long> counter1, Map.Entry<String, Long> counter2) {
				return (counter2.getValue()).compareTo(counter1.getValue());
			}
		});

		HashMap<String, Long> temp = new LinkedHashMap<String, Long>();
		for (Map.Entry<String, Long> aa : list) {
			temp.put(aa.getKey(), aa.getValue());
		}
		return temp;
	}

	private void getRegistrationFilterUserIds(OpenDashboardRequest openDashboardRequest) {
		Set<Long> userIds = new HashSet<>();
		if (nullCheckUserRegQuestions(openDashboardRequest.getUserRegistrationFilterData())) {
			Query query = new Query();
			communityServiceImpl.createCriteria(
					openDashboardRequest.getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
			query.addCriteria(Criteria.where("communityId").is(openDashboardRequest.getCommunityId()));

			query.fields().include("userId");
			openDashboardRequest.setCheckFilter(true);
			userIds = mongoTemplate.find(query, UserAggregatedData.class).stream().map(UserAggregatedData::getUserId)
					.collect(Collectors.toSet());
		}
		openDashboardRequest.setFilteredUser(userIds);

	}

	public boolean nullCheckUserRegQuestions(UserRegistrationQuestionOptionData userRegistrationFilterData) {
		return null != userRegistrationFilterData && null != userRegistrationFilterData.getUserRegQuestionOptionData()
				&& !userRegistrationFilterData.getUserRegQuestionOptionData().isEmpty();
	}

	public Set<Long> filteredUserIds(String communityId, List<Long> questionId, List<String> selectedOption,
			Boolean parentCheck) {
		Set<Long> userIds = new HashSet<>();

		if (parentCheck) {
			Query query = new Query(Criteria.where("communityId").is(communityId))
					.addCriteria(Criteria.where("registrationInfoList.registrationInfo")
							.elemMatch(Criteria.where("questionId").in(questionId).and("response").in(selectedOption)));
			query.fields().include("userId");
			userIds = mongoTemplate.find(query, UserRegistrationInfo.class).stream().map(user -> user.getUserId())
					.collect(Collectors.toSet());
		} else {
			Query query = new Query(Criteria.where("communityId").is(communityId))
					.addCriteria(Criteria.where("registrationInfoList.registrationInfo.dependentQuestionsList")
							.elemMatch(Criteria.where("questionId").in(questionId).and("response").in(selectedOption)));
			query.fields().include("userId");

			userIds = mongoTemplate.find(query, UserRegistrationInfo.class).stream().map(user -> user.getUserId())
					.collect(Collectors.toSet());
		}

		return userIds;
	}

	@Override
	public OpenDashboardResponse getAggregatedQuestionSum(OpenDashboardRequest openDashboardRequest) {
		OpenDashboardResponse response = new OpenDashboardResponse();
		if (openDashboardRequest.isOldFilter()) {
			checkforFilter(openDashboardRequest);
		} else {
			getRegistrationFilterUserIds(openDashboardRequest);
		}

		//to be added in each Criteria for all indicators
//		if (openDashboardRequest.getGlobalFilters() != null
//				&& openDashboardRequest.getGlobalFilters().getDateFilter() != null) {
//			var dateFilter = openDashboardRequest.getGlobalFilters().getDateFilter();
//			if (dateFilter.getFrom() != null && dateFilter.getTo() != null) {
//				criteria = criteria.and("caseRaisedDate").gte(dateFilter.getFrom()).lte(dateFilter.getTo());
//			}
//		}


		// === NUMBER CHART HANDLING ===
		Map<String, Integer> sumResult = processSumChart(openDashboardRequest.getCommunityId(), openDashboardRequest.getTableIdentifier(), openDashboardRequest);
		response.setSumResult(sumResult);

		// === COUNT CHART HANDLING FOR _Number ===
		Map<String, Integer> numberResult = processNumberChart(openDashboardRequest.getCommunityId(), openDashboardRequest.getTableIdentifier(), openDashboardRequest);
		response.setNumberResult(numberResult);
		
		// === BAR CHART HANDLING ===
		Map<String, Map<String, Integer>> barChartResult = processBarChart(openDashboardRequest.getCommunityId(), openDashboardRequest.getTableIdentifier(),true, openDashboardRequest);
		response.setBarChartResult(barChartResult);
		
		
		Map<String, Map<String, Integer>> optionCountResult = processBarChart(openDashboardRequest.getCommunityId(), openDashboardRequest.getTableIdentifier(),false,openDashboardRequest);
		response.setOptionCountResult(optionCountResult);

		
		Map<String, Map<String, Object>> latestNumber = processLatestNumber(openDashboardRequest.getCommunityId(), openDashboardRequest.getTableIdentifier(),openDashboardRequest);
		response.setLatestRecord(latestNumber);
		
		
		Map<String, Integer> uniqueCount = processUniqueCountChart(openDashboardRequest.getCommunityId(), openDashboardRequest.getTableIdentifier(),openDashboardRequest);
		response.setUniqueCount(uniqueCount);
		
		return response;
	}

	public Document getBasicCriteria(OpenDashboardRequest openDashboardRequest)
	{
		Document matchDoc = new Document();
		matchDoc.put("communityId", openDashboardRequest.getCommunityId());
		matchDoc.put("isActive", true);
		matchDoc.put("surveyStatus", new Document("$ne", "Draft"));
		if (openDashboardRequest.isCheckFilter()) {
			 matchDoc.put("userId", new Document("$in", openDashboardRequest.getFilteredUser()));
		}
		return matchDoc;
	}
	
	private Map<String, Map<String, Object>> processLatestNumber(
	        String communityId,
	        String tableIdentifier,
	        OpenDashboardRequest openDashboardRequest
	) {

		Map<String, Map<String, Object>> finalResult = new HashMap<>();
	    String safeIdentifier = Pattern.quote(tableIdentifier);

		Query numberQuery = new Query(
		    Criteria.where("commonIdentifier")
		        .regex("^" + safeIdentifier + ".*_LatestRecord$", "i")
		        .and("isActive").is(true)
		        .and("communityId").is(communityId)
		);

	    List<SurveyDependentQuestions> questions =
	            mongoTemplate.find(numberQuery, SurveyDependentQuestions.class);

	    Map<String, List<Long>> grouped = new HashMap<>();
	    Map<String, String> timeFrame = new HashMap<>();

	    for (SurveyDependentQuestions q : questions) {
	        if (q.getId() == null || q.getCommonIdentifier() == null) continue;

	        List<String> identifiers = extractIdentifiersBySuffix(
		            q.getCommonIdentifier(),
		            tableIdentifier,
		            "_LatestRecord"
		    );
	        for (String identifier : identifiers) {

		        grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
		               .add(q.getId());

		        // timeframe
		        if (q.getTimeFrameFilter() != null) {
		            String tf = q.getTimeFrameFilter().get(identifier);
		            if (tf != null) {
		                timeFrame.putIfAbsent(identifier, tf);
		            }
		        }
				}
	    }

	    List<SurveySectionQuestions> parentQuestions =
	            mongoTemplate.find(numberQuery, SurveySectionQuestions.class);

	    Map<String, List<Long>> grouped2 = new HashMap<>();

	    for (SurveySectionQuestions q : parentQuestions) {
	        if (q.getSurveySectionQuestionId() == null || q.getCommonIdentifier() == null) continue;

	        
	        List<String> identifiers = extractIdentifiersBySuffix(
		            q.getCommonIdentifier(),
		            tableIdentifier,
		            "_LatestRecord"
		    );
	        for (String identifier : identifiers) {

		        grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
		               .add(q.getSurveySectionQuestionId());

		        // timeframe
		        if (q.getTimeFrameFilter() != null) {
		            String tf = q.getTimeFrameFilter().get(identifier);
		            if (tf != null) {
		                timeFrame.putIfAbsent(identifier, tf);
		            }
		        }
				}
	    }

	    Map<String, List<Long>> combinedQuestions = new HashMap<>(grouped);

	    grouped2.forEach((key, value) ->
	        combinedQuestions.merge(key, value, (l1, l2) -> {
	            List<Long> merged = new ArrayList<>(l1);
	            merged.addAll(l2);
	            return merged;
	        })
	    );

	    for (var entry : combinedQuestions.entrySet()) {
	        String commonId = entry.getKey();
	        List<Long> questionIds = entry.getValue();

	        Date from = null;
	        Date to = null;

	        String tf = timeFrame.get(commonId);
	        if (tf != null) {
	            DateFilter range = resolveDateRange(tf);
	            if (range != null) {
	                from = range.getFrom();
	                to = range.getTo();
	            }
	        }
	        
	        Document matchDoc = getBasicCriteria(openDashboardRequest);

	        if (openDashboardRequest.getGlobalFilters() != null
	                && openDashboardRequest.getGlobalFilters().getDateFilter() != null) {
	            var dateFilter = openDashboardRequest.getGlobalFilters().getDateFilter();
	            if (dateFilter.getFrom() != null && dateFilter.getTo() != null) {
	                Document dateRangeDoc = new Document();
	                dateRangeDoc.put("$gte",
	                        new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(dateFilter.getFrom()));
	                dateRangeDoc.put("$lte",
	                        new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(dateFilter.getTo()));
	                matchDoc.put("caseRaisedDate", dateRangeDoc);
	            }
	        } else if (from != null && to != null) {
	            matchDoc.put("caseRaisedDate", new Document("$gte", from).append("$lte", to));
	        }

	        Aggregation aggregation = Aggregation.newAggregation(
	        	    // { $match: { communityId, isActive, ... } }
	        	    context -> new Document("$match", matchDoc),

	        	    // { $unwind: "$surveyQuestionsList" }
	        	    unwind("surveyQuestionsList"),

	        	    // { $match: { "surveyQuestionsList.questionId": { $in: questionIds } } }
	        	    match(Criteria.where("surveyQuestionsList.questionId").in(questionIds)),

	        	    // { $unwind: "$surveyQuestionsList.response" }
	        	    unwind("surveyQuestionsList.response"),

	        	    // { $sort: { "surveyQuestionsList.response.updatedAt": -1 } }
	        	    sort(Sort.Direction.DESC, "surveyQuestionsList.response.updatedAt"),

	        	    // { $group: { _id, latestResponse, latestRaisedDate } }
	        	    context -> new Document("$group", new Document()
	        	        .append("_id", "$surveyQuestionsList.questionId")
	        	        .append("latestResponse", new Document("$first", "$surveyQuestionsList.response"))
	        	        .append("latestRaisedDate", new Document("$first", "$caseRaisedDate"))
	        	    ),

	        	    // { $project: { _id: 0, response, latestRaisedDate } }
	        	    context -> new Document("$project", new Document()
	        	        .append("_id", 0)
	        	        .append("questionId", "$_id")
	        	        .append("response", "$latestResponse")
	        	        .append("latestRaisedDate", 1)
	        	    )
	        	);

	        AggregationResults<Document> result =
	        	    mongoTemplate.aggregate(aggregation, "surveyAggregatedData", Document.class);

	        	for (Document doc : result.getMappedResults()) {
	        	    Map<String, Object> valueMap = new HashMap<>();
	        	    valueMap.put("response", doc.get("response"));
	        	    valueMap.put("raisedDate", doc.get("latestRaisedDate"));

	        	    finalResult.put(commonId, valueMap);
	        	}
	    }

	    return finalResult;
	}

	private Map<String, Integer> processSumChart(String communityId,String tableIdentifier, OpenDashboardRequest openDashboardRequest) {
		Map<String, Integer> resultMap = new HashMap<>();

//		Query query = new Query(Criteria.where("commonIdentifier").regex("^" + tableIdentifier + ".*_Sum$","i").and("isActive").is(true).
//				and("communityId").is(communityId));
		
		String safeIdentifier = Pattern.quote(tableIdentifier);

		Query sumQuery = new Query(
		    Criteria.where("commonIdentifier")
		        .regex("(^|,\\s*)" + safeIdentifier + ".*_Sum(,|$)", "i")
		        .and("isActive").is(true)
		        .and("communityId").is(communityId)
		);
		List<SurveyDependentQuestions> questions =
		        mongoTemplate.find(sumQuery, SurveyDependentQuestions.class);

		Map<String, List<Long>> grouped = new HashMap<>();
		
//		last 30 days
//		last year
//		current year
//		overall
		Map<String,String> timeFrame = new HashMap<>();
		for (SurveyDependentQuestions q : questions) {
		    List<String> identifiers = extractIdentifiersBySuffix(
		            q.getCommonIdentifier(),
		            tableIdentifier,
		            "_Sum"
		    );

		    for (String identifier : identifiers) {

		        grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
		               .add(q.getId());

		        // timeframe
		        if (q.getTimeFrameFilter() != null) {
		            String tf = q.getTimeFrameFilter().get(identifier);
		            if (tf != null) {
		                timeFrame.putIfAbsent(identifier, tf);
		            }
		        }
		    }
		}

		List<SurveySectionQuestions> parentQuestions =
		        mongoTemplate.find(sumQuery, SurveySectionQuestions.class);

		Map<String, List<Long>> grouped2 = new HashMap<>();

		for (SurveySectionQuestions q : parentQuestions) {
		    if (q.getSurveySectionQuestionId() == null || q.getCommonIdentifier() == null) continue;

//		    String identifier = extractMatchingIdentifier(
//		            q.getCommonIdentifier(), tableIdentifier);
//
//		    if (identifier == null) continue;
		    
		    List<String> identifiers = extractIdentifiersBySuffix(
		            q.getCommonIdentifier(),
		            tableIdentifier,
		            "_Sum"
		    );
		    for (String identifier : identifiers) {

		        grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
		               .add(q.getSurveySectionQuestionId());

		        // timeframe
		        if (q.getTimeFrameFilter() != null) {
		            String tf = q.getTimeFrameFilter().get(identifier);
		            if (tf != null) {
		                timeFrame.putIfAbsent(identifier, tf);
		            }
		        }
				}
		}

		/* Merge */
		Map<String, List<Long>> combinedQuestions = new HashMap<>(grouped);
		
		grouped2.forEach((key, value) ->
		        combinedQuestions.merge(key, value, (l1, l2) -> {
		            List<Long> merged = new ArrayList<>(l1);
		            merged.addAll(l2);
		            return merged;
		        })
		);
		for (var entry : combinedQuestions.entrySet()) {
			String commonId = entry.getKey();
			List<Long> questionIds = entry.getValue();	
			
			Date from = null;
		    Date to = null;
			
		    String tf = timeFrame.get(commonId);
		    if (tf != null) {
		        DateFilter range = resolveDateRange(tf);
		        if (range != null) {
		            from = range.getFrom();
		            to = range.getTo();
		        }
		    } 
		    Document matchDoc = getBasicCriteria(openDashboardRequest);
			 
			if (openDashboardRequest.getGlobalFilters() != null
					&& openDashboardRequest.getGlobalFilters().getDateFilter() != null) {
				var dateFilter = openDashboardRequest.getGlobalFilters().getDateFilter();
				if (dateFilter.getFrom() != null && dateFilter.getTo() != null) {
					Document dateRangeDoc = new Document();
					dateRangeDoc.put("$gte",
							new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(dateFilter.getFrom()));
					dateRangeDoc.put("$lte",
							new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(dateFilter.getTo()));
					matchDoc.put("caseRaisedDate", dateRangeDoc);
				}
			} else if (from != null && to != null) {
					matchDoc.put("caseRaisedDate", new Document("$gte", from).append("$lte", to));
			}
			 
			Aggregation aggregation = Aggregation.newAggregation(
					context -> new Document("$match", matchDoc),
				    unwind("surveyQuestionsList", true),
				    match(Criteria.where("surveyQuestionsList.questionId").in(questionIds)),

				    // Project surveyId, questionId, and response
				    context -> new Document("$project", new Document()
				        .append("surveyId", 1)
				        .append("questionId", "$surveyQuestionsList.questionId")
				        .append("response", "$surveyQuestionsList.response")
				    ),

				    // Convert string to int directly
				    context -> new Document("$project", new Document()
				        .append("surveyId", 1)
				        .append("questionId", 1)
				        .append("numericResponse", new Document("$map", new Document()
				            .append("input", "$response")
				            .append("as", "val")
				            .append("in", new Document("$convert", new Document()
				                .append("input", "$$val")
				                .append("to", "int")
				                .append("onError", 0)
				                .append("onNull", 0)
				            ))
				        ))
				    ),

				    // Sum numeric array
				    context -> new Document("$project", new Document()
				        .append("sumValue", new Document("$sum", "$numericResponse"))
				    ),

				    // Group without _id to get final total
				    group().sum("sumValue").as("finalCount")
				);

			AggregationResults<Document> result = mongoTemplate.aggregate(aggregation, "surveyAggregatedData",
					Document.class);
			Integer finalCount = result.getUniqueMappedResult() != null
					? result.getUniqueMappedResult().getInteger("finalCount", 0)
					: 0;

			resultMap.put(commonId, finalCount);
		}

		return resultMap;
	}

	
	
	private Map<String, Map<String, Integer>> processBarChart(String communityId, String tableIdentifier, boolean isBarChart, OpenDashboardRequest openDashboardRequest) {
		Map<String, Map<String, Integer>> resultMap = new LinkedHashMap<>();
		
		
//		Query query = new Query(Criteria.where("commonIdentifier").regex("^" + tableIdentifier + ".*_BarChart$","i").and("isActive").is(true).
//				and("communityId").is(communityId));
		String safeIdentifier = Pattern.quote(tableIdentifier);
		Query chartQuery = new Query();
		if(isBarChart) {
			chartQuery = new Query(
			    Criteria.where("commonIdentifier")
			        .regex("(^|,\\s*)" + safeIdentifier + ".*_BarChart(,|$)", "i")
			        .and("isActive").is(true)
			        .and("communityId").is(communityId)
			);
		}
		else
		{
			chartQuery = new Query(
				    Criteria.where("commonIdentifier")
				        .regex("(^|,\\s*)" + safeIdentifier + ".*_OptionCount(,|$)", "i")
				        .and("isActive").is(true)
				        .and("communityId").is(communityId)
				);
			
			
		}
		Map<String, Map<String, String>> optionMapForIndicator = new HashMap<>();
		List<SurveyDependentQuestions> questions =
		        mongoTemplate.find(chartQuery, SurveyDependentQuestions.class);

		Map<String, List<Long>> grouped = new HashMap<>();
		Map<String,String> timeFrame = new HashMap<>();
		String suffix = isBarChart ? "_BarChart" : "_OptionCount";
		for (SurveyDependentQuestions q : questions) {
		    if (q.getId() == null || q.getCommonIdentifier() == null) continue;
		    List<String> identifiers = extractIdentifiersBySuffix(
		            q.getCommonIdentifier(),
		            tableIdentifier,
		            suffix
		    );
		        
		    for (String identifier : identifiers) {

		        grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
		               .add(q.getId());

		        // timeframe
		        if (q.getTimeFrameFilter() != null) {
		            String tf = q.getTimeFrameFilter().get(identifier);
		            if (tf != null) {
		                timeFrame.putIfAbsent(identifier, tf);
		            }
		        }

		        // option map
		        if (isBarChart) {
		            optionMapForIndicator.put(identifier, q.getOptionMap());
		        } else {
		            optionMapForIndicator.put(identifier, q.getGetCounterOptionMap());
		        }
		    }
		}

		List<SurveySectionQuestions> parentQuestions =
		        mongoTemplate.find(chartQuery, SurveySectionQuestions.class);

		Map<String, List<Long>> grouped2 = new HashMap<>();

		for (SurveySectionQuestions q : parentQuestions) {
		    if (q.getSurveySectionQuestionId() == null || q.getCommonIdentifier() == null) continue;

		    
		    List<String> identifiers = extractIdentifiersBySuffix(
		            q.getCommonIdentifier(),
		            tableIdentifier,
		            suffix
		    );
		    for (String identifier : identifiers) {

		        grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
		               .add(q.getSurveySectionQuestionId());

		        // timeframe
		        if (q.getTimeFrameFilter() != null) {
		            String tf = q.getTimeFrameFilter().get(identifier);
		            if (tf != null) {
		                timeFrame.putIfAbsent(identifier, tf);
		            }
		        }

		        // option map
		        if (isBarChart) {
		            optionMapForIndicator.put(identifier, q.getOptionMap());
		        } else {
		            optionMapForIndicator.put(identifier, q.getGetCounterOptionMap().get(identifier));
		        }
		    }
		}

		/* Merge */
		Map<String, List<Long>> combinedQuestions = new HashMap<>(grouped);

		grouped2.forEach((key, value) ->
		        combinedQuestions.merge(key, value, (l1, l2) -> {
		            List<Long> merged = new ArrayList<>(l1);
		            merged.addAll(l2);
		            return merged;
		        })
		);

		for (var entry : combinedQuestions.entrySet()) {
			String commonId = entry.getKey();
			List<Long> questionIds = entry.getValue();

			Date from = null;
		    Date to = null;
			
		    String tf = timeFrame.get(commonId);
		    if (tf != null) {
		        DateFilter range = resolveDateRange(tf);
		        if (range != null) {
		            from = range.getFrom();
		            to = range.getTo();
		        }
		    } 
			
		    Document matchDoc = getBasicCriteria(openDashboardRequest);
			 
			if (openDashboardRequest.getGlobalFilters() != null
					&& openDashboardRequest.getGlobalFilters().getDateFilter() != null) {
				var dateFilter = openDashboardRequest.getGlobalFilters().getDateFilter();
				if (dateFilter.getFrom() != null && dateFilter.getTo() != null) {
					Document dateRangeDoc = new Document();
					dateRangeDoc.put("$gte",
							new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(dateFilter.getFrom()));
					dateRangeDoc.put("$lte",
							new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(dateFilter.getTo()));
					matchDoc.put("caseRaisedDate", dateRangeDoc);
				}
			} else if (from != null && to != null) {
				matchDoc.put("caseRaisedDate", new Document("$gte", from).append("$lte", to));
			}
			Aggregation aggregation = Aggregation.newAggregation(context -> new Document("$match", matchDoc), unwind("surveyQuestionsList", true),
					match(Criteria.where("surveyQuestionsList.questionId").in(questionIds)),
					context -> new Document("$project",
							new Document().append("questionId", "$surveyQuestionsList.questionId").append("response",
									"$surveyQuestionsList.response")),
					context -> new Document("$unwind", "$response"), context -> new Document("$group",
							new Document().append("_id", "$response").append("count", new Document("$sum", 1))));

			AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, "surveyAggregatedData",
					Document.class);

			Map<String, String> optionMap = optionMapForIndicator.get(commonId);

			Map<String, Integer> counts = new LinkedHashMap<>();
			if (optionMap != null && !optionMap.isEmpty()) {
				optionMap.values().forEach(label -> counts.put(label, 0));
				for (Document doc : results.getMappedResults()) {
					String key = doc.getString("_id");
					if (key == null || key.trim().isEmpty()) {
			            continue; // skip blank keys
			        }
					Integer count = doc.getInteger("count", 0);
					if(optionMap.get(key)!=null) {
						String label = optionMap.getOrDefault(key, key);
						counts.put(label, count);}
				}
			} else {
				for (Document doc : results.getMappedResults()) {
					counts.put(doc.getString("_id"), doc.getInteger("count", 0));
				}
			}

			resultMap.put(commonId, counts);
		}

		return resultMap;
	}
	
	private Map<String, Integer> processNumberChart(String communityId, String tableIdentifier, OpenDashboardRequest openDashboardRequest) {
		Map<String, Integer> resultMap = new HashMap<>();

//		Query query = new Query(Criteria.where("commonIdentifier").regex("^" + tableIdentifier + ".*_Number$","i").and("isActive").is(true).and("communityId").is(communityId));
		String safeIdentifier = Pattern.quote(tableIdentifier);
		Query numberQuery = new Query(
			    Criteria.where("commonIdentifier")
			        .regex("(^|,\\s*)" + safeIdentifier + ".*_Number(,|$)", "i")
			        .and("isActive").is(true)
			        .and("communityId").is(communityId)
			);
		
		List<SurveyDependentQuestions> questions =
		        mongoTemplate.find(numberQuery, SurveyDependentQuestions.class);

		Map<String, List<Long>> grouped = new HashMap<>();
		Map<String,String> timeFrame = new HashMap<>();
		for (SurveyDependentQuestions q : questions) {
		    if (q.getId() == null || q.getCommonIdentifier() == null) continue;

//		    String identifier = extractMatchingIdentifier(
//		            q.getCommonIdentifier(), tableIdentifier);
		    
		    List<String> identifiers = extractIdentifiersBySuffix(
		            q.getCommonIdentifier(),
		            tableIdentifier,
		            "_Number"
		    );

		    for (String identifier : identifiers) {

		        grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
		               .add(q.getId());

		        // timeframe
		        if (q.getTimeFrameFilter() != null) {
		            String tf = q.getTimeFrameFilter().get(identifier);
		            if (tf != null) {
		                timeFrame.putIfAbsent(identifier, tf);
		            }
		        }
				}
		}

		List<SurveySectionQuestions> parentQuestions =
		        mongoTemplate.find(numberQuery, SurveySectionQuestions.class);

		Map<String, List<Long>> grouped2 = new HashMap<>();

		for (SurveySectionQuestions q : parentQuestions) {
		    if (q.getSurveySectionQuestionId() == null || q.getCommonIdentifier() == null) continue;

		    List<String> identifiers = extractIdentifiersBySuffix(
		            q.getCommonIdentifier(),
		            tableIdentifier,
		            "_Number"
		    );

		    for (String identifier : identifiers) {

		        grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
		               .add(q.getSurveySectionQuestionId());

		        // timeframe
		        if (q.getTimeFrameFilter() != null) {
		            String tf = q.getTimeFrameFilter().get(identifier);
		            if (tf != null) {
		                timeFrame.putIfAbsent(identifier, tf);
		            }
		        }
				}
		}

		/* Merge */
		Map<String, List<Long>> combinedQuestions = new HashMap<>(grouped);

		grouped2.forEach((key, value) ->
		        combinedQuestions.merge(key, value, (l1, l2) -> {
		            List<Long> merged = new ArrayList<>(l1);
		            merged.addAll(l2);
		            return merged;
		        })
		);
		
		for (var entry : combinedQuestions.entrySet()) {
			String commonId = entry.getKey();
			List<Long> questionIds = entry.getValue();
			Date from = null;
		    Date to = null;
			
		    String tf = timeFrame.get(commonId);
		    if (tf != null) {
		        DateFilter range = resolveDateRange(tf);
		        if (range != null) {
		            from = range.getFrom();
		            to = range.getTo();
		        }
		    } 
			
		    Document matchDoc = getBasicCriteria(openDashboardRequest);
			if (openDashboardRequest.getGlobalFilters() != null
					&& openDashboardRequest.getGlobalFilters().getDateFilter() != null) {
				var dateFilter = openDashboardRequest.getGlobalFilters().getDateFilter();
				if (dateFilter.getFrom() != null && dateFilter.getTo() != null) {
					Document dateRangeDoc = new Document();
					dateRangeDoc.put("$gte",
							new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(dateFilter.getFrom()));
					dateRangeDoc.put("$lte",
							new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(dateFilter.getTo()));
					matchDoc.put("caseRaisedDate", dateRangeDoc);
				}
			} else if (from != null && to != null) {
				matchDoc.put("caseRaisedDate", new Document("$gte", from).append("$lte", to));
			}
//			Aggregation aggregation = Aggregation.newAggregation(
//					match(criteria),
//					unwind("surveyQuestionsList", true),
//					match(Criteria.where("surveyQuestionsList.questionId").in(questionIds)
//							.and("surveyQuestionsList.response").ne(null)
//							.and("surveyQuestionsList.response").not().size(0)),
//					group().count().as("responseCount")
//			);
			Aggregation aggregation = Aggregation.newAggregation(
					context -> new Document("$match", matchDoc),
				    unwind("surveyQuestionsList", true),
				    match(Criteria.where("surveyQuestionsList.questionId").in(questionIds)),
				    context -> new Document("$match", new Document("$expr", new Document("$and", Arrays.asList(
				            new Document("$ne", Arrays.asList("$surveyQuestionsList.response", null)),
				            new Document(new Document("$gt", Arrays.asList(new Document("$size", "$surveyQuestionsList.response"), 0)))
				    )))),
				    group().count().as("responseCount")
				);


			AggregationResults<Document> result = mongoTemplate.aggregate(aggregation, "surveyAggregatedData", Document.class);
			Integer count = result.getUniqueMappedResult() != null
					? result.getUniqueMappedResult().getInteger("responseCount", 0)
					: 0;

			resultMap.put(commonId, count);
		}

		return resultMap;
	}
	
	
	private Map<String, Integer> processUniqueCountChart(
	        String communityId,
	        String tableIdentifier,
	        OpenDashboardRequest openDashboardRequest) {

	    Map<String, Integer> resultMap = new HashMap<>();

	    String safeIdentifier = Pattern.quote(tableIdentifier);

	    Query uniqueQuery = new Query(
	            Criteria.where("commonIdentifier")
	                    .regex("(^|,\\s*)" + safeIdentifier + ".*_UniqueCount(,|$)", "i")
	                    .and("isActive").is(true)
	                    .and("communityId").is(communityId)
	    );

	    // Dependent questions
	    List<SurveyDependentQuestions> questions =
	            mongoTemplate.find(uniqueQuery, SurveyDependentQuestions.class);

	    Map<String, List<Long>> grouped = new HashMap<>();
	    Map<String, String> timeFrame = new HashMap<>();

	    for (SurveyDependentQuestions q : questions) {
	        if (q.getId() == null || q.getCommonIdentifier() == null) continue;

	        List<String> identifiers = extractIdentifiersBySuffix(
	                q.getCommonIdentifier(),
	                tableIdentifier,
	                "_UniqueCount"
	        );

	        for (String identifier : identifiers) {
	            grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
	                    .add(q.getId());

	            if (q.getTimeFrameFilter() != null) {
	                String tf = q.getTimeFrameFilter().get(identifier);
	                if (tf != null) {
	                    timeFrame.putIfAbsent(identifier, tf);
	                }
	            }
	        }
	    }

	    // Parent questions
	    List<SurveySectionQuestions> parentQuestions =
	            mongoTemplate.find(uniqueQuery, SurveySectionQuestions.class);

	    for (SurveySectionQuestions q : parentQuestions) {
	        if (q.getSurveySectionQuestionId() == null || q.getCommonIdentifier() == null) continue;

	        List<String> identifiers = extractIdentifiersBySuffix(
	                q.getCommonIdentifier(),
	                tableIdentifier,
	                "_UniqueCount"
	        );

	        for (String identifier : identifiers) {
	            grouped.computeIfAbsent(identifier, k -> new ArrayList<>())
	                    .add(q.getSurveySectionQuestionId());

	            if (q.getTimeFrameFilter() != null) {
	                String tf = q.getTimeFrameFilter().get(identifier);
	                if (tf != null) {
	                    timeFrame.putIfAbsent(identifier, tf);
	                }
	            }
	        }
	    }

	    // Process each identifier
	    for (var entry : grouped.entrySet()) {

	        String commonId = entry.getKey();
	        List<Long> questionIds = entry.getValue();

	        Date from = null;
	        Date to = null;

	        String tf = timeFrame.get(commonId);
	        if (tf != null) {
	            DateFilter range = resolveDateRange(tf);
	            if (range != null) {
	                from = range.getFrom();
	                to = range.getTo();
	            }
	        }

	        Document matchDoc = getBasicCriteria(openDashboardRequest);

	        if (openDashboardRequest.getGlobalFilters() != null
	                && openDashboardRequest.getGlobalFilters().getDateFilter() != null) {

	            var dateFilter = openDashboardRequest.getGlobalFilters().getDateFilter();
	            if (dateFilter.getFrom() != null && dateFilter.getTo() != null) {
	                matchDoc.put(
	                        "caseRaisedDate",
	                        new Document("$gte", dateFilter.getFrom())
	                                .append("$lte", dateFilter.getTo())
	                );
	            }
	        } else if (from != null && to != null) {
	            matchDoc.put("caseRaisedDate",
	                    new Document("$gte", from).append("$lte", to));
	        }

	        Aggregation aggregation = Aggregation.newAggregation(
	        	    context -> new Document("$match", matchDoc),
	        	    unwind("surveyQuestionsList", true),
	        	    match(Criteria.where("surveyQuestionsList.questionId").in(questionIds)),
	        	   
	        	    unwind("surveyQuestionsList.response", true),
	        	    match(Criteria.where("surveyQuestionsList.response").nin("",null)),
	        	    // DISTINCT responses
	        	    group("surveyQuestionsList.response"),

	        	    // COUNT distinct
	        	    group().count().as("responseCount")
	        	);


	        AggregationResults<Document> result =
	                mongoTemplate.aggregate(aggregation, "surveyAggregatedData", Document.class);

	        Integer count = result.getUniqueMappedResult() != null
	                ? result.getUniqueMappedResult().getInteger("responseCount", 0)
	                : 0;

	        resultMap.put(commonId, count);
	    }

	    return resultMap;
	}

	
	private DateFilter resolveDateRange(String timeFrame) {

	    if (timeFrame == null) return null;

	    ZoneId UTC = ZoneId.of("UTC");
	    LocalDate today = LocalDate.now(UTC);

	    switch (timeFrame.toUpperCase()) {

			case "LAST_30_DAYS":
				return new DateFilter(
					Date.from(today.minusDays(30).atStartOfDay(UTC).toInstant()),
					Date.from(today.atTime(23, 59, 59, 999_000_000).atZone(UTC).toInstant()));

	        case "LAST_365_DAYS":   // ✅ NEW FILTER
	            return new DateFilter(
	                Date.from(today.minusDays(365)
	                        .atStartOfDay(UTC)
	                        .toInstant()),
	                Date.from(today
	                        .atTime(23,59,59,999_000_000)
	                        .atZone(UTC)
	                        .toInstant())
	            );

	        case "CURRENT_YEAR":
	            return new DateFilter(
	                Date.from(today.withDayOfYear(1)
	                        .atStartOfDay(UTC)
	                        .toInstant()),
	                Date.from(today
	                        .atTime(23,59,59,999_000_000)
	                        .atZone(UTC)
	                        .toInstant())
	            );

	        case "LAST_YEAR":
	            int y = today.getYear() - 1;
	            return new DateFilter(
	                Date.from(LocalDate.of(y, 1, 1)
	                        .atStartOfDay(UTC)
	                        .toInstant()),
	                Date.from(LocalDate.of(y, 12, 31)
	                        .atTime(23,59,59,999_000_000)
	                        .atZone(UTC)
	                        .toInstant())
	            );

	        case "OVERALL":
	        default:
	            return null;
	    }
	}

	
	private List<String> extractIdentifiersBySuffix(
	        String commonIdentifier,
	        String tableIdentifier,
	        String suffix
	) {
	    if (commonIdentifier == null || tableIdentifier == null) {
	        return Collections.emptyList();
	    }

	    String safeTable = Pattern.quote(tableIdentifier);
	    String safeSuffix = Pattern.quote(suffix);

	    Pattern pattern = Pattern.compile(
	            "(^|,\\s*)(" + safeTable + "[^,]*" + safeSuffix + ")(?=,|$)",
	            Pattern.CASE_INSENSITIVE
	    );

	    Matcher matcher = pattern.matcher(commonIdentifier);

	    List<String> result = new ArrayList<>();
	    while (matcher.find()) {
	        result.add(matcher.group(2).trim());
	    }

	    return result;
	}


}
