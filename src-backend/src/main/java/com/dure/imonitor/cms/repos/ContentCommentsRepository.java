package com.dure.imonitor.cms.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cms.model.ContentComments;



@Repository
public interface ContentCommentsRepository extends MongoRepository <ContentComments,Long> {

	boolean existsByContentIdAndLanguageIdAndCommunityId(Long contentId,Integer languageId, String communityId);

	List<ContentComments> findByContentIdAndLanguageIdAndCommunityId(Long contentId,Integer languageId, String communityId);

	List<ContentComments> findByContentIdAndLanguageIdAndCommunityIdAndIsactive(Long contentId,Integer languageId, String communityId,Boolean isActive);

	List<ContentComments> findByCommunityIdAndUserId(String communityId, Long userId);

	boolean existsByContentIdAndCommunityId(Long contentId,String communityId);

	List<ContentComments> findByContentIdAndCommunityIdAndIsactive(Long contentId, String communityId, Boolean isactive);

	List<ContentComments> findByContentIdAndCommunityId(Long contentId, String communityId);


}
