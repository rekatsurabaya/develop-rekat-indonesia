package com.dure.imonitor.cases.repos;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.pojo.OptionCount;
import com.mongodb.BasicDBObject;

@Repository
public interface CaseSetSurveyRepository extends MongoRepository<CaseSetSurvey, Long> {

	List<CaseSetSurvey> findByIdOrSectionRefId(Long id, Long sectionRefId);
	
	List<CaseSetSurvey> findByCommunityIdAndLanguageId(String communityId, Long languageId);

	CaseSetSurvey findByIdAndLanguageId(Long caseId, Long languageId);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndUserId(String communityId, Long languageId, Long userId);

	Long countByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	Long countByCommunityIdAndLanguageIdAndCreatedDateBetween(String communityId, Long languageId, Date from, Date to);
	
	Long countByCommunityIdAndSurveyIdAndLanguageId(String communityId, Long surveyId, Long languageId);
	
	@Aggregation(pipeline = {
			"{ $unwind: { 'path': '$questionResponse'} }",
			"{ $match: { 'communityId': ?0, 'surveyId': ?1, 'sectionId': ?2, 'languageId': ?3, 'questionResponse._id' : ?4, 'questionResponse.response.value': ?5}}",
			"{$count: 'count'}"
			})
	OptionCount countBySurveyIdAndSectionIdAndLanguageIdAndQuestionResponseQuestionIdAndQuestionResponseResponseValue(String communityId, Long surveyId, Long sectionId, Long languageId, Long questionId, String optionSelectedId);

	Long countByCommunityIdAndLanguageIdAndSubmissionTypeId(String communityId, Long languageId, Long submissionTypeId);

	@Aggregation(pipeline = {
			"{ $unwind: { 'path': '$questionResponse'} }",
			"{ $match: { 'communityId': ?0, 'surveyId': ?1, 'sectionId': ?2, 'languageId': ?3, 'questionResponse._id' : ?4} }",
			"{ $unwind: { 'path': '$questionResponse.dependentQuestionResponse'} }",
			"{ $match: { 'questionResponse.dependentQuestionResponse._id': ?5, 'questionResponse.dependentQuestionResponse.response.value': ?6} }",
			"{ $count: 'count'}"
			})
	OptionCount countBySectionDependentQuestionResponseIdAndDependentQuestionResponseResponseValue(String communityId, Long surveyId, Long sectionId, Long languageId, Long questionId, Long dependentQuestionId, String optionSelectedId);

	CaseSetSurvey findByCommunityIdAndSnatchbotUserId(String communityId,String snatchbotUserId);

	CaseSetSurvey findFirstByCommunityIdAndSnatchbotUserIdOrderByIdDesc(String communityId, String snatchbotUserId);


	boolean existsByCommunityId(String communityId);

	Long countByCommunityId(String communityId);

	Long countByCommunityIdAndSurveyId(String communityId, Long surveyId);

	Long countByCommunityIdAndSurveyIdAndCommunicationDetails_Channel(String communityId, Long surveyId,
			String channelShortName);

	List<CaseSetSurvey> findByCommunityIdAndUserId(String communityId, Long userId);

	Long countByCommunityIdAndUserId(String communityId, Long userId);

	Long countByCommunityIdAndUserIdAndSurveyId(String communityId, Long userId, Long surveyId);
	
	List<CaseSetSurvey> findByCommunityId(String communityId);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueOrderBySurveyIdAsc(String communityId, Long languageId);

	List<CaseSetSurvey> findByServiceType(String surveyType);

	Optional<CaseSetSurvey> findByFromNumberAndSurveyFromAndServiceType(String fromNumber, String surveyFrom, String serviceType);

	List<CaseSetSurvey> findByCommunityIdAndIsActiveTrue(String communityId);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrue(String communityId, Long languageId);

	boolean existsByCommunityIdAndUserId(String communityId, Long userId);

	List<CaseSetSurvey> findByCommunityIdAndUserIdAndIsActiveTrue(String communityId, Long userId);
	
	Optional<CaseSetSurvey> findByFromNumberAndServiceType(String fromNumber,
			String surveyType);

