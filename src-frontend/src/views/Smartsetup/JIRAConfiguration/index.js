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
import API from "../../../services";
import { successWarning, showAlert, successAlert } from "../../../components/core/errorhandling";
import BootstrapSwitchButton from "bootstrap-switch-button-react";
import Loader from "../../../components/loaders/loader";
import InputComponent from "../../../components/Custom/InputComponent";


const JIRAConfiguration = ({ communityData, languageId, UUID }) => {
  const [t] = useTranslation();
  const [jiraConfigurationFlag, setJIRAConfigurationFlag] = useState(false);
  const [loading, setLoading] = useState(false);
  const [apiKey, setAPIKey] = useState('');
  const [username, setUserName] = useState('');

  useEffect(() => {
    API.post(URL.getJiraFeeedbackForCommunity, { communityId: UUID }).then((res) => {
      let oData = res.data ? res.data.data : {};
      if (oData) {
        setJIRAConfigurationFlag(oData.isJiraFeedback)
        setAPIKey(oData.apiKey)
        setUserName(oData.username)
      }
    }).catch((e) => {
      console.log(e)
    });
  }, [UUID]);

  const handleSubmit = (e) => {
    e.preventDefault();
    setLoading(true);
    let oRequest = { communityId: UUID, isJiraFeedback: jiraConfigurationFlag, apiKey: apiKey, username: username }
    API.post(URL.setJiraFeeedbackForCommunity, oRequest).then((res) => {
      successAlert("Flag set successfully", () => {
        window.location.reload();
      });
      setLoading(false);
    }).catch((e) => {
      console.log(e)
    });
  }

  return (
    <>
      <Loader isLoading={loading} />
      <div className="row">
        <div className="col-lg-6">
          <label className="pr-2 d-block" for="head">
            {t("Enable JIRA Configuration")}
          </label>
          <BootstrapSwitchButton
            onChange={(e) => setJIRAConfigurationFlag((prev) => !prev)}
            checked={jiraConfigurationFlag ? jiraConfigurationFlag : false}
            size="xs"
          />
        </div>
      </div>
      <div className="row mt-2">
        <div className="col-lg-6">
          <label className="pr-2 d-block" for="head">
            {t("Reporter")}
          </label>
          <InputComponent
            className="form-control"
            type="text"
            placeholder={t("Enter reporter here")}
            value={username}
            onChange={(e) => setUserName(e.target.value)}
          />
        </div>
      </div>
      <div className="row mt-2">
        <div className="col-lg-6">
          <label className="pr-2 d-block" for="head">
            {t("APIKey")}
          </label>
          <InputComponent
            className="form-control"
            type="text"
            placeholder={t("Enter APIKey here")}
            value={apiKey}
            onChange={(e) => setAPIKey(e.target.value)}
          />
        </div>
      </div>
      <div className="text-center card-footer mt-3">
        <button type="submit" className="mr-3 btn btn-primary btn-sm" onClick={e => handleSubmit(e)}>
          <i className="fa fa-dot-circle-o"></i>  {t("Submit")}{" "}
        </button>
      </div>

    </>
  )
};
const mapStateToProps = ({ communityData }) => {
  return { communityData: communityData, UUID: communityData.communityId ? communityData.communityId : null, languageId: 1 };
};
export default connect(mapStateToProps, null)(JIRAConfiguration);
