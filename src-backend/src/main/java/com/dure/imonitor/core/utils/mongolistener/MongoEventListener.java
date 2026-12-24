package com.dure.imonitor.core.utils.mongolistener;

import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;

import com.dure.imonitor.cases.model.AnalyticCaseSetService;
import com.dure.imonitor.cases.model.AnalyticCaseSetServiceDateWise;
import com.dure.imonitor.cases.model.AnalyticCaseSetSurvey;
import com.dure.imonitor.cases.model.AnalyticCaseSetSurveyDateWise;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.CaseSetSurveySubmissionType;
import com.dure.imonitor.cases.model.LinkCommunityCaseStatus;
import com.dure.imonitor.cases.model.WorkflowCommunityCaseStatus;
import com.dure.imonitor.cms.model.ContentBeforeEdit;
import com.dure.imonitor.cms.model.ContentData;
import com.dure.imonitor.community.model.CloneHistory;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.model.CommunitySocialApi;
import com.dure.imonitor.community.model.CommunityTemplateLinking;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.dynamicdashboard.model.ChartConfig;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigAxisDetails;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunity;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunityData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigService;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceDependentQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceDependentQuestionData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceQuestionData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurvey;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveyData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionDependentQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionDependentQuestionData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionQuestionData;
import com.dure.imonitor.dynamicdashboard.model.MasterChart;
import com.dure.imonitor.dynamicdashboard.model.MasterComponent;
import com.dure.imonitor.dynamicdashboard.model.MasterDashboardTemplate;
import com.dure.imonitor.dynamicdashboard.model.MasterOperations;
import com.dure.imonitor.dynamicdashboard.model.TemplateCommunityLinking;
import com.dure.imonitor.dynamicdashboard.model.TemplateSection;
import com.dure.imonitor.dynamicdashboard.model.TemplateSubSection;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySection;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.master.model.MasterCaseStatus;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.model.MasterContentType;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.user.model.MasterCommunityComponent;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;

import lombok.SneakyThrows;

public class MongoEventListener extends AbstractMongoEventListener<Object> {

	@SneakyThrows
	@Override
	public void onBeforeConvert(BeforeConvertEvent<Object> event) {

		Object source = event.getSource();

		//TODO need to remove setCreatedDate as it also gets updated while updating an entity and handle it while saving the entity

		if ((source instanceof User user)) {
			if(user.getCreatedDate() == null && user.getLastModifiedDate() == null) {
				user.setCreatedDate(CommonUtils.getCurrentDate());
				user.setLastModifiedDate(CommonUtils.getCurrentDate());
			}
		} else if ((source instanceof ServiceQuestions questions))
            questions.setLastModifiedDate(CommonUtils.getCurrentDate());

		else if ((source instanceof MasterService service)) {
			service.setLastModifiedDate(CommonUtils.getCurrentDate());

		} else if ((source instanceof Nearme nearme)) {
			nearme.setCreatedDate(CommonUtils.getCurrentDate());
			nearme.setLastModifiedDate(CommonUtils.getCurrentDate());

		} else if ((source instanceof MasterContentType type)) {
			type.setCreatedDate(CommonUtils.getCurrentDate());
			type.setLastModifiedDate(CommonUtils.getCurrentDate());

		} else if ((source instanceof MasterCaseStatus status)) {
			status.setCreatedDate(CommonUtils.getCurrentDate());
			status.setLastModifiedDate(CommonUtils.getCurrentDate());

			
		} else if ((source instanceof CaseSetForService service)) {
			if(service.getLastModifiedDate() == null) {
				service.setLastModifiedDate(CommonUtils.getCurrentDate());
			}
		}
		else if ((source instanceof Community community)) {
			community.setCreatedDate(CommonUtils.getCurrentDate());
			community.setLastModifiedDate(CommonUtils.getCurrentDate());

		}else if ((source instanceof CommunitySocialApi api)) {
			api.setCreatedDate(CommonUtils.getCurrentDate());
			api.setLastModifiedDate(CommonUtils.getCurrentDate());

		}else if ((source instanceof ContentData data)) {
			data.setCreatedDate(CommonUtils.getCurrentDate());
			data.setLastModifiedDate(CommonUtils.getCurrentDate());

		}else if ((source instanceof Translations translations)) {
			translations.setCreatedDate(CommonUtils.getCurrentDate());
			translations.setLastModifiedDate(CommonUtils.getCurrentDate());

		}else if ((source instanceof MasterCommunityComponent component)) {
			component.setCreatedDate(CommonUtils.getCurrentDate());
			component.setLastModifiedDate(CommonUtils.getCurrentDate());

		}else if ((source instanceof MasterCommunityRole role)) {
			role.setCreatedDate(CommonUtils.getCurrentDate());
			role.setLastModifiedDate(CommonUtils.getCurrentDate());

		} else if ((source instanceof MasterSurvey survey))
			survey.setLastModifiedDate(CommonUtils.getCurrentDate());

		else if ((source instanceof SurveySectionQuestions questions))
			questions.setLastModifiedDate(CommonUtils.getCurrentDate());

		else if ((source instanceof CaseSetSurvey survey))
			survey.setLastModifiedDate(CommonUtils.getCurrentDate());

		else if ((source instanceof AnalyticCaseSetService service)) {
			if(service.getLastModifiedDate() == null) {
				service.setLastModifiedDate(CommonUtils.getCurrentDate());
			}
		}
		else if ((source instanceof AnalyticCaseSetServiceDateWise wise)) {
			if(wise.getLastModifiedDate() == null) {
				wise.setLastModifiedDate(CommonUtils.getCurrentDate());
			}
		}
			
		else if ((source instanceof ServiceDependentQuestions questions))
			questions.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof CaseSetSurveySubmissionType type))
			type.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof AnalyticCaseSetSurvey survey))
			survey.setLastModifiedDate(CommonUtils.getCurrentDate());

		else if ((source instanceof AnalyticCaseSetSurveyDateWise wise))
			wise.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof SurveySection section))
			section.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof SurveyDependentQuestions questions))
			questions.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ContentBeforeEdit edit)) {
			edit.setCreatedDate(CommonUtils.getCurrentDate());
			edit.setLastModifiedDate(CommonUtils.getCurrentDate());
		}
		else if ((source instanceof LinkCommunityCaseStatus status))
			status.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof WorkflowCommunityCaseStatus status))
			status.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof MasterDashboardTemplate template))
			template.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof MasterChart chart))
			chart.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof MasterComponent component))
			component.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof MasterOperations operations))
			operations.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof TemplateCommunityLinking linking))
			linking.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof TemplateSection section))
			section.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof TemplateSubSection section))
			section.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfig config))
			config.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigAxisDetails details))
			details.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigServiceQuestion question))
			question.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigServiceQuestionData data))
			data.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigService service))
			service.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigServiceData data))
			data.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigCommunity community))
			community.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigCommunityData data))
			data.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigSurvey survey))
			survey.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigSurveyData data))
			data.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigSurveySectionQuestion question))
			question.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigSurveySectionQuestionData data))
			data.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigServiceDependentQuestion question))
			question.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigServiceDependentQuestionData data))
			data.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigSurveySectionDependentQuestion question))
			question.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof ChartConfigSurveySectionDependentQuestionData data))
			data.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof CommunityTemplateLinking linking))
			linking.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof CloneHistory history))
			history.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof MasterChannelType type))
			type.setLastModifiedDate(CommonUtils.getCurrentDate());
		
		else if ((source instanceof CommunityChannelLinking linking))
			linking.setLastModifiedDate(CommonUtils.getCurrentDate());
	}
}
