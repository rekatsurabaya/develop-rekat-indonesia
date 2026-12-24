import React, { useState, useEffect } from "react";
import {
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
  Row,
  Col,
  Container,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  Button,
  Alert,
} from "reactstrap";
import { connect } from "react-redux";
import moment from "moment";
/* import Reportingdashboard from './Reportingdashboard';
import Privacy from './Privacy'; */
import Loader from "../../components/loaders/loader";
import ComputServiceTab from "./ComputServiceTab";
import API from "../../services";
import * as URL from "../../services/urls";
import FilterDropdown from "../Inbox/FilterDropdown";

import { useTranslation } from "react-i18next";
import { showAlert } from "../../components/core/errorhandling";
import {
  filterData,
  filterServiceData,
  computeLocationFilters,
  filterRegWithDep
} from "./../../helper";

import {
  drilldownConfig,
} from "../../components/highcharts/chartconfig";
import ChartComponentwithtoggle from "../../components/highcharts/ChartComponentwithtoggle";

var _ = require("underscore");

const CLMIndicators = ({ UUID, languageId, componentId, globalFilters, roleName ,roleId,languageList,}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [activeTab, setactiveTab] = useState("");

  const [listOfServices, setListOfServices] = useState([]);
  const [caselist, setCaseList] = useState([]);

  const [questionBank, setquestionBank] = useState(null);

  const [questionBankGlobal, setquestionBankGlobal] = useState({});

  const [combineChartObj, setCombineChartObj] = useState({});
  const aLabelColors = [
    "#F8CBAD",
    "#FFE699",
    "#2C9290",
    "#FFC000",
    "#5B9BD5",
    "#70AD47",
    "#264478",
  ];
  const [allLangFilter, setAllLangFilter] = useState([]);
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
  useEffect(() => {
    setLoading(true);
    let oServiceListRequest = { communityId: UUID, languageId: 1 },
      oCaseListRequest = { communityId: UUID, languageId: 1 },
      oServiceList = API.post(URL.getServiceByCommunityId, oServiceListRequest);
      let oServiceAnalyticsData = { communityId: UUID ,languageId: 1,roleId: roleId,isDefaultFilters: true};
    // if (globalFilters) {
    //   let {
    //     dateFilter,
    //     registrationInfoFilter,
    //     serviceFilters,
    //     nearmeFilters,
    //     locationFilters,
    //     caseStatusFilter,
    //   } = globalFilters,
    //     oTempFilters = {};
    //   if (dateFilter) {
    //     let sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
    //       .add(1, "days")
    //       .format("YYYY-MM-DD");
    //     oTempFilters.dateFilter = {
    //       from: dateFilter.from,
    //       to: sToDate,
    //     };
    //   }
    //   if (registrationInfoFilter) {
    //     oTempFilters.registrationInfoFilter = filterData(
    //       registrationInfoFilter
    //     );
    //   }
    //   if (serviceFilters) {
    //     oTempFilters.serviceFilters = filterServiceData(serviceFilters);
    //   }
    //   if (nearmeFilters && nearmeFilters.length) {
    //     oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
    //   }
    //   if (locationFilters && locationFilters.length) {
    //     oTempFilters.locationFilters = computeLocationFilters(locationFilters);
    //   }
    //   if (caseStatusFilter && caseStatusFilter.length) {
    //     oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
    //   }
    //   oCaseListRequest.globalFilters = oTempFilters;
    //   oServiceAnalyticsData.globalFilters = oTempFilters;
    // }

    if (globalFilters) {
      let {
          dateFilter,
          registrationInfoFilter,
          serviceFilters,
          nearmeFilters,
          locationFilters,
          caseStatusFilter,
        } = globalFilters,
        oTempFilters = {};
      if (dateFilter) {
        let sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");
        oTempFilters.dateFilter = {
          from: dateFilter.from + 'T00:00:00',
          to: sToDate+ 'T23:59:59',
        };
      }

      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );

      if (registrationInfoFilter) {
        
        let formattedregisrationarr = filterRegWithDep(
          registrationInfoFilter
        );

        let regotherlang = []
        formattedregisrationarr.forEach(regoption => {
          let { 
            toplevelparentid, 
            leveloneQuestionId,
            option,
            optionIndex,
            questionId,
          } = regoption;

          otherLanguages.forEach(element => {
            if (element !== null) {
            let { registrationQuestionsFilters } = element

            let filteredglobalreg = (registrationQuestionsFilters || []).map((e) => {
              return e.questionList[0];
            })


            let levelonequesobj = filteredglobalreg.find(qtn => qtn.questionId == toplevelparentid)
            if(levelonequesobj) {
              const checkdeplist = (depquesobj) => {
                depquesobj.forEach(dep => {
                  if(dep.subQuestionId == leveloneQuestionId) {
                    let optionsel = dep.optionMap[optionIndex]
                    regotherlang.push({
                      ...regoption,
                      option: optionsel
                    })
                  } else if(dep.dependentQuestionsList && dep.dependentQuestionsList.length) {
                    checkdeplist(dep.dependentQuestionsList)    
                  }
                })
              }

              if(!levelonequesobj.subQuestionId &&
                leveloneQuestionId == levelonequesobj.questionId
              ) {
                let optionselp = levelonequesobj.optionMap[optionIndex]
                regotherlang.push({
                  ...regoption,
                  option: optionselp
                })
              } else if(questionId !== levelonequesobj.subQuestionId && 
                levelonequesobj.dependentQuestionsList &&
                levelonequesobj.dependentQuestionsList.length 
                ) {
                checkdeplist(levelonequesobj.dependentQuestionsList)
              }
            }
          }
          });
        
        });


        let alllangregcombinearr = [...formattedregisrationarr, ...regotherlang]
        oTempFilters.registrationInfoFilter = alllangregcombinearr;

        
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
      oCaseListRequest.globalFilters = oTempFilters;
      oServiceAnalyticsData.globalFilters = oTempFilters;
    }

    if (oCaseListRequest.hasOwnProperty("globalFilters")) {
      oCaseListRequest["isDefaultFilters"] = false;
    }
    if (oServiceAnalyticsData.hasOwnProperty("globalFilters")) {
      oServiceAnalyticsData["isDefaultFilters"] = false;
    }
    // let oCaseList = API.post(
    //   URL.getServiceAnalysisByCommunityIdWithGlobalFilters,
    //   oCaseListRequest
    //  );

    let dstbService = [
      'Clinical assessment DSTB',
      'TB drugs DSTB',
      'Household contact screening DSTB',
      'Testing and investigations at the laboratory',
      'Transmission prevention DSTB',
      'Patient education/ counseling support  DSTB',
      'Behaviors and opportunities DSTB']

    Promise.all([oServiceList])
      .then(([resservicelist]) => {
        let oServ = resservicelist.data.data,
          // aCaselist = Array.isArray(caselist.data.data)
          //   ? caselist.data.data
          //   : [],
          aServ = Array.isArray(oServ) ? oServ : [];
        let serviceList = [];
        if (roleName === "DS-TB") {
          aServ.forEach(element => {
            if (dstbService.indexOf(element.name) !== -1) {
              serviceList.push(element);
            }
          });

          let sActive = serviceList[0] ? serviceList[0].name : "";
          let nId = serviceList[0] ? serviceList[0].id : "";
          setListOfServices(serviceList);
          setactiveTab(sActive);
          loadQuestions(nId);

        } else if (roleName === "MDR-TB") {
          aServ.forEach(element => {
            if (dstbService.indexOf(element.name) === -1) {
              serviceList.push(element);
            }
          });

          let sActive = serviceList[0] ? serviceList[0].name : "";
          let nId = serviceList[0] ? serviceList[0].id : "";
          setListOfServices(serviceList);
          setactiveTab(sActive);
          loadQuestions(nId);

        } else {
          let sActive = aServ[0] ? aServ[0].name : "";
          let nId = aServ[0] ? aServ[0].id : "";
          setListOfServices(aServ);
          setactiveTab(sActive);
          loadQuestions(nId);
        }
        // aCaselist = aCaselist.filter(
        //   ({ caseStatus }) => caseStatus !== "Declined"
        // );
        // /*  */
        // setCaseList(aCaselist);
      })
      .catch((err) => {
        setLoading(false);
      });
  let oServiceAnalyticsDataList = API.post(
    URL.getServiceAnalyticsData,
    oServiceAnalyticsData
  );
  Promise.all([oServiceList,oServiceAnalyticsDataList]).then(([serviceList,serviceAnalyticsDataList]) => {
    let oServ = serviceList.data.data
    let questionList = serviceAnalyticsDataList.data.data.questionIds[1],
    serviceResponse = serviceAnalyticsDataList.data.data.serviceQuestionResponseData,
    questionObject={};
    questionList.map(question => {
      questionObject[question.questionId] = question
    })
    let oColumns = [],
    oMapping = {},
    oDrillDown = {},
    aDrillDown = [],
    oAns ={},
    nTotal = 0;
    serviceResponse.map(service => {
      service.serviceResponses.map(serRes => {
        let currentQobj = questionObject[Object.keys(serRes)[0]]
        if(currentQobj){
          Object.values(serRes)[0].map(opt => {
            if(currentQobj.optionLabel){ 
              if(currentQobj.optionLabel[opt]){
                oMapping[currentQobj.optionLabel[opt].toUpperCase()] = (oMapping[currentQobj.optionLabel[opt].toUpperCase()] || 0) + 1;
                nTotal++;
                if (!oDrillDown[currentQobj.optionLabel[opt].toUpperCase()]) {
                  oDrillDown[currentQobj.optionLabel[opt].toUpperCase()] = [];
                }
                oDrillDown[currentQobj.optionLabel[opt].toUpperCase()].push(currentQobj.optionMap[opt]) 
              }
            }
          })
        }

      })
    })
    Object.keys(oDrillDown).map(key => {
     oDrillDown[key] = uniqueArry(oDrillDown[key])
    })
    
    let tempObj = {},
     aLables = [],
    drilltempObj = {}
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
          dataLabels: {
            color: "#ffffff",
            textOutline: false,
          },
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
    let oChartConf = drilldownConfig(
      t("CASCADE OF CARE"),
      [{ name: t("Services"), data: _.sortBy(oColumns,'name') }],
      aDrillDown,
      40
    );
    setCombineChartObj(oChartConf)

    // New login
    const recursive = (array,id,tempObj) => {
      var found = false;
      array.map(arr => {
        if(arr.questionId == id){
          found = true
          if(arr['dependentQuestionResponse'] == null){
            arr['dependentQuestionResponse']= []
            arr['dependentQuestionResponse'].push(tempObj)
          }else
          arr['dependentQuestionResponse'].push(tempObj)
        }
      })
      if(found)
      return array
      else if(array.dependentQuestionResponse != null)
      recursive(array.dependentQuestionResponse,id,tempObj)
      else
      return array
    }
    var questionListGlobal = {};
    oServ.map((service,idx) =>{  
      let questionResponseAnalysis = []
      serviceResponse.map(response => {
        if(service.id == response.serviceId){
          let d_arr = [];
          let d_arr2 = [];
          let temp = response;
          let globalQuestionList = serviceAnalyticsDataList.data.data.questionIds;
          response.serviceResponses.map(sRes => {
            let currentQobj = null
            
            Object.keys(globalQuestionList).map(q_res => {
              if(q_res != '1'){
                let currentQobjHolder = _.findWhere(globalQuestionList[q_res],{"questionId": parseInt(Object.keys(sRes)[0])});
                if(currentQobjHolder && currentQobjHolder.parentQuestionId)
                currentQobj = _.findWhere(questionList,{"parentQuestionId": currentQobjHolder.parentQuestionId,"subQuestionId":currentQobjHolder.subQuestionId})
                // console.log(currentQobjHolder,sRes,"Filter")
              }else{
                currentQobj = _.findWhere(globalQuestionList[q_res],{"questionId": parseInt(Object.keys(sRes)[0])})
                // currentQobj = questionObject[Object.keys(sRes)[0]]
              }
              if(currentQobj){
                let tempObj = {}
                tempObj = {
                  questionId: currentQobj.questionId,
                  questionName: currentQobj.questionName
                }
                tempObj['response'] = []
                tempObj['dependentQuestionResponse'] = null
                Object.values(sRes)[0].map(opt => {
                  if(currentQobj.optionMap[opt]){ 
                    tempObj['response'].push(currentQobj.optionMap[opt])
                  }
                })
                if(currentQobj.parentQuestionId == null){
                  d_arr2.push(tempObj)
                }else{
                  let temp = recursive(d_arr2,currentQobj.parentQuestionId,tempObj)
                }
                d_arr.push(tempObj)
              }
            })
        })
        temp['questionResponseAnalysis'] = d_arr2
        questionResponseAnalysis.push(temp)
        }
      })
      questionListGlobal[service.id] = questionResponseAnalysis
    })
    setquestionBankGlobal(questionListGlobal)
    let sActive = oServ[0] ? oServ[0].name : "";
    let nId = oServ[0] ? oServ[0].id : "";
    // setListOfServices(oServ);
    // setactiveTab(sActive);
    // loadQuestions(nId);
    // console.log(questionListGlobal,"questionListGlobal")
  }).catch((err) => {
    setLoading(false);
  });
      
  }, [UUID, globalFilters]);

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
  

  const uniqueArry = arr => {
    const counts = {};
    for (var i = 0; i < arr.length; i++) {
       counts[arr[i]] = 1 + (counts[arr[i]] || 0);
    };
    return Object.entries(counts);
 }

  const loadQuestions = (p_id) => {
    setLoading(true);
    let oServiceChildRequest = {
      communityId: UUID,
      languageId: 1,
      serviceId: p_id,
    };
    let oServiceChild = API.post(
      URL.getQuestionsByServiceId,
      oServiceChildRequest
    );
    Promise.all([oServiceChild])
      .then(([resservicechild]) => {
        let servicechildResponse = resservicechild.data.data,
          oTemp = questionBank;
        if (!oTemp) {
          oTemp = {};
        }
        oTemp[p_id] = servicechildResponse;
        setquestionBank(oTemp);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        showAlert();
      });
  };

  const handleTabchange = (p_name, p_id) => {
    setactiveTab(p_name);
    if (questionBank && !questionBank[p_id]) {
      loadQuestions(p_id);
    }
  };

  const computeNavLinks = () => {
    return listOfServices.map(({ name, id }) => {
      return (
        <NavItem key={id}>
          <NavLink
            onClick={() => handleTabchange(name, id)}
            className={`${activeTab === name ? "active" : ""}`}
          >
            {t(name)} 
          </NavLink>
        </NavItem>
      );
    });
  };

  const computeTabPane = () => {
    return listOfServices.map(({ name, id }) => {
      return (
        <TabPane tabId={name} key={`tabpane-${id}`}>
          <Row>
            <Col>
              {activeTab === name && questionBank && questionBank[id] ? (
                <ComputServiceTab
                  questionData={questionBank[id]}
                  caselist={questionBankGlobal[id]}
                  tabname={t(name)} 
                />
              ) : null}
            </Col>
          </Row>
        </TabPane>
      );
    });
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
      <Container className="mt-2">
      <Row>
        <Col sm="12" md="12">
        <ChartComponentwithtoggle
                  options={optionsManipulation(combineChartObj)}
                  />
        </Col>
      </Row>
        {Object.keys(questionBankGlobal).length > 0 ? (
          <>
            <Nav tabs fill className="mb-3">
              {computeNavLinks()}
            </Nav>
            <TabContent activeTab={activeTab}>{computeTabPane()}</TabContent>
          </>
        ) : (
          <Alert color="warning" className="text-center">
            {t("No cases raised!")}
          </Alert>
        )}
      </Container>
    </>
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

export default connect(mapStateToProps, null)(CLMIndicators);
