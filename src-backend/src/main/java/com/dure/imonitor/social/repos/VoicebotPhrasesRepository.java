package com.dure.imonitor.social.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.social.model.VoicebotPhrases;


public interface VoicebotPhrasesRepository extends MongoRepository<VoicebotPhrases, Long>  {

	VoicebotPhrases findByCommunityIdAndComponentId(String communityId, Integer componentId);

	List<VoicebotPhrases> findByCommunityId(String communityId);

	boolean existsByCommunityId(String communityId);

	VoicebotPhrases findByIdAndCommunityIdAndComponentId(long id, String communityId, Integer componentId);

	boolean existsByIdAndCommunityIdAndComponentId(long id, String communityId, Integer componentId);

	VoicebotPhrases findByCommunityIdAndComponentIdAndLanguageId(String communityId, Integer componentId,
			Long languageId);

	List<VoicebotPhrases> findByCommunityIdAndLanguageId(String communityId, Long languageId);

	boolean existsByCommunityIdAndLanguageId(String communityId, Long languageId);

	boolean existsByCommunityIdAndComponentIdAndLanguageId(String communityId, Integer componentId, Long languageId);

}
