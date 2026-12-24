import React, { useState } from "react";
import { Card, CardBody } from "reactstrap";
import {
  Container,
  Row,
  Col,
  Button,
  OverlayTrigger,
  Tooltip,
} from "react-bootstrap";
import API from "../../services";
import * as URL from "../../services/urls";
import { setDefaults, useTranslation } from "react-i18next";
import Chartloader from "../../views/Dashboard/PdfComponents/Chartloader";

const OperationalUpdate = ({
  title,
  data,
  imgPath,
  tooltip,
  showLoader = false,
}) => {
  const [t] = useTranslation();
  const renderTooltip = (props) => (
    <Tooltip id="button-tooltip" {...props}>
      {tooltip}
    </Tooltip>
  );

  const renderList = (data) => {
    let rows = data;
    return (
      <>
        <Container>
          <Row style={styles.listAlign}>
            <Col>
              <img src={imgPath} style={{ width: "100%" }} />
            </Col>
            {showLoader || showLoader == undefined ? (
              <Col xs={8}>
                <Chartloader />
              </Col>
            ) : (
              <Col xs={8}>
                {rows.map((row, index) => {
                  return row.count ? (
                    <Row
                      style={{
                        display: "flex",
                        alignItems: "center",
                        marginBottom: "10px",
                        flexWrap: "nowrap",
                      }}
                    >
                      <Col xs={8}>{t(row.title)}</Col>
                      <Col style={styles.countText}>{row.count}</Col>
                    </Row>
                  ) : null;
                })}
              </Col>
            )}

            {/* <Col style={styles.countText}>{row.count}</Col> */}
          </Row>
        </Container>
      </>
    );
  };
  return (
    //   infoIcon icon added to remove background color of info button
    <Card className={`bg-darkblue border-0 infoIcon h-250 overflow-auto`}>
      <CardBody>
        <>
          <p
            style={{ textAlign: "right", position: "absolute", right: "20px" }}
          >
            <OverlayTrigger
              placement="bottom"
              delay={{ show: 250, hide: 400 }}
              overlay={renderTooltip}
            >
              <Button style={styles.infoButton} className="infoIconButton">
                <i
                  className="fa fa-info-circle"
                  aria-hidden="true"
                  style={{ fontSize: "20px" }}
                ></i>
              </Button>
            </OverlayTrigger>
          </p>
          <h5 className="text-center" style={styles.headingText}>
            {t(title)}
          </h5>
          {renderList(data)}
        </>
      </CardBody>
    </Card>
  );
};

const styles = {
  listAlign: {
    display: "flex",
    alignItems: "center",
  },
  countText: {
    fontSize: "1.5rem",
    fontWeight: "500",
    textAlign: "right",
  },
  headingText: {
    color: "#FFFFFF",
    marginBottom: "25px",
    marginTop: "15px",
  },
  infoButton: {
    padding: "0",
    border: "0",
  },
};
export default OperationalUpdate;
