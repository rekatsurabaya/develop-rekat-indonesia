import React from "react";
import { Alert } from "reactstrap";
import { useTranslation } from "react-i18next";
import { RotatingLines } from "react-loader-spinner";

function OverviewPageLoader({ isWidth = 20, isLoading }) {
  if (isLoading) {
    return (
      <div className="overview-spinner-loader">
        <RotatingLines
          strokeColor="#fff"
          strokeWidth="5"
          animationDuration="0.75"
          width={isWidth}
          visible={true}
        />
      </div>
    );
  } else {
    return null;
  }
}

export default OverviewPageLoader;
