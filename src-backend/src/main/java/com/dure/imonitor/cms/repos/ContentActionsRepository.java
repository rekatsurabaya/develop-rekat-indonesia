package com.dure.imonitor.cms.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cms.model.ContentActions;



@Repository
public interface ContentActionsRepository extends MongoRepository <ContentActions,Long> {

	boolean existsByContentIdAndLanguageIdAndCommunityId(Long l,Integer languageId, String communityId);

	ContentActions findByContentIdAndLanguageIdAndCommunityId(Long l,Integer lanugageId, String communityId);
	
	List<ContentActions> findByCommunityId(String communityId);
	
	List<ContentActions> findByCommunityIdOrderByTotalViewsAsc(String communityId);

	boolean existsByContentIdAndCommunityId(Long key, String communityId);

	List<ContentActions> findByContentIdAndCommunityId(Long key, String communityId);

	ContentActions findByContentIdAndLanguageIdAndCommunityId(Long key, Long languageId, String communityId);

	List<ContentActions> findByContentIdAndCommunityIdAndLanguageIdNotIn(Long key, String communityId,
			Integer languageId);

	List<ContentActions> findByContentIdAndCommunityIdOrderById(Long contentId, String communityId);

	Long countByContentIdAndLanguageIdAndCommunityId(Long key, Integer languageId, String communityId);

	List<ContentActions> findByCommunityIdAndContentIdAndLanguageId(String communityId, Long key, Integer languageId);
	
	List<ContentActions> findByCommunityIdAndContentIdAndLanguageIdNotIn(String communityId,Long key,Integer languageId);

	

}
