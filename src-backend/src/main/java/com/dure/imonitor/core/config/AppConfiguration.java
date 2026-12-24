package com.dure.imonitor.core.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import com.dure.imonitor.core.security.filters.EncryptionFilter;
import com.dure.imonitor.core.security.filters.SimpleCORSFilter;
import com.dure.imonitor.core.utils.DureZipFilter;
import com.dure.imonitor.core.utils.mongolistener.MongoEventListener;

/**
 * Application configuration class for application level configuration initialized.
 * 1.0 CORS Filter
 * 2.0 GZip Filter
 * @author Team DureTech
 **/
@Configuration
public class AppConfiguration {
	
	@Bean
   public ModelMapper modelMapper() {
	   ModelMapper modelMapper = new ModelMapper();
	    modelMapper.getConfiguration()
	        .setMatchingStrategy(MatchingStrategies.STRICT);
      return modelMapper;
   }

   @Bean
   public MongoEventListener userEventListener() {
      return new MongoEventListener();
   }

   @Bean
   public FilterRegistrationBean<SimpleCORSFilter> corsFilter()
   {
      FilterRegistrationBean<SimpleCORSFilter> corsBean = new FilterRegistrationBean<>();
      corsBean.setFilter(new SimpleCORSFilter());
      corsBean.addUrlPatterns("/*");
      corsBean.setOrder(1);
      return corsBean;
   }
   
   @Bean
   public FilterRegistrationBean<EncryptionFilter> encryptionFilter()
   {
      FilterRegistrationBean<EncryptionFilter> corsBean = new FilterRegistrationBean<>();
      corsBean.setFilter(new EncryptionFilter());
      corsBean.addUrlPatterns("/*");
      corsBean.setOrder(2);
      return corsBean;
   }
   
   @Bean
   public FilterRegistrationBean<DureZipFilter> zipFilter()
   {
      FilterRegistrationBean<DureZipFilter> zipBean = new FilterRegistrationBean<>();
      zipBean.setFilter(new DureZipFilter());
      zipBean.addUrlPatterns("/v1.0/*","/v2.0/*","/v3.0/*");
      zipBean.setOrder(3);
      return zipBean;
   }
   
   /*@Autowired
   public void setMapKeyDotReplacement(MappingMongoConverter mongoConverter) {
       mongoConverter.setMapKeyDotReplacement("");
   }*/
   
   @Bean
   public RestTemplate restTemplate() {
       return new RestTemplate();
   }
}