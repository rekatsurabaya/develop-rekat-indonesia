package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.MasterCommunityComponent;

@Repository
public interface CommunityComponentRepository extends MongoRepository<MasterCommunityComponent, Long> {

	MasterCommunityComponent findByCommunityId(String communityId);


}
