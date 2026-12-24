package com.dure.imonitor.firebasedata.firebaseService;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Stack;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.repos.ServerConfigurationRepo;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.firebasedata.firebaseModel.FireBaseDataFromDbRequest;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseBotChitchatCount;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseBotUsageChannelCount;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseDurationModuleChart;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseModuleChart;
import com.dure.imonitor.firebasedata.firebaseModel.FirebaseUserUsageCount;
import com.dure.imonitor.firebasedata.firebaseRepository.FirebaseBotUsageChannelCountRepo;
import com.dure.imonitor.firebasedata.firebaseRepository.FirebaseDurationmoduleChartrepo;
import com.dure.imonitor.firebasedata.firebaseRepository.FirebaseModuleChartRepo;
import com.dure.imonitor.firebasedata.firebaseRepository.FirebaseRepo;
import com.dure.imonitor.firebasedata.firebaseRepository.FirebaseUserUsageCountRepo;
import com.dure.imonitor.firebasedata.firebaseRepository.FirebasebotchitchatRepo;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;

import net.sf.json.JSONObject;

@Service
public class Firebasedataservimpl {
	@Autowired
	FirebaseRepo firebaseRepo;
	@Autowired
	FirebasebotchitchatRepo firebasebotchitchatRepo;
	@Autowired
	FirebaseUserUsageCountRepo firebaseUserUsageCountRepo;
	@Autowired
	FirebaseBotUsageChannelCountRepo firebaseBotUsageChannelCountRepo;
	@Autowired
	ServerConfigurationRepo serverConfigurationRepo;
	@Autowired
	FirebaseModuleChartRepo firebasemoduleChartrepo;
	@Autowired
	FirebaseDurationmoduleChartrepo firebasedurationmoduleChartrepo;
	@Value("${firebase.rasabot.serviceURL}")
	private String firebaseServiceURLget;
	@Value("${firebase.rasabot.serviceAccount}")
	private String firebaseBotServiceAccount;

	private static final Logger logger = LogManager.getLogger(Firebasedataservimpl.class);

//@Scheduled(cron = "1 */5 * * * *", zone = "IST")	
	public void firebaseSchedular() {
		try {
			logger.info("Inside Start of Exceution of getCountOfUserUsage");
			getCountOfUserUsage();
			logger.info("Inside End of Exceution of getCountOfUserUsage");

		} catch (Exception e) {
			logger.error("Exception while user Usage Count {}", e);
		}
		try {
			logger.info("Inside Start of Exceution of getchannelcountOfBotchitchat");

			getchannelcountOfBotchitchat();
			logger.info("Inside End of Exceution of getchannelcountOfBotchitchat");

		} catch (Exception e) {
			logger.error("Exception while Channel wise count for bot chit chat {}", e);
		}

		try {
			logger.info("Inside Start of Exceution of getBotchannelcount");

			getBotchannelcount();
			logger.info("Inside End of Exceution of getBotchannelcount");

		} catch (Exception e) {
			logger.error("Exception while Bot Channel Count {}", e);
		}
		try {
			logger.info("Inside Start of Exceution of getDurationOfModulesUserUsageChart");

			getDurationOfModulesUserUsageChart();
			logger.info("Inside End of Exceution of getDurationOfModulesUserUsageChart");

		} catch (Exception e) {
			logger.error("Exception while getDurationOfModulesUserUsageChart {}", e);
		}
		try {
			logger.info("Inside Start of Exceution of getCountOfUserUsageChart");

			getCountOfUserUsageChart();
			logger.info("Inside End of Exceution of getCountOfUserUsageChart");

		} catch (Exception e) {
			logger.error("Exception while getCountOfUserUsageChart {}", e);
		}
		

	}

	/**
	 * This Methods Counts Every Channel wise user visit
	 * 
	 */

