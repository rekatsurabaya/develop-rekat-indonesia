import React, { useEffect, useState } from "react";
import { convertToLocale, orderStatus } from "../../helper";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import ChartComponent from "../../components/highcharts/ChartComponent";
import DrilldownChartComponent from "../../components/highcharts/DrilldownChartComponent";
import Indicatordetails from "../../components/dashboard/Indicatordetails";
import {
  columnConfig,
  stackConfig,
  lineConfig,
  drilldownConfig,
} from "../../components/highcharts/chartconfig";
import { showAlert } from "../../components/core/errorhandling";

const Resolution = ({ UUID, languageId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [trendData, settrendData] = useState([]);
  const [totalCases, setTotalCases] = useState(0);
  const [casesData, setCasesData] = useState([]);
  const [serviceData, setserviceData] = useState(null);
  const [caselistArr, setcaselistArr] = useState([]);
  const [resolutionStatus, setResolutionStatus] = useState(true);
  const [challengeReportedGraphic, setChallengeReportedGraphic] =
    useState(true);
  const [challengeReportedNumeric, setChallengeReportedNumeric] =
    useState(true);

  const computeCasesStats = ({ data }) => {
    let { caseStatusTotalCounts } = data,
      aData = [];
    caseStatusTotalCounts.forEach(({ caseStatus, count }) => {
      aData.push({
        name: caseStatus,
        val: count,
      });
    });
    setTotalCases(data.totalCount);
    setCasesData(orderStatus(aData));
  };

  const computedrillDOwn = (data) => {
    let oDt = data ? data.data : data,
      caseSetStatsForServiceList = oDt ? oDt.caseSetStatsForServiceList : [],
      aSeries = [],
      aDrillDown = [];
    if (caseSetStatsForServiceList.length) {
      caseSetStatsForServiceList.forEach(
        ({ serviceName, totalCount, caseStatusDetails }) => {
          aSeries.push({
            name: serviceName,
            y: totalCount,
            drilldown: serviceName,
          });
          let oDrill = {
            name: serviceName,
            id: serviceName,
            data: [],
          };
          caseStatusDetails.forEach(({ caseStatus, count }) => {
            oDrill.data.push([caseStatus, count]);
          });
          aDrillDown.push(oDrill);
        }
      );

      let aData = [{ name: "", colorByPoint: false, data: aSeries }],
        oChartConf = drilldownConfig(
          t("CHALLENGES REPORTED AND RESOLUTION STATUS"),
          aData,
          aDrillDown
        );
      return oChartConf;
    }
    return null;
  };

  const computeDrillDownnthLvl = (p_data) => {
    let oData = {};
    p_data.forEach(({ serviceName, caseStatus, questionResponseAnalysis }) => {
      if (!oData[serviceName]) {
        oData[serviceName] = { count: 0, data: {} };
      }
      oData[serviceName].count += 1;
      if (!oData[serviceName].data[caseStatus]) {
        oData[serviceName].data[caseStatus] = { count: 0, data: {} };
      }
      oData[serviceName].data[caseStatus].count += 1;

      const recursive = (p_data, p_obj) => {
        p_data.forEach((data) => {
          let { response } = data;
          response.forEach((res) => {
            if (!p_obj[res]) {
              p_obj[res] = { count: 0 };
            }
            p_obj[res].count += 1;
          });
        });
      };
      recursive(
        questionResponseAnalysis,
        oData[serviceName].data[caseStatus].data
      );
    });
    return computeSeries(oData);
  };

  const computeDrillData = (p_data) => {
    let aDrill = [];
    for (let i in p_data) {
      aDrill.push([i, p_data[i].count]);
    }
    return aDrill;
  };
  const computeSeries = (p_data) => {
    let aSeries = [],
      aDrilldown = [],
      n_I = 0;
    for (let i in p_data) {
      let { count, data } = p_data[i];
      aSeries.push({
        name: i,
        y: count,
        drilldown: i,
      });
      /*  aDrilldown.push({
             name:i,
             id:i,
             data:[{
               name:`${i}~${j}`,y:count,drilldown:`${i}~${j}`
             }]
       }) */

      aDrilldown.push({
        name: i,
        id: i,
        data: [],
      });
      // eslint-disable-next-line no-loop-func
      const tm = (p_temp) => {
        for (let j in p_temp) {
          let { count, data } = p_temp[j];
          aDrilldown[n_I].data.push({
            name: j,
            y: count,
            drilldown: `${i}~${j}`,
          });

          aDrilldown.push({
            name: j,
            id: `${i}~${j}`,
            data: computeDrillData(data),
          });
        }
      };
      n_I = aDrilldown.length - 1;
      tm(data);
    }
    let aData = [{ name: "", colorByPoint: false, data: aSeries }],
      oChartConf = drilldownConfig(
        t("CHALLENGES REPORTED AND RESOLUTION STATUS"),
        aData,
        aDrilldown
      );
    oChartConf.plotOptions.column.dataLabels.format = "{point.y}";
    return oChartConf;
  };

  useEffect(() => {
    let oDashboardStatRequest = {
        caseHistoryFlag: false,
        communityId: UUID,
        dependentQuestionResponseFlag: true,
        languageId: languageId,
        locationDetailsFlag: false,
        networkDataFlag: false,
        parentQuestionResponseFlag: true,
        questionResponseAnalysisFlag: true,
        serviceId: 82,
        townshipDataFlag: false,
      },
      oDash = API.post(URL.mapListUrl, oDashboardStatRequest),
      oCaseList = API.post(
        URL.getServiceAnalysisByCommunityId,
        oDashboardStatRequest
      ),
      oStats = API.post(URL.dashboardStatUrl, oDashboardStatRequest),
      oPageConfigurationRequest = { communityId: UUID },
      oPageConfigurationList = API.post(
        URL.getConfiguration,
        oPageConfigurationRequest
      );

    Promise.all([oDash, oStats, oCaseList, oPageConfigurationList])
      .then(([casestats, stats, caselist, oPageConfiguration]) => {
        let caseSetStatsForServiceList = casestats && casestats.data.data;
        settrendData(caseSetStatsForServiceList);
        if (stats.data.data) {
          computeCasesStats(stats.data);
        }
        setserviceData(stats.data);
        setcaselistArr(caselist.data.data || []);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
  }, [UUID]);

  const computeTrendChart = () => {
    if (trendData && trendData.length) {
      let oTrend = {},
        statusCount = {},
        nTotal = 0,
        aLabels = [],
        aLine = [];

      let sortedTrendData = trendData.sort(function (a, b) {
        return a.createdDate.localeCompare(b.createdDate);
      });

      sortedTrendData.forEach((e) => {
        let sDate = convertToLocale(e.createdDate).format("YYYY-MM-DD"),
          nVal = 1;

        oTrend[sDate] = oTrend[sDate] ? oTrend[sDate] : nVal;
        nTotal += oTrend[sDate];

        if (aLabels.indexOf(sDate) == -1) {
          aLabels.push(sDate);
        }

        if (statusCount[e.caseStatus?.toLowerCase()]) {
          if (statusCount[e.caseStatus.toLowerCase()][sDate]) {
            statusCount[e.caseStatus.toLowerCase()][sDate] += 1;
          } else {
            statusCount[e.caseStatus.toLowerCase()][sDate] = 1;
          }
        } else {
          statusCount[e.caseStatus?.toLowerCase()] = {};
          statusCount[e.caseStatus?.toLowerCase()][sDate] = 0;
          statusCount[e.caseStatus?.toLowerCase()][sDate] = 1;
        }
      });

      let oCaseStatus = {};
      for (const status in statusCount) {
        if (statusCount.hasOwnProperty(status)) {
          for (const dates in statusCount[status]) {
            if (!oCaseStatus[status]) {
              oCaseStatus[status] = [];
            }
            oCaseStatus[status].push(statusCount[status][dates]);

            // if (aLabels.length != Object.keys(statusCount[status]).length) {
            //   for (const labelDate in aLabels) {
            //     if (aLabels[labelDate] === dates) {
            //       oCaseStatus[status].push(statusCount[status][dates]);
            //     } else {
            //       oCaseStatus[status].push(0);
            //     }
            //   }
            // } else {
            //   oCaseStatus[status].push(statusCount[status][dates]);
            // }
          }
        }
      }

      var aLinearData = [
        {
          name: t("Open Cases"),
          data: oCaseStatus.open ? oCaseStatus.open : [],
          color: "#326D72",
        },
        {
          name: t("Resolved Cases"),
          data: oCaseStatus.resolved ? oCaseStatus.resolved : [],
          color: "#90ed7d",
        },
        {
          name: t("Declined Cases"),
          data: oCaseStatus.declined ? oCaseStatus.declined : [],
          color: "#f7a35c",
        },
        {
          name: t("Validated Cases"),
          data: oCaseStatus.validated ? oCaseStatus.validated : [],
          color: "#8085e9",
        },
        {
          name: t("Confirmed Cases"),
          data: oCaseStatus.confirmed ? oCaseStatus.confirmed : [],
          color: "#f15c80",
        },
        {
          name: t("Not Confirmed Cases"),
          data: oCaseStatus.notconfirmed ? oCaseStatus.notconfirmed : [],
          color: "#e4d354",
        },
      ];

      let oChartConf = lineConfig(
        aLinearData,
        aLabels,
        t("Resolution status".toUpperCase())
      );
      return oChartConf;
    }
    return null;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 indicators-overview resolution-section">
        {/* <div className="row mt-4">
          <div className="col-12 col-md-12">
            <ChartComponent
              options={computeTrendChart()}
              className="h-300 overflow-auto"
            />
          </div>
        </div> */}
        <div className="row mt-4">
          {resolutionStatus && totalCases > 0 && (
            <div className="col-12 col-md-6">
              <ChartComponent
                options={computeTrendChart()}
                className="h-300 overflow-auto"
              />
            </div>
          )}
          {challengeReportedGraphic && (
            <div className="col-12 col-md-6">
              <Indicatordetails
                title="Challenges Reported and Resolution Status"
                total={totalCases}
                data={casesData}
                totalText="Total Reported"
              />
            </div>
          )}

          {/* {
            serviceData ? 
            <div className="col-12 col-md-6">
              <DrilldownChartComponent
                options={computedrillDOwn(serviceData)}
                className="h-300 overflow-auto"
              />
            </div>:null
          } */}
          {caselistArr.length > 0 ? (
            <div className="col-12 col-md-6">
              <DrilldownChartComponent
                options={computeDrillDownnthLvl(caselistArr)}
                className="h-300 overflow-auto"
              />
            </div>
          ) : null}
        </div>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId ? selectedLang.languageId : 1,
  };
};

export default connect(mapStateToProps, null)(Resolution);
