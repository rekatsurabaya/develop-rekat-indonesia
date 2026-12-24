import React, { useState, useEffect, useMemo } from "react";
import { Trans, useTranslation } from "react-i18next";
import { ButtonGroup, Button, Form, Card } from "react-bootstrap";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Row,
  Col,
} from "reactstrap";
import Slider from "react-slick";
import ReactPlayer from "react-player";
import { connect } from "react-redux";
import Select from "react-select";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import Buttonstool from "./Buttonstool";
import Disscussionboard from "./Disscussionboard";
import { reloadPage } from "../../actions";
import { FcmNotification } from "../../services/fcm";
import { showAlert, successAlert } from "../../components/core/errorhandling";
import { convertToLocale, whatsAppMessageRequest } from "../../helper";
import { db } from "../../services/firebase";
import swal from "sweetalert";
import TextArea from "../../components/Custom/TextArea";
import Missingdetails from "./Missingdetails";
import { logError } from "../../helper/auth";
import { exportMessage } from "../../services/CommunitySpecific";
import {
  getTwilioBasicAuthHeader,
  isTwilioWhatsappConfigured,
  mobileAppUrl,
  twilioWhatsappFrom,
  whatsappBrandLine,
} from "../../config/runtime";
const CASESTATUSCODES = {
  1: "Open",
  2: "Declined",
  3: "Resolved",
  4: "Validated",
  5: "Unable to resolve",
  10: "Deactivate",
  8: "Suspected TB case",
  11: "Reactivate",
  12: "Escalated",
};

