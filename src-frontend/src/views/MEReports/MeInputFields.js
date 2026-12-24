import React, { useEffect, useState } from "react";
import TextareaAutosize from "react-textarea-autosize";
import { MeReportUtil } from "./MeReportUtils";
import { Col, Row, Form, Button } from "react-bootstrap";
import {
    Card,
    CardBody,
    CardHeader,
    FormGroup,
    Label,
    Input,
} from "reactstrap";

export const MeInputFields = (props) => {
    let {
        fieldDetails,
        setFormValue,
        formValue,
        qauterlyData,
        labelGrid,
        fieldGrid,
        showRowElement,
    } = props;
    const inputField = (fields) => {
        switch (fields.fieldType) {
            case "textarea":
                if (fields?.layout == "vertical") {
                    return (
                        <Col lg={6} className="mt-3">
                            {fields?.label && (
                                <Form.Label htmlFor={fields.id}>{fields.label}</Form.Label>
                            )}
                            <FormGroup>
                                <TextareaAutosize
                                    value={formValue?.[fields.id] || ""}
                                    id={fields.id}
                                    name={fields.id}
                                    placeholder={fields?.placeholder || ""}
                                    onChange={(e) =>
                                        MeReportUtil.onTextFieldChange(
                                            setFormValue,
                                            formValue,
                                            fields.id,
                                            e,
                                            qauterlyData
                                        )
                                    }
                                />
                            </FormGroup>
                        </Col>
                    );
                }
                return (
                    // countrySpecific child class added only to use for styling header country inputs
                    <div className="countrySpecific">
                        <Row className="mt-3">
                            {fields?.label && (
                                <Col lg={labelGrid}>
                                    <div>
                                        <Form.Label htmlFor={fields.id}>{fields.label}</Form.Label>
                                    </div>
                                </Col>
                            )}
                            <Col lg={fieldGrid}>
                                <TextareaAutosize
                                    value={formValue?.[fields.id] || ""}
                                    id={fields.id}
                                    name={fields.id}
                                    placeholder={fields?.placeholder || ""}
                                    minRows={fields?.minRows || 1}
                                    onChange={(e) =>
                                        MeReportUtil.onTextFieldChange(
                                            setFormValue,
                                            formValue,
                                            fields.id,
                                            e,
                                            qauterlyData
                                        )
                                    }
                                />
                            </Col>
                        </Row>
                    </div>
                );
            case "text":
                return (
                    <Row className="mt-3">
                        <Col lg={5}>
                            <div>
                                <Form.Label htmlFor={fields.id}>{fields.label}</Form.Label>
                            </div>
                        </Col>
                        <Col lg={7}>
                            <FormGroup>
                                <Input
                                    value={formValue?.[fields.id] || ""}
                                    id={fields.id}
                                    name={fields.id}
                                    type={fields.fieldType}
                                    placeholder={fields?.placeholder || ""}
                                    onChange={(e) =>
                                        MeReportUtil.onTextFieldChange(
                                            setFormValue,
                                            formValue,
                                            fields.id,
                                            e,
                                            qauterlyData
                                        )
                                    }
                                />
                            </FormGroup>
                        </Col>
                    </Row>
                );

            default:
                return <></>;
        }
    };

    return (
        <>
            {fieldDetails.map((fields) => {
                return inputField(fields);
            })}
        </>
    );
};
