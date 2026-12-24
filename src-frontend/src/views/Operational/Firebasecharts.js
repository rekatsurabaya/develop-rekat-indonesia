import React, { useState, useEffect, useRef } from "react";
import { Row, Col, OverlayTrigger } from "react-bootstrap";
import { connect } from "react-redux";
import moment from "moment";
import Card from "react-bootstrap/Card";
import Tooltip from "react-bootstrap/Tooltip";
import { useTranslation } from "react-i18next";
import { final_config } from "../../services/firebase";
import OperationalUpdate from "../../components/operationalUpdate/OperationalUpdate";
import getInvovedImg from "../../assets/images/involvedUpdate.png";
import getKnowledgeableImg from "../../assets/images/knowledgeableUpdate.png";
import getFacilityImg from "../../assets/images/facilityUpdate.png";
import getConnectedImg from "../../assets/images/getConnected.png";
import {
  columnConfig,
  lineConfig,
  columnConfigPer,
  drilldownConfig,
  pieConf,
  bubbleConfig,
  heatConfig,
} from "../../components/highcharts/chartconfig";
import ChartComponent from "../../components/highcharts/ChartComponent";
import DrilldownChartComponentwithRegistration from "../../components/highcharts/DrilldownChartComponentwithRegistration";
import API from "../../services";
import {
  computesectionMins,
  //computeUserMins,
} from "../../helper/computesectionMins";
import Datamodal from "./Datamodal";
import Loader from "../../components/loaders/loader";
import { db } from "../../services/firebase";
import * as URL from "../../services/urls";

