package com.dure.imonitor.social.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.social.model.VoicebotTriggerWords;

public interface VoicebotTriggerWordsRepository extends MongoRepository<VoicebotTriggerWords, Long>  {

	VoicebotTriggerWords findByCommunityId(String communityId);

	boolean existsByCommunityId(String communityId);

	VoicebotTriggerWords findByCommunityIdAndLanguageId(String communityId, Long languageId);

	boolean existsByCommunityIdAndLanguageId(String communityId, Long languageId);
}
