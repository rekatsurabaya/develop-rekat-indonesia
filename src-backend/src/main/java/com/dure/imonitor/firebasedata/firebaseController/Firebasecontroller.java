package com.dure.imonitor.firebasedata.firebaseController;

import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.firebasedata.firebaseModel.FireBaseDataFromDbRequest;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseBotChitchatCount;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseBotUsageChannelCount;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseDurationModuleChart;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseModuleChart;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseUserUsageCount;
import com.dure.imonitor.firebasedata.firebaseService.Firebasedataservimpl;

@RestController
@RequestMapping(value = { "/v1.0/FirebaseController" })
public class Firebasecontroller {
@Autowired
Firebasedataservimpl sbs;
private static final Logger logger = LogManager.getLogger(Firebasecontroller.class);

@GetMapping("/getAllFirebaseApisCronJob")
void getAllFirebaseApisCronJob()
{
	logger.info("Inside Start of Exceution of getAllFirebaseApisCronJob");
	StopWatch stopWatch = new StopWatch();
	stopWatch.start();
	sbs.firebaseSchedular();
	stopWatch.stop();
	logger.info("End of getAllFirebaseApisCronJob" + stopWatch.getTotalTimeMillis());

}
@GetMapping("/getCountOfUserUsage")
void getCountOfUserUsage()
{	logger.info("Inside Start of Exceution of getCountOfUserUsage");
StopWatch stopWatch = new StopWatch();
stopWatch.start();
	sbs.getCountOfUserUsage();
	stopWatch.stop();
	logger.info("End of getCountOfUserUsage" + stopWatch.getTotalTimeMillis());

}
@GetMapping("/getBotchannelcount")
void getBotchannelcount()
{
	logger.info("Inside Start of Exceution of getBotchannelcount");
	StopWatch stopWatch = new StopWatch();
	stopWatch.start();
	sbs.getBotchannelcount();
	stopWatch.stop();
	logger.info("End of getBotchannelcount" + stopWatch.getTotalTimeMillis());

}
@GetMapping("/getBotChitChatChannelCount")
void getBotChitChatChannelCount()
{
	logger.info("Inside Start of Exceution of getBotChitChatChannelCount");
	StopWatch stopWatch = new StopWatch();
	stopWatch.start();

	sbs.getchannelcountOfBotchitchat();
	stopWatch.stop();
	logger.info("End of getBotChitChatChannelCount" + stopWatch.getTotalTimeMillis());

}
@GetMapping("/getModuleChart")
List<Map<String,Integer>> getModuleChart()
{
	logger.info("Inside Start of Exceution of getModuleChart");
	StopWatch stopWatch = new StopWatch();
	stopWatch.start();
	List<Map<String,Integer>> chart= sbs.getCountOfUserUsageChart();
	stopWatch.stop();
	logger.info("End of getModuleChart" + stopWatch.getTotalTimeMillis());

	return chart;
}
@GetMapping("/getDureationModuleChart")
List<Map<String,Long>> getMDuretionoduleChart()
{
	logger.info("Inside Start of Exceution of getDureationModuleChart");
StopWatch stopWatch = new StopWatch();
stopWatch.start();

	List<Map<String,Long>> duretion= sbs.getDurationOfModulesUserUsageChart();
	stopWatch.stop();
	logger.info("End of getDureationModuleChart" + stopWatch.getTotalTimeMillis());
	return duretion;
}
//mongoDB Apis
@PostMapping("/getDureationFromDBbyCommunityId")
FirebaseDurationModuleChart getDureationFromDB(@RequestBody FireBaseDataFromDbRequest fireBaseDataFromDbRequest)
{
	
	return sbs.getDureationFromDB(fireBaseDataFromDbRequest);
	
}
@PostMapping("/getUniqueModulesFromDBbyCommunityId")
FirebaseModuleChart getUniqueModulesFromDB(@RequestBody FireBaseDataFromDbRequest fireBaseDataFromDbRequest)
{
	
	return sbs.getUniqueModulesFromDB(fireBaseDataFromDbRequest);
	
}
@PostMapping("/getBotChannelFromDBbyCommunityId")
FirebaseBotUsageChannelCount getBotChannelFromDBbyCommunityId(@RequestBody FireBaseDataFromDbRequest fireBaseDataFromDbRequest)
{
	
	return sbs.getBotChannelFromDBbyCommunityId(fireBaseDataFromDbRequest);
	
}
@PostMapping("/getBotChitChatFromDBbyCommunityId")
FirebaseBotChitchatCount getBotChitChatFromDBbyCommunityId(@RequestBody FireBaseDataFromDbRequest fireBaseDataFromDbRequest)
{
	
	return sbs.getBotChitChatFromDBbyCommunityId(fireBaseDataFromDbRequest);
	
}
@PostMapping("/getUserUsageFromDBbyCommunityId")
FirebaseUserUsageCount getUserUsageFromDBbyCommunityId(@RequestBody FireBaseDataFromDbRequest fireBaseDataFromDbRequest)
{
	
	return sbs.getUserUsageFromDBbyCommunityId(fireBaseDataFromDbRequest);
	
}


//@GetMapping("/TejasChiApi")
//JSONObject tejasApi()
//{
//	return sbs.getCountOfUserUsage1();
//}


}
