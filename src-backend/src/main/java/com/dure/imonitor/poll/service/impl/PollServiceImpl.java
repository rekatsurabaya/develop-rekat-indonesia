package com.dure.imonitor.poll.service.impl;

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getconnected.model.ForumChat;
import com.dure.imonitor.getconnected.repos.ForumChatRepository;
import com.dure.imonitor.getconnected.service.impl.GetConnectedServiceImpl;
import com.dure.imonitor.poll.model.PollModel;
import com.dure.imonitor.poll.model.PollResponse;
import com.dure.imonitor.poll.repository.PollReplyRepository;
import com.dure.imonitor.poll.repository.PollRepository;
import com.dure.imonitor.poll.request.AddPollRequest;
import com.dure.imonitor.poll.request.GetAllPollsRequest;
import com.dure.imonitor.poll.request.GetAnalyticsRequest;
import com.dure.imonitor.poll.request.PollReplyRequest;
import com.dure.imonitor.poll.request.UpdatePollRequest;
import com.dure.imonitor.poll.response.ExcelForPollResponse;
import com.dure.imonitor.poll.response.GetAllPollsResponse;
import com.dure.imonitor.poll.response.GetAnalyticsResponse;
import com.dure.imonitor.poll.response.PollReplyResponse;
import com.dure.imonitor.poll.service.PollService;
import com.dure.imonitor.user.dto.UserDTO;
import com.mongodb.BasicDBObject;

@Service
public class PollServiceImpl implements PollService {

	private static final Logger logger = LogManager.getLogger(GetConnectedServiceImpl.class);

	@Autowired
	private PollRepository pollRepository;

	@Autowired
	private PollReplyRepository pollReplyRepository;

	@Autowired
	MongoTemplate mongoTemplate;
	
	@Autowired
	private FileToByteArray fileToByteArray;
	
	@Autowired
	ForumChatRepository forumChatRepository;
	
	@Value("${dure.report.poll.excel.path:null}")
	private String pollResponseFilePath;
	
