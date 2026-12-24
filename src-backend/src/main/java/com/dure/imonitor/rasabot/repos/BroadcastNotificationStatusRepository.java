package com.dure.imonitor.rasabot.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.rasabot.model.BroadcastNotificationStatus;

@Repository
public interface BroadcastNotificationStatusRepository  extends MongoRepository<BroadcastNotificationStatus, Long>{

	boolean existsByCommunityIdAndUserIdAndApplicantIdAndBroadcastId(String communityId, Long userId, Long applicantId,
			Long broadCastId);

	BroadcastNotificationStatus findByCommunityIdAndUserIdAndApplicantIdAndBroadcastId(String communityId, Long userId,
			Long applicantId, Long broadCastId);

	boolean existsByCommunityIdAndUserIdAndSocialUIDAndBroadcastId(String communityId, String socialUID, Long userId,
			Long id);

	BroadcastNotificationStatus findByCommunityIdAndUserIdAndSocialUIDAndBroadcastId(String communityId,
			String socialUID, Long userId, Long id);

	boolean existsByCommunityIdAndUserIdAndSocialUIDAndBroadcastId(String communityId, Long userId, String socialUID,
			Long broadCastId);

	BroadcastNotificationStatus findByCommunityIdAndUserIdAndSocialUIDAndBroadcastId(String communityId, Long userId,
			String socialUID, Long broadCastId);

}
