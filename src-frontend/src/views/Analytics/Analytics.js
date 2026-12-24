import React, { useState, useEffect } from "react";
import moment from "moment";
import { convertToLocale, filterRegWithDep } from "../../helper";
import "react-bootstrap-table-next/dist/react-bootstrap-table2.min.css";
import {
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  Row,
  Col,
  Button,
  Card,
  CardBody,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Container,
  ButtonGroup,
} from "reactstrap";
import { Image, OverlayTrigger, Tooltip } from "react-bootstrap";
import { connect } from "react-redux";
import { Trans, useTranslation } from "react-i18next";
import { TableHeaderColumn } from "react-bootstrap-table";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import * as URL from "../../services/urls";
import { Form } from "react-bootstrap";
import { columns } from "./TableConfig";
import Loader from "../../components/loaders/loader";
import { reloadPage } from "../../actions";
import API from "../../services";
import { removeSpacetoLowerCase } from "../../helper/index";
import {
  showAlert,
  showErrorMessage,
  successAlert,
} from "../../components/core/errorhandling";
import { saveAs } from "file-saver";
import {
  filterData,
  filterServiceData,
  computeLocationFilters,
  filterServiceDataMap,
} from "../../helper";
import { logError } from "../../helper/auth";
import { isEmpty } from "lodash";
import { RoleManagementUtils } from "../User/Rolemanagement/RoleManagementUtils";

let dataArray = [];
let dataColumn = [];

const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;

