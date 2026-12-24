import React, { useState, useEffect } from "react";
import { Route, Redirect, Switch, useLocation } from "react-router-dom";
import DashboardRoutes from "../../routes/dashboardroutes";
import { connect, useDispatch } from "react-redux";
import { db } from "../../services/firebase";
import { useIdleTimer } from "react-idle-timer";
import {
  cloningAvailable,
  setFilterFlag,
  setFilterData,
  setRaisedCaseLocation,
  setInboxDrawer,
} from "../../actions";
import { DashboardOverviewPageUtils } from "./Utils/DashboardOverviewPageUtils";
import { appRootUrl } from "../../config/runtime";

/* Lazy Loads */
const Header = React.lazy(() => import("../../components/header/header"));
const SideBar = React.lazy(() => import("../../components/sidebar/sidebar"));
const Loader = React.lazy(() => import("../../components/loaders/loader"));
const ToastMessage = React.lazy(() => import("./Toast"));

const DownloadOverviewPage = React.lazy(() => import("./DownloadOverviewPage"));

const DownloadOverviewPageSecond = React.lazy(() =>
  import("./DownloadOverviewPageSecond")
);
/*  */
// const MenuOrdering = ['Setup','Home','responsedashboard','Dashboard','charts','Linelist','Maps','Analytics','Translation'];
// const MenuOrdering = ['Setup','Home','responsedashboard','Dashboard','charts'];
/*  */
const Dashboard = ({
  communityData,
  cloningAvailable,
  setFilterFlag,
  setFilterData,
  setRaisedCaseLocation,
}) => {
  const [loading, setLoading] = useState(true);
  const [sideBarClass, setSideBarClass] = useState("");
  const [menus, setMenus] = useState([]);
  const [oRoutes, setoRoutes] = useState({});
  const [sToastMessage, setsToastMessage] = useState("");
  const [chatNotification, setchatNotification] = useState("");
  const [caseId, setcaseId] = useState(null);
  const [menuList, setMenuList] = useState([]);
  const location = useLocation();

  const dispatch = useDispatch();

  const onIdle = () => {
    localStorage.removeItem("community");
    localStorage.setItem("session-timed-out", true);
    DashboardOverviewPageUtils.removeCachedKeyFromLocalStorage();
    window.location.replace(appRootUrl());
  };

  const { getRemainingTime } = useIdleTimer({
    onIdle,
    // onActive,
    // onAction,
    timeout: 1800_000,
    throttle: 500,
  });

  useEffect(() => {
    const interval = setInterval(() => {
      Math.ceil(getRemainingTime() / 1000);
    }, 500);

    return () => {
      clearInterval(interval);
    };
  }, []);

  useEffect(() => {
    if (location && location.pathname) {
      switch (location.pathname) {
        case "/responsedashboard":
        case "/inbox":
          setFilterFlag(true);
          break;
        case "/overview":
        case "/dashboardoverview":
        case "/surveyindicators":
        case "/communitylinelist":
        case "/serviceindicators":
        case "/analytics":
        case "/facilitylinelist":
        case "/demographicprofile":
        case "/downloadoverviewpage":
        case "/operationaloverview":
          setFilterFlag(false);
          break;
        default:
          setFilterFlag(false);
      }
      localStorage.removeItem("selectedfilterreg");
      localStorage.removeItem("selectedfilterservice");
      localStorage.removeItem("selectedfilterregsurvey");
      // commeting below line because it clearing value whenever we click on Advance filter in line list page

      // setFilterData(null);
    }
  }, [location]);

  useEffect(() => {
    let UUID = communityData.communityId,
      chatroom = `${UUID}/case/`,
      my_db_ref = db?.ref(chatroom ? chatroom : ""),
      bFlag = false,
      ignoreItemsCases = true;
    let checkingOnceDbRef = my_db_ref?.once("value", function (snapshot) {
      ignoreItemsCases = false;
    });
    let checkingOnDbRef = my_db_ref?.on("child_added", function (snapShot) {
      // case raised

      if (!ignoreItemsCases) {
        setsToastMessage("Case has been raised.");
        let getLocation = snapShot.val();
        if (getLocation?.location) {
          const obj = {
            location: getLocation.location,
            communityid: getLocation.communityid,
            languageId: getLocation.languageid,
            caseId: getLocation.caseid,
            caseTitle: getLocation.casetitle,
          };
          setRaisedCaseLocation(obj);
        }
      }
    });
    let chatroom1 = `${UUID}/survey/`,
      ignoreItemsSurvey = true,
      my_db_ref1 = db?.ref(chatroom1);
    let checkingOnceDbRef1 = my_db_ref1?.once("value", function (snapshot) {
      ignoreItemsSurvey = false;
    });
    let checkingOnDbRef1 = my_db_ref1?.on("child_added", function (snapShot) {
      // case raised
      if (!ignoreItemsSurvey) {
        setsToastMessage("New survey has been submitted");
      }
    });

    let sChatRoomUrl = `${UUID}/admin/adminalert`;
    let checkOnDbRefsChatRoomUrl = db
      ?.ref(sChatRoomUrl)
      .on("value", (snapshot) => {
        let chats = [];
        snapshot.forEach((snap) => {
          var chatNode = {};
          chatNode = snap.val();
          chatNode.key = snap.key;
          chats.push(chatNode);
        });
        chats.sort(function (a, b) {
          return a.timestamp - b.timestamp;
        });
        let nLen = chats.length,
          oNode = chats[nLen - 1],
          nUserId = oNode ? oNode.userid : 0,
          sName = oNode && oNode.name ? oNode.name : "";
        if (bFlag && nUserId) {
          setchatNotification(sName || nUserId);
          setcaseId(null);
        }
        bFlag = true;
      });

    let sPeerChatRoom = `${UUID}/discussionboard/discussionalert`,
      bFirstTime = false;
    let checkOnDbRef = db?.ref(sPeerChatRoom).on("value", (snapshot) => {
      let chats = [];
      snapshot.forEach((snap) => {
        var chatNode = {};
        chatNode = snap.val();
        chatNode.key = snap.key;
        chats.push(chatNode);
      });
      chats.sort(function (a, b) {
        return a.timestamp - b.timestamp;
      });
      let nLen = chats.length,
        oNode = chats[nLen - 1],
        nUserId = oNode ? oNode.userid : 0,
        sName = oNode && oNode.name ? oNode.name : "",
        nCaseId = oNode && oNode.caseId ? oNode.caseId : "";
      if (bFirstTime && nUserId) {
        setchatNotification(sName || nUserId);
        setcaseId(nCaseId);
      }
      bFirstTime = true;
    });
    cloningAvailable();
  }, []);

  useEffect(() => {
    let dashboardSections = communityData.componentList.dashboardSections,
      aMenus = []; // keep empty (added Home fpor dev purpose);

    if (dashboardSections && dashboardSections.length) {
      let oRoutes = {};
      const CalcRecursive = (p_data) => {
        p_data.forEach(
          ({
            visible,
            componentType,
            label,
            name,
            childs,
            componentId,
            isactive,
          }) => {
            if (visible && isactive) {
              // oRoutes[label] = oRoutes[label] || true;
              if (!oRoutes[label]) {
                oRoutes[label] = { id: componentId, childs: [] };
              }
              // oRoutes[label] = (oRoutes[label] || []).concat(childs || []);
              oRoutes[label] = {
                id: componentId,
                childs: (oRoutes[label].childs || []).concat(childs || []),
              };
              if (componentType === "list" && childs && childs.length > 0) {
                CalcRecursive(childs);
              }
            }
          }
        );
      };
      CalcRecursive(dashboardSections);
      setoRoutes(oRoutes);
      dashboardSections.forEach((ele, idx) => {
        if (ele.visible && ele.isactive) {
          aMenus.push(ele);
        }
      });
    }
    /* dev purpose */
    /**HARDCODED THE SEQUENCE OF MENU IN SIDEBAR
     * NEED TO BE CHANGED LATER
     */
    // aMenus = MenuOrdering;
    /*  */
    setMenuList(aMenus);
    computeMenusList(aMenus);
  }, [communityData]);

  const testFunc = () => {};

  const getMenuRoutes = () => {
    let aMenuRoutes = [],
      isRedirectAvailable = false;
    DashboardRoutes.forEach((prop, key) => {
      if (!prop.multilevel && oRoutes[prop.displayName]) {
        if (prop.redirect) {
          isRedirectAvailable = true;
          aMenuRoutes.push(
            <Redirect from={prop.path} to={prop.to} key={key} />
          );
        } else {
          aMenuRoutes.push(
            <Route
              path={prop.path}
              render={() => (
                <prop.component
                  testFn={testFunc}
                  routeData={oRoutes[prop.displayName].childs}
                  componentId={oRoutes[prop.displayName].id}
                />
              )}
              key={key}
            />
          );
        }
      }
    });

    /* In case of Set up is disabled  */
    if (!isRedirectAvailable) {
      if (menuList) {
        aMenuRoutes.push(<Redirect from="/" to={`/${menuList[0].path}`} />);
      }
    }
    /*  */
    return aMenuRoutes;
  };

  const toggleSideBar = () => {
    let sClass = "";
    if (!sideBarClass) {
      sClass = window.innerWidth < 992 ? "open-sidebar" : "close-sidebar";
    } else {
      sClass =
        sideBarClass === "open-sidebar" ? "close-sidebar" : "open-sidebar";
    }

    if (sClass == "open-sidebar") {
      dispatch(setInboxDrawer(true));
    } else {
      dispatch(setInboxDrawer(false));
    }
    setSideBarClass(sClass);
  };

  const translationLoaded = (p_val) => {
    setLoading(p_val);
  };

  const computeMenusList = (aMenus) => {
    let i,
      j,
      aFinalRoutes = [];
    for (i in aMenus) {
      for (j in DashboardRoutes) {
        if (
          !DashboardRoutes[j].redirect &&
          DashboardRoutes[j].name === aMenus[i].label
        ) {
          let { name, componentType, childs, label } = aMenus[i];
          DashboardRoutes[j].displayName = label;
          DashboardRoutes[j].childs = childs;
          DashboardRoutes[j].multilevel = componentType === "list";
          /* HARDCODING ON HOME since not available in API */
          /* if(name === 'Home'){
						DashboardRoutes[j].multilevel = false;
					} */
          aFinalRoutes.push(DashboardRoutes[j]);
          break;
        }
      }
      if (aMenus.length === aFinalRoutes.length) {
        break;
      }
    }
    setMenus(aFinalRoutes);
  };

  const closeModal = () => {
    setsToastMessage("");
  };

  return (
    <div className="app header-fixed sidebar-fixed aside-menu-fixed sidebar-lg-show">
      <Loader isLoading={loading} />
      <Header
        toggleSideBar={toggleSideBar}
        translationLoaded={translationLoaded}
      />
      {!loading && (
        <div className="app-body">
          <SideBar menus={menus} className={sideBarClass} />
          <main className={`main ${sideBarClass}`}>
            <Switch>{getMenuRoutes()}</Switch>
          </main>
        </div>
      )}
      <ToastMessage Message={sToastMessage} closeModal={closeModal} />
      <ToastMessage
        Message={chatNotification}
        closeModal={() => setchatNotification("")}
        isChatNotofication={true}
        caseId={caseId}
      />
    </div>
  );
};
const mapStateToProps = ({ communityData }) => {
  return {
    communityData: communityData,
  };
};

export default connect(mapStateToProps, {
  cloningAvailable,
  setFilterFlag,
  setFilterData,
  setRaisedCaseLocation,
})(Dashboard);
