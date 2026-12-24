import React, { useEffect, useState } from "react";
import * as URL from "../../services/urls";
import { logError } from "../../helper/auth";
import API from "../../services";
import { connect } from "react-redux";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { useTranslation } from "react-i18next";
import { Container, Row } from "reactstrap";
import ToolkitProvider from "react-bootstrap-table2-toolkit";
import { columns } from "./config";
import Loader from "../../components/loaders/loader";
import { saveAs } from "file-saver";
import { Col } from "react-bootstrap";

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
  };
};

const HealthWorkerStatistics = ({ UUID, languageId }) => {
  const tConvertcols = (p_cols) => {
    return p_cols.map((e) => {
      return { ...e, text: t(e.text) };
    });
  };
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [dataNotAvaliable, setDataNotAvaliable] = useState("");
  const [aCols, setaCols] = useState(tConvertcols(columns.slice()));
  const [healthWorkersInfo, setHealthWorkersInfo] = useState([]);

  useEffect(() => {
    const oRequest = {
      communityId: UUID,
      languageId,
      limitFrom: 0,
      limitTo: 99,
      limitToApply: true,
    };
    setLoading(true);
    API.post(URL.countOfHealthWorkerIdsBySurveyId, oRequest)
      .then((data) => {
        const healthWorkersData = data.data.data;
        if (!healthWorkersData.countOfHealthWorkerIdsBySurveyIdData) {
          setDataNotAvaliable("No Data available");
        }
        const countOfHealthWorkerBySurveyId =
          healthWorkersData?.countOfHealthWorkerIdsBySurveyIdData;

        if (
          countOfHealthWorkerBySurveyId &&
          countOfHealthWorkerBySurveyId.length > 0
        ) {
          const healthWorkerSortedData = countOfHealthWorkerBySurveyId.map(
            (countOfHealthWorker) => {
              const mergedObject = {};
              let totalCountOfHealthWorker = 0;

              countOfHealthWorker.countOfHealthWorkerIdsBySurveyId.forEach(
                (count) => {
                  const survey = healthWorkersData.surveyList.find(
                    (s) => s.surveyId === count.surveyId
                  );
                  if (survey) {
                    mergedObject[survey.name] = count.surveyWiseCount;
                    totalCountOfHealthWorker += count.surveyWiseCount;
                  }
                }
              );
              const lastSubmittedSurvey = healthWorkersData.surveyList.find(
                (s) => s.surveyId === countOfHealthWorker.lastSubmittedSurveyId
              );
              const lastSubmittedSurveyName = lastSubmittedSurvey
                ? lastSubmittedSurvey.name
                : "";

              mergedObject.healthWorkerId = countOfHealthWorker.healthWorkerId;
              mergedObject.healthWorkerName =
                countOfHealthWorker.healthWorkerName;
              mergedObject.healthWorkerEmail =
                countOfHealthWorker.healthWorkerEmail;
              mergedObject.formsEntry = totalCountOfHealthWorker;
              mergedObject.lastSubmittedSurveyId = lastSubmittedSurveyName;

              return mergedObject;
            }
          );

          const columnLists = healthWorkersData.surveyList.map((survey) => ({
            dataField: survey.name,
            text: survey.name,
            sort: true,
          }));

          columnLists.push({
            dataField: "lastSubmittedSurveyId",
            text: "Last Form Submitted",
            sort: true,
          });

          setaCols([...aCols, ...columnLists]);
          setHealthWorkersInfo(healthWorkerSortedData);
        }

        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        setDataNotAvaliable("Something is wrong");
        const errorObj = {
          component: "HealthWorkerStatistics",
          method: "useEffect",
          error: e,
        };
        logError(errorObj);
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
        text: "5",
        value: 5,
      },
      {
        text: "10",
        value: 10,
      },
      {
        text: "All",
        value: healthWorkersInfo.length,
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
    // This use to add data shortly
    // setFlag(true)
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
        let sStr = e[dataField]?.toString() || "";
        aData.push(sStr);
      });
      aFinalData.push(aData);
    });
    // var csvData = aFinalData.map(e => e.join(",")).join("\n");
    var csvData = toCSV(aFinalData);
    var BOM = "\uFEFF";
    var acsvData = BOM + csvData;
    var blob = new Blob([acsvData], { type: "text/csv;charset=utf-8" });
    saveAs(blob, `HealthWorkerStatistics.csv`);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Container className="health-worker-statistics">
        <Row className="health-worker-row">
          <div className="table_react_bootstrap responsive_table p-0px w-100">
            <ToolkitProvider
              keyField="id"
              data={healthWorkersInfo}
              columns={aCols}
            >
              {(props) => (
                <div>
                  <Col className="health-worker-export">
                    <a
                      href="#"
                      className="dexcelbtn mx-2"
                      {...props.csvProps}
                      onClick={(e) => CSVEXPORTSave({ ...props })}
                    >
                      {t("Export Table Data")}
                    </a>
                  </Col>
                  <BootstrapTable
                    classes="health-worker-statistics-table"
                    key={Math.random() * 9999}
                    {...props.baseProps}
                    bootstrap4
                    noDataIndication={t(dataNotAvaliable)}
                    pagination={paginationFactory(paginationOption)}
                    striped
                    hover
                    responsive
                    defaultSorted={defaultSorted}
                    wrapperClasses="table-responsive"
                    exportCSV
                  />
                </div>
              )}
            </ToolkitProvider>
          </div>
        </Row>
      </Container>
    </>
  );
};

export default connect(mapStateToProps)(HealthWorkerStatistics);
