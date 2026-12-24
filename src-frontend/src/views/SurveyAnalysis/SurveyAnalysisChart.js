import React, { useState } from "react";
import HighchartsReact from "highcharts-react-official";
import Highcharts from "highcharts";
import HighchartMore from "highcharts/highcharts-more";
// import { useTranslation } from "react-i18next";
import { Alert, Card } from "react-bootstrap";
require("highcharts/modules/exporting")(Highcharts);
HighchartMore(Highcharts);
// require("highcharts-grouped-categories")(Highcharts);

function SurveyAnalysisChart({ options, className = "", callback, refrs }) {
  if (options) {
    if (options.xAxis) options.xAxis.gridLineWidth = 0;
    if (options.yAxis) options.yAxis.gridLineWidth = 0;
    options.colors = ["#4D9DE0"];
  }

  // const [t] = useTranslation();

  return (
    <Card className={`bg-darkblue border-0 ${className}`}>
      <Card.Body>
        <div id="chart-wrapper" className="chart-wrapper">
          {options && options.series[0].data.length > 0 ? (
            <HighchartsReact
              highcharts={Highcharts}
              allowChartUpdate={true}
              containerProps={{ style: { width: "100%" } }}
              options={options}
              ref={refrs}
              callback={callback}
            />
          ) : (
            <div className="datamessage">
              <p>{options.title.text}</p>
              <Alert variant="warning" className="text-center my-3">
                {/* {t("Loading")} */}
                {"Data not availabel"}
              </Alert>
            </div>
          )}
        </div>
      </Card.Body>
    </Card>
  );
}

export default SurveyAnalysisChart;
