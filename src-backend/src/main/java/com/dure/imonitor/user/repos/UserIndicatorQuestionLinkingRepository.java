package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserIndicatorQuestionLinking;

@Repository
public interface UserIndicatorQuestionLinkingRepository extends MongoRepository<UserIndicatorQuestionLinking, Long>{

	UserIndicatorQuestionLinking findByCommunityId(String communityId);

}
