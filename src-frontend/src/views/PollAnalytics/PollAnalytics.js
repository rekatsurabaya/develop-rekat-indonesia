import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import moment from "moment";
import * as URL from "../../services/urls";
import API from "../../services";
import { useTranslation } from "react-i18next";
import { columns } from "./PollAnalyticsConfig";
import Loader from "../../components/loaders/loader";
import { Card, Col, Row } from "react-bootstrap";
import {
  Button,
  CardBody,
  Container,
  Modal,
  ModalBody,
  ModalFooter,
  ModalHeader,
} from "reactstrap";
import ToolkitProvider from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import PollAnalyticDetails from "./PollAnalyticDetails";
import { COLORS_ARR } from "../Charts/Survey/ChartTab/constants";
import { columnConfig } from "../../components/highcharts/chartconfig";
import { logError } from "../../helper/auth";

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

const PollAnalytics = ({ UUID }) => {
  const [loading, setLoading] = useState(false);
  const [dataNotAvaliable, setDataNotAvaliable] = useState("");
  const [getAllPollAnalyticsData, setGetAllPollAnalyticsData] = useState([]);
  const [options, setOptions] = useState({});
  const [openMapModal, setopenMapModal] = useState(false);
  const [t] = useTranslation();

  useEffect(() => {
    const oRequest = {
      communityId: UUID,
    };
    setLoading(true);
    setDataNotAvaliable("Loading...");
    API.post(URL.getAnalytics, oRequest)
      .then((res) => {
        if (!res.data.data.length > 0) {
          setDataNotAvaliable("No Data available");
        }
        setGetAllPollAnalyticsData(res.data.data);
        setLoading(false);
      })
      .catch((error) => {
        const errorObj = {
          component: "PollAnalytics",
          method: "getAnalytics",
          error,
        };
        logError(errorObj);
        setLoading(false);
        setDataNotAvaliable("No Data available");
      });
  }, []);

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
        value: getAllPollAnalyticsData && getAllPollAnalyticsData.length,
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

  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };

  const viewPollDetails = (row) => {
    const allOptions = computeTabChart(row);
    setOptions(allOptions);
    handleToggleModal();
  };

  const handleToggleModal = () => {
    setopenMapModal(!openMapModal);
  };

  const renderTableColumn = () => {
    let updatedColumns = [];
    let aCols = tConvertcols(columns.slice());
    updatedColumns = aCols.map((col, index) => {
      col.style = function callback(cell, row, rowIndex, colIndex) {
        return {
          textAlign: "center",
        };
      };
      if (col.dataField == "createdDate") {
        col.formatter = (rowContent, row) => {
          return (
            <span className="d-flex justify-content-around">
              {row.createdDate
                ? moment(row?.createdDate).format("DD-MMM-YYYY")
                : ""}
            </span>
          );
        };
      }
      if (col.dataField == "status") {
        col.formatter = (rowContent, row) => {
          return (
            <span className="d-flex justify-content-around">
              {row.isActive ? "Active" : "InActive"}
            </span>
          );
        };
      }
      if (col.dataField == "results") {
        col.formatter = (rowContent, row) => {
          return (
            <span
              className="pollViewColumn"
              onClick={() => viewPollDetails(row)}
            >
              View Deatils
            </span>
          );
        };
      }
      if (col.dataField == "downloadExcel") {
        col.formatter = (rowContent, row) => {
          return (
            <span
              className="pollDowloadColumn"
              onClick={() => downloadPollAnalyticsExcel(row)}
            >
              Download
            </span>
          );
        };
      }

      return col;
    });

    return updatedColumns;
  };

  const downloadPollAnalyticsExcel = (row) => {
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

    let oRequest = {
      communityId: UUID,
      pollId: row.id,
    };
    setLoading(true);
    API.post(URL.generateExcelForPoll, oRequest)
      .then((res) => {
        let reportlinelistExcelContent = res.data.data.fileData;
        const fileBlob = new Blob(
          [base64ToUint8Array(reportlinelistExcelContent)],
          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "PollAnalytics_" + new Date().toLocaleString() + ".xlsx";
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "Downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();

        setLoading(false);
      })
      .catch((error) => {
        const errorObj = {
          component: "PollAnalytics",
          method: "downloadPollAnalyticsExcel",
          error,
        };
        setLoading(false);
        logError(errorObj);
      });
  };

  const optionsManipulation = (p_options) => {
    p_options.tooltip = {
      formatter: function () {
        return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
      },
      shared: true,
    };
    return p_options;
  };

  const computeTabChart = (p_question) => {
    let { responseCounter, pollName, options } = p_question,
      nTotal = 0,
      aLables = [],
      oColumns = [];

    const actualOptionsName = Object.keys(responseCounter).reduce(
      (acc, count, index) => {
        const key = options[index + 1];
        acc[key] = responseCounter[count];
        return acc;
      },
      {}
    );

    for (let a in actualOptionsName) {
      nTotal += actualOptionsName[a] ? parseInt(actualOptionsName[a]) : 0;
      aLables.push(a);
    }
    let colorCnt = 0;
    for (let i in actualOptionsName) {
      let nCount = actualOptionsName[i] ? parseInt(actualOptionsName[i]) : 0,
        nPer = nTotal ? ((nCount / nTotal) * 100).toFixed(0) : 0;
      oColumns = [
        ...oColumns,
        {
          name: i,
          count: nCount,
          y: nPer * 1,
          percent: nPer,
          color: COLORS_ARR[colorCnt],
        },
      ];
      colorCnt++;
    }

    let sqName = pollName || "",
      oQuestionName = sqName.substring(0, sqName.lastIndexOf("\n1")).trim();
    let oChartConf = columnConfig(
      "column",
      [{ name: t("Poll"), data: oColumns }],
      aLables,
      oQuestionName === "" ? pollName : t(oQuestionName)
    );
    // return oChartConf;
    let finalOptions = optionsManipulation(oChartConf);
    return finalOptions;
  };
  return (
    <>
      <Loader isLoading={loading} />
      <div className="mapdivholder poll-analytics">
        <div className="row cltableholdermain">
          <div className="col-12 linelisttabsmainholder caseStatisticsMainholder">
            <Card className="border-0 p-0px">
              <CardBody className="table_react_bootstrap responsive_table p-0px">
                <div className="d-flex facilityFilterDiv float-right"></div>
                {getAllPollAnalyticsData && (
                  <ToolkitProvider
                    keyField="pollAnalytics"
                    data={getAllPollAnalyticsData}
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
                        </Row>
                        <div className="py-0 text-center"></div>
                        <BootstrapTable
                          {...props.baseProps}
                          bootstrap4
                          noDataIndication={t(dataNotAvaliable)}
                          pagination={paginationFactory(paginationOption)}
                          striped
                          hover
                          responsive
                          defaultSorted={defaultSorted}
                          wrapperClasses="table-responsive"
                          keyField="pollAnalytics"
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
      <Modal fullscreen="lg" isOpen={openMapModal} toggle={handleToggleModal}>
        <ModalHeader toggle={handleToggleModal}>
          {t("Poll Analytics")}
          <Button variant="primary" onClick={() => handleToggleModal(false)}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Container>
            <PollAnalyticDetails options={options} />
          </Container>
        </ModalBody>
        <ModalFooter>
          <Button onClick={() => handleToggleModal(false)}>Ok</Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

export default connect(mapStateToProps)(PollAnalytics);