	public void getchannelcountOfBotchitchat() {

		Map<Object, Long> userAndCountMap = new HashMap();
		Long countOfmonthUsers;
		Long countOfWhatsAppChannel;
		Long countOfTelegramChannel;
		Long countOffacebookChannel;

		JSONObject json = null;
		try {
			// Retrieving all community from mongoDB
			List<ServerConfiguration> urls = serverConfigurationRepo.findAll();
			// Processing data for Each community
			for (ServerConfiguration geturls : urls) {
				try {
					countOfmonthUsers = (long) 0;
					countOfWhatsAppChannel = (long) 0;
					countOfTelegramChannel = (long) 0;
					countOffacebookChannel = (long) 0;
					// Reading individual community data from firebase
					BufferedReader reader = new BufferedReader(new InputStreamReader(
							((HttpURLConnection) (new URL(firebaseServiceURLget + geturls.getId() + "/bot_chitchat.json"
									+ "?access_token=" + getAccessToken())).openConnection()).getInputStream(),
							Charset.forName("UTF-8")));
					StringBuilder sb = new StringBuilder();
					for (int c; (c = reader.read()) >= 0;)
						sb.append((char) c);
					String response = sb.toString();
					if(firebasebotchitchatRepo.existsByCommunityId(geturls.getId()))
					{
						firebasebotchitchatRepo.deleteByCommunityId(geturls.getId());
					}
					
					// System.out.println(response);
					// check whether the response is not null if null then proceed to another
					// community
					if (Objects.nonNull(response) && !"null".equalsIgnoreCase(response)) {
						json = JSONObject.fromObject(response);
					} else {// storing if data in response is null in mongoDb as a exception
						FirebaseBotChitchatCount firebaseBotChitchatCount = new FirebaseBotChitchatCount(
								SequenceGenerator.generateSequence(FirebaseBotChitchatCount.SEQUENCE_NAME),
								geturls.getId(), geturls.getCommunityName(), new Date(),
								"No Data Found for this community");
						firebasebotchitchatRepo.save(firebaseBotChitchatCount);
						continue;
					}

					for (Object key : json.keySet()) {
						// getting all firebase parent object

						JSONObject obj1 = json.getJSONObject((String) key);
						for (Object inkey : obj1.keySet()) {
							// traversing and checking whether condition statisfies if yes then increase
							// specific count
							JSONObject innkey = obj1.getJSONObject((String) inkey);
							LocalDate localDate = Instant.ofEpochMilli(innkey.getLong("timestamp"))
									.atZone(ZoneId.systemDefault()).toLocalDate();
							// checking whether the specific Channel is within 30 days
							if (localDate.isAfter(LocalDate.now().minusDays(30))
									|| localDate.isEqual(LocalDate.now().minusDays(30))) {
								countOfmonthUsers++;

								if ("facebook".equalsIgnoreCase(innkey.getString("channel"))) {
									countOffacebookChannel++;
								} else if ("whatsapp".equalsIgnoreCase(innkey.getString("channel"))) {
									countOfWhatsAppChannel++;
								} else if ("telegram".equalsIgnoreCase(innkey.getString("channel"))) {
									countOfTelegramChannel++;
								}

							}

						}
					}

					JSONObject op = new JSONObject();
					op.put("telegram", +countOfTelegramChannel);
					op.put("whatsapp", +countOffacebookChannel);
					op.put("facebook", +countOfWhatsAppChannel);
					FirebaseBotChitchatCount firebaseBotChitchatCount = new FirebaseBotChitchatCount(
							SequenceGenerator.generateSequence(FirebaseBotChitchatCount.SEQUENCE_NAME), geturls.getId(),
							geturls.getCommunityName(),op, new Date());

					firebasebotchitchatRepo.save(firebaseBotChitchatCount);

//					URL url = new URL(geturls.getDatabaseURL() + "/" + geturls.getId()
//							+ "/sturctured_data/bot_chitchat/monthlyModuleWiseUsage.json");
//					//System.out.println(url.toString());
//					HttpURLConnection http = (HttpURLConnection) url.openConnection();
//					http.setRequestMethod("PUT");
//					http.setDoOutput(true);
//					http.setRequestProperty("Content-Type", "application/json");
//					byte[] out = op.toString().getBytes();
//
//					OutputStream stream = http.getOutputStream();
//					stream.write(out);
//
//					System.out.println(http.getResponseCode() + " " + http.getResponseMessage());
//					http.disconnect();
//					stream.close();

				} catch (Exception e) {
					// storing Exception in mongoDB
					FirebaseBotChitchatCount firebaseBotchitchatcount = new FirebaseBotChitchatCount(
							SequenceGenerator.generateSequence(FirebaseBotChitchatCount.SEQUENCE_NAME), geturls.getId(),
							geturls.getCommunityName(), new Date(), e.getMessage());
					firebasebotchitchatRepo.save(firebaseBotchitchatcount);
				}

			}
		} catch (Exception e) {
			logger.error("Exception {}", e);
		}

	}

