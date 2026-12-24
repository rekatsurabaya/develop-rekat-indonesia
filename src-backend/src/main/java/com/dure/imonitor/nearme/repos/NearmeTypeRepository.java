package com.dure.imonitor.nearme.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.nearme.model.NearmeType;

@Repository
public interface NearmeTypeRepository extends MongoRepository<NearmeType, Long> {
	
	List<NearmeType> findByIsactive(Boolean isactive);

	boolean existsByType(String type);

	boolean existsByIdAndType(Long id, String type);

	boolean existsByIdAndTypeAndCode(Long id, String type, String code);

	boolean existsByTypeAndCode(String type, String code);

	boolean existsByIdAndCode(Long id, String code);

	boolean existsByCode(String code);

	boolean existsByLabel(String label);

	boolean existsByIdAndLabel(Long id, String label);

	boolean existsByLabelAndType(String label, String type);

	List<NearmeType> findByIsactiveOrderByIdAsc(Boolean isactive);

	boolean existsByLabelAndId(String label, Long id);

	NearmeType findByType(String type);


}
