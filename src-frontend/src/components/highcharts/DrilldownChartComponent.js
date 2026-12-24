import React, { useEffect, useState, useCallback } from "react";
import { connect } from "react-redux";
import API from "../../services";
import * as URL from "../../services/urls";
import HighchartsReact from "highcharts-react-official";
import Highcharts from "highcharts";
import { Card, CardBody } from "reactstrap";
import {
  Button,
  Dropdown,
  DropdownButton,
  OverlayTrigger,
  Tooltip,
} from "react-bootstrap";
require("highcharts/modules/exporting")(Highcharts);
const DrilldownChartComponent = ({
  options,
  className = "",
  callback,
  refrs,
  showBtns,
  toggleChartValues,
  UUID,
  languageId,
  parentCallback,
}) => {
  if (options && options.xAxis) {
    options.xAxis.gridLineWidth = 0;
    options.yAxis.gridLineWidth = 0;
    options.colors = ["#326D72"];
  }
  const [activeTab, setActiveTab] = useState([1, true]);
  const [dropdownDB, getDropdownDB] = useState({});
  const [selectedVal, getSelectedVal] = useState("Select");

  const toggle = (tab) => {
    // Dropdown selection
    if (activeTab[0] != tab) setActiveTab([tab, true]);
  };

  const renderDropdownlist = (data, parentID) => {
    let rows = Object.entries(data),
      queID = parentID;
    return (
      <>
        {rows.map((row) => (
          <Dropdown.Item
            onClick={() => selectValPass(queID, row[0], row[1])}
            value={row[1]}
            eventKey={row[0]}
          >
            {row[1]}
          </Dropdown.Item>
        ))}
      </>
    );
  };

  const selectValPass = (queID, rowId, rowText) => {
    getSelectedVal(rowText);
    parentCallback([queID, rowId]);
  };

  useEffect(() => {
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
        const DropdownDt = result.data.data;
        let filterDropdownDt = [];
        await DropdownDt.forEach((element) => {
          if (
            element.questionList[0].optionMap &&
            Object.keys(element.questionList[0].optionMap).length != 0
          ) {
            filterDropdownDt.push(element);
          }
        });

        getDropdownDB(result.data.data ? filterDropdownDt : {});
      }
    });
  }, [UUID, languageId]);

  return (
    <Card className={`bg-darkblue border-0 ${className}`}>
      <CardBody>
        {showBtns && (
          <div className="text-right my-2 mr-2">
            <Button
              variant="primary"
              size="sm"
              className="mx-2"
              onClick={(e) => toggleChartValues(false)}
            >
              #
            </Button>
            <Button
              variant="primary"
              // className="mx-2"
              size="sm"
              onClick={(e) => toggleChartValues(true)}
            >
              %
            </Button>
            <DropdownButton
              id="dropdown-basic-button"
              title={selectedVal}
              variant="secondary"
              style={{ display: "inline-block", marginLeft: "10px" }}
            >
              {dropdownDB &&
                dropdownDB.length > 0 &&
                dropdownDB.map((list) => (
                  <div>
                    <Dropdown.Header
                      title={list.questionList[0].sequenceId}
                      onClick={() => toggle(list.questionList[0].sequenceId)}
                    >
                      {list.questionList[0].name.includes("Key population")
                        ? "Key Popultion"
                        : list.questionList[0].name}
                    </Dropdown.Header>
                    <div
                      className={
                        activeTab[0] == list.questionList[0].sequenceId &&
                        activeTab[1]
                          ? ""
                          : "hide"
                      }
                      style={{ maxHeight: "125px", overflowY: "auto" }}
                    >
                      {renderDropdownlist(
                        list.questionList[0].optionMap,
                        list.questionList[0].questionId
                      )}
                    </div>
                  </div>
                ))}
            </DropdownButton>
            <OverlayTrigger
              placement="top"
              overlay={<Tooltip id={`tooltip-top`}>Details of tooltip</Tooltip>}
            >
              <i className="fas fa-info-circle float-left"></i>
            </OverlayTrigger>
          </div>
        )}
        <div className="chart-wrapper">
          <HighchartsReact
            highcharts={Highcharts}
            allowChartUpdate={true}
            options={options}
            ref={refrs}
            callback={callback}
          />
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

export default connect(mapStateToProps, null)(DrilldownChartComponent);
