import React, { useState, useEffect, useRef } from "react";
import { useTranslation } from "react-i18next";
import { useSelector, useDispatch } from "react-redux";
import { Col } from "reactstrap";
import { columnConfig } from "../../../../components/highcharts/chartconfig";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import CardPlaceholder from "../../../Operational/Placeholder/CardPlaceholder";
import _ from "lodash";
import ProgramDashboardIndicatorChartComponent from "../../../../components/highcharts/ProgramDashboardIndicatorChartComponent";
import { COLORS_ARR } from "./constants";

const ChartTab = ({
  surverId,
  questionObject,
  masterList,
  location,
  checkSurveyFilter,
  globalLevelAdvanceFilter,
}) => {
  const [t] = useTranslation();
  const [chartObject, setchartObject] = useState(null);
  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  const languageId = useSelector((state) =>
    state.selectedLang.languageId ? state.selectedLang.languageId : null
  );
  const roleId = useSelector((state) =>
    state.communityData.roleId ? state.communityData.roleId : ""
  );

  useEffect(() => {
    render();
  }, [questionObject, globalLevelAdvanceFilter, location]);

  const computeTabChart = (p_question) => {
    let { optionMap, questionName } = p_question,
      nTotal = 0,
      aLables = [],
      oColumns = [];
    for (let a in optionMap) {
      nTotal += optionMap[a] ? parseInt(optionMap[a]) : 0;
      aLables.push(a);
    }
    let colorCnt = 0;
    for (let i in optionMap) {
      let nCount = optionMap[i] ? parseInt(optionMap[i]) : 0,
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns = [
        ...oColumns,
        {
          name: i,
          count: nCount,
          y: nPer * 1,
          percent: nPer,
          color: COLORS_ARR[colorCnt],
        },
      ];
      colorCnt++;
    }

    let sqName = questionName || "",
      oQuestionName = sqName.substring(0, sqName.lastIndexOf("\n1")).trim();
    let oChartConf = columnConfig(
      "column",
      [{ name: t("Surveys"), data: oColumns }],
      aLables,
      oQuestionName === "" ? questionName : t(oQuestionName)
    );
    // return oChartConf;
    let finalOptions = optionsManipulation(oChartConf);
    return finalOptions;
  };

  const optionsManipulation = (p_options) => {
    p_options.tooltip = {
      formatter: function () {
        return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
      },
      shared: true,
    };
    return p_options;
  };

  function render() {
    let oConfigFilter = {};
    if (
      checkSurveyFilter &&
      (location.province != null ||
        location.district != null ||
        Object.keys(globalLevelAdvanceFilter).length > 0)
    ) {
      oConfigFilter = {
        communityId: UUID,
        languageId: languageId,
        surveyId: surverId,
        questionId: questionObject.commonIds, //[questionObject.questionId],
        individualQuestionFlag: true,
        locationFilters: location,
        ...globalLevelAdvanceFilter,
        surveyStatusFlag: true,
      };
    } else {
      oConfigFilter = {
        communityId: UUID,
        languageId: languageId,
        surveyId: surverId,
        questionId: questionObject.commonIds, //[questionObject.questionId],
        individualQuestionFlag: true,
        surveyStatusFlag: true,
        roleId: roleId,
      };
    }
    let aSurveyIndicatorData = API.post(
      URL.getSurveyAnalyticsData,
      oConfigFilter
    ).then((res) => {
      let questionOptionObject = res?.data?.data?.questionOptionObject;
      let temp = {};
      temp["questionId"] = questionObject?.questionId;
      temp["questionName"] = questionObject?.questionName;
      temp["isActive"] = true;
      let optionMap = {};
      Object.keys(questionObject?.optionMap || []).map((opt) => {
        let curidx = questionOptionObject?.Options?.indexOf(opt);
        optionMap[questionObject.optionMap[opt]] =
          questionOptionObject?.counts[curidx];
      });
      temp["optionMap"] = optionMap;
      setchartObject(temp);
    });
  }

  return (
    <>
      <Col sm="12" md="6">
        {chartObject ? (
          //<ChartComponentwithtoggle options={computeTabChart(chartObject, true)} lassName="h-400 overflow-auto" />
          <ProgramDashboardIndicatorChartComponent
            options={computeTabChart(chartObject, true)}
            className="h-400 overflow-auto"
          />
        ) : (
          <CardPlaceholder />
        )}
      </Col>
    </>
  );
};

export default React.memo(ChartTab);
