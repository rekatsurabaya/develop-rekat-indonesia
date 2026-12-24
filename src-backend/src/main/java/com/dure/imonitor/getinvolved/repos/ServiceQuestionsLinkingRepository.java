package com.dure.imonitor.getinvolved.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getinvolved.model.ServiceQuestionsLinking;

@Repository
public interface ServiceQuestionsLinkingRepository extends MongoRepository<ServiceQuestionsLinking, Long> {

	boolean existsByServiceIdAndQuestionId(Long serviceId, Long questionId);

	void deleteByServiceIdAndQuestionId(Long serviceId, Long questionId);

	List<ServiceQuestionsLinking> findByServiceIdAndQuestionId(Long serviceId, Long questionId);

	ServiceQuestionsLinking findByServiceIdAndQuestionIdAndIsactiveIsTrue(Long serviceId, Long questionId);

	boolean existsByServiceIdAndQuestionIdAndIsactiveIsTrue(Long serviceId, Long id);

}
