import React, { useCallback, useEffect, useState } from "react";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import moment from "moment";
import { connect, useDispatch, useSelector } from "react-redux";
import {
  Card,
  CardBody,
  CustomInput,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Container,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  ButtonGroup,
} from "reactstrap";
import { Row, Col, Button, Image } from "react-bootstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { useTranslation } from "react-i18next";
import { columns } from "./config";
import { showAlert } from "../../components/core/errorhandling";
import { Trans } from "react-i18next";
import Select from "react-select";
import { final_config } from "../../services/firebase";
import Indicator from "../../components/dashboard/Indicator";
import { CSVEXPORTSave } from "../../services/Utils";

import {
  filterData,
  filterServiceData,
  computeLocationFilters,
  filterRegWithDep,
  filterServiceDataMap,
  appendGlobalFilters,
} from "./../../helper";
import GlobalFIlter from "../../components/header/globalFIlter";
import { isEmpty } from "lodash";
import { setFilterData } from "../../actions";
import { hideProvinceCol } from "../../services/CommunitySpecific";

const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;

const ReportLineList = ({
  requestPayload,
  UUID,
  languageId,
  globalFilters,
  roleName,
  languageList,
  roleId,
  newlocationFilters,
  newdateFilters,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [tableData, setTableData] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading");
  const [openModal, setopenModal] = useState(false);
  const [reportData, setReportLineListData] = useState("");
  const [provinceOpen, setprovinceOpen] = useState(false);
  const [districtOpen, setdistrictOpen] = useState(false);
  const [partnersOpen, setpartnersOpen] = useState(false);
  const [filterModal, setfilterModal] = useState(false);
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const [userProfileData, setuserProfileData] = useState({});
  const [dataSet, setdataSet] = useState(0);
  const getLineListFilter = useSelector((state) => state.cummulativeFilterData);

  const [loadData, setLoadData] = useState([
    { value: "50", label: "50" },
    { value: "100", label: "100" },
    { value: "Load All", label: "Load All" },
  ]);
  const [selectedValue, setSelectedValue] = useState({
    value: "50",
    label: "50",
  });
  const [dataDD, setDataDD] = useState(false);
  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };

  const [aCols, setaCols] = useState(tConvertcols(columns.slice()));

  // const DBURL = `${final_config.databaseURL}/${UUID}/user_usage.json`;
  const newDBURL = `${final_config.databaseURL}/${UUID}/sturctured_data.json`;
  const [totalOnboarded, setTotalOnboarded] = useState(0);
  const [totalRegistered, setTotalRegistered] = useState(0);
  const [totalReportedCases, setTotalReportedCases] = useState(0);
  const [activeMembers, setactiveMembers] = useState(0);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [flag, setflag] = useState(false);
  const dispatch = useDispatch();
  const [apiRequest, setApiRequest] = useState({});

  useEffect(() => {
    getAllLangFilter();
    let newOFireBaseData = API.get(newDBURL);

    Promise.all([newOFireBaseData])
      .then(([newOFireBaseDataRes]) => {
        let activeMember = newOFireBaseDataRes.data
          ? newOFireBaseDataRes.data
          : [];
        setactiveMembers(activeMember.user_usage.activeMembers);
      })
      .catch((e) => {
        setLoading(false);
      });
  }, []);

  useEffect(() => {
    if (
      (requestPayload !== undefined || requestPayload !== null) &&
      Object.keys(requestPayload).length > 0
    ) {
      loadRecord(false, requestPayload);
      setApiRequest(requestPayload);
    }
  }, [requestPayload]);

  // useEffect(() => {
  //   // loadRecord(false);
  //   // Code to add overview indicators

  //   let oRequest = {
  //     communityId: UUID,
  //     isDefaultFilters: true,
  //     limitFrom: 0,
  //     limitTo: 100,
  //     loadAllData: false,
  //     languageId: languageId,
  //     isDefaultFilters: true,
  //     roleId: roleId,
  //   };
  //   // oFireBaseData = API.get(DBURL),

  //   if (globalFilters) {
  //     let {
  //         dateFilter,
  //         registrationInfoFilter,
  //         locationFilters,
  //         serviceFilters,
  //         nearmeFilters,
  //         caseStatusFilter,
  //       } = globalFilters,
  //       oTempFilters = {},
  //       sToDate = moment(
  //         dateFilter ? dateFilter.toDate : "",
  //         "YYYY-MM-DD"
  //       ).format("YYYY-MM-DD");

  //     let masterdataofselectedlang = allLangFilter.find(
  //       (ol, i) => ol?.languageId == languageId
  //     );
  //     let otherLanguages = allLangFilter.filter(
  //       (ol, i) => ol?.languageId !== languageId
  //     );

  //     if (dateFilter) {
  //       oTempFilters.dateFilter = {
  //         from: dateFilter.from + "T00:00:00",
  //         to: sToDate + "T23:59:59",
  //       };
  //     }
  //     if (registrationInfoFilter) {
  //       let formattedregisrationarr = filterRegWithDep(registrationInfoFilter);

  //       let regotherlang = [];
  //       formattedregisrationarr.forEach((regoption) => {
  //         let {
  //           toplevelparentid,
  //           leveloneQuestionId,
  //           option,
  //           optionIndex,
  //           questionId,
  //         } = regoption;

  //         otherLanguages.forEach((element) => {
  //           if (element !== null) {
  //             let { registrationQuestionsFilters } = element;

  //             let filteredglobalreg = (registrationQuestionsFilters || []).map(
  //               (e) => {
  //                 return e.questionList[0];
  //               }
  //             );

  //             let levelonequesobj = filteredglobalreg.find(
  //               (qtn) => qtn.questionId == toplevelparentid
  //             );
  //             if (levelonequesobj) {
  //               const checkdeplist = (depquesobj) => {
  //                 depquesobj.forEach((dep) => {
  //                   if (dep.subQuestionId == leveloneQuestionId) {
  //                     let optionsel = dep.optionMap[optionIndex];
  //                     regotherlang.push({
  //                       ...regoption,
  //                       option: optionsel,
  //                     });
  //                   } else if (
  //                     dep.dependentQuestionsList &&
  //                     dep.dependentQuestionsList.length
  //                   ) {
  //                     checkdeplist(dep.dependentQuestionsList);
  //                   }
  //                 });
  //               };

  //               if (
  //                 !levelonequesobj.subQuestionId &&
  //                 leveloneQuestionId == levelonequesobj.questionId
  //               ) {
  //                 let optionselp = levelonequesobj.optionMap[optionIndex];
  //                 regotherlang.push({
  //                   ...regoption,
  //                   option: optionselp,
  //                 });
  //               } else if (
  //                 questionId !== levelonequesobj.subQuestionId &&
  //                 levelonequesobj.dependentQuestionsList &&
  //                 levelonequesobj.dependentQuestionsList.length
  //               ) {
  //                 checkdeplist(levelonequesobj.dependentQuestionsList);
  //               }
  //             }
  //           }
  //         });
  //       });

  //       let alllangregcombinearr = [
  //         ...formattedregisrationarr,
  //         ...regotherlang,
  //       ];
  //       oTempFilters.registrationInfoFilter = alllangregcombinearr;
  //     }
  //     if (locationFilters && locationFilters.length) {
  //       oTempFilters.locationFilters = computeLocationFilters(locationFilters);
  //     }

  //     if (serviceFilters) {
  //       let service1 = [...serviceFilters];

  //       // return
  //       // oTempFilters.serviceFilters
  //       let formattedservicearr = filterServiceDataMap(serviceFilters);

  //       let selectedServiceArr = [...formattedservicearr];

  //       let serviceotherlang = [];
  //       selectedServiceArr.forEach((serv) => {
  //         let {
  //           leveloneQuestionId,
  //           levelzeroServiceid,
  //           option,
  //           optionIndex,
  //           parentid,
  //           questionId,
  //           serviceId,
  //         } = serv;
  //         otherLanguages.forEach((element) => {
  //           if (element !== null) {
  //             let { serviceFilters } = element;
  //             serviceFilters.forEach((ele) => {
  //               let { serviceQuestions } = ele;
  //               let servobjid = serviceQuestions.find(
  //                 (s) => s.serviceId == levelzeroServiceid
  //               );
  //               // let servid = servobjid.serviceId
  //               if (servobjid) {
  //                 serviceQuestions.forEach((sq) => {
  //                   let { questionnaire } = sq;
  //                   let levelonequesobj = questionnaire.find(
  //                     (qtn) => qtn.id == leveloneQuestionId
  //                   );
  //                   // let levelonequesid = levelonequesobj.id

  //                   if (levelonequesobj) {
  //                     const checkdeplist = (depquesobj) => {
  //                       depquesobj.forEach((dep) => {
  //                         if (dep.subQuestionId == questionId) {
  //                           let optionsel = dep.optionMap[optionIndex];

  //                           let duplicatefound = serviceotherlang.find(
  //                             (o) =>
  //                               o.option == option &&
  //                               o.leveloneQuestionId == leveloneQuestionId &&
  //                               o.levelzeroServiceid == levelzeroServiceid
  //                           );
  //                           if (!duplicatefound) {
  //                             serviceotherlang.push({
  //                               ...serv,
  //                               option: optionsel,
  //                             });
  //                           }
  //                         } else if (
  //                           dep.dependentQuestionsList &&
  //                           dep.dependentQuestionsList.length
  //                         ) {
  //                           checkdeplist(dep.dependentQuestionsList);
  //                         }
  //                       });
  //                     };
  //                     if (
  //                       questionId !== levelonequesobj.subQuestionId &&
  //                       levelonequesobj.dependentQuestionsList &&
  //                       levelonequesobj.dependentQuestionsList.length
  //                     ) {
  //                       checkdeplist(levelonequesobj.dependentQuestionsList);
  //                     }
  //                   }
  //                 });
  //               }
  //             });
  //           }
  //         });
  //       });

  //       let alllangcombinearr = [...selectedServiceArr, ...serviceotherlang];

  //       let formattedArr = alllangcombinearr.map((o) => {
  //         return {
  //           option: o.option,
  //           questionId: o.leveloneQuestionId,
  //           serviceId: o.levelzeroServiceid,
  //         };
  //       });

  //       oTempFilters.serviceFilters = formattedArr;
  //       // this.setState({
  //       //   loading: false,
  //       // });
  //       // return
  //     }
  //     if (nearmeFilters && nearmeFilters.length) {
  //       oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
  //     }
  //     if (caseStatusFilter && caseStatusFilter.length) {
  //       oTempFilters.caseStatusFilter = caseStatusFilter.map((e) => e[0]);
  //     }
  //     oRequest.globalFilters = oTempFilters;

  //     if (oRequest.hasOwnProperty("registrationInfoFilter")) {
  //       oRequest["isDefaultFilters"] = false;
  //     }
  //   }

  //   let Filters = {
  //     newdateFilters,
  //     newlocationFilters,
  //   };
  //   let globalFilterObj = appendGlobalFilters(Filters);
  //   oRequest.globalFilters = { ...oRequest.globalFilters, ...globalFilterObj };

  //   if (Object.keys(oRequest.globalFilters).length > 0) {
  //     oRequest["isDefaultFilters"] = false;
  //   }

  //   // commenting below code for no use

  //   // let oOverviewRequest = API.post(
  //   //   URL.getOverviewContentWithGlobalFilters,
  //   //   oRequest
  //   // );
  //   setLoading(true);
  //   let oReqCountryReportingLineList = API.post(
  //     URL.getReportLineListData,
  //     oRequest
  //   );
  //   Promise.all([oReqCountryReportingLineList])
  //     .then(([oReqCountryReportingLineList]) => {
  //       // commenting below code for no use

  //       // let oOverView = overviewInfo.data.data ? overviewInfo.data.data : {};
  //       let responseReportdata = oReqCountryReportingLineList.data.data
  //         ? oReqCountryReportingLineList.data.data
  //         : [];

  //       setReportLineListData(responseReportdata);
  //       /* counts */

  //       // commenting below code for no use

  //       // setTotalOnboarded(oOverView.numberOfApplicantAndGuestUsers);
  //       // setTotalRegistered(oOverView.numberOfApplicants);
  //       // setTotalReportedCases(oOverView.numberOfUsersWhoRaiseCase);

  //       let finalResp = [];
  //       if (responseReportdata.length > 0) {
  //         responseReportdata.forEach((e, index) => {
  //           finalResp.push({
  //             ...e,
  //             applicant_id: e.userId,
  //             reportedDate: e.reportedDate
  //               ? moment(e.reportedDate).format("DD-MMM-YYYY")
  //               : "",
  //             validationDate: e.validationDate
  //               ? moment(e.validationDate).format("DD-MMM-YYYY")
  //               : "",
  //             caseClosureDate: e.caseClosureDate
  //               ? moment(e.caseClosureDate).format("DD-MMM-YYYY")
  //               : "",
  //             gender: getGender(e),
  //             age: getAge(e),
  //             "type of user": getTypeOfUser(e),
  //             "type of tb": getTypeOfTb(e),
  //             "Key Population": getKeyPop(e),
  //             "TB Identification Number": getTbIdentificationNo(e),
  //             Province: getProvince(e),
  //           });
  //         });
  //       }
  //       finalResp && finalResp.length > 0
  //         ? setTableData(finalResp)
  //         : setnoDataText(t("No data found"), setTableData([]));
  //       setLoading(false);
  //     })
  //     .catch((e) => {
  //       setLoading(false);
  //     });
  // }, [UUID, globalFilters, newdateFilters, newlocationFilters]);

  const date = moment(new Date()).format("MMMM Do YYYY, h:mm:ss a");

  const getGender = (e) => {
    if (
      e.registrationInfoList &&
      e.registrationInfoList.questionAnswerList !== null &&
      e.registrationInfoList.questionAnswerList.length
    ) {
      let typeOfGender = e.registrationInfoList.questionAnswerList.filter(
        (ele) =>
          ele.commonIdentifier?.toLowerCase() === "gender" ||
          ele.title?.toLowerCase() === "gender"
      );
      if (typeOfGender[0] && typeOfGender[0].responseList[0]) {
        return typeOfGender[0].responseList[0] || "NA";
      } else {
        return "NA";
      }
    }
  };
  const getAge = (e) => {
    if (
      e.registrationInfoList &&
      e.registrationInfoList.questionAnswerList !== null &&
      e.registrationInfoList.questionAnswerList.length
    ) {
      let typeOfAge = e.registrationInfoList.questionAnswerList.filter(
        (ele) =>
          ele.commonIdentifier?.toLowerCase() === "age" ||
          ele.title?.toLowerCase() === "age"
      );

      if (typeOfAge[0] && typeOfAge[0].responseList[0]) {
        return typeOfAge[0].responseList[0] || "NA";
      }
      return "NA";
    }
  };

  const getTypeOfTb = (e) => {
    if (
      e.registrationInfoList &&
      e.registrationInfoList.questionAnswerList !== null &&
      e.registrationInfoList.questionAnswerList.length
    ) {
      let typeOfUser = e.registrationInfoList.questionAnswerList.filter(
        (ele) =>
          ele.commonIdentifier?.toLowerCase() === "type of user" ||
          ele.title?.toLowerCase() === "type of user"
      );
      if (typeOfUser[0] && typeOfUser[0].dependentQuestionsList) {
        let typeOfTB = typeOfUser[0].dependentQuestionsList.filter(
          (ele) =>
            ele.commonIdentifier?.toLowerCase() === "type of tb" ||
            ele.title?.toLowerCase() === "type of tb"
        );
        if (typeOfTB.length > 0) {
          return typeOfTB[0].responseList[0] || "NA";
        }
      }
    }
    return "NA";
  };

  const getTypeOfUser = (e) => {
    if (
      e.registrationInfoList &&
      e.registrationInfoList.questionAnswerList !== null &&
      e.registrationInfoList.questionAnswerList.length
    ) {
      let typeOfUser = e.registrationInfoList.questionAnswerList.filter(
        (ele) =>
          ele.commonIdentifier?.toLowerCase() === "type of user" ||
          ele.title?.toLowerCase() === "type of user"
      );
      if (typeOfUser[0]?.responseList[0]) {
        return typeOfUser[0].responseList[0] || "NA";
      }
    }
    return "NA";
  };

  const getKeyPop = (e) => {
    let retValue = "NA";
    if (
      e.registrationInfoList &&
      e.registrationInfoList.questionAnswerList !== null &&
      e.registrationInfoList.questionAnswerList.length
    ) {
      e.registrationInfoList.questionAnswerList.forEach((element) => {
        if (
          (element.hasOwnProperty("commonIdentifier") &&
            element.commonIdentifier?.toLowerCase() === "key population") ||
          element.title?.toLowerCase() === "key population"
        ) {
          retValue =
            (element.commonIdentifier?.toLowerCase() === "key population" ||
              element.title?.toLowerCase() === "key population") &&
            element.responseList.length > 0
              ? element.responseList.toString()
              : retValue;
        } else {
          if (element.dependentQuestionsList) {
            element.dependentQuestionsList.forEach((ele) => {
              if (ele.hasOwnProperty("commonIdentifier")) {
                retValue =
                  (ele.commonIdentifier?.toLowerCase() === "key population" ||
                    ele.title?.toLowerCase() === "key population") &&
                  ele.responseList.length > 0
                    ? ele.responseList.toString()
                    : retValue;
              }
            });
          }
        }
      });
    }
    return retValue;
  };

  const getTbIdentificationNo = (e) => {
    if (
      e.registrationInfoList &&
      e.registrationInfoList.questionAnswerList !== null &&
      e.registrationInfoList.questionAnswerList.length
    ) {
      let typeOfUser = e.registrationInfoList.questionAnswerList.filter(
        (ele) => ele.title == "Type of user"
      );
      if (typeOfUser[0] && typeOfUser[0].dependentQuestionsList) {
        let tbIdenNo = typeOfUser[0].dependentQuestionsList.filter(
          (ele) =>
            typeof ele === "object" &&
            ele.name == "TB Identification Number (NIT)"
        );

        if (tbIdenNo.length) {
          let type = tbIdenNo[0].responseList[0] || "NA";
          return type;
        } else {
          return "NA";
        }
      } else {
        return "NA";
      }
    } else {
      return "NA";
    }
  };

  const getProvince = (e) => {
    if (
      e.registrationInfoList &&
      e.registrationInfoList.questionAnswerList !== null &&
      e.registrationInfoList.questionAnswerList.length
    ) {
      let province = e.registrationInfoList.questionAnswerList.filter(
        (ele) => ele.title == "Please select a province"
      );
      if (province[0] && province[0].responseList[0]) {
        let resProvince = province[0].responseList[0] || "NA";
        return resProvince;
      } else {
        return "NA";
      }
    } else {
      return "NA";
    }
  };

  const getAllLangFilter = useCallback(() => {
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
  }, [UUID]);

  const loadRecord = (p_load, requestData) => {
    setLoading(true);
    let payloadReq;
    if (!p_load) {
      payloadReq = {
        ...requestData,
        limitToApply: true,
        limitFrom: 0,
        limitTo: 100,
      };
    } else {
      payloadReq = requestData;
    }
    if (
      Object.keys(requestData).includes("dateFilter") &&
      requestData["dateFilter"] !== null
    ) {
      payloadReq["from"] = requestData?.dateFilter?.from;
      payloadReq["to"] = requestData?.dateFilter?.to;
    }

    let oReqReportingLineList = API.post(URL.getReportLineListData, payloadReq);

    Promise.all([oReqReportingLineList])
      .then(([responseData]) => {
        let apiResponse = responseData.data.data;
        let finalResp = [];
        if (apiResponse.length > 0) {
          apiResponse.forEach((e, index) => {
            finalResp.push({
              ...e,
              applicant_id: e.userId,
              reportedDate: e.reportedDate
                ? moment(e.reportedDate).format("DD-MMM-YYYY")
                : "",
              validationDate: e.validationDate
                ? moment(e.validationDate).format("DD-MMM-YYYY")
                : "",
              caseClosureDate: e.caseClosureDate
                ? moment(e.caseClosureDate).format("DD-MMM-YYYY")
                : "",
              gender: getGender(e),
              age: getAge(e),
              "type of user": getTypeOfUser(e),
              "type of tb": getTypeOfTb(e),
              "Key Population": getKeyPop(e),
              "TB Identification Number": getTbIdentificationNo(e),
              Province: getProvince(e),
              city: e?.locationDetails?.city,
              District: e?.locationDetails?.district,
            });
          });
        }
        const finalRespSorted = [...finalResp].sort(
          (a, b) => b.caseId - a.caseId
        );
        finalRespSorted && finalRespSorted.length > 0
          ? setTableData(finalRespSorted)
          : setnoDataText(t("No data found"), setTableData([]));
        setLoading(false);
      })
      .catch((e) => {
        showAlert(e);
        setLoading(false);
      });
  };

  const sizePerPageOptionRenderer = ({ text, page, onSizePerPageChange }) => (
    <li key={text} role="presentation" className="dropdown-item">
      {
        <a
          href="#"
          tabIndex="-1"
          role="menuitem"
          data-page={page}
          onMouseDown={(e) => {
            e.preventDefault();
            onSizePerPageChange(page);
          }}
        >
          {text}
        </a>
      }
    </li>
  );

  const handleToggleModal = () => {
    setopenModal(!openModal);
  };

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = aCols.map((col, index) => {
      col.style = function callback(cell, row, rowIndex, colIndex) {
        return {
          // backgroundColor: sColor,
          width: "10%",
        };
      };

      if (col.dataField === "indicatorName") {
        col.formatter = (rowContent, row) => {
          let indicatorname = row.indicatorName.toString();
          return (
            <span className="d-flex justify-content-around">
              {t(indicatorname)}
            </span>
          );
        };
      }

      if (col.dataField === "reportedChallenge") {
        col.formatter = (rowContent, row) => {
          let reportedChallenge = row.reportedChallenge.toString();
          return (
            <span className="d-flex justify-content-around">
              {t(reportedChallenge)}
            </span>
          );
        };
      }

      if (hideProvinceCol.includes(UUID)) {
        if (col.dataField === "Province") {
          col.hidden = true;
        }
      }
      return col;
    });

    return updatedColumns;
  };

  const provinceToggle = () => {
    setprovinceOpen((prev) => !prev);
  };
  const districtToggle = () => {
    setdistrictOpen((prev) => !prev);
  };
  const partnersToggle = () => {
    setpartnersOpen((prev) => !prev);
  };

  const paginationOption = {
    page: 1, // which page you want to show as default
    sizePerPageList: [
      {
        text: "50",
        value: 50,
      },
      {
        text: "100",
        value: 100,
      },
      {
        text: "All",
        value: tableData.length,
      },
    ], // you can change the dropdown list for size per page
    sizePerPage: 20, // which size per page you want to locate as default
    pageStartIndex: 1, // where to start counting the pages
    paginationSize: 3, // the pagination bar size.
    prePageText: t("Prev"), // Previous page button text
    nextPageText: t("Next"), // Next page button text
    firstPageText: t("First"), // First page button text
    lastPageText: t("Last"), // Last page button text
    showTotal: true,
    sizePerPageOptionRenderer,
  };

  const filterApplied = (flag) => {
    setfilterAppliedFlag(flag);
  };

  const toggleModal = () => {
    setfilterModal((prev) => !prev);
  };
  // Function to convert base 64 API into string
  const base64ToUint8Array = (string) => {
    let raw = window.atob(string);
    let rawLength = raw.length;
    let array = new Uint8Array(new ArrayBuffer(rawLength));
    for (var i = 0; i < rawLength; i += 1) {
      array[i] = raw.charCodeAt(i);
    }
    return array;
  };

  const downloadExcel = () => {
    setLoading(true);

    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      scheduledFlag: true,
      roleId: roleId,
    };
    API.post(URL.ReportLineListExcelGeneration, oRequest).then((res) => {
      let reportlinelistExcelContent = res.data.data.fileData;
      const fileBlob = new Blob(
        [base64ToUint8Array(reportlinelistExcelContent)],
        {
          type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        }
      );

      let objectURL = URL.createObjectURL(fileBlob);
      const exportLinkElement = document.createElement("a");
      exportLinkElement.hidden = true;
      exportLinkElement.download =
        "ReportLineList_" + new Date().toLocaleString() + ".xlsx";
      exportLinkElement.href = objectURL;
      exportLinkElement.text = "Downloading...";

      document.body.appendChild(exportLinkElement);
      exportLinkElement.click();

      URL.revokeObjectURL(objectURL);
      exportLinkElement.remove();

      setLoading(false);
    });
  };

  const viewProfileData = (rowContent, row) => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      userId: row.userId,
    };

    API.post(URL.getUserRegistrationInfoByUserId, oRequest).then(({ data }) => {
      let oData = data.data,
        oRow = {
          ...row,
          registrationInfoList: oData.registrationInfoList || {},
        };

      setuserProfileData(oRow);
      handleToggleModal();
      setLoading(false);
    });
  };

  const getAllQUestions = (p_data, p_arr = []) => {
    (p_data || []).forEach((e) => {
      if (Array.isArray(e)) {
        e.forEach((el) => {
          if (Array.isArray(el)) {
            p_arr.push(...el);
          } else {
            p_arr.push(el);
          }
        });
      } else {
        let { dependentQuestionsList } = e;
        p_arr.push(e);
        if (dependentQuestionsList && dependentQuestionsList.length > 0) {
          getAllQUestions(dependentQuestionsList, p_arr);
        }
      }
    });
    return p_arr;
  };

  const csvFileName = "Reportlinelist";

  return (
    <>
      <Loader isLoading={loading} />

      <Card className="border-0 p-0px">
        <CardBody className="table_react_bootstrap responsive_table p-0px">
          <div className="d-flex facilityFilterDiv"></div>
          <ToolkitProvider
            keyField="forumid"
            key={reportData}
            data={tableData}
            columns={renderTableColumn()}
            search
          >
            {(props) => (
              <div>
                <Row></Row>
                <Row>
                  {/* we added download excel in global level */}
                  {/* <Col sm="7" className="text-left">
                    <div className="row tabactionbtnholder">
                      <div className="col-12">
                        <p className="mb-0">
                          <a
                            href="#"
                            className="dexcelbtn"
                            onClick={() => downloadExcel()}
                          >
                            {t("Download Excel")}{" "}
                            <i className="fas fa-file-download"></i>
                          </a>
                        </p>
                      </div>
                    </div>
                  </Col> */}
                  <Col sm="12" className="text-right searchbtnfix">
                    <div className="row">
                      <div className="col-4 resetBtn">
                        <p className="mb-0 text-right hide">
                          <a href="#" className="dexcelbtn bg-transparent">
                            Reset Filters <i className="fas fa-redo"></i>
                          </a>
                        </p>
                      </div>
                      <div className="col-12">
                        <SearchBar {...props.searchProps} />
                        <a
                          href="#"
                          className="dexcelbtn listfilterbtn"
                          onClick={() => {
                            loadRecord(true, apiRequest);
                          }}
                        >
                          {t("Load All Data")}{" "}
                          <i className="fa fa-table" aria-hidden="true"></i>
                        </a>
                        <a
                          href="#"
                          className="dexcelbtn mx-2"
                          {...props.csvProps}
                          onClick={(e) =>
                            CSVEXPORTSave({ ...props }, csvFileName)
                          }
                        >
                          {t("Export Table Data")}
                        </a>
                      </div>
                    </div>
                  </Col>
                </Row>
                <div className=" text-center"></div>
                <BootstrapTable
                  {...props.baseProps}
                  bootstrap4
                  noDataIndication={t(noDataText)}
                  pagination={paginationFactory(paginationOption)}
                  striped
                  hover
                  responsive
                  defaultSorted={defaultSorted}
                  wrapperClasses="table-responsive p-0px"
                  keyField="forumid"
                />
              </div>
            )}
          </ToolkitProvider>
        </CardBody>
      </Card>
      <Modal fullscreen="lg" isOpen={openModal} toggle={handleToggleModal}>
        <ModalHeader toggle={handleToggleModal}>
          {t("User profile detail")}
          <Button variant="primary" onClick={() => handleToggleModal(false)}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Container>
            {userProfileData &&
              Object.keys(userProfileData).length > 0 &&
              Object.entries(userProfileData.profile || {}).map(
                ([key, value]) => {
                  if (key === "avtaar") {
                    if (value) {
                      return (
                        <Row className="my-3">
                          <Col>
                            {key.charAt(0).toUpperCase() + key.slice(1)}
                          </Col>
                          :
                          <Col>
                            <Image
                              alt={key}
                              src={value}
                              className="img-responsive noImage"
                            />
                          </Col>
                        </Row>
                      );
                    } else {
                      return (
                        <Row className="my-3">
                          <Col>
                            {key.charAt(0).toUpperCase() + key.slice(1)}
                          </Col>
                          :
                          <Col>
                            <p>{t("Not Available!")}</p>
                          </Col>
                        </Row>
                      );
                    }
                  }
                  return null;
                }
              )}
            {userProfileData &&
              userProfileData.registrationInfoList &&
              (
                getAllQUestions(
                  userProfileData.registrationInfoList.questionAnswerList
                ) || []
              ).map(({ name, responseList, questionId }) => {
                return responseList && responseList.length > 0 ? (
                  <Row className="my-3" key={questionId}>
                    <Col>{name}</Col>:<Col>{responseList.join(",")}</Col>
                  </Row>
                ) : (
                  ""
                );
              })}
          </Container>
        </ModalBody>
        <ModalFooter>
          <Button onClick={handleToggleModal}>Ok</Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    roleId: communityData.roleId ? communityData.roleId : "",
    roleName: communityData.roleName ? communityData.roleName : "",
  };
};

export default connect(mapStateToProps, null)(ReportLineList);
