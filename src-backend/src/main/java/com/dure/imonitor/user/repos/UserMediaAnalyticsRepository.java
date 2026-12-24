package com.dure.imonitor.user.repos;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserMediaAnalytics;

@Repository
public interface UserMediaAnalyticsRepository extends MongoRepository<UserMediaAnalytics, Long> {



	
	    List<UserMediaAnalytics> findByStartDateBetween(Date startDate, Date endDate);
	    List<UserMediaAnalytics> findByVideoIdAndStartDateBetween(String videoId, Date startDate, Date endDate);
	    List<UserMediaAnalytics> findByVideoIdInAndStartDateBetween(List<String> videoIds, Date startDate, Date endDate);
	    List<UserMediaAnalytics> findByVideoIdIn(List<String> videoIds);

		long countByStartDateGreaterThanEqualAndEndDateLessThanEqualAndVideoIdIn(Date startDate, Date endDate,
				List<String> videoIds);
		List<UserMediaAnalytics> findByStartDateBetween(Date startDate, Date endDate, List<String> videoIds);
		List<UserMediaAnalytics> findByStartDateBetweenAndVideoIdIn(Date startDate, Date endDate,
				List<String> videoIds);
		List<UserMediaAnalytics> findByVideoId(String videoId);
		long countByStartDateGreaterThanEqualAndEndDateLessThanEqualAndVideoIdIn(Date startDate, Date endDate,
				String videoId);
		List<UserMediaAnalytics> findByVideoIdInAndStartDateBetween(String videoId, Date startDate, Date endDate);
		List<UserMediaAnalytics> findByVideoIdIn(String videoId);
		List<UserMediaAnalytics> findByVideoIdInAndStartDateLessThanEqual(String videoId, Date currentDate);
		long countByStartDateGreaterThanEqualAndEndDateLessThanEqualAndVideoIdIn(Date currentDate, String videoId);
		
		

}
