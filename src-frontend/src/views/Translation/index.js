import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import { Card, Container, Row, Col, Alert, Button } from "react-bootstrap";
import ToolkitProvider, {
  CSVExport,
  Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import { useTranslation } from "react-i18next";
import {
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
} from "reactstrap";
import {
  getTranslationsByCommunityIdForRegisteredLanguages,
  addTranslationsByCommunityId,
  deleteLabelFromTranslationsByCommunityId,
  addWords,
} from "../../services/urls";
import API from "../../services";
import Loader from "../../components/loaders/loader";
import TranslationModal from "./TranslationModal";
import { successWarning, showAlert } from "../../components/core/errorhandling";
import RestrictedWordModal from "./RestrictedWordModal";

// const { ExportCSVButton } = CSVExport;
const { SearchBar } = Search;
const Translation = ({ communityLanguageLinking, UUID }) => {
  const [loading, setLoading] = useState(true);
  const [selectedType, setselectedType] = useState("Mobile");
  const [modal, setmodal] = useState(false);
  const aLangCols = communityLanguageLinking.map(
    ({ languageId, languageName, locale }) => {
      return {
        dataField: languageId.toString(),
        text: languageName,
        locale: locale,
        sort: true,
      };
    }
  );
  const actionsBtns = (cell, row, rowIndex) => {
    return (
      <>
        <Button
          size="sm"
          variant="success"
          className="m-1"
          onClick={(e) => editLabel(row)}
        >
          {t("Edit")}
        </Button>
        <Button
          size="sm"
          variant="danger"
          className="m-1"
          onClick={(e) => deleteLabel(row)}
        >
          {t("Delete")}
        </Button>
      </>
    );
  };
  const tabCols = [
    {
      dataField: "label",
      text: "Label",
      sort: true,
    },
    ...aLangCols,
    {
      dataField: "",
      text: "Action",
      sort: true,
      formatter: actionsBtns,
    },
  ];
  const [t] = useTranslation();
  const [labelsData, setLabelsData] = useState([]);
  const [noDataText, setnoDataText] = useState("Loading");
  const [isOpen, setIsOpen] = useState(false);
  const [isEdit, setIsEdit] = useState(false);
  const [currentRow, setCurrentRow] = useState(null);
  const [reloadTranslation, setreloadTranslation] = useState(false);

  // Abusive word management state
  const [isAbusiveModalOpen, setIsAbusiveModalOpen] = useState(false);
  const [isAbusiveModalEdit, setIsAbusiveModalEdit] = useState(false);

  useEffect(() => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      labelType: selectedType,
    };
    API.post(getTranslationsByCommunityIdForRegisteredLanguages, oRequest)
      .then(({ data }) => {
        console.log(data);
        let oData = data.data,
          aTableData = [];
        if (oData) {
          let labelObject = data.data.labelObject;
          let aLangs = data.data.languageObject.language;
          let filterLangs = [];
          // here we are filtering languages only present in communityLanguageLinking
          communityLanguageLinking.forEach((item) => {
            aLangs.forEach((langId) => {
              if (item.languageId == langId) {
                filterLangs = [...filterLangs, langId];
              }
            });
          });

          for (let i in labelObject) {
            let oRow = { label: i };
            communityLanguageLinking.forEach(
              ({ languageId, locale }, index) => {
                let nIndex = filterLangs.indexOf(languageId);
                oRow[languageId] = labelObject[i][nIndex] || "";
              }
            );
            aTableData.push(oRow);
          }
          setLabelsData(aTableData);
        } else {
          setnoDataText("No Translations available");
        }
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert(e);
      });
  }, [UUID, communityLanguageLinking, reloadTranslation, selectedType]);

  const editLabel = (p_data) => {
    console.log(p_data);
    setIsEdit(true);
    setCurrentRow(p_data);
    toggleModal();
  };
  const deleteLabel = ({ label }) => {
    // setCurrentRow(p_data);
    let oRequest = {
      communityId: UUID,
      languages: communityLanguageLinking.map(({ languageId, locale }) => {
        return {
          id: languageId,
          locale: locale,
          label: label,
        };
      }),
      labelType: selectedType,
    };
    successWarning(label, t("Do You want to delete label"), (willDelete) => {
      if (willDelete) {
        setLoading(true);

        console.log(deleteLabelFromTranslationsByCommunityId, oRequest);
        API.post(deleteLabelFromTranslationsByCommunityId, oRequest)
          .then(({ data }) => {
            setreloadTranslation((prev) => !prev);
          })
          .catch((error) => {
            console.log(error);
            setLoading(false);
            showAlert();
          });
      }
    });
  };

  const addTranslations = () => {
    toggleModal();
  };

  const toggleModal = () => {
    if (isOpen) {
      setIsEdit(false);
      setCurrentRow(null);
    }
    setIsOpen((prev) => !prev);
  };

  const addAbusiveWordToggle = () => {
    toggleRestrictedWordModal();
  };

  const toggleRestrictedWordModal = () => {
    if (isAbusiveModalOpen) {
      setIsAbusiveModalEdit(false);
    }
    setIsAbusiveModalOpen((prev) => !prev);
  };

  const handleModal = (p_label, p_translations) => {
    setLoading(true);
    console.log(p_label, p_translations);
    let oRequest = {
      communityId: UUID,
      languages: communityLanguageLinking.map(
        ({ languageId, locale }, index) => {
          return {
            id: languageId,
            locale: locale,
            label: p_label,
            labelvalue: p_translations[index] ? p_translations[index] : "",
          };
        }
      ),
      labelType: selectedType,
    };
    API.post(addTranslationsByCommunityId, oRequest)
      .then(({ data }) => {
        toggleModal();
        setreloadTranslation((prev) => !prev);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  };

  const handleRestrictedModal = async (label, response) => {
    setLoading(true);
    try {
      const langId = Object.keys(response)[0];
      const words = response[langId]?.words || [];

      const requestPayload = {
        languageId: langId,
        words,
      };
      await API.post(addWords, requestPayload);
      toggleRestrictedWordModal();
    } catch (error) {
      console.error(error);
      showAlert();
    } finally {
      setLoading(false);
    }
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
        value: labelsData.length,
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
  return (
    <>
      <Loader isLoading={loading} />
      {isOpen && (currentRow || !isEdit) && (
        <TranslationModal
          isOpen={isOpen}
          isEdit={isEdit}
          toggleModal={toggleModal}
          currentRow={currentRow}
          handleModal={handleModal}
        />
      )}
      {isAbusiveModalOpen && !isAbusiveModalEdit && (
        <RestrictedWordModal
          isOpen={isAbusiveModalOpen}
          isEdit={isAbusiveModalEdit}
          toggleModal={toggleRestrictedWordModal}
          currentRow={currentRow}
          handleRestrictedModal={handleRestrictedModal}
        />
      )}
      <Container>
        <Row>
          <Col md={12}>
            <Card className="border-0 m-3 translation-card">
              <Card.Body className="table_react_bootstrap responsive_table">
                <ToolkitProvider
                  keyField="id"
                  data={labelsData}
                  columns={tabCols}
                  exportCSV={{
                    fileName: `LineList_(${12}).csv`,
                    onlyExportFiltered: true,
                    exportAll: false,
                  }}
                  search
                >
                  {(props) => (
                    <div>
                      {/* <ExportCSVButton { ...props.csvProps }>{t('Export CSV!!')}</ExportCSVButton> */}
                      <Row>
                        <Col md="6">
                          <Dropdown
                            isOpen={modal}
                            toggle={() => setmodal((prev) => !prev)}
                          >
                            <DropdownToggle caret outline color="light">
                              {t(selectedType)}
                            </DropdownToggle>
                            <DropdownMenu>
                              {["Mobile", "Dashboard"].map((ele, ind) => (
                                <DropdownItem
                                  key={ind}
                                  onClick={(e) => setselectedType(ele)}
                                >
                                  {t(ele)}
                                </DropdownItem>
                              ))}
                            </DropdownMenu>
                          </Dropdown>
                        </Col>
                        <Col md="6" className="text-right">
                          <SearchBar {...props.searchProps} />
                        </Col>
                        <Col sm="12">
                          <Button onClick={addTranslations}>
                            {t("Add Translation")}
                          </Button>
                          <Button
                            className="ml-2"
                            onClick={addAbusiveWordToggle}
                          >
                            {t("Add Restricted Words")}
                          </Button>
                        </Col>
                      </Row>

                      <div className="py-3 text-center"></div>
                      <BootstrapTable
                        {...props.baseProps}
                        bootstrap4
                        noDataIndication={t(noDataText)}
                        // pagination = { paginationFactory(paginationOption) }
                        striped
                        hover
                        responsive
                        defaultSorted={defaultSorted}
                        wrapperClasses="table-responsive"
                        keyField="label"
                      />
                    </div>
                  )}
                </ToolkitProvider>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    communityLanguageLinking: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps, null)(Translation);
