package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.ExcelGenerationDates;

public interface ExcelGenerationDatesRepository extends MongoRepository<ExcelGenerationDates, Long>{
		ExcelGenerationDates findByCommunityId(String communityId);

}
