import React, { useState, useEffect, useRef } from "react";
import _ from "lodash";
import { connect } from "react-redux";
import {
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Button,
} from "reactstrap";
import { Row, Col, Container } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import moment from "moment";
import BootstrapTable from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import { columns } from "./SurveyTableConfig";
import {
  filterRegWithDep,
  filterServiceData,
  removeSpacetoLowerCase,
} from "../../helper/index";
import {
  showAlert,
  showErrorMessage,
  successAlert,
} from "../../components/core/errorhandling";
import { saveAs } from "file-saver";
import { filterSurveyData, computeLocationFilters } from "../../helper";
import { logError } from "../../helper/auth";
import SurveyAnalyticsFormQuestions from "./SurveyAnalyticsFormQuestions";
import { hideEditOnSurvey } from "../../services/CommunitySpecific";
import * as XLSX from "xlsx";
import SurveyQuestionModal from "./SurveyQuestionModal";
import { setSurveyMedia } from "../../actions";
import { RoleManagementUtils } from "../User/Rolemanagement/RoleManagementUtils";

let surveyFlag = false;
const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;

const SurveyAnalytics = ({
  languageId,
  UUID,
  globalFilters,
  roleName,
  languageList,
  roleId,
  requestPayload,
}) => {
  const [loading, setLoading] = useState(true);
  const [t] = useTranslation();
  const [tableData, settableData] = useState([]);
  const [tableDataold, settableDataold] = useState([]);
  const [surveyId, setsurveyId] = useState(null);
  const [noDataText, setnoDataText] = useState("Loading...");
  const [isSurveyUpdated, setIsSurveyUpdated] = useState(false);
  const [modal, setmodal] = useState(false);
  const [selectedType, setselectedType] = useState("Show All");
  const [limitFrom, setlimitFrom] = useState(0);
  const [limitTo, setlimitTo] = useState(19);
  const [totalcount, settotalcount] = useState(null);
  const [noOfPages, setnoOfPages] = useState(null);
  const [sizePerPage, setsizePerPage] = useState(10);
  const [surveyListByUserIds, setSurveyListByUserIds] = useState([]);
  const [openMapModal, setOpenMapModal] = useState(false);
  const [surveyQuestionInfo, setSurveyQuestionInfo] = useState({});
  const [searchQuery, setSearchQuery] = useState("");

  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };
  const [aCols, setaCols] = useState(tConvertcols(columns.slice()));
  const [tablecolumns, setTablecolumns] = useState();
  const [allLangFilter, setAllLangFilter] = useState([]);
  const [surveyOptions, setsurveyOptions] = useState([]);
  const [userProfileData, setuserProfileData] = useState({});
  const [detailModal, setDetailModal] = useState(false);
  const [masterData, setMasterData] = useState({});
  const isFirstRender = useRef(true);

  useEffect(() => {
    let oRequest = {
        communityId: UUID,
        languageId: languageId,
      },
      oSurveysRequest = API.post(URL.getSurveyByCommunityId, oRequest);
    Promise.all([oSurveysRequest])
      .then(([oSurvey]) => {
        let aSurvey = oSurvey.data.data ? oSurvey.data.data : [];
        setsurveyOptions(
          aSurvey.map((e) => {
            return {
              value: e.id,
              label: e.name,
            };
          })
        );
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  useEffect(() => {
    getAllLangFilter();
    // dataMassageFunc(tablecolumns);
    if (isFirstRender.current) {
      isFirstRender.current = false;
    } else {
      getAnalyticTableDetail(false);
    }
  }, [surveyId]);

  useEffect(() => {
    if (Object.keys(requestPayload).length > 0) {
      getAnalyticTableDetail(false);
    }
  }, [requestPayload]);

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

  // commenting this code because surveyAnalytics API called twice.
  // useEffect(() => {
  //   setLoading(true);
  //   // getAnalyticDetail()
  //   if (UUID && languageId) {
  //     getAnalyticTableDetail();
  //   }
  // }, [UUID, languageId, globalFilters]);

  useEffect(() => {
    // here we converte pre answered questions list into one object that key is a question id and answer is question response
    if (surveyListByUserIds) {
      surveyListByUserIds.forEach((surveyListByUserId) => {
        surveyListByUserId?.masterQuestionsList &&
          surveyListByUserId.masterQuestionsList.forEach((questionList) => {
            function recursionToSetApiValue(questionList) {
              if (questionList?.dependentQuestionResponse?.length > 0) {
                questionList.dependentQuestionResponse.forEach((depedent) => {
                  recursionToSetApiValue(depedent);
                });
              }
              setSurveyQuestionInfo((prevState) => ({
                ...prevState,
                [questionList.id]:
                  questionList?.response?.value.join(",") || "",
              }));
            }
            recursionToSetApiValue(questionList);
          });
      });
    }
  }, [surveyListByUserIds]);

  const getAnalyticTableDetail = (flag) => {
    setLoading(true);
    let limitObject = {};
    if (!flag) {
      limitObject = {
        limitFrom: 0,
        limitTo: 100,
        limitFlag: true,
        //analyticsFlag: true,
      };
      requestPayload = {
        ...requestPayload,
        analyticsFlag: true,
        allTypeDataFlag: true,
        surveyStatusFlag: true,
        ...limitObject,
      };
    }

    requestPayload = {
      ...requestPayload,
      surveyId,
      analyticsFlag: true,
      allTypeDataFlag: true,
      surveyStatusFlag: true,
    };
    API.post(URL.getSurveyAnalyticsData, requestPayload)
      .then(({ data }) => {
        if (data && data.status && data.status === 200 && data.data) {
          dataMassageFunc(data.data);
          setMasterData(data.data);
        }
        if (!data.data) {
          setnoDataText("Something went wrong !!!");
        }
        setLoading(false);
      })
      .catch((error) => {
        setnoDataText("Something went wrong !!!");
        setLoading(false);
        showAlert();
        const errorObj = {
          component: "SurveyAnalytics",
          method: "getAnalyticTableDetail",
          error: error,
        };
        logError(errorObj);
      });
  };

  const changePaginationCount = (response, totaltablecount) => {
    let totaldatacount = response.surveyQuestionResponseDataSize;
    setnoOfPages(Math.ceil(totaltablecount / sizePerPage));
    settotalcount(totaldatacount);
    setlimitFrom(limitTo + 1);
    setlimitTo(limitTo + 19);
  };

  const dataMassageFunc = (data) => {
    // setTablecolumns(data);
    try {
      let temptablecol = _.cloneDeep(aCols);
      if (!data.questionIds || Object.keys(data.questionIds).length == 0) {
        showErrorMessage("Error", "Question id not found");
        return;
      }

      let quesarr = data.questionIds[languageId];
      let responsedataarr = data.surveyQuestionResponseMapData;
      if (Object.keys(responsedataarr).length >= 0) {
        setnoDataText("No Data available");
        settableData([]);
      }
      let tempquesobj = {};
      quesarr.map((ques) => {
        let findquesindex = temptablecol.findIndex(
          (o) => o.dataField == ques.questionId
        );
        if (findquesindex < 0) {
          temptablecol.push({
            healthWorkerId: ques.healthWorkerId,
            surveyId: ques.surveyId,
            dataField: ques.questionId,
            text: ques.questionName,
            sort: true,
            hidden: true,
          });
          tempquesobj[ques.questionId] = "";
        }
      });

      let respsonseAns = [];
      // from backend we receive multiple sections inside multiple objects so we need to conveter that multiple objects into one object based on survey
      const mergedArray = Object.values(responsedataarr).map((items) => {
        if (items.length === 1) {
          return { ...items[0], isMultipleSection: false };
        } else {
          return items.reduce((acc, obj) => {
            return {
              ...acc,
              surveyResponses: acc.surveyResponses.concat(obj.surveyResponses),
              isMultipleSection: true,
            };
          });
        }
      });

      mergedArray.map((res) => {
        let responsebyquestion = [];
        responsebyquestion = {
          caseId: res.surveyRefId,
          userId: res.userId,
          healthWorkerUserName: res.healthWorkerUserName
            ? res.healthWorkerUserName
            : "NA",
          createdDate: res.createdDate
            ? moment(res.createdDate).format("DD-MMM-YYYY")
            : "",
          surveyName: res.surveyName,
          channelType: res.channelType,
          isMultipleSection: res.isMultipleSection,
          surveyId: res.surveyId,
          healthWorkerId: res.healthWorkerId ? res.healthWorkerId : "NA",
          ...tempquesobj,
        };

        if (res.surveyResponses && res.surveyResponses.length > 0) {
          res.surveyResponses.map((resop) => {
            const [key, value] = Object.entries(resop)[0];
            let quesobj = quesarr.find((o) => o.questionId == key);
            if (value && value.length > 0) {
              value.map((v) => {
                if (v && quesobj) {
                  if (!responsebyquestion[key]) {
                    if (quesobj.optionMap != null) {
                      responsebyquestion[key] = quesobj.optionMap[v] || v;
                    }
                  } else {
                    responsebyquestion[key] =
                      responsebyquestion[key] + " , " + quesobj.optionMap[v] ||
                      v;
                  }
                }
              });
            }
          });
          respsonseAns.push(responsebyquestion);
        }
      });

      let tableDataAll = temptablecol;
      if (surveyId != null && surveyId !== undefined) {
        let filteredColumns = [];
        let finalColumns = [];
        filteredColumns = tableDataAll.filter((e) => e.surveyId === surveyId);
        finalColumns.push(...columns.slice());
        Array.prototype.push.apply(finalColumns, filteredColumns);
        setaCols(finalColumns);
      } else {
        setaCols(temptablecol);
      }
      if (respsonseAns.length > 0) {
        settableData([...respsonseAns]);
        settableDataold([...respsonseAns]);
        changePaginationCount(data, respsonseAns.length);
      }
    } catch (error) {
      const errorObj = {
        component: "SurveyAnalytics",
        method: "dataMassageFunc",
        error: error,
      };
      logError(errorObj);
    }

    setLoading(false);
  };

  const getAnalyticDetail = (flag = false) => {
    setLoading(true);
    let oRequest = flag
      ? {
          communityId: UUID,
          languageId: languageId,
          limitFrom: 0,
          limitTo: 100,
          limitFlag: false,
          roleId: roleId,
          isDefaultFilters: true,
        }
      : {
          communityId: UUID,
          languageId: languageId,
          limitFrom: 0,
          limitTo: 100,
          limitFlag: true,
          roleId: roleId,
          isDefaultFilters: true,
        };
    if (globalFilters) {
      let {
          dateFilter,
          registrationInfoFilter,
          surveyFilters,
          nearmeFilters,
          locationFilters,
        } = globalFilters,
        oTempFilters = {},
        sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");
      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + "T00:00:00",
          to: sToDate + "T23:59:59",
        };
      }
      if (registrationInfoFilter) {
        // oTempFilters.registrationInfoFilter = filterData(
        //   registrationInfoFilter
        // );
        var finalArr = [];
        registrationInfoFilter.map((regfilter) => {
          if (!regfilter[1]) {
            regfilter.push(...regfilter[0].children);
          }

          regfilter.map((regobj, idx) => {
            if (idx + 1 == regfilter.length) {
              return;
            }

            var index = regfilter[0].children.findIndex(
              (x) => x.label == regfilter[idx + 1].label
            );

            var langValueArr = [];
            for (let i = 0; i < allLangFilter.length; i++) {
              if (allLangFilter[i] != null) {
                var langValue = allLangFilter[
                  i
                ].registrationQuestionsFilters.filter(
                  (q) => q.questionList[0].questionId == regfilter[0].value
                )[0].questionList[0];
                langValueArr.push(langValue);
              }
            }

            for (let k = 0; k < langValueArr.length; k++) {
              let arr =
                langValueArr[k].optionMap[
                  Object.keys(langValueArr[k].optionMap)[index]
                ];
              finalArr.push({
                option: arr,
                questionId: regfilter[0].value,
                languageId: langValueArr[k].languageId,
              });
            }
          });
        });

        oTempFilters.registrationInfoFilter = finalArr;
      }
      if (nearmeFilters && nearmeFilters.length) {
        oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
      }
      if (locationFilters && locationFilters.length) {
        oTempFilters.locationFilters = computeLocationFilters(locationFilters);
      }
      if (surveyFilters) {
        oTempFilters.surveyFilters = filterSurveyData(surveyFilters);
      }

      oRequest.globalFilters = oTempFilters;

      if (oRequest.hasOwnProperty("registrationInfoFilter")) {
        oRequest["isDefaultFilters"] = false;
      }
    }
    API.post(URL.getSurveyAnalysisByCommunityIdWithGlobalFilters, oRequest)
      .then(({ data }) => {
        calculatTableData(data.data ? data.data || [] : []);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const isOptionType = (p_type) => {
    return p_type === "radio" || p_type === "checkbox" || p_type === "dropdown";
  };

  const date = moment(new Date()).format("MMMM Do YYYY, h:mm:ss a");

  const CalculateColumns = (p_data, p_cols, p_row) => {
    p_data.forEach((e) => {
      let {
          dependentQuestionResponse,
          optionMap,
          question,
          title,
          type,
          response,
        } = e,
        sQuestion = "";
      if (!question) {
        return;
      }
      sQuestion = removeSpacetoLowerCase(question);
      const found = p_cols.some((el) => el.dataField === sQuestion);
      if (!found) {
        p_cols.push({
          dataField: sQuestion,
          text: t(question),
          sort: true,
          classes: "analysis-cell-width",
        });
      }
      if (isOptionType(type.toLowerCase())) {
        let aVals = (response && response.value) || [],
          aAns = [];
        aVals.forEach((e) => {
          if (optionMap && optionMap[e]) {
            aAns.push(optionMap[e]);
          }
          p_row[sQuestion] = aAns.join(",");
        });
      } else {
        let sCell = ((response && response.value) || []).join(",");
        p_row[sQuestion] = sCell;
      }
      if (
        dependentQuestionResponse &&
        Array.isArray(dependentQuestionResponse) &&
        dependentQuestionResponse.length > 0
      ) {
        CalculateColumns(dependentQuestionResponse, p_cols, p_row);
      }
    });
  };

  const filterUndefined = (p_data, p_cols) => {
    let aData = [];
    p_data.forEach((e) => {
      let oTemp = {};
      p_cols.forEach(({ dataField }) => {
        oTemp[dataField] = e[dataField] || " ";
      });
      aData.push(oTemp);
    });

    return aData;
  };

  const calculatTableData = (p_data) => {
    let aData = [],
      aColumns = aCols.slice();
    p_data.forEach((e, index) => {
      let {
          caseId,
          userName,
          createdDate,
          surveyName,
          userId,
          questionResponseAnalysis,
          channelType,
          // healthWorkerId
        } = e,
        oTemp = {
          caseId,
          userName,
          createdDate: moment(createdDate).format("DD-MMM-YYYY"),
          surveyName,
          userId,
          channelType: channelType ? channelType : "Mobile App",
        };
      if (questionResponseAnalysis) {
        CalculateColumns(questionResponseAnalysis, aColumns, oTemp);
      }
      aData.push(oTemp);
    });

    if (surveyFlag) {
      let isAdded = aColumns.filter((x) => x.dataField === "surveyScore");
      if (isAdded.length === 0) {
        aColumns.push({
          dataField: "surveyScore",
          text: t("Survey Score"),
          sort: true,
          classes: "analysis-cell-width",
        });
      }
    }
    setaCols(aColumns);
    settableData(filterUndefined(aData, aColumns));
    setnoDataText(aData.length > 0 ? "" : "No Data available");
    setLoading(false);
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

  const getExcelData = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      roleType:
        roleName === "DS-TB" || roleName === "MDR-TB"
          ? [roleName]
          : ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      languageId: languageId,
      scheduledFlag: true,
      surveyId: surveyId,
      roleId: roleId,
    };

    // check if byte array empty then show message file not available
    API.post(URL.surveyExcelGeneration, oRequest)
      .then((res) => {
        let communitylinelistExcelContent = res.data.data.fileData;
        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],
          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );
        let name = "";
        // if (flag) {
        //   name = "Service_" + getPreviousDay() + ".xlsx";
        // } else {
        //   name = "Service_" + new Date().toLocaleString() + ".xlsx";
        // }

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "Survey_" + new Date().toLocaleString() + ".xlsx";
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

  const ExcelExportSave = ({ baseProps }) => {
    // This use to add data shortly
    // setFlag(true)
    let { columns, data } = baseProps,
      aFinalData = [],
      aCols = [];

    let modifiedEmployees = columns.map((obj) => {
      if (obj.hidden === true) {
        return { ...obj, hidden: false };
      }
      return obj;
    });

    modifiedEmployees = modifiedEmployees.filter(
      ({ csvExport }) => csvExport === undefined
    );
    modifiedEmployees.forEach(({ text }) => {
      aCols.push(text);
    });
    aFinalData.push(aCols);
    data.forEach((e) => {
      let aData = [];
      modifiedEmployees.forEach(({ dataField }) => {
        let sStr = (e[dataField] || "").toString();
        aData.push(sStr);
      });
      aFinalData.push(aData);
    });
    const worksheet = XLSX.utils.aoa_to_sheet(aFinalData);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, "Sheet1");
    XLSX.writeFile(
      workbook,
      `Survey_Analytics_${new Date().toLocaleString()}.xlsx`
    );

    modifiedEmployees = columns.map((obj) => {
      if (obj.hidden === false) {
        return { ...obj, hidden: true };
      }
      return obj;
    });
  };

  const onPageChange = (currentPage) => {
    if (totalcount == tableData.length) {
    } else if (currentPage == noOfPages) {
      getAnalyticTableDetail();
    }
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

  const selectedSurevyVal = (ele) => {
    setsurveyId(ele.value);
    setselectedType(ele.label);

    // let tableDataAll = tableDataold;
    // let x = tableDataAll.filter((e) => e.surveyName === ele.label);
    // if (x && x.length > 0) {
    //   settableData(x);
    // } else {
    //   settableData([...tableDataold]);
    //   setselectedType("Show All");
    // }
  };

  const editSurveyInfo = (rowContent, row) => {
    setOpenMapModal(true);
    setLoading(true);
    const oRequest = {
      languageId,
      caseSetSurveyId: row.caseId,
      multipleSections: row.isMultipleSection,
    };
    const multipleRequestPayoad = {
      communityId: UUID,
      languageId,
      surveyId: row.surveyId,
    };

    // on open model we call both API first is get survey response that survey field by user information and second is get all questions response

    const getIndividualSurvey = API.post(URL.getCaseSetSurveyDetails, oRequest);
    const getAllSurveyQuestions = API.post(
      URL.getMultipleSectionsWithQueResponseBySurveyId,
      multipleRequestPayoad
    );

    Promise.all([getIndividualSurvey, getAllSurveyQuestions])
      .then(([individualSurvey, allQuestions]) => {
        const individualSurveyList = individualSurvey.data.data;
        const allQuestionsSurveyList = allQuestions.data.data;
        const modifiedSurveyDetails = [];
        // inside if we execute multiple sections records and inside else we execte single section record
        if (individualSurveyList?.sectionIds) {
          individualSurveyList.sectionIds.forEach((sectionId, index) => {
            const sectionName = individualSurveyList.sectionIdNameMap[index];
            const questions = individualSurveyList.questionnaires[index];
            const surveyPrimaryId =
              individualSurveyList.surveyPrimaryIds[index];
            modifiedSurveyDetails.push({
              healthWorkerId: individualSurveyList.healthWorkerId,
              surveyId: individualSurveyList.surveyId,
              sectionId: sectionId,
              sectionName: sectionName,
              masterQuestionsList: questions,
              surveyPrimaryId: surveyPrimaryId,
            });
          });
        } else {
          modifiedSurveyDetails.push({
            surveyId: individualSurveyList.surveyId,
            sectionId: individualSurveyList.sectionId,
            surveyPrimaryId: individualSurveyList.id,
            sectionName: "",
            masterQuestionsList: individualSurveyList.questionnaire,
          });
        }

        // Here we check user response API's of question.id is not match with all questions response of question.id then pass that question inside user response question lists (So updatedModifiedSurveyDetails here we get all questions lists that contain  user filled question and not filled questions also)

        const updatedModifiedSurveyDetails = modifiedSurveyDetails?.map(
          (surveyDetail) => {
            const matchingSection = allQuestionsSurveyList.find(
              (section) => section.sectionId === surveyDetail.sectionId
            );
            if (matchingSection) {
              const masterQuestion = surveyDetail.masterQuestionsList;

              matchingSection.questionnaire.forEach((question) => {
                masterQuestion.map((q) => {
                  if (q.id === question.id) {
                    function renameKeyRecursive(obj) {
                      for (const key in obj) {
                        if (key === "dependentQuestionsList") {
                          obj["dependentQuestionResponse"] = obj[key];
                          delete obj[key];
                          // If there are items in dependentQuestionResponse, call renameKeyRecursive on each item
                          if (Array.isArray(obj["dependentQuestionResponse"])) {
                            obj["dependentQuestionResponse"].forEach((item) => {
                              renameKeyRecursive(item);
                            });
                          }
                        } else if (typeof obj[key] === "object") {
                          renameKeyRecursive(obj[key]);
                        }
                      }
                    }
                    renameKeyRecursive(question);
                    question.dependentQuestionResponse.forEach(
                      (questionItem) => {
                        const missingQuestion =
                          q.dependentQuestionResponse.find(
                            (obj) => obj.id === questionItem.id
                          );
                        if (!missingQuestion) {
                          q.dependentQuestionResponse.push(questionItem);
                        }
                      }
                    );
                  }
                  return q;
                });
              });
            }
            return surveyDetail;
          }
        );
        setSurveyListByUserIds(updatedModifiedSurveyDetails);
        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        console.log(error);
      });
  };

  const viewProfileData = (rowContent, row) => {
    setuserProfileData(row.caseId);
    handleToggleModal();
  };

  const handleToggleModal = () => {
    setDetailModal((prev) => !prev);
  };

  const renderTableColumn = () => {
    let updatedColumnList = aCols.reduce((accumulator, col) => {
      if (col.dataField === "action") {
        // this column is only for Ubunye so hardcore this condition
        if (hideEditOnSurvey.includes(UUID)) {
          const updatedCol = {
            ...col,
            formatter: (rowContent, row) => (
              <div
                className="text-center"
                onClick={() => editSurveyInfo(rowContent, row)}
              >
                <i className="fas fa-edit cursor-pointer"></i>
              </div>
            ),
          };
          accumulator.push(updatedCol);
        }
      } else {
        accumulator.push(col);
      }

      if (col.dataField == "viewmore") {
        col.text = t("View More");
        col.formatter = (rowContent, row) => {
          return (
            <div
              className="text-center"
              onClick={() => viewProfileData(rowContent, row)}
            >
              <i class="fa fa-ellipsis-v" aria-hidden="true"></i>
            </div>
          );
        };
      }

      return accumulator;
    }, []);
    return updatedColumnList;
  };

  const handleSurveyInfoToggleModal = () => {
    setSurveyQuestionInfo({});
    if (isSurveyUpdated) {
      setLoading(true);
      const onlyAnsweredQuestions = surveyListByUserIds.map((item) => {
        const updateResponse = (question) => {
          const id = question.id.toString();
          if (
            surveyQuestionInfo.hasOwnProperty(id) &&
            question &&
            question.response
          ) {
            question.response.value = [surveyQuestionInfo[id]];
          }

          if (question.dependentQuestionResponse?.length > 0) {
            const splitData = question.response.value[0].split(",");
            let depedentFilteredObject = [];
            question.dependentQuestionResponse.forEach((dependent) => {
              const dependentId = dependent.id.toString();
              if (surveyQuestionInfo.hasOwnProperty(dependentId) && dependent) {
                dependent.response = {
                  value: [surveyQuestionInfo[dependentId]],
                };
              }
              if (question.response.value.length > 0) {
                dependent.selectedOption.forEach((o) => {
                  const objectPresentInDepChild = splitData.includes(o);
                  if (objectPresentInDepChild) {
                    depedentFilteredObject.push(dependent);
                  }
                });
              }
              updateResponse(dependent);
            });
            question.dependentQuestionResponse = depedentFilteredObject;
          }
        };

        item.masterQuestionsList.forEach((question) => {
          updateResponse(question);
        });

        return item;
      });
      let updatedQuestionsLists = onlyAnsweredQuestions?.map(
        (allQuesWithResonse) => ({
          sectionId: allQuesWithResonse?.sectionId,
          id: allQuesWithResonse.surveyPrimaryId,
          questionResponse: allQuesWithResonse.masterQuestionsList.map(
            (masterQuestion) => {
              return {
                id: masterQuestion.id,
                dependentQuestionResponse:
                  masterQuestion.dependentQuestionResponse,
                optionMap: masterQuestion.optionMap,
                response: masterQuestion.response,
                title: masterQuestion.title,
                description: masterQuestion.description,
                question: masterQuestion.question,
                type: masterQuestion.type,
                responseExtension: masterQuestion.responseExtension,
                selectedOption: masterQuestion.selectedOption,
                dependentQuestionFlag: masterQuestion.dependentQuestionFlag,
                isMandatory: masterQuestion.isMandatory,
              };
            }
          ),
        })
      );

      let oRequest = {
        communityId: UUID,
        languageId,
        surveyId: onlyAnsweredQuestions[0]?.surveyId,
        sectionWiseQuestions: updatedQuestionsLists,
        newCode: true,
      };

      API.post(URL.updateSurveyFromDashboard, oRequest)
        .then((res) => {
          let updateSurveyFromDashboard = res.data.message;
          getAnalyticTableDetail(false);
          successAlert(t(`${updateSurveyFromDashboard}`));
          setLoading(false);
          setIsSurveyUpdated(false);
        })
        .catch((e) => {
          setLoading(false);
          setIsSurveyUpdated(false);
          showAlert();
          const errorObj = {
            component: "SurveyAnalytics",
            method: "handleSurveyInfoToggleModal",
            error: e,
          };
          logError(errorObj);
        });
    }

    setOpenMapModal(false);
  };

  const editData = (key, value, type = "remaningAll") => {
    if (type === "dropdown") {
      setSurveyQuestionInfo({
        ...surveyQuestionInfo,
        [key]: value.value,
      });
    } else if (type === "checkbox") {
      let convertestringToArray = surveyQuestionInfo[key];
      let spitData = convertestringToArray?.split(",");
      if (!spitData?.includes(value)) {
        spitData.push(value);
      } else {
        spitData.splice(spitData.indexOf(value), 1);
      }
      setSurveyQuestionInfo({
        ...surveyQuestionInfo,
        [key]: spitData.join(","),
      });
    } else if (type === "remaningAll") {
      setSurveyQuestionInfo({
        ...surveyQuestionInfo,
        [key]: value,
      });
    }
    setIsSurveyUpdated(true);
  };

  const handleSyncDashboard = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      hardReload: true,
      roleId: roleId,
    };
    API.post(URL.syncSurveyExcelGeneration, oRequest)
      .then(() => {
        getAnalyticTableDetail(false);
        setLoading(false);
        successAlert(t("Synced successfully"));
      })
      .catch((error) => {
        setLoading(false);
        const errorObj = {
          component: "SurveyAnalytics.js",
          method: "handleSyncDashboard",
          error,
        };
        logError(errorObj);
      });
  };
  const filteredSurveyOptions =
    searchQuery.length === 0
      ? surveyOptions
      : surveyOptions.filter((survey) =>
          survey.label.toLowerCase().includes(searchQuery.toLowerCase())
        );

  return (
    <>
      <Loader isLoading={loading} />
      <Container>
        <Row>
          <Col className="table_react_bootstrap responsive_table">
            <ToolkitProvider
              keyField="id"
              data={tableData}
              columns={renderTableColumn()}
              exportCSV={{
                fileName: `Survey Analysis (${date}).csv`,
                onlyExportFiltered: true,
                exportAll: true,
                noAutoBOM: false,
              }}
              search
            >
              {(props) => (
                <div>
                  <div className="card-header analysisDrop">
                    <div className="d-flex justify-content-end mb-0 w-100">
                      <Button
                        outline
                        color="light"
                        className="survey-sync-dashboard mr-10"
                        onClick={handleSyncDashboard}
                      >
                        <i class="nav-icon fa fa-solid fa-redo mr-10" />
                        Sync Data
                      </Button>
                      <Dropdown
                        isOpen={modal}
                        toggle={() => setmodal((prev) => !prev)}
                      >
                        <DropdownToggle caret outline color="light">
                          {t(selectedType)}
                        </DropdownToggle>
                        <DropdownMenu
                          id="dropdownSuverySection"
                          className="show-all-dropdown-list"
                        >
                          <input
                            className="dropdownSearchBar"
                            type="text"
                            placeholder="Search Sections"
                            value={searchQuery}
                            onChange={(e) => setSearchQuery(e.target.value)}
                          />
                          <DropdownItem
                            key={0}
                            onClick={(e) =>
                              selectedSurevyVal({
                                value: null,
                                label: "Show All",
                              })
                            }
                          >
                            {t("Show All")}
                          </DropdownItem>
                          {filteredSurveyOptions.map((ele, ind) => (
                            <DropdownItem
                              key={ind}
                              onClick={(e) => selectedSurevyVal(ele)}
                            >
                              {t(ele.label)}
                            </DropdownItem>
                          ))}
                        </DropdownMenu>
                      </Dropdown>
                    </div>
                  </div>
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
                          getAnalyticTableDetail(true);
                        }}
                      >
                        {t("Load All Data")}
                        <i className="fa fa-table" aria-hidden="true"></i>
                      </a>
                      <a
                        href="#"
                        className="dexcelbtn mx-2"
                        {...props.csvProps}
                        onClick={(e) => ExcelExportSave({ ...props })}
                      >
                        {t("Export Table Data")}
                      </a>
                    </div>
                  </div>
                  <div className="mb-3 text-center"></div>
                  <BootstrapTable
                    classes="analysis-table"
                    key={Math.random() * 9999}
                    {...props.baseProps}
                    bootstrap4
                    noDataIndication={t(noDataText)}
                    pagination={paginationFactory(paginationOption)}
                    striped
                    hover
                    responsive
                    defaultSorted={[{ dataField: "caseId", order: "desc" }]}
                    wrapperClasses="table-responsive"
                    exportCSV
                  />
                </div>
              )}
            </ToolkitProvider>
          </Col>
        </Row>
      </Container>
      {detailModal && (
        <SurveyQuestionModal
          masterData={masterData}
          openModal={detailModal}
          handleToggleModal={handleToggleModal}
          surveyID={userProfileData}
        />
      )}
      <Modal fullscreen="lg" isOpen={openMapModal}>
        <ModalHeader>
          {t("Survey Details")}
          <Button variant="primary" onClick={() => setOpenMapModal(false)}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Container>
            {surveyListByUserIds &&
              surveyListByUserIds.map((surveyListByUserId, indexId) => {
                return (
                  <div key={indexId}>
                    <div class="survey-section">
                      {surveyListByUserId.sectionName}
                    </div>
                    {surveyListByUserId?.masterQuestionsList &&
                      surveyListByUserId.masterQuestionsList.map(
                        (questionList) => {
                          return (
                            <SurveyAnalyticsFormQuestions
                              questionList={questionList}
                              surveyQuestionInfo={surveyQuestionInfo}
                              editData={editData}
                            />
                          );
                        }
                      )}
                  </div>
                );
              })}
          </Container>
        </ModalBody>
        <ModalFooter className="mt-2 survey-save">
          <Button onClick={handleSurveyInfoToggleModal}>Save</Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang ? selectedLang.languageId : 1,
    globalFilters: globalFilters,
    roleName: communityData.roleName ? communityData.roleName : "",
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};

export default connect(mapStateToProps, null)(SurveyAnalytics);
