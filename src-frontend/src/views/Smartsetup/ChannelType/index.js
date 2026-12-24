import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Form, Row, Col, Card, Button } from 'react-bootstrap';
import { connect } from 'react-redux';
import Loader from "../../../components/loaders/loader";
import ChannelConfiguration from "./ChannelConfiguration";

const ChannelType = ({ UUID, mobileSection }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [isCustomConfiguration, setCustomConfiguration] = useState(false);
    const [isProductConfiguration, setProductConfiguration] = useState(true);

    useEffect(() => {
        setTimeout(
            () => setLoading(false),
            1000
        );
    }, [UUID])

    const setCustomConfigurationFlag = (e) => {
        setProductConfiguration(!e.target.checked)
        setCustomConfiguration(e.target.checked)
    }

    const setProductConfigurationFlag = (e) => {
        setCustomConfiguration(!e.target.checked)
        setProductConfiguration(e.target.checked)
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Card className='smartchanneltab'>
                <Card.Body>
                    <Row>
                        <Col>
                            <Form.Check
                                type="checkbox"
                                id={`checkbox~productConfiguration`}
                                custom
                            >
                                <Form.Check.Input type="checkbox" checked={isProductConfiguration} onChange={e => setProductConfigurationFlag(e)} />
                                <Form.Check.Label>{t('Product Configuration')}</Form.Check.Label>
                            </Form.Check>
                        </Col>
                        <Col>
                            <Form.Check
                                type="checkbox"
                                id={`checkbox~customConfiguration`}
                                custom
                            >
                                <Form.Check.Input type="checkbox" checked={isCustomConfiguration} onChange={e => setCustomConfigurationFlag(e)} />
                                <Form.Check.Label>{t('Custom Configuration')}</Form.Check.Label>
                            </Form.Check>
                        </Col>
                    </Row>
                </Card.Body>
            </Card>
            {
                isProductConfiguration &&
                <ChannelConfiguration
                    UUID={UUID}
                    productConfiguration={isProductConfiguration}
                />
            }
            {
                isCustomConfiguration &&
                <ChannelConfiguration
                    UUID={UUID}
                    customConfiguration={isCustomConfiguration}
                />
            }
        </>
    )
}

const mapStateToProps = ({ communityData }) => {
    return { UUID: communityData.communityId, mobileSection: communityData.componentList.mobileSections };
};
export default connect(mapStateToProps, null)(ChannelType);
