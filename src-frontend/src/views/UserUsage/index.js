import React, { useEffect, useState } from "react";
import { Col, Row } from "react-bootstrap";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import ToolkitProvider from "react-bootstrap-table2-toolkit";
import { Search } from "react-bootstrap-table2-toolkit";
import { useTranslation } from "react-i18next";
import { Card, CardBody } from "reactstrap";
import { useSelector } from "react-redux";
import { CSVEXPORTSave } from "../../services/Utils";
import Loader from "../../components/loaders/loader";
import * as URL from "../../services/urls";
import API from "../../services";
import { columns } from "./UserUsageConfig";
import moment from "moment";
import Form from "react-bootstrap/Form";
import { final_config } from "../../services/firebase";

const { SearchBar } = Search;

const UserUsage = () => {
  const [loading, setLoading] = useState(false);
  const [userUsageData, setUserUsageData] = useState([]);
  const [t] = useTranslation();
  const [fromDate, setfromDate] = useState("");
  const [selectedYear, setSelectedYear] = useState({});
  const [allUserName, setAllUserName] = useState({});
  // const [totalUserdata, setTotalUser] = useState({})
  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  const languageId = useSelector((state) =>
    state.selectedLang.languageId ? state.selectedLang.languageId : null
  );

  useEffect(() => {
    getAllUserName();
  }, []);

  useEffect(() => {
    if (Object.keys(allUserName).length > 0) {
      if (Object.keys(selectedYear).length > 0) {
        getFilterUserUsageData();
      } else {
        getUserUsageData();
      }
    } else {
      setUserUsageData([]);
    }
  }, [selectedYear, allUserName]);

  const handleMonthlyData = (month) => {
    if (Object.keys(month).length > 0) {
      setfromDate(month);
      let splitDate = month.split("-");
      let year = splitDate[0];
      let months = "";
      let removeFirstZero = splitDate[1].slice(0, 1);
      if (removeFirstZero == "0") {
        months = splitDate[1].slice(1);
      } else {
        months = splitDate[1];
      }
      setSelectedYear({ year: year, month: months });
    } else {
      setSelectedYear({});
      setfromDate("");
    }
  };

  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };

  const renderTableColumn = () => {
    let updatedColumns = [];
    let aCols = tConvertcols(columns.slice());
    updatedColumns = aCols.map((col, index) => {
      col.style = function callback(cell, row, rowIndex, colIndex) {
        return {
          // backgroundColor: sColor,
          textAlign: "center",
        };
      };

      return col;
    });

    return updatedColumns;
  };

  const getAllUserName = () => {
    let requestBody = {
      communityId: UUID,
      languageId: languageId,
    };
    API.post(URL.getUserIdReferredData, requestBody)
      .then((response) => {
        setAllUserName(response.data.data.userIdReferredData);
      })
      .catch((error) => {
        console.log("error", error);
      });
  };

  // const getTotalUserName = () => {
  //     API.get(`${final_config.databaseURL}/${UUID}/users.json`)
  //         .then((response) => {
  //             setTotalUser(response.data)
  //         }).catch((error) => {
  //             console.log("error",error)
  //         })
  // }

  const getUserUsageData = () => {
    setLoading(true);
    API.get(
      `${final_config.databaseURL}/${UUID}/sturctured_data/user_usage/UserWiseModuleUsage.json`
    )
      .then((response) => {
        let userusagedata = response.data;
        setLoading(true);
        let totalUsers = Object.keys(userusagedata);
        let mainArr = [];
        for (let i = 0; i < totalUsers.length; i++) {
          let uId = userusagedata[totalUsers[i]];
          let years = Object.keys(uId);
          let sampleObj = {
            gettoknowyourrights: "",
            getinformation: "",
            getaccess: "",
            getconnected: "",
            getinvolved: "",
            survey: "",
          };
          let demoObjKeys = Object.keys(sampleObj); // taking keys of above object
          for (let j = 0; j < years.length; j++) {
            let monthlyData = uId[years[j]];
            let monthlyKeys = Object.keys(monthlyData);
            for (let k = 0; k < monthlyKeys.length; k++) {
              let allValues = monthlyData[monthlyKeys[k]];
              const sampleKeys = allValues !== null && Object.values(allValues);
              if (Array.isArray(sampleKeys)) {
                sampleKeys.forEach((item) => {
                  let converitemtoLower = item
                    .toLowerCase()
                    .split(" ")
                    .join("");
                  if (demoObjKeys.includes(converitemtoLower)) {
                    sampleObj[converitemtoLower] = "Yes";
                    // below else if is written for static comparison
                  } else if (converitemtoLower == "chat") {
                    sampleObj["getconnected"] = "Yes";
                  } else if (converitemtoLower == "services") {
                    sampleObj["getinvolved"] = "Yes";
                  } else if (converitemtoLower == "nearme") {
                    sampleObj["getaccess"] = "Yes";
                  } else if (converitemtoLower == "information") {
                    sampleObj["getinformation"] = "Yes";
                  }
                });
              }
              sampleObj["userId"] = totalUsers[i];
            }
          }
          mainArr = [...mainArr, sampleObj];
        }

        // let notVisitedUser = Object.keys(totalUserdata)
        // let notVisitedUserArr = []
        // notVisitedUser.forEach((item) => {
        //     let userId = totalUserdata[item]['userid']
        //     let checkUserVisited = mainArr.findIndex((ele) => ele.userId==userId);
        //     let objForNotVisitedUser = {
        //         "gettoknowyourrights":"",
        //         "getinformation":"",
        //         "getaccess":"",
        //         "getconnected":"",
        //         "getinvolved":"",
        //         "survey":"",
        //         "userName":""
        //     }
        //     if(checkUserVisited < 0){
        //         objForNotVisitedUser["userId"] = checkUserVisited
        //         notVisitedUserArr = [...notVisitedUserArr,objForNotVisitedUser]
        //     }
        // })
        // mainArr = [...mainArr,...notVisitedUserArr]

        let filterData = [];
        Object.keys(allUserName).forEach((referedId) => {
          let searchObject = mainArr.findIndex(
            (ele) => ele.userId == referedId
          );
          let negativeIndex = searchObject.toString().split("-");
          if (negativeIndex.length < 2) {
            mainArr[searchObject]["userName"] = allUserName[referedId];
          }
          let arr = mainArr.filter((item) => item.userId == referedId);
          let objForNotVisitedUser = {
            gettoknowyourrights: "",
            getinformation: "",
            getaccess: "",
            getconnected: "",
            getinvolved: "",
            survey: "",
            userName: "",
            userId: referedId,
          };
          if (arr[0]) {
            filterData = [...filterData, arr[0]];
          } else {
            filterData = [...filterData, objForNotVisitedUser];
          }
        });
        setUserUsageData(filterData);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
      });
  };

  const getFilterUserUsageData = () => {
    setLoading(true);
    API.get(
      `${final_config.databaseURL}/${UUID}/sturctured_data/user_usage/UserWiseModuleUsage.json`
    )
      .then((response) => {
        let userusagedata = response.data;
        setLoading(true);
        let totalUsers = Object.keys(userusagedata);
        let mainArr = [];
        for (let i = 0; i < totalUsers.length; i++) {
          let uId = userusagedata[totalUsers[i]];
          let years = Object.keys(uId);
          let sampleObj = {
            gettoknowyourrights: "",
            getinformation: "",
            getaccess: "",
            getconnected: "",
            getinvolved: "",
            survey: "",
          };
          if (years.includes(selectedYear.year)) {
            let demoObjKeys = Object.keys(sampleObj); // taking keys of above object
            for (let j = 0; j < years.length; j++) {
              if (years[j] == selectedYear.year) {
                let monthlyData = uId[years[j]];
                let monthlyKeys = Object.keys(monthlyData);
                for (let k = 0; k < monthlyKeys.length; k++) {
                  let allValues = monthlyData[monthlyKeys[k]];
                  const sampleKeys =
                    allValues !== null && Object.values(allValues);
                  if (monthlyKeys[k] == selectedYear.month) {
                    if (Array.isArray(sampleKeys)) {
                      sampleKeys.forEach((item) => {
                        let converitemtoLower = item
                          .toLowerCase()
                          .split(" ")
                          .join("");
                        if (demoObjKeys.includes(converitemtoLower)) {
                          sampleObj[converitemtoLower] = "Yes";
                          // below else if is written for static comparison
                        } else if (converitemtoLower == "chat") {
                          sampleObj["getconnected"] = "Yes";
                        } else if (converitemtoLower == "services") {
                          sampleObj["getinvolved"] = "Yes";
                        } else if (converitemtoLower == "nearme") {
                          sampleObj["getaccess"] = "Yes";
                        } else if (converitemtoLower == "information") {
                          sampleObj["getinformation"] = "Yes";
                        }
                      });
                    }
                  }
                  sampleObj["userId"] = totalUsers[i];
                }
              }
            }
            mainArr = [...mainArr, sampleObj];
          }
        }

        let filterData = [];
        Object.keys(allUserName).forEach((referedId) => {
          let searchObject = mainArr.findIndex(
            (ele) => ele.userId == referedId
          );
          let negativeIndex = searchObject.toString().split("-");
          if (negativeIndex.length < 2) {
            mainArr[searchObject]["userName"] = allUserName[referedId];
          }
          let arr = mainArr.filter((item) => item.userId == referedId);
          let objForNotVisitedUser = {
            gettoknowyourrights: "",
            getinformation: "",
            getaccess: "",
            getconnected: "",
            getinvolved: "",
            survey: "",
            userName: allUserName[referedId],
            userId: referedId,
          };
          if (arr[0]) {
            filterData = [...filterData, arr[0]];
          } else {
            filterData = [...filterData, objForNotVisitedUser];
          }
        });
        setUserUsageData(filterData);
        setLoading(false);
      })
      .catch((e) => {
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
        value: userUsageData && userUsageData.length,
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

  return (
    <>
      <Loader isLoading={loading} />
      <div className="mapdivholder">
        <div className="row cltableholdermain">
          <div className="col-12 linelisttabsmainholder caseStatisticsMainholder">
            <Card className="border-0 p-0px">
              <CardBody className="table_react_bootstrap responsive_table p-0px">
                <div className="d-flex facilityFilterDiv float-right"></div>
                {userUsageData && (
                  <ToolkitProvider
                    keyField="forumid"
                    data={userUsageData}
                    columns={renderTableColumn()}
                    search
                  >
                    {(props) => (
                      <div>
                        <Row>
                          <Col sm="3" className="text-right">
                            <div className="row tabactionbtnholder">
                              <div className="col-12"></div>
                            </div>
                          </Col>
                          <Col sm="9" className="text-right searchbtnfix mb-1">
                            <div className="row userUsageTable">
                              {/* <div className="col-3 resetBtn">
                                                        </div> */}
                              <div className="">
                                <SearchBar {...props.searchProps} />
                              </div>
                              <div className="">
                                <a
                                  href="#"
                                  className="dexcelbtn mx-2"
                                  {...props.csvProps}
                                  onClick={(e) =>
                                    CSVEXPORTSave({ ...props }, "User_Usage")
                                  }
                                >
                                  {t("Download Excel")}
                                </a>
                              </div>
                              <div className="">
                                <Form.Control
                                  className="dateInput"
                                  type="month"
                                  name="fromdate"
                                  placeholder="MM/DD/YYYY"
                                  max={moment(new Date()).format("YYYY-MM-DD")}
                                  value={fromDate}
                                  onChange={({ target }) => {
                                    handleMonthlyData(target.value);
                                  }}
                                />
                              </div>
                            </div>
                          </Col>
                        </Row>
                        <div className="py-0 text-center"></div>
                        <BootstrapTable
                          {...props.baseProps}
                          bootstrap4
                          // noDataIndication={t(noDataText)}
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
                )}
              </CardBody>
            </Card>
          </div>
        </div>
      </div>
    </>
  );
};

export default UserUsage;