	@Override
	public PollModel addPoll(AddPollRequest addPollRequest, UserDTO userDTO) {
		logger.info("PollServiceImpl - Inside addPoll method");

		try {
			PollModel pollModel = new PollModel();
			if (addPollRequest.getCommunityId() != null && addPollRequest.getForumId() != null
					&& addPollRequest.getPollName() != null && addPollRequest.getOptions() != null
					&& addPollRequest.getCreatedById() != null) {
				if (addPollRequest.getEndDate() != null)
					pollModel = new PollModel(SequenceGenerator.generateSequence(PollModel.SEQUENCE_NAME),
							addPollRequest.getCommunityId(), addPollRequest.getForumId(), addPollRequest.getPollName(),
							addPollRequest.getOptions(), addPollRequest.getCreatedById(), new Date(),
							addPollRequest.getEndDate());
				else {
					Date currentDate = new Date();

					Calendar calendar = Calendar.getInstance();
					calendar.setTime(currentDate);
					calendar.add(Calendar.HOUR_OF_DAY, 24);
					Date dateAfter24Hours = calendar.getTime();
					pollModel = new PollModel(SequenceGenerator.generateSequence(PollModel.SEQUENCE_NAME),
							addPollRequest.getCommunityId(), addPollRequest.getForumId(), addPollRequest.getPollName(),
							addPollRequest.getOptions(), addPollRequest.getCreatedById(), new Date(), dateAfter24Hours);
				}

				pollRepository.save(pollModel);
				return pollModel;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String updatePoll(UpdatePollRequest updatePollRequest, UserDTO userDTO) {
		logger.info("PollServiceImpl - Inside updatePoll method");

		try {
			if (updatePollRequest.getCommunityId() != null && updatePollRequest.getForumId() != null
					&& updatePollRequest.getId() != null
					&& pollRepository.existsByCommunityIdAndForumIdAndId(updatePollRequest.getCommunityId(),
							updatePollRequest.getForumId(), updatePollRequest.getId())) {
				if (updatePollRequest.getUserId() != null) {

					Query query = new Query(Criteria.where("communityId").is(updatePollRequest.getCommunityId()))
							.addCriteria(Criteria.where("forumId").is(updatePollRequest.getForumId()))
							.addCriteria(Criteria.where("id").is(updatePollRequest.getId()))
							.addCriteria(Criteria.where("createdById").is(updatePollRequest.getUserId()));
					PollModel poll = mongoTemplate.findOne(query, PollModel.class);
					if (poll.getCreatedById() != null) {
						poll.setPollName(updatePollRequest.getPollName() != null ? updatePollRequest.getPollName()
								: poll.getPollName());
						poll.setOptions(updatePollRequest.getOptions() != null ? updatePollRequest.getOptions()
								: poll.getOptions());
						poll.setEndDate(updatePollRequest.getEndDate() != null ? updatePollRequest.getEndDate()
								: poll.getEndDate());

						mongoTemplate.save(poll);
						return "Poll Updated!";
					}

				}
				throw new BadRequestException("You cannot edit the poll!");
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public PollReplyResponse pollReply(PollReplyRequest pollReplyRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
		Query query = new Query(Criteria.where("communityId").is(pollReplyRequest.getCommunityId()))
				.addCriteria(Criteria.where("forumId").is(pollReplyRequest.getForumId()))
				.addCriteria(Criteria.where("pollId").is(pollReplyRequest.getPollId()))
				.addCriteria(Criteria.where("userId").is(pollReplyRequest.getUserId()));
		Map<Long, Long> responseCounter = new HashMap<>();
		if (mongoTemplate.exists(query, PollResponse.class)) {
			Update update = new Update();

			update.set("selectedOption", pollReplyRequest.getResponse());
			
			mongoTemplate.updateFirst(query, update, PollResponse.class);
			List<BasicDBObject> counter = pollReplyRepository.getPollCounter(pollReplyRequest.getCommunityId(), pollReplyRequest.getForumId(),
					pollReplyRequest.getPollId());
			for (BasicDBObject count : counter) {
				responseCounter.put(Long.parseLong(count.get("_id").toString()),
						Long.parseLong(count.get("count").toString()));
			}
			// Map<Long, Long> responseCounter = new HashMap<>();
			PollReplyResponse pollReplyResponse = new PollReplyResponse(pollReplyRequest.getPollId(),
					pollReplyRequest.getResponse(), responseCounter, pollReplyRequest.getCommunityId(), pollReplyRequest.getForumId());
			return pollReplyResponse;
		} else {
			// PollReplyResponse pollReplyResponse = new PollReplyResponse();
			// mongoTemplate.updateFirst(query,update,PollResponse.class);
			PollModel poll= mongoTemplate.findOne(new Query(Criteria.where("id").is(pollReplyRequest.getPollId())).addCriteria(Criteria.where("forumId").is(pollReplyRequest.getForumId())), PollModel.class);

			PollResponse pollReponse = new PollResponse(SequenceGenerator.generateSequence(PollResponse.SEQUENCE_NAME),
					pollReplyRequest.getCommunityId(), pollReplyRequest.getForumId(), pollReplyRequest.getPollId(), pollReplyRequest.getPollName(),
					pollReplyRequest.getOptions(), pollReplyRequest.getResponse(), pollReplyRequest.getUserId(),
					new Date(), poll.getCreatedById(), poll.getCreatedDate(), poll.getEndDate());
			mongoTemplate.save(pollReponse);
			List<BasicDBObject> counter = pollReplyRepository.getPollCounter(pollReplyRequest.getCommunityId(), pollReplyRequest.getForumId(),
					pollReplyRequest.getPollId());
			for (BasicDBObject count : counter) {
				responseCounter.put(Long.parseLong(count.get("_id").toString()),
						Long.parseLong(count.get("count").toString()));
			}
			PollReplyResponse pollReplyResponse = new PollReplyResponse(pollReplyRequest.getPollId(),
					pollReplyRequest.getResponse(), responseCounter, pollReplyRequest.getCommunityId(), pollReplyRequest.getForumId());
			return pollReplyResponse;

		}

	}

	@Override
	public List<GetAllPollsResponse> getAllPolls(GetAllPollsRequest getAllPollsRequest, UserDTO userDTO) {
		logger.info("PollServiceImpl - Inside getAllPolls method");

		try {
			if (getAllPollsRequest.getCommunityId() != null && getAllPollsRequest.getForumId() != null) {

				List<GetAllPollsResponse> getAllPollsResponseList = new ArrayList<GetAllPollsResponse>();
				Map<Long, Long> responseCounter = new HashMap<>();
				List<PollModel> ListofAllPolls = new ArrayList<PollModel>();
				if (getAllPollsRequest.getIsActive() != null)
					ListofAllPolls = pollRepository.findByCommunityIdAndForumIdAndIsActive(
							getAllPollsRequest.getCommunityId(), getAllPollsRequest.getForumId(),
							getAllPollsRequest.getIsActive());
				else if (getAllPollsRequest.getIsActive() == null)
					ListofAllPolls = pollRepository.findByCommunityIdAndForumId(getAllPollsRequest.getCommunityId(),
							getAllPollsRequest.getForumId());

				for (PollModel poll : ListofAllPolls) {
					GetAllPollsResponse getAllPollsResponse = new GetAllPollsResponse();

					if (getAllPollsRequest.getUserId() != null) {
						Query query = new Query(Criteria.where("communityId").is(getAllPollsRequest.getCommunityId()))
								.addCriteria(Criteria.where("forumId").is(getAllPollsRequest.getForumId()))
								.addCriteria(Criteria.where("userId").is(getAllPollsRequest.getUserId()));
						if (getAllPollsRequest.getPollId() != null) {
							if (poll.getId() == getAllPollsRequest.getPollId()) {
								query.addCriteria(Criteria.where("pollId").is(getAllPollsRequest.getPollId()));
								if (mongoTemplate.findOne(query, PollResponse.class) != null) {
									PollResponse pollResponse = mongoTemplate.findOne(query, PollResponse.class);

									List<BasicDBObject> counter = pollReplyRepository.getPollCounter(
											getAllPollsRequest.getCommunityId(), getAllPollsRequest.getForumId(),
											getAllPollsRequest.getPollId());
									Map<Long, String> options = poll.getOptions();
									for (Map.Entry<Long, String> entry : options.entrySet()) {
										for (BasicDBObject count : counter) {
											if (count.get("_id") == entry.getKey()) {
												responseCounter.put(Long.parseLong(count.get("_id").toString()),
														Long.parseLong(count.get("count").toString()));
												break;
											} else {
												responseCounter.put(entry.getKey(), 0L);

											}
										}
									}
									getAllPollsResponse.setResponse(pollResponse.getSelectedOption());
									getAllPollsResponse.setResponseCounter(responseCounter);
								}
								getAllPollsResponse.setPollId(getAllPollsRequest.getPollId());
								getAllPollsResponse.setCommunityId(getAllPollsRequest.getCommunityId());
								getAllPollsResponse.setForumId(poll.getForumId());
								getAllPollsResponse.setPollName(poll.getPollName());
								getAllPollsResponse.setOptions(poll.getOptions());
								getAllPollsResponse.setCreatedById(poll.getCreatedById());
								getAllPollsResponse.setCreatedDate(poll.getCreatedDate());
								getAllPollsResponse.setEndDate(poll.getEndDate());
								getAllPollsResponseList.add(getAllPollsResponse);

								return getAllPollsResponseList;

							}
						} else {
							List<PollResponse> listOfPollResponses = mongoTemplate.find(query, PollResponse.class);

							for (PollResponse pollResponse : listOfPollResponses) {
								if (poll.getId() == pollResponse.getPollId()) {
									responseCounter = new HashMap<>();
									List<BasicDBObject> counter = pollReplyRepository.getPollCounter(
											getAllPollsRequest.getCommunityId(), getAllPollsRequest.getForumId(),
											pollResponse.getPollId());
									Map<Long, String> options = poll.getOptions();
									for (Map.Entry<Long, String> entry : options.entrySet()) {
										for (BasicDBObject count : counter) {
											if (count.get("_id") == entry.getKey()) {
												responseCounter.put(Long.parseLong(count.get("_id").toString()),
														Long.parseLong(count.get("count").toString()));
												break;
											} else {
												responseCounter.put(entry.getKey(), 0L);

											}
										}
									}
									getAllPollsResponse.setResponse(pollResponse.getSelectedOption());
									getAllPollsResponse.setResponseCounter(responseCounter);

								}
							}
							getAllPollsResponse.setPollId(poll.getId());
							getAllPollsResponse.setCommunityId(poll.getCommunityId());
							getAllPollsResponse.setForumId(poll.getForumId());
							getAllPollsResponse.setPollName(poll.getPollName());
							getAllPollsResponse.setOptions(poll.getOptions());
							getAllPollsResponse.setCreatedById(poll.getCreatedById());
							getAllPollsResponse.setCreatedDate(poll.getCreatedDate());
							getAllPollsResponse.setEndDate(poll.getEndDate());

							getAllPollsResponseList.add(getAllPollsResponse);
						}
					} else {
						getAllPollsResponse.setPollId(poll.getId());
						getAllPollsResponse.setCommunityId(poll.getCommunityId());
						getAllPollsResponse.setForumId(poll.getForumId());
						getAllPollsResponse.setPollName(poll.getPollName());
						getAllPollsResponse.setOptions(poll.getOptions());
						getAllPollsResponse.setCreatedById(poll.getCreatedById());
						getAllPollsResponse.setCreatedDate(poll.getCreatedDate());
						getAllPollsResponse.setEndDate(poll.getEndDate());

						getAllPollsResponseList.add(getAllPollsResponse);
					}
				}
				if (Objects.nonNull(getAllPollsResponseList) && getAllPollsResponseList.size() > 0)
					return getAllPollsResponseList;

			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public List<GetAnalyticsResponse> getAnalytics(GetAnalyticsRequest getAnalyticsRequest, UserDTO userDTO) {
		logger.info("PollServiceImpl - Inside getAnalytics method");

		try {
			if (getAnalyticsRequest.getCommunityId() != null) {
				Map<Long, Long> responseCounter;
				List<GetAnalyticsResponse> getAnalyticsResponseList = new ArrayList<>();
				Query query = new Query(Criteria.where("communityId").is(getAnalyticsRequest.getCommunityId()));
//					.addCriteria(Criteria.where("pollId").is(getAllPollsRequest.getPollId()))	
				
				if (getAnalyticsRequest.getPollId() != null) {
					query.addCriteria(Criteria.where("id").is(getAnalyticsRequest.getPollId()));
					PollModel poll = mongoTemplate.findOne(query, PollModel.class);

					GetAnalyticsResponse getAnalyticsResponse = new GetAnalyticsResponse();
					getAnalyticsResponse.setId(poll.getId());
					getAnalyticsResponse.setCommunityId(poll.getCommunityId());
					getAnalyticsResponse.setForumId(poll.getForumId());
					
					ForumChat forum=forumChatRepository.findByCommunityIdAndId(poll.getCommunityId(), poll.getForumId());
					
					getAnalyticsResponse.setForumName(forum.getGroupName());
					getAnalyticsResponse.setPollName(poll.getPollName());
					getAnalyticsResponse.setOptions(poll.getOptions());
					getAnalyticsResponse.setCreatedById(poll.getCreatedById());
					getAnalyticsResponse.setCreatedDate(poll.getCreatedDate());
					getAnalyticsResponse.setEndDate(poll.getEndDate());
					getAnalyticsResponse.setIsActive(poll.getIsActive());

					responseCounter = new HashMap<>();
					List<BasicDBObject> counter = pollReplyRepository.getPollCounter(
							getAnalyticsRequest.getCommunityId(), poll.getForumId(), poll.getId());

					// Populate response counter
					Map<Long, String> options = poll.getOptions();
					for (Map.Entry<Long, String> entry : options.entrySet()) {
						for (BasicDBObject count : counter) {
							if (count.get("_id") == entry.getKey()) {
								responseCounter.put(Long.parseLong(count.get("_id").toString()),
										Long.parseLong(count.get("count").toString()));
								break;
							} else {
								responseCounter.put(entry.getKey(), 0L);

							}
						}
					}
					getAnalyticsResponse.setResponseCounter(responseCounter);
					getAnalyticsResponseList.add(getAnalyticsResponse);
				} else {
					List<PollModel> ListofAllPolls = pollRepository.findByCommunityId(
							getAnalyticsRequest.getCommunityId());
					
					Query forumQuery=new Query(Criteria.where("communityId").is(getAnalyticsRequest.getCommunityId()));
					List<ForumChat> forumChatList=mongoTemplate.find(forumQuery, ForumChat.class);
					Map<Long, String> forum=new HashMap<>();
					for(ForumChat forumChat: forumChatList) {
						forum.put(forumChat.getId(), forumChat.getGroupName());
					}

					if (!ListofAllPolls.isEmpty()) {
						for (PollModel poll : ListofAllPolls) {
							GetAnalyticsResponse getAnalyticsResponse = new GetAnalyticsResponse();
							getAnalyticsResponse.setId(poll.getId());
							getAnalyticsResponse.setCommunityId(poll.getCommunityId());
							getAnalyticsResponse.setForumId(poll.getForumId());
							getAnalyticsResponse.setForumName(forum.get(poll.getForumId()));
							getAnalyticsResponse.setPollName(poll.getPollName());
							getAnalyticsResponse.setOptions(poll.getOptions());
							getAnalyticsResponse.setCreatedById(poll.getCreatedById());
							getAnalyticsResponse.setCreatedDate(poll.getCreatedDate());
							getAnalyticsResponse.setEndDate(poll.getEndDate());
							getAnalyticsResponse.setIsActive(poll.getIsActive());

							responseCounter = new HashMap<>();
							List<BasicDBObject> counter = pollReplyRepository.getPollCounter(
									getAnalyticsRequest.getCommunityId(), poll.getForumId(),
									poll.getId());

							// Populate response counter
							Map<Long, String> options = poll.getOptions();
							for (Map.Entry<Long, String> entry : options.entrySet()) {
								if (!counter.isEmpty()) {
									for (BasicDBObject count : counter) {
										if (count.get("_id") == entry.getKey()) {
											responseCounter.put(Long.parseLong(count.get("_id").toString()),
													Long.parseLong(count.get("count").toString()));
											break;
										} else {
											responseCounter.put(entry.getKey(), 0L);

										}
									}
								} else {
									responseCounter.put(entry.getKey(), 0L);
								}
							}
							getAnalyticsResponse.setResponseCounter(responseCounter);
							getAnalyticsResponseList.add(getAnalyticsResponse);
						}
					}
				}
				return getAnalyticsResponseList;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public ExcelForPollResponse generateExcelForPoll(GetAnalyticsRequest getAnalyticsRequest, UserDTO userDTO) {
		try {
			if (getAnalyticsRequest.getCommunityId() != null
					&& getAnalyticsRequest.getPollId() != null) {

				ExcelForPollResponse excelForPollResponse = new ExcelForPollResponse();

				// Retrieve poll data from the repository
				Query query = new Query(Criteria.where("communityId").is(getAnalyticsRequest.getCommunityId()))
						.addCriteria(Criteria.where("pollId").is(getAnalyticsRequest.getPollId()));
				List<PollResponse> pollResponseList = mongoTemplate.find(query, PollResponse.class);// .orElseThrow(()
																									// ->
																									// new
				// EntityNotFoundException("Poll not
				// found"));
				// Generate Excel file using Apache POI
				SXSSFWorkbook workbook = new SXSSFWorkbook();
				SXSSFSheet sheet = workbook.createSheet("Poll Responses");

				// Write poll data to the Excel sheet
				// Define a cell style for the header row (blue background)
				CellStyle headerStyle = workbook.createCellStyle();
				headerStyle.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
				headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

				// Define font for header row
				Font font = workbook.createFont();
				font.setColor(IndexedColors.WHITE.getIndex());
				headerStyle.setFont(font);

				// Write poll data to the Excel sheet
				SXSSFRow headerRow = sheet.createRow(0);
				headerRow.createCell(0).setCellValue("User ID");
				headerRow.createCell(1).setCellValue("Poll Question");
				headerRow.createCell(2).setCellValue("Poll Answer");

				// Apply header style to header cells
				for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
					headerRow.getCell(i).setCellStyle(headerStyle);
				}

				int rowNum = 1;
				for (PollResponse pollResponse : pollResponseList) {
					SXSSFRow row = sheet.createRow(rowNum++);
					row.createCell(0).setCellValue(pollResponse.getUserId());
					row.createCell(1).setCellValue(pollResponse.getPollName());
					row.createCell(2).setCellValue(pollResponse.getOptions().get(pollResponse.getSelectedOption()));
				}

				String fileName = "/PollResponses"+ getAnalyticsRequest.getPollId() + ".xlsx";
				String filePath = pollResponseFilePath.concat(fileName);

				FileOutputStream fileOut = new FileOutputStream(filePath);
				workbook.write(fileOut);
				fileOut.close();
				workbook.dispose();
				workbook.close();

				new PermissionConfig(filePath);

				excelForPollResponse.setFilePath(filePath);
				excelForPollResponse.setFileData(filePath != null ? fileToByteArray.encoder(filePath) : null);

				return excelForPollResponse;
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
}