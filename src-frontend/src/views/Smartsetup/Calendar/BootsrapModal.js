/**AddGetInvolvedModal */
import React, { useEffect, useState } from "react";
import { connect } from "react-redux";
import { useTranslation } from "react-i18next";
import {
  Modal,
  ModalHeader,
  ModalBody,
  Button,
  Input,
  ModalFooter,
} from "reactstrap";
import { Row, Col, Form, Card, Accordion, Badge } from 'react-bootstrap';
import Select from "react-select";
import { Trans } from "react-i18next";
import GetconfigureTreatmentConfigdata from "./GetconfigureTreatmentConfig"
import { conditionallyUpdateScrollbar } from "reactstrap/lib/utils";


const BootsrapModal = ({
  UUID,
  openModal,
  roleTypeOption,
  languageList,
  actionType,
  seletedUser,
  submitForm,
  updateForm,
  productsdata,
  sendupdatetimedatatoparenttop,
  ...props
}) => {
    console.log(productsdata)
  const { buttonLabel, className } = props;
  const [t] = useTranslation();
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(false);
  let [form, setform] = useState({});
  const [form1, setform1] = useState({});
  const [editForm, seteditForm] = useState(false);
  const [seletedRoleType, setseletedRoleType] = useState({});
  const [inputFieldsss, setinputFieldsss] = useState([{}])
  const [treamentconfig,settreamentconfig]= useState([{}])
  const [products,setproducts] = useState([]);
  const [itervalflag, setitervalflag] = useState([{
    flag: false,
    flag1: false,
    index: ''
}])
const [inputFields, setinputFields] = useState([{
    remainderSetNumber: "Select calendar",
    remainderSetForTimeConfiguration: "Select number",
    remainderSetForRemainderType: "Select number",
    remainderSetForIntervalSelection: "Select calendar",
    intervalSectionList: [{
        intervalDays: "",
        intervalDescription: ""
    }, {
        intervalDays: "",
        intervalDescription: ""
    }]


}])
const [timedataupdateonchng,settimedataupdateonchng] = useState([]);

  useEffect(() => {
    setModal(openModal);
    if (actionType == "edit") {
      seteditForm(true);
      setFormDetail();
    }else{
      resetForm();
    }
  }, [openModal]);

  const setFormDetail = () => {
    console.log(seletedUser)

    /*disease: "reminder"
frequency: "100"
medicineId: 2
medicineName: "Isoniazid"
medicineType: "Injection"
timeDuration: (2) [23.57, 12.55]
treatmentId: 5
treatmentName: "Pill reminder"
let updatedForm ={
  treatmentName:seletedUser.treatmentName,
  disease:seletedUser.treatmentName,
  data:[{
    frequency: "100",
  }]
};*/
    setform(seletedUser);
    setform1(seletedUser)
    
  };

  const toggleModal = () => {
   setModal(!modal);
    resetForm();
   props.resetModalParent(false);
  };

  const resetForm = () => {
    setform({});
    setform1({});
    setseletedRoleType({});
    seteditForm(false);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    var obj = {
        "configurationList": [
         
        ],
        "cronExpression": "",
        "disease": form1.disease,
        "isactive": true,
        "treatmentName": form1.treatmentName,
        "numberOfDays": form1.numberOfDayspre,
      }

      var arrytoforward = []
      form.map((data,index) => {
        console.log(data)
       
        var dataobj = {}
        dataobj.medicineId = data.medicineId;
        dataobj.medicineName = data.medicineName;
        dataobj.medicineType = data.medicinestype != null && data.medicinestype != " "  ? data.medicinestype : data.medicineType;
        dataobj.timeDuration = data.timeDuration;
        dataobj.numberOfDays = data.numberOfDays;
        dataobj.frequency = data.frequency;
        dataobj.cronExpression = "";
        dataobj.quantity = data.quantity;
        dataobj.unit = data.unit
        obj.configurationList.push(dataobj)
        
        console.log(obj)
       
      })
      arrytoforward.push(obj)
      console.log(arrytoforward)
        
    
    console.log(obj)
    submitForm(obj)
    //toggleModal();
  };

  const updateUser = (e) => {
    e.preventDefault();
    if(timedataupdateonchng.length != 0){
      updateForm(timedataupdateonchng)
    }else{
      updateForm(form,form1)
    }
  };

  const handleSelect = (field, option, langid) => {
    let updatedForm = Object.assign({}, form);
    updatedForm = {
      ...form,
      [field]: option,
    };
  };

  console.log(form)

const handleInputChange = (field, val, index,index1,maininfo,langid) => {
    if(Array.isArray(val) ==  false && field == "timeDuration"){
      form["timeDuration"].splice(index, 1, val);
      setform(form);
    }else if(Array.isArray(val) && field == "timeDuration") {
      console.log(val,index,index1,maininfo)
      if(val.length != 0){
      var breakOut = true
      val.map((i,v) => {
        console.log(v,index)
       
        if(v == index){
          if( val[index]["timeDuration"] == undefined){
            val[index]["timeDuration"] = [];
            val[index]["timeDuration"].splice(index1, 1, maininfo);
          }else{
            val[index]["timeDuration"].splice(index1, 1, maininfo);
          }
          
          breakOut = false;
        }
      })
      if(breakOut){
        val[index]["timeDuration"].push(maininfo)
      }
      setform(val)
    }else{
      val[index]["timeDuration"] = []
      val[index]["timeDuration"].splice(index1, 1, maininfo)
      setform(val)
    }
    }else if(field == "treatmentName" || field == "disease" || field == "numberOfDayspre"){
      let updatedForm = Object.assign({}, form1);
      updatedForm = {
        ...form1,
        [field]: val
      };
      setform1(updatedForm)
    }else{
        setform(val)
    }
    
  /*  let updatedForm ={
      treatmentName:"",
      disease:"",
      data:[]
    };
    var arraytouse = [];
    if(typeof val == "string"){
       if(field == "treatmentName"){
        updatedForm.treatmentName =val
       }else if(field == "disease"){
        updatedForm.disease =val
       }
    }else{
      updatedForm.data = val
    }
    console.log(updatedForm)
   setform(updatedForm);*/

   /* let updatedForm = Object.assign({}, form);
    console.log(updatedForm)
    
    if(field == "timeDuration"){
     
      updatedForm = {
        ...form,
       
      };
      if(updatedForm["timeDuration"] != undefined){
        console.log(2)
        console.log(updatedForm["timeDuration"])
        var breakOut = true
        updatedForm["timeDuration"].map((i,v) => {
          console.log(v,index)
          if(v == index){
            updatedForm["timeDuration"].splice(index, 1, val);
            breakOut = false;
          }

          
        })

        if(breakOut){
          updatedForm["timeDuration"].push(parseFloat(val))
           
        }
       
      }else{
        console.log(1)
        updatedForm = {
          ...form,
          [field]: [parseFloat(val)]
        }
      }
      
       
    }else{
      updatedForm = {
        ...form,
        [field]: val
      };
    }
  
    console.log(updatedForm)
    setform(updatedForm);*/
  };

const sendDataToParent = (e, value ,index,index1,maininfo) => { // the callback. Use a better name
    console.log(e, value)
   
    handleInputChange(e, value,index,index1,maininfo)
  

     
   
    /*if(e == "medicineName"){
       handleInputChange(e, value,index)
    }else if(e == "medicineType"){
        handleInputChange(e, value.label,index)
    }else if(e == "timeDuration"){
        handleInputChange(e, value,index)
    }
    else{
        handleInputChange(e, value.target.value,index)
    }*/
    // console.log(temparray)
    //settreamentconfig(temparray)
  };

  const sendupdatetimedatatoparent = (data,index) =>{
    console.log(data,index,form)
    let markers = [ ...form];
    var timeDuration = data['timeDuration']
    markers[index] = {...markers[index],timeDuration};
    console.log(markers)
   // settimedataupdateonchng(data)
    //sendupdatetimedatatoparenttop(data)
    
    setform(markers)
  }

  const handleAddfiled = () => {
    setinputFieldsss([...inputFieldsss, {
         
    }])
}

const handleRemovefiled = (index) => {
    const values = [...inputFields];
    values.splice(index, 1);
    console.log(values)

    if (values[0].remainderSetForIntervalSelection == "Day") {
        values[0].intervalSectionList = []
        itervalflag[0].flag = false;
        itervalflag[0].flag1 = false;
    }
    setinputFields(values);

}

const modalclose = () => {
  toggleModal()
}

const updatearraytosend = (data) => {
  console.log(data)
  setform(data)
}

console.log(form,form1)
  return (
    <Modal
      isOpen={modal}
      toggle={toggleModal}
      className={`${className ? className : ""} modal-lg`}
    >
      <ModalHeader >Treatment details<span className="fas fa-window-close float-right" onClick={modalclose} style={{position: "absolute", right: "20px",top:" 20px"}}></span></ModalHeader>
      <ModalBody className="p-3">
        <form onSubmit={handleSubmit}>
          <div className="form-group">
           <Row>
             <Col sm={12}>
              <Card className="text-left">
                <Card.Header>{t('Treatment config')}</Card.Header>
                  <Card.Body>
                    <Row>
                      <Col sm={4}>
                        <div className="form-group ">
                          {
                            <label htmlFor={`treatmentname`} className="col-form-label">
                              <Trans>{t("Please enter Treatment Name")}</Trans>
                            </label>
                          } 
                          <div className="input-group">
                            <Form.Group className="mb-0 col-12">
                                <input
                                  type="text"
                                  name="name"
                                  placeholder={t('Treatment 1')}
                                  className="form-control"
                                  id="treatmentName"
                                  onChange={({ target }) =>handleInputChange("treatmentName", target.value)}
                                  value={Array.isArray(form1) == false ? form1["treatmentName"] : form1[0]["treatmentName"]}
                                />
                            </Form.Group>
                          </div>
                        </div>
                      </Col>
                      <Col  sm={4}>
                        <div className="form-group">
                          {
                            <label htmlFor={`disease`} className="col-form-label">
                            <Trans>{t("Please select disease")}</Trans>
                            </label>
                          }
                          <div className="input-group">
                            <Form.Group className="mb-0 col-12">
                              <input
                                type="text"
                                name="disease"
                                placeholder={t('disease 1')}
                                className="form-control"
                                id="diseasename"
                                onChange={({ target }) =>handleInputChange("disease", target.value)}
                                value={Array.isArray(form1) == false ? form1["disease"] : form1[0]["disease"] }
                              />
                            </Form.Group>
                          </div>
                        </div>
                      </Col>
                      <Col  sm={4}>
                        <div className="form-group">
                          {
                            <label htmlFor={`noofdays`} className="col-form-label">
                              <Trans>{t("Please enter No. of days")}</Trans>
                            </label>
                          }
                          <div className="input-group">
                            <Form.Group className="mb-0 col-12">
                              <input
                                type="number"
                                name="noofdays"
                                placeholder={t('noofdays')}
                                className="form-control"
                                id="noofdays"
                                onChange={({ target }) => handleInputChange("numberOfDayspre", target.value)}
                                value={Array.isArray(form1) == false ? form1["numberOfDayspre"] : form1[0]["numberOfDayspre"]}
                              />
                            </Form.Group>
                          </div>
                        </div>
                      </Col>
                    </Row>
                  </Card.Body>
              </Card>   
            </Col>                    
          </Row>                         
        </div>
      </form>
        <GetconfigureTreatmentConfigdata 
          form={Array.isArray(form) == false ? [form] : form}
          treamentconfigdata={treamentconfig}
          productsdata={productsdata}
          sendDataToParent={sendDataToParent}
          sendupdatetimedatatoparent={sendupdatetimedatatoparent}
          updatearraytosend={updatearraytosend}
        />

      {!editForm && (
            <button
              type="submit"
              //   disabled={!this.state.formValid}
              className="mt-3 btn btn-primary btn-sm"
              onClick={(e) => handleSubmit(e)}
            >
              <i className="fa fa-plus"></i> <Trans>Add</Trans>{" "}
            </button>
          )}
          {editForm && (
            <button
              className="mt-3 btn btn-primary btn-sm"
              onClick={(e) => updateUser(e)}
            >
              <i className="fa fa-plus"></i> <Trans>Update</Trans>{" "}
            </button>
          )}
      </ModalBody>
    </Modal>
  );
};

const mapStateToProps = ({ communityData }) => {
  return {
    languageList: communityData.communityLanguageLinking
      ? communityData.communityLanguageLinking
      : null,
    UUID: communityData.communityId ? communityData.communityId : null,
  };
};

export default connect(mapStateToProps, {})(BootsrapModal);
