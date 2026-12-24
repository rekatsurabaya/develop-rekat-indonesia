import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { Container, Row, Col } from "react-bootstrap";
import { Alert } from "reactstrap";
import { useTranslation } from "react-i18next";
import * as URL from "./../../services/urls";
import API from "./../../services";
import Chart from "./Chart";
import { MongoDBChartsConfig } from "./ChartConfig";
import Loader from "./../../components/loaders/loader";

const Dashboard = ({ UUID, languageId }) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [aCharts, setaCharts] = useState(null);
  const [baseURL, setbaseURL] = useState("");
  useEffect(() => {
    let oRequest = { communityId: UUID };
    API.post(URL.getMongochartsConfiguration, oRequest)
      .then(({ data }) => {
        console.log(data);
        let oData = data.data ? data.data.mongochartsConfiguration : null;
        if (oData) {
          setbaseURL(oData.baseUrl ? oData.baseUrl : "");
          let aTemp = (oData.mongoChartsList || [])
            .map(({ chartType, colWidth, languageChartId }) => {
              let sLang = languageChartId[languageId]
                ? languageChartId[languageId]
                : null;
              return sLang
                ? {
                    chartid: sLang,
                    colWidth,
                    chartType,
                  }
                : sLang;
            })
            .filter((e) => e);
          setaCharts(aTemp);
          console.clear();
          console.log(aTemp);
        }
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        setLoading(false);
      });
  }, [UUID]);
  return (
    <>
      <Loader isLoading={loading} />
      {!loading ? (
        <Container>
          <Row>
            {/* {(MongoDBChartsConfig.charts[languageId]
              ? MongoDBChartsConfig.charts[languageId]
              : MongoDBChartsConfig.charts[1]
            ).map((e, i) => {
              return (
                <Chart
                  key={i}
                  chartId={e.chartid}
                  width={e.colWidth}
                  height={e.charttype === "counter" ? "150px" : "300px"}
                />
              );
            })} */}
            {(aCharts || []).map((e, i) => {
              return (
                <Chart
                  key={i}
                  chartId={e.chartid}
                  width={e.colWidth}
                  height={e.chartType === "counter" ? "150px" : "300px"}
                  baseURL={baseURL}
                />
              );
            })}
          </Row>
        </Container>
      ) : (
        <Alert color="warning" className="text-center">
          {t("Please configure MongoDB charts")}
        </Alert>
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId,
    languageId: selectedLang.languageId,
  };
};

export default connect(mapStateToProps, null)(Dashboard);
