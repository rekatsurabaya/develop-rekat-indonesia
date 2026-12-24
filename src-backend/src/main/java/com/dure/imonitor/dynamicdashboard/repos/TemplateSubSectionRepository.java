package com.dure.imonitor.dynamicdashboard.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.dynamicdashboard.model.TemplateSubSection;

@Repository
public interface TemplateSubSectionRepository extends MongoRepository<TemplateSubSection, Long> {
	
	Long countByTemplateSectionIdAndLanguageId(Long templateSectionId, Long languageId);
	
	List<TemplateSubSection> findByTemplateSectionIdAndLanguageId(Long templateSectionId, Long languageId);

}
