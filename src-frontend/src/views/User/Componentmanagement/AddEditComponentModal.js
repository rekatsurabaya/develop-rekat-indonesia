/**AddGetInvolvedModal */
import React, { useEffect, useState } from "react";
import reactCSS from "reactcss";
import { connect } from "react-redux";
import { ChromePicker } from "react-color";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Button,
  Input,
  CustomInput,
  Row,
  Col,
} from "reactstrap";
import Select from "react-select";
import { Trans, useTranslation } from "react-i18next";
import * as URL from "../../../services/urls";
import API from "../../../services";
import CloudinaryService from "../../../services/cloudinary";
import Loader from "../../../components/loaders/loader";
import { resolveOnChange } from "antd/lib/input/Input";
import InputComponent from "../../../components/Custom/InputComponent";

const styles = reactCSS({
  default: {
    color: {
      width: "36px",
      height: "14px",
      borderRadius: "2px",
      background: `#000`,
    },
    swatch: {
      padding: "5px",
      background: "#fff",
      borderRadius: "1px",
      boxShadow: "0 0 0 1px rgba(0,0,0,.1)",
      display: "inline-block",
      cursor: "pointer",
    },
    popover: {
      position: "absolute",
      zIndex: "2",
    },
    cover: {
      position: "fixed",
      top: "0px",
      right: "0px",
      bottom: "0px",
      left: "0px",
    },
  },
});

