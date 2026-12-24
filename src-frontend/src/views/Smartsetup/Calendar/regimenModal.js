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
} from "reactstrap";
import Select from "react-select";
import { Trans } from "react-i18next";

const UserDetailModal = ({
  UUID,
  openModal,
  roleTypeOption,
  temproleTypeOption,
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
  const [dropdownoptions,setdropdownoptions] = useState([]);

  useEffect(() => {
    setModal(openModal);
    if (actionType == "edit") {
      seteditForm(true);
      setFormDetail();
    }else{
      resetForm()
    }
  }, [openModal]);
  

  const setFormDetail = () => {
    setform(seletedUser);
    console.log(seletedUser)
    console.log("setFormDetail>", temproleTypeOption);
    var roleTypeOptionarr = []
    temproleTypeOption.map((role) => {
      seletedUser.treatmentId.map((i) => {
      console.log(role,i)
     
        if (role.value == i) {
          roleTypeOptionarr.push(role)
         
        }
      })
     
    });
    setseletedRoleType(roleTypeOptionarr);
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
    seteditForm(false);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    console.log("handleSubmit>>", form);
    submitForm(form)
    toggleModal();
  };

  const updateUser = (e) => {
    e.preventDefault();
    console.log("handleSubmit>>", form);
    updateForm(form)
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

  return (
    <Modal
      isOpen={modal}
      toggle={toggleModal}
      className={`${className ? className : ""} modal-lg`}
    >
      <ModalHeader toggle={toggleModal}>Regimen detail</ModalHeader>
      <ModalBody className="p-3">
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor={`username`} className="col-form-label">
              <Trans>Regimen Name</Trans>
            </label>
            <div className="input-group">
              <input
                disabled={editForm}
                
                type="text"
                className={`form-control`}
                id={`username`}
                name={`username`}
                placeholder={t("Enter Regimen Name")}
                value={form["regimentName"] ? form["regimentName"] : ""}
                onChange={({ target }) =>
                  handleInputChange("regimentName", target.value)
                }
              />
            </div>
          </div>
          <div className="form-group">
            <label htmlFor={`roletype`} className="col-form-label">
              <Trans>Treatment name</Trans>
            </label>
            <div className="input-group">
              <Select
                name="roletype"
                isMulti={true}
                className="flex-fill p-0"
                placeholder={t('Please select user type')}
                options={roleTypeOption}
                onChange={(e) => handleSelect("roleType", e)}
                value={seletedRoleType}
              />
            </div>
          </div>
          {!editForm && (
            <button
              type="submit"
              //   disabled={!this.state.formValid}
              className="mt-3 btn btn-primary btn-sm"
            >
              <i className="fa fa-plus"></i> <Trans>Add</Trans>{" "}
            </button>
          )}
          {editForm && (
            <button
              className="mt-3 btn btn-primary btn-sm"
              onClick={(e) => updateUser(e)}
            >
              <i className="fa fa-plus"></i> <Trans>Update</Trans>{" "}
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
