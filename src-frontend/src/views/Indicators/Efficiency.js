import React, { useEffect, useState } from "react";
import { convertToLocale } from "../../helper";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import ChartComponent from "../../components/highcharts/ChartComponent";
import {
  columnConfig,
  lineConfig,
} from "../../components/highcharts/chartconfig";
import { showAlert } from "../../components/core/errorhandling";

const Efficiency = ({ UUID }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [trendData, settrendData] = useState([]);
  const [totalCases, setTotalCases] = useState(0);
  const [casesData, setCasesData] = useState([]);

  const computeCasesStats = ({ data }) => {
    let aData = [
      { name: "Open", val: data.openCount },
      { name: "Resolved", val: data.resolvedCount },
      { name: "Declined", val: data.declinedCount },
      { name: "Validated", val: data.validatedCount },
      { name: "Confirmed", val: data.confirmedCount },
      { name: "Not Confirmed", val: data.nonconfirmedCount },
    ];
    setTotalCases(data.totalCount);
    setCasesData(aData);
  };

  useEffect(() => {
    let oDashboardStatRequest = {
        communityId: UUID,
        languageId: 1,
      },
      oDash = API.post(URL.mapListUrl, oDashboardStatRequest);
    // oStats = API.post(URL.dashboardStatUrl, oDashboardStatRequest);

    Promise.all([oDash /* , oStats */])
      .then(([casestats /* , stats */]) => {
        let caseSetStatsForServiceList = casestats && casestats.data.data;
        let aData = (caseSetStatsForServiceList || []).filter(
          ({ caseStatus }) => caseStatus?.toLowerCase() === "resolved"
        );
        settrendData(aData);
        /* if(stats.data.data){
          computeCasesStats(stats.data);
        } */
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
        showAlert();
      });
  }, [UUID]);

  const computeCasesData = () => {
    if (trendData && trendData.length == 0) {
      return null;
    }

    let hr24 = convertToLocale()
      .subtract(1, "days")
      .startOf("day")
      .format("YYYY-MM-DD");
    let hr72 = convertToLocale()
      .subtract(3, "days")
      .startOf("day")
      .format("YYYY-MM-DD");
    let week = convertToLocale()
      .subtract(7, "days")
      .startOf("day")
      .format("YYYY-MM-DD");

    let caseregobj = {
      "Within 24 hours": 0,
      "Within 72 hours": 0,
      "Within a week": 0,
      "More than a week": 0,
    };
    let caseregByDate = {
      open: {},
      resolved: {},
      declined: {},
    };

    trendData.forEach((caseobj) => {
      let applicantRegDate = convertToLocale(caseobj.updatedDate).format(
        "YYYY-MM-DD"
      );
      if (applicantRegDate > hr24) {
        caseregobj["Within 24 hours"] += 1;
      } else if (applicantRegDate > hr72) {
        caseregobj["Within 72 hours"] += 1;
      } else if (applicantRegDate > week) {
        caseregobj["Within a week"] += 1;
      } else if (applicantRegDate < week) {
        caseregobj["More than a week"] += 1;
      }

      if (!caseregByDate[caseobj.caseStatus.toLowerCase()]) {
        caseregByDate[caseobj.caseStatus.toLowerCase()] = {};
      }

      if (caseregByDate[caseobj.caseStatus.toLowerCase()][applicantRegDate]) {
        caseregByDate[caseobj.caseStatus.toLowerCase()][applicantRegDate] += 1;
      } else {
        caseregByDate[caseobj.caseStatus.toLowerCase()][applicantRegDate] = 1;
      }
    });

    let xaxis = [],
      countObj = [];
    for (const key in caseregobj) {
      xaxis.push(t(key));
      countObj.push({
        name: key,
        count: caseregobj[key],
      });
    }

    let chartobj = {
      xaxis,
      count: countObj,
      chartName: "Response efficiency".toUpperCase(),
    };

    return setChartObject(chartobj);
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
    let finalOptions = optionsManipulation(oChartConf);
    return finalOptions;
  }

  const optionsManipulation = (p_options) => {
    p_options.tooltip = {
      formatter: function () {
        // console.log("this.series", this)
        return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
      },
      shared: true,
    };
    return p_options;
  };

  const computeTrendChart = () => {
    let caseregobj = {};
    let hr24 = convertToLocale()
      .subtract(1, "days")
      .startOf("day")
      .format("YYYY-MM-DD");
    let hr72 = convertToLocale()
      .subtract(3, "days")
      .startOf("day")
      .format("YYYY-MM-DD");
    let week = convertToLocale()
      .subtract(7, "days")
      .startOf("day")
      .format("YYYY-MM-DD");
    trendData.forEach((caseobj) => {
      let oMoment = convertToLocale(caseobj.updatedDate),
        nMonth = oMoment.month();

      let applicantRegDate = convertToLocale(caseobj.updatedDate).format(
        "YYYY-MM-DD"
      );
      if (!caseregobj[nMonth]) {
        caseregobj[nMonth] = {};
      }
      if (applicantRegDate > hr24) {
        caseregobj[nMonth]["Within 24 hours"] =
          (caseregobj[nMonth]["Within 24 hours"] || 0) + 1;
      } else if (applicantRegDate > hr72) {
        caseregobj[nMonth]["Within 72 hours"] =
          (caseregobj[nMonth]["Within 72 hours"] || 0) + 1;
      } else if (applicantRegDate > week) {
        caseregobj[nMonth]["Within a week"] =
          (caseregobj[nMonth]["Within a week"] || 0) + 1;
      } else if (applicantRegDate < week) {
        caseregobj[nMonth]["More than a week"] =
          (caseregobj[nMonth]["More than a week"] || 0) + 1;
      }
    });
    let aSeries = [],
      aColors = [
        "#326D72",
        "#90ed7d",
        "#f7a35c",
        "#8085e9",
        "#f15c80",
        "#e4d354",
        "#2b908f",
        "#f45b5b",
        "#91e8e1",
      ],
      aCats = [
        "Within 24 hours",
        "Within 72 hours",
        "Within a week",
        "More than a week",
      ];
    aCats.forEach((k) => {
      let oTemp = {
        name: k,
        data: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
        color: aColors[aSeries.length],
      };
      for (let i in caseregobj) {
        oTemp.data[i * 1] = caseregobj[i][k] || 0;
      }
      aSeries.push(oTemp);
    });

    let oChartConf = lineConfig(
      aSeries,
      [
        "Jan",
        "Feb",
        "Mar",
        "Apr",
        "May",
        "Jun",
        "Jul",
        "Aug",
        "Sep",
        "Oct",
        "Nov",
        "Dec",
      ],
      t("RESOLUTION EFFICIENCY")
    );
    return oChartConf;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4 indicators-overview response-efficiencySection">
        <div className="row mt-4 text-center">
          <div className="col-10 mx-auto">
            {trendData.length > 0 ? (
              <ChartComponent options={computeCasesData()} />
            ) : (
              <div className="alert alert-warning text-center" role="alert">
                {t("No cases raised!")}
              </div>
            )}
          </div>
          <div className="col-10 mx-auto">
            {trendData.length > 0 && (
              <ChartComponent options={computeTrendChart()} />
            )}
          </div>
        </div>
      </div>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return { UUID: communityData.communityId ? communityData.communityId : null };
};

export default connect(mapStateToProps, null)(Efficiency);
