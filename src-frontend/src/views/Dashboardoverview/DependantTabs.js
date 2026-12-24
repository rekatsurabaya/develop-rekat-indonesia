import React, { useEffect, useState } from "react";
import {
  columnConfig,
  stackConfig,
  drilldownConfig,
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
import { optionLabels } from "../../data/config";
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
const aLabelColors = [
  "#F8CBAD",
  "#FFE699",
  "#2C9290",
  "#FFC000",
  "#5B9BD5",
  "#70AD47",
  "#264478",
];
const aOptionColors = [
  "#2C9290",
  "#FFE699",
  "#F8CBAD",
  "#FFC000",
  "#5B9BD5",
  "#70AD47",
  "#264478",
];
/*  */
const DependantTabs = ({
  questionData,
  caselist,
  tabname,
  distinctUser,
  nearmeFacilities,
  barrierdUser,
  answers,
}) => {
  const [t] = useTranslation();
  const [questionnaire, setquestionnaire] = useState(
    Array.isArray(questionData.questionnaire)
      ? sortArray(questionData.questionnaire[0])
      : []
  );
  const [activeTab, setactiveTab] = useState("");
  useEffect(() => {
    let { dependentQuestionsList } = questionnaire,
      aDep = dependentQuestionsList[0] || {},
      sActive = aDep.question ? aDep.question : "";
    setactiveTab(sActive);
  }, []);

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

  const drillFormula = (totalIndic,drillIndic) => {
    // console.log("get vals",totalIndic,drillIndic);
    let totalKeys = Object.keys(totalIndic);
    // console.log("get vals",totalKeys)
    if(totalKeys && totalKeys.length > 0) {
      totalKeys.forEach((val) => {
        let total = totalIndic[val];
        let calc = 100/total

        let serviceArr = drillIndic[val] ? drillIndic[val] : [];
        serviceArr.forEach((arrVal) => {
          arrVal[1] = Math.round(arrVal[1] * calc);
        })
      })
    }
    
  }

  const computeTabChart = (p_question, p_tab) => {
    let { optionMap, question, title, optionLabelMap } = p_question,
      sTitle = (title || question).toUpperCase(),
      nTotal = 0,
      aLables = [],
      oColumns = [],
      oAns =
        distinctUser && distinctUser[question] ? distinctUser[question] : {},
      oMapping = {},
      oDrillDown = {},
      aDrillDown = [];
    sTitle = p_tab ? sTitle : `% DISTRIBUTION OF ${tabname.toUpperCase()}`;
    if (!optionLabelMap || (Object.keys(optionLabelMap).length == 0)) {
      optionLabelMap = optionMap;
    }
    for (let i in optionLabelMap) {
      let sType = optionLabelMap[i] ? optionLabelMap[i] : optionMap[i],
        sOption = optionMap[i],
        nCount =
          oAns[sOption] && Array.isArray(oAns[sOption])
            ? oAns[sOption].length
            : 0;
        

      if (sType) {
        if (!oDrillDown[sType]) {
          oDrillDown[sType] = [];
        }
        oDrillDown[sType].push([sOption, nCount]);
        oMapping[sType] = (oMapping[sType] || 0) + nCount;
        nTotal += nCount;
      }
    }
    /* optionLabels.forEach(({ value }) => {
      let i = value;
      if (oMapping[i]) {
        aLables.push(t(i));
        let nCount = oMapping[i],
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        oColumns.push({
          name: t(i),
          count: nCount,
          drilldown: i,
          y: nPer * 1,
          percent: nPer,
        });
        aDrillDown.push({
          name: i,
          id: i,
          data: oDrillDown[i],
          color: aLabelColors[aDrillDown.length],
        });
      }
    }); */
    let tempObj = {}
    let drilltempObj = {}
    // drillFormula(oMapping, oDrillDown) 

    for (let i in oMapping) {
      if (oMapping[i]) {
        aLables.push(t(i));
        let nCount = oMapping[i],
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        oColumns.push({
          name: t(i),
          count: nCount,
          drilldown: i,
          y: nPer * 1,
          percent: nPer,
        });
        aDrillDown.push({
          name: i,
          id: i,
          data: oDrillDown[i],
          color: aLabelColors[aDrillDown.length],
        });
        tempObj[t(i)]= nCount;
        drilltempObj[t(i)] = oDrillDown[i]
      }
    }

    /* for (let i in oMapping) {
      aLables.push(t(i));
      let nCount = oMapping[i],
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns.push({
        name: t(i),
        count: nCount,
        drilldown: i,
        y: nPer * 1,
        percent: nPer,
      });
      aDrillDown.push({
        name: i,
        id: i,
        data: oDrillDown[i],
        color: aLabelColors[aDrillDown.length],
      });
    } */
    /* let oChartConf = columnConfig(
      "column",
      [{ name: t("Cases"), data: oColumns }],
      aLables,
      t(sTitle)
    ); */

    oColumns.sort((a, b) => a.name.localeCompare(b.name));
    let oChartConf = drilldownConfig(
      t(sTitle),
      [{ name: t("Services"), data: oColumns }],
      aDrillDown,
      40
    );
    oChartConf['dataHolder'] = tempObj
    oChartConf['drilltempObj']= drilltempObj
    // return oChartConf;

    let finalOptions = optionsManipulation(oChartConf)
    return finalOptions;
  };

  const computeTabChartbyOptionMap = (p_question, p_tab) => {
    let { optionMap, question, title } = p_question,
      sTitle = (title || question).toUpperCase(),
      nTotal = 0,
      aLables = [],
      oColumns = [],
      oAns =
        distinctUser && distinctUser[question] ? distinctUser[question] : {},
      oMapping = {};
    sTitle = p_tab ? sTitle : `% DISTRIBUTION OF ${tabname.toUpperCase()}`;
    for (let i in optionMap) {
      let sType = optionMap[i],
        sOption = optionMap[i],
        nCount =
          oAns[sOption] && Array.isArray(oAns[sOption])
            ? oAns[sOption].length
            : 0;
      if (sType) {
        oMapping[sType] = (oMapping[sType] || 0) + nCount;
        nTotal += nCount;
      }
    }

    for (let i in oMapping) {
      aLables.push(t(i));
      let nCount = oMapping[i],
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns.push({
        name: t(i),
        count: nCount,
        y: nPer * 1,
        percent: nPer,
      });
    }
    let oChartConf = columnConfig(
      "column",
      [{ name: t("Cases"), data: oColumns }],
      aLables,
      t(sTitle),
      "",
      40
    );
    let finalOptions = optionsManipulation(oChartConf)
    return finalOptions;
  };

  const computeTabChartbyFacilityMap = (p_question, p_tab) => {
    let { optionMap, question, title } = p_question,
      sTitle = (title || question).toUpperCase(),
      nTotal = 0,
      aLables = [],
      oColumns = [],
      oAns =
        distinctUser && distinctUser[question] ? distinctUser[question] : {},
      oMapping = {};
    sTitle = p_tab ? sTitle : `% DISTRIBUTION OF ${tabname.toUpperCase()}`;
    for (let i in oAns) {
      let sType = i,
        nCount = oAns[i] && Array.isArray(oAns[i]) ? oAns[i].length : 0;
      if (sType) {
        oMapping[sType] = (oMapping[sType] || 0) + nCount;
        nTotal += nCount;
      }
    }

    for (let i in oMapping) {
      aLables.push(t(i));
      let nCount = oMapping[i],
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns.push({
        name: t(i),
        count: nCount,
        y: nPer * 1,
        percent: nPer,
      });
    }
    let oChartConf = columnConfig(
      "column",
      [{ name: t("Cases"), data: oColumns }],
      aLables,
      t(sTitle),
      "",
      40
    );
    // optionsManipulation(oChartConf)
    let finalOptions = optionsManipulation(oChartConf)
    return finalOptions;

    // return oChartConf;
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
    /* oChartConf.legend = {
      enabled: true,
    }; */
    oChartConf.xAxis.labels = {
      allowOverlap: false,
      overflow: "justify",
      rotation: 0,
    };
    oChartConf.colors = aOptionColors;
    return oChartConf;
  };

  const computeNavLinks = ({ dependentQuestionsList }) => {
    return dependentQuestionsList.map(({ question, id, title, type }) => {
      let sTitle = title || question;
      return type !== "nearme" ? (
        <NavItem key={id}>
          <NavLink
            onClick={() => handleTabchange(question, id)}
            className={`border-0 ${activeTab === question ? "active" : ""}`}
          >
            <Trans>{t(sTitle)}</Trans>
          </NavLink>
        </NavItem>
      ) : null;
    });
  };

  const computeTabBarrierDistinctUserForopLabels = (
    p_question,
    barrierdUser
  ) => {
    let { dependentQuestionsList, optionLabelMap, optionMap, question } =
        p_question,
      xCategories = [],
      oSubQuestions = {},
      yCategories = {};
    let oAns =
      barrierdUser && barrierdUser[question] ? barrierdUser[question] : {};
    if (!optionLabelMap || (Object.keys(optionLabelMap).length == 0)) {
      optionLabelMap = optionMap;
    }
    for (let i in optionLabelMap) {
      let oName = oAns[optionMap[i]] || {},
        nName = Object.keys(oName).length,
        sType = optionLabelMap[i]
          ? optionLabelMap[i]
          : nName > 0
          ? optionMap[i]
          : "";
      xCategories.push(optionMap[i]);
      if (!oSubQuestions[optionMap[i]]) {
        oSubQuestions[optionMap[i]] = {};
      }
      if (sType) {
        oSubQuestions[optionMap[i]][sType] =
          (oSubQuestions[optionMap[i]][sType] || 0) + nName;
        yCategories[sType] = true;
      }
    }
    let aCats = [];
    /* optionLabels.forEach(({ value }) => {
      if (yCategories[value]) {
        aCats.push(value);
      }
    }); */
    for (let k in yCategories) {
      aCats.push(k);
    }
    let aSeries = aCats.map((e) => {
      return { name: e, data: [] };
    });
    xCategories.forEach((e, index) => {
      let oTemp = oSubQuestions[e] || {};
      aCats.forEach((e, i) => {
        aSeries[i].data[index] = oTemp[e] || 0;
      });
    });

    let oChartConf = stackConfig(
      "column",
      aSeries,
      xCategories,
      t(`${tabname.toUpperCase()}`),
      ""
    );

    oChartConf.colors = aLabelColors;
    return oChartConf;
  };

  const computeTabBarrierDistinctUser = (p_question, barrierdUser) => {
    let { dependentQuestionsList } = p_question,
      xCategories = [],
      oSubQuestions = {},
      yCategories = {};
    (dependentQuestionsList || []).forEach((e) => {
      let { question, optionMap, optionLabelMap } = e,
        oAns =
          barrierdUser && barrierdUser[question] ? barrierdUser[question] : {};
      xCategories.push(question);
      oSubQuestions[question] = {};
      if (!optionLabelMap || (Object.keys(optionLabelMap).length == 0)) {
        optionLabelMap = optionMap;
      }
      for (let i in optionLabelMap) {
        let oName = oAns[optionMap[i]] || {},
          nName = Object.keys(oName).length,
          sType = optionLabelMap[i]
            ? optionLabelMap[i]
            : nName > 0
            ? optionMap[i]
            : "";
        if (sType) {
          oSubQuestions[question][sType] =
            (oSubQuestions[question][sType] || 0) + nName;
          yCategories[sType] = true;
        }
      }
    });
    let aCats = [];
    /* optionLabels.forEach(({ value }) => {
      if (yCategories[value]) {
        aCats.push(value);
      }
    }); */
    for (let k in yCategories) {
      aCats.push(k);
    }
    let aSeries = aCats.map((e) => {
      return { name: e, data: [] };
    });
    xCategories.forEach((e, index) => {
      let oTemp = oSubQuestions[e] || {};
      aCats.forEach((e, i) => {
        aSeries[i].data[index] = oTemp[e] || 0;
      });
    });

    aSeries.sort((a, b) => a.name.localeCompare(b.name));
    let oChartConf = stackConfig(
      "column",
      aSeries,
      xCategories.map((e) => t(e)),
      t(`${tabname.toUpperCase()}`),
      ""
    );
    oChartConf.colors = aLabelColors;
    return oChartConf;
  };

  const computeTabBarrierDistinctUserByLabelOp = (p_question, barrierdUser) => {
    let xCategories = {},
      oSubQuestions = {},
      yCategories = [];
    let { question, optionMap, optionLabelMap } = p_question,
      oAns =
        barrierdUser && barrierdUser[question] ? barrierdUser[question] : {};

    // console.log('computeTabBarrierDistinctUserByLabel>>', question, optionMap, optionLabelMap, p_question)
     
        
    if (!optionLabelMap || (Object.keys(optionLabelMap).length == 0)) {
      optionLabelMap = optionMap;
    }
    for (let i in optionLabelMap) {
      let oName = oAns[optionMap[i]] || {},
        nName = Object.keys(oName).length,
        sType = optionLabelMap[i]
          ? optionLabelMap[i]
          : nName > 0
          ? optionMap[i]
          : "";
      yCategories.push(optionMap[i]);
      if (sType) {
        xCategories[sType] = true;
        if (!oSubQuestions[sType]) {
          oSubQuestions[sType] = {};
        }
        oSubQuestions[sType][optionMap[i]] =
          (oSubQuestions[sType][optionMap[i]] || 0) + nName;
      }
    }

    let aCats = [];
    /* optionLabels.forEach(({ value }) => {
      if (xCategories[value]) {
        aCats.push(value);
      }
    }); */
    for (let k in xCategories) {
      aCats.push(k);
    }
    let aSeries = yCategories.map((e) => {
      return { name: e, data: [] };
    });
    aCats.forEach((e, index) => {
      let oTemp = oSubQuestions[e] || {};
      yCategories.forEach((e, i) => {
        aSeries[i].data[index] = oTemp[e] || 0;
      });
    });

    let oChartConf = stackConfig(
      "column",
      aSeries,
      aCats,
      t(`${tabname.toUpperCase()}`),
      ""
    );

    oChartConf.colors = aOptionColors;
    // console.log('computeTabBarrierDistinctUserByLabel>>22', oChartConf)
    return oChartConf;
  };

  const computeTabBarrierDistinctUserByLabel = (p_question, barrierdUser) => {
    let { dependentQuestionsList } = p_question,
      xCategories = {},
      oSubQuestions = {},
      yCategories = [];
    (dependentQuestionsList || []).forEach((e) => {
      let { question, optionMap, optionLabelMap } = e,
        oAns =
          barrierdUser && barrierdUser[question] ? barrierdUser[question] : {};
      yCategories.push(question);
      if (!optionLabelMap || (Object.keys(optionLabelMap).length == 0)) {
        optionLabelMap = optionMap;
      }
      for (let i in optionLabelMap) {
        let oName = oAns[optionMap[i]] || {},
          nName = Object.keys(oName).length,
          sType = optionLabelMap[i]
            ? optionLabelMap[i]
            : nName > 0
            ? optionMap[i]
            : "";
        if (sType) {
          xCategories[sType] = true;
          if (!oSubQuestions[sType]) {
            oSubQuestions[sType] = {};
          }
          oSubQuestions[sType][question] =
            (oSubQuestions[sType][question] || 0) + nName;
        }
      }
    });
    // let aCats = Object.keys(xCategories),
    let aCats = [];
    /* optionLabels.forEach(({ value }) => {
      if (xCategories[value]) {
        aCats.push(value);
      }
    }); */
    for (let k in xCategories) {
      aCats.push(k);
    }
    let aSeries = yCategories.map((e) => {
      return { name: e, data: [] };
    });
    aCats.forEach((e, index) => {
      let oTemp = oSubQuestions[e] || {};
      yCategories.forEach((e, i) => {
        aSeries[i].data[index] = oTemp[e] || 0;
      });
    });

    let oChartConf = stackConfig(
      "column",
      aSeries,
      aCats.sort(),
      t(`${tabname.toUpperCase()}`),
      ""
    );

    oChartConf.colors = aOptionColors;
    return oChartConf;
  };

  const computeTabChartStigma = (p_question, p_tab) => {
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
        color: aOptionColors[oColumns.length],
      });
    }
    let oChartConf = columnConfig(
      "column",
      [{ name: t("Cases"), data: oColumns }],
      aLables,
      t(sTitle)
    );
    // optionsManipulation(oChartConf)
    let finalOptions = optionsManipulation(oChartConf)
    return finalOptions;

    // return oChartConf;
  };

  const computeTabPane = ({ dependentQuestionsList }) => {
    return dependentQuestionsList.map((e) => {
      let { question, id, dependentQuestionsList } = e;
      return (
        <TabPane tabId={question} key={`tabpane-${id}`}>
          <Row>
            <Col sm="12">
              {activeTab === question ? (
                <ChartComponentwithtoggle
                  options={
                    e.optionLabelMap
                      ? computeTabChart(e, true)
                      : computeTabChartbyOptionMap(e, true)
                  }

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
            {dependentQuestionsList &&
              dependentQuestionsList.length > 0 &&
              dependentQuestionsList.map((e) => {
                let { question, dependentQuestionsList, type } = e;
                return type !== "nearme" ? (
                  <Col sm="12">
                    <ChartComponentwithtoggle
                      options={
                        type === "facility"
                          ? computeTabChartbyFacilityMap(e, true)
                          : e.optionLabelMap
                          ? computeTabChart(e, true)
                          : computeTabChartbyOptionMap(e, true)
                      }
                      tooltip={t(
                        question == "Barriers to TB Services"
                          ? "Number & percentage of  cases  which reported  non availability of TB care & support services as a reason for Barrier to TB Services"
                          : question == "I cannot access TB services"
                          ? "Number & percentage of  cases  which reported  difficulty in accessing  TB care & support services as a reason for Barrier to TB Services"
                          : question ==
                            "The TB services at my health center are not acceptable"
                          ? "Number & percentage of  cases  which reported  non-acceptability of the  TB care & support services as a reason for Barrier to TB Services"
                          : question ==
                            "The quality of my TB services is not good"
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
                  </Col>
                ) : null;
              })}
            {/* <Col sm="12">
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
          </Row>
        </TabPane>
      );
    });
  };

  return (
    <Container className="indicators-overview">
      <Row className="my-3">
        <Col sm="12" md="6">
          {barrierdUser ? (
            <ChartComponentwithtoggle
              options={
                questionnaire.optionLabelMap ||
                (Array.isArray(questionnaire.dependentQuestionsList) &&
                  questionnaire.dependentQuestionsList.length === 0)
                  ? computeTabBarrierDistinctUserForopLabels(
                      questionnaire,
                      barrierdUser
                    )
                  : computeTabBarrierDistinctUser(questionnaire, barrierdUser)
              }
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
              isStacked={true}
            />
          ) : (
            <h4 className="text-white"> {t("No data available")}</h4>
          )}
        </Col>
        <Col sm="12" md="6">
          {barrierdUser ? (
            <ChartComponentwithtoggle
              options={
                questionnaire.optionLabelMap ||
                (Array.isArray(questionnaire.dependentQuestionsList) &&
                  questionnaire.dependentQuestionsList.length === 0)
                  ? computeTabBarrierDistinctUserByLabelOp(
                      questionnaire,
                      barrierdUser
                    )
                  : computeTabBarrierDistinctUserByLabel(
                      questionnaire,
                      barrierdUser
                    )
              }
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
              isStacked={true}
            />
          ) : (
            <h4 className="text-white"> {t("No data available")}</h4>
          )}
        </Col>
        {questionData.serviceId === 196 && (
          <Col sm="12" md="6">
            {answers ? (
              <ChartComponentwithtoggle
                options={computeTabChartStigma(questionnaire)}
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
        )}
      </Row>
      <Row>
        {distinctUser ? (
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

export default DependantTabs;
