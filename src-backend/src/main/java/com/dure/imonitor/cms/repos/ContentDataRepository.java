package com.dure.imonitor.cms.repos;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cms.model.ContentData;



@Repository
public interface ContentDataRepository extends MongoRepository <ContentData,Long> {

	ContentData findByCommunityIdAndLanguageIdAndContentId(String communityId, Integer languageId,
			Long id);

	boolean existsByContentId(Long contentId);

	boolean existsByCommunityIdAndLanguageIdAndContentIdAndParentId(String communityId, Integer languageId,
			Long contentId, Long parentId);

	ContentData findByCommunityIdAndLanguageIdAndContentIdAndParentId(String communityId, Integer languageId,
			Long contentId, Long parentId);

	boolean existsByCommunityIdAndLanguageIdAndContentId(String communityId, Integer languageId, Long contentId);

	boolean existsByContentIdAndLanguageId(Long contentId, Integer languageId);

	List<ContentData> findByCommunityIdAndLanguageIdAndContentType(String communityId, Integer targetLanguageId,
			String contentType);

	ContentData findByCommunityIdAndLanguageIdAndContentIdAndIsactive(String communityId, Integer languageId,
			Long contentId, Boolean true1);

	boolean existsByCommunityIdAndLanguageIdAndContentType(String communityId, Integer defaultLanguageId,
			String contentType);

	List<ContentData> findDistinctContentTypeByCommunityIdAndLanguageId(String communityId, Long languageId);

	List<ContentData> findByCommunityIdAndContentIdAndParentId(String communityId, Long contentId, long l);

	
	ContentData findByCommunityIdAndLanguageIdAndContentNameIgnoreCaseAndIsactive(String communityId, Integer languageId, String contentName,
			Boolean isactive);

	boolean existsByCommunityIdAndContentIdAndLanguageId(String communityId, Long contentId, Integer languageId);


	List<ContentData> findByCommunityId(String commuityId);

	List<ContentData> findByCommunityIdOrderByLastModifiedDateAsc(String commuityId);


	List<ContentData> findByCommunityIdAndLanguageIdAndIsactiveTrueOrderByLastModifiedDateDesc(String commuityId,
			int i);
	
	Long countByCommunityIdAndLastModifiedDateBetween(String communityId, Date from, Date to);

	ContentData findByCommunityIdAndContentIdAndIsactive(String communityId, Long contentId, Boolean true1);

	ContentData findByCommunityIdAndLanguageIdAndContentIdAndIsactive(String communityId, Long languageId,
			Long contentId, Boolean true1);

	List<ContentData> findByCommunityIdAndParentId(String communityId, long l);

	List<ContentData> findByCommunityIdAndParentIdOrderByContentId(String communityId, long l);

	List<ContentData> findByCommunityIdAndLanguageIdAndParentIdOrderByContentId(String communityId,
			Long languageId, long l);

	List<ContentData> findByCommunityIdAndLanguageIdAndParentIdInOrderByContentId(String communityId, Long valueOf,
			List<Long> parentIds);

	List<ContentData> findByCommunityIdAndLanguageIdAndContentIdInOrderByContentId(String communityId, Long valueOf,
			List<Long> contentIds);

	List<ContentData> findByCommunityIdAndLanguageIdAndIsactiveTrue(String communityId, Integer languageId);

	ContentData findByCommunityIdAndLanguageIdAndContentIdOrderByContentIdDesc(String communityId, Integer languageId,
			Long contentId);

	List<ContentData> findByCommunityIdAndIsactiveTrue(String communityId);

	ContentData findByCommunityIdAndLanguageIdAndContentIdAndIsactiveTrue(String communityId, Integer languageId,
			Long contentId);

	boolean existsByCommunityIdAndLanguageIdAndContentIdAndParentIdAndIsactiveTrue(String communityId,
			Integer languageId, Long contentId, Long parentId);

	ContentData findByCommunityIdAndLanguageIdAndContentIdAndParentIdAndIsactiveTrue(String communityId,
			Integer languageId, Long contentId, Long parentId);

}