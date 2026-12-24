import React, { useState, useEffect } from "react";
import { Trans } from "react-i18next";
import { ButtonGroup, Button, Form } from "react-bootstrap";
import { Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import { convertToLocale } from "../../helper";
import { connect } from "react-redux";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import { CaseDetailUrl, changeCasestatusUrl } from "../../services/urls";
import { reloadPage } from "../../actions";
import { FcmNotification } from "../../services/fcm";
import { showAlert } from "../../components/core/errorhandling";
import TextArea from "../../components/Custom/TextArea";
const CASESTATUSCODES = {
  1: "Open",
  2: "Declined",
  3: "Resolved",
};

const Casedetails = ({ data, communityData, languageId }) => {
  const [loading, setLoading] = useState(true);
  const [caseDetails, setCaseDetails] = useState(null);
  const [caseModal, setCaseModal] = useState(false);
  const [caseUpdateReason, setCaseUpdateReason] = useState("");
  const [caseStatusId, setCaseStatusId] = useState(undefined);
  useEffect(() => {
    setLoading(true);
    let requestOptions = {
      caseId: data.caseId,
      languageId: data.languageId,
      selectedLanguage: languageId,
    };
    API.post(CaseDetailUrl, requestOptions)
      .then(({ data }) => {
        setCaseDetails(data.data);
        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  }, [data.caseId]);

  useEffect(() => {
    if (caseStatusId) {
      setCaseModal(true);
    }
  }, [caseStatusId]);

  const computeFormElems = (data, index, p_elems = []) => {
    let { dependentQuestionResponse } = data;
    switch (data.type) {
      case "checkbox":
        p_elems.push(
          <Form.Group controlId="checkbox" key={index}>
            <Form.Label>
              <strong>{data.question}</strong>
            </Form.Label>
            {Object.entries(data.optionMap).map(
              ([_key, checkboxOption], index) => {
                let checked = data.response.value.indexOf(_key) > -1;
                return (
                  <div key={checkboxOption} className="mb-2">
                    <Form.Check
                      disabled
                      type="checkbox"
                      // label={checkboxOption}
                      // checked={checked}
                      id={`checkbox~${index}`}
                      custom
                    >
                      <Form.Check.Input type="checkbox" checked={checked} />
                      <Form.Check.Label>{checkboxOption}</Form.Check.Label>
                    </Form.Check>
                  </div>
                );
              }
            )}
          </Form.Group>
        );
        if (dependentQuestionResponse && dependentQuestionResponse.length > 0) {
          dependentQuestionResponse.forEach((element, _ind) => {
            computeFormElems(element, `${_ind}${index}`, p_elems);
          });
        } else {
          return p_elems;
        }
        break;
      case "dropdown":
      case "radio":
        p_elems.push(
          <Form.Group controlId="radio" key={index}>
            <Form.Label>
              <strong>{data.question}</strong>
            </Form.Label>
            {Object.entries(data.optionMap).map(
              ([_key, radioOption], index) => {
                let checked = data.response.value.indexOf(_key) > -1;
                return (
                  <div key={radioOption} className="mb-2">
                    <Form.Check
                      disabled
                      type="radio"
                      // label={radioOption}
                      // checked={checked}
                      custom
                    >
                      <Form.Check.Input type="radio" checked={checked} />
                      <Form.Check.Label>{radioOption}</Form.Check.Label>
                    </Form.Check>
                  </div>
                );
              }
            )}
          </Form.Group>
        );
        if (dependentQuestionResponse && dependentQuestionResponse.length > 0) {
          dependentQuestionResponse.forEach((element, _ind) => {
            computeFormElems(element, `${_ind}${index}`, p_elems);
          });
        } else {
          return p_elems;
        }
        break;
      /* 
                case "dropdown":
                return (
                    <Form.Group controlId="dropdown" key={index}>
                        <Form.Label><strong>{data.question}</strong></Form.Label>
                        <Form.Control as="select" defaultValue={answer} disabled style={{width:'50%'}}>
                            <option>Select</option>
                            {Object.values(data.optionMap).map((dropdownOption,index) =>{
                                return <option key={index}>{dropdownOption}</option>
                            })}
                        </Form.Control>
                    </Form.Group> 
                )
            */
      case "date":
      case "text":
      case "number":
        let sVal = Array.isArray(data.response.value)
          ? data.response.value.join(",")
          : "";
        p_elems.push(
          <Form.Group controlId="textarea" key={index}>
            <Form.Label>
              <strong>{data.question}</strong>
            </Form.Label>
            <TextArea
              className="form-control"
              rows="1"
              defaultValue={sVal}
              readOnly
              style={{ width: "50%" }}
            />
          </Form.Group>
        );
        if (dependentQuestionResponse && dependentQuestionResponse.length > 0) {
          dependentQuestionResponse.forEach((element, _ind) => {
            computeFormElems(element, `${_ind}${index}`, p_elems);
          });
        } else {
          return p_elems;
        }
        break;
      /* default:
                return (
                    <Form.Group controlId="textInputs" key={index}>
                        <Form.Label><strong>{data.question}</strong></Form.Label>
                        <Form.Control type="text" defaultValue={answer} readOnly plaintext className="text-muted" />
                    </Form.Group>
                ) 
            */
      default:
        return null;
    }
    return p_elems;
  };
  const handleCaseModal = () => {
    setCaseUpdateReason("");
    setCaseStatusId(undefined);
    setCaseModal(false);
  };

  const handleCaseReason = ({ target }) => {
    let { value } = target;
    setCaseUpdateReason(value);
  };

  const submitCaseStatus = () => {
    setLoading(true);
    let oRequest = {
        caseSetId: caseDetails.id,
        communityId: communityData.communityId,
        caseStatus: {
          caseResponderEmail: communityData.email,
          caseResponderId: communityData.userId,
          caseResponderRoleType: communityData.roleName,
          caseStatusResponse: {
            comments: caseUpdateReason,
          },
          id: caseStatusId,
          status: CASESTATUSCODES[caseStatusId],
        },
      },
      oFcmRequest = {
        message: `Case #${caseDetails.id} has been ${CASESTATUSCODES[caseStatusId]}. ${caseUpdateReason}`,
        name: caseDetails.userDetails.userName,
        userId: caseDetails.userId,
        caseId: caseDetails.id,
        // caseStatus: CASESTATUSCODES[caseStatusId],
        caseStatus: "/layout/services",
        fcmId: data.fcmId,
      };

    setCaseModal(false);
    setCaseUpdateReason("");
    setCaseStatusId(undefined);

    API.put(changeCasestatusUrl, oRequest)
      .then(({ data }) => {
        setLoading(false);
        reloadPage(true);
        FcmNotification(oFcmRequest);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  };

  return (
    <>
      <Loader isLoading={loading} />
      {caseDetails && (
        <div className="pt-3">
          {/*  <div className="toolbar pb-3 border-bottom">
                        <Buttonstool data={caseDetails} updateCaseStatus={updateCaseStatus}/>
                    </div> */}
          <div className="pb-2 mt-2">
            <strong>
              <Trans>Service Name</Trans> :
            </strong>{" "}
            {caseDetails.serviceName}
          </div>
          <div className="pb-2">
            <span className="from">
              <strong>
                <Trans>Case ID</Trans> :
              </strong>{" "}
              #{caseDetails.id}
            </span>
            <span className="float-right">
              <Button variant="light" disabled>
                <Trans>{caseDetails.caseStatus.status}</Trans>
              </Button>
            </span>
          </div>
          <div className="pb-2">
            <strong>
              <Trans>Address</Trans> :
            </strong>{" "}
            {caseDetails.userDetails.address
              ? caseDetails.userDetails.address
              : "N/A"}
          </div>
          <div className="pb-2">
            <strong>
              <Trans>Applicant ID</Trans> :
            </strong>{" "}
            {caseDetails.userId}
          </div>
          <div className="pb-2">
            <strong>
              <Trans>Date</Trans> :
            </strong>{" "}
            {convertToLocale(caseDetails.createdDate).format(
              "MMM Do YYYY, h:mm a"
            )}
            , {convertToLocale(caseDetails.createdDate).fromNow()}
          </div>
          <div className="d-flex flex-column py-4">
            <ButtonGroup>
              <Button disabled={true} className="mx-1">
                <span className="fa fa-image"></span>
              </Button>
              <Button disabled={true} className="mx-1">
                <span className="fa fa-play-circle"></span>
              </Button>
              <Button disabled={true} className="mx-1">
                <span className="fa fa-headphones"></span>
              </Button>
              <Button disabled={true} className="ml-1">
                <span className="fa fa-barcode"></span>
              </Button>
            </ButtonGroup>
          </div>
          {caseDetails.questionResponse &&
            caseDetails.questionResponse.length > 0 && (
              <div className="question border mt-4 p-3">
                <Form>
                  {caseDetails.questionResponse.map((q, i) => {
                    return computeFormElems(q, i);
                  })}
                </Form>
              </div>
            )}
        </div>
      )}
      <Modal
        className="casedetailsmodal"
        isOpen={caseModal}
        toggle={handleCaseModal}
      >
        <ModalHeader toggle={handleCaseModal}>
          <Trans>{CASESTATUSCODES[caseStatusId]}</Trans>
        </ModalHeader>
        <ModalBody>
          <Form>
            <Form.Group controlId="reason">
              <Form.Label>
                <Trans>Reason</Trans>
              </Form.Label>
              <TextArea
                className="form-control"
                rows="3"
                onChange={handleCaseReason}
              />
            </Form.Group>
          </Form>
        </ModalBody>
        <ModalFooter>
          <Button
            variant="primary"
            onClick={submitCaseStatus}
            disabled={caseUpdateReason === "" && true}
          >
            <Trans>Ok</Trans>
          </Button>
          <Button variant="danger" onClick={handleCaseModal}>
            <Trans>Cancel</Trans>
          </Button>
        </ModalFooter>
      </Modal>
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return { communityData: communityData, languageId: selectedLang.languageId };
};
export default connect(mapStateToProps, null)(Casedetails);
