package com.dure.imonitor.user.service.impl;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.ConditionalOperators.when;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationOptions;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators.Eq;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.LookupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import com.dure.imonitor.user.dto.CommunityAggregationResponse;
import com.dure.imonitor.user.dto.CommunityQuestionAggregationRequest;
import com.dure.imonitor.user.dto.ResponseCount;
import com.dure.imonitor.user.request.UserMetricsRequest;
import com.dure.imonitor.user.response.UserMetricsResponse;
import com.dure.imonitor.user.service.IntegratedCssService;

@Service
public class IntegratedCssServiceImpl implements IntegratedCssService{
	
	@Autowired
	 private  MongoTemplate mongoTemplate;

	    private static final String USERS_COLLECTION = "user";
	    private static final String CASES_COLLECTION = "caseset_service";
	    private static final String REG_COLLECTION   = "user_registrationInfo";
	    private static final String QUEST_COLLECTION = "registration_questions"; // <-- NEW


	    public UserMetricsResponse getUserMetrics(UserMetricsRequest request) {
	        List<String> communityIds = request.getCommunityIds();
	        if (communityIds == null || communityIds.isEmpty()) {
	            return emptyResponse();
	        }

	        Totals userTotals = aggregateUserTotals(communityIds);
	        long resolvedCases = aggregateResolvedCases(communityIds);

	        UserMetricsResponse resp = new UserMetricsResponse();
	        resp.setOnboardedCount(userTotals.onboarded);
	        resp.setRegisteredCount(userTotals.registered);
	        resp.setResolvedCaseCount(resolvedCases);
	        return resp;
	    }

	    private static UserMetricsResponse emptyResponse() {
	        UserMetricsResponse r = new UserMetricsResponse();
	        r.setOnboardedCount(0);
	        r.setRegisteredCount(0);
	        r.setResolvedCaseCount(0);
	        return r;
	    }

	    private static class Totals {
	        long onboarded;
	        long registered;
	    }

	    /** Onboarded = GuestUser + Applicant; Registered = Applicant only */
	    private Totals aggregateUserTotals(List<String> communityIds) {
	        Criteria matchCriteria = Criteria.where("communityId").in(communityIds)
	                .and("isActive").is(true)
	                .and("roleType").in("GuestUser", "Applicant");

	        MatchOperation match = match(matchCriteria);

	        GroupOperation group = group()
	                .count().as("onboarded")
	                .sum(when(Eq.valueOf("$roleType").equalToValue("Applicant")).then(1).otherwise(0))
	                .as("registered");

	        Aggregation agg = newAggregation(match, group);
	        Document doc = mongoTemplate.aggregate(agg, USERS_COLLECTION, Document.class).getUniqueMappedResult();

	        Totals t = new Totals();
	        if (doc != null) {
	            t.onboarded = numberToLong(doc.get("onboarded"));
	            t.registered = numberToLong(doc.get("registered"));
	        }
	        return t;
	    }

	    /** Resolved cases where caseStatus.status = "Resolved" */
	    private long aggregateResolvedCases(List<String> communityIds) {
	        Criteria matchCriteria = Criteria.where("communityId").in(communityIds)
	                .and("isActive").is(true)
	                .and("caseStatus.status").is("Resolved");

	        MatchOperation match = match(matchCriteria);
	        GroupOperation group = group().count().as("resolvedCases");

	        Aggregation agg = newAggregation(match, group);
	        Document doc = mongoTemplate.aggregate(agg, CASES_COLLECTION, Document.class).getUniqueMappedResult();

	        return numberToLong(doc == null ? null : doc.get("resolvedCases"));
	    }

	    private static long numberToLong(Object value) {
	        if (Objects.isNull(value)) return 0L;
	        if (value instanceof Number) return ((Number) value).longValue();
	        try {
	            return Long.parseLong(String.valueOf(value));
	        } catch (Exception e) {
	            return 0L;
	        }
	    }
	    
	    
	    @Override
	    public CommunityAggregationResponse aggregateResponseCaseCounts(CommunityQuestionAggregationRequest req) {

	        Map<String, List<Long>> questionIdsByCommunity =
	                fetchQuestionIdsFromQuestions(req.communityIds(), req.commonIdentifier());
	        System.out.println("+++++++"+questionIdsByCommunity);

	        Map<String, Map<String, Long>> result = new LinkedHashMap<>();
	        for (String communityId : questionIdsByCommunity.keySet()) {
	            Map<String, Long> responseCounts = new LinkedHashMap<>();
	            for (Long qid : questionIdsByCommunity.getOrDefault(communityId, List.of())) {
	                List<ResponseCount> rows = runAggregationForCommunityAndQuestion(communityId, qid);
	                for (ResponseCount row : rows) {
	                    responseCounts.merge(row.response(), row.totalCases(), Long::sum);
	                }
	            }
	            result.put(communityId, responseCounts);
	        }

	        return new CommunityAggregationResponse(result);
	    }

