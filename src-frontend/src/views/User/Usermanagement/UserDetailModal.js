/**AddGetInvolvedModal */
import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import {
  Modal,
  ModalHeader,
  ModalBody,
  Button,
  Input,
  ModalFooter,
  CustomInput,
} from "reactstrap";
import { Card, Row, Col, Form } from "react-bootstrap";
import Select from "react-select";
import { Trans } from "react-i18next";
import InputComponent from "../../../components/Custom/InputComponent";
import "react-phone-number-input/style.css";
import PhoneInput from "react-phone-number-input";
const UserDetailModal = ({
  UUID,
  openModal,
  roleTypeOption,
  regionList,
  facilityList,
  languageList,
  actionType,
  seletedUser,
  submitForm,
  updateForm,
  ...props
}) => {
  const { buttonLabel, className } = props;
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(false);
  let [form, setform] = useState({});
  const [editForm, seteditForm] = useState(false);
  const [seletedRoleType, setseletedRoleType] = useState({});
  const [seletedFacilityType, setseletedFacilityType] = useState({});
  const [seletedRegionType, setseletedRegionType] = useState([]);
  const [value, setValue] = useState();
  const [formValid, setFormValid] = useState(false);
  const [socialMediaFlag, setsocialMediaFlag] = useState(false);
  const [regionFlag, setregionFlag] = useState(false);

  console.log(facilityList);
  /* useEffect(() => {
    setFormValid(form['facebook'] || form['telegram'] || form['phoneNumber']);
  }, [form['facebook'], form['telegram'], form['phoneNumber']])*/

  useEffect(() => {
    setFormValid(form["userName"]);
  }, [form["userName"]]);

  useEffect(() => {
    setModal(openModal);
    if (actionType == "edit") {
      seteditForm(true);
      setFormDetail();
    } else {
      seteditForm(false);
      setform({});
      setseletedRoleType({});
      setseletedFacilityType({});
      setseletedRegionType([]);
    }
  }, [openModal]);

  useEffect(() => {
    handleInputChange("regionFlag", regionFlag);
  }, [regionFlag]);

  useEffect(() => {
    handleInputChange("socialMediaFlag", socialMediaFlag);
  }, [socialMediaFlag]);

  const setFormDetail = () => {
    // console.log(seletedUser)
    if (seletedUser.socialChannelDetails) {
      seletedUser.facebook = seletedUser.socialChannelDetails.facebook;
      seletedUser.telegram = seletedUser.socialChannelDetails.telegram;
    }
    setform(seletedUser);
    // console.log("setFormDetail>", roleTypeOption);
    roleTypeOption.map((role) => {
      if (role.value == seletedUser.roleId) {
        setseletedRoleType(role);
      }
    });
    let dataRegion = [],
      facilityData = [];
    if (seletedUser.communityRegionList != null) {
      seletedUser.communityRegionList.forEach((i) => {
        var obj = {};
        obj.value = i.id;
        obj.label = i.name;
        dataRegion.push(obj);
      });
      setseletedRegionType(dataRegion);
    }

    if (seletedUser.nearmeDetails != null) {
      [seletedUser.nearmeDetails].forEach((i, v) => {
        // console.log(i)
        var obj = {};
        obj.value = i.id;
        obj.label = i.name;
        facilityData.push(obj);
      });
      // console.log(facilityData)
      setseletedFacilityType(facilityData);
    }
  };

  const toggleModal = () => {
    console.log("toggleModal");
    setModal(!modal);
    resetForm();
    props.resetModalParent(false);
  };

  const resetForm = () => {
    setform({});
    setseletedRoleType({});
    setseletedFacilityType({});
    setseletedRegionType([]);
    seteditForm(false);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    console.log("handleSubmit>>", form);
    submitForm(form);
    toggleModal();
  };

  const updateUser = (e) => {
    e.preventDefault();
    console.log("handleSubmit>>", form);
    updateForm(form);
    toggleModal();
  };

  const handleInputChange = (field, val, langid) => {
    console.log("handleInputChange>>", val, form);
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: val,
    };
    setform(updatedForm);
  };

  const handleSelect = (field, option, langid) => {
    console.log("handleSelect>>", field, option, form);
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: option,
    };
    console.log("handleSelect111>>", updatedForm);
    setseletedRoleType(option);
    setform(updatedForm);
  };

  const handleSelect1 = (field, option, langid) => {
    console.log("handleSelect>>", field, option, form);
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: option,
    };
    console.log("handleSelect111>>", updatedForm);
    setseletedRegionType(option);
    setform(updatedForm);
  };

  const handleSelect2 = (field, option, langid) => {
    console.log("handleSelect>>", field, option, form);
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      ["nearmeDetails"]: {
        ["id"]: option.id,
        ["name"]: option.name,
        ["country"]: option.country,
        ["state"]: option.state,
        ["district"]: option.district,
        ["city"]: option.city,
        ["address"]: option.address,
      },
    };

    console.log("handleSelect111>>", updatedForm);
    setseletedFacilityType(option);
    setform(updatedForm);
  };

  console.log(actionType, form["roleId"], form["roleType"]);
  if (form["roleId"] != undefined) {
    console.log(form);
  }

  console.log(seletedFacilityType);

  return (
    <Modal
      isOpen={modal}
      toggle={toggleModal}
      className={`${className ? className : ""} modal-lg`}
    >
      <ModalHeader toggle={toggleModal}>
        {t("User Detail")}
        <Button
          variant="primary"
          className="userDetailBtn"
          onClick={() => toggleModal(false)}
        >
          <i className=" fa fa-window-close color-white "></i>
        </Button>
      </ModalHeader>
      <ModalBody className="p-3">
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor={`username`} className="col-form-label">
              <Trans>Username</Trans>
            </label>
            <div className="input-group">
              <InputComponent
                disabled={editForm}
                required
                type="email"
                className={`form-control`}
                id={`username`}
                name={`username`}
                placeholder={t("Enter email id")}
                value={form["userName"] ? form["userName"] : ""}
                onChange={({ target }) =>
                  handleInputChange("userName", target.value)
                }
              />
            </div>
          </div>
          <div className="form-group">
            <label htmlFor={`roletype`} className="col-form-label">
              <Trans>Role type</Trans>
            </label>
            <div className="input-group" style={{ zIndex: 999999 }}>
              <Select
                name="roletype"
                className="flex-fill p-0"
                placeholder={t("Please select user type")}
                options={roleTypeOption}
                onChange={(e) => handleSelect("roleType", e)}
                value={seletedRoleType}
                style={{ zIndex: 9999 }}
              />
            </div>
          </div>

          {/* Commenting this code because IN-5687 */}
          {/* <div className="form-group">
            <Form.Group>
              <Row>
                <Col sm={6}>
                  <Form.Label>{t("Enable Social Media Attributes")}</Form.Label>
                  <CustomInput
                    type="switch"
                    id="customeSwitch1"
                    name="toggle"
                    checked={
                      form["socialMediaFlag"] ? form["socialMediaFlag"] : ""
                    }
                    onChange={() => {
                      setsocialMediaFlag((prev) => !prev);
                    }}
                  />
                </Col>
                <Col sm={6}>
                  <Form.Label>{t("Enable Location Attributes")}</Form.Label>
                  <CustomInput
                    type="switch"
                    id="customeSwitch2"
                    name="toggle"
                    checked={form["regionFlag"] ? form["regionFlag"] : ""}
                    onChange={() => {
                      setregionFlag((prev) => !prev);
                    }}
                  />
                </Col>
              </Row>
            </Form.Group>
          </div>
          <Row>
            <Col sm={6}>
              {form["socialMediaFlag"] ? (
                <Card>
                  <Card.Body className="addUserFormCardHeight">
                    {form["socialMediaFlag"] ? (
                      <div className="form-group">
                        <label
                          htmlFor={`phoneNumber`}
                          className="col-form-label"
                        >
                          <Trans>Phone Number</Trans>
                        </label>
                        <div className="input-group">
                          <PhoneInput
                            country="IN"
                            placeholder={t("Enter phone number")}
                            value={
                              form["phoneNumber"] ? form["phoneNumber"] : ""
                            }
                            onChange={(e) =>
                              handleInputChange("phoneNumber", e)
                            }
                          />
                        </div>
                      </div>
                    ) : (
                      " "
                    )}
                    {form["socialMediaFlag"] ? (
                      <div className="form-group">
                        <label
                          htmlFor={`facebookId`}
                          className="col-form-label"
                        >
                          <Trans>Facebook</Trans>
                        </label>
                        <div className="input-group">
                          <InputComponent
                            // disabled={editForm}
                            type="text"
                            className={`form-control`}
                            id={`facebookid`}
                            name={`facebookid`}
                            placeholder={t("Enter facebook id")}
                            value={form["facebook"] ? form["facebook"] : ""}
                            onChange={({ target }) =>
                              handleInputChange("facebook", target.value)
                            }
                          />
                        </div>
                      </div>
                    ) : (
                      " "
                    )}
                    {form["socialMediaFlag"] ? (
                      <div className="form-group" sm={4}>
                        <label htmlFor={`telegram`} className="col-form-label">
                          <Trans>Telegram</Trans>
                        </label>
                        <div className="input-group">
                          <InputComponent
                            // disabled={editForm}
                            required
                            type="text"
                            className={`form-control`}
                            id={`telegram`}
                            name={`telegram`}
                            placeholder={t("Enter telegram id")}
                            value={form["telegram"] ? form["telegram"] : ""}
                            onChange={({ target }) =>
                              handleInputChange("telegram", target.value)
                            }
                          />
                        </div>
                      </div>
                    ) : (
                      " "
                    )}
                  </Card.Body>
                </Card>
              ) : (
                " "
              )}
            </Col>

            <Col sm={6}>
              {form["regionFlag"] || regionFlag ? (
                <Card>
                  <Card.Body className="addUserFormCardHeight">
                    {actionType == "edit" &&
                    form["roleId"] != undefined &&
                    form["roleType"] != "Health Worker" &&
                    form["roleType"] != "Responder" &&
                    form["roleType"]["label"] != "Health Worker" &&
                    form["roleType"]["label"] != "Responder" ? (
                      <div className="form-group" sm={4}>
                        <Row>
                          <Col sm={3}>
                            <span>{t("Region")}</span>
                            <CustomInput
                              type="checkbox"
                              id="customecheck"
                              name="checkbox"
                              checked={true}
                            />
                          </Col>

                          <Col sm={3}>
                            <span>{t("Province")}</span>
                            <CustomInput
                              type="checkbox"
                              id="customecheck3"
                              name="checkbox"
                              checked={false}
                              disabled={true}
                            />
                          </Col>

                          <Col sm={6}>
                            <span>{t("Municipalities")}</span>
                            <CustomInput
                              type="checkbox"
                              id="customecheck2"
                              name="checkbox"
                              checked={false}
                              disabled={true}
                            />
                          </Col>
                          <Col sm={6} className="pt-2">
                            <span>{t("District/City")}</span>
                            <CustomInput
                              type="checkbox"
                              id="customecheck1"
                              name="checkbox"
                              checked={false}
                              disabled={true}
                            />
                          </Col>
                        </Row>
                        <hr className="text-white border-top" />
                        <label
                          htmlFor={`communityRegionList`}
                          className="col-form-label"
                        >
                          <Trans>Region List</Trans>
                        </label>
                        <div className="input-group">
                          <Select
                            isMulti={true}
                            name="communityRegionList"
                            className="flex-fill p-0"
                            placeholder={t("Please select communityRegionList")}
                            options={regionList}
                            onChange={(e) =>
                              handleSelect1("communityRegionList", e)
                            }
                            value={seletedRegionType}
                          />
                        </div>
                      </div>
                    ) : actionType == "add" &&
                      form["roleType"] != undefined &&
                      form["roleType"]["label"] != "Health Worker" &&
                      form["roleType"]["label"] != "Responder" ? (
                      <div className="form-group" sm={4}>
                        <Row>
                          <Col sm={3}>
                            <span>{t("Region")}</span>
                            <CustomInput
                              type="checkbox"
                              id="customecheck"
                              name="checkbox"
                              checked={true}
                            />
                          </Col>

                          <Col sm={3}>
                            <span>{t("Province")}</span>
                            <CustomInput
                              type="checkbox"
                              id="customecheck3"
                              name="checkbox"
                              checked={false}
                              disabled={true}
                            />
                          </Col>

                          <Col sm={6}>
                            <span>{t("Municipalities")}</span>
                            <CustomInput
                              type="checkbox"
                              id="customecheck2"
                              name="checkbox"
                              checked={false}
                              disabled={true}
                            />
                          </Col>
                          <Col sm={6} className="pt-2">
                            <span>{t("District/City")}</span>
                            <CustomInput
                              type="checkbox"
                              id="customecheck1"
                              name="checkbox"
                              checked={false}
                              disabled={true}
                            />
                          </Col>
                        </Row>
                        <hr className="text-white border-top" />
                        <label
                          htmlFor={`communityRegionList`}
                          className="col-form-label"
                        >
                          <Trans>Region List</Trans>
                        </label>
                        <div className="input-group">
                          <Select
                            isMulti={true}
                            name="communityRegionList"
                            className="flex-fill p-0"
                            placeholder={t("Please select communityRegionList")}
                            options={regionList}
                            onChange={(e) =>
                              handleSelect1("communityRegionList", e)
                            }
                            value={seletedRegionType}
                          />
                        </div>
                      </div>
                    ) : (
                      <div className="form-group" sm={4}>
                        <Row>
                          <Col sm={3}>
                            <span>{t("Facility")}</span>
                            <CustomInput
                              type="checkbox"
                              id="customecheck"
                              name="checkbox"
                              checked={true}
                            />
                          </Col>
                        </Row>
                        <hr className="text-white border-top" />
                        <label
                          htmlFor={`facilitylist`}
                          className="col-form-label"
                        >
                          <Trans>Facility Type</Trans>
                        </label>
                        <div className="input-group">
                          <Select
                            name="facilitytype"
                            className="flex-fill p-0"
                            placeholder={t("Please select facility type")}
                            options={facilityList}
                            onChange={(e) => handleSelect2("nearmeDetails", e)}
                            value={seletedFacilityType}
                            style={{ zIndex: 9999 }}
                          />
                        </div>
                      </div>
                    )}
                  </Card.Body>
                </Card>
              ) : (
                ""
              )}
            </Col>
          </Row> */}

          {!editForm && (
            <button
              type="submit"
              //   disabled={!this.state.formValid}
              className="mt-3 btn btn-primary btn-sm float-lg-right"
              disabled={!formValid}
            >
              <i className="fa fa-plus "></i> <Trans>Submit</Trans>{" "}
            </button>
          )}
          {editForm && (
            <button
              className="mt-3 btn btn-primary btn-sm float-lg-right"
              onClick={(e) => updateUser(e)}
              // disabled={!formValid}
            >
              <i className="fa fa-plus "></i> <Trans>Update</Trans>{" "}
            </button>
          )}
        </form>
      </ModalBody>
    </Modal>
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

export default connect(mapStateToProps, {})(UserDetailModal);
