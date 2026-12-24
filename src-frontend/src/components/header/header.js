import React, { useState, useEffect } from "react";
import { Link, useLocation } from "react-router-dom";
import {
  Button,
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
} from "reactstrap";
import { Trans } from "react-i18next";
import i18n from "../core/i18n";
import minimizedlogo from "../../assets/images/sygnet.svg";
import useHeader from "./useHeader";
import API from "../../services";
import { getTranslationsByCommunityId } from "../../services/urls";
import { connect, useDispatch, useSelector } from "react-redux";
import {
  setLanguageSelected,
  setupdateTourguide,
  setDownloadFunction,
  setImageURL,
} from "../../actions";
import { baseUrl } from "../../services/urls";
import { appRootUrl } from "../../config/runtime";
import lsencryption from "../../services/lsencryption";
import FeedbackModal from "../feedback/FeedbackModal";
import * as URL from "../../services/urls";
import imgurl from "../../assets/images/imgurl";
import { headerUtils } from "../../services/HeaderUtil";
import PdfLoader from "../loaders/PdfLoader";
import { useTranslation } from "react-i18next";
import { showAlert } from "../core/errorhandling";
import { DashboardOverviewPageUtils } from "../../views/Dashboard/Utils/DashboardOverviewPageUtils";
import { logError } from "../../helper/auth";
import { RotatingLines } from "react-loader-spinner";
import { OverlayTrigger, Tooltip } from "react-bootstrap";
import { saveAs } from "file-saver";
// import user_stats from "./user_stats.json";

