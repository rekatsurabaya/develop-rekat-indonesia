import React, { useEffect, useState, useCallback, useRef } from "react";
import { connect } from "react-redux";
import API from "../../services";
import * as URL from "../../services/urls";
import HighchartsReact from "highcharts-react-official";
import PieChart from "highcharts-react-official";
import Highcharts from "highcharts";
import { Card, CardBody } from "reactstrap";
import { useTranslation } from "react-i18next";
import Drilldown from "highcharts/modules/drilldown";
import {

  Button,
  Dropdown,
  DropdownButton,
  OverlayTrigger,
  Tooltip,
  Form,
  Alert,
} from "react-bootstrap";
import { Cascader } from "antd";
import { computeRegistrationDD } from "../../helper";
require("highcharts/modules/exporting")(Highcharts);
if (!Highcharts.Chart.prototype.addSeriesAsDrilldown) {
  Drilldown(Highcharts);
}
const DrilldownChartComponentwithRegistration = ({
  options,
  className = "",
  callback,
  refrs,
  showBtns,
  toggleChartValues,
  UUID,
  languageId,
  hideDropdown,
  parentCallback,
  moduleTrendData,
  showLoading,
  tooltip,
  isFilterButtonRequired = true,
  dntcallReg = false,
  showModal = false,
  toggleModal,
}) => {
  const [t] = useTranslation();
  const isPercent = useRef(true);
  if (options) {
    if (options.xAxis) {
      options.xAxis.gridLineWidth = 0;
      options.yAxis.gridLineWidth = 0;
    }
    options.colors = ["#326D72"];
    if (options.chart) {
      options.chart.events = {
        drilldown: (e) => {
          setisDrill(false);
          /* refrs.current.chart.update({
            plotOptions: {
              column: {
                dataLabels: {
                  format: "{point.y}",
                },
              },
            },
          }); */
        },
        drillupall: (e) => {
          setisDrill(true);
          /* refrs.current.chart.update({
            plotOptions: {
              column: {
                dataLabels: {
                  format: isPercent ? "{point.y} %" : "{point.y}",
                },
              },
            },
          }); */
        },
      };
    }
  }
  const [activeTab, setActiveTab] = useState(1);
  const [dropdownDB, setDropdownDB] = useState({});
  const [selectedVal, setSelectedVal] = useState("Select");
  const [selectedOptions, setselectedOptions] = useState(null);
  const [isDrill, setisDrill] = useState(true);
  const [isTrend, setisTrend] = useState(false);
  // const [isPercent, setisPercent] = useState(true);
  const [aRegOptions, setaRegOptions] = useState([]);
  const [registrationOptions, setregistrationOptions] = useState([]);
  const toggle = (tab) => {
    setActiveTab(activeTab === tab ? "" : tab);
  };

  useEffect(() => {
    if (!dntcallReg) {
      let oRequest = {
          communityId: UUID,
          languageId: languageId,
          contentId: 73,
        },
        getRegistrationQuestionsForDashboard = API.post(
          URL.getRegistrationQuestionsForDashboard,
          oRequest
        );

      getRegistrationQuestionsForDashboard.then(async (result) => {
        if (result) {
          let aRegQuestions = (result.data.data || []).map((e) => {
              return e.questionList[0];
            }),
            aOptions = [];
          computeRegistrationDD(aOptions, aRegQuestions);
          setaRegOptions(aOptions);
        }
      });
    }
  }, [UUID, languageId]);

  const getValue = (p_val) => {
    let aFinal = [];
    p_val.forEach((arr) => {
      let aVal = arr.map(({ value }) => value);
      aFinal.push(aVal);
    });
    return aFinal;
  };

  const optionsManipulation = (p_options) => {
    p_options.plotOptions = {
      column: {
        shadow: false,
        borderWidth: 0,
        dataLabels: {
          enabled: true,
          formatter: function () {
            // var pcnt =
            //   (this.y /
            //     this.series.data.map((p) => p.y).reduce((a, b) => a + b, 0)) *
            //   100;
            // pcnt = Math.round(pcnt * 1);
            // return isPercent.current ? pcnt + "%" : this.y;
           return this.y;
          },
        },
      },
    };
    p_options.tooltip = {
      formatter: function() {
        // return '<span style="color:{point.color}">{point.name}</span>: <b>'+this.y+'</b><br/>';
        //var pcnt = (this.y / this.points[0].series.data.map((p) => p.y).reduce((a, b) => a + b, 0)) * 100;
        // console.log("this.series", this, this.points[0].series.data)
         // pcnt = Math.round(pcnt * 1);
         // return (isPercent.current) ? `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${pcnt}</b><b>%</b><br/>` : `<span style="color:${this.points[0].color}">${this.points[0].key}</span>: <b>${this.y}</b><br/>`;
         return `<span style="color:${this.points[0].color}">${this.points[0].key} </span>: <b>${this.y}</b><br/>`;
      },
      shared: true
  }
    return p_options;
  };

  return (
    <Card className={`bg-darkblue border-0 ${className}`}>
      <CardBody>
        {showBtns && (
          <div className={`text-right my-2 mr-2 ${isDrill ? "" : "d-none"}`}>
            <>
              {moduleTrendData ? (
                <Button
                  variant="primary"
                  size="sm"
                  className="mx-2"
                  onClick={(e) => {
                    setisTrend(true);
                  }}
                >
                  <i className="fas fa-chart-line"></i>
                </Button>
              ) : null}
              {showModal ? (
                <Button
                  variant="primary"
                  size="sm"
                  className="mx-2"
                  onClick={toggleModal}
                >
                  {t("Data Export")}
                </Button>
              ) : null}
              <Button
                variant="primary"
                size="sm"
                className="mx-2"
                onClick={(e) => {
                  setisTrend(false);
                  isPercent.current = false;
                  setTimeout(function () {
                    toggleChartValues(false, refrs);
                  }, 1000);
                }}
              >
                #
              </Button>
              <Button
                variant="primary"
                className="mx-2"
                size="sm"
                onClick={(e) => {
                  setisTrend(false);
                  isPercent.current = true;
                  setTimeout(function () {
                    toggleChartValues(true, refrs);
                  }, 1000);
                }}
              >
                %
              </Button>
              {!hideDropdown && (
                <Cascader
                  options={aRegOptions}
                  style={{ textAlign: "left" }}
                  onChange={(e, op) => {
                    setregistrationOptions(op);
                    parentCallback(op.length ? op : null);
                  }}
                  multiple
                  maxTagCount="responsive"
                  value={getValue(registrationOptions)}
                  placeholder={t("Please Select")}
                  dropdownMenuColumnStyle={{
                    maxWidth: "250px",
                  }}
                />
              )}
            </>
            <OverlayTrigger
              placement="top"
              overlay={<Tooltip id={`tooltip-top`}>{tooltip}</Tooltip>}
            >
              <i className="fas fa-info-circle float-right ml-1"></i>
            </OverlayTrigger>
          </div>
        )}
        <div className="chart-wrapper">
          {options ? (
            isTrend ? (
              <HighchartsReact
                key={isTrend}
                highcharts={Highcharts}
                allowChartUpdate={true}
                options={moduleTrendData}
                ref={refrs}
              />

              // <PieChart
              //   key={isTrend}
              //   highcharts={Highcharts}
              //   allowChartUpdate={true}
              //   options={moduleTrendData}
              //   ref={refrs}
              // />
            ) : (
              <HighchartsReact
                key={isTrend}
                highcharts={Highcharts}
                allowChartUpdate={true}
                options={optionsManipulation(options)}
                ref={refrs}
                callback={callback}
              />
              // <PieChart
              //   key={isTrend}
              //   highcharts={Highcharts}
              //   allowChartUpdate={true}
              //   options={optionsManipulation(options)}
              //   ref={refrs}
              //   callback={callback}
              // />
            )
          ) : showLoading ? (
            <Alert variant="warning" className="text-center my-3">
              {t("Loading")}
            </Alert>
          ) : (
            <Alert variant="warning" className="text-center my-3">
              {t("Currently no data is available for this category")}
            </Alert>
          )}
        </div>
      </CardBody>
    </Card>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    languageId: selectedLang.languageId,
  };
};

export default connect(
  mapStateToProps,
  null
)(DrilldownChartComponentwithRegistration);
