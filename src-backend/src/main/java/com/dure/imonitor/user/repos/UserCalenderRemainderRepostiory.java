package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.user.model.UserCalenderRemainder;

public interface UserCalenderRemainderRepostiory extends MongoRepository<UserCalenderRemainder, Long>{

	UserCalenderRemainder findByCommunityId(String communityId);

	boolean existsByIdAndCommunityId(Long calenderRemainderId, String communityId);

	UserCalenderRemainder findByIdAndCommunityId(Long calenderRemainderId, String communityId);

	UserCalenderRemainder findByCommunityIdAndRemainderType(String communityId, String remainderType);

	boolean existsByCommunityId(String communityId);

}
