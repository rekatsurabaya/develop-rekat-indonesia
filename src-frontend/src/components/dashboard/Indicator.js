import React from "react";
import { Card, CardBody } from "reactstrap";
import { OverlayTrigger, Tooltip } from "react-bootstrap";
import { useTranslation } from "react-i18next";

export default function Indicator({ value, text, percentage, tooltip }) {
  const [t] = useTranslation();
  let percent = '';
  if (percentage || percentage == 0) {
    percent = `(${percentage} %)`;
  }

  return (
    <Card className="text-white border-0 text-center bg-darkblue">
      <CardBody className="pb-0 mb-4 p-2">
        <OverlayTrigger
          placement='top'
          overlay={
            <Tooltip id={`tooltip-top`}>
              {tooltip}
            </Tooltip>
          }
        >
          <i className="fas fa-info-circle float-right"></i>
        </OverlayTrigger>
        <div className="text-value mb-2">
          {value} {percent}
        </div>
        <div
          className="font-weight-bold text-uppercase text-truncate"
          title={t(text)}
        >
          {t(text)}
        </div>
      </CardBody>
    </Card>
  );
}
