import React, { useState } from "react";
import {
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
  Row,
  Col,
} from "reactstrap";
import ChartComponent from "../../components/highcharts/ChartComponent";
// import classnames from 'classnames';

const Indicatorsoverview = (props) => {
  const [activeTab, setActiveTab] = useState("4");

  const toggle = (tab) => {
    if (activeTab !== tab) {
      setActiveTab(tab);
      props.getChild(tab);
    }
  };
  const classnames = (p_val) => {
    return p_val === activeTab ? "active" : "";
  };

  if(!props.chartObj) {
    return null;
  }

  return (
    <>
      <Nav tabs>
        <NavItem>
          <NavLink
            className={`border-0 ${classnames("4")}`}
            onClick={() => {
              toggle("4");
            }}
          >
            Discrimination
          </NavLink>
        </NavItem>
        <NavItem>
          <NavLink
            className={`border-0 ${classnames("5")}`}
            onClick={() => {
              toggle("5");
            }}
          >
            Privacy
          </NavLink>
        </NavItem>
      </Nav>
      <TabContent activeTab={activeTab} className="border-0">
        <TabPane tabId="4">
          <Row>
            {props.chartObj.discrimination.length == 0 ?
              <h4 className="colorwhite">No Record Found</h4>
              : props.chartObj.discrimination.map((chartobj) => {
                return (
                  <Col sm="6">
                    <ChartComponent
                      options={chartobj}
                      className="h-300 overflow-auto"
                    />
                  </Col>
                );
            })}
          </Row>
        </TabPane>
        <TabPane tabId="5">
          <Row>
            {props.chartObj.privacy.length == 0 ?
              <h4 className="colorwhite">No Record Found</h4>
              : props.chartObj.privacy.map((chartobj) => {
                return (
                  <Col sm="6">
                    <ChartComponent
                      options={chartobj}
                      className="h-300 overflow-auto"
                    />
                  </Col>
                );
            })}
          </Row>
        </TabPane>
      </TabContent>
    </>
  );
};

export default Indicatorsoverview;
