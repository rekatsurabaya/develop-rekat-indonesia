import React, {useEffect} from "react";
import { connect } from "react-redux";
// import Dashboardcomp from "./Dashboardcomp";
import MyRightsDashboard from "./MyRightsDashboard";
import Programdashboard from "./Programdashboard";
const Dashboardoverview = ({ UUID }) => {
  return (
    <>
      {UUID === "cdffd21706695921b986e1277255e599" ? (
        <MyRightsDashboard />
      ) : (
        <Programdashboard />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps, null)(Dashboardoverview);
