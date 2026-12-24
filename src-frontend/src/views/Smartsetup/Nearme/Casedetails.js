import React, { useState, useEffect } from "react";
import { Trans } from "react-i18next";
import { ButtonGroup, Button, Form } from "react-bootstrap";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import {convertToLocale} from '../../../helper';
import { connect } from "react-redux";
import Loader from "../../../components/loaders/loader";
import API from "../../../services";
import { CaseDetailUrl, changeCasestatusUrl } from "../../../services/urls";
import { showAlert } from "../../../components/core/errorhandling";
import TextArea from '../../../components/Custom/TextArea';
const CASESTATUSCODES = {
  1: "Open",
  2: "Declined",
  3: "Resolved",
};

const Casedetails = ({ data, communityData }) => {
  const [loading, setLoading] = useState(true);
  const [caseDetails, setCaseDetails] = useState(null);
  const [caseModal, setCaseModal] = useState(false);
  const [caseUpdateReason, setCaseUpdateReason] = useState("");
  const [caseStatusId, setCaseStatusId] = useState(undefined);

  useEffect(() => {
    setCaseDetails(data)
  },[data])
  



  useEffect(() => {
    if (caseStatusId) {
      setCaseModal(true);
    }
  }, [caseStatusId]);
  
  
  const handleCaseModal = () => {
    setCaseUpdateReason("");
    setCaseStatusId(undefined);
    setCaseModal(false);
  };

  const handleCaseReason = ({ target }) => {
    let { value } = target;
    setCaseUpdateReason(value);
  };

 

  return (
    <>
     
      {caseDetails && (
        <div className="pt-3">
          <div className="pb-2 mt-2">
            <strong>
              <Trans>Facility Name</Trans> :
            </strong>{" "}
            {caseDetails.name}
          </div>
          <div className="pb-2">
            <span className="from">
              <strong>
                <Trans>Facility ID</Trans> :
              </strong>{" "}
              #{caseDetails.id}
            </span>
          </div>
          <div className="pb-2">
            <strong>
              <Trans>Country</Trans> :
            </strong>{" "}
            {caseDetails.country
              ? caseDetails.country
              : "N/A"}
          </div>
          <div className="pb-2">
            <strong>
              <Trans>State</Trans> :
            </strong>{" "}
            {caseDetails.state
              ? caseDetails.state
              : "N/A"}
          </div>
          <div className="pb-2">
            <strong>
              <Trans>District</Trans> :
            </strong>{" "}
            {caseDetails.district
              ? caseDetails.district
              : "N/A"}
          </div>
          <div className="pb-2">
            <strong>
              <Trans>Address</Trans> :
            </strong>{" "}
            {caseDetails.address
              ? caseDetails.address
              : "N/A"}
          </div>
          <div className="pb-2">
            <strong>
              <Trans>Date</Trans> :
            </strong>{" "}
            {convertToLocale(caseDetails.createdDate).format("MMM Do YYYY, h:mm a")},{" "}
            {convertToLocale(caseDetails.createdDate).fromNow()}
          </div>
         
        </div>
      )}
    </>
  );
};

const mapStateToProps = ({ communityData }) => {
  return { communityData: communityData };
};
export default connect(mapStateToProps, null)(Casedetails);