	// @Scheduled(cron = "0 1 15,3 * * *", zone = "IST")
	public void getBotchannelcount() {
		System.out.println("Api2 hit");

		Long countOfmonthlyActiveUsers;
		Long countOfWhatsApp_Information;
		Long countOfWhatsApp_Registration;
		Long countOfWhatsApp_Nearme;

		Long countOffacebook_Information;
		Long countOffacebook_Registration;
		Long countOffacebook_Nearme;

		Long countOfTelegram_Information;
		Long countOfTelegram_Registration;
		Long countOfTelegram_Nearme;

		JSONObject json = null;
		try {
			// Reading data from communities from Database
			List<ServerConfiguration> urls = serverConfigurationRepo.findAll();
			// Traversing Every community
			for (ServerConfiguration geturls : urls) {
				try {

					countOfmonthlyActiveUsers = (long) 0;
					countOfWhatsApp_Information = (long) 0;
					countOfWhatsApp_Registration = (long) 0;
					countOfWhatsApp_Nearme = (long) 0;

					countOffacebook_Information = (long) 0;
					countOffacebook_Registration = (long) 0;
					countOffacebook_Nearme = (long) 0;

					countOfTelegram_Information = (long) 0;
					countOfTelegram_Registration = (long) 0;
					countOfTelegram_Nearme = (long) 0;
					// Reading json from Firebase
					BufferedReader reader = new BufferedReader(new InputStreamReader(
							((HttpURLConnection) (new URL(firebaseServiceURLget + geturls.getId() + "/bot_usage.json"
									+ "?access_token=" + getAccessToken())).openConnection()).getInputStream(),
							Charset.forName("UTF-8")));
					StringBuilder sb = new StringBuilder();
					for (int c; (c = reader.read()) >= 0;)
						sb.append((char) c);
					// System.out.println(firebaseServiceURLget + geturls.getId() +
					// "/bot_usage.json");

					String response = sb.toString();
					if(firebaseBotUsageChannelCountRepo.existsByCommunityId(geturls.getId()))
					{
						firebaseBotUsageChannelCountRepo.deleteByCommunityId(geturls.getId());
					}
					
					// System.out.println(response);
					// checks whether object is not null
					if (Objects.nonNull(response) && !"null".equalsIgnoreCase(response)) {
						json = JSONObject.fromObject(response);

					} else {
						// store Exception
						FirebaseBotUsageChannelCount firebaseBotUsageChannelCount = new FirebaseBotUsageChannelCount(
								SequenceGenerator.generateSequence(FirebaseBotUsageChannelCount.SEQUENCE_NAME),
								geturls.getId(), geturls.getCommunityName(), new Date(),
								"No Data Found for this community");
						firebaseBotUsageChannelCountRepo.save(firebaseBotUsageChannelCount);
						// skip if json is null
						continue;
					}

					for (Object key : json.keySet()) {
						// parsing Parent Object

						JSONObject obj1 = json.getJSONObject((String) key);
						for (Object inkey : obj1.keySet()) {
							JSONObject innkey = obj1.getJSONObject((String) inkey);

							LocalDate localDate = Instant.ofEpochMilli(innkey.getLong("timestamp"))
									.atZone(ZoneId.systemDefault()).toLocalDate();
							// calculating count for specific module within 30 days
							if (localDate.isAfter(LocalDate.now().minusDays(30))
									|| localDate.isEqual(LocalDate.now().minusDays(30))) {
								countOfmonthlyActiveUsers++;

								if ("facebook".equalsIgnoreCase(innkey.getString("channel"))) {
									if ("Registration".equalsIgnoreCase(innkey.getString("module"))) {
										countOffacebook_Registration++;

									} else if ("Information".equalsIgnoreCase(innkey.getString("module"))) {
										countOffacebook_Information++;
									} else if (innkey.getString("module") == "Near me") {
										countOffacebook_Nearme++;
									}
								} else

								if ("whatsapp".equalsIgnoreCase(innkey.getString("channel"))) {
									if ("Registration".equalsIgnoreCase(innkey.getString("module"))) {
										countOfWhatsApp_Registration++;

									} else if ("Information".equalsIgnoreCase(innkey.getString("module")))

									{
										countOffacebook_Information++;
									} else if ("Near me".equalsIgnoreCase(innkey.getString("module"))) {
										countOffacebook_Nearme++;
									}
								} else if ("telegram".equalsIgnoreCase(innkey.getString("channel"))) {
									if ("Registration".equalsIgnoreCase(innkey.getString("module"))) {
										countOffacebook_Registration++;

									} else if ("Information".equalsIgnoreCase(innkey.getString("module"))) {
										countOffacebook_Information++;
									} else if ("Near me".equalsIgnoreCase(innkey.getString("module"))) {
										countOffacebook_Nearme++;
									}
								}

							}

						}
					}

					JSONObject parent1 = new JSONObject();
//					JSONObject whatsapp = new JSONObject();
//					JSONObject facebook = new JSONObject();
//					JSONObject telegram = new JSONObject();

					// op.put("MonthlyActiveUsersCount", +countOfmonthlyActiveUsers);
					parent1.put("Registration", +countOfWhatsApp_Registration);
					parent1.put("Information", +countOfWhatsApp_Information);
					parent1.put("Near Me", +countOfWhatsApp_Nearme);
//					whatsapp.put("whatsapp", parent1);

					JSONObject parent2 = new JSONObject();
					parent2.put("Registration", +countOffacebook_Registration);
					parent2.put("Information", +countOffacebook_Information);
					parent2.put("Nearme", +countOffacebook_Nearme);
//					facebook.put("facebook", parent2);

					JSONObject parent3 = new JSONObject();

					parent3.put("Registration", +countOfTelegram_Registration);
					parent3.put("Information", +countOfTelegram_Information);
					parent3.put("Nearme", +countOfTelegram_Nearme);
//					telegram.put("telegram", parent3);

					JSONObject array = new JSONObject();
					array.accumulate("facebook", parent2);
					array.accumulate("whatsapp", parent1);
					array.accumulate("telegram", parent3);

					FirebaseBotUsageChannelCount firebaseBotUsageChannelCount = new FirebaseBotUsageChannelCount(
							SequenceGenerator.generateSequence(FirebaseBotUsageChannelCount.SEQUENCE_NAME),
							geturls.getId(), geturls.getCommunityName(), array,new Date());
					firebaseBotUsageChannelCountRepo.save(firebaseBotUsageChannelCount);
//					URL url = new URL(geturls.getDatabaseURL() + "/" + geturls.getId()
//							+ "/sturctured_data/bot_usage/monthlyModuleWiseUsage.json");
//					//System.out.println(url.toString());
//					HttpURLConnection http = (HttpURLConnection) url.openConnection();
//					http.setRequestMethod("PUT");
//					http.setDoOutput(true);
//					http.setRequestProperty("Content-Type", "application/json");
//
//					byte[] out = array.toString().getBytes();
//
//					OutputStream stream = http.getOutputStream();
//					stream.write(out);
//
//					System.out.println(http.getResponseCode() + " " + http.getResponseMessage());
//					http.disconnect();
//					stream.close();
				} catch (Exception e) {
					FirebaseBotUsageChannelCount firebaseBotUsageChannelCount = new FirebaseBotUsageChannelCount(
							SequenceGenerator.generateSequence(FirebaseBotUsageChannelCount.SEQUENCE_NAME),
							geturls.getId(), geturls.getCommunityName(), new Date(), e.getMessage());
					firebaseBotUsageChannelCountRepo.save(firebaseBotUsageChannelCount);
				}
			}
		}

		catch (Exception e) {
			logger.error("Exception {}", e);
		}
	}

