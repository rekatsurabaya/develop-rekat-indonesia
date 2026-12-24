import React, { useEffect, useState } from "react";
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
import { Row, Col, Button } from "react-bootstrap";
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
import { saveAs } from "file-saver";
import {
  filterData,
  filterServiceData,
  computeLocationFilters,
  filterRegWithDep,
  filterServiceDataMap,
  appendGlobalFilters,
} from "../../helper";

import GlobalFIlter from "../../components/header/globalFIlter";
import { setFilterData } from "../../actions";

const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;
let selectedValueForDD = 100;

const DistrictFacilityLineList = ({
  requestPayload,
  UUID,
  languageId,
  globalFilters,
  languageList,
  roleId,
  newlocationFilters,
  newdateFilters,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [tableData, settableData] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading");
  const [openModal, setopenModal] = useState(false);
  const [districtWise, setDistrictWise] = useState("");
  const [provinceOpen, setprovinceOpen] = useState(false);
  const [districtOpen, setdistrictOpen] = useState(false);
  const [partnersOpen, setpartnersOpen] = useState(false);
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
  const [filterModal, setfilterModal] = useState(false);
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const getLineListFilter = useSelector((state) => state.cummulativeFilterData);
  const dispatch = useDispatch();
  const [apiRequest, setApiRequest] = useState({});

  useEffect(() => {
    getAllLangFilter();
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
  //   loadRecord(false);
  //   // Code to add overview indicators

  //   let oRequest = {
  //     communityId: UUID,
  //     languageId: languageId,
  //     roleId: roleId,
  //     isDefaultFilters: true,
  //   },
  //     // oFireBaseData = API.get(DBURL),
  //     newOFireBaseData = API.get(newDBURL);

  //   if (globalFilters) {
  //     let {
  //       dateFilter,
  //       registrationInfoFilter,
  //       locationFilters,
  //       serviceFilters,
  //       nearmeFilters,
  //       caseStatusFilter,
  //     } = globalFilters,
  //       oTempFilters = {},
  //       sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
  //         // .add(1, "days")
  //         .format("YYYY-MM-DD");

  //     let masterdataofselectedlang = allLangFilter.find(
  //       (ol, i) => ol?.languageId == languageId
  //     );
  //     let otherLanguages = allLangFilter.filter(
  //       (ol, i) => ol?.languageId !== languageId
  //     );

  //     if (dateFilter) {
  //       oTempFilters.dateFilter = {
  //         from: dateFilter.from + 'T00:00:00',
  //         to: sToDate+ 'T23:59:59',
  //       };
  //     }
  //     if (registrationInfoFilter) {

  //       let formattedregisrationarr = filterRegWithDep(
  //         registrationInfoFilter
  //       );

  //       let regotherlang = []
  //       formattedregisrationarr.forEach(regoption => {
  //         let {
  //           toplevelparentid,
  //           leveloneQuestionId,
  //           option,
  //           optionIndex,
  //           questionId,
  //         } = regoption;

  //         otherLanguages.forEach(element => {
  //           if (element !== null) {
  //           let { registrationQuestionsFilters } = element

  //           let filteredglobalreg = (registrationQuestionsFilters || []).map((e) => {
  //             return e.questionList[0];
  //           })

  //           let levelonequesobj = filteredglobalreg.find(qtn => qtn.questionId == toplevelparentid)
  //           if (levelonequesobj) {
  //             const checkdeplist = (depquesobj) => {
  //               depquesobj.forEach(dep => {
  //                 if (dep.subQuestionId == leveloneQuestionId) {
  //                   let optionsel = dep.optionMap[optionIndex]
  //                   regotherlang.push({
  //                     ...regoption,
  //                     option: optionsel
  //                   })
  //                 } else if (dep.dependentQuestionsList && dep.dependentQuestionsList.length) {
  //                   checkdeplist(dep.dependentQuestionsList)
  //                 }
  //               })
  //             }

  //             if (!levelonequesobj.subQuestionId &&
  //               leveloneQuestionId == levelonequesobj.questionId
  //             ) {
  //               let optionselp = levelonequesobj.optionMap[optionIndex]
  //               regotherlang.push({
  //                 ...regoption,
  //                 option: optionselp
  //               })
  //             } else if (questionId !== levelonequesobj.subQuestionId &&
  //               levelonequesobj.dependentQuestionsList &&
  //               levelonequesobj.dependentQuestionsList.length
  //             ) {
  //               checkdeplist(levelonequesobj.dependentQuestionsList)
  //             }
  //           }
  //         }
  //         })
  //       })

  //       let alllangregcombinearr = [...formattedregisrationarr, ...regotherlang]
  //       oTempFilters.registrationInfoFilter = alllangregcombinearr;

  //     }
  //     if (locationFilters && locationFilters.length) {
  //       oTempFilters.locationFilters = computeLocationFilters(locationFilters);
  //     }

  //     if (serviceFilters) {
  //       let service1 = [...serviceFilters]
  //       // return
  //       // oTempFilters.serviceFilters
  //       let formattedservicearr = filterServiceDataMap(serviceFilters);

  //       let selectedServiceArr =  [...formattedservicearr]

  //       // console.log('programoverviewmapfilter>>>serv22fac', selectedServiceArr, allLangFilter, this.props.aServiceOptions)

  //       let serviceotherlang = []
  //       selectedServiceArr.forEach(serv => {
  //         let {
  //           leveloneQuestionId,
  //           levelzeroServiceid,
  //           option,
  //           optionIndex,
  //           parentid,
  //           questionId,
  //           serviceId
  //         } = serv
  //         otherLanguages.forEach(element => {
  //           if (element !== null) {
  //             let { serviceFilters } = element
  //             serviceFilters.forEach(ele => {
  //               let { serviceQuestions } = ele
  //               let servobjid = serviceQuestions.find(s => s.serviceId == levelzeroServiceid)
  //               // let servid = servobjid.serviceId
  //               if(servobjid) {
  //                 serviceQuestions.forEach(sq => {
  //                   let { questionnaire } = sq
  //                   let levelonequesobj = questionnaire.find(qtn => qtn.id == leveloneQuestionId)
  //                   if(levelonequesobj) {
  //                     const checkdeplist = (depquesobj) => {
  //                       depquesobj.forEach(dep => {
  //                         if(dep.subQuestionId == questionId) {
  //                           let optionsel = dep.optionMap[optionIndex]

  //                           let duplicatefound = serviceotherlang.find(o =>
  //                             o.option == option &&
  //                             o.leveloneQuestionId == leveloneQuestionId &&
  //                             o.levelzeroServiceid == levelzeroServiceid
  //                           )
  //                           if(!duplicatefound) {
  //                             serviceotherlang.push({
  //                               ...serv,
  //                               option: optionsel
  //                             })
  //                           }
  //                         } else if(dep.dependentQuestionsList && dep.dependentQuestionsList.length) {
  //                           checkdeplist(dep.dependentQuestionsList)
  //                         }
  //                       })
  //                     }
  //                     if(questionId !== levelonequesobj.subQuestionId &&
  //                       levelonequesobj.dependentQuestionsList &&
  //                       levelonequesobj.dependentQuestionsList.length
  //                       ) {
  //                       checkdeplist(levelonequesobj.dependentQuestionsList)
  //                     }

  //                   }

  //                 })
  //               }

  //             })
  //           }
  //         });
  //       })

  //       let alllangcombinearr = [...selectedServiceArr, ...serviceotherlang]

  //       let formattedArr = alllangcombinearr.map(o => {
  //         return {
  //           option: o.option,
  //           questionId: o.leveloneQuestionId,
  //           serviceId: o.levelzeroServiceid
  //         }
  //       })

  //       oTempFilters.serviceFilters = formattedArr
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
  //     newlocationFilters
  //   }
  //   let globalFilterObj = appendGlobalFilters(Filters)
  //   oRequest.globalFilters = {...oRequest.globalFilters, ...globalFilterObj};

  //   if(Object.keys(oRequest.globalFilters).length > 0){
  //     oRequest["isDefaultFilters"] = false
  //   }

  //   // commenting code for no use

  //   // let oOverviewRequest = API.post(
  //   //   URL.getOverviewContentWithGlobalFilters,
  //   //   oRequest
  //   // );

  //  let oReqCountryReportingChallenge = API.post(
  //     URL.getIndicatorsDistrictWise,
  //     oRequest
  //   );
  //   Promise.all([ oReqCountryReportingChallenge])
  //     .then(([ oReqCountryReportingChallenge]) => {
  //       // commenting code for no use
  //         let distData =
  //         oReqCountryReportingChallenge &&
  //         oReqCountryReportingChallenge.data.data
  //           ? oReqCountryReportingChallenge.data.data
  //               .getIndicatorsDistrictWiseResponseData
  //               ?.getIndicatorsDistrictWiseResponse
  //             ? oReqCountryReportingChallenge.data.data
  //                 .getIndicatorsDistrictWiseResponseData
  //                 .getIndicatorsDistrictWiseResponse
  //             : oReqCountryReportingChallenge.data.data
  //           : [];
  //       // let oOverView = overviewInfo.data.data ? overviewInfo.data.data : {};
  //       setDistrictWise(distData);
  //       let districtWise = distData ? distData : [];
  //       setDistrictWise(districtWise)
  //       /* counts */

  //       // commenting code for no use

  //       // setTotalOnboarded(oOverView.numberOfApplicantAndGuestUsers);
  //       // setTotalRegistered(oOverView.numberOfApplicants);
  //       // setTotalReportedCases(oOverView.numberOfUsersWhoRaiseCase);
  //     })
  //     .catch((e) => {
  //       console.log(e);
  //       setLoading(false);
  //     });

  //   // Promise.all([oFireBaseData,newOFireBaseData])
  //   //   .then(([firebasedata,newOFireBaseDataRes]) => {
  //   //     let oData = firebasedata.data ? firebasedata.data : null,
  //   //       nUsersCount = oData ? Object.keys(oData).length : 0;
  //   //     // setactiveMembers(nUsersCount);
  //   //     let activeMember = newOFireBaseDataRes.data ? newOFireBaseDataRes.data : []
  //   //     setactiveMembers(activeMember)
  //   //   })
  //   //   .catch((e) => {
  //   //     console.log(e);
  //   //     setLoading(false);
  //   //   });

  //   Promise.all([newOFireBaseData])
  //     .then(([newOFireBaseDataRes]) => {

  //       let activeMember = newOFireBaseDataRes.data ? newOFireBaseDataRes.data : []
  //       setactiveMembers(activeMember.user_usage.activeMembers)
  //     })
  //     .catch((e) => {
  //       console.log(e);
  //       setLoading(false);
  //     });
  // }, [UUID, globalFilters,newdateFilters,newlocationFilters]);

  const date = moment(new Date()).format("MMMM Do YYYY, h:mm:ss a");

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

    // if (Object.keys(commonPaylaod).includes("userRegistrationFilterData")) {
    //   delete commonPaylaod["userRegistrationFilterData"];
    // }
    API.post(URL.getDistrictLineListData, payloadReq)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        // let isContactPresent = aData.filter((x) => x.phone != "");
        // if (isContactPresent && isContactPresent.length > 0) {
        //   let isAdded = aCols.filter((x) => x.dataField === "phone");
        //   if (isAdded.length === 0) {
        //     aCols.push({
        //       dataField: "phone",
        //       text: t("Contact"),
        //       sort: true,
        //     });
        //   }
        // }
        aData.sort((a, b) => b.noOfPeopleReported - a.noOfPeopleReported);
        settableData(aData);
        setnoDataText(t("No data found"));
        setLoading(false);
      })
      .catch((e) => {
        //showAlert(e);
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

  const generateReport = (p_row) => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      nearmeId: p_row.facilityId,
      nearmeName: p_row.facilityName,
    };
    API.post(URL.downloadCasePdfReportByFacilityId, oRequest)
      .then(({ data }) => {
        setLoading(false);
        let communitylinelistExcelContent = data.data.fileData;
        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],
          { type: "application/pdf" }
        );

        let objectURL = URL.createObjectURL(fileBlob);
        window.open(objectURL);
      })
      .catch((e) => {
        setLoading(false);
      });
  };

  const downloadReport = (p_row) => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      nearmeId: p_row.facilityId,
      nearmeName: p_row.facilityName,
    };
    API.post(URL.downloadCasePdfReportByFacilityId, oRequest)
      .then(({ data }) => {
        setLoading(false);
        let communitylinelistExcelContent = data.data.fileData;
        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],
          { type: "application/pdf" }
        );

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "Report_" + new Date().toLocaleString() + ".pdf";
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();
      })
      .catch((e) => {
        setLoading(false);
      });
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

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = aCols.map((col, index) => {
      col.style = function callback(cell, row, rowIndex, colIndex) {
        return {
          // backgroundColor: sColor,
          width: "10%",
        };
      };

      if (col.dataField === "noOfissuesReported") {
        col.style = function callback(cell, row, rowIndex, colIndex) {
          return {
            textAlign: "center",
            width: "10%",
          };
        };
      }
      if (col.dataField === "issue") {
        col.formatter = (rowContent, row) => {
          return (
            <span className="facilityTableDownlad">
              <a
                href="#"
                className="text-decoration-none"
                onClick={(e) => generateReport(row)}
              >
                <i className="far fa-file-pdf"></i>
              </a>
              <a
                href="#"
                className="text-decoration-none link"
                onClick={(e) => downloadReport(row)}
              >
                <i className="fa fa-download"></i>
              </a>
            </span>
          );
        };
      }
      if (col.dataField === "noOfPeopleReported") {
        col.style = function callback(cell, row, rowIndex, colIndex) {
          let sColor =
            row.noOfPeopleReported <= 5
              ? "#36A98A"
              : row.noOfPeopleReported >= 6 && row.noOfPeopleReported <= 15
              ? "#F3D491"
              : row.noOfPeopleReported > 15
              ? "#F63030"
              : "#008080";
          return {
            backgroundColor: sColor,
            width: "10%",
            color: "#fff",
            textAlign: "center",
          };
        };
      }

      if (col.dataField === "UniqueUsers") {
        col.style = function callback(cell, row, rowIndex, colIndex) {
          return {
            // backgroundColor: sColor,
            width: "10%",
            textAlign: "center",
          };
        };
      }

      if (col.dataField === "district") {
        col.formatter = (rowContent, row) => {
          let district = row.district.toString();
          return <span className="d-flex">{t(district)}</span>;
        };
      }

      if (col.dataField === "city") {
        col.formatter = (rowContent, row) => {
          let city = row?.city?.toString();
          return <span className="d-flex">{t(city)}</span>;
        };
      }

      if (col.dataField === "topchallengereported") {
        col.formatter = (rowContent, row) => {
          const d = districtWise[row.district]
            ? Object.keys(districtWise[row.district][0])[0]
            : "NA";
          return <span className="d-flex">{t(d)}</span>;
        };
      }

      if (col.dataField === "lastReportedDate") {
        col.formatter = (rowContent, row) => {
          return (
            <span className="d-flex justify-content-around">
              {/* {moment(new Date(row.lastReportedDate[0])).format("DD-MMM-YYYY")} */}
              {moment(row.lastReportedDate).format("DD-MMM-YYYY")}
            </span>
          );
        };
      }

      if (col.dataField === "phone") {
        col.style = function callback(cell, row, rowIndex, colIndex) {
          return {
            // backgroundColor: sColor,
            width: "10%",
          };
        };
      }

      if (col.dataField === "TotalCount") {
        col.style = function callback(cell, row, rowIndex, colIndex) {
          let sColor =
            row.TotalCount <= 5
              ? "#36A98A"
              : row.TotalCount >= 6 && row.TotalCount <= 15
              ? "#F3D491"
              : row.TotalCount > 15
              ? "#F63030"
              : "#008080";
          return {
            backgroundColor: sColor,
            color: "#fff",
            width: "10%",
            textAlign: "center",
          };
        };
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
    // console.log(flag,"flag")
    setfilterAppliedFlag(flag);
  };

  const toggleModal = () => {
    setfilterModal((prev) => !prev);
  };

  const downloadChat = () => {
    setLoading(true);
    let oRequest = { communityId: UUID };
    API.post(URL.DistrictLineListExcelGeneration, oRequest).then((res) => {
      let communitylinelistExcelContent = res.data.data.fileData;
      const fileBlob = new Blob(
        [base64ToUint8Array(communitylinelistExcelContent)],
        {
          type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        }
      );

      let objectURL = URL.createObjectURL(fileBlob);
      const exportLinkElement = document.createElement("a");
      exportLinkElement.hidden = true;
      exportLinkElement.download =
        "District" + new Date().toLocaleString() + ".xlsx";
      exportLinkElement.href = objectURL;
      exportLinkElement.text = "downloading...";

      document.body.appendChild(exportLinkElement);
      exportLinkElement.click();

      URL.revokeObjectURL(objectURL);
      exportLinkElement.remove();

      setLoading(false);
    });
  };

  const setData = (e) => {
    setSelectedValue(e);
    let stringToInt = parseInt(e.value);
    let isNumber = isNaN(stringToInt);
    selectedValueForDD = isNumber ? 0 : stringToInt;
    loadRecord(false);
  };

  const CSVEXPORTSave = ({ baseProps }) => {
    // This use to add data shortly
    // setFlag(true)
    let { columns, data } = baseProps,
      aFinalData = [],
      aCols = [];
    columns = columns.filter(({ csvExport }) => csvExport === undefined);
    columns.forEach(({ text }) => {
      aCols.push(text);
    });
    aFinalData.push(aCols);
    data.forEach((e) => {
      let aData = [];
      columns.forEach(({ dataField }) => {
        let sStr = (e[dataField] || "").toString();
        aData.push(sStr);
      });
      aFinalData.push(aData);
    });
    // var csvData = aFinalData.map(e => e.join(",")).join("\n");
    var csvData = toCSV(aFinalData);
    var BOM = "\uFEFF";
    var acsvData = BOM + csvData;
    var blob = new Blob([acsvData], { type: "text/csv;charset=utf-8" });
    saveAs(blob, `Districtlinelist.csv`);
  };

  const toCSV = (table) => {
    return table
      .map((row) =>
        row
          .map((cell) => {
            // We remove blanks and check if the column contains
            // other whitespace,`,` or `"`.
            // In that case, we need to quote the column.
            if (cell.replace(/ /g, "").match(/[\s,"]/)) {
              return '"' + cell.replace(/"/g, '""') + '"';
            }
            return cell;
          })
          .join(",")
      )
      .join("\n");
  };

  return (
    <>
      <Loader isLoading={loading} />

      <Card className="border-0 p-0px">
        <CardBody className="table_react_bootstrap responsive_table p-0px">
          <div className="d-flex facilityFilterDiv"></div>
          <ToolkitProvider
            keyField="forumid"
            key={districtWise}
            data={tableData}
            columns={renderTableColumn()}
            search
          >
            {(props) => (
              <div>
                <Row>
                  <Col sm="5" className="text-left hide">
                    <ButtonGroup className="">
                      <Button color="info" onClick={() => downloadChat()}>
                        <Trans>Export Excel</Trans>
                      </Button>
                      <Button
                        color="info"
                        className="mx-1"
                        onClick={() => {
                          setLoading(true);
                          loadData(true);
                        }}
                      >
                        <Trans>Load All Data</Trans>
                        {/* ({dataSet}) */}
                      </Button>
                    </ButtonGroup>
                  </Col>
                  {/* we added download excel in global level */}
                  {/* <Col className="text-left">
                    <div className="row tabactionbtnholder">
                      <div className="col-12">
                        <p className="mb-0">
                          <a
                            href="#"
                            className="dexcelbtn"
                            onClick={() => downloadChat()}
                          >
                            {t("Download Excel")}{" "}
                            <i className="fas fa-file-download"></i>
                          </a>
                        </p>
                      </div>
                    </div>
                  </Col> */}
                  <Col className="text-right searchbtnfix">
                    <div className="row">
                      <div className="col-3 resetBtn"></div>
                      <div className="col-12">
                        <SearchBar {...props.searchProps} />
                        <a
                          href="#"
                          className="dexcelbtn listfilterbtn"
                          onClick={() => {
                            loadRecord(true, apiRequest);
                          }}
                        >
                          {t("Load All Data")}
                          <i className="fa fa-table" aria-hidden="true"></i>
                        </a>
                        <a
                          href="#"
                          className="dexcelbtn mx-2"
                          {...props.csvProps}
                          onClick={(e) => CSVEXPORTSave({ ...props })}
                        >
                          {t("Export Table Data")}
                        </a>
                      </div>
                    </div>

                    {/* <ExportCSVButton
                      {...props.csvProps}
                      onClick={(e) => CSVEXPORTSave({ ...props })}
                      className="mx-2"
                    >
                      <Trans>Export Table Data</Trans>
                    </ExportCSVButton> */}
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
      <GlobalFIlter
        filterApplied={filterApplied}
        isOpen={filterModal}
        toggleModal={toggleModal}
      />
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
  };
};

export default connect(mapStateToProps, null)(DistrictFacilityLineList);
