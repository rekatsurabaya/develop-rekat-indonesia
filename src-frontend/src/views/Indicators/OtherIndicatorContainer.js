import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { removeSpacetoLowerCase } from "../../helper/index";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import ChartComponent from "../../components/highcharts/ChartComponent";
import {
  columnConfig,
  stackConfig,
} from "../../components/highcharts/chartconfig";
import Indicatorsoverview from "./Indicatorsoverview";
import OtherIndicatorsOverview from "./OtherIndicatorsOverview";

const OtherIndicatorContainer = ({ UUID }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [caseList, setCaseList] = useState([]);
  const [serviceData, setServiceData] = useState([]);
  const [serviceList, setServiceList] = useState([]);
  let [serviceChild, setServiceChild] = useState([]);
  let [oServiceChild, setoServiceChild] = useState([]);
  const [parentObj, setparentObj] = useState({});
  const [oParentObj, setoParentObj] = useState([]);
  const [serviceApplicantData, setServiceApplicantData] = useState([]);
  const [ochartObj, setochartObj] = useState({
    privacy: [],
    discrimination: [],
  });

  useEffect(() => {
    let oDashboardStatRequest = {
        communityId: UUID,
        languageId: 1,
      },
      oCaseListRequest ={ 
        "caseHistoryFlag": false,
        "communityId":UUID,
        "dependentQuestionResponseFlag": true,
        "languageId": 1,
        "locationDetailsFlag": false,
        "networkDataFlag": false,
        "parentQuestionResponseFlag": true,
        "questionResponseAnalysisFlag": true,
       "serviceId":82,
        "townshipDataFlag": false},
      oServiceListRequest = { communityId: UUID, languageId: 1 },
      oServiceInfoRequest = {
        communityId: UUID,
      };

    let oDash = API.post(URL.dashboardStatUrl, oDashboardStatRequest),
      oCaseList = API.post(
        URL.getServiceAnalysisByCommunityId,
        oCaseListRequest
      ),
      oServiceList = API.post(URL.getServiceByCommunityId, oServiceListRequest),
      oServiceInfo = API.post(URL.dashboardServiceInfoUrl, oServiceInfoRequest);

    Promise.all([oDash, oCaseList, oServiceList, oServiceInfo])
      .then(([casestats, rescaselist, resservicelist, serviceInfo]) => {
        let { caseSetStatsForServiceList } = casestats.data.data,
          caseList = rescaselist.data.data,
          serviceList = resservicelist.data.data;

        setServiceApplicantData(serviceInfo.data.data);
        setServiceData(caseSetStatsForServiceList);
        setCaseList(caseList);
        setServiceList(serviceList);
        setLoading(false);
      })
      .catch((err) => {
        setLoading(false);
      });
  }, [UUID]);

  useEffect(() => {
    if (serviceList.length > 0) {
      getOtherChild(4);
    }
  }, [caseList, serviceList]);

  useEffect(() => {
    if (oServiceChild.length > 0) {
      setTimeout(() => {
        computeOtherTabCharts();
      }, 0);
    }
  }, [oServiceChild, setoServiceChild]);

  const getServiceChild = (parentobj, isOtherChart = false) => {
    if(!parentobj) {
      return;
    }
    setLoading(true);
    let oServiceChildRequest = {
      communityId: UUID,
      languageId: 1,
      serviceId: parentobj.id,
    };
    let oServiceChild = API.post(
      URL.getQuestionsByServiceId,
      oServiceChildRequest
    );
    Promise.all([oServiceChild]).then(([resservicechild]) => {
      let servicechildResponse = resservicechild.data.data;
      setoServiceChild(servicechildResponse);
      setLoading(false);
    });
  };

  function setQuestionObject(target, source) {
    if (target[source.questionId]) {
      target[source.questionId].count += 1;
    } else {
      target[source.questionId] = {
        name: source.questionName,
        count: 1,
        answer: {},
      };
    }
    return target;
  }

  function computeCharts(caseList, questionobj) {
    let caseCountObj = {};
    caseList.forEach((caseobj) => {
      if (!caseCountObj[caseobj.serviceId])
        caseCountObj[caseobj.serviceId] = {};

      caseobj.questionResponseAnalysis.forEach((cases) => {
        /**START SET QUESTION COUNT */
        caseCountObj[caseobj.serviceId] = setQuestionObject(
          caseCountObj[caseobj.serviceId],
          cases
        );
        /**END SET QUESTION COUNT */

        if (!questionobj[caseobj.serviceId]) {
          return;
        }
        if (!questionobj[caseobj.serviceId][cases.questionId]) {
          return;
        }

        /**START SET ANSWER COUNT */

        for (const property in cases.response) {
          const key = property,
            value = cases.response[property];

          let foundKey = 0;
          const found = Object.keys(
            questionobj[caseobj.serviceId][cases.questionId].optionList
          ).some((optionkey, idx) => {
            let el =
              questionobj[caseobj.serviceId][cases.questionId].optionList[
                optionkey
              ];
            if (removeSpacetoLowerCase(el) === removeSpacetoLowerCase(value)) {
              foundKey = optionkey;
              return (
                removeSpacetoLowerCase(el) === removeSpacetoLowerCase(value)
              );
            }
          });

          if (found) {
            if (
              caseCountObj[caseobj.serviceId][cases.questionId].answer[foundKey]
            ) {
              caseCountObj[caseobj.serviceId][cases.questionId].answer[
                foundKey
              ].count += 1;
            } else {
              if (
                questionobj[caseobj.serviceId][cases.questionId].optionList[
                  foundKey
                ]
              ) {
                caseCountObj[caseobj.serviceId][cases.questionId].answer[
                  foundKey
                ] = {};
                caseCountObj[caseobj.serviceId][cases.questionId].answer[
                  foundKey
                ] = {
                  name:
                    questionobj[caseobj.serviceId][cases.questionId].optionList[
                      foundKey
                    ],
                  count: 1,
                };
              }
            }
          } else {
            caseCountObj[caseobj.serviceId][cases.questionId].answer = {};
            caseCountObj[caseobj.serviceId][cases.questionId].answer[
              foundKey
            ] = {};
            caseCountObj[caseobj.serviceId][cases.questionId].answer[
              foundKey
            ] = {
              name:
                questionobj[caseobj.serviceId][cases.questionId].optionList[
                  foundKey
                ],
              count: 1,
            };
          }
        }
        /**END SET ANSWER COUNT */
      });
    });

    return caseCountObj;
  }

  const computeOtherTabCharts = () => {
    setLoading(true);

    if (
      caseList.length == 0 &&
      serviceList.length == 0 &&
      oServiceChild.length == 0
    ) {
      return;
    }

    let questionobj = {};

    oServiceChild.forEach((child) => {
      if (!questionobj[child.serviceId]) questionobj[child.serviceId] = {};

      child.questionnaire.forEach((question) => {
        questionobj[child.serviceId][question.id] = {
          name: question.question,
          optionList: question.optionMap,
        };
      });
    });

    let caseCountObj = {};
    caseCountObj = computeCharts(caseList, questionobj);

    let chartArr = [];
    let questionCountObj = {};
    let quesCountXaxis = [];
    let quesCount = [];
    let serviceName = oParentObj.name;

    for (const servicekey in questionobj) {
      for (const questionkey in caseCountObj[servicekey]) {
        /**start question count */
        quesCountXaxis.push(caseCountObj[servicekey][questionkey].name);
        quesCount.push({
          name: caseCountObj[servicekey][questionkey].name,
          count: caseCountObj[servicekey][questionkey].count,
        });
        /**end question count */

        /**start answer count */
        let answerArr = [];
        answerArr = caseCountObj[servicekey][questionkey].answer;
        let ansXaxis = [];
        let ansCount = [];

        for (const key in answerArr) {
          let ans = answerArr[key];
          ansXaxis.push(ans.name);
          ansCount.push({
            name: ans.name,
            count: ans.count,
          });
        }

        chartArr.push({
          xaxis: ansXaxis,
          count: ansCount,
          chartName: caseCountObj[servicekey][questionkey].name,
        });
        /**end answer count */
      }
    }

    if (quesCountXaxis.length == 0) {
      questionCountObj = {};
    } else {
      questionCountObj = {
        xaxis: quesCountXaxis,
        count: quesCount,
        chartName: serviceName,
      };
      chartArr.unshift(questionCountObj);
    }

    switch (oParentObj.id) {
      case 9:
        break;
      case 11:
        break;
      case 12:
        break;
      case 49:
        if (chartArr.length != 0) {
          chartArr.map((chartdata) => {
            ochartObj.discrimination.push(setChartObject(chartdata));
          });
        }
        break;
      case 50:
        if (chartArr.length != 0) {
          chartArr.map((chartdata) => {
            ochartObj.privacy.push(setChartObject(chartdata));
          });
        }
        break;
      case 15:
        break;
      default:
        break;
    }
    setLoading(false);
  };

  function setChartObject(questionCountObj) {
    let xaxis = questionCountObj.xaxis;
    let series = [{ data: [] }];
    let odata = [];
    let nTotal = 0;
    questionCountObj.count.map((obj) => {
      nTotal += obj.count;
    });

    questionCountObj.count.map((obj) => {
      let nPer = nTotal ? ((obj.count / nTotal) * 100).toFixed(0) : 0;
      odata.push({
        name: obj.name,
        count: obj.count,
        y: obj.count,
        percent: nPer,
      });
    });

    series = [{ data: odata }];

    let oChartConf = columnConfig(
      "column",
      series,
      xaxis,
      t(questionCountObj.chartName)
    );
    // return oChartConf;
    let finalOptions = optionsManipulation(oChartConf)
    return finalOptions;
  }

  const optionsManipulation = (p_options) => {
    p_options.tooltip = {
      formatter: function() {
        // console.log("this.series", this)
          return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
      },
      shared: true
    }
      return p_options;
  };

  const getOtherChild = (tab) => {
    let parentobject = serviceList[tab];
    setochartObj({
      privacy: [],
      discrimination: [],
    });
    setoParentObj(parentobject);
    getServiceChild(parentobject, true);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 indicators-overview">
        <div className="row mt-4">
          <div className="col-12">
            <OtherIndicatorsOverview
              chartObj={ochartObj}
              getChild={(tab) => getOtherChild(tab)}
            />
          </div>
        </div>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return { UUID: communityData.communityId ? communityData.communityId : null };
};

export default connect(mapStateToProps, null)(OtherIndicatorContainer);
