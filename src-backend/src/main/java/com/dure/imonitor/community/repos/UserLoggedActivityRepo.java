package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.UserLoggedActivity;
@Repository
public interface UserLoggedActivityRepo  extends MongoRepository <UserLoggedActivity,Long>  {

	UserLoggedActivity findByCommunityIdAndUserId(String communityId, Long userId);

}