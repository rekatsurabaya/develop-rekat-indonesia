package com.dure.imonitor.cms.repos;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cms.model.CmsPinnedData;

@Repository
public interface ContentPinnedDataRepository extends MongoRepository <CmsPinnedData,Long> {

	boolean existsByCommunityIdAndContentId(String communityId,Long contentId);

	CmsPinnedData findByCommunityIdAndContentId(String communityId,Long contentId);

	Long countByCommunityIdAndIsActiveTrueAndLastModifiedDateBetween(String communityId, Date from, Date from2);

	boolean existsByCommunityIdAndParentId(String communityId, Long contentId);

	List<CmsPinnedData> findByCommunityIdAndParentId(String communityId, Long contentId);

	boolean existsByCommunityIdAndContentIdAndLanguageId(String communityId, Long contentId, Integer languageId);

	CmsPinnedData findByCommunityIdAndContentIdAndLanguageId(String communityId, Long contentId, Integer languageId);


}
