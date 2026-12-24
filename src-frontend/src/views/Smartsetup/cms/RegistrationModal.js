import React,{useState,useEffect} from 'react'
import { Modal, ModalBody,ModalHeader,ModalFooter,Dropdown,DropdownToggle,DropdownMenu,DropdownItem} from 'reactstrap';
import { Card,Button,Row,Col,InputGroup,FormControl } from "react-bootstrap";
import { useTranslation} from 'react-i18next';
import InputComponent from '../../../components/Custom/InputComponent';

const RegistrationModal = ({isOpen,isEdit,toggleModal,currentNode,handleModal}) => {
    const [t] = useTranslation();
    const [name,setName] =  useState('')
    const [questionName,setQuestionName] =  useState('');
    const [questionType,setquestionType] =  useState('');
    const [typeDD,settypeDD] =  useState(false);
    const [optionMap,setoptionMap] = useState({})


    useEffect(() =>{
        if(isEdit && currentNode){
            let {name,questionName,questionType,optionMap} = currentNode
            setName(name);
            setQuestionName(questionName);
            setquestionType(questionType);
            setoptionMap(optionMap);
        }
    },[isEdit,currentNode]);

    const onSubmit = () =>{
        let oContent = {name,questionName,questionType,optionMap}
        handleModal(oContent);
    }
    const onOptionMapChange = ({target},p_op) =>{
        let oTemp = {
            ...optionMap,[p_op]:target.value
        }

        setoptionMap(oTemp);
    }

    const deleteOption = (p_op) =>{
        let oTemp = {...optionMap},nStart = 1,oNewOp = {};
        delete oTemp[p_op];
        for(let i in oTemp){
            oNewOp[nStart.toString()] = oTemp[i];
            nStart++;
        }
        setoptionMap(oNewOp);
    }

    const addOption = () =>{
        let aTemp = Object.keys(optionMap),
            nInd = aTemp[aTemp.length - 1],
            sProp =  nInd ? (nInd * 1 + 1) : 1,
            oTemp = {...optionMap,[sProp]:''};
        setoptionMap(oTemp);
    }

    const computeOptions = () =>{
        let aOption = Object.keys(optionMap)
        let oOptions = (
            <>
                {
                    aOption.map((e,ind) =>{
                        return (
                            <InputGroup className="mb-3" key={ind}>
                                <FormControl
                                    placeholder={t('Enter Option')}
                                    value={optionMap[e]}
                                    onChange={evt => onOptionMapChange(evt,e)}
                                />
                                <InputGroup.Append>
                                    <Button size="sm" className="bg-transparent" onClick={ent => deleteOption(e)}>
                                        <i className="fa fa-trash"></i>
                                    </Button>
                                </InputGroup.Append>
                            </InputGroup>
                        )
                    })
                }
            </>
        )
        return oOptions
    }
    return (
        <>
            <Modal isOpen={isOpen} toggle={toggleModal} size="lg">
                <ModalHeader toggle={toggleModal}>
                    {isEdit ? t('Edit') : t('Add')}
                </ModalHeader>
                <ModalBody>
                    <Card className="border-0 text-black">
                        <Card.Body>
                            <Row>
                                <Col sm="12">
                                    <div className="form-group">
                                        <label className="control-label">{t('Label')}</label>
                                        <InputComponent type="text"
                                            name="name"
                                            placeholder={t("Enter Name")}
                                            className="form-control"
                                            value={name}
                                            onChange={({target})=>setName(target.value)} 
                                        />
                                    </div>
                                </Col>
                                <Col sm="12">
                                    <div className="form-group">
                                        <label className="control-label">{t('Question')}</label>
                                        <InputComponent type="text"
                                            name="question"
                                            placeholder={t("Enter Question")}
                                            className="form-control"
                                            value={questionName}
                                            onChange={({target})=>setQuestionName(target.value)} 
                                        />
                                    </div>
                                </Col>
                                <Col sm="6">
                                    <Dropdown
                                        isOpen={typeDD}
                                        toggle={() => settypeDD((prev) => !prev)}
                                        className=" mr-3"
                                    >
                                        <DropdownToggle caret outline color="light">
                                            {questionType ? questionType : t('Select Question Type')}
                                        </DropdownToggle>
                                        <DropdownMenu>
                                            {
                                                ['radio','checkbox','text'].map((ele, ind) => (
                                                    <DropdownItem
                                                    key={ind}
                                                    onClick={(e) => setquestionType(ele)}
                                                    >
                                                        {ele}
                                                    </DropdownItem>
                                                ))
                                            }
                                        </DropdownMenu>
                                    </Dropdown>
                                </Col>
                                <Col sm="12" className="my-2">
                                    {questionType && questionType !== 'text' && <Button onClick={addOption} >{t('Add Option')}</Button>}
                                </Col>
                                <Col sm="12">   
                                    {
                                      questionType && questionType !== 'text' &&  computeOptions()
                                    }
                                </Col>
                            </Row>
                        </Card.Body>
                    </Card>

                </ModalBody>
                <ModalFooter>
                    <Button variant="danger" onClick={toggleModal}>{t('Cancel')}</Button>
                    <Button variant="primary" disabled={!questionType} onClick={onSubmit}>{isEdit ? t('Save') : t('Add')}</Button>
                </ModalFooter>
            </Modal>
        </>
    )
}

export default RegistrationModal;
