package com.dure.imonitor.cms.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cms.model.ContentLikes;



@Repository
public interface ContentLikesRepository extends MongoRepository <ContentLikes,Long> {

	boolean existsByContentIdAndLanguageIdAndCommunityId(Long contentId,Integer languageId, String communityId);

	List<ContentLikes> findByContentIdAndLanguageIdAndCommunityId(Long contentId, Integer languageId,String communityId);

	boolean existsByContentIdAndLanguageIdAndCommunityIdAndUserId(Long contentId,Integer languageId, String communityId, Long userId);

	ContentLikes findByContentIdAndLanguageIdAndCommunityIdAndUserId(Long contentId,Integer languageId, String communityId, Long userId);

	List<ContentLikes> findByCommunityIdAndUserId(String communityId, Long userId);

	boolean existsByContentIdAndCommunityId(Long contentId, String communityId);

	List<ContentLikes> findByContentIdAndCommunityId(Long contentId, String communityId);

    boolean existsByContentIdAndCommunityIdAndUserId(Long contentId, String communityId, Long userId);

	ContentLikes findByContentIdAndCommunityIdAndUserId(Long contentId, String communityId, Long userId);

	

	List<ContentLikes> findByCommunityIdAndUserIdAndLanguageIdInOrderByLanguageId(String communityId, Long userId,
			List<Integer> languageIds);

	List<ContentLikes> findByCommunityId(String communityId);

	

	


}
