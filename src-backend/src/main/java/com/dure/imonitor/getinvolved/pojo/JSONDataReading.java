package com.dure.imonitor.getinvolved.pojo;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.getinvolved.request.SurveyQuestionnaireRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

public class JSONDataReading {

	public static void main(String[] args) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			JSONObject jsonObject = mapper.readValue(Path.of("C:\\Users\\rahul\\Desktop\\Sample formDef.json files\\formDef 17.json").toFile(),JSONObject.class);
			SurveyDetails surveyDetails = new SurveyDetails();
			SectionDetails sectionDetails = new SectionDetails();
			SurveyQuestionnaireRequest surveyQuestionnaireRequest = new SurveyQuestionnaireRequest();
			SurveySectionQuestionsList surveySectionQuestionsList = new SurveySectionQuestionsList();
			SectionList sectionDataList = new SectionList();
			SurveyList surveyDataList= new SurveyList();
			List<SurveyQuestionnaireRequest> surveyQuestionnaireRequestList = new ArrayList<SurveyQuestionnaireRequest>();
			List<SectionDetails> sectionDetailsList = new ArrayList<SectionDetails>();
			List<SurveyDetails> surveyDetailsList = new ArrayList<SurveyDetails>();
			List<SurveySectionQuestionsList> surveySectionQuestionsDataList = new ArrayList<SurveySectionQuestionsList>();
			List<SectionList> sectionList = new ArrayList<SectionList>();
			List<SurveyList> surveyList = new ArrayList<SurveyList>();
			
