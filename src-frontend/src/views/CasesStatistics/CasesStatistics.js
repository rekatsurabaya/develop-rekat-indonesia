import React, { useEffect, useState } from "react";
import { Col, Row } from "react-bootstrap";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import ToolkitProvider from "react-bootstrap-table2-toolkit";
import { useTranslation } from "react-i18next";
// import * as URL from "../../../services/urls";
import * as URL from "../../services/urls";

import {
  Card,
  CardBody
} from "reactstrap";
import { getHealthWorkerCaseStatusCount } from "../../services/urls";
import { useSelector } from "react-redux";
import API from "../../services";
import { columns } from "./config";
import Loader from "../../components/loaders/loader";
import { error } from "highcharts";
import { CSVEXPORTSave } from "../../services/Utils";
import GlobalFIlter from "../../components/header/globalFIlter";
import PdfLoader from "../../components/loaders/PdfLoader";

const CasesStatistics=()=> {
  const UUID = useSelector(state => state.communityData.communityId ? state.communityData.communityId : null)
  const roleName = useSelector(state => state.communityData.roleName ? state.communityData.roleName : null)
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const globalData = useSelector((state) => state.globalFilters);

  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };
  const [caseStatisticsData, setCaseStatisticsData] = useState();
  const [aCols, setaCols] = useState(tConvertcols(columns.slice()));
  const csvFileName = "CasesStatistics";
  const [filterModal, setfilterModal] = useState(false);
  const [filterAppliedFlag, setfilterAppliedFlag] = useState(false);

  useEffect(() => {
    getHealthWorkerCaseCount();
  }, [globalData])
  

  const getHealthWorkerCaseCount = (flag) => {
    let oRequest = {
      communityId: UUID,
      globalFilters: {
        dateFilter: {
          from:globalData?.dateFilter?.from ? globalData?.dateFilter?.from + "T00:00:00" : null,
          to: globalData?.dateFilter?.toDate ? globalData?.dateFilter?.toDate + "T23:59:59" : null
        }
      },
      limitFrom: flag=="LoadAll" ? null : 1,
      limitTo: flag=="LoadAll" ? null : 100,
    }
    setLoading(true);
    let getAllWorkersCount = API.post(URL.getHealthWorkerCaseStatusCount, oRequest);
    Promise.all([getAllWorkersCount])
      .then(([getAllWorkersCount]) => {
        let data= getAllWorkersCount?.data?.data;
        setCaseStatisticsData(data);
        setLoading(false);
      }).catch(()=>{
        setLoading(false);
        console.log(error,"::error::");
      })
     
  }

  const renderTableColumn = () => {
    let updatedColumns = [];
    updatedColumns = aCols.map((col, index) => {
      col.style = function callback(cell, row, rowIndex, colIndex) {
        return {
          // backgroundColor: sColor,
          width: "10%",
        };
      };

      return col;
    });

    return updatedColumns;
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
        text: "50",
        value: 50,
      },
      {
        text: "100",
        value: 100,
      },
      {
        text: "All",
        value: caseStatisticsData && caseStatisticsData.length,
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

  const toggleModal = () => {
    setfilterModal((prev) => !prev);
  };

  const filterApplied = (flag) => {
    setfilterAppliedFlag(flag);
  };

  return (
    <>
      <PdfLoader isLoading={loading} />
      <div className="mapdivholder">
        <div className="row cltableholdermain">
            <div className="col-12 linelisttabsmainholder caseStatisticsMainholder">
                <Card className="border-0 p-0px">
                    <CardBody className="table_react_bootstrap responsive_table p-0px">
                        <div className="d-flex facilityFilterDiv float-right">
                        </div>
                        {caseStatisticsData && <ToolkitProvider
                            keyField="forumid"
                            data={caseStatisticsData}
                            columns={renderTableColumn()}
                            search
                        >
                            {(props) => (
                                <div>
                                    <Row>
                                        <Col sm="6" className="text-left">
                                            <div className="row tabactionbtnholder">
                                                <div className="col-12">
                                                    <p className="mb-0">
                                                        {/* <a
                                                            href="#"
                                                            className="dexcelbtn"
                                                            // onClick={() => downloadChat()}
                                                        >
                                                            {t("Download Excel")}{" "}
                                                            <i className="fas fa-file-download"></i>
                                                        </a> */}
                                                        <a
                                                            href="#"
                                                            className="dexcelbtn listfilterbtn"
                                                            onClick={() => {
                                                                // setLoading(true);
                                                                getHealthWorkerCaseCount("LoadAll")        
                                                            }}
                                                        >
                                                            {t("Load All Data")}{" "}
                                                            <i
                                                                className="fa fa-table"
                                                                aria-hidden="true"
                                                            ></i>
                                                        </a>
                                                        <a
                                                            href="#"
                                                            className={filterAppliedFlag ? "filterapplied ml-1 filterBtn dexcelbtn" : "ml-1 filterBtn dexcelbtn"}
                                                            onClick={(e) => toggleModal()}
                                                        >
                                                            {t("Advanced Filters")}{" "}
                                                            <i className="fas fa-filter"></i>
                                                        </a>
                                                    </p>
                                                </div>
                                            </div>
                                        </Col>
                                        <Col
                                            sm="6"
                                            className="text-right searchbtnfix"
                                        >
                                            <div className="row">
                                                <div className="col-3 resetBtn">
                                                </div>
                                                <div className="col-9">
                                                    {/* <SearchBar {...props.searchProps} /> */}
                                                    <a
                                                        href="#"
                                                        className="dexcelbtn mx-2"
                                                        {...props.csvProps}
                                                        onClick={(e) =>
                                                            CSVEXPORTSave({ ...props },csvFileName)
                                                        }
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
                                        // noDataIndication={t(noDataText)}
                                        pagination={paginationFactory(
                                            paginationOption
                                        )}
                                        striped
                                        hover
                                        responsive
                                        defaultSorted={defaultSorted}
                                        wrapperClasses="table-responsive"
                                        keyField="forumid"
                                    />
                                </div>
                            )}
                        </ToolkitProvider>}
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
  )
}

export default CasesStatistics