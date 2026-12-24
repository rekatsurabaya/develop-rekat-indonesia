import React from 'react';
import { Form, Button, Row, Col } from "react-bootstrap";
import Select from "react-select";
import { useTranslation } from "react-i18next";
import InputComponent from '../../../../components/Custom/InputComponent';

const LegendCom = ({ langId, onAddLegend, selectedLegends, removeFormFields, handleChange }) => {
    const [t] = useTranslation();
    return (
        <>
            {
                selectedLegends.map(({ range, message, language }, index) => {
                    if (language === langId) {
                        return (
                            <React.Fragment key={`${langId}~${index}`}>
                                <Row>
                                    <Col sm="3">
                                        <Form.Group >
                                            <Form.Label>
                                                {t('Range')}
                                            </Form.Label>
                                            <InputComponent
                                                required
                                                placeholder="Please Enter Range"
                                                name="range"
                                                onChange={e => handleChange(index, e, language)}
                                                value={range}
                                            />
                                        </Form.Group>
                                    </Col>
                                    <Col sm="7">
                                        <Form.Group >
                                            <Form.Label>
                                                {t('Message')}
                                            </Form.Label>
                                            <InputComponent
                                                required
                                                placeholder="Please Enter Message"
                                                name="message"
                                                onChange={e => handleChange(index, e, language)}
                                                value={message}
                                            />
                                        </Form.Group>
                                    </Col>
                                    <Col sm="2">
                                        <div className="my-4 text-right">
                                            <Button variant="danger" title={t('Remove Range')}
                                                onClick={e => removeFormFields(index)}>
                                                <i className="fa fa-trash"></i>
                                            </Button>
                                        </div>
                                    </Col>
                                </Row>
                            </React.Fragment>
                        )
                    }
                })
            }
            <div className="my-2 text-right">
                <Button variant="primary" title={t('Add More')} onClick={e => onAddLegend({ langId })}><i className="fa fa-plus"></i></Button>
            </div>
        </>
    )
}

export default LegendCom
