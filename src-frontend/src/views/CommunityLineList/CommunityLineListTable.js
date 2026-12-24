import React, { useCallback, useEffect, useRef, useState } from "react";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import { connect, useDispatch, useSelector } from "react-redux";
import { saveAs } from "file-saver";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Container,
  Card,
  CardBody,
} from "reactstrap";
import Tooltip from "react-bootstrap/Tooltip";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import { Row, Col, Button, Image, Badge } from "react-bootstrap";
import paginationFactory from "react-bootstrap-table2-paginator";
import { useTranslation } from "react-i18next";
import moment from "moment";
import { columns } from "./config";
import FacilityMap from "../Smartsetup/Nearme/LocationMap";
import "react-date-picker/dist/DatePicker.css";
import Chatmodal from "./Chatmodal";
import { final_config } from "../../services/firebase";
import {
  computeLocationFilters,
  filterRegWithDep,
  filterServiceDataMap,
  appendGlobalFilters,
} from "./../../helper";
import SearchFilterBar from "../../components/SearchFilterBar/searchFilterBar";
import { showAlert } from "../../components/core/errorhandling";
import { CommunityLineListUtils } from "./CommunityLineListUtils";
import { filter } from "lodash";
import { setFilterData } from "../../actions";

const { SearchBar } = Search;
const { ExportCSVButton } = CSVExport;

