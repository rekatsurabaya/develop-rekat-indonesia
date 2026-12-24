package com.dure.imonitor.redis.service.impl;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dure.imonitor.redis.repos.RedisRepository;
import com.dure.imonitor.redis.service.RedisService;

@Service
public class RedisServiceImpl<T> implements RedisService<T> {

    @Autowired
    private RedisRepository<T> redisRepository;

    @Async
    @Override
    public void add(String key, T value) {
        redisRepository.add(key, value);
    }

    @Override
    public T get(String key) {
        return redisRepository.get(key);
    }

    @Override
    public void flushAll() {
        redisRepository.flushAll();
    }

    @Async
    @Override
    public void delete(String key) {
        redisRepository.delete(key);
    }

    @Async
    @Override
    public void update(String key, T value) {
        redisRepository.update(key, value);
    }

    @Override
    public List<String> getKeyByValue(String value) {
        return redisRepository.getKeyByValue(value);
    }

    @Async
    @Override
    public void deleteByCommunityIdAndValue(String communityId, String value) {
        if (!StringUtils.isEmpty(communityId) && !StringUtils.isEmpty(value)) {
            redisRepository.deleteByCommunityIdAndValue(communityId, value);
        }
    }
    
    @Override
    public void deleteByCommunityId(String communityId) {
        if (!StringUtils.isEmpty(communityId)) {
            redisRepository.deleteByCommunityId(communityId);
        }
    
     }
    
    @Override
    	public void deleteMasterLocByCommunityId(String communityId) {
    		   if (!StringUtils.isEmpty(communityId)) {
    	            redisRepository.deleteMasterLocByCommunityId(communityId);
    	        }
    	}
}
