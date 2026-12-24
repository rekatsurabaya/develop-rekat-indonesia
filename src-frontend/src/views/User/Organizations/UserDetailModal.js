/**AddGetInvolvedModal */
import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import {
  Modal,
  ModalHeader,
  ModalBody,
  Input,
  ModalFooter,
  CustomInput,
} from "reactstrap";
import { Card, Row,Button, Col, Form } from "react-bootstrap";
import Select from "react-select";
import { Trans } from "react-i18next";
import InputComponent from "../../../components/Custom/InputComponent";
import "react-phone-number-input/style.css";
import PhoneInput from "react-phone-number-input";
import API from "../../../services";
import CloudinaryService from "../../../services/cloudinary";
import { showAlert } from "../../../components/core/errorhandling";
import * as URL from "../../../services/urls";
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


  const [icon, seticon] = useState("");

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
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: val,
    };
    setform(updatedForm);
  };

  const uploadLogo = ({ target }) => {
    setLoading(true);
    let oRequest = {
      communityid: UUID,
    },
      oFile = target.files[0];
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
              form['logoURL'] = data.secure_url;
              seticon(data.secure_url);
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
        showAlert();
      });
  };
  if (form["roleId"] != undefined) {
    console.log(form);
  }

  return (
    <Modal
      isOpen={modal}
      toggle={toggleModal}
      className={`${className ? className : ""} modal-lg`}
    >
      <ModalHeader toggle={toggleModal}>Add Organization
        <Button
          variant="primary"
          className="userDetailBtn"
          onClick={() => toggleModal(false)}
        >
          <i className=" fa fa-window-close color-white "></i>
        </Button>
      </ModalHeader>
      <ModalBody className="p-3 modal-btnsm">
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor={`name`} className="col-form-label">
              <Trans>Organization</Trans>
            </label>
            <div className="input-group">
              <InputComponent
                required
                type="text"
                className={`form-control`}
                id={`name`}
                name={`name`}
                placeholder={t("Enter Organization name")}
                value={form["name"] ? form["name"] : ""}
                onChange={({ target }) =>
                  handleInputChange("name", target.value)
                }
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor={`website`} className="col-form-label">
              <Trans>Website</Trans>
            </label>
            <div className="input-group">
              <InputComponent
                required
                type="text"
                className={`form-control`}
                id={`website`}
                name={`website`}
                placeholder={t("Enter Website name")}
                value={form["website"] ? form["website"] : ""}
                onChange={({ target }) =>
                  handleInputChange("website", target.value)
                }
              />
            </div>
          </div>
          <div>
            <Row>
              <Col sm="12" md="6">
                <div className="form-group">
                  <label className="control-label">{t("Logo")}</label>
                  <InputComponent
                    type="file"
                    name="logoURL"
                    className="communityLogo_fileupload form-control-file"
                    accept=".jpg, .jpeg, .png"
                    onChange={(e) => uploadLogo(e, true)}
                  />
                  <Button variant="link" onClick={(e) => seticon("")}>
                    {t("Clear")}
                  </Button>
                </div>
              </Col>
              <Col sm="12" md="3">
                <img
                  alt=""
                  src={icon ? icon : "../../../assets/images/no-image.png"}
                  className="img-responsive noImage"
                  onError={(e) => {
                    e.target.src = require("../../../assets/images/no-image.png");
                  }}
                />
              </Col>
            </Row>
          </div>

          {!editForm && (
            <button
              type="submit"
              //   disabled={!this.state.formValid}
              className="mt-3 btn btn-primary btn-sm float-lg-right"
              // disabled={!formValid}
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
