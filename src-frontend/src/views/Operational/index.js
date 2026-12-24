import React, { useCallback, useEffect, useRef, useState } from "react";
import { connect, useDispatch, useSelector } from "react-redux";
import { Trans, useTranslation } from "react-i18next";
import { Container, Row, Col, OverlayTrigger, Button } from "react-bootstrap";
import Tooltip from "react-bootstrap/Tooltip";
import Form from "react-bootstrap/Form";
import {
  columnConfig,
  lineConfig,
  drilldownConfig,
  pieConf,
  bubbleConfig,
  heatConfig,
} from "../../components/highcharts/chartconfig";
import { appendGlobalFilters, filterServiceDataMap } from "./../../helper";
import ChartComponent from "../../components/highcharts/ChartComponent";
import DrilldownChartComponentwithRegistration from "../../components/highcharts/DrilldownChartComponentwithRegistration";
import SocialComponent from "../../components/social/SocialComponent";
import Indicator from "../../components/dashboard/Indicator";
import { db, final_config } from "../../services/firebase";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";

import HeatMapComponent from "../../components/highcharts/HeatMapComponent";
import { TabContent, TabPane, Nav, NavItem, NavLink } from "reactstrap";
import Firebasecharts from "./Firebasecharts";
import Element from "antd/lib/skeleton/Element";
import Card from "react-bootstrap/Card";

import {
  filterServiceData,
  computeLocationFilters,
  filterRegWithDep,
} from "./../../helper";
import moment from "moment";
import SearchFilterBar from "../../components/SearchFilterBar/searchFilterBar";
import PdfLoader from "../../components/loaders/PdfLoader";
import Select from "react-select";
import GlobalFIlter from "../../components/header/globalFIlter";
import { RoleManagementUtils } from "../User/Rolemanagement/RoleManagementUtils";
import { showAlert } from "../../components/core/errorhandling";
import { setFilterData } from "../../actions";

var _ = require("underscore");

const renderTooltip = (props) => (
  <Tooltip id="button-tooltip" {...props}>
    {props}
  </Tooltip>
);

