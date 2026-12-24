package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.ServiceIndicatorData;

@Repository
public interface ServiceIndicatorDataRepository extends MongoRepository<ServiceIndicatorData, Long> {

	boolean existsByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);

	boolean existsByCommunityIdAndLanguageId(String communityId, Long languageId);

	void deleteByCommunityIdAndLanguageId(String communityId, Long languageId);

	List<ServiceIndicatorData> findByCommunityId(String communityId);

	List<ServiceIndicatorData> findByCommunityIdAndServiceId(String communityId, Long serviceId);

	List<ServiceIndicatorData> findByCommunityIdAndLanguageId(String communityId, Long languageId);

	List<ServiceIndicatorData> findByCommunityIdAndLanguageIdAndServiceIdIn(String communityId, Long languageId,
			List<Long> serviceIds);

	ServiceIndicatorData findByCommunityIdAndServiceIdAndLanguageId(String communityId, Long serviceId, Long languageId);

	boolean existsByCommunityIdAndServiceIdAndLanguageId(String communityId, Long serviceId, Long languageId);

	boolean existsByCommunityIdAndServiceId(String communityId, Long serviceId);

}
