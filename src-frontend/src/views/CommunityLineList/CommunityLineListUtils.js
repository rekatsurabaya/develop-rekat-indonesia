import React from "react"
import { navTabsConfig } from "./config"
import Nav from "react-bootstrap/Nav";
import Tab from "react-bootstrap/Tab";
import OverlayTrigger from "react-bootstrap/OverlayTrigger";
import Tooltip from "react-bootstrap/Tooltip";
import { useTranslation } from "react-i18next";
import ReportLineList from "../ReportLineList";
import FacilityLineList from "../FacilityLineList";
import DistrictFacilityLineList from "../DistrictFacilityLineList";
import {
    Card,
    CardBody,
    Modal,
    ModalHeader,
    ModalBody,
    ModalFooter,
    Container,
    ButtonGroup,
} from "reactstrap";
import { Row, Col, Button, Image, Badge } from "react-bootstrap";
import ToolkitProvider, {
    CSVExport,
    Search,
} from "react-bootstrap-table2-toolkit";
import BootstrapTable, { defaultSorted } from "react-bootstrap-table-next";
import { Trans } from "react-i18next";
import CommunityLineListTable from "./CommunityLineListTable";
const { SearchBar } = Search;

const RenderNavTabs = () => {

    const [t] = useTranslation();
    const renderTooltip = (str) => (
      <Tooltip id="button-tooltip">{t(str)}</Tooltip>
    );

    return (
        navTabsConfig.map(nav => {
            return (<Nav.Item>
                <Nav.Link eventKey={nav.eventKey}>
                    <i class="fas fa-file"></i>{t(nav.tabName)}
                    <div className="tooltipdivmain">
                        <OverlayTrigger
                            placement="bottom"
                            delay={{ show: 250, hide: 400 }}
                            overlay={renderTooltip(nav.toolTip)}
                        >
                            <i className="fas fa-info-circle"></i>
                        </OverlayTrigger>
                    </div>
                </Nav.Link>
            </Nav.Item>)
        }

        )

    )
}
const RenderNavTabPane = (activeCllTab, advanceFilterData) => {
    return (
        <Tab.Pane eventKey={activeCllTab}>
            {/* {renderingConditionalLL(activeCllTab)} */}
            {
                {
                    'first': <ReportLineList requestPayload={advanceFilterData}/>,
                    'third': <FacilityLineList requestPayload={advanceFilterData}/>,
                    'fourth': <DistrictFacilityLineList requestPayload={advanceFilterData}/>,
                    'second': <CommunityLineListTable  requestPayload={advanceFilterData}/>
                }[activeCllTab]
            }
        </Tab.Pane>
    )
}


export const CommunityLineListUtils = {
    RenderNavTabs: RenderNavTabs,
    RenderNavTabPane: RenderNavTabPane
}