const Operational = ({
  UUID,
  languageId,
  globalFilters,
  languageList,
  isOperational = true,
  roleId,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  //const DBURL = `${final_config.databaseURL}/${UUID}/user_usage.json`;
  //const newDBURL = `${final_config.databaseURL}/${UUID}/sturctured_data.json`
  const hChartChannel = useRef();
  const [channelOnboarding, setChannelOnboarding] = useState([]);
  const [newchannelOnboarding, setNewChannelOnboarding] = useState([]);
  const [totalOnboarded, setTotalOnboarded] = useState(0);
  const [totalRegistered, setTotalRegistered] = useState(0);
  const [totalReportedCases, setTotalReportedCases] = useState(0);
  const [activeMembers, setactiveMembers] = useState(0);
  const [monthlyActiveMembers, setMonthlyActiveMembers] = useState(0);
  const [channelWiseCount, setchannelWiseCount] = useState(null);
  const [serviceData, setServiceData] = useState([]);
  const [bubbleChart, setbubbleChart] = useState(null);
  const [heatChart, setheatChart] = useState([]);
  const [changeYear, setchangeYear] = useState({
    value: "2021",
    label: "2021",
  });
  const [aRegInfoCharts, setaRegInfoCharts] = useState([]);
  const [regUserCount, setregUserCount] = useState([]);

  const [activeTab, setactiveTab] = useState("Mobile App Engagement");
  const [registrationCountsByChannel, setregistrationCountsByChannel] =
    useState(null);
  const [serviceAnalysisData, setserviceAnalysisData] = useState(null);
  const [moduleWiseUsageData, setmoduleWiseUsageData] = useState(null);
  const [newmoduleWiseUsageData, setNewmoduleWiseUsageData] = useState(null);
  const [userlastactive30days, setuserlastactive30days] = useState(null);
  const [newlocationFilters, setnewlocationFilters] = useState({});
  const [newdateFilters, setnewdatetFilters] = useState({});
  const [averageSessionTime, setAverageSessionTime] = useState(0);

  // GlobalFilter Variable
  const [masterCountryList, setmasterCountryList] = useState([]);
  const [selectedCountry, setselectedCountry] = useState({});
  const [masterProvinceList, setmasterProvinceList] = useState([]);
  const [masterDistrictList, setmasterDistrictList] = useState([]);
  const [datacountryaliasname, setdatacountryaliasname] = useState([]);
  const [showOverAllPercent, setshowOverAllPercent] = useState(0);
  const [showMonthyOverAllPercent, setshowMonthyOverAllPercent] = useState(0);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [showStartDate, setshowStartDate] = useState("");
  const [showEndDate, setshowEndDate] = useState("");
  const [isoCode, setIsoCode] = useState("");
  const [selectedDistrict, setselectedDistrict] = useState({
    value: "Select",
    label: t("Please select district"),
    obj: "",
  });
  const [selectedProvince, setselectedProvince] = useState({
    value: "Select",
    label: t("Please select province"),
    obj: "",
  });
  const [fromDate, setfromDate] = useState("");
  const [toDate, settoDate] = useState("");

  const [partnerLogo, setPartnerLogo] = useState("");
  const [bannerImg, setBannerImg] = useState("");
  const [countryEmblem, setCountryEmblem] = useState("");
  const [reportLogo, setReportLogo] = useState("");
  const [isbannerImg, setIsBannerImg] = useState(false);
  const [graphData, setgrpahData] = useState([]);
  const todaysDate = moment(new Date()).format("DD-MMM-YYYY");
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const [filterModal, setfilterModal] = useState(false);
  const dispatch = useDispatch();
  const [globalLevelAdvanceFilter, setGlobalLevelAdvanceFilter] = useState({});
  const [updateRegistration, setUpdateRegistration] = useState({});
  const isFirstRender = useRef(true);
  const [activeCllTab, setActiveCllTab] = useState(
    useSelector((state) => state.activeCLLReducer.activeTab) || "first"
  );
  const [requestPayload, setRequestPayload] = useState({});

  const customStyles = {
    control: (base, state) => ({
      ...base,
      background: "#ffffff",
    }),
    option: (base, state) => ({
      ...base,
      color: state.isSelected ? "#ffffff" : "#1e2022",
      backgroundColor: state.isSelected ? "#2684ff" : "#ffffff",
      padding: ".5rem 3rem .5rem .5rem",
      cursor: "pointer",
      "&:hover": {
        // Overwrittes the different states of border
        background: state.isFocused ? "#000000" : "",
        color: state.isFocused ? "#ffffff" : "",
      },
    }),
    menuList: (provided, state) => {
      return {
        ...provided,
        "& :first-child": {
          color: "#D8D8D8",
        },
      };
    },
  };

  // const getAllLangFilter = () => {
  //   var allLangFilter = [];
  //   for (let i = 0; i < languageList.length; i++) {
  //     let oRequest = {
  //       communityId: UUID,
  //       languageId: languageList[i].languageId,
  //     };
  //     API.post(URL.getGlobalFiltersForCommunity, oRequest).then(({ data }) => {
  //       allLangFilter.push(data.data);
  //     });
  //   }
  //   setAllLangFilter(allLangFilter);
  // };

  // useEffect(() => {
  //   getAllLangFilter();
  // }, []);

  // useEffect(() => {
  //   computeChatData(UUID);
  //   let Filters = {
  //     newdateFilters,
  //     newlocationFilters
  //   }
  //   let globalFilterObj = appendGlobalFilters(Filters)
  //   // let oRequest = {
  //   //     communityId: UUID,
  //   //     languageId: languageId,
  //   //   },

  //   // Code for Global Filter
  //   // END
  //     let oRequest = {
  //       communityId: UUID,
  //       languageId: languageId,
  //       roleId: roleId,
  //     },
  //     oReq = {
  //       communityId: UUID,
  //       globalFilters: globalFilterObj
  //     },
  //     requestOptions = { communityId: UUID, languageId: languageId },
  //     oCount = API.post(URL.getUserRegistrationAnalysisByChannelType, oReq),
  //     // oOverviewRequest = API.post(URL.getOperationalOverviewContent, oRequest),
  //     // oInbox = API.post(URL.getCaseListForInbox, requestOptions),
  //     oConfigFilter = {
  //       communityId: UUID,
  //       globalFilters: globalFilterObj
  //     },
  //     oConfigHeatMap = {
  //       communityId: UUID,
  //       globalFilters: globalFilterObj
  //     },
  //     oConfig = API.post(URL.getDashboardChartsData, oConfigFilter),
  //     oBubble = API.post(URL.getBubbleDashboardChartsData, {
  //       communityId: UUID,
  //       globalFilters: globalFilterObj
  //     }),
  //     oHeatmap = API.post(
  //       URL.getWeeklyDashboardChartDataChannelWise,
  //       oConfigHeatMap
  //     ),
  //     // ,ochannelUsageOnboarded = API.post(
  //     //   URL.getLastActive30Days,oReq),

  //     // oFireBaseData = API.get(DBURL, { isFirebase: true }),
  //     newOFireBaseData = API.get(newDBURL),

  //     ogetDayWiseUsersandReportedUser = API.post(
  //       URL.getDayWiseUsersandReportedUser,
  //       {
  //         communityId: UUID,
  //         month: "01",
  //         globalFilters: globalFilterObj,
  //         reportedUser: true,
  //         roleType: ["Applicant", "GuestUser", "Admin"],
  //         year: "2022",
  //       }
  //     )
  //     if (globalFilters) {
  //       let {
  //         dateFilter,
  //       } = globalFilters,
  //       oTempFilters = {},
  //         sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
  //           // .add(1, "days")
  //           .format("YYYY-MM-DD");
  //       let otherLanguages = allLangFilter.filter(
  //         (ol, i) => ol?.languageId !== languageId
  //       );
  //       if (dateFilter) {
  //         oTempFilters.dateFilter = {
  //           from: dateFilter.from + 'T00:00:00',
  //           to: sToDate+ 'T23:59:59',
  //         };
  //       }
  //       requestOptions.globalFilters = oTempFilters;
  //       oRequest.globalFilters = oTempFilters
  //     }

  //     oRequest.globalFilters = globalFilterObj;
  //     requestOptions.globalFilters = globalFilterObj;
  //     let ogetServiceUserDataChannelWise = API.post(URL.getServiceUserDataChannelWise,requestOptions)
  //     ,ogetUniqueUserDataChannelWise = API.post(URL.getUniqueUserDataChannelWise,requestOptions),
  //     oOverviewRequest = API.post(URL.getOverviewContentWithGlobalFilters, oRequest)
  //     Promise.all([
  //     oOverviewRequest,
  //     oCount,
  //     oConfig,
  //     oBubble,
  //     oHeatmap,
  //     ogetDayWiseUsersandReportedUser,
  //     newOFireBaseData,
  //     ogetServiceUserDataChannelWise,
  //     ogetUniqueUserDataChannelWise
  //   ])
  //     .then(
  //       ([
  //         overviewInfo,
  //         count,
  //         config,
  //         bubbledata,
  //         heatmapdata,
  //         getdaywiseusersandreporteduser,
  //         newOFireBaseDataRes,
  //         getServiceUserDataChannelWise,
  //         getUniqueUserDataChannelWise
  //       ]) => {
  //         setactiveMembers(newOFireBaseDataRes.data.user_usage.activeMembers);
  //         /*  */
  //         setMonthlyActiveMembers(newOFireBaseDataRes.data.user_usage.last30DaysActiveMembers)
  //         computechartsData(config, bubbledata, heatmapdata);

  //         let oOverView = overviewInfo.data.data ? overviewInfo.data.data : {};
  //         let counts = count.data.data ? count.data.data.channelCount : [];

  //         // new firebase api data
  //         let newCounts = newOFireBaseDataRes.data ? newOFireBaseDataRes.data: [];
  //         // let lastActive = channelUsageOnboarded.data ? channelUsageOnboarded.data : {};
  //         let tempArray = [],
  //           newTempArray = [],
  //           newModuleWise,
  //           nTotal = 0;
  //         if (Array.isArray(counts)) {
  //           counts.forEach((m) => {
  //             if (m.count) {
  //               tempArray.push({
  //                 logo: m.channelName.toLowerCase(),
  //                 title: `PEOPLE ON ${m.channelName.toUpperCase()}`,
  //                 count: m.count,
  //               });
  //             }
  //             nTotal += m.count;
  //           });
  //           if (oOverView.numberOfApplicantAndGuestUsers) {
  //             tempArray.push({
  //               logo: "mobileApp",
  //               title: `PEOPLE ON ${"mobileApp".toUpperCase()}`,
  //               count: oOverView.numberOfApplicantAndGuestUsers - nTotal,
  //             });
  //           }
  //         }

  //         if (Object.keys(newCounts).length > 0) {
  //           let mainArr = Object.keys(newCounts)

  //           if(mainArr.includes('bot_chitchat') == true && newCounts.bot_chitchat.monthlyModuleWiseUsage != 0){
  //             let arr = Object.keys(newCounts.bot_chitchat.monthlyModuleWiseUsage)
  //               arr && arr.forEach((m) => {
  //             newTempArray.push({
  //               logo: m.toLowerCase(),
  //               title: `PEOPLE ON ${m.toUpperCase()}`,
  //               count: newCounts.bot_chitchat.monthlyModuleWiseUsage[m],
  //             });
  //           })
  //           }else if(mainArr.includes('bot_chitchat') == false || newCounts.bot_chitchat.monthlyModuleWiseUsage == 0){
  //             let arr = ['FACEBOOK','TELEGRAM','WHATSAPP']
  //               arr && arr.forEach((m) => {
  //                 newTempArray.push({
  //                   logo: m.toLowerCase(),
  //                   title: `PEOPLE ON ${m.toUpperCase()}`,
  //                   count: 0
  //                 });
  //               })
  //           }

  //           let obj = {};
  //           let botUsageArr = Object.keys(newCounts.bot_usage.monthlyModuleWiseUsage)
  //           botUsageArr && botUsageArr.forEach((ele) =>{
  //             let d = Object.values(newCounts.bot_usage.monthlyModuleWiseUsage[ele])
  //             let sum = d.reduce((accumulator, value) => {
  //               return accumulator + value;
  //             }, 0);
  //             obj[ele] = sum;
  //           })

  //           newModuleWise = obj

  //           setNewmoduleWiseUsageData({
  //             "facebook": newModuleWise['facebook'] !== undefined ? newModuleWise['facebook']:0,
  //             "telegram": newModuleWise['telegram'] !== undefined ? newModuleWise['telegram']:0,
  //             "whatsapp": newModuleWise['whatsapp'] !== undefined ? newModuleWise['whatsapp']:0,
  //             "mobileApp": newCounts.user_usage.last30DaysActiveMembers
  //           })
  //         }

  //         let temp = [
  //           {
  //               "logo": "facebook",
  //               "title": "PEOPLE ON FACEBOOK",
  //               "count": getUniqueUserDataChannelWise.data.data.channelWiseUniqueUserMap.facebook
  //           },
  //           {
  //               "logo": "telegram",
  //               "title": "PEOPLE ON TELEGRAM",
  //               "count": getUniqueUserDataChannelWise.data.data.channelWiseUniqueUserMap.telegram
  //           },
  //           {
  //               "logo": "whatsapp",
  //               "title": "PEOPLE ON WHATSAPP",
  //               "count": getUniqueUserDataChannelWise.data.data.channelWiseUniqueUserMap.whatsapp
  //           },
  //           {
  //               "logo": "webapp",
  //               "title": "PEOPLE ON WEBAPP",
  //               "count": !(getUniqueUserDataChannelWise.data.data.channelWiseUniqueUserMap.webapp) ? 0:getUniqueUserDataChannelWise.data.data.channelWiseUniqueUserMap.webapp
  //           },
  //           {
  //               "logo": "mobileApp",
  //               "title": "PEOPLE ON MOBILEAPP",
  //               "count": getUniqueUserDataChannelWise.data.data.mobileAppUniqueUserMap.mobileapp
  //           }
  //       ]

  //         setNewChannelOnboarding(temp)
  //         setChannelOnboarding(tempArray);

  //         // previous code
  //         // if(modulewiseusagedata &&
  //         //   modulewiseusagedata.data &&
  //         //   modulewiseusagedata.data.data &&
  //         //   modulewiseusagedata.data.data.monthlyModuleWiseUsage &&
  //         //   lastactive30days &&
  //         //   lastactive30days.data &&
  //         //   lastactive30days.data.data
  //         //   ) {
  //         //   setmoduleWiseUsageData({
  //         //     ...modulewiseusagedata.data.data.monthlyModuleWiseUsage,
  //         //     'mobileApp' : lastactive30days.data.data
  //         //   })
  //         // } else {
  //         //   setmoduleWiseUsageData({
  //         //     facebook: 0,
  //         //     telegram: 0,
  //         //     whatsapp: 0,
  //         //     Mobileapp: 0
  //         //   })
  //         // }

  //         // let CasesInfoByUserRegistrationData = ogetCasesInfoByUserRegistrationData.data.data.caseServiceDetailsList ? ogetCasesInfoByUserRegistrationData.data.data.caseServiceDetailsList : {};
  //         /* counts */
  //         setTotalOnboarded(oOverView.numberOfApplicantAndGuestUsers);
  //         setTotalRegistered(oOverView.numberOfApplicants);
  //         setTotalReportedCases(oOverView.numberOfUsersWhoRaiseCase);

  //         setregUserCount(
  //           oOverView.registrationInfoAnalysis
  //             ? oOverView.registrationInfoAnalysis
  //             : []
  //         );

  //         let masterServiceList = getServiceUserDataChannelWise.data.data.masterServiceList
  //           let ocasesListAsPerChannel = getServiceUserDataChannelWise.data.data.casesListAsPerChannel
  //           let oChannelData = {
  //             "MobileApp":{},
  //             "Whatsapp":{},
  //             "Facebook":{},
  //             "Telegram":{},
  //           }
  //           masterServiceList.map(service => {
  //             for( let i in ocasesListAsPerChannel){

  //               if(i.includes(service.serviceId)){
  //                 let userArr = []
  //                 if(ocasesListAsPerChannel[i].length>0){
  //                   ocasesListAsPerChannel[i].map(user => {
  //                     if(user.userId)
  //                       userArr.push(user.userId)
  //                   })
  //                   if(i.includes('webapp'))
  //                   oChannelData["MobileApp"][service.name]  = _.uniq(userArr).length
  //                   if(i.includes('whatsapp'))
  //                   oChannelData["Whatsapp"][service.name]  = _.uniq(userArr).length
  //                   if(i.includes('telegram'))
  //                   oChannelData["Telegram"][service.name]  = _.uniq(userArr).length
  //                   if(i.includes('facebook'))
  //                   oChannelData["Facebook"][service.name]  = _.uniq(userArr).length
  //                 }
  //               }
  //             }
  //           })

  //           setchannelWiseCount(oChannelData);
  //         setLoading(false);
  //         console.timeEnd();
  //       }
  //     )
  //     .catch((e) => {
  //       setLoading(false);
  //     });
  // }, [UUID, languageId, DBURL, globalFilters, newdateFilters, newlocationFilters]);

  // useEffect(() => {
  //   if (regUserCount.length > 0) {
  //     setRegistrationInfoAnalysis();
  //   }
  // }, [regUserCount]);

  // const computechartsData = (config, bubbledata, heatmapdata) => {
  //   let aData = config.data.data || [];
  //   let yearData = [];
  //   let bubbleValue =
  //     bubbledata.data.data &&
  //     bubbledata.data.data.categoryWiseResponseData &&
  //     Object.keys(bubbledata.data.data.categoryWiseResponseData).length
  //       ? bubbledata.data.data.categoryWiseResponseData
  //       : null;
  //   setbubbleChart(bubbleValue);
  //   let heatmapValue =
  //     heatmapdata.data.data.weeklyData != null
  //       ? heatmapdata.data.data.weeklyData
  //       : [];
  //   setheatChart(heatmapValue);

  //   Object.keys(aData[0]).map((i, v) => {
  //     if (i != "socialChannels") {
  //       Object.keys(aData[0][i]).map((data, index) => {
  //         var obj = {};
  //         obj.label = data;
  //         obj.value = data;
  //         yearData.push(obj);
  //       });
  //     }
  //   });
  //   let yearDatalist = Object.values(
  //     yearData.reduce(
  //       (acc, cur) => Object.assign(acc, { [cur.label]: cur }),
  //       {}
  //     )
  //   );
  //   setchangeYear(yearDatalist[yearDatalist.length - 1]);

  //   setServiceData(aData);
  // };

  // const computeChatData = () => {
  //   let xaxis = [
  //     "Jan",
  //     "Feb",
  //     "Mar",
  //     "Apr",
  //     "May",
  //     "Jun",
  //     "Jul",
  //     "Aug",
  //     "Sep",
  //     "Oct",
  //     "Nov",
  //     "Dec",
  //   ]; //Object.keys(datePostObj);

  //   let seriesData = [
  //     {
  //       name: "New Users",
  //       data: [10, 8, 12, 5, 10, 15, 7, 0, 0, 0, 0, 0],
  //     },
  //     {
  //       name: "Existing Users",
  //       data: [6, 3, 7, 3, 6, 5, 4, 0, 0, 0, 0, 0],
  //     },
  //   ];

  //   let oChartConf = lineConfig(seriesData, xaxis, t("User Engagement"));
  // };

  // const calculateChannelWiseCount = (tempchartname) => {

  //   if (channelWiseCount) {
  //     let oData = {},
  //       nTotal = 0,
  //       aLables = [],
  //       oColumns = [],
  //       aDrillDown = [],
  //       oDrillDown = {};
  //     for (let i in channelWiseCount) {
  //       oDrillDown[i] = [];
  //       if (channelWiseCount[i]) {
  //         let nCount = 0;
  //         for (let k in channelWiseCount[i]) {
  //           nTotal += channelWiseCount[i][k];
  //           nCount += channelWiseCount[i][k];
  //           oDrillDown[i].push([k, channelWiseCount[i][k]]);
  //         }
  //         oData[i] = nCount;
  //       }
  //       aLables.push(i);

  //     }
  //     let colors = ["#38A889","#7F7F7F","#FFBF00","#ED7D32"]
  //     for (let y in aLables) {
  //       let nCount = parseInt(oData[aLables[y]]),
  //         nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
  //       oColumns.push({
  //         name: aLables[y],
  //         count: nCount,
  //         y: nPer * 1,
  //         percent: nPer,
  //         // size: '20%',
  //         // innerSize: '60%',
  //         drilldown: oDrillDown[aLables[y]].length ? aLables[y] : false,
  //         color: colors[y],
  //         dataLabels: {
  //           color: colors[y],
  //           textOutline: "none",
  //         },

  //       });
  //       aDrillDown.push({
  //         name: aLables[y],
  //         id: aLables[y],
  //         data: oDrillDown[aLables[y]],
  //       });
  //     }

  //     // let oChartConf = drilldownConfig(
  //     //   t(tempchartname),
  //     //   [{ name: t("Services"), data: oColumns }],
  //     //   aDrillDown
  //     // );
  //     let oChartConf = pieConf(

  //       // [{ name: t("Services"), data: oColumns }],
  //       oColumns,
  //       t(tempchartname),
  //       aDrillDown
  //     );
  //     return oChartConf;
  //   }
  //   return null;
  // };

  // const toggleChannelChart = (p_isPercent) => {
  //   let aData = hChartChannel.current.chart.series[0].options.data,
  //     sName = hChartChannel.current.chart.series[0].options.name;
  //   if (sName !== t("Services")) {
  //     return;
  //   }
  //   if (p_isPercent) {
  //     aData = aData.map((e) => {
  //       return { ...e, y: e.percent * 1 };
  //     });
  //     hChartChannel.current.chart.series[0].setData(aData);
  //     hChartChannel.current.chart.update({
  //       plotOptions: {
  //         pie: {
  //           dataLabels: {
  //             format: "{point.y:.0f} %",
  //           },
  //           series:{
  //             allowPointSelect:true,
  //             size: '20%',
  //             innerSize:'50%',
  //           }

  //         },
  //       },
  //       tooltip: {
  //         formatter: function () {
  //           return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
  //           },
  //           shared: true
  //       }
  //     });
  //   } else {
  //     aData = aData.map((e) => {
  //       return { ...e, y: e.count * 1 };
  //     });
  //     hChartChannel.current.chart.update({
  //       plotOptions: {
  //         pie: {
  //           dataLabels: {
  //             format: "{point.y}",
  //           },
  //           series:{
  //             allowPointSelect:true,
  //             size: '20%',
  //             innerSize:'50%',
  //           }
  //         },
  //       },
  //       tooltip: {
  //         formatter: function () {
  //           return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><br/>`;
  //           },
  //           shared: true
  //       }
  //     });
  //     hChartChannel.current.chart.series[0].setData(aData);
  //   }
  // };
  // const genrateRandomMins = (p_data) => {
  //   return p_data.map((e) => {
  //     return {
  //       ...e,
  //       count: Math.round(Math.random(0, 1) * 100),
  //     };
  //   });
  // };

  // const computeUserInfoData = (data) => {
  //   let oChannel = {},
  //     { numberOfApplicants, channelSpecificUserCount } = data,
  //     nTempCounter = 0;
  //   (channelSpecificUserCount || []).forEach(
  //     ({ channelName, channelCount }) => {
  //       nTempCounter += channelCount;
  //       oChannel[channelName] = (oChannel[channelName] || 0) + channelCount;
  //     }
  //   );
  //   oChannel["MobileApp"] = numberOfApplicants - nTempCounter;
  //   setregistrationCountsByChannel(oChannel);
  // };

  // const computeRegUserData = (answerCount) => {
  //   let aData = [],
  //     nTotal = 0;

  //   for (const iterator in answerCount) {
  //     aData.push({ name: iterator, val: answerCount[iterator] });
  //     nTotal = nTotal + answerCount[iterator];
  //   }

  //   return { aData, nTotal };
  // };

  // const setRegistrationInfoAnalysis = () => {
  //   let aData = [];
  //   regUserCount.map(({ answerCount, name, questionName }) => {
  //     let oTemp = {};
  //     if (answerCount && Object.keys(answerCount).length > 0) {
  //       oTemp = computeRegUserData(answerCount);
  //       oTemp = Object.assign(oTemp, {
  //         name: questionName,
  //       });
  //       aData.push(oTemp);
  //     }
  //   });
  //   setaRegInfoCharts(aData);
  // };

  // const computeServiceAnalysisData = (data) => {
  //   let { totalResponseCountByCommunityId, serviceCount } = data,
  //     oServiceAnalysis = {};
  //   serviceCount.forEach(({ caseStatusSpecificCount, channelSpecficCount }) => {
  //     caseStatusSpecificCount.forEach(({ caseStatus, count }) => {
  //       if (!oServiceAnalysis[caseStatus]) {
  //         oServiceAnalysis[caseStatus] = { total: 0, channels: {} };
  //       }
  //       oServiceAnalysis[caseStatus].total += count;
  //     });
  //     channelSpecficCount.forEach(
  //       ({ caseStatusSpecificCount, channelName }) => {
  //         caseStatusSpecificCount.forEach(({ caseStatus, count }) => {
  //           oServiceAnalysis[caseStatus].channels[channelName] =
  //             (oServiceAnalysis[caseStatus].channels[channelName] || 0) + count;
  //         });
  //       }
  //     );
  //   });
  //   for (let i in oServiceAnalysis) {
  //     let { total, channels } = oServiceAnalysis[i],
  //       nCounter = 0;
  //     for (let j in channels) {
  //       nCounter += channels[j];
  //     }
  //     oServiceAnalysis[i].channels["MobileApp"] = total - nCounter;
  //   }
  //   setserviceAnalysisData(oServiceAnalysis);
  // };

  // const computeRegistration = (data) => {
  //   if (serviceData.length && serviceData[0].registrationvsregistration) {
  //     let xaxis = Object.keys(serviceData[0].registrationvsregistration);
  //     let arraytemp = [];
  //     var chartData = {};

  //     Object.keys(serviceData[0].registrationvsregistration).map((i, v) => {
  //       if (!chartData[i]) {
  //         chartData[i] = {
  //           categories: [],
  //           series: {

  //           },
  //         };
  //       }

  //       Object.keys(serviceData[0].registrationvsregistration[i]).map(
  //         (j, k) => {
  //           chartData[i].categories.push(j);
  //           serviceData[0].registrationvsregistration[i][j].map((a, b) => {
  //             Object.keys(a).map((h, l) => {
  //               if (!chartData[i].series[h]) {
  //                 chartData[i].series[h] = [];
  //               }
  //             });
  //           });
  //         }
  //       );

  //       Object.keys(serviceData[0].registrationvsregistration[i]).map(
  //         (l, k) => {
  //           serviceData[0].registrationvsregistration[i][l].map((a, b) => {
  //             Object.keys(a).map((h, m) => {
  //               chartData[i].series[h].push(a[h]);
  //             });
  //           });
  //         }
  //       );
  //     });

  //     var tempYear = data != undefined && data != "" ? data : changeYear.label;
  //     let colors = ["#006969", "#009292"];
  //     Object.keys(chartData[tempYear].series).map((i, v) => {
  //       var obj = {};
  //       if (i == "registrationCount") {
  //         obj.name = "Registration";
  //       } else if (i == "reportedCount") {
  //         obj.name = "Issue Reported";
  //       } else {
  //         obj.name = i;
  //       }

  //       obj.color = colors[v];
  //       obj.data = chartData[tempYear].series[i];
  //       arraytemp.push(obj);
  //     });

  //     let oChartConf2 = columnConfig(
  //       "column",
  //       arraytemp,
  //       chartData[tempYear].categories,
  //       t("Registration Vs Issue Reported")
  //     );
  //     oChartConf2.tooltip.enabled = true;
  //     oChartConf2.plotOptions.column.dataLabels.enabled = false;
  //     oChartConf2.legend.enabled = true;
  //     return oChartConf2;
  //   }
  //   return null;
  // };

  useEffect(() => {
    // defaultApplyFilter()
    //dispatch(setFilterData(null))
    callAvgSessionTime();
    const handleScroll = () => {
      setIsBannerImg(window.scrollY > 150);
    };

    window.addEventListener("scroll", handleScroll);

    return () => {
      dispatch(setFilterData(null));
      window.removeEventListener("scroll", handleScroll);
    };
  }, []);

  const callAvgSessionTime = async () => {
    const response = await fetch(
      `${final_config.databaseURL}/${UUID}/sturctured_data.json`
    );
    const moduleHits = await response.json();
    setactiveMembers(moduleHits?.user_usage?.activeMembers);
    setMonthlyActiveMembers(moduleHits?.user_usage?.last30DaysActiveMembers);
    setAverageSessionTime(moduleHits?.user_usage?.averageSessionDuration);
  };

  useEffect(() => {
    if (isFirstRender.current) {
      isFirstRender.current = false;
    } else {
      if (globalFilters) {
        let {
          dateFilter,
          registrationInfoFilter,
          serviceFilters,
          nearmeFilters,
          locationFilters,
          caseStatusFilter,
          dataSourceFilter,
        } = globalFilters;

        let advancedFilterGlobalLevel = {};
        let oTempFilters = {};

        let otherLanguages = allLangFilter.filter(
          (ol, i) => ol?.languageId !== languageId
        );

        if (registrationInfoFilter) {
          let formattedregisrationarr = filterRegWithDep(
            registrationInfoFilter
          );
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

                let filteredglobalreg = (
                  registrationQuestionsFilters || []
                ).map((e) => {
                  return e.questionList[0];
                });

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
        if (serviceFilters) {
          let service1 = [...serviceFilters];

          // oTempFilters.serviceFilters
          let formattedservicearr = filterServiceDataMap(serviceFilters);

          let selectedServiceArr = [...formattedservicearr];
          let serviceotherlang = [];
          selectedServiceArr.forEach((serv) => {
            let {
              leveloneQuestionId,
              levelzeroServiceid,
              option,
              optionIndex,
              parentid,
              questionId,
              serviceId,
            } = serv;
            otherLanguages.forEach((element) => {
              if (element !== null) {
                let { serviceFilters } = element;
                serviceFilters.forEach((ele) => {
                  let { serviceQuestions } = ele;
                  let servobjid = serviceQuestions.find(
                    (s) => s.serviceId == levelzeroServiceid
                  );
                  // let servid = servobjid.serviceId
                  if (servobjid) {
                    serviceQuestions.forEach((sq) => {
                      let { questionnaire } = sq;
                      let levelonequesobj = questionnaire.find(
                        (qtn) => qtn.id == leveloneQuestionId
                      );
                      // let levelonequesid = levelonequesobj.id

                      if (levelonequesobj) {
                        const checkdeplist = (depquesobj) => {
                          depquesobj.forEach((dep) => {
                            if (dep.subQuestionId == questionId) {
                              let optionsel = dep.optionMap[optionIndex];

                              let duplicatefound = serviceotherlang.find(
                                (o) =>
                                  o.option == option &&
                                  o.leveloneQuestionId == leveloneQuestionId &&
                                  o.levelzeroServiceid == levelzeroServiceid
                              );
                              if (!duplicatefound) {
                                serviceotherlang.push({
                                  ...serv,
                                  option: optionsel,
                                });
                              }
                            } else if (
                              dep.dependentQuestionsList &&
                              dep.dependentQuestionsList.length
                            ) {
                              checkdeplist(dep.dependentQuestionsList);
                            }
                          });
                        };
                        if (
                          questionId !== levelonequesobj.subQuestionId &&
                          levelonequesobj.dependentQuestionsList &&
                          levelonequesobj.dependentQuestionsList.length
                        ) {
                          checkdeplist(levelonequesobj.dependentQuestionsList);
                        }
                      }
                    });
                  }
                });
              }
            });
          });

          let alllangcombinearr = [...selectedServiceArr, ...serviceotherlang];

          let formattedArr = alllangcombinearr.map((o) => {
            return {
              option: o.option,
              questionId: o.leveloneQuestionId,
              serviceId: o.levelzeroServiceid,
            };
          });
          oTempFilters.serviceFilters = formattedArr;
          // this.setState({
          //   loading: false,
          // });
          // return
        }

        if (nearmeFilters && nearmeFilters.length) {
          oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
        }
        if (locationFilters && locationFilters.length) {
          oTempFilters.locationFilters =
            computeLocationFilters(locationFilters);
        }
        if (caseStatusFilter && caseStatusFilter.length) {
          oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
        }

        if (dataSourceFilter) {
          oTempFilters.dataSourceFilter = dataSourceFilter;
        }
        advancedFilterGlobalLevel = oTempFilters;
        setGlobalLevelAdvanceFilter(oTempFilters);

        if (Object.keys(advancedFilterGlobalLevel).length > 0) {
          let registrationBasedFilterNewFormat =
            RoleManagementUtils.transformFilterData(
              advancedFilterGlobalLevel,
              false
            );
          advancedFilterGlobalLevel["userRegistrationFilterData"] = {
            userRegQuestionOptionData: registrationBasedFilterNewFormat,
          };
          setUpdateRegistration({
            ...advancedFilterGlobalLevel,
          });
        } else {
          setUpdateRegistration({});
        }
      }
    }
  }, [globalFilters]);

  const toggleModal = useCallback(() => {
    setfilterModal((prev) => !prev);
  }, []);

  useEffect(() => {
    let oRequest = {
        id: UUID,
      },
      oCountryRequest = {
        communityId: UUID,
        levelId: 1,
        roleId: roleId,
        isDefaultFilters: true,
      },
      oMapIndicatorObjList = {
        communityId: UUID,
      };

    let oComDetails = API.post(URL.getCommunityAndBranding, oRequest),
      ogetMasterCountry = API.post(
        URL.getMasterCountryByCommunityIDandLevelIdandIso,
        oCountryRequest
      );
    Promise.all([ogetMasterCountry, oComDetails])
      .then(
        ([
          MasterCountry,
          communityDetails,
          /* languageList, */ communityTypeList /* , brandingDetails */,
        ]) => {
          let oData = communityDetails.data.data,
            {
              latitude,
              longitude,
              locationMappedCommunity,
              communityBranding,
            } = oData;

          if (communityBranding) {
            let aBrandingDetails = communityBranding.brandingDetails;
            setPartnerLogo(aBrandingDetails[3] ? aBrandingDetails[3].icon : "");
            setBannerImg(aBrandingDetails[4] ? aBrandingDetails[4].icon : "");
            setCountryEmblem(
              aBrandingDetails[5] ? aBrandingDetails[5].icon : ""
            );
            setReportLogo(aBrandingDetails[6] ? aBrandingDetails[6].icon : "");
          }
          if (
            MasterCountry &&
            MasterCountry.data &&
            Array.isArray(MasterCountry.data.data)
          ) {
            setdatacountryaliasname(
              MasterCountry.data.data[0].countryaliasname
            );
            let tempList = [];
            MasterCountry.data.data.forEach((e) => {
              if (e.countryname !== "World") {
                tempList.push({
                  value: e.countryid,
                  label: e.countryname,
                  obj: e,
                });
              }
            });

            setmasterCountryList(tempList);
            setIsoCode(tempList[0].obj.countryisocode);
            setselectedCountry(tempList[0]);
          }
        }
      )
      .catch((e) => {
        showAlert();
      });
    // document
    //   .querySelector(".nationalpdfmaindiv")
    //   .addEventListener("wheel", myFunction);
  }, [UUID]);

  useEffect(() => {
    if (
      Object.keys(selectedCountry).length > 0 &&
      selectedProvince.value == "Select"
    ) {
      setmasterDistrictList([]);

      let oRequest = {
        communityId: UUID,
        countryId: selectedCountry.value,
        levelId: 2,
        countryname: selectedCountry.obj.countryname,
        roleId: roleId,
        isDefaultFilters: true,
      };
      // ogetMasterProvince = API.post(
      //   URL.getMasterProvinceByCountryId,
      //   oRequest
      // );

      API.post(URL.getMasterProvinceByCommunityIDandLevelIdandIso, oRequest)
        .then((res) => {
          if (res && res.data && Array.isArray(res.data.data)) {
            let tempList = [];
            res.data.data.forEach((e) => {
              tempList.push({
                value: e.provinceid,
                label: t(e.provincename),
                obj: e,
              });
            });

            setmasterProvinceList(tempList);
            if (tempList.length === 1) {
              setselectedProvince(tempList[0]);
            }
          }
          // setLoading(false);
        })

        .catch((e) => {
          // setLoading(false);
        });
    }
  }, [selectedCountry]);

  useEffect(() => {
    setselectedDistrict({
      value: "Select",
      label: t("Please select district"),
    });
    setmasterDistrictList([]);
    if (
      Object.keys(selectedCountry).length > 0 &&
      Object.keys(selectedProvince).length > 0 &&
      selectedProvince.value !== "Select" &&
      selectedDistrict.value == "Select"
    ) {
      // setselectedDistrict({ value: "Select", label: "Please select district" });
      let oRequest = {
        communityId: UUID,
        countryId: selectedCountry.obj.countryid,
        provinceId: selectedProvince.obj.provinceid,
        provincename: selectedProvince.obj.provincename,
        roleId: roleId,
        isDefaultFilters: true,
      };
      API.post(URL.getMasterDistrictCommunitywise, oRequest)
        .then((res) => {
          if (res && res.data && Array.isArray(res.data.data)) {
            let tempList = [];
            res.data.data.forEach((e) => {
              tempList.push({
                value: e.districtid,
                label: t(e.districtname),
                obj: e,
              });
            });
            setmasterDistrictList(tempList);
          }
          // setLoading(false);
        })
        .catch((e) => {
          // setLoading(false);
          console.log(e);
        });
    }
  }, [selectedProvince]);

  useEffect(() => {
    if (
      (globalLevelAdvanceFilter !== null &&
        Object.keys(globalLevelAdvanceFilter).length > 0) ||
      selectedProvince.value != "Select" ||
      selectedDistrict.value != "Select" ||
      fromDate ||
      toDate
    ) {
      applyFilter();
    } else {
      defaultApplyFilter();
    }
  }, [globalLevelAdvanceFilter]);

  const applyFilter = () => {
    let cummulativePayload;
    let linelistPayload;
    let startOfMonth = moment(fromDate).format("YYYY-MM-DD");

    let endOfMonth = moment(toDate).format("YYYY-MM-DD");

    linelistPayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      locationFilters: {
        country:
          selectedProvince.value !== "Select"
            ? selectedCountry.obj.countryaliasname
            : null,
        province:
          selectedProvince.value !== "Select"
            ? selectedProvince.obj.provincealiasname
            : null,
        district:
          selectedDistrict.value !== "Select"
            ? selectedDistrict.obj.districtaliasname
            : null,
      },
      dateFilter:
        fromDate !== "" && toDate !== ""
          ? { from: startOfMonth + "T00:00:00", to: endOfMonth + "T23:59:59" }
          : null,
      roleId: roleId,
      isDefaultFilters: false,
      roleType: ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      ...globalLevelAdvanceFilter,
    };

    cummulativePayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      locationFilters: {
        country:
          selectedProvince.value !== "Select"
            ? selectedCountry.obj.countryaliasname
            : null,
        province:
          selectedProvince.value !== "Select"
            ? selectedProvince.obj.provincealiasname
            : null,
        district:
          selectedDistrict.value !== "Select"
            ? selectedDistrict.obj.districtaliasname
            : null,
      },
      dateFilter:
        fromDate !== "" && toDate !== ""
          ? { from: startOfMonth + "T00:00:00", to: endOfMonth + "T00:00:00" }
          : null,
      roleId: roleId,
      isDefaultFilters: false,
      ...globalLevelAdvanceFilter,
      ...updateRegistration,
    };

    setRequestPayload(linelistPayload);
    if (Object.keys(cummulativePayload).length > 0) {
      let oReqCountryData = API.post(
        URL.getCumulativeAndMonthWise,
        cummulativePayload
      );
      // take here
      setLoading(true);

      Promise.all([oReqCountryData]).then(([oCountryDataRes]) => {
        let countryResponse =
          oCountryDataRes && oCountryDataRes.data.data
            ? oCountryDataRes.data.data.getPDFDataByCommunityIdData
              ? oCountryDataRes.data.data.getPDFDataByCommunityIdData
              : oCountryDataRes.data.data
            : [];
        if (Object.keys(countryResponse).length > 0) {
          setgrpahData(countryResponse);
          // setLoading(false);
        }
        setLoading(false);
      });
    }
  };

  const defaultApplyFilter = (setCountryDetail) => {
    let cummulativePayload;
    let linelistPayload;
    linelistPayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      roleType: ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      roleId: roleId,
      isDefaultFilters: true,
    };

    cummulativePayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      roleId: roleId,
      isDefaultFilters: true,
      locationFilters: {},
    };

    setRequestPayload(linelistPayload);
    if (Object.keys(cummulativePayload).length > 0) {
      let oReqCountryData = API.post(
        URL.getCumulativeAndMonthWise,
        cummulativePayload
      );
      // take here
      setLoading(true);
      Promise.all([oReqCountryData]).then(([oCountryDataRes]) => {
        let countryResponse =
          oCountryDataRes && oCountryDataRes.data.data
            ? oCountryDataRes.data.data.getPDFDataByCommunityIdData
              ? oCountryDataRes.data.data.getPDFDataByCommunityIdData
              : oCountryDataRes.data.data
            : [];

        if (Object.keys(countryResponse).length > 0) {
          setgrpahData(countryResponse);
          // setLoading(false);
        }
        setLoading(false);
      });
    }
  };

  useEffect(() => {
    if (Object.keys(graphData).length > 0) {
      const startOfMonth = moment(fromDate)
        .startOf("month")
        .format("YYYY-MM-DD hh:mm");

      const endOfMonth = moment(fromDate)
        .endOf("month")
        .format("YYYY-MM-DD hh:mm");

      setshowOverAllPercent(
        (totalReports(graphData.overviewStats.totalCaseResolvedIndicatorWise) /
          totalReports(graphData.overviewStats.totalCaseRaisedIndicatorWise)) *
          100 >
          0
          ? (totalReports(
              graphData.overviewStats.totalCaseResolvedIndicatorWise
            ) /
              totalReports(
                graphData.overviewStats.totalCaseRaisedIndicatorWise
              )) *
              100
          : //.toFixed(2)
            (totalReports(
              graphData.overviewStats.totalCaseResolvedIndicatorWise
            ) /
              totalReports(
                graphData.overviewStats.totalCaseRaisedIndicatorWise
              )) *
              100
      );

      setshowMonthyOverAllPercent(
        (graphData.overviewStatsForCurrentMonth.totalCaseResolved /
          graphData.overviewStatsForCurrentMonth.totalCaseRaised) *
          100 >
          0
          ? (graphData.overviewStatsForCurrentMonth.totalCaseResolved /
              graphData.overviewStatsForCurrentMonth.totalCaseRaised) *
              100
          : //.toFixed(2)
            (graphData.overviewStatsForCurrentMonth.totalCaseResolved /
              graphData.overviewStatsForCurrentMonth.totalCaseRaised) *
              100
      );

      if (toDate != "") {
        setshowStartDate(moment(fromDate).format("DD-MMM-YYYY"));
        setshowEndDate(moment(toDate).format("DD-MMM-YYYY"));
      }
    }
  }, [graphData, fromDate, toDate]);

  let dateRange = (startDate, endDate) => {
    if (endDate != "") {
      let d1, d2, range;
      d1 = moment(startDate).format("DD.MM.YYYY");
      d2 = moment(endDate).format("DD.MM.YYYY");
      var startDate = moment(d1, "DD.MM.YYYY");
      var endDate = moment(d2, "DD.MM.YYYY");

      range = endDate.diff(startDate, "days");
      return range;
    } else {
      const startOfMonth = moment(new Date())
        .startOf("month")
        .format("DD.MM.YYYY");

      let l1 = moment(startOfMonth, "DD.MM.YYYY");

      let endodMonth = moment(new Date()).format("DD.MM.YYYY");

      let l2 = moment(endodMonth, "DD.MM.YYYY");
      let initialRange = l2.diff(l1, "days");
      return initialRange;
    }
  };

  const resetFilter = () => {
    if (fromDate !== "" || toDate !== "") {
      setfromDate("");
      settoDate("");
    }
    if (selectedProvince.value !== "Select") {
      setselectedProvince({
        value: "Select",
        label: t("Please select province"),
        obj: "",
      });
    }
    dispatch(setFilterData(null));
    setGlobalLevelAdvanceFilter({});
    defaultApplyFilter(selectedCountry);
  };

  const cummulativeNumbers = (objOne, objTwo) => {
    const currentDate = Object.values(objOne).reduce((a, b) => a + b, 0);
    const backDatedDate = Object.values(objTwo).reduce((a, b) => a + b, 0);
    if (currentDate == 0 || backDatedDate == 0) {
      return 0;
    } else {
      let percent = ((currentDate - backDatedDate) / backDatedDate) * 100;

      return Math.round(percent) < -100 ? -100 : Math.round(percent);
    }
  };

  const totalPeopleCommulative = (objOne, objTwo) => {
    const currentDate = objOne;
    const backDatedDate = objTwo;

    if (currentDate == 0 || backDatedDate == 0) {
      return 0;
    } else {
      let percent = ((currentDate - backDatedDate) / backDatedDate) * 100;
      return Math.round(percent) > 100 ? 100 : Math.round(percent);
    }
  };

  const totalReports = (obj) => {
    return Object.values(obj).reduce((a, b) => a + b, 0);
  };

  const filterApplied = useCallback((flag) => {
    setfilterAppliedFlag(flag);
  }, []);

  const renderTooltip = (props) => (
    <Tooltip id="button-tooltip" {...props}>
      {props}
    </Tooltip>
  );

  return (
    <>
      {/* <Loader isLoading={loading} /> */}
      <PdfLoader isLoading={loading} />
      <div className="headerselectionmaindiv ">
        {/* <div className={((fromDate == "" && toDate == ""))||
        ((fromDate != "" && toDate != "")) ? "headerselectiondiv" : "fullheight headerselectiondiv"}>
        </div> */}
        {bannerImg ? (
          <img
            className={
              (fromDate == "" &&
                toDate == "" &&
                Object.keys(graphData).length > 0) ||
              (fromDate != "" &&
                toDate != "" &&
                Object.keys(graphData).length > 0)
                ? "banner-img"
                : "fullheight banner-img"
            }
            style={{
              backgroundImage: `linear-gradient(0deg, rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5)), url(${bannerImg})`,
            }}
            //src={bannerImg}
          />
        ) : (
          <div className="banner-img"></div>
        )}
        <div
          className={
            (fromDate == "" && toDate == "" && isoCode !== "") ||
            (fromDate != "" && toDate != "" && isoCode !== "")
              ? isoCode
              : "fullheight " + isoCode
          }
        ></div>
        <div
          className="row mx-0px selectddholder"
          style={{
            backgroundImage: isbannerImg
              ? `linear-gradient(0deg, rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5)), url(${bannerImg})`
              : "",
          }}
        >
          <div className="firstchild">
            <div className="col cummulativeBox">
              <p className="headerdropdowntitle">{t("Country")}</p>

              <Select
                className="selectDropdown selectDropdownCountry"
                name="Country"
                placeholder={t("Country")}
                options={masterCountryList}
                isDisabled={true}
                styles={customStyles}
                // options={[{ value: "Select", label: "Please select country" },
                // ...masterCountryList]}
                value={selectedCountry}
                onChange={(e) => setselectedCountry(e)}
              />
            </div>
            <div className="col cummulativeBox">
              <p className="headerdropdowntitle">{t("Province")}</p>
              <Select
                name="Province"
                className="selectDropdown selectDropdownCLM"
                type="multiple"
                placeholder={t("Province")}
                isDisabled={masterProvinceList.length === 1}
                value={selectedProvince}
                styles={customStyles}
                onChange={(e) => setselectedProvince(e)}
                options={[
                  {
                    value: "Select",
                    label: t("Please select province"),
                    isDisabled: true,
                    color: "#0052CC",
                  },
                  ...masterProvinceList,
                ]}
              />
            </div>
            <div className="col cummulativeBox">
              <p className="headerdropdowntitle">{t("District")}</p>
              <Select
                className="selectDropdown selectDropdownCLM"
                name="District"
                placeholder={t("District")}
                value={selectedDistrict}
                styles={customStyles}
                onChange={(e) => setselectedDistrict(e)}
                options={[
                  {
                    value: "Select",
                    label: t("Please select district"),
                    isDisabled: true,
                    color: "#0052CC",
                  },
                  ...masterDistrictList,
                ]}
              />
            </div>
            <div className="col cummulativeBox">
              <div className="resetFilterWrapper">
                <p className="headerdropdowntitle">{t("From")}</p>
              </div>
              <Form.Control
                className="dateInput"
                type="date"
                name="fromdate"
                placeholder="MM/DD/YYYY"
                max={moment(new Date()).format("YYYY-MM-DD")}
                value={fromDate}
                onChange={({ target }) => {
                  setfromDate(target.value);
                }}
              />
            </div>
            {fromDate !== "" ? (
              <div className="col cummulativeBox">
                <div className="resetFilterWrapper">
                  <p className="headerdropdowntitle">{t("To")}</p>
                </div>

                <Form.Control
                  className={
                    toDate == "" ? "errorMsginput dateInput" : "dateInput"
                  }
                  type="date"
                  name="todate"
                  value={toDate}
                  min={fromDate}
                  max={moment(new Date()).format("YYYY-MM-DD")}
                  onChange={({ target }) => {
                    settoDate(target.value);
                  }}
                />
              </div>
            ) : (
              ""
            )}
            {/* {selectedProvince.value !== "Select" ||
            selectedDistrict.value !== "Select" ||
            (fromDate !== "" && toDate !== "") ||
            (globalFilters !== null &&
              (globalFilters?.registrationInfoFilter !== null ||
                globalFilters?.nearmeFilters !== null ||
                globalFilters?.caseStatusFilter !== null)) ? (
              <div className="col d-flex align-items-center justify-content-between applyresetContainer">
                <div
                  className="applyFilterContainer"
                  onClick={() => {
                    applyFilter();
                  }}
                >
                  <Button className="applyFilterButton">
                    <i className="fas fa-filter"></i>
                    <span>{t("Apply")}</span>
                  </Button>
                </div>

                <div
                  className="resetFilterContainer"
                  onClick={() => resetFilter()}
                >
                  <Button id="resetFilter" className="resetFilterButton">
                    <i className="fas fa-sync-alt"></i>
                    <span>{t("Reset")}</span>
                  </Button>
                </div>
              </div>
            ) : (
              ""
            )} */}
          </div>

          <div className="secondchild col-12 hide">
            <Button
              outline
              color="light"
              className={
                filterAppliedFlag
                  ? "filterapplied ml-1 filterBtn dexcelbtn advancedFilter"
                  : "ml-1 filterBtn dexcelbtn advancedFilter"
              }
              onClick={(e) => {
                toggleModal();
              }}
            >
              <i className={`nav-icon fa fa-filter`}></i>
              <Trans>Advanced Filters</Trans>
            </Button>
            <GlobalFIlter
              filterApplied={filterApplied}
              isOpen={filterModal}
              toggleModal={toggleModal}
              hideClearButton={true}
            />
          </div>
        </div>
        <div className="row mx-0px">
          <div className="secondchild col-6 advancefilterleftbtndiv">
            {/* <Button
                outline
                color="light"
                className={
                  filterAppliedFlag
                    ? "filterapplied ml-1 filterBtn dexcelbtn advancedFilter"
                    : "ml-1 filterBtn dexcelbtn advancedFilter"
                }
                onClick={(e) => {
                  toggleModal();
                }}
              >
                <i className={`nav-icon fa fa-solid fa-redo`}></i>
                <Trans>Sync Dashboard</Trans>
              </Button>
              <p className="lastupdatedstatus mb-0">Last updated on: 28 Sept 2023</p>
              <GlobalFIlter
                filterApplied={filterApplied}
                isOpen={filterModal}
                toggleModal={toggleModal}
                hideClearButton={true}
              /> */}
          </div>
          <div className="secondchild col-6 advancefilterrightbtndiv">
            <div className="rightdiv">
              <Button
                outline
                color="light"
                className={
                  filterAppliedFlag
                    ? "filterapplied ml-1 filterBtn dexcelbtn advancedFilter"
                    : "ml-1 filterBtn dexcelbtn advancedFilter"
                }
                onClick={(e) => {
                  toggleModal();
                }}
              >
                <i className={`nav-icon fa fa-plus mr-1`}></i>
                <Trans>Advance Filters</Trans>
              </Button>
              <Button
                outline
                color="light"
                className="ml-1 filterBtn dexcelbtn advancedFilter"
                onClick={() => resetFilter()}
              >
                <Trans>Reset</Trans>
              </Button>

              <Button
                outline
                color="light"
                className="ml-1 filterBtn dexcelbtn advancedFilter"
                onClick={() => {
                  applyFilter();
                }}
              >
                <Trans>Apply</Trans>
              </Button>
            </div>
          </div>
        </div>
        <div className="row mx-0px selectborderdiv"></div>
      </div>
      <div className="row mx-0px statboxholder">
        <div className="col-12">
          <p className="headerdropdowntitle">{t("Cumulative")}</p>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            <div className="statboxtopsection">
              <div className="row">
                <div className="col-9">
                  <p className="headerdropdowntitle fw-500">
                    {isOperational
                      ? t("TOTAL DOWNLOADS")
                      : t("TOTAL PEOPLE ENGAGED")}
                  </p>
                </div>
                <div className="col-2 tooltipdivmain">
                  <OverlayTrigger
                    placement="bottom"
                    delay={{ show: 250, hide: 400 }}
                    overlay={renderTooltip(
                      t(
                        "Total number of downloads of the mobile version of the OneImpact application"
                      )
                    )}
                  >
                    <i className="fas fa-info-circle"></i>
                  </OverlayTrigger>
                </div>
              </div>
              <div className="row">
                <div className="col-12">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStats.numberOfApplicantAndGuestUsers
                      : "0"}
                  </p>
                  <div className="statbtmicon">
                    <i className="fas fa-users"></i>
                  </div>
                </div>
              </div>
            </div>
            <div className="statboxbottomsection">
              <div className="row">
                <div className="col-12">
                  <p className="statsmonth">
                    {toDate == ""
                      ? todaysDate
                      : showStartDate + " - " + showEndDate}
                    {/* {toDate != "" ? "Selected period" : ""} */}
                  </p>
                </div>
              </div>
              <div className="row">
                <div className="col-4">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStatsForCurrentMonth
                          .numberOfApplicantAndGuestUsers
                      : "0"}
                  </p>
                </div>
                <div className="col-8 statpercentholdermain">
                  <p className="statpercentage">
                    {Object.keys(graphData).length > 0 ? (
                      <span
                        className={
                          totalPeopleCommulative(
                            graphData.overviewStatsForCurrentMonth
                              .numberOfApplicantAndGuestUsers,
                            graphData.overviewStatsForCurrentMonth
                              .numberOfApplicantAndGuestUsersDateWise
                          ) < 0
                            ? "bg-red"
                            : "bg-green"
                        }
                      >
                        {totalPeopleCommulative(
                          graphData.overviewStatsForCurrentMonth
                            .numberOfApplicantAndGuestUsers,
                          graphData.overviewStatsForCurrentMonth
                            .numberOfApplicantAndGuestUsersDateWise
                        ) + "%"}
                      </span>
                    ) : (
                      "0 "
                    )}
                    {t("from last")} {dateRange(fromDate, toDate)} {t("days")}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            <div className="statboxtopsection">
              <div className="row">
                <div className="col-9">
                  <p className="headerdropdowntitle fw-500">
                    {isOperational
                      ? t("TOTAL PEOPLE ONBOARDED")
                      : t("TOTAL PEOPLE REGISTERED")}
                  </p>
                </div>
                <div className="col-2 tooltipdivmain">
                  <OverlayTrigger
                    placement="bottom"
                    delay={{ show: 250, hide: 400 }}
                    overlay={renderTooltip(
                      t(
                        "Total number of unique people who have filled one or more than one registration questions / completed registration process"
                      )
                    )}
                  >
                    <i className="fas fa-info-circle"></i>
                  </OverlayTrigger>
                </div>
              </div>
              <div className="row">
                <div className="col-12">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStats.numberOfApplicants
                      : "0"}
                  </p>
                  <div className="statbtmicon fileicon">
                    <i className="fas fa-file-alt"></i>
                  </div>
                </div>
              </div>
            </div>
            <div className="statboxbottomsection">
              <div className="row">
                <div className="col-12">
                  <p className="statsmonth">
                    {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                    {toDate != "" ? "" : ""}
                  </p>
                </div>
              </div>
              <div className="row">
                <div className="col-4">
                  <p className="statboxnumbers">
                    {Object.keys(graphData).length > 0
                      ? graphData.overviewStatsForCurrentMonth
                          .numberOfApplicants
                      : "0"}
                  </p>
                </div>
                <div className="col-8 statpercentholdermain">
                  <p className="statpercentage">
                    {Object.keys(graphData).length > 0 ? (
                      <span
                        className={
                          totalPeopleCommulative(
                            graphData.overviewStatsForCurrentMonth
                              .numberOfApplicants,
                            graphData.overviewStatsForCurrentMonth
                              .numberOfApplicantsDateWise
                          ) < 0
                            ? "bg-red"
                            : "bg-green"
                        }
                      >
                        {totalPeopleCommulative(
                          graphData.overviewStatsForCurrentMonth
                            .numberOfApplicants,
                          graphData.overviewStatsForCurrentMonth
                            .numberOfApplicantsDateWise
                        ) + "%"}
                      </span>
                    ) : (
                      "0 "
                    )}
                    {t("from last")} {dateRange(fromDate, toDate)} {t("days")}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            {isOperational ? (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("ACTIVE PLATFORM USERS")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(
                        t(
                          "Total number of unique people who have accessed any module on the OneImpact application."
                        )
                      )}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row">
                  <div className="col-12">
                    <p className="statboxnumbers">
                      {activeMembers ? activeMembers : 0}
                    </p>
                  </div>
                </div>
              </div>
            ) : (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("REPORTED CHALLENGES")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("REPORTED CHALLENGES"))}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row mt-5px">
                  <div className="col-5 pr-0px border-right-white">
                    <p className="statboxnumbers fs-13px">
                      {t("TOTAL PEOPLE")}
                    </p>
                    <p className="statboxnumbers fs-13px">
                      {graphData?.overviewStats?.numberOfUsersWhoRaiseCase}
                    </p>
                  </div>
                  <div className="col-7 pr-0px">
                    <p className="statboxnumbers fs-13px">
                      {t("TOTAL REPORTS")}
                    </p>
                    <p className="statboxnumbers fs-13px">
                      {graphData?.overviewStats?.totalCaseRaisedIndicatorWise
                        ? totalReports(
                            graphData.overviewStats.totalCaseRaisedIndicatorWise
                          )
                        : "0"}
                    </p>
                    <div className="statbtmicon ticon">
                      <i className="fas fa-exclamation-triangle"></i>
                    </div>
                  </div>
                </div>
              </div>
            )}
            {isOperational ? (
              <div className="statboxbottomsection">
                <div className="row">
                  <div className="col-12">
                    <p className="statsmonth">
                      {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                      {toDate != "" ? "" : ""}
                      {t("Active Users - Last 30 Days")}
                    </p>
                  </div>
                </div>
                <div className="row">
                  <div className="col-4 border-right-white">
                    {/* <p className="statsmonth">
                                    {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate}
                                    </p> */}
                    <p className="statboxnumbers">
                      {monthlyActiveMembers ? monthlyActiveMembers : 0}
                    </p>
                  </div>
                  {/* <div className="col-8 statpercentholdermain">
                              <p className="statboxnumbers staboxnumnersRight">
                                {monthlyActiveMembers ?monthlyActiveMembers:0}
                              </p>
                            </div> */}
                </div>
              </div>
            ) : (
              <div className="statboxbottomsection">
                <div className="row">
                  <div className="col-12">
                    <p className="statsmonth">
                      {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                      {toDate != "" ? "" : ""}
                    </p>
                  </div>
                </div>
                <div className="row">
                  <div className="col-4 border-right-white">
                    {/* <p className="statsmonth">
                            {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate}
                            </p> */}
                    <p className="statboxnumbers">
                      {Object.keys(graphData).length > 0
                        ? graphData.overviewStatsForCurrentMonth
                            .numberOfUsersWhoRaiseCase
                        : ""}
                    </p>
                  </div>
                  <div className="col-8 statpercentholdermain">
                    <p className="statboxnumbers staboxnumnersRight">
                      {graphData?.overviewStatsForCurrentMonth
                        ?.totalCaseRaisedIndicatorWise
                        ? totalReports(
                            graphData.overviewStatsForCurrentMonth
                              .totalCaseRaisedIndicatorWise
                          )
                        : "NA"}
                    </p>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
        <div className="col-3 col-md-6 col-lg-6 col-xl-3">
          <div className="statboxmaindiv">
            {isOperational == true ? (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("AVG SESSION DURATION")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("AVG SESSION DURATION"))}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row">
                  <div className="col-12">
                    <p className="statboxnumbers">
                      {averageSessionTime ? averageSessionTime.toFixed(2) : 0}{" "}
                    </p>
                    <div className="statbtmicon flagicon">
                      <i className="fas fa-flag-checkered"></i>
                    </div>
                  </div>
                </div>
              </div>
            ) : (
              <div className="statboxtopsection">
                <div className="row">
                  <div className="col-9">
                    <p className="headerdropdowntitle fw-500">
                      {t("CHALLENGES RESOLVED")}
                    </p>
                  </div>
                  <div className="col-2 tooltipdivmain">
                    <OverlayTrigger
                      placement="bottom"
                      delay={{ show: 250, hide: 400 }}
                      overlay={renderTooltip(t("CHALLENGES RESOLVED"))}
                    >
                      <i className="fas fa-info-circle"></i>
                    </OverlayTrigger>
                  </div>
                </div>
                <div className="row">
                  <div className="col-12">
                    <p className="statboxnumbers">
                      {graphData?.overviewStats?.totalCaseResolvedIndicatorWise
                        ? totalReports(
                            graphData.overviewStats
                              .totalCaseResolvedIndicatorWise
                          )
                        : "0"}
                      (
                      {isNaN(showOverAllPercent) == true
                        ? 0
                        : Math.round(showOverAllPercent) > 100
                        ? 100
                        : Math.round(showOverAllPercent)}
                      % )
                    </p>
                    <div className="statbtmicon flagicon">
                      <i className="fas fa-flag-checkered"></i>
                    </div>
                  </div>
                </div>
              </div>
            )}
            <div className="statboxbottomsection">
              <div className="row">
                <div className="col-12">
                  <p className="statsmonth">
                    {/* {toDate == "" ?  showEndDate: showStartDate +" - "+ showEndDate} */}
                    {toDate != "" ? "" : ""}
                  </p>
                </div>
              </div>
              <div className="row">
                <div className="col-4">
                  <p className="statboxnumbers">
                    {graphData?.overviewStatsForCurrentMonth
                      ?.totalCaseResolvedIndicatorWise
                      ? totalReports(
                          graphData.overviewStatsForCurrentMonth
                            .totalCaseResolvedIndicatorWise
                        )
                      : "0"}
                  </p>
                </div>
                <div className="col-8 statpercentholdermain">
                  <p className="statpercentage">
                    {/* <span className="bg-red">NA</span> */}
                    {Object.keys(graphData).length > 0 ? (
                      <span
                        className={
                          cummulativeNumbers(
                            graphData.overviewStatsForCurrentMonth
                              .totalCaseResolvedIndicatorWise,
                            graphData.overviewStatsForCurrentMonth
                              .totalCaseResolvedIndicatorDateWise
                          ) < 0
                            ? "bg-red"
                            : "bg-green"
                        }
                      >
                        {cummulativeNumbers(
                          graphData.overviewStatsForCurrentMonth
                            .totalCaseResolvedIndicatorWise,
                          graphData.overviewStatsForCurrentMonth
                            .totalCaseResolvedIndicatorDateWise
                        ) + "%"}
                      </span>
                    ) : (
                      "0 "
                    )}
                    {t("from last")} {dateRange(fromDate, toDate)} {t("days")}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      {/* <SearchFilterBar
          loadHandler={loadHandler}
          isOperational={true}
          activeMembers={activeMembers}
          monthlyActiveMembers={monthlyActiveMembers}
          averageSessionTime={averageSessionTime}
        /> */}
      <Container fluid className="my-3 operationaloverviewpage">
        <Row className="hide">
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
            <Indicator
              value={activeMembers}
              text="Active Members"
              tooltip={t(
                "Total number of unique users who are actively accessing different modules"
              )}
            />
          </Col>
        </Row>
        <Row>
          <Col sm="12">
            <Nav tabs fill>
              {[
                "Mobile App Engagement",
                // "Dashboard Engagement"
              ].map((e, index) => {
                return (
                  <NavItem>
                    <NavLink
                      onClick={() => setactiveTab(e)}
                      className={`${activeTab === e ? "active" : ""}`}
                    >
                      {t(e)}
                    </NavLink>
                  </NavItem>
                );
              })}
            </Nav>
          </Col>
          <Col sm="12">
            <TabContent
              activeTab={t(activeTab)}
              className="bg-transparent operationaldbcard"
            >
              {/* <TabPane tabId="Dashboard Engagement"className="hide">
              <div className="mapdivholder p-0px">
                  <div className="row ">
                    <div className="col-6 col-md-12 col-lg-12 col-xl-6">
                      <Card className="text-left">
                        <Card.Header>
                          {t("CHANNEL WISE USAGE")}
                          <div className="operationaldbactionbtnholder">
                          
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("CHANNEL WISE USAGE"))}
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
                      options={calculateChannelWiseCount("CHANNEL WISE USAGE")}
                      className="h-400 overflow-hidden"
                      refrs={hChartChannel}
                      showBtns={false}
                      hideDropdown={true}
                      toggleChartValues={toggleChannelChart}
                      parentCallback={() => console.log("callback")}
                      tooltip={t(
                        "Number of times each module has been accessed by the community user via all available channels"
                      )}
                      isFilterButtonRequired={false}
                      dntcallReg={true}
                    />
                         
                         
                        </Card.Body>
                      </Card>
                    </div>
                    <div className="col-6 col-md-12 col-lg-12 col-xl-6">
                      <Card className="text-left">
                        <Card.Header>
                          {t("CHANNEL USAGE (ONBOARDED)")}
                          <div className="operationaldbactionbtnholder">
                          
                          <div className="tooltipdivmain">
                            
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("CHANNEL USAGE (ONBOARDED)"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                               
                              </div>
                          </OverlayTrigger>
                           
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="m-0auto">
                        <SocialComponent
                      showBtns={false}
                      title={t("CHANNEL USAGE (ONBOARDED)")}
                      // data={channelOnboarding}
                      data={newchannelOnboarding}
                      // moduleWiseUsageData={moduleWiseUsageData}
                      moduleWiseUsageData={newmoduleWiseUsageData}
                      tooltip={t(
                        "Distribution of the medium or channel used by the unique users to access the application and onboarding "
                      )}
                    />
                        </Card.Body>
                      </Card>
                    </div>
                  </div>
                </div>
                <Row>
                  
                  <Col sm="12" md="6">
                  
                  </Col>
                  
                  <Col sm="12" md="6">

                  </Col>
                 
                  <Col sm="12" md="12" className="">
                  <Card className="text-left">
                        <Card.Header>
                          {t("Representation of the usage of the App at different times")}
                          <div className="operationaldbactionbtnholder">
                         
                          <div className="tooltipdivmain">
                          <OverlayTrigger
                            placement="bottom"
                              delay={{ show: 250, hide: 400 }}
                              overlay={renderTooltip(t("Representation of the usage of the App at different times"))}
                            >
                              <div>
                                <i className="fas fa-info-circle"></i>
                               
                              </div>
                          </OverlayTrigger>
                          </div>
                          </div>
                        </Card.Header>
                        <Card.Body className="mapContainer mb-0px">
                    {heatChart.length != 0 ? (
                      <HeatMapComponent
                        options={getHeatMapData()}
                        className="h-400 overflow-auto"
                      />
              
                    ) : (
                      ""
                    )}
                            </Card.Body>
                      </Card>
                  </Col>

                  
                </Row>
              </TabPane> */}
              {activeTab === "Mobile App Engagement" && (
                <TabPane tabId={t("Mobile App Engagement")}>
                  <Firebasecharts newdateFilters={newdateFilters} />
                </TabPane>
              )}
            </TabContent>
          </Col>
        </Row>
      </Container>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    roleName: communityData.roleName ? communityData.roleName : "",
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};

export default connect(mapStateToProps, null)(Operational);
