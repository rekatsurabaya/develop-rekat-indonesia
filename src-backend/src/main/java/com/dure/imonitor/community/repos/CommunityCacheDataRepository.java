package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunityCacheData;
import com.mongodb.BasicDBObject;

@Repository
public interface CommunityCacheDataRepository extends MongoRepository<CommunityCacheData,Long>{
	boolean existsByKey(String request);
	
	Object findByKey(String key);
	
	CommunityCacheData findByKeyAndKeyIdentifier(String key, String keyIdentifier);

	boolean existsByKeyAndKeyIdentifier(String key, String keyIdentifier);
	@Aggregation(pipeline=
		{
				"""
				{ $match: {  keyIdentifier: { $regex:'getApplicantByFilter'}
				}}\
				""",
				"{$group:{_id: {key:'$key'}}}",
				"{$project:{_id:0, key:'$_id.key'}}"
			})
	List<BasicDBObject> updateApplicantFilterCached();
	
	@Aggregation(pipeline=
		{
				"""
				{ $match: {  keyIdentifier: { $regex:'getReportLineListDataRequest'}
				}}\
				""",
				"{$group:{_id: {key:'$key'}}}",
				"{$project:{_id:0, key:'$_id.key'}}"
			})
	List<BasicDBObject> updateReportLineListCached();

}
