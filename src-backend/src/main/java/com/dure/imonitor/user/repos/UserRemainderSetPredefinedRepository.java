package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.user.model.UserRemainderSetPredefined;

public interface UserRemainderSetPredefinedRepository extends MongoRepository<UserRemainderSetPredefined, Long> {

	UserRemainderSetPredefined findByCommunityId(String communityId);

}