	public void getCountOfUserUsage() {

		Long userUsageMonthwise = (long) 0;
		Long totalUser = (long) 0;
		JSONObject json = null;
		try {
			List<ServerConfiguration> urls = serverConfigurationRepo.findAll();
			for (ServerConfiguration geturls : urls) {
				try {
					userUsageMonthwise = (long) 0;
					totalUser = (long) 0;

					BufferedReader reader = new BufferedReader(new InputStreamReader(((HttpURLConnection) (new URL(
							geturls.getDatabaseURL() + "/" + geturls.getId() + "/user_usage.json")).openConnection())
									.getInputStream(),
							Charset.forName("UTF-8")));

					StringBuilder sb = new StringBuilder();
					for (int c; (c = reader.read()) >= 0;)
						sb.append((char) c);
					String response = sb.toString();
					if(firebaseUserUsageCountRepo.existsByCommunityId(geturls.getId()))
					{
						firebaseUserUsageCountRepo.deleteByCommunityId(geturls.getId());
					}
					
//				System.out.println(response);
					if (Objects.nonNull(response) && !"null".equalsIgnoreCase(response)) {
						json = JSONObject.fromObject(response);

					} else {
						FirebaseUserUsageCount firebaseUserUsageCount = new FirebaseUserUsageCount(
								SequenceGenerator.generateSequence(FirebaseUserUsageCount.SEQUENCE_NAME),
								geturls.getId(), geturls.getCommunityName(), new Date(),
								"No Data Found for this community");
						firebaseUserUsageCountRepo.save(firebaseUserUsageCount);
						continue;
					}

					for (Object key : json.keySet()) {

						JSONObject obj1 = json.getJSONObject((String) key);
						for (Object inkey : obj1.keySet()) {

							JSONObject innkey = obj1.getJSONObject((String) inkey);

							LocalDate localDate = Instant.ofEpochMilli(innkey.getLong("timestamp"))
									.atZone(ZoneId.systemDefault()).toLocalDate();
							if (localDate.isAfter(LocalDate.now().minusDays(30))
									|| localDate.isEqual(LocalDate.now().minusDays(30))) {
								userUsageMonthwise++;

								break;

							}

						}

					}
					JSONObject op = new JSONObject();
					op.put("activeMembers", json.keySet().size());
					op.put("last30DaysActiveMembers", userUsageMonthwise);
					FirebaseUserUsageCount firebaseUserUsageCount = new FirebaseUserUsageCount(
							SequenceGenerator.generateSequence(FirebaseUserUsageCount.SEQUENCE_NAME), geturls.getId(),
							geturls.getCommunityName(),op, new Date());
					firebaseUserUsageCountRepo.save(firebaseUserUsageCount);

//					URL url = new URL(
//							geturls.getDatabaseURL() + "/" + geturls.getId() + "/sturctured_data/user_usage.json");
//					System.out.println(url.toString());
//
//					HttpURLConnection http = (HttpURLConnection) url.openConnection();
//					http.setRequestMethod("PUT");
//					http.setDoOutput(true);
//					http.setRequestProperty("Content-Type", "application/json");
//
//					byte[] out = op.toString().getBytes();
//
//					OutputStream stream = http.getOutputStream();
//					stream.write(out);
////
//					System.out.println(http.getResponseCode() + " " + http.getResponseMessage());
//					http.disconnect();
//					stream.close();

				} catch (Exception e) {
					FirebaseUserUsageCount firebaseUserUsageCount = new FirebaseUserUsageCount(
							SequenceGenerator.generateSequence(FirebaseUserUsageCount.SEQUENCE_NAME), geturls.getId(),
							geturls.getCommunityName(), new Date(), e.getLocalizedMessage());
					firebaseUserUsageCountRepo.save(firebaseUserUsageCount);
					logger.error("Exception {}", e);
				}
			}
		} catch (Exception e) {
			logger.error("Exception {}", e);
		}

	}

