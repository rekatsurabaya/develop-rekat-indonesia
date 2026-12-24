package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserAppVersion;

@Repository
public interface UserAppVersionRepository extends MongoRepository<UserAppVersion,Long> {

	UserAppVersion findByCommunityIdAndUserId(String communityId, Long long1);
	
	

}
