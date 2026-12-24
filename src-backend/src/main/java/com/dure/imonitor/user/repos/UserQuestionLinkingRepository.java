package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserQuestionLinking;

@Repository
public interface UserQuestionLinkingRepository extends MongoRepository<UserQuestionLinking, Long> {

	boolean existsByQuestionId(Long questionId);

	UserQuestionLinking findByQuestionId(Long questionId);
}
