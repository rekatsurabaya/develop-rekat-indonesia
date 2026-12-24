package com.dure.imonitor.user.repos;


import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.user.model.UserRemainderInfo;

public interface UserRemainderInfoRepository extends MongoRepository<UserRemainderInfo, Long> {

	UserRemainderInfo findByCommunityIdAndUserId(String communityId, Long userId);

}
