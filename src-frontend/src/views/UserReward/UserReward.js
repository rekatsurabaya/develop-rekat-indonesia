import React, { useEffect, useState } from "react";
import * as URL from "../../services/urls";
import { connect } from "react-redux";
import API from "../../services";
import Loader from "../../components/loaders/loader";
import { Card, Col, Row } from "react-bootstrap";
import { CardBody } from "reactstrap";
import ToolkitProvider from "react-bootstrap-table2-toolkit";
import { useTranslation } from "react-i18next";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { columns } from "./UserRewardConfig";

const UserReward = ({ UUID }) => {
  const [loading, setLoading] = useState(false);
  const [dataNotAvaliable, setDataNotAvaliable] = useState("");
  const [userRewardData, setUserRewardData] = useState([]);
  const [t] = useTranslation();

  useEffect(() => {
    const oRequest = {
      communityId: UUID,
    };

    setLoading(true);
    setDataNotAvaliable("Loading...");

    API.post(URL.userRewardJsonGeneration, oRequest)
      .then((res) => {
        if (!res.data.data.length > 0) {
          setDataNotAvaliable("No Data available");
        }
        setUserRewardData(res.data.data);
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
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
        value: userRewardData && userRewardData.length,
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

  const renderTableColumn = () => {
    let updatedColumns = [];
    let aCols = tConvertcols(columns.slice());
    updatedColumns = aCols.map((col, index) => {
      col.style = function callback(cell, row, rowIndex, colIndex) {
        return {
          textAlign: "center",
        };
      };

      return col;
    });

    return updatedColumns;
  };

  const downloadUserRewardExcel = () => {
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
      scheduledFlag: true,
    };
    API.post(URL.userRewardExcelGeneration, oRequest).then((res) => {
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
        "UserRewardReport_" + new Date().toLocaleString() + ".xlsx";
      exportLinkElement.href = objectURL;
      exportLinkElement.text = "Downloading...";

      document.body.appendChild(exportLinkElement);
      exportLinkElement.click();

      URL.revokeObjectURL(objectURL);
      exportLinkElement.remove();

      setLoading(false);
    });
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="mapdivholder user-reward">
        <div className="row cltableholdermain">
          <div className="col-12 linelisttabsmainholder caseStatisticsMainholder">
            <Card className="border-0 p-0px">
              <CardBody className="table_react_bootstrap responsive_table p-0px">
                <div className="d-flex facilityFilterDiv float-right"></div>
                {userRewardData && (
                  <ToolkitProvider
                    keyField="forumid"
                    data={userRewardData}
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
                              <div className="">
                                <a
                                  href="#"
                                  className="dexcelbtn mx-2"
                                  {...props.csvProps}
                                  onClick={downloadUserRewardExcel}
                                >
                                  {t("Download Excel")}
                                </a>
                              </div>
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

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps)(UserReward);
