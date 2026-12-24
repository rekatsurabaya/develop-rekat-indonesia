package com.dure.imonitor.cases.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.CaseSetSurveySubmissionType;

/**
 * CaseSetSurveySubmissionTypeRepository to handle all
 * CaseSetSurveySubmissionType API's call interactions with database
 * 
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface CaseSetSurveySubmissionTypeRepository extends MongoRepository<CaseSetSurveySubmissionType, Long> {

	boolean existsByName(String name);

	CaseSetSurveySubmissionType findByName(String name);

}
