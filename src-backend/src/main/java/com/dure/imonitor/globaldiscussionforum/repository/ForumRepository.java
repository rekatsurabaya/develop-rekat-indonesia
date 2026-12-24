package com.dure.imonitor.globaldiscussionforum.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.globaldiscussionforum.model.ForumStructure;

@Repository
public interface ForumRepository extends MongoRepository<ForumStructure, Long> {
//
//	ForumStructure findByCommunityIdAndForumName(String communityId, String ForumName);
//
//	boolean existsByCommunityIdAndForumName(String communityId, String ForumName);
//
	boolean existsByIdAndCommunityId(Long id, String communityId);
//
	boolean existsByCommunityIdAndForumName(String communityId, String forumName);
//
//	boolean existsByIdAndCommunityIdAndLanguageId(Long id, String communityId, Integer languageId);
//
//	boolean existsByCommunityId(String globalCommunityId);
//
//	boolean existsByCommunityIdAndLanguageId(String communityId, Integer languageId);
//
	List<ForumStructure> findByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	List<ForumStructure> findByCommunityIdAndLanguageIdAndIsactive(String communityId, Long languageId, Boolean isactive);
	
	List<ForumStructure> findByCommunityId(String communityId);
	
	List<ForumStructure> findByCommunityIdAndIsactiveIsTrue(String communityId);
//
//	List<ForumStructure> findByCommunityId(String communityId);
//
//	boolean existsByCommunityIdAndIdAndIsactiveTrue(String communityId, Long ForumId);
//
}
