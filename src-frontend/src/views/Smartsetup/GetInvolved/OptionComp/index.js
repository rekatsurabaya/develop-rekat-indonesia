import React from 'react';
import { Form, Button } from "react-bootstrap";
import Select from "react-select";
import { useTranslation } from "react-i18next";
const Optioncomp = ({ questionOptions, options, optionsMarks, selectedQuestions, selectedOptions, onAddQuestion, onChangeQuestion, onChangeOptionset, langId }) => {
    const [t] = useTranslation();
    const getCurrentOptions = (p_val) => {
        if (p_val && options && options[p_val]) {
            return options[p_val];
        }
        return [];
    }
    return (
        <>
            {
                selectedQuestions.map((e, index) => {
                    return (
                        <React.Fragment key={`${langId}~${index}`}>
                            <Form.Group>
                                <Form.Label>
                                    {t('Dependant Question')}
                                </Form.Label>
                                <Select
                                    name={`dependantQuestion~${langId}~${index}`}
                                    placeholder={t("Please Select Dependant Question")}
                                    // isMulti={true}
                                    options={questionOptions}
                                    onChange={(e) => onChangeQuestion(langId, e, index)}
                                    value={e}
                                />
                            </Form.Group>
                            <Form.Group>
                                <Form.Label>
                                    {t('Dependant Options')}
                                </Form.Label>
                                <Select
                                    name={`dependantOption~${langId}~${index}`}
                                    placeholder={t("Please Select Dependant Options")}
                                    isMulti={true}
                                    options={getCurrentOptions(e ? e.value : e)}
                                    onChange={(e) => onChangeOptionset(langId, e, index)}
                                    value={selectedOptions[index] ? selectedOptions[index] : []}
                                />
                            </Form.Group>
                            <div className="my-2 text-right">
                                <Button variant="danger" title={t('Remove Dependant Question')}
                                    onClick={e => onAddQuestion(langId, index)}>
                                    <i className="fa fa-trash"></i>
                                </Button>
                            </div>
                        </React.Fragment>
                    )
                })
            }
            <div className="my-2 text-right">
                <Button variant="primary" title={t('Add Dependant Question')} onClick={e => onAddQuestion(langId)}><i className="fa fa-plus"></i></Button>
            </div>
        </>
    )
}

export default Optioncomp
