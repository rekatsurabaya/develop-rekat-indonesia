package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.MasterLanguage;


@Repository
public interface MasterLanguageRepository extends MongoRepository <MasterLanguage,Long> {

	boolean existsByNameAndLocale(String name, String locale);

	List<MasterLanguage> findByIsactive(Boolean true1);
	
	MasterLanguage findByIdAndIsactive(Long id, Boolean true1);

}
