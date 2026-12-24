package com.dure.imonitor.redis.repos;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

@Repository
public class RedisRepository<T> {

    @Autowired
    private RedisTemplate<String, T> redisTemplate;
    
  	@Value("${spring.data.mongodb.authentication-database}")
	String dbIdentifier;
	
	@Value("${server.name}")
	String serverName;

    public void selectDb(int db) {
        redisTemplate.execute((RedisCallback<String>) exe -> {
            exe.select(db);
            return "ok";
        });
    }

    public void add(final String key, final T value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public T get(String key) {
        return (T) redisTemplate.opsForValue().get(key);
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public void addIfAbsent(final String key, final T value) {
        redisTemplate.opsForValue().setIfAbsent(key, value);
    }

    public void flushAll() {
        redisTemplate.execute((RedisCallback<? extends Object>) exe -> {
            exe.flushAll();
            return "ok";
        });
    }

    public void update(String key, final T value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public List<String> getKeyByValue(String value) {
        Set<String> redisKeys = redisTemplate.keys(value+"*"+serverName);
        if (CollectionUtils.isEmpty(redisKeys)){
            redisKeys = redisTemplate.keys("*"+value+"*"+serverName);
        }
        List<String> keys = new ArrayList<>(redisKeys);
        return keys;
    }

    public void deleteByCommunityIdAndValue(String communityId, String value) {
        List<String> keyList = getKeyByValue(value);
        if (!CollectionUtils.isEmpty(keyList)) {
            List<String> updatedKeys = keyList.stream().filter(key -> key.contains(communityId)).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(updatedKeys)){
                updatedKeys.forEach(this::delete);
            }
        }
    }
    
    public void deleteByCommunityId(String communityId) {
    	// TODO Auto-generated method stub
    	
//    		CumulativeAndMonth
//    		ServiceIndicatorWiseLineChart
//    		IndicatorsDistrictWise
//    		IndicatorWiseDemographics
//    		SocialIndicator
    	Set<String> indicatorWiseData = redisTemplate.keys("IndicatorWiseData:*"+communityId+"*");
    	Set<String> cumulativeAndMonth = redisTemplate.keys("CumulativeAndMonth:*"+communityId+"*");
    	Set<String> serviceIndicatorWiseLineChart = redisTemplate.keys("ServiceIndicatorWiseLineChart:*"+communityId+"*");
    	Set<String> indicatorsDistrictWise = redisTemplate.keys("IndicatorsDistrictWise:*"+communityId+"*");
    	Set<String> indicatorWiseDemographics = redisTemplate.keys("IndicatorWiseDemographics:*"+communityId+"*");
    	Set<String> socialIndicator = redisTemplate.keys("SocialIndicator:*"+communityId+"*");
    	
    	//IndicatorWiseData
    	if (!CollectionUtils.isEmpty(indicatorWiseData)){
    		indicatorWiseData.forEach(this::delete);
           }
    	//CumulativeAndMonth
    	if (!CollectionUtils.isEmpty(cumulativeAndMonth)){
    		cumulativeAndMonth.forEach(this::delete);
            }
    	//ServiceIndicatorWiseLineChart
    	if (!CollectionUtils.isEmpty(serviceIndicatorWiseLineChart)){
    		serviceIndicatorWiseLineChart.forEach(this::delete);
            }
    	//IndicatorsDistrictWise
    	if (!CollectionUtils.isEmpty(indicatorsDistrictWise)){
    		indicatorsDistrictWise.forEach(this::delete);
            }
    	//IndicatorWiseDemographics
    	if (!CollectionUtils.isEmpty(indicatorWiseDemographics)){
    		indicatorWiseDemographics.forEach(this::delete);
            }
    	//SocialIndicator
    	if (!CollectionUtils.isEmpty(socialIndicator)) {
    		socialIndicator.forEach(this::delete);
    	}
    	
    }
    public void deleteMasterLocByCommunityId(String communityId) {
    	
		Set<String> masterCountry = redisTemplate.keys("MasterCountryCommunity:*"+communityId+"*");
		Set<String> masterProvince = redisTemplate.keys("MasterProvinceCommunity:*"+communityId+"*");
	
		if (!CollectionUtils.isEmpty(masterCountry)){
			masterCountry.forEach(this::delete);
        }
		if (!CollectionUtils.isEmpty(masterProvince)){
			masterProvince.forEach(this::delete);
        }
	}

}
