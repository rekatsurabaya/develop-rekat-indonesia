import React, { useState, useEffect } from "react";
import {
  Card,
  CardBody,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  InputGroup,
  InputGroupAddon,
  Input,
  Button,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Row,
  Col,
  Container,
} from "reactstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import moment from "moment";
import { convertToLocale } from "../../helper";
import { Trans, useTranslation } from "react-i18next";
import { connect } from "react-redux";
import { columns } from "./config";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import { showAlert } from "../../components/core/errorhandling";
import { saveAs } from "file-saver";
import { isString } from "lodash";
const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;

const Linelist = ({ UUID, languageId }) => {
  const [t] = useTranslation();
  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };
  const [aCols, setaCols] = useState(tConvertcols(columns.slice()));
  const [tableData, settableData] = useState([]);
  const [applicantData, setapplicantData] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading");
  const [loading, setLoading] = useState(true);
  /* Filters */
  const [stateDropdown, setStateDropdown] = useState(false);
  const [distDropdown, setDistDropdown] = useState(false);
  const [stateVal, setstateVal] = useState("");
  const [distVal, setDistVal] = useState("");
  const [fromdate, setFromdate] = useState("");
  const [todate, setTodate] = useState("");
  const [filterdata, setfilterdata] = useState(null);
  const [provices, setprovices] = useState(null);
  const [stateList, setStateList] = useState([]);
  const [distList, setDistList] = useState([]);
  const [facilityList, setfacilityList] = useState([]);
  const [facilityDD, setfacilityDD] = useState(false);
  const [facilityVal, setfacilityVal] = useState("");
  const [reloadPage, setReloadPage] = useState(false);
  const [openModal, setopenModal] = useState(false);
  const [userProfileData, setuserProfileData] = useState({});
  /*  */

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
    saveAs(blob, `LineList_(${date}).csv`);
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

  useEffect(() => {
    let oLineListRequest = {
        communityId: UUID,
        roleType: ["Applicant", "GuestUser"],
        isactive: true,
        languageId: languageId,
        limitToApply: true,
        limitFrom: 0,
        limitTo: 100,
        isDashboard: true,
      },
      oFilterRequest = {
        communityId: UUID,
        roleType: ["Applicant", "GuestUser"],
        isactive: true,
      },
      oFacilityReq = {
        communityId: UUID,
        languageId: 1,
      },
      oConfigFilter = {
        communityId: UUID,
        componentId: 14,
        languageId: 1,
      },
      oStaticRequest = {
        communityId: UUID,
        languageId: 1,
        contentId: 73,
      };

    /*  */
    let linelist = API.post(URL.lineListUrl, oLineListRequest),
      configurationList = API.post(URL.getConfiguredPageDetails, oConfigFilter),
      lineistfilter = API.post(URL.linelistprovinceUrl, oFilterRequest),
      facilties = API.post(URL.getFacilityList, oFacilityReq),
      oStaticContent = API.post(URL.getStaticContent, oStaticRequest);
    /*  */

    Promise.all([
      linelist,
      lineistfilter,
      facilties,
      configurationList,
      oStaticContent,
    ])
      .then(([val1, val2, val3, configuration, oStat]) => {
        let data1 = val1.data,
          data2 = val2.data,
          aData = data1.data ? data1.data : [],
          aFilter = data2.data,
          oFacilityData = val3.data,
          aFacilities = oFacilityData.data
            ? oFacilityData.data.facilityNames
            : [];

        /*  */
        let { filterCriteria } = configuration.data.data
            ? configuration.data.data
            : {},
          { headerParameters } = configuration.data.data
            ? configuration.data.data
            : [],
          { questionList } = filterCriteria ? filterCriteria : {},
          { contentList } = oStat.data.data ? oStat.data.data : {},
          questionListReg =
            contentList && contentList[0] ? contentList[0].questionList : [],
          oFacility = questionListReg.filter(
            ({ name }) => name === "facility"
          )[0],
          { locationCriteria } = filterCriteria ? filterCriteria : {},
          aColumns = aCols.slice();

        (headerParameters || []).forEach(({ label, key }) => {
          const found = aColumns.some((el) => el.dataField === (key || label));
          if (!found) {
            aColumns.push({
              dataField: key || label,
              text: t(label),
              sort: true,
            });
          }
        });
        setaCols(aColumns);
        if (oFacility) {
          let { questionId } = oFacility;
          if (questionList && questionList.indexOf(questionId) > -1) {
            setfacilityList(aFacilities);
          }
        }
        if (locationCriteria) {
          setfilterdata(aFilter[0].provinceDistictObject);
        }
        setapplicantData(aData);

        setLoading(false);
        setnoDataText("No Data Available");
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  }, [UUID, reloadPage]);

  useEffect(() => {
    if (Array.isArray(filterdata)) {
      console.log(filterdata);
      let oProvices = {};
      filterdata.forEach((e) => {
        oProvices = { ...oProvices, ...e };
      });
      setprovices(oProvices);
      setStateList(Object.keys(oProvices));
    }
  }, [filterdata]);

  useEffect(() => {
    if (stateVal) {
      setDistVal("");
      setDistList(provices[stateVal]);
    }
  }, [stateVal]);

  useEffect(() => {
    let aTableData = applicantData.map((applicant) => {
      let {
          userName,
          userId,
          roleType,
          profile,
          locationDetails,
          onboardingDate,
          registrationInfoList,
        } = applicant,
        oRegistration = {};
      if (
        registrationInfoList &&
        Array.isArray(registrationInfoList.questionAnswerList)
      ) {
        let aReg = registrationInfoList.questionAnswerList;
        aReg.forEach(({ name, responseList, questionId }) => {
          oRegistration[name] = responseList.map((e) => e).join(",");
          oRegistration[questionId] = responseList.map((e) => e).join(",");
        });
      }

      return {
        userProfile: profile,
        applicantid: userId,
        applicantname: userName ? userName : "",
        roleType: roleType ? roleType : "",
        createdAt: convertToLocale(onboardingDate).format("DD-MM-YYYY"),
        age: profile ? profile.age || "" : "",
        gender: profile ? profile.gender || "" : "",
        country: locationDetails ? locationDetails.country || "" : "",
        ...oRegistration,
      };
    });
    // let aFinalData = [...aTableData];

    let aFinalData = filterUndefined(aTableData, aCols);
    settableData(aFinalData);
  }, [applicantData]);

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
    sizePerPage: 5, // which size per page you want to locate as default
    pageStartIndex: 1, // where to start counting the pages
    paginationSize: 3, // the pagination bar size.
    prePageText: t("Prev"), // Previous page button text
    nextPageText: t("Next"), // Next page button text
    firstPageText: t("First"), // First page button text
    lastPageText: t("Last"), // Last page button text
    showTotal: true,
    sizePerPageOptionRenderer,
  };

  const onFilter = () => {
    setapplicantData([]);
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      roleType: ["Applicant", "GuestUser"],
      isactive: true,
      isDashboard: true,
    };
    if (stateVal) {
      oRequest["province"] = stateVal;
    }
    if (distVal) {
      oRequest["district"] = distVal;
    }
    if (facilityVal) {
      oRequest["facility"] = facilityVal;
    }
    if (fromdate && todate) {
      oRequest["from"] = fromdate;
      oRequest["to"] = todate;
    }

    API.post(URL.lineListUrl, oRequest)
      .then(({ data }) => {
        let aData = data.data ? data.data : [];
        setLoading(false);
        setapplicantData(aData);
        setnoDataText("No Data Available");
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };
  const onClear = () => {
    setstateVal("");
    setDistVal("");
    setFromdate("");
    setTodate("");
    setfacilityVal("");
    setLoading(true);
    setReloadPage((prev) => !prev);
  };

  /* const getRegistrationDetails = (p_data) =>{
        try{
            return <>
                {
                    p_data.map(({name,response,optionMap})=>{
                        return (
                            <div>
                                <span>{`${name} : ${response.map(e =>optionMap[e]).join(',')}`}</span>
                            </div>
                        )
                    })
                }
            </>
        }catch(err) {
            console.log(err);
        }
    }

    const expandRow = {
        renderer: row => {
            let {registration} = row;
            if(registration){
                let {registrationInfo} = registration;
                
                return (
                    <div>
                        {getRegistrationDetails(registrationInfo)}
                    </div>
                )
            }
            return (
                <Trans>Registration data not available.</Trans>
            )
        }
    }; */

  const viewProfileData = (rowContent, row) => {
    setuserProfileData(row);
    handleToggleModal();
  };

  const updatedCol = (columns) => {
    // let tempcol = columns
    // let tempcol = [
    //   ...columns,
    //   {
    //     dataField: 'view',
    //     text: 'View Profile',
    //     sort: false,
    //     formatter: (rowContent, row) => {
    //       return (
    //         <Button onClick={() => viewProfileData(rowContent, row)}>view</Button>
    //       )
    //     }
    //   }
    // ]

    // let tempcol = columns.map(col => {
    //   if (col.dataField == 'view') {
    //     return {
    //       ...col,
    //       formatter: (rowContent, row) => {
    //         return (
    //           <Button onClick={() => viewProfileData(rowContent, row)}>view</Button>
    //         )
    //       }

    //     }
    //   }
    //   return col
    // })
    // console.log('tempcol>>', tempcol)

    return columns;
  };

  const handleToggleModal = () => {
    setopenModal(!openModal);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="container-fluid my-4">
        <div className="row">
          <div className="col-12">
            <Card>
              <CardBody>
                <div className="row">
                  {Array.isArray(filterdata) && (
                    <>
                      {stateList.length > 0 && (
                        <div className="col-2">
                          <Dropdown
                            isOpen={stateDropdown}
                            toggle={() => {
                              setStateDropdown((prev) => !prev);
                            }}
                            name="state"
                          >
                            <DropdownToggle caret outline color="light">
                              {stateVal ? (
                                stateVal
                              ) : (
                                <Trans>Select Province</Trans>
                              )}
                            </DropdownToggle>
                            <DropdownMenu>
                              {stateList.map((ele, ind) => (
                                <DropdownItem
                                  key={ind}
                                  onClick={(e) => setstateVal(ele)}
                                >
                                  {ele}
                                </DropdownItem>
                              ))}
                            </DropdownMenu>
                          </Dropdown>
                        </div>
                      )}
                      {distList.length > 0 && (
                        <div className="col-2">
                          <Dropdown
                            isOpen={distDropdown}
                            toggle={() => {
                              setDistDropdown((prev) => !prev);
                            }}
                            name="dist"
                            disabled={stateVal === ""}
                          >
                            <DropdownToggle
                              caret
                              outline
                              color="light"
                              disabled={stateVal === ""}
                            >
                              {distVal ? (
                                distVal
                              ) : (
                                <Trans>Select District</Trans>
                              )}
                            </DropdownToggle>
                            <DropdownMenu>
                              {distList.map((ele, ind) => (
                                <DropdownItem
                                  key={ind}
                                  onClick={(e) => setDistVal(ele)}
                                >
                                  {ele}
                                </DropdownItem>
                              ))}
                            </DropdownMenu>
                          </Dropdown>
                        </div>
                      )}
                    </>
                  )}
                  {facilityList.length > 0 && (
                    <div className="col-2">
                      <Dropdown
                        isOpen={facilityDD}
                        toggle={() => {
                          setfacilityDD((prev) => !prev);
                        }}
                        name="facility"
                      >
                        <DropdownToggle caret outline color="light">
                          {facilityVal ? (
                            facilityVal
                          ) : (
                            <Trans>Select Facility</Trans>
                          )}
                        </DropdownToggle>
                        <DropdownMenu>
                          {facilityList.map((ele, ind) => (
                            <DropdownItem
                              key={ind}
                              onClick={(e) => setfacilityVal(ele)}
                            >
                              {ele}
                            </DropdownItem>
                          ))}
                        </DropdownMenu>
                      </Dropdown>
                    </div>
                  )}
                  <div className="col-3">
                    <InputGroup>
                      <InputGroupAddon addonType="prepend">
                        <Button>
                          <Trans>From</Trans>
                        </Button>
                      </InputGroupAddon>
                      <Input
                        type="date"
                        name="fromdate"
                        value={fromdate}
                        onChange={({ target }) => setFromdate(target.value)}
                      />
                    </InputGroup>
                  </div>
                  <div className="col-3">
                    <InputGroup>
                      <InputGroupAddon addonType="prepend">
                        <Button>
                          <Trans>To</Trans>
                        </Button>
                      </InputGroupAddon>
                      <Input
                        type="date"
                        name="todate"
                        value={todate}
                        onChange={({ target }) => setTodate(target.value)}
                      />
                    </InputGroup>
                  </div>
                </div>
                <div className="row mt-2">
                  <div className="col-1">
                    <Button color="primary" onClick={onFilter}>
                      <Trans>Filter</Trans>
                    </Button>
                  </div>
                  <div className="col-1">
                    <Button color="danger" onClick={onClear}>
                      <Trans>Clear</Trans>
                    </Button>
                  </div>
                </div>
              </CardBody>
            </Card>
          </div>
          <div className="col-12">
            <Card>
              <CardBody className="table_react_bootstrap responsive_table">
                <ToolkitProvider
                  keyField="id"
                  data={tableData}
                  columns={updatedCol(aCols)}
                  exportCSV={{
                    fileName: `LineList_(${date}).csv`,
                    onlyExportFiltered: true,
                    exportAll: false,
                  }}
                  search
                >
                  {(props) => (
                    <div>
                      <ExportCSVButton
                        {...props.csvProps}
                        onClick={(e) => CSVEXPORTSave({ ...props })}
                      >
                        <Trans>Export CSV!!</Trans>
                      </ExportCSVButton>
                      <SearchBar {...props.searchProps} />
                      <div className="py-3 text-right">
                        <Button color="primary" onClick={onFilter}>
                          <Trans> {t("Load All Data")}</Trans>
                        </Button>
                        {/* <div className="alert alert-primary text-left" role="alert">
                                                            <Trans>* Click on each row to view more registration details.</Trans>
                                                        </div> */}
                      </div>
                      <BootstrapTable
                        {...props.baseProps}
                        bootstrap4
                        noDataIndication={<Trans>{noDataText}</Trans>}
                        pagination={paginationFactory(paginationOption)}
                        striped
                        hover
                        responsive
                        defaultSorted={defaultSorted}
                        wrapperClasses="table-responsive"
                        // expandRow={ expandRow }
                        keyField="applicantid"
                      />
                    </div>
                  )}
                </ToolkitProvider>
              </CardBody>
            </Card>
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
            {Object.entries(userProfileData).map(([key, value]) => {
              // Pretty straightforward - use key for the key and value for the value.
              // Just to clarify: unlike object destructuring, the parameter names don't matter here.
              // return <><p>{key}:</p><p>{value}</p></>
              if (value != null) {
                if (typeof value == "string" && value.trim().length > 0) {
                  return (
                    <Row className="my-3">
                      <Col>{key}</Col>:<Col>{value}</Col>
                    </Row>
                  );
                }
                if (typeof value == "number") {
                  return (
                    <Row className="my-3">
                      <Col>{key}</Col>:<Col>{value}</Col>
                    </Row>
                  );
                }
              }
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
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(Linelist);
