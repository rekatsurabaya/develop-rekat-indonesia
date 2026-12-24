import React from "react";
import { ButtonToolbar, Button, Form, ButtonGroup } from "react-bootstrap";
import { Trans } from "react-i18next";
import { hideUnableToResolve } from "../../services/CommunitySpecific";
import { streetViewUrl } from "../../config/runtime";

const Buttonstool = ({
  data,
  updateCaseStatus,
  downloadCase,
  bIsSupport,
  showSupportModal,
  UUID,
  enableEscalation,
  levelBased,
}) => {
  const casesStatus = data.caseStatus.status.toLowerCase(),
    userDetails =
      data.userDetails &&
      data.userDetails.location &&
      data.userDetails.location.coordinates
        ? data.userDetails.location.coordinates
        : [];

  const handleBtnClick = (p_val, statusMessage = false) => {
    if (p_val === "11") {
      const getHistory =
        data.caseHistory && data.caseHistory.length > 0
          ? data.caseHistory
          : [{ id: "11" }];
      const LastStatus = getHistory[getHistory.length - 1].id;
      updateCaseStatus(LastStatus);
    } else {
      updateCaseStatus(p_val, statusMessage);
    }
  };

  return (
    <>
      {casesStatus === "open" && (
        <ButtonToolbar>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("4", true)}
          >
            <i className="fa fa-check"></i> <Trans>VALIDATE</Trans>
          </Button>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("2")}
          >
            <i className="fa fa-times"></i> <Trans>DECLINE</Trans>
          </Button>
          {UUID == "6989530f19172245d9812c4a95338809" ? (
            <Button
              variant="outline-dark"
              className="flex-grow-1 mx-1 mb-1"
              onClick={() => handleBtnClick("8")}
            >
              <i className="fa fa-disease"></i> <Trans>Suspected TB case</Trans>
            </Button>
          ) : (
            ""
          )}
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("10")}
          >
            <i className="fa fa-trash-alt"></i> <Trans>DEACTIVATE</Trans>
          </Button>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mb-1"
            onClick={downloadCase}
          >
            <i className="fa fa-download"></i> <Trans>DOWNLOAD</Trans>
          </Button>
          {data.userDetails && data.userDetails.address ? (
            <a
              href={`${streetViewUrl(userDetails[0], userDetails[1])}`}
              target="_blank"
              rel="noopener noreferrer"
              className="flex-grow-1 mx-1"
            >
              <Button variant="outline-dark" className="w-100 mb-1">
                <i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
              </Button>
            </a>
          ) : data.locationDetails && data.locationDetails.formattedAddress ? (
            <a
              href={`${streetViewUrl(userDetails[0], userDetails[1])}`}
              target="_blank"
              rel="noopener noreferrer"
              className="flex-grow-1 mx-1"
            >
              <Button variant="outline-dark" className="w-100 mb-1">
                <i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
              </Button>
            </a>
          ) : (
            <a
              href=""
              target="_blank"
              rel="noopener noreferrer"
              className="flex-grow-1 mx-1"
            >
              <Button variant="outline-dark" disabled className="w-100 mb-1">
                <i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
              </Button>
            </a>
          )}
        </ButtonToolbar>
      )}

      {casesStatus === "validated" && (
        <ButtonToolbar>
          {bIsSupport && (
            <Button
              variant="outline-dark"
              className="flex-grow-1 mx-1 mb-1"
              onClick={() => showSupportModal()}
            >
              <i className="fa fa-hands-helping"></i> <Trans>SUPPORT</Trans>
            </Button>
          )}
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("3")}
          >
            <i className="fa fa-check"></i> <Trans>RESOLVE</Trans>
          </Button>
          {enableEscalation && (
            <Button
              variant="outline-dark"
              className="escalated-button flex-grow-1 mx-1 mb-1"
              onClick={() => handleBtnClick("12", true)}
            >
              <i className="fa fa-exclamation-triangle"></i>
              <Trans>Escalated</Trans>
            </Button>
          )}
          {/* <Button variant="outline-dark" className="flex-grow-1 mx-1 mb-1" onClick={() => handleBtnClick("2")} ><i className="fa fa-times"></i> <Trans>DECLINED</Trans></Button> */}
          {UUID == "6989530f19172245d9812c4a95338809" ? (
            <Button
              variant="outline-dark"
              className="flex-grow-1 mx-1 mb-1"
              onClick={() => handleBtnClick("8")}
            >
              <i className="fa fa-disease"></i> <Trans>Suspected TB case</Trans>
            </Button>
          ) : (
            ""
          )}
          <Button
            variant="outline-dark"
            className={
              hideUnableToResolve.includes(UUID)
                ? "flex-grow-1 mx-1 mb-1 hide"
                : "flex-grow-1 mx-1 mb-1"
            }
            onClick={() => handleBtnClick("5")}
          >
            <i className="fa fa-ban"></i> <Trans>UNABLE TO RESOLVE</Trans>
          </Button>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("10")}
          >
            <i className="fa fa-trash-alt"></i> <Trans>DEACTIVATE</Trans>
          </Button>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={downloadCase}
          >
            <i className="fa fa-download"></i> <Trans>DOWNLOAD</Trans>
          </Button>
          <a
            href={`${streetViewUrl(userDetails[0], userDetails[1])}`}
            target="_blank"
            rel="noopener noreferrer"
            className="flex-grow-1 mx-1"
          >
            <Button variant="outline-dark" className="w-100 mb-1">
              <i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
            </Button>
          </a>
        </ButtonToolbar>
      )}

      {casesStatus === "resolved" && (
        <ButtonToolbar>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("10")}
          >
            <i className="fa fa-trash-alt"></i> <Trans>DEACTIVATE</Trans>
          </Button>
          {UUID == "6989530f19172245d9812c4a95338809" ? (
            <Button
              variant="outline-dark"
              className="flex-grow-1 mx-1 mb-1"
              onClick={() => handleBtnClick("8")}
            >
              <i className="fa fa-disease"></i> <Trans>Suspected TB case</Trans>
            </Button>
          ) : (
            ""
          )}
          <Button
            variant="outline-dark"
            className="flex-grow-1 mb-1"
            onClick={downloadCase}
          >
            <i className="fa fa-download"></i> <Trans>DOWNLOAD</Trans>
          </Button>
          <a
            href={`${streetViewUrl(userDetails[0], userDetails[1])}`}
            target="_blank"
            rel="noopener noreferrer"
            className="flex-grow-1 mx-1"
          >
            <Button variant="outline-dark" className="w-100 mb-1">
              <i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
            </Button>
          </a>
        </ButtonToolbar>
      )}

      {casesStatus === "declined" && (
        <ButtonToolbar>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("4")}
          >
            <i className="fa fa-check"></i> <Trans>MOVE TO VALID </Trans>
          </Button>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("10")}
          >
            <i className="fa fa-trash-alt"></i> <Trans>DEACTIVATE</Trans>
          </Button>
          {UUID == "6989530f19172245d9812c4a95338809" ? (
            <Button
              variant="outline-dark"
              className="flex-grow-1 mx-1 mb-1"
              onClick={() => handleBtnClick("8")}
            >
              <i className="fa fa-disease"></i> <Trans>Suspected TB case</Trans>
            </Button>
          ) : (
            ""
          )}
          <Button
            variant="outline-dark"
            className="flex-grow-1 mb-1"
            onClick={downloadCase}
          >
            <i className="fa fa-download"></i> <Trans>DOWNLOAD</Trans>
          </Button>
          <a
            href={`${streetViewUrl(userDetails[0], userDetails[1])}`}
            target="_blank"
            rel="noopener noreferrer"
            className="flex-grow-1 mx-1"
          >
            <Button variant="outline-dark" className="w-100 mb-1">
              <i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
            </Button>
          </a>
        </ButtonToolbar>
      )}

      {casesStatus === "unable to resolve" && (
        <ButtonToolbar>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("10")}
          >
            <i className="fa fa-trash-alt"></i> <Trans>DEACTIVATE</Trans>
          </Button>
          {UUID == "6989530f19172245d9812c4a95338809" ? (
            <Button
              variant="outline-dark"
              className="flex-grow-1 mx-1 mb-1"
              onClick={() => handleBtnClick("8")}
            >
              <i className="fa fa-disease"></i> <Trans>Suspected TB case</Trans>
            </Button>
          ) : (
            ""
          )}
          <Button
            variant="outline-dark"
            className="flex-grow-1 mb-1"
            onClick={downloadCase}
          >
            <i className="fa fa-download"></i> <Trans>DOWNLOAD</Trans>
          </Button>
          <a
            href={`${streetViewUrl(userDetails[0], userDetails[1])}`}
            target="_blank"
            rel="noopener noreferrer"
            className="flex-grow-1 mx-1"
          >
            <Button variant="outline-dark" className="w-100 mb-1">
              <i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
            </Button>
          </a>
        </ButtonToolbar>
      )}

      {UUID == "6989530f19172245d9812c4a95338809" &&
        casesStatus === "suspected tb case" && (
          <ButtonToolbar>
            <Button
              variant="outline-dark"
              className="flex-grow-1 mx-1 mb-1"
              onClick={() => handleBtnClick("10")}
            >
              <i className="fa fa-trash-alt"></i> <Trans>DEACTIVATE</Trans>
            </Button>
            <Button
              variant="outline-dark"
              className="flex-grow-1 mb-1"
              onClick={downloadCase}
            >
              <i className="fa fa-download"></i> <Trans>DOWNLOAD</Trans>
            </Button>
            <a
              href={`${streetViewUrl(userDetails[0], userDetails[1])}`}
              target="_blank"
              rel="noopener noreferrer"
              className="flex-grow-1 mx-1"
            >
              <Button variant="outline-dark" className="w-100 mb-1">
                <i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
              </Button>
            </a>
          </ButtonToolbar>
        )}

      {casesStatus === "deactivate" && (
        <ButtonToolbar>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("11")}
          >
            <i className="fa fa-undo"></i>{" "}
            <Trans>RESTORE TO PREVIOUS STATE</Trans>
          </Button>
        </ButtonToolbar>
      )}
      {levelBased && casesStatus === "escalated" && (
        <ButtonToolbar>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("3")}
          >
            <i className="fa fa-check"></i> <Trans>RESOLVE</Trans>
          </Button>
          <Button
            variant="outline-dark"
            className="flex-grow-1 mx-1 mb-1"
            onClick={() => handleBtnClick("2")}
          >
            <i className="fa fa-times"></i> <Trans>DECLINE</Trans>
          </Button>
          {UUID === "fee5c0c217af285485abb2e583cb806c" && (
            <Button
              variant="outline-dark"
              className="escalated-button flex-grow-1 mx-1 mb-1"
              onClick={() => handleBtnClick("12", true)}
            >
              <i className="fa fa-exclamation-triangle"></i>
              <Trans>Escalated</Trans>
            </Button>
          )}
        </ButtonToolbar>
      )}
    </>
  );
};

export default Buttonstool;
