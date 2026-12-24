package com.dure.imonitor.word.repository;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.word.model.AbusiveWordModel;

@Repository
public interface AbusiveWordRepository extends MongoRepository<AbusiveWordModel, Long> {

	List<AbusiveWordModel> findByLanguageId(Long languageId);
}
