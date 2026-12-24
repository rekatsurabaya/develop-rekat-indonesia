import React, { useEffect, useState } from "react";
import SurveyUniquePeopleForm from "./SurveyUniquePeopleForm";
import { Button, Card, CardBody } from "reactstrap";

import { Row, Col } from "react-bootstrap";
import SurveyTotalFormSubmitted from "./SurveyTotalFormSubmitted";
import API from "../../../../services";
import * as URL from "../../../../services/urls";
import { connect, useSelector } from "react-redux";
import { logError } from "../../../../helper/auth";
import { COLORS_ARR } from "../ChartTab/constants";
import { columnConfig } from "../../../../components/highcharts/chartconfig";
import { useTranslation } from "react-i18next";
import CardPlaceholder from "../../../Operational/Placeholder/CardPlaceholder";
import ComponentLoader from "../../../Common/ComponentLoader/ComponentLoader";

const SurveyFormTotalPepole = ({ UUID, languageId }) => {
  const [surveyFormList, setSurveyFormList] = useState([]);
  const [isLoading, setLoading] = useState(false);
  const [t] = useTranslation();
  const date = useSelector((state) =>
    state.globalFilters?.dateFilter ? state.globalFilters?.dateFilter : null
  );

  useEffect(() => {
    setLoading(true);
    let getOverallSurveyPayload = {};
    if (date == null) {
      getOverallSurveyPayload = {
        communityId: UUID,
        languageId,
        uniqueUsers: true,
      };
    } else {
      getOverallSurveyPayload = {
        communityId: UUID,
        languageId,
        uniqueUsers: true,
        dateFilter: {
          from: date.from + "T00:00:00",
          to: date.toDate + "T23:59:59",
        },
      };
    }

    API.post(URL.getOverallSurveyData, getOverallSurveyPayload)
      .then(({ data }) => {
        setSurveyFormList(data.data);
        setLoading(false);
      })
      .catch((error) => {
        const errorObj = {
          component: "Survey",
          method: "SurveyCharts",
          error,
        };
        logError(errorObj);
      });
  }, [date]);

  const optionsManipulation = (p_options) => {
    p_options.tooltip = {
      formatter: function () {
        return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
      },
      shared: true,
    };
    return p_options;
  };

  const computeTabChart = (allSurveyList, title) => {
    let nTotal = 0,
      aLables = [],
      oColumns = [],
      actualOptionsName = [];

    if (title === "Total Number of Forms Submitted") {
      actualOptionsName = allSurveyList.reduce((acc, survey) => {
        const key = survey.surveyName;
        acc[key] = survey.formsCount;
        return acc;
      }, {});
    } else {
      actualOptionsName = allSurveyList.reduce((acc, survey) => {
        const key = survey.surveyName;
        acc[key] = survey.uniqueCount;
        return acc;
      }, {});
    }

    for (let a in actualOptionsName) {
      nTotal += actualOptionsName[a] ? parseInt(actualOptionsName[a]) : 0;
      aLables.push(a);
    }
    let colorCnt = 0;
    for (let i in actualOptionsName) {
      let nCount = actualOptionsName[i] ? parseInt(actualOptionsName[i]) : 0,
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

    let sqName = title,
      oQuestionName = sqName.substring(0, sqName.lastIndexOf("\n1")).trim();
    let oChartConf = columnConfig(
      "column",
      [{ name: t("Survey"), data: oColumns }],
      aLables,
      oQuestionName === "" ? t(title) : t(oQuestionName)
    );
    // return oChartConf;
    let finalOptions = optionsManipulation(oChartConf);
    return finalOptions;
  };

  const UniquePeopleTitle = "Number Of Unique People Responding to the form";
  const TotalFormSubmittedTitle = "Total Number of Forms Submitted";

  return (
    <Row>
      <Col sm="12">
        <h3 className="survey-chart-title">{t("AGGREGATED SURVEY DATA")}</h3>
      </Col>

      <Col sm="12">
        <SurveyTotalFormSubmitted
          loading={isLoading}
          options={computeTabChart(surveyFormList, TotalFormSubmittedTitle)}
        />
      </Col>
    </Row>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
  };
};

export default connect(
  mapStateToProps,
  null
)(React.memo(SurveyFormTotalPepole));
