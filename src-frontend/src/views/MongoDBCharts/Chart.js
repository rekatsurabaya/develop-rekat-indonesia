import React, { useEffect, useRef, useState } from "react";
import ChartsEmbedSDK from "@mongodb-js/charts-embed-dom";
import { Col } from "react-bootstrap";
import { logError } from "../../helper/auth";

const Chart = ({ filter, chartId, height, width, baseURL }) => {
  const sdk = new ChartsEmbedSDK({
    baseUrl: baseURL,
  });
  const chartDiv = useRef(null);
  const [rendered, setRendered] = useState(false);
  const [chart] = useState(
    sdk.createChart({
      chartId: chartId,
      //   height: height,
      //   width: width,
      showAttribution: false,
      theme: "dark",
    })
  );

  useEffect(() => {
    chart
      .render(chartDiv.current)
      .then(() => setRendered(true))
      .catch((err) => {
        const errorObj = {
          component: "Chart",
          method: "chart",
          error: err,
        };
        logError(errorObj);
      });
  }, [chart]);

  /* useEffect(() => {
    if (rendered) {
      chart
        .setFilter(filter)
        .catch((err) => console.log("Error while filtering.", err));
    }
  }, [chart, filter, rendered]); */

  return (
    <Col
      sm={width}
      className="my-2"
      style={{ height: height }}
      ref={chartDiv}
    />
  );
};

export default Chart;