	public List<Map<String, Integer>> getCountOfUserUsageChart() {
		List<Map<String, Integer>> out = new ArrayList();

		JSONObject json = null;
		try {

			Map<String, Boolean> mapofmodules = new HashMap();

			Map<String, Boolean> mapofsubmodules = new HashMap();
			List<LinkedList<List<LinkedList<String>>>> li = new ArrayList();
			// li.get(0).get(0).get(0).element().

			List<ServerConfiguration> urls = serverConfigurationRepo.findAll();
			for (ServerConfiguration geturls : urls) {
				try {

					BufferedReader reader = new BufferedReader(new InputStreamReader(((HttpURLConnection) (new URL(
							geturls.getDatabaseURL() + "/" + geturls.getId() + "/user_usage.json")).openConnection())
									.getInputStream(),
							Charset.forName("UTF-8")));

					StringBuilder sb = new StringBuilder();
					for (int c; (c = reader.read()) >= 0;)
						sb.append((char) c);
					String response = sb.toString();
					if(firebasemoduleChartrepo.existsByCommunityId(geturls.getId()))
					{
						firebasemoduleChartrepo.deleteByCommunityId(geturls.getId());
					}
					// System.out.println(geturls.getDatabaseURL() + "/" + geturls.getId() +
					// "/user_usage.json");
					if (Objects.nonNull(response) && !"null".equalsIgnoreCase(response)) {
						json = JSONObject.fromObject(response);

					} else {
						FirebaseModuleChart firebaseModuleChart = new FirebaseModuleChart(
								SequenceGenerator.generateSequence(FirebaseModuleChart.SEQUENCE_NAME),
								geturls.getId(), geturls.getCommunityName(), new Date(),
								"No Data Found for this community");
						firebasemoduleChartrepo.save(firebaseModuleChart);
						continue;
					}

					Map<String, Integer> uniquemodulemap = new HashMap();
					Map<String, Integer> submodulemap = new HashMap();
					Map<String, Integer> overallmodulemap = new HashMap();
					for (Object key : json.keySet()) {

						Map<String, Boolean> vismodule = new HashMap();
						Map<String, Boolean> vissubmodule = new HashMap();

						JSONObject obj1 = json.getJSONObject((String) key);
						for (Object inkey : obj1.keySet()) {
							JSONObject innkey = obj1.getJSONObject((String) inkey);
							// System.out.println(innkey.getString("module"));
							if (innkey.getString("submodule").indexOf("0") == 0) {
								overallmodulemap.put(innkey.getString("module"),
										(overallmodulemap.get(innkey.getString("module")) == null) ? 1
												: overallmodulemap.get(innkey.getString("module")) + 1);
								if (!vismodule.containsKey(innkey.getString("module"))) {

									uniquemodulemap.put(innkey.getString("module"),
											(uniquemodulemap.get(innkey.getString("module")) == null) ? 1
													: uniquemodulemap.get(innkey.getString("module")) + 1);
									vismodule.put(innkey.getString("module"), true);
								}
							} else {
								if (!vissubmodule.containsKey(innkey.getString("submodule"))) {
									submodulemap.put(innkey.getString("submodule"),
											(submodulemap.get(innkey.getString("submodule")) == null) ? 1
													: submodulemap.get(innkey.getString("submodule")) + 1);
									vissubmodule.put(innkey.getString("submodule"), true);
								}

							}

						}

					}
					// Syst`em.out.println(modulemap);

//					JSONObject jmoduleNGI = new JSONObject();
//					jmoduleNGI.accumulate("Get To Know Your Rights", moduleGTKYR);
//					
//					JSONObject jmoduleNm = new JSONObject();
//					jmoduleNGI.accumulate("Chat", moduleChat);
//
//					JSONObject jmoduleChat = new JSONObject();
//					jmoduleNGI.accumulate("Services", moduleSer);
//
//					JSONObject jmoduleSur = new JSONObject();
//					jmoduleNGI.accumulate("Survey", moduleSur);
//
//					JSONObject jmoduleSer = new JSONObject();
//					jmoduleNGI.accumulate("Near Me", moduleNm);
//
//					JSONObject jmoduleGTKR = new JSONObject();
//					jmoduleNGI.accumulate("Information", moduleI);
//
//					JSONObject jmoduleI = new JSONObject();
//					jmoduleNGI.accumulate("NewGetInvolvedPage", moduleNGI);

					// System.out.println(allJson.toString());
//					System.out.println(modulemap.toString());
//					System.out.println(submodulemap.toString());
					out.add(uniquemodulemap);
					out.add(overallmodulemap);
					FirebaseModuleChart firebasemoduleChart = new FirebaseModuleChart(
							SequenceGenerator.generateSequence(FirebaseModuleChart.SEQUENCE_NAME), geturls.getId(),
							geturls.getCommunityName(), uniquemodulemap, overallmodulemap, submodulemap, new Date());
					firebasemoduleChartrepo.save(firebasemoduleChart);
					// out.add(submodulemap);

				}

//					op.put("activeMembers", json.keySet().size());
//					op.put("last30DaysActiveMembers", userUsageMonthwise);
//					FirebaseUserUsageCount firebaseUserUsageCount = new FirebaseUserUsageCount(
//							SequenceGenerator.generateSequence(FirebaseUserUsageCount.SEQUENCE_NAME), geturls.getId(),
//							geturls.getCommunityName(), userUsageMonthwise, (long) json.keySet().size(), new Date());
				// firebaseUserUsageCountRepo.save(firebaseUserUsageCount);

//					URL url = new URL(
//							geturls.getDatabaseURL() + "/" + geturls.getId() + "/sturctured_data/user_usage.json");
//					System.out.println(url.toString());
//
//					HttpURLConnection http = (HttpURLConnection) url.openConnection();
//					http.setRequestMethod("PUT");
//					http.setDoOutput(true);
//					http.setRequestProperty("Content-Type", "application/json");
//
//					byte[] out = op.toString().getBytes();
//
//					OutputStream stream = http.getOutputStream();
//					stream.write(out);
////
//					System.out.println(http.getResponseCode() + " " + http.getResponseMessage());
//					http.disconnect();
//					stream.close();

				catch (Exception e) {
					FirebaseUserUsageCount firebaseUserUsageCount = new FirebaseUserUsageCount(
							SequenceGenerator.generateSequence(FirebaseUserUsageCount.SEQUENCE_NAME), geturls.getId(),
							geturls.getCommunityName(), new Date(), e.getLocalizedMessage());
					// firebaseUserUsageCountRepo.save(firebaseUserUsageCount);
					//logger.error("Exception {}", e);
				}

			}

		} catch (Exception e) {
			logger.error("Exception {}", e);
		}
		return out;

	}

