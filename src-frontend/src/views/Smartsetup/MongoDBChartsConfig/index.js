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
import * as URL from "../../../services/urls";
import API from "../../../services";
import Loader from "../../../components/loaders/loader";
import InputComponent from "../../../components/Custom/InputComponent";
import ChartModal from "./ChartModal";

const MongoDBChartsConfig = ({ UUID, languageList }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [baseURL, setbaseURL] = useState("");
  const [chartData, setChartData] = useState(null);
  const [aChartConfig, setaChartConfig] = useState([]);
  const [isOpen, setisOpen] = useState(false);
  const [currentNode, setcurrentNode] = useState(null);

  useEffect(() => {
    let oRequest = { communityId: UUID };
    API.post(URL.getMongochartsConfiguration, oRequest)
      .then(({ data }) => {
        let oData = data.data ? data.data.mongochartsConfiguration : null;
        if (oData) {
          let { mongoChartsList } = oData,
            aCharts = mongoChartsList.map(
              ({ chartType, colWidth, languageChartId }) => {
                return {
                  chartType,
                  chartWidth: colWidth,
                  ...languageChartId,
                };
              }
            );
          setaChartConfig(aCharts);
          setbaseURL(oData.baseUrl ? oData.baseUrl : "");
          setChartData(oData);
        }
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        console.log(e);
      });
  }, [UUID]);

  useEffect(() => {
    if (currentNode) {
      toggleModal();
    }
  }, [currentNode]);

  const handleSubmit = ({ chartType, chartWidth, chartIds }) => {
    setLoading(true);
    let oData = {
        baseURL,
        chartType: chartType.value,
        chartWidth: chartWidth.value,
        ...chartIds,
      },
      aConf = [...aChartConfig, oData];
    setaChartConfig(aConf);
    toggleModal();
    if (chartData) {
      updateChartConf(aConf);
    } else {
      let aMapCharts = aConf.map((e) => {
          let oIds = {};
          languageList.forEach(({ languageId }) => {
            oIds[languageId] = e[languageId] || "";
          });
          return {
            chartType: e.chartType,
            colWidth: e.chartWidth,
            languageChartId: oIds,
          };
        }),
        oRequest = {
          baseUrl: baseURL,
          communityId: UUID,
          mongoChartsList: aMapCharts,
        };
      API.post(URL.addMongoChartConfiguration, oRequest)
        .then(({ data }) => {
          setLoading(false);
          console.log(data);
        })
        .catch((e) => {
          setLoading(false);
          console.log(e);
        });
    }
  };

  const editChart = ({ chartType, chartWidth, chartIds }) => {
    setLoading(true);
    let oData = {
        baseURL,
        chartType: chartType.value,
        chartWidth: chartWidth.value,
        ...chartIds,
      },
      aConf = aChartConfig.slice();
    aConf[currentNode.index] = oData;
    setaChartConfig(aConf);
    toggleModal();
    updateChartConf(aConf);
  };

  const toggleModal = () => {
    if (isOpen) {
      setcurrentNode(null);
    }
    setisOpen((prev) => !prev);
  };

  const deleteChart = (p_index) => {
    setLoading(true);
    let aConf = aChartConfig.slice();
    aConf.splice(p_index, 1);
    setaChartConfig(aConf);
    updateChartConf(aConf);
  };

  const updateChartConf = (aConf) => {
    let aMapCharts = aConf.map((e) => {
        let oIds = {};
        languageList.forEach(({ languageId }) => {
          oIds[languageId] = e[languageId] || "";
        });
        return {
          chartType: e.chartType,
          colWidth: e.chartWidth,
          languageChartId: oIds,
        };
      }),
      oRequest = {
        baseUrl: baseURL,
        communityId: UUID,
        id: chartData.id,
        mongoChartsList: aMapCharts,
      };
    API.put(URL.updateMongoChartConfiguration, oRequest)
      .then(({ data }) => {
        setLoading(false);
        console.log(data);
      })
      .catch((e) => {
        setLoading(false);
        console.log(e);
      });
  };
  return (
    <>
      <Loader isLoading={loading} />
      <Container className="text-white">
        <Row>
          <Col sm="6">
            <Form.Group>
              <Form.Label>{t("Base URL")}</Form.Label>
              <InputComponent
                onChange={({ target }) => setbaseURL(target.value)}
                placeHolder={t("Enter base URL for MongoDB Dasboard")}
                value={baseURL}
              />
            </Form.Group>
          </Col>
          <Col sm="6" className="text-right my-4">
            <Button onClick={toggleModal} disabled={!baseURL}>
              {t("Add Chart")}
            </Button>
          </Col>
        </Row>
        <Row style={{ maxHeight: "400px", overflow: "auto" }}>
          <Col sm="12">
            {
              <ListGroup>
                {aChartConfig.map((e, index) => {
                  let { chartType, chartWidth } = e;
                  return (
                    <ListGroup.Item
                      as={Card.Header}
                      key={index}
                      className="my-2"
                    >
                      {chartType}
                      <div className="float-right">
                        <Button
                          size="sm"
                          className="bg-transparent mx-2"
                          title={t("Edit Content")}
                          onClick={(evt) => setcurrentNode({ ...e, index })}
                        >
                          <i className="fa fa-pencil-alt"></i>
                        </Button>
                        <Button
                          size="sm"
                          className="bg-transparent"
                          title={t("Delete Content")}
                          onClick={(e) => deleteChart(index)}
                        >
                          <i className="fa fa-trash"></i>
                        </Button>
                      </div>
                    </ListGroup.Item>
                  );
                })}
              </ListGroup>
            }
          </Col>
        </Row>
      </Container>
      {isOpen && (
        <ChartModal
          isOpen={isOpen}
          toggle={toggleModal}
          handleSubmit={handleSubmit}
          editChart={editChart}
          currentNode={currentNode}
        />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : [],
    languageId: selectedLang.languageId,
  };
};
export default connect(mapStateToProps, null)(MongoDBChartsConfig);
