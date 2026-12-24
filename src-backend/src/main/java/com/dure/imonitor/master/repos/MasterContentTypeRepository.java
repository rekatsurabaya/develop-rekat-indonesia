package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterContentType;


@Repository
public interface MasterContentTypeRepository extends MongoRepository <MasterContentType,Integer> {

	boolean existsByContentType(String contentType);

	List<MasterContentType> findByIsactive(boolean b);

	List<MasterContentType> findByContentId(Integer i);

	List<MasterContentType> findByContentType(String string);


}
