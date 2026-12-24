package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.TemplateCommunityLinking;

@Repository
public interface TemplateCommunityLinkingRepository extends MongoRepository<TemplateCommunityLinking, Long> {

	Boolean existsByCommunityIdAndTemplateIdAndLanguageId(String communityId, Long templateId, Long languageId);
	
	Long countByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	List<TemplateCommunityLinking> findByCommunityIdAndLanguageId(String communityId, Long languageId);
	
}
