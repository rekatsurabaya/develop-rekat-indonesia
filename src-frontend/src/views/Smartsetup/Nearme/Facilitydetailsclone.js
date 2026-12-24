import React, { useState, useEffect } from "react";
import Badge from "react-bootstrap/Badge";
import { Card, CardBody } from "reactstrap";
import { InfoWindow } from "react-google-maps";
import { connect } from "react-redux";
import moment from "moment";
import ToolkitProvider, { Search } from "react-bootstrap-table2-toolkit";
import { useTranslation } from "react-i18next";
import {
  filterData,
  filterServiceDataMap,
  computeLocationFilters,
} from "../../../helper";

const { SearchBar } = Search;

const Facilitydetails = ({
  data,
  globalFilters,
  serviceOptions,
  UUID,
  languageId,
  roleId,
  allLangFilter,
  aServiceOptions,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [Facilitydetails, setFacilitydetails] = useState(null);
  const [caseModal, setCaseModal] = useState(false);
  const [caseUpdateReason, setCaseUpdateReason] = useState("");
  const [caseStatusId, setCaseStatusId] = useState(undefined);
  const [tableData, settableData] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading");
  const columns = [
    {
      dataField: "id",
      text: "Id",
      sort: true,
    },
    {
      dataField: "serviceName",
      text: "Service Name",
      sort: true,
    },
    {
      dataField: "count",
      text: "Count",
      sort: true,
    },
  ];

  console.log(
    "props",
    data,
    globalFilters,
    serviceOptions,
    UUID,
    languageId,
    roleId,
    allLangFilter,
    aServiceOptions
  );
  useEffect(() => {
    let oRequest = {
      id: data.id,
      roleId: roleId,
      isDefaultFilters: true,
    };
    if (globalFilters || serviceOptions.length > 0) {
      let {
          dateFilter,
          registrationInfoFilter,
          serviceFilters,
          nearmeFilters,
          locationFilters,
        } = globalFilters ? globalFilters : {},
        oTempFilters = {},
        sToDate = moment(dateFilter ? dateFilter.toDate : "", "YYYY-MM-DD")
          // .add(1, "days")
          .format("YYYY-MM-DD");

      let masterdataofselectedlang = allLangFilter.find(
        (ol, i) => ol?.languageId == languageId
      );

      let otherLanguages = allLangFilter.filter(
        (ol, i) => ol?.languageId !== languageId
      );

      if (serviceOptions.length > 0) {
        serviceFilters = serviceOptions;
      }
      if (dateFilter) {
        oTempFilters.dateFilter = {
          from: dateFilter.from + "T00:00:00",
          to: sToDate + "T23:59:59",
        };
      }
      if (registrationInfoFilter) {
        oTempFilters.registrationInfoFilter = filterData(
          registrationInfoFilter
        );
      }

      if (serviceFilters) {
        let service1 = [...serviceFilters];
        console.log(
          "programoverviewmapfilter>>>serv11",
          service1,
          languageId,
          masterdataofselectedlang,
          allLangFilter
        );

        // oTempFilters.serviceFilters
        let formattedservicearr = filterServiceDataMap(serviceFilters);

        let selectedServiceArr = [...formattedservicearr];

        console.log(
          "programoverviewmapfilter>>>serv22",
          selectedServiceArr,
          allLangFilter,
          aServiceOptions
        );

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
                            serviceotherlang.push({
                              ...serv,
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

        console.log("serviceotherlang>>>11", serviceotherlang);
        let alllangcombinearr = [...selectedServiceArr, ...serviceotherlang];
        console.log("serviceotherlang>>>22", alllangcombinearr);

        let formattedArr = alllangcombinearr.map((o) => {
          return {
            option: o.option,
            questionId: o.leveloneQuestionId,
            serviceId: o.levelzeroServiceid,
          };
        });

        console.log("serviceotherlang>>>33", formattedArr);
        oTempFilters.serviceFilters = formattedArr;
        // this.setState({
        //   loading: false,
        // });
        // return
      }

      // if (serviceFilters) {
      //   oTempFilters.serviceFilters = filterServiceData(serviceFilters);
      // }

      if (nearmeFilters && nearmeFilters.length) {
        oTempFilters.nearmeFilters = nearmeFilters.map((e) => e[0]);
      }
      if (locationFilters && locationFilters.length) {
        oTempFilters.locationFilters = computeLocationFilters(locationFilters);
      }
      oRequest.globalFilters = oTempFilters;
    }

    // let oServiceRequest = {
    //   communityId: UUID,
    //   languageId: languageId,
    // };

    // console.log('getCountOfServiceByNearmeIdWithGlobalFilters>>', oRequest, JSON.stringify(oRequest))

    // let counts = API.post(
    //   URL.getCountOfServiceByNearmeIdWithGlobalFilters,
    //   oRequest
    // );
    // let services = API.post(URL.getServiceByCommunityId, oServiceRequest);

    // Promise.all([counts, services])
    //   .then(([data, service]) => {

    //     let getAllIds = [];
    //     if(service?.data?.data) {
    //       service.data.data.map((val) => {
    //         getAllIds.push(val.id)
    //       })
    //     }

    //     if(data?.data?.data?.countOfCaseServiceList &&
    //       data?.data?.data?.countOfCaseServiceList.length == 0
    //       ) {
    //         swal({
    //           title: "",
    //           text: "No case register for selected service" ,
    //           icon: "error",
    //           button: "OK"
    //         })
    //         return
    //     }

    //     let aData = data?.data?.data?.countOfCaseServiceList
    //         ? data?.data?.data?.countOfCaseServiceList
    //         : [],
    //       aTable = [];
    //     aData.forEach((e) => {
    //       let langService =
    //         service && service.data && service.data?.data?.length > 0
    //           ? service.data?.data?.filter((x) => x.id == e.id)
    //           : [];
    //           if(getAllIds.includes(e.id)) {
    //             aTable.push({
    //               id: e.id,
    //               serviceName:
    //                 langService && langService.length > 0
    //                   ? langService[0].name
    //                   : e.serviceName,
    //               count: e.userCount,
    //             });
    //           }
    //     });
    //     settableData(aTable);
    //     setnoDataText(t("No data found"));
    //     setLoading(false);
    //   })
    //   .catch((error) => {
    //     setLoading(false);
    //   });
    let aTable = [];
    Object.keys(data.indicatorWiseUser).forEach((i) => {
      var ind = i.split("_");
      aTable.push({
        id: ind[0],
        serviceName: ind[1],
        count: data.indicatorWiseUser[i].length,
      });
    });
    settableData(aTable);
    setnoDataText(t("No data found"));
    setLoading(false);
    setFacilitydetails(data);
  }, [data]);

  useEffect(() => {
    if (caseStatusId) {
      setCaseModal(true);
    }
  }, [caseStatusId]);

  const handleCaseModal = () => {
    setCaseUpdateReason("");
    setCaseStatusId(undefined);
    setCaseModal(false);
  };

  const handleCaseReason = ({ target }) => {
    let { value } = target;
    setCaseUpdateReason(value);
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

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = columns.map((col, index) => {
      return col;
    });
    return updatedColumns;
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

  return (
    <>
      {tableData.length != 0 && (
        <InfoWindow>
          <Card className="border-0">
            <CardBody className="table_react_bootstrap responsive_table">
              <ToolkitProvider
                keyField="forumid"
                data={tableData}
                columns={renderTableColumn()}
                search
              >
                {(props) => (
                  <div>
                    {/* <Row>
                  <Col sm="12" className="text-right">
                    <SearchBar {...props.searchProps} />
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
                  defaultSorted={defaultSorted}
                  wrapperClasses="table-responsive"
                  keyField="forumid"
                /> */}

                    <div className="facilityDetailsPopup">
                      <div className="facilityDetailsPopupDiv">
                        <h5>
                          {Facilitydetails
                            ? Facilitydetails["facilityName"]
                            : ""}
                        </h5>
                        {Facilitydetails && Facilitydetails["address"] ? (
                          <div
                            style={{
                              color: "#000000",
                              textAlign: "left",
                              marginTop: "4px",
                            }}
                          >
                            <b>Address: {Facilitydetails["address"]}</b>
                          </div>
                        ) : (
                          ""
                        )}
                        {Facilitydetails && Facilitydetails["phone"] ? (
                          <div
                            style={{
                              color: "#000000",
                              textAlign: "left",
                              marginTop: "3px",
                            }}
                          >
                            <b>
                              Contact: <span>{Facilitydetails["phone"]}</span>
                            </b>
                          </div>
                        ) : (
                          ""
                        )}
                        {/* <hr/> */}
                        <div className="facilityDetailsInsideDiv mt-3">
                          {tableData.length != 0 &&
                            tableData.map((attachment, key) => (
                              <p>
                                <Badge bg="secondary">
                                  {attachment.count}{" "}
                                </Badge>{" "}
                                {attachment.serviceName}
                              </p>
                            ))}
                        </div>
                      </div>
                    </div>
                  </div>
                )}
              </ToolkitProvider>
            </CardBody>
          </Card>
        </InfoWindow>
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, globalFilters, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
    globalFilters: globalFilters,
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};
export default connect(mapStateToProps, null)(Facilitydetails);
