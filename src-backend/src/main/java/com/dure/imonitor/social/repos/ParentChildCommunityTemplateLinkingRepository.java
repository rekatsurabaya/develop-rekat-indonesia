package com.dure.imonitor.social.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.social.model.ParentChildCommunityTemplateLinking;




public interface ParentChildCommunityTemplateLinkingRepository extends MongoRepository<ParentChildCommunityTemplateLinking, Long>  {

	ParentChildCommunityTemplateLinking findByCommunityId(String communityId);

	ParentChildCommunityTemplateLinking findByCommunityIdAndTemplateType(String communityId, String templateType);

}
