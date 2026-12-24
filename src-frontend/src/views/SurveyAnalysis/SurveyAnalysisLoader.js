import React from "react";
import { RotatingLines } from "react-loader-spinner";

function SurveyAnalysisLoader({ isWidth = "20px" }) {
  return (
    <div className="drug-spinner-loader">
      <RotatingLines
        strokeColor="#36A98A"
        strokeWidth="5"
        animationDuration="0.75"
        width={isWidth}
        visible={true}
      />
    </div>
  );
}

export default SurveyAnalysisLoader;
