import React, { useEffect, useState } from "react";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import { connect } from "react-redux";
import { saveAs } from "file-saver";
import {
  Card,
  CardBody,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  ButtonGroup,
} from "reactstrap";
import { Row, Col, Button, Image, Badge } from "react-bootstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { useTranslation } from "react-i18next";
import moment from "moment";
import { columns } from "./config";
import FacilityMap from "../Smartsetup/Nearme/LocationMap";
import "react-date-picker/dist/DatePicker.css";
import Chatmodal from "./Chatmodal";
import { Trans } from "react-i18next";
import { final_config } from "../../services/firebase";
import {
  filterData,
  filterServiceData,
  computeLocationFilters,
  filterRegWithDep,
  filterServiceDataMap,
} from "../../helper";
import { showAlert } from "../../components/core/errorhandling";
import Select from "react-select";

import Indicator from "../../components/dashboard/Indicator";

const { SearchBar } = Search;
const { ExportCSVButton } = CSVExport;

const ReminderActivityTracker = ({
  UUID,
  languageId,
  globalFilters,
  roleName,
  languageList,
  roleId,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [tableData, settableData] = useState([]);
  const [tableDataCol, settableCol] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading");
  const [modal, setmodal] = useState(false);
  const [tableDataold, settableDataold] = useState([]);
  const [surveyId, setsurveyId] = useState(null);
  const [openModal, setopenModal] = useState(false);
  const [openMapModal, setopenMapModal] = useState(false);
  const [userProfileData, setuserProfileData] = useState({});
  const [openChatModal, setopenChatModal] = useState(false);
  const [currentUserDetails, setcurrentUserDetails] = useState(null);

  const [selectedType, setselectedType] = useState("Surveys");
  const [surveyName, setSurveyName] = useState("");
  const [surveyOptions, setsurveyOptions] = useState([]);

  useEffect(() => {
    settableData([]);
    setLoading(true);
    console.log("setsurveyId", surveyId);
    let oRequest = {
      communityId: UUID,
      languageId: languageId,
      surveyId: surveyId,
      is15days: true,
    };
    // newDBURL changed with DBURL
    let oReminderRequest = API.post(
      URL.getTreatmentAdherenceSurveyData,
      oRequest
    );
    console.log("oReminderRes", oRequest);
    Promise.all([oReminderRequest])
      .then(([oReminderResponse]) => {
        let oReminderRes = oReminderResponse.data.data
          ? oReminderResponse.data.data
          : [];

        let tabData = [];
        if (oReminderRes.length > 0) {
          oReminderRes.forEach((e) => {
            let key = Object.keys(e.datewiseData);
            let dArr = [];
            let obj = {};
            console.log("keys", key);
            if (key.length > 0) {
              key.forEach((ele) => {
                let date = moment(ele).format("YYYY-MM-DD");
                obj[date] = e.datewiseData[ele];
                // dArr.push(obj)
              });
              console.log("obj", dArr);
            }

            tabData.push({
              id: e.userId,
              rhc: e.rhc == null ? "NA" : e.rhc,
              district: e.district == null ? "NA" : e.district,
              ...obj,
            });
          });
          settableData(tabData);
        }

        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
      });
  }, [surveyId]);

  useEffect(() => {
    let oRequest = {
        communityId: UUID,
        languageId: languageId,
      },
      oSurveysRequest = API.post(URL.getSurveyByCommunityId, oRequest);
    Promise.all([oSurveysRequest])
      .then(([oSurvey]) => {
        console.log("oSurvey", oSurvey.data.data);
        let aSurvey = oSurvey.data.data ? oSurvey.data.data : [];

        setsurveyOptions(
          aSurvey.map((e) => {
            return {
              value: e.id,
              label: e.name,
            };
          })
        );
        setsurveyId(aSurvey[0].id);
        let name = aSurvey.map((e) => {
          return {
            value: e.id,
            label: e.name,
          };
        });
        setSurveyName(name[0]);
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  const selectedvalue = (ele) => {
    console.log("element", ele);
    setsurveyId(ele.value);
    setSurveyName(ele);
    // setselectedType(ele.label);

    // let tableDataAll = tableDataold;
    // let x = tableDataAll.filter(e => e.surveyName === ele.label);
    // if (x && x.length > 0) {
    //   // console.log("x",x)
    //   settableData(x)
    // } else {
    //   settableData([...tableDataold])
    //   setselectedType('Show All')
    // }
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

  const handleToggleModal = () => {
    setopenModal((prev) => !prev);
  };

  // const generateReport = (p_id) => {
  //   setLoading(true);
  //   let oRequest = { communityId: UUID, userId: p_id };
  //   API.post(URL.downloadPdfReportByUserId, oRequest)
  //     .then(({ data }) => {
  //       setLoading(false);
  //       let communitylinelistExcelContent = data.data.fileData;
  //       const fileBlob = new Blob(
  //         [base64ToUint8Array(communitylinelistExcelContent)],
  //         { type: "application/pdf" }
  //       );

  //       let objectURL = URL.createObjectURL(fileBlob);
  //       window.open(objectURL);
  //     })
  //     .catch((e) => {
  //       setLoading(false);
  //     });
  // };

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

  let previousDays = () => {
    let arr = [];
    for (let i = 0; i <= 15; i++) {
      var now = moment().subtract(i, "d").format("YYYY-MM-DD");
      arr.push({
        dataField: now,
        text: now,
      });
    }
    return arr;
  };

  // const renderTableColumn = () => {
  //   let updatedColumns = [];

  //   updatedColumns = columns.map((col, index) => {
  //     if (col.dataField == "issue") {
  //       col.text = "# Reports";
  //       col.formatter = (rowContent, row) => {
  //         return (
  //           <span className="d-flex justify-content-around">
  //             <a
  //               href="#"
  //               className="text-decoration-none link"
  //               onClick={(e) => console.log(row.userId)}
  //             >
  //               <i className="far fa-file-pdf"></i>
  //             </a>
  //             <a
  //               href="#"
  //               className="text-decoration-none link"
  //               onClick={(e) => downloadReport(row.userId)}
  //             >
  //               <i className="fa fa-download"></i>
  //             </a>
  //           </span>
  //         );
  //       };
  //     }
  //     if (col.dataField == "issueCount") {
  //       col.text = "# Issues Reported";
  //       col.formatter = (rowContent, row) => {
  //         return (
  //           <span className="d-flex justify-content-around">
  //             {row.noOfIssuesRaised}
  //           </span>
  //         );
  //       };
  //       col.style = function callback(cell, row, rowIndex, colIndex) {
  //         let sColor =
  //           row.noOfIssuesRaised < 5
  //             ? "#008080"
  //             : 6 < row.noOfIssuesRaised < 15
  //               ? "#006666"
  //               : row.noOfIssuesRaised > 15
  //                 ? "#004c4c"
  //                 : "#008080";
  //         return {
  //           backgroundColor: sColor,
  //         };
  //       };
  //     }
  //     return col;
  //   });
  //   updatedColumns = [
  //     ...updatedColumns,
  //     // ...previousDays()
  //   ];

  //   console.log("updatedColumns",updatedColumns)
  //   return updatedColumns;
  // };

  const renderTableColumn = () => {
    let updatedColumns = [];

    updatedColumns = columns.map((col, index) => {
      if (col.dataField == "issue") {
        col.text = "# Reports";
        col.formatter = (rowContent, row) => {
          return (
            <span className="d-flex justify-content-around">
              <a
                href="#"
                className="text-decoration-none link"
                onClick={(e) => console.log(row.userId)}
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
      if (col.dataField == "issueCount") {
        col.text = "# Issues Reported";
        col.formatter = (rowContent, row) => {
          return (
            <span className="d-flex justify-content-around">
              {row.noOfIssuesRaised}
            </span>
          );
        };
        col.style = function callback(cell, row, rowIndex, colIndex) {
          let sColor =
            row.noOfIssuesRaised < 5
              ? "#008080"
              : 6 < row.noOfIssuesRaised < 15
              ? "#006666"
              : row.noOfIssuesRaised > 15
              ? "#004c4c"
              : "#008080";
          return {
            backgroundColor: sColor,
          };
        };
      }
      return col;
    });
    updatedColumns = [...updatedColumns, ...previousDays()];

    let finalColumns = [];

    finalColumns = updatedColumns.map((col, index) => {
      let arr = [];
      for (let i = 0; i <= 15; i++) {
        var now = moment().subtract(i, "d").format("YYYY-MM-DD");
        arr.push(now);
      }

      if (arr.length > 0) {
        arr.forEach((ele) => {
          if (col.dataField == ele) {
            console.log("new", ele);
            col.style = function callback(cell, row, rowIndex, colIndex) {
              console.log("color", row[ele]);
              let sColor =
                row[ele] == "Yes"
                  ? "#00b200"
                  : row[ele] == "No"
                  ? "#DC143C"
                  : "";
              return {
                backgroundColor: sColor,
                textAlign: "center",
              };
            };
          }
        });
      }
      return col;
    });

    return finalColumns;
  };

  console.log();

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
      languageId: languageId,
    };

    API.post(URL.excelForUserSurvey, oRequest)
      .then((res) => {
        let excelData = res.data.data.fileData;

        const fileBlob = new Blob([base64ToUint8Array(excelData)], {
          type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        });

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "Remindertracker" + new Date().toLocaleString() + ".xlsx";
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
    saveAs(blob, `Remindertracker(${date}).csv`);
  };

  return (
    <>
      <Loader isLoading={loading} />
      {/* <Container className="my-4" style={{ color: "black" }}>
        <Row>
          <Col sm="12" md="3">
            <Indicator
              value={totalOnboarded}
              text="Total Onboarded"
              tooltip={t(
                "Total number of people who have downloaded the Application"
              )}
            />
          </Col>
          <Col sm="12" md="3">
            <Indicator
              value={totalRegistered}
              text="Total Registered"
              tooltip={t(
                "Total Number of People who have  filled in at least one of the registration fields"
              )}
            />
          </Col>
          <Col sm="12" md="3">
            <Indicator
              value={totalReportedCases}
              text="PEOPLE REPORTED BARRIERS"
              tooltip={t(
                "Total number of unique users who accessed the 'Get Involved' module and reported an issue or grievance"
              )}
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
      </Container> */}
      {/* 
      <div className="d-flex justify-content-end mb-3">
                    <Dropdown
                      isOpen={modal}
                      toggle={() => setmodal((prev) => !prev)}
                    >
                      <DropdownToggle caret outline color="light">
                        {selectedType}
                      </DropdownToggle>
                      <DropdownMenu>
                        <DropdownItem
                          key={0}
                          onClick={(e) => selectedvalue(0)}
                        >
                          Show All
                        </DropdownItem>
                        {surveyOptions.map((ele, ind) => (
                          <DropdownItem
                            key={ind}
                            onClick={(e) => selectedvalue(ele)}
                          >
                            {ele.label}
                          </DropdownItem>
                        ))}
                      </DropdownMenu>
                    </Dropdown>
                  </div> */}

      <Card className="border-0 m-3">
        <CardBody className="table_react_bootstrap responsive_table">
          <div className="d-flex facilityFilterDiv float-right">
            {/* <Dropdown
              isOpen={provinceOpen}
              toggle={provinceToggle}
              className="mr-3"
            >
              <DropdownToggle caret color="light">
                Province
              </DropdownToggle>
              <DropdownMenu>
                <DropdownItem>Select</DropdownItem>
              </DropdownMenu>
            </Dropdown>
            <Dropdown
              isOpen={districtOpen}
              toggle={districtToggle}
              className="mr-3"
            >
              <DropdownToggle caret color="light">
                District
              </DropdownToggle>
              <DropdownMenu>
                <DropdownItem>Select</DropdownItem>
              </DropdownMenu>
            </Dropdown>
            <Dropdown
              isOpen={partnersOpen}
              toggle={partnersToggle}
              className="mr-3"
            >
              <DropdownToggle caret color="light">
                Partners
              </DropdownToggle>
              <DropdownMenu>
                <DropdownItem>Select</DropdownItem>
              </DropdownMenu>
            </Dropdown>
            <div className="mr-3 ">
              <span className="mr-1">From </span>
              <DatePicker
                // onChange={onChangeSet()}
                value={value}
              />
            </div>
            <div className="mr-3 ">
              <span className="mr-1">To </span>
              <DatePicker
                // onChange={onChangeSet()}
                value={value}
              />
            </div> */}
          </div>
          <ToolkitProvider
            keyField="forumid"
            data={tableData}
            columns={renderTableColumn()}
            search
          >
            {(props) => (
              <div>
                <Row>
                  <Col sm="4" className="text-left">
                    <ButtonGroup className="">
                      <Button color="info" onClick={() => downloadChat()}>
                        <Trans>Export Excel</Trans>
                      </Button>
                    </ButtonGroup>
                  </Col>

                  <Col sm="4" className="surveySelector">
                    <Select
                      name="forumusers"
                      value={surveyName}
                      onChange={(e) => selectedvalue(e)}
                      options={[...surveyOptions]}
                    />
                  </Col>

                  <Col sm="4" className="text-right">
                    <SearchBar {...props.searchProps} />
                    <ExportCSVButton
                      {...props.csvProps}
                      onClick={(e) => CSVEXPORTSave({ ...props })}
                      className="ml-2"
                    >
                      <Trans>{t("Export Table Data")}</Trans>
                    </ExportCSVButton>
                    {/* <ExportCSVButton
                      {...props.csvProps}
                      onClick={(e) => CSVEXPORTSave({ ...props })}
                      className="mx-2"
                    >
                      <Trans>Export Table Data</Trans>
                    </ExportCSVButton> */}
                  </Col>
                </Row>
                <div className="py-3 text-center"></div>
                <BootstrapTable
                  {...props.baseProps}
                  bootstrap4
                  noDataIndication={t(noDataText)}
                  pagination={paginationFactory(paginationOption)}
                  striped
                  hover
                  responsive
                  defaultSorted={[
                    {
                      dataField: "issueCount",
                      order: "desc",
                    },
                  ]}
                  wrapperClasses="table-responsive"
                  keyField="forumid"
                />
              </div>
            )}
          </ToolkitProvider>
        </CardBody>
      </Card>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang, globalFilters }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    roleName: communityData.roleName ? communityData.roleName : "",
    communityData: communityData,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};

export default connect(mapStateToProps, null)(ReminderActivityTracker);
