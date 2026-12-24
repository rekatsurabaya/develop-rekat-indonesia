package com.dure.imonitor.dynamicdashboard.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.PageSetupDetails;

@Repository
public interface PageSetupDetailsRepository extends MongoRepository<PageSetupDetails, Long> {

	boolean existsByCommunityIdAndComponentIdAndIsActive(String communityId, Long componentId, Boolean true1);

	PageSetupDetails findByCommunityIdAndComponentIdAndIsActive(String communityId, Long componentId, Boolean true1);

}