	public List<Map<String, Long>> getDurationOfModulesUserUsageChart() {

		JSONObject json = null;
		try {

			List<Map<String, Long>> durationmodulemapList = new ArrayList();

			List<ServerConfiguration> urls = serverConfigurationRepo.findAll();
			for (ServerConfiguration geturls : urls) {
				try {
					Map<String, Long> durationmodulemap = new HashMap();

					BufferedReader reader = new BufferedReader(new InputStreamReader(((HttpURLConnection) (new URL(
							geturls.getDatabaseURL() + "/" + geturls.getId() + "/user_usage.json")).openConnection())
									.getInputStream(),
							Charset.forName("UTF-8")));

					StringBuilder sb = new StringBuilder();
					for (int c; (c = reader.read()) >= 0;)
						sb.append((char) c);
					String response = sb.toString();
					if(firebasedurationmoduleChartrepo.existsByCommunityId(geturls.getId()))
					{
						firebasedurationmoduleChartrepo.deleteByCommunityId(geturls.getId());
					}
					
					// System.out.println(geturls.getDatabaseURL() + "/" + geturls.getId() +
					// "/user_usage.json");
					if (Objects.nonNull(response) && !"null".equalsIgnoreCase(response)) {
						json = JSONObject.fromObject(response);

					} else {
						FirebaseDurationModuleChart firebaseDurationModuleChart = new FirebaseDurationModuleChart(
								SequenceGenerator.generateSequence(FirebaseDurationModuleChart.SEQUENCE_NAME),
								geturls.getId(), geturls.getCommunityName(), new Date(),
								"No Data Found for this community");
						firebasedurationmoduleChartrepo.save(firebaseDurationModuleChart);
						continue;
					}

					int i = 0;

					Stack<LocalDateTime> prevm = new Stack();
					for (Object key : json.keySet()) {
						String parentModule = null;

						JSONObject obj1 = json.getJSONObject((String) key);
						prevm = new Stack();

						for (Object inkey : obj1.keySet()) {
							JSONObject innkey = obj1.getJSONObject((String) inkey);

							// System.out.println(innkey.getString("module"));
							// System.out.println(Instant.ofEpochMilli(innkey.getLong("timestamp"))
							// .atZone(ZoneId.systemDefault()).toLocalDateTime());
							LocalDateTime localDateTime = Instant.ofEpochMilli(innkey.getLong("timestamp"))
									.atZone(ZoneId.systemDefault()).toLocalDateTime();
							if (!prevm.isEmpty() && parentModule != null) {
								long tt = Duration.between(prevm.peek(), localDateTime).toMinutes();

								if (prevm.peek().toLocalDate().isEqual(localDateTime.toLocalDate())
										&& (tt < 30 && tt > 0) && parentModule != null) {
									durationmodulemap.put(parentModule, durationmodulemap.get(parentModule) == null ? tt
											: durationmodulemap.get(parentModule) + tt);
								}

								prevm.pop();

							}

							if (innkey.getString("submodule").indexOf("0") == 0) {
								parentModule = innkey.getString("module");
							} else {
								parentModule = null;

							}

							prevm.push(localDateTime);
						}

					}

					FirebaseDurationModuleChart firebasemoduleChart = new FirebaseDurationModuleChart(
							SequenceGenerator.generateSequence(FirebaseDurationModuleChart.SEQUENCE_NAME),
							geturls.getId(), geturls.getCommunityName(), durationmodulemap, new Date());
					firebasedurationmoduleChartrepo.save(firebasemoduleChart);

					durationmodulemapList.add(durationmodulemap);

				}

//					op.put("activeMembers", json.keySet().size());
//					op.put("last30DaysActiveMembers", userUsageMonthwise);
//					FirebaseUserUsageCount firebaseUserUsageCount = new FirebaseUserUsageCount(
//							SequenceGenerator.generateSequence(FirebaseUserUsageCount.SEQUENCE_NAME), geturls.getId(),
//							geturls.getCommunityName(), userUsageMonthwise, (long) json.keySet().size(), new Date());
				// firebaseUserUsageCountRepo.save(firebaseUserUsageCount);

//					URL url = new URL(
//							geturls.getDatabaseURL() + "/" + geturls.getId() + "/sturctured_data/user_usage.json");
//					System.out.println(url.toString());
//
//					HttpURLConnection http = (HttpURLConnection) url.openConnection();
//					http.setRequestMethod("PUT");
//					http.setDoOutput(true);
//					http.setRequestProperty("Content-Type", "application/json");
//
//					byte[] out = op.toString().getBytes();
//
//					OutputStream stream = http.getOutputStream();
//					stream.write(out);
////
//					System.out.println(http.getResponseCode() + " " + http.getResponseMessage());
//					http.disconnect();
//					stream.close();

				catch (Exception e) {
					FirebaseDurationModuleChart firebaseDurationModuleChart = new FirebaseDurationModuleChart(
							SequenceGenerator.generateSequence(FirebaseDurationModuleChart.SEQUENCE_NAME),
							geturls.getId(), geturls.getCommunityName(), new Date(),
							e.getLocalizedMessage());
					firebasedurationmoduleChartrepo.save(firebaseDurationModuleChart);
					logger.error("Exception {}", e);
				}

			}

			return durationmodulemapList;
		} catch (Exception e) {
			logger.error("Exception {}", e);
		}
		return null;

	}
public	FirebaseDurationModuleChart getDureationFromDB(FireBaseDataFromDbRequest fireBaseDataFromDbRequest)
	{
		
FirebaseDurationModuleChart chart=firebasedurationmoduleChartrepo.findByCommunityId(fireBaseDataFromDbRequest.getCommunityId());  
		return chart;
	}
public FirebaseModuleChart getUniqueModulesFromDB(FireBaseDataFromDbRequest fireBaseDataFromDbRequest) {
	// TODO Auto-generated method stub
	FirebaseModuleChart firebaseModuleChart= firebasemoduleChartrepo.findByCommunityId(fireBaseDataFromDbRequest.getCommunityId());
return firebaseModuleChart;
}
public FirebaseBotUsageChannelCount getBotChannelFromDBbyCommunityId(
		FireBaseDataFromDbRequest fireBaseDataFromDbRequest) {
	// TODO Auto-generated method stub
	FirebaseBotUsageChannelCount firebaseBotUsageChannelCount=firebaseBotUsageChannelCountRepo.findByCommunityId(fireBaseDataFromDbRequest.getCommunityId());
return firebaseBotUsageChannelCount;
}

public FirebaseBotChitchatCount getBotChitChatFromDBbyCommunityId(
		FireBaseDataFromDbRequest fireBaseDataFromDbRequest) {
	// TODO Auto-generated method stub
	FirebaseBotChitchatCount firebaseBotChitchatCount=firebasebotchitchatRepo.findByCommunityId(fireBaseDataFromDbRequest.getCommunityId());
return firebaseBotChitchatCount;
}

public FirebaseUserUsageCount getUserUsageFromDBbyCommunityId(FireBaseDataFromDbRequest fireBaseDataFromDbRequest) {
	// TODO Auto-generated method stub
	FirebaseUserUsageCount firebaseUsageCount=firebaseUserUsageCountRepo.findByCommunityId(fireBaseDataFromDbRequest.getCommunityId());
return firebaseUsageCount;
}

	private String getAccessToken() {
		String getAccessToken = "";
		try {
			FileInputStream serviceAccount = new FileInputStream(firebaseBotServiceAccount);

			GoogleCredential googleCred = GoogleCredential.fromStream(serviceAccount);

			// Add the required scopes to the Google credential
			GoogleCredential scoped = googleCred
					.createScoped(Arrays.asList("https://www.googleapis.com/auth/firebase.database",
							"https://www.googleapis.com/auth/userinfo.email"));

			// Use the Google credential to generate an access token
			scoped.refreshToken();

			getAccessToken = scoped.getAccessToken();

			logger.info("Access Token ------------>>>>" + getAccessToken);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return getAccessToken;
	}

	


	

}