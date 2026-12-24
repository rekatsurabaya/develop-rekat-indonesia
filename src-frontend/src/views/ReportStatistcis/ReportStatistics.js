import React, { useEffect, useState } from "react";
import { Col, Row } from "react-bootstrap";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import ToolkitProvider from "react-bootstrap-table2-toolkit";
import { CSVExport, Search } from "react-bootstrap-table2-toolkit";
import { useTranslation } from "react-i18next";
import { Card, CardBody } from "reactstrap";
import { useSelector } from "react-redux";
import { CSVEXPORTSave } from "../../services/Utils";
import GlobalFIlter from "../../components/header/globalFIlter";
import { ReportStatisticUtils } from "./ReportStatisticsUtils";
import Loader from "../../components/loaders/loader";

const { SearchBar } = Search;

const ReportStatistics = () => {
  const [reportStatisticsData, setReportStatisticsData] = useState([]);
  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const globalData = useSelector((state) => state.globalFilters);
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);
  const [filterModal, setfilterModal] = useState(false);

  const csvFileName = "ReportStatistics";

  useEffect(() => {
    setLoading(true);
    ReportStatisticUtils.getReportStatisticData(
      UUID,
      globalData,
      setReportStatisticsData,
      setLoading
    );
  }, [globalData]);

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
        text: "50",
        value: 50,
      },
      {
        text: "100",
        value: 100,
      },
      {
        text: "All",
        value: reportStatisticsData && reportStatisticsData.length,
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

  return (
    <>
      <Loader isLoading={loading} />
      <div className="mapdivholder">
        <div className="row cltableholdermain">
          <div className="col-12 linelisttabsmainholder caseStatisticsMainholder">
            <Card className="border-0 p-0px">
              <CardBody className="table_react_bootstrap responsive_table p-0px">
                <div className="d-flex facilityFilterDiv float-right"></div>
                {reportStatisticsData && (
                  <ToolkitProvider
                    keyField="forumid"
                    data={reportStatisticsData}
                    columns={ReportStatisticUtils.renderTableColumn(t)}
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
                            <div className="row">
                              {/* <div className="col-3 resetBtn">
                                                        </div> */}
                              <div className="col-12 table-toolkit-justify-right">
                                <SearchBar {...props.searchProps} />
                                {/* <a
                                                                href="#"
                                                                className="dexcelbtn mx-2"
                                                                {...props.csvProps}
                                                                onClick={(e) =>
                                                                    CSVEXPORTSave({ ...props }, csvFileName)
                                                                }
                                                            >
                                                                {t("Export Table Data")}
                                                            </a> */}
                                <p className="mb-0">
                                  <a
                                    href="#"
                                    className="dexcelbtn listfilterbtn"
                                    onClick={() =>
                                      ReportStatisticUtils.getReportStatisticData(
                                        UUID,
                                        global,
                                        setReportStatisticsData,
                                        setLoading,
                                        "LoadAll"
                                      )
                                    }
                                  >
                                    {t("Load All Data")}{" "}
                                    <i
                                      className="fa fa-table"
                                      aria-hidden="true"
                                    ></i>
                                  </a>
                                  <a
                                    href="#"
                                    className={
                                      filterAppliedFlag
                                        ? "filterapplied ml-1 filterBtn dexcelbtn"
                                        : "ml-1 filterBtn dexcelbtn"
                                    }
                                    onClick={(e) => toggleModal()}
                                  >
                                    {t("Advanced Filters")}{" "}
                                    <i className="fas fa-filter"></i>
                                  </a>
                                </p>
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
      <GlobalFIlter
        setDateFilter={true}
        filterApplied={filterApplied}
        isOpen={filterModal}
        toggleModal={toggleModal}
      />
    </>
  );
};

export default ReportStatistics;
