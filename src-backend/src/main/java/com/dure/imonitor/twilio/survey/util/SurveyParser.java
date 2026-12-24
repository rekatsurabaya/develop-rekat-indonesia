//package com.dure.imonitor.twilio.survey.util;
//
//import java.io.FileNotFoundException;
//import java.io.FileReader;
//import java.io.IOException;
//import java.util.Date;
//
//import org.json.simple.JSONArray;
//import org.json.simple.JSONObject;
//import org.json.simple.parser.JSONParser;
//import org.json.simple.parser.ParseException;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.dure.imonitor.core.utils.SequenceGenerator;
//import com.dure.imonitor.twilio.survey.models.Question;
//import com.dure.imonitor.twilio.survey.models.Survey;
//import com.dure.imonitor.twilio.survey.services.QuestionService;
//import com.dure.imonitor.twilio.survey.services.TwilioSurveyService;
//
///**
// * Class in charge of parsing the JSON file that contains the list of questions.
// */
//public class SurveyParser {
//    TwilioSurveyService surveyService;
//    QuestionService questionService;
//
//    public SurveyParser() {
//    }
//
//    public SurveyParser(TwilioSurveyService surveyService, QuestionService questionService) {
//        this.surveyService = surveyService;
//        this.questionService = questionService;
//    }
//
//    /**
//     * This method is called on app initialization.
//     * It will insert the questions in the DB every time the application starts
//     *
//     * @param filePath path for the .json file
//     */
//    public void parse(String filePath) {
//        FileReader reader = null;
//        try {
//            reader = new FileReader(filePath);
//        } catch (FileNotFoundException e) {
//            e.printStackTrace();
//        }
//        JSONParser jsonParser = new JSONParser();
//        JSONObject jsonObject = null;
//        try {
//            jsonObject = (JSONObject) jsonParser.parse(reader);
//        } catch (IOException e) {
//            System.out.println("Error reading from survey file");
//        } catch (ParseException e) {
//            System.out.println("Error while parsing JSON survey file");
//        }
//
//        String title = (String) jsonObject.get("title");
//        JSONArray questions = (JSONArray) jsonObject.get("questions");
//
//        insertSurveyIntoDb(title, questions);
//    }
//
//    @Transactional
//    private void insertSurveyIntoDb(String title, JSONArray questions) {
//        Survey survey = new Survey(title, new Date());
//        survey.setId(SequenceGenerator.generateSequence(Survey.SEQUENCE_NAME));
//        survey.setQuestionIndex(0);
//        Question newQuestion;
//
//        for (Object question : questions) {
//            JSONObject obj = (JSONObject) question;
//            String body = (String) obj.get("body");
//            String type = (String) obj.get("type");
//            newQuestion = new Question(body, type, survey.getId(), new Date());
//            newQuestion.setId(SequenceGenerator.generateSequence(Question.SEQUENCE_NAME));
//            //questionService.save(newQuestion);
//            survey.getQuestions().add(newQuestion);
//        }   surveyService.create(survey);
//    }
//}
