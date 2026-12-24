import React, { useEffect, useState } from "react";
import { NavLink } from "react-router-dom";
import { useTranslation } from "react-i18next";
import lsencryption from "../../services/lsencryption";
import programIcon from "../../assets/images/program.png";
import responseIcon from "../../assets/images/response.png";
import smartIcon from "../../assets/images/smartsetup.png";
import barChart from "../../assets/images/bar-chart.png";
import resDahboard from "../../assets/images/people.png";
import HomeGuideIcon from "./HomeGuideIcon";
const oHomeConfig = {
  "Response Dashboard": {
    image: responseIcon,
    path: "/inbox",
  },
  "Accountability Dashboard": {
    image: programIcon,
    path: "/indicatoroverview",
  },
  "Smart Set-Up": {
    image: smartIcon,
    path: "/setup",
  },
};

const Home = ({ routeData }) => {
  const [t] = useTranslation();
  const [menus, setMenus] = useState(null);
  useEffect(() => {
    let oParam = lsencryption.get("community"),
      oMenus = {
        "Program Dashboard": false,
        "MongoDb charts": false,
        "Response Dashboard": false,
        "Smart Set-Up": false,
      },
      oCom = oParam ? JSON.parse(lsencryption.get("community")) : oParam,
      oHome = (oCom.componentList.dashboardSections || []).filter(
        ({ name }) => name.toLowerCase() === "home"
      )[0],
      aChilds = oHome?.childs ? oHome.childs : [];
    aChilds.forEach(({ name, isactive, visible }) => {
      oMenus[name] = isactive && visible;
    });
    setMenus(oMenus);
  }, []);
  const renderCard = (p_data, p_text, pathName) => {
    let p_img = p_data,
      p_link = pathName;
    return (
      <NavLink to={p_link} style={styles.linkText}>
        <div className="card text-center">
          <div className="card-body" style={styles.cardColor}>
            <img
              src={p_img}
              className="img-fluid"
              style={styles.images}
              alt="Responsive"
            />
          </div>
          <div className="card-footer bg-dark text-uppercase font-weight-bold">
            {t(p_text)}
          </div>
        </div>
      </NavLink>
    );
  };

  return (
    <div className="d-flex homescreen">
      <div className="container-fluid">
        <div className="homeIcons" style={styles.iconTop}>
          {/* <HomeGuideIcon /> */}
        </div>
        <div
          className="row"
          style={{ marginTop: "1.5rem", marginBottom: "3rem" }}
        >
          <div className="col-6 m-auto">
            <p
              className="text-justify text-uppercase text-white text-center"
              style={{
                width: "77%",
                fontSize: "15px",
                fontWeight: "500",
                margin: "0 auto 15px",
              }}
            >
              {t(
                "A COMMUNITY ENGAGEMENT PLATFORM DESIGNED FOR MONITORING BARRIERS TO ACCESS AND FACILITATE DIALOGUES BETWEEN COMMUNITIES, CIVIL SOCIETY ORGANISATIONS AND THE NATIONAL PROGRAM"
              )}
            </p>
          </div>
        </div>
        <div className="row dashboard-boxes" style={styles.row}>
          {/* {
            routeData.map(({label,name,visible}) =>{
              return (
                <div className="col" key={name}>
                  {
                    visible ? renderCard(oHomeConfig[label],label) : null
                  }
                </div>
              )
            })
          } */}

          {menus && menus["Program Dashboard"] && (
            <div className="col">
              {renderCard(programIcon, "CLM Dashboard", "/clmdashboard")}
            </div>
          )}
          {menus && menus["MongoDb charts"] && (
            <div className="col">
              {renderCard(
                responseIcon,
                "Operational Dashboard",
                "/operationaloverview"
              )}
            </div>
          )}
          {menus && menus["Response Dashboard"] && (
            <div className="col">
              {renderCard(resDahboard, "Response Dashboard", "/responsedashboard")}
            </div>
          )}
          {menus && menus["Smart Set-Up"] && (
            <div className="col">
              {renderCard(smartIcon, "Smart Set-Up", "/setup")}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

const styles = {
  images: {
    maxHeight: "164px",
  },
  row: {
    alignItems: "flex-end",
  },
  iconTop: {
    marginTop: "25px",
    display: "flex",
    justifyContent: "end",
  },
  cardColor: {
    backgroundColor: "rgb(56 112 132 / 75%)",
  },
  linkText: {
    textDecoration: "none",
  },
};
export default Home;
