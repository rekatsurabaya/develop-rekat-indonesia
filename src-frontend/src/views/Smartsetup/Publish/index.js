import React,{useState} from 'react';
import {Card ,Button,Row,Col} from 'react-bootstrap';
import  {useTranslation} from 'react-i18next'
import InputComponent from '../../../components/Custom/InputComponent';
const Publish = () => {
    const [t] = useTranslation();
    const [facebook,setFacebook] = useState('');
    const [twitter,setTwitter] = useState('');
    const handleSubmit = () =>{
        console.log(facebook,twitter)
    }
    return (
        <Card>
            <Card.Body>
                <Row>
                    <Col sm={12} md={6}>
                        <div className="form-group">
                            <label className="control-label">{t('Facebook')}</label>
                            <InputComponent type="text"
                                name="facebook"
                                placeholder={t("Enter Facebook Link")}
                                className="form-control"
                                id="facebook"
                                value={facebook}
                                onChange={({target}) => setFacebook(target.value)} 
                            />
                        </div>

                    </Col>
                    <Col sm={12} md={6}>
                        <div className="form-group">
                            <label className="control-label">{t('Twitter')}</label>
                            <InputComponent type="text"
                                name="twitter"
                                placeholder={t("Enter twitter Link")}
                                className="form-control"
                                id="twitter"
                                value={twitter}
                                onChange={({target}) => setTwitter(target.value)} 
                            />
                        </div>
                    </Col>
                </Row>
            </Card.Body>
            <Card.Footer className="text-center">
                <Button variant="success" size="sm" onClick={handleSubmit}>{t("Save app changes")}</Button>
            </Card.Footer>
        </Card>
    )
}

export default Publish; 
