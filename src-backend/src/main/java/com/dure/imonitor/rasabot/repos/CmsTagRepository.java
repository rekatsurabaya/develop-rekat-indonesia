package com.dure.imonitor.rasabot.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.rasabot.model.CmsTags;

public interface CmsTagRepository extends MongoRepository<CmsTags, Long>{

	boolean existsByIdAndContentIdAndLanguageId(Long id, long contentId, Integer languageId);

	CmsTags findByIdAndContentIdAndLanguageId(Long id, long contentId, Integer languageId);

	boolean existsByIdAndCommunityIdAndContentIdAndLanguageId(Long id, String communityId, long contentId,
			Integer languageId);

	CmsTags findByIdAndCommunityIdAndContentIdAndLanguageId(Long id, String communityId, long contentId,
			Integer languageId);

	CmsTags findByIdAndCommunityIdAndContentIdAndLanguageIdAndIsactiveTrue(Long id, String communityId, long contentId,
			Integer languageId);

	List<CmsTags> findByCommunityIdAndLanguageIdAndTagsRegexAndIsactiveTrue(String communityId, Integer languageId, String tagToSearch);

	CmsTags findByCommunityIdAndContentIdAndLanguageIdAndIsactiveTrue(String communityId, long contentId, Integer languageId);

	List<CmsTags> findByCommunityIdAndLanguageIdAndIsactiveTrue(String communityId, Integer languageId);

	List<CmsTags> findByCommunityIdAndLanguageIdAndTagsRegexAndAndContentIdNotInAndIsactiveTrue(String communityId,
			Integer languageId, String tag, long contentId);

	boolean existsByCommunityIdAndContentIdAndLanguageIdAndIsactiveTrue(String communityId, long contentId, int i);

}
