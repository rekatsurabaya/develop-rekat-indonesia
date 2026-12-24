package com.dure.imonitor.getinvolved.repos;

import java.util.List;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.ServiceQuestions;

/**
 * ServiceQuestionsRepository to handle all GetInvolved API's call for dependentQuestions interactions with database
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface ServiceQuestionsRepository extends MongoRepository<ServiceQuestions, Long> {

    List<ServiceQuestions> findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveIsTrue(String communityId, Long serviceId, Long languageId);

    boolean existsByServiceIdAndServiceQuestionId(Long serviceId, Long serviceQuestionId);
    
    boolean existsByServiceId(Long serviceId);
    
    boolean existsByServiceIdAndLanguageId(Long serviceId, Long languageId);
    
    List<ServiceQuestions> findByServiceId(Long serviceId);
    
    List<ServiceQuestions> findByServiceIdAndLanguageId(Long serviceId, Long languageId);
    
    List<ServiceQuestions> findByCommunityIdAndServiceIdAndServiceQuestionId(String communityId, Long serviceId, Long serviceQuestionId);
    
    Long countByCommunityIdAndServiceIdAndLanguageId(String communityId, Long serviceId, Long languageId);
    
    List<ServiceQuestions> findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId, Long serviceId, Long languageId);
    
    boolean existsByServiceIdAndServiceQuestionIdAndLanguageId(Long serviceId, Long serviceQuestionId, Long languageId);
    
    ServiceQuestions findByServiceIdAndServiceQuestionIdAndLanguageId(Long serviceId, Long serviceQuestionId, Long languageId);
    
    List<ServiceQuestions> findByServiceIdAndServiceQuestionId(Long serviceId, Long serviceQuestionId);
    
    List<ServiceQuestions> findByServiceIdAndServiceQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(Long serviceId, Long serviceQuestionId);
    
    List<ServiceQuestions> findByCommunityIdAndServiceIdAndLanguageIdOrderBySequenceIdAsc(String communityId, Long serviceId, Long languageId);

	List<ServiceQuestions> findByCommunityIdAndServiceQuestionId(String communityId, Long questionId);

	List<ServiceQuestions> findByCommunityIdAndServiceIdAndServiceQuestionIdInAndLanguageIdOrderBySequenceIdAsc(
			String communityId, Long serviceId, List<Long> questions, Long languageId);

	List<ServiceQuestions> findByServiceIdAndIsActiveTrue(Long serviceId);

	ServiceQuestions findByCommunityIdAndServiceIdAndServiceQuestionIdAndLanguageId(String communityId, Long serviceId,
			Long questionId, Long languageId);

	List<ServiceQuestions> findByCommunityIdAndServiceIdAndIsActiveTrueOrderByServiceQuestionId(String communityId,
			Long serviceId);
	List<ServiceQuestions> findByCommunityIdAndServiceIdAndServiceQuestionIdAndIsActiveIsTrue(String communityId,
			Long serviceId, Long serviceQuestionId);

	List<ServiceQuestions> findByCommunityIdAndIsActiveIsTrue(String communityId);

	void deleteByServiceIdIn(List<Long> serviceIds);

	List<ServiceQuestions> findByServiceIdIn(List<Long> serviceIds);

	List<ServiceQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrue(String communityId, Long languageId);

	List<ServiceQuestions> findByCommunityIdAndServiceIdAndSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long serviceId, Long sectionId, Long languageId);

	List<ServiceQuestions> findByCommunityIdAndServiceIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(
			String communityId, Long serviceId, Long sectionId, Long languageId);

	List<ServiceQuestions> findByServiceIdAndLanguageIdAndIsActiveIsTrue(long id, long l);

	List<ServiceQuestions> findByServiceIdAndIsActiveIsTrue(long id);

	ServiceQuestions findByServiceQuestionIdAndLanguageId(Long questionId, long l);

	List<ServiceQuestions> findByServiceIdAndLanguageIdOrderByServiceQuestionIdAsc(Long serviceId, long l);

	List<ServiceQuestions> findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveTrueOrderBySequenceIdAsc(
			String communityId, Long serviceId, Long languageId);

	List<ServiceQuestions> findByCommunityIdAndServiceIdAndServiceQuestionIdAndLanguageIdAndIsActiveIsTrue(
			String communityId, Long serviceId, Long serviceQuestionId, Long languageId);

	ServiceQuestions findByCommunityIdAndServiceQuestionIdAndLanguageId(String communityId, Long valueOf,
			Long reqLanguageId);

	List<ServiceQuestions> findByCommunityIdAndLanguageIdAndIsActiveTrueOrderByServiceQuestionId(String communityId,
			Long languageId);

	List<ServiceQuestions> findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveTrueOrderByServiceQuestionId(
			String communityId, Long serviceId, Long languageId);

	List<ServiceQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(String communityId,
			Long languageId);

	List<ServiceQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId,
			long l);

	List<ServiceQuestions> findByCommunityIdAndLanguageIdAndServiceIdAndIsActiveIsTrue(String communityId,
			Long languageId, Long serviceId);

	List<ServiceQuestions> findByCommunityIdAndServiceQuestionIdAndIsActiveTrue(String communityId, Long valueOf);

	List<ServiceQuestions> findByCommunityIdAndLanguageIdAndServiceQuestionIdAndIsActiveTrue(String communityId,
			Long languageId, Long valueOf);

	ServiceQuestions findByCommunityIdAndLanguageIdAndQuestionAndIsActiveTrue(String communityId,Long languageId,String question);

	

	List<ServiceQuestions> findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(String communityId, Long languageId);

	List<ServiceQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueAndIdInOrderBySequenceIdAsc(
			String communityId, Long languageId, Set<Long> thematicQuestionIds);

	List<ServiceQuestions> findByCommunityIdAndServiceIdAndLanguageIdAndIdInOrderBySequenceIdAsc(String communityId,
			Long serviceId, Long languageId, Set<Long> thematicQuestionIds);

	

	List<ServiceQuestions> findByCommunityIdAndServiceIdAndLanguageIdAndServiceQuestionIdInOrderBySequenceIdAsc(
			String communityId, Long serviceId, Long languageId, Set<Long> thematicQuestionIds);

	List<ServiceQuestions> findByCommunityIdAndLanguageIdAndIsActiveIsTrueAndIdInOrderByServiceQuestionIdAsc(
			String communityId, Long languageId, Set<Long> thematicQuestionIds);
}