var _ = require("underscore");
let peerDatares
let groupDatares;
let unique_hits_on_app,time_spent_on_app_mins;
let peerData
let groupData

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    {props}
  </Tooltip>
);

  
const Firebasecharts = ({ UUID, languageId, RoleName, newdateFilters}) => {
  
  //const adminURL = `${final_config.databaseURL}/${UUID}/admin.json`;
  //const groupURL = `${final_config.databaseURL}/${UUID}/group.json`;
 // const peerURL = `${final_config.databaseURL}/${UUID}/peer.json`;
 // const DBURL = `${final_config.databaseURL}/${UUID}/user_usage.json`;
 // const newDBURL = `${final_config.databaseURL}/${UUID}/sturctured_data.json`;

  const [activeMembers, setactiveMembers] = useState(0);

  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const hChartgetInfo = useRef();
  const hExceptionRef = useRef();
  const hChartSection = useRef();
  const hChartsubSection = useRef();
 // const DBURL = `${final_config.databaseURL}/${UUID}/structured_data.json`;
 // console.log("DB_URL",DBURL);
  const ExceptionURL = `${final_config.databaseURL}/${UUID}/exception.json`;
  const [firebaseData, setfirebaseData] = useState(null);

  const [hitsDataInMins, sethitsDataInMins] = useState([]);
  const [moduleTrendData, setmoduleTrendData] = useState({});
  const [exceptionCount, setexceptionCount] = useState(null);
  const [hitsDataNest, sethitsDataNest] = useState(null);
  const [uniqueHitsNest, setuniqueHitsNest] = useState(null);
  const [dataModal, setdataModal] = useState(false);
  // const [usageTrends, setusageTrends] = useState(null);
  // const [userRetained, setuserRetained] = useState(null);
  // const [hitsTrend, sethitsTrend] = useState(null);
  // const [avgPostPerActiveUserChartObj, setAvgPostPerActiveUserChartObj] = useState(null);
  const [moduleWiseUsageData, setmoduleWiseUsageData] = useState(null);
  const [onboardingTrendValues, setonboardingTrendValues] = useState({});
  const [moduleHits, setModuleHits] = useState({})
  const [unHits, setUnHits] = useState({})
  const [peerDataValue, setPeerDataValue] = useState({})
  const [groupDataValue, setGroupDataValue] = useState({})
  const [moderatorValue,setModeratorValue] = useState(0)

  const [involvedupdate, setInvolvedupdate] = useState([
    {
      title: "NUMBER OF DATA POINTS",
      count: "0",
    },
    {
      title: "NUMBER OF PEOPLE ACCESSING GET INVOLVED",
      count: "0",
    },
    {
      title: "PEOPLE ACCESSING GET INVOLVED",
      count: "0%",
    },
  ]);

  const [knowledgeableUpdate, setKnowledgeableUpdate] = useState([]);

  const [connectedUpdate, setConnectedUpdate] = useState([]);

  const [facilitiesUpdate, setFacilitiesUpdate] = useState([
    {
      title: "TOTAL FACILITIES",
      count: 0,
    },
    {
      title: "HOSPITALS",
      count: 0,
    },
    {
      title: "LABORATORIES",
      count: 0,
    },
    {
      title: "DOTS CENTER",
      count: 0,
    },
    {
      title: "OTHERS",
      count: 0,
    },
  ]);

  const [totalOnboarded, setTotalOnboarded] = useState(0);
  const [totalRegistered, setTotalRegistered] = useState(0);
  const [totalReportedCases, setTotalReportedCases] = useState(0);
  const [totalReportedCasesPercentage, settotalReportedCasesPercentage] = useState(0);

  useEffect(() => {
    // getUniqueHitsOnModules()
    // getModuleUsageInMins()
    // getPeerData()
    // getGroupData()
    moduleCall()
    uniqueHitCall()
    peerDataCall()
    groupDataCall()
  },[])

  const moduleCall = async() => {
    const response = await fetch(`${final_config.databaseURL}/${UUID}/sturctured_data/user_usage/moduleWiseUsageDuration.json`);
    const moduleHits = await response.json();
    setModuleHits(moduleHits)
  }

  const uniqueHitCall = async() => {
    const response = await fetch(`${final_config.databaseURL}/${UUID}/sturctured_data/user_usage/moduleWiseUsageHits.json`);
    const moduleHits = await response.json();
    setUnHits(moduleHits)
  }

  const peerDataCall = async() => {
    const response = await fetch(`${final_config.databaseURL}/${UUID}/peer.json`);
    const moduleHits = await response.json();
    setPeerDataValue(moduleHits)
  }

  const groupDataCall = async() => {
    const response = await fetch(`${final_config.databaseURL}/${UUID}/group.json`);
    const moduleHits = await response.json();
    setGroupDataValue(moduleHits)
  }

  // const peerDataCall = async() => {
  //   peerData = db?.ref(UUID + "/peer").once("value", function (snapshot) {
  //     peerDatares = snapshot.val();
  //   });
  // }

  // const groupDataCall = async() => { 
  //   groupData = db?.ref(UUID + "/group").once("value", function (snapshot) {
  //     groupDatares = snapshot.val()
  //   });
  // }

// const getUniqueHitsOnModules = async () => 
// {
//   try{
//     setLoading(true);
//     const uniqueHitsOnApp = await db?.ref(UUID + "/sturctured_data/user_usage/moduleWiseUsageHits.json").once(
//       "value");
//     unique_hits_on_app = uniqueHitsOnApp.val();
//     setLoading(false);
    
//   }catch(error)
//   {
//     console.error("Error fetching data:", error);
//     setLoading(false);
//   }
// }

// const getModuleUsageInMins = async () => 
// {
//   try{
//     const moduleUsageInMins = await db?.ref(UUID + "/sturctured_data/user_usage/moduleWiseUsageDuration.json").once(
//       "value");
//     time_spent_on_app_mins = moduleUsageInMins.val();
//     setLoading(false);
    
//   }catch(error)
//   {
//     console.error("Error fetching data:", error);
//     setLoading(false);
//   }
// }

  useEffect(() => {
    computeChatData(UUID);
    let oRequest = {
        communityId: UUID,
        languageId: languageId,
      },
      oReuest1 = {
        communityId: UUID,
      },
      // oOverviewRequest = API.post(URL.getOperationalOverviewContent, oRequest),
      oStatRequest = API.post(URL.getDashboardOverviewStats, oReuest1),
      oFacilityRequest = API.post(URL.getNearmeFacilityStats, oReuest1),
      oModeratorCount = API.post(URL.getModeratorCount, {
        communityId: UUID,
        isModeratorRequired: true,
      }),
      //oDiscussionBoardData = API.get(discussionBoardURL),
      //oAdminData = API.get(adminURL, { isFirebase: true }),
      // oGroupData = API.get(groupURL, { isFirebase: true }),
      // oPeerData = API.get(peerURL, { isFirebase: true }),
      oKnowledgableStatsData = API.post(URL.getKnowledgableStats, oReuest1);
      //oFireBaseData = API.get(DBURL, { isFirebase: true });
      //oNewFireBaseData = API.get(newDBURL, {isFirebase:true});
    Promise.all([
      // oOverviewRequest,
      oStatRequest,
      oFacilityRequest,
      //  oDiscussionBoardData,
      //oAdminData,
      oKnowledgableStatsData,
      //oFireBaseData,
      //oNewFireBaseData,
      oModeratorCount,
    ])
      .then(
        ([
          // overviewInfo,
          statInfo,
          facilityStat,
          // discussionBoardData,
          //adminData,
          knowledgableStatsData,
          //firebasedata,
          //oNewFireBaseData,
          moderatorCount,
        ]) => {
          // let oOverView = overviewInfo.data.data ? overviewInfo.data.data : {},
          let oStat = statInfo.data.data ? statInfo.data.data : {},
            oFacility = facilityStat.data.data ? facilityStat.data.data : {},
            nModerator = moderatorCount.data.data
              ? moderatorCount.data.data.count
              : 0;
              setModeratorValue(nModerator)
          // Firebase Discussion board
          // let discussionboard = [];
          // const map = new Map();
          // if (discussionBoardData) {
          //   // get unique data based on userID
          //   for (var data in discussionBoardData.data) {
          //     if (data != "discussionalert") {
          //       let appModulePerUser = discussionBoardData.data[data];
          //       for (var userList in appModulePerUser) {
          //         let userChat = appModulePerUser[userList];
          //         if (!map.has(userChat.userid)) {
          //           map.set(userChat.userid, true);
          //           discussionboard.push(userChat);
          //         }
          //       }
          //     }
          //   }
          // }

          // Firebase Admin
          // let adminArray = [];
          // if (adminData) {
          //   for (var adminKey in adminData.data) {
          //     //const adminMap = new Map();
          //     let adminChat = adminData.data[adminKey];
          //     for (var chatKey in adminChat) {
          //       let chat = adminChat[chatKey];
          //       adminArray.push(chat);
          //     }
          //   }
          // }


          // Knowledgable Stats
          let lastWeekContent = 0;
          let totalContent = 0;
          if (knowledgableStatsData && knowledgableStatsData.data) {
            lastWeekContent = knowledgableStatsData.data.data.lastWeekContent;
            totalContent = knowledgableStatsData.data.data.totalContent;
          }
          //let activeCountData = oNewFireBaseData.data
          // if (firebasedata) {
          //   computeFirebaseData(firebasedata);
          // }
          // let oData = firebasedata.data ? firebasedata.data : {},
          //   nUsersCount = oData ? Object.keys(oData).length : 0;
            
          //let nNumber = getTotalHitsInInfo(oData);
          // setactiveMembers(nUsersCount);
          //setactiveMembers(activeCountData.user_usage.activeMembers);
          setKnowledgeableUpdate([
            {
              title: "CONTENT UPDATED TILL DATE",
              count: `${totalContent}`,
            },
            {
              title: "CONTENT UPDATED LAST WEEK",
              count: `${lastWeekContent}`,
            },
            // {
            //   title: "PEOPLE ACCESSING GET KNOWLEGEABLE",
            //   count: `${Math.round(
            //     (nNumber / oOverView.numberOfApplicantAndGuestUsers) * 100
            //   )} %`,
            // },
          ]);

          // setTotalOnboarded(oOverView.numberOfApplicantAndGuestUsers);
          // setTotalRegistered(oOverView.numberOfApplicants);
          // setTotalReportedCases(oOverView.numberOfUsersWhoRaiseCase);
          // settotalReportedCasesPercentage(
          //   (
          //     (oOverView.numberOfUsersWhoRaiseCase /
          //       oOverView.numberOfApplicantAndGuestUsers) *
          //     100
          //   ).toFixed(1)
          // );
          /* GetInvolved */
          let aInvolved = [...involvedupdate],
            nPercent =
              oStat.peopleReportingCount && oStat.totalUsersCount
                ? oStat.peopleReportingCount / oStat.totalUsersCount
                : 0;
          aInvolved[0].count = oStat.casesCount ? oStat.casesCount : 0;
          aInvolved[1].count = oStat.peopleReportingCount
            ? oStat.peopleReportingCount
            : 0;

          aInvolved[2].count = Math.round(nPercent * 100) + "%";
          setInvolvedupdate(aInvolved);
          /* Facilities */
          let aFacilities = [...facilitiesUpdate],
            aSubFacilities = oFacility.subFacility || [];
          aFacilities[0].count = oFacility.facilityCount
            ? oFacility.facilityCount
            : 0;

          aSubFacilities.forEach(({ type, count }) => {
            switch (type.toUpperCase()) {
              case "HOSPITALS":
                aFacilities[1].count = count;
                break;
              case "LABORATORIES":
                aFacilities[2].count = count;
                break;
              case "DOTS CENTER":
                aFacilities[3].count = count;
                break;
              default:
                aFacilities[4].count += count;
            }
          });
          setFacilitiesUpdate(aFacilities);
          /*  */
          setLoading(false);
        }
      )
      .catch((e) => {
        console.log(e);
        setLoading(false);
      });
  }, [UUID, languageId]);

   useEffect(() => {
    

      // Firebase Group chats
      let groupChatArray = [];
      let peerDataValues = (peerDataValue != null ? Object.keys(peerDataValue) : [])
      let groupDataValues = (groupDataValue != null ? Object.keys(groupDataValue) : [])
      if(groupDataValues.length > 0){
        for (var groupChatKey in groupDataValues) {
          
          let groupChat = groupDataValues[groupChatKey];
         
          // const groupMap = new Map();
          for (var groupChatNode in groupChat) {
            let groupNode = groupChat[groupChatNode];
            // if (!groupMap.has(groupNode.userid)) {
            //   groupMap.set(groupNode.userid, true);
            //   // groupChatArray.push(groupNode);
            // }
            groupChatArray.push(groupNode);
          }
        }
      }
      

      // Firebase Admin
      let peerArray = [];
      if(peerDataValues.length>0){
        for (var peerKey in peerDataValues) {
          //const adminMap = new Map();
          let peerChat = peerDataValues[peerKey];
          for (var chatKey in peerChat) {
            let chat = peerChat[chatKey];
            peerArray.push(chat);
          }
        }
      }

      let numOfChats =
        // discussionboard.length +
        // adminArray.length +
        groupChatArray.length;
      // peerArray.length;
      setConnectedUpdate([
        {
          title: "NUMBER OF CHATS",
          count: `${numOfChats}`,
        },
        {
          title: "NUMBER OF MODERATIONS",
          count: moderatorValue,
        },
        {
          title: "NUMBER OF ONE TO ONE CHAT",
          count: `${peerArray.length}`,
        },
      ]);
   },[peerDataValue,groupDataValue])

  // const getTotalHitsInInfo = (firebaseData) => {
  //   let oUniqueIds = {};
  //   for (let i in firebaseData) {
  //     for (let j in firebaseData[i]) {
  //       let sModule = firebaseData[i][j].module,
  //         sSubModule = firebaseData[i][j].submodule,
  //         userId = firebaseData[i][j].userId;
  //       if (!oUniqueIds[sModule]) {
  //         oUniqueIds[sModule] = {};
  //       }
  //       if (!sSubModule && sModule) {
  //         oUniqueIds[sModule][userId] = true;
  //       }
  //     }
  //   }
  //   let nInfo = oUniqueIds.Information
  //       ? Object.keys(oUniqueIds.Information).length
  //       : 0,
  //     ngetKnow = oUniqueIds.Knowyourrights
  //       ? Object.keys(oUniqueIds.Knowyourrights).length
  //       : 0;
        
  //   return nInfo + ngetKnow;
  // };


  // useEffect(() => {
  //   if (RoleName === "SuperAdmin") {
  //     let oExceptionData = API.get(ExceptionURL, { isFirebase: true });
  //     Promise.all([oExceptionData])
  //       .then(([exceptionDataconf]) => {
  //         if (exceptionDataconf) {
  //           computeExceptionData(exceptionDataconf);
  //         }
  //         setLoading(false);
  //       })
  //       .catch((e) => {
  //         console.log(e);
  //         setLoading(false);
  //       });
  //   }
  // }, [UUID, languageId, DBURL]);

  // useEffect(() => {
  //   computeChatData(UUID);
  //   let oFireBaseData = API.get(DBURL, { isFirebase: true });
  //   Promise.all([oFireBaseData])
  //     .then(([firebaseDataconf]) => {
  //       if (firebaseDataconf) {
  //         computeFirebaseData(firebaseDataconf);
  //       }
  //       setLoading(false);
  //     })
  //     .catch((e) => {
  //       console.log(e);
  //       setLoading(false);
  //     });
  // }, [UUID, languageId, DBURL]);

  useEffect(() => {
    if(UUID) {
      let oReqModulewise = {communityId: UUID, moduleWiseData: true},
      oModuleWiseUsageData = API.post(URL.getMontlyModuleWiseUsageData, oReqModulewise);

      let onboardingTrendDates,fromdate,todate;
      let dateFilterLength = Object.keys(newdateFilters).length;

      if(dateFilterLength > 0)
      {
        fromdate = moment(newdateFilters.from).format('YYYY-MM-DD')
        todate = moment(newdateFilters.to).format('YYYY-MM-DD')
      }
      else{
      fromdate = moment().subtract(12, 'months').format('YYYY-MM-DD')
      todate = moment(new Date()).format('YYYY-MM-DD')
      }
      onboardingTrendDates = {dateFilter : { from : fromdate,to : todate}}

      let oReqOnboardingTrend = {communityId : UUID,globalfilters : onboardingTrendDates},
      oOnboardingTrends = API.post(URL.getOnboardingTrendsData, oReqOnboardingTrend);

      Promise.all([oModuleWiseUsageData,oOnboardingTrends])
        .then(([modulewiseusagedata,onboardingTrendsData]) => {
          if (modulewiseusagedata &&
            modulewiseusagedata.data &&
            modulewiseusagedata.data.data &&
            modulewiseusagedata.data.data.monthlyModuleWiseChitCatUsage
            ) {
            setmoduleWiseUsageData(modulewiseusagedata.data.data.monthlyModuleWiseChitCatUsage)
            computeModuleWiseUsageChart(modulewiseusagedata.data.data.monthlyModuleWiseChitCatUsage)
          }

          if(onboardingTrendsData && onboardingTrendsData.data && onboardingTrendsData.data.data)
          {
            setonboardingTrendValues(onboardingTrendsData.data.data)
          }
          setLoading(false);
        })
        .catch((e) => {
          console.log(e);
          setLoading(false);
        });
    }
  }, [UUID, languageId, newdateFilters])
  

  useEffect(() => {
    if (firebaseData) {
      let oDatO = [];
      let oData = {},
        oSubModule = {},
        oModuleDrildownData = {},
        oUniqueIds = {},
        ohitsDataNest = {},
        oUniqueNested = {};
        // oUsageTrends = {};
        // oHitsCummulative = {};
      for (let i in firebaseData) {
        // oUsageTrends[i] = {};
        for (let j in firebaseData[i]) {
          
          let { submodule, module } = firebaseData[i][j];

          /*  */
          // let oMoment = moment(firebaseData[i][j].timestamp),
          //   nMonth = oMoment.month(),
          //   nDate = oMoment.date();
          // if (!oUsageTrends[i][nMonth]) {
          //   oUsageTrends[i][nMonth] = {};
          // }
          // oUsageTrends[i][nMonth][nDate] =
          //   (oUsageTrends[i][nMonth][nDate] || 0) + 1;
          /*  */
          // if (submodule === 0) {
          //   if (!oHitsCummulative[module]) {
          //     oHitsCummulative[module] = {};
          //   }
          //   oHitsCummulative[module][nMonth] =
          //     (oHitsCummulative[module][nMonth] || 0) + 1;
          // }
          /*  */
          let gDate = new Date(firebaseData[i][j].timestamp);
          firebaseData[i][j].date =
            gDate.getDate() +
            "-" +
            gDate.getMonth() +
            "-" +
            gDate.getFullYear();
          oDatO.push({
            date: firebaseData[i][j].date,
            module: firebaseData[i][j].module,
            timestamp: gDate,
          });
          let sModule = firebaseData[i][j].module,
            sSubModule = firebaseData[i][j].submodule
              ? firebaseData[i][j].submodule
              : 0,
            userId = firebaseData[i][j].userId;
          oData[sModule] = (oData[sModule] || 0) + 1;
          /*  */
          if (sSubModule === 0) {
            if (!ohitsDataNest[sModule]) {
              ohitsDataNest[sModule] = { count: 0, data: {} };
            }
            ohitsDataNest[sModule].count += 1;
          } else {
            let oTest;
            const checkPresent = (p_data, p_module) => {
              for (let i in p_data) {
                if (i === p_module) {
                  oTest = p_data[i];
                } else if (Object.keys(p_data[i].data).length) {
                  checkPresent(p_data[i].data, p_module);
                }
              }
            };
            checkPresent(ohitsDataNest, sModule);
            if (oTest) {
              if (!oTest.data[sSubModule]) {
                oTest.data[sSubModule] = { count: 0, data: {} };
              }
              oTest.data[sSubModule].count += 1;
            }
          }
          /*  */
          if (sSubModule === 0) {
            if (!oUniqueNested[sModule]) {
              oUniqueNested[sModule] = { users: {}, data: {} };
            }
            oUniqueNested[sModule].users[userId] = true;
          } else {
            let oTestNest;
            const checkPresent = (p_data, p_module) => {
              for (let i in p_data) {
                if (i === p_module) {
                  oTestNest = p_data[i];
                } else if (Object.keys(p_data[i].data).length) {
                  checkPresent(p_data[i].data, p_module);
                }
              }
            };
            checkPresent(oUniqueNested, sModule);
            if (oTestNest) {
              if (!oTestNest.data[sSubModule]) {
                oTestNest.data[sSubModule] = { users: {}, data: {} };
              }
              oTestNest.data[sSubModule].users[userId] = true;
            }
          }

          if (!oUniqueIds[sModule]) {
            oUniqueIds[sModule] = {};
          }
          if (!sSubModule && sModule) {
            oUniqueIds[sModule][userId] = true;
          }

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
      // Code for TrendChart
      var dateArr = [];
      var seriesArr = [];
      var ChartSeries = [];
      oDatO = _.sortBy(oDatO, "timestamp");
      _.sortBy(_.uniq(oDatO, "date"), "timestamp").map((el) => {
        dateArr.push(el.date);
      });
      _.sortBy(_.uniq(oDatO, "module"), "timestamp").map((el) => {
        seriesArr.push(el.module);
      });
      seriesArr.map((el) => {
        let tempObj = {};
        tempObj["name"] = t(el);
        tempObj.data = [];
        dateArr.map((ell) => {
          let count = 0;
          oDatO.map((dat) => {
            if (dat.date == ell && dat.module == el) count++;
          });
          tempObj.data.push(count);
        });
        ChartSeries.push(tempObj);
      });
      let tempObj = {
        chart:{
          width:600,
          height:600,
        },
      };
      tempObj["category"] = dateArr;
      tempObj["series"] = ChartSeries;
      setmoduleTrendData(tempObj);
      // TrendChart code End
      // setsubmodulehitsData(oSubModule);
      let oUnique = {};
      for (let u in oUniqueIds) {
        oUnique[u] = Object.keys(oUniqueIds[u]).length;
      }
      sethitsDataNest(ohitsDataNest);
      setuniqueHitsNest(oUniqueNested);
      // setusageTrends(oUsageTrends);
      // sethitsTrend(oHitsCummulative);
    }
  }, [firebaseData]);

  const toggleDataModal = () => {
    setdataModal((prev) => !prev);
  };
  // const computeFirebaseData = (firebasedata) => {
  //   let oData = firebasedata.data ? firebasedata.data : null;
  //   setfirebaseData(oData);
  //   let aMins = computesectionMins(oData);
  //     // oUser = computeUserMins(oData);

  //   sethitsDataInMins(aMins);
  //   // setuserRetained(oUser);
  // };
  const computeExceptionData = (exceptiondata) => {
    let allData = exceptiondata.data;
    let groups = {};
    let exceptionCount = [];
    for (var item in allData) {
      let myItem = allData[item];
      let date = moment(myItem.timestamp).format("DD-MM-YYYY");
      if (date in groups) {
        groups[date].push(myItem);
      } else {
        groups[date] = new Array(myItem);
      }
    }
    let groupKey = Object.keys(groups);
    groupKey.forEach((e) => {
      exceptionCount.push({
        [e]: groups[e].length,
      });
    });

    setexceptionCount(exceptionCount);
  };

  
  const calculateNumberOfMinsNest = (tempchartname) => {
    if (moduleHits) {

        let oColumns = [];
        let x_data = Object.keys(moduleHits);
           
       for (let x in moduleHits) {

        let totalMinutes = Math.floor(moduleHits[x] / 60);

        oColumns.push({
          name: t(x),
          count: totalMinutes,
          y: totalMinutes,
          color: "#326D72",
          dataLabels: {
            color: "#ffffff",
            textOutline: "none",
            enabled:"true"
          },

        });
      }
      let oChartConf = drilldownConfig(
        t(""),
        [{ name: t("Services"), data: oColumns }],
        t(""),
        90,
        "bar"
      );
      return oChartConf;
    }
    return null;
  };


  const calculateNumberOfUniqueHitsNest = (tempchartname) => {
    if (unHits) {

      let oColumns = [];
      let x_data = Object.keys(unHits);
         
     for (let x in unHits) {
      oColumns.push({
        name: t(x),
        y: unHits[x],
        color: "#326D72",
        dataLabels: {
          color: "#ffffff",
          textOutline: "none",
          enabled : true,
        },

      });
    }
    let oChartConf = drilldownConfig(
      t(""),
      [{ name: t("Services"), data: oColumns }],
      t(""),
      90,
    );
    return oChartConf;
  }
  return null;
  };

  // const calculateNumberOfHitsNest = (tempchartname) => {
  //   if (hitsDataNest) {
  //     let oData = {},
  //       nTotal = 0,
  //       aLables = [],
  //       oColumns = [],
  //       aDrillDown = [],
  //       oDrillDrilDown = {},
  //       aNestedDrill = [];
  //     for (let i in hitsDataNest) {
  //       let { count, data } = hitsDataNest[i];
  //       nTotal += count;
  //       oData[i] = count;
  //       oDrillDrilDown[i] = false;
  //       if (data && Object.keys(data).length) {
  //         oDrillDrilDown[i] = true;
  //         let oNestDrill = { name: i, id: i, data: [] };
  //         for (let x in data) {
  //           let nCount = data[x].count,
  //             odrill = { name: x, drilldown: x, y: nCount },
  //             od = data[x].data;
  //           oNestDrill.data.push(odrill);
  //           let oFinal = { id: x, data: [] };
  //           if (od && Object.keys(od).length) {
  //             for (let j in od) {
  //               oFinal.data.push([j, od[j].count]);
  //             }
  //             if (oFinal) {
  //               aNestedDrill.push(oFinal);
  //             }
  //           }
  //         }
  //         aNestedDrill.push(oNestDrill);
  //       }
  //       /* if (hitsdrildownData[i]) {
  //             for (let k in hitsdrildownData[i]) {
  //               let tempValue = t(k);
  //               oDrillDrilDown[i].push([tempValue, hitsdrildownData[i][k]]);
  //             }
  //           } */
  //       aLables.push(i);
  //     }
  //     for (let y in aLables) {
  //       let nCount = parseInt(oData[aLables[y]]),
  //         nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
  //       oColumns.push({
  //         name: t(aLables[y]),
  //         count: nCount,
  //         y: nPer * 1,
  //         percent: nPer,
  //         drilldown: oDrillDrilDown[aLables[y]] ? aLables[y] : false,
  //         color: "#326D72",
  //         dataLabels: {
  //           color: "#ffffff",
  //           textOutline: "none",
  //         },
  //       });
  //       /*  aDrillDown.push({
  //             name: aLables[y],
  //             id: aLables[y],
  //             data: oDrillDrilDown[aLables[y]],
  //           }); */
  //     }

  //     //lineConfig(seriesData, xaxis, t("User Engagement"));
  //     let oChartConf = drilldownConfig(
  //       t(tempchartname),
  //       [{ name: t("Services"), data: oColumns }],
  //       aNestedDrill
  //     );
  //     return oChartConf;
  //   }
  //   return null;
  // };

  const computeModuleWiseUsageChart = () => {
    if(moduleWiseUsageData) {
      let oSeries = [{
        name: t('Cases reported through bot in past 30 days'),
        colorByPoint: true,
        data : []
      }]
      let drilldownSeries = []
      let tempseriesdataarr = []
      for (let i in moduleWiseUsageData) {
        let inner1 = moduleWiseUsageData[i]
        let totalCount = 0;
        let arr = []
        inner1.map(obj => {
          let objk = Object.keys(obj)[0]
          let objv = Object.values(obj)[0]
          totalCount += objv
          arr.push([objk, objv])
        })
        drilldownSeries.push({
          id: i,
          data: arr
        })
        tempseriesdataarr.push({
          name: i,
          y: totalCount,
          drilldown: i
        })
      }
      oSeries[0].data = tempseriesdataarr
      let oChartConf = drilldownConfig(
        t('Cases reported through bot in past 30 days'),
        oSeries,
        drilldownSeries,
        100
      );
      return oChartConf
    } 

    return null
  }


  const calculateDailyException = (tempchartname) => {
    if (exceptionCount != null && exceptionCount.length > 0) {
      let oData = {},
        nTotal = 0,
        aLables = [],
        oColumns = [];

      for (let i in exceptionCount) {
        if (exceptionCount[i]) {
          for (let k in exceptionCount[i]) {
            nTotal += exceptionCount[i][k];
            oData[k] = exceptionCount[i][k];
            aLables.push(k);
          }
        }
      }

      for (let y in aLables) {
        let nCount = parseInt(oData[aLables[y]]),
          nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
        oColumns.push({
          name: aLables[y],
          count: nCount,
          y: nPer * 1,
          percent: nPer,
          color: "#326D72",
          dataLabels: {
            color: "#ffffff",
            textOutline: "none",
          },
        });
      }
      let oChartConf = drilldownConfig(t(tempchartname), [
        { name: t("Services"), data: oColumns },
        "",
        100
      ]);
      return oChartConf;
    }
    return null;
  };

  // const computeUsageTrends = () => {
  //   let oMonths = {},
  //     oCats = { e: 0, "2-5": 0, "5-10": 0, "10-30": 0 };
  //   for (let i in usageTrends) {
  //     for (let j in usageTrends[i]) {
  //       let nLen = Object.keys(usageTrends[i][j]).length;
  //       if (!oMonths[j]) {
  //         oMonths[j] = { ...oCats };
  //       }
  //       if (nLen > 1 && nLen < 5) {
  //         oMonths[j]["2-5"] += 1;
  //       } else if (nLen >= 5 && nLen < 10) {
  //         oMonths[j]["5-10"] += 1;
  //       } else if (nLen >= 10 && nLen <= 30) {
  //         oMonths[j]["10-30"] += 1;
  //       }
  //     }
  //   }
  //   let aSeries = [],
  //     aColors = [
  //       "#326D72",
  //       "#90ed7d",
  //       "#f7a35c",
  //       "#8085e9",
  //       "#f15c80",
  //       "#e4d354",
  //       "#2b908f",
  //       "#f45b5b",
  //       "#91e8e1",
  //     ];
  //   for (let k in oCats) {
  //     let oTemp = {
  //       name: k,
  //       data: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
  //       color: aColors[aSeries.length],
  //     };
  //     for (let i in oMonths) {
  //       oTemp.data[i * 1] = oMonths[i][k];
  //     }
  //     aSeries.push(oTemp);
  //   }
  //   let oChartConf = lineConfig(
  //     aSeries,
  //     [
  //       "Jan",
  //       "Feb",
  //       "Mar",
  //       "Apr",
  //       "May",
  //       "Jun",
  //       "Jul",
  //       "Aug",
  //       "Sep",
  //       "Oct",
  //       "Nov",
  //       "Dec",
  //     ],
  //     t(""),
  //     "",
  //     "350px"
  //   );
  //   return oChartConf;
  // };

  // const computeUserRetained = () => {
  //   let oMonths = {},
  //     oCats = {
  //       "< 1Min": 0,
  //       "1-5 Mins": 0,
  //       "6-10 Mins": 0,
  //       "10-30 Mins": 0,
  //       "30-60 Mins": 0,
  //       ">60 Mins": 0,
  //     };
  //   for (let i in userRetained) {
  //     for (let j in userRetained[i]) {
  //       if (!oMonths[j]) {
  //         oMonths[j] = { ...oCats };
  //       }
  //       let nMin = userRetained[i][j] / 60;
  //       if (nMin < 1) {
  //         oMonths[j]["< 1Min"] = (oMonths[j]["< 1Min"] || 0) + 1;
  //       } else if (nMin >= 1 && nMin <= 5) {
  //         oMonths[j]["1-5 Mins"] = (oMonths[j]["1-5 Mins"] || 0) + 1;
  //       } else if (nMin >= 6 && nMin < 10) {
  //         oMonths[j]["6-10 Mins"] = (oMonths[j]["6-10 Mins"] || 0) + 1;
  //       } else if (nMin >= 10 && nMin < 30) {
  //         oMonths[j]["10-30 Mins"] = (oMonths[j]["10-30 Mins"] || 0) + 1;
  //       } else if (nMin >= 30 && nMin <= 60) {
  //         oMonths[j]["30-60 Mins"] = (oMonths[j]["30-60 Mins"] || 0) + 1;
  //       } else if (nMin > 60) {
  //         oMonths[j][">60 Mins"] = (oMonths[j][">60 Mins"] || 0) + 1;
  //       }
  //     }
  //   }
  //   let aSeries = [],
  //     aColors = [
  //       "#326D72",
  //       "#90ed7d",
  //       "#f7a35c",
  //       "#8085e9",
  //       "#f15c80",
  //       "#e4d354",
  //       "#2b908f",
  //       "#f45b5b",
  //       "#91e8e1",
  //     ];
  //   for (let k in oCats) {
  //     let oTemp = {
  //       name: k,
  //       data: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
  //       color: aColors[aSeries.length],
  //     };
  //     for (let i in oMonths) {
  //       oTemp.data[i * 1] = oMonths[i][k];
  //     }
  //     aSeries.push(oTemp);
  //   }
  //   let oChartConf = lineConfig(
  //     aSeries,
  //     [
  //       "Jan",
  //       "Feb",
  //       "Mar",
  //       "Apr",
  //       "May",
  //       "Jun",
  //       "Jul",
  //       "Aug",
  //       "Sep",
  //       "Oct",
  //       "Nov",
  //       "Dec",
  //     ],
  //     t(""),
  //     "",
  //     "350px"
  //   );
  //   return oChartConf;
  // };

  // const computeHitsCummulative = () => {
  //   let aCats = Object.keys(hitsTrend),
  //     aSeries = [],
  //     aColors = [
  //       "#326D72",
  //       "#90ed7d",
  //       "#f7a35c",
  //       "#8085e9",
  //       "#f15c80",
  //       "#e4d354",
  //       "#2b908f",
  //       "#f45b5b",
  //       "#91e8e1",
  //     ];
  //   aCats.forEach((e) => {
  //     let oTemp = {
  //         name: t(e),
  //         data: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
  //         color: aColors[aSeries.length],
  //       },
  //       sSum = 0;
  //     for (let i in hitsTrend[e]) {
  //       sSum += hitsTrend[e][i];
  //       oTemp.data[i * 1] = sSum;
  //     }
  //     aSeries.push(oTemp);
  //   });
  //   let oChartConf = lineConfig(
  //     aSeries,
  //     [
  //       "Jan",
  //       "Feb",
  //       "Mar",
  //       "Apr",
  //       "May",
  //       "Jun",
  //       "Jul",
  //       "Aug",
  //       "Sep",
  //       "Oct",
  //       "Nov",
  //       "Dec",
  //     ],
  //     t(""),
  //     "",
  //     "350px"
  //   );
  //   return oChartConf;
  // };

  const computeOnboardingTrend = () => {

    let aSeries = [],
      aColors = [
        "#326D72",
      ];
      let oTemp = {
          name : t('Number of Registrations'),
          data : Object.values(onboardingTrendValues),
          color : "#326D72",
        },
        sSum = 0;
      
    aSeries.push(oTemp);
    let oChartConf = lineConfig(
      aSeries,
      [
        t("Jan"),
        t("Feb"),
        t("Mar"),
        t("Apr"),
        t("May"),
        t("Jun"),
        t("Jul"),
        t("Aug"),
        t("Sep"),
        t("Oct"),
        t("Nov"),
        t("Dec"),
      ],
      t(""),
      "",
      "350px"
    );
    return oChartConf;
  };

  const toggleServiceChart = (p_isPercent, p_ref) => {
    let aData = p_ref.current.chart.series[0].options.data,
      sName = p_ref.current.chart.series[0].options.name;
    if (sName !== t("Services")) {
      return;
    }
    if (p_isPercent) {
      aData = aData.map((e) => {
        return { ...e, y: e.percent * 1 };
      });
      p_ref.current.chart.series[0].setData(aData);
      p_ref.current.chart.update({
        chart:{
          width:400,
          height:400,
        },
        plotOptions: {
          column: {
            dataLabels: {
              format: "{point.y:.0f} %",
            },
          },
        },
        tooltip: {
          formatter: function () {
            return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
            },
            shared: true
        }
      });
    } else {
      aData = aData.map((e) => {
        return { ...e, y: e.count * 1 };
      });
      p_ref.current.chart.update({
        chart:{
          width:400,
          height:400,
        },
        plotOptions: {
          column: {
            dataLabels: {
              format: "{point.y}",
            },
          },
        },
        tooltip: {
          formatter: function () {
            return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><br/>`;
            },
            shared: true
        }
      });
      p_ref.current.chart.series[0].setData(aData);
    }
  };

  const computeChatData = (UUID) => {
   let checkOncevalue = db?.ref(UUID).once("value", function (snapshot) {
    
      let fbchatobj = Object.assign({}, snapshot.val()),
        oUserUsage = fbchatobj?.user_usage ? fbchatobj.user_usage : {},
        
        oUsers = {},
        oDateCats = {};
      for (let i in oUserUsage) {
        for (let j in oUserUsage[i]) {
          let sDate = moment(oUserUsage[i][j].timestamp).format("YYYY-MM-DD");

          if (!oUsers[sDate]) {
            oUsers[sDate] = {};
          }
          oUsers[sDate][i] = true;
          oDateCats[sDate] = true;
        }
      }
      let oPosts = {};
      ["admin", "discussionboard", "group", "peer"].forEach((e) => {
        let oChats = fbchatobj[e];
        for (let i in oChats) {
          for (let j in oChats[i]) {
            let sDate = moment(oChats[i][j].timestamp).format("YYYY-MM-DD");
            oPosts[sDate] = (oPosts[sDate] || 0) + 1;
            oDateCats[sDate] = true;
          }
        }
      });
      let xaxis = Object.keys(oDateCats);
      xaxis = xaxis.sort(function (a, b) {
        return new Date(a) - new Date(b);
      });
      let seriesData = [];
      let noOfUser = [],
        noOfPost = [];
      (xaxis || []).forEach((date) => {
        noOfUser.push(Object.keys(oUsers[date] || {}).length);

        noOfPost.push(oPosts[date] || 0);
      });
      seriesData = [
        {
          name: t("Active users"),
          data: noOfUser,
          color: "#008080",
        },
        {
          name: t("Number of posts"),
          data: noOfPost,
          color: "#66cdaa",
        },
      ];

      // let oChartConf = lineConfig(seriesData, xaxis, t(""),"", "350px");
      // setAvgPostPerActiveUserChartObj(oChartConf);
    });
  };

  const mTData = {
    chart:{
      width:600,
      height:600,
    },
  }

  return (
    <>
      <Loader isLoading={loading} />
      <Row>
        {/* Hidden total hits chart from mobile engagement section */}
        {/* <Col sm="12" md="6">
          <DrilldownChartComponentwithRegistration
            options={calculateNumberOfHitsNest("MODULE WISE USAGE (HITS)")}
            className="h-400 overflow-hidden"
            refrs={hChartSection}
            showBtns={true}
            hideDropdown={true}
            toggleChartValues={toggleServiceChart}
            moduleTrendData={lineConfig(
              moduleTrendData.series,
              moduleTrendData.category,
              "MODULE WISE USAGE (HITS)"
            )}
            parentCallback={() => console.log("callback")}
            tooltip={t(
              "Distribution of Number & Percentage of Hits for each of the modules of the application , namely, Know your Rights , Get Information , Get Involved(services) , Get Connected (Chat), Get Access (Near Me) and Survey"
            )}
            isFilterButtonRequired={false}
            dntcallReg={true}
          />
        </Col> */}

        <Col sm="12" md="6">
        <Card className="text-left headerBlue">
                        <Card.Header>
                          {t("TIME SPENT ON APP MODULES(IN MINS)")}
                          <div className="operationaldbactionbtnholder">
                          {/* <button>#</button>
                          <button>%</button> */}
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("TIME SPENT ON APP MODULES(IN MINS)"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px vert-align">
          <DrilldownChartComponentwithRegistration
            options={calculateNumberOfMinsNest(
              "TIME SPENT ON APP MODULES(IN MINS)"
            )}
            className="h-400 overflow-hidden"
            refrs={hChartsubSection}
            showBtns={false}
            hideDropdown={true}
            toggleChartValues={toggleServiceChart}
            parentCallback={() => console.log("callback")}
            moduleTrendData={mTData}
            tooltip={t(
              "Distribution of Number of minutes  spent by the users  in each of the modules of the application , namely, Know your Rights , Get Information , Get Involved(services) , Get Connected (Chat), Get Access (Near Me) and Survey"
            )}
            isFilterButtonRequired={false}
            dntcallReg={true}
          />
                </Card.Body>
                      </Card>
        </Col>
        <Col sm="12" md="6">
        <Card className="text-left headerBlue">
                        <Card.Header>
                          {t("UNIQUE HITS ON APP MODULES")}
                          <div className="operationaldbactionbtnholder">
                          {/* <button>#</button>
                          <button>%</button> */}
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("UNIQUE HITS ON APP MODULES"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px vert-align">
          <DrilldownChartComponentwithRegistration
            options={calculateNumberOfUniqueHitsNest(
              "UNIQUE HITS ON APP MODULES"
            )}
            className="h-400 overflow-hidden"
            refrs={hChartgetInfo}
            showBtns={false}
            hideDropdown={true}
            toggleChartValues={toggleServiceChart}
            parentCallback={() => console.log("callback")}
            tooltip={t(
              "Distribution of the Number and percentage of unique users who accessed  each module of the application"
            )}
            isFilterButtonRequired={false}
            dntcallReg={true}
          />
             </Card.Body>
                      </Card>
        </Col>
        
<Col className="headerBlue" sm="12" md="12">
             <Card className="text-left">
                        <Card.Header>
                          {t("MOBILE APP ONBOARDING TREND")}
                          <div className="operationaldbactionbtnholder">
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("MOBILE APP ONBOARDING TREND"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px">
            <ChartComponent
              options={computeOnboardingTrend()}
              className="h-400"
            />
              </Card.Body>
                      </Card>
          </Col>
        {/* {hitsTrend && (
          <Col sm="12" md="6">
             <Card className="text-left">
                        <Card.Header>
                          {t("MOBILE APP ONBOARDING TREND")}
                          <div className="operationaldbactionbtnholder">
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("MOBILE APP ONBOARDING TREND"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px">
            <ChartComponent
              options={computeOnboardingTrend()}
              className="h-400"
            />
              </Card.Body>
                      </Card>
          </Col>
        {/* {hitsTrend && (
          <Col sm="12" md="6">
             <Card className="text-left headerBlue">
                        <Card.Header>
                          {t("MODULE WISE USAGE (CUMULATIVE HITS PER DAY)")}
                          <div className="operationaldbactionbtnholder">
                           <button>#</button>
                          <button>%</button> 
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("MODULE WISE USAGE (CUMULATIVE HITS PER DAY)"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px">
            <ChartComponent
              options={computeHitsCummulative()}
              className="h-400"
            />
              </Card.Body>
                      </Card>
          </Col>
        )} */}
        {/* {usageTrends && (
          <Col sm="12" md="6">
                         <Card className="text-left headerBlue">
                        <Card.Header>
                          {t("USAGE TRENDS (#HITS)")}
                          <div className="operationaldbactionbtnholder">
                          <button>#</button>
                          <button>%</button>
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("USAGE TRENDS (#HITS)"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px">
            <ChartComponent options={computeUsageTrends()} className="h-400" />
            </Card.Body>
            </Card>
          </Col>
        )} */}
        {/* {userRetained && (
          <Col sm="12" md="6">
                                     <Card className="text-left headerBlue">
                        <Card.Header>
                          {t("USERS RETAINED ON (DURATION OF USAGE)")}
                          <div className="operationaldbactionbtnholder">
                          <button>#</button>
                          <button>%</button>
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("USERS RETAINED ON (DURATION OF USAGE)"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px">
            <ChartComponent options={computeUserRetained()} className="h-400" />
            </Card.Body>
            </Card>
          </Col>
        )} */}
        {/* <Col sm="12" md="6">
        <Card className="text-left">
                        <Card.Header>
                          {t("FORUM USAGE")}
                          <div className="operationaldbactionbtnholder">
                          <button>#</button>
                          <button>%</button>
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("FORUM USAGE"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px">
          <ChartComponent
            options={avgPostPerActiveUserChartObj}
            className="overflow-auto"
          />
                 </Card.Body>
            </Card>
        </Col> */}
        
        {RoleName === "SuperAdmin" && (
          <Col sm="12" md="6">
        <Card className="text-left hide">
                        <Card.Header>
                          {t("ERROR LOG")}
                          <div className="operationaldbactionbtnholder">
                          {/* <button>#</button>
                          <button>%</button> */}
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("ERROR LOG"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px">
            <DrilldownChartComponentwithRegistration
              options={calculateDailyException("Exceptions")}
              className="h-400 overflow-hidden"
              showBtns={true}
              hideDropdown={true}
              parentCallback={() => console.log("callback")}
              tooltip={t(
                "Number of times each module has been accessed by the community user via all available channels"
              )}
              isFilterButtonRequired={false}
              dntcallReg={true}
              showModal={true}
              toggleModal={toggleDataModal}
              refrs={hExceptionRef}
              toggleChartValues={toggleServiceChart}
            />
            </Card.Body>
            </Card>
          </Col>
        )}
        {/* Fire base API Chart Comment */}
        {/* <Col sm="12" md="6">
          <ChartComponent
            options={computeModuleWiseUsageChart()}
            className="h-400 overflow-auto"
          />
        </Col> */}
      </Row>
      <Row className="operationalstatsboxcontainer">
          <Col sm="12" md="6">
            <OperationalUpdate
              title="GET INVOLVED UPDATES"
              data={involvedupdate}
              imgPath={getInvovedImg}
              tooltip={t(
                "Gives an insight on the Number of Data points present , Number of Broadcast sent  & Percentage of people accessing 'Get Involved' module"
              )}
            />
          </Col>
          <Col sm="12" md="6">
            <OperationalUpdate
              title="GET KNOWLEDGEABLE UPDATES"
              data={knowledgeableUpdate}
              imgPath={getKnowledgeableImg}
              tooltip={t(
                "Gives an insight on  the number of contents updated  and the number of contents updated last week in the module 'Get Knowledgable'"
              )}
            />
          </Col>
          <Col sm="12" md="6">
            <OperationalUpdate
              title="“GET CONNECTED” UPDATES"
              data={connectedUpdate}
              showLoader={connectedUpdate.length > 0 ? false: true}
              imgPath={getConnectedImg}
              tooltip={t(
                "Gives an insight on Number of Chats present , Number of Moderations present & Number of One to One chat"
              )}
            />
          </Col>
          <Col sm="12" md="6">
            <OperationalUpdate
              title="“GET ACCESS” FACILITIES UPDATES"
              data={facilitiesUpdate}
              imgPath={getFacilityImg}
              tooltip={t(
                "Gives an insight on various facilties currently been displayed on the Near Me Map"
              )}
            />
          </Col>
        </Row>
      {dataModal && (
        <Datamodal toggleModal={toggleDataModal} isOpen={dataModal} />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang}) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
    RoleName: communityData.roleName ? communityData.roleName : "",
  };
};

export default connect(mapStateToProps, null)(Firebasecharts);
