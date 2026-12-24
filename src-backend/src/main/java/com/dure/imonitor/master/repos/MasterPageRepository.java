package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterPage;

@Repository
public interface MasterPageRepository extends MongoRepository<MasterPage,Integer>{
	
	List<MasterPage> findByIsactive(Boolean isactive);
	 

}
