import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import Select from "react-select";
import { Trans, useTranslation } from "react-i18next";
import { Form, Button, Row, Col } from "react-bootstrap";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import CloudinaryService from "../../services/cloudinary";
import { setUserDetail, setupdateNavbar } from "../../actions";
import {
  successWarning,
  showAlert,
  successAlert,
} from "../../components/core/errorhandling";
import Avatars from "./Avatars";
import template1 from "../../assets/images/theme1/template1.png";
import template2 from "../../assets/images/theme2/template2.png";
import TemplatePreviewModal from "../Smartsetup/TemplatePreviewModal";
import DefaultMapView from "./DefaultMapView";
import InputComponent from "../../components/Custom/InputComponent";
import lsencryption from "../../services/lsencryption";
import BootstrapSwitchButton from "bootstrap-switch-button-react";
import { logError } from "../../helper/auth";
import TextArea from "../../components/Custom/TextArea";
import FcmKeyConfigurationModal from "./FcmKeyConfigurationModal";
import fcm_icon from "../../assets/images/fcm_icon.png";

let localVar = {};
const Communitysetup = ({
  langId,
  UUID,
  goToNext,
  nextTab,
  communityData,
  roleId,
  setUserDetail,
  setupdateNavbar,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [name, setName] = useState("");
  // const [api, setapi] = useState("");
  const [email, setEmail] = useState("");
  const [project, setProject] = useState("");
  const [summary, setSummary] = useState("");
  const [logo, setLogo] = useState("");
  const [partnerLogo, setPartnerLogo] = useState("");
  const [bannerImg, setBannerImg] = useState("");
  const [countryEmblem, setCountryEmblem] = useState("");
  const [reportLogo, setReportLogo] = useState("");
  const [helpDeskNo, sethelpDeskNo] = useState("");
  const [userReporting, setuserReporting] = useState("");
  const [apkurl, setapkurl] = useState("");
  const [LangMaster, setLangMaster] = useState([]);
  const [languageList, setLanguageList] = useState([]);
  const [cacheProviderOptionList, setCacheProviderOptionList] = useState([
    { label: "Redis ", value: "Redis" },
    { label: "MongoDB", value: "MongoDB" },
  ]);
  const [cacheProvider, setCacheProvider] = useState([
    cacheProviderOptionList[1],
  ]);
  const [defaultLanguage, setDefaultLanguage] = useState([]);
  const [communityMaster, setCommunityMaster] = useState([]);
  const [communityType, setCommunityType] = useState(undefined);
  const [appVersions, setappVersions] = useState("");
  const [headerLogo, setheaderLogo] = useState("");
  const [footerLogo, setfooterLogo] = useState("");
  const [backgroundLogo, setbackgroundLogo] = useState("");
  const [resolutionProtocol, setresolutionProtocol] = useState("");
  const [avatarsModal, setavatarsModal] = useState(false);
  const [mobileThemes, setMobileThemes] = useState([]);
  const [selectedDefaultTemplate, setSelectedDefaultTemplate] = useState({
    value: 1,
    label: "Template 1",
  });
  const [template1Check, setTemplate1Check] = useState(true);
  const [template2Check, setTemplate2Check] = useState(false);
  const [template3Check, setTemplate3Check] = useState(false);
  const [modal, setModal] = useState(false);
  const [currentNode, setCurrentnode] = useState(null);
  const [open, setOpen] = useState(false);
  const [textboxFlag, settextboxFlag] = useState(false);
  const [appbrandlogoEnb, setappbrandlogoEnb] = useState(false);

  const [QuestionData, setQuestionData] = useState({});

  const [communityLocation, setcommunityLocation] = useState({
    lat: 19.2183,
    lon: 72.9781,
  });
  //const [confId,setconfId] = useState(null);
  const [confId, setconfId] = useState({
    communityId: UUID,
    isActive: true,
    sectionId: 0,
    sectionName: "Mobile Config",
    userConsentFlag: true,
    feedbackMobileFlag: false,
    feedbackDesktopFlag: false,
    schedulerFlag: false,
  });
  const [enableCacheing, setEnableCacheing] = useState(true);
  const [enableEscalated, setEnableEscalated] = useState(false);

  const [inputFields, setinputFields] = useState([
    {
      "bottomsheet-bg-color": "#1D2028",
    },
    { "lang-border-grey": "#dddddd" },
    { "color-white": "#ffffff" },
    { "base-dark-grey": "#8D9093" },
    { "chat-header-background": "#444548" },
    { "bottompaper-nav-color": "#aeb1b4" },
    { "chat-repliesmsg-background": "#444548" },
    { "bottomnav-active-color": "#ffffff" },
    { "chat-sentmsg-background": "#ffffff" },
    { "back-arrow-color": "#aeb1b4" },
    { "input-border-grey": "#5d6063" },
    { "primary-bg-color": "#1D2028" },
    { "base-dark-color": "#ffffff" },
    {
      "lang-icon-background": "#444548",
    },
    { "chat-repliesmsg-color": "#ffffff" },
    { "search-box-background": "#444548" },
    { "button-secondary-color": "#444548" },
    { "button-primary-color": "#ef550a" },
    { "chat-sentmsg-color": "#1D2028" },
    { "bottom-navigation-background": "#dddddd" },
    { "loader-background-color": "#dddddd" },
  ]);

  const [cloningTemplate, setcloningTemplate] = useState(false);
  const [restrictLocations, setrestrictLocations] = useState(false);

  const [masterCountryList, setmasterCountryList] = useState([]);
  const [selectedCountry, setselectedCountry] = useState({});

  const [masterProvinceList, setmasterProvinceList] = useState([]);
  const [selectedProvince, setselectedProvince] = useState({});

  const [masterDistrictList, setmasterDistrictList] = useState([]);
  const [selectedDistrict, setselectedDistrict] = useState({});

  const [countryLocation, setCountryLocation] = useState("");

  //FCM Modal
  const [fcmKeyConfigurationModalOpen, setFcmKeyConfigurationModalOpen] =
    useState(false);

  const [defaultCommunityConfiguration, setDefaultCommunityConfiguration] =
    useState({});

  useEffect(() => {
    if (currentNode) {
      toggleModal();
    }
  }, [currentNode]);

  useEffect(() => {
    getDefaultFCMKeyConfiguration();
  }, []);

  const getDefaultFCMKeyConfiguration = () => {
    let oRequest = {
        communityId: UUID,
      },
      getFcmKeyConfiguration = API.post(URL.getFCMCreds, oRequest);

    Promise.all([getFcmKeyConfiguration]).then(([fcmKeyConfiguration]) => {
      let fcmData = fcmKeyConfiguration?.data?.data || {};
      setDefaultCommunityConfiguration(fcmData);
    });
  };

  useEffect(() => {
    let oRequest = {
        id: UUID,
      },
      oBrandingRequest = {
        communityId: UUID,
      },
      oComDetails = API.post(URL.getCommunityAndBranding, oRequest),
      // oLanguagePromise = API.post(URL.getMasterLangugageList),
      // oCommunityTypePromise = API.post(URL.getMasterCommunityTypeList),

      oCommunityTypePromise = API.post(
        URL.getLanguageAndMasterCommunityTypeList
      ),
      // oBrandingByCommunityId = API.post(URL.getCommunityBrandingByCommunityId, oBrandingRequest),
      ogetMasterTemplateList = API.post(URL.getMasterTemplateList),
      ogetTemplatesByCommunityId = API.post(
        URL.getTemplatesByCommunityId,
        oBrandingRequest
      ),
      ogetConfigDetails = API.post(
        URL.getCommunitySectionLinking,
        oBrandingRequest
      ),
      ogetFirebaseConfigDetails = API.post(
        URL.getServerConfigurationByCommunityId,
        oBrandingRequest
      ),
      ogetMasterCountry = API.get(URL.getMasterCountryList);

    Promise.all([
      oComDetails,
      /*  oLanguagePromise, */ oCommunityTypePromise /* , oBrandingByCommunityId */,
      ogetMasterTemplateList,
      ogetTemplatesByCommunityId,
      ogetConfigDetails,
      ogetFirebaseConfigDetails,
      ogetMasterCountry,
    ])
      .then(
        ([
          communityDetails,
          /* languageList, */ communityTypeList /* , brandingDetails */,
          getMasterTemplateList,
          getTemplatesByCommunityId,
          configdata,
          firebaseConfigDetails,
          MasterCountry,
        ]) => {
          let oData = communityDetails.data.data,
            {
              name,
              email,
              project,
              summary,
              communityLanguageLinking,
              logo,

              helpDeskNo,
              communityMobileUrl,
              communityType,
              communityBranding,
              latitude,
              longitude,
              isActive,
              cacheProvider,
              fromCache,
              enableEscalation,
              locationMappedCommunity,
              countryLocation,
            } = oData,
            aLangs = communityTypeList.data.data.langList,
            aCommType = communityTypeList.data.data.getMasterCommunityTypeList;
          localStorage.setItem(
            "latlng",
            JSON.stringify({ lat: latitude, lng: longitude })
          );

          localVar = locationMappedCommunity;
          // console.log('firebaseConfigDetails>>', firebaseConfigDetails)
          setQuestionData(firebaseConfigDetails.data.data[0] || {});
          lsencryption.set("communityMobileUrl", oData.communityMobileUrl);
          setcommunityLocation({ lat: latitude, lon: longitude });

          setCommunityMaster(
            aCommType.map((e) => {
              let { communityType } = e;
              return {
                ...e,
                value: communityType,
                label: communityType,
              };
            })
          );
          setEnableEscalated(enableEscalation);
          setmasterCountryList(
            MasterCountry.data.data.map((e) => {
              let { countryname, countryid } = e;
              if (
                locationMappedCommunity &&
                Object.keys(locationMappedCommunity).length > 0
              ) {
                setrestrictLocations(true);
                let keys = Object.keys(locationMappedCommunity[0]);
                if (locationMappedCommunity[0][keys[0]] === countryname) {
                  setselectedCountry({
                    ...e,
                    value: countryid,
                    label: countryname,
                  });
                }
              }

              return {
                ...e,
                value: countryid,
                label: countryname,
              };
            })
          );

          if (communityType) {
            setCommunityType({ value: communityType, label: communityType });
          }
          setLangMaster(
            aLangs.map((e) => {
              let { name, locale, id } = e;
              if (locale === "en_US") {
                return {
                  languageId: id,
                  languageName: name,
                  label: name,
                  locale: locale,
                  value: locale,
                  isDefault: true,
                  isFixed: true,
                };
              }
              return {
                languageId: id,
                languageName: name,
                label: name,
                locale: locale,
                value: locale,
                isDefault: false,
              };
            })
          );

          setName(name);
          // setapi(api);
          setEmail(email);
          if (Array.isArray(countryLocation)) {
            let value = countryLocation.join(", ");
            setCountryLocation(value);
          }
          setCountryLocation();
          setProject(project ? project : "");
          setSummary(summary ? summary : "");
          setLogo(logo);
          sethelpDeskNo(helpDeskNo);
          setapkurl(communityMobileUrl);
          setEnableCacheing(fromCache);
          setCacheProvider([{ label: cacheProvider, value: cacheProvider }]);
          setDefaultLanguage(
            communityLanguageLinking
              .map((e) => {
                if (e.isDefault) {
                  return {
                    ...e,
                    label: e.languageName,
                    value: e.locale,
                    isFixed: true,
                  };
                }
                return undefined;
              })
              .filter((e) => e !== undefined)
          );
          setLanguageList(
            communityLanguageLinking.map((e) => {
              let { locale, languageName } = e;
              if (locale === "en_US") {
                return {
                  ...e,
                  label: languageName,
                  value: locale,
                  isFixed: true,
                };
              }
              return {
                ...e,
                label: languageName,
                value: locale,
              };
            })
          );
          /*  */
          if (communityBranding) {
            let aBrandingDetails = communityBranding.brandingDetails;
            setheaderLogo(aBrandingDetails[0] ? aBrandingDetails[0].icon : "");
            setfooterLogo(aBrandingDetails[1] ? aBrandingDetails[1].icon : "");
            setbackgroundLogo(
              aBrandingDetails[2] ? aBrandingDetails[2].icon : ""
            );
            setPartnerLogo(aBrandingDetails[3] ? aBrandingDetails[3].icon : "");
            setBannerImg(aBrandingDetails[4] ? aBrandingDetails[4].icon : "");
            setCountryEmblem(
              aBrandingDetails[5] ? aBrandingDetails[5].icon : ""
            );
            setReportLogo(aBrandingDetails[6] ? aBrandingDetails[6].icon : "");
            setappbrandlogoEnb(communityBranding.isLogoVisible);
          }
          if (getMasterTemplateList.data && getMasterTemplateList.data.data) {
            setMobileThemes(
              getMasterTemplateList.data.data.map((e) => {
                let { id, templateName } = e;

                return {
                  ...e,
                  label: templateName,
                  value: id,
                };
              })
            );
            if (
              getTemplatesByCommunityId.data &&
              getTemplatesByCommunityId.data.data &&
              getTemplatesByCommunityId.data.data.templateList
            ) {
              getTemplatesByCommunityId.data.data.templateList.forEach((e) => {
                // if (e.isDefault) {
                setSelectedDefaultTemplate({
                  label: e.templateName,
                  value: e.id,
                });
                // }

                // if (e.templateName === "Template 1") {
                //   setTemplate1Check(true);
                // } else if (e.templateName === "Template 2") {
                //   setTemplate2Check(true);
                // }
              });
            } else {
              let defaultTheme = getMasterTemplateList.data.data[0];
              if (defaultTheme) {
                setSelectedDefaultTemplate({
                  label: defaultTheme.templateName,
                  value: defaultTheme.id,
                });
              }
            }
          }
          setLoading(false);
          setupdateNavbar(configdata.data.data);
          if (configdata.data.data.length != 0) {
            setappVersions(configdata.data.data[0].appVersion);
            setuserReporting(configdata.data.data[0].userReportingThreshold);
            if (configdata.data.data[0].id == null) {
              let data = {
                communityId: configdata.data.data[0].communityId,
                createdBy: configdata.data.data[0].createdBy,
                createdDate: configdata.data.data[0].createdDate,
                feedbackDesktopFlag:
                  configdata.data.data[0].feedbackDesktopFlag,
                feedbackMobileFlag: configdata.data.data[0].feedbackMobileFlag,
                isActive: configdata.data.data[0].isActive,
                keyValueMap: configdata.data.data[0].keyValueMap,
                lastModifiedBy: configdata.data.data[0].lastModifiedBy,
                lastModifiedDate: configdata.data.data[0].lastModifiedDate,
                sectionId:
                  configdata.data.data[0].sectionId == null
                    ? 0
                    : configdata.data.data[0].sectionId,
                sectionName:
                  configdata.data.data[0].sectionName == null
                    ? "Mobile Config"
                    : configdata.data.data[0].sectionName,
                templateId: configdata.data.data[0].templateId,
                userConsentFlag: configdata.data.data[0].userConsentFlag,
                forceUpdate: configdata.data.data[0].forceUpdate,
                schedulerFlag: oData.schedulerFlag,
              };
              data.schedulerFlag = oData.schedulerFlag;
              setconfId(data);
            } else {
              configdata.data.data[0].schedulerFlag = oData.schedulerFlag;
              setconfId(configdata.data.data[0]);
            }
          }

          if (Object.keys(configdata.data.data[0].keyValueMap).length != 0) {
            let confiDataArr = [];
            Object.keys(configdata.data.data[0].keyValueMap).map((i, v) => {
              var obj = {};
              obj[i] = configdata.data.data[0].keyValueMap[i];
              confiDataArr.push(obj);
            });
            setinputFields(confiDataArr);
          }
          setcloningTemplate(isActive);
        }
      )
      .catch((e) => {
        console.log(e);
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  useEffect(() => {
    if (Object.keys(selectedCountry).length > 0) {
      setselectedProvince({});

      let oRequest = {
          countryid: selectedCountry.countryid,
        },
        ogetMasterProvince = API.post(
          URL.getMasterProvinceByCountryId,
          oRequest
        );

      Promise.all([ogetMasterProvince])
        .then(([masterProvince]) => {
          setmasterProvinceList(
            masterProvince.data.data.map((e) => {
              let { provincename, provinceid } = e;
              if (localVar && Object.keys(localVar).length > 0) {
                let keys = Object.keys(localVar[0]);
                let selectedProvince = Object.keys(localVar[0][keys[1]]);
                if (selectedProvince[0] === provincename) {
                  setselectedProvince({
                    ...e,
                    value: provincename,
                    label: provincename,
                  });
                }
              }

              return {
                ...e,
                value: provincename,
                label: provincename,
              };
            })
          );
        })
        .catch((e) => {
          console.log(e);
          showAlert();
          setLoading(false);
        });
    }
  }, [selectedCountry]);

  useEffect(() => {
    if (
      Object.keys(selectedCountry).length > 0 &&
      Object.keys(selectedProvince).length > 0
    ) {
      setselectedDistrict({});
      let oRequest = {
          countryid: selectedCountry.countryid,
          provinceid: selectedProvince.provinceid,
        },
        ogetMasterDistrict = API.post(
          URL.getMasterDistrictByCountryIdAndProvinceId,
          oRequest
        );

      Promise.all([ogetMasterDistrict])
        .then(([masterDistrict]) => {
          if (masterDistrict.data.data) {
            setmasterDistrictList(
              masterDistrict.data.data.map((e) => {
                let { districtname, id } = e;
                if (localVar && Object.keys(localVar).length > 0) {
                  let keys = Object.keys(localVar[0]);
                  let province = Object.keys(localVar[0][keys[1]]);
                  let selectedProvince = localVar[0][keys[1]][province[0]][0];
                  if (selectedProvince === districtname) {
                    setselectedDistrict({
                      ...e,
                      value: districtname,
                      label: districtname,
                    });
                  }
                }
                return {
                  ...e,
                  value: districtname,
                  label: districtname,
                };
              })
            );
          }
        })
        .catch((e) => {
          console.log(e);
          showAlert();
          setLoading(false);
        });
    }
  }, [selectedProvince]);

  useEffect(() => {
    const asyncOperation = setTimeout(() => {
      const isObjectIncluded = languageList?.some((obj) => {
        return (
          obj?.languageId ===
          (defaultLanguage?.languageId || defaultLanguage[0]?.languageId)
        );
      });
      if (!isObjectIncluded && languageList[0]) {
        setDefaultLanguage({
          languageId: languageList[0].languageId,
          languageName: languageList[0].languageName,
          label: languageList[0].languageName,
          locale: languageList[0].locale,
          value: languageList[0].locale,
          isDefault: languageList[0].isDefault,
          isFixed: languageList[0].isFixed,
        });
      }
    }, 1000);

    // Return a cleanup function
    return () => {
      // Clean up the asynchronous operation or subscription
      clearTimeout(asyncOperation);
    };
  }, [languageList]);

  const setrestrictLocationsVal = () => {
    setrestrictLocations(!restrictLocations);
    handleInputChange(!restrictLocations, "isMapLegendsDynamic", langId);
  };

  const handleInputChange = (p_val, p_name) => {
    let oData = { ...QuestionData };
    if (!oData) {
      oData = {};
    }
    oData[p_name] = p_val;
    setQuestionData(oData);
  };

  const handleFileChange = ({ target }, p_type) => {
    let imgwidth = 0;
    let imgheight = 0;
    setLoading(true);
    let oRequest = {
        communityid: UUID,
      },
      oFile = target.files[0];
    var _URL = window.URL || window.webkitURL;
    let img = new Image();
    img.src = _URL.createObjectURL(oFile);
    img.onload = function () {
      imgwidth = this.width;
      imgheight = this.height;

      if (p_type === "headerlogo" && (imgwidth > 166 || imgheight > 50)) {
        setLoading(false);
        successWarning(
          t("Width and Height should be 166 x 50 for header logo"),
          ""
        );
      } else {
        API.post(URL.getDashboardConfigurationByCommunityId, oRequest)
          .then(({ data }) => {
            let oCommData = data.data;
            if (oFile) {
              let cloundName = oCommData.cloudinaryCloudName,
                cloundPreset = oCommData.cloudinaryPreset;

              const dataForm = new FormData();
              dataForm.append("upload_preset", cloundPreset);
              dataForm.append("file", oFile);
              CloudinaryService.post(`/${cloundName}/upload`, dataForm)
                .then(({ data }) => {
                  if (p_type === "logo") {
                    setLogo(data.secure_url);
                  } else if (p_type === "headerlogo") {
                    setheaderLogo(data.secure_url);
                  } else if (p_type === "footerlogo") {
                    setfooterLogo(data.secure_url);
                  } else if (p_type === "backgroundlogo") {
                    setbackgroundLogo(data.secure_url);
                  } else if (p_type === "partnerlogo") {
                    setPartnerLogo(data.secure_url);
                  } else if (p_type === "bannerimg") {
                    setBannerImg(data.secure_url);
                  } else if (p_type === "countryemblem") {
                    setCountryEmblem(data.secure_url);
                  } else if (p_type === "reportlogo") {
                    setReportLogo(data.secure_url);
                  }
                  setLoading(false);
                })
                .catch((error) => {
                  setLoading(false);
                });
            } else {
              setLoading(false);
            }
          })
          .catch((error) => {
            showAlert();
            setLoading(false);
          });
      }
    };
  };

  const handleLanguageChange = (selectedOption, option) => {
    if (option.removedValue && option.removedValue.isFixed) return;
    setLanguageList(selectedOption);
  };

  const handleDefaultLanguage = (selectedOption, option) => {
    if (option.removedValue && option.removedValue.isFixed) return;
    setDefaultLanguage(selectedOption);
  };

  const handleCatchProvider = (selectedOption, option) => {
    if (option.removedValue && option.removedValue.isFixed) {
      return;
    } else {
      setCacheProvider(selectedOption);
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    setLoading(true);

    let province =
      Object.keys(selectedProvince).length > 0 ? selectedProvince.label : "";
    let district =
      Object.keys(selectedDistrict).length > 0 ? selectedDistrict.label : "";
    let country =
      Object.keys(selectedCountry).length > 0 ? selectedCountry.label : "";
    let countryReq = { country: country, province: { [province]: [district] } };
    var resultObject = inputFields.reduce(function (result, currentObject) {
      for (var key in currentObject) {
        if (currentObject.hasOwnProperty(key)) {
          result[key] = currentObject[key];
        }
      }
      return result;
    }, {});

    confId.keyValueMap = resultObject;
    confId.appVersion = appVersions;
    confId.userReportingThreshold = userReporting;
    let aLangList = languageList.map(
        ({ languageId, languageName, locale, isDefault }) => {
          if (locale === defaultLanguage.locale) {
            return {
              languageId: languageId,
              languageName: languageName,
              locale: locale,
              isDefault: true,
            };
          }
          return {
            languageId: languageId,
            languageName: languageName,
            locale: locale,
            isDefault: false,
          };
        }
      ),
      oRequest = {
        id: UUID,
        email: email,
        name: name,
        communityType: communityType ? communityType.value : "",
        project: project,
        summary: summary,
        defaultMapView: "",
        helpDeskNo: helpDeskNo,
        communityMobileUrl: apkurl,
        logo: logo,
        enableCache: enableCacheing,
        enableEscalation: enableEscalated,
        cacheProvider: cacheProvider.value,
        communityLanguageLinking: aLangList,
        latitude: communityLocation.lat,
        longitude: communityLocation.lon,
        schedulerFlag: confId.schedulerFlag,
        locationMappedCommunity: restrictLocations ? [countryReq] : null,
      };

    lsencryption.set("communityMobileUrl", oRequest.communityMobileUrl);
    let oBrandingRequest = {
      brandingDetails: [
        {
          icon: headerLogo,
          layout: "",
          tagline: "headerlogo",
          theme: "",
        },
        {
          icon: footerLogo,
          layout: "",
          tagline: "footerlogo",
          theme: "",
        },
        {
          icon: backgroundLogo,
          layout: "",
          tagline: "backgroundlogo",
          theme: "",
        },
        {
          icon: partnerLogo,
          layout: "",
          tagline: "partnerlogo",
          theme: "",
        },
        {
          icon: bannerImg,
          layout: "",
          tagline: "bannerimg",
          theme: "",
        },

        {
          icon: countryEmblem,
          layout: "",
          tagline: "countryemblem",
          theme: "",
        },
        {
          icon: reportLogo,
          layout: "",
          tagline: "reportlogo",
          theme: "",
        },
      ],
      communityId: UUID,
      isLogoVisible: appbrandlogoEnb,
    };
    /*  */

    let oMobileTemplateRequest = {
      communityId: UUID,
      isActive: true,
      isDefault: true,
      templateList: [
        {
          templateName: selectedDefaultTemplate.templateName,
          templateId: selectedDefaultTemplate.id,
        },
      ],
    };
    // if (template1Check && mobileThemes[0]) {
    //   let theme1 = mobileThemes[0];
    //   let tempList = {
    //     isDefault: selectedDefaultTemplate.value == theme1.id ? true : false,
    //     templateId: theme1.id,
    //     templateName: theme1.templateName,
    //     label: theme1.label,
    //   };
    //   oMobileTemplateRequest.templateList.push(tempList);
    // }
    // if (template2Check && mobileThemes[1]) {
    //   let theme2 = mobileThemes[1];
    //   let tempList = {
    //     isDefault: selectedDefaultTemplate.value == theme2.id ? true : false,
    //     templateId: theme2.id,
    //     templateName: theme2.templateName,
    //     label: theme2.label,
    //   };
    //   oMobileTemplateRequest.templateList.push(tempList);
    // }

    let oCommunityData = {
      ...communityData,
      logo,
      communityMobileUrl: apkurl,
      communityLanguageLinking: aLangList,
    };
    lsencryption.set("community", JSON.stringify(oCommunityData));
    setUserDetail(oCommunityData);

    if (QuestionData) {
      try {
        QuestionData["communityId"] = UUID;
        QuestionData["communityName"] = communityData.name;
      } catch (e) {
        const errorObj = {
          component: "Communitysetup",
          method: "handleSubmit",
          error: e,
        };
        logError(errorObj);
      }
    }
    // setLoading(false);
    // return;
    let oUpdateCommunity = API.put(URL.updateCommunity, oRequest),
      oUpdateBranding = API.put(URL.updateCommunityBranding, oBrandingRequest),
      oSaveTemplateList = API.post(
        URL.saveCommunityTemplateList,
        oMobileTemplateRequest
      ),
      oSaveConfigDetails = API.post(URL.addCommunitySectionLinking, confId),
      oFirebaseConfiguration = API.post(
        URL.addUpdateServerConfiguration,
        QuestionData
      );
    Promise.all([
      oUpdateCommunity,
      oUpdateBranding,
      oSaveTemplateList,
      oSaveConfigDetails,
      oFirebaseConfiguration,
    ])
      .then(
        ([
          communityDetails,
          brandingDetail,
          SaveTemplateList,
          oDataConfigList,
          firebaseConfiguration,
        ]) => {
          goToNext(nextTab);
          setLoading(false);
        }
      )
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  };

  const handleResolutionProtocolUpload = ({ target }) => {
    setLoading(true);
    let oFile = target.files[0];
    const dataForm = new FormData();
    dataForm.append("communityId", UUID);
    dataForm.append("file", oFile);
    API.post(URL.uploadResolutionProtocolExcel, dataForm, {
      headers: { "Content-Type": "multipart/form-data" },
    })
      .then(({ data }) => {
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        showAlert();
        setLoading(false);
      });
  };

  const toggleAvatarModal = () => {
    setavatarsModal((prev) => !prev);
  };

  const setDefaultTemplate = (e) => {
    setSelectedDefaultTemplate(e);
  };

  const openModal = (e) => {
    setCurrentnode({ e });
  };

  const toggleModal = () => {
    if (modal) {
      setCurrentnode(null);
    }
    setModal((prev) => !prev);
  };

  const handleAddfileds = () => {
    setinputFields([...inputFields, {}]);
  };

  const freq1Function = (e, index, value) => {
    let temparray = inputFields.slice();
    if (temparray[index] == undefined) {
      temparray[index] = {
        textName: "",
        textColor: "",
      };
    }

    if (value == "textName") {
      if (Object.entries(temparray[index])[0] != undefined) {
        temparray[index][e.target.value] = Object.entries(
          temparray[index]
        )[0][1];
      } else {
        temparray[index][e.target.value] = "#fff";
      }
    } else if (value == "textColor") {
      temparray[index][Object.keys(temparray[index])] = e.target.value;
    }
    setinputFields(temparray);
  };

  const handleTrue = (e, data) => {
    let temparray = confId;
    if (temparray == undefined) {
      temparray = {
        communityId: UUID,
        isActive: true,
        sectionId: 0,
        sectionName: "Mobile Config",
        userConsentFlag: true,
        feedbackMobileFlag: false,
        feedbackDesktopFlag: false,
        forceUpdate: false,
        schedulerFlag: false,
      };
    }
    if (data == "sync") {
      temparray.userConsentFlag = e;
    } else if (data == "feedbackMobileFlag") {
      temparray.feedbackMobileFlag = e;
    } else if (data == "feedbackDesktopFlag") {
      temparray.feedbackDesktopFlag = e;
    } else if (data == "forceUpdate") {
      temparray.forceUpdate = e;
    } else if (data == "schedulerFlag") {
      temparray.schedulerFlag = e;
    }
    setconfId(temparray);
  };

  const handleCaching = (flag) => {
    setEnableCacheing(flag);
    if (flag === false) {
      setCacheProvider([cacheProviderOptionList[1]]);
    }
  };

  const setCommunityForCloning = (p_flag) => {
    setcloningTemplate(p_flag);
    API.post(URL.setCommunityForCloning, {
      communityId: UUID,
      isActive: p_flag,
    })
      .then((e) => {})
      .catch((e) => {
        console.log(e);
      });
  };

  const handleClearCache = () => {
    setLoading(true);
    let oRequest = {
      communityId: UUID,
      roleId: roleId,
    };

    API.post(URL.postClearCache, oRequest)
      .then(({ res }) => {
        setLoading(false);
        successAlert("Cache cleared successfully");
      })
      .catch((err) => {
        showAlert();
      });
  };

  // Section FCM Key Configuration
  const handleFcmKeyConfigurationModalToggle = () => {
    setFcmKeyConfigurationModalOpen(!fcmKeyConfigurationModalOpen);
  };

  const submitFcmKeyData = (p_val) => {
    setLoading(true);
    let oRequest = {
      id: defaultCommunityConfiguration?.id ?? "",
      authProviderX5CertUrl: p_val.auth_provider_x509_cert_url,
      authUri: p_val.auth_uri,
      clientEmail: p_val.client_email,
      clientId: p_val.client_id,
      clientX509CertUrl: p_val.client_x509_cert_url,
      communityId: UUID,
      privateKey: p_val.private_key,
      privateKeyId: p_val.private_key_id,
      projectId: p_val.project_id,
      tokenUri: p_val.token_uri,
      type: p_val.type,
      universeDomain: p_val.universe_domain,
    };

    API.post(URL.addUpdateFCMCreds, oRequest)
      .then(({ res }) => {
        setLoading(false);
        successAlert("FCM key configuration added successfully");
        getDefaultFCMKeyConfiguration();
        handleFcmKeyConfigurationModalToggle();
      })
      .catch((err) => {
        showAlert();
      });
  };
  // Section FCM Key Configuration

  return (
    <>
      {fcmKeyConfigurationModalOpen && (
        <FcmKeyConfigurationModal
          isOpen={fcmKeyConfigurationModalOpen}
          handleFcmKeyConfigurationModal={handleFcmKeyConfigurationModalToggle}
          submitFcmKeyData={submitFcmKeyData}
          selectedFcmKeydata={defaultCommunityConfiguration}
        />
      )}
      <Loader isLoading={loading} />
      <div className="card">
        <form onSubmit={handleSubmit}>
          <div className="card-body">
            <div className="row">
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("Community Name")}</label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter community name")}
                    className="form-control"
                    id="community_name"
                    value={name}
                    onChange={({ target }) => setName(target.value)}
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("Registered Email")}
                  </label>
                  <InputComponent
                    className="form-control"
                    type="email"
                    name="emaill"
                    placeholder={t("Enter Community Registered Email")}
                    id="community_email"
                    disabled
                    value={email}
                    onChange={({ target }) => setEmail(target.value)}
                  />
                </div>
              </div>
              {/* <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("Project Name")}</label>
                  <InputComponent
                    className="form-control"
                    type="text"
                    name="project"
                    placeholder={t("Enter Project Name")}
                    id="project"
                    value={project}
                    onChange={({ target }) => setProject(target.value)}
                  />
                </div>
              </div>*/}
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("Community Type")}</label>
                  <Select
                    name="comType"
                    placeholder={t("Please select community type")}
                    value={communityType}
                    onChange={(e) => setCommunityType(e)}
                    options={communityMaster}
                  />
                </div>
              </div>
              {/*<div className="col-lg-12">
                <div className="form-group">
                  <label className="control-label">{t("Summary")}</label>
                  <TextArea
                    className="form-control"
                    name="summary"
                    placeholder={t("Enter Summary")}
                    row="5"
                    id="community_summary"
                    value={summary}
                    onChange={({ target }) => setSummary(target.value)}
                  />
                </div>
              </div>*/}
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("Community Default Language")}
                  </label>
                  <Select
                    isMulti={true}
                    name="comLang"
                    value={languageList}
                    onChange={handleLanguageChange}
                    options={LangMaster}
                    className="Communitydefaultlang"
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("Select Default Language")}
                  </label>
                  <Select
                    isMulti={false}
                    name="defaultLang"
                    value={defaultLanguage}
                    onChange={handleDefaultLanguage}
                    options={languageList}
                    className="Communitydefaultlang"
                  />
                </div>
              </div>
              <div className="col-lg-6 mapviewdefault d-none">
                <div className="form-group">
                  <label className="control-label">{t("Default Map ")}</label>
                  <Select
                    name="comView"
                    isDisabled={true}
                    placeholder={t("Select Default Map View")}
                    /* value={this.state.comView}
          onChange={this.handleChange}
          options={aCommCountries} */
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("Helpdesk Number")}
                  </label>
                  <InputComponent
                    type="number"
                    name="helpDeskNo"
                    placeholder={t("Enter Helpdesk Number")}
                    className="form-control"
                    id="community_helpdesknumber"
                    value={helpDeskNo}
                    onChange={({ target }) => sethelpDeskNo(target.value)}
                  />
                </div>
              </div>

              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("Community UUID")}</label>
                  <InputComponent
                    className="form-control"
                    type="text"
                    name="uuid"
                    placeholder={t("Enter Community UUID")}
                    id="community_uuid"
                    disabled
                    value={UUID}
                  />
                </div>
              </div>

              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("Country Location")}
                  </label>
                  <TextArea
                    className="form-control"
                    name="countryLocation"
                    row="5"
                    id="community_countryLocation"
                    value={countryLocation}
                    disabled
                  />
                </div>
              </div>
            </div>
            <hr className="text-white border-top" />
            <div className="row">
              <div className="col-lg-3">
                <div className="form-group">
                  <label>{t("Dashboard logo")}</label>
                  <InputComponent
                    type="file"
                    name="logo"
                    className="communityLogo_fileupload form-control-file logo_show"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "logo")}
                  />
                  <Button variant="link" onClick={(e) => setLogo("")}>
                    {t("Clear")}
                  </Button>
                </div>
              </div>
              <div className="col-lg-3 logoThumbnails text-right my-2">
                <img
                  alt=""
                  src={logo}
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../assets/images/no-image.png"); // default image
                  }}
                />
              </div>
            </div>
            <hr className="text-white border-top" />
            <div className="row">
              <div className="col-lg-3">
                <div className="form-group">
                  <label>{t("PDF Report Title logo")}</label>
                  <InputComponent
                    type="file"
                    name="logo"
                    className="communityLogo_fileupload form-control-file logo_show"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "reportlogo")}
                  />
                  <Button variant="link" onClick={(e) => setReportLogo("")}>
                    {t("Clear")}
                  </Button>
                </div>
              </div>
              <div className="col-lg-3 logoThumbnails text-right my-2">
                <img
                  alt=""
                  src={
                    reportLogo ? reportLogo : "../../assets/images/no-image.png"
                  }
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../assets/images/no-image.png"); // default image
                  }}
                />
              </div>
            </div>
            <hr className="text-white border-top" />
            <div className="row">
              <div className="col-lg-3">
                <div className="form-group">
                  <label>{t("Partner Logo")}</label>
                  <InputComponent
                    type="file"
                    name="partnerlogo"
                    className="communityLogo_fileupload form-control-file logo_show"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "partnerlogo")}
                  />
                  <Button variant="link" onClick={(e) => setPartnerLogo("")}>
                    {t("Clear")}
                  </Button>
                </div>
              </div>
              <div className="col-lg-3 logoThumbnails text-right my-2">
                <img
                  alt=""
                  src={
                    partnerLogo
                      ? partnerLogo
                      : "../../assets/images/no-image.png"
                  }
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../assets/images/no-image.png"); // default image
                  }}
                />
              </div>
            </div>
            <hr className="text-white border-top" />
            <div className="row">
              <div className="col-lg-3">
                <div className="form-group">
                  <label>{t("Banner Image")}</label>
                  <InputComponent
                    type="file"
                    name="bannerimg"
                    className="communityLogo_fileupload form-control-file logo_show"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "bannerimg")}
                  />
                  <Button variant="link" onClick={(e) => setBannerImg("")}>
                    {t("Clear")}
                  </Button>
                </div>
              </div>
              <div className="col-lg-3 logoThumbnails text-right my-2">
                <img
                  alt=""
                  src={
                    bannerImg ? bannerImg : "../../assets/images/no-image.png"
                  }
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../assets/images/no-image.png"); // default image
                  }}
                />
              </div>
            </div>
            <hr className="text-white border-top" />
            <div className="row">
              <div className="col-lg-3">
                <div className="form-group">
                  <label>{t("Country Emblem")}</label>
                  <InputComponent
                    type="file"
                    name="countryemblem"
                    className="communityLogo_fileupload form-control-file logo_show"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "countryemblem")}
                  />
                  <Button variant="link" onClick={(e) => setCountryEmblem("")}>
                    {t("Clear")}
                  </Button>
                </div>
              </div>
              <div className="col-lg-3 logoThumbnails text-right my-2">
                <img
                  alt=""
                  src={
                    countryEmblem
                      ? countryEmblem
                      : "../../assets/images/no-image.png"
                  }
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../assets/images/no-image.png"); // default image
                  }}
                />
              </div>
            </div>

            <hr className="text-white border-top" />
            <Row className="my-3">
              <Col sm="12" className="my-2">
                <Form.Check type="checkbox" id={`checkbox~cloning`} custom>
                  <Form.Check.Input
                    type="checkbox"
                    checked={cloningTemplate}
                    onChange={(e) => {
                      setCommunityForCloning(e.target.checked);
                    }}
                  />
                  <Form.Check.Label>
                    {t("Choose the community as a template for cloning")}
                  </Form.Check.Label>
                </Form.Check>
              </Col>
            </Row>

            <label className="m-0">{t("Mobile App Configuration")}</label>
            <hr className="text-white border-top" />
            <div className="row">
              <div className="col-lg-3">
                <div className="form-group">
                  <label>{t("App title logo")}</label>
                  <InputComponent
                    type="file"
                    name="headerlogo"
                    className="communityLogo_fileupload form-control-file headerlogo"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "headerlogo")}
                  />
                  <Button variant="link" onClick={(e) => setheaderLogo("")}>
                    {t("Clear")}
                  </Button>
                </div>
              </div>
              <div className="col-lg-3 logoThumbnails text-right my-2">
                <img
                  alt=""
                  src={headerLogo}
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../assets/images/no-image.png"); // default image
                  }}
                />
              </div>
              {/* Footer Logo */}
              <div className="col-lg-3">
                <div className="form-group">
                  <label>{t("App branding logo")}</label>
                  <InputComponent
                    type="file"
                    name="footerlogo"
                    className="communityLogo_fileupload form-control-file footerlogo"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "footerlogo")}
                  />
                  <Button variant="link" onClick={(e) => setfooterLogo("")}>
                    {t("Clear")}
                  </Button>
                  <div className="my-2">
                    <Form.Check
                      disabled
                      type="checkbox"
                      id="is_appbrandlogoEnb_checkbox"
                    >
                      <Form.Check.Input
                        type="checkbox"
                        checked={appbrandlogoEnb}
                        onChange={({ target }) =>
                          setappbrandlogoEnb(target.checked)
                        }
                      />
                      <Form.Check.Label>
                        {t("App branding logo enabled")}
                      </Form.Check.Label>
                    </Form.Check>
                  </div>
                </div>
              </div>
              <div className="col-lg-3 logoThumbnails text-right my-2">
                <img
                  alt=""
                  src={footerLogo}
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../assets/images/no-image.png"); // default image
                  }}
                />
              </div>
              {/* Background Logo */}
              <div className="col-lg-3">
                <div className="form-group">
                  <label>{t("App background logo")}</label>
                  <InputComponent
                    type="file"
                    name="backgroundlogo"
                    className="communityLogo_fileupload form-control-file backgroundlogo"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "backgroundlogo")}
                  />
                  <Button variant="link" onClick={(e) => setbackgroundLogo("")}>
                    {t("Clear")}
                  </Button>
                </div>
              </div>
              <div className="col-lg-3 logoThumbnails text-right my-2">
                <img
                  alt=""
                  src={backgroundLogo}
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../assets/images/no-image.png"); // default image
                  }}
                />
              </div>
            </div>
            {/* Mobile Template */}
            <div className="row hide">
              <div className="col-lg-6">
                <div className="form-group">
                  <label>{t("Mobile Templates")}</label>
                </div>
              </div>
              <div className="col-lg-6 hide">
                <div className="form-group">
                  <label>Mobile Template Color Configuration</label>
                </div>
              </div>
            </div>
            <div className="row hide">
              <div className="col-lg-3">
                <div className="form-group">
                  <img
                    className="img-fluid cursorPointer"
                    src={template1}
                    alt="Template 1"
                    onClick={() => openModal("template1")}
                  />
                  <Form.Check type="checkbox" id={`checkbox~template1`}>
                    <Form.Check.Input
                      checked={template1Check}
                      type="checkbox"
                      onChange={(e) => setTemplate1Check((prev) => !prev)}
                    />
                    <Form.Check.Label>{t("Template 1")}</Form.Check.Label>
                  </Form.Check>
                </div>
              </div>
              <div className="col-lg-3 hide">
                <div className="form-group">
                  <img
                    className="img-fluid cursorPointer custHeight custWidth"
                    src={template2}
                    alt="Template 3"
                    onClick={() => openModal("template2")}
                  />
                  <Form.Check type="checkbox" id={`checkbox~template2`}>
                    <Form.Check.Input
                      type="checkbox"
                      checked={template3Check}
                      onChange={(e) => setTemplate3Check((prev) => !prev)}
                    />
                    <Form.Check.Label>{t("Template 3")}</Form.Check.Label>
                  </Form.Check>
                </div>
              </div>
              <div className="col-lg-3">
                <div className="form-group">
                  <img
                    className="img-fluid cursorPointer custHeight"
                    src={template2}
                    alt="Template 2"
                    // onClick={() => openModal("template2")}
                  />
                  <Form.Check type="checkbox" id={`checkbox~template3`}>
                    <Form.Check.Input
                      type="checkbox"
                      checked={template2Check}
                      onChange={(e) => setTemplate2Check((prev) => !prev)}
                    />
                    <Form.Check.Label>{t("Template 2")}</Form.Check.Label>
                  </Form.Check>
                </div>
              </div>
              <div className="col-lg-6 hide">
                <div className="mobileTemplateConfigSection">
                  {inputFields.map((inputfield, index) => (
                    <div id="example-collapse-text" className="pt-2">
                      <div className="form-group row">
                        <label for="head" className="col-6">
                          {Object.keys(inputfield)[0]}
                        </label>
                        <input
                          className="form-control col-3"
                          type="color"
                          name="head"
                          value={
                            inputFields != undefined
                              ? inputFields[index][
                                  Object.keys(inputFields[index])
                                ]
                              : ""
                          }
                          onChange={(e) =>
                            freq1Function(e, index, t("textColor"))
                          }
                        />
                        {/* <input className="form-control"
                         //  disabled={index <= 18 ? true : false}
                           value={inputFields != undefined ? Object.keys(inputfield)[0] : ''}
                        type="text" name="name"  onChange={e => freq1Function(e, index, t("textName"))} />*/}
                      </div>
                      {/* <div className="form-group">
                          <label for="head">{inputFields[index][Object.keys(inputFields[index])]}</label>
                          <input className="form-control" type="color"  name="head" value={inputFields != undefined ? inputFields[index][Object.keys(inputFields[index])] : ''}  onChange={e => freq1Function(e, index, t("textColor"))}/></div>*/}
                    </div>
                  ))}
                  {/* <div className="addMoreBtn">
                      <Button className="btn btn-sm"
                        //onClick={() => setOpen(!open)}
                        onClick={() => { handleAddfileds() }}
                        aria-controls="example-collapse-text"
                        aria-expanded={open}
                      >
                        {t('Add More')} <i className="fas fa-plus pl-1"></i>

                      </Button>
                      </div>*/}
                </div>
              </div>
            </div>
            <div className="row">
              <div className="col-lg-3">
                <div className="form-group">
                  <label>{t("Select Default Theme")}</label>
                  <Select
                    isMulti={false}
                    name="defaultTemplate"
                    value={selectedDefaultTemplate}
                    onChange={(e) => setDefaultTemplate(e)}
                    options={mobileThemes}
                    menuPosition={"fixed"}
                  />
                </div>
              </div>
              <div className="col-lg-3"></div>
              <div className="col-lg-6">
                <label className="pr-2 d-block" for="head">
                  {t("User Consent For Offline Sync")}
                </label>
                <BootstrapSwitchButton
                  onChange={(e) => handleTrue(e, "sync")}
                  checked={confId != undefined ? confId.userConsentFlag : true}
                  size="xs"
                />
              </div>
            </div>
            <div className="row">
              <div className="col-lg-3">
                <div className="form-group">
                  <label className="control-label">{t("Mobile APK Url")}</label>
                  <input
                    type="text"
                    name="apkurl"
                    placeholder={t("Enter Mobile APK Url")}
                    className="form-control"
                    id="community_apkurl"
                    value={apkurl}
                    onChange={({ target }) => setapkurl(target.value)}
                  />
                </div>
              </div>
              <div className="col-lg-3"></div>
              <div className="col-lg-6">
                <label className="pr-2 d-block" for="head">
                  {t("Feedback")}
                </label>
                <BootstrapSwitchButton
                  onChange={(e) => handleTrue(e, "feedbackDesktopFlag")}
                  checked={
                    confId != undefined ? confId.feedbackDesktopFlag : false
                  }
                  size="xs"
                />{" "}
                <label className="pl-2 pr-4" for="head">
                  {t("Dashboard")}
                </label>
                <BootstrapSwitchButton
                  onChange={(e) => handleTrue(e, "feedbackMobileFlag")}
                  checked={
                    confId != undefined ? confId.feedbackMobileFlag : false
                  }
                  size="xs"
                />{" "}
                <label className="pl-2 pr-4" for="head">
                  {t("Mobile")}
                </label>
              </div>
            </div>

            <div className="row">
              <div className="col-lg-3 ">
                <label className="control-label">
                  {t("Mobile Force Update Config")}
                </label>
                <input
                  type="number"
                  name="apiversion"
                  placeholder={t("Enter Mobile App Version")}
                  className="form-control"
                  id="app_version"
                  value={appVersions}
                  onChange={({ target }) => setappVersions(target.value)}
                />
              </div>
              <div className="col-lg-3 mt-4 pt-2">
                <BootstrapSwitchButton
                  onChange={(e) => handleTrue(e, "forceUpdate")}
                  checked={confId != undefined ? confId.forceUpdate : false}
                  size="xs"
                />{" "}
                <label className="pl-2 pr-4" for="head">
                  {t("Force Update")}
                </label>
              </div>
              <div className="col-lg-6">
                <label className="pr-2 d-block" for="head">
                  {t("User Consent For Excel Scheduler")}
                </label>
                <BootstrapSwitchButton
                  onChange={(e) => handleTrue(e, "schedulerFlag")}
                  checked={confId != undefined ? confId.schedulerFlag : true}
                  size="xs"
                />
              </div>
              <div className="col-lg-3 mt-3">
                <div className="form-group">
                  <label className="control-label">
                    {t("User Reporting Threshold")}
                  </label>
                  <InputComponent
                    type="number"
                    name="user Reporting Threshold"
                    placeholder={t("Enter User Reporting Threshold")}
                    className="form-control"
                    id="community_helpdesknumber"
                    value={userReporting}
                    onChange={({ target }) => setuserReporting(target.value)}
                  />
                </div>
              </div>
              <div className="col-lg-3 mt-3"></div>
              <div className="col-lg-6 mt-3 cache-section">
                <div className="form-group">
                  <label className="control-label">{t("Clear Cache")}</label>
                  <br />
                  <Button
                    variant="link"
                    className="mt-0"
                    onClick={() => handleClearCache()}
                  >
                    {t("Clear")}
                  </Button>
                </div>
                <div>
                  <label className="pr-2 d-block" for="head">
                    {t("Enable Caching")}
                  </label>
                  <BootstrapSwitchButton
                    onChange={(e) => handleCaching(e)}
                    checked={enableCacheing}
                    size="xs"
                  />
                </div>
                {enableCacheing && (
                  <div className="form-group col-6">
                    <label className="control-label">
                      {t("Cache Provider")}
                    </label>
                    <Select
                      isMulti={false}
                      name="catchProvider"
                      value={cacheProvider}
                      onChange={handleCatchProvider}
                      options={cacheProviderOptionList}
                      className="catch-provider"
                    />
                  </div>
                )}
              </div>
            </div>
            <hr className="text-white border-top" />
            <div className="col-lg-12 row">
              <div className="col-lg-6 form-group">
                <label>{t("Resolution Protocol")}</label>
                <InputComponent
                  type="file"
                  name="resolutionprotocol"
                  className="communityLogo_fileupload form-control-file"
                  accept=".xls, .xlsx"
                  onChange={handleResolutionProtocolUpload}
                />
                <Button
                  variant="link"
                  onClick={(e) => setresolutionProtocol("")}
                >
                  {t("Clear")}
                </Button>
              </div>
              <div className="col-lg-6">
                <label className="pr-2 d-block" for="head">
                  {t("Enable Escalation")}
                </label>
                <BootstrapSwitchButton
                  onChange={(e) => setEnableEscalated(e)}
                  checked={enableEscalated}
                  size="xs"
                />
              </div>
            </div>

            <hr className="text-white border-top" />
            <div className="row">
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("Api Key")}</label>
                  <InputComponent
                    type="text"
                    name="api"
                    placeholder={t("Enter community name")}
                    className="form-control"
                    id="api"
                    // value={api}
                    onChange={({ target }) =>
                      handleInputChange(target.value, "apiKey")
                    }
                    value={QuestionData ? QuestionData.apiKey : ""}
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("Authorization Domain")}
                  </label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter authorization Domain")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "authDomain")
                    }
                    value={QuestionData ? QuestionData.authDomain : ""}
                  />
                </div>
              </div>
              {/* <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("Project Name")}</label>
                  <InputComponent
                    className="form-control"
                    type="text"
                    name="project"
                    placeholder={t("Enter Project Name")}
                    id="project"
                    value={project}
                    onChange={({ target }) => setProject(target.value)}
                  />
                </div>
              </div>*/}
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("Database URL")}</label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter Database URL")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "databaseURL")
                    }
                    value={QuestionData ? QuestionData.databaseURL : ""}
                  />
                </div>
              </div>
              {/*<div className="col-lg-12">
                <div className="form-group">
                  <label className="control-label">{t("Summary")}</label>
                  <TextArea
                    className="form-control"
                    name="summary"
                    placeholder={t("Enter Summary")}
                    row="5"
                    id="community_summary"
                    value={summary}
                    onChange={({ target }) => setSummary(target.value)}
                  />
                </div>
              </div>*/}
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("Project Id")}</label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter Project Id")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "projectId")
                    }
                    value={QuestionData ? QuestionData.projectId : ""}
                  />
                </div>
              </div>
              <div className="col-lg-6 mapviewdefault d-none">
                <div className="form-group">
                  <label className="control-label">{t("Default Map ")}</label>
                  <Select
                    name="comView"
                    isDisabled={true}
                    placeholder={t("Select Default Map View")}
                    /* value={this.state.comView}
          onChange={this.handleChange}
          options={aCommCountries} */
                  />
                </div>
              </div>
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("storage Bucket")}</label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter storage Bucket")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "storageBucket")
                    }
                    value={QuestionData ? QuestionData.storageBucket : ""}
                  />
                </div>
              </div>

              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("Messaging Sender Id")}
                  </label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter messaging SenderId")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "messagingSenderId")
                    }
                    value={QuestionData ? QuestionData.messagingSenderId : ""}
                  />
                </div>
              </div>

              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("App Id")}</label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter App Id")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "appId")
                    }
                    value={QuestionData ? QuestionData.appId : ""}
                  />
                </div>
              </div>

              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("server Key:")}</label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter server Key")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "serverKey")
                    }
                    value={QuestionData ? QuestionData.serverKey : ""}
                  />
                </div>
              </div>

              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("GoogleMap Key: (Dashboard)")}
                  </label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter Dashboard googleMap Key")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "googleMapKey")
                    }
                    value={QuestionData ? QuestionData.googleMapKey : ""}
                  />
                </div>
              </div>

              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("GoogleMap Key: (Mobile App)")}
                  </label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter Mobile googleMap Key")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "mobileGoogleKey")
                    }
                    value={QuestionData ? QuestionData.mobileGoogleKey : ""}
                  />
                </div>
              </div>

              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("GoogleMap Key: (Backend)")}
                  </label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter Backend googleMap Key")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "backendGoogleKey")
                    }
                    value={QuestionData ? QuestionData.backendGoogleKey : ""}
                  />
                </div>
              </div>

              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">
                    {t("Measurement Id:")}
                  </label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter Measurement Id")}
                    className="form-control"
                    id="community_name"
                    onChange={({ target }) =>
                      handleInputChange(target.value, "measurementId")
                    }
                    value={QuestionData ? QuestionData.measurementId : ""}
                  />
                </div>
              </div>
              {/* <div className="col-lg-6">
              <div className="form-group">
                  <label className="control-label">{t("Community ID:")}</label>
                  <InputComponent
                    type="text"
                    name="name"
                    placeholder={t("Enter Community ID")}
                    className="form-control"
                    id="community_name"
                    value={name}
                    onChange={({ target }) => setName(target.value)}
                  />
                </div>
              </div> */}
            </div>

            <hr className="text-white border-top" />
            {/* <label className="mb-1 ml-1 ">{t("Firebase Configuration")}</label> */}
            <div className="row">
              <Col>
                <Button
                  variant="primary"
                  className="mb-4"
                  onClick={handleFcmKeyConfigurationModalToggle}
                >
                  <img src={fcm_icon} className="fcmIconStyle" alt="FCM Icon" />
                  {t("Firebase Configuration")}
                </Button>
              </Col>
            </div>

            <hr className="text-white border-top" />
            <label className="mb-1 ml-1 ">{t("Avatars")}</label>
            <Row>
              <Col>
                <Button
                  variant="primary"
                  className="mb-4"
                  onClick={toggleAvatarModal}
                >
                  {t("Explore Avatars")}
                </Button>
                {avatarsModal && (
                  <Avatars
                    isOpen={avatarsModal}
                    toggleModal={toggleAvatarModal}
                  />
                )}
              </Col>
            </Row>

            <Form.Group>
              <label className="pr-2 d-block" for="head">
                {t("Enable Geographic Restrictions")}
              </label>
              <BootstrapSwitchButton
                onChange={() => setrestrictLocationsVal()}
                checked={restrictLocations}
                size="xs"
              />
              {restrictLocations && (
                <>
                  <div className="form-group row mt-4 countryInput">
                    <div className="col-lg-1 col-md-5 col-sm-12 col">
                      <label
                        htmlFor={`Country`}
                        className="ml-4 col-form-label"
                      >
                        <Trans>Country</Trans>
                      </label>
                    </div>
                    <div className="col-lg-5 col-md-7 col-sm-12">
                      <div className="input-group">
                        <Select
                          name="Country"
                          placeholder={t("Country")}
                          options={masterCountryList}
                          value={selectedCountry}
                          onChange={(e) => setselectedCountry(e)}
                        />
                      </div>
                    </div>
                  </div>
                  <div className="form-group row countryInput">
                    <div className="col-lg-1 col-md-6 col-sm-12 col">
                      <label
                        htmlFor={`Province`}
                        className="ml-4 col-form-label"
                      >
                        <Trans>Province</Trans>
                      </label>
                    </div>
                    <div className="col-lg-5 col-md-6 col-sm-12">
                      <div className="input-group">
                        <Select
                          name="Province"
                          placeholder={t("Province")}
                          value={selectedProvince}
                          onChange={(e) => setselectedProvince(e)}
                          options={masterProvinceList}
                        />
                      </div>
                    </div>
                  </div>
                  <div className="form-group row countryInput">
                    <div className="col-lg-1 col-md-6 col-sm-12 col">
                      <label
                        htmlFor={`District`}
                        className="ml-4 col-form-label"
                      >
                        <Trans>District</Trans>
                      </label>
                    </div>
                    <div className="col-lg-5 col-md-6 col-sm-12">
                      <div className="input-group">
                        <Select
                          name="District"
                          placeholder={t("District")}
                          value={selectedDistrict}
                          onChange={(e) => setselectedDistrict(e)}
                          options={masterDistrictList}
                        />
                      </div>
                    </div>
                  </div>
                </>
              )}
            </Form.Group>

            <hr className="text-white border-top" />
            <label className="my-1">{t("Default Map View")}</label>

            <Row>
              <Col>
                <DefaultMapView
                  onMove={(e) => setcommunityLocation(e)}
                  location={communityLocation}
                />
              </Col>
            </Row>
          </div>
          <div className="text-center card-footer">
            <button type="submit" className="mr-3 btn btn-primary btn-sm">
              <i className="fa fa-dot-circle-o"></i> {t("Save and Continue")}{" "}
            </button>
          </div>
        </form>
      </div>
      <TemplatePreviewModal
        isOpen={modal}
        toggleModal={toggleModal}
        currentNode={currentNode}
      />
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId ? communityData.communityId : null,
    communityData: communityData,
    roleId: communityData.roleId ? communityData.roleId : "",
  };
};

export default connect(mapStateToProps, { setUserDetail, setupdateNavbar })(
  Communitysetup
);
