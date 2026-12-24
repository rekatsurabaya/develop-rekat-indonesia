import React, { useRef, useState } from "react";
import { Button, Card, CardBody } from "reactstrap";
import {
  toggleChartValues,
  toggleStackedChartValues,
} from "../../services/ProgramDashboardUtil";
import Highcharts from "highcharts";
import { OverlayTrigger, Tooltip } from "react-bootstrap";
import { HighchartsReact } from "highcharts-react-official";

const PollAnalyticDetails = ({
  showBtns = true,
  options,
  legendEnable = false,
  isStacked,
}) => {
  const hCHart = useRef();
  const [isActive, setActive] = useState("");

  const handleClick = (event) => {
    setActive(event.target.id);
  };

  return (
    <Card className={`bg-darkblue border-0`}>
      <CardBody className="programIndicatorCharts">
        {showBtns && (
          <div className="text-right my-2 mr-2 serviceindbtnrow">
            <div className="row">
              <div className="col-7 vertcent">
                <p
                  className="indicator-title text-left mb-0 hide"
                  title={options.title.text}
                >
                  {" "}
                  {options.title.text}
                </p>
              </div>
              <div className="col-5">
                {/* <Button
                  variant="primary"
                  size="sm"
                  title="Show Legend"
                  onClick={(e) => {
                    toggleLegend(legendEnable, hCHart);
                  }}
                >
                  <i className="fa fa-list-ul" aria-hidden="true"></i>
                </Button> */}
                <Button
                  variant="primary"
                  size="sm"
                  id={"1"}
                  className={isActive === "1" ? "active" : ""}
                  onClick={(e) => {
                    isStacked
                      ? toggleStackedChartValues(false, hCHart, legendEnable)
                      : toggleChartValues(false, hCHart, legendEnable);
                    handleClick(e);
                  }}
                >
                  #
                </Button>
                <Button
                  variant="primary"
                  size="sm"
                  id={"2"}
                  className={isActive === "2" ? "active" : ""}
                  onClick={(e) => {
                    isStacked
                      ? toggleStackedChartValues(true, hCHart, legendEnable)
                      : toggleChartValues(true, hCHart, legendEnable);
                    handleClick(e);
                  }}
                >
                  %
                </Button>
                <OverlayTrigger
                  placement="top"
                  overlay={
                    <Tooltip id={`tooltip-top`}>{options.title.text}</Tooltip>
                  }
                >
                  <Button variant="primary">
                    <i className="fas fa-info-circle float-right"></i>
                  </Button>
                </OverlayTrigger>
              </div>
            </div>
          </div>
        )}
        <div className="chart-wrapper">
          <HighchartsReact
            highcharts={Highcharts}
            allowChartUpdate={true}
            options={options}
            ref={hCHart}
          />
        </div>
      </CardBody>
    </Card>
  );
};

export default PollAnalyticDetails;
