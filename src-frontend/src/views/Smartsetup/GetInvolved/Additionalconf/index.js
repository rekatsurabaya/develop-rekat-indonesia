import React,{useEffect,useState} from 'react';
import {connect} from 'react-redux';
import {CustomInput} from 'reactstrap';
import Select from "react-select";
import { Row, Col,Form ,Button} from "react-bootstrap";
import {useTranslation} from 'react-i18next';
import * as URL from '../../../../services/urls';
import API from '../../../../services';
import Loader from "../../../../components/loaders/loader";
import {showAlert,successAlert} from "../../../../components/core/errorhandling";
import InputComponent from '../../../../components/Custom/InputComponent';

const AdditionaConf = ({UUID,languageId}) => {
    const [t] = useTranslation();
    const [loading,setLoading] = useState(true);
    const [serviceOptions,setserviceOptions] = useState([]);
    const [timeOptions,settimeOptions] = useState([]);
    const [timeString,settimeString] = useState('');
    const [timeActive,settimeActive] = useState(false);
    const [timeUnit,settimeUnit] = useState(null);
    const [services,setservices] = useState([]);

    useEffect(() =>{
        let oRequest = {
            communityId:UUID,
            languageId:languageId
        },
        oServicesRequest = API.post(URL.getServiceByCommunityId,oRequest),
        oTimeCOnfRequest = API.post(URL.getMasterConfiguarationTimeList);
        Promise.all([oServicesRequest,oTimeCOnfRequest]).then(([oService,oTime]) =>{
            let aServices = oService.data.data ? oService.data.data : [],
                aTime = oTime.data.data ? oTime.data.data : [];
            setserviceOptions(aServices.map(e => {
                return{
                    value:e.id,
                    label:e.name
                }
            }));
            settimeOptions(aTime.map(e =>{
                return{
                    value:e.unit,
                    label:e.unit
                }
            }))
            setLoading(false);
        }).catch(e =>{
            showAlert();
            setLoading(false);
        })
    },[UUID]);

    const handleSubmit = () =>{
        setLoading(true);
        let oRequest = {
            communityId : UUID,
            isResponseLock:timeActive,
            // languageId:languageId,
            serviceIds: services.map(({value}) => value),
            timeUnit:timeUnit ? timeUnit.value : '',
            timeValue: timeString * 1
        }
        API.post(URL.setConfiguarationForService,oRequest).then(() =>{
            successAlert(t('Additional Configurations Saved'));
            setLoading(false);
        }).catch(e =>{
            showAlert();
            setLoading(false);
        });
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Row className="text-white">
                <Col sm="6">
                    <Form.Group>
                        <Form.Label>
                            {t('Services')}
                        </Form.Label>
                        <Select
                            isMulti={true}
                            name="services"
                            value={services}
                            placeholder={t('Select services')}
                            onChange={e => setservices(e)}
                            options={serviceOptions}
                        />
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group>
                        <Form.Label>
                            {t('Response Lock')}
                        </Form.Label>
                        <CustomInput
                            type="switch"
                            id='customeSwitch'
                            name='toggle'
                            checked={timeActive}
                            onChange={() => settimeActive(prev => !prev)}
                        />
                    </Form.Group>
                </Col>
            </Row>
            <Row  className="text-white">
                <Col>
                    <Form.Group>
                        <Form.Label>
                            {t('Time Value')}
                        </Form.Label>
                        <InputComponent type="number" value={timeString} onChange={({target}) => settimeString(target.value)}
                            placeholder={t("Enter time value")} 
                        />
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group>
                        <Form.Label>
                            {t('Time Unit')}
                        </Form.Label>
                        <Select
                            name="timeunit"
                            value={timeUnit}
                            onChange={e => settimeUnit(e)}
                            options={timeOptions}
                            placeholder={t('Select time unit')}
                        />
                    </Form.Group>
                </Col>
            </Row>
            <Row>
                <Col className="text-right" sm="12">
                    <Button variant="primary" onClick={handleSubmit}>{t('Save')}</Button>
                </Col>
            </Row>
        </>
    )
}

const mapStateToProps = ({ communityData ,selectedLang}) => {
    return { UUID: communityData.communityId, languageId: selectedLang.languageId };
};
export default connect(mapStateToProps, null)(AdditionaConf);