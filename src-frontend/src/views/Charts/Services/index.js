import React, { useState, useEffect } from "react";
import _ from "lodash";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import {
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
  Row,
  Col,
  Container,
  Alert,
} from "reactstrap";
import moment from "moment";
import Loader from "../../../components/loaders/loader";
import API from "../../../services";
import * as URL from "../../../services/urls";
//import ChartComponentwithtoggle from "../../../components/highcharts/ChartComponentwithtoggle";
import ProgramDashboardIndicatorChartComponent from "../../../components/highcharts/ProgramDashboardIndicatorChartComponent";
import { columnConfig } from "../../../components/highcharts/chartconfig";
import { COLORS_ARR } from "./constants";

import {
  filterData,
  filterServiceData,
  computeLocationFilters,
} from "../../../helper";
import CardPlaceholder from "../../Operational/Placeholder/CardPlaceholder";

const ServicesCharts = ({ UUID, languageId, globalFilters, roleId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [activeTab, setactiveTab] = useState("");
  const [serviceData, setserviceData] = useState([]);
  const [serviceList, setserviceList] = useState([]);
  const [currentServiceData, setCurrentServiceData] = useState([]);
  const [questionList, setQuestionList] = useState([]);
  const [serviceQuestionResponseData, setserviceQuestionResponseData] =
    useState([]);

  var _ = require("underscore");

  useEffect(() => {
    setLoading(false);
  }, [currentServiceData]);

  useEffect(() => {
    setLoading(true);
    let oConfigFilter = {
      communityId: UUID,
      languageId: languageId,
      roleId,
      isDefaultFilters: true,
    };

    if (globalFilters) {
      let {
          dateFilter,
          registrationInfoFilter,
          serviceFilters,
          nearmeFilters,
          locationFilters,
          caseStatusFilter,
        } = globalFilters,
        oTempFilters = {},
        sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");
      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + "T00:00:00",
          to: sToDate + "T23:59:59",
        };
      }
      if (registrationInfoFilter) {
        oTempFilters.registrationInfoFilter = filterData(
          registrationInfoFilter
        );
      }
      if (serviceFilters) {
        oTempFilters.serviceFilters = filterServiceData(serviceFilters);
      }
      if (nearmeFilters && nearmeFilters.length) {
        oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
      }
      if (locationFilters && locationFilters.length) {
        oTempFilters.locationFilters = computeLocationFilters(locationFilters);
      }
      if (caseStatusFilter && caseStatusFilter.length) {
        oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
      }
      oConfigFilter.globalFilters = oTempFilters;
    }

    let oServiceListRequest = { communityId: UUID, languageId: languageId };
    let oServiceAnalyticsData = API.post(
      URL.getServiceAnalyticsData,
      oConfigFilter
    );
    let oServiceList = API.post(
      URL.getServiceByCommunityId,
      oServiceListRequest
    );

    // API.post(
    //   URL.getServiceAnalyticsData,
    //   oConfigFilter).then(res => {
    //     console.log(res,"check res")
    //   })
    Promise.all([oServiceList, oServiceAnalyticsData])
      .then(([serviceList, serviceAnalyticsDataList]) => {
        const services = serviceList?.data?.data || [];
        setserviceList(services);
        setactiveTab(services[0]?.id || "");

        const analyticsData = serviceAnalyticsDataList?.data?.data || {};
        const aData = analyticsData.serviceQuestionResponseData || [];
        setserviceQuestionResponseData(analyticsData);

        const questionList = analyticsData.questionIds[1] || [];
        setQuestionList(questionList);

        const globalQuestionObject = {};
        Object.entries(analyticsData.questionIds).forEach(
          ([key, questionIds]) => {
            globalQuestionObject[key] = questionIds.reduce((acc, el) => {
              acc[el.questionId] = el;
              return acc;
            }, {});
          }
        );

        const serviceResponseWithUserid = [];
        const globalServiceData = [];

        const serviceDataMap = new Map();

        services.forEach((service, idx) => {
          if (idx !== 0) return;

          const serviceObject = {
            serviceId: service.id,
            serviceName: service.name,
            isActive: true,
            Data: [],
          };

          aData.forEach((response) => {
            if (service.id !== response.serviceId) return;

            response.serviceResponses.forEach((sRes) => {
              const questionId = parseInt(Object.keys(sRes)[0]);
              let currentQobj = null;

              Object.entries(globalQuestionObject).forEach(
                ([q_res, questions]) => {
                  if (q_res !== "1") {
                    const currentQobjHolder = questions[questionId];
                    if (currentQobjHolder?.parentQuestionId) {
                      currentQobj = questionList.find(
                        (q) =>
                          q.parentQuestionId ===
                            currentQobjHolder.parentQuestionId &&
                          q.subQuestionId === currentQobjHolder.subQuestionId
                      );
                    }
                  } else {
                    currentQobj = questions[questionId];
                  }
                }
              );

              if (currentQobj) {
                sRes[questionId].forEach((opt) => {
                  if (!currentQobj.optionMap[opt]) return;

                  const existingResponse = serviceResponseWithUserid.find(
                    (res) =>
                      res.userId === response.userId &&
                      res.serviceId === response.serviceId &&
                      res.questionId === questionId &&
                      res.option === opt
                  );

                  if (!existingResponse) {
                    let questionData = serviceObject.Data.find(
                      (q) => q.questionId === questionId
                    );

                    if (questionData) {
                      questionData.optionMap[currentQobj.optionMap[opt]]++;
                    } else {
                      const optMap = Object.keys(currentQobj.optionMap).reduce(
                        (acc, key) => {
                          acc[currentQobj.optionMap[key]] = key === opt ? 1 : 0;
                          return acc;
                        },
                        {}
                      );

                      serviceObject.Data.push({
                        questionId,
                        questionName: currentQobj.questionName,
                        isActive: true,
                        optionMap: optMap,
                      });
                    }

                    serviceResponseWithUserid.push({
                      userId: response.userId,
                      serviceId: response.serviceId,
                      option: opt,
                      questionName: currentQobj.questionName,
                      optionName: currentQobj.optionMap[opt],
                      questionId,
                    });
                  }
                });
              }
            });
          });

          serviceObject.serviceIndicatorQuestionData = serviceObject.Data;
          globalServiceData.push(serviceObject);
          setCurrentServiceData(serviceObject.Data);
        });

        const aDataCumulative = calculatCummulative(globalServiceData)
          .filter((x) => x.isActive)
          .filter(({ serviceId, serviceName }) => serviceId && serviceName);

        setserviceData(aDataCumulative);
        setLoading(false);
      })
      .catch(() => {
        setLoading(false);
      });
  }, [UUID, globalFilters]);
  const calculateChartRenderData = (activeId) => {
    let serviceResponseWithUserid = [];
    const service = serviceList.find(s => s.id === activeId);
    if (!service) return;
  
    let serviceObject = {
      serviceId: service.id,
      serviceName: service.name,
      isActive: true,
      Data: [],
    };
  
    const globalQuestionList = serviceQuestionResponseData.questionIds;
  
    serviceQuestionResponseData.serviceQuestionResponseData.forEach((response) => {
      if (service.id !== response.serviceId) return;
  
      response.serviceResponses.forEach((sRes) => {
        const questionId = parseInt(Object.keys(sRes)[0]);
        let currentQobj = null;
  
        Object.entries(globalQuestionList).forEach(([q_res, questionList]) => {
          if (q_res !== "1") {
            const currentQobjHolder = questionList.find(q => q.questionId === questionId);
            if (currentQobjHolder?.parentQuestionId) {
              currentQobj = questionList.find(q => 
                q.parentQuestionId === currentQobjHolder.parentQuestionId && 
                q.subQuestionId === currentQobjHolder.subQuestionId
              );
            }
          } else {
            currentQobj = questionList.find(q => q.questionId === questionId);
          }
        });
  
        if (currentQobj) {
          sRes[questionId].forEach((opt) => {
            if (!currentQobj.optionMap[opt]) return;
  
            const existingResponse = serviceResponseWithUserid.find(
              res => res.userId === response.userId && 
                     res.serviceId === response.serviceId && 
                     res.questionId === questionId && 
                     res.option === opt
            );
  
            if (!existingResponse) {
              let questionData = serviceObject.Data.find(q => q.questionId === questionId);
              if (questionData) {
                questionData.optionMap[currentQobj.optionMap[opt]]++;
              } else {
                const optMap = Object.keys(currentQobj.optionMap).reduce((acc, key) => {
                  acc[currentQobj.optionMap[key]] = key === opt ? 1 : 0;
                  return acc;
                }, {});
  
                serviceObject.Data.push({
                  questionId,
                  questionName: currentQobj.questionName,
                  isActive: true,
                  optionMap: optMap,
                });
              }
  
              serviceResponseWithUserid.push({
                userId: response.userId,
                serviceId: response.serviceId,
                option: opt,
                questionName: currentQobj.questionName,
                optionName: currentQobj.optionMap[opt],
                questionId,
              });
            }
          });
        }
      });
    });
  
    setCurrentServiceData(serviceObject.Data);
  };

  const computeNavLinks = () => {
    return serviceList.map(({ name, id }) => (
      <NavItem key={id}>
        <NavLink
          onClick={(e) => handleTabClick(id)}
          className={`${activeTab === id ? "active" : ""}`}
        >
          {t(name)}
        </NavLink>
      </NavItem>
    ));
  };

  const handleTabClick = (id) => {
    setLoading(true);
    setTimeout(() => {
      calculateChartRenderData(id);
      setLoading(false);
    }, 0);
    handleTabchange(id);
  };

  const CalculateDepndantData = (p_arr, p_data) => {
    p_data.forEach((e) => {
      p_arr.push({ ...e });
      let { dependentQuestionResponse } = e;
      if (
        Array.isArray(dependentQuestionResponse) &&
        dependentQuestionResponse.length > 0
      ) {
        CalculateDepndantData(p_arr, dependentQuestionResponse);
      }
    });
  };

  const calculatCummulative = (p_data) => {
    let aData = [];
    p_data.forEach((e) => {
      let aTemparray = [],
        oTemp = { ...e, data: [] },
        { serviceIndicatorQuestionData } = e;
      CalculateDepndantData(aTemparray, serviceIndicatorQuestionData);
      oTemp.Data = aTemparray;
      aData.push(oTemp);
    });

    return aData;
  };

  const handleTabchange = (p_name, p_id) => {
    setactiveTab(p_name);
  };

  const computeTabChart = (p_question) => {
    let { optionMap, questionName } = p_question,
      nTotal = 0,
      aLables = [],
      oColumns = [];
    for (let a in optionMap) {
      nTotal += optionMap[a];
      aLables.push(a);
    }

    let colorCnt = 0;
    for (let i in optionMap) {
      let nCount = optionMap[i] ? parseInt(optionMap[i]) : 0,
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns.push({
        name: i,
        count: nCount,
        y: nPer * 1,
        percent: nPer,
        color: COLORS_ARR[colorCnt],
      });
      colorCnt++;
    }

    let oQuestionName = questionName
      ? questionName.substring(0, questionName.lastIndexOf("\n1")).trim()
      : "";
    let oChartConf = columnConfig(
      "column",
      [{ name: t("Cases"), data: oColumns }],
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

    p_options.exporting = {
      enabled: false,
    };
    return p_options;
  };

  const computeTabPane = () => {
    return serviceList.map(({ name, id, Data }) => {
      return (
        <TabPane tabId={id} key={`tabpane-${id}`}>
          <Row className="serviceindsection">
            {currentServiceData.map((e) => {
              let { optionMap } = e;
              if (optionMap && Object.keys(optionMap).length > 0) {
                return (
                  <Col sm="12" md="6">
                    {/* <ChartComponentwithtoggle options={computeTabChart(chartObject, true)} lassName="h-400 overflow-auto" /> */}
                    <ProgramDashboardIndicatorChartComponent
                      options={computeTabChart(e, true)}
                      className="h-400 overflow-auto"
                    />
                  </Col>
                );
              } else {
                return <CardPlaceholder />;
              }
            })}
          </Row>
        </TabPane>
      );
    });
  };

  return (
    <Container className="serviceindpagemain" fluid>
      <Loader isLoading={loading} />
      {serviceData.length > 0 ? (
        <>
          <Nav tabs fill className="mt-3">
            {computeNavLinks()}
          </Nav>
          <div className="service-cards">
            <TabContent activeTab={activeTab} className="bg-transparent">
              {computeTabPane()}
            </TabContent>
          </div>
        </>
      ) : (
        <Alert color="warning" className="text-center my-2">
          {t("No Cases Sumbitted")}
        </Alert>
      )}
    </Container>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    roleId: communityData.roleId ? communityData.roleId : "",
    languageId: selectedLang ? selectedLang.languageId : 1,
    globalFilters: globalFilters,
  };
};

export default connect(mapStateToProps, null)(ServicesCharts);
