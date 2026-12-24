package com.dure.imonitor.getinvolved.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.getinvolved.model.ServiceSection;


public interface ServiceSectionRepository extends MongoRepository<ServiceSection, Long> {

	ServiceSection findByServiceIdAndCommunityIdAndIsActiveIsTrue(Long serviceId, String communityId);

	List<ServiceSection> findByCommunityIdAndServiceIdAndIsActiveIsTrue(String communityId, Long serviceId);

	List<ServiceSection> findByCommunityIdAndServiceIdAndSectionIdAndIsActiveIsTrue(String communityId, Long serviceId,
			Long sectionId);

	List<ServiceSection> findByCommunityIdAndServiceId(String communityId, Long serviceId);

	List<ServiceSection> findByCommunityIdAndServiceIdAndSectionId(String communityId, Long serviceId, Long sectionId);

}
