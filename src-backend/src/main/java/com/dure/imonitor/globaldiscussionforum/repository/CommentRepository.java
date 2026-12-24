package com.dure.imonitor.globaldiscussionforum.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.globaldiscussionforum.model.CommentStructure;

@Repository
public interface CommentRepository extends MongoRepository<CommentStructure, Long> {
	
	void deleteByGlobalForumPostId(Long topicId);
	
	boolean existsByIdAndCommunityIdAndUserId(Long commentId, String communityId, Long userId);
	//
//			CommentStructure findByGlobalForumPostId(Long findByGlobalForumPostId);
	//
//			boolean existsByCommunityIdAndForumName(String communityId, String ForumName);
	//
//	boolean existsByIdAndCommunityId(Long id, String communityId);

	//
//	boolean existsByCommunityIdAndLanguageId(String communityId, String forumName, Integer languageId);
	//
//		boolean existsByGlobalForumId(Long globalForumId, Boolean isactive);

	//
//			boolean existsByIdAndCommunityIdAndLanguageId(Long id, String communityId, Integer languageId);
	//
//			boolean existsByCommunityId(String globalCommunityId);
	//
//			boolean existsByCommunityIdAndLanguageId(String communityId, Integer languageId);
	//
//	List<CommentStructure> findByCommunityIdAndLanguageId(String communityId, Integer languageId);
//
//	List<CommentStructure> findByGlobalForumIdAndIsactive(Long globalForumId, Boolean isactive);
//
//	List<CommentStructure> findByGlobalForumId(Long globalForumId);
//
//	List<CommentStructure> findByCommunityIdAndLanguageIdAndIsactive(String communityId, Integer languageId,
//			Boolean isactive);
	//
//			List<ForumStructure> findByCommunityId(String communityId);
	//
//			boolean existsByCommunityIdAndIdAndIsactiveTrue(String communityId, Long ForumId);
	//
}