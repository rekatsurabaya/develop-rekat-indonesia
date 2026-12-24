import React, { useState, useEffect } from "react";
import { Accordion, Card, Badge } from "react-bootstrap";
import { Trans } from "react-i18next";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import Casedetails from "./Casedetails";
import { showAlert } from "../../components/core/errorhandling";
import { convertToLocale } from "../../helper";
const BadgeVariant = {
  Open: "dark",
  Declined: "danger",
  Resolved: "success",
  Validated: "info",
  Confirmed: "secondary",
  NotConfirmed: "warning",
  "Unable to resolve": "light",
};
const CaseOrder = {
  0: "Open",
  1: "Validated",
  2: "Declined",
  3: "Resolved",
  4: "Confirmed",
  5: "NotConfirmed",
  6: "Unable to resolve",
};
const Inboxtab = ({ data, UUID, notificationState }) => {
  const [activeCase, setActiveCase] = useState(null);
  const [loading, setLoading] = useState(true);
  const [categories, setcategories] = useState([]);
  const [supports, setsupports] = useState([]);
  const [responderModuleFlag, setresponderModuleFlag] = useState(false);
  const [responderList, setresponderList] = useState([]);
  useEffect(() => {
    setActiveCase(null);

    let oRequest = {
        communityId: UUID,
      },
      oGetUserListRequest = {
        communityId: UUID,
        roleType: ["Responder"],
      },
      oSupportList = API.post(URL.getCommunitySupportList, oRequest),
      oCatList = API.post(URL.getCommunityCategoryList, oRequest),
      oResponderModule = API.post(URL.getResponderNotificationFlag, oRequest),
      oUsersList = API.post(URL.getApplicantByCommunityId, oGetUserListRequest);
    Promise.all([oCatList, oSupportList, oResponderModule, oUsersList])
      .then(([ocatList, oSupList, oResp, oRespoUsers]) => {
        let aCatList = ocatList.data.data ? ocatList.data.data : [],
          asupList = oSupList.data.data ? oSupList.data.data : [],
          aUserList = Array.isArray(oRespoUsers.data.data)
            ? oRespoUsers.data.data
            : [];
        console.log(aCatList, asupList);
        setcategories(aCatList);
        setsupports(asupList);
        setresponderModuleFlag(!!oResp.data.data);
        setresponderList(
          aUserList.map(({ userName, id }) => {
            return { label: userName, value: id };
          })
        );
        setLoading(false);
      })
      .catch((e) => {
        setLoading(false);
        showAlert();
      });
    console.log(false);
  }, [data]);

  useEffect(() => {
    if (notificationState && notificationState.caseId) {
      setLoading(true);
      setActiveCase(null);
    }
  }, [notificationState]);

  useEffect(() => {
    if (activeCase) {
      setLoading(false);
    }
  }, [activeCase]);

  const computeAccordion = () => {
    let o,
      nIndex = 0,
      aCards = [];
    for (o in CaseOrder) {
      let i = CaseOrder[o];
      if (!data[i]) {
        // ordering of inbox
        continue;
      }
      let nCount = data[i].length,
        sKey = `${nIndex}`,
        oCard = (
          <Card className="border-bottom" key={`card~${nIndex}`}>
            <Accordion.Toggle
              as={Card.Header}
              eventKey={sKey}
              className="d-flex justify-content-between"
            >
              <Trans>{i}</Trans>{" "}
              <Badge className="align-self-center" variant={BadgeVariant[i]}>
                {nCount}
              </Badge>
            </Accordion.Toggle>
            <Accordion.Collapse eventKey={sKey}>
              <Card.Body className="p-0" style={accordionStyle}>
                {data[i].map((oCases) => {
                  if (
                    notificationState &&
                    notificationState.caseId === oCases.caseId &&
                    !activeCase
                  ) {
                    setActiveCase(oCases);
                  }
                  return (
                    <div
                      key={oCases.caseId}
                      className={`p-2 border-bottom case_item ${
                        activeCase && activeCase.caseId === oCases.caseId
                          ? "active"
                          : ""
                      }`}
                      onClick={() => setActiveCase(oCases)}
                    >
                      <div className="d-flex w-100 justify-content-between pb-1">
                        <h6 className="mb-0 text-white">
                          {oCases.userName ? oCases.userName : "Anonymous"}
                        </h6>
                        <small>
                          <span className="badge badge-light">
                            {oCases.channel ? oCases.channel : "App"}
                          </span>
                        </small>
                        <small className="align-self-center">
                          #{oCases.caseId}
                        </small>
                      </div>
                      <div className="pb-1">
                        <small>
                          {oCases.city ? `${oCases.city},` : ""}{" "}
                          {oCases.country ? oCases.country : ""}{" "}
                        </small>
                      </div>
                      <small>
                        {convertToLocale(oCases.createdDate).format(
                          "MMM Do YYYY, h:mm a"
                        )}
                      </small>
                      <small className="float-right">
                        {oCases.y != 0 ? (
                          <Badge
                            className="align-self-center mr-2 msgcount"
                            variant={BadgeVariant[i]}
                          >
                            {oCases.y}
                          </Badge>
                        ) : (
                          ""
                        )}
                        <i
                          className={`fa ${
                            oCases.caseReadByAdmin
                              ? "fa-envelope-open"
                              : "fa-envelope"
                          }`}
                        ></i>
                      </small>
                    </div>
                  );
                })}
              </Card.Body>
            </Accordion.Collapse>
          </Card>
        );
      nIndex++;
      aCards.push(oCard);
    }
    return aCards;
  };

  return (
    <>
      <Loader isLoading={loading} />
      <div className="row bg-white">
        <div className="col-3 py-3">
          <Accordion defaultActiveKey="0">{computeAccordion()}</Accordion>
        </div>
        <div className="col-9 border-left py-3 position-relative">
          {activeCase ? (
            <Casedetails
              data={activeCase}
              categories={categories}
              supports={supports}
              bIsSupport={categories.length > 0 || supports.length > 0}
              responderModule={responderModuleFlag}
              responderList={responderList}
            />
          ) : (
            <div className="text-center alert alert-warning" role="alert">
              <Trans>Please select case!</Trans>
            </div>
          )}
        </div>
      </div>
    </>
  );
};

const accordionStyle = { maxHeight: "300px", overflow: "auto" };
export default Inboxtab;
