import React, { useCallback, useEffect, useRef, useState } from "react";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";

import { connect, useDispatch, useSelector } from "react-redux";
import { saveAs } from "file-saver";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Container,
} from "reactstrap";
import Form from "react-bootstrap/Form";
import Tooltip from "react-bootstrap/Tooltip";
import { Row, Col, Button, Image, Badge } from "react-bootstrap";
import { CSVExport, Search } from "react-bootstrap-table2-toolkit";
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

import Indicator from "../../components/dashboard/Indicator";
import Tab from "react-bootstrap/Tab";
import Nav from "react-bootstrap/Nav";
import GlobalFIlter from "../../components/header/globalFIlter";
import { CommunityLineListUtils } from "./CommunityLineListUtils";
import { filter } from "lodash";
import { setFilterData } from "../../actions";

const { SearchBar } = Search;
const { ExportCSVButton } = CSVExport;

const CommunityLineList = (
  {
    //UUID,
    //languageId,
    //userId,
    //globalFilters,
    //roleName,
    //languageList,
    //roleId,
  }
) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [tableData, settableData] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading");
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

  const DBURL = `${final_config.databaseURL}/${UUID}/user_usage.json`;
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
  const [advancefilter, setFilter] = useState([globalFilters]);
  const UUID = useSelector((state) => state.communityData.communityId);
  const languageId = useSelector((state) => state.selectedLang.languageId);
  const globalFilters = useSelector((state) => state.globalFilters);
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

  useEffect(() => {
    dispatch(
      setFilterData({
        registrationInfoFilter: null,
        nearmeFilters: null,
        caseStatusFilter: null,
        filterApplied: false,
      })
    );
    // newDBURL changed with DBURL
    getAllLangFilter();
    return () => {
      dispatch(
        setFilterData({
          registrationInfoFilter: null,
          nearmeFilters: null,
          caseStatusFilter: null,
          filterApplied: false,
        })
      );
    };
  }, []);

  useEffect(() => {
    if (openChatModal == false) setLoading(false);
    //  loadData();
    API.get(`${final_config.databaseURL}/${UUID}/admin/messagescount.json`, {
      isFirebase: true,
    }).then((res) => {
      setChatCount(res.data ? res.data : []);
    });
  }, [UUID, openChatModal]);

  useEffect(() => {
    if (isFirstRender.current) {
      isFirstRender.current = false;
      if (globalFilters == null) {
        if (activeCllTab == "second") {
          loadData();
        }
      }
    } else {
      if (globalFilters == null || Object.keys(globalFilters).length > 0) {
        if (activeCllTab == "second") {
          loadData();
        }
      }
    }
  }, [getLineListFilter, globalFilters]);

  // useEffect(() => {
  //   if (globalFilters != null && activeCllTab == "second") {
  //     loadData();
  //   }
  // }, [globalFilters?.locationFilter, globalFilters, activeCllTab]);

  // useEffect(() => {
  //   if (globalFilters != null) {
  //     loadHandler(globalFilters.locationFilter);
  //   }
  // }, [globalFilters?.locationFilter, globalFilters]);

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

  const loadData = (p_load) => {
    setLoading(true);
    let oGetRoleTypeRequest = {
      communityId: UUID,
      isactive: true,
      languageId: languageId,
      roleType: ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      // registrationInfoFlag: false,
      registrationInfoFlag: true,
      roleId: roleId,
      isDefaultFilters: true,
      isDashboard: true,
    };
    if (!p_load) {
      oGetRoleTypeRequest = {
        ...oGetRoleTypeRequest,
        limitToApply: true,
        limitFrom: 0,
        limitTo: 100,
      };
    }

    if (globalFilters) {
      
      let { dateFilter, registrationInfoFilter, locationFilters } =
          globalFilters,
        sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");
      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );
      // if (dateFilter) {
      //   oGetRoleTypeRequest.from = dateFilter.from + "T00:00:00";
      //   oGetRoleTypeRequest.to = sToDate + "T23:59:59";
      // }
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
        oGetRoleTypeRequest.registrationInfoFilter = alllangregcombinearr;
      }
      // if (locationFilters && locationFilters.length) {
      //   oGetRoleTypeRequest.locationFilters =
      //     computeLocationFilters(locationFilters);
      // }
    }

    if (getLineListFilter?.dateFilter) {
      oGetRoleTypeRequest.from =
        getLineListFilter !== null && getLineListFilter.dateFilter !== null
          ? getLineListFilter.dateFilter.from
          : null;
      oGetRoleTypeRequest.to =
        getLineListFilter !== null && getLineListFilter.dateFilter !== null
          ? getLineListFilter.dateFilter.to
          : null;
    }

    let locationFilters = {
      country:
        getLineListFilter !== null && getLineListFilter.country !== null
          ? getLineListFilter.country
          : null,
      province:
        getLineListFilter !== null && getLineListFilter.province !== null
          ? getLineListFilter.province
          : null,
      district:
        getLineListFilter !== null && getLineListFilter.district !== null
          ? getLineListFilter.district
          : null,
    };

    if (getLineListFilter !== null) {
      oGetRoleTypeRequest = {
        ...oGetRoleTypeRequest,
        locationFilters,
      };
    }
    if (
      oGetRoleTypeRequest.hasOwnProperty("registrationInfoFilter") ||
      oGetRoleTypeRequest.hasOwnProperty("locationFilters") ||
      (oGetRoleTypeRequest.hasOwnProperty("from") &&
        oGetRoleTypeRequest.hasOwnProperty("to"))
    ) {
      oGetRoleTypeRequest["isDefaultFilters"] = false;
    }

    let roletype = API.post(URL.getApplicantByFilter, oGetRoleTypeRequest),
      userUsageApi = API.get(
        `${final_config.databaseURL}/${UUID}/sturctured_data/userwiseusage.json`
      );

    let tNumber = [];
    Promise.all([roletype, userUsageApi])
      .then(([resroletype, resUserUsageApi]) => {
        let aData = resroletype.data.data ? resroletype.data.data : [],
          userInMinutesData = resUserUsageApi.data || [],
          aTable = [];
        // aData.forEach((user) => {
        //   if (user.roleType == "GuestUser") {
        //     user.registrationInfoList = {
        //       languageId: 0,
        //       questionAnswerList: [],
        //       registrationInfo: null
        //     }
        //     console.log(user.userId)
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
              ).filter((fData) => fData.questionName == "Type of user");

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
                      fData.questionName == "TB Identification Number (NIT)"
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
        if (roleName === "DS-TB" || roleName === "MDR-TB") {
          aData.forEach((e, index) => {
            console.log("aData2>>", e);
            if (roleName === e.roleType) {
              aTable.push({
                id: e.userId,
                tbId:
                  tNumber[index].tbIdNumber == "0" ||
                  tNumber[index].tbIdNumber == undefined
                    ? "NA"
                    : tNumber[index].tbIdNumber,
                name: e.profile ? e.profile.nickName : "",
                onboarding: moment(e.onboardingDate).format("DD/MM/YYYY"),
                roleType: e.roleType,
                date: e.lastIssueReportingDate
                  ? moment(e.lastIssueReportingDate).format("DD/MM/YYYY")
                  : "",
                gender: getGender(e),
                age: getAge(e),
                keyPopulation: getKeyPop(e),
                countOfCasesRaised: e.noOfIssuesRaised,
                typeOfTb: getTypeOfTb(e),
                issueCount: e.issuesReported[0] ? e.issuesReported[0] : "NA",
                userUsageCol: e.userUsageCol || 0,
                ...e,
              });
            }
          });
        } else {
          aData.forEach((e, index) => {
            console.log("aData2>>>", e, tNumber[index]);
            aTable.push({
              id: e.userId,
              tbId:
                tNumber[index].tbIdNumber == "0" ||
                tNumber[index].tbIdNumber == undefined
                  ? "NA"
                  : tNumber[index].tbIdNumber,
              name: e.profile ? e.profile.nickName : "",
              onboarding: moment(e.onboardingDate).format("DD/MM/YYYY"),
              roleType: e.roleType,
              date: e.lastIssueReportingDate
                ? moment(e.lastIssueReportingDate).format("DD/MM/YYYY")
                : "",
              gender: getGender(e),
              age: getAge(e),
              keyPopulation: getKeyPop(e),
              countOfCasesRaised: e.noOfIssuesRaised,
              typeOfTb: getTypeOfTb(e),
              issueCount: e.issuesReported[0] ? e.issuesReported[0] : "NA",
              userUsageCol: e.userUsageCol || 0,
              ...e,
            });
          });
        }

        let position;
        let dataPosition;
        let checkData;
        userInMinutesData &&
          userInMinutesData.forEach((ele, index) => {
            position = aTable.findIndex((item) => item.id == ele.id);
            dataPosition = userInMinutesData.findIndex(
              (item) => item.id == ele.id
            );
            if (index == dataPosition) {
              aTable[position] = {
                ...aTable[position],
                userUsageCol: ele.usage,
              };
            }
          });
        settableData(aTable);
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
      if (col.dataField == "issue") {
        col.text = "Reports";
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
      if (col.dataField == "countOfCasesRaised") {
        col.text = "Number of cases reported";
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

      if (col.dataField == "userUsageCol") {
        col.text = "Usage in minutes";
        col.formatter = (rowContent, row) => {
          return (
            <span className="d-flex justify-content-around">
              {row.hasOwnProperty("userUsageCol")
                ? millisToMinutesAndSeconds(row.userUsageCol * 1000)
                : "NA"}
            </span>
          );
        };
      }
      return col;
    });
    updatedColumns = [
      ...updatedColumns,
      {
        dataField: "date",
        text: "Last updated date",
        sort: true,
      },
      {
        dataField: "location",
        text: "Location",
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
      {
        dataField: "chat",
        text: "Chat",
        sort: false,
        formatter: (rowContent, row) => {
          return (
            <div
              className="d-flex justify-content-around"
              onClick={() => setcurrentUserDetails(row)}
            >
              <i className="fas fa-comments">
                <Badge variant="danger" className="mx-2">
                  {getUnReadCount(row) == 0 ? "" : getUnReadCount(row)}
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
    if (index != -1) {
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
        if (dataField == "userUsageCol") {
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
        arr[2].value != "Select" &&
        arr[0].value &&
        arr[0].value != "Select") ||
      (arr[0].label && arr[0].value != "Select")
    ) {
      locationFilters.country = arr[1];
    }
    if (arr[2] && arr[2].value && arr[2].value != "Select") {
      locationFilters.district = [arr[2].label];
    }
    if (arr[0] && arr[0].value && arr[0].value != "Select") {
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
    if (arr[3] != "") {
      oGetRoleTypeRequest.from = new Date(arr[3]).toISOString();
    }
    if (arr[4] != "") {
      oGetRoleTypeRequest.to = new Date(arr[4]).toISOString();
    }
    if (arr[3] != "" && arr[4] != "") {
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

  const communiltyLLProps = {
    renderTableColumn: renderTableColumn,
    tableData: tableData,
    downloadChat: downloadChat,
    setLoading: setLoading,
    loadData: loadData,
    toggleModal: toggleModal,
    CSVEXPORTSave: CSVEXPORTSave,
    paginationFactory: paginationFactory,
    paginationOption: paginationOption,
    noDataText: noDataText,
    t: t,
    filterAppliedFlag: filterAppliedFlag,
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="mapdivholder">
        <div className="row">
          <div className="col-12 linelisttabsmainholder">
            <Tab.Container
              id="linelisttabs"
              defaultActiveKey={activeCllTab}
              activeKey={activeCllTab}
              onSelect={(e) => setActiveCllTab(e)}
              justify
            >
              <Row>
                <Col sm={12}>
                  <Nav variant="pills" className="flex-row nav-justified">
                    {CommunityLineListUtils.RenderNavTabs()}
                  </Nav>
                </Col>
                <Col sm={12}>
                  <Tab.Content>
                    {CommunityLineListUtils.RenderNavTabPane(
                      activeCllTab,
                      newlocationFilters,
                      newdateFilters,
                      communiltyLLProps
                    )}
                  </Tab.Content>
                </Col>
              </Row>
            </Tab.Container>
          </div>
        </div>
      </div>

      <div className="row mx-0px commlinelistpage">
        <div className="col-12 headervertcenter px-0px">
          <div className="w-100">
            <div className="redfooterdivbg">
              <div className="row mx-0px">
                <div className="col-6 footerleftdiv">
                  <p className="mb-0 text-left color-white">
                    {t(
                      "Please refer to the online dashboard for a more comprehensive view of TB community needs and how social barriers might be impacting programmatic outcomes and targets"
                    )}
                  </p>
                </div>
                <div className="col-6 pl-40px">
                  <p className=" text-left color-white">
                    {t("Need help or have any suggestions?")}
                  </p>
                  <div className="row contactsection">
                    <div className="col-9">
                      <div className="row">
                        <div className="col-6">
                          <Form.Control type="text" placeholder="Full Name" />
                        </div>
                        <div className="col-6">
                          <Form.Control type="email" placeholder="Email ID" />
                        </div>
                      </div>
                    </div>
                    <div className="col-3"></div>
                  </div>

                  <div className="row contactsection mt-11px">
                    <div className="col-9">
                      <div className="row">
                        <div className="col-12">
                          <Form.Control
                            type="text"
                            placeholder="Your concern or suggestions?"
                          />
                        </div>
                      </div>
                    </div>
                    <div className="col-3">
                      <Button variant="primary" type="submit">
                        Send
                      </Button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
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

export default CommunityLineList;