			if (jsonObject != null && jsonObject.size() > 0) {
				JSONObject specificationObject = (JSONObject) jsonObject.get("specification");
				//survey part begins
				if (specificationObject != null && specificationObject.size() > 0) {
					JSONObject settingsObject = (JSONObject) specificationObject.get("settings");
					if (settingsObject != null && settingsObject.size() > 0) {
						JSONObject survey = (JSONObject) settingsObject.get("survey");
						if (survey != null && survey.size() > 0) {
							JSONObject surveyDisplayObject = (JSONObject) survey.get("display");
							if (surveyDisplayObject != null && surveyDisplayObject.size() > 0) {
								JSONObject surveyDisplayTitleObject = (JSONObject) surveyDisplayObject.get("title");
								if (surveyDisplayTitleObject != null && surveyDisplayTitleObject.size() > 0) {
									try {
										JSONObject surveyDisplayTitleTextObject = (JSONObject) surveyDisplayTitleObject.get("text");
										String surveyName = surveyDisplayTitleTextObject.getString("default");
										System.out.println("Survey Name" +surveyName);
										surveyDetails = new SurveyDetails();
										surveyDetails.setName(surveyName);
										surveyDetails.setChannelType("ODK");
										surveyDetails.setIsSectionEnabled(true);
										surveyDetails.setLanguageId(1l);
										surveyDetails.setStatus("DRAFT");
										surveyDetailsList.add(surveyDetails);
									} catch (Exception e) {
										String surveyName = surveyDisplayTitleObject.getString("text");
										System.out.println("Survey Name" +surveyName);
										surveyDetails = new SurveyDetails();
										surveyDetails.setName(surveyName);
										surveyDetails.setChannelType("ODK");
										surveyDetails.setIsSectionEnabled(true);
										surveyDetails.setLanguageId(1l);
										surveyDetails.setStatus("DRAFT");
										surveyDetailsList.add(surveyDetails);
									}
									
								}
							}
						}
					}
					
					//survey part end
					
					// for checkbox and radio type questions start
					
					JSONObject choicesObject = (JSONObject) specificationObject.get("choices");
					JSONArray choiceNameArray = new JSONArray();
					Map<String,List<String>> mapOfChoiceObject = new HashMap<String,List<String>>();
					List<String> optionValues = new ArrayList<String>();
					Iterator <String> listOfChoiceNames = choicesObject.keys();
					
					while (listOfChoiceNames.hasNext()) {
						String key = listOfChoiceNames.next();
						choiceNameArray = choicesObject.getJSONArray(key);					
						for(int b=0;b<choiceNameArray.size();b++) {
							 JSONObject sectionObject = choiceNameArray.getJSONObject(b);
							 try {
								 optionValues.add(sectionObject.getJSONObject("display").getJSONObject("title").getJSONObject("text").getString("default"));
							} catch (Exception e) {
								optionValues.add(sectionObject.getJSONObject("display").getJSONObject("title").getString("text"));
							}
							 mapOfChoiceObject.put(key, optionValues);
						}
						
					}
						
					// for checkbox and radio type questions end
					
					//section part begins
					JSONArray sectionObjectArray = new JSONArray();
					JSONObject sectionObjectList = (JSONObject) specificationObject.get("sections");
					if (sectionObjectList != null && sectionObjectList.size() > 0) {
						Iterator <String> listOfSectionNames = sectionObjectList.keys();
						do {
							String sectionName = listOfSectionNames.next();
							if(!"initial".equalsIgnoreCase(sectionName)) {
								sectionObjectArray.add(sectionObjectList.get(sectionName));
							}
						}while (listOfSectionNames.hasNext());
						for(int i=0;i<sectionObjectArray.size();i++) {
							 JSONObject sectionObject = sectionObjectArray.getJSONObject(i);
								sectionDetails = new SectionDetails();
								sectionDetailsList = new ArrayList<SectionDetails>();
								sectionDetails.setName(sectionObject.getString("section_name"));
								sectionDetails.setLanguageId(1l);
								sectionDetailsList.add(sectionDetails);
								
								JSONArray sectionQuestionArray = sectionObjectArray.getJSONObject(i).getJSONArray("prompts");
								
								//survey section question logic start
								for(int j=0;j<sectionQuestionArray.size();j++) {
									Boolean flag = false;
									JSONObject promptsObject = sectionQuestionArray.getJSONObject(j);
									if("Integer".equalsIgnoreCase(promptsObject.getString("type")) || "Number".equalsIgnoreCase(promptsObject.getString("type")) ||  
										"String".equalsIgnoreCase(promptsObject.getString("type")) || "Text".equalsIgnoreCase(promptsObject.getString("type")) ||
										"select_one".equalsIgnoreCase(promptsObject.getString("type")) || "select_multiple".equalsIgnoreCase(promptsObject.getString("type"))) {
										surveyQuestionnaireRequest = new SurveyQuestionnaireRequest();
										surveyQuestionnaireRequestList = new ArrayList<SurveyQuestionnaireRequest>();
										try {
											surveyQuestionnaireRequest.setTitle(promptsObject.getJSONObject("display").getJSONObject("prompt").getJSONObject("text").getString("default"));
											surveyQuestionnaireRequest.setQuestion(promptsObject.getJSONObject("display").getJSONObject("prompt").getJSONObject("text").getString("default"));
										} catch (Exception e) {
											surveyQuestionnaireRequest.setTitle(promptsObject.getJSONObject("display").getJSONObject("prompt").getString("text"));
											surveyQuestionnaireRequest.setQuestion(promptsObject.getJSONObject("display").getJSONObject("prompt").getString("text"));
										}
										
										surveyQuestionnaireRequest.setLanguageId(1l);
										if("Integer".equalsIgnoreCase(promptsObject.getString("type")) || "Number".equalsIgnoreCase(promptsObject.getString("type")))
											surveyQuestionnaireRequest.setType("Number");
										else if("String".equalsIgnoreCase(promptsObject.getString("type")) || "Text".equalsIgnoreCase(promptsObject.getString("type")))
											surveyQuestionnaireRequest.setType("Text");
										else if("select_one".equalsIgnoreCase(promptsObject.getString("type")))
											surveyQuestionnaireRequest.setType("Radio");
										else if("select_multiple".equalsIgnoreCase(promptsObject.getString("type")))
											surveyQuestionnaireRequest.setType("Checkbox");
										
										
										if("select_one".equalsIgnoreCase(promptsObject.getString("type"))) {
											Map<String,String> choiceObjectMap = new HashMap<String,String>();
											for(int r=0;r<mapOfChoiceObject.get(promptsObject.getString("values_list")).size();r++){
												choiceObjectMap.put(String.valueOf(r+1), String.valueOf(mapOfChoiceObject.get(promptsObject.getString("values_list")).get(r)));
											}
											surveyQuestionnaireRequest.setOptionMap(choiceObjectMap);
										}
										else if("select_multiple".equalsIgnoreCase(promptsObject.getString("type"))) {
											Map<String,String> choiceObjectMap = new HashMap<String,String>();
											for(int r=0;r<mapOfChoiceObject.get(promptsObject.getString("values_list")).size();r++){
												choiceObjectMap.put(String.valueOf(r+1), String.valueOf(mapOfChoiceObject.get(promptsObject.getString("values_list")).get(r)));
											}
											surveyQuestionnaireRequest.setOptionMap(choiceObjectMap);
										}
										surveyQuestionnaireRequest.setIsMandatory(promptsObject.getBoolean("required"));
										surveyQuestionnaireRequestList.add(surveyQuestionnaireRequest);
										flag = true;
								}
								if(flag) {
									surveySectionQuestionsList = new SurveySectionQuestionsList();
									surveySectionQuestionsList.setSurveyQuestionnaireList(surveyQuestionnaireRequestList);
									surveySectionQuestionsDataList.add(surveySectionQuestionsList);	
								}
							}
								sectionDataList = new SectionList();
								sectionDataList.setSectionDetailsList(sectionDetailsList);
								sectionDataList.setSectionQuestionsList(surveySectionQuestionsDataList);
								sectionList.add(sectionDataList);
								surveySectionQuestionsDataList = new ArrayList<SurveySectionQuestionsList>();
						}
						
					}
					//section part end
					
					surveyDataList= new SurveyList();
					surveyDataList.setSurveyDetailsList(surveyDetailsList);
					surveyDataList.setSectionList(sectionList);
					
					surveyList.add(surveyDataList);
				}
//				JSONObject responseObject = new JSONObject();
//				responseObject.put("responseObj", surveyList);
//				System.out.println(responseObject);
			}
			System.out.println("Done");
	    }
	    catch(Exception ex) {
	    	ex.printStackTrace();
	    }
	}
}
