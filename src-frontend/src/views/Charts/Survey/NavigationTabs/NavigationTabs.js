import React, { useState } from "react";
import { Row, Col } from "react-bootstrap";
import { TabContent, Nav, NavItem, NavLink } from "reactstrap";
import ComputeTabPane from "../TabPane/TabPane";
import { useTranslation } from "react-i18next";

const NavigationTabs = ({ surveyList, location, globalLevelAdvanceFilter }) => {
  const [t] = useTranslation();
  const [activeTab, setactiveTab] = useState(
    surveyList.length > 0 ? surveyList[0].id : ""
  );

  return (
    <>
      <Row id="surveyWrapper">
        <Col sm="12" id="navigationTab">
          <Nav tabs fill>
            {surveyList.map((survery) => {
              return (
                <NavItem key={survery.id}>
                  <NavLink
                    onClick={() => setactiveTab(survery.id)}
                    className={`${activeTab === survery.id ? "active" : ""}`}
                  >
                    {t(survery.name)}
                  </NavLink>
                </NavItem>
              );
            })}
          </Nav>
        </Col>
        <Col sm="12" id="surveyheading" className="hide">
          {surveyList.map((survery) => {
            return activeTab === survery.id ? (
              <div id="surveyheadingText">{t(survery.name)}</div>
            ) : (
              ""
            );
          })}
        </Col>
        <Col sm="12" id="chartTab">
          <TabContent
            activeTab={activeTab}
            className="bg-transparent"
            id="tabContent"
          >
            {activeTab != "" ? (
              <ComputeTabPane
                surverId={activeTab}
                location={location}
                globalLevelAdvanceFilter={globalLevelAdvanceFilter}
              />
            ) : null}
          </TabContent>
        </Col>
      </Row>
    </>
  );
};
export default React.memo(NavigationTabs);
