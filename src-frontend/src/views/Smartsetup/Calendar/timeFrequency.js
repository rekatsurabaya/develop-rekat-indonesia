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

const GettimeFrequency = ({ UUID, communityData, components, languageId ,sendDataToTime,form,sendupdatetimedata,indexvalue}) => {
    console.log(form)
    const [t] = useTranslation();
    const [valuedata, setvaluedata] = useState();
    const [timefrequencyconfig,settimefrequencyconfig] = useState([]);
    const [sendformdata,setsendformdata] = useState([]);
    const [sendformdatatemp,setsendformdatatemp] = useState([]);
    const [indexmodal,setindexmodal] = useState();

    useEffect(() =>{
        console.log(Array.isArray(form))
        if(Array.isArray(form) == false){
            setsendformdatatemp(form)
        }else{
            setsendformdatatemp(form)
        }
        
    },[form])
    console.log(sendformdatatemp)
    useEffect(() => {
       if(form != undefined && Object.keys(form).length != 0) {

      // if(form.timeDuration != undefined){
       
           // var text = form.timeDuration[0].toString();
           var formvalue = form;
          // console.log(text)
          var showtimearray = []
           Object.entries(formvalue).map(([key1, value1]) => {
            var text = value1.toString();
            console.log(key1, value1)
            if(text.indexOf('.').length == undefined){
                var textvalue = text+'.00';
                console.log(textvalue)
                var temptimedata = textvalue;
                console.log(temptimedata)
                var timedata = temptimedata.toString().split('.');
                // console.log(timedata)
                 var temptimedata = timedata[0]+':'+timedata[1]
                 
                console.log(temptimedata)
                showtimearray.push(temptimedata)
               
            }else{
                var timedata = form.timeDuration[0].toString().split('.');
                // console.log(timedata)
                 var temptimedata = timedata[0]+':'+timedata[1]
                 showtimearray.push(temptimedata)
                // console.log(temptimedata)
               // setvaluedata(temptimedata.toString())
            }
        })
        console.log(showtimearray)
        setvaluedata(showtimearray)
        settimefrequencyconfig(showtimearray)

      //setvaluedata(form)
      //settimefrequencyconfig(form)
           // console.log(text.indexOf('.').length)
            
           
          
        
      // }
      
    }
    }, [form])
    

    

    const handleAddtimefrequencyconfig = () => {
        settimefrequencyconfig([...timefrequencyconfig,[]])
    }

    useEffect(() => {
        sendupdatetimedata(sendformdata,indexmodal)
    },[sendformdata])

    const handleRemovetimefrequencyconfig = (index,indexvalue,timefrequencyindex) => {
      // settimefrequencyconfig([...timefrequencyconfig,[]])
      console.log(index,indexvalue,timefrequencyindex)
       const values = [...timefrequencyconfig];
       values.splice(index, 1);
       console.log(values)
      /* var timevalue = [];
       values.map((i) => {
        
        var valuetoconvert = i.split(":");
        var tempvaluetoconvert = valuetoconvert[0]+'.'+valuetoconvert[1];
        timevalue.push(i)
       })
       console.log(timevalue)*/

        let updatedForm = Object.assign({}, form);
        updatedForm = {
        "timeDuration": values,
        }
        console.log(updatedForm)
        setindexmodal(indexvalue)
        setsendformdata(updatedForm)
        
         settimefrequencyconfig(values);
    }
    

    if(timefrequencyconfig.length == 0){
        settimefrequencyconfig([...timefrequencyconfig,[]])
    }

    console.log(timefrequencyconfig)
    return(
        <>
    <Container className="mx-0 text-white">
    { timefrequencyconfig.map((timefrequencyfield, timefrequencyindex) => 
            
             (
             
                    <Row>
                        <Col sm={12}>
                            <label className="control-label">{t("Select time for medicines")}</label>
                         </Col>
                        <Col sm={7}>
                            <TimePicker
                                onChange={(value) => {sendDataToTime("timeDuration",value,indexvalue,timefrequencyindex)}}
                                valuedata={valuedata}
                                value={timefrequencyfield != undefined ? timefrequencyfield : valuedata}
                               />
                        </Col>
                        <Col sm={5}>
                            {timefrequencyconfig.length !== 0 && <button className="btn btn-primary text-white mr-2" onClick={() => { handleAddtimefrequencyconfig() }}>{'+'}</button>}
                            {timefrequencyconfig.length - 1 !== timefrequencyindex &&  <button className="btn btn-danger text-white " onClick={() => {handleRemovetimefrequencyconfig("timeDuration",indexvalue,timefrequencyindex)}}>{'-'}</button>}
                        </Col>
                    </Row>
               
        ))
    }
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

export default connect(mapStateToProps, { reloadPage })(GettimeFrequency);;