package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterCategory;

@Repository
public interface MasterCategoryRepository extends MongoRepository<MasterCategory,Long>{

	List<MasterCategory> findByIsactive(Boolean true1);

}
