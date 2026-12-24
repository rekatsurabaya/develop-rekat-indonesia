package com.dure.imonitor.cases.repos;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetProjection;
import com.dure.imonitor.cases.pojo.OptionCount;
import com.dure.imonitor.cases.response.CaseListDetailsForService;
import com.fasterxml.jackson.databind.JsonNode;
import com.mongodb.BasicDBObject;

@Repository
public interface CaseSetServiceRepository extends MongoRepository<CaseSetForService, Long> {

	List<CaseSetForService> findByCommunityIdAndLanguageId(String communityId, Long languageId);

	CaseSetForService findByIdAndLanguageId(Long caseId, Long languageId);

	Long countByCommunityIdAndLanguageIdAndCreatedDateBetween(String communityId, Long languageId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndUserId(String communityId, Long languageId, Long userId);

	boolean existsByIdAndCommunityId(long caseSetId, String communityId);

	CaseSetForService findByIdAndCommunityId(long caseSetId, String communityId);
	
	List<CaseSetForService> findByCommunityIdOrderByServiceId(String communityId);
	
	List<CaseSetForService> findByCommunityId(String communityId);

	List<CaseSetForService> findByCommunityIdAndCaseStatus_StatusOrderById(String communityId, String status);
	
	Long countByCommunityIdAndLanguageIdAndServiceIdAndUserIdAndCaseStatusStatus(String communityId, Long languageId, Long serviceId, Long userId, String status);

	List<CaseSetForService> findByCommunityIdAndServiceId(String communityId, Long serviceId);

	boolean existsByCommunityId(String communityId);

	List<CaseSetForService> findByCommunityIdAndLocationDetails_CountryIn(String communityId, List<String> country);

	List<CaseSetForService> findByCommunityIdAndLocationDetails_CountryInAndLocationDetails_ProvinceIn(
			String communityId, List<String> country, List<String> province);

	List<CaseSetForService> findByCommunityIdAndLocationDetails_CountryInAndLocationDetails_ProvinceInAndLocationDetails_DistrictIn(
			String communityId, List<String> country, List<String> province, List<String> district);

	List<CaseSetForService> findByCommunityIdAndLocationDetails_ProvinceIn(String communityId, List<String> province);

	List<CaseSetForService> findByCommunityIdAndLocationDetails_ProvinceInAndLocationDetails_DistrictIn(
			String communityId, List<String> province, List<String> district);

	List<CaseSetForService> findByCommunityIdAndLocationDetails_DistrictIn(String communityId, List<String> district);
	
	Long countByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	@Aggregation(pipeline = {
			"{ $unwind: { 'path': '$questionResponse'} }",
			"{ $match: { 'communityId': ?0, 'serviceId': ?1, 'languageId': ?2, 'questionResponse._id' : ?3, 'questionResponse.response.value': ?4}}",
			"{$count: 'count'}"
			})
	OptionCount countByServiceIdAndLanguageIdAndQuestionResponseQuestionIdAndQuestionResponseResponseValue(String communityId, Long serviceId, Long languageId, Long questionId, String optionSelectedId);

	Long countByCommunityIdAndServiceIdAndLanguageId(String communityId, Long serviceId, Long languageId);
	
	Long countByCommunityIdAndLanguageIdAndCaseStatusId(String communityId, Long languageId, Integer caseStatusId);

	@Aggregation(pipeline = {
			"{ $unwind: { 'path': '$questionResponse'} }",
			"{ $match: { 'communityId': ?0, 'serviceId': ?1, 'languageId': ?2, 'questionResponse._id' : ?3} }",
			"{ $unwind: { 'path': '$questionResponse.dependentQuestionResponse'} }",
			"{ $match: { 'questionResponse.dependentQuestionResponse._id': ?4, 'questionResponse.dependentQuestionResponse.response.value': ?5} }",
			"{ $count: 'count'}"
			})
	OptionCount countByServiceDependentQuestionResponseIdAndDependentQuestionResponseResponseValue(String communityId, Long serviceId, Long languageId, Long questionId, Long dependentQuestionId, String optionSelectedId);

	boolean existsByCommunityIdAndId(String communityId, Long caseSetId);

	boolean existsByCommunityIdAndServiceId(String communityId, Long serviceId);

	Long countByCommunityId(String communityId);

	Long countByCommunityIdAndServiceId(String communityId, Long serviceId);

	Long countByCommunityIdAndServiceIdAndCommunicationDetails_Channel(String communityId, Long serviceId,
			String channelShortName);

	boolean existsByCommunityIdAndCaseStatus_Status(String communityId, String status);

	Long countByCommunityIdAndServiceIdAndCaseStatus_Status(String communityId, Long serviceId, String status);

	Long countByCommunityIdAndServiceIdAndCaseStatus_StatusAndCommunicationDetails_Channel(String communityId, Long serviceId,
			String status, String channelShortName);

	List<CaseSetForService> findByCommunityIdAndUserId(String communityId, Long userId);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrue(String communityId);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndUserIdAndIsActiveIsTrue(String communityId,
			Long languageId, Long userId);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveIsTrue(String communityId, Long languageId);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveTrueOrderByServiceIdAsc(String communityId, long languageId);

	boolean existsByCommunityIdAndUserId(String communityId,long userId);

	List<CaseSetForService> findByCommunityIdAndUserIdAndIsActiveTrue(String communityId, long userId);
	Optional<CaseSetForService> findByFromNumberAndServiceFromAndServiceTypeAndIsActiveTrue(String fromNumber, String serviceFrom,
			String serviceType);

	boolean existsByCommunityIdAndUserIdAndId(String communityId, Long userId, Long caseId);

	CaseSetForService findByCommunityIdAndUserIdAndId(String communityId, Long userId, Long caseId);

	List<CaseSetForService> findByCommunityIdAndUserIdAndIsActiveTrueOrderByServiceIdAsc(String communityId,
			Long userId);
	
	Optional<CaseSetForService> findByFromNumberAndServiceType(String fromNumber, String serviceType);

	List<CaseSetForService> findByCommunityIdAndSocialUID(String communityId, String socialUID);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndSocialUIDAndIsActiveIsTrue(String communityId,
			Long languageId, String socialUID);

	List<CaseSetForService> findByCommunityIdAndSocialUIDAndIsActiveTrue(String communityId, String socialUID);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveTrueOrderById(String communityId,
			Integer languageId);

	List<CaseSetForService> findByCommunityIdAndCaseStatus_StatusAndLanguageIdAndIsActiveTrueOrderById(
			String communityId, String status, Integer languageId);
	

	Optional<CaseSetForService> findByFromNumberAndServiceStatus(String fromNumber, String serviceType);

	Optional<CaseSetForService> findByFromNumberAndServiceStatusAndServiceType(String fromNumber, String serviceStatus,
			String serviceType);


	List<CaseSetForService> findByCommunityIdAndIsActiveTrue(String communityId);

	List<CaseSetForService> findByCommunityIdAndCaseStatus_StatusAndIsActiveTrueOrderById(String communityId,
			String string);

	List<CaseSetForService> findByServiceId(Long serviceId);

 Long countByCommunityIdAndCreatedDateBetween(String communityId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndCommunicationDetails_ChannelAndIsActiveIsTrue(
			String communityId, Long languageId, String channel);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndCommunicationDetails_ChannelAndAndIsActiveIsTrueAndLastModifiedDateBetween(
			String communityId, Long languageId, String channel, Date startDate, Date endDate);

	List<CaseSetForService> findByCommunityIdAndCommunicationDetails_ChannelAndAndIsActiveIsTrueAndLastModifiedDateBetween(
			String communityId, String channel, Date startDate, Date endDate);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndLastModifiedDateBetween(String communityId,
			Date startDate, Date endDate);

	List<CaseSetForService> findByCommunityIdAndCaseStatus_StatusAndIsActiveTrue(String communityId);

	List<CaseSetForService> findByCommunityIdAndIsActiveTrueOrderById(String communityId);

	List<CaseSetForService> findByNearmeDetails_Id(Long id);


	List<CaseSetForService> findByNearmeDetails_IdAndIsActiveIsTrueOrderByServiceIdAsc(Long id);


	List<CaseSetForService> findByCommunityIdAndServiceIdAndQuestionResponse_IdAndIsActiveIsTrue(
			String communityId, Long serviceId, Long questionId);
	
	List<CaseSetForService> findByCommunityIdAndUserIdAndIsActiveIsTrueOrderByServiceIdAsc(String communityId,
			Long userId);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(String communityId);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderByServiceIdAsc(String communityId,
			Long serviceId);

	List<CaseSetForService> findByServiceIdAndUserIdNotNull(long id);

	List<CaseSetForService> findByServiceIdAndQuestionResponse_Id(Long serviceId, Long serviceQuestionId);

	List<CaseSetForService> findByServiceIdAndQuestionResponse_IdAndUserIdIn(Long serviceId, Long serviceQuestionId,
			List<Long> userIds);

	List<CaseSetForService> findByServiceIdAndQuestionResponse_IdAndQuestionResponse_DependentQuestionResponse_IdAndUserIdIn(
			Long serviceId, Long serviceQuestionId, Long serviceDependentQuestionId, List<Long> userIds);

	List<CaseSetForService> findByServiceIdAndLanguageIdAndQuestionResponse_IdAndUserIdIn(Long serviceId, long l,
			Long serviceQuestionId, List<Long> userIds);

	List<CaseSetForService> findByServiceIdAndLanguageIdAndQuestionResponse_IdAndQuestionResponse_DependentQuestionResponse_IdAndUserIdIn(
			Long serviceId, long l, Long serviceQuestionId, Long id, List<Long> userIds);

	List<CaseSetForService> findByServiceIdAndLanguageIdInAndQuestionResponse_IdAndUserIdIn(Long serviceId,
			List<Long> languageIds, Long serviceQuestionId, List<Long> userIds);

	List<CaseSetForService> findByServiceIdAndLanguageIdInAndQuestionResponse_IdAndQuestionResponse_DependentQuestionResponse_IdAndUserIdIn(
			Long serviceId, List<Long> languageIds, Long serviceQuestionId, Long id, List<Long> userIds);

	List<CaseSetForService> findByServiceIdAndLanguageIdInAndQuestionResponse_IdAndQuestionResponse_DependentQuestionResponse_IdInAndUserIdIn(
			Long serviceId, List<Long> languageIds, Long serviceQuestionId, List<Long> serviceDependentQuestionsIds,
			List<Long> userIds);

	List<CaseSetForService> findByCommunityIdAndUserIdAndIsActiveTrueOrderByServiceIdDesc(String communityId,
			Long userId);

	List<CaseSetForService> findByNearmeCaseIdDetails_Id(long id);

	List<CaseSetForService> findByNearmeDetails_IdAndIsActive(long id, Boolean true1);

	List<CaseSetForService> findByNearmeCaseIdDetails_IdAndIsActive(long id, Boolean true1);

	List<CaseSetForService> findByNearmeCaseIdDetails_IdAndCommunityId(Long nearmeId, String communityId);

	List<CaseSetForService> findByNearmeCaseIdDetails_IdAndCommunityIdOrderByServiceIdDesc(Long nearmeId,
			String communityId);

	List<CaseSetForService> findByNearmeDetails_IdAndCommunityIdOrderByServiceIdDesc(Long nearmeId, String communityId);

	List<CaseSetForService> findByIdIn(List<Long> casesIdList);

	List<CaseSetForService> findByNearmeCaseIdDetails_IdAndIsActiveIsTrueOrderByServiceIdAsc(Long id);

	List<CaseSetForService> findByNearmeDetails_IdAndIsActiveIsTrue(Long id);

	List<CaseSetForService> findByNearmeCaseIdDetails_IdAndIsActiveIsTrue(Long id);

	List<CaseSetForService> findByIdInAndIsActiveIsTrueOrderByServiceIdAsc(List<Long> caseIdList);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueOrderByCreatedDateAsc(String communityId);

	List<CaseSetForService> findByCreatedDateEquals(Date dates);

	List<CaseSetForService> findByCommunityIdAndIsActiveTrueOrderByServiceId(String communityId);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInOrderByServiceIdAsc(
			String communityId, Long languageId, List<Long> activeServiceIdsList);

	List<CaseSetForService> findByCommunityIdAndIsActiveTrueAndCreatedDateBetweenOrderByServiceId(String communityId,
			Date from, Date to);


	List<CaseSetForService> findByFromNumberAndServiceStatusAndLanguageId(String fromNumber, String serviceStatus,
			long l);

	List<CaseSetForService> findByFromNumber(String from);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByServiceIdAsc(
			String communityId, Long serviceId,Date from,Date to);

	List<CaseSetForService> findByNearmeDetails_IdAndIsActiveAndCreatedDateBetween(long id, Boolean true1, Date from,
			Date to);

	List<CaseSetForService> findByNearmeCaseIdDetails_IdAndIsActiveAndCreatedDateBetween(long id, Boolean true1,
			Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByServiceIdAsc(
			String communityId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetween(String communityId, Date from,
			Date to);

	CaseSetForService findByFromNumberAndId(String from, Long serviceId);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndUserIdAndIsActiveIsTrueAndCreatedDateBetween(
			String communityId, Long languageId, Long userId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndSocialUIDAndIsActiveIsTrueAndCreatedDateBetween(
			String communityId, Long languageId, String socialUID, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveIsTrueAndCreatedDateBetween(String communityId,
			Long languageId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndLastModifiedDateBetweenAndIsActiveIsTrueOrderByServiceIdAsc(
			String communityId, Long serviceId, Date dateFrom, Date dateTo);


	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusNotInOrderByServiceIdAsc(
			String communityId, Long languageId, List<Long> activeServiceIdsList, List<String> serviceStatusList);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusOrderByServiceIdAsc(
			String communityId, Long languageId, List<Long> activeServiceIdsList, String string);

	List<CaseSetForService> findByIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByServiceIdAsc(List<Long> caseIdList, Date from, Date to);

	List<CaseSetForService> findByNearmeCaseIdDetails_IdAndCommunityIdAndIsActiveTrueOrderByServiceIdDesc(Long nearmeId,
			String communityId);

	List<CaseSetForService> findByNearmeDetails_IdAndCommunityIdAndIsActiveTrueOrderByServiceIdDesc(Long nearmeId,
			String communityId);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusNotInAndCreatedDateBetweenOrderByServiceIdAsc(
			String communityId, Long languageId, List<Long> activeServiceIdsList, List<String> serviceStatusList,
			Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveTrueAndServiceIdInAndServiceStatusAndCreatedDateBetweenOrderByServiceIdAsc(
			String communityId, Long languageId, List<Long> activeServiceIdsList, String string, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndCreatedDateGreaterThanEqual(String communityId,
			Date startDateForLastGivenDays);

	List<CaseSetForService> findByCommunityIdAndCommunicationDetails_ChannelAndAndIsActiveIsTrueAndCreatedDateBetween(
			String communityId, String channel, Date startDate, Date endDate);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndCreatedDateGreaterThanEqual(String communityId,
			Long serviceId, Date startDateForLastGivenDays);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrue(String communityId, Long serviceId);

	List<CaseSetForService> findByCommunityIdAndCaseStatus_StatusAndCommunityServiceTrueAndIsActiveTrueOrderById(String communityId,
			String caseStatus);

	List<CaseSetForService> findByCommunityIdAndUserIdInAndIsActiveTrueOrderById(String communityId,
			List<Long> userIdsList);

	List<CaseSetForService> findByCommunityIdAndUserIdInAndIsActiveTrueOrderByServiceId(String communityId,
			List<Long> userIdsList);

	List<CaseSetForService> findByCommunityIdAndUserIdInAndIsActiveTrueOrderByIdDesc(String communityId,
			List<Long> userIdsList);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndUserIdInAndIsActiveTrueOrderByIdDesc(String communityId,
			Long valueOf, List<Long> userIdsList);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndUserIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(
			String communityId, Long languageId, Long userId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndUserIdAndIsActiveIsTrueOrderByIdDesc(String communityId,
			Long languageId, Long userId);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndSocialUIDAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(
			String communityId, Long languageId, String socialUID, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndSocialUIDAndIsActiveIsTrueOrderByIdDesc(String communityId,
			Long languageId, String socialUID);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(
			String communityId, Long languageId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByIdDesc(String communityId,
			Long languageId);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(String communityId,
			Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(String communityId);

	List<CaseSetForService> findByFromNumberAndServiceStatusAndLanguageIdAndCommunityIdAndServiceIdAndIsActiveIsTrue(
			String fromNumber, String serviceStatus, long l, String communityId, Long serviceId);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderByIdDesc(String communityId,
			Long serviceId);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueOrderByCreatedDateDesc(String communityId);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndUserIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, Long languageId, Long userId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndSocialUIDAndIsActiveIsTrueOrderByCreatedDateDesc(
			String communityId, Long languageId, String socialUID);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndUserIdAndIsActiveIsTrueOrderByCreatedDateDesc(
			String communityId, Long languageId, Long userId);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndSocialUIDAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, Long languageId, String socialUID, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, Long languageId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByCreatedDateDesc(String communityId,
			Long languageId);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndUserIdInOrderByIdDesc(String communityId,
			Long serviceId, List<Long> userIdRoleTypeWise);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndUserIdInOrderByIdDesc(String communityId,
			List<Long> userIdRoleTypeWise);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndCreatedDateGreaterThanEqual(
			String communityId, Long serviceId, Date startDateForLastGivenDays);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateAsc(String communityId, Date from,
			Date to);

	List<CaseSetForService> findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByIdDesc(String communityId);

	List<CaseSetForService> findByCommunityIdAndUserIdAndIsActiveIsTrueOrderByCreatedDateDesc(
	String communityId, Long userId);
	
	
	List<CaseSetForService> findByCommunityIdAndUserIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
	String communityId,Long userId, Date from, Date to);

	List<CaseSetForService> findByIdAndCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(Long id, String communityId, Date from,
			Date to);
	
	List<CaseSetForService> findByIdAndCommunityIdAndIsActiveIsTrueOrderByCreatedDateDesc(Long id, String communityId);

	List<CaseSetForService> findByCommunityIdAndCreatedDateBetweenAndServiceNameRegexIgnoreCaseAndIsActiveIsTrueOrderByCreatedDateDesc(
			String communityId, Date from, Date to, String searchCaseName);

	List<CaseSetForService> findByCommunityIdAndServiceNameRegexIgnoreCaseAndIsActiveIsTrueOrderByCreatedDateDesc(String communityId,
			String searchCaseName);
	@Aggregation(pipeline=
		{
			"{ $match: { 'communityId': ?0,'isActive':true,'serviceId':?1}}",
			"{$unwind:{'path':'$questionResponse'}}",
			"{$unwind:{'path':'$questionResponse.response.value'}}",
			"{$group:{'_id':{'serviceId':'$serviceId','questionResponse':'$questionResponse._id','response':'$questionResponse.response.value'},'userIDs':{'$addToSet':'$userId'},'OverAllCount':{'$sum':1}}}",
			"{$project:{'UnquieUserwiseCaseCount':{'$size':'$userIDs'},OverAllCasesCount:'$OverAllCount'}}"
		})
List<BasicDBObject> getCasesCount(String communityId,Long serviceId);


	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveTrueAndAndQuestionResponse_IdAndQuestionResponse_DependentQuestionResponse_Id(
			String communityId, Long languageId, Long parentQuestionId, Long questionId);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_DistrictInAndCreatedDateGreaterThanEqual(
			String communityId, Long serviceId, List<String> district, Date startDateForLastGivenDays);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_ProvinceInAndCreatedDateGreaterThanEqual(
			String communityId, Long serviceId, List<String> province, Date startDateForLastGivenDays);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_CountryInAndCreatedDateGreaterThanEqual(
			String communityId, Long serviceId, List<String> country, Date startDateForLastGivenDays);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndIsActiveTrueAndAndQuestionResponse_IdAndQuestionResponse_DependentQuestionResponse_IdAndQuestionResponse_DependentQuestionResponse_Response_ValueIn(
			String communityId, Long languageId, Long serviceQuestionId, Long questionId, List<String> optionLabelKeys);

	List<CaseSetForService> findByServiceStatusAndIsActive(String string, boolean b);

	List<CaseSetForService> findByCommunityIdAndUserIdAndIsActiveIsTrueOrderByIdDesc(String communityId, Long userId);

	
	//PDF last 365 Days According to selected Month 
	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_DistrictInAndCreatedDateBetween(
			String communityId, Long serviceId, List<String> district, Date from, Date to);
	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_ProvinceInAndCreatedDateBetween(
			String communityId, Long serviceId, List<String> province, Date from, Date to);
	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndLocationDetails_CountryInAndCreatedDateBetween(
			String communityId, Long serviceId, List<String> country, Date from, Date to);
	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveIsTrueAndCreatedDateBetween(String communityId, Long serviceId, Date from, Date to);

	Long countByCommunityIdAndIsActiveTrue(String communityId);

	Long countByCommunityIdAndCreatedDateBetweenAndIsActiveTrue(String communityId, Date from, Date from2);

	Long countByCommunityIdAndCaseStatus_StatusAndIsActiveTrue(String communityId, String status);

	Long countByCommunityIdAndServiceIdAndCaseStatus_StatusAndIsActiveTrue(String communityId, Long serviceId,
			String status);

	List<CaseSetForService> findByCommunityIdAndNearmeCaseIdDetails_IdAndIsActiveIsTrue(String communityId, long id);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndIdOrderByIdDesc(String communityId, long l);

	List<CaseSetForService> findByCommunityIdAndCaseStatus_StatusAndIsActiveIsTrueAndCreatedDateBetween(String id,
			String string, Date minusSevenDate, Date minusSixDate);

	List<CaseSetForService> findByCommunityIdAndUserIdAndIsActiveTrueOrderByLastModifiedDateAsc(String communityId,
			Long id);

	@Aggregation(pipeline=
		{
				"{ $match: { 'communityId': ?0,'isActive':true,'locationDetails.district':{$ne: null}}}",
				"{ $sort: { 'lastModifiedDate': -1}}",
				"{$group:{'_id':{'District':'$locationDetails.district'},'userIDs':{'$addToSet':'$userId'},'caseIds':{'$addToSet':'$_id'} ,'lastModifiedDate':{'$push':'$lastModifiedDate'},'Count':{'$sum':1}}}",
				"{$project:{'_id':0,'District':'$_id.District','UniqueUsers':{'$size':'$userIDs'},'CaseId': '$caseIds' ,'TotalCount':'$Count','lastModifiedDate':'$lastModifiedDate'}}",
				"{ $sort: { 'TotalCount': -1}}"
			})
	List<BasicDBObject> getDistrictWiseCountAndLastModifiedDate(String communityId);
	
	
	@Aggregation(pipeline=
		{
				"{ $match: { 'communityId': ?0,'isActive':true}}",
				"{$group:{'_id':{serviceId:'$serviceId',channel:'$communicationDetails.channel'},'uniqueUsersList':{'$addToSet':'$userId'},'count':{'$sum':1}}}",
				"{$project:{'_id':0,serviceId:'$_id.serviceId',channel:'$_id.channel',overAllCount: '$count',uniqueUserCount:{$size:'$uniqueUsersList'}}}"
			})
	List<BasicDBObject> getChannelWiseUserCount(String communityId);

	JsonNode findByCommunityIdAndCaseStatus_StatusAndCommunityServiceTrueAndIsActiveTrueOrderById(String communityId,
			Map<Long, Map<String, List<CaseListDetailsForService>>> serviceCaseMap);

	JsonNode findByCommunityIdAndLanguageId(String communityId, Long selectedLanguage, String caseStatus);

	Long countByCommunityIdAndCaseStatus_StatusAndCommunityServiceFalseAndIsActiveTrue(String communityId,
			String caseStatus);
	
	
	@Aggregation(pipeline=
		{
				"{ $match: { 'communityId': ?0,'isActive':true,'locationDetails.country':{$ne:null},'locationDetails.country':{$ne:\"\"},'locationDetails.province':{$ne:\"\"},'locationDetails.province':{$ne:null}}}",
				"{$group:{'_id':{country:'$locationDetails.country',province:'$locationDetails.province',district:'$locationDetails.district'}}}",
				"{$project:{_id:0,country:'$_id.country',province:'$_id.province',district:'$_id.district'}}"
			})
	List<BasicDBObject> getLocationFilter(String communityId);

	@Aggregation(pipeline= {"{$match:{communityId:?0,isActive:true,userId:?1,languageId:?2}}",	
			"{$project:{_id:0,caseId:\"$_id\",userId:1,serviceId:1,serviceName:1,coordinates:\"$userDetails.location.coordinates\",caseStatus:\"$caseStatus.status\",languageId:1,updatedDate:'$lastModifiedDate',createdDate:1}}"		
			})
			List<BasicDBObject> getCaseListForMapByUserIdAggregation(String communityId,Long userId,Long languageId);
	
	@Aggregation(pipeline= {
		    "{$match: {communityId: ?0, userId: ?1, isActive: true, createdDate: {$gte: ?2, $lte: ?3}}}",
		    "{$project: {_id: 0, caseId: \"$_id\", userId: 1, serviceId: 1, serviceName: 1, coordinates: \"$userDetails.location.coordinates\", caseStatus: \"$caseStatus.status\", languageId: 1, updatedDate: \"$lastModifiedDate\", createdDate: 1}}"
		})
		List<BasicDBObject> getCaseListForMapByUserIdAggregationWIthFilter(String communityId, Long userId, Long languageId, Date fromDate, Date toDate);


	// pipeline for HeatMap without any date filter
	@Aggregation(pipeline= {"{$match:{communityId:?0,isActive:true}}",	
	"{$project:{_id:0,caseId:\"$_id\",userId:1,serviceId:1,serviceName:1,coordinates:\"$userDetails.location.coordinates\",caseStatus:\"$caseStatus.status\",languageId:1,updatedDate:'$lastModifiedDate',createdDate:1}}"		
	})
	List<BasicDBObject> getCaseListForMapByAggrgation(String communityId);
	
	// pipeline for HeatMap with date filter
	@Aggregation(pipeline= {
		    "{$match: {communityId: ?0, isActive: true, createdDate: {$gte: ?1, $lte: ?2}}}", 
		    "{$project: {_id: 0, caseId: \"$_id\", userId: 1, serviceId: 1, serviceName: 1, coordinates: \"$userDetails.location.coordinates\", caseStatus: \"$caseStatus.status\", languageId: 1, updatedDate: \"$lastModifiedDate\", createdDate: 1}}"
		})
		List<BasicDBObject> getCaseListForMapByAggregationWithFilter(String communityId, Date fromDate, Date toDate);


	List<CaseSetForService> findByCommunityIdAndLanguageIdAndServiceIdInAndIsActiveIsTrueOrderByCreatedDateDesc(
			String communityId, Long languageId, List<Long> serviceIdsList);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndServiceIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, Long languageId, List<Long> serviceIdsList, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndServiceIdInAndSocialUIDAndIsActiveIsTrueOrderByCreatedDateDesc(
			String communityId, Long languageId, List<Long> serviceIdsList, String socialUID);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndServiceIdInAndSocialUIDAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, Long languageId, List<Long> serviceIdsList, String socialUID, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndLanguageIdAndServiceIdInAndUserIdAndIsActiveIsTrueOrderByCreatedDateDesc(
			String communityId, Long languageId, List<Long> serviceIdsList, Long userId);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndLanguageIdAndSocialUIDAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, Long languageId, List<Long> serviceIdsList, Long userId, Date from, Date to);
	
	List<CaseSetForService> findByCommunityIdAndLanguageIdAndServiceIdInAndUserIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, Long languageId, List<Long> serviceIdsList, Long userId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndIsActiveIsTrueOrderByCreatedDateDesc(String communityId,
			List<Long> serviceIdsList);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, List<Long> serviceIdsList, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndServiceNameRegexIgnoreCaseAndIsActiveIsTrueOrderByCreatedDateDesc(
			String communityId, List<Long> serviceIdsList, String searchCaseName);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndCreatedDateBetweenAndServiceNameRegexIgnoreCaseAndIsActiveIsTrueOrderByCreatedDateDesc(
			String communityId, List<Long> serviceIdsList, Date from, Date to, String searchCaseName);

	List<CaseSetForService> findByIdAndServiceIdInAndCommunityIdAndIsActiveIsTrueOrderByCreatedDateDesc(
			Long searchCaseId, List<Long> serviceIdsList, String communityId);

	List<CaseSetForService> findByIdAndServiceIdInAndCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			Long searchCaseId, List<Long> serviceIdsList, String communityId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndUserIdAndIsActiveIsTrueOrderByCreatedDateDesc(
			String communityId, List<Long> serviceIdsList, Long searchUserId);

	List<CaseSetForService> findByCommunityIdAndUserIdAndServiceIdInAndIsActiveIsTrueAndCreatedDateBetweenOrderByCreatedDateDesc(
			String communityId, Long searchUserId, List<Long> serviceIdsList, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndIsActiveIsTrue(String communityId,
			List<Long> serviceIdsList);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndLanguageIdAndUserIdAndIsActiveIsTrue(String communityId,
			Long languageId, List<Long> serviceIdsList, Long userId);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndLanguageIdAndSocialUIDAndIsActiveIsTrue(
			String communityId, Long languageId, List<Long> serviceIdsList, String socialUID);

	List<CaseSetForService> findByCommunityIdAndServiceIdInAndLanguageIdAndIsActiveIsTrue(String communityId,
			Long languageId, List<Long> serviceIdsList);

	Long countByUserIdAndCaseStatus_StatusAndIsActiveTrue(Long id, String string);

	Long countByCaseStatus_CaseResponderIdAndCaseStatus_StatusAndIsActiveTrue(Long id, String string);

	Long countByCaseStatus_CaseResponderIdAndCaseStatus_StatusAndIsActiveTrueAndLastModifiedDateBetween(Long id,
			String string, Date from, Date to);

	
	/*@Aggregation({
        "{$match: {communityId: ?0, isActive: true, 'caseStatus.status': {$in: ['Validated', 'Resolved', 'Escalated']},'caseStatus.caseResponderId':{$in:[?1]}}}",
        "{$group: {_id: {resId: '$caseStatus.caseResponderId', status: '$caseStatus.status'}, count: {$sum: 1}}}",
       // "{$lookup: {from: 'user', localField: '_id.resId', foreignField: '_id', as: 'result'}}",
        "{$project: {resId: '$_id.resId', status: '$_id.status', count: 1,_id: 0}}"
})
List<BasicDBObject> adminSuperAdminStats(String communityId,Set<Long> userIds);
	   @Aggregation({
        "{$match: {communityId: ?0, isActive: true, 'caseStatus.status': {$in: ['Validated', 'Resolved', 'Escalated']},'caseStatus.caseResponderId':{$in:[?1]},createdDate:{$gte:?2,$lte:?3}}}",
        "{$group: {_id: {resId: '$caseStatus.caseResponderId', status: '$caseStatus.status'}, count: {$sum: 1}}}",
       // "{$lookup: {from: 'user', localField: '_id.resId', foreignField: '_id', as: 'result'}}",
        "{$project: {resId: '$_id.resId', status: '$_id.status', count: 1,_id: 0}}"
})
List<BasicDBObject> adminSuperAdminStatsDateWise(String communityId,Set<Long> userIds,Date from,Date to);
	   
	   @Aggregation({
	        "{$match: {communityId: ?0, isActive: true, 'caseStatus.status': {$in: ['Open']},'healthWorkerId':{$ne:null}}}",
	        "{$group: {_id: {healthWorkerId:'$healthWorkerId'},countHealthWorkerId: {$sum: 1}}}",
	       // "{$lookup: {from: 'user', localField: '_id.resId', foreignField: '_id', as: 'result'}}",
	        "{$project: {healthWorkerId: '$_id.healthWorkerId', countHealthWorkerId: 1,_id: 0}}"
	})
	List<BasicDBObject> healthWorkerStats(String communityId,Set<Long> userIds);
		   @Aggregation({
	        "{$match: {communityId: ?0, isActive: true, 'caseStatus.status': {$in: ['Open']},'healthWorkerId':{$ne:null},createdDate:{$gte:?2,$lte:?3}}}",
	        "{$group: {_id: {healthWorkerId:'$healthWorkerId'},countHealthWorkerId: {$sum: 1}}}",
	       // "{$lookup: {from: 'user', localField: '_id.resId', foreignField: '_id', as: 'result'}}",
	        "{$project: {healthWorkerId: '$_id.healthWorkerId', countHealthWorkerId: 1,_id: 0}}"
	})
	List<BasicDBObject> healthWorkerStatsDateWise(String communityId,Set<Long> userIds,Date from,Date to);*/
	@Aggregation({
        "{$match: {communityId: ?0, isActive: true, 'caseStatus.status': {$in: ['Validated', 'Resolved', 'Escalated']},'caseStatus.caseResponderId':{$in:[?1]}}}",
        "{$group: {_id: {resId: '$caseStatus.caseResponderId', status: '$caseStatus.status'}, count: {$sum: 1}}}",
       // "{$lookup: {from: 'user', localField: '_id.resId', foreignField: '_id', as: 'result'}}",
        "{$project: {resId: '$_id.resId', status: '$_id.status', count: 1,_id: 0}}"
	})
	List<BasicDBObject> adminSuperAdminStats(String communityId,Set<Long> userIds);
	   @Aggregation({
        "{$match: {communityId: ?0, isActive: true, 'caseStatus.status': {$in: ['Validated', 'Resolved', 'Escalated']},'caseStatus.caseResponderId':{$in:[?1]},createdDate:{$gte:?2,$lte:?3}}}",
        "{$group: {_id: {resId: '$caseStatus.caseResponderId', status: '$caseStatus.status'}, count: {$sum: 1}}}",
       // "{$lookup: {from: 'user', localField: '_id.resId', foreignField: '_id', as: 'result'}}",
        "{$project: {resId: '$_id.resId', status: '$_id.status', count: 1,_id: 0}}"
	   })
	   List<BasicDBObject> adminSuperAdminStatsDateWise(String communityId,Set<Long> userIds,Date from,Date to);
	   
	   @Aggregation({
	        "{$match: {communityId: ?0, isActive: true, 'caseStatus.status': {$in: ['Open']},'healthWorkerId':{$ne:null}}}",
	        "{$group: {_id: {healthWorkerId:'$healthWorkerId'},countHealthWorkerId: {$sum: 1}}}",
	       // "{$lookup: {from: 'user', localField: '_id.resId', foreignField: '_id', as: 'result'}}",
	        "{$project: {healthWorkerId: '$_id.healthWorkerId', countHealthWorkerId: 1,_id: 0}}"
	})
	List<BasicDBObject> healthWorkerStats(String communityId,Set<Long> userIds);
		   @Aggregation({
	        "{$match: {communityId: ?0, isActive: true, 'caseStatus.status': {$in: ['Open']},'healthWorkerId':{$ne:null},createdDate:{$gte:?2,$lte:?3}}}",
	        "{$group: {_id: {healthWorkerId:'$healthWorkerId'},countHealthWorkerId: {$sum: 1}}}",
	       // "{$lookup: {from: 'user', localField: '_id.resId', foreignField: '_id', as: 'result'}}",
	        "{$project: {healthWorkerId: '$_id.healthWorkerId', countHealthWorkerId: 1,_id: 0}}"
	})
	List<BasicDBObject> healthWorkerStatsDateWise(String communityId,Set<Long> userIds,Date from,Date to);
 
	List<CaseSetForService> findByCommunityIdAndUserIdAndServiceIdInAndIsActiveTrueOrderByLastModifiedDateAsc(
			String communityId, Long id, List<Long> serviceIds);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenAndServiceIdIn(String communityId,
			Date startDate, Date date, List<Integer> asList);

	List<CaseSetForService> findByCommunityIdAndIsActiveIsTrueAndServiceIdIn(String communityId, List<Integer> asList);

	Long countByCommunityIdAndCaseStatus_StatusAndIsActiveTrueAndAndCreatedDateBetween(String communityId,
			String caseStatus, Date from, Date to);

	Long countByCommunityIdAndServiceIdAndIsActiveTrueAndAndCreatedDateBetween(String communityId, Long serviceId,
			Date from, Date to);

	Long countByCommunityIdAndServiceIdAndIsActiveTrue(String communityId, Long serviceId);

	Long countByCommunityIdAndIsActiveTrueAndCreatedDateBetween(String communityId, Date from, Date to);

	List<CaseSetForService> findByCommunityIdAndUserIdInAndIsActiveTrueOrderByLastModifiedDateAsc(String communityId,
			Set<Long> uids);

	List<CaseSetForService> findByCommunityIdAndUserIdInAndServiceIdInAndIsActiveTrueOrderByLastModifiedDateAsc(
			String communityId, Set<Long> uids, List<Long> serviceIds);

	List<CaseSetForService> findByCommunityIdAndServiceIdAndIsActiveAndCreatedDateBetween(String communityId,
			Long serviceId, Boolean isActive , Date fromDate, Date toDate);


	List<CaseSetForService> findAllById(Set<Long> caseIds);

	long countByCommunityIdAndIsActiveTrueAndUserIdNotNull(String communityId);
	
	List<CaseSetProjection> findProjectedByCommunityIdAndIsActiveTrueOrderByServiceId(String communityId);
}
