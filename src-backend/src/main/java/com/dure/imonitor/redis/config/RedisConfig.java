package com.dure.imonitor.redis.config;
 
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.data.redis.serializer.StringRedisSerializer;
 
@EnableRedisRepositories
@Configuration
public class RedisConfig<T> {
 
	@Value("${spring.redis.host:127.0.0.1}")
	private String host;
	@Value("${spring.redis.port:6379}")
	private Integer port;
	@Value("${spring.redis.database:0}")
	private Integer database;
	@Value("${spring.redis.password:null}")
	private String password;

 
    @Bean
	JedisConnectionFactory jedisConnectionFactory() {
		RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration(host, port);
		redisStandaloneConfiguration.setDatabase(database);
		
		if (password != null && !"null".equalsIgnoreCase(password) ) {
			redisStandaloneConfiguration.setPassword(password);
			JedisClientConfiguration jedisClientConfiguration = JedisClientConfiguration.builder().useSsl().build();
			return new JedisConnectionFactory(redisStandaloneConfiguration, jedisClientConfiguration);
		} else {
			return new JedisConnectionFactory(redisStandaloneConfiguration);
		}
	}
 
    @Bean
    public RedisTemplate<String,T> redisTemplate(JedisConnectionFactory jedisConnectionFactory) {
        RedisTemplate<String, T> template = new RedisTemplate<>();
        template.setConnectionFactory(jedisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        return template;
    }
}