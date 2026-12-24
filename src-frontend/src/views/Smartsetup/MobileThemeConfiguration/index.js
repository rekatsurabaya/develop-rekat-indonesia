import React, { useState, useEffect } from "react";
import { connect } from "react-redux";
import Select from "react-select";
import { Button, Accordion, Card, Row, Col } from "react-bootstrap";
import { useAccordionToggle } from "react-bootstrap/AccordionToggle";
import Carousel from 'react-bootstrap/Carousel';
import { useTranslation } from "react-i18next";
import {
  Dropdown,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
} from "reactstrap";
import * as URL from "../../../services/urls";
import { lightThemes, darkThemes, yellowTheme, violetTheme, purpleTheme, skyblueTheme, dark_blueTheme, dark_whiteTheme, dark_yellowTheme, dark_cyanTheme } from "./configColor";
import API from "../../../services";
import Loader from "../../../components/loaders/loader";
import { successWarning, showAlert, successAlert } from "../../../components/core/errorhandling";
import imgUrl from "../../../assets/images/imgurl.js";


const MobileTheme = ({ communityData, languageId, goToNext, nextTab, isCloningAVailable, UUID }) => {
  console.log(lightThemes)
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(false);
  const [customTheme, setcustomTheme] = useState([{}]);
  const [colorThemeChange, setcolorThemeChange] = useState(null);
  const [cmsData, setcmsData] = useState({
    "value": 1,
    "label": "Card"
  });
  const [homemenuData, sethomemenuData] = useState({
    "value": 2,
    "label": "List"
  });
  const [reportData, setreportData] = useState({
    "value": 3,
    "label": "Tile"
  });
  const [surveyData, setsurveyData] = useState({
    "value": 4,
    "label": "Widget"
  });
  const themeColor = [
    { value: 'custom', label: 'Custom' },
    { value: 'light', label: 'Light' },
    { value: 'dark', label: 'Dark' },
    { value: 'yellow', label: 'Yellow' },
    { value: 'violet', label: 'Violet' },
    { value: 'purple', label: 'Purple' },
    { value: 'skyblue', label: 'Skyblue' },
    { value: 'dark_blue', label: 'Dark_blue' },
    { value: 'dark_white', label: 'Dark_white' },
    { value: 'dark_yellow', label: 'Dark_yellow' },
    { value: 'dark_cyan', label: 'Dark_cyan' }

  ];
  const layoutmapoptions = [{
    "value": 1,
    "label": "card"
  }, {
    "value": 2,
    "label": "list"
  }, {
    "value": 3,
    "label": "tile"
  }, {
    "value": 4,
    "label": "Widget"
  }]
  const [confId, setconfId] = useState({
    "communityId": UUID,
    "isActive": true,
    "sectionId": 0,
    "sectionName": "Mobile Config",
    "userConsentFlag": true,
    "feedbackMobileFlag": false,
    "feedbackDesktopFlag": false
  });

  const [bodyFont, setBodyFont] = useState([
    { label: "Open Sans", value: "{'url':'https://fonts.google.com/specimen/Open+Sans','name':'Open Sans'}" },
    { label: "Libre Baskerville", value: "{'url':'https://fonts.google.com/specimen/Source+Sans+Pro','name':'Libre Baskerville'}" },
    { label: "Space Mono", value: "{'url':'https://fonts.google.com/specimen/Space+Mono','name':'Space Mono'}" },
    { label: "Old Standard TT", value: "{'url':'https://fonts.google.com/specimen/Old+Standard+TT','name':'Old Standard TT'}" },
    { label: "Karla", value: "{'url':'https://fonts.google.com/specimen/Karla','name':'Karla'}" },
    { label: "Proza Libre", value: "{'url':'https://fonts.google.com/specimen/Alegreya','name':'Proza Libre'}" }
  ]);

  const [headFont, setHeadFont] = useState([
    { label: "Proza Libre", value: "{'url':'https://fonts.google.com/specimen/Alegreya','name':'Proza Libre'}" },
    { label: "Libre Baskerville", value: "{'url':'https://fonts.google.com/specimen/Source+Sans+Pro','name':'Libre Baskerville'}" },
    { label: "Bio Rhyme", value: "{'url':'https://fonts.google.com/specimen/BioRhyme','name':'Bio Rhyme'}" },
    { label: "Cabin", value: "{'url':'https://fonts.google.com/specimen/Cabin','name':'Cabin'}" },
    { label: "Rubik", value: "{'url':'https://fonts.google.com/specimen/Rubik','name':'Rubik'}" },
    { label: "Nunito", value: "{'url':'https://fonts.google.com/specimen/Nunito','name':'Nunito'}" }
  ]);

  const [lightTheme, setlightTheme] = useState(lightThemes);
  const [inputFields, setinputFields] = useState(lightTheme);
  const [darkTheme, setdarkTheme] = useState(darkThemes);
  const [yelloThem, setyelloThem] = useState(yellowTheme);
  const [violetThem, setvioletThem] = useState(violetTheme);
  const [purpleThem, setpurpleThem] = useState(purpleTheme);
  const [skyblueThem, setskyblueThem] = useState(skyblueTheme);
  const [dark_blueThem, setdark_blueThem] = useState(dark_blueTheme);
  const [dark_whiteThem, setdark_whiteThem] = useState(dark_whiteTheme);
  const [dark_yellowThem, setdark_yellowThem] = useState(dark_yellowTheme);
  const [dark_cyanThem, setdark_cyanThem] = useState(dark_cyanTheme);
  const [selectedBodyFont, setSelectedBodyFont] = useState();
  const [selectedHeadFont, setSelectedHeadFont] = useState();

  const [inputFieldsLabel, setinputFieldsLabel] = useState([{
    "primary-bg-color": t('Body/Page'),
    "lang-icon-background": t("Cards/Content Holders"),
    "bottomsheet-bg-color": t("Bottomsheet"),
    "search-box-background": t("Search box"),
    "chat-header-background": t("Chat message input box"),
    "chat-sentmsg-background": t("Chat Sent message"),
    "chat-repliesmsg-background": t("Chat Replies"),
    "button-primary-color": t("Primary button background"),
    "button-secondary-color": t("Secondary button background"),
    "body-font-family": t("Body font"),
    "heading-font-family": t("Heading font"),
    "base-dark-color": t("Base primary color"),
    "base-dark-grey": t("Base secondary color"),
    "back-arrow-color": t("Header icon colors"),
    "input-border-grey": t("Input fields border color"),
    "bottompaper-nav-color": t("Bottomsheet navigation text color"),
    "bottomnav-active-color": t("Bottomsheet navigation active color"),
    "chat-sentmsg-color": t("Chat sent message text color"),
    "chat-repliesmsg-color": t("Chat Replies text color"),
    "contentaction-box-color": t("contentaction-box-color"),
    "chatbtmmenu-bg-color": t("chatbtmmenu-bg-color"),
    "tour-text-color": t("tour-text-color"),
    "tour-bg-color": t("tour-bg-color"),
    "tour-activedot-color": t("tour-activedot-color"),
    "tour-badge-color": t("tour-badge-color"),
    "bottom-navigation-background": t("bottom navigation background"),
    "loader-background-color": t("loader background color")
  }]);

  useEffect(() => {
    let oRequest = {
      id: UUID,
    },
      oBrandingRequest = {
        communityId: UUID
      },
      ogetConfigDetails = API.post(URL.getCommunitySectionLinking, oBrandingRequest);
    Promise.all([ogetConfigDetails])
      .then(([configdata]) => {
        setLoading(false);
        // console.log(configdata.data.data)
        if (configdata.data.data.length != 0) {
          // console.log(configdata.data.data[0].layoutMap['cms'][0])
          if (Object.keys(configdata.data.data[0].layoutMap).length != 0) {
            setcmsData({ value: configdata.data.data[0].layoutMap['cms'][0].id, label: configdata.data.data[0].layoutMap['cms'][0].layoutname })
            sethomemenuData({ value: configdata.data.data[0].layoutMap['homemenu'][0].id, label: configdata.data.data[0].layoutMap['homemenu'][0].layoutname })
            setreportData({ value: configdata.data.data[0].layoutMap['report'][0].id, label: configdata.data.data[0].layoutMap['report'][0].layoutname })
            setsurveyData({ value: configdata.data.data[0].layoutMap['survey'][0].id, label: configdata.data.data[0].layoutMap['survey'][0].layoutname })
          }


          //confId.sectionId == null ? confId.sectionId = 0 : confId.sectionId;
          //return confId.sectionName == null ? confId.sectionName = "Mobile Config" : confId.sectionName;
          if (configdata.data.data[0].id == null) {
            let data = {
              communityId: configdata.data.data[0].communityId,
              createdBy: configdata.data.data[0].createdBy,
              createdDate: configdata.data.data[0].createdDate,
              feedbackDesktopFlag: configdata.data.data[0].feedbackDesktopFlag,
              feedbackMobileFlag: configdata.data.data[0].feedbackMobileFlag,
              isActive: configdata.data.data[0].isActive,
              keyValueMap: configdata.data.data[0].keyValueMap,
              lastModifiedBy: configdata.data.data[0].lastModifiedBy,
              lastModifiedDate: configdata.data.data[0].lastModifiedDate,
              sectionId: configdata.data.data[0].sectionId == null ? 0 : configdata.data.data[0].sectionId,
              sectionName: configdata.data.data[0].sectionName == null ? 'Mobile Config' : configdata.data.data[0].sectionName,
              layoutMap: Object.keys(configdata.data.data[0].layoutMap).length != 0 ? configdata.data.data[0].layoutMap : {},
              templateId: configdata.data.data[0].templateId,
              userConsentFlag: configdata.data.data[0].userConsentFlag
            }
            setconfId(data);
            console.log(confId)
            // setinputFields(confId.keyValueMap)
          } else {
            console.log(configdata.data.data[0])
            //confId.layoutMap = Object.keys(configdata.data.data[0].layoutMap).length != 0 ? configdata.data.data[0].layoutMap : {},
            setconfId(configdata.data.data[0])

            //setinputFields(confId.keyValueMap)
          }


        }
        if (Object.keys(configdata.data.data[0].keyValueMap).length != 0) {
          let confiDataArr = []
          Object.keys(configdata.data.data[0].keyValueMap).map((i, v) => {

            // console.log(i, configdata.data.data[0].keyValueMap[i])
            var obj = {}
            obj[i] = configdata.data.data[0].keyValueMap[i];
            confiDataArr.push(obj)
          })
          console.log(confiDataArr)
          setcustomTheme(confiDataArr);
          setinputFields(confiDataArr)
        }

      })
      .catch((e) => {
        console.log(e);
        showAlert();
        setLoading(false);
      });
  }, [UUID]);

  const handleAddfileds = () => {
    setinputFields([...inputFields, {}]);
  }

  const freq1Function = (e, index, value) => {
    let temparray = inputFields.slice();
    if (temparray[index] == undefined) {
      temparray[index] = {
        textName: "",
        textColor: "",
      }
    }

    if (value == "textName") {
      if (Object.entries(temparray[index])[0] != undefined) {
        temparray[index][e.target.value] = Object.entries(temparray[index])[0][1];
      } else {
        temparray[index][e.target.value] = '#fff';
      }

    } else if (value == "textColor") {
      temparray[index][Object.keys(temparray[index])] = e.target == undefined ? e.value : e.target.value;
    } else if (value == "textFont") {
      var val = e.value.replace(/'/g, '"');
      temparray[index][Object.keys(temparray[index])] = val
    }
    setinputFields(temparray);
  }

  const handleSubmit = (e) => {
    e.preventDefault();
    setLoading(true);
    console.log(cmsData)
    var resultObject = inputFields.reduce(function (result, currentObject) {
      for (var key in currentObject) {
        if (currentObject.hasOwnProperty(key)) {
          result[key] = currentObject[key];
        }
      }
      return result;
    }, {});
    confId.keyValueMap = resultObject;
    confId.layoutMap = {
      "cms": [
        {
          "id": cmsData.value,
          "layoutname": cmsData.label
        }
      ],
      "homemenu": [
        {
          "id": homemenuData.value,
          "layoutname": homemenuData.label
        }
      ],
      "report": [
        {
          "id": reportData.value,
          "layoutname": reportData.label
        }
      ],
      "survey": [
        {
          "id": surveyData.value,
          "layoutname": surveyData.label
        }]
    }
    console.log(cmsData)
    let oSaveConfigDetails = API.post(URL.addCommunitySectionLinking, confId);
    console.log(oSaveConfigDetails)
    Promise.all([oSaveConfigDetails])
      .then(([oDataConfigList]) => {
        console.log(oDataConfigList)
        if (oDataConfigList.status == "400") {
          showAlert();
          setLoading(false);
        } else {
          successAlert(t('Mobile Theme Updated Successfully'), () => {
          });
          setLoading(false);
        }

      })
      .catch((e) => {
        showAlert();
        setLoading(false);
      });
  };

  const handlethemeColor = (e) => {
    console.log(e)
    setcolorThemeChange(e)
    if (e.value == "light") {
      setinputFields(lightTheme)
    } else if (e.value == "dark") {
      setinputFields(darkTheme)
    } else if (e.value == "yellow") {
      console.log(e.value, yelloThem)
      setinputFields(yelloThem)
    } else if (e.value == "violet") {
      setinputFields(violetThem)
    } else if (e.value == "purple") {
      setinputFields(purpleThem)
    } else if (e.value == "skyblue") {
      setinputFields(skyblueThem)
    } else if (e.value == "dark_blue") {
      setinputFields(dark_blueThem)
    } else if (e.value == "dark_white") {
      setinputFields(dark_whiteThem)
    } else if (e.value == "dark_yellow") {
      setinputFields(dark_yellowTheme)
    } else if (e.value == "dark_cyan") {
      setinputFields(dark_cyanTheme)
    } else {

      setinputFields(customTheme)
    }
  }



  return (
    <>
      <div className="row">
        <div className="col-sm-6">
          <div className="selectThemeDropdown">
            <div className="form-group">
              <label for="head" className="text-white">{t('Select Theme')}</label>
              <Select options={themeColor}
                value={colorThemeChange ? colorThemeChange : ""}
                onChange={e => handlethemeColor(e)} />
            </div>
          </div>
          <div className="mobileTemplateConfigSection">
            <div className="form-group row">
              <h1 className="mobileTextheading px-3">{t('Layout options')}</h1>
              <div className="col-lg-12">
                <div id="example-collapse-text" className="pt-2">
                  <div className="form-group row">
                    <label for="head" className="col-6 text-white">CMS</label>
                    <Select
                      isMulti={false}
                      name="cmsData"
                      className="col-4"
                      options={layoutmapoptions}
                      value={cmsData}
                      onChange={(e) => setcmsData(e)}
                    />
                  </div>
                </div>
                <div id="example-collapse-text" className="pt-2">
                  <div className="form-group row">
                    <label for="head" className="col-6 text-white">Homemenu</label>
                    <Select
                      isMulti={false}
                      name="homemenuData"
                      className="col-4"
                      options={layoutmapoptions}
                      value={homemenuData}
                      onChange={(e) => sethomemenuData(e)}
                    />
                  </div>
                </div>
                <div id="example-collapse-text" className="pt-2">
                  <div className="form-group row">
                    <label for="head" className="col-6 text-white">Report</label>
                    <Select
                      isMulti={false}
                      name="reportData"
                      className="col-4"
                      options={layoutmapoptions}
                      value={reportData}
                      onChange={(e) => setreportData(e)}
                    />
                  </div>
                </div>
                <div id="example-collapse-text" className="pt-2">
                  <div className="form-group row">
                    <label for="head" className="col-6 text-white">Survey</label>
                    <Select
                      isMulti={false}
                      name="surveyData"
                      className="col-4"
                      options={layoutmapoptions}
                      value={surveyData}
                      onChange={(e) => setsurveyData(e)}
                    />
                  </div>
                </div>
              </div>
            </div>
            <h1 className="mobileTextheading mobileTextheading-border-bottom"></h1>
            {inputFields.map((inputfield, index) => (
              <div id="example-collapse-text" className="pt-2">
                <div className="form-group row">
                  {index == 0 && <h1 className="mobileTextheading px-3">{t('Application Background colors')}</h1>}
                  {index == 9 && <h1 className="mobileTextheading mobileTextheading-border-bottom">{t('Application Fonts')}</h1>}
                  {index == 12 && <h1 className="mobileTextheading mobileTextheading-border-bottom">{t('Application Colors')}</h1>}
                  {inputFieldsLabel.map((i, v) => (
                    <label for="head" className="col-6 text-white">{i[Object.keys(inputfield)[0]] ? i[Object.keys(inputfield)[0]] : Object.keys(inputfield)[0]}</label>
                  ))}
                  {index <= 8 || index >= 12 ? <input className="form-control col-3" type="color" name="head" value={inputFields != undefined ? inputFields[index][Object.keys(inputFields[index])] : ''} onChange={e => freq1Function(e, index, t("textColor"))} /> : ""}
                  {index == 9 ?
                    <Select
                      isMulti={false}
                      name="bodyFont"
                      className="col-4"
                      options={bodyFont}
                      value={selectedBodyFont}
                      onChange={e => freq1Function(e, index, t("textFont"))}
                    />
                    : ""}
                  {index == 10 ?
                    <Select
                      isMulti={false}
                      name="headFont"
                      className="col-4"
                      options={headFont}
                      value={selectedHeadFont}
                      onChange={e => freq1Function(e, index, t("textFont"))}
                    />
                    : ""}
                  {index == 11 ? <input className="form-control  col-4"
                    disabled={true}
                    value={inputFields != undefined ? inputFields[index][Object.keys(inputFields[index])] : ''}
                    type="text" name="name" onChange={e => freq1Function(e, index, t("textName"))} /> : ""}
                </div>
                {/* <div className="form-group">
                            <label for="head">{inputFields[index][Object.keys(inputFields[index])]}</label>
                            <input className="form-control" type="color"  name="head" value={inputFields != undefined ? inputFields[index][Object.keys(inputFields[index])] : ''}  onChange={e => freq1Function(e, index, t("textColor"))}/>

                          </div>*/}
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
        <div className="col-sm-6">
          <div className="mobileScreenWrap mb-4 mt-2">
            <Carousel>
              <Carousel.Item>
                <img className="iphoneImage" src={imgUrl.smartphone} />
                <div className="mobileScreenDiv" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                  <div className="mobileContentWrap" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                    <div className="mobileheaderWrap">
                      <div className="mobileheaderContentDiv" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                        <p><i className="fas fa-bars" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <h3 style={{ color: inputFields[12]['base-dark-color'] }}>{t('iMonitor')}</h3>
                        <p><i className="fas fa-bell" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                      </div>

                    </div>
                    <div className="mobileMiddleContentWrap">
                      <div className="row">
                        <div className="col-sm-12">
                          <h5 className="text-center" style={{ color: inputFields[12]['base-dark-color'] }}>{t('Home')}</h5>
                        </div>
                      </div>
                      <div className="row mt-3">
                        <div className="col-sm-6">
                          <div className="card mobileIconCard" style={{ backgroundColor: inputFields[1]['lang-icon-background'] }}>
                            <p><i className="fas fa-home" style={{ color: inputFields[12]['base-dark-color'] }}></i></p>
                            <h5 style={{ color: inputFields[12]['base-dark-color'] }}>{t('Home')}</h5>
                          </div>
                        </div>
                        <div className="col-sm-6">
                          <div className="card mobileIconCard" style={{ backgroundColor: inputFields[1]['lang-icon-background'] }}>
                            <p><i className="fas fa-info-circle" style={{ color: inputFields[12]['base-dark-color'] }}></i></p>
                            <h5 style={{ color: inputFields[12]['base-dark-color'] }}>{t('Information')}</h5>
                          </div>
                        </div>
                        <div className="col-sm-6">
                          <div className="card mobileIconCard" style={{ backgroundColor: inputFields[1]['lang-icon-background'] }}>
                            <p><i className="fas fa-comments" style={{ color: inputFields[12]['base-dark-color'] }}></i></p>
                            <h5 style={{ color: inputFields[12]['base-dark-color'] }}>{t('Chat')}</h5>
                          </div>
                        </div>
                        <div className="col-sm-6">
                          <div className="card mobileIconCard" style={{ backgroundColor: inputFields[1]['lang-icon-background'] }}>
                            <p><i className="fas fa-cog" style={{ color: inputFields[12]['base-dark-color'] }}></i></p>
                            <h5 style={{ color: inputFields[12]['base-dark-color'] }}>{t('Settings')}</h5>
                          </div>
                        </div>

                      </div>
                    </div>
                    <div className="mobileFooterContentWrap" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                      <div className="mobileFooterDiv">
                        <p><i className="fas fa-home" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-info-circle" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-comments" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-cog" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                      </div>
                    </div>
                  </div>
                </div>

              </Carousel.Item>
              <Carousel.Item>
                <img className="iphoneImage" src={imgUrl.smartphone} />
                <div className="mobileScreenDiv" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                  <div className="mobileContentWrap" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                    <div className="mobileheaderWrap">
                      <div className="mobileheaderContentDiv" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                        <p><i className="fas fa-bars" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <h3 style={{ color: inputFields[12]['base-dark-color'] }}>{t('iMonitor')}</h3>
                        <p><i className="fas fa-bell" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                      </div>

                    </div>
                    <div className="mobileMiddleContentWrap">
                      <div className="row">
                        <div className="col-sm-12">
                          <h5 className="text-center" style={{ color: inputFields[12]['base-dark-color'] }}>{t('Information')}</h5>
                        </div>
                      </div>
                      <div className="row mt-3">
                        <div className="col-sm-12">
                          <div className="card mobileIconCard" style={{ backgroundColor: inputFields[1]['lang-icon-background'] }}>
                            <p className="informationsection-p-tag" style={{ color: inputFields[12]['base-dark-color'] }}>
                              {t("Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and")}
                            </p>

                          </div>
                        </div>

                      </div>
                    </div>
                    <div className="mobileFooterContentWrap" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                      <div className="mobileFooterDiv">
                        <p><i className="fas fa-home" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-info-circle" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-comments" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-cog" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                      </div>
                    </div>
                  </div>
                </div>

              </Carousel.Item>
              <Carousel.Item>
                <img className="iphoneImage" src={imgUrl.smartphone} />
                <div className="mobileScreenDiv" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                  <div className="mobileContentWrap" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                    <div className="mobileheaderWrap">
                      <div className="mobileheaderContentDiv" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                        <p><i className="fas fa-bars" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <h3 style={{ color: inputFields[12]['base-dark-color'] }}>{t("iMonitor")}</h3>
                        <p><i className="fas fa-bell" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                      </div>

                    </div>
                    <div className="mobileMiddleContentWrap">
                      <div className="row">
                        <div className="col-sm-12">
                          <h5 className="text-center" style={{ color: inputFields[12]['base-dark-color'] }}>Chat</h5>
                        </div>
                      </div>
                      <div className="row mt-2">
                        <div className="col-sm-12">
                          <div className="card chatsSectionCard" style={{ backgroundColor: inputFields[1]['lang-icon-background'] }}>

                            <div className="card-header">
                              <div className="chat-user-header">
                                <p className="mb-0" style={{ color: inputFields[12]['base-dark-color'] }}><i className="fas fa-user-circle pr-3" style={{ color: inputFields[12]['base-dark-color'] }}></i> <span>{t('Jhon')}</span></p>
                              </div>
                            </div>
                            <div className="card-body pb-1">
                              <div className="chat-user-body">
                                <div className="chatusersend">
                                  <p>{t("Hi Roshan")}</p>
                                  <span>{t("You 20/09/2020 17:00")}</span>
                                </div>
                                <div className="chatuserreceived">
                                  <p>{t("Hello Nirav")}</p>
                                  <span>{t("Roshan 20/09/2020 17:00")}</span>
                                </div>
                              </div>
                            </div>
                            <div className="card-footer pb-0">
                              <div className="chat-user-footer d-flex justify-content-center">

                                <p className="mr-3 mb-0 pt-2"><i className="fas fa-paperclip" style={{ color: inputFields[12]['base-dark-color'] }}></i></p>
                                <form>
                                  <div className="form-group">
                                    <input type="text" className="form-control" />
                                  </div>
                                </form>
                                <p className="ml-3 mb-0 pt-2"><i className="fas fa-caret-right" style={{ color: inputFields[12]['base-dark-color'] }}></i></p>

                              </div>
                            </div>
                          </div>
                        </div>

                      </div>
                    </div>
                    <div className="mobileFooterContentWrap" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                      <div className="mobileFooterDiv">
                        <p><i className="fas fa-home" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-info-circle" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-comments" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-cog" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                      </div>
                    </div>
                  </div>
                </div>

              </Carousel.Item>

              <Carousel.Item>
                <img className="iphoneImage" src={imgUrl.smartphone} />
                <div className="mobileScreenDiv" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                  <div className="mobileContentWrap" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                    <div className="mobileheaderWrap">
                      <div className="mobileheaderContentDiv" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                        <p><i className="fas fa-bars" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <h3 style={{ color: inputFields[12]['base-dark-color'] }}>{t("iMonitor")}</h3>
                        <p><i className="fas fa-bell" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                      </div>

                    </div>
                    <div className="mobileMiddleContentWrap">
                      <div className="row">
                        <div className="col-sm-12">
                          <h5 className="text-center" style={{ color: inputFields[12]['base-dark-color'] }}>{t('Settings')}</h5>
                        </div>
                      </div>
                      <div className="row mt-3">
                        <div className="col-sm-12">
                          <div className="card mobileIconCard" style={{ backgroundColor: inputFields[1]['lang-icon-background'] }}>
                            <p className="mobileContentSettingsIcons my-2" style={{ color: inputFields[12]['base-dark-color'] }}><i className="fas fa-user mr-2" style={{ color: inputFields[12]['base-dark-color'] }}></i>
                              {t('User profile')}</p>
                            <p className="mobileContentSettingsIcons my-2" style={{ color: inputFields[12]['base-dark-color'] }}><i className="fas fa-user mr-2" style={{ color: inputFields[12]['base-dark-color'] }}></i>
                              {t('User login')}</p>
                            <p className="mobileContentSettingsIcons my-2" style={{ color: inputFields[12]['base-dark-color'] }}><i className="fas fa-clipboard mr-2" style={{ color: inputFields[12]['base-dark-color'] }}></i>
                              {t('Terms and conditions')}</p>
                            <p className="mobileContentSettingsIcons my-2" style={{ color: inputFields[12]['base-dark-color'] }}><i className="fas fa-power-off mr-2" style={{ color: inputFields[12]['base-dark-color'] }}></i>
                              {t('Reset')}</p>
                            <p className="mobileContentSettingsIcons my-2" style={{ color: inputFields[12]['base-dark-color'] }}><i className="fas fa-desktop mr-2" style={{ color: inputFields[12]['base-dark-color'] }}></i>
                              {t('V.1.0.0')}</p>
                            {/* <h5 style={{ color: inputFields[12]['base-dark-color'] }}></h5> */}
                          </div>
                        </div>

                      </div>
                    </div>
                    <div className="mobileFooterContentWrap" style={{ backgroundColor: inputFields[0]['primary-bg-color'] }}>
                      <div className="mobileFooterDiv">
                        <p><i className="fas fa-home" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-info-circle" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-comments" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                        <p><i className="fas fa-cog" style={{ color: inputFields[14]['back-arrow-color'] }}></i></p>
                      </div>
                    </div>
                  </div>
                </div>

              </Carousel.Item>
            </Carousel>
          </div>
        </div>
      </div>
      <div className="text-center card-footer">
        <button type="submit" className="mr-3 btn btn-primary btn-sm" onClick={e => handleSubmit(e)}>
          <i className="fa fa-dot-circle-o"></i>  {t("Save")}{" "}
        </button>
      </div>

    </>
  )
};
const mapStateToProps = ({ communityData, isCloningAVailable }) => {
  return { communityData: communityData, UUID: communityData.communityId ? communityData.communityId : null, languageId: 1, isCloningAVailable };
};
export default connect(mapStateToProps, null)(MobileTheme);
