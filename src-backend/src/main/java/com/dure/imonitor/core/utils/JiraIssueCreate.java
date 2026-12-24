package com.dure.imonitor.core.utils;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;

import javax.imageio.ImageIO;

import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.atlassian.jira.rest.client.api.AuthenticationHandler;
import com.atlassian.jira.rest.client.api.IssueRestClient;
import com.atlassian.jira.rest.client.api.JiraRestClient;
import com.atlassian.jira.rest.client.api.domain.BasicIssue;
import com.atlassian.jira.rest.client.api.domain.IssueType;
import com.atlassian.jira.rest.client.api.domain.input.IssueInput;
import com.atlassian.jira.rest.client.api.domain.input.IssueInputBuilder;
import com.atlassian.jira.rest.client.auth.BasicHttpAuthenticationHandler;
import com.atlassian.jira.rest.client.internal.async.AsynchronousJiraRestClientFactory;
import com.dure.imonitor.community.model.JiraConfiguration;
import com.dure.imonitor.community.repos.JiraConfigurationRepository;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;

@Component
public class JiraIssueCreate {
	
	@Value("${jirautility.username:null}")
	private String username;
	
	@Value("${jirautility.password:null}")
	private String password;
	
	@Value("${dure.jira.screenshot.path:null}")
	private String path;
	
	@Autowired
	JiraConfigurationRepository jiraConfigurationRepository;
	
	
    public String createJiraIssue(String communityId,String summary,String description) throws Exception {
      //  System.setProperty("javax.net.ssl.trustStore", "C:/Demo/myTrustStore");

        URI jiraServerUri = URI.create("https://dure.atlassian.net");

        AsynchronousJiraRestClientFactory factory = new AsynchronousJiraRestClientFactory();
        
        JiraConfiguration jiraConfiguration = jiraConfigurationRepository.findByCommunityId(communityId);
        
        if(jiraConfiguration!=null) {
        	
        	String projectKey = jiraConfiguration.getProjectKey();
        	Long priorityId = jiraConfiguration.getPriorityId();
        	Long IssueId = jiraConfiguration.getIssueId();

        AuthenticationHandler auth = new BasicHttpAuthenticationHandler(jiraConfiguration.getUsername(), jiraConfiguration.getApiKey());
        JiraRestClient restClient = factory.create(jiraServerUri, auth);
        IssueRestClient issueClient = restClient.getIssueClient();
        
       

        try {
            IssueInputBuilder iib = new IssueInputBuilder();
            IssueType issuetype = new IssueType(null, IssueId, "Task", false, null, null);
            iib.setProjectKey(projectKey);
            iib.setSummary(summary);
            iib.setIssueType(issuetype);
            iib.setDescription(description);
            if(priorityId!=null) {
            iib.setPriorityId(priorityId);
            }
           // iib.setAssigneeName("aman.raghav@duretechnologies.com");
           // iib.setReporterName("");
            iib.setDueDate(new DateTime());

          //  iib.setFieldInput(new FieldInput("cust_field_5445", "Custom Value 1"));

          //  iib.setFieldInput(new FieldInput("cust_field_599", ComplexIssueInputFieldValue.with("value", "Testing")));

           // iib.setFieldInput(new FieldInput(IssueFieldId.COMPONENTS_FIELD, "value"));

            IssueInput issue = iib.build();
            BasicIssue issueObj = issueClient.createIssue(issue).claim();

            String response = issueObj.getKey();
            return response;
        } finally {
            restClient.close();
        }}
        else {
        	throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
        }

    }
    
    public String addAttachmentToJIRA(String communityId,String issueId,String filepath) throws IOException {
    	  HttpHeaders headers = new HttpHeaders();
    	    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    	    JiraConfiguration jiraConfiguration = jiraConfigurationRepository.findByCommunityId(communityId);
            
            if(jiraConfiguration!=null) {
    	    
    	    headers.setBasicAuth(jiraConfiguration.getUsername(), jiraConfiguration.getApiKey());
    	    headers.set("X-Atlassian-Token", "no-check");
    	    //File sampleFile = new File(filepath);
    	  
    	    URL url = new URL(filepath);
    	    BufferedImage img = ImageIO.read(url);
    	    File sampleFile = new File(path+issueId+".png");
    	    ImageIO.write(img, "png", sampleFile);
    	  
    	    MultiValueMap<String, String> fileMap = new LinkedMultiValueMap<>();
    	    ContentDisposition contentDisposition = ContentDisposition
    	            .builder("form-data")
    	            .name("file")
    	            .filename(sampleFile.getName())
    	            .build();
    	    fileMap.add(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString());
    	    byte[] fileContent = Files.readAllBytes(sampleFile.toPath());
    	    HttpEntity<byte[]> fileEntity = new HttpEntity<>(fileContent, fileMap);
    	    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    	    body.add("file", fileEntity);

    	    HttpEntity<MultiValueMap<String, Object>> requestEntity =
    	            new HttpEntity<>(body, headers);
    	    try {
    	        String addAttachUrl = "https://dure.atlassian.net/rest/api/2/issue/"+issueId+"/attachments";
    	        RestTemplate restTemplate = new RestTemplate();
    	        ResponseEntity<String> response = restTemplate.exchange(
    	                addAttachUrl,
    	                HttpMethod.POST,
    	                requestEntity,
    	                String.class);
    	    } catch (HttpClientErrorException e) {
    	        e.printStackTrace();
    	    }
			return "Attachment added successfully";
    }
            else {
            	throw new BadRequestException(ErrorMessages.DATA_NOT_FOUND);
            }
    }
   

}