package com.dure.imonitor.redis.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.redis.service.RedisService;

@RestController
@RequestMapping("/v1.0/redis")
public class RedisController {

    @Autowired
    RedisService redisService;

    @GetMapping("/flushAll")
    public void flushAll() {
        redisService.flushAll();
    }

    @PostMapping("")
    public void add(@RequestParam String key, @RequestParam String message) {
        redisService.add(key, message);
    }

    @DeleteMapping("/{key}")
    public void delete(@PathVariable String key){
        redisService.delete(key);
    }

    @PutMapping("")
    public void update(@RequestParam String key, @RequestParam String message){
        redisService.update(key, message);
    }

    @GetMapping("")
    public String get(@RequestParam String key) {
        return (String) redisService.get(key);
    }

    @GetMapping("/{value}")
    public List<String> getKeyByValue(@PathVariable String value){
        return redisService.getKeyByValue(value);
    }
}
