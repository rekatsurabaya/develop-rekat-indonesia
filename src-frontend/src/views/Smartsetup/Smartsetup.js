import React, { useEffect, useState, Suspense, lazy } from "react";
import {
  TabContent,
  TabPane,
  Nav,
  NavItem,
  NavLink,
  Row,
  Col,
  Container,
} from "reactstrap";
import { useTranslation } from "react-i18next";
import { connect } from "react-redux";
import Joyride from "react-joyride";
import { setupdateTourguide } from "../../actions";
import Uploadsurvey from "./Upload/Uploadsurvey";
import Uploadservice from "./Upload/Uploadservice";
import { SourceMapping } from "./SourceMapping/SourceMapping";

const CommunitySetUp = lazy(() => import("./Communitysetup"));
const Appconfig = lazy(() => import("./Appconfig"));
const Nearme = lazy(() => import("../Smartsetup/Nearme/Nearme"));
const GetInvolvedContainer = lazy(() =>
  import("./GetInvolved/GetInvolvedContainer")
);
const GetInvolvedContainerClone = lazy(() =>
  import("./GetInvolved/GetInvolvedContainerClone")
);
const CMS = lazy(() => import("../Smartsetup/cms"));
const Publish = lazy(() => import("../Smartsetup/Publish"));
const CloneCommunity = lazy(() => import("./Clone"));
const ChannelType = lazy(() => import("./ChannelType"));
const Calendar = lazy(() => import("../Smartsetup/Calendar"));
const MobileTheme = lazy(() =>
  import("../Smartsetup/MobileThemeConfiguration")
);
const MongoDBChartsConfig = lazy(() => import("./MongoDBChartsConfig"));
const JIRAConfiguration = lazy(() => import("./JIRAConfiguration"));

