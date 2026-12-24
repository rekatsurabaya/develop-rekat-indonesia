package com.dure.imonitor.firebasedata.firebaseRepository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.firebasedata.firebaseModel.FirebaseUrls;
@Repository
public interface FirebaseRepo extends MongoRepository<FirebaseUrls,Long> {
	@Override
	public List<FirebaseUrls> findAll();

}
