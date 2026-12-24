import React from 'react';
import { ButtonToolbar, Button, Form, ButtonGroup} from 'react-bootstrap';
import {Trans} from 'react-i18next';
import { streetViewUrl } from "../../config/runtime";

const Buttonstool = ({data,updateCaseStatus}) => {
    const casesStatus = data.caseStatus.status.toLowerCase(),
        userDetails = data.userDetails.location.coordinates;

    const handleBtnClick = (p_val) =>{
        updateCaseStatus(p_val)
    }

    return (
        <>
            {
                casesStatus === 'open' &&
                <ButtonToolbar>
                    <Button variant="outline-dark" className="flex-grow-1 mx-1 mb-1" onClick={() => 
                        handleBtnClick("3")} ><i className="fa fa-check"></i> <Trans>RESOLVE</Trans></Button>
                    <Button variant="outline-dark" className="flex-grow-1 mx-1 mb-1" onClick={() => handleBtnClick("2")} ><i className="fa fa-times"></i> <Trans>DECLINE</Trans></Button>
                    <Button variant="outline-dark" className="flex-grow-1 mb-1" disabled><i className="fa fa-download"></i> <Trans>DOWNLOAD</Trans></Button>
                    <a href={`${streetViewUrl(userDetails[0], userDetails[1])}`} target="_blank" rel="noopener noreferrer" className="flex-grow-1 mx-1">
                        <Button variant="outline-dark" className="w-100 mb-1"><i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
                        </Button>
                    </a>
                </ButtonToolbar>
            }
            {
                casesStatus === 'valid' &&
                <ButtonToolbar>
                    <Button variant="outline-dark" className="flex-grow-1 mx-1 mb-1" onClick={() => handleBtnClick("RESOLVE")} ><i className="fa fa-check"></i> <Trans>RESOLVE</Trans></Button>
                    <Button variant="outline-dark" className="flex-grow-1 mx-1 mb-1" onClick={() => handleBtnClick("UNABLE_TO_RESOLVE")} ><i className="fa fa-times"></i> <Trans>UNABLE TO RESOLVE</Trans></Button>
                    <Button variant="outline-dark" className="w-100 mb-1"><i className="fa fa-download" disabled></i> <Trans>DOWNLOAD</Trans></Button>
                    <a href={`${streetViewUrl(userDetails[0], userDetails[1])}`} target="_blank" rel="noopener noreferrer" className="flex-grow-1 mx-1">
                        <Button variant="outline-dark" className="w-100 mb-1"><i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
                        </Button>
                    </a>
                </ButtonToolbar>
            }

            {
                casesStatus === 'resolved' &&
                <ButtonToolbar>
                    <Button variant="outline-dark" className="flex-grow-1 mb-1" disabled><i className="fa fa-download"></i> <Trans>DOWNLOAD</Trans></Button>
                    <a href={`${streetViewUrl(userDetails[0], userDetails[1])}`} target="_blank" rel="noopener noreferrer" className="flex-grow-1 mx-1">
                        <Button variant="outline-dark" className="w-100 mb-1"><i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
                        </Button>
                    </a>
                </ButtonToolbar>
            }
            {
                casesStatus === 'declined' &&
                <ButtonToolbar>
                    <Button variant="outline-dark" className="flex-grow-1 mb-1" disabled><i className="fa fa-download"></i> <Trans>DOWNLOAD</Trans></Button>
                    <a href={`${streetViewUrl(userDetails[0], userDetails[1])}`} target="_blank" rel="noopener noreferrer" className="flex-grow-1 mx-1">
                        <Button variant="outline-dark" className="w-100 mb-1"><i className="fa fa-location-arrow"></i> <Trans>LOCATION</Trans>
                        </Button>
                    </a>
                </ButtonToolbar>
            }
        </>
    )
}

export default Buttonstool;

