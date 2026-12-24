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
import ChartComponentwithtoggle from "../../../components/highcharts/ChartComponentwithtoggle";
import { columnConfig } from "../../../components/highcharts/chartconfig";
import { showAlert } from "../../../components/core/errorhandling";
import {
  filterData,
  filterSurveyData,
  filterRegWithDep,
} from "../../../helper";

const NavigationTabs = React.lazy(() =>
  import("./NavigationTabs/NavigationTabs")
);

const SurveyCharts = ({
  UUID,
  languageId,
  globalFilters,
  roleName,
  roleId,
  languageList,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [activeTab, setactiveTab] = useState("");
  const [surveyData, setsurveyData] = useState([]);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [surveyList, setSurveyList] = useState([]);
  const [currentSurveyData, setCurrentSurveyData] = useState([]);
  const [surveyQuestionResponseData, setsurveyQuestionResponseData] = useState(
    []
  );
  const [questionList, setQuestionList] = useState([]);
  useEffect(() => {
    getAllLangFilter();
  }, [UUID]);

  const getAllLangFilter = () => {
    var allLangFilter = [];
    for (let i = 0; i < languageList.length; i++) {
      let oRequest = {
        communityId: UUID,
        languageId: languageList[i].languageId,
      };
      API.post(URL.getGlobalFiltersForCommunity, oRequest).then(({ data }) => {
        allLangFilter.push(data.data);
      });
    }
    setAllLangFilter(allLangFilter);
  };
  var _ = require("underscore");

  useEffect(() => {
    setLoading(false);
  }, [currentSurveyData]);

  useEffect(() => {
    setLoading(true);
    let oConfigFilter = {
      communityId: UUID,
      languageId: languageId,
      roleId: roleId,
      isDefaultFilters: true,
      surveyStatusFlag: true,
    };
    let oRequest = {
      communityId: UUID,
      selectedLanguageId: languageId,
      limitFlag: false,
    };
    if (globalFilters) {
      let { dateFilter, registrationInfoFilter, surveyFilters } = globalFilters,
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
      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );
      if (registrationInfoFilter) {
        let formattedregisrationarr = filterRegWithDep(registrationInfoFilter);

        let regotherlang = [];
        formattedregisrationarr.forEach((regoption) => {
          let {
            toplevelparentid,
            leveloneQuestionId,
            option,
            optionIndex,
            questionId,
          } = regoption;

          otherLanguages.forEach((element) => {
            if (element !== null) {
              let { registrationQuestionsFilters } = element;

              let filteredglobalreg = (registrationQuestionsFilters || []).map(
                (e) => {
                  return e.questionList[0];
                }
              );

              let levelonequesobj = filteredglobalreg.find(
                (qtn) => qtn.questionId == toplevelparentid
              );
              if (levelonequesobj) {
                const checkdeplist = (depquesobj) => {
                  depquesobj.forEach((dep) => {
                    if (dep.subQuestionId == leveloneQuestionId) {
                      let optionsel = dep.optionMap[optionIndex];
                      regotherlang.push({
                        ...regoption,
                        option: optionsel,
                      });
                    } else if (
                      dep.dependentQuestionsList &&
                      dep.dependentQuestionsList.length
                    ) {
                      checkdeplist(dep.dependentQuestionsList);
                    }
                  });
                };

                if (
                  !levelonequesobj.subQuestionId &&
                  leveloneQuestionId == levelonequesobj.questionId
                ) {
                  let optionselp = levelonequesobj.optionMap[optionIndex];
                  regotherlang.push({
                    ...regoption,
                    option: optionselp,
                  });
                } else if (
                  questionId !== levelonequesobj.subQuestionId &&
                  levelonequesobj.dependentQuestionsList &&
                  levelonequesobj.dependentQuestionsList.length
                ) {
                  checkdeplist(levelonequesobj.dependentQuestionsList);
                }
              }
            }
          });
        });
        let alllangregcombinearr = [
          ...formattedregisrationarr,
          ...regotherlang,
        ];
        oTempFilters.registrationInfoFilter = alllangregcombinearr;
      }
      if (surveyFilters) {
        oTempFilters.surveyFilters = filterSurveyData(surveyFilters);
      }
      oConfigFilter.globalFilters = oTempFilters;
    }
    if (oConfigFilter.hasOwnProperty("globalFilters")) {
      oConfigFilter["isDefaultFilters"] = false;
    }
    let aSurveyAnalyticsData = API.post(
      URL.getSurveyAnalyticsData,
      oConfigFilter
    );
    // let aSurveyIndicatorData = API.post(URL.getSurveyIndicatorData, oConfigFilter)
    let aGetSurveyByCommunityId = API.post(URL.getSurveyByCommunityId, {
      communityId: UUID,
      languageId: languageId,
    });
    Promise.all([aGetSurveyByCommunityId])
      .then(([oGetSurveyByCommunityId]) => {
        setLoading(false);
        let surveyList = oGetSurveyByCommunityId.data.data;
        setSurveyList(surveyList);
        return;
        if (surveyList.length > 0) {
          setactiveTab(surveyList[0] ? surveyList[0].id : "");
          let agetParentChildQuestionIds = API.post(
            URL.getParentChildQuestionIds,
            {
              communityId: UUID,
              surveyId: surveyList[0].id,
              c,
            }
          ).then((res) => {
            let questionList = res.data.data.questionIds[languageId];
            let curSerObj = [];
            questionList.map((question) => {
              let oConfigFilter = {
                communityId: UUID,
                languageId: languageId,
                surveyId: surveyList[0].id,
                questionId: [question.questionId],
                individualQuestionFlag: true,
              };
              let aSurveyIndicatorData = API.post(
                URL.getSurveyAnalyticsData,
                oConfigFilter
              ).then((res) => {
                let questionOptionObject = res.data.data.questionOptionObject;
                let temp = {};
                temp["questionId"] = question.questionId;
                temp["questionName"] = question.questionName;
                temp["isActive"] = true;
                let optionMap = {};
                Object.keys(question.optionMap).map((opt) => {
                  let curidx = questionOptionObject.Options.indexOf(opt);
                  optionMap[question.optionMap[opt]] =
                    questionOptionObject.counts[curidx];
                });
                temp["optionMap"] = optionMap;
                curSerObj.push(temp);
                setCurrentSurveyData((prevVals) => [...prevVals, temp]);
              });
            });
          });
        }
      })
      .catch((e) => {
        setLoading(false);
        showAlert(e);
      });
    return;
    Promise.all([aSurveyAnalyticsData, aGetSurveyByCommunityId])
      .then(([osurveyanalyticsdata, oGetSurveyByCommunityId]) => {
        // OldFormartData
        let aData = [];

        // NewData
        let adata = osurveyanalyticsdata.data.data;

        let oldformatdata = computeNewSurveyIndicatorData(adata);

        let surveryResponse =
          osurveyanalyticsdata.data.data.surveyQuestionResponseData;
        setsurveyQuestionResponseData(osurveyanalyticsdata.data.data);
        let surveyList = oGetSurveyByCommunityId.data.data;
        setSurveyList(surveyList);
        setactiveTab(surveyList[0] ? surveyList[0].id : "");
        let questionList = osurveyanalyticsdata.data.data.questionIds[1];
        setQuestionList(questionList);
        let surveryResponseWithUserid = [];
        let globalSurveyData = [];
        surveyList.map((survery, idx) => {
          if (idx == 0) {
            let surveyObject = {
              surveyId: survery.id,
              surveyName: survery.name,
              isActive: true,
              Data: [],
            };
            surveryResponse.map((response) => {
              if (survery.id == response.surveyId) {
                let globalQuestionList =
                  osurveyanalyticsdata.data.data.questionIds;
                response.surveyResponses.map((sRes) => {
                  let currentQobj = null;
                  Object.keys(globalQuestionList).map((q_res) => {
                    if (q_res != "1") {
                      let currentQobjHolder = _.findWhere(
                        globalQuestionList[q_res],
                        { questionId: parseInt(Object.keys(sRes)[0]) }
                      );
                      if (
                        currentQobjHolder &&
                        currentQobjHolder.parentQuestionId
                      )
                        currentQobj = _.findWhere(questionList, {
                          parentQuestionId: currentQobjHolder.parentQuestionId,
                          subQuestionId: currentQobjHolder.subQuestionId,
                        });
                    } else {
                      currentQobj = _.findWhere(globalQuestionList[q_res], {
                        questionId: parseInt(Object.keys(sRes)[0]),
                      });
                    }
                    if (currentQobj) {
                      let tempObj = {};
                      tempObj = {
                        questionId: currentQobj.questionId,
                        questionName: currentQobj.questionName,
                        isActive: true,
                      };
                      Object.values(sRes)[0].map((opt) => {
                        if (currentQobj.optionMap[opt]) {
                          if (
                            !_.findWhere(surveryResponseWithUserid, {
                              userId: response.userId,
                              surveyId: response.surveyId,
                              questionId: Object.keys(sRes)[0],
                              option: opt,
                            })
                          ) {
                            if (
                              _.findWhere(surveyObject.Data, {
                                questionId: Object.keys(sRes)[0],
                              })
                            ) {
                              let index = _.findIndex(surveyObject.Data, {
                                questionId: Object.keys(sRes)[0],
                              });
                              surveyObject.Data[index].optionMap[
                                currentQobj.optionMap[opt]
                              ] =
                                surveyObject.Data[index].optionMap[
                                  currentQobj.optionMap[opt]
                                ] + 1;
                            } else {
                              let optMap = {};
                              Object.keys(currentQobj.optionMap).map(
                                (optsub) => {
                                  if (opt == optsub)
                                    optMap[currentQobj.optionMap[optsub]] = 1;
                                  else
                                    optMap[currentQobj.optionMap[optsub]] = 0;
                                }
                              );
                              surveyObject.Data.push({
                                questionId: Object.keys(sRes)[0],
                                questionName: currentQobj.questionName,
                                isActive: true,
                                optionMap: optMap,
                              });
                            }
                            surveryResponseWithUserid.push({
                              userId: response.userId,
                              surveyId: response.surveyId,
                              option: opt,
                              questionName: currentQobj.questionName,
                              optionName: currentQobj.optionMap[opt],
                              questionId: Object.keys(sRes)[0],
                            });
                          }
                        }
                      });
                    }
                  });
                });
              }
            });
            surveyObject["surveyIndicatorQuestionData"] = surveyObject.Data;
            globalSurveyData.push(surveyObject);
            setCurrentSurveyData(surveyObject.Data);
          }
        });
        aData = calculatCummulative(globalSurveyData);
        // aData = calculatCummulative(aData);
        aData = aData
          .filter((x) => x.isActive)
          .filter(({ surveyId, surveyName }) => surveyId && surveyName);
        setsurveyData(aData);
        // setactiveTab(aData[0] ? aData[0].surveyId : "");
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert(e);
      });
  }, [UUID, globalFilters]);

  const calculateChartRenderDataNew = (activeId) => {
    setCurrentSurveyData([]);
    let agetParentChildQuestionIds = API.post(URL.getParentChildQuestionIds, {
      communityId: UUID,
      surveyId: activeId,
    }).then((res) => {
      let questionList = res.data.data.questionIds[languageId];
      let curSerObj = [];
      questionList.map((question) => {
        let oConfigFilter = {
          communityId: UUID,
          languageId: languageId,
          surveyId: activeId,
          questionId: [question.questionId],
          individualQuestionFlag: true,
          surveyStatusFlag: true,
          roleId: roleId,
        };
        let aSurveyIndicatorData = API.post(
          URL.getSurveyAnalyticsData,
          oConfigFilter
        ).then((res) => {
          let questionOptionObject = res.data.data.questionOptionObject;
          let temp = {};
          temp["questionId"] = question.questionId;
          temp["questionName"] = question.questionName;
          temp["isActive"] = true;
          let optionMap = {};
          Object.keys(question.optionMap).map((opt) => {
            let curidx = questionOptionObject.Options.indexOf(opt);
            optionMap[question.optionMap[opt]] =
              questionOptionObject.counts[curidx];
          });
          temp["optionMap"] = optionMap;
          curSerObj.push(temp);
          setCurrentSurveyData((prevVals) => [...prevVals, temp]);
        });
      });
    });
  };

  const calculateChartRenderData = (activeId) => {
    let surveryResponseWithUserid = [];
    let globalSurveyData = [];
    surveyList.map((survery, idx) => {
      if (survery.id == activeId) {
        let surveyObject = {
          surveyId: survery.id,
          surveyName: survery.name,
          isActive: true,
          Data: [],
        };
        surveyQuestionResponseData.surveyQuestionResponseData.map(
          (response) => {
            if (survery.id == response.surveyId) {
              let globalQuestionList = surveyQuestionResponseData.questionIds;
              response.surveyResponses.map((sRes) => {
                let currentQobj = null;
                Object.keys(globalQuestionList).map((q_res) => {
                  if (q_res != "1") {
                    let currentQobjHolder = _.findWhere(
                      globalQuestionList[q_res],
                      { questionId: parseInt(Object.keys(sRes)[0]) }
                    );
                    if (currentQobjHolder && currentQobjHolder.parentQuestionId)
                      currentQobj = _.findWhere(questionList, {
                        parentQuestionId: currentQobjHolder.parentQuestionId,
                        subQuestionId: currentQobjHolder.subQuestionId,
                      });
                  } else {
                    currentQobj = _.findWhere(globalQuestionList[q_res], {
                      questionId: parseInt(Object.keys(sRes)[0]),
                    });
                  }
                  if (currentQobj) {
                    let tempObj = {};
                    tempObj = {
                      questionId: currentQobj.questionId,
                      questionName: currentQobj.questionName,
                      isActive: true,
                    };
                    Object.values(sRes)[0].map((opt) => {
                      if (currentQobj.optionMap[opt]) {
                        if (
                          !_.findWhere(surveryResponseWithUserid, {
                            userId: response.userId,
                            surveyId: response.surveyId,
                            questionId: Object.keys(sRes)[0],
                            option: opt,
                          })
                        ) {
                          if (
                            _.findWhere(surveyObject.Data, {
                              questionId: Object.keys(sRes)[0],
                            })
                          ) {
                            let index = _.findIndex(surveyObject.Data, {
                              questionId: Object.keys(sRes)[0],
                            });
                            surveyObject.Data[index].optionMap[
                              currentQobj.optionMap[opt]
                            ] =
                              surveyObject.Data[index].optionMap[
                                currentQobj.optionMap[opt]
                              ] + 1;
                          } else {
                            let optMap = {};
                            Object.keys(currentQobj.optionMap).map((optsub) => {
                              if (opt == optsub)
                                optMap[currentQobj.optionMap[optsub]] = 1;
                              else optMap[currentQobj.optionMap[optsub]] = 0;
                            });
                            surveyObject.Data.push({
                              questionId: Object.keys(sRes)[0],
                              questionName: currentQobj.questionName,
                              isActive: true,
                              optionMap: optMap,
                            });
                          }
                          surveryResponseWithUserid.push({
                            userId: response.userId,
                            surveyId: response.surveyId,
                            option: opt,
                            questionName: currentQobj.questionName,
                            optionName: currentQobj.optionMap[opt],
                            questionId: Object.keys(sRes)[0],
                          });
                        }
                      }
                    });
                  }
                });
              });
            }
          }
        );
        surveyObject["surveyIndicatorQuestionData"] = surveyObject.Data;
        globalSurveyData.push(surveyObject);
        setCurrentSurveyData(surveyObject.Data);
      }
    });
  };
  const computeNewSurveyIndicatorData = (response) => {
    let { questionIds, surveyQuestionResponseData } = response;

    let filtersurvey = _.groupBy(surveyQuestionResponseData, "surveyId");
    let finalarr = [];

    for (const key in filtersurvey) {
      if (Object.hasOwnProperty.call(filtersurvey, key)) {
        const surveyarr = filtersurvey[key];

        let questionobj = {};
        let surveyobj = {};

        surveyarr.forEach((survovj) => {
          let { surveyId, surveyName, surveyResponses } = survovj;

          surveyResponses.forEach((sr) => {
            // let count = 0
            for (const [key, value] of Object.entries(sr)) {
              if (!questionobj[key]) {
                questionobj[key] = {};
                questionobj[key] = { count: 0 };
              }
              questionobj[key] = {
                ...questionobj[key],
                count: questionobj[key].count++,
              };
            }
          });
          surveyobj = {
            surveyId,
            surveyName,
            questionobj: questionobj,
          };
        });
        finalarr.push(surveyobj);
      }
    }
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
        { surveyIndicatorQuestionData } = e;
      CalculateDepndantData(aTemparray, surveyIndicatorQuestionData);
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
    for (let i in optionMap) {
      let nCount = optionMap[i] ? parseInt(optionMap[i]) : 0,
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns.push({
        name: i,
        count: nCount,
        y: nPer * 1,
        percent: nPer,
      });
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

  const computeNavLinks = () => {
    // let updatedJson = data.data.surveyIndicatorDataList;
    // return updatedJson.map(({ surveyName, surveyId }) => {
    //   return (
    //     <NavItem key={surveyId}>
    //       <NavLink
    //         onClick={() => handleTabchange(surveyId)}
    //         className={`${activeTab === surveyId ? "active" : ""}`}
    //       >
    //         {t(surveyName)}
    //       </NavLink>
    //     </NavItem>
    //   );
    // });
    return surveyList.map(({ name, id }) => {
      return (
        <NavItem key={id}>
          <NavLink
            onClick={(e) => {
              // setLoading(true)
              setTimeout(() => {
                // calculateChartRenderData(id)
                calculateChartRenderDataNew(id);
              }, 1000);
              handleTabchange(id);
            }}
            className={`${activeTab === id ? "active" : ""}`}
          >
            {t(name)}
          </NavLink>
        </NavItem>
      );
    });
  };

  const computeTabPane = () => {
    return surveyList.map(({ surveyName, id, Data }) => {
      return (
        <TabPane tabId={id} key={`tabpane-${id}`}>
          <Row>
            {currentSurveyData.length > 0 ? (
              currentSurveyData.map((e, index) => {
                let { optionMap } = e;
                if (optionMap && Object.keys(optionMap).length > 0) {
                  return (
                    <Col sm="12" md="6" key={index}>
                      <ChartComponentwithtoggle
                        options={computeTabChart(e, true)}
                        className="h-400 overflow-auto"
                      />
                    </Col>
                  );
                } else {
                  return null;
                }
              })
            ) : (
              <Col sm="12" md="6" className="color-white">
                {t("No data found for applied filter")}
              </Col>
            )}
          </Row>
        </TabPane>
      );
    });
  };

  return (
    <Container>
      <Loader isLoading={loading} />
      {true ? (
        <>
          {/* <Nav tabs fill className="mt-3">
            {computeNavLinks()}
          </Nav>
          <div className="service-cards">
            <TabContent activeTab={activeTab} className="bg-transparent">
              {computeTabPane()}
            </TabContent>
          </div> */}
        </>
      ) : (
        <Alert color="warning" className="text-center my-2">
          {t("No Survey Sumbitted")}
        </Alert>
      )}
      <NavigationTabs surveyList={surveyList} />
    </Container>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
    globalFilters: globalFilters,
    roleName: communityData.roleName ? communityData.roleName : "",
    roleId: communityData.roleId ? communityData.roleId : "",
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
  };
};

export default connect(mapStateToProps, null)(SurveyCharts);
