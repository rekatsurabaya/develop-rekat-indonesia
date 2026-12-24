import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import { Card, Button, Form } from "react-bootstrap";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  TabContent,
  TabPane,
  CustomInput,
} from "reactstrap";
import API from "../../../../services";
import {
  showAlert,
  successWarning,
} from "../../../../components/core/errorhandling";
import * as URL from "../../../../services/urls";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import ToolkitProvider from "react-bootstrap-table2-toolkit";
import paginationFactory from "react-bootstrap-table2-paginator";
import Loader from "../../../../components/loaders/loader";
import InputComponent from "../../../../components/Custom/InputComponent";
import Select from "react-select";

const AddIndicatorModal = ({ UUID, languageList, isOpen, toggleModal }) => {
  const [t] = useTranslation();
  const [SurveyData, setSurveyData] = useState("");
  const [aaqIndicator, setAAAQIndicator] = useState("");
  const [tbIndicator, setTbIndicator] = useState("");
  const [IndicatorData, setIndicatorData] = useState({});
  const [loading, setLoading] = useState(false);
  const [indicatorAction, setIndicatorAction] = useState("add");
  const [updateRowData, getUpdateRowData] = useState({});
  const [aaqError, setAAQError] = useState(false);
  const [tbError, setTBError] = useState(false);

  useEffect(() => {
    getAllIndicatorList();
  }, []);

  const getAllIndicatorList = () => {
    let oRequest = {
      communityId: UUID,
    };
    let allIndicatorMapping = API.post(URL.getMasterIndicatorMapping, oRequest);

    Promise.all([allIndicatorMapping])
      .then(([allIndicators]) => {
        let oData =
          allIndicators.data.data &&
          Object.keys(allIndicators.data.data).length > 0
            ? allIndicators.data.data
            : {};
        setIndicatorData(
          oData.masterIndicatorMappingList &&
            oData.masterIndicatorMappingList.length > 0
            ? oData.masterIndicatorMappingList
            : []
        );
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  };

  const handleInputChange = (p_val) => {
    setSurveyData(p_val);
  };

  const computeTabPane = () => {
    return languageList.map(({ languageName, languageId }) => {
      return (
        <TabPane tabId={languageId} key={`tabpane-${languageId}`}>
          <Form.Group>
            <Form.Label>{t("Indicator Name")}</Form.Label>
            <InputComponent
              onChange={({ target }) => handleInputChange(target.value)}
              value={SurveyData ? SurveyData : ""}
            />
            <div className="col-10 indicatorMapping_wrapper">
              <div className="aaaqIndicatorWrapper col-4">
                <Form.Label>{t("AAQ Indicator")}</Form.Label>
                <InputComponent
                  onChange={({ target }) =>
                    setAAAQIndicator(target.value.trim())
                  }
                  value={aaqIndicator ? aaqIndicator : ""}
                />
                <span style={{ color: "#FF0000" }}>
                  {aaqError ? "Some indicators are already mapped" : ""}
                </span>
              </div>
              <div className="tbIndicatorWrapper col-4">
                <Form.Label>{t("TB Indicator")}</Form.Label>
                <InputComponent
                  onChange={({ target }) => setTbIndicator(target.value.trim())}
                  value={tbIndicator ? tbIndicator : ""}
                />
                <span style={{ color: "#FF0000" }}>
                  {tbError ? "Some indicators are already mapped" : ""}
                </span>
              </div>
            </div>
          </Form.Group>
        </TabPane>
      );
    });
  };

  const columns = [
    {
      dataField: "indicatorLabel",
      text: "Indicator Name",
    },
    {
      dataField: "isActive",
      text: "Status",
    },
    {
      dataField: "aaaqIndicator",
      text: "AAAQ Indicator",
    },
    {
      dataField: "tbIndicator",
      text: "TB Indicator",
    },
    {
      dataField: "action",
      text: "Action",
    },
  ];

  const CancelRequest = () => {
    setIndicatorAction("add");
    setSurveyData("");
    getUpdateRowData({});
  };

  const AddIndicators = () => {
    setLoading(true);
    let splitAAAQInidcator = aaqIndicator ? [aaqIndicator] : [];
    if (SurveyData && SurveyData.length > 0 && SurveyData.trim().length > 0) {
      let oRequest = {
        indicatorLabel: SurveyData,
        isActive: true,
        communityId: UUID,
        socialIndicator: splitAAAQInidcator,
        tbindicator: tbIndicator ? [tbIndicator] : [],
      };
      let addIndicatorsToList = API.post(
        URL.addUpdateIndicatorMapping,
        oRequest
      );

      Promise.all([addIndicatorsToList])
        .then(([addIndicator]) => {
          if (addIndicator.status === 200) {
            getAllIndicatorList();
            successWarning(addIndicator.data.data);
            setAAAQIndicator("");
            setTbIndicator("");
            setSurveyData("");
          }
          setLoading(false);
        })
        .catch((e) => {
          showAlert();
          setLoading(false);
        });
    } else {
      showAlert();
      setLoading(false);
    }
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
        value: IndicatorData.length > 0 ? IndicatorData.length : 10,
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

  const inactiveIndicator = (params) => {
    setLoading(true);
    let oInactiveUser = params;
    API.post(URL.addUpdateIndicatorMapping, oInactiveUser)
      .then((res) => {
        if (res.status == 200) {
          getAllIndicatorList();
          successWarning(res.data.data, "", "", true);
        }
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
      });
  };

  const hasDuplicates = (arr) => new Set(arr).size !== arr.length;

  const updateIndicators = (params) => {
    // setLoading(true);
    let error;
    let splitAAAQInidcator = aaqIndicator ? [aaqIndicator] : [];
    let splitTbIndicator = tbIndicator ? [tbIndicator] : [];
    if (splitAAAQInidcator) {
      // checking if AAQindicator is already mapped to particular indicator
      if (hasDuplicates(splitAAAQInidcator)) {
        error = true;
        setAAQError(error);
      } else {
        error = false;
        setAAQError(error);
      }
    }

    if (splitTbIndicator) {
      // checking if AAQindicator is already mapped to particular indicator
      if (hasDuplicates(splitTbIndicator)) {
        error = true;
        setTBError(error);
      } else {
        error = false;
        setTBError(error);
      }
    }
    if (!error) {
      let oRequest = {
        id: params.id,
        indicatorLabel:
          SurveyData && SurveyData.trim().length > 0
            ? SurveyData
            : params.indicatorLabel,
        isActive: params.isActive,
        communityId: UUID,
        socialIndicator: splitAAAQInidcator,
        tbindicator: splitTbIndicator,
      };
      let oUpdateIndicator = oRequest;
      API.post(URL.addUpdateIndicatorMapping, oUpdateIndicator)
        .then((res) => {
          if (res.status == 200) {
            getAllIndicatorList();
            successWarning(res.data.data, "");
            setAAAQIndicator("");
            setTbIndicator("");
            setSurveyData("");
          }
          setLoading(false);
        })
        .catch((e) => {
          showAlert();
        });
    }
  };

  const setToggleActive = (cell, row, rowIndex, formatExtraData) => {
    let oRequest = {
      id: row.id,
      indicatorLabel: row.indicatorLabel,
      isActive: !row.isActive,
      communityId: UUID,
    };
    inactiveIndicator(oRequest);
  };

  const editUserDetail = (cell, row, rowIndex, formatExtraData) => {
    editAAAQIndicator(row);
    getUpdateRowData(row);
    setSurveyData(row.indicatorLabel);
    setIndicatorAction("update");
    setAAQError(false);
  };

  const editAAAQIndicator = (data) => {
    if (data?.socialIndicator) {
      let mappingData = [...data.socialIndicator];
      setAAAQIndicator(mappingData.join(","));
    } else {
      setAAAQIndicator("");
    }

    if (data?.tbindicator) {
      let mappingData = [...data.tbindicator];
      setTbIndicator(mappingData.join(","));
    } else {
      setTbIndicator("");
    }
  };

  const renderTableColumn = () => {
    /**
     * ADD EDIT BUTTON TO TABLE
     */
    let updatedColumns = [];
    updatedColumns = columns.map((col, index) => {
      if (col.dataField === "action") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <>
                <button
                  className="btn btn-info"
                  onClick={() =>
                    editUserDetail(cell, row, rowIndex, formatExtraData)
                  }
                >
                  Edit
                </button>
              </>
            );
          },
        };
      }

      if (col.dataField === "isActive") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <CustomInput
                key={`exampleCustomSwitch${rowIndex}`}
                type="switch"
                id={`exampleCustomSwitch${rowIndex}`}
                name={`customSwitch${rowIndex}`}
                checked={row.isActive}
                onChange={() =>
                  setToggleActive(cell, row, rowIndex, formatExtraData)
                }
              />
            );
          },
        };
      }

      if (col.dataField === "aaaqIndicator") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <>
                <ul className="indicatorMappingList">
                  {row &&
                    row?.socialIndicator &&
                    row.socialIndicator.map((item) => {
                      return (
                        <>
                          <li>{item}</li>
                        </>
                      );
                    })}
                </ul>
              </>
            );
          },
        };
      }

      if (col.dataField === "tbIndicator") {
        return {
          ...col,
          formatter: (cell, row, rowIndex, formatExtraData) => {
            return (
              <ul className="indicatorMappingList">
                {row &&
                  (
                    (row?.tbIndicator && row.tbIndicator) ||
                    (row?.tbindicator && row.tbindicator) ||
                    []
                  ).map((item) => {
                    return (
                      <>
                        <li>{item}</li>
                      </>
                    );
                  })}
              </ul>
            );
          },
        };
      }

      return col;
    });
    /**
     *
     */
    return updatedColumns;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} size="xl">
        <ModalHeader toggle={toggleModal}>
          {t("Add Indicator")}

          <Button variant="primary" onClick={toggleModal}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Card className="border-0 text-black">
            <Card.Body>
              <TabContent activeTab={1}>{computeTabPane()}</TabContent>
            </Card.Body>
          </Card>
          <Card className="border-0 text-black">
            <Card.Body>
              <ToolkitProvider
                keyField="id"
                data={
                  IndicatorData && IndicatorData.length > 0 ? IndicatorData : []
                }
                // columns={ columns }
                columns={renderTableColumn()}
              >
                {(props) => (
                  <div>
                    <BootstrapTable
                      {...props.baseProps}
                      striped
                      hover
                      responsive
                      pagination={paginationFactory(paginationOption)}
                      defaultSorted={defaultSorted}
                    />
                  </div>
                )}
              </ToolkitProvider>
            </Card.Body>
          </Card>
        </ModalBody>
        <ModalFooter>
          {indicatorAction === "add" ? (
            <Button variant="primary" onClick={() => AddIndicators()}>
              {t("Add")}
            </Button>
          ) : (
            <>
              <Button variant="primary" onClick={() => CancelRequest()}>
                {t("Cancel")}
              </Button>
              <Button
                variant="primary"
                onClick={() => updateIndicators(updateRowData)}
              >
                {t("Update")}
              </Button>
            </>
          )}
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
  };
};
export default connect(mapStateToProps, null)(AddIndicatorModal);
