package com.dure.imonitor.rasabot.service;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.rasabot.model.CmsTags;
import com.dure.imonitor.rasabot.request.AddCMSTagsRequest;
import com.dure.imonitor.rasabot.request.CaseFeedbackRequest;
import com.dure.imonitor.rasabot.request.ChangeBroadcastStatusRequest;
import com.dure.imonitor.rasabot.request.ChatAnalysisRequest;
import com.dure.imonitor.rasabot.request.DeactivateReminderRequest;
import com.dure.imonitor.rasabot.request.ExecuteBotDataJobRequest;
import com.dure.imonitor.rasabot.request.GetBubbleDashboardChartsDataRequest;
import com.dure.imonitor.rasabot.request.GetCMSTagsByContentIdRequest;
import com.dure.imonitor.rasabot.request.GetCMSTagsRequest;
import com.dure.imonitor.rasabot.request.GetCaseSurveyInfoRequest;
import com.dure.imonitor.rasabot.request.GetChitChatBotCountRequest;
import com.dure.imonitor.rasabot.request.GetChitChatBotDataRequest;
import com.dure.imonitor.rasabot.request.GetDashboardChartsDataRequest;
import com.dure.imonitor.rasabot.request.GetMonthDashboardChartDataRequest;
import com.dure.imonitor.rasabot.request.GetMontlyModuleWiseUsageDataRequest;
import com.dure.imonitor.rasabot.request.GetReminderRequest;
import com.dure.imonitor.rasabot.request.GetWeeklyDashboardChartDataRequest;
import com.dure.imonitor.rasabot.request.RasaUserListRequest;
import com.dure.imonitor.rasabot.request.UpdateCMSTagsRequest;
import com.dure.imonitor.rasabot.request.UserChatRequest;
import com.dure.imonitor.rasabot.response.ChatAnalysisResponse;
import com.dure.imonitor.rasabot.response.GetBubbleDashboardChartsDataResponse;
import com.dure.imonitor.rasabot.response.GetCMSTagsResponse;
import com.dure.imonitor.rasabot.response.GetCaseSurveyInfoResponse;
import com.dure.imonitor.rasabot.response.GetChitChatBotDataResponse;
import com.dure.imonitor.rasabot.response.GetMontlyModuleWiseUsageDataResponse;
import com.dure.imonitor.rasabot.response.GetReminderResponse;
import com.dure.imonitor.rasabot.response.GetWeeklyDashboardChartDataResponse;
import com.dure.imonitor.rasabot.response.GetWeeklyUserUsageResponse;
import com.dure.imonitor.rasabot.response.RasaUserChatResponse;
import com.dure.imonitor.rasabot.response.RasaUserListResponse;
import com.dure.imonitor.rasabot.response.UserChatResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.mongodb.BasicDBObject;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;

public interface RasabotService {

	GetCaseSurveyInfoResponse getCaseSurveyInfo(GetCaseSurveyInfoRequest getCaseSurveyInfoRequest,
			UserDTO userDTO);

	List<RasaUserChatResponse> userChatDetails(UserChatRequest userChatRequest, UserDTO userDTO);

	String saveCaseFeedback(CaseFeedbackRequest caseFeedbackRequest, UserDTO userDTO);

	List<RasaUserListResponse> rasaUserList(RasaUserListRequest rasaUserListRequest, UserDTO userDTO);

	String ChangeBroadcastStatus(ChangeBroadcastStatusRequest changeBroadcastStatusRequest, UserDTO userDTO);

	List<ChatAnalysisResponse> chatAnalysis(ChatAnalysisRequest chatAnalysisRequest, UserDTO userDTO);

	UserChatResponse reportGeneration(UserChatRequest userChatRequest, UserDTO userDTO);

	GetReminderResponse getReminderList(GetReminderRequest getReminderRequest, UserDTO userDTO);

	String deactivateReminder(DeactivateReminderRequest deactivateReminderRequest, UserDTO userDTO);
	
	String addCMSTags(AddCMSTagsRequest addCMSTagsRequest, UserDTO userDTO);

	String updateCMSTags(UpdateCMSTagsRequest updateCMSTagsRequest, UserDTO userDTO);

	GetCMSTagsResponse getCMSTags(GetCMSTagsRequest getCMSTagsRequest, UserDTO userDTO);

	List<CmsTags> getAllCMSTagsByCommunityId(GetCMSTagsByContentIdRequest getCMSTagsByContentIdRequest,
			UserDTO userDTO);

	JSONArray getDashboardChartsData(@Valid GetDashboardChartsDataRequest getDashboardChartsDataRequest,
			UserDTO userDTO);

	GetBubbleDashboardChartsDataResponse getBubbleDashboardChartsData(
			GetBubbleDashboardChartsDataRequest getBubbleDashboardChartsDataRequest, UserDTO userDTO);

	GetWeeklyDashboardChartDataResponse getWeeklyDashboardChartData(
			GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest, UserDTO userDTO);

	String executeBotDataJob(ExecuteBotDataJobRequest executeBotDataJobRequest, UserDTO userDTO);

	GetWeeklyDashboardChartDataResponse getWeeklyDashboardChartDataChannelWise(
			GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest, UserDTO userDTO);

	GetWeeklyDashboardChartDataResponse synchWeeklyDashboardChartDataChannelWiseUsingFirebase(
			GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest, UserDTO userDTO);

	GetWeeklyUserUsageResponse getWeeklyUserUsageData(
			GetWeeklyDashboardChartDataRequest getWeeklyDashboardChartDataRequest, UserDTO userDTO);

	Map<String, List<Map<String, Integer>>>  getDayWiseData(
			GetMonthDashboardChartDataRequest getMonthDashboardChartDataRequest, UserDTO userDTO);

	GetChitChatBotDataResponse getChitChatBotData(GetChitChatBotDataRequest getChitChatBotDataRequest, UserDTO userDTO);

	
	//List<BasicDBObject> getChannelwiseCount(GetChitChatBotCountRequest botCountRequest);
	Map<String,Integer> getChannelwiseCountusingMap();

	List<BasicDBObject> getChannelWiseChatCount(GetChitChatBotCountRequest getChitChatBotDataRequest,UserDTO userDTO);
	


	GetMontlyModuleWiseUsageDataResponse getMontlyModuleWiseUsageData(
			GetMontlyModuleWiseUsageDataRequest getMontlyModuleWiseUsageDataRequest, UserDTO userDTO);

}