const CommunityLineListTable = ({
  requestPayload,
  //UUID,
  //languageId,
  //userId,
  //roleName,
  //languageList,
  //roleId,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [tableData, settableData] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading...");
  const [openModal, setopenModal] = useState(false);
  const [openMapModal, setopenMapModal] = useState(false);
  const [userProfileData, setuserProfileData] = useState({});
  const [openChatModal, setopenChatModal] = useState(false);
  const [currentUserDetails, setcurrentUserDetails] = useState(null);
  const [chatCounts, setChatCount] = useState([]);
  const [adminUnread, setadminUnread] = useState(0);
  const [dataSet, setdataSet] = useState(0);
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [flag, setflag] = useState(false);
  const [toDate, settoDate] = useState("");
  const [graphData, setgrpahData] = useState([]);
  const [showEndDate, setshowEndDate] = useState("");
  const [showOverAllPercent, setshowOverAllPercent] = useState(0);
  const [showMonthyOverAllPercent, setshowMonthyOverAllPercent] = useState(0);
  const [fromDate, setfromDate] = useState("");
  const [totalOnboarded, setTotalOnboarded] = useState(0);
  const [totalRegistered, setTotalRegistered] = useState(0);
  const [totalReportedCases, setTotalReportedCases] = useState(0);
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const [filterModal, setfilterModal] = useState(false);
  const [advanceFilterObj, setAdvanceFilterobj] = useState({});

  const [newlocationFilters, setnewlocationFilters] = useState({});
  const [newdateFilters, setnewdatetFilters] = useState({});
  const [userUsageData, setUserUsageData] = useState(undefined);
  const [testVariable, setTestVariable] = useState(true);

  const [activeCllTab, setActiveCllTab] = useState(
    useSelector((state) => state.activeCLLReducer.activeTab) || "second"
  );
  const UUID = useSelector((state) => state.communityData.communityId);
  const languageId = useSelector((state) => state.selectedLang.languageId);
  const roleName = useSelector((state) =>
    state.communityData.roleName ? state.communityData.roleName : ""
  );
  const communityData = useSelector((state) => state.communityData);
  const languageList = useSelector((state) =>
    state.communityData.communityLanguageLinking
      ? state.communityData.communityLanguageLinking
      : []
  );
  const roleId = useSelector((state) =>
    state.communityData.roleId ? state.communityData.roleId : ""
  );
  const getLineListFilter = useSelector((state) => state.cummulativeFilterData);
  const dispatch = useDispatch();
  const isFirstRender = useRef(true);
  const [apiRequest, setApiRequest] = useState({});
  const DBURL = `${final_config.databaseURL}/${UUID}/user_usage.json`;

  useEffect(() => {
    // newDBURL changed with DBURL
    getAllLangFilter();
  }, []);

  useEffect(() => {
    if (
      (requestPayload !== undefined || requestPayload !== null) &&
      Object.keys(requestPayload).length > 0
    ) {
      loadData(false, requestPayload);
      setApiRequest(requestPayload);
    }
  }, [requestPayload]);

  useEffect(() => {
    if (openChatModal === false) setLoading(false);
    //  loadData();
    API.get(`${final_config.databaseURL}/${UUID}/admin/messagescount.json`, {
      isFirebase: true,
    }).then((res) => {
      setChatCount(res.data ? res.data : []);
    });
  }, [UUID, openChatModal]);

  useEffect(() => {
    if (currentUserDetails) {
      toggleChatModal();
    }
  }, [currentUserDetails]);

  function millisToMinutesAndSeconds(millis) {
    var minutes = Math.floor(millis / 60000);
    var seconds = ((millis % 60000) / 1000).toFixed(0);
    // return minutes + ":" + (seconds < 10 ? '0' : '') + seconds;
    return minutes;
  }

  const loadData = (p_load, requestData) => {
    setLoading(true);
    let payloadReq;
    if (!p_load) {
      payloadReq = {
        ...requestData,
        limitToApply: true,
        limitFrom: 0,
        limitTo: 100,
        isDashboard: true,
      };
    } else {
      payloadReq = requestData;
      payloadReq["isDashboard"] = true;
    }
    if (
      Object.keys(requestData).includes("dateFilter") &&
      requestData["dateFilter"] !== null
    ) {
      payloadReq["from"] = requestData?.dateFilter?.from;
      payloadReq["to"] = requestData?.dateFilter?.to;
    }

    // if (Object.keys(payloadReq).includes("userRegistrationFilterData")) {
    //   delete payloadReq["userRegistrationFilterData"];
    // }

    let roletype = API.post(URL.getApplicantByFilter, payloadReq);
    let tNumber = [];
    Promise.all([roletype])
      .then(([resroletype]) => {
        let aData = resroletype.data.data ? resroletype.data.data : [];
        // userInMinutesData = resUserUsageApi.data || [];

        // aData.forEach((user) => {
        //   if (user.roleType == "GuestUser") {
        //     user.registrationInfoList = {
        //       languageId: 0,
        //       questionAnswerList: [],
        //       registrationInfo: null
        //     }
        //   }
        // })
        aData.sort((a, b) => b.noOfIssuesRaised - a.noOfIssuesRaised); // desc order
        aData &&
          aData.map((userDetail) => {
            let Obj = {};

            if (
              userDetail.registrationInfoList &&
              userDetail.registrationInfoList !== null
            ) {
              let resQuestionAnswerList =
                userDetail.registrationInfoList.questionAnswerList;

              let filterTypeUser = (
                (resQuestionAnswerList && resQuestionAnswerList) ||
                []
              ).filter((fData) => fData.questionName === "Type of user");

              if (
                filterTypeUser.length > 0 &&
                Object.keys(filterTypeUser[0]).includes(
                  "dependentQuestionsList"
                )
              ) {
                let filterDependentQuestion =
                  filterTypeUser[0] &&
                  filterTypeUser[0].dependentQuestionsList.filter(
                    (fData) =>
                      fData.questionName === "TB Identification Number (NIT)"
                  );

                if (filterDependentQuestion.length > 0) {
                  let filterResponseListCount =
                    filterDependentQuestion[0] &&
                    filterDependentQuestion[0].responseList[0];
                  Obj.key = userDetail.userId;
                  Obj["tbIdNumber"] = filterResponseListCount;
                  tNumber.push(Obj);
                } else {
                  Obj.key = userDetail.userId;
                  Obj["tbIdNumber"] = "0";
                  tNumber.push(Obj);
                  return;
                }
              } else {
                Obj.key = userDetail.userId;
                Obj["tbIdNumber"] = "0";
                tNumber.push(Obj);
                return;
              }
            } else {
              Obj.key = userDetail.userId;
              Obj["tbIdNumber"] = "0";
              tNumber.push(Obj);
              return;
            }
          });
        const aTable = [];
        if (roleName === "DS-TB" || roleName === "MDR-TB") {
          aData.forEach((e, index) => {
            if (roleName === e.roleType) {
              aTable.push({
                id: e.userId,
                tbId:
                  tNumber[index].tbIdNumber === "0" ||
                  tNumber[index].tbIdNumber === undefined
                    ? "NA"
                    : tNumber[index].tbIdNumber,
                name: e.profile ? e.profile.nickName : "",
                onboarding: moment(e.onboardingDate).format("DD-MMM-YYYY"),
                roleType: e.roleType,
                date: e.lastIssueReportingDate
                  ? moment(e.lastIssueReportingDate).format("DD-MMM-YYYY")
                  : "",
                gender: getGender(e),
                age: getAge(e),
                keyPopulation: getKeyPop(e),
                city: getCity(e),
                district: getDistrict(e),
                referredBy: getReferredBy(e),
                userType: e.userType || "NA",
                countOfCasesRaised: e.noOfIssuesRaised,
                typeOfTb: getTypeOfTb(e),
                issueCount: e.issuesReported[0] ? e.issuesReported[0] : "NA",
                userUsageCol: e.userUsageCol || 0,
                ...e,
                healthWorkerId: e.healthWorkerId || "NA",
                healthWorkerUserName: e.healthWorkerUserName || "NA",
              });
            }
          });
        } else {
          aData.forEach((e, index) => {
            aTable.push({
              id: e.userId,
              tbId:
                tNumber[index].tbIdNumber === "0" ||
                tNumber[index].tbIdNumber === undefined
                  ? "NA"
                  : tNumber[index].tbIdNumber,
              name: e.profile ? e.profile.nickName : "",
              onboarding: moment(e.onboardingDate).format("DD-MMM-YYYY"),
              roleType: e.roleType,
              date: e.lastIssueReportingDate
                ? moment(e.lastIssueReportingDate).format("DD-MMM-YYYY")
                : "",
              gender: getGender(e),
              age: getAge(e),
              keyPopulation: getKeyPop(e),
              city: getCity(e),
              district: getDistrict(e),
              referredBy: getReferredBy(e),
              userType: e.userType || "NA",
              countOfCasesRaised: e.noOfIssuesRaised,
              typeOfTb: getTypeOfTb(e),
              issueCount: e.issuesReported[0] ? e.issuesReported[0] : "NA",
              userUsageCol: e.userUsageCol || 0,
              ...e,
              healthWorkerId: e.healthWorkerId || "NA",
              healthWorkerUserName: e.healthWorkerUserName || "NA",
            });
          });
        }
        // userInMinutesData &&
        //   userInMinutesData.forEach((ele, index) => {
        //     position = aTable.findIndex((item) => item.id == ele.id);
        //     dataPosition = userInMinutesData.findIndex(
        //       (item) => item.id == ele.id
        //     );
        //     if (index == dataPosition) {
        //       aTable[position] = {
        //         ...aTable[position],
        //         userUsageCol: ele.usage,
        //       };
        //     }
        //   });
        // Sorting aTable by id in descending order
        const aTableSorted = [...aTable].sort((a, b) => b.id - a.id); // sort table by id in descending
        settableData(aTableSorted);
        setdataSet(resroletype.data.dataSize || 0);
        setnoDataText(t("No data found"));
        setLoading(false);
        setflag(false);
      })
      .catch((e) => {
        //showAlert(e);
        setLoading(false);
      });
  };

  const getReferredBy = (data) => {
    // Default return value if no match found
    const retValue = "NA";

    // Early return if required properties don't exist
    if (!data?.registrationInfoList?.questionAnswerList?.length) {
      return retValue;
    }

    // Find the question answer with "Referred by" identifier
    const referredByQuestion =
      data.registrationInfoList.questionAnswerList.find(
        (question) =>
          question.commonIdentifier?.toLowerCase() === "referred by" ||
          question.title?.toLowerCase() === "referred by"
      );

    // If found and has responses, return the first response, otherwise return default
    if (referredByQuestion?.responseList?.length > 0) {
      return referredByQuestion.responseList[0];
    }

    return retValue;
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
            ele.title?.toLowerCase() === "type of user"
        );
        if (typeOfTB.length > 0) {
          return typeOfTB[0].responseList[0] || "NA";
        }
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
                    element.title?.toLowerCase() === "key population") &&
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

  const getCity = (e) => {
    if (
      e.registrationInfoList &&
      e.registrationInfoList.questionAnswerList !== null &&
      e.registrationInfoList.questionAnswerList.length
    ) {
      let cityObj = e.registrationInfoList.questionAnswerList.filter(
        (ele) =>
          ele.commonIdentifier?.toLowerCase() === "city" ||
          ele.commonIdentifier?.toLowerCase() === "province"
      );
      if (cityObj.length > 0) {
        let cityData = cityObj[0];
        return cityData.responseList[0];
      } else {
        return "NA";
      }
      // return "NA";
    }
  };

  const getDistrict = (e) => {
    if (
      e.registrationInfoList &&
      e.registrationInfoList.questionAnswerList !== null &&
      e.registrationInfoList.questionAnswerList.length
    ) {
      let cityObj = e.registrationInfoList.questionAnswerList.filter(
        (ele) => ele.commonIdentifier?.toLowerCase() === "district"
      );
      if (cityObj.length > 0) {
        let cityData = cityObj[0];
        return cityData.responseList[0];
      } else {
        return "NA";
      }
      // return "NA";
    }
  };

  const getAllLangFilter = () => {
    var allLangFilterArr = [];
    for (let i = 0; i < languageList.length; i++) {
      let oRequest = {
        communityId: UUID,
        languageId: languageList[i].languageId,
      };
      API.post(URL.getGlobalFiltersForCommunity, oRequest).then(({ data }) => {
        allLangFilterArr.push(data.data);
      });
    }
    setAllLangFilter(allLangFilterArr);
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

  const viewLocationData = (rowContent, row) => {
    setuserProfileData(row);
    handleMapToggleModal();
  };
  const handleMapToggleModal = () => {
    setopenMapModal(!openMapModal);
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

      if (oRow.profile) {
        oRow.profile.phoneNumber = oData.phoneNumber;
      }
      setuserProfileData(oRow);
      handleToggleModal();
      setLoading(false);
    });
  };

  const handleToggleModal = () => {
    setopenModal((prev) => !prev);
  };

  const generateReport = (p_id) => {
    setLoading(true);
    let oRequest = { communityId: UUID, userId: p_id };
    API.post(URL.downloadPdfReportByUserId, oRequest)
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

  const downloadReport = (p_id) => {
    setLoading(true);
    let oRequest = { communityId: UUID, userId: p_id };
    API.post(URL.downloadPdfReportByUserId, oRequest)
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

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = columns.map((col, index) => {
      if (col.dataField === "issue") {
        col.text = t("Reports");
        col.formatter = (rowContent, row) => {
          return (
            <span className="d-flex justify-content-around">
              <a
                href="#"
                className="text-decoration-none link"
                onClick={(e) => generateReport(row.userId)}
              >
                <i className="far fa-file-pdf"></i>
              </a>
              <a
                href="#"
                className="text-decoration-none link"
                onClick={(e) => downloadReport(row.userId)}
              >
                <i className="fa fa-download"></i>
              </a>
            </span>
          );
        };
      }
      if (col.dataField === "countOfCasesRaised") {
        col.text = t("Number of cases reported");
        col.style = function callback(cell, row, rowIndex, colIndex) {
          let sColor =
            row.countOfCasesRaised <= 5
              ? "#36A98A"
              : row.countOfCasesRaised >= 6 && row.countOfCasesRaised <= 15
              ? "#F3D491"
              : row.countOfCasesRaised > 15
              ? "#F63030"
              : "#008080";
          return {
            backgroundColor: sColor,
            color: "#fff",
            textAlign: "center",
          };
        };
      }

      if (col.dataField === "userUsageCol") {
        col.text = t("Usage in minutes");
        col.formatter = (rowContent, row) => {
          return (
            <span className="d-flex justify-content-around">
              {row.hasOwnProperty("userUsageCol")
                ? millisToMinutesAndSeconds(row.userUsageCol * 1000)
                : "0"}
            </span>
          );
        };
      }
      if (col.dataField === "name") {
        col.text = t("Nick Name");
      }
      if (col.dataField === "id") {
        col.text = t("User id");
      }
      if (col.dataField === "date") {
        col.text = t("Last updated date");
      }
      if (col.dataField === "tbId") {
        col.text = t("TB Id");
      }
      if (col.dataField === "onboarding") {
        col.text = t("Onboarding Date");
      }
      if (col.dataField === "age") {
        col.text = t("Age");
      }
      if (col.dataField === "gender") {
        col.text = t("Gender");
      }
      if (col.dataField === "keyPopulation") {
        col.text = t("Key Population");
      }
      if (col.dataField === "issueCount") {
        col.text = t("Issues Reported");
      }
      if (col.dataField === "city") {
        col.text = t("City");
      }
      if (col.dataField === "district") {
        col.text = t("District");
      }
      return col;
    });
    updatedColumns = [
      ...updatedColumns,
      {
        dataField: "date",
        text: "Last updated date",
        formatter: (rowContent, row) => {
          return (
            <div
              className="text-center"
              onClick={() => viewLocationData(rowContent, row)}
            >
              <i className="fas fa-map-marked-alt"></i>
            </div>
          );
        },
      },
      {
        dataField: "view",
        text: t("View Profile"),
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
      {
        dataField: "chat",
        text: t("Chat"),
        sort: false,
        formatter: (rowContent, row) => {
          return (
            <div
              className="d-flex justify-content-around"
              onClick={() => setcurrentUserDetails(row)}
            >
              <i className="fas fa-comments">
                <Badge variant="danger" className="mx-2">
                  {getUnReadCount(row) === 0 ? "" : getUnReadCount(row)}
                </Badge>
              </i>
            </div>
          );
        },
      },
    ];
    return updatedColumns;
  };

  const getUnReadCount = (value) => {
    const id = value.id.toString();
    let keys = Object.keys(chatCounts);
    let index = keys.indexOf(id);
    if (index !== -1) {
      let val = chatCounts[keys[index]];
      return val.adminunread;
    }

    return 0;
  };

  const paginationOption = {
    page: 1, // which page you want to show as default
    sizePerPageList: [
      {
        text: "20",
        value: 20,
      },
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

  const toggleChatModal = () => {
    if (openChatModal) {
      setcurrentUserDetails(null);
    }
    setopenChatModal((prev) => !prev);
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

  const downloadChat = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      roleType:
        roleName === "DS-TB" || roleName === "MDR-TB"
          ? [roleName]
          : ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      languageId: languageId,
      scheduledFlag: true,
      roleId: roleId,
    };

    API.post(URL.CommunityLineListExcelGeneration, oRequest)
      .then((res) => {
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
          "Communitylinelist_" + new Date().toLocaleString() + ".xlsx";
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

  const date = moment(new Date()).format("MMMM Do YYYY, h:mm:ss a");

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
        let sStr;
        // below if condition added to add usage in mimutes column in excel which taking data from firebase api
        // condition includes code for conversion of seconds into minutes
        if (dataField === "userUsageCol") {
          let data = isNaN(millisToMinutesAndSeconds(e[dataField] * 1000))
            ? "NA"
            : millisToMinutesAndSeconds(e[dataField] * 1000);
          sStr = data.toString();
        } else {
          sStr = (e[dataField] || "").toString();
        }

        aData.push(sStr);
      });

      aFinalData.push(aData);
    });
    // var csvData = aFinalData.map(e => e.join(",")).join("\n");
    var csvData = toCSV(aFinalData);
    var BOM = "\uFEFF";
    var acsvData = BOM + csvData;
    var blob = new Blob([acsvData], { type: "text/csv;charset=utf-8" });
    saveAs(blob, `Communitylinelist.csv`);
  };

  const renderTooltip = (str) => <Tooltip id="button-tooltip">{str}</Tooltip>;

  const filterApplied = (flag) => {
    setfilterAppliedFlag(flag);
  };

  const toggleModal = () => {
    setfilterModal((prev) => !prev);
  };

  const loadHandler = (arr) => {
    let locationFilters = {};
    // if (arr[1] && arr[2].label && arr[2].label != "Please select district" && arr[0].label && arr[0].label != 'Please select province')
    if (
      (arr[2].label &&
        arr[2].value !== "Select" &&
        arr[0].value &&
        arr[0].value !== "Select") ||
      (arr[0].label && arr[0].value !== "Select")
    ) {
      locationFilters.country = arr[1];
    }
    if (arr[2] && arr[2].value && arr[2].value !== "Select") {
      locationFilters.district = [arr[2].label];
    }
    if (arr[0] && arr[0].value && arr[0].value !== "Select") {
      locationFilters.province = arr[0].obj.provincealiasname;
    }

    setnewlocationFilters(locationFilters);
    let oGetRoleTypeRequest = {
      // communityId: UUID,
      // isactive: true,
      // languageId: languageId,
      // roleType: ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      // registrationInfoFlag: true,
      // roleId: roleId,
      // isDefaultFilters: true,
    };

    if (Object.keys(locationFilters).length) {
      oGetRoleTypeRequest.locationFilters = locationFilters;
    }
    if (arr[3] !== "") {
      oGetRoleTypeRequest.from = new Date(arr[3]).toISOString();
    }
    if (arr[4] !== "") {
      oGetRoleTypeRequest.to = new Date(arr[4]).toISOString();
    }
    if (arr[3] !== "" && arr[4] !== "") {
      let from = moment(arr[3]).format("YYYY-MM-DD");

      let to = moment(arr[4]).format("YYYY-MM-DD");

      let dateFilter = {
        from: from + "T00:00:00",
        to: to + "T23:59:59",
      };
      setnewdatetFilters(dateFilter);
    } else {
      setnewdatetFilters({});
    }
    // ttt

    oGetRoleTypeRequest = {
      ...oGetRoleTypeRequest,
      // limitToApply: true,
      // limitFrom: 0,
      // limitTo: 100,
    };
    setAdvanceFilterobj(oGetRoleTypeRequest);
    return oGetRoleTypeRequest;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="row cltableholdermain">
        <div className="col-12">
          <Card className="border-0 p-0px">
            <CardBody className="table_react_bootstrap responsive_table p-0px">
              <div className="d-flex facilityFilterDiv float-right"></div>
              <ToolkitProvider
                keyField="forumid"
                data={tableData}
                columns={renderTableColumn()}
                search
              >
                {(props) => (
                  <div>
                    <Row>
                      {/* we added download excel in global level */}
                      {/* <Col sm="6" className="text-left">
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
                          <div className="col-9">
                            <SearchBar {...props.searchProps} />
                            <a
                              href="#"
                              className="dexcelbtn listfilterbtn"
                              onClick={() => {
                                setLoading(true);
                                loadData(true, apiRequest);
                              }}
                            >
                              {t("Load All Data")}{" "}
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
                      </Col>
                    </Row>
                    <div className="py-0 text-center"></div>

                    <BootstrapTable
                      {...props.baseProps}
                      bootstrap4
                      noDataIndication={t(noDataText)}
                      pagination={paginationFactory(paginationOption)}
                      striped
                      hover
                      responsive
                      defaultSorted={defaultSorted}
                      wrapperClasses="table-responsive"
                      keyField="forumid"
                    />
                  </div>
                )}
              </ToolkitProvider>
            </CardBody>
          </Card>
        </div>
      </div>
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
                  if (key === "phoneNumber") {
                    if (value) {
                      return (
                        <Row className="my-3">
                          <Col>{"Phone Number"}</Col>:<Col>{value}</Col>
                        </Row>
                      );
                    } else {
                      return (
                        <Row className="my-3">
                          <Col>{"Phone Number"}</Col>:
                          <Col>{t("Not Available!")}</Col>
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
          {/* <Button
            color="primary"
            onClick={handleToggleModal}
          >
            Do Something
          </Button> */}{" "}
          <Button onClick={handleToggleModal}>Ok</Button>
        </ModalFooter>
      </Modal>
      <Modal
        fullscreen="xl"
        isOpen={openMapModal}
        toggle={handleMapToggleModal}
      >
        <ModalHeader toggle={handleMapToggleModal}>
          {t("Location Details")}
          <Button variant="primary" onClick={() => handleMapToggleModal(false)}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Container>
            <FacilityMap dataInfo={userProfileData} />
          </Container>
        </ModalBody>
        <ModalFooter>
          {/* <Button
            color="primary"
            onClick={handleToggleModal}
          >
            Do Something
          </Button> */}{" "}
          <Button onClick={() => handleMapToggleModal(false)}>Ok</Button>
        </ModalFooter>
      </Modal>
      {currentUserDetails && openChatModal && (
        <Chatmodal
          openModal={openChatModal}
          handleToggleModal={toggleChatModal}
          data={currentUserDetails}
        />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    // UUID: communityData.communityId,
    // languageId: selectedLang.languageId,
    // globalFilters: globalFilters,
    // roleName: communityData.roleName ? communityData.roleName : "",
    // communityData: communityData,
    // languageList: communityData.communityLanguageLinking
    //   ? communityData.communityLanguageLinking
    //   : [],
    // roleId: communityData.roleId ? communityData.roleId : "",
  };
};

export default CommunityLineListTable;
