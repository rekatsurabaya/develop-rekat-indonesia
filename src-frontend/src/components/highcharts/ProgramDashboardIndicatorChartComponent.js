import React, { useState, useRef, useEffect } from "react";
import HighchartsReact from "highcharts-react-official";
import Highcharts from "highcharts";
import HighchartMore from "highcharts/highcharts-more";
import { Card, CardBody } from "reactstrap";
import { Button } from "react-bootstrap";
import { OverlayTrigger, Tooltip } from "react-bootstrap";
import {toggleLegend,toggleChartValues,toggleStackedChartValues} from "../../services/ProgramDashboardUtil";

require("highcharts/modules/exporting")(Highcharts);
HighchartMore(Highcharts);

const ProgramDashboardIndicatorChartComponent = ({
  options,
  className = "",
  showBtns = true,
  tooltip,
  isStacked,
  legendEnable = false,
}) => {

  
  const hCHart = useRef();
  const [isDrill, setisDrill] = useState(true);
  const [isActive,setActive] = useState("");
  
  useEffect(() => {

  if (options) {
    if (options.chart) {
      options.chart.events = {
        drilldown: (e) => {
          setisDrill(false);
        },
        drillupall: (e) => {
          setisDrill(true);
        },
      };
      options['legend'] = {
        'enabled': legendEnable
      }

    }
  }
}, []);


const handleClick = (event) => {
  setActive(event.target.id);
  
}

  
  return (
    <Card className={`bg-darkblue border-0 ${className}`}>
      <CardBody className="programIndicatorCharts">
        
        {showBtns && isDrill && (

          <div className="text-right my-2 mr-2 serviceindbtnrow">
            <div className="row">
              <div className="col-7 vertcent">
              <p className="indicator-title text-left mb-0 hide" title={options.title.text}> {options.title.text}</p>
              </div>
              <div className="col-5">
              <Button 
            variant="primary"
            size="sm"
            title="Show Legend"
            onClick={(e) =>{
                toggleLegend(legendEnable,hCHart)
              }
            }
            >
            <i className="fa fa-list-ul" aria-hidden="true"></i>
            </Button>
            <Button
              variant="primary"
              size="sm"
              id={"1"}
              className={isActive === "1" ? "active" : ""}
              onClick={(e) =>  {
                isStacked
                  ? toggleStackedChartValues(false,hCHart,legendEnable)
                  : toggleChartValues(false,hCHart,legendEnable);
                  handleClick(e)
              }
              }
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
                  ? toggleStackedChartValues(true,hCHart,legendEnable)
                  : toggleChartValues(true,hCHart,legendEnable);
                  handleClick(e)
              }
              }
            >
              %
            </Button>
            <OverlayTrigger
          placement="top"
          overlay={<Tooltip id={`tooltip-top`}>{options.title.text}</Tooltip>}
        >
          <Button variant="primary"><i className="fas fa-info-circle float-right"></i></Button>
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

export default ProgramDashboardIndicatorChartComponent;