const Casedetails = ({
  data,
  communityData,
  reloadPage,
  languageId,
  bIsSupport,
  categories,
  supports,
  responderModule,
  responderList,
  UUID,
}) => {
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [caseDetails, setCaseDetails] = useState(null);
  const [caseModal, setCaseModal] = useState(false);
  const [attachmentModal, setattachmentModal] = useState(false);
  const [caseUpdateReason, setCaseUpdateReason] = useState("");
  const [caseStatusId, setCaseStatusId] = useState(undefined);
  const [attachmentArr, setattachmentArr] = useState([]);
  const [attachmentType, setattachmentType] = useState("");
  const [supportModal, setsupportModal] = useState(false);
  const [addedSupport, setaddedSupport] = useState({});
  const [enableaddSupport, setenableaddSupport] = useState(false);
  const [categoryAdded, setcategoryAdded] = useState({});
  const [selectedResponder, setselectedResponder] = useState(null);
  const [statusMessage, setStatusMessage] = useState(false);
  const [escalatedTo, setEscalatedTo] = useState(null);
  const [escalationRoles, setEscalationRoles] = useState([]);

  const imagesURLS = useMemo(() => {
    let aUrls = [];
    if (caseDetails) {
      (caseDetails.questionResponse || []).forEach(({ responseExtension }) => {
        aUrls = [...aUrls, ...(responseExtension.imageURLs || [])];
      });
    }
    return aUrls;
  }, [caseDetails]);

  const videoURLS = useMemo(() => {
    let aUrls = [];
    if (caseDetails) {
      (caseDetails.questionResponse || []).forEach(({ responseExtension }) => {
        aUrls = [...aUrls, ...(responseExtension.videoURLs || [])];
      });
    }
    return aUrls;
  }, [caseDetails]);
  const audioURLS = useMemo(() => {
    let aUrls = [];
    if (caseDetails) {
      (caseDetails.questionResponse || []).forEach(({ responseExtension }) => {
        aUrls = [...aUrls, ...(responseExtension.audioURLs || [])];
      });
    }
    return aUrls;
  }, [caseDetails]);

  useEffect(() => {
    setLoading(true);
    // let requestOptions = { caseId: data.caseId, languageId: languageId };
    let requestOptions = {
      caseId: data.caseId,
      languageId: data.languageId,
      selectedLanguage: languageId,
    };
    setselectedResponder(null);
    setCaseDetails(null);
    API.post(URL.CaseDetailUrl, requestOptions)
      .then(({ data }) => {
        setCaseDetails(data.data);
        let { supportList, categoryList } = data.data,
          oSup = {},
          oCats = {};
        (supportList || []).forEach(({ supportId, supportName }) => {
          oSup[supportId] = { checked: true, name: supportName };
        });
        setaddedSupport(oSup);
        (categoryList || []).forEach(({ categoryId, categoryName }) => {
          oCats[categoryId] = { checked: true, name: categoryName };
        });
        setcategoryAdded(oCats);
        if (data.data.responderCaseIdLinking) {
          let { responderId } = data.data.responderCaseIdLinking,
            oOption = responderList.filter(
              ({ value }) => value === responderId
            )[0];
          if (oOption) {
            setselectedResponder(oOption);
          }
        }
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
                let checked =
                  data && data.response && data.response.value
                    ? data.response.value.indexOf(_key) > -1
                    : false;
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
                let checked = data.response
                  ? data.response.value.indexOf(_key) > -1
                  : false;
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
      case "nearme":
      case "facility":
      case "time":
        let sVal = Array.isArray(data?.response?.value)
          ? data.response.value.join(",")
          : "";
        p_elems.push(
          <Form.Group controlId="textarea" key={index}>
            <Form.Label>
              <strong>{data.question}</strong>
            </Form.Label>
            <TextArea
              className="form-control caseDetailText"
              rows="1"
              defaultValue={sVal}
              readOnly
              // style={{
              //   width: "50%",
              //   height: "100px",
              // }}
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
  const updateCaseStatus = (p_val, statusMessage) => {
    setCaseStatusId(p_val);
    setStatusMessage(statusMessage);
    if (p_val === "12") {
      const oRequest = {
        communityId: UUID,
        levelBased: true,
      };
      setLoading(true);
      API.post(URL.getAdminRegistrationRoles, oRequest)
        .then(({ data }) => {
          const adminRoles = data.data.adminRegRoles;
          const roles = Object.keys(adminRoles)
            .filter((s) => s != communityData.roleId)
            .map((role) => {
              return { roleId: role, roleName: adminRoles[role] };
            });
          setEscalationRoles(roles);

          setLoading(false);
        })
        .catch((error) => {
          setLoading(false);
          var errorObj = {
            component: "CaseDetails",
            method: "updateCaseStatus",
            error,
          };
          logError(errorObj);
        });
    }
  };

  const handleCaseModal = () => {
    setCaseUpdateReason("");
    setCaseStatusId(undefined);
    setCaseModal(false);
  };

  const handleAttachmentModal = (attachmentArr, filetype) => {
    // setCaseUpdateReason('');
    // setCaseStatusId(undefined);
    setattachmentArr(attachmentArr);
    setattachmentType(filetype);
    setattachmentModal(!attachmentModal);
  };

  const handleCaseReason = ({ target }) => {
    let { value } = target;
    setCaseUpdateReason(value);
  };

  const submitCaseStatus = (postValidateStatus) => {
    setLoading(true);
    let sMsg = `${t("The Administrator has")} ${t(
        CASESTATUSCODES[caseStatusId]
      )} ${t("your issue reported on")} ${caseDetails.serviceName} ${t(
        "by commenting"
      )} ${caseUpdateReason}`,
      oRequest = {
        postValidateStatus,
        caseSetId: caseDetails.id,
        communityId: communityData.communityId,
        caseStatus: {
          caseResponderEmail: communityData.userName,
          caseResponderId: communityData.userId,
          caseResponderRoleId:
            CASESTATUSCODES[caseStatusId] === "Resolved" ||
            CASESTATUSCODES[caseStatusId] === "Declined"
              ? communityData.roleId
              : null,
          caseResponderRoleType: communityData.roleName,
          caseStatusResponse: {
            comments: caseUpdateReason,
          },
          escalateTo: escalatedTo,
          id: caseStatusId,
          status: CASESTATUSCODES[caseStatusId],
        },
        notificationMessage: sMsg,
      },
      oFcmRequest = {
        message: `Case #${caseDetails.id} has been ${CASESTATUSCODES[caseStatusId]}. ${caseUpdateReason}`,
        name: caseDetails.userDetails?.userName
          ? caseDetails.userDetails.userName
          : "",
        userId: caseDetails.userId,
        caseId: caseDetails.id,
        // caseStatus: CASESTATUSCODES[caseStatusId],
        caseStatus: "/layout/services",
        fcmId: data.fcmId,
        //chatType: "service"
        chatType: CASESTATUSCODES[caseStatusId],
      };

    if (bIsSupport && caseStatusId === "4") {
      let aCats = [];
      for (let i in categoryAdded) {
        if (categoryAdded[i].checked) {
          aCats.push({
            categoryDescription: "",
            categoryId: i,
            categoryName: categoryAdded[i].name,
          });
        }
      }
      if (aCats.length > 0) {
        oRequest.communityCaseCategoryList = aCats;
      }
    }

    setCaseModal(false);
    setCaseUpdateReason("");
    setCaseStatusId(undefined);
    API.put(URL.changeCasestatusUrl, oRequest)
      .then(({ data }) => {
        setLoading(false);
        swal(t("Case status changed!"), {
          icon: "success",
        });
        reloadPage(true);
        if (data) {
          FcmNotification(oFcmRequest);
        }
        if (
          exportMessage.includes(UUID) &&
          oRequest.caseStatus.status == "Resolved" &&
          isTwilioWhatsappConfigured()
        ) {
          let userPhoneNumber;
          let userName;

          caseDetails.userRegistrationResponseList.forEach((user) => {
            if (user.commonIdentifier?.toUpperCase() === "PHONENUMBER") {
              userPhoneNumber = user.responseList.join("");
            }
            if (user.commonIdentifier?.toUpperCase() === "PROFILE") {
              userName = user.responseList.join("");
            }
          });
          let msg = `Dear ${
            userName || caseDetails.userId
          }, Your report challenge has been marked  resolved.
Case ID: ${caseDetails.id}.
To check the repose click the link below and login.
${mobileAppUrl}

Regards,
${whatsappBrandLine}`;
          var payload = {
            To: "whatsapp:" + userPhoneNumber,
            From: twilioWhatsappFrom,
            Body: msg,
          };
          const formData = new FormData();
          Object.keys(payload).forEach((key) => {
            formData.append(key, payload[key]);
          });
          return whatsAppMessageRequest(
            URL.whatsappMessageCaseResolved,
            formData,
            {
              Authorization: getTwilioBasicAuthHeader(),
              "Content-Type": "application/x-www-form-urlencoded",
            }
          )
            .then((res) => {
              return Promise.resolve(res);
            })
            .catch((err) => {
              var errorObj = {
                component: "Casedetails",
                method: "sendWhatsAppMessage",
                error: err,
              };
              logError(errorObj);
              return Promise.reject(err);
            });
        }
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  };

  const downloadCaseReport = () => {
    setLoading(true);
    let oDwonloadUrl = {
      communityId: caseDetails.communityId,
      caseId: caseDetails.id,
    };

    API.post(URL.downloadPdfReportByCaseIdUrl, oDwonloadUrl)
      .then(({ data }) => {
        let caseReportContent = data.data.fileData;
        const fileBlob = new Blob([base64ToUint8Array(caseReportContent)], {
          type: "application/pdf",
        });

        let objectURL = URL.createObjectURL(fileBlob);
        const exportLinkElement = document.createElement("a");
        exportLinkElement.hidden = true;
        exportLinkElement.download =
          "Case_Report_" + new Date().toLocaleString() + ".pdf";
        exportLinkElement.href = objectURL;
        exportLinkElement.text = "downloading...";

        document.body.appendChild(exportLinkElement);
        exportLinkElement.click();

        URL.revokeObjectURL(objectURL);
        exportLinkElement.remove();
        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  };

  // Function to convert base 64 API into string
  const base64ToUint8Array = (string) => {
    let raw = window.atob(string);
    let rawLength = raw.length;
    let array = new Uint8Array(new ArrayBuffer(rawLength));
    for (var i = 0; i < rawLength; i += 1) {
      array[i] = raw.charCodeAt(i);
    }
    return array;
  };

  const nextClick = (e) => {
    // var arr = this.state.videoFlag
    // arr[e] = false;
    // this.setState({
    //   videoFlag: arr
    // })
  };

  // var settings = {
  //   dots: true,
  //   infinite: false,
  //   speed: 500,
  //   slidesToShow: 1,
  //   swipeToSlide: true,
  //   adaptiveHeight: true,
  //   slidesToScroll: 1,
  //   fade: false,
  // beforeChange: () => nextClick(),
  // afterChange: this.afterChange,
  // };

  var settings = {
    dots: true,
    infinite: true,
    speed: 500,
    slidesToShow: 1,
    slidesToScroll: 1,
    swipeToSlide: true,
  };

  const renderAttachment = () => {
    if (!attachmentArr) {
      return;
    }

    let temp = [];
    attachmentArr.map((attachment, key) => {
      switch (attachmentType) {
        case "image":
          temp.push(<img src={attachment} alt="img" width="100%" />);
          break;
        case "video":
          temp.push(
            <ReactPlayer
              url={attachment}
              width={400}
              light={true}
              style={{ marginTop: "0px" }}
              playing={true}
            />
          );
          break;
        default:
          temp.push(
            <ReactPlayer
              url={attachment}
              width={400}
              light={true}
              style={{ marginTop: "0px" }}
              playing={true}
            />
          );
      }
    });
    return temp;
  };

  const showSupportModal = () => {
    setsupportModal((prev) => !prev);
  };

  const addSupportForcase = () => {
    let i,
      aSupport = [];
    for (i in addedSupport) {
      if (addedSupport[i].checked) {
        aSupport.push({
          supportDescription: "",
          supportId: i,
          supportName: addedSupport[i].name,
        });
      }
    }
    let oRequest = {
      caseId: data.caseId,
      communityCaseSupport: aSupport,
      communityId: communityData.communityId,
    };
    setLoading(true);
    API.put(URL.addCommunityCaseSupport, oRequest)
      .then(({ data }) => {
        showSupportModal();
        setLoading(false);
      })
      .catch((e) => {
        showSupportModal();
        setLoading(false);
        showAlert();
      });
  };

  const getAddress = () => {
    let sAddress =
      caseDetails.userDetails && caseDetails.userDetails.address
        ? caseDetails.userDetails && caseDetails.userDetails.address
        : caseDetails.locationDetails &&
          caseDetails.locationDetails.formattedAddress
        ? caseDetails.locationDetails &&
          caseDetails.locationDetails.formattedAddress
        : "";
    return sAddress ? sAddress : "N/A";
  };

  const submitResponder = () => {
    let oRequest = {
      assignBy: communityData.userId,
      caseId: data.caseId,
      communityId: communityData.communityId,
      responderId: selectedResponder.value,
    };
    setLoading(true);
    API.post(URL.assignResponderToCaseId, oRequest)
      .then(({ data }) => {
        setLoading(false);
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  };

  const getFacilityName = (p_regitration) => {
    let sFacility = "",
      oFacility = (p_regitration || []).filter(
        ({ title }) => title === "facility"
      )[0];
    if (oFacility) {
      sFacility = (oFacility.responseList || []).join(",");
    }
    return sFacility;
  };

  const getUserType = (data) => {
    let x = data.userRegistrationResponseList;
    let userType =
      x &&
      x.filter(
        (a) =>
          a.name === "Types of users" ||
          a.name === "Типы пользователей" ||
          a.name === "Пайдаланушылардың түрлері"
      );
    if (userType && userType.length > 0) {
      let resList = userType[0].responseList;
      return resList.toString();
    } else {
      return "N/A";
    }
  };

  // const getUserType = (data) => {
  //   let x = data.userRegistrationResponseList;
  //   let userType = x.filter(a=>a.questionId === 209);
  //   if(userType && userType.length > 0){
  //     let resList = userType[0].responseList;
  //     return resList.toString()
  //   } else {
  //     return "N/A";
  //   }
  // }

  const getCode = (data) => {
    if (
      caseDetails.questionResponse &&
      caseDetails.questionResponse.length > 0 &&
      caseDetails.questionResponse[0].dependentQuestionResponse &&
      caseDetails.questionResponse[0].dependentQuestionResponse.length > 0 &&
      caseDetails.questionResponse[0].dependentQuestionResponse[0]
        .dependentQuestionResponse &&
      caseDetails.questionResponse[0].dependentQuestionResponse[0]
        .dependentQuestionResponse.length > 5
    ) {
      // Concatenating the surname + name + father's name
      let firstPart =
        caseDetails.questionResponse[0].dependentQuestionResponse[0].dependentQuestionResponse[3].response.value[0].slice(
          0,
          3
        ) +
        caseDetails.questionResponse[0].dependentQuestionResponse[0].dependentQuestionResponse[4].response.value[0].slice(
          0,
          2
        ) +
        caseDetails.questionResponse[0].dependentQuestionResponse[0].dependentQuestionResponse[5].response.value[0].slice(
          0,
          2
        );

      let dobPart =
        caseDetails.questionResponse[0].dependentQuestionResponse[0].dependentQuestionResponse[1].response.value[0].slice(
          8,
          10
        ) +
        caseDetails.questionResponse[0].dependentQuestionResponse[0].dependentQuestionResponse[1].response.value[0].slice(
          5,
          7
        ) +
        caseDetails.questionResponse[0].dependentQuestionResponse[0].dependentQuestionResponse[1].response.value[0].slice(
          2,
          4
        );
      return `${firstPart}${dobPart}`;
    } else {
      return `${"N/A"}`;
    }
  };

  const facilityName = getFacilityName(
    caseDetails?.userRegistrationResponseList
  );

  return (
    <>
      <Loader isLoading={loading} />
      {caseDetails && (
        <div className="pt-3">
          <div className="toolbar pb-3 border-bottom">
            <Buttonstool
              data={caseDetails}
              updateCaseStatus={updateCaseStatus}
              downloadCase={downloadCaseReport}
              bIsSupport={supports.length > 0}
              showSupportModal={showSupportModal}
              UUID={UUID}
              enableEscalation={communityData.enableEscalation}
              levelBased={communityData.levelBased}
            />
          </div>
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
            {getAddress()}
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
          <div className="pb-2">
            <strong>
              <Trans>Channel</Trans> :
            </strong>{" "}
            {caseDetails?.communicationDetails &&
            caseDetails?.communicationDetails?.channel
              ? caseDetails?.communicationDetails?.channel
              : "App"}
          </div>
          {communityData.communityId === "09e90a3b616bc911f2d9bb469aa71c49" && (
            <div className="pb-2">
              <strong>
                <Trans>Type of users</Trans> :
              </strong>{" "}
              {t(getUserType(caseDetails))}
            </div>
          )}
          {communityData.communityId === "81f07a2f7e176e0c0df17bffb4250ca1" && (
            <div className="pb-2">
              <strong>
                <Trans>Code</Trans> :
              </strong>{" "}
              {getCode(caseDetails)}
            </div>
          )}
          {facilityName !== "" && (
            <div className="pb-2">
              <strong>
                <Trans>
                  {caseDetails.userRegistrationResponseList && facilityName
                    ? "Facility :"
                    : ""}
                </Trans>
              </strong>{" "}
              {caseDetails.userRegistrationResponseList ? facilityName : ""}
            </div>
          )}
          {caseDetails.healthWorkerId &&
          caseDetails.nearmeDetails &&
          caseDetails.nearmeDetails["name"] ? (
            <div className="pb-2">
              <strong>
                <Trans>Facility Name</Trans> :
              </strong>{" "}
              {caseDetails.nearmeDetails["name"]}
            </div>
          ) : caseDetails.nearmeCaseIdDetails &&
            caseDetails.nearmeCaseIdDetails["name"] ? (
            <div className="pb-2">
              <strong>
                <Trans>Facility Name</Trans> :
              </strong>{" "}
              {caseDetails.nearmeCaseIdDetails["name"]}
            </div>
          ) : (
            ""
          )}
          {caseDetails.healthWorkerId &&
          caseDetails.nearmeDetails &&
          caseDetails.nearmeDetails["address"] ? (
            <div className="pb-2">
              <strong>
                <Trans>Facility Address</Trans> :
              </strong>{" "}
              {caseDetails.nearmeDetails["address"]}
            </div>
          ) : caseDetails.nearmeCaseIdDetails &&
            caseDetails.nearmeCaseIdDetails["address"] ? (
            <div className="pb-2">
              <strong>
                <Trans>Facility Address</Trans> :
              </strong>{" "}
              {caseDetails.nearmeCaseIdDetails["address"]}
            </div>
          ) : (
            ""
          )}

          {caseDetails.healthWorkerId ? (
            <div className="pb-2">
              <strong>
                <Trans>Health Worker Id</Trans> :
              </strong>{" "}
              {caseDetails.healthWorkerId}
            </div>
          ) : (
            ""
          )}

          {caseDetails.healthWorkerUsername != null ? (
            <div className="pb-2">
              <strong>
                <Trans>Health Worker Name</Trans> :
              </strong>{" "}
              {caseDetails.healthWorkerUsername}
            </div>
          ) : (
            ""
          )}

          {caseDetails.healthWorkerUsername ? (
            <div className="pb-2">
              <strong>
                <Trans>Health Worker Username</Trans> :
              </strong>{" "}
              {caseDetails.healthWorkerUsername}
            </div>
          ) : (
            ""
          )}
          {responderModule && (
            <div className="pb-2">
              <Row>
                <Col sm="3">
                  <strong>
                    <Trans>Responder</Trans> :
                  </strong>{" "}
                </Col>
                <Col sm="6">
                  <Select
                    name="responder"
                    placeholder={t("Please select responder")}
                    value={selectedResponder}
                    options={responderList}
                    onChange={(e) => {
                      setselectedResponder(e);
                    }}
                  />
                </Col>
                <Col sm="3">
                  <Button
                    variant="primary"
                    disabled={!selectedResponder}
                    onClick={submitResponder}
                  >
                    {t("Submit")}
                  </Button>
                </Col>
              </Row>
            </div>
          )}
          {caseDetails.caseStatus.caseStatusResponse && (
            <div className="pb-2">
              <strong>
                <Trans>Reason</Trans> :
              </strong>{" "}
              {caseDetails.caseStatus.caseStatusResponse.comments}
            </div>
          )}
          {caseDetails.postValidateStatus && (
            <div className="pb-2">
              <strong>
                <Trans>Status</Trans> :
              </strong>{" "}
              {caseDetails.postValidateStatus}
            </div>
          )}
          {caseDetails.caseStatus.currentCaseLoc && (
            <div className="pb-2">
              <strong>
                <Trans>Escalated to</Trans> :
              </strong>{" "}
              {caseDetails.caseStatus.currentCaseLoc}
            </div>
          )}
          <div className="d-flex flex-column py-4 issuebtnrow">
            {caseDetails.questionResponse.length > 0 &&
              caseDetails.questionResponse[0].responseExtension && (
                <ButtonGroup>
                  <Button
                    disabled={imagesURLS.length == 0}
                    className="mx-1"
                    onClick={() => handleAttachmentModal(imagesURLS, "image")}
                  >
                    <span className="fa fa-image"></span>
                  </Button>
                  <Button
                    disabled={videoURLS.length == 0}
                    className="mx-1"
                    onClick={() => handleAttachmentModal(videoURLS, "video")}
                  >
                    <span className="fa fa-play-circle"></span>
                  </Button>
                  <Button
                    disabled={audioURLS.length == 0}
                    className="mx-1"
                    onClick={() => handleAttachmentModal(audioURLS, "audio")}
                  >
                    <span className="fa fa-headphones"></span>
                  </Button>
                  {/* <Button disabled={true} className="ml-1">
                    <span className="fa fa-barcode"></span>
                  </Button> */}
                </ButtonGroup>
              )}
          </div>
          {caseDetails.questionResponse &&
            caseDetails.questionResponse.length > 0 && (
              <div className="question border mt-4 p-3">
                <Form>
                  {caseDetails.questionResponse.map((q, i) => {
                    let oretElems = computeFormElems(q, i);
                    return oretElems ? oretElems : null;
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
          <Trans>
            {caseStatusId !== "12"
              ? CASESTATUSCODES[caseStatusId]
              : "At what level do you want to escalate this case to? *"}
          </Trans>
          <Button
            variant="primary"
            className="userDetailBtn"
            onClick={() => handleCaseModal()}
          >
            <i className=" fa fa-window-close color-white "></i>
          </Button>
        </ModalHeader>
        <ModalBody>
          <Form>
            {bIsSupport &&
              categories.length > 0 &&
              (caseStatusId === "4" || caseStatusId === "3") && (
                <div className="mb-2">
                  <Form.Group>
                    <Form.Label>
                      <Trans>Categories</Trans>
                    </Form.Label>
                    {categories.map((e, index) => {
                      return (
                        <Form.Check
                          type="checkbox"
                          id={`checkbox~category~${index}`}
                          bsCustomPrefix
                        >
                          <Form.Check.Input
                            type="checkbox"
                            disabled={caseStatusId === "3"}
                            checked={
                              categoryAdded[e.categoryId] &&
                              categoryAdded[e.categoryId].checked
                            }
                            onChange={({ target }) => {
                              let oAdded = Object.assign({}, categoryAdded);
                              oAdded[e.categoryId] = {
                                name: e.categoryName,
                                checked: target.checked,
                              };
                              setcategoryAdded(oAdded);
                            }}
                          />
                          <Form.Check.Label>
                            {t(e.categoryName)}
                          </Form.Check.Label>
                        </Form.Check>
                      );
                    })}
                  </Form.Group>
                </div>
              )}
            {caseStatusId === "12" ? (
              <>
                <Form.Group className="escalted-to">
                  {escalationRoles.map((escalationRole) => {
                    return (
                      <Form.Check
                        type="radio"
                        id={`radio~escalated~${escalationRole.roleId}`}
                        custom
                      >
                        <Form.Check.Input
                          type="radio"
                          name="checkbased"
                          checked={escalatedTo == escalationRole.roleId}
                          onChange={(e) =>
                            setEscalatedTo(escalationRole.roleId)
                          }
                        />
                        <Form.Check.Label>
                          {t(escalationRole.roleName)}
                        </Form.Check.Label>
                      </Form.Check>
                    );
                  })}
                </Form.Group>
                <Form.Group controlId="reason">
                  <Form.Label>
                    <Trans>
                      Kindly enter yout remarks for escalating this case?{" "}
                    </Trans>
                  </Form.Label>
                  <TextArea
                    className="form-control"
                    rows="3"
                    placeholder="Please enter your remarks here..."
                    onChange={handleCaseReason}
                  />
                </Form.Group>
              </>
            ) : (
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
            )}
          </Form>
        </ModalBody>
        <ModalFooter>
          {/* This requirement is only for philippiens community */}
          {statusMessage && UUID === "4ca44a5cf737f3ae3b1a382b4cbc38cb" ? (
            <>
              <Button
                variant="primary"
                onClick={() => submitCaseStatus("Very Urgent")}
                disabled={caseUpdateReason === "" && true}
              >
                <Trans>Very Urgent</Trans>
              </Button>
              <Button
                variant="primary"
                onClick={() => submitCaseStatus("Urgent")}
                disabled={caseUpdateReason === "" && true}
              >
                <Trans>Urgent</Trans>
              </Button>
              <Button
                variant="primary"
                onClick={() => submitCaseStatus("Not Urgent")}
                disabled={caseUpdateReason === "" && true}
              >
                <Trans>Not Urgent</Trans>
              </Button>
            </>
          ) : (
            <>
              {caseStatusId === "12" ? (
                <Button
                  variant="primary"
                  onClick={() => submitCaseStatus("Escalated")}
                  disabled={
                    caseUpdateReason === "" || !escalatedTo ? true : false
                  }
                  className="escalated-button"
                >
                  <Trans>Submit Your Response</Trans>
                </Button>
              ) : (
                <>
                  <Button
                    variant="primary"
                    onClick={() => submitCaseStatus("Validated")}
                    disabled={caseUpdateReason === "" && true}
                  >
                    <Trans>Ok</Trans>
                  </Button>
                  <Button variant="danger" onClick={handleCaseModal}>
                    <Trans>Cancel</Trans>
                  </Button>
                </>
              )}
            </>
          )}
        </ModalFooter>
      </Modal>
      <Modal
        className="attachmentmodal"
        isOpen={attachmentModal}
        toggle={() => handleAttachmentModal()}
      >
        <ModalHeader toggle={() => handleAttachmentModal()}>
          <Trans>Attachment</Trans>
        </ModalHeader>
        <ModalBody>
          <Row>
            <Col sm={12}>
              <Slider {...settings}>{renderAttachment()}</Slider>
            </Col>
          </Row>
          {/**{/* <img src={attachment} alt="camera" height="300" /> */}
          {/* {mediaType === "Camera Image" && (
            <img src={this.state.mediaURL} alt="camera" height="300" />
          )}
          {mediaType === "Gallary Image" && (
            <img src={this.state.mediaURL} alt="gallary" height="300" />
          )}
          {mediaType === "Video" && (
            <video width="320" height="240" controls autoPlay>
              <source src={this.state.mediaURL} type="video/mp4" />
              <source src={this.state.mediaURL} type="video/webm" />
              <source src={this.state.mediaURL} type="video/ogg" />
              <source src={this.state.mediaURL} type="video/flv" />
              Your browser does not support the video tag.
            </video>
          )}
          {mediaType === "Audio" && (
            <audio controls autoPlay>
              <source src={this.state.mediaURL} type="audio/mpeg" />
              <source src={this.state.mediaURL} type="audio/amr" />
              <source src={this.state.mediaURL} type="audio/ogg" />
              <source src={this.state.mediaURL} type="audio/wav" />
              Your browser does not support the audio element.
            </audio>
          )}
          {mediaType === "Barcode" && (
            <Barcode value={this.state.mediaURL} />
          )} */}
        </ModalBody>
      </Modal>
      {supportModal && (
        <Modal isOpen={supportModal} toggle={showSupportModal}>
          <ModalHeader toggle={showSupportModal}>
            {t("Add Support")}
          </ModalHeader>
          <ModalBody>
            <Card className="border-0">
              <Card.Body>
                {supports.map((e, index) => {
                  return (
                    <div key={e.value} className="mb-2">
                      <Form.Check
                        type="checkbox"
                        id={`checkbox~support~${index}`}
                        custom
                      >
                        <Form.Check.Input
                          type="checkbox"
                          checked={
                            addedSupport[e.supportId] &&
                            addedSupport[e.supportId].checked
                          }
                          onChange={({ target }) => {
                            let oAdded = Object.assign({}, addedSupport),
                              bflag = false;
                            oAdded[e.supportId] = {
                              name: e.supportName,
                              checked: target.checked,
                            };
                            for (let i in oAdded) {
                              if (oAdded[i].checked) {
                                bflag = true;
                              }
                            }
                            setenableaddSupport(bflag);
                            setaddedSupport(oAdded);
                          }}
                        />
                        <Form.Check.Label>{t(e.supportName)}</Form.Check.Label>
                      </Form.Check>
                    </div>
                  );
                })}
              </Card.Body>
            </Card>
          </ModalBody>
          <ModalFooter>
            <Button
              variant="primary"
              onClick={() => addSupportForcase()}
              disabled={!enableaddSupport}
            >
              {t("Add Support")}
            </Button>
            <Button variant="danger" onClick={showSupportModal}>
              {t("Cancel")}
            </Button>
          </ModalFooter>
        </Modal>
      )}
      {db && caseDetails && communityData ? (
        <Disscussionboard
          data={caseDetails}
          senderId={communityData.userId}
          userName={
            communityData.userName
              ? communityData.userName
              : communityData.email
          }
          usertype={communityData.roleName}
        />
      ) : (
        <Missingdetails />
      )}
    </>
  );
};

const mapStateToProps = ({ communityData, selectedLang }) => {
  return {
    communityData: communityData,
    languageId: selectedLang ? selectedLang.languageId : 1,
    // bIsSupport:communityData.communityId === 'cdffd21706695921b986e1277255e599'//hard coded UUID since Setup is not ready
  };
};
export default connect(mapStateToProps, { reloadPage })(Casedetails);
