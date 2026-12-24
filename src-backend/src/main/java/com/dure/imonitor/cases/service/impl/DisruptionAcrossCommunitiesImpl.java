package com.dure.imonitor.cases.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.Fields;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.LookupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.UnwindOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.MappedCommunityCountry;
import com.dure.imonitor.cases.request.DisruptionRequest;
import com.dure.imonitor.cases.response.DisruptionResponse;
import com.dure.imonitor.cases.response.OverAllDisruptionResponse;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.UserIndicatorQuestionLinking;
import com.dure.imonitor.user.pojo.UserIndicatorQuestionMapping;
import com.dure.imonitor.user.pojo.UserIndicatorQuestions;
import com.mongodb.DBObject;

@Service
public class DisruptionAcrossCommunitiesImpl {

	@Autowired
	MongoTemplate mongoTemplate;
	
	public List<MappedCommunityCountry> mappedCommunities() {
		// TODO Auto-generated method stub
		Query query = new Query().with(Sort.by(Direction.ASC, "countryName"));
		return mongoTemplate.find(query,MappedCommunityCountry.class);
	}

	public OverAllDisruptionResponse distruptionResponse(DisruptionRequest request, UserDTO userDTO) {
	    OverAllDisruptionResponse overAllResponse = new OverAllDisruptionResponse();
	    Map<String, Long> surveyCounter = new LinkedHashMap<>();
	    
	    // Fetch SurveySectionQuestions in one query
	    Query query = new Query(Criteria.where("commonIdentifier").is(request.getIdentifier())
	            .and("isActive").is(true));

	    if (request.getCommunityWise()) {
	        query.addCriteria(Criteria.where("communityId").in(request.getCommunityId()));
	    }

	    List<SurveySectionQuestions> questions = mongoTemplate.find(query, SurveySectionQuestions.class);

	    // Collect IDs in a single iteration
	    Set<Long> surveyQuestionList = new HashSet<>();
	    Set<Long> surveyId = new HashSet<>();
	    Map<Long, Map<String, String>> optionMaps = new HashMap<>();
	    Map<Long, Map<String, String>> genericMaps = new HashMap<>();

	    for (SurveySectionQuestions q : questions) {
	        surveyQuestionList.add(q.getSurveySectionQuestionId());
	        surveyId.add(q.getSurveyId());
	        if(!optionMaps.containsKey(q.getLanguageId())&& q.getOptionMap() != null && !q.getOptionMap().isEmpty())
	        	optionMaps.put(q.getLanguageId(), q.getOptionMap());
	        if(!genericMaps.containsKey(q.getLanguageId())&& q.getGenericMap() != null && !q.getGenericMap().isEmpty())
	        	genericMaps.put(q.getLanguageId(), q.getGenericMap());
	    }

	    // Get OptionMap and GenericMap for preferred language or fallback
	    Map<String, String> optionMap = optionMaps.getOrDefault(request.getLanguageId(), optionMaps.getOrDefault(1L, Collections.emptyMap()));
	    Map<String, String> genericMap = genericMaps.getOrDefault(request.getLanguageId(), genericMaps.getOrDefault(1L, Collections.emptyMap()));

	    // MongoDB Aggregation for counting responses instead of looping in Java
	    MatchOperation matchStage;

	    Criteria defaultCriteria = new Criteria()
	            .and("isActive").is(true)
	            .and("surveyStatus").ne("Draft")
	            .and("questionResponse._id").in(surveyQuestionList); // Always apply these

	    if (request.getCommunityId() != null && !request.getCommunityId().trim().isEmpty()) {
	        if (request.getCountryName() != null && !request.getCountryName().trim().isEmpty()) {
	            // If both communityId and countryName are provided, use OR between them
	            matchStage = Aggregation.match(new Criteria().andOperator(
	                    defaultCriteria,
	                    new Criteria().orOperator(
	                            Criteria.where("communityId").in(request.getCommunityId()),
	                            Criteria.where("countryfromSurvey").is(request.getCountryName())
	                    )
	            ));
	        } else {
	            // Only communityId is provided
	            matchStage = Aggregation.match(new Criteria().andOperator(
	                    defaultCriteria,
	                    Criteria.where("communityId").in(request.getCommunityId())
	            ));
	        }
	    } else if (request.getCountryName() != null && !request.getCountryName().trim().isEmpty()) {
	        // Only countryName is provided
	        matchStage = Aggregation.match(new Criteria().andOperator(
	                defaultCriteria,
	                Criteria.where("countryfromSurvey").is(request.getCountryName())
	        ));
	    } else {
	        // No additional filters, just apply the default criteria
	        matchStage = Aggregation.match(defaultCriteria);
	    }
    UnwindOperation unwindStage = Aggregation.unwind("questionResponse");

	 // Then unwind the response.value array
	 UnwindOperation valueUnwindStage = Aggregation.unwind("questionResponse.response.value");

	 // Match stage to filter by the list of survey questions
	 MatchOperation filterStage = Aggregation.match(Criteria.where("questionResponse._id").in(surveyQuestionList));

	 // Group by the individual "questionResponse.response.value" to count each option
	 GroupOperation groupStage = Aggregation.group("questionResponse.response.value") // Group by individual response values
	         .count().as("count"); // Count the occurrences of each individual response

	    Aggregation aggregation = Aggregation.newAggregation(matchStage, unwindStage,valueUnwindStage , filterStage, groupStage);

	    List<Document> aggregationResults = mongoTemplate.aggregate(aggregation, "caseset_survey", Document.class).getMappedResults();

	    Map<String, Long> responseCountMap = new HashMap<>();
	    long overAllCounter = 0L;

	    for (Document result : aggregationResults) {
	        String responseValue = (String) result.get("_id");

	        if (responseValue == null || !optionMap.containsKey(responseValue)) {
	            continue; // Skip if responseValue is null or not present in optionMap
	        }

	        Long count = ((Number) result.get("count")).longValue();
	        responseCountMap.put(responseValue, count);
	        overAllCounter += count;
	    }


	    List<DisruptionResponse> response = new ArrayList<>();
	    for (Map.Entry<String, String> entry : optionMap.entrySet()) {
	        long count = responseCountMap.getOrDefault(entry.getKey(), 0L);
	        response.add(new DisruptionResponse(
	                genericMap.getOrDefault(entry.getKey(), entry.getValue()), 
	                entry.getKey(), 
	                count));
	    }

	    overAllResponse.setDisruptionResponse(response);

	    // Optimized count query for total surveys
	    Criteria criteria = new Criteria().and("isActive").is(true).and("surveyId").in(surveyId)
	    		.and("surveyStatus").ne("Draft");

        // Add condition for communityId and countryName dynamically
        if (request.getCommunityId() != null && !request.getCommunityId().trim().isEmpty() &&
            request.getCountryName() != null && !request.getCountryName().trim().isEmpty()) {
            criteria.orOperator(
                Criteria.where("communityId").is(request.getCommunityId()),
                Criteria.where("countryfromSurvey").is(request.getCountryName())
            );
        } else if (request.getCommunityId() != null && !request.getCommunityId().trim().isEmpty()) {
            criteria.and("communityId").is(request.getCommunityId());
        } else if (request.getCountryName() != null && !request.getCountryName().trim().isEmpty()) {
            criteria.and("countryfromSurvey").is(request.getCountryName());
        }
        // Group by userId to ensure uniqueness
        Query totalSurveyRaised = new Query(criteria);

        
	    surveyCounter.put("totalSurveyRaised", mongoTemplate.count(totalSurveyRaised, CaseSetSurvey.class));
	    surveyCounter.put("totalResponseSelected", overAllCounter);
	    overAllResponse.setCounter(surveyCounter);

	    return overAllResponse;
	}