const AddEditComponentModal = ({
  UUID,
  isOpen,
  toggleModal,
  selectedComponent,
  isEdit,
  updateForm,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(false);
  const [form, setform] = useState({});
  const [
    showComponentBackgoundColorPicker,
    setshowComponentBackgoundColorPicker,
  ] = useState(false);
  const [showComponentIconColorPicker, setshowComponentIconColorPicker] =
    useState(false);
  const [
    showComponentLibraryIconColorPicker,
    setshowComponentLibraryIconColorPicker,
  ] = useState(false);

  const [libraryIconsClasses, setLibraryIconClasses] = useState([
    { value: "1", label: "icon-language" },
    { value: "2", label: "icon-involved" },
    { value: "3", label: "icon-nearme" },
    { value: "4", label: "icon-login" },
    { value: "5", label: "icon-settings" },
    { value: "6", label: "icon-report" },
    { value: "7", label: "icon-chat" },
    { value: "8", label: "icon-information" },
    { value: "9", label: "icon-tos" },
    { value: "10", label: "icon-tracing" },
    { value: "11", label: "icon-calendar" },
    { value: "12", label: "icon-sos" },
    { value: "13", label: "icon-reset" },
    { value: "14", label: "icon-survey" },
    { value: "15", label: "icon-user" },
    { value: "16", label: "icon-rights" },
    { value: "17", label: "icon-theme" },
    { value: "18", label: "icon-version" },
    { value: "19", label: "icon-i-restaurant" },
    { value: "20", label: "icon-restrooms" },
    { value: "21", label: "icon-smoking" },
    { value: "22", label: "icon-socialservices" },
    { value: "23", label: "icon-stairs" },
    { value: "24", label: "icon-surgery" },
    { value: "25", label: "icon-texttelephone" },
    { value: "26", label: "icon-ultrasound" },
    { value: "27", label: "icon-volumecontrol" },
    { value: "28", label: "icon-waitingarea" },
    { value: "29", label: "icon-womenshealth" },
    { value: "30", label: "icon-accessibility" },
    { value: "31", label: "icon-administration" },
    { value: "32", label: "icon-alternativecomplementary" },
    { value: "33", label: "icon-ambulance" },
    { value: "34", label: "icon-anesthesia" },
    { value: "35", label: "icon-billing" },
    { value: "36", label: "icon-cardiology" },
    { value: "37", label: "icon-carestaffarea" },
    { value: "38", label: "icon-cathlab" },
    { value: "39", label: "icon-chapel" },
    { value: "40", label: "icon-coffeeshop" },
    { value: "41", label: "icon-dental" },
    { value: "42", label: "icon-dermatology" },
    { value: "43", label: "icon-diabeteseducation" },
    { value: "44", label: "icon-drinkingfountain" },
    { value: "45", label: "icon-earnosethroat" },
    { value: "46", label: "icon-elevators" },
    { value: "47", label: "icon-emergency" },
    { value: "48", label: "icon-familypractice" },
    { value: "49", label: "icon-fireextinguisher" },
    { value: "50", label: "icon-firstaid" },
    { value: "51", label: "icon-genetics" },
    { value: "52", label: "icon-giftshop" },
    { value: "53", label: "icon-healtheducation" },
    { value: "54", label: "icon-healthservices" },
    { value: "55", label: "icon-hearingassistance" },
    { value: "56", label: "icon-hospital" },
    { value: "57", label: "icon-imagingct" },
    { value: "58", label: "icon-i-imagingmri" },
    { value: "59", label: "icon-imagingmritwo" },
    { value: "60", label: "icon-imagingpet" },
  ]);
  const [selectedIcon, setSelectedIcon] = useState();
  const [isIconSelected, setIsIconSelected] = useState(false);

  useEffect(() => {
    if (selectedComponent && selectedComponent.iconColor === null) {
      selectedComponent.iconColor = "";
    }
    setSelectedIcon(selectedComponent.className);
    if (isEdit) {
      setform(selectedComponent);
    } else {
      selectedComponent.label = "";
      selectedComponent.name = "";
      selectedComponent.path = "";
      setform(selectedComponent);
    }
  }, [isOpen]);

  const handleSubmit = () => {
    toggleModal();
    updateForm(form);
  };

  const handleInputChange = (field, val) => {
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: val,
    };
    setform(updatedForm);
  };

  const handleChangeComplete = (field, color) => {
    let updatedForm = Object.assign({}, form);
    if (showComponentLibraryIconColorPicker) {
      updatedForm["iconColor"] = color.hex;
    } else {
      updatedForm.layout = {
        ...updatedForm.layout,
        [field]: color.hex,
      };
    }
    setform(updatedForm);
  };

  const handleClick = (field) => {
    if (field == "componentbgcolor") {
      setshowComponentBackgoundColorPicker(!showComponentBackgoundColorPicker);
    } else if (field == "iconColor") {
      setshowComponentLibraryIconColorPicker(
        !showComponentLibraryIconColorPicker
      );
    } else {
      setshowComponentIconColorPicker(!showComponentIconColorPicker);
    }
  };

  const setToggleActive = () => {
    setform({ ...form, visible: !form["visible"] });
  };

  const handleFileChange = ({ target }, field) => {
    setLoading(true);
    let oRequest = {
        communityid: UUID,
      },
      oFile = target.files[0];
    API.post(URL.getDashboardConfigurationByCommunityId, oRequest)
      .then(({ data }) => {
        console.log(data);
        let oCommData = data.data;
        if (oFile) {
          let cloundName = oCommData.cloudinaryCloudName,
            cloundPreset = oCommData.cloudinaryPreset;

          const dataForm = new FormData();
          dataForm.append("upload_preset", cloundPreset);
          dataForm.append("file", oFile);
          console.log("dataForm",dataForm)
          CloudinaryService.post(`/${cloundName}/upload`, dataForm)
            .then(({ data }) => {
              // setform({ ...form, [field]: data.url });
              setform({ ...form, [field]: data.secure_url });
              // setLogo(data.url);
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
        setLoading(false);
      });
  };

  const SelectedIconFunc = (e) => {
    let val = libraryIconsClasses.find((x) => x.value === e);
    if (val) {
      form["className"] = val.label;

      setSelectedIcon(null);
      handleInputChange("className", val.label);

      setTimeout(() => {
        setSelectedIcon(val.label);
      }, 1000);
    }
  };

  const setToggleActiveBot = () => {
    setform({ ...form, visibleForBot: !form["visibleForBot"] });
  };
  console.log(form,"::::FORM::::");
  return (
    <>
      <Loader isLoading={loading} />
      <Modal isOpen={isOpen} toggle={toggleModal} className={`modal-lg`}>
        <form onSubmit={handleSubmit}>
          <ModalHeader toggle={toggleModal}>
            {isEdit ? t("Edit") : t("Add")}
            <Button
              variant="primary"
              onClick={toggleModal}
              className="userDetailBtn"
            >
              <i className="fa fa-window-close color-white"></i>
            </Button>
          </ModalHeader>
          <ModalBody className="p-3">
            <Row>
              <Col>
                <div className="form-group">
                  <label htmlFor={`name`} className="col-form-label">
                    <Trans>Component name</Trans>
                  </label>
                  <div className="input-group">
                    <InputComponent
                      required
                      disabled={isEdit}
                      type="text"
                      className={`form-control`}
                      id={`name`}
                      name={`name`}
                      placeholder={t("Enter name ...")}
                      value={form["name"] ? form["name"] : ""}
                      onChange={({ target }) =>
                        handleInputChange("name", target.value)
                      }
                    />
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <label htmlFor={`description`} className="col-form-label">
                    <Trans>Description</Trans>
                  </label>
                  <div className="input-group">
                    <InputComponent
                      required
                      type="text"
                      className={`form-control`}
                      id={`description`}
                      name={`description`}
                      placeholder={t("Enter description ...")}
                      value={form["description"] ? form["description"] : ""}
                      onChange={({ target }) =>
                        handleInputChange("description", target.value)
                      }
                    />
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div className="form-group">
                  <label htmlFor={`appStoreLink`} className="col-form-label">
                    <Trans>Appstore Link</Trans>
                  </label>
                  <div className="input-group">
                    <InputComponent
                      required
                      type="text"
                      className={`form-control`}
                      id={`appStoreLink`}
                      name={`appStoreLink`}
                      placeholder={t("Enter Appstore Link ...")}
                      value={form["appStoreLink"] ? form["appStoreLink"] : ""}
                      onChange={({ target }) =>
                        handleInputChange("appStoreLink", target.value)
                      }
                    />
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <label htmlFor={`playStoreLink`} className="col-form-label">
                    <Trans>Playstore Link</Trans>
                  </label>
                  <div className="input-group">
                    <InputComponent
                      required
                      type="text"
                      className={`form-control`}
                      id={`playStoreLink`}
                      name={`playStoreLink`}
                      placeholder={t("Enter Playstore Link ...")}
                      value={form["playStoreLink"] ? form["playStoreLink"] : ""}
                      onChange={({ target }) =>
                        handleInputChange("playStoreLink", target.value)
                      }
                    />
                  </div>
                </div>
              </Col>
            </Row>

            {/* This condition is written to hide visible button for the smart setup component */}
            <Row className={form["name"] == "Smart Set-Up" ? "hide" : ""}>
              <Col>
                <div className="form-group">
                  <label htmlFor={`description`} className="col-form-label">
                    <Trans>Visible</Trans>
                  </label>
                  <div className="input-group">
                    <CustomInput
                      type="switch"
                      id="exampleCustomSwitch"
                      name="customSwitch"
                      label=""
                      checked={form["visible"]}
                      onChange={() => setToggleActive()}
                    />
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <label htmlFor={`description`} className="col-form-label">
                    <Trans>Visible for Bot</Trans>
                  </label>
                  <div className="input-group">
                    <CustomInput
                      type="switch"
                      id="exampleCustomSwitchBot"
                      name="customSwitchBot"
                      label=""
                      checked={form["visibleForBot"]}
                      onChange={() => setToggleActiveBot()}
                    />
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div className="form-group">
                  <label>{t("Background image")}</label>
                  <InputComponent
                    type="file"
                    name="logo"
                    className="communityLogo_fileupload form-control-file"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "backgroundImage")}
                  />
                </div>
                <div className="logoThumbnails">
                  <img
                    alt=""
                    src={
                      form["backgroundImage"] == null
                        ? ""
                        : form["backgroundImage"]
                    }
                    className="img-responsive noImage"
                    onError={(e) => {
                      e.target.src = require("../../../assets/images/no-image.png"); // default image
                    }}
                  />
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <label>{t("Icon")}</label>
                  <InputComponent
                    type="file"
                    name="logo"
                    className="communityLogo_fileupload form-control-file"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => handleFileChange(e, "icon")}
                  />
                </div>
                <div className="logoThumbnails">
                  <img
                    alt=""
                    src={form["icon"]}
                    className="img-responsive noImage"
                    onError={(e) => {
                      e.target.src = require("../../../assets/images/no-image.png"); // default image
                    }}
                  />
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div className="form-group">
                  <label
                    htmlFor={`componentbgcolor`}
                    className="col-form-label"
                  >
                    <Trans>Component background color</Trans>
                  </label>
                  <div className="input-group">
                    <div
                      style={styles.swatch}
                      onClick={() => handleClick("componentbgcolor")}
                    >
                      <div
                        style={{
                          ...styles.color,
                          background:
                            form.layout && form.layout["componentbgcolor"],
                        }}
                      />
                    </div>
                    {showComponentBackgoundColorPicker ? (
                      <div style={styles.popover}>
                        <div
                          style={styles.cover}
                          onClick={() => handleClick("componentbgcolor")}
                        />
                        <ChromePicker
                          color={
                            form.layout && form.layout["componentbgcolor"]
                              ? form.layout["componentbgcolor"]
                              : "#fff"
                          }
                          onChange={(e) =>
                            handleChangeComplete("componentbgcolor", e)
                          }
                        />
                      </div>
                    ) : null}
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <label htmlFor={`iconbgcolor`} className="col-form-label">
                    <Trans>Icon background color</Trans>
                  </label>
                  <div className="input-group">
                    <div
                      style={styles.swatch}
                      onClick={() => handleClick("iconbgcolor")}
                    >
                      <div
                        style={{
                          ...styles.color,
                          background: form.layout && form.layout["iconbgcolor"],
                        }}
                      />
                    </div>
                    {showComponentIconColorPicker ? (
                      <div style={styles.popover}>
                        <div
                          style={styles.cover}
                          onClick={() => handleClick("iconbgcolor")}
                        />
                        <ChromePicker
                          color={
                            form.layout && form.layout["iconbgcolor"]
                              ? form.layout["iconbgcolor"]
                              : "#fff"
                          }
                          onChange={(e) =>
                            handleChangeComplete("iconbgcolor", e)
                          }
                        />
                      </div>
                    ) : null}
                  </div>
                </div>
              </Col>
            </Row>
            <hr className="bgWhite" />
            <Row>
              <Col>
                <div className="form-group">
                  <label>{t("Choose Library Icons")}</label>
                  <br />
                  <label>
                    {t("Library Icons")} - {selectedIcon}
                  </label>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("1")}
                >
                  <i className="demo-icon icon-language"></i>
                  <span className="i-name ml-2">{t("icon-language")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("2")}
                >
                  <i className="demo-icon icon-involved"></i>
                  <span className="i-name ml-2">{t("icon-involved")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("3")}
                >
                  <i className="demo-icon icon-nearme"></i>
                  <span className="i-name ml-2">{t("icon-nearme")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("4")}
                >
                  <i className="demo-icon icon-login"></i>
                  <span className="i-name ml-2">{t("icon-login")}</span>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("5")}
                >
                  <i className="demo-icon icon-settings"></i>
                  <span className="i-name ml-2">{t("icon-settings")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("6")}
                >
                  <i className="demo-icon icon-report"></i>
                  <span className="i-name ml-2">{t("icon-report")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("7")}
                >
                  <i className="demo-icon icon-chat"></i>
                  <span className="i-name ml-2">{t("icon-chat")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("8")}
                >
                  <i className="demo-icon icon-information"></i>
                  <span className="i-name ml-2">{t("icon-information")}</span>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("9")}
                >
                  <i className="demo-icon icon-tos"></i>
                  <span className="i-name ml-2">{t("icon-tos")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("10")}
                >
                  <i className="demo-icon icon-tracing"></i>
                  <span className="i-name ml-2">{t("icon-tracing")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("11")}
                >
                  <i className="demo-icon icon-calendar"></i>
                  <span className="i-name ml-2">{t("icon-calendar")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("12")}
                >
                  <i className="demo-icon icon-sos"></i>
                  <span className="i-name ml-2">{t("icon-sos")}</span>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("13")}
                >
                  <i className="demo-icon icon-reset"></i>
                  <span className="i-name ml-2">{t("icon-reset")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("14")}
                >
                  <i className="demo-icon icon-survey"></i>
                  <span className="i-name ml-2">{t("icon-survey")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("15")}
                >
                  <i className="demo-icon icon-user"></i>
                  <span className="i-name ml-2">{t("icon-user")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("16")}
                >
                  <i className="demo-icon icon-rights"></i>
                  <span className="i-name ml-2">{t("icon-rights")}</span>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("17")}
                >
                  <i className="demo-icon icon-theme"></i>
                  <span className="i-name ml-2">{t("icon-theme")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("18")}
                >
                  <i className="demo-icon icon-version"></i>
                  <span className="i-name ml-2">{t("icon-version")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("19")}
                  >
                    <i className="demo-icon icon-i-restaurant"></i>
                    <span className="i-name ml-2">
                      {t("icon-i-restaurant")}
                    </span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("20")}
                  >
                    <i className="demo-icon icon-restrooms"></i>
                    <span className="i-name ml-2">{t("icon-restrooms")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("21")}
                >
                  <i className="demo-icon icon-smoking"></i>
                  <span className="i-name ml-2">{t("icon-smoking")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("22")}
                >
                  <i className="demo-icon icon-socialservices"></i>
                  <span className="i-name ml-2">{t("icon-socialservices")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("23")}
                  >
                    <i className="demo-icon icon-stairs"></i>
                    <span className="i-name ml-2">{t("icon-stairs")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("24")}
                  >
                    <i className="demo-icon icon-surgery"></i>
                    <span className="i-name ml-2">{t("icon-surgery")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("25")}
                >
                  <i className="demo-icon icon-texttelephone"></i>
                  <span className="i-name ml-2">{t("icon-texttelephone")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("26")}
                >
                  <i className="demo-icon icon-ultrasound"></i>
                  <span className="i-name ml-2">{t("icon-ultrasound")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("27")}
                  >
                    <i className="demo-icon icon-volumecontrol"></i>
                    <span className="i-name ml-2">{t("icon-volumecontrol")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("28")}
                  >
                    <i className="demo-icon icon-waitingarea"></i>
                    <span className="i-name ml-2">{t("icon-waitingarea")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("29")}
                >
                  <i className="demo-icon icon-womenshealth"></i>
                  <span className="i-name ml-2">{t("icon-womenshealth")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("30")}
                >
                  <i className="demo-icon icon-accessibility"></i>
                  <span className="i-name ml-2">{t("icon-accessibility")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("31")}
                  >
                    <i className="demo-icon icon-administration"></i>
                    <span className="i-name ml-2">{t("icon-administration")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("32")}
                  >
                    <i className="demo-icon icon-alternativecomplementary"></i>
                    <span className="i-name ml-2">
                     {t("icon-alternativecomplementary")}
                    </span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("33")}
                >
                  <i className="demo-icon icon-ambulance"></i>
                  <span className="i-name ml-2">{t("icon-ambulance")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("34")}
                >
                  <i className="demo-icon icon-anesthesia"></i>
                  <span className="i-name ml-2">{t("icon-anesthesia")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("35")}
                  >
                    <i className="demo-icon icon-billing"></i>
                    <span className="i-name ml-2">{t("icon-billing")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("36")}
                  >
                    <i className="demo-icon icon-cardiology"></i>
                    <span className="i-name ml-2">{t("icon-cardiology")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("37")}
                >
                  <i className="demo-icon icon-carestaffarea"></i>
                  <span className="i-name ml-2">{t("icon-carestaffarea")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("38")}
                >
                  <i className="demo-icon icon-cathlab"></i>
                  <span className="i-name ml-2">{t("icon-cathlab")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("39")}
                  >
                    <i className="demo-icon icon-chapel"></i>
                    <span className="i-name ml-2">{t("icon-chapel")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("40")}
                  >
                    <i className="demo-icon icon-coffeeshop"></i>
                    <span className="i-name ml-2">{t("icon-coffeeshop")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("41")}
                >
                  <i className="demo-icon icon-dental"></i>
                  <span className="i-name ml-2">{t("icon-dental")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("42")}
                >
                  <i className="demo-icon icon-dermatology"></i>
                  <span className="i-name ml-2">{t("icon-dermatology")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("43")}
                  >
                    <i className="demo-icon icon-diabeteseducation"></i>
                    <span className="i-name ml-2">{t("icon-diabeteseducation")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("44")}
                  >
                    <i className="demo-icon icon-drinkingfountain"></i>
                    <span className="i-name ml-2">{t("icon-drinkingfountain")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("45")}
                >
                  <i className="demo-icon icon-earnosethroat"></i>
                  <span className="i-name ml-2">{t("icon-earnosethroat")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("46")}
                >
                  <i className="demo-icon icon-elevators"></i>
                  <span className="i-name ml-2">{t("icon-elevators")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("47")}
                  >
                    <i className="demo-icon icon-emergency"></i>
                    <span className="i-name ml-2">{t("icon-emergency")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("48")}
                  >
                    <i className="demo-icon icon-familypractice"></i>
                    <span className="i-name ml-2">{t("icon-familypractice")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("49")}
                >
                  <i className="demo-icon icon-fireextinguisher"></i>
                  <span className="i-name ml-2">{t("icon-fireextinguisher")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("50")}
                >
                  <i className="demo-icon icon-firstaid"></i>
                  <span className="i-name ml-2">{t("icon-firstaid")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("51")}
                  >
                    <i className="demo-icon icon-genetics"></i>
                    <span className="i-name ml-2">{t("icon-genetics")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("52")}
                  >
                    <i className="demo-icon icon-giftshop"></i>
                    <span className="i-name ml-2">{t("icon-giftshop")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("53")}
                >
                  <i className="demo-icon icon-healtheducation"></i>
                  <span className="i-name ml-2">{t("icon-healtheducation")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("54")}
                >
                  <i className="demo-icon icon-healthservices"></i>
                  <span className="i-name ml-2">{t("icon-healthservices")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("55")}
                  >
                    <i className="demo-icon icon-hearingassistance"></i>
                    <span className="i-name ml-2">{t("icon-hearingassistance")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("56")}
                  >
                    <i className="demo-icon icon-hospital"></i>
                    <span className="i-name ml-2">{t("icon-hospital")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("57")}
                >
                  <i className="demo-icon icon-imagingct"></i>
                  <span className="i-name ml-2">{t("icon-imagingct")}</span>
                </div>
              </Col>
              <Col>
                <div
                  className="form-group cursorPointer"
                  onClick={() => SelectedIconFunc("58")}
                >
                  <i className="demo-icon icon-i-imagingmri"></i>
                  <span className="i-name ml-2">{t("icon-i-imagingmri")}</span>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("59")}
                  >
                    <i className="demo-icon icon-imagingmritwo"></i>
                    <span className="i-name ml-2">{t("icon-imagingmritwo")}</span>
                  </div>
                </div>
              </Col>
              <Col>
                <div className="form-group">
                  <div
                    className="form-group cursorPointer"
                    onClick={() => SelectedIconFunc("60")}
                  >
                    <i className="demo-icon icon-imagingpet"></i>
                    <span className="i-name ml-2">{t("icon-imagingpet")}</span>
                  </div>
                </div>
              </Col>
            </Row>
            <Row>
              <Col>
                <div className="form-group">
                  <label>{t("Library Icons Color")}</label>
                  <div className="input-group">
                    <div
                      style={styles.swatch}
                      onClick={() => handleClick("iconColor")}
                    >
                      <div
                        style={{
                          ...styles.color,
                          background: form && form["iconColor"],
                        }}
                      />
                    </div>
                    {showComponentLibraryIconColorPicker ? (
                      <div style={styles.popover}>
                        <div
                          style={styles.cover}
                          onClick={() => handleClick("iconColor")}
                        />
                        <ChromePicker
                          color={
                            form && form["iconColor"]
                              ? form["iconColor"]
                              : "#fff"
                          }
                          onChange={(e) => handleChangeComplete("iconColor", e)}
                        />
                      </div>
                    ) : null}
                  </div>
                </div>
              </Col>
            </Row>
          </ModalBody>
          <ModalFooter>
            <Button
              variant="danger"
              onClick={toggleModal}
              className="text-white"
            >
              {t("Cancel")}
            </Button>
            <Button
              variant="primary"
              onClick={handleSubmit}
              className="text-white"
            >
              {isEdit ? t("Save") : t("Add")}
            </Button>
          </ModalFooter>
        </form>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : null,
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps, {})(AddEditComponentModal);
