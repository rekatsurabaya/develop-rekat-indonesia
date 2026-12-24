package com.dure.imonitor.globaldiscussionforum.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.globaldiscussionforum.model.PostStructure;

@Repository
public interface PostRepository extends MongoRepository<PostStructure, Long> {
	//
//		ForumStructure findByCommunityIdAndForumName(String communityId, String ForumName);
	//
//		boolean existsByCommunityIdAndForumName(String communityId, String ForumName);
	//
	boolean existsByIdAndCommunityId(Long id, String communityId);

	//
	boolean existsByCommunityIdAndLanguageId(String communityId, Long languageId);
	
//	
//	boolean existsByGlobalForumId(Long globalForumId, Boolean isactive);

	//
//		boolean existsByIdAndCommunityIdAndLanguageId(Long id, String communityId, Integer languageId);
	//
//		boolean existsByCommunityId(String globalCommunityId);
	//
//		boolean existsByCommunityIdAndLanguageId(String communityId, Integer languageId);
	//
	
	List<PostStructure> findByCommunityIdAndLanguageId(String communityId, Long languageId);
	
	List<PostStructure> findByGlobalForumIdAndIsactive(Long globalForumId, Boolean isactive);
	
	List<PostStructure> findByGlobalForumId(Long globalForumId);

	List<PostStructure> findByCommunityIdAndLanguageIdAndIsactive(String communityId, Long languageId,
			Boolean isactive);
	
	boolean existsByIdAndCommunityIdAndUserIdAndIsactiveIsTrue(Long topicId, String communityId, Long userId);
	//
//		List<ForumStructure> findByCommunityId(String communityId);
	//
//		boolean existsByCommunityIdAndIdAndIsactiveTrue(String communityId, Long ForumId);
	//
}