	public Map<String, Long> getCountByCountry(DisruptionRequest request, UserDTO userDTO) {
		
		Query query = new Query(Criteria.where("commonIdentifier").is(request.getIdentifier()).and("isActive").is(true));

		List<SurveySectionQuestions> questions = mongoTemplate.find(query, SurveySectionQuestions.class);

		Set<Long> surveyId = questions.stream().map(SurveySectionQuestions::getSurveyId).collect(Collectors.toSet());

		// Base criteria that must always be applied

		// Base criteria that must always be applied
		Criteria baseCriteria = Criteria.where("isActive").is(true).and("surveyId").in(surveyId);

		// Build query filter using OR condition
		List<Criteria> criteriaList = new ArrayList<>();
		if (request.getCommunityId() != null) {
			criteriaList.add(Criteria.where("communityId").is(request.getCommunityId()));
		}
		if (request.getCountryName() != null) {
			criteriaList.add(Criteria.where("countryfromSurvey").is(request.getCountryName()));
		}

		Criteria finalCriteria = criteriaList.isEmpty() ? baseCriteria
				: baseCriteria.andOperator(new Criteria().orOperator(criteriaList.toArray(new Criteria[0])));
		MatchOperation matchStage = Aggregation.match(finalCriteria);

		// Grouping logic to consider both communityId and countryName
		GroupOperation groupStage = Aggregation.group("$countryfromSurvey", "$communityId").count().as("count");

		Aggregation aggregation = Aggregation.newAggregation(matchStage, groupStage);

		AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, "caseset_survey", Document.class);
		List<Document> groupedCases = results.getMappedResults();