const Analytics = ({
  UUID,
  reloadPage,
  languageId,
  componentId,
  globalFilters,
  roleName,
  roleId,
  languageList,
  tooltip,
  title,
  requestPayload,
}) => {
  const [t] = useTranslation();
  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };
  const [selectedType1, setselectedType1] = useState("");
  const [loading, setLoading] = useState(true);
  const [noDataText, setnoDataText] = useState("Loading");
  const [serviceDropdown, setServiceDropdown] = useState(false);
  const [renderTable, setRenderTable] = useState(false);
  const [tableData, settableData] = useState([]);
  const [excelTableData, setExceltableData] = useState([]);
  const [filteredTableData, setFilteredTableData] = useState([]);
  const [filteredTableDataOld, setFilteredTableDataOld] = useState([]);
  const [excelFilteredTableData, setExcelFilteredTableData] = useState([]);
  const [firstRender, setfirstRender] = useState(true);
  const [showFilters, setshowFilters] = useState(false);

  const [serviceList, setServiceList] = useState([]);
  const [serviceVal, setServiceVal] = useState(null);
  const [servicelistIds, setservicelistIds] = useState(null);

  const [ageOptions, setageOptions] = useState([]);
  const [age, setAge] = useState(null);
  const [ageDD, setageDD] = useState(false);

  const [genderOptions, setgenderOptions] = useState([]);
  const [gender, setgender] = useState(null);
  const [genderDD, setgenderDD] = useState(false);

  const [keypopOptions, setkeypopOptions] = useState([]);
  const [keypop, setkeypop] = useState(null);
  const [keypopDD, setkeypopDD] = useState(false);
  const [aCols, setaCols] = useState(tConvertcols(columns.slice()));
  const [aExcelCols, setExcelaCols] = useState(tConvertcols(columns.slice()));
  const [dataSet, setdataSet] = useState(0);

  const [userProfileData, setuserProfileData] = useState({});
  const [openModal, setopenModal] = useState(false);
  const [modal, setmodal] = useState(false);
  const [selectedType, setselectedType] = useState("Services");
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [listOfServices, setListOfServices] = useState([]);
  const [activeTab, setactiveTab] = useState("");
  const [questionBank, setquestionBank] = useState(null);
  // const [isYearDropdownOpen, setisYearDropdownOpen] = useState(false);
  const [serviceId, setserviceId] = useState(null);
  const [searchQuery, setSearchQuery] = useState("");

  const filteredServices =
    searchQuery.length === 0
      ? listOfServices
      : listOfServices.filter((service) =>
          service.name.toLowerCase().includes(searchQuery.toLowerCase())
        );

  useEffect(() => {
    setLoading(true);
    let oServiceListRequest = { communityId: UUID, languageId: 1 },
      oServiceList = API.post(URL.getServiceByCommunityId, oServiceListRequest);

    let dstbService = [
      "Clinical assessment DSTB",
      "TB drugs DSTB",
      "Household contact screening DSTB",
      "Testing and investigations at the laboratory",
      "Transmission prevention DSTB",
      "Patient education/ counseling support  DSTB",
      "Behaviors and opportunities DSTB",
    ];

    Promise.all([oServiceList])
      .then(([resservicelist]) => {
        let oServ = resservicelist.data.data,
          aServ = Array.isArray(oServ) ? oServ : [];
        let serviceList = [];
        if (roleName === "DS-TB") {
          aServ.forEach((element) => {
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
          aServ.forEach((element) => {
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
      })
      .catch((err) => {
        setLoading(false);
      });
  }, [UUID, globalFilters]);

  useEffect(() => {
    getAllLangFilter();

    let oRequeststatic = {
        communityId: UUID,
        languageId: languageId,
        contentId: 73,
      },
      oConfigFilter = {
        communityId: UUID,
        componentId: componentId,
        languageId: languageId,
      },
      oStaticConetent = API.post(
        URL.getRegistrationQuestionsForDashboard,
        oRequeststatic
      ),
      oConfig = API.post(URL.getConfiguredPageDetails, oConfigFilter);

    Promise.all([oStaticConetent, oConfig])
      .then(([{ data }, config]) => {
        let aData = data.data ? data.data : [],
          questionList = aData.map(({ questionList }) => questionList[0]),
          { filterCriteria } = config.data.data ? config.data.data : {},
          { serviceIdList } = filterCriteria ? filterCriteria : {},
          questionListconfig = filterCriteria
            ? filterCriteria.questionList
            : [];
        setservicelistIds(serviceIdList ? serviceIdList : []);
        setshowFilters(!!config.data.data);
        if (questionList) {
          questionList.forEach((e) => {
            let { questionId, optionMap, name, title } = e,
              oMap = computeOptions(optionMap, questionId);
            if (questionListconfig.indexOf(questionId) > -1) {
              if (title === "age") {
                setageOptions(oMap);
              } else if (title === "gender") {
                setgenderOptions(oMap);
              } else if (title === "keypop") {
                setkeypopOptions(oMap);
              }
            }
          });
        }
        setfirstRender(false);
      })
      .catch((error) => {
        console.log(error);
        showAlert();
      });
  }, [UUID]);

  useEffect(() => {
    if (servicelistIds && Object.keys(requestPayload).length > 0) {
      getAnalyticDetail(false);
    }
  }, [servicelistIds, requestPayload]);

  const computeOptions = (p_optionMap, p_id) => {
    let i,
      aTemp = [];
    for (i in p_optionMap) {
      aTemp.push({ text: i, label: p_optionMap[i], questionId: p_id });
    }
    return aTemp;
  };

  const getAnalyticDetail = (flag = false) => {
    setLoading(true);
    let dataMergeList = [];

    let limitObject = {};
    if (!flag) {
      limitObject = {
        limitFrom: 0,
        limitTo: 100,
        limitToApply: true,
      };
      requestPayload = { ...requestPayload, ...limitObject };
    }

    let configurationList = API.post(
      URL.getServiceAnalysisByCommunityIdWithGlobalFilters,
      requestPayload
    );

    Promise.all([configurationList])
      .then(([res, val2]) => {
        let data = res.data.data,
          oUsers = {};

        data.forEach((e) => {
          let obj = { ...e };
          dataMergeList.push(obj);
        });

        calculateTableData(dataMergeList);
        setRenderTable(true);
        setLoading(false);
        reloadPage(false);
      })
      .catch((error) => {
        setLoading(false);
        reloadPage(false);
      });
  };

  const getExcelData = (flag = true) => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      roleType:
        roleName === "DS-TB" || roleName === "MDR-TB"
          ? [roleName]
          : ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      languageId: languageId,
      scheduledFlag: true,
      serviceId: serviceId,
      roleId: roleId,
    };

    // check if byte array empty then show message file not available
    API.post(URL.serviceExcelGeneration, oRequest)
      .then((res) => {
        console.log("res", res);
        let communitylinelistExcelContent = res.data.data.fileData;
        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],
          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );

        let name = "";
        if (flag) {
          name = "Service_" + getPreviousDay() + ".xlsx";
        } else {
          name = "Service_" + new Date().toLocaleString() + ".xlsx";
        }

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download = name;
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  function getPreviousDay(date = new Date()) {
    const previous = new Date(date.getTime());
    previous.setDate(date.getDate() - 1);

    return previous.toLocaleString();
  }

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

  // useEffect(() => {
  //   if (!firstRender) {
  //     console.log("servicelistIds>>", firstRender);
  //     getAnalyticDetail();
  //   }
  // }, [UUID, age, gender, keypop, globalFilters]);

  const filterUndefined = (p_data, p_cols) => {
    let aData = [];
    p_data.forEach((e) => {
      let oTemp = {};
      p_cols.forEach(({ dataField }) => {
        oTemp[dataField] = e[dataField] || " ";
      });
      oTemp.serviceId = e.serviceId;
      oTemp.questionResponseAnalysis = e.questionResponseAnalysis;
      aData.push(oTemp);
    });
    return aData;
  };

  const CalculateColumnsforUser = (p_data, p_cols, p_row) => {
    p_data["questionAnswerList"].forEach((e) => {
      let { questionName, responseList, name } = e,
        sQuestion = removeSpacetoLowerCase(questionName || name);
      const found = p_cols.some((el) => el.dataField === sQuestion);
      if (!found) {
        p_cols.push({
          dataField: sQuestion,
          text: t(questionName),
          sort: true,
          classes: "analysis-cell-width",
        });
      }

      let sCell = (responseList || []).join(",");
      p_row[sQuestion] = sCell;
    });
  };

  const CalculateExcelColumnsforUser = (p_data, p_cols, p_row) => {
    p_data["questionAnswerList"].forEach((e) => {
      let { questionName, responseList, name } = e,
        sQuestion = removeSpacetoLowerCase(questionName || name);
      const found = p_cols.some((el) => el.dataField === sQuestion);
      if (!found) {
        p_cols.push({
          dataField: sQuestion,
          text: t(questionName),
          sort: true,
          classes: "analysis-cell-width",
        });
      }

      let sCell = (responseList || []).join(",");
      p_row[sQuestion] = sCell;
    });
  };

  const CalculateColumns = (p_data, p_cols, p_row) => {
    p_data.forEach((e) => {
      let { dependentQuestionResponse, questionName, response } = e,
        sQuestion = removeSpacetoLowerCase(questionName || "");
      const found = p_cols.some((el) => el.dataField === sQuestion);
      if (!found) {
        p_cols.push({
          dataField: sQuestion,
          text: t(questionName),
          sort: true,
          classes: "analysis-cell-width",
        });
      }

      let sCell = (response || []).join("**");
      p_row[sQuestion] = sCell;
      if (
        Array.isArray(dependentQuestionResponse) &&
        dependentQuestionResponse.length > 0
      ) {
        CalculateColumns(dependentQuestionResponse, p_cols, p_row);
      }
    });
  };

  const CalculateExcelColumns = (p_data, p_cols, p_row) => {
    p_data.forEach((e) => {
      let { dependentQuestionResponse, questionName, response } = e,
        sQuestion = removeSpacetoLowerCase(questionName || "");
      const found = p_cols.some((el) => el.dataField === sQuestion);
      if (!found) {
        p_cols.push({
          dataField: sQuestion,
          text: t(questionName),
          sort: true,
          classes: "analysis-cell-width",
        });
      }

      let sCell = (response || []).join(",");

      p_row[sQuestion] = sCell;
      if (
        Array.isArray(dependentQuestionResponse) &&
        dependentQuestionResponse.length > 0
      ) {
        CalculateExcelColumns(dependentQuestionResponse, p_cols, p_row);
      }
    });
  };

  const calculateExcelData = (p_data) => {
    let updatedTable = [],
      oSrvicesTypes = {},
      aColumns = aCols.slice();

    p_data.forEach((e) => {
      let {
          serviceName,
          serviceId,
          createdDate,
          registrationInfoList,
          caseStatus,
          caseHistory,
          userId,
          caseId,
          questionResponseAnalysis,
          lastModifiedDate,
          channelType,
          healthWorkerUsername,
          healthWorkerId,
        } = e,
        oRow = {
          serviceName,
          serviceId,
          createdDate: moment(createdDate).format("DD-MMM-YYYY"),
          registrationInfoList,
          userId,
          caseId,
          channelType: channelType ? channelType : "Mobile App",
          caseStatus,
          caseStatusT: t(caseStatus),
          questionResponseAnalysis,
          healthWorkerUsername: healthWorkerUsername
            ? healthWorkerUsername
            : "NA",
          healthWorkerId: healthWorkerId ? healthWorkerId : "NA",
        };
      if (caseHistory && Array.isArray(caseHistory)) {
        caseHistory.forEach(({ status, lastModifiedDate, createdDate }) => {
          if (
            status.toLowerCase() === "validated" ||
            status.toLowerCase() === "declined"
          ) {
            oRow.validationdate = lastModifiedDate
              ? moment(lastModifiedDate).format("DD-MMM-YYYY")
              : moment(createdDate).format("DD-MMM-YYYY");
          }
          if (
            status.toLowerCase() === "resolved" ||
            status.toLowerCase() === "unable to resolve"
          ) {
            oRow.caseclosuredate = lastModifiedDate
              ? moment(lastModifiedDate).format("DD-MMM-YYYY")
              : moment(createdDate).format("DD-MMM-YYYY");
          }
        });
        if (
          !oRow.validationdate &&
          (caseStatus === "Validated" || caseStatus === "Declined")
        ) {
          oRow.validationdate = lastModifiedDate
            ? moment(lastModifiedDate).format("DD-MMM-YYYY")
            : "";
        }

        if (
          !oRow.caseclosuredate &&
          (caseStatus === "Resolved" || caseStatus === "Unable to resolve")
        ) {
          oRow.caseclosuredate = lastModifiedDate
            ? moment(lastModifiedDate).format("DD-MMM-YYYY")
            : "";
        }
      }
      if (!oSrvicesTypes[serviceName]) {
        oSrvicesTypes[serviceName] = { id: serviceId, name: serviceName };
      }
      CalculateExcelColumns(questionResponseAnalysis, aColumns, oRow);
      updatedTable.push(oRow);
    });
    p_data.forEach((e) => {
      if (e.registrationInfoList != null) {
        CalculateExcelColumnsforUser(
          e.registrationInfoList,
          aColumns,
          updatedTable
        );
      }
    });

    updatedTable.forEach((i, v) => {
      if (i.registrationInfoList != null) {
        i.registrationInfoList.questionAnswerList.forEach((j) => {
          var nameConevntion = j.questionName ? j.questionName : j.name;
          i[removeSpacetoLowerCase(nameConevntion)] =
            j["responseList"].join(",");
        });
      }
    });

    dataColumn = aColumns;
    setExcelaCols(aColumns);
    let allServiceList = [];
    for (let k in oSrvicesTypes) {
      if (servicelistIds.indexOf(oSrvicesTypes[k].id) > -1) {
        allServiceList.push(oSrvicesTypes[k]);
      }
    }
    allServiceList.unshift({ name: "Select Service" });
    setServiceList(allServiceList);
    let aFinalData = filterUndefined(updatedTable, aColumns);
    setExceltableData(aFinalData);
    setExcelFilteredTableData(aFinalData);
    dataArray = aFinalData;
  };

  const viewProfileData = (rowContent, row) => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      userId: row.userId,
    };
    API.post(URL.getUserRegistrationInfoByUserId, oRequest).then(({ data }) => {
      let oData = data.data;
      let oRow = {
        ...row,
        registrationInfoList: oData.registrationInfoList || {},
      };
      setuserProfileData(oRow);
      handleToggleModal();
      setLoading(false);
    });
  };

  const handleToggleModal = () => {
    setopenModal((prev) => !prev);
  };

  const calculateTableData = (p_data) => {
    let updatedTable = [],
      oSrvicesTypes = {},
      updatedColumns = [
        ...aCols.slice(),
        {
          dataField: "view",
          text: "View Profile",
          sort: false,
          formatter: (rowContent, row) => {
            return (
              <div
                className="text-center"
                onClick={() => viewProfileData(rowContent, row)}
              >
                <i className="far fa-address-card"></i>
              </div>
            );
          },
        },
      ];
    let aColumns = updatedColumns;
    p_data.forEach((e) => {
      let {
          serviceName,
          serviceId,
          createdDate,
          registrationInfoList,
          caseStatus,
          caseHistory,
          userId,
          caseId,
          questionResponseAnalysis,
          lastModifiedDate,
          channelType,
          healthWorkerUsername,
          healthWorkerId,
        } = e,
        oRow = {
          serviceName,
          serviceId,
          createdDate: moment(createdDate).format("DD-MMM-YYYY"),
          registrationInfoList,
          userId,
          caseId,
          channelType: channelType ? channelType : "Mobile App",
          caseStatus,
          caseStatusT: t(caseStatus),
          questionResponseAnalysis,
          healthWorkerUsername: healthWorkerUsername
            ? healthWorkerUsername
            : "NA",
          healthWorkerId: healthWorkerId ? healthWorkerId : "NA",
        };
      if (caseHistory && Array.isArray(caseHistory)) {
        caseHistory.forEach(({ status, lastModifiedDate, createdDate }) => {
          if (
            status.toLowerCase() === "validated" ||
            status.toLowerCase() === "declined"
          ) {
            oRow.validationdate = lastModifiedDate
              ? moment(lastModifiedDate).format("DD-MMM-YYYY")
              : moment(createdDate).format("DD-MMM-YYYY");
          }
          if (
            status.toLowerCase() === "resolved" ||
            status.toLowerCase() === "unable to resolve"
          ) {
            oRow.caseclosuredate = lastModifiedDate
              ? moment(lastModifiedDate).format("DD-MMM-YYYY")
              : moment(createdDate).format("DD-MMM-YYYY");
          }
        });
        if (
          !oRow.validationdate &&
          (caseStatus === "Validated" || caseStatus === "Declined")
        ) {
          oRow.validationdate = lastModifiedDate
            ? moment(lastModifiedDate).format("DD-MMM-YYYY")
            : "";
        }

        if (
          !oRow.caseclosuredate &&
          (caseStatus === "Resolved" || caseStatus === "Unable to resolve")
        ) {
          oRow.caseclosuredate = lastModifiedDate
            ? moment(lastModifiedDate).format("DD-MMM-YYYY")
            : "";
        }
      }
      if (!oSrvicesTypes[serviceName]) {
        oSrvicesTypes[serviceName] = { id: serviceId, name: serviceName };
      }
      CalculateColumns(questionResponseAnalysis, aColumns, oRow);
      updatedTable.push(oRow);
    });
    p_data.forEach((e) => {
      if (e.registrationInfoList != null) {
        CalculateColumnsforUser(e.registrationInfoList, aColumns, updatedTable);
      }
    });

    updatedTable.forEach((i, v) => {
      if (i.registrationInfoList != null) {
        i.registrationInfoList.questionAnswerList.forEach((j) => {
          var nameConevntion = j.questionName ? j.questionName : j.name;
          i[removeSpacetoLowerCase(nameConevntion)] =
            j["responseList"].join(",");
        });
      }
    });

    let temp_col = reduceHeader(aColumns);
    setaCols(temp_col);

    let allServiceList = [];
    for (let k in oSrvicesTypes) {
      if (servicelistIds.indexOf(oSrvicesTypes[k].id) > -1) {
        allServiceList.push(oSrvicesTypes[k]);
      }
    }
    allServiceList.unshift({ name: "Select Service" });
    setServiceList(allServiceList);
    let aFinalData = filterUndefined(updatedTable, aColumns);
    settableData(aFinalData);
    setFilteredTableData(aFinalData);
    setFilteredTableDataOld(aFinalData);
    if (aFinalData.length > 0) {
      setnoDataText("Loading");
    } else {
      setnoDataText("No data available");
    }
    if (serviceVal) {
      filterAnalysisTable(serviceVal);
    }
  };

  const reduceHeader = (el) => {
    const container = [];
    el.map((item) => {
      item.headerTitle = function callback() {
        return item.title;
      };
      item.title = item.text;
      item.text.length > 50
        ? (item.text = item.text.slice(0, 50) + "...")
        : (item.text = item.text.slice(0, 50));
      container.push(item);
    });
    return container;
  };

  const filterAnalysisTable = (filterObj) => {
    let updatedTable = [],
      aColumns = columns.slice();
    tableData.forEach((e) => {
      let {
          serviceName,
          serviceId,
          createdDate,
          userId,
          caseId,
          questionResponseAnalysis,
          channelType,
          healthWorkerUsername,
          healthWorkerId,
        } = e,
        oRow = {
          serviceName,
          serviceId,
          createdDate: createdDate,
          userId,
          caseId,
          channelType: channelType ? channelType : "MobileApp",
          healthWorkerUsername: healthWorkerUsername
            ? healthWorkerUsername
            : "NA",
          healthWorkerId: healthWorkerId ? healthWorkerId : "NA",
        };
      if (filterObj.id == serviceId) {
        CalculateColumns(questionResponseAnalysis, aColumns, oRow);
        updatedTable.push(oRow);
      }
    });

    let temp_col = reduceHeader(aColumns);
    setaCols(temp_col);
    let aFinalData = filterUndefined(updatedTable, aColumns);
    setFilteredTableData(aFinalData);
    if (aFinalData.length > 0) {
      setnoDataText("Loading");
    } else {
      setnoDataText("No data available");
    }
  };

  function handleFilterServiceType(e) {
    setServiceVal(e);
    filterAnalysisTable(e);
  }
  const onClear = () => {
    setAge(null);
    setgender(null);
    setkeypop(null);
  };

  const date = moment(new Date()).format("MMMM Do YYYY, h:mm:ss a");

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

  const sizePerPageOptionRenderer = ({ text, page, onSizePerPageChange }) => (
    <li key={text} role="presentation" className="dropdown-item">
      {
        // eslint-disable-next-line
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

  const paginationOption = {
    page: 1, // which page you want to show as default
    sizePerPageList: [
      {
        text: "5",
        value: 5,
      },
      {
        text: "10",
        value: 10,
      },
      {
        text: "All",
        value: tableData.length,
      },
    ], // you can change the dropdown list for size per page
    sizePerPage: 10, // which size per page you want to locate as default
    pageStartIndex: 1, // where to start counting the pages
    paginationSize: 3, // the pagination bar size.
    prePageText: t("Prev"), // Previous page button text
    nextPageText: t("Next"), // Next page button text
    firstPageText: t("First"), // First page button text
    lastPageText: t("Last"), // Last page button text
    showTotal: true,
    sizePerPageOptionRenderer,
  };

  const CSVEXPORTSave = ({ baseProps }) => {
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
    saveAs(blob, `Services_(${date}).csv`);
  };
  // const CSVEXPORTSave = () => {
  //   let columns = dataColumn,
  //     data = dataArray,
  //     aFinalData = [],
  //     aCols = [];

  //   columns = columns.filter(({ csvExport }) => csvExport === undefined);
  //   columns.forEach(({ text }) => {
  //     aCols.push(text);
  //   });
  //   aFinalData.push(aCols);
  //   data.forEach((e) => {
  //     let aData = [];
  //     columns.forEach(({ dataField }) => {
  //       let sStr = (e[dataField] || "").toString();
  //       aData.push(sStr);
  //     });
  //     aFinalData.push(aData);
  //   });
  //   // var csvData = aFinalData.map(e => e.join(",")).join("\n");
  //   var csvData = toCSV(aFinalData);
  //   var BOM = "\uFEFF";
  //   var acsvData = BOM + csvData;
  //   var blob = new Blob([acsvData], { type: "text/csv;charset=utf-8" });
  //   saveAs(blob, `Issue Reporting (${date}).csv`);
  // };

  const scrollTop = () => {
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const handleSyncDashboard = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      hardReload: true,
      roleId: roleId,
    };
    API.post(URL.postClearCache, oRequest)
      .then(() => {
        getAnalyticDetail();
        setLoading(false);
        successAlert(t("Synced successfully"));
      })
      .catch((error) => {
        setLoading(false);
        const errorObj = {
          component: "Header.js",
          method: "handleSyncDashboard",
          error,
        };
        logError(errorObj);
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

  const selectedvalue = (ele) => {
    setserviceId(ele.id);
    setselectedType(ele.name);
    let tableDataOld = filteredTableDataOld;
    let x = tableDataOld.filter((e) => e.serviceId === ele.id);
    if (x && x.length > 0) {
      setFilteredTableData(x);
    } else {
      setFilteredTableData(filteredTableDataOld);
      setselectedType("Show all");
    }
  };

  const columnHover = (cell, row, enumObject, rowIndex) => {
    return cell;
  };

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = aCols.map((col, index) => {
      col.formatter = (rowContent, row) => {
        if (rowContent != " " && typeof rowContent === "string") {
          let exists = rowContent.includes("**");
          if (exists) {
            let listArray = rowContent.split("**");

            return (
              <ul>
                {listArray &&
                  listArray.map((listArritem) => <li>{listArritem}</li>)}
              </ul>
            );
          } else {
            return rowContent;
          }
        } else {
          return rowContent;
        }
      };
      return col;
    });

    return updatedColumns;
  };

  return (
    <>
      <Modal
        fullscreen="lg"
        isOpen={openModal}
        toggle={handleToggleModal}
        className="modalclose"
      >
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
                    return (
                      <Row className="my-3">
                        <Col>{key.charAt(0).toUpperCase() + key.slice(1)}</Col>:
                        <Col>
                          <Image
                            alt={key}
                            src={value}
                            className="img-responsive noImage"
                          />
                        </Col>
                      </Row>
                    );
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
                return (
                  <Row className="my-3" key={questionId}>
                    <Col>{name}</Col>:<Col>{responseList.join(",")}</Col>
                  </Row>
                );
              })}
          </Container>
        </ModalBody>
        <ModalFooter>
          <Button color="primary" onClick={handleToggleModal}>
            Ok
          </Button>
        </ModalFooter>
      </Modal>
      <div id="dashboard-analysis" className="container-fluid analytics_page">
        <Loader isLoading={loading} />
        {showFilters && (
          <div className="row">
            <div className="col-sm-12">
              <div className="card">
                {/* <div className="card-header">
                  <i className="fa fa-filter"></i>
                  <strong>
                    <Trans>Filters</Trans>
                  </strong>
                </div> */}
                {/* <div className="card-body">
                  {servicelistIds && servicelistIds.length > 0 && (
                    <div className="row">
                      <div className="col-sm-12 col-md-6">
                        <div className="form-group">
                          <div className="input-group">
                            <Dropdown
                              isOpen={serviceDropdown}
                              toggle={() => {
                                setServiceDropdown((prev) => !prev);
                              }}
                              name="Service"
                            >
                              <DropdownToggle caret outline color="light">
                                {serviceVal && serviceVal.id ? (
                                  serviceVal.name
                                ) : (
                                  <Trans>Select Service</Trans>
                                )}
                              </DropdownToggle>
                              <DropdownMenu>
                                {serviceList.map((ele, ind) => (
                                  <DropdownItem
                                    key={ind}
                                    onClick={() => handleFilterServiceType(ele)}
                                  >
                                    {ele.name}
                                  </DropdownItem>
                                ))}
                              </DropdownMenu>
                            </Dropdown>
                          </div>
                        </div>
                      </div>
                    </div>
                  )}
                  <Row className="my-3">
                    {ageOptions.length > 0 && (
                      <Col sm="6" md="3">
                        <Dropdown
                          isOpen={ageDD}
                          toggle={() => {
                            setageDD((prev) => !prev);
                          }}
                          name="age"
                        >
                          <DropdownToggle caret outline color="light">
                            {age ? age.label : t("Select Age")}
                          </DropdownToggle>
                          <DropdownMenu>
                            {ageOptions.map((ele, ind) => (
                              <DropdownItem
                                key={ind}
                                onClick={(e) => setAge(ele)}
                              >
                                {ele.label}
                              </DropdownItem>
                            ))}
                          </DropdownMenu>
                        </Dropdown>
                      </Col>
                    )}
                    {genderOptions.length > 0 && (
                      <Col sm="6" md="3">
                        <Dropdown
                          isOpen={genderDD}
                          toggle={() => {
                            setgenderDD((prev) => !prev);
                          }}
                          name="gender"
                        >
                          <DropdownToggle caret outline color="light">
                            {gender ? gender.label : t("Select Gender")}
                          </DropdownToggle>
                          <DropdownMenu>
                            {genderOptions.map((ele, ind) => (
                              <DropdownItem
                                key={ind}
                                onClick={(e) => setgender(ele)}
                              >
                                {ele.label}
                              </DropdownItem>
                            ))}
                          </DropdownMenu>
                        </Dropdown>
                      </Col>
                    )}
                    {keypopOptions.length > 0 && (
                      <Col sm="6" md="3">
                        <Dropdown
                          isOpen={keypopDD}
                          toggle={() => {
                            setkeypopDD((prev) => !prev);
                          }}
                          name="keypop"
                        >
                          <DropdownToggle caret outline color="light">
                            {keypop ? keypop.label : t("Select Key Population")}
                          </DropdownToggle>
                          <DropdownMenu>
                            {keypopOptions.map((ele, ind) => (
                              <DropdownItem
                                key={ind}
                                onClick={(e) => setkeypop(ele)}
                              >
                                {ele.label}
                              </DropdownItem>
                            ))}
                          </DropdownMenu>
                        </Dropdown>
                      </Col>
                    )}
                    <Col sm="6" md="3">
                      <Button color="danger" onClick={onClear}>
                        {t("Clear")}
                      </Button>
                    </Col>
                  </Row>
                </div> */}
              </div>
            </div>
          </div>
        )}
        <div className="row">
          <div className="col-sm-12">
            <main className="card">
              <div className="card-header analysisDrop">
                <div>
                  <i className="fa fa-table"></i>
                  <strong>
                    <Trans>Analysis</Trans>
                  </strong>
                </div>
                {/* Filter for service  */}
                <div className="d-flex">
                  <Button
                    outline
                    color="light"
                    className="survey-sync-dashboard mr-10"
                    onClick={handleSyncDashboard}
                  >
                    <i class="nav-icon fa fa-solid fa-redo" />
                    Sync Data
                  </Button>
                  <Dropdown
                    className="serviceDropdown"
                    isOpen={modal}
                    toggle={() => setmodal((prev) => !prev)}
                  >
                    <DropdownToggle caret outline color="light">
                      {t(selectedType)}
                    </DropdownToggle>
                    <DropdownMenu>
                      <input
                        className="dropdownSearchBar"
                        type="text"
                        placeholder="Search Services"
                        value={searchQuery}
                        onChange={(e) => setSearchQuery(e.target.value)}
                      />
                      <DropdownItem
                        key={0}
                        // onClick={(e) => setselectedType(ele)}
                        onClick={(e) => selectedvalue(0)}
                      >
                        {t("Show All")}
                      </DropdownItem>

                      {filteredServices.map((ele, ind) => (
                        <DropdownItem
                          key={ind}
                          // onClick={(e) => setselectedType(ele)}
                          onClick={(e) => selectedvalue(ele)}
                        >
                          {t(ele.name)}
                        </DropdownItem>
                      ))}
                    </DropdownMenu>
                  </Dropdown>
                </div>
              </div>
              <div className="card-body table_react_bootstrap responsive_table">
                <ToolkitProvider
                  title
                  keyField="id"
                  data={filteredTableData}
                  columns={renderTableColumn()}
                  exportCSV={{
                    fileName: `Issue Reporting (${date}).csv`,
                    onlyExportFiltered: true,
                    exportAll: true,
                  }}
                  search
                >
                  {(props) => (
                    <div>
                      <div className="exportsDiv">
                        <div>
                          <a
                            href="#"
                            className="dexcelbtn mx-2 hide"
                            color="primary"
                            onClick={() => getExcelData()}
                          >
                            {t("Download Excel")}
                            <i className="fas fa-file-download"></i>
                          </a>
                        </div>
                        <div>
                          <SearchBar {...props.searchProps} />
                          <a
                            href="#"
                            className="dexcelbtn mx-2"
                            color="primary"
                            onClick={() => {
                              getAnalyticDetail(true);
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

                      {/* <Dropdown
                        style={{ display: "inline-block", paddingRight: "4px" }}
                        color="primary"
                        isOpen={modal}
                        toggle={() => setmodal((prev) => !prev)}
                      >
                        <DropdownToggle caret outline color="primary">
                          {t("Export Excel")}
                        </DropdownToggle>
                        <DropdownMenu>
                          {["Today", "Yesterday"].map((ele, ind) => (
                            <DropdownItem
                              key={ind}
                              onClick={(e) =>
                                getExcelData(ele === "Today" ? false : true)
                              }
                            >
                              {t(ele)}
                            </DropdownItem>
                          ))}
                        </DropdownMenu>
                      </Dropdown> */}

                      <div className="py-0 text-center">
                        <Form>
                          {["checkbox"].map((type) => (
                            <div key={`custom-inline-${type}`}></div>
                          ))}
                        </Form>
                      </div>
                      <div
                        className="font-weight-bold text-uppercase text-truncate mb-3"
                        title={t(title)}
                      >
                        {t(title)}
                      </div>
                      <BootstrapTable
                        classes="analysis-table"
                        {...props.baseProps}
                        bootstrap4
                        columns={aCols}
                        noDataIndication={t(noDataText)}
                        pagination={paginationFactory(paginationOption)}
                        striped
                        hover
                        responsive
                        defaultSorted={defaultSorted}
                        // filter={filterFactory()}
                        wrapperClasses="table-responsive"
                        exportCSV
                      />
                    </div>
                  )}
                </ToolkitProvider>
              </div>
            </main>
            {/* <button id="button" onClick={scrollTop}>
              <i className="fas fa-arrow-up"></i>
            </button> */}
          </div>
        </div>
      </div>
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

export default connect(mapStateToProps, { reloadPage })(Analytics);
