package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserAggregatedData;

@Repository
public interface UserAggregatedDataRepository extends MongoRepository<UserAggregatedData, Long> {

	UserAggregatedData findByUserId(Long userId);

	UserAggregatedData findByCommunityIdAndUserId(String communityId, Long userId);

	boolean existsByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);

}
