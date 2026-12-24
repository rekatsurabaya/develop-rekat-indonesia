import React, { useState, useEffect } from "react";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import {
  Container,
  Row,
  Col,
  Form,
  Button,
  Card,
  ListGroup,
} from "react-bootstrap";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import Select from "react-select";
import InputComponent from "../../../components/Custom/InputComponent";
const aChartTypeOptions = [
  { label: "counter", value: "counter" },
  { label: "chart", value: "chart" },
];
const aChartWidthOptions = [
  { label: 3, value: 3 },
  { label: 6, value: 6 },
  { label: 12, value: 12 },
];
const ChartModal = ({
  languageList,
  isOpen,
  toggle,
  handleSubmit,
  currentNode,
  editChart,
}) => {
  const [t] = useTranslation();
  const [chartType, setchartType] = useState(null);
  const [chartWidth, setchartWidth] = useState(null);
  const [chartIds, setchartIds] = useState(null);

  useEffect(() => {
    if (currentNode) {
      setchartType({
        value: currentNode.chartType,
        label: currentNode.chartType,
      });
      setchartWidth({
        value: currentNode.chartWidth,
        label: currentNode.chartWidth,
      });
      let oIds = {};

      languageList.forEach(({ languageId }) => {
        oIds[languageId] = currentNode[languageId] || "";
      });
      setchartIds(oIds);
    }
  }, [currentNode, languageList]);

  const checkEnableStatus = () => {
    let bFlag =
      languageList
        .map(({ languageId }) => {
          return chartIds ? !!chartIds[languageId] : false;
        })
        .indexOf(false) === -1;
    if (chartType && chartWidth && bFlag) {
      return false;
    }
    return true;
  };

  const addChart = () => {
    handleSubmit({ chartType, chartWidth, chartIds });
  };
  const editChartData = () => {
    editChart({ chartType, chartWidth, chartIds });
  };
  return (
    <Modal isOpen={isOpen} toggle={toggle} size="lg">
      <ModalHeader toggle={toggle}>{t("Chart Configurations")}
      
                    <Button 
                        variant="primary" 
                        onClick={toggle}
                    >
                    <i className=" fa fa-window-close "></i>
                    </Button>
      </ModalHeader>
      <ModalBody>
        <Container className="text-white">
          <Row>
            <Col sm="6">
              <Form.Group>
                <Form.Label>{t("Chart Type")}</Form.Label>
                <Select
                  name={`chartType`}
                  placeholder={t("Please Select Type")}
                  options={aChartTypeOptions}
                  onChange={(e) => setchartType(e)}
                  value={chartType}
                />
              </Form.Group>
            </Col>
            <Col sm="6">
              <Form.Group>
                <Form.Label>{t("Chart Width")}</Form.Label>
                <Select
                  name={`chartWidth`}
                  placeholder={t("Please Select Chart Width")}
                  options={aChartWidthOptions}
                  onChange={(e) => setchartWidth(e)}
                  value={chartWidth}
                />
              </Form.Group>
            </Col>
            {languageList.map(({ languageName, languageId, locale }) => {
              return (
                <Col sm="6" key={languageId}>
                  <Form.Group>
                    <Form.Label>{t(`Chart ID ${languageName}`)}</Form.Label>
                    <InputComponent
                      name={`chartId-${languageId}`}
                      onChange={({ target }) => {
                        let oChart = chartIds ? { ...chartIds } : {};
                        oChart[languageId] = target.value;
                        setchartIds(oChart);
                      }}
                      placeHolder={t("Enter Chart ID")}
                      value={chartIds ? chartIds[languageId] : ""}
                    />
                  </Form.Group>
                </Col>
              );
            })}
          </Row>
        </Container>
      </ModalBody>
      <ModalFooter>
        <Button
          variant="primary"
          disabled={checkEnableStatus()}
          onClick={currentNode ? editChartData : addChart}
        >
          {t("Submit")}
        </Button>
        <Button variant="danger" onClick={toggle}>
          {t("Cancel")}
        </Button>
      </ModalFooter>
    </Modal>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    // UUID: communityData.communityId ? communityData.communityId : null,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    // languageId: selectedLang.languageId,
  };
};
export default connect(mapStateToProps, null)(ChartModal);
