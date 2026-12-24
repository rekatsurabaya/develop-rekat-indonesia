package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunitySocialApi;


@Repository
public interface CommunitySocialApiRepository extends MongoRepository<CommunitySocialApi, Long> {

	CommunitySocialApi findByCommunityId(String communityId);
}