	List<CaseSetSurvey> findByServiceTypeAndCommunityIdAndSectionIdAndSurveyId(String surveyType, String communityId,
			Long sectionId, Long caseSurveyId);

	Optional<CaseSetSurvey> findByFromNumberAndServiceTypeAndCommunityIdAndSectionIdAndSurveyId(
			String fromNumber, String surveyType, String communityId, Long sectionId, Long surveyId);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndSocialUID(String communityId, Long languageId,
			String socialUID);
	

	List<CaseSetSurvey> findByFromNumberAndServiceTypeAndSurveyStatus(String fromNumber,
			String surveyType, String surveyStatus);

	List<CaseSetSurvey> findByCommunityIdAndSocialUIDAndIsActiveTrue(String communityId, String socialUID);

	List<CaseSetSurvey> findBySurveyId(Long surveyId);

	boolean existsByCommunityIdAndLanguageIdAndSurveyIdAndSectionIdAndIsActiveTrue(String communityId,
			Long languageId, Long surveyId, Long sectionId);

	CaseSetSurvey findByCommunityIdAndLanguageIdAndSurveyIdAndSectionIdAndIsActiveTrue(String communityId,
			Long languageId, Long surveyId, Long sectionId);

	boolean existsByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveTrue(String communityId, Long languageId,
			Long surveyId);
	Optional<CaseSetSurvey> findByCommunityIdAndLanguageIdAndFromNumberAndServiceTypeAndSurveyStatus(
			String communityId, Long languageId, String fromNumber, String surveyType, String surveyStatus);



	Optional<CaseSetSurvey> findByCommunityIdAndSectionIdAndSurveyIdAndLanguageIdAndFromNumberAndServiceTypeAndSurveyStatus(
			String communityId, Long serviceId, Long surveyId, Long languageId, String fromNumber, String surveyType,
			String surveyStatus);

	List<CaseSetSurvey> findByFromNumberAndServiceTypeAndSurveyStatusAndLanguageId(String fromNumber, String surveyType,
			String surveyStatus, Long l);

	List<CaseSetSurvey> findByCommunityIdAndSocialUIDAndIsActiveTrueAndUserIdIsNotNull(String communityId,
			String socialUID);

	List<CaseSetSurvey> findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByIdDesc(String communityId);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndUserIdNotNull(String communityId,
			Long languageId);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndUserIdNotNullOrderBySurveyIdAsc(
			String communityId, Long languageId);

	List<CaseSetSurvey> findByFromNumberAndSurveyStatusAndLanguageId(String fromNumber, String surveyStatus, long l);

	List<CaseSetSurvey> findBySurveyIdIn(List<Long> activeSurveyIdsList);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInOrderBySurveyIdAsc(String communityId,
			Long languageId, List<Long> activeSurveyIdsList);
	
	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndCreatedDateBetweenOrderBySurveyIdAsc(String communityId,
			Long languageId, List<Long> activeSurveyIdsList,Date from,Date to);

	List<CaseSetSurvey> findByFromNumber(String string);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyStatusIsNullOrderBySurveyIdAsc(
			String communityId, Long languageId);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyStatusOrderBySurveyIdAsc(
			String communityId, Long languageId, String status);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyStatusNotInOrderBySurveyIdAsc(
			String communityId, Long languageId, List<String> surveyStatus);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusIsNullOrderBySurveyIdAsc(
			String communityId, Long languageId, List<Long> activeSurveyIds);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusOrderBySurveyIdAsc(
			String communityId, Long languageId, List<Long> activeSurveyIds, String string);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusNotInOrderBySurveyIdAsc(
			String communityId, Long languageId, List<Long> activeSurveyIdsList, List<String> surveyStatusList);

	List<CaseSetSurvey> findByCommunityIdAndIsActiveTrueAndUserIdNotNullAndCreatedDateBetweenOrderByIdDesc(String communityId,
			Date from, Date to);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusNotInAndCreatedDateBetweenOrderBySurveyIdAsc(
			String communityId, Long languageId, List<Long> activeSurveyIdsList, List<String> surveyStatusList,
			Date from, Date to);

