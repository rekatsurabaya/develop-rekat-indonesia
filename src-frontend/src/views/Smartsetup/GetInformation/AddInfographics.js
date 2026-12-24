import React,{useState} from 'react';
import {ListGroup,Badge,Row,Col ,Form, Button} from 'react-bootstrap'; 
import {useTranslation} from 'react-i18next';
import API from '../../../services';
import * as URL from '../../../services/urls';
import CloudinaryService from '../../../services/cloudinary';
import Loader from "../../../components/loaders/loader";
import InputComponent from '../../../components/Custom/InputComponent';

const AddInfographics = ({value,type,UUID,handleInfographics}) =>{
    const [t] = useTranslation();
    const [loading,setLoading] = useState(false);
    const [list,setList] = useState(value);
    const [isUrl,setisUrl] = useState(false);
    const [urlVal,seturlVal] = useState('');

    const removeFromList = (p_index) =>{
        let aList = [...list];
        aList.splice(p_index,1);
        setList(aList);
        handleInfographics(aList,type)
    }
    const computeList = () =>{
        return (
            <ListGroup as="ul">
                {
                    list.map((e,index) =>{
                        return <ListGroup.Item as="li" className="d-flex justify-content-between align-items-center" key={index}>
                            <span title={e} className="d-inline-block text-truncate" style={{"maxWidth": "300px"}}>{e}</span>
                            <Badge variant="primary" onClick={e => removeFromList(index)}>{t('Remove')}</Badge>
                        </ListGroup.Item>
                    }) 
                }    
            </ListGroup>
        )
    }
    const addUrl = () =>{
        if(urlVal){
            let aList = [...list,urlVal];
            setList(aList);
            handleInfographics(aList,type)
        }
        seturlVal('');
    }

    const uploadFile = ({target}) =>{
        setLoading(true);
		let oRequest = {
			communityid:UUID
		},oFile = target.files[0];
		API.post(URL.getDashboardConfigurationByCommunityId,oRequest).then(({data}) => {
            let oCommData = data.data
			if(oFile){
				let cloundName = oCommData.cloudinaryCloudName,
					cloundPreset = oCommData.cloudinaryPreset;

				const dataForm = new FormData();
				dataForm.append('upload_preset', cloundPreset);
                dataForm.append('file', oFile);
				CloudinaryService.post(`/${cloundName}/upload`,dataForm).then(({data}) => {
                    console.log(data.url);
                    let aList = [...list,data.secure_url];
                    setList(aList);
                    handleInfographics(aList,type)
					setLoading(false);
				}).catch(error => {
					setLoading(false);
				});
			}else{
				setLoading(false);
			}
        }).catch(error => {
            setLoading(false);
        });
    }
    return (
        <>
            <Loader isLoading={loading}/>
            <Row>
                <Col sm="12" className="my-3">
                    <Form.Check inline label={t("enter url")} type='radio' checked={isUrl} id="url_radio" onChange={e => setisUrl(true)}/>
                    <Form.Check inline label={t("upload file")} type='radio' checked={!isUrl} id="file_radio" onChange={e => setisUrl(false)}/>
                </Col>
                <Col className="my-3">
                    {
                        isUrl ? 
                        <>
                            <Form.Group>
                                <Form.Label>{t('URL')}</Form.Label>
                                <InputComponent type="text" placeholder={t("please enter url")} value={urlVal} onChange={({target}) => seturlVal(target.value)}/>
                            </Form.Group> 
                            <Button variant="primary" onClick={addUrl}>{t('Add url')}</Button>
                        </>
                        :
                        <Form.Group>
                            <Form.Label>{t('Add File')}</Form.Label>
                            <InputComponent type="file" accept={type === 'video' ? 'video/*' : type === 'image' ? 'image/*' : '.pdf'} 
                                 onChange={uploadFile} className="input-mediaFile"
                            />
                        </Form.Group>
                    }
                </Col>
            </Row>
            {computeList()}
        </>
    )
}

export default AddInfographics;
