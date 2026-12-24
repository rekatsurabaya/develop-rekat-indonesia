import React, { useEffect, useState } from "react";
import { Trans, useTranslation } from "react-i18next";
import InputComponent from "../../../components/Custom/InputComponent";
import Select from "react-select";
import { logError } from "../../../helper/auth";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { connect } from "react-redux";
import Loader from "../../../components/loaders/loader";
import {
  showAlert,
  showErrorMessage,
  successAlert,
} from "../../../components/core/errorhandling";

const mapStateToProps = ({ communityData }) => {
  return {
    UUID: communityData.communityId,
  };
};

const UserOnboarding = ({ UUID }) => {
  const [t] = useTranslation();
  const [form, setform] = useState({});
  const [seletedRoleType, setSeletedRoleType] = useState({});
  const [roleTypeOptions, setRoleTypeOptions] = useState([]);
  const [formValid, setFormValid] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const oRequest = {
      communityId: UUID,
    };

    API.post(URL.getCommunitywiseRoleList, oRequest)
      .then((data) => {
        const allRoleType = data.data.data;
        let options = [];
        allRoleType.map((roleobj, index) => {
          options.push({
            value: roleobj.roleId,
            label: roleobj.roleName,
          });
        });
        setRoleTypeOptions(options);
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        const errorObj = {
          component: "UserOnboarding",
          method: "useEffect",
          error: e,
        };
        logError(errorObj);
      });
  }, []);

  useEffect(() => {
    setFormValid(form["userName"]);
  }, [form["userName"]]);

  const handleInputChange = (field, val) => {
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: val,
    };
    setform(updatedForm);
  };

  const handleSelect = (field, option) => {
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: option,
    };
    setSeletedRoleType(option);
    setform(updatedForm);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const oAddUserRequest = {
      communityId: UUID,
      userName: form.userName,
      roleId: form.roleType.value,
      roleType: form.roleType.label,
    };
    setLoading(true);
    API.post(URL.addUserForCommunity, oAddUserRequest)
      .then((res) => {
        if (res.data.status == 400) {
          showErrorMessage(t(res.data.message));
        } else {
          successAlert(t(res.data.message));
        }
        setform({});
        setSeletedRoleType({});
        setFormValid(false);
        setLoading(false);
      })
      .catch((e) => {
        showAlert();
        setLoading(false);
        const errorObj = {
          component: "UserOnboarding",
          method: "handleSubmit",
          error: e,
        };
        logError(errorObj);
      });
  };
  return (
    <>
      <Loader isLoading={loading} />
      <div className="user-onboarding-container">
        <div className="form-group">
          <label htmlFor={`username`} className="col-form-label">
            <Trans>Username</Trans>
          </label>
          <div className="input-group">
            <InputComponent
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
          <div className="input-group">
            <Select
              name="roletype"
              className="flex-fill p-0"
              placeholder={t("Please select user type")}
              options={roleTypeOptions}
              onChange={(e) => handleSelect("roleType", e)}
              value={Object.keys(seletedRoleType).length > 0 && seletedRoleType}
              style={{ zIndex: 9999 }}
            />
          </div>
        </div>
        <div className="user-onboarding-button">
          <button
            onClick={handleSubmit}
            className="btn btn-info"
            disabled={!formValid}
          >
            <i className="fa fa-plus "></i> <Trans>Add User</Trans>
          </button>
        </div>
      </div>
    </>
  );
};

export default connect(mapStateToProps)(UserOnboarding);
