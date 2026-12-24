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

const nStigma = [48,55],nPrivacy = [50,57],nDescrimination = [49,56],
      nAvailiilty = [44,51],nAccesibility = [45,52],nAcceptibility = [46,53],nQuality = [47,54];

const Reportingdashboard = ({ UUID ,age,gender,keypop,facility}) => {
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
  const [chartObj, setchartObj] = useState({
    availability: [],
    accessibility: [],
    acceptibility: [],
    quality: [],
    stigma:[]
  });
  const [ochartObj, setochartObj] = useState({
    privacy: [],
    discrimination: [],
  });

  const [currentTab,setCurrentTab] = useState(0);


  useEffect(() => {
    setLoading(true);
    setchartObj({
      availability: [],
      accessibility: [],
      acceptibility: [],
      quality: [],
      stigma:[]
    });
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

    /* Filters Applications */
    let aFilters = [];
    if(age){
      aFilters.push({options:[age.text],questionId:age.questionId});
    }
    if(gender){
      aFilters.push({options:[gender.text],questionId:gender.questionId});
    }
    if(keypop){
      aFilters.push({options:[keypop.text],questionId:keypop.questionId});
    }
    if(facility){
      aFilters.push({options:[facility.text],questionId:facility.questionId});
    }
    if(aFilters.length > 0){
      oCaseListRequest.filterList = aFilters;
    }
    /*  */

    let oDash = API.post(URL.dashboardStatUrl, oDashboardStatRequest),
      oCaseList = API.post(
        URL.getServiceAnalysisByCommunityId,
        oCaseListRequest
      ),
      oServiceList = API.post(URL.getServiceByCommunityId, oServiceListRequest),
      oServiceInfo = API.post(URL.dashboardServiceInfoUrl, oServiceInfoRequest);

    Promise.all([oDash, oCaseList, oServiceList, oServiceInfo])
      .then(([casestats, rescaselist, resservicelist, serviceInfo]) => {
        let oData = casestats.data.data,
           caseSetStatsForServiceList  = oData ? oData.caseSetStatsForServiceList : [],
          caseList = rescaselist.data.data,
          serviceList = resservicelist.data.data;
        setServiceApplicantData(serviceInfo.data.data);
        setServiceData(caseSetStatsForServiceList);
        setCaseList(caseList);
        setServiceList(serviceList);
        setLoading(false);
      })
      .catch((err) => {
        console.log("promise>>", err);
        setLoading(false);
      });
  }, [UUID,age,gender,keypop,facility]);

  useEffect(() => {
    if (serviceList.length > 0) {
      getChild(currentTab);
    }
  }, [caseList, serviceList]);

  useEffect(() => {
    if(serviceChild.length > 0) {
      computeTabCharts();
    }
  }, [serviceChild]);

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
      setServiceChild(servicechildResponse);
      setLoading(false);
    });
  };

  const computeServiceSummary = () => {
    if (serviceData.length) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [];
      serviceData.forEach(({ totalCount, serviceName, serviceId }) => {
        if(nStigma.indexOf(serviceId) > -1  || nPrivacy.indexOf(serviceId) > -1 || nDescrimination.indexOf(serviceId) > -1){// HIDE DESCRIMINATION AND PRIVACY
          return;
        }
        nTotal += totalCount;
        oData[serviceName] = totalCount;
        aLables.push(serviceName);
      });

      for (let y in aLables) {
        let nCount = parseInt(oData[aLables[y]]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        oColumns.push({
          name: aLables[y],
          count: nCount,
          y: nCount,
          percent: nPer,
        });
      }

      let oChartConf = columnConfig(
        "column",
        [{ name: "Survey", data: oColumns }],
        aLables,
        t("% of Barriers Reported".toUpperCase())
      );
      // return oChartConf;
      let finalOptions = optionsManipulation(oChartConf)
      return finalOptions;
    }
    return null;
  };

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

  const computeServiceApplicantCount = () => {
    if (serviceApplicantData.length) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [];
      serviceApplicantData.forEach(({ numberOfUsers, serviceName, serviceId }) => {
        if(nStigma.indexOf(serviceId) > -1  || nPrivacy.indexOf(serviceId) > -1 || nDescrimination.indexOf(serviceId) > -1){
          return;
        }
        nTotal += numberOfUsers;
        oData[serviceName] = numberOfUsers;
        aLables.push(serviceName);
      });

      for (let y in aLables) {
        let nCount = parseInt(oData[aLables[y]]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        oColumns.push({
          name: aLables[y],
          count: nCount,
          y: nCount,
          percent: nPer,
        });
      }

      let oChartConf = columnConfig(
        "column",
        [{ name: "Applicants", data: oColumns }],
        aLables,
        t("% OF PEOEPLE WITH TB REPORTED BARRIERS AT LEAST ONCE")
      );
      // return oChartConf;
      let finalOptions = optionsManipulation(oChartConf)
      return finalOptions;
    }
    return null;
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
            let el = questionobj[caseobj.serviceId][cases.questionId].optionList[optionkey]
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

  const computeTabCharts = () => {
    setLoading(true);

    if (
      caseList.length == 0 &&
      serviceList.length == 0 &&
      serviceChild.length == 0
    ) {
      return;
    }

    let questionobj = {};
    serviceChild.forEach((child) => {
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
    let serviceName = parentObj.name;

    for (const servicekey in questionobj) {
      for (const questionkey in caseCountObj[servicekey]) {
        /**start question count */
        /* if(questionkey !== servicekey){
          continue
        } */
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
        if(ansXaxis.length){
          chartArr.push({
            xaxis: ansXaxis,
            count: ansCount,
            chartName: caseCountObj[servicekey][questionkey].name.toUpperCase(),
          });
        }
        /**end answer count */
      }
    }

    /* if (quesCountXaxis.length == 0) {
      questionCountObj = {};
    } else {
      questionCountObj = {
        xaxis: quesCountXaxis,
        count: quesCount,
        chartName: serviceName,
      };
      chartArr.unshift(questionCountObj);
    } */

    if(nAccesibility.indexOf(parentObj.id) > -1){
      if (chartArr.length != 0) {
        chartArr.map((chartdata) => {
          chartObj.accessibility.push(setChartObject(chartdata));
        });
      }
    }else if(nAcceptibility.indexOf(parentObj.id) > -1){
      if (chartArr.length != 0) {
        chartArr.map((chartdata) => {
          chartObj.acceptibility.push(setChartObject(chartdata));
        });
      }
    }else if(nQuality.indexOf(parentObj.id) > -1){
      if (chartArr.length != 0) {
        chartArr.map((chartdata) => {
          chartObj.quality.push(setChartObject(chartdata));
        });
      }
    }else if(nAvailiilty.indexOf(parentObj.id) > -1){
      if (chartArr.length != 0) {
        chartArr.map((chartdata) => {
          chartObj.availability.push(setChartObject(chartdata));
        });
      }
    }
   /*  switch (parentObj.id) {
      case nAccesibility:
        if (chartArr.length != 0) {
          chartArr.map((chartdata) => {
            chartObj.accessibility.push(setChartObject(chartdata));
          });
        }
        break;
      case nAcceptibility:
        if (chartArr.length != 0) {
          chartArr.map((chartdata) => {
            chartObj.acceptibility.push(setChartObject(chartdata));
          });
        }
        break;
      case nQuality:
        if (chartArr.length != 0) {
          chartArr.map((chartdata) => {
            chartObj.quality.push(setChartObject(chartdata));
          });
        }
        break;
      case nStigma:
        if (chartArr.length != 0) {
          chartArr.map((chartdata) => {
            chartObj.stigma.push(setChartObject(chartdata));
          });
        }
        break;
      case nAvailiilty:
        if (chartArr.length != 0) {
          chartArr.map((chartdata) => {
            chartObj.availability.push(setChartObject(chartdata));
          });
        }
        break;
      default:
        break;
    } */
    // setchartObj(chartObj);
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



  const getChild = (tab) => {
    let parentobject = serviceList[tab];
    setCurrentTab(tab);
    setchartObj({
      availability: [],
      accessibility: [],
      acceptibility: [],
      quality: [],
      stigma:[]
    });
    setparentObj(parentobject);
    getServiceChild(parentobject, false);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 indicators-overview">
        <div className="row">
          <div className="col-12 col-md-6">
            <ChartComponent options={computeServiceSummary()} />
          </div>
          <div className="col-12 col-md-6">
            <ChartComponent options={computeServiceApplicantCount()} />
          </div>
        </div>
        <div className="row">
          <div className="col-12">
            <Indicatorsoverview
              chartObj={chartObj}
              getChild={(tab) => getChild(tab)}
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

export default connect(mapStateToProps, null)(Reportingdashboard);
