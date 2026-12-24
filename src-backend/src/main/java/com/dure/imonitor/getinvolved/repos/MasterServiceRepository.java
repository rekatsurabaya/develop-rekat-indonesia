package com.dure.imonitor.getinvolved.repos;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.MasterService;

/**
 * MasterServiceRepository to handle all MasterService API's call interactions with database
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface MasterServiceRepository extends MongoRepository<MasterService, Long> {

    List<MasterService> findByCommunityIdAndLanguageId(String communityId, Long languageId);

	MasterService findByServiceId(Long serviceId);
	
	MasterService findByCommunityIdAndServiceIdAndLanguageId(String communityId, Long serviceId, Long languageId);

	boolean existsByServiceId(Long serviceId);
	
	List<MasterService> findByCommunityId(String communityId);
	
	List<MasterService> findByCommunityIdAndCreatedDateBetween(String communityId,Date from,Date to);

	List<MasterService> findByCommunityIdAndChannelType(String communityId, String channelType);
	
	List<MasterService> findByCommunityIdAndLanguageIdAndChannelType(String communityId, Long languageId, String channelType);

	List<MasterService> findByCommunityIdAndLanguageIdAndCreatedDateBetween(String communityId, Long languageId, Date from,
			Date to);
	
	boolean existsByCommunityIdAndServiceIdAndLanguageId(String communityId, Long serviceId, Long languageId);
	
	boolean existsByCommunityIdAndServiceId(String communityId, Long serviceId);
	
	List<MasterService> findByCommunityIdAndServiceId(String communityId, Long serviceId);
	
	Long countByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	List<MasterService> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId, Long languageId);
	
	List<MasterService> findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId, Long serviceId);
	
	boolean existsByCommunityIdAndName(String communityId, String name);
	
	MasterService findByCommunityIdAndNameAndLanguageId(String communityId, String serviceName, Long languageId);

	Long countByCommunityId(String communityId);

	List<MasterService> findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(String communityId, Long languageId);

	List<MasterService> findByCommunityIdAndLanguageIdAndIsActiveTrue(String communityId, Long languageId);

	MasterService findByCommunityIdAndNameAndLanguageIdAndIsActiveTrue(String communityId, String serviceName, Long languageId);

	List<MasterService> findByCommunityIdAndServiceIdNotInAndIsActiveTrueOrderByCreatedDateDesc(String communityId,List<Long> serviceIds);

	List<MasterService> findByCommunityIdAndIsActiveTrue(String communityId);

	void deleteByServiceIdIn(List<Long> serviceIds);

	List<MasterService> findByServiceIdIn(List<Long> serviceIds);

	List<MasterService> findByCommunityIdAndLanguageIdAndManagingStatusNotInOrderBySequenceIdAsc(String communityId,
			Long languageId, String string);

	List<MasterService> findByCommunityIdAndLanguageIdAndManagingStatusNotInAndIsActiveIsTrueOrderBySequenceIdAsc(
			String communityId, Long languageId, String string);

	List<MasterService> findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(String communityId);

	List<MasterService> findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(String communityId,
			Long languageId);
	
	List<MasterService> findByCommunityIdAndLanguageIdAndIsActiveIsTrue(String communityId, Long languageId);

	Optional<MasterService> findByServiceIdAndLanguageIdAndIsActiveTrue(Long serviceId, Long languageId);

	MasterService findByCommunityIdAndLanguageIdAndServiceId(String communityId, Long languageId, Long serviceId);

	List<MasterService> findByCommunityIdAndLanguageIdAndCommunityServiceOrderBySequenceIdAsc(String communityId,
			Long languageId, Boolean communityService);

	List<MasterService> findByCommunityIdAndLanguageIdAndIsActiveIsTrueAndCommunityServiceOrderBySequenceIdAsc(
			String communityId, Long languageId, Boolean communityService);

	List<MasterService> findByCommunityIdAndLanguageIdAndCommunityService(String communityId, long l, Boolean true1);

	List<MasterService> findByCommunityIdAndIsActiveIsTrueOrderBySequenceIdAsc(String communityId);

	MasterService findByServiceIdAndLanguageId(Long long1, Long languageId);

	List<MasterService> findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(
			String communityId, Long serviceId, Long languageId);

	List<MasterService> findByCommunityIdAndLanguageIdAndServiceId(String communityId, long l);

	List<MasterService> findByCommunityIdAndLanguageIdAndCommunityServiceAndServiceId(String communityId, long l,
			Boolean true1);

	List<MasterService> findByCommunityIdAndLanguageIdAndCommunityServiceTrue(String communityId, Long languageId);

	List<MasterService> findByCommunityIdAndLanguageIdAndCommunityServiceFalse(String communityId, Long languageId);

	List<MasterService> findByCommunityIdAndLanguageIdAndCommunityServiceTrue(String communityId);

	List<MasterService> findByCommunityIdAndLanguageIdAndCommunityServiceFalse(String communityId);

	List<MasterService> findByCommunityIdAndLanguageIdAndCommunityServiceTrueAndIsActiveTrue(String communityId,
			Long languageId);

	List<MasterService> findByCommunityIdAndLanguageIdAndCommunityServiceFalseAndIsActiveTrue(String communityId,
			Long languageId);
	//new

	List<MasterService> findByCommunityIdAndServiceIdInAndIsActiveTrue(String communityId, List<Long> serviceIds);


	

}