	List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusAndCreatedDateBetweenOrderBySurveyIdAsc(
			String communityId, Long languageId, List<Long> activeSurveyIdsList, String string, Date from, Date to);

	List<CaseSetSurvey> findByFromNumberAndSurveyStatusAndLanguageIdAndCommunityIdAndSurveyIdAndSectionIdAndIsActiveIsTrue(
			String fromNumber, String surveyStatus, long l, String communityId, Long caseSurveyId, Long sectionId);

	List<CaseSetSurvey> findByCommunityIdAndIsActiveTrueAndUserIdNotNull(String communityId);

	CaseSetSurvey findByFromNumberAndId(String from, Long surveyId);

	List<CaseSetSurvey> findByCommunityIdAndUserIdInAndIsActiveTrue(String communityId, List<Long> user);

	

Long countByCommunityIdAndSurveyIdAndIsActiveTrue(String communityId, Long surveyId);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndIsActiveTrue(String communityId, Long surveyId);

Long countByCommunityIdAndSurveyIdAndHealthWorkerIdAndIsActiveTrue(String communityId, Long surveyId,
		Long healthworkerId);



List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndHealthWorkerIdAndIsActiveTrue(String communityId, Long surveyId,
		Long healthworkerId);

Long countByCommunityIdAndSurveyIdInAndHealthWorkerIdAndIsActiveTrue(String communityId, List<Long> surveyId,
		Long healthworkerId);



Long countByCommunityIdAndUserIdInAndIsActiveTrue(String communityId, Set<Long> userIds);


List<CaseSetSurvey> findByCommunityIdAndUserIdIn(String communityId, Set<Long> userId);

@Override
boolean existsById(Long id);

List<CaseSetSurvey> findBySurveyStatusAndIsActive(String string, boolean b);

List<CaseSetSurvey> findByCommunityIdAndIsActiveIsTrueAndUserIdNotNullAndCreatedDateBetweenOrderByIdDesc(
		String communityId, Date from, Date to);

List<CaseSetSurvey> findByCommunityIdAndUserIdNotNullAndIsActiveIsTrueOrderByIdDesc(String communityId);

List<CaseSetSurvey> findBySectionRefId(Long sectionRefId);

List<CaseSetSurvey> findBySectionRefIdOrderBySectionIdAsc(Long sectionRefId);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndHealthWorkerIdAndIsActiveTrueAndIsEdittedTrue(String communityId,
		Long surveyId, Long healthworkerId);

List<CaseSetSurvey> findByCommunityIdAndUserIdInAndIsActiveTrue(String communityId, Set<Long> userId);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndSectionIdAndIsActiveTrue(String communityId, Long surveyId,
		Long sectionId);


List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndIsActiveTrueAndCreatedDateBetween(String communityId, Long surveyId,Date from,Date to);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndUserIdAndIsActiveTrueAndCreatedDateBetween(String communityId,
		Long surveyId, Long userId, Date beforeDate, Date today);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndUserIdAndIsActiveTrue(String communityId, Long surveyId,
		Long userId);

List<CaseSetSurvey> findByCommunityIdAndUserIdAndIsActiveTrueOrderByLastModifiedDateAsc(String communityId, Long id);

List<CaseSetSurvey> findByCommunityIdAndUserIdAndSurveyIdInAndIsActiveTrueOrderByLastModifiedDateAsc(String communityId,
		Long id, List<Long> remainderSurveyId);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndIsActiveTrueAndCreatedDateBetweenOrderByCreatedDate(
		String communityId, Long surveyId, Date startDate, Date endDate);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdNotAndIsActiveTrueAndCreatedDateBetween(String communityId,
		Long surveyId, Date startDate, Date endDate);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndUserIdNotNullAndIsActiveIsTrueOrderByIdDesc(String communityId,
		Long surveyId);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndIsActiveIsTrueAndUserIdNotNullAndCreatedDateBetweenOrderByIdDesc(
		String communityId, Long surveyId, Date from, Date to);

List<CaseSetSurvey> findByCommunityIdAndLanguageIdAndUserIdNotNullAndIsActiveIsTrueOrderByIdDesc(String communityId,
		Long languageId);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndIsActiveIsTrueAndUserIdNotNull(String communityId, long l);



List<CaseSetSurvey> findByCommunityIdAndIsActiveTrueAndNearmeCaseIdDetails_IdIn(String communityId, Set<Long> keySet);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdInAndIsActiveIsTrueAndUserIdNotNullAndCreatedDateBetweenOrderByIdDesc(
		String communityId, List<Long> surveyIds, Date from, Date to);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdInAndUserIdNotNullAndIsActiveIsTrueOrderByIdDesc(String communityId,
		List<Long> surveyIds);

List<CaseSetSurvey> findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenAndSurveyIdIn(String communityId,
		 Date startDate, Date date, List<Integer> asList);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdInAndIsActiveIsTrueAndUserIdNotNullAndCreatedDateBetweenOrderByCreatedDateDesc(
		String communityId, List<Long> surveyIds, Date from, Date to);

List<CaseSetSurvey> findByCommunityIdAndIsActiveIsTrueAndUserIdNotNullAndCreatedDateBetweenOrderByCreatedDateDesc(
		String communityId, Date from, Date to);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdInAndUserIdNotNullAndIsActiveIsTrueOrderByCreatedDateDesc(
		String communityId, List<Long> surveyIds);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdInAndIsActiveIsTrueAndUserIdNotNullAndCreatedDateBetweenOrderByCreatedDateDesc(
		String communityId, Long surveyId, Date from, Date to);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndUserIdNotNullAndIsActiveIsTrueOrderByCreatedDateDesc(
		String communityId, Long surveyId);

List<CaseSetSurvey> findByCommunityIdAndUserIdNotNullAndIsActiveIsTrueOrderByCreatedDateDesc(String communityId);

List<CaseSetSurvey> findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByCreatedDateDesc(String communityId);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndIsActiveIsTrueAndUserIdNotNullAndCreatedDateBetweenOrderByCreatedDateDesc(
		String communityId, Long surveyId, Date from, Date to);

List<CaseSetSurvey> findByCommunityIdAndIsActiveIsTrueAndSurveyIdIn(String communityId, List<Integer> asList);


@Aggregation(pipeline=
{
	"{ $match: { 'communityId': ?0,'isActive':true,'healthWorkerId':{$ne:null}}}",
	"{$group:{'_id': {},'healthWorkerIds': {$addToSet: '$healthWorkerId'}}}"
})
List<BasicDBObject> getUniqueHealthWorkerCount(String communityId);

CaseSetSurvey findTopByHealthWorkerIdAndIsActiveTrue(Long heathWorkerId);

CaseSetSurvey findTopByHealthWorkerIdAndIsActiveTrueOrderByIdDesc(Long heathWorkerId);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndUserIdNotNullAndIsActiveIsTrueAndSurveyStatusNotOrderByIdDesc(
		String communityId, Long surveyId, String surveyStatus);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdInAndUserIdNotNullAndIsActiveIsTrueAndSurveyStatusNotOrderByIdDesc(
		String communityId, List<Long> surveyIds, String surveyStatus);

List<CaseSetSurvey> findByCommunityIdAndIsActiveIsTrueAndUserIdNotNullAndSurveyStatusNotAndCreatedDateBetweenOrderByIdDesc(
		String communityId, Date from, Date to, String surveyStatus);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndIsActiveIsTrueAndUserIdNotNullAndSurveyStatusNotAndCreatedDateBetweenOrderByIdDesc(
		String communityId, Long surveyId, Date from, Date to, String surveyStatus);

List<CaseSetSurvey> findByCommunityIdAndSurveyIdInAndIsActiveIsTrueAndUserIdNotNullAndSurveyStatusNotAndCreatedDateBetweenOrderByIdDesc(
		String communityId, List<Long> surveyIds, Date from, Date to, String surveyStatus);


List<CaseSetSurvey> findByCommunityIdAndSurveyIdAndIsActiveTrueOrderByCreatedDateDesc(String communityId,
		Long surveyId);

Long countByCommunityIdAndIsActiveTrueAndUserIdNotNull(String communityId);





	
}