function Smartsetup({
  communityData,
  routeData,
  updateTourguide,
  setupdateTourguide,
}) {
  const [t] = useTranslation();
  const [activeTab, setActiveTab] = useState("");
  const aChildRoutes = routeData.filter(
    ({ label }) => label.toLowerCase() === "setup"
  )[0];
  const [childComps, setChildComps] = useState(
    aChildRoutes ? aChildRoutes.childs || [] : []
  );
  const steps = [
    {
      target: ".CommunitySetup",
      content: "You can setup your community in the community setup section",
      disableBeacon: true,
    },
    {
      target: ".CloneData",
      content:
        "You can use the data setup option to setup your community using existing templates.",
    },
    {
      target: ".CMS",
      content:
        "You can configure you content using CMS section which will be seen in the application.",
    },
    {
      target: ".GetInvolved",
      content:
        "You can configure surveys and services in get involved section. You can also configure the onboarding section using get involved section.",
    },
    {
      target: ".GetAccess",
      content:
        "You can use the Get access section to add the locations of hospitals, testing centres, clinics etc.",
    },
    {
      target: ".ChannelAddition",
      content:
        "You can use the channel addition section to configure your social media channel, VAS Services and AI bot.",
    },
    {
      target: ".Communitydefaultlang",
      content:
        "You can add more languages to your application and dashboard using this option.",
    },
    {
      target: ".logo_show",
      content: "You can add your community logo using the logo option.",
    },
    {
      target: ".footerlogo",
      content:
        "You can add footer logo which will be visible in the application.",
    },
    {
      target: ".headerlogo",
      content:
        "You can add header logo which will be visible in the application.",
    },
    {
      target: ".backgroundlogo",
      content:
        "You can add background logo which will be visible in the application.",
    },
    {
      target: ".mobileappview",
      content:
        "Once you are done setting up your community you can view your community by clicking on Mobile app view option.",
    },
    {
      target: ".Reminder",
      content:
        "You can configure surveys and services in get involved section. You can also configure the onboarding section using get involved section.",
    },
  ];
  const [isTourOpens, setisTourOpens] = useState(false);
  //setisTourOpens(updateTourguide)
  useEffect(() => {
    if (updateTourguide) {
      setisTourOpens(updateTourguide);
    }
  }, [updateTourguide]);

  useEffect(() => {
    let aFinal = childComps.filter(
        ({ visible, isactive }) => visible && isactive
      ),
      sName = aFinal[0] ? aFinal[0].label : "";
    // sName = aFinal[6] ? aFinal[6].label : "";
    setChildComps(aFinal);
    setActiveTab(sName);
  }, []);

  /* useEffect(() => {
       
       }, [isTourOpens, customComps]);*/

  useEffect(() => {
    if (isTourOpens) {
      document.documentElement.style.overflowX = "inherit";
      document.documentElement.style.scrollBehavior = "inherit";
    } else {
      document.documentElement.style.overflowX = "hidden";
      document.documentElement.style.scrollBehavior = "smooth";
    }
  }, [isTourOpens]);

  const toggle = (p_tab) => {
    setActiveTab(p_tab);
  };
  const toggleActive = (p_tab) => {
    setActiveTab(p_tab);
    /*  if (this.props.community) {
             if (this.props.community.key_value_pairs) {
               let oSections = JSON.parse(this.props.community.key_value_pairs), aMenus = ['Setup'];
               let dashboardData = oSections.dashboard;
               for (let i in dashboardData) {
                 aMenus.push(dashboardData[i].value);
               }
               this.props.testFn(aMenus);
             }
           } */
  };
  const className = (p_tab) => {
    return p_tab === activeTab.replace(/ /g, "");
  };

  const callback = (data) => {
    const { action, index, type, status } = data;

    if (action == "close" || status == "finished" || status == "skipped") {
      setupdateTourguide(false);
      setisTourOpens(false);
    }
  };

  const getTabContent = (p_label, p_index) => {
    let sNextTab = childComps[p_index + 1] ? childComps[p_index + 1].label : "";
    let aChilds = childComps[p_index].childs || [],
      aComps = aChilds.filter(({ visible, isactive }) => visible && isactive);
    switch (p_label) {
      case "Dashboard Configuration":
        return <Appconfig goToNext={toggleActive} nextTab={sNextTab} />;
      case "Community Setup":
        return <CommunitySetUp goToNext={toggleActive} nextTab={sNextTab} />;
      case "Clone Data":
        return <CloneCommunity goToNext={toggleActive} nextTab={sNextTab} />;
      case "CMS":
        return (
          <CMS goToNext={toggleActive} nextTab={sNextTab} components={aComps} />
        );
      case "Get Involved":
        return (
          <GetInvolvedContainer configTab={toggleActive} components={aComps} />
        );
      case "Reminder":
        return (
          <GetInvolvedContainerClone
            configTab={toggleActive}
            components={aComps}
          />
        );
      case "Get Access":
        return <Nearme configTab={toggleActive} />;
      case "Channel Addition":
        return <ChannelType />;
      case "Publish":
        return <Publish />;
      case "Configure Calendar":
        return <Calendar />;
      case "ConfigureCalendar":
        return <Calendar />;
      case "Mobile Theme Configuration":
        return <MobileTheme />;
      case "MongoDB Charts Configuration":
        return <MongoDBChartsConfig />;
      case "JIRA Configuration":
        return <JIRAConfiguration />;
      case "Upload Survey":
        return <Uploadsurvey />;
      case "Upload Data":
        return <Uploadservice />;
      case "Source Mapping":
        return <SourceMapping />;

      default:
        return null;
    }
  };
  return (
    <>
      <Joyride
        onRequestClose={() => {
          setupdateTourguide(false);
          setisTourOpens(false);
        }}
        steps={steps}
        callback={callback}
        continuous={true}
        scrollToFirstStep={true}
        showProgress={true}
        showSkipButton={true}
        run={isTourOpens}
        styles={{
          options: {
            zIndex: 10000,
            primaryColor: "#2b3645",
          },
        }}
        tooltipOffset={30}
        disableScrolling="false"
      />
      <Container fluid className="my-4">
        <Row>
          <Col>
            <Nav tabs className="sstab smartsetuptab">
              {childComps.map(({ name, label, componentId }, index) => {
                return (
                  <NavItem
                    className={`${
                      className(label.replace(/ /g, "")) ? "active" : ""
                    }`}
                    key={componentId}
                  >
                    <NavLink
                      className={label.replace(/ /g, "")}
                      onClick={() => toggle(label)}
                    >
                      {t(label)}
                      {index !== 0 && <div className="nav-wedge"></div>}
                      <div className="nav-arrow"></div>
                    </NavLink>
                  </NavItem>
                );
              })}
            </Nav>
            <TabContent activeTab={activeTab} className="sstabcontent">
              <Suspense fallback={<div className="loading"></div>}>
                {childComps.map(({ name, label, componentId }, index) => {
                  return (
                    <TabPane tabId={label} key={componentId}>
                      <Row>
                        <Col
                          className={`clonedatatab uploadsewrvicestab ${
                            activeTab == "Source Mapping"
                              ? "bg-transparent"
                              : ""
                          }`}
                        >
                          {activeTab === label && getTabContent(label, index)}
                        </Col>
                      </Row>
                    </TabPane>
                  );
                })}
              </Suspense>
            </TabContent>
          </Col>
        </Row>
      </Container>
    </>
  );
}

const mapStateToProps = ({ communityData, updateTourguide }) => {
  return {
    communityData: communityData,
    languageId: 1,
    updateTourguide: updateTourguide,
  };
};
export default connect(mapStateToProps, { setupdateTourguide })(Smartsetup);
