package com.dure.imonitor.user.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.user.model.ApplicantBroadCastMessages;


public interface ApplicantBroadCastMessagesRepository extends MongoRepository<ApplicantBroadCastMessages, Long> {

	List<ApplicantBroadCastMessages> findByUserIdAndCommunityId(Long userId, String communityId);

	List<ApplicantBroadCastMessages> findByCommunityId(String communityId);

}
