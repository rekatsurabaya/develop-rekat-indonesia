package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.ChartConfig;

@Repository
public interface ChartConfigRepository extends MongoRepository<ChartConfig, Long> {
	
	Long countByCommunityIdAndTemplateSectionIdAndLanguageId(String CommunityId, Long templateSectionId, Long languageId);
	
	Long countByCommunityIdAndTemplateSectionIdAndTemplateSubSectionIdAndLanguageId(String CommunityId, Long templateSectionId, Long templateSubSectionId, Long languageId);

	List<ChartConfig> findByCommunityIdAndTemplateSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String CommunityId, Long templateSectionId, Long languageId);
	
	List<ChartConfig> findByCommunityIdAndTemplateSectionIdAndTemplateSubSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(String CommunityId, Long templateSectionId, Long templateSubSectionId, Long languageId);
}
