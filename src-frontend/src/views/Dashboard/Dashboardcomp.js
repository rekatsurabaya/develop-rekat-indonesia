import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import { TabContent, TabPane, Nav, NavItem, NavLink } from "reactstrap";
import { Card, Button, Row, Col } from "react-bootstrap";
import API from "../../services";
import * as URL from "../../services/urls";
import Indicator from "../../components/dashboard/Indicator";
import Indicatordetails from "../../components/dashboard/Indicatordetails";
import {
  lineConfig,
  columnConfig,
  pieConf,
} from "../../components/highcharts/chartconfig";
import ChartComponent from "../../components/highcharts/ChartComponent";
import DrilldownChartComponent from "../../components/highcharts/DrilldownChartComponent";
import Loader from "../../components/loaders/loader";
import Dashboardmap from "./Dashboardheatmap";
import { db } from "../../services/firebase";
import * as CONSTANT from "../../data/config";
import moment from "moment";
import { showAlert } from "../../components/core/errorhandling";
import { orderStatus } from "../../helper";

const trendOptions = [
  { name: "7 Days", value: 7 },
  { name: "30 Days", value: 30 },
  { name: "90 Days", value: 90 },
];

const Dashboardcomp = ({ UUID, languageId }) => {
  const [loading, setLoading] = useState(true);
  const [totalOnboarded, setTotalOnboarded] = useState(0);
  const [totalRegistered, setTotalRegistered] = useState(0);
  const [totalReportedCases, setTotalReportedCases] = useState(0);
  const [totalReportedCasesPercentage, settotalReportedCasesPercentage] =
    useState(0);
  const [guestUsers, setGuestUsers] = useState(0);
  const [totalCases, setTotalCases] = useState(0);
  const [casesData, setCasesData] = useState([]);
  const [regUserCount, setregUserCount] = useState([]);
  // const [genderCount, setgenderCount] = useState({});
  // const [keyPop, setkeyPop] = useState({});
  const [serviceData, setServiceData] = useState([]);
  const [markerData, setMarkerData] = useState([]);
  const [trendPeriod, setTrendPeriod] = useState(trendOptions[2].value);
  const [trendData, setTrendData] = useState([]);
  const [serviceApplicantData, setServiceApplicantData] = useState([]);
  const [confirmedCount, setconfirmedCount] = useState(0);
  const [surveyDataCounts, setsurveyDataCounts] = useState(null);
  const [registrationCountsByChannel, setregistrationCountsByChannel] =
    useState(null);
  const [avgPostPerActiveUserChartObj, setAvgPostPerActiveUserChartObj] =
    useState([]);
  const [activeTab, setactiveTab] = useState("services");
  const [surveyApplicantData, setsurveyApplicantData] = useState([]);
  const [surveyTrendData, setsurveyTrendData] = useState([]);
  const [surveyTrendPeriod, setsurveyTrendPeriod] = useState(
    trendOptions[1].value
  );
  const [chatAnalysis, setchatAnalysis] = useState([]);

  const [surveyData, setsurveyData] = useState(null);
  const [serviceAnalysisData, setserviceAnalysisData] = useState(null);
  const [aRegInfoCharts, setaRegInfoCharts] = useState([]);

  const [calculateValue, setcalculateValue] = useState([]);
  const [t] = useTranslation();

  const [isTotalOnboard, setIsTotalOnboard] = useState(true);
  const [isTotalRegister, setIsTotalRegister] = useState(true);
  const [isPeopleRegisterChallenges, setPeopleRegisterChallenges] =
    useState(true);
  const [isResolutionStatus, setResolutionStatus] = useState(true);
  const [isMap, setMap] = useState(true);
  const [
    isChallengeReportedResolutionStatus,
    setChallengeReportedResolutionStatus,
  ] = useState(true);
  const [isRegistrationBasedCharts, setRegistrationBasedCharts] =
    useState(true);
  const [isChannelWiseDistributionOfUsers, setChannelWiseDistributionOfUsers] =
    useState(true);
  const [
    isChannelWiseDistributionOfChallengesReported,
    setChannelWiseDistributionOfChallengesReported,
  ] = useState(true);
  const [isReportedChallengesAtLeastOnce, setReportedChallengesAtLeastOnce] =
    useState(true);
  const [isReportedChallenges, setReportedChallenges] = useState(true);
  const [isReportedSurvey, setReportedSurvey] = useState(true);
  const [isReportedSurveyAtLeastOnce, setReportedSurveyAtLeastOnce] =
    useState(true);
  const [isFormUsage, setFormUsage] = useState(true);
  const [isBotConversation, setBotConversation] = useState(false);
  const [
    isChannelWiseDistributionOfSurveyRaised,
    setChannelWiseDistributionOfSurveyRaised,
  ] = useState(true);
  const [isSurveyTrendSummary, setSurveyTrendSummary] = useState(true);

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

  const computeCasesData = ({ data }) => {
    let { caseStatusTotalCounts } = data,
      aData = [],
      datavalue = [];
    caseStatusTotalCounts.forEach(({ caseStatus, count }) => {
      if (caseStatus === "Confirmed") {
        setconfirmedCount(count);
      }
      aData.push({
        name: caseStatus,
        val: count,
      });

      if (caseStatus == "Confirmed") {
        if (count != null || count != "") {
          datavalue.push({ name: caseStatus, data: count });
        }
      } else if (caseStatus == "NotConfirmed") {
        if (count != null || count != "") {
          datavalue.push({ name: caseStatus, data: count });
        }
      } else if (caseStatus == "Resolved") {
        if (count != null || count != "") {
          datavalue.push({ name: caseStatus, data: count });
        }
      }
    });
    setTotalCases(data.totalCount);
    setCasesData(orderStatus(aData));
    setcalculateValue(datavalue);
  };

  const computeSurveyData = (data) => {
    let oComData = {},
      { totalResponseCountByCommunityId, surveycount } = data,
      oSurveyData = {};
    surveycount.forEach(
      ({ channelSpecficCount, totalResponseCount, surveyName }) => {
        let nCounter = 0;
        channelSpecficCount.forEach(({ channelName, channelCount }) => {
          nCounter += channelCount;
          oComData[channelName] = (oComData[channelName] || 0) + channelCount;
        });
        oComData["MobileApp"] =
          (oComData["MobileApp"] || 0) + (totalResponseCount - nCounter);
        oSurveyData[surveyName] = totalResponseCount;
      }
    );
    if (surveycount && surveycount.length > 0) {
      setsurveyDataCounts(oComData);
      setsurveyData(oSurveyData);
    }
  };

  const computeUserInfoData = (data) => {
    let oChannel = {},
      { numberOfApplicants, channelSpecificUserCount } = data,
      nTempCounter = 0;
    (channelSpecificUserCount || []).forEach(
      ({ channelName, channelCount }) => {
        nTempCounter += channelCount;
        oChannel[channelName] = (oChannel[channelName] || 0) + channelCount;
      }
    );
    oChannel["MobileApp"] = numberOfApplicants - nTempCounter;
    setregistrationCountsByChannel(oChannel);
  };

  const computeServiceAnalysisData = (data) => {
    let { totalResponseCountByCommunityId, serviceCount } = data,
      oServiceAnalysis = {};
    serviceCount.forEach(({ caseStatusSpecificCount, channelSpecficCount }) => {
      caseStatusSpecificCount.forEach(({ caseStatus, count }) => {
        if (!oServiceAnalysis[caseStatus]) {
          oServiceAnalysis[caseStatus] = { total: 0, channels: {} };
        }
        oServiceAnalysis[caseStatus].total += count;
      });
      channelSpecficCount.forEach(
        ({ caseStatusSpecificCount, channelName }) => {
          caseStatusSpecificCount.forEach(({ caseStatus, count }) => {
            oServiceAnalysis[caseStatus].channels[channelName] =
              (oServiceAnalysis[caseStatus].channels[channelName] || 0) + count;
          });
        }
      );
    });
    for (let i in oServiceAnalysis) {
      let { total, channels } = oServiceAnalysis[i],
        nCounter = 0;
      for (let j in channels) {
        nCounter += channels[j];
      }
      oServiceAnalysis[i].channels["MobileApp"] = total - nCounter;
    }
    setserviceAnalysisData(oServiceAnalysis);
  };

  useEffect(() => {
    computeChatData(UUID);
    let oDashboardStatRequest = {
        communityId: UUID,
        languageId: 1,
      },
      oTrendRequest = {
        communityId: UUID,
        languageId: 1,
        givenDays: trendPeriod,
      },
      oUserCountRequest = {
        communityId: UUID,
        // languageId: languageId
      },
      oServiceInfoRequest = {
        communityId: UUID,
      },
      oSurveyRequest = {
        communityId: UUID,
        languageId: languageId,
      },
     
      oDash = API.post(URL.dashboardStatUrl, oDashboardStatRequest),
      oMap = API.post(URL.mapListUrl, oUserCountRequest),
      oTrend = API.post(URL.trendGraphUrl, oTrendRequest),
      oSurveyTrnd = API.post(URL.getGraphStats, oTrendRequest),
      oCombined = API.post(URL.getOverviewContent, oSurveyRequest); 
    Promise.all([
      oDash,
      oMap,
      oTrend,
      oSurveyTrnd,
      oCombined,
    ])
      .then(
        ([
          casestats,
          mapData,
          trendData,
          surveyTrnd,
          overviewInfo
        ]) => {
          let oOverView = overviewInfo.data.data ? overviewInfo.data.data : {};
          let oServ = casestats.data.data,
            caseSetStatsForServiceList = oServ
              ? oServ.caseSetStatsForServiceList
              : [],
            aData = mapData.data.data || [],
            aMapData = [],
            aTrendData = trendData.data.data || [];
          aData.forEach((e) => {
            if (e.coordinates && e.coordinates[0] && e.coordinates[1]) {
              aMapData.push({
                ...e,
                latitude: e.coordinates[0],
                longitude: e.coordinates[1],
              });
            }
          });
         
          setServiceData(caseSetStatsForServiceList);
          setMarkerData(aMapData);
          setTrendData(aTrendData);
          if (casestats.data.data) {
            computeCasesData(casestats.data);
          }
          setTotalOnboarded(oOverView.numberOfApplicantAndGuestUsers);
          setTotalRegistered(oOverView.numberOfApplicants);
          setTotalReportedCases(oOverView.numberOfUsersWhoRaiseCase);
          settotalReportedCasesPercentage(
            (
              (oOverView.numberOfUsersWhoRaiseCase /
                oOverView.numberOfApplicantAndGuestUsers) *
              100
            ).toFixed(1)
          );
          setGuestUsers(oOverView.numberOfForumChatUsers);
          // /*  */
          setServiceApplicantData(
            oOverView.getServiceInfoForDashboardUsingCommunityIdResponse
              ? oOverView.getServiceInfoForDashboardUsingCommunityIdResponse
              : []
          );
          // /*  */
          // /** */

          setregUserCount(
            oOverView.registrationInfoAnalysis
              ? oOverView.registrationInfoAnalysis
              : []
          );
          // /*Survey info Analysis */
          if (oOverView.getSurveyCountAnanlysisResponse) {
            computeSurveyData(oOverView.getSurveyCountAnanlysisResponse);
          }
          if (oOverView) {
            computeUserInfoData(oOverView);
          }
          if (oOverView.getServiceCountAnanlysisResponse) {
            computeServiceAnalysisData(
              oOverView.getServiceCountAnanlysisResponse
            );
          }
          // /* active Tab logic */
          if (!(caseSetStatsForServiceList.length > 0)) {
            if (oOverView.getSurveyCountAnanlysisResponse) {
              setactiveTab("surveys");
            }
          }
          // /*  */
          setsurveyApplicantData(
            oOverView.responseList ? oOverView.responseList : []
          );
          setsurveyTrendData(surveyTrnd.data.data ? surveyTrnd.data.data : []);

          /*  */
          setLoading(false);
        }
      )
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
  }, [UUID]);

  useEffect(() => {
    if (regUserCount.length > 0) {
      setRegistrationInfoAnalysis();
    }
  }, [regUserCount]);

  const computeRegistrationInfoAnalysis = (answerCount) => {
    /**NOT IN USE */
    let xaxis = [],
      oColumns = [],
      nTotal = 0;

    for (const iterator in answerCount) {
      xaxis.push(iterator);
      nTotal = nTotal + answerCount[iterator];
    }

    for (const iterator in answerCount) {
      let nCount = parseInt(answerCount[iterator]),
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns.push({
        name: iterator,
        count: nCount,
        y: nCount,
        percent: nPer,
      });
    }
    return {
      xaxis,
      nTotal,
      oColumns,
    };
  };

  const computeRegUserData = (answerCount) => {
    let aData = [],
      nTotal = 0;

    for (const iterator in answerCount) {
      aData.push({ name: iterator, val: answerCount[iterator] });
      nTotal = nTotal + answerCount[iterator];
    }

    return { aData, nTotal };
  };

  const setRegistrationInfoAnalysis = () => {
    let aData = [];
    regUserCount.map(({ answerCount, name, questionName }) => {
      let oTemp = {};
      if (answerCount && Object.keys(answerCount).length > 0) {
        oTemp = computeRegUserData(answerCount);
        oTemp = Object.assign(oTemp, {
          name: questionName,
        });
        aData.push(oTemp);
      }
    });
    setaRegInfoCharts(aData);
  };

  const computeServiceSummary = () => {
    if (serviceData.length) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [];
      serviceData.forEach(({ totalCount, serviceName, serviceId }) => {
        nTotal += totalCount;
        oData[serviceName] = totalCount;
        aLables.push(t(serviceName));
      });

      for (let y in oData) {
        let nCount = parseInt(oData[y]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        oColumns.push({
          // name: aLables[y],
          name: t(y),
          count: nCount,
          y: nCount,
          percent: nPer,
        });
      }

      let oChartConf = columnConfig(
        "column",
        [{ name: t("Services"), data: oColumns }],
        aLables,
        t("% DISTRIBUTION OF CHALLENGES REPORTED")
      );
      oChartConf.plotOptions.column.dataLabels.format = "{point.count}";
      // return oChartConf;
      let finalOptions = optionsManipulation(oChartConf)
      return finalOptions;
    }
    return null;
  };

  const computeServiceApplicantCount = () => {
    if (serviceApplicantData.length) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [];
      serviceApplicantData.forEach(
        ({ numberOfUsers, serviceName, serviceId }) => {
          nTotal += numberOfUsers;
          oData[serviceName] = numberOfUsers;
          aLables.push(t(serviceName));
        }
      );

      for (let y in oData) {
        let nCount = parseInt(oData[y]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        oColumns.push({
          name: t(y),
          count: nCount,
          y: nCount,
          percent: nPer,
        });
      }

      let oChartConf = columnConfig(
        "column",
        [{ name: t("Applicants"), data: oColumns }],
        aLables,
        t("% OF PEOPLE WHO REPORTED CHALLENGES AT LEAST ONCE")
      );
      oChartConf.plotOptions.column.dataLabels.format = "{point.count}";
      // return oChartConf;
      let finalOptions = optionsManipulation(oChartConf)
      return finalOptions;
    }
    return null;
  };

  const computeSurveyApplicantCount = () => {
    if (surveyApplicantData.length) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [];
      surveyApplicantData.forEach(({ numberOfUsers, surveyName, surveyId }) => {
        nTotal += numberOfUsers;
        oData[surveyName] = numberOfUsers;
        aLables.push(surveyName);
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
        [{ name: t("Applicants"), data: oColumns }],
        aLables,
        t("% OF PEOPLE WHO REPORTED SURVEYS AT LEAST ONCE")
      );
      oChartConf.plotOptions.column.dataLabels.format = "{point.count}";
      // return oChartConf;
      let finalOptions = optionsManipulation(oChartConf)
      return finalOptions;
    }
    return null;
  };

  const applyChangePeriod = (p_val) => {
    setLoading(true);
    setTrendPeriod(p_val);
    let oTrendRequest = {
      communityId: UUID,
      languageId: 1,
      givenDays: p_val,
    };
    API.post(URL.trendGraphUrl, oTrendRequest)
      .then(({ data }) => {
        setTrendData(data.data || []);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
        console.log(e);
      });
  };

  const computeTrendChart = () => {
    let oTrend = {},
      nTotal = 0,
      aLabels = [],
      aLine = [];
    trendData.forEach((e) => {
      let sDate = e.submissionDate,
        totalCount = e.totalCount;

      oTrend[sDate] = (oTrend[sDate] || 0) + totalCount;
      nTotal += totalCount;
      if (aLabels.indexOf(sDate) === -1) {
        aLabels.push(sDate);
      }
    });

    for (let y in aLabels) {
      let nCount = parseInt(oTrend[aLabels[y]]),
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      aLine.push({
        name: aLabels[y],
        count: nCount,
        y: nCount,
        percent: nPer,
      });
    }
    let oChartConf = lineConfig(
      [{ name: t("Cases"), data: aLine }],
      aLabels,
      t("CHALLENGES TREND SUMMARY")
    );
    return oChartConf;
  };

  const applyChangePeriodSurvey = (p_val) => {
    setLoading(true);
    setsurveyTrendPeriod(p_val);
    let oTrendRequest = {
      communityId: UUID,
      languageId: 1,
      givenDays: p_val,
    };
    API.post(URL.getGraphStats, oTrendRequest)
      .then(({ data }) => {
        setsurveyTrendData(data.data || []);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
        console.log(e);
      });
  };

  const computeSurveyTrendChart = () => {
    let oTrend = {},
      nTotal = 0,
      aLabels = [],
      aLine = [];
    surveyTrendData.forEach((e) => {
      let sDate = e.submissionDate,
        totalCount = e.totalCount;

      oTrend[sDate] = (oTrend[sDate] || 0) + totalCount;
      nTotal += totalCount;
      if (aLabels.indexOf(sDate) === -1) {
        aLabels.push(sDate);
      }
    });

    for (let y in aLabels) {
      let nCount = parseInt(oTrend[aLabels[y]]),
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      aLine.push({
        name: aLabels[y],
        count: nCount,
        y: nCount,
        percent: nPer,
      });
    }
    let oChartConf = lineConfig(
      [{ name: t("Surveys"), data: aLine }],
      aLabels,
      t("SURVEY TREND SUMMARY")
    );
    return oChartConf;
  };

  const channelTrendChart = () => {
    let oTrend = {},
      nTotal = 0,
      aLabels = [],
      aLine = [];
    trendData.forEach((e) => {
      let sDate = e.submissionDate,
        totalCount = e.totalCount;

      oTrend[sDate] = (oTrend[sDate] || 0) + totalCount;
      nTotal += totalCount;
      if (aLabels.indexOf(sDate) === -1) {
        aLabels.push(sDate);
      }
    });

    for (let y in aLabels) {
      let nCount = parseInt(oTrend[aLabels[y]]),
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      aLine.push({
        name: aLabels[y],
        count: nCount,
        y: nCount,
        percent: nPer,
      });
    }
    let oChartConf = lineConfig(
      [{ name: "Cases", data: aLine }],
      aLabels,
      t("CHANNEL TREND SUMMARY")
    );

    return oChartConf;
  };

  const computeServeySummary = () => {
    if (surveyData) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [];
      for (let i in surveyData) {
        nTotal += surveyData[i];
        oData[i] = surveyData[i];
        aLables.push(i);
      }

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
        t("% DISTRIBUTION OF SURVEY REPORTED")
      );
      // return oChartConf;
      let finalOptions = optionsManipulation(oChartConf)
      return finalOptions;
    }
    return null;
  };

  const computeChannelPie = (p_data, p_text, p_height) => {
    if (p_data) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        aPie = [];
      for (let i in p_data) {
        nTotal += p_data[i];
        oData[i] = p_data[i];
        aLables.push(i);
      }
      for (let y in aLables) {
        let nCount = parseInt(oData[aLables[y]]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        aPie.push({
          name: aLables[y],
          count: nCount,
          y: nCount,
          percent: nPer,
        });
      }

      let oChartConf = pieConf(aPie, t(p_text), false, p_height);
      oChartConf.plotOptions.pie.dataLabels.format =
        "<b>{point.name}</b>: {point.count}";
      return oChartConf;
    }
    return null;
  };

  const computeChanelWiseStatus = (p_data) => {
    let oChanel = {};
    for (let i in p_data) {
      let { channels } = p_data[i];
      for (let j in channels) {
        if (!oChanel[j]) {
          oChanel[j] = {
            total: 0,
            channels: {},
          };
        }
        oChanel[j].total += channels[j];
        oChanel[j].channels[i] = channels[j];
      }
    }
    return oChanel;
  };

  const computeServiceAnalysisPie = (p_data, p_text) => {
    if (p_data) {
      p_data = computeChanelWiseStatus(p_data);
      let oData = {},
        nTotal = 0,
        aLables = [],
        aPie = [],
        aDrillDown = [];
      for (let i in p_data) {
        let oTemp = { id: i, name: i, data: [] },
          ochannel = p_data[i].channels;
        nTotal += p_data[i].total;
        oData[i] = p_data[i].total;
        aLables.push(i);
        for (let j in ochannel) {
          oTemp.data.push([j, ochannel[j]]);
        }
        aDrillDown.push(oTemp);
      }
      for (let y in aLables) {
        let nCount = parseInt(oData[aLables[y]]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        aPie.push({
          name: aLables[y],
          count: nCount,
          y: nCount,
          percent: nPer,
          drilldown: aLables[y],
        });
      }
      let oChartConf = pieConf(aPie, t(p_text), aDrillDown);
      oChartConf.plotOptions.pie.dataLabels.format =
        "<b>{point.name}</b>: {point.count}";
      return oChartConf;
    }
    return null;
  };

  const computeChatData = (UUID) => {
    let fbchatobj = {},
      datePostObj = {},
      activeUserobj = {},
      newPost = {},
      totalChatUser = 0,
      chatUserLastWeekCount = 0,
      chatUserLastMonthCount = 0,
      totalPost = 0,
      postLastWeekCount = 0,
      postLastMonthCount = 0;

    //CONSTANT.chatPrefix[UUID]
    db.ref(UUID).once("value", function (snapshot) {
      fbchatobj = Object.assign({}, snapshot.val());

      for (const fbkey in fbchatobj) {
        if (fbchatobj.hasOwnProperty(fbkey)) {
          let chatobj = fbchatobj[fbkey];
          for (const chatkey in chatobj) {
            if (chatobj.hasOwnProperty(chatkey)) {
              /**active user */
              activeUserobj[chatobj[chatkey].user_id] = moment(
                chatobj[chatkey].timestamp
              ).format("YYYY-MM-DD");
              /**active user */

              /**active chat post */
              if (
                newPost[moment(chatobj[chatkey].timestamp).format("YYYY-MM-DD")]
              ) {
                newPost[
                  moment(chatobj[chatkey].timestamp).format("YYYY-MM-DD")
                ] += 1;
              } else {
                newPost[
                  moment(chatobj[chatkey].timestamp).format("YYYY-MM-DD")
                ] = 1;
              }

              let date = moment(chatobj[chatkey].timestamp).format(
                  "YYYY-MM-DD"
                ),
                userid = chatobj[chatkey].user_id;
              if (datePostObj[date]) {
                if (datePostObj[date][userid]) {
                  datePostObj[date][userid] += 1;
                } else {
                  datePostObj[date][userid] = 1;
                }
              } else {
                datePostObj[date] = {};
                datePostObj[date][userid] = 1;
              }
            }
          }
        }
      }

      totalChatUser = Object.keys(activeUserobj).length;

      let mStartDate = moment()
        .subtract(1, "month")
        .startOf("month")
        .format("YYYY-MM-DD");
      let mEndDate = moment()
        .subtract(1, "month")
        .endOf("month")
        .format("YYYY-MM-DD");

      /**FOR WEEK */
      let wStartDate = moment()
        .subtract(1, "weeks")
        .startOf("week")
        .format("YYYY-MM-DD");
      let wEndDate = moment()
        .subtract(1, "weeks")
        .endOf("week")
        .format("YYYY-MM-DD");

      for (const userid in activeUserobj) {
        if (activeUserobj.hasOwnProperty(userid)) {
          let activeUserDate = moment(activeUserobj[userid]).format(
            "YYYY-MM-DD"
          );

          if (activeUserDate >= wStartDate && activeUserDate <= wEndDate) {
            chatUserLastWeekCount += 1;
          }
          /**FOR WEEK */

          if (activeUserDate >= mStartDate && activeUserDate <= mEndDate) {
            chatUserLastMonthCount += 1;
          }
          /** */
        }
      }

      /**CHAT POST */
      for (const date in newPost) {
        if (newPost.hasOwnProperty(date)) {
          totalPost += newPost[date];

          let postDate = moment(date).format("YYYY-MM-DD");

          /**FOR WEEK */
          if (postDate >= wStartDate && postDate <= wEndDate) {
            postLastWeekCount += newPost[date];
          }

          /**FOR MONTH */
          if (postDate >= mStartDate && postDate <= mEndDate) {
            postLastMonthCount += newPost[date];
          }
          /** */
        }
      }
      /** */

      /**Average no. of posts per active user */
      let xaxis = Object.keys(datePostObj);
      let seriesData = [];
      let noOfUser = [],
        noOfPost = [];
      for (const date in datePostObj) {
        if (datePostObj.hasOwnProperty(date)) {
          let tempnoOfPost = 0;
          noOfUser.push(Object.keys(datePostObj[date]).length);
          for (const userid in datePostObj[date]) {
            if (datePostObj[date].hasOwnProperty(userid)) {
              tempnoOfPost += datePostObj[date][userid];
            }
          }
          noOfPost.push(tempnoOfPost);
        }
      }
      seriesData = [
        {
          name: "Active users",
          data: noOfUser,
        },
        {
          name: "Number of posts",
          data: noOfPost,
        },
      ];

      let oChartConf = lineConfig(seriesData, xaxis, t("Forum Usage"));

      setAvgPostPerActiveUserChartObj(oChartConf);
    });
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 servicesdiv">
        <div className="row">
          {isTotalOnboard && (
            <div className="col-12 col-md-6 col-lg-3 pr-1">
              <Indicator value={totalOnboarded} text="Total Onboarded" />
            </div>
          )}
          {isTotalRegister && (
            <div className="col-12 col-md-6 col-lg-3 px-1">
              <Indicator value={totalRegistered} text="Total Registered" />
            </div>
          )}
          {isPeopleRegisterChallenges && (
            <div className="col-12 col-md-6 col-lg-3 pl-1">
              <Indicator
                value={totalReportedCases}
                text="People who reported Challenges"
                percentage={totalReportedCasesPercentage}
              />
            </div>
          )}
          {isResolutionStatus && (
            <div className="col-12 col-md-6 col-lg-3 px-1">
              <Indicator
                value={confirmedCount}
                percentage={
                  totalCases > 0
                    ? ((confirmedCount / totalCases) * 100).toFixed(1) * 1
                    : 0
                }
                text="RESOLUTION SATISFACTION RATE"
              />
            </div>
          )}
        </div>
        <div className="row">
          {isMap && (
            <div className="col-12 col-md-6">
              <Dashboardmap markers={markerData} />
            </div>
          )}
          {isChallengeReportedResolutionStatus && (
            <div className="col-12 col-md-6">
              <Indicatordetails
                title="Challenges Reported and Resolution Status"
                total={totalCases}
                data={casesData}
                totalText="Total Reported"
              />
            </div>
          )}
        </div>
        {/*  <div className="row">
          {Object.keys(genderCount).length > 0 && (
            <div className="col-12 col-md-6">
              <Indicatordetails
                title={genderCount.name}
                total={genderCount.nTotal}
                data={genderCount.aData}
                totalText="Total Reported"
                showTotal={false}
              />
            </div>
          )}
          {Object.keys(keyPop).length > 0 && (
            <div className="col-12 col-md-6">
              <Indicatordetails
                title={keyPop.name}
                total={keyPop.nTotal}
                data={keyPop.aData}
                totalText="Total Reported"
                showTotal={false}
              />
            </div>
          )}
        </div> */}

        <Row>
          {/* {aRegInfoCharts.map(({ name, nTotal, aData }, index) => {
            return (
              <Col sm="12" md="6" key={index}>
                <Indicatordetails
                  title={name}
                  total={nTotal}
                  data={aData}
                  totalText="Total Reported"
                  showTotal={false}
                />
              </Col>
            );
          })} */}
          {isChannelWiseDistributionOfChallengesReported &&
            registrationCountsByChannel && (
              <Col sm="12" md={aRegInfoCharts.length % 2 === 0 ? "12" : "6"}>
                <ChartComponent
                  options={computeChannelPie(
                    registrationCountsByChannel,
                    "CHANNEL WISE DISTRIBUTION OF REGISTERED USERS",
                    aRegInfoCharts.length % 2 === 0 ? 40 : 60
                  )}
                  // className="h-300 overflow-auto"
                  className={`overflow-auto ${
                    aRegInfoCharts.length % 2 === 0 ? "h-400" : "h-300"
                  }`}
                />
              </Col>
            )}
        </Row>

        {/* <Row>
          {
            registrationCountsByChannel &&
            <Col sm="12" md="6">
              <ChartComponent
                options={computeChannelPie(registrationCountsByChannel, 'CHANNEL WISE DISTRIBUTION OF REGISTERED USERS')}
                className="h-400 overflow-auto"
              />
            </Col>
          }
        </Row> */}
        <Row>
          <Col>
            <Nav tabs fill>
              {serviceData.length > 0 && surveyData && (
                <NavItem>
                  <NavLink
                    onClick={() => setactiveTab("services")}
                    className={`${activeTab === "services" ? "active" : ""}`}
                  >
                    {t("Services")}
                  </NavLink>
                </NavItem>
              )}
              {surveyData && serviceData.length > 0 && (
                <NavItem>
                  <NavLink
                    onClick={() => setactiveTab("surveys")}
                    className={`${activeTab === "surveys" ? "active" : ""}`}
                  >
                    {t("Surveys")}
                  </NavLink>
                </NavItem>
              )}
            </Nav>
            <TabContent activeTab={activeTab} className="bg-transparent">
              <TabPane tabId="services">
                <Row>
                  {isChannelWiseDistributionOfChallengesReported && (
                    <Col sm="12" md="6">
                      {computeServiceApplicantCount() &&
                      computeServiceSummary() &&
                      computeServiceSummary().xAxis.categories.length == 1 &&
                      computeServiceApplicantCount().xAxis.categories.length ==
                        1 ? (
                        <Indicator
                          value={
                            computeServiceSummary() &&
                            computeServiceSummary().xAxis.categories.length == 1
                              ? computeServiceSummary().series[0].data[0].y
                              : ""
                          }
                          text={"% DISTRIBUTION OF CHALLENGES REPORTED"}
                          percentage={
                            computeServiceSummary() &&
                            computeServiceSummary().xAxis.categories.length == 1
                              ? computeServiceSummary().series[0].data[0]
                                  .percent
                              : ""
                          }
                        />
                      ) : (
                        <ChartComponent
                          options={computeServiceSummary()}
                          className="h-300 overflow-auto"
                        />
                      )}
                    </Col>
                  )}
                  {isReportedChallengesAtLeastOnce && (
                    <Col sm="12" md="6">
                      {computeServiceApplicantCount() &&
                      computeServiceSummary() &&
                      computeServiceSummary().xAxis.categories.length == 1 &&
                      computeServiceApplicantCount().xAxis.categories.length ==
                        1 ? (
                        <Indicator
                          value={
                            computeServiceApplicantCount() &&
                            computeServiceApplicantCount().xAxis.categories
                              .length == 1
                              ? computeServiceApplicantCount().series[0].data[0]
                                  .y
                              : ""
                          }
                          text={
                            "% OF PEOPLE WHO REPORTED CHALLENGES AT LEAST ONCE"
                          }
                          percentage={
                            computeServiceApplicantCount() &&
                            computeServiceApplicantCount().xAxis.categories
                              .length == 1
                              ? computeServiceApplicantCount().series[0].data[0]
                                  .percent
                              : ""
                          }
                        />
                      ) : (
                        <ChartComponent
                          options={computeServiceApplicantCount()}
                          className="h-300 overflow-auto"
                        />
                      )}
                    </Col>
                  )}
                  {isChannelWiseDistributionOfChallengesReported && (
                    <Col sm="12" md="6">
                      {serviceAnalysisData && (
                        <DrilldownChartComponent
                          options={computeServiceAnalysisPie(
                            serviceAnalysisData,
                            "CHANNEL WISE DISTRIBUTION OF CHALLENGES REPORTED"
                          )}
                          className="h-400 overflow-auto"
                        />
                      )}
                    </Col>
                  )}

                  {isFormUsage && (
                    <Col sm="12" md="6">
                      <ChartComponent
                        options={avgPostPerActiveUserChartObj}
                        className="h-400 overflow-auto"
                      />
                    </Col>
                  )}
                </Row>
                <Row className="text-white">
                  <Col sm="12" className="text-right mb-3">
                    {trendOptions.map(({ name, value }) => {
                      return (
                        <div
                          className="form-check form-check-inline"
                          key={`rd_key_${value}`}
                        >
                          <input
                            className="form-check-input "
                            type="radio"
                            id={`rd_trend_${value}`}
                            value={value}
                            checked={trendPeriod === value}
                            onChange={() => applyChangePeriod(value)}
                          />
                          <label
                            className="form-check-label"
                            htmlFor={`rd_trend_${value}`}
                          >
                            {t(name)}
                          </label>
                        </div>
                      );
                    })}
                  </Col>
                  {isSurveyTrendSummary && (
                    <Col sm="12">
                      <ChartComponent
                        options={computeTrendChart()}
                        className="h-300 overflow-auto"
                      />
                    </Col>
                  )}
                </Row>
              </TabPane>
              <TabPane tabId="surveys">
                <Row>
                  <Col sm="12" md="6">
                    {computeServeySummary() &&
                    computeSurveyApplicantCount() &&
                    computeServeySummary().xAxis.categories.length == 1 &&
                    computeSurveyApplicantCount().xAxis.categories.length ==
                      1 ? (
                      <Indicator
                        value={
                          computeServeySummary() &&
                          computeServeySummary().xAxis.categories.length == 1
                            ? computeServeySummary().series[0].data[0].y
                            : ""
                        }
                        text={"% DISTRIBUTION OF SURVEY REPORTED"}
                        percentage={
                          computeServeySummary() &&
                          computeServeySummary().xAxis.categories.length == 1
                            ? computeServeySummary().series[0].data[0].percent
                            : ""
                        }
                      />
                    ) : (
                      <ChartComponent
                        options={computeServeySummary()}
                        className="h-300 overflow-auto"
                      />
                    )}
                    {/* surveyData &&
                       <ChartComponent
                         options={computeServeySummary()}
                         className="h-300 overflow-auto"
                       />*/}
                  </Col>
                  <Col sm="12" md="6">
                    {surveyApplicantData.length > 0 ? (
                      computeServeySummary() &&
                      computeSurveyApplicantCount() &&
                      computeSurveyApplicantCount().xAxis.categories.length ==
                        1 &&
                      computeSurveyApplicantCount().xAxis.categories.length ==
                        1 ? (
                        <Indicator
                          value={
                            computeSurveyApplicantCount() &&
                            computeSurveyApplicantCount().xAxis.categories
                              .length == 1
                              ? computeSurveyApplicantCount().series[0].data[0]
                                  .y
                              : ""
                          }
                          text={
                            "% OF PEOPLE WHO REPORTED SURVEYS AT LEAST ONCE"
                          }
                          percentage={
                            computeSurveyApplicantCount() &&
                            computeSurveyApplicantCount().xAxis.categories
                              .length == 1
                              ? computeSurveyApplicantCount().series[0].data[0]
                                  .percent
                              : ""
                          }
                        />
                      ) : (
                        <ChartComponent
                          options={computeSurveyApplicantCount()}
                          className="h-300 overflow-auto"
                        />
                      )
                    ) : (
                      ""
                    )}
                    {/* surveyApplicantData.length > 0 &&
                       <ChartComponent
                         options={computeSurveyApplicantCount()}
                         className="h-300 overflow-auto"
                       />*/}
                  </Col>
                  <Col sm="12" md="6">
                    {surveyDataCounts && (
                      <ChartComponent
                        options={computeChannelPie(
                          surveyDataCounts,
                          "CHANNEL WISE DISTRIBUTION OF SURVEY RAISED"
                        )}
                        className="h-400 overflow-auto"
                      />
                    )}
                  </Col>
                  <Col sm="12" md="6">
                    <ChartComponent
                      options={avgPostPerActiveUserChartObj}
                      className="h-400 overflow-auto"
                    />
                  </Col>
                </Row>
                <Row className="text-white">
                  <Col sm="12" className="text-right mb-3">
                    {trendOptions.map(({ name, value }) => {
                      return (
                        <div
                          className="form-check form-check-inline"
                          key={`rd_survey_key_${value}`}
                        >
                          <input
                            className="form-check-input "
                            type="radio"
                            id={`rd_survey_trend_${value}`}
                            value={value}
                            checked={surveyTrendPeriod === value}
                            onChange={() => applyChangePeriodSurvey(value)}
                          />
                          <label
                            className="form-check-label"
                            htmlFor={`rd_survey_trend_${value}`}
                          >
                            {t(name)}
                          </label>
                        </div>
                      );
                    })}
                  </Col>
                  <Col sm="12">
                    <ChartComponent
                      options={computeSurveyTrendChart()}
                      className="h-300 overflow-auto"
                    />
                  </Col>
                </Row>
              </TabPane>
            </TabContent>
          </Col>
        </Row>
        {/* <Row className="my-3">
          <Col>
            <Card>
              <Card.Body>
                <ChartComponent
                  options={avgPostPerActiveUserChartObj}
                  className="h-300 overflow-auto"
                />
              </Card.Body>
            </Card>
          </Col>
        </Row> */}
        {isBotConversation && (
          <Row className="my-3 text-white">
            <Col sm="12" className="text-right mb-3">
              {trendOptions.map(({ name, value }) => {
                return (
                  <div
                    className="form-check form-check-inline"
                    key={`rd_key_${value}`}
                  >
                    <input
                      className="form-check-input "
                      type="radio"
                      id={`rd_trend_${value}`}
                      // value={value}
                      // checked={trendPeriod === value}
                      // onChange={() => applyChangePeriod(value)}
                    />
                    <label
                      className="form-check-label"
                      htmlFor={`rd_trend_${value}`}
                    >
                      {t(name)}
                    </label>
                  </div>
                );
              })}
            </Col>
            <Col>
              <Card>
                <Card.Body>
                  <ChartComponent
                    options={chatAnalysis}
                    className="h-300 overflow-auto"
                  />
                </Card.Body>
              </Card>
            </Col>
          </Row>
        )}
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(Dashboardcomp);
