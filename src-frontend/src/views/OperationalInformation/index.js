import React, { useState, useEffect, useRef } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Container, Row, Col } from "react-bootstrap";
import {
  columnConfig,
  columnConfigPer,
  drilldownConfig,
} from "../../components/highcharts/chartconfig";
import ChartComponent from "../../components/highcharts/ChartComponent";
import DrilldownChartComponentwithRegistration from "../../components/highcharts/DrilldownChartComponentwithRegistration";
import Indicator from "../../components/dashboard/Indicator";
import { final_config } from "../../services/firebase";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import { computesectionMins } from "../../helper/computesectionMins";
const OperationalInformation = ({ UUID, languageId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const hChartSection = useRef();
  const hChartsubSection = useRef();
  const DBURL = `${final_config.databaseURL}/${UUID}/user_usage.json`;
  const [firebaseData, setfirebaseData] = useState(null);
  const [hitsData, sethitsData] = useState(null);
  const [submodulehitsData, setsubmodulehitsData] = useState(null);

  const [totalOnboarded, setTotalOnboarded] = useState(0);
  const [totalRegistered, setTotalRegistered] = useState(0);
  const [totalReportedCases, setTotalReportedCases] = useState(0);
  const [totalReportedCasesPercentage, settotalReportedCasesPercentage] =
    useState(0);
  const [activeMembers, setactiveMembers] = useState(0);
  const [hitsdrildownData, sethitsdrildownData] = useState(null);
  const [hitsDataInMins, sethitsDataInMins] = useState([]);
  useEffect(() => {
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      userRegistrationQuestions: [
        {
          332: "2",
        },
      ],
    },
      oOverviewRequest = API.post(URL.getOverviewContent, oRequest); /* ,
      oFireBaseData = API.get(DBURL); */
    Promise.all([oOverviewRequest /* , oFireBaseData */])
      .then(([overviewInfo /* , firebasedata */]) => {
        console.clear();
        console.log(overviewInfo /* , firebasedata */);
        let oOverView = overviewInfo.data.data ? overviewInfo.data.data : {};
        // let CasesInfoByUserRegistrationData = ogetCasesInfoByUserRegistrationData.data.data.caseServiceDetailsList ? ogetCasesInfoByUserRegistrationData.data.data.caseServiceDetailsList : {};
        /* counts */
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
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
      });
  }, [UUID, languageId, DBURL]);

  useEffect(() => {
    let oFireBaseData = API.get(DBURL, { isFirebase: true });
    Promise.all([oFireBaseData])
      .then(([firebasedata]) => {
        /*  */
        let oData = firebasedata.data ? firebasedata.data : null,
          nUsersCount = oData ? Object.keys(oData).length : 0;
        setfirebaseData(oData);
        let aMins = computesectionMins(oData);
        setactiveMembers(nUsersCount);
        let aTempMins = [];
        aMins.forEach((e) => {
          let { subModule, parentModule } = e;
          if (subModule && parentModule.toLowerCase() === "information") {
            aTempMins.push(e);
          }
        });
        sethitsDataInMins(aTempMins);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
      });
  }, [UUID, languageId, DBURL]);
  useEffect(() => {
    if (firebaseData) {
      console.log(firebaseData);
      let oData = {},
        oSubModule = {},
        oModuleDrildownData = {};
      for (let i in firebaseData) {
        for (let j in firebaseData[i]) {
          let sModule = firebaseData[i][j].module,
            sSubModule = firebaseData[i][j].submodule;
          oData[sModule] = (oData[sModule] || 0) + 1;

          if (sSubModule && sModule) {
            if (!oModuleDrildownData[sModule]) {
              oModuleDrildownData[sModule] = {};
            }
            oModuleDrildownData[sModule][sSubModule] =
              (oModuleDrildownData[sModule][sSubModule] || 0) + 1;
            oSubModule[sSubModule] = (oSubModule[sSubModule] || 0) + 1;
          }
        }
      }
      let oTemp = {};
      for (let i in oModuleDrildownData) {
        oTemp[i] = oData[i];
      }
      sethitsData(oTemp);
      sethitsdrildownData(oModuleDrildownData);
      console.log(oModuleDrildownData);
    }
  }, [firebaseData]);

  const calculateNumberOfHits = (tempchartname) => {
    if (hitsData) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [],
        aDrillDown = [],
        oDrillDrilDown = {};
      for (let i in hitsData) {
        nTotal += hitsData[i];
        oData[i] = hitsData[i];
        oDrillDrilDown[i] = [];
        if (hitsdrildownData[i]) {
          for (let k in hitsdrildownData[i]) {
            oDrillDrilDown[i].push([k, hitsdrildownData[i][k]]);
          }
        }
        aLables.push(i);
      }

      for (let y in aLables) {
        let nCount = parseInt(oData[aLables[y]]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        oColumns.push({
          name: aLables[y],
          count: nCount,
          y: nPer * 1,
          percent: nPer,
          drilldown: aLables[y],
          color: "#326D72",
          dataLabels: {
            color: "#ffffff",
            textOutline: "none",
          },
        });
        aDrillDown.push({
          name: aLables[y],
          id: aLables[y],
          data: oDrillDrilDown[aLables[y]],
        });
      }
      let oChartConf = drilldownConfig(
        t(tempchartname),
        [{ name: t("Services"), data: oColumns }],
        aDrillDown
      );
      return oChartConf;
    }
    return null;
  };

  const toggleSurveyChart = (p_isPercent, p_ref) => {
    console.log(p_ref);
    let aData = p_ref.current.chart.series[0].options.data;
    if (p_isPercent) {
      aData = aData.map((e) => {
        return { ...e, y: e.percent * 1 };
      });
      p_ref.current.chart.update({
        plotOptions: {
          column: {
            dataLabels: {
              formatter: function () {
                return Math.round(this.y) + "%";
              },
            },
          },
        },
      });
      p_ref.current.chart.series[0].setData(aData);
    } else {
      aData = aData.map((e) => {
        return { ...e, y: e.count * 1 };
      });
      p_ref.current.chart.update({
        plotOptions: {
          column: {
            dataLabels: {
              format: "{point.y}",
            },
          },
        },
      });
      p_ref.current.chart.series[0].setData(aData);
    }
  };

  const toggleServiceChart = (p_isPercent) => {
    console.log(hChartSection.current.chart.series[0]);
    let aData = hChartSection.current.chart.series[0].options.data,
      sName = hChartSection.current.chart.series[0].options.name;
    if (sName !== "Services") {
      return;
    }
    if (p_isPercent) {
      aData = aData.map((e) => {
        return { ...e, y: e.percent * 1 };
      });
      hChartSection.current.chart.series[0].setData(aData);
      hChartSection.current.chart.update({
        plotOptions: {
          column: {
            dataLabels: {
              format: "{point.y:.0f} %",
            },
          },
        },
      });
    } else {
      aData = aData.map((e) => {
        return { ...e, y: e.count * 1 };
      });
      hChartSection.current.chart.update({
        plotOptions: {
          column: {
            dataLabels: {
              format: "{point.y}",
            },
          },
        },
      });
      hChartSection.current.chart.series[0].setData(aData);
    }
  };

  const calculateModuleHitsInMins = (tempchartname) => {
    if (hitsDataInMins.length > 0) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [];
      hitsDataInMins.forEach(({ module, timeInSeconds, subModule }) => {
        let nMins = Math.round(timeInSeconds / 60);
        if (nMins) {
          nTotal += nMins;
          oData[module] = nMins;
          aLables.push(module);
        }
      });
      for (let y in aLables) {
        let nCount = parseInt(oData[aLables[y]]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(1) : 0;
        oColumns.push({
          name: aLables[y],
          count: nCount,
          y: nPer * 1,
          percent: nPer,
        });
      }

      let oChartConf = columnConfigPer(
        "column",
        [{ name: t("Sections"), data: oColumns }],
        aLables,
        t(tempchartname)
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

  return (
    <>
      <Loader isLoading={loading} />
      <Container className="my-3">
        <Row>
          <Col sm="12" md="3">
            <Indicator value={totalOnboarded} text="Total Onboarded" />
          </Col>
          <Col sm="12" md="3">
            <Indicator value={totalRegistered} text="Total Registered" />
          </Col>
          <Col sm="12" md="3">
            <Indicator
              value={totalReportedCases}
              text="PEOPLE REPORTED BARRIERS"
            // percentage={totalReportedCasesPercentage}
            />
          </Col>
          <Col sm="12" md="3">
            <Indicator value={activeMembers} text="Active Members" />
          </Col>
        </Row>
        <Row>
          <Col sm="12" md="6">
            <DrilldownChartComponentwithRegistration
              options={calculateNumberOfHits("INFORMATION BY SECTION (HITS)")}
              className="h-400 overflow-hidden"
              refrs={hChartSection}
              showBtns={true}
              hideDropdown={true}
              toggleChartValues={toggleServiceChart}
              parentCallback={() => console.log("callback")}
              tooltip={t("Distribution of Number & percentage of hits for each section under the module 'Get Information'")}
            />
          </Col>
          <Col sm="12" md="6">
            <ChartComponent
              options={calculateModuleHitsInMins(
                "INFORMATION BY SECTION (duration in mins)"
              )}
              className="h-400 overflow-hidden"
              refrs={hChartsubSection}
              showBtns={true}
              hideDropdown={true}
              toggleChartValues={toggleSurveyChart}
              tooltip={t("Distribution of Number of minutes spent by the users  in  each section under the module 'Get Information'")}
            />
          </Col>
        </Row>
      </Container>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(OperationalInformation);
