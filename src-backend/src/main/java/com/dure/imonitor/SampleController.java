//package com.dure.imonitor;
//
//import java.util.Map;
//
//import org.springframework.security.oauth2.provider.OAuth2Authentication;
//import org.springframework.security.oauth2.provider.authentication.OAuth2AuthenticationDetails;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequestMapping("/")
//public class SampleController {
//	@GetMapping
//	public String currentUser(OAuth2Authentication oAuth2AuthenticationDetails){
//		String userData = oAuth2AuthenticationDetails.getName();
//		if(!userData.isEmpty()) {
//			System.out.println("User Auth Data----->>>>"+userData);
//			return userData;
//		}else {
//			userData =  "User Not Found";
//			return userData;
//		}
//	}
//}