	    private Map<String, List<Long>> fetchQuestionIdsFromQuestions(List<String> communityIds, String commonIdentifier) {
	        Aggregation agg = Aggregation.newAggregation(
	                Aggregation.match(Criteria.where("communityId").in(communityIds)
	                        .and("commonIdentifier").is(commonIdentifier) .and("isActive").is(true)),
	                Aggregation.group("communityId").addToSet("questionId").as("questionIds"),
	                Aggregation.project().and("_id").as("communityId").and("questionIds").as("questionIds")
	        );

	        List<org.bson.Document> docs =
	                mongoTemplate.aggregate(agg, QUEST_COLLECTION, org.bson.Document.class).getMappedResults();

	        Map<String, List<Long>> out = new LinkedHashMap<>();
	        for (org.bson.Document d : docs) {
	            String cid = d.getString("communityId");
	            @SuppressWarnings("unchecked")
	            List<Number> raw = (List<Number>) d.get("questionIds");
	            List<Long> qids = raw == null ? List.of() : raw.stream().map(Number::longValue).toList();
	            out.put(cid, qids);
	        }
	        for (String cid : communityIds) out.putIfAbsent(cid, List.of());
	        return out;
	    }

	    private List<ResponseCount> runAggregationForCommunityAndQuestion(String communityId, Long questionId) {

	        List<AggregationOperation> ops = new ArrayList<>();

	        ops.add(Aggregation.match(Criteria.where("communityId").is(communityId).and("isActive").is(true)));

	        ops.add((AggregationOperation) context -> new Document("$lookup",
	                new Document("from", REG_COLLECTION)
	                        .append("localField", "_id")
	                        .append("foreignField", "userId")
	                        .append("as", "reg")
	        ));

	        ops.add(Aggregation.unwind("reg"));

	        ops.add(Aggregation.unwind("reg.registrationInfoList.registrationInfo"));

	        ops.add(Aggregation.match(new Criteria().andOperator(
	                Criteria.where("reg.registrationInfoList.registrationInfo.questionId").is(questionId),
	                Criteria.where("reg.registrationInfoList.registrationInfo.response.0").ne(null)
	        )));

	        ops.add(LookupOperation.newLookup()
	                .from(CASES_COLLECTION)
	                .localField("_id")
	                .foreignField("userId")
	                .as("cases"));

	        ops.add(Aggregation.match(Criteria.where("$expr").is(new Document("$gt", List.of(new Document("$size", "$cases"), 0)) )
	        ));

	        ops.add(Aggregation.unwind("reg.registrationInfoList.registrationInfo.response"));

	        ops.add(new AggregationOperation() {
	            @Override
	            public Document toDocument(org.springframework.data.mongodb.core.aggregation.AggregationOperationContext context) {
	                Document proj = new Document();
	                proj.append("responseId", "$reg.registrationInfoList.registrationInfo.response");
	                proj.append("optionMap", "$reg.registrationInfoList.registrationInfo.optionMap");
	                proj.append("casesCount", new Document("$size", new Document("$ifNull", List.of("$cases", List.of()))));
	                return new Document("$project", proj);
	            }
	        });

	        ops.add(new AggregationOperation() {
	            @Override
	            public Document toDocument(org.springframework.data.mongodb.core.aggregation.AggregationOperationContext context) {
	                return new Document("$addFields",
	                        new Document("optionArray", new Document("$objectToArray", new Document("$ifNull", List.of("$optionMap", new Document())))));
	            }
	        });

	        ops.add(new AggregationOperation() {
	            @Override
	            public Document toDocument(org.springframework.data.mongodb.core.aggregation.AggregationOperationContext context) {
	                Document filter = new Document("input", "$optionArray")
	                        .append("as", "opt")
	                        .append("cond", new Document("$eq", List.of("$$opt.k", new Document("$toString", "$responseId"))));
	                return new Document("$addFields", new Document("filtered", new Document("$filter", filter)));
	            }
	        });

	        ops.add(new AggregationOperation() {
	            @Override
	            public Document toDocument(org.springframework.data.mongodb.core.aggregation.AggregationOperationContext context) {
	                Document let = new Document("first", new Document("$arrayElemAt", List.of("$filtered", 0)));
	                Document in = new Document("$ifNull", List.of("$$first.v", "$responseId"));
	                return new Document("$addFields",
	                        new Document("responseLabel", new Document("$let", new Document("vars", let).append("in", in)))
	                );
	            }
	        });

	        ops.add(Aggregation.group("responseLabel").sum("casesCount").as("totalCases"));

	        ops.add(Aggregation.project()
	                .and("_id").as("response")
	                .and("totalCases").as("totalCases")
	                .andExclude("_id")
	        );

	        ops.add(Aggregation.sort(Sort.by(Sort.Direction.DESC, "totalCases")));

	        Aggregation pipeline = Aggregation.newAggregation(ops)
	                .withOptions(AggregationOptions.builder().allowDiskUse(true).build());

	        return mongoTemplate.aggregate(pipeline, "user", ResponseCount.class).getMappedResults();
	    }

}
 