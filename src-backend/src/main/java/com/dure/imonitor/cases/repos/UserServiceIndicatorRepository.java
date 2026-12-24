package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.UserServiceIndicatorData;

@Repository
public interface UserServiceIndicatorRepository extends MongoRepository<UserServiceIndicatorData,Long>{
	
	List<UserServiceIndicatorData> findByCommunityIdAndIsActiveTrue(String communityId);
	
	Boolean existsByCommunityId(String communityId);

	void deleteByCommunityId(String communityId);

	UserServiceIndicatorData findByCommunityIdAndUserId(String communityId, Long userId);
	
	Boolean existsByCommunityIdAndUserId(String communityId, Long userId);

	UserServiceIndicatorData findByCommunityId(String communityId);

}
