import React, { useState } from 'react';
import { Button, Accordion, Card, Row, Col } from "react-bootstrap";
import { useTranslation, Trans } from "react-i18next";
import {
    TabContent,
    TabPane,
    Nav,
    NavItem,
    NavLink,
} from "reactstrap";
import GetInformation from '../GetInformation';
import Admincms from './Admincms';


const CMS = ({ goToNext, nextTab, components }) => {
    const [t] = useTranslation();
    const [activeTab, setActiveTab] = useState(components[0] ? components[0].label : '');
    // const [activeTab,setActiveTab] = useState('registration-page');
    const [toggleNextTab, setToggleNextTab] = useState(true);

    const toggle = (p_tab) => {
        setActiveTab(p_tab);
        if (p_tab === 'Get Information') {
            setToggleNextTab(true);
        }
    }

    const className = (p_tab) => {
        return p_tab === activeTab;
    }

    const getTabContent = (p_name) => {
        switch (p_name) {
            case 'Get Information':
                return (
                    <GetInformation />
                )
            case 'Additional Information':
                return (
                    <Admincms />
                )
            default:
                return null
        }
    }

    const changeTab = (n) => {
        setActiveTab(n);
        setToggleNextTab(false);
        getTabContent(n)
    }

    return (
        <Card>
            <Card.Body>
                <Nav tabs className="sstab  newsmarttab">
                    {
                        components.map(({ name, label, componentId }, index) => {
                            return (
                                <NavItem className={`${className(name) ? 'active' : ''}`} key={componentId}>
                                    <NavLink onClick={() => toggle(name)}
                                    >
                                        <Trans>{label}</Trans>
                                        {index !== 0 && <div className="nav-wedge"></div>}
                                        <div className="nav-arrow"></div>
                                    </NavLink>
                                </NavItem>
                            )
                        })
                    }
                </Nav>
                <TabContent activeTab={activeTab}>
                    {
                        components.map(({ name, label, componentId }, index) => {
                            return (
                                <TabPane tabId={name} key={componentId}>
                                    <Row>
                                        <Col>
                                            {
                                                activeTab === label && getTabContent(label)
                                            }
                                        </Col>
                                    </Row>
                                </TabPane>
                            )
                        })
                    }
                </TabContent>
            </Card.Body>
            <Card.Footer className="text-center">
                {toggleNextTab &&
                    <Button
                        variant="primary"
                        size="sm"
                        onClick={(e) => changeTab('Additional Information')}
                    >
                        {t("Continue")}
                    </Button>
                }

                {!toggleNextTab &&
                    <Button
                        variant="primary"
                        size="sm"
                        onClick={(e) => goToNext(nextTab)}
                    >
                        {t("Continue")}
                    </Button>

                }

            </Card.Footer>
        </Card>
    )
}

export default CMS;
