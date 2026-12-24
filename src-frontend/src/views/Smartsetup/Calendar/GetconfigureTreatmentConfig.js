import React, { Component, useState, useEffect, useReducer } from "react";
import {
    TabContent,
    TabPane,
    Nav,
    NavItem,
    NavLink,
    Button,

} from "reactstrap";
import { Row, Col, Form, Card, Accordion, Badge } from 'react-bootstrap';
import { BootstrapTable, TableHeaderColumn } from 'react-bootstrap-table';
import { useAccordionToggle } from "react-bootstrap/AccordionToggle";
import Select from "react-select";
import classnames from "classnames";
import { useTranslation } from 'react-i18next';
import Container from 'reactstrap/lib/Container';
import { ChromePicker } from 'react-color';
import reactCSS from 'reactcss';
import API from "../../../services";
import { connect } from "react-redux";
import { reloadPage } from "../../../actions";
import 'react-bootstrap-table/dist/react-bootstrap-table-all.min.css';

import Loader from '../../../components/loaders/loader';
import CardBody from "reactstrap/lib/CardBody";
import { set } from "lodash";
import TimePicker from 'react-time-picker';
import Options from "./options/Options";
import  GettimeFrequency from "./timeFrequency"
import { version } from "react";

const GetconfigureTreatmentConfig = ({ UUID, communityData, components, languageId ,treamentconfigdata,sendDataToParent,updatearraytosend,sendupdatetimedatatoparent,form,value,productsdata,...props}) => {
    console.log(treamentconfigdata)
    console.log(form)
    const [t] = useTranslation();
    const [treamentconfig,settreamentconfig] = useState(form);

    const [medname,setmedname] = useState([]);
    const [medtype,setmedtype] = useState([]);
    const [medoption,setmedoption] = useState([ ]);
    const [freqoption,setfreqoption] = useState([{
        value:'Daily',
        label:'Daily'
    },{
        value:'Weekly',
        label:'Weekly'
    },{
        value:'Monthly',
        label:'Monthly'
    },{
        value:'Biweekly',
        label:'Biweekly'
    } ]);
    const [formdata,setformdata] = useState(form)
    const [medtypeoption,setmedtypeoption] = useState([{value:"Oral",label:"Oral"},{value:"Injection",label:"Injection"} ]);
    const [timeDurationData,settimeDurationData] = useState([]);
    const [datatimevalue,settimevalue] = useState(form)
    const [temptimevalue,settemptimevalue] = useState([])
    const [activeId, setActiveId] = useState('0');
    const [activeIndex, setactiveIndex] = useState();
    var temptimeDuartionvalue = [];
    useEffect(() => {
        let medtempoptions = [];
        let medtemptypeoptions = []
        productsdata.map((i,v) => {
           // console.log(i)
            var obj = {};
            obj.value = i.id;
            obj.label = i.medicineName;
            medtempoptions.push(obj)
        })
        setmedoption(medtempoptions)
    }, [productsdata])

    useEffect(() => {
        console.log(form)
        setformdata(form)
    }, [form])

     useEffect(() => {
       console.log(timeDurationData)
    }, [timeDurationData])



   

    const sendDataToTime = (data,value,index,index1) => {
        console.log(index,index1)
        console.log(value)
        var valuetoconvert = value;
       // var valuetoconvert = value.split(":");
       // var tempvaluetoconvert = valuetoconvert[0]+'.'+valuetoconvert[1]
        settimeDurationData(valuetoconvert)
       // sendDataToParent(data,tempvaluetoconvert,index,index1)
       sendDataToParent(data,treamentconfig,index,index1,valuetoconvert);
    }

    const sendupdatetimedata = (data,index) => {
        console.log(data,index)
        sendupdatetimedatatoparent(data,index)
    }

    const freq1Function = (e, index, value) => {
        console.log(e,index,value)
        console.log(treamentconfig)
        let temparray = treamentconfig.slice();
        if ( temparray[index] == undefined) {
            temparray[index] = [
                
                 {
                    medicineName: "",
                    medicineType: "",
                    daysformedicine:"",
                    numberOfDays:"",
                    frequency:"",
                    quantity:"",
                    unit:"",
                }

            ]
        }
        if (e == "medicineName") {
            console.log(productsdata)
            productsdata.map((i,v) => {
                if(i.id == value.value){
                    temparray[index].quantity = i.quantity;
                    temparray[index].unit = i.unit;
                }
            })
            temparray[index].medicineName = value.label;
            temparray[index].medicineId = value.value;
        } else if (e == "medicineType") {
            temparray[index].medicinestype = value.value;
        } else if (e == "numberOfDays") {
            console.log(value.target.value)
            temparray[index].numberOfDays = value.target.value;
        } else if(e == "frequency"){
            temparray[index].frequency = value.value; 
        }

        console.log(temparray)
        
       settreamentconfig(temparray)

       console.log(treamentconfig)

       sendDataToParent(e,treamentconfig);
        }

        const handleAddtreatmentconfig = (index) => {
            console.log(index)
            console.log(treamentconfig)
            settreamentconfig([...treamentconfig, {
               
                frequency: "",
                medicineId: "",
                medicineName: "",
                medicineType: "",
                timeDuration: [],
            }])
            console.log(treamentconfig)
        }
    
        const handleRemovetreatmentconfig = (index) => {

            const values = [...treamentconfig];
            values.splice(index, 1);
            settreamentconfig(values);
            updatearraytosend(values)
            
        }

        const  toggleActive = (id,index) => {
            console.log(index)
            if (activeId === id) {
                
              setActiveId(null);
            } else {
              setActiveId(id);
            }
            setactiveIndex(index)
            console.log(activeId)
          }
  
        console.log(treamentconfig)
    return(
        <>
        <Container className="mx-0 text-white">
        { treamentconfig.map((treatmentfield, index) => (
         
        <Row className="mt-4">
           <Col sm={12}>
           <Accordion defaultActiveKey="0">
                <Card className="text-left accordion-card">
                    <Accordion.Toggle as={Card.Header} eventKey={''+index+''} onClick={() => toggleActive('0',index)}>{t('Medicine '+index+' ')}
                    {activeIndex == index && activeId == 0  ? <i className="fas fa-plus float-right"></i>
                    :
                    <i className="fas fa-minus float-right"></i>}
                    </Accordion.Toggle>
                    <Accordion.Collapse eventKey={''+index+''}>
                        <Card.Body>
                            <Card.Text>
                                <Row className="mt-0">
                                    <Col sm={6}>
                                        <Form.Group className="mb-0">
                                            <label className="control-label">{t("Select medicines name")}</label>
                                            <Select
                                                isMulti={false}
                                                name="medicinesname"
                                                placeholder={t('Select medicines name')}
                                                options={medoption}
                                                onChange={e => { freq1Function("medicineName",index,e)}}
                                                value={treatmentfield != undefined && typeof treamentconfig[index]["medicineName"] == 'object' && treamentconfig[index]["medicineName"] ?  {value:treamentconfig[index]["medicineName"]["value"],label:treamentconfig[index]["medicineName"]["label"]} :{value:treamentconfig[index]["medicineId"],label:treamentconfig[index]["medicineName"]} }
                                            />
                                        </Form.Group>
                                    </Col>
                                    <Col sm={6}>
                                        <label className="control-label">{t("Select medicines type")}</label>
                                        <Row>
                                            <Col sm={12}>
                                                <Select
                                                    isMulti={false}
                                                    name="medicinestype"
                                                    placeholder={t('Select medicines type')}
                                                    options={medtypeoption}
                                                    onChange={e => { freq1Function("medicineType",index,e)}}
                                                    value={treatmentfield != undefined &&  typeof treamentconfig[index]["medicineType"] && treamentconfig[index]["medicineType"] ? {value:treamentconfig[index]["medicineType"],label:treamentconfig[index]["medicineType"]} : {value:treamentconfig[index]["medicinestype"],label:treamentconfig[index]["medicinestype"]}}
                                                />
                                            </Col>
                                        </Row>
                                    </Col>
                                    <Col sm={6} className="mt-3">
                                        <label className="control-label">{t("Select days for medicines")}</label>
                                        <Row>
                                            <Col sm={12}>
                                                <input
                                                    type="text"
                                                    name="daysformedicine"
                                                    placeholder={t('Select days for medicines')}
                                                    className="form-control"
                                                    id="daysformedicine"
                                                    onChange={e => {freq1Function("numberOfDays",index,e)}}
                                                    value={treatmentfield != undefined && treamentconfig[index]["numberOfDays"] ? treamentconfig[index]["numberOfDays"] : ""}
                                                />
                                            </Col>
                                        </Row>
                                    </Col>
                                    <Col sm={6} className="mt-3">
                                        <Form.Group className="mb-0">
                                            <label className="control-label">{t("Select frequency options")}</label>
                                            <Select
                                                isMulti={false}
                                                name="frequency"
                                                placeholder={t('Select frequency options')}
                                                options={freqoption}
                                                onChange={e => { freq1Function("frequency",index,e)}}
                                                value={treamentconfig[index]["frequency"] ?   {value:treamentconfig[index]["frequency"],label:treamentconfig[index]["frequency"]} : treamentconfig[index]["frequency"] }
                                            />
                                        </Form.Group>
                                    </Col>
                                    <Col sm={6}>
                                        <Row>
                                            <Col sm={12} className="mt-3 mb-4">
                                                <GettimeFrequency sendDataToTime={sendDataToTime}  form={treamentconfig != undefined ? treamentconfig[index].timeDuration : formdata.timeDuration} indexvalue={index}  sendupdatetimedata={sendupdatetimedata}/>
                                            </Col>
                                        </Row>
                                    </Col>
                                     
                                    <Col sm="12" className="my-0 accordion-card-div">
                                    <button className="btn btn-primary text-white mr-3" onClick={() => { handleAddtreatmentconfig(index) }}>{t('Add')}</button> 
                                    {treamentconfig.length - 1 !== 0 && (<button className="btn btn-danger text-white " onClick={() => handleRemovetreatmentconfig(index)}>{t('Remove')}</button>)}
                                </Col>
                                </Row>
                            </Card.Text>
                        </Card.Body>
                        </Accordion.Collapse>
                       {/*  <Card.Footer className="text-muted">
                            <Row className="text-left mt-0">
                                <Col sm="12" className="my-0">
                                 <button className="btn btn-primary text-white mr-3" onClick={() => { handleAddtreatmentconfig(index) }}>{t('Add')}</button> 
                                    {treamentconfig.length - 1 !== 0 && (<button className="btn btn-danger text-white " onClick={() => handleRemovetreatmentconfig(index)}>{t('Remove')}</button>)}
                                </Col>
                            </Row>
                        </Card.Footer>*/}
                    </Card>
            </Accordion>
            </Col>
        </Row>
        ))}
</Container>
</>
    )
}

const mapStateToProps = ({ communityData, appState, selectedLang }) => {
    // console.log(communityData)
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        communityData: communityData,
        appState: appState,
        languageId: selectedLang.languageId
    };
};

export default connect(mapStateToProps, { reloadPage })(GetconfigureTreatmentConfig);;