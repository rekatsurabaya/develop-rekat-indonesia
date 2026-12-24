package com.dure.imonitor.redis.service;

import java.util.List;

public interface RedisService<T> {
    void add(final String key, T value);
    T get(String key);
    void flushAll();
    void delete(String key);
    void update(String key,T value);
    List<String> getKeyByValue(String value);
    void deleteByCommunityIdAndValue(String communityId, String value);
    void deleteByCommunityId(String communityId);
    void deleteMasterLocByCommunityId(String communityId);
}
