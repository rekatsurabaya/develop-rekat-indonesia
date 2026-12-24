package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.ApplicantDailyJobDetails;

@Repository
public interface ApplicantDailyJobDetailsRepository extends MongoRepository<ApplicantDailyJobDetails, Long>{

	ApplicantDailyJobDetails findByUserIdAndAdherenceJobIdAndTimeDurationAndExecutionDateAndIsactiveTrue(Long userId,
			Long adherenceJobId, String timeDuration, String date);

	boolean existsByAdherenceJobIdAndUserIdAndIsactiveTrue(Long adherenceJobId, Long userId);

	List<ApplicantDailyJobDetails> findByAdherenceJobIdAndUserIdAndIsactiveTrue(Long adherenceJobId, Long userId);

	List<ApplicantDailyJobDetails> findByAdherenceJobIdAndUserIdAndExecutionDateAndIsactiveTrue(Long adherenceJobId,
			Long userId, String currentDate);

	List<ApplicantDailyJobDetails> findByAdherenceJobIdAndUserIdAndExecutionDateInAndIsactiveTrue(Long adherenceJobId,
			Long userId, List<String> inBetweenDays);

	List<ApplicantDailyJobDetails> findByUserIdAndAdherenceJobIdAndExecutionDateAndIsactiveTrue(Long userId,
			Long adherenceJobId, String date);

	boolean existsByAdherenceJobIdAndSocialUIDAndIsactiveTrue(Long adherenceJobId, String socialUID);

	List<ApplicantDailyJobDetails> findByAdherenceJobIdAndSocialUIDAndExecutionDateAndIsactiveTrue(Long adherenceJobId,
			String socialUID, String currentDate);

	List<ApplicantDailyJobDetails> findByAdherenceJobIdAndSocialUIDAndIsactiveTrue(Long adherenceJobId,
			String socialUID);

	List<ApplicantDailyJobDetails> findByAdherenceJobIdAndSocialUIDAndExecutionDateInAndIsactiveTrue(
			Long adherenceJobId, String socialUID, List<String> inBetweenDays);

	List<ApplicantDailyJobDetails> findBySocialUIDAndAdherenceJobIdAndExecutionDateAndIsactiveTrue(String socialUID,
			Long adherenceJobId, String date);

	List<ApplicantDailyJobDetails> findByAdherenceJobIdAndExecutionDateAndIsactiveTrue(Long adherenceJobId,
			String date);

	boolean existsByAdherenceJobIdAndExecutionDateAndIsactiveTrue(Long adherenceJobId, String currentDate);

}
