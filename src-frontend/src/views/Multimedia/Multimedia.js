import React, { useState } from "react";
import { TabContent, TabPane, Nav, NavItem, NavLink, Card } from "reactstrap";
import { Trans, useTranslation } from "react-i18next";
import MultimediaTabs from "./Image/ImageList";
import AudioList from "./Audio/AudioList";
import VideoList from "./Video/VideoList";

function Multimedia() {
  const [t] = useTranslation();

  const [activeTab, setactiveTab] = useState("image");
  const [navTab, setNavTab] = useState(["image", "audio", "video"]);

  return (
    <Card className="mediaWrapper">
      <Nav tabs fill className="mt-3">
        {navTab &&
          navTab.map((navItem, index) => {
            return (
              <>
                <NavItem key={index}>
                  <NavLink
                    onClick={() => setactiveTab(navItem)}
                    className={`${activeTab === navItem ? "active" : ""}`}
                  >
                    {t(navItem.toUpperCase())}
                  </NavLink>
                </NavItem>
              </>
            );
          })}
      </Nav>
      <TabContent
        activeTab={activeTab}
        className="bg-transparent activeTabContent"
      >
        <TabPane tabId={activeTab}>
          {activeTab === "image" ? (
            <MultimediaTabs tabName={activeTab} />
          ) : activeTab === "audio" ? (
            <AudioList tabName={activeTab} />
          ) : (
            activeTab === "video" && <VideoList tabName={activeTab} />
          )}
        </TabPane>

        {/* <TabPane tabId={activeTab}>
          {activeTab === "audio" && <AudioList tabName={activeTab} />}
        </TabPane>

        <TabPane tabId={activeTab}>
          {activeTab === "video" && <VideoList tabName={activeTab} />}
        </TabPane> */}
      </TabContent>
    </Card>
  );
}

export default Multimedia;
