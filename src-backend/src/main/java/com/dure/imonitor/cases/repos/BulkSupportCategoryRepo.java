package com.dure.imonitor.cases.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cases.model.BulkSupportCategory;


@Repository
public interface BulkSupportCategoryRepo extends MongoRepository<BulkSupportCategory, Long> {

	List<BulkSupportCategory> findByCaseId(int i);

	

}