const Header = ({
  toggleSideBar,
  translationLoaded,
  communityData,
  setLanguageSelected,
  setupdateTourguide,
  roleName,
  languageId,
  roleId,
}) => {
  const { oRet, projectLogo, projectName, languageList, sUUid, pathName } =
    useHeader(communityData);
  const [t] = useTranslation();
  const [isLangDropdownOpen, setIsLangDropdownOpen] = useState(false);
  const [isDownloadExcelOpen, setIsDownloadExcelOpen] = useState(false);
  const [selectedLang, setSelectedLang] = useState(oRet);
  const [addQuestionModal, setaddQuestionModal] = useState(false);
  const [jiraConfigurationFlag, setJIRAConfigurationFlag] = useState(false);
  const [loading, setLoading] = useState(false);
  const [themeClass, setThemeClass] = useState("fa-moon");
  const [isInitialRender, setIsInitialRender] = useState(true);
  const [serviceId, setserviceId] = useState(null);
  const [surveyId, setsurveyId] = useState(null);
  const [downloadPdf, setDownloadPdf] = useState(false);
  const [mobileOption, setMobileOption] = useState(false);
  const location = useLocation();
  const dispatch = useDispatch();
  const buttonLoader = useSelector((state) => state.imageUrls);
  const download = useSelector((state) => state.donwloadClmPdf);
  const allComponentLoaded = useSelector((state) => state.checkAllChartLoaded);

  const renderTooltip = (props) => (
    <Tooltip id="button-tooltip" {...props}>
      {props}
    </Tooltip>
  );

  useEffect(() => {
    API.post(URL.getJiraFeeedbackForCommunity, { communityId: sUUid })
      .then((res) => {
        setJIRAConfigurationFlag(res.data.data);
      })
      .catch((e) => {
        console.log(e);
      });
  }, [sUUid]);

  useEffect(() => {
    let setDefaultLangInRedux = JSON.parse(
      localStorage.getItem("LANGUAGE_SELECTED")
    );
    setLanguageSelected(setDefaultLangInRedux);
    setSelectedLang(setDefaultLangInRedux);
    setIsInitialRender(false);
  }, []);

  useEffect(() => {
    if (!isInitialRender) {
      loadTranlations();
    }
  }, [selectedLang]);

  useEffect(() => {
    if (download && allComponentLoaded) {
      setDownloadPdf(download);
    }
  }, [download, allComponentLoaded]);

  const isInterventionsPage = location.pathname === "/interventions";

  //   const getUserStats=()=>{
  //     Object.keys(user_stats).forEach((ele) => {
  //       console.log("response ele>>", ele[0], sUUid)
  //       if (user_stats[0][sUUid]) {
  //         let totaldownloadsCount = user_stats[0][sUUid].totaldownloads;
  //         let totalpeopleengagedCount = user_stats[0][sUUid].totalpeopleengaged;
  //         dispatch(setTotalAppDownloads(totaldownloadsCount));
  //         dispatch(setTotalPeopleEngaged(totalpeopleengagedCount));
  //         console.log("response If yess>>", totalpeopleengagedCount)
  //       }
  //       else{
  //         console.log("response Else yess>>", user_stats[0][sUUid])
  //       }
  //   });
  // }

  const TogglemobileOptions = () => {
    setMobileOption((prev) => !prev);
  };

  const toggleTheme = (themeType) => {
    if (themeType == "fa-moon") {
      document.getElementsByTagName("body")[0].attributes[0].value =
        "darkorange";

      setThemeClass("fa-sun");
    } else {
      document.getElementsByTagName("body")[0].attributes[0].value = "darkblue";

      setThemeClass("fa-moon");
    }
  };

  const toggleSideMenu = (e) => {
    e.preventDefault();
    e.stopPropagation();
    toggleSideBar(e);
  };

  const languageToggle = () => {
    setIsLangDropdownOpen((prev) => !prev);
  };

  const downloadExcelToggle = () => {
    setIsDownloadExcelOpen((prev) => !prev);
  };

  const loadTranlations = () => {
    translationLoaded(true);
    let oRequest = {
      communityId: sUUid,
      languageId: selectedLang.languageId,
      labelType: "Dashboard",
    };
    API.post(getTranslationsByCommunityId, oRequest)
      .then(({ data }) => {
        let oData = data.data,
          oTranslation = oData.label ? oData.label : {};

        i18n.addResources(selectedLang.locale, "translation", oTranslation);
        i18n.changeLanguage(selectedLang.locale);
        translationLoaded(false);
      })
      .catch((err) => {
        translationLoaded(false);
      });
  };

  const handleLogout = () => {
    localStorage.removeItem("community");
    DashboardOverviewPageUtils.removeCachedKeyFromLocalStorage();
    window.location.replace(appRootUrl());
  };

  const handleLanguageChange = (p_val) => {
    if (selectedLang.locale !== p_val.locale) {
      DashboardOverviewPageUtils.removeCachedKeyFromLocalStorage();
      localStorage.setItem("LANGUAGE_SELECTED", JSON.stringify(p_val));
      setSelectedLang(p_val);
      setLanguageSelected(
        JSON.parse(localStorage.getItem("LANGUAGE_SELECTED"))
      );
    }
  };

  const TourGuide = () => {
    setupdateTourguide(true);
  };

  const apkclick = () => {
    var url = lsencryption.get("communityMobileUrl");
    if (
      url == null ||
      url == " " ||
      url == "" ||
      url == "undefined" ||
      url == "null"
    ) {
      window.open(`${baseUrl}/product/nextgenapp?comunityId=${sUUid}`);
    } else {
      window.open(url);
    }
  };

  const existingDashboardclick = () => {
    window.open(`${baseUrl}/uatdashbord/`);
  };

  const toggleQuestionModal = (e) => {
    setaddQuestionModal((prev) => !prev);
  };

  const initiateDownloadPdf = (e) => {
    e.stopPropagation();
    setLoading(true);
    headerUtils.downloadAsPdfWithFilter(stopDownloadPdf);
    dispatch(setImageURL(false));
  };

  const initiateSurevyPdf = (e) => {
    e.stopPropagation();
    setLoading(true);
    headerUtils.downloadSurveyPDF(stopDownloadPdf);
  };

  const stopDownloadPdf = (loadingFlag) => {
    setLoading(loadingFlag);
  };

  const downloadSurveyExcel = () => {
    setLoading(true);
    let oRequest = {
      communityId: sUUid,
      roleType:
        roleName === "DS-TB" || roleName === "MDR-TB"
          ? [roleName]
          : ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      languageId,
      scheduledFlag: true,
      surveyId,
      roleId: roleId,
    };

    // check if byte array empty then show message file not available
    API.post(URL.surveyExcelGeneration, oRequest)
      .then((res) => {
        let communitylinelistExcelContent = res.data.data.fileData;
        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],
          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );
        let name = "";
        // if (flag) {
        //   name = "Service_" + getPreviousDay() + ".xlsx";
        // } else {
        //   name = "Service_" + new Date().toLocaleString() + ".xlsx";
        // }

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "Survey_" + new Date().toLocaleString() + ".xlsx";
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  function getPreviousDay(date = new Date()) {
    const previous = new Date(date.getTime());
    previous.setDate(date.getDate() - 1);

    return previous.toLocaleString();
  }
  // Function to convert base 64 API into string
  const base64ToUint8Array = (string) => {
    let raw = window.atob(string);
    let rawLength = raw.length;
    let array = new Uint8Array(new ArrayBuffer(rawLength));
    for (var i = 0; i < rawLength; i += 1) {
      array[i] = raw.charCodeAt(i);
    }
    return array;
  };

  const downloadReportExcel = () => {
    setLoading(true);

    let oRequest = {
      communityId: sUUid,
      languageId: selectedLang.languageId,
      scheduledFlag: true,
      roleId: roleId,
    };
    API.post(URL.ReportLineListExcelGeneration, oRequest).then((res) => {
      let reportlinelistExcelContent = res.data.data.fileData;
      const fileBlob = new Blob(
        [base64ToUint8Array(reportlinelistExcelContent)],
        {
          type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        }
      );

      let objectURL = URL.createObjectURL(fileBlob);
      const exportLinkElement = document.createElement("a");
      exportLinkElement.hidden = true;
      exportLinkElement.download =
        "ReportLineList_" + new Date().toLocaleString() + ".xlsx";
      exportLinkElement.href = objectURL;
      exportLinkElement.text = "Downloading...";

      document.body.appendChild(exportLinkElement);
      exportLinkElement.click();

      URL.revokeObjectURL(objectURL);
      exportLinkElement.remove();

      setLoading(false);
    });
  };

  const downloadExcelData = (url, pageName, fileName) => {
    setLoading(true);
    let oRequest;

    oRequest = {
      communityId: sUUid,
      scheduledFlag: true,
    };

    if (pageName == "repoststatistics") {
      oRequest = {
        communityId: sUUid,
        scheduledFlag: false,
        roleType: ["Admin", "Health Worker", "SuperAdmin"],
      };
    }
    API.post(url, oRequest)
      .then((res) => res.data.data.fileData)
      .then((userActivityExcelContent) => {
        const fileBlob = new Blob(
          [base64ToUint8Array(userActivityExcelContent)],
          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );

        const objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");

        exportLinkElement.hidden = true;
        exportLinkElement.download =
          fileName + new Date().toLocaleString() + ".xlsx";
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "Downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();

        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  };

  const downloadCommunityExcel = () => {
    setLoading(true);
    let oRequest = {
      communityId: sUUid,
      roleType:
        communityData.roleName === "DS-TB" ||
        communityData.roleName === "MDR-TB"
          ? [communityData.roleName]
          : ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      languageId: selectedLang.languageId,
      scheduledFlag: true,
      roleId: roleId,
    };

    API.post(URL.CommunityLineListExcelGeneration, oRequest)
      .then((res) => {
        let communitylinelistExcelContent = res.data.data.fileData;

        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],
          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "Communitylinelist_" + new Date().toLocaleString() + ".xlsx";
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();
        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
        const errorObj = {
          component: "header",
          method: "downloadCommunityExcel",
          error,
        };
        logError(errorObj);
      });
  };

  const downloadFacilityExcel = () => {
    setLoading(true);
    let oRequest = {
      communityId: sUUid,
      scheduledFlag: true,
      languageId: languageId,
    };
    API.post(URL.FacilityLineListExcelGeneration, oRequest)
      .then((res) => {
        let communitylinelistExcelContent = res.data.data.fileData;
        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],
          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "Facility_" + new Date().toLocaleString() + ".xlsx";
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();

        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
        const errorObj = {
          component: "header",
          method: "downloadFacilityExcel",
          error: error,
        };
        logError(errorObj);
      });
  };

  const downloadDistrictExcel = () => {
    setLoading(true);
    let oRequest = { communityId: sUUid };
    API.post(URL.DistrictLineListExcelGeneration, oRequest)
      .then((res) => {
        let communitylinelistExcelContent = res.data.data.fileData;
        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],
          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "District" + new Date().toLocaleString() + ".xlsx";
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();

        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
        const errorObj = {
          component: "header",
          method: "downloadDistrictExcel",
          error: error,
        };
        logError(errorObj);
      });
  };

  const downloadServiceExcel = (flag = true) => {
    setLoading(true);
    let oRequest = {
      communityId: sUUid,
      roleType:
        roleName === "DS-TB" || roleName === "MDR-TB"
          ? [roleName]
          : ["Applicant", "GuestUser", "DS-TB", "MDR-TB"],
      languageId: languageId,
      scheduledFlag: true,
      serviceId: serviceId,
      roleId: roleId,
    };

    // check if byte array empty then show message file not available
    API.post(URL.serviceExcelGeneration, oRequest)
      .then((res) => {
        let communitylinelistExcelContent = res.data.data.fileData;
        const fileBlob = new Blob(
          [base64ToUint8Array(communitylinelistExcelContent)],
          {
            type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
          }
        );

        let name = "";
        if (flag) {
          name =
            `${isInterventionsPage ? "GetInvolved_" : "Service_"}` +
            getPreviousDay() +
            ".xlsx";
        } else {
          name =
            `${isInterventionsPage ? "GetInvolved_" : "Service_"}` +
            new Date().toLocaleString() +
            ".xlsx";
        }

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download = name;
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };
  return (
    <>
      <PdfLoader isLoading={loading} />
      <header className="app-header navbar border-0" style={styles.header}>
        <button
          className="navbar-toggler sidebar-toggler d-lg-none mr-auto"
          type="button"
          data-toggle="sidebar-show"
          onClick={toggleSideMenu}
        >
          <span className="navbar-toggler-icon"></span>
        </button>

        <Link to="/dashboard" className="navbar-brand">
          <img
            className="navbar-brand-full"
            src={imgurl.laport}
            height="52"
            alt="CoreUI Logo"
          />
          {/* <span className="project-title" style={styles.title}>
          <span className="project-title hideMobileTablet" style={styles.title}>
            {projectName}
          </span> */}
          <img
            className="navbar-brand-minimized"
            src={minimizedlogo}
            width="30"
            height="30"
            alt="CoreUI Logo"
          />
        </Link>

        <button
          className="navbar-toggler sidebar-toggler d-md-down-none ml-2"
          type="button"
          data-toggle="sidebar-lg-show"
          onClick={toggleSideMenu}
        >
          <span className="navbar-toggler-icon"></span>
        </button>

        <img className="navbar-brand-full m-auto" src={""} height="52" />

        {pathName.pathname == "/setup" ? (
          <Button
            outline
            color="light"
            className="mr-3"
            onClick={() => TourGuide()}
          >
            <Trans>Tour Guide</Trans>
          </Button>
        ) : (
          ""
        )}

        {/* <Button className="mr-3 theme-color-btn"><i className="fas fa-adjust"></i></Button> */}
        {/* <Button
                outline
                color="light"
                className="mr-3"
                onClick={(e) => existingDashboardclick()}
            >
                <Trans>Visit Existing Dashboard</Trans>
            </Button> */}
        {/* <Button
          outline
          color="light"
          className="mr-3 mobileappview"
          onClick={(e) => apkclick()}
        >
          <Trans>Mobile App View</Trans>
        </Button> */}

        {jiraConfigurationFlag && (
          //{updateNavbar != null && updateNavbar[0].feedbackDesktopFlag && (
          <Button
            outline
            color="light"
            className="mr-3 mobileappview feedbackBtn"
            onClick={(e) => toggleQuestionModal()}
          >
            <Trans>Feedback</Trans>
          </Button>
        )}
        {addQuestionModal && (
          <FeedbackModal
            isOpen={addQuestionModal}
            toggleModal={toggleQuestionModal}
            ismodalClosed={toggleQuestionModal}
            UUID={sUUid}
          />
        )}

        {/* {pageFilterFlag && (
          <Button
            outline
            color="light"
            className={filterAppliedFlag ? "filterapplied mr-3 filterBtn" : "mr-3 filterBtn"}
            onClick={(e) => toggleModal()}
          >
            <i className={`nav-icon fa fa-filter`}></i>
            <Trans>Filters</Trans>
          </Button>
        )} */}

        <Dropdown
          isOpen={isLangDropdownOpen}
          toggle={languageToggle}
          className=" mr-3 langDropdown"
        >
          <DropdownToggle caret outline color="light">
            <span>
              <img
                src={require("../../assets/images/translateicon.svg")}
                alt="gallary"
                className="langimg"
              />
            </span>
            <span className="hideMobileTablet">
              {selectedLang?.languageName}
            </span>
          </DropdownToggle>
          <DropdownMenu>
            {languageList.map((ele, ind) => (
              <DropdownItem
                key={ind}
                onClick={(e) => handleLanguageChange(ele)}
              >
                {ele.languageName}
              </DropdownItem>
            ))}
          </DropdownMenu>
          {window.location.pathname.substring(
            window.location.pathname.lastIndexOf("/") + 1
          ) == "advanceoverview" ||
          window.location.pathname.substring(
            window.location.pathname.lastIndexOf("/") + 1
          ) == "clmdashboard" ? (
            <OverlayTrigger
              placement="bottom"
              delay={{ show: 250, hide: 400 }}
              overlay={renderTooltip(
                t("Scroll to the bottom to generate complete report.")
              )}
            >
              <Button
                className={"dlreportbtn hideMobileTablet"}
                onClick={initiateDownloadPdf}
                // disabled={buttonLoader ? true : false}
                disabled={!downloadPdf ? true : false}
              >
                {downloadPdf ? (
                  <i className="fas fa-cloud-download-alt"></i>
                ) : (
                  <span className="reportLoder">
                    <RotatingLines
                      strokeColor="#000"
                      strokeWidth="5"
                      animationDuration="0.75"
                      width={15}
                      visible={true}
                    />
                  </span>
                )}

                <span>{t("Download Report")}</span>
              </Button>
            </OverlayTrigger>
          ) : window.location.pathname.substring(
              window.location.pathname.lastIndexOf("/") + 1
            ) == "surveyindicators" ? (
            <Button
              className="dlreportbtn hideMobileTablet"
              onClick={initiateSurevyPdf}
              disabled={buttonLoader ? true : false}
            >
              <i className="fas fa-cloud-download-alt"></i>
              <span>{t("Download Report")}</span>
            </Button>
          ) : (
            ""
          )}

          {window.location.pathname.substring(
            window.location.pathname.lastIndexOf("/") + 1
          ) == "attentancereport" ? (
            <Button
              className="dlreportbtn hideMobileTablet"
              onClick={() =>
                downloadExcelData(
                  URL.userActivityExcelGeneration,
                  "attendanceReport",
                  "Attendance Data"
                )
              }
              disabled={buttonLoader ? true : false}
            >
              <i className="fas fa-file-download mr-2"></i>
              <span>{t("Download Excel")}</span>
            </Button>
          ) : (
            ""
          )}

          {window.location.pathname.substring(
            window.location.pathname.lastIndexOf("/") + 1
          ) == "reportstatistics" ? (
            <Button
              className="dlreportbtn hideMobileTablet"
              onClick={() =>
                downloadExcelData(
                  URL.assistedUserExcelGeneration,
                  "repoststatistics",
                  "Report Statistics"
                )
              }
              disabled={buttonLoader ? true : false}
            >
              <i className="fas fa-file-download mr-2"></i>
              <span>{t("Download Excel")}</span>
            </Button>
          ) : (
            ""
          )}
        </Dropdown>

        {location.pathname === "/communitylinelist" && (
          <Dropdown
            isOpen={isDownloadExcelOpen}
            toggle={downloadExcelToggle}
            className=" mr-3 "
          >
            <DropdownToggle caret outline className="download-excel">
              <i className="fas fa-file-download mr-2"></i>
              <span>{t("Download Excel")}</span>
            </DropdownToggle>
            <DropdownMenu className="dlreportbtn">
              <DropdownItem
                key={"ReportLineList"}
                onClick={downloadReportExcel}
              >
                {t("Report Line List")}
              </DropdownItem>
              <DropdownItem
                key={"CommunityLineList"}
                onClick={downloadCommunityExcel}
              >
                {t("Community Line List")}
              </DropdownItem>
              <DropdownItem
                key={"FaciltiyLineList"}
                onClick={downloadFacilityExcel}
              >
                {t("Faciltiy Line List")}
              </DropdownItem>
              <DropdownItem
                key={"DistrictLineList"}
                onClick={downloadDistrictExcel}
              >
                {t("District Line List")}
              </DropdownItem>
            </DropdownMenu>
          </Dropdown>
        )}

        {(location.pathname === "/analytics" || isInterventionsPage) && (
          <Dropdown
            isOpen={isDownloadExcelOpen}
            toggle={downloadExcelToggle}
            className=" mr-3 "
          >
            <DropdownToggle caret outline className="download-excel">
              <i className="fas fa-file-download mr-2"></i>
              {t("Download Excel")}
            </DropdownToggle>
            <DropdownMenu className="dlreportbtn">
              <DropdownItem key={"Service"} onClick={downloadServiceExcel}>
                {isInterventionsPage ? t("Get Involved") : t("Service")}
              </DropdownItem>
              <DropdownItem key={"Survey"} onClick={downloadSurveyExcel}>
                {t("Survey")}
              </DropdownItem>
            </DropdownMenu>
          </Dropdown>
        )}
        <Button
          outline
          color="light"
          className="mr-3 logoutBtn hideMobileTablet"
          onClick={handleLogout}
        >
          <Trans>
            <i className="fas fa-sign-out-alt"></i> {t("Logout")}
          </Trans>
        </Button>

        {/* Dropdown for mobile device */}

        <Dropdown
          isOpen={mobileOption}
          toggle={TogglemobileOptions}
          className=" mr-3 langDropdown mobileDropdown"
        >
          <DropdownToggle caret outline color="light">
            <span>
              <i class="fa fa-tasks" aria-hidden="true"></i>
            </span>
            {/* {selectedLang.languageName} */}
          </DropdownToggle>
          <DropdownMenu>
            {window.location.pathname.substring(
              window.location.pathname.lastIndexOf("/") + 1
            ) == "advanceoverview" ||
            window.location.pathname.substring(
              window.location.pathname.lastIndexOf("/") + 1
            ) == "clmdashboard" ? (
              <DropdownItem>
                <OverlayTrigger
                  placement="bottom"
                  delay={{ show: 250, hide: 400 }}
                  overlay={renderTooltip(
                    t("Scroll to the bottom to generate complete report.")
                  )}
                >
                  <Button
                    className={"dlreportbtn"}
                    onClick={initiateDownloadPdf}
                    // disabled={buttonLoader ? true : false}
                    disabled={!downloadPdf ? true : false}
                  >
                    {downloadPdf ? (
                      <i className="fas fa-cloud-download-alt"></i>
                    ) : (
                      <span className="reportLoder">
                        <RotatingLines
                          strokeColor="#000"
                          strokeWidth="5"
                          animationDuration="0.75"
                          width={15}
                          visible={true}
                        />
                      </span>
                    )}

                    <span>{t("Download Report")}</span>
                  </Button>
                </OverlayTrigger>
              </DropdownItem>
            ) : window.location.pathname.substring(
                window.location.pathname.lastIndexOf("/") + 1
              ) == "surveyindicators" ? (
              <DropdownItem>
                <Button
                  className="dlreportbtn"
                  onClick={initiateSurevyPdf}
                  disabled={buttonLoader ? true : false}
                >
                  <i className="fas fa-cloud-download-alt"></i>
                  <span>{t("Download Report")}</span>
                </Button>
              </DropdownItem>
            ) : (
              ""
            )}

            <DropdownItem onClick={() => handleLogout()}>
              <Trans>
                <i className="fas fa-sign-out-alt"></i> {t("Logout")}
              </Trans>
            </DropdownItem>
          </DropdownMenu>
        </Dropdown>

        {sUUid ? (
          <i
            className={`fa ${themeClass} mx-3 color-white`}
            aria-hidden="true"
            onClick={() => toggleTheme(themeClass)}
          ></i>
        ) : (
          ""
        )}
      </header>
    </>
  );
};

const styles = {
  header: {
    background: "#61A6BF",
  },
  title: {
    color: "white",
  },
};

const mapStateToProps = ({
  communityData,
  updateNavbar,
  pageFilterFlag,
  setDownloadPdf,
  selectedLang,
}) => {
  return {
    languageId: selectedLang ? selectedLang.languageId : 1,
    roleName: communityData.roleName ? communityData.roleName : "",
    communityData: communityData,
    UUID: communityData.communityId,
    updateNavbar: updateNavbar,
    pageFilterFlag: pageFilterFlag,
    downloadData: setDownloadPdf,
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};
export default connect(mapStateToProps, {
  setLanguageSelected,
  setupdateTourguide,
  setDownloadFunction,
})(Header);