		List<Document> countries;
		if(request.getIdentifier().equals("Interventions"))
				countries = mongoTemplate.getCollection("countries_iso").find()
					.into(new ArrayList<>());
		else
			countries = mongoTemplate.getCollection("mapped_community_country").find()
			.into(new ArrayList<>());
		Map<String, String> communityToIso = countries.stream()
				.collect(Collectors.toMap(doc -> doc.getString("communityId"), doc -> doc.getString("isocode")));

		Map<String, Long> caseCounts = new HashMap<>();

		for (Document doc : groupedCases) {
			Document idDoc = (Document) doc.get("_id"); // Extract the nested document
			String community = idDoc.getString("communityId");
			String country = idDoc.getString("countryfromSurvey");
			Long count = (long) doc.getInteger("count");

			String isoCode = country != null
					? countries.stream().filter(c -> c.getString("countryName").equals(country))
							.map(c -> c.getString("isocode")).findFirst().orElse(null)
					: communityToIso.get(community);

			if (isoCode != null) {
				caseCounts.put(isoCode, caseCounts.getOrDefault(isoCode, 0L) + count);
			}
		}

		return caseCounts;

	}

	public OverAllDisruptionResponse ageGenderResponse(DisruptionRequest request) {
		
	    Query query = new Query(Criteria.where("commonIdentifier").is("Disruption")
	            .and("isActive").is(true));

	        query.addCriteria(Criteria.where("communityId").in(request.getCommunityId()));

	    List<SurveySectionQuestions> questions = mongoTemplate.find(query, SurveySectionQuestions.class);

	    // Collect IDs in a single iteration
	    Set<Long> surveyId = new HashSet<>();
		
	    
	    for (SurveySectionQuestions q : questions) {
	        surveyId.add(q.getSurveyId());
	    }
	    
		// Step 1: Fetch the correct question ID based on identifier
		Query userQuery = new Query(Criteria.where("communityId").is(request.getCommunityId()));
		UserIndicatorQuestionLinking indicatorData = mongoTemplate.findOne(userQuery, UserIndicatorQuestionLinking.class);

		if (indicatorData == null) {
		    throw new IllegalArgumentException("No indicator found for community: " + request.getIdentifier());
		}

		// Extract correct question IDs
		boolean parentCheck = true ;
		Set<Long> registrationQuestionIds = new HashSet<>();
		Map<Integer, String> optionMap = new HashMap<>();
		for (UserIndicatorQuestionMapping mapping : indicatorData.getUserIndicatorQuestionMapping()) {
		    if (mapping.getIndicatorName().equalsIgnoreCase(request.getIdentifier())) {
		        for (UserIndicatorQuestions question : mapping.getIndicatorQuestionList()) {
		            Long questionId = (question.getParentQuestionId() == 0) ? question.getQuestionId() : question.getSubQuestionId();
		            parentCheck = (question.getParentQuestionId() == 0) ? true : false;
		            registrationQuestionIds.add(questionId);
		            break;
		        }
		    }
		}

		

		if (parentCheck) {
		    // Query registration_questions based on questionId
		    Query questionQuery = new Query(Criteria.where("questionId").in(registrationQuestionIds)
		    		.and("communityId").is(request.getCommunityId()).and("isActive").is(true).and("languageId").is(request.getLanguageId()));
		    RegistrationQuestions registrationQuestion = mongoTemplate.findOne(questionQuery, RegistrationQuestions.class);
		    
		    if (registrationQuestion != null) {
		        optionMap = registrationQuestion.getOptionMap();  // Assuming OptionMap is Map<Integer, String>
		    }
		} else {
		    // Query registration_dependent_questions based on questionId and subQuestionId
		    Query dependentQuestionQuery = new Query(Criteria.where("subQuestionId").in(registrationQuestionIds)
		    		.and("communityId").is(request.getCommunityId()).and("isActive").is(true).and("languageId").is(request.getLanguageId()));
		    RegistrationDependentQuestions dependentQuestion = mongoTemplate.findOne(dependentQuestionQuery, RegistrationDependentQuestions.class);
		    
		    if (dependentQuestion != null) {
		        optionMap = dependentQuestion.getOptionMap();  // Assuming OptionMap is Map<Integer, String>
		    }
		}
		
		if (registrationQuestionIds.isEmpty()) {
		    throw new IllegalArgumentException("No questions found for identifier: " + request.getIdentifier());
		}

		// Step 2: Aggregation with lookup and response filtering
		MatchOperation matchSurvey = Aggregation.match(
		        Criteria.where("surveyId").in(surveyId)
		        .and("surveyStatus").ne("Draft")
		                .and("isActive").is(true)
		                .and("communityId").is(request.getCommunityId())
		);

		// Lookup stage
		LookupOperation lookupRegColl = LookupOperation.newLookup()
		        .from("user_registrationInfo")
		        .localField("userId")
		        .foreignField("userId")
		        .as("RegColl");

		// Match to ensure RegColl is not empty
		MatchOperation matchRegCollNotEmpty = Aggregation.match(
		        Criteria.where("RegColl.0").exists(true)
		);

		// Unwind stages
		UnwindOperation unwindRegColl = Aggregation.unwind("RegColl");
		UnwindOperation unwindRegistrationInfo = Aggregation.unwind("RegColl.registrationInfoList.registrationInfo");

		List<AggregationOperation> aggregationStages = new ArrayList<>(
		        Arrays.asList(matchSurvey, lookupRegColl, matchRegCollNotEmpty, unwindRegColl, unwindRegistrationInfo)
		);

		// Conditional Unwind & Match based on `parentCheck`
		if (parentCheck) {
		    // Unwind `response` under `registrationInfo`
		    aggregationStages.add(Aggregation.unwind("RegColl.registrationInfoList.registrationInfo.response"));
		    aggregationStages.add(Aggregation.match(
		            Criteria.where("RegColl.registrationInfoList.registrationInfo.questionId").in(registrationQuestionIds)
		    ));
		} else {
		    // Unwind `dependentQuestionsList`
		    aggregationStages.add(Aggregation.unwind("RegColl.registrationInfoList.registrationInfo.dependentQuestionsList"));
		    aggregationStages.add(Aggregation.unwind("RegColl.registrationInfoList.registrationInfo.dependentQuestionsList.response"));
		    aggregationStages.add(Aggregation.match(
		            Criteria.where("RegColl.registrationInfoList.registrationInfo.dependentQuestionsList.questionId").in(registrationQuestionIds)
		    ));
		}

		// Group by response and count occurrences
		aggregationStages.add(Aggregation.group("RegColl.registrationInfoList.registrationInfo.response").count().as("count"));

		// Build and execute aggregation
		Aggregation aggregation = Aggregation.newAggregation(aggregationStages);

			// Execute aggregation
			List<DBObject> aggregationResults = mongoTemplate.aggregate(aggregation, "caseset_survey", DBObject.class).getMappedResults();

			// Step 3: Process results
			Map<String, Long> responseCountMap = new HashMap<>();
			for (DBObject result : aggregationResults) {
			    String responseValue = (String) result.get("_id");
			    if (responseValue == null) continue;

			    Long count = ((Number) result.get("count")).longValue();
			    responseCountMap.put(responseValue, count);
			}

			// Step 4: Convert to OverAllDisruptionResponse
			List<DisruptionResponse> responseList = new ArrayList<>();
			for (Map.Entry<Integer, String> entry : optionMap.entrySet()) {
			    long count = responseCountMap.getOrDefault(entry.getKey().toString(), 0L);
			    responseList.add(new DisruptionResponse(
			            entry.getValue(),  // Using only optionMap values
			            entry.getKey().toString(),
			            count));
			}

			OverAllDisruptionResponse overAllResponse = new OverAllDisruptionResponse();
			overAllResponse.setDisruptionResponse(responseList);
			return overAllResponse;

	}
	
	 public List<Map<String, Object>> pledgeQuestionResponse(DisruptionRequest request) {
	        // Step 1: Fetch all valid questions
		 Criteria questionCriteria = Criteria.where("commonIdentifier")
				    .in("Interventions", "Outcomes", "Investments", "Response")
				    .and("languageId").is(request.getLanguageId() != null ? request.getLanguageId() : 1);

				List<Document> questions = mongoTemplate.find(
				    Query.query(questionCriteria),
				    Document.class,
				    "survey_section_questions"
				);

				// Extract surveyIds from the question documents
				Set<Long> surveyIds = questions.stream()
					    .map(doc -> doc.get("surveyId", Long.class)) // Adjusted for Long type
					    .collect(Collectors.toSet());
				Set<Long> questionIds = questions.stream()
					    .map(doc -> doc.get("surveySectionQuestionId", Long.class)) // Adjusted for Long type
					    .collect(Collectors.toSet());
				// Step 2: Build aggregation with $match for surveyId
				MatchOperation matchSurveyIds = Aggregation.match(Criteria.where("surveyId").in(surveyIds));
				UnwindOperation unwind = Aggregation.unwind("questionResponse");
				MatchOperation matchQuestionIds = Aggregation.match(Criteria.where("questionResponse._id").in(questionIds));
				UnwindOperation unwindResponse =Aggregation.unwind("questionResponse.response.value");
				GroupOperation group = Aggregation.group(
				    Fields.from(
				        Fields.field("questionId", "questionResponse._id"),
				        Fields.field("optionKey", "questionResponse.response.value")
				    )
				).count().as("count");

				Aggregation aggregation = Aggregation.newAggregation(
				    matchSurveyIds,
				    unwind,matchQuestionIds,unwindResponse,
				    group
				);

				AggregationResults<Document> aggResults = mongoTemplate.aggregate(
				    aggregation,
				    "caseset_survey",
				    Document.class
				);

	            List<Document> aggDocs = aggResults.getMappedResults();

	            // Step 3: Build a map of questionId -> optionKey -> count
	            Map<Long, Map<String, Integer>> responseMap = new HashMap<>();
	            for (Document doc : aggDocs) {
	                Document id = (Document) doc.get("_id");
	                if (id == null) continue;

	                Long questionId =  id.get("questionId", Long.class);
	                String optionKey = id.getString("optionKey");
	                int count = doc.getInteger("count", 0);

	                responseMap.computeIfAbsent(questionId, k -> new HashMap<>()).put(optionKey, count);
	            }

	            // Step 4: Merge with full optionMap and set default counts
	            List<Map<String, Object>> finalResult = new ArrayList<>();
	            for (Document question : questions) {
	                Long questionId =  question.get("surveySectionQuestionId", Long.class);
	                String questionName = question.getString("commonIdentifier"); // Or change field name accordingly

	                Map<String, String> optionMap = (Map<String, String>) question.get("optionMap");
	                Map<String, Integer> optionCount = responseMap.getOrDefault(questionId, new HashMap<>());

	                Map<String, Integer> completeCounts = new LinkedHashMap<>();
	                for (Map.Entry<String, String> entry : optionMap.entrySet()) {
	                    String optKey = entry.getKey();
	                    completeCounts.put(entry.getValue(), optionCount.getOrDefault(optKey, 0));
	                }

	                Map<String, Object> resultObj = new LinkedHashMap<>();
	                resultObj.put(questionName, completeCounts);
	                finalResult.add(resultObj);
	            }

	            return finalResult;
	        }
}
