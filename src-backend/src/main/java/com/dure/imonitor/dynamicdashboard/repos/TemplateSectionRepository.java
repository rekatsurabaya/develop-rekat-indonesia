package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.TemplateSection;

@Repository
public interface TemplateSectionRepository extends MongoRepository<TemplateSection, Long> {

	Long countByCommunityIdAndTemplateIdAndLanguageId(String communityId, Long templateId, Long languageId);

	List<TemplateSection> findByCommunityIdAndTemplateIdAndLanguageId(String communityId, Long templateId, Long languageId);

}
