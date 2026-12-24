package com.dure.imonitor.legend.serviceimpl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.legend.model.LegendModel;
import com.dure.imonitor.legend.repo.Legendrepo;
import com.dure.imonitor.legend.request.SaveLegendRequest;
import com.dure.imonitor.legend.request.UpdateLegendRequest;
@Service
public class LegendserviceImpl {
	@Autowired
	Legendrepo legendrepo;
	@Autowired
	MongoTemplate mongoTemplate;
	private static final Logger logger = LogManager.getLogger(LegendserviceImpl.class);
	
	public List<LegendModel> getAllLegends(Long id)
	{
		try
		{
			if(id!=null)
			{
		
		Query q=new Query(Criteria.where("id").is(id));
		
		
		 List<LegendModel> legendModels=mongoTemplate.find(q,LegendModel.class);
		 if(legendModels.size()!=0)
				 {
			 return legendModels;
				 }
		 else
		 {
			 throw new BadRequestException("Invalid Legend Id"); 
		 }
		 
			}	throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		}
		catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
	}
	
	public UpdateLegendRequest  updateData(UpdateLegendRequest updateLegendRequest)
	{
		try
		{
			
		if(updateLegendRequest.getId()!=null&&updateLegendRequest.getColour()!=null&&updateLegendRequest.getLocationLevel()!=null&&updateLegendRequest.getRangeFrom()!=null&&updateLegendRequest.getRangeTo()!=null&&updateLegendRequest.getLabel()!=null)
		{	
		return mongoTemplate.save(updateLegendRequest, "master_legends");
		}
		throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

	}
	catch (Exception e) {
		logger.error(e);
		throw new InternalServerException();
	}
	}
	public String saveData(SaveLegendRequest saveLegendRequest)
	{
		try
		{
			if(saveLegendRequest.getColour()!=null&&saveLegendRequest.getLocationLevel()!=null&&saveLegendRequest.getRangeFrom()!=null&&saveLegendRequest.getRangeTo()!=null&&saveLegendRequest.getLabel()!=null)
			{
		
		LegendModel legendModel= new LegendModel(SequenceGenerator.generateSequence(LegendModel.SEQUENCE_NAME),saveLegendRequest.getLocationLevel(),saveLegendRequest.getColour(),saveLegendRequest.getRangeFrom(),saveLegendRequest.getRangeTo(),saveLegendRequest.getLabel());
		legendrepo.save(legendModel);
		return "saved Succesfully";
			}
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		}
		catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
		
	}
	
}