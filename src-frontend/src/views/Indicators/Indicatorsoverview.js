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
  const [activeTab, setActiveTab] = useState("0");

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
            className={`border-0 ${classnames("0")}`}
            onClick={() => {
              toggle("0");
            }}
          >
            Availability
          </NavLink>
          <div className="nav-wedge"></div>
          <div className="nav-arrow"></div>
        </NavItem>
        <NavItem>
          <NavLink
            className={`border-0 ${classnames("1")}`}
            onClick={() => {
              toggle("1");
            }}
          >
            Accessibility
          </NavLink>
        </NavItem>
        <NavItem>
          <NavLink
            className={` border-0 ${classnames("2")}`}
            onClick={() => {
              toggle("2");
            }}
          >
            Acceptibility
          </NavLink>
        </NavItem>
        <NavItem>
          <NavLink
            className={`border-0 ${classnames("3")}`}
            onClick={() => {
              toggle("3");
            }}
          >
            Quality
          </NavLink>
        </NavItem>
        {/* <NavItem>
          <NavLink
            className={`border-0 ${classnames("4")}`}
            onClick={() => {
              toggle("4");
            }}
          >
            Stigma
          </NavLink>
        </NavItem> */}
        {/* <NavItem>
          <NavLink
            className={`border-0 ${classnames("5")}`}
            onClick={() => {
              toggle("5");
            }}
          >
            Privacy
          </NavLink>
        </NavItem> */}
      </Nav>
      <TabContent activeTab={activeTab} className="border-0">
        <TabPane tabId="0">
          <Row>
            {props.chartObj.availability.length == 0 ?
              <h4 className="colorwhite">No Record Found</h4>
              : props.chartObj.availability.map((chartobj,index) => {
              return (
                <Col sm="6" key={index}>
                  <ChartComponent
                    options={chartobj}
                    className="h-300 overflow-auto"
                  />
                </Col>
              );
            })}
          </Row>
        </TabPane>
        <TabPane tabId="1">
          <Row>
            {props.chartObj.accessibility.length == 0 ?
              <h4 className="colorwhite">No Record Found</h4>
              : props.chartObj.accessibility.map((chartobj,index) => {
              return (
                <Col sm="6" key={index}>
                  <ChartComponent
                    options={chartobj}
                    className="h-300 overflow-auto"
                  />
                </Col>
              );
            })}
          </Row>
        </TabPane>
        <TabPane tabId="2">
          <Row>
            {props.chartObj.acceptibility.length == 0 ?
              <h4 className="colorwhite">No Record Found</h4>
              : props.chartObj.acceptibility.map((chartobj,index) => {
              return (
                <Col sm="6" key={index}>
                  <ChartComponent
                    options={chartobj}
                    className="h-300 overflow-auto"
                  />
                </Col>
              );
            })}
          </Row>
        </TabPane>
        <TabPane tabId="3">
          <Row>
            {props.chartObj.quality.length == 0 ?
              <h4 className="colorwhite">No Record Found</h4>
              : props.chartObj.quality.map((chartobj) => {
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
        {/* <TabPane tabId="4">
          <Row>
            {props.chartObj.stigma.length == 0 ?
              <h4 className="colorwhite">No Record Found</h4>
              : props.chartObj.stigma.map((chartobj) => {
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
        </TabPane> */}
        {/* <TabPane tabId="5">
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
        </TabPane> */}
      </TabContent>
    </>
  );
};

export default Indicatorsoverview;
