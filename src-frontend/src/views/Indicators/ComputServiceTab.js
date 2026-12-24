import React, { useEffect, useState } from "react";
import {
  columnConfig,
  stackConfig,
} from "../../components/highcharts/chartconfig";
import { useTranslation, Trans } from "react-i18next";
import {
  Row,
  Col,
  Container,
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
} from "reactstrap";
import ChartComponentwithtoggle from "../../components/highcharts/ChartComponentwithtoggle";
import { COLORS_ARR } from "../Charts/Services/constants";

/* Handling sorting of qustions */
const sortArray = (p_obj) => {
  let { dependentQuestionsList } = p_obj;
  dependentQuestionsList.sort((a, b) => {
    return a.id - b.id;
  });
  p_obj.dependentQuestionsList = dependentQuestionsList;
  return p_obj;
};
/* Handling sorting of qustions*/
const aOptionColors = [
  "#2C9290",
  "#FFE699",
  "#F8CBAD",
  "#FFC000",
  "#5B9BD5",
  "#70AD47",
  "#264478",
];
const ComputServiceTab = ({ questionData, caselist, tabname }) => {
  const [t] = useTranslation();
  const [questionnaire, setquestionnaire] = useState(
    Array.isArray(questionData.questionnaire)
      ? sortArray(questionData.questionnaire[0])
      : []
  );
  const [answers, setanswers] = useState(null);
  const [barrierdUser, setbarrierdUser] = useState(null);
  const [distinctUser, setdistinctUser] = useState(null);
  const [activeTab, setactiveTab] = useState("");
  const [nearmeFacilities, setnearmeFacilities] = useState(null);
  useEffect(() => {
    computeServiceSummary();
  }, [caselist]);

  const getNeamrQuestionIds = (p_data, p_Types) => {
    let { type, id, dependentQuestionsList } = p_data;
    if (type === "nearme") {
      p_Types[id] = true;
    }
    if (dependentQuestionsList && dependentQuestionsList.length) {
      dependentQuestionsList.forEach((e) => {
        getNeamrQuestionIds(e, p_Types);
      });
    }
  };

  const computeNearmeTabData = (p_ques, p_data, p_types) => {
    let { questionName, dependentQuestionResponse, questionId, response } =
        p_data,
      sOption = response && Array.isArray(response) ? response[0] : "";
    if (dependentQuestionResponse && dependentQuestionResponse.length) {
      dependentQuestionResponse.forEach(({ questionId, response }) => {
        let aResponse = response && Array.isArray(response) ? response : [];
        if (p_types[questionId]) {
          if (!p_ques[questionName]) {
            p_ques[questionName] = {};
          }
          aResponse.forEach((e) => {
            p_ques[questionName][e] = p_ques[questionName][e] || {};
            p_ques[questionName][e][sOption] =
              (p_ques[questionName][e][sOption] || 0) + 1;
          });
        }
      });
    }
  };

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

  const computeServiceSummary = () => {
    let { dependentQuestionsList } = questionnaire,
      aDep = dependentQuestionsList[0] || {},
      sActive = aDep.question ? aDep.question : "";
    setactiveTab(sActive);
    let oNearmeTypes = {};
    getNeamrQuestionIds(questionnaire, oNearmeTypes);
    if (Array.isArray(caselist) && caselist.length > 0) {
      let oVals = {};
      let dUser = {},
        distinctOptions = {},
        oNearmeQs = {};
      caselist.forEach(({ questionResponseAnalysis, userId, serviceName }) => {
        const recursive = (p_data) => {
          p_data.forEach((data) => {
            let { questionName, response, dependentQuestionResponse } = data;
            if (!oVals[questionName]) {
              oVals[questionName] = {};
            }

            if (!dUser[questionName]) {
              dUser[questionName] = {};
            }

            if (!distinctOptions[questionName]) {
              distinctOptions[questionName] = {};
            }

            response.forEach((e) => {
              oVals[questionName][e] = (oVals[questionName][e] || 0) + 1;

              if (!dUser[questionName][e]) {
                dUser[questionName][e] = {};
              }

              dUser[questionName][e][userId] =
                (dUser[questionName][e][userId] || 0) + 1;

              if (!distinctOptions[questionName][e]) {
                distinctOptions[questionName][e] = [];
              }
              if (distinctOptions[questionName][e].indexOf(userId) === -1) {
                distinctOptions[questionName][e].push(userId);
              }
            });

            if (
              dependentQuestionResponse &&
              dependentQuestionResponse.length > 0
            ) {
              let bFlag = false;
              dependentQuestionResponse.forEach(({ questionId }) => {
                if (oNearmeTypes[questionId]) {
                  bFlag = true;
                }
              });
              if (bFlag) {
                computeNearmeTabData(oNearmeQs, data, oNearmeTypes);
              }
              recursive(dependentQuestionResponse);
            }
          });
        };
        recursive(questionResponseAnalysis);
      });
      setanswers(oVals);
      setbarrierdUser(dUser);
      setnearmeFacilities(oNearmeQs);
      setdistinctUser(distinctOptions);
    } else {
      setanswers(null);
      setbarrierdUser(null);
      setdistinctUser(null);
    }
  };

  const computeTabBarrierDistinctUser = (p_question, barrierdUser) => {
    let { optionMap, question } = p_question,
      nTotal = 0,
      aLables = [],
      oColumns = [],
      oAns =
        barrierdUser && barrierdUser[question] ? barrierdUser[question] : {};

    for (let a in oAns) {
      nTotal += Object.keys(oAns[a]).length;
    }
    let colorCnt = 0;
    for (let i in optionMap) {
      aLables.push(t(optionMap[i]));

      let sOption = optionMap[i],
        nCount = oAns[sOption] ? Object.keys(oAns[sOption]).length : 0,
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;

      oColumns.push({
        name: t(optionMap[i]),
        count: nCount,
        y: nPer * 1,
        percent: nPer,
        color: COLORS_ARR[colorCnt],
      });
      colorCnt++;
    }

    let oChartConf = columnConfig(
      "column",
      [{ name: t("Cases"), data: oColumns }],
      aLables,
      // t('% PEOPLE WHO REPORTED BARRIERS ATLEAST ONCE')
      t(
        `% DISTRIBUTION OF PEOPLE WHO REPORTED ${tabname.toUpperCase()} AT LEAST ONCE`
      )
    );
    // return oChartConf;
    let finalOptions = optionsManipulation(oChartConf);
    return finalOptions;
  };

  const computeTabChart = (p_question, p_tab) => {
    let { optionMap, question, title } = p_question,
      sTitle = (title || question).toUpperCase(),
      nTotal = 0,
      aLables = [],
      oColumns = [],
      oAns = answers && answers[question] ? answers[question] : {};
    sTitle = p_tab ? sTitle : `% DISTRIBUTION OF ${tabname.toUpperCase()}`;
    for (let a in oAns) {
      nTotal += oAns[a];
    }
    let colorCnt = 0;
    for (let i in optionMap) {
      aLables.push(t(optionMap[i]));
      let sOption = optionMap[i],
        nCount = oAns[sOption] ? parseInt(oAns[sOption]) : 0,
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns.push({
        name: t(optionMap[i]),
        count: nCount,
        y: nPer * 1,
        percent: nPer,
        color: COLORS_ARR[colorCnt],
      });
      colorCnt++;
    }

    let oChartConf = columnConfig(
      "column",
      [{ name: t("Cases"), data: oColumns }],
      aLables,
      t(sTitle)
    );
    // return oChartConf;
    let finalOptions = optionsManipulation(oChartConf);
    return finalOptions;
  };

  const computeDistinctUserChart = (p_question) => {
    let { optionMap, question, title } = p_question,
      nTotal = 0,
      aLables = [],
      oColumns = [],
      oAns =
        distinctUser && distinctUser[question] ? distinctUser[question] : {};

    for (let a in oAns) {
      nTotal += oAns[a].length;
    }
    let colorCnt = 0;
    for (let i in optionMap) {
      aLables.push(t(optionMap[i]));
      let sOption = optionMap[i],
        nCount = oAns[sOption] ? parseInt(oAns[sOption].length) : 0,
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns.push({
        name: t(optionMap[i]),
        count: nCount,
        y: nPer * 1,
        percent: nPer,
        color: COLORS_ARR[colorCnt],
      });
      colorCnt++;
    }

    let oChartConf = columnConfig(
      "column",
      [{ name: t("Cases"), data: oColumns }],
      aLables,
      t(
        `% OF PEOPLE WHO REPORTED ${(
          title || question
        ).toUpperCase()} AT LEAST ONCE`
      )
    );
    // return oChartConf;
    let finalOptions = optionsManipulation(oChartConf);
    return finalOptions;
  };

  const handleTabchange = (p_name) => {
    setactiveTab(p_name);
  };

  const computeNearmeList = (p_ques) => {
    let oAns = nearmeFacilities[p_ques] ? nearmeFacilities[p_ques] : {},
      xCategories = Object.keys(oAns),
      yCategories = {};
    for (let i in oAns) {
      for (let j in oAns[i]) {
        yCategories[j] = true;
      }
    }

    let aCats = Object.keys(yCategories),
      aSeries = aCats.map((e) => {
        return { name: e, data: [] };
      });
    xCategories.forEach((e, index) => {
      let oTemp = oAns[e] || {};
      aCats.forEach((e, i) => {
        aSeries[i].data[index] = oTemp[e] || 0;
      });
    });
    let oChartConf = stackConfig(
      "column",
      aSeries,
      xCategories,
      t(`Neame Facility`),
      ""
    );
    oChartConf.legend = {
      enabled: false,
    };
    oChartConf.colors = aOptionColors;
    return oChartConf;
  };

  const computeNavLinks = ({ dependentQuestionsList }) => {
    return dependentQuestionsList.map(({ question, id, title }) => {
      let sTitle = title || question;
      return (
        <NavItem key={id}>
          <NavLink
            onClick={() => handleTabchange(question, id)}
            className={`border-0 ${activeTab === question ? "active" : ""}`}
          >
            <Trans>{sTitle}</Trans>
          </NavLink>
        </NavItem>
      );
    });
  };

  const computeTabPane = ({ dependentQuestionsList }) => {
    return dependentQuestionsList.map((e) => {
      let { question, id, dependentQuestionsList } = e;
      return (
        <TabPane tabId={question} key={`tabpane-${id}`}>
          <Row>
            <Col sm="12" md="6">
              {activeTab === question ? (
                <ChartComponentwithtoggle
                  options={computeTabChart(e, true)}
                  tooltip={t(
                    question == "Barriers to TB Services"
                      ? "Number & percentage of  cases  which reported  non availability of TB care & support services as a reason for Barrier to TB Services"
                      : question == "I cannot access TB services"
                      ? "Number & percentage of  cases  which reported  difficulty in accessing  TB care & support services as a reason for Barrier to TB Services"
                      : question ==
                        "The TB services at my health center are not acceptable"
                      ? "Number & percentage of  cases  which reported  non-acceptability of the  TB care & support services as a reason for Barrier to TB Services"
                      : question == "The quality of my TB services is not good"
                      ? "Number & percentage of  cases  which reported  poor quality  of  TB care & support services as a reason for Barrier to TB Services"
                      : question ==
                        "I was discriminated against by because I have TB or because I am a member of a key population."
                      ? "Distribution of number & percentage of cases which had reported  'Discrimination' as a reason for 'Human Rights Violations'"
                      : question ==
                        "My privacy or confidentiality has been violated"
                      ? "Distribution of number & percentage of cases which had  reported 'Privacy & Confidentiality' as a reason for 'Human Rights Violations'"
                      : question == "TB services are not available"
                      ? "Number & percentage of  cases  which reported  non availability of TB care & support services as a reason for Barrier to TB Services"
                      : question
                  )}
                />
              ) : null}
            </Col>
            <Col sm="12" md="6">
              {activeTab === question ? (
                <ChartComponentwithtoggle
                  options={computeDistinctUserChart(e)}
                  tooltip={t(
                    question == "Barriers to TB Services"
                      ? "Number & percentage of unique users who reported non-availability of TB care & support services as a reason for Barrier to TB Services"
                      : question == "I cannot access TB services"
                      ? "Number & percentage of unique users who  reported  difficulty in accessing  TB care & support services as a reason for Barrier to TB Services"
                      : question ==
                        "The TB services at my health center are not acceptable"
                      ? "Number & percentage of unique users who  reported  non-acceptability of the  TB care & support services as a reason for Barrier to TB Services"
                      : question ==
                        "The TB services at my health center are not acceptable"
                      ? "Number & percentage of  unique users who reported  poor quality  of  TB care & support services as a reason for Barrier to TB Services"
                      : question ==
                        "I was discriminated against by because I have TB or because I am a member of a key population."
                      ? "Distribution of number & percentage of unique users  who  had reported  'Discrimination' as a reason for 'Human Rights Violations'"
                      : question ==
                        "My privacy or confidentiality has been violated"
                      ? "Distribution of number &  percentage of unique users  who  had reported  'Privacy & Confidentiality' as a reason for 'Human Rights Violations'"
                      : question == "TB services are not available"
                      ? "Number & percentage of unique users who reported non-availability of TB care & support services as a reason for Barrier to TB Services"
                      : question
                  )}
                />
              ) : null}
            </Col>
            {/* Facility Mapping hidden in 'Reported Challenges'16092022 */}
            {/* <Col sm="12" md="6">
              {activeTab === question &&
              nearmeFacilities &&
              nearmeFacilities[question] ? (
                <ChartComponentwithtoggle
                  options={computeNearmeList(question)}
                  tooltip={t(
                    question == "Barriers to TB Services"
                      ? "Number & percentage of unique users who reported non-availability of TB care & support services as a reason for Barrier to TB Services"
                      : question == "I cannot access TB services"
                      ? "Number & percentage of unique users who  reported  difficulty in accessing  TB care & support services as a reason for Barrier to TB Services"
                      : question ==
                        "The TB services at my health center are not acceptable"
                      ? "Number & percentage of unique users who  reported  non-acceptability of the  TB care & support services as a reason for Barrier to TB Services"
                      : question ==
                        "The TB services at my health center are not acceptable"
                      ? "Number & percentage of  unique users who reported  poor quality  of  TB care & support services as a reason for Barrier to TB Services"
                      : question ==
                        "I was discriminated against by because I have TB or because I am a member of a key population."
                      ? "Distribution of number & percentage of unique users  who  had reported  'Discrimination' as a reason for 'Human Rights Violations'"
                      : question ==
                        "My privacy or confidentiality has been violated"
                      ? "Distribution of number &  percentage of unique users  who  had reported  'Privacy & Confidentiality' as a reason for 'Human Rights Violations'"
                      : question == "TB services are not available"
                      ? "Number & percentage of unique users who reported non-availability of TB care & support services as a reason for Barrier to TB Services"
                      : question
                  )}
                  isStacked={true}
                />
              ) : null}
            </Col> */}

            {dependentQuestionsList &&
              dependentQuestionsList.length > 0 &&
              dependentQuestionsList.map((e) => {
                let { question, dependentQuestionsList, type } = e;

                return dependentQuestionsList && type !== "nearme" ? (
                  <ComputServiceTab
                    questionData={{
                      questionnaire: [e],
                    }}
                    caselist={caselist}
                    tabname={question}
                  />
                ) : null;
              })}
          </Row>
        </TabPane>
      );
    });
  };

  return (
    <Container className="indicators-overview">
      <Row>
        <Col>
          {answers ? (
            <ChartComponentwithtoggle
              options={computeTabChart(questionnaire)}
              tooltip={t(
                tabname == "Report Issues"
                  ? "Number & percentage of cases which were reported under Barrier to TB Services"
                  : tabname == "Barriers to TB Support Services"
                  ? "Distribution of number & percentage of Cases which were reported under 'TB Support Services'"
                  : tabname == "Human Rights Violations"
                  ? "Distribution of number & percentage of cases which were reported under Human Rights Violations"
                  : tabname == "TB Stigma"
                  ? "Distribution of number & percentage of cases which had  raised an issue under 'TB Stigma'"
                  : tabname == "Barriers to TB Services"
                  ? "Number & percentage of cases  which were reported  under Barrier to TB Services"
                  : tabname
              )}
            />
          ) : (
            <h4 className="text-white"> {t("No data available")}</h4>
          )}
        </Col>
        <Col>
          {barrierdUser ? (
            <ChartComponentwithtoggle
              options={computeTabBarrierDistinctUser(
                questionnaire,
                barrierdUser
              )}
              tooltip={t(
                tabname == "Report Issues"
                  ? "Number &  percentage of unique users who reported issues under Barriers to TB Services"
                  : tabname == "Barriers to TB Support Services"
                  ? "Distribution of number & percentage of unique users who  reported issues under 'TB Support Services'"
                  : tabname == "Human Rights Violations"
                  ? "Distribution of number & percentage of unique users who  reported issues under Human Rights Violations"
                  : tabname == "TB Stigma"
                  ? "Distribution of number & percentage of unique users  who  had  raised an issue under 'TB Stigma'"
                  : tabname == "Barriers to TB Services"
                  ? "Number &  percentage of unique users who reported  issues   under Barriers to TB Services"
                  : tabname
              )}
            />
          ) : (
            <h4 className="text-white"> {t("No data available")}</h4>
          )}
        </Col>
      </Row>
      <Row>
        {answers ? (
          <Col>
            <Nav tabs fill>
              {computeNavLinks(questionnaire)}
            </Nav>
            <TabContent activeTab={activeTab}>
              {computeTabPane(questionnaire)}
            </TabContent>
          </Col>
        ) : null}
      </Row>
    </Container>
  );
};

export default ComputServiceTab;
