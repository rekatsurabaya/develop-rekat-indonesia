import React, { useState, useRef } from "react";
import HighchartsReact from "highcharts-react-official";
import Highcharts from "highcharts";
import HighchartMore from "highcharts/highcharts-more";
import { Card, CardBody } from "reactstrap";
import { Button } from "react-bootstrap";
import { OverlayTrigger, Tooltip } from "react-bootstrap";
require("highcharts/modules/exporting")(Highcharts);
HighchartMore(Highcharts);

// if (!Highcharts.Chart.prototype.addSeriesAsDrilldown) {
//   Drilldown(Highcharts);
// }
const ChartComponent = ({
  options,
  className = "",
  showBtns = true,
  tooltip,
  isStacked,
  legendEnable = false,
}) => {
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
  const hCHart = useRef();
  const [isDrill, setisDrill] = useState(true);
  const toggleChartValues = (p_isPercent) => {
    let aData = hCHart.current.chart.series[0].options.data;
    if (p_isPercent) {
      aData = aData.map((e) => {
        return { ...e, y: (e.percent ? e.percent : e[1]) * 1 };
      });
      hCHart.current.chart.update({
        plotOptions: {
          column: {
            dataLabels: {
              format: "{point.y:.1f}%",
            },
          },
        },
        tooltip: {
          formatter: function () {
            return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><b>%</b><br/>`;
            },
            shared: true
        },
        legend: {
          enabled: legendEnable
       }
      });
      hCHart.current.chart.series[0].setData(aData);
    } else {
      aData = aData.map((e) => {
        return { ...e, y: (e.count ? e.count : e[1])  * 1 };
      });
      hCHart.current.chart.update({
        plotOptions: {
          column: {
            dataLabels: {
              format: "{point.y}",
            },
          },
        },
        tooltip: {
          formatter: function () {
            return `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><br/>`;
            },
            shared: true
        },
        legend: {
          enabled: legendEnable
       }
      });
      hCHart.current.chart.series[0].setData(aData);
    }
  };

  const toggleStackedChartValues = (p_isPercent) => {
    if (p_isPercent) {
      hCHart.current.chart.update({
        plotOptions: {
          column: {
            stacking: "percent",
          },
        },
        legend: {
          enabled: legendEnable
       }
      });
    } else {
      hCHart.current.chart.update({
        plotOptions: {
          column: {
            stacking: "normal",
          },
        },
        legend: {
          enabled: legendEnable
       }
      });
    }
  };
  const toggleLegend = () => {
    legendEnable = !legendEnable;
    hCHart.current.chart.update({
      legend: {
        enabled: legendEnable
     }
    });
  }
  return (
    <Card className={`bg-darkblue border-0 ${className}`}>
      <CardBody>
        <OverlayTrigger
          placement="top"
          overlay={<Tooltip id={`tooltip-top`}>{tooltip}</Tooltip>}
        >
          <i className="fas fa-info-circle float-right ml-1 mt-2"></i>
        </OverlayTrigger>
        {showBtns && isDrill && (
          <div className="text-right my-2 mr-2">
            <Button 
            variant="primary"
            size="sm"
            className=""
            title="Show Legend"
            onClick={(e) =>{
                toggleLegend(legendEnable)
              }
            }
            >
            <i className="fa fa-list-ul" aria-hidden="true"></i>
            </Button>
            <Button
              variant="primary"
              size="sm"
              className="mx-2"
              onClick={(e) =>
                isStacked
                  ? toggleStackedChartValues(false)
                  : toggleChartValues(false)
              }
            >
              #
            </Button>
            <Button
              variant="primary"
              size="sm"
              onClick={(e) =>
                isStacked
                  ? toggleStackedChartValues(true)
                  : toggleChartValues(true)
              }
            >
              %
            </Button>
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

export default ChartComponent;
