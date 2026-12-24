import React, { useState, useEffect } from "react";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Button,
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
} from "reactstrap";
import { Row, Col, Container } from "react-bootstrap";
import { useTranslation } from "react-i18next";
import { useDispatch, useSelector } from "react-redux";
import ToolkitProvider, { Search } from "react-bootstrap-table2-toolkit";
import { surveyTableModal } from "./SurveyTableConfig";
import BootstrapTable from "react-bootstrap-table-next";
import paginationFactory from "react-bootstrap-table2-paginator";
import Select from "react-select";
import SurveyMedia from "./SurveyMedia";
import { setSurveyMedia } from "../../actions";

function SurveyQuestionModal({
  masterData,
  openModal,
  handleToggleModal,
  surveyID,
}) {
  const { SearchBar } = Search;
  const [t] = useTranslation();
  const [surveyData, setSurveyData] = useState([]);
  const [surveyName, setSurveyName] = useState("");
  const [noDataText, setnoDataText] = useState("Loading");
  const [activeTab, setactiveTab] = useState("response");
  const [selectedMedia, setSelectedMedia] = useState({
    value: "image",
    label: t("Image"),
  });
  const languageId = useSelector((state) =>
    state.selectedLang.languageId ? state.selectedLang.languageId : null
  );

  const dispatch = useDispatch();

  useEffect(() => {
    if (surveyID) {
      // filter surveyData by surveyID
      let mainArr = [];
      let filterId = Object.keys(
        masterData.surveyQuestionResponseMapData
      ).filter((item) => item == surveyID);
      let questionByLang = masterData.questionIds[languageId];
      let filteredSurveyData =
        masterData.surveyQuestionResponseMapData[filterId];

      filteredSurveyData.forEach((surveySection) => {
        let surveyName = surveySection.surveyName;
        let media = surveySection.responseExtension;
        dispatch(setSurveyMedia(surveySection));
        surveySection.surveyResponses.forEach((surveyDetail) => {
          let questionId = Object.keys(surveyDetail);
          let quesResponse = Object.values(surveyDetail);

          let filterQuestionByID = questionByLang.filter(
            (item) => item.questionId == questionId[0]
          );

          filterQuestionByID.forEach((questionObj) => {
            let sampleObj = {
              queName: questionObj.questionName,
              queResp:
                quesResponse[0] == ""
                  ? ""
                  : questionObj.optionMap[quesResponse[0]],
              surveyName: surveyName,
              media: media,
            };
            // sampleObj["queRes"] =
            //   questionObj == "" ? "" : questionObj.optionMap[quesResponse[0]];
            mainArr = [...mainArr, sampleObj];
          });
        });
      });

      setSurveyData(mainArr);
      let sName = mainArr[0];
      setSurveyName(sName.surveyName);
    }
  }, [surveyID]);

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
        text: "10",
        value: 10,
      },
      {
        text: "20",
        value: 20,
      },
      {
        text: "50",
        value: 50,
      },
      {
        text: "All",
        value: surveyData.length,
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

  const mediaOptions = [
    { value: "image", label: t("Image") },
    { value: "audio", label: t("Audio") },
    { value: "video", label: t("Video") },
  ];

  return (
    <div>
      <Modal size="lg" isOpen={openModal} toggle={handleToggleModal}>
        <ModalHeader toggle={handleToggleModal}>
          {surveyName && t(surveyName)}
          <Button variant="primary" onClick={() => handleToggleModal(false)}>
            <i className=" fa fa-window-close "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Container>
            <Nav tabs fill className="mt-3">
              <NavItem>
                <NavLink
                  onClick={() => setactiveTab("response")}
                  className={`${activeTab === "response" ? "active" : ""}`}
                >
                  {t("Response")}
                </NavLink>
              </NavItem>
              {
                <NavItem>
                  <NavLink
                    onClick={() => setactiveTab("media")}
                    className={`${activeTab === "media" ? "active" : ""}`}
                  >
                    {t("Media")}
                  </NavLink>
                </NavItem>
              }
            </Nav>
            <TabContent activeTab={activeTab} className="bg-transparent">
              <TabPane tabId="response" className="surveyDetailsTab">
                {activeTab === "response"
                  ? surveyData && (
                      <ToolkitProvider
                        keyField="id"
                        data={surveyData}
                        columns={surveyTableModal}
                        search
                      >
                        {(props) => (
                          <div className="surveyQueTable">
                            <div className="exportsDiv">
                              <div className="surveyQuestionSearch">
                                <SearchBar {...props.searchProps} />
                              </div>
                            </div>
                            <div className="mb-3 text-center"></div>
                            <BootstrapTable
                              classes="analysis-table"
                              key={Math.random() * 9999}
                              {...props.baseProps}
                              bootstrap4
                              noDataIndication={t(noDataText)}
                              pagination={paginationFactory(paginationOption)}
                              striped
                              hover
                              responsive
                              wrapperClasses="table-responsive"
                              exportCSV
                            />
                          </div>
                        )}
                      </ToolkitProvider>
                    )
                  : ""}
              </TabPane>
              {
                <TabPane tabId="media" className="surveyMediaOuterTab">
                  <Row sm="12" className="surveyMediaDropdown">
                    <Col sm="4">
                      <Select
                        options={mediaOptions}
                        value={selectedMedia}
                        onChange={(e) => setSelectedMedia(e)}
                      />
                    </Col>
                  </Row>

                  <Row sm="12" className="surveyMediaTab">
                    <SurveyMedia activeTabContent={selectedMedia} />
                  </Row>
                </TabPane>
              }
            </TabContent>
          </Container>
        </ModalBody>
        {/* <ModalFooter>
        <Button onClick={handleToggleModal}>Ok</Button>
      </ModalFooter> */}
      </Modal>
    </div>
  );
}

export default SurveyQuestionModal;
