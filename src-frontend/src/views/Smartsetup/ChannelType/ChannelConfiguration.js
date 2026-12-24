import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { Form, Row, Col, Card, Button, ListGroup } from "react-bootstrap";
import Select from "react-select";
import { connect } from "react-redux";
import Loader from "../../../components/loaders/loader";
import * as URL from "../../../services/urls";
import API from "../../../services";
import ConfigurationModal from "./ConfigurationModal";
import swal from "sweetalert";
import { debounce } from "lodash";
import { showAlert } from "../../../components/core/errorhandling";

import InputComponent from "../../../components/Custom/InputComponent";
const ChannelConfiguration = ({
  mobileSection,
  UUID,
  productConfiguration,
  customConfiguration,
  languageId,
}) => {
  const [t] = useTranslation();
  const [selectedChannels, setselectedChannels] = useState([]);
  const [selectedRasaChannels, setselectedRasaChannels] = useState([]);
  const [isWhatsAppSelected, setWhatsAppSelected] = useState(false);
  const [isFacebookSelected, setFacebookSelected] = useState(false);
  const [channelList, setchannelList] = useState([]);
  const [LanguageList, setLanguageList] = useState([]);
  const [mobileSectionList, setMobileList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedComponent, setSelectedComponent] = useState([]);
  const [SMSCheck, setSMSCheck] = useState(false);
  const [IVRSCheck, setIVRSCheck] = useState(false);
  const [USSDCheck, setUSSDCheck] = useState(false);
  const [selectedLanguages, setLanguageSelected] = useState([]);
  const [modal, setModal] = useState(false);
  const [baseNode, setBaseNode] = useState(null);
  const [isEdit, setIsEdit] = useState(false);
  const [currentNode, setCurrentnode] = useState(null);
  const [whatsappKey, setWhatsAppKey] = useState("");
  const [whatsappid, setWhatsAppId] = useState("");
  const [facebookkey, setFacebookKey] = useState("");
  const [facebookappid, setFacebookAppId] = useState("");
  const [enableBot, setEnableBotValue] = useState(false);
  const [enableWhatsappBot, setEnableWhatsappBotValue] = useState(false);
  const [whatsappBotUrl, setwhatsappBotUrl] = useState("");
  const [reloadPage, setReloadPage] = useState(false);
  const [botConfigurations, setBotConfigurationList] = useState([]);
  const [selectedUSSDOption, setSelectedUSSDOption] = useState([]);
  const [ussdOptions, setUssdOptions] = useState([]);
  const [serviceCode, setServiceCode] = useState("");
  const [ivrAccountSId, setIvrAccountSId] = useState("");
  const [ivrauthToken, setIvrauthToken] = useState("");
  const [ivrfromNumber, setIvrfromNumber] = useState("");
  const [smsAccountSId, setSmsAccountSId] = useState("");
  const [smsauthToken, setSmsauthToken] = useState("");
  const [smsfromNumber, setSmsfromNumber] = useState("");
  const [isCustomConfiguration, setCustomConfiguration] = useState(false);
  const [isProductConfiguration, setProductConfiguration] = useState(true);
  const [langaugeUrl, setlangaugeUrl] = useState([]);
  const [botNameTxt, setbotNameTxt] = useState(null);
  const [gender, setGender] = useState([]);
  const [genderList, setGenderList] = useState([]);
  const [providers, setProviderList] = useState([]);
  const [smsProviders, setSMSProviders] = useState([]);
  const [selectedSMSProvider, setSelectedSMSProvider] = useState(null);
  const [ivrsProviders, setIVRSProviders] = useState([]);
  const [selectedIVRSProvider, setSelectedIVRSProvider] = useState(null);
  const [ivrsSetUpKeys, setIVRSSetUpKeys] = useState([]);
  const [IVRSKey, setIVRSKey] = useState([]);
  const [smsSetUpKeys, setSMSSetUpKeys] = useState([]);
  const [SMSKey, setSMSKey] = useState([]);

  useEffect(() => {
    let oMasterListReq = API.post(URL.getMasterChannelTypeList),
      oLanguagesList = API.post(URL.getCommunityWiseLanguages, {
        communityId: UUID,
      }),
      oChannelList = API.post(URL.getCommunityChannelConfiguration, {
        communityId: UUID,
      }),
      oBotConfigurationList = API.post(URL.getPhrasesForVoiceBot, {
        communityId: UUID,
        languageId: languageId,
      }),
      oProviderList = API.post(URL.getMasterProviderList);
    Promise.all([
      oMasterListReq,
      oChannelList,
      oLanguagesList,
      oBotConfigurationList,
      oProviderList,
    ])
      .then(
        ([
          masterlist,
          selectedList,
          languagesList,
          botConfigurationList,
          providerList,
        ]) => {
          let aMasterList = masterlist.data.data,
            oLanguagesList = languagesList.data.data,
            oBotConfigurationList = botConfigurationList.data.data,
            oProviders = providerList.data.data;

          if (oProviderList) {
            setProviderList(oProviders);
          }
          //Set language options//
          let aFinalList1 = oLanguagesList.map((e) => {
            return {
              value: e.languageId,
              label: e.languageName,
              ...e,
            };
          });
          setLanguageList(aFinalList1);
          //End Set language options//

          let oSelectedlist = selectedList.data.data
            ? selectedList.data.data
            : null;
          if (Array.isArray(aMasterList)) {
            let aFinalList = aMasterList.map((e) => {
              return {
                value: e.id,
                label: e.channelName,
                ...e,
              };
            });
            setchannelList(aFinalList);
          }
          let aUSSDOptionList = [
            { value: "Africastalking", label: "Africastalking" },
          ];
          setUssdOptions(aUSSDOptionList);
          if (oSelectedlist) {
            setProductConfiguration(oSelectedlist.isVoiceBotEnabled);
            setCustomConfiguration(oSelectedlist.isRasaBotEnabled);
            var obj = { data: [] };
            var dbGenders = [];
            oSelectedlist.voiceBotEnabledLanguages.map((e) => {
              obj.data.push(e.rasaBotLanguageUrls);
              // setlangaugeUrl(e.rasaBotLanguageUrls)
              dbGenders.push({
                value: e.genderAsPerLanguageForRasaBot,
                label: e.genderAsPerLanguageForRasaBot,
              });
            });
            setlangaugeUrl(obj.data);
            setGender(dbGenders);
            setbotNameTxt(oSelectedlist.botName);
            setwhatsappBotUrl(
              oSelectedlist.voiceBotEnabledLanguages[0].whatsAppBotUrls
            );
            //setlangaugeUrl(oSelectedlist.languageUrlsForRasaBot);
            let {
                channelDetails,
                isBotEnabled,
                voiceBotEnabledLanguages,
                configurationType,
                vasConfigDetails,
              } = oSelectedlist,
              aFinalChannels = Array.isArray(channelDetails)
                ? channelDetails.map((e) => {
                    if (customConfiguration && e.channelName == "WhatsApp") {
                      setWhatsAppId(e.channelAppId);
                      setWhatsAppKey(e.channelKey);
                    }
                    if (customConfiguration && e.channelName == "Facebook") {
                      setFacebookAppId(e.channelAppId);
                      setFacebookKey(e.channelKey);
                    }
                    return {
                      value: e.channelId,
                      label: e.channelName,
                      ...e,
                    };
                  })
                : [];

            let arasaData = (oSelectedlist.rasaChannelDetails || []).map(
              (e) => {
                return {
                  value: e.channelId,
                  label: e.channelName,
                  ...e,
                };
              }
            );

            setselectedRasaChannels(arasaData);

            if (customConfiguration && configurationType == "custom") {
              setselectedChannels(aFinalChannels);
              setEnableBotValue(isBotEnabled);
              setEnableWhatsappBotValue(
                voiceBotEnabledLanguages[0].enableWhatsappBot
              );
              setChannelSelected(aFinalChannels);
              let aFinalLanguages = Array.isArray(voiceBotEnabledLanguages)
                ? voiceBotEnabledLanguages.map((e) => {
                    return {
                      value: e.languageId,
                      label: e.languageName,
                      ...e,
                    };
                  })
                : [];
              setLanguageSelected(aFinalLanguages);
              vasConfigDetails.map((e) => {
                if (e.ussdProvider !== "") {
                  setUSSDCheck(true);
                  if (e.ussdProvider !== "") {
                    setSelectedUSSDOption(aUSSDOptionList[0]);
                  }
                  setServiceCode(e.ussdServiceCode);
                }

                if (e.ivrProvider !== "") {
                  const ivrKeys = [
                    e.ivrAccountSid,
                    e.ivrAuthToken,
                    e.ivrFromNumber,
                  ];

                  const getSetUpKeys =
                    oProviders.length > 1
                      ? oProviders.filter(
                          (x) => x.providername === e.ivrProvider
                        )
                      : undefined;
                  const getIVRS =
                    oProviders.length > 1
                      ? oProviders.filter((x) => x.channelname === "IVRS")
                      : undefined;

                  const aTempIVRSProviders = [];
                  getIVRS.forEach((x) => {
                    aTempIVRSProviders.push({
                      label: x.providername,
                      value: x.providername,
                    });
                  });

                  setIVRSCheck(true);
                  setIVRSProviders(aTempIVRSProviders);
                  setSelectedIVRSProvider({
                    label: e.ivrProvider,
                    value: e.ivrProvider,
                  });
                  setIVRSSetUpKeys(getSetUpKeys[0].setupkeys);
                  setIVRSKey(ivrKeys);
                }

                if (e.smsProvider !== "") {
                  const smsKeys =
                    e.smsProvider === "360dialog"
                      ? [e.smsAuthToken]
                      : [e.smsAccountSid, e.smsAuthToken, e.smsFromNumber];

                  const getSetUpKeys =
                    oProviders.length > 1
                      ? oProviders.filter(
                          (x) => x.providername === e.smsProvider
                        )
                      : undefined;
                  const getSMS =
                    oProviders.length > 1
                      ? oProviders.filter((x) => x.channelname === "SMS")
                      : undefined;

                  const aTempSMSProviders = [];
                  getSMS.forEach((x) => {
                    aTempSMSProviders.push({
                      label: x.providername,
                      value: x.providername,
                    });
                  });

                  setSMSCheck(true);
                  setSMSProviders(aTempSMSProviders);
                  setSelectedSMSProvider({
                    label: e.ivrProvider,
                    value: e.ivrProvider,
                  });
                  setSMSSetUpKeys(getSetUpKeys[0].setupkeys);
                  setSMSKey(smsKeys);
                } else {
                  setUSSDCheck(false);
                  setIVRSCheck(false);
                  setSMSCheck(false);
                }
              });
            } else if (productConfiguration && configurationType == "product") {
              vasConfigDetails.map((e) => {
                if (e.serviceType === "USSD") {
                  setUSSDCheck(true);
                  if (e.ussdProvider !== "") {
                    setSelectedUSSDOption(aUSSDOptionList[0]);
                  }
                } else if (e.serviceType === "IVR") {
                  setIVRSCheck(true);
                } else if (e.serviceType === "SMS") {
                  setSMSCheck(true);
                } else {
                  setUSSDCheck(false);
                  setIVRSCheck(false);
                  setSMSCheck(false);
                }
              });
              setselectedChannels(aFinalChannels);
              setEnableBotValue(isBotEnabled);
              setEnableWhatsappBotValue(
                voiceBotEnabledLanguages[0].isWhatsAppBotEnabled
              );
              setChannelSelected(aFinalChannels);
              let aFinalLanguages = Array.isArray(voiceBotEnabledLanguages)
                ? voiceBotEnabledLanguages.map((e) => {
                    return {
                      value: e.languageId,
                      label: e.languageName,
                      ...e,
                    };
                  })
                : [];
              setLanguageSelected(aFinalLanguages);
            }
          }

          if (oBotConfigurationList && Array.isArray(oBotConfigurationList)) {
            let aFinalList = oBotConfigurationList.map((e) => {
              return {
                id: e.id,
                componentId: e.componentId,
                componentName: e.componentName,
                ...e,
              };
            });
            setBotConfigurationList(aFinalList);
          }

          /* if (Array.isArray(oLanguagesList)) {
                 console.log(aFinalList)
                 let aFinalList = oLanguagesList.map(e => {
                     return {
                         value: e.languageId,
                         label: e.languageName,
                         ...e
                     }
                 })
                 setLanguageList(aFinalList);
            }*/

          let genders = [
            { value: "Male", label: "Male" },
            { value: "Female", label: "Female" },
            { value: "Both", label: "Both" },
          ];
          setGenderList(genders);

          let components = [];
          mobileSection = mobileSection.filter(function (obj) {
            if (
              obj.isactive &&
              obj.visible &&
              obj.label !== "Get Access" &&
              obj.label !== "Get Connected"
            ) {
              components.push(obj);
            } else if (
              obj.label !== "Get Access" &&
              obj.label !== "Get Connected"
            ) {
              if (obj.childs != null && obj.childs.length > 0) {
                obj.childs.filter(function (val) {
                  if (val.isactive && val.visible) {
                    components.push(val);
                  }
                });
              }
            }
          });

          let aMobileList = components.map((e) => {
            return {
              value: e.componentId,
              label: e.label,
              ...e,
            };
          });

          setMobileList(aMobileList);

          setLoading(false);
        }
      )
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  }, [UUID, reloadPage]);

  const setChannelSelected = (e) => {
    setWhatsAppSelected(false);
    setFacebookSelected(false);

    e.forEach((ele, idx) => {
      if (ele.label == "WhatsApp") {
        setWhatsAppSelected(true);
      }
      if (ele.label == "Facebook") {
        setFacebookSelected(true);
      }
    });
    setselectedChannels(e);
  };

  const setRasaChannels = (e) => {
    setselectedRasaChannels(e);
  };

  const setcomponent = (e) => {
    setSelectedComponent(e);
  };

  const setLanguage = (e) => {
    setLanguageSelected(e);
  };

  const addBaseNode = () => {
    setCurrentnode({ ...baseNode });
    setIsEdit(false);
    toggleModal();
  };

  const toggleModal = () => {
    if (modal) {
      setCurrentnode(null);
      setIsEdit(false);
    }
    setModal((prev) => !prev);
  };

  const handleSubmit = () => {
    setLoading(true);
    let langIds = [];
    selectedLanguages.map((e) => {
      langIds.push(e.value);
    });

    var vasServices = [];
    const vasService = {
      ivrAccountSid: "",
      ivrAuthToken: "",
      ivrFromNumber: "",
      ivrProvider: "",
      serviceType: "",
      smsAccountSid: "",
      smsAuthToken: "",
      smsFromNumber: "",
      smsProvider: "",
      ussdProvider: "",
      ussdServiceCode: "",
    };

    if (USSDCheck) {
      vasService.ussdProvider = selectedUSSDOption.value;
      vasService.ussdServiceCode = serviceCode;
    }

    if (IVRSCheck) {
      vasService.ivrAccountSid = IVRSKey.length > 0 ? IVRSKey[0] : "";
      vasService.ivrAuthToken = IVRSKey.length > 1 ? IVRSKey[1] : "";
      vasService.ivrFromNumber = IVRSKey.length > 2 ? IVRSKey[2] : "";
      vasService.ivrProvider = selectedIVRSProvider.label;
    }

    if (SMSCheck) {
      if (selectedSMSProvider.label === "360dialog") {
        vasService.smsAuthToken = SMSKey.length > 0 ? SMSKey[0] : "";
      } else {
        vasService.smsAccountSid = SMSKey.length > 0 ? SMSKey[0] : "";
        vasService.smsAuthToken = SMSKey.length > 1 ? SMSKey[1] : "";
        vasService.smsFromNumber = SMSKey.length > 2 ? SMSKey[2] : "";
      }
      vasService.smsProvider = selectedSMSProvider.label;
    }
    vasServices.push(vasService);
    let genders = [];
    gender.map((x) => {
      genders.push(x.value);
    });

    let oRequest = {
      channelDetails: selectedChannels.map(
        ({ id, channelName, channelType }) => {
          let Key = channelName == "WhatsApp" ? whatsappKey : facebookkey;
          let val = channelName == "WhatsApp" ? whatsappid : facebookappid;
          return {
            channelId: id,
            channelName,
            channelType,
            channelKey: Key,
            channelAppId: val,
          };
        }
      ),
      rasaChannelDetails: selectedRasaChannels.map(
        ({ id, channelName, channelType }) => {
          let Key = channelName == "WhatsApp" ? whatsappKey : facebookkey;
          let val = channelName == "WhatsApp" ? whatsappid : facebookappid;
          return {
            channelId: id,
            channelName,
            channelType,
            channelKey: Key,
            channelAppId: val,
          };
        }
      ),
      communityId: UUID,
      configurationType: productConfiguration ? "product" : "custom",
      isBotEnabled: enableBot,
      isWhatsAppBotEnabled: enableWhatsappBot,
      whatsAppBotUrls: [whatsappBotUrl],
      languagesForVoiceBot: langIds,
      cmsDetails: [],
      serviceDetails: [],
      vasConfigDetails: vasServices,
      isRasaBotEnabled: isCustomConfiguration,
      isVoiceBotEnabled: isProductConfiguration,
      languageUrlsForRasaBot: langaugeUrl,
      botName: botNameTxt,
      genderAsPerLanguageForRasaBot: genders,
    };

    API.post(URL.saveCommunityChannelConfiguration, oRequest)
      .then(({ data }) => {
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const handleModal = (p_data) => {
    if (!isEdit) {
      addInformation(p_data, { ...currentNode });
    } else {
      editInformation(p_data, { ...currentNode });
    }
    toggleModal();
  };

  const addInformation = (pData) => {
    API.post(URL.addPhrasesForVoiceBot, pData)
      .then(({ data }) => {
        swal(data.data, {
          icon: "success",
        });
        setReloadPage((prev) => !prev);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const editInformation = (p_edited) => {
    API.put(URL.updatePhrasesForVoiceBot, p_edited)
      .then(({ data }) => {
        swal(data.data, {
          icon: "success",
        });
        setReloadPage((prev) => !prev);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
  };

  const setEnableBot = (e) => {
    if (e.target.checked === false) {
      setCustomConfiguration(false);
      setProductConfiguration(false);
    }
    setEnableBotValue(e.target.checked);
  };

  const setEnableWhatsappBot = (e) => {
    if (e.target.checked === false) {
      setCustomConfiguration(false);
      setProductConfiguration(false);
    }
    setEnableWhatsappBotValue(e.target.checked);
  };

  const onEditClick = (evt, e) => {
    setCurrentnode(e);
    setIsEdit(true);
    toggleModal();
  };

  const setSelectedUUSSDOption = (e) => {
    setSelectedUSSDOption(e);
  };

  const setCustomConfigurationFlag = (e) => {
    if (e.target.checked == false) {
      setlangaugeUrl([]);
      setselectedRasaChannels([]);
    }
    //setProductConfiguration(!e.target.checked)
    setCustomConfiguration(e.target.checked);
  };

  const setProductConfigurationFlag = (e) => {
    //setCustomConfiguration(!e.target.checked)
    setProductConfiguration(e.target.checked);
  };

  const langaugeUrlHandle = (e, index) => {
    let temparray = langaugeUrl.slice();

    if (temparray[index] == null || temparray[index] == undefined) {
      temparray[index] = [];
    }

    if (temparray[index] != undefined) {
      temparray[index] = e.target.value;
    }
    setlangaugeUrl(temparray);
  };

  const botnameHandler = (e) => {
    setbotNameTxt(e.target.value);
  };

  const genderHandle = (e, index) => {
    let temparray = gender.slice();

    if (temparray[index] == null || temparray[index] == undefined) {
      temparray[index] = [];
    }

    if (temparray[index] != undefined) {
      temparray[index] = e;
    }
    setGender(temparray);
  };

  const onChangeIVRS = (e) => {
    setIVRSCheck(e.target.checked);
    const getIVRS =
      providers.length > 1
        ? providers.filter((x) => x.channelname === "IVRS")
        : undefined;

    const aTempIVRSProviders = [];
    getIVRS.forEach((x) => {
      aTempIVRSProviders.push({ label: x.providername, value: x.providername });
    });

    setIVRSKey([]);
    setIVRSSetUpKeys([]);
    setSelectedIVRSProvider(null);
    setIVRSProviders(aTempIVRSProviders);
  };

  const onChangeSMS = (e) => {
    setSMSCheck(e.target.checked);
    const getSms =
      providers.length > 1
        ? providers.filter((x) => x.channelname === "SMS")
        : undefined;

    const aTempSmsProviders = [];
    getSms.forEach((x) => {
      aTempSmsProviders.push({ label: x.providername, value: x.providername });
    });

    setSMSKey([]);
    setSMSSetUpKeys([]);
    setSelectedSMSProvider(null);
    setSMSProviders(aTempSmsProviders);
  };

  const setSelectedSMSProviderOption = (e) => {
    const getSetUpKeys =
      providers.length > 1
        ? providers.filter((x) => x.providername === e.label)
        : undefined;
    setSelectedSMSProvider(e);
    setSMSSetUpKeys(getSetUpKeys[0].setupkeys);
  };

  const setSelectedIVRSProviderOption = (e) => {
    const getSetUpKeys =
      providers.length > 1
        ? providers.filter((x) => x.providername === e.label)
        : undefined;
    setSelectedIVRSProvider(e);
    setIVRSSetUpKeys(getSetUpKeys[0].setupkeys);
  };

  const IVRSKeyHandle = (e, index) => {
    let temparray = IVRSKey.slice();

    if (temparray[index] == null || temparray[index] == undefined) {
      temparray[index] = [];
    }

    if (temparray[index] != undefined) {
      temparray[index] = e.target.value;
    }
    setIVRSKey(temparray);
  };

  const SMSKeyHandle = (e, index) => {
    let temparray = SMSKey.slice();

    if (temparray[index] == null || temparray[index] == undefined) {
      temparray[index] = [];
    }

    if (temparray[index] != undefined) {
      temparray[index] = e.target.value;
    }
    setSMSKey(temparray);
  };

  const renderTos = () => {
    if (botConfigurations) {
      let aContent = botConfigurations,
        oList = (
          <ListGroup>
            {aContent.map((e, _ind) => {
              return (
                <ListGroup.Item key={_ind} as={Card.Header} className="my-2">
                  {e.componentName}
                  <div className="float-right">
                    <button
                      className="btn btn-sm btn-custom bg-transparent"
                      type="button"
                      title="Edit tos"
                      onClick={(evt) => onEditClick(evt, e)}
                    >
                      <i className="fa fa-pencil-alt"></i>
                    </button>
                  </div>
                </ListGroup.Item>
              );
            })}
          </ListGroup>
        );
      return oList;
    }
    return null;
  };

  const setWhatsappURL = (e) => {
    setwhatsappBotUrl(e.target.value);
  };

  return (
    <>
      <Loader isLoading={loading} />
      <Card className="smartchanneltab">
        {/* Social-Media Channels */}
        <Card.Body>
          <label>{t("Social-Media Channels")}</label>
          <Row>
            <Col className="text-white" sm="6">
              <Form.Group>
                <Form.Label>{t("Select channel types")}</Form.Label>
                <Select
                  isMulti={true}
                  name="channels"
                  value={selectedChannels}
                  onChange={(e) => setChannelSelected(e)}
                  options={channelList}
                />
              </Form.Group>
            </Col>
          </Row>
          <Row>
            {isWhatsAppSelected && customConfiguration && (
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("WhatsApp Key")}</label>
                  <InputComponent
                    type="text"
                    name="whatsappKey"
                    placeholder={t("Enter WhatsApp Key")}
                    className="form-control"
                    id="social_whatsAppKey"
                    value={whatsappKey}
                    onChange={({ target }) => setWhatsAppKey(target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="control-label">{t("WhatsApp AppId")}</label>
                  <InputComponent
                    type="text"
                    name="whatsappid"
                    placeholder={t("Enter WhatsApp AppId")}
                    className="form-control"
                    id="social_whatsAppId"
                    value={whatsappid}
                    onChange={({ target }) => setWhatsAppId(target.value)}
                  />
                </div>
              </div>
            )}
          </Row>
          <Row>
            {isFacebookSelected && customConfiguration && (
              <div className="col-lg-6">
                <div className="form-group">
                  <label className="control-label">{t("Facebook Key")}</label>
                  <InputComponent
                    type="text"
                    name="facebookkey"
                    placeholder={t("Enter Facebook Key")}
                    className="form-control"
                    id="social_facebookKey"
                    value={facebookkey}
                    onChange={({ target }) => setFacebookKey(target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="control-label">{t("Facebook AppId")}</label>
                  <InputComponent
                    type="text"
                    name="facebookappid"
                    placeholder={t("Enter Facebook AppId")}
                    className="form-control"
                    id="social_facebookAppId"
                    value={facebookappid}
                    onChange={({ target }) => setFacebookAppId(target.value)}
                  />
                </div>
              </div>
            )}
          </Row>
          <Row>
            <Col className="text-white" sm="6">
              <Form.Label>{t("Select Component")}</Form.Label>
              <Select
                isMulti={true}
                name="components"
                value={selectedComponent}
                onChange={(e) => setcomponent(e)}
                options={mobileSectionList}
              />
            </Col>
          </Row>
          <div className="text-center mt-3">
            <Button variant="primary" onClick={handleSubmit}>
              {t("Save")}
            </Button>
          </div>
        </Card.Body>
        <hr className="text-white border-top" />
        <Card.Body>
          <label>{t("VAS Services")}</label>
          <Row className="my-3">
            <Col>
              <Form.Check type="checkbox" id={`checkbox~USSD`} custom>
                <Form.Check.Input
                  type="checkbox"
                  checked={USSDCheck}
                  onChange={(e) => setUSSDCheck((prev) => !prev)}
                />
                <Form.Check.Label>{t("USSD")}</Form.Check.Label>
              </Form.Check>
              {USSDCheck && (
                <div className="form-group mt-2">
                  <Form.Label>{t("Select")}</Form.Label>
                  <Select
                    isMulti={false}
                    name="ussdoption"
                    value={selectedUSSDOption}
                    onChange={(e) => setSelectedUUSSDOption(e)}
                    options={ussdOptions}
                  />
                </div>
              )}
              {USSDCheck && customConfiguration && (
                <div className="form-group mt-2">
                  <label className="control-label">{t("Service Code")}</label>
                  <InputComponent
                    type="text"
                    name="servicecode"
                    placeholder={t("Enter Service Code")}
                    className="form-control"
                    id="ussd_servicecode"
                    value={serviceCode}
                    onChange={({ target }) => setServiceCode(target.value)}
                  />
                </div>
              )}
            </Col>
            <Col>
              <Form.Check type="checkbox" id={`checkbox~IVRS`} custom>
                <Form.Check.Input
                  type="checkbox"
                  checked={IVRSCheck}
                  onChange={(e) => onChangeIVRS(e)}
                />
                <Form.Check.Label>{t("IVRS")}</Form.Check.Label>
              </Form.Check>
              {IVRSCheck && customConfiguration && (
                <div className="form-group mt-2">
                  <label className="control-label">
                    {t("Select Provider")}
                  </label>
                  <Select
                    isMulti={false}
                    name="smsProvider"
                    value={selectedIVRSProvider}
                    onChange={(e) => setSelectedIVRSProviderOption(e)}
                    options={ivrsProviders}
                  />
                  {ivrsSetUpKeys.map((inputfield, index) => (
                    <Form.Group className="mb-0 mt-2">
                      <Form.Label>{inputfield}</Form.Label>
                      <input
                        type="text"
                        name="url"
                        placeholder={t("Enter URL")}
                        className="form-control"
                        id="url_name"
                        onChange={(e) => IVRSKeyHandle(e, index)}
                        value={
                          IVRSKey != "" && IVRSKey[index] != undefined
                            ? IVRSKey[index]
                            : ""
                        }
                      />
                    </Form.Group>
                  ))}
                </div>
              )}
            </Col>
            <Col>
              <Form.Check type="checkbox" id={`checkbox~SMS`} custom>
                <Form.Check.Input
                  type="checkbox"
                  checked={SMSCheck}
                  onChange={(e) => onChangeSMS(e)}
                />
                <Form.Check.Label>{t("SMS")}</Form.Check.Label>
              </Form.Check>
              {SMSCheck && customConfiguration && (
                <div>
                  <div className="form-group mt-2">
                    <label className="control-label">
                      {t("Select Provider")}
                    </label>
                    <Select
                      isMulti={false}
                      name="smsProvider"
                      value={selectedSMSProvider}
                      onChange={(e) => setSelectedSMSProviderOption(e)}
                      options={smsProviders}
                    />
                    {smsSetUpKeys.map((inputfield, index) => (
                      <Form.Group className="mb-0 mt-2">
                        <Form.Label>{inputfield}</Form.Label>
                        <input
                          type="text"
                          name="url"
                          placeholder={t("Enter URL")}
                          className="form-control"
                          id="url_name"
                          onChange={(e) => SMSKeyHandle(e, index)}
                          value={
                            SMSKey != "" && SMSKey[index] != undefined
                              ? SMSKey[index]
                              : ""
                          }
                        />
                      </Form.Group>
                    ))}
                  </div>
                </div>
              )}
            </Col>
          </Row>
          <div className="text-center mt-3">
            <Button variant="primary" onClick={handleSubmit}>
              {t("Save")}
            </Button>
          </div>
        </Card.Body>

        {/* Voice Bot Configuration */}
        <hr className="text-white border-top" />
        <Card.Body>
          <label>{t("VoiceBot Configure")}</label>
          <Row className="my-3">
            <Col>
              <Form.Group>
                <Form.Check
                  type="switch"
                  id={`checkbox~enableBot`}
                  label={t("Enable bot")}
                  checked={enableBot}
                  onChange={(e) => setEnableBot(e)}
                />
              </Form.Group>
            </Col>
          </Row>
          <Row>
            <Col sm={3}>
              <Form.Group className="mb-0 mt-2">
                <Form.Label>{t("Bot Name")}</Form.Label>
                <input
                  type="text"
                  name="bot"
                  placeholder={t("Enter Bot Name")}
                  className="form-control"
                  id="bot_name"
                  onChange={(e) => botnameHandler(e)}
                  value={
                    botNameTxt != "" && botNameTxt != undefined
                      ? botNameTxt
                      : ""
                  }
                />
              </Form.Group>
            </Col>
          </Row>
          <Row className="my-3">
            {enableBot && (
              <Col className="col-6">
                <Form.Group>
                  <Form.Label>{t("Select Languages")}</Form.Label>
                  <Select
                    isMulti={true}
                    name="languages"
                    value={selectedLanguages}
                    onChange={(e) => setLanguage(e)}
                    options={LanguageList}
                    menuPortalTarget={document.body}
                    menuPosition={"fixed"}
                  />
                </Form.Group>
              </Col>
            )}
          </Row>
          <Row>
            <Col>
              {enableBot && (
                <Form.Check type="checkbox" id={`checkbox~product`} custom>
                  <Form.Check.Input
                    type="checkbox"
                    checked={isProductConfiguration}
                    onChange={(e) => setProductConfigurationFlag(e)}
                  />
                  <Form.Check.Label>
                    {t("Voice Bot Configuration")}
                  </Form.Check.Label>
                </Form.Check>
              )}
            </Col>
            <Col>
              {enableBot && (
                <Form.Check type="checkbox" id={`checkbox~customconfig`} custom>
                  <Form.Check.Input
                    type="checkbox"
                    checked={isCustomConfiguration}
                    onChange={(e) => setCustomConfigurationFlag(e)}
                  />
                  <Form.Check.Label>
                    {t("Rasa Bot Configuration")}
                  </Form.Check.Label>
                </Form.Check>
              )}
            </Col>
          </Row>
          {isCustomConfiguration && (
            <Row>
              <Col className="text-white mt-4" sm="6">
                <Form.Group>
                  <Form.Label>{t("Select channel types")}</Form.Label>
                  <Select
                    isMulti={true}
                    name="rasachannels"
                    value={selectedRasaChannels}
                    onChange={(e) => setRasaChannels(e)}
                    options={channelList}
                  />
                </Form.Group>
              </Col>
            </Row>
          )}
          {isCustomConfiguration &&
            selectedLanguages.map((inputfield, index) => (
              <Row className="my-3 mb-2">
                <Col className="col-6 mt-2">
                  <Form.Group className="mb-0 mt-2">
                    <Form.Label>{inputfield.label}</Form.Label>
                    <input
                      type="text"
                      name="url"
                      placeholder={t("Enter URL")}
                      className="form-control"
                      id="url_name"
                      onChange={(e) => langaugeUrlHandle(e, index)}
                      value={
                        langaugeUrl != "" && langaugeUrl[index] != undefined
                          ? langaugeUrl[index]
                          : ""
                      }
                    />
                  </Form.Group>
                </Col>
                <Col className="col-6 mt-2">
                  <Form.Label className="mb-0 mt-2">
                    {t("Chat Bot Voice")}
                  </Form.Label>
                  <Select
                    className="mt-1"
                    isMulti={false}
                    name="gender"
                    onChange={(e) => genderHandle(e, index)}
                    value={
                      gender != "" && gender[index] != undefined
                        ? gender[index]
                        : ""
                    }
                    options={genderList}
                  />
                </Col>
              </Row>
            ))}
          <Row className="mt-2">
            {enableBot && (
              <Col className="col-6">
                <Button
                  className="mb-4"
                  size="sm"
                  variant="primary"
                  onClick={addBaseNode}
                >
                  {t("Add Voice Configuration")}
                </Button>
              </Col>
            )}
          </Row>
          <Row>{enableBot && <Col className="col-12">{renderTos()}</Col>}</Row>
        </Card.Body>

        {/* WhatsApp Bot Configuration */}
        <hr className="text-white border-top" />
        <Card.Body>
          <label>{t("WhatsApp Bot Configure")}</label>
          {/* Toggle to enable */}

          <Row className="my-3">
            <Col>
              <Form.Group>
                <Form.Check
                  type="switch"
                  id={`checkbox~enable whatsappBot`}
                  label={t("Enable whatsapp bot")}
                  checked={enableWhatsappBot}
                  onChange={(e) => setEnableWhatsappBot(e)}
                />
              </Form.Group>
            </Col>
          </Row>

          {enableWhatsappBot && (
            <Row className="my-3 mb-2">
              <Col className="col-6 mt-2">
                <Form.Group className="mb-0 mt-2">
                  <input
                    type="text"
                    name="url"
                    placeholder={t("Enter URL")}
                    className="form-control"
                    id="url_name"
                    value={whatsappBotUrl}
                    onChange={(e) => setWhatsappURL(e)}
                  />
                </Form.Group>
              </Col>
            </Row>
          )}
        </Card.Body>

        <div className="text-center mt-3">
          <Button variant="primary" onClick={handleSubmit}>
            {t("Save")}
          </Button>
        </div>
        <br></br>

        <Card.Footer className="text-center">
          <Button variant="primary" onClick={handleSubmit}>
            {t("Save")}
          </Button>
          <span className="float-right">
            <h5>
              <a href="https://account.snatchbot.me/login" target="_blank">
                {t("Visit SnatchBot Dashboard")}
              </a>
            </h5>
          </span>
        </Card.Footer>
      </Card>
      {(currentNode || isEdit) && (
        <ConfigurationModal
          isOpen={modal}
          handleModal={handleModal}
          toggleModal={toggleModal}
          currentNode={currentNode}
          isEdit={isEdit}
          UUID={UUID}
          selectedLanguage={selectedLanguages}
        />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    UUID: communityData.communityId,
    mobileSection: communityData.componentList.mobileSections,
    languageId: selectedLang ? selectedLang.languageId : 1,
  };
};
export default connect(mapStateToProps, null)(ChannelConfiguration);
