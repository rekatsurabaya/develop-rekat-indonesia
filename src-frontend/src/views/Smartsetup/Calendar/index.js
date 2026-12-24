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
import {
    addCalenderRemainderForUser, getDashboardConfigurationByCommunityId, getCalenderRemaindersForUser, updateCalenderRemainderForUser,
    getRegistrationQuestionsForDashboard, addRegistrationQuestion, getRegistrationQuestionsById, editRegistrationQuestions,
    editRegistrationDependentQuestions, addRegistrationDependentQuestions,
    inactiveRegistrationDependentQuestion, inactiveRegistrationQuestion, rearrangeRegistrationQuestions,
    getCalenderRemainderRegistrationForDashboard, editCalenderRemainderRegistrationQuestions, addCalenderRemainderRegistrationQuestion,addCommunityQuestionsBasedOnCategory,
    getCalenderRemainderRegistrationQuestionsById,addMasterMedicine,getCommunityCategoryQuestions,getCommunityCategoryQuestionsById,
    contentListByCommunityId,getMasterMedicineList,updateMasterMedicine,getRegimentList,mapRegimentCommunity,getRegimentsByCommunityId,editCommunityQuestionByCategory
} from "../../../services/urls";
import CloudinaryService from "../../../services/cloudinary";
import { showAlert, successWarning, showErrorMessage } from "../../../components/core/errorhandling";
import AddQuestionModal from './AddQuestionModal';

import Loader from '../../../components/loaders/loader';
import CardBody from "reactstrap/lib/CardBody";
import { set } from "lodash";
import TimePicker from 'react-time-picker';
import Options from "./options/Options";
//import state from "sweetalert/typings/modules/state";
import GetconfigureTreatmentConfigdata from "./GetconfigureTreatmentConfig";
import Bootstraptabledata from "./Bootstraptable";
import UserDetailModal from "./regimenConfigure";



const GetconfigureCalendar = ({ UUID, communityData, components, languageId ,languageList}) => {
    const [t] = useTranslation();
    const [selectedChannels, setselectedChannels] = useState([]);
    const [submitFlag, setsubmitFlag] = useState(false);
    const [submitFlag1, setsubmitFlag1] = useState(false)
    const [isWhatsAppSelected, setWhatsAppSelected] = useState(false);
    const [isFacebookSelected, setFacebookSelected] = useState(false);
    const [channelList, setchannelList] = useState([]);
    const [numberList, setnumberList] = useState([]);
    const [numberList1, setnumberList1] = useState([]);
    const [calendarOptions, setcalendarOptions] = useState([]);
    const [remainderSet, setremainderSet] = useState([]);
    const [startDate, setstartDate] = useState(new Date());
    const [endDate, setendDate] = useState(new Date());
    const [inputList, setinputList] = useState({
        textdesc: "", textcolor: ""
    });
    const [reminderValue, setreminderValue] = useState([]);
    const [reminderValueFor, setreminderValueFor] = useState([]);
    const [reminderValueOptions, setreminderValueOptions] = useState([]);
    const [reminderValueOptionsTemp, setreminderValueOptionsTemp] = useState([]);
    const [imgPath, setimgPath] = useState([]);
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

    const [inputFieldsss, setinputFieldsss] = useState([{}])
    const [treamentconfig,settreamentconfig]= useState([{}])
    const [freqValue, setfreqValue] = useState([]);
    const [freqValueTemp, setfreqValueTemp] = useState([]);
    const [isFlagonce, setisFlagonce] = useState(true);
    const [isFlagtwice, setisFlagtwice] = useState(true);
    const [isFlagthrice, setisFlagthrice] = useState(true);
    const [displayColorPicker, setdisplayColorPicker] = useState(false);
    const [colors, setColors] = useState(["#bf4040"]);
    const [showColorPicker, setShowColorPicker] = useState(false);
    const [showDates, setshowDates] = useState(false);
    const [showTextbox, setshowTextbox] = useState(true);
    const [showAccordionBox, setshowAccordionBox] = useState(true);
    const [showTextboxValue, setshowTextboxValue] = useState([]);
    const [value, setvalue] = useState([])
    const [remainderSetData, setremainderSetData] = useState([]);
    const [idforUpdateData, setidforUpdateData] = useState([]);

    const [addQuestionModal, setaddQuestionModal] = useState(false);
    const [questionList, setquestionList] = useState([]);
    const [currentQuestion, setcurrentQuestion] = useState(null);

    const [parentNode, setparentNode] = useState(null);
    const [ParentcurrentQuestion, setParentcurrentQuestion] = useState(null);
    const [addDepQuestionModal, setaddDepQuestionModal] = useState(false);
    const [currentDpendantQuestion, setcurrentDpendantQuestion] = useState(null);
    const [currentQuestionId, setcurrentQuestionId] = useState([]);
    const [isloading, setisLoading] = useState(true);
    const [isEdit, setIdEdit] = useState(false);
    const [productbase,setproductbase] = useState(true)
    const [productbasevalue,setproductbasevalue] = useState(true);
    const [valuedata, onChange] = useState('10:00');
    const [intiquestionsave,setintiquestionsave] = useState([]);
    const [intisave,setintisave] = useState([{questionName:""}]);
    const [QuestionDataInt, setQuestionDataInt] = useState({});
    const [modeltype,setmodeltype] =  useState("Adherence")
    const [adherencetype, setadherencetype] = useState([ {value: "Treatment 1",
    label: "Treatment 1",
}, {
    value: "Treatment 2",
    label: "Treatment 2",
}, {
    value: "Treatment 3",
    label: "Treatment 3",
}])
const [regimentdropdwnopt,setregimentdropdwnopt] = useState([]);
const [regimentoptchange,setregimentoptchange] = useState([]);
    

//console.log(treamentconfig)
    const [products,setproducts] = useState([]);

    const afterSaveCell = (row, cellName, cellValue) =>  {
        let newRowStr = '';
        let obj = {
            "isactive": true}
        for (const prop in row) {
            console.log(prop)
           if(prop == "id"){
            obj['medicineId'] =  row[prop] 
           }else if(prop != "createdBy" && prop != "createdDate"  && prop != "lastModifiedBy" && prop != "lastModifiedDate"){
                obj[prop] =  row[prop] 
            }
        }
        
        
          console.log(obj)
          const pageconfiguredPageDetails = API.put(updateMasterMedicine, obj);
         
           Promise.all([pageconfiguredPageDetails])
              .then(([value]) => {
                console.log(value)
                successWarning(t(value.data.message), '');
              })
    }
    
    const cellEdit = {
        mode: 'click',
        blurToSave: true,
        afterSaveCell: afterSaveCell,
      };

      const configuredDeleteDetails = (onBtnClick) =>  {
        return (
          <button style={ { color: 'red' } } onClick={ onBtnClick }>Delete it!!!</button>
        );
      }

      const priceFormatter = (cell, row) =>  {
        return (
            <Form.Group className="mb-0">
            <Form.Label className="hide">{t('Select Number')}</Form.Label>
            <Select
                isMulti={false}
                name="sdasadsda"
                
                options={numberList}
                 
            />
            </Form.Group>
          );
          
      }

      const daysdropdown = (cell,row) => {
        return (
            <Form.Group className="mb-0">
            <Select
                isMulti={false}
                name="reminder1"
                days={cell}
            
                options={channelList}
               
            />
            </Form.Group>
          );
      }

       const onAfterInsertRow = (row) => {
        let newRowStr = '';
        let obj = {}
        for (const prop in row) {
            obj[prop] =  row[prop] 
        }
        
        
          console.log(obj)
          const pageconfiguredPageDetails = API.post(addMasterMedicine, obj);
         
            Promise.all([pageconfiguredPageDetails])
              .then(([value]) => {
                console.log(value)
                configuredPageDetails();
                successWarning(t(value.data.message), '');
              })
       // alert('The new row is:\n ' + newRowStr);

    }

      const options = {
      
        afterInsertRow : onAfterInsertRow,   // A hook for after insert rows
      };

      const selectRow = {
       // mode: 'checkbox'
      };


    const initialState = {
        firstCounter: 0
    }

    const reducer = (state, action) => {
        //  console.log(action)
        switch (action.value) {
            case "Day":
                let numberOptions = []
                for (var i = 1; i <= 31; i++) {
                    var obj = {};
                    obj.value = i;
                    obj.label = i;
                    numberOptions.push(obj)
                }
                return setnumberList(numberOptions);
            case "Week":
                let weekOptions = []
                for (var i = 1; i <= 47; i++) {
                    var obj = {};
                    obj.value = i;
                    obj.label = i;
                    weekOptions.push(obj)
                }
                return setnumberList(weekOptions);
            case "Month":
                let monthOptions = []
                for (var i = 1; i <= 12; i++) {
                    var obj = {};
                    obj.value = i;
                    obj.label = i;
                    monthOptions.push(obj)
                }
                return setnumberList(monthOptions);

        }
    }

    const reducerValue = (state, action) => {
        switch (action.e.value) {
            case "Day":
                if (inputFields[action.index].remainderSetForRemainderType) {
                    return setisFlagonce(false), setisFlagtwice(false);
                }


            case "Week":
                let weekOptions = []
                for (var i = 1; i <= 7; i++) {
                    var obj = {};
                    obj.value = i;
                    obj.label = i;
                    weekOptions.push(obj)
                }
                if (inputFields[action.index].remainderSetForRemainderType == "Once") {
                    return setisFlagonce(false), setisFlagtwice(false), setnumberList1(weekOptions);
                } else if (inputFields[action.index].remainderSetForRemainderType == "Twice") {
                    return setisFlagonce(true), setisFlagtwice(false), setnumberList1(weekOptions);
                } else if (inputFields[action.index].remainderSetForRemainderType == "Thrice") {
                    return setisFlagonce(true), setisFlagtwice(true), setnumberList1(weekOptions);
                }

            case "Month":
                let monthOptions = []
                for (var i = 1; i <= 31; i++) {
                    var obj = {};
                    obj.value = i;
                    obj.label = i;
                    monthOptions.push(obj)
                }
                return setnumberList1(monthOptions);

            case "Thrice":
                if (inputFields[action.index].intervalSectionList[1] == undefined || inputFields[action.index].intervalSectionList[0] == undefined) {
                    inputFields[action.index].intervalSectionList.push({ "intervalDays": "", "intervalDescription": "" })
                }
            case "Twice":
                if (inputFields[action.index].intervalSectionList[1] == undefined || inputFields[action.index].intervalSectionList[0] == undefined) {
                    inputFields[action.index].intervalSectionList.push({ "intervalDays": "", "intervalDescription": "" })
                }
        }
    }

    const [count, dispatch] = useReducer(reducer, initialState)
    const [countValue, dispatchValue] = useReducer(reducerValue, initialState)

    useEffect(() => {
        let numberOptions = [];
        let aFinalList = [{
            value: "Once",
            label: "Once",
        }, {
            value: "Twice",
            label: "Twice",
        }, {
            value: "Thrice",
            label: "Thrice",
        }];

        let calendarOptionsValue = [{
            value: "Day",
            label: "Day",
        }, {
            value: "Week",
            label: "Week",
        }, {
            value: "Month",
            label: "Month",
        }];

        for (var i = 1; i <= 31; i++) {
            var obj = {};
            obj.value = i;
            obj.label = i;
            numberOptions.push(obj)
        }

        // console.log(numberOptions)
        setchannelList(aFinalList);
        setnumberList(numberOptions);
        setcalendarOptions(calendarOptionsValue)
        configuredPageDetails()
        // console.log(freqValueTemp)
    }, [])



    // console.log(imgPath)
console.log(modeltype)
    const configuredPageDetails = () => {

        var questionCategorytype = ""
        if(productbasevalue == "Treatment adherenece"){
            questionCategorytype = "Adherence"
        }else{
            questionCategorytype = "Reminder"
        }

            console.log(questionCategorytype)
        let requestconfiguredPageDetails = {
            "communityId": UUID,
            //"userId": communityData.userId
        }

        let requestconfiguredPageDetails1 = {
            "communityId": UUID,
            "languageId": 1,
            "questionCategory": modeltype,
            "subType": "Notification",
            "fetchType": "Dashboard"
            //"userId": communityData.userId
        }

        let requestconfiguredPageDetails2 = {
            "communityId": UUID,
            "languageId": null,
            "questionCategory":modeltype,
            "subType": "Initialization",
            "fetchType": "Dashboard"
            //"userId": communityData.userId
        }

        console.log(requestconfiguredPageDetails2)
        let regimentlist= {
            "communityId":UUID
        }
        const pageconfiguredPageDetails = API.post(getCalenderRemaindersForUser, requestconfiguredPageDetails);
        const pageconfiguredPageDetails1 = API.post(getCommunityCategoryQuestions, requestconfiguredPageDetails1);
        const tableDataretrival = API.post(getMasterMedicineList)
        const list = API.post(getRegimentList);
        const retrieverelist = API.post(getRegimentsByCommunityId,regimentlist)
        const pageconfiguredPageDetails2 = API.post(getCommunityCategoryQuestions,requestconfiguredPageDetails2)
        Promise.all([pageconfiguredPageDetails, pageconfiguredPageDetails1,tableDataretrival,list,retrieverelist,pageconfiguredPageDetails2])
            .then(([value, value1,value2,regimentlistdata,reglist,initquestion]) => {
                setisLoading(false);
                
                console.log(value1)
                if(initquestion.status == 200 && initquestion.data.data.questionList.length != 0){
                    //setintiquestionsave(initquestion.data.data)
                    let oQuestion = {}, bMandatory = false, bIsValidation = false;
                    initquestion.data.data.questionList.forEach(({ languageId, question, questionId, type, title, id, optionMap, colorMap, isMandatory, isValidation }) => {
                        // console.log(colorMap)
                        // console.log(id)
                        let aOptions = [];
                        let aColor = [];
                        for (let o in optionMap) {
                            aOptions.push(optionMap[o]);
                            aColor.push('');
                        }
                        for (let o in colorMap) {
                            // aColor.push(colorMap[o]);
                            aColor[o*1 - 1] = colorMap[o];
                        }
                        oQuestion[languageId] = {
                            title,
                            name: title,
                            id: id,
                            questionId: questionId,
                            type: { value: type, label: type },
                            nominals: aOptions,
                            colors: aColor
                        }
                        bMandatory = isMandatory;
                        bIsValidation = isValidation;
                    });

                    console.log(oQuestion)
                    setQuestionDataInt(oQuestion)
                }else{
                    setQuestionDataInt({})
                }
                 
                 if(regimentlistdata.data.status == 200){
                var regimentdata = regimentlistdata.data.data;
                 let tempregimentarr = []
                 regimentdata.map((i,v) => {
                    var regobj = {}
                    regobj.value = i.id;
                    regobj.label = i.regimenName;
                    tempregimentarr.push(regobj)
                 })
                 setregimentdropdwnopt(tempregimentarr)
                }

                 if(reglist.data.status == 200){
                    console.log(reglist)
                    var regsetlist = reglist.data.data
                    let tempregsetlistarr = []
                    regsetlist.map((i,v) => {
                       var regobj = {}
                       regobj.value = i.regimenId;
                       regobj.label = i.regimenName;
                       tempregsetlistarr.push(regobj)
                    })
                   
                    setregimentoptchange(tempregsetlistarr)
                 }
                
                 
                 if(value2.data.status == 200){
                     console.log(value2.data.data)
                     setproducts(value2.data.data)
                 }

                   console.log(value1.data.data)
                    if(value1.data.status == 200 && value1.data.data.questionList.length != 0){
                        var questionListData = { questionList: [value1.data.data.questionList[0]] }
                        setquestionList([questionListData]);
                        setcurrentQuestionId(value1.data.data.questionList[0].questionId)
                    }else{
                        setquestionList([]);
                        setcurrentQuestionId()
                    }
                  
               
                

                if (value.data.data != null) {
                    setsubmitFlag(false)
                    setsubmitFlag1(true)
                    var data = value.data;
                    //console.log(data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].remainderSet) value1
                    setidforUpdateData(data.data.id)
                    setstartDate(new Date(data.data.startDate));
                    setendDate(new Date(data.data.endDate));
                    setreminderValue(data.data.remainderType);
                    setimgPath(data.data.remainderIcon);
                    setColors(data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].remainderColor);
                    pagebaseddropdown({ label: data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].remainderSet, value: data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].remainderSet })
                    setremainderSetData({ label: data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].remainderSet, value: data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].remainderSet })
                    setfreqValue(data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].frequencyRemainderSet)
                    setreminderValueFor(data.data.remainderFor)
                    console.log(data.data.remainderOption)
                    setreminderValueOptionsTemp(data.data.remainderOption)
                    setinputFields(data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].frequencyRemainderSet)
                 
                    if (data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].remainderOption == null) {
                        setshowTextbox(false);
                        setshowAccordionBox(true);
                        setshowTextboxValue('No')
                    } else {
                        setshowTextbox(true);
                        setshowAccordionBox(false);
                        setshowTextboxValue('Yes')
                    }

                    if (data.data.remainderType == "Pre-defined") {
                        setshowDates(true)
                    } else {
                        setshowDates(false)
                    }

                    let tempFlag = itervalflag.slice();


                    var tempdata = data.data.userCalenderRemainderInfoList.userCalenderRemainderInfo[0].frequencyRemainderSet.map((value, index) => {
                        //console.log(itervalflag[index])
                        var obj = { e: {}, index }
                        obj.e.label = value.remainderSetForIntervalSelection;
                        obj.e.value = value.remainderSetForIntervalSelection;
                        dispatchValue(obj, index)
                        if (itervalflag[index] == undefined) {
                            itervalflag[index] = {
                                flag: "",
                                flag1: "",
                                index: "",
                            }

                        }
                      //  console.log(value)
                        // console.log(index)
                        if (value.remainderSetForIntervalSelection == "Day") {
                            value.intervalSectionList = []
                            tempFlag[index] = {
                                flag: false,
                                flag1: false,
                                index: index,
                            }
                        } else if (value.remainderSetForRemainderType == "Thrice" || (value.remainderSetForIntervalSelection == "Week" && value.remainderSetForIntervalSelection == "Month")) {
                            tempFlag[index] = {
                                flag: true,
                                flag1: true,
                                index: index,
                            }


                        } else if (value.remainderSetForRemainderType == "Twice" || (value.remainderSetForIntervalSelection == "Week" && value.remainderSetForIntervalSelection == "Month")) {
                            tempFlag[index] = {
                                flag: true,
                                flag1: false,
                                index: index,
                            }
                            // console.log(tempFlag)

                        } else {
                            tempFlag[index] = {
                                flag: false,
                                flag1: false,
                                index: index,
                            }
                        }







                    })

                    setitervalflag(tempFlag)
                } else {
                    setisLoading(false);
                    setsubmitFlag(true);
                    setsubmitFlag1(false)
                }
            }).catch(e => {
                setisLoading(false);
                console.log(e)
            })
    }

   
    const handleProductChange = (e,index) => {
        setproductbasevalue(index)
        if(index == "Ormalin"){
            setproductbase(true)
            setmodeltype('Reminder')
            
        }else{
            setproductbase(false)
            setmodeltype('Adherence')
             
        }

       
    }

    useEffect(() => {
        configuredPageDetails()
    },[modeltype])

    const handleChange = (e, index) => {
        // console.log(e.target)
        // console.log(index)
        if (index == "Pre-defined") {
            setinputFields([{
                remainderSetNumber: "",
                remainderSetForTimeConfiguration: "",
                remainderSetForRemainderType: "",
                remainderSetForIntervalSelection: ""
            }])
            setshowDates(true);
        } else {
            setinputFields([])
            setshowDates(false);
        }
        setreminderValue(index)
    }

    const handleChangeType = (e, index) => {
        //  console.log(e.target)
        //  console.log(index)
        if (index == "Yes") {
            setshowTextbox(true);
            setshowAccordionBox(false)
            questionList[0].questionList[0].name = null;
            questionList[0].questionList[0].optionMap = null;
            questionList[0].questionList[0].name = null;
            questionList[0].questionList[0].type = null;
        } else {
            setreminderValueOptionsTemp()
            setshowTextbox(false);
            setshowAccordionBox(true)
        }

        setshowTextboxValue(index)
    }

    const handleAddInput = () => {
        setinputList([...inputList, { textdesc: '', textcolor: '' }]);
    }

    const pagebaseddropdown = (e) => {
        // console.log(e)
        setremainderSet(e.value);
        setremainderSetData({ label: e.value, value: e.value });
        if (e.value == "Once") {
            setisFlagonce(true);
            setisFlagtwice(false);
            setisFlagthrice(false);
        } else if (e.value == "Twice") {
            setisFlagonce(true);
            setisFlagtwice(true);
            setisFlagthrice(false);
        } else if (e.value == "Thrice") {
            setisFlagonce(true);
            setisFlagtwice(true);
            setisFlagthrice(true);
        }
    }

    const submitfunction = () => {
        let oRequest = {
            "communityId": UUID,
            "userId": communityData.userId,
            "remainderType": reminderValue,
            "remainderOptionResponse": "",
            "remainderOption": reminderValueOptionsTemp,
            "remainderFor": reminderValueFor,
            "remainderIcon": imgPath,
            "remainderColor": colors[0],
            "userCalenderRemainderInfoList": {
                "userCalenderRemainderInfo": [
                    {
                        "frequencyRemainderSet": inputFields,
                    }

                ]
            }
        }

        const pageconfigure = API.post(addCalenderRemainderForUser, oRequest);
        Promise.all([pageconfigure])
            .then(([data]) => {
                console.log(data)
                if (data.status == 200) {
                    successWarning(t('Filter applied / Your filter has been applied'), '');
                    // window.location.reload();
                    configuredPageDetails();
                    setisLoading(false);
                } else {
                    showErrorMessage(t('All fields are mandatory.'), t('Please check all fields before submitting.'),() =>{
                        setisLoading(false);
                    });
                }
                // 
            }).catch(e => {
                showAlert();
                console.log(e)
            })
    }

    const submit = () => {
        // console.log(freqValue)
        // console.log(reminderValueOptions)
        console.log(inputFields)
        var breaksubmit = false;
        inputFields.map(function (x, i) {
            console.log(x.intervalSectionList)
            console.log(i)
            if((x.remainderSetForRemainderType == "Twice" || x.remainderSetForRemainderType == "Thrice") &&  (x.remainderSetForIntervalSelection == "Week" || x.remainderSetForIntervalSelection == "Month") ){
                console.log(x.intervalSectionList[0].intervalDays)
                console.log(x.intervalSectionList[0].intervalDescription)
                
                x.intervalSectionList.map((answer, i) => { 
                    console.log(answer.intervalDays)
                    if(answer.intervalDays == null && answer.intervalDescription == ""){
                        showErrorMessage(t('All fields are mandatory.'), t('Please fill the Gap Interval Section before submitting.'),() =>{
                           setisLoading(false);
                       });
                       breaksubmit = true;
                   }
                })

            }
         
                
            
            
  })

        breaksubmit == false ?  submitfunction() : console.log(true);
        
        setisLoading(true);
       
    };

    const updatefunction = () => {
        let oRequest = {
            "calenderQuestionRegistrationInfo": [
                {
                    "questionId": currentQuestionId
                }
            ],
            "id": idforUpdateData,
            "communityId": UUID,
            "userId": communityData.userId,
            "remainderType": reminderValue,
            "remainderOptionResponse": "",
            "remainderOption": reminderValueOptionsTemp,
            "remainderIcon": imgPath,
            "remainderFor": reminderValueFor,
            "remainderColor": colors,
            "userCalenderRemainderInfoList": {
                "userCalenderRemainderInfo": [
                    {
                        "frequencyRemainderSet": inputFields,
                    }

                ]
            }
        }

        const pageconfigure = API.post(updateCalenderRemainderForUser, oRequest);
        Promise.all([pageconfigure])
            .then(([data]) => {
                console.log(data)
                if (data.status == 200) {
                    successWarning(t('Filter applied / Your filter has been applied'), '');
                    // window.location.reload();
                    configuredPageDetails();
                    setisLoading(false);
                } else {
                    showErrorMessage(t('All fields are mandatory.'), t('Please check all fields before submitting.'),() =>{
                        setisLoading(false);
                    });
                }
            }).catch(e => {
                setisLoading(false);
                showAlert();
                // console.log(e)
            })
    }
    
    const update = () => {
        setisLoading(true);
        let breakdefault = false;
        inputFields.map(function (x, i) {
            console.log(x.intervalSectionList)
            console.log(i)
            if((x.remainderSetForRemainderType == "Twice" || x.remainderSetForRemainderType == "Thrice") &&  (x.remainderSetForIntervalSelection == "Week" || x.remainderSetForIntervalSelection == "Month") ){
                console.log(x.intervalSectionList[0].intervalDays)
                console.log(x.intervalSectionList[0].intervalDescription)
                
                x.intervalSectionList.map((answer, i) => { 
                    console.log(answer.intervalDays)
                    if(answer.intervalDays == null && answer.intervalDescription == ""){
                        showErrorMessage(t('All fields are mandatory.'), t('Please fill the Gap Interval Section before submitting.'),() =>{
                           setisLoading(false);
                       });
                       breakdefault = true;
                   }
                })

            }
            
  })
        console.log(breakdefault)
        breakdefault == false ?  updatefunction() : console.log(true);
      
    };

    const freq1Function1 = (e,  value) => {
        console.log(e)
        console.log(value)
        setregimentoptchange(e)
}

const freq1Function = (e, index, value) => {
    let temparray = inputFields.slice();
    if (temparray[index].intervalSectionList == null || temparray[index] == undefined) {
        temparray[index] = {
            remainderSetNumber: "",
            remainderSetForTimeConfiguration: "",
            remainderSetForRemainderType: "",
            remainderSetForIntervalSelection: "",
            intervalSectionList: [{
                intervalDays: "",
                intervalDescription: ""
            }, {
                intervalDays: "",
                intervalDescription: ""
            }]

        }
    }

    let tempFlag = itervalflag.slice();
    if (itervalflag[index] == undefined) {
        itervalflag[index] = {
            flag: "",
            flag1: "",
            index: "",
        }
    }



    if (value == "remainderSetNumber") {
        temparray[index].remainderSetNumber = e.value;
    } else if (value == "remainderSetForTimeConfiguration") {
        temparray[index].remainderSetForTimeConfiguration = e.label;
    } else if (value == "remainderSetForRemainderType") {
        temparray[index].remainderSetForRemainderType = e.label;
    } else if (value == "remainderSetForIntervalSelection") {
        temparray[index].remainderSetForIntervalSelection = e.label;
    } else if (value == "intervalconfig1") {
        //  console.log(temparray[index].intervalSectionList)

        temparray[index].intervalSectionList[0].intervalDays = e.label;

    } else if (value == "intervalconfig2") {
        console.log(temparray[index].intervalSectionList[0].intervalDays)
        if ((temparray[index].intervalSectionList[0].intervalDays + e.label) <= 7 && (temparray[index].remainderSetForRemainderType == "Thrice" && temparray[index].remainderSetForIntervalSelection == "Week")) {
            temparray[index].intervalSectionList[1].intervalDays = e.label;
        }
        else if ((temparray[index].intervalSectionList[0].intervalDays + e.label) <= 31 && (temparray[index].remainderSetForRemainderType == "Thrice" && temparray[index].remainderSetForIntervalSelection == "Month")) {
            temparray[index].intervalSectionList[1].intervalDays = e.label;
        } else if ((temparray[index].intervalSectionList[0].intervalDays + e.label) >= 7 && temparray[index].remainderSetForIntervalSelection == "Week") {
            showErrorMessage("", t('Week consist of 7 days. Both intervals must be less than 7 days.'))
        } else if ((temparray[index].intervalSectionList[0].intervalDays + e.label) >= 31 && temparray[index].remainderSetForIntervalSelection == "Month") {
            showErrorMessage("", t('Month consist of maxmimum of 31 days. Both intervals must be less than 31 days.'))
        }

    } else if (value == "decription1") {
        temparray[index].intervalSectionList[0].intervalDescription = e.target.value;
    } else if (value == "decription2") {
        temparray[index].intervalSectionList[1].intervalDescription = e.target.value;
    }
    //console.log(temparray)
    setinputFields(temparray)

    if (temparray[index].remainderSetForIntervalSelection == "Day" || (temparray[index].remainderSetForIntervalSelection == "Week" && temparray[index].remainderSetForRemainderType == "Once") || (temparray[index].remainderSetForIntervalSelection == "Month" && temparray[index].remainderSetForRemainderType == "Once")) {
        tempFlag[index] = {
            flag: false,
            flag1: false,
            index: index,
        }
    } else if ((temparray[index].remainderSetForRemainderType == "Twice" && temparray[index].remainderSetForIntervalSelection == "Week") || (temparray[index].remainderSetForRemainderType == "Twice" && temparray[index].remainderSetForIntervalSelection == "Month")) {

        tempFlag[index] = {
            flag: true,
            flag1: false,
            index: index,
        }
    } else if ((temparray[index].remainderSetForRemainderType == "Thrice" && temparray[index].remainderSetForIntervalSelection == "Week") || (temparray[index].remainderSetForRemainderType == "Thrice" && temparray[index].remainderSetForIntervalSelection == "Month")) {
        tempFlag[index] = {
            flag: true,
            flag1: true,
            index: index,
        }
    }
    setitervalflag(tempFlag)





}

    // console.log(itervalflag)

    const reminderOptions = (e, index, value) => {
        let temparray = reminderValueOptions;
        if (temparray[index] == undefined) {
            temparray[index] = {
                remaindertext: "", remaindercolor: ""
            }
        }

        if (value == "remaindertext") {
            temparray[index].remaindertext.slice()
            temparray[index].remaindertext = e.target.value
        } else if (value == "remaindercolor") {
            temparray[index].remaindercolor = e.label
        }
        setreminderValueOptions(temparray)
        setreminderValueOptionsTemp(temparray[index].remaindertext)
    }

    const reminderForText = (e) => {
        setreminderValueFor(e.target.value)
    }

    const changeImgHandler = ({ target }, p_type) => {
        //setLoading(true);
        let oRequest = {
            communityid: UUID,
        },
            oFile = target.files[0];
        API.post(getDashboardConfigurationByCommunityId, oRequest)
            .then(({ data }) => {
                //  console.log(data);
                let oCommData = data.data;
                if (oFile) {
                    let cloundName = oCommData.cloudinaryCloudName,
                        cloundPreset = oCommData.cloudinaryPreset;

                    const dataForm = new FormData();
                    dataForm.append("upload_preset", cloundPreset);
                    dataForm.append("file", oFile);
                    CloudinaryService.post(`/${cloundName}/upload`, dataForm)
                        .then(({ data }) => {
                            setimgPath(data.secure_url)
                        })
                        .catch((error) => {
                            // setLoading(false);
                        });
                } else {
                    //  setLoading(false);
                }
            })
            .catch((error) => {
                // setLoading(false);
            });
    };

    //start//
    useEffect(() => {
        loadQuestions();
        setproductbasevalue('Treatment adherenece')
        setproductbase(false)
    }, [UUID, languageId]);

    useEffect(() => {
        if (currentQuestion) {
            toggleQuestionModal();
        }
    }, [currentQuestion])
    useEffect(() => {
        if (ParentcurrentQuestion) {
            toggleDependantModal();
        }
    }, [ParentcurrentQuestion])

    const toggleQuestionModal = () => {
        console.log(currentQuestion, "currentQuestion")
        if (addQuestionModal) {
            if (!isEdit) {
                setcurrentQuestion(null);
            }
        }
        setaddQuestionModal(prev => !prev);
    }

    const toggleDependantModal = () => {
        if (addDepQuestionModal) {
            setparentNode(null);
            setParentcurrentQuestion(null);
            setcurrentDpendantQuestion(null);
        }
        setaddDepQuestionModal(prev => !prev);
    }

    const resetPage = () => {
        setquestionList([]);
        setcurrentQuestion(null);
        setparentNode(null);
        setParentcurrentQuestion(null);
        setcurrentDpendantQuestion(null);
    }

    const loadQuestions = () => {
        let oRequest = {
            communityId: UUID,
            languageId: languageId
        }
        /* API.post(getRegistrationQuestionsForDashboard,oRequest).then(({data}) =>{
             console.log(data);
             setquestionList(data.data ? data.data : []);
            // setLoading(false);
         }).catch(e =>{
            // setLoading(false);
             console.log(e)
         })*/
    }

    console.log(productbasevalue)
    const addQuestion = (p_data, p_isMandatory, p_isValidation) => {
        //   console.log(p_data,p_isMandatory,p_isValidation);
        //  setLoading(true);
        let aQuestionData = []
        for (let l in p_data) {
            let nominals = p_data[l].nominals ? p_data[l].nominals : [], oMap = {}, oColor = {};
            nominals.forEach((e, index) => {
                oMap[`${index + 1}`] = e;
            });
            let colorValue = p_data[l].colors ? p_data[l].colors : []
            colorValue.forEach((e, index) => {
                oColor[`${index + 1}`] = e;
            });

            var questionCategorytype = ""
            if(productbasevalue == "Ormalin"){
                questionCategorytype = "Reminder"
            }else{
                questionCategorytype = "Adherence"
            }
            aQuestionData.push({
                //  id: 1,
                //languageId: 1,
                // questionId: 1,
                // sequenceId: 1,
                // dependentQuestionsList:[],
                description: p_data[l].title,
                isActive: true,
                isMandatory: p_isMandatory,
                isValidation: p_isValidation,
                languageId: l,
                optionMap: oMap,
                colorMap: oColor,
                name: p_data[l].name,
                questionName:p_data[l].name,
                question: p_data[l].name,
                title: p_data[l].title,
                type: p_data[l].type.value,
                questionCategory: modeltype,
                subType: "Notification",
                // validations:[]
            })
        }
        let oRequest = {
            communityId: UUID,
            questionList: aQuestionData
        }

            console.log(aQuestionData)
            console.log(oRequest)
        var obj = {
            communityId: UUID,
            languageId: 1,
            questionList: []
        }
        obj.questionList = [aQuestionData[0]]

        //var datatemp = JSON.parse(`{"communityId":"87853cf35173ae650eca36b1f0375d6c","languageId":1,"questionList":[{"id":29,"questionId":14,"title":"Test Question11","description":"Test Question11","question":"Test Question","name":"Test Question","type":"text","optionMap":{},"isValidation":false,"validations":[],"isMandatory":false,"isActive":true,"languageId":1,"sequenceId":1,"dependentQuestionsList":[]}]}`)
        //  console.log(obj)
        setquestionList([obj])
        //  console.log(questionList)
        // loadQuestions();

        API.post(addCommunityQuestionsBasedOnCategory, oRequest).then((res) => {
            // console.log(res);
            successWarning(t('Filter applied / Your filter has been applied'), '');
            //window.location.reload();
            // resetPage();
            // loadQuestions();
        })
            .catch((err) => {
                showAlert()
                // setLoading(false);
            });
        toggleQuestionModal();
    }

    const onEditQuestion = (evt, p_data) => {
        evt.stopPropagation();
        // console.log(p_data);
        var obj = {
            "description": p_data.description != undefined ? p_data.description : p_data.name,
            "isActive": true,
            "isMandatory": false,
            "isValidation": false,
            "languageId": "1",
            //"id":p_data.id,
            "id": p_data.questionId,
            "name": p_data.description != undefined ? p_data.description : p_data.name,
            "optionMap": p_data.optionMap,
            "question": p_data.questionName != undefined ? p_data.questionName : p_data.name,
            "title": p_data.title != undefined ? p_data.title : p_data.name,
            "type": p_data.questionType != undefined ? p_data.questionType : p_data.type,
            "colorMap": p_data.colorMap
        }

        getCalenderRemainderQuestion(UUID, p_data.questionId)
    }

    const getCalenderRemainderQuestion = (uuid, questionId) => {
        let oRequest = {
            communityId: uuid,
            languageId: 1,
            questionId: questionId
        }

            console.log(oRequest)
        API.post(getCommunityCategoryQuestionsById, oRequest).then(({ data }) => {
            console.log( data.data)
            let aData = data.data ? data.data : [];
            setIdEdit(true)
            setcurrentQuestion(aData);
        }).catch(e => {
            // console.log(e);
        });
    }

    const editQuestion = (p_data, p_isMandatory, p_isValidation) => {
        let quesId = 0;
        let aQuestionData = [];
        for (let l in p_data) {
            let nominals = p_data[l].nominals ? p_data[l].nominals : [], oMap = {}, oColor = {};
            nominals.forEach((e, index) => {
                oMap[`${index + 1}`] = e;
            });
            let colorValue = p_data[l].colors ? p_data[l].colors : []
            colorValue.forEach((e, index) => {
                oColor[`${index + 1}`] = e;
            });

            quesId = p_data[l].questionId;
            var questionCategorytype = ""
            if(productbasevalue == "Ormalin"){
                questionCategorytype = "Reminder"
            }else{
                questionCategorytype = "Adherence"
            }
            aQuestionData.push({
                dependentQuestionsList: [],
                id: currentQuestionId,
                description: p_data[l].title,
                isActive: true,
                isMandatory: p_isMandatory,
                isValidation: p_isValidation,
                languageId: l,
                optionMap: oMap,
                colorMap: oColor,
                questionName:p_data[l].name,
                name: p_data[l].name,
                question: p_data[l].name,
                questionId: p_data[l].questionId,
                title: p_data[l].title,
                type: p_data[l].type.value,
                validations: [],
                questionCategory: modeltype,
                subType: "Notification",
            })
        }

        let oRequest = {
            communityId: UUID,
            questionList: aQuestionData
        }
        var obj = {
            communityId: UUID,
           // languageId: 1,
            questionList: []
        }
        obj.questionList = [aQuestionData[0]]
        setquestionList([obj])
        console.log(oRequest)
        API.post(editCommunityQuestionByCategory, oRequest).then((res) => {
            successWarning(t('Filter applied / Your filter has been applied'), '');
        })
            .catch((err) => {
                showAlert()
            });
        toggleQuestionModal();
    }

    const onEditDepQuestion = (evt, p_data, p_parent) => {
        evt.stopPropagation();
        // setLoading(true);
        let oRequest = {
            communityId: UUID,
            questionId: p_data.questionId,
            subQuestionId: p_data.subQuestionId
        }
       
    }

    const editDepQuestion = (p_data, p_isMandatory, p_isValidation) => {
        // setLoading(true);
        let aQuestionData = []
        for (let l in p_data) {
            let nominals = p_data[l].nominals ? p_data[l].nominals : [], oMap = {};
            nominals.forEach((e, index) => {
                oMap[`${index + 1}`] = e;
            });
            aQuestionData.push({
                childQuestionList: [],
                description: p_data[l].title,
                isActive: true,
                isMandatory: p_isMandatory,
                isValidation: p_isValidation,
                languageId: l,
                optionMap: oMap,
                name: p_data[l].name,
                question: p_data[l].name,
                title: p_data[l].title,
                type: p_data[l].type.value,
                selectedOption: p_data[l].dependant ? p_data[l].dependant.value * 1 : '',
                validations: []
            })
        }
        let oRequest = {
            communityId: UUID,
            dependentQuestionsList: aQuestionData,
            questionId: currentDpendantQuestion[0].questionId,
            subQuestionId: currentDpendantQuestion[0].subquestionId,
            dependentSubQuestionId: ParentcurrentQuestion[0].subquestionId
        }
        /* API.post(editRegistrationDependentQuestions, oRequest).then((res) => {
             console.log(res);
             resetPage();
             loadQuestions();
         })
         .catch((err) => {
            // setLoading(false);
         });*/
        toggleDependantModal();
    }

    const onAddDepQuestion = (evt, p_data, p_isNested) => {
        evt.stopPropagation();
        // setLoading(true);
        setparentNode({ ...p_data, isNested: !!p_isNested });
        let oRequest = {
            communityId: UUID,
            questionId: p_data.questionId,
            subQuestionId: p_data.subQuestionId
        }
        /* API.post(getRegistrationQuestionsById,oRequest).then(({data}) =>{
             let aData = data.data ? data.data : []; 
             setParentcurrentQuestion(aData);
            // setLoading(false);
         }).catch(e =>{
             console.log(e);
         });*/

    }


    const handleActivation = (evt, p_data, p_isDep) => {
        evt.stopPropagation();
        //console.log(evt,p_data,p_isDep);
        //setLoading(true);
        let oRequest = {
            communityId: UUID,
            isActive: !p_data.isActive,
            languageId: languageId,
        }, sURL = '';
        if (p_isDep) {
            oRequest.subQuestionId = p_data.subQuestionId;
            sURL = inactiveRegistrationDependentQuestion
        } else {
            oRequest.questionId = p_data.id;
            sURL = inactiveRegistrationQuestion
        }
        API.post(sURL, oRequest).then(({ data }) => {
            resetPage();
            loadQuestions();
        }).catch(e => {
            //setLoading(false);
        })

    }

    const onMoveQuestion = (evt, p_data, p_parent, p_from, p_to) => {
        evt.stopPropagation();
        let aFinalList = [];
        if (!p_parent) {
            aFinalList = questionList.map(({ questionList }) => questionList[0]);
        } else {
            aFinalList = p_parent.dependentQuestionsList
        }
        let aQuestion = aFinalList.slice(),
            nLen = aQuestion.length,
            nTarget = p_to === -1 ? nLen - 1 : p_to > nLen - 1 ? 0 : p_to;
        if (aQuestion.length !== 1) {
            // setLoading(true);
            let oNode = aQuestion.splice(p_from, 1)[0];
            aQuestion.splice(nTarget, 0, oNode);
            let oRequest = {
                communityId: UUID,
                questionId: p_parent ? p_data.questionId : 0,
                registrationQuestionSequenceList: aQuestion.map(({ questionId, subQuestionId }, index) => {
                    return {
                        questionId: subQuestionId ? subQuestionId : questionId,
                        sequenceId: index + 1
                    }
                }),
                subQuestionId: p_parent && p_parent.subQuestionId ? p_parent.subQuestionId : null
            };
            // console.log(oRequest);
            API.post(rearrangeRegistrationQuestions, oRequest).then(({ data }) => {
                resetPage();
                loadQuestions();
            }).catch(e => {
                //setLoading(false);
            })
        }
    }

    const renderAccordion = (p_questionList, p_isDep, p_parent) => {
        //console.log(p_questionList, "p_questionList")
        let oAccord = p_questionList.map((e, index) => {
            let questionList, questionId, id, name, title, dependentQuestionsList, oQues, isActive = true, oParent = null;
            if (!p_isDep) {
                questionList = e.questionList;
                //  console.log(questionList)
                id = questionList[0].questionId;
                // questionid = questionList[0].questionid;
                name = questionList[0].questionName != undefined ? questionList[0].questionName : questionList[0].name;
                title = questionList[0].description != undefined ? questionList[0].description : questionList[0].questionName;
                dependentQuestionsList = questionList[0].dependentQuestionsList;
                isActive = questionList[0].isActive;
                oQues = questionList[0];
                oParent = questionList[0]
            } else {
                id = e.id;
                name = e.name;
                title = e.title;
                dependentQuestionsList = e.dependentQuestionsList;
                oQues = e;
                isActive = e.isActive;
                oParent = e
            }

            //console.log(oQues, "oQues")
            return (
                <Card key={id}>
                    <Accordion.Toggle
                        as={Card.Header}
                        eventKey={1}
                        // onClick={e => console.log('onClick')}
                        data-id={1}
                    >
                        {title || name}
                        <div className="float-right">
                            <button
                                className="btn btn-sm btn-custom bg-transparent mx-1"
                                type="button"
                                title={t("Edit Question")}
                                onClick={(evt) => {
                                    if (p_isDep) {
                                        // console.log(1)
                                        onEditDepQuestion(evt, oQues, p_parent)
                                    } else {
                                        // console.log(evt)
                                        // console.log(oQues)
                                        onEditQuestion(evt, oQues)
                                    }

                                }}
                            >
                                <i className="fa fa-pencil-alt"></i>
                            </button>



                        </div>

                    </Accordion.Toggle>
                    <Accordion.Collapse eventKey={1} data-id={1}>
                        <Card.Body>
                            {
                                dependentQuestionsList &&
                                dependentQuestionsList.length > 0 &&
                                renderAccordion(dependentQuestionsList, true, oParent)
                            }
                        </Card.Body>
                    </Accordion.Collapse>
                </Card>
            )
        });
        return <Accordion key={0}>{oAccord}</Accordion>;
    }

    const handleAddfiled = () => {
        setinputFieldsss([...inputFieldsss, {
             
        }])
    }

    const handleAddtreatmentconfig = () => {
        settreamentconfig([...treamentconfig, {
             
        }])
    }

    const handleRemovetreatmentconfig = () => {
        settreamentconfig([...treamentconfig, {
             
        }])
    }


    const handleAddfileds = () => {
        setinputFields([...inputFields, {
            remainderSetNumber: "Select calendar",
            remainderSetForTimeConfiguration: "Select number",
            remainderSetForRemainderType: "Select number",
            remainderSetForIntervalSelection: "Select calendar"
        }])
    }

    const handleRemovefileds = (index) => {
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

     

   

    const sendDataToParent = (e, index, value) => { // the callback. Use a better name
        console.log(index);
        console.log(e)
        console.log(value)
        let temparray = treamentconfig.slice();
        if ( temparray[index] == undefined) {
            temparray[index] = 
                
                 {
                    medicinesname: "",
                    medicinestype: "",
                    daysformedicine:""
                }

            
        }

       



        if (value == "medicinesname") {
            temparray[index].medicinesname = e.value;
        } else if (value == "medicinestype") {
            temparray[index].medicinestype = e.value;
        } else if (value == "daysformedicine") {
            temparray[index].daysformedicine = e.target.value;
        } 

        console.log(temparray)
        settreamentconfig(temparray)
      };

      const activatemodel = () => {

        var regimentsubmit = []
          regimentoptchange.map((i,v) => {
              console.log(i,v)
              var obj = {};
              obj.regimenId = i.value;
              obj.regimenName = i.label;
              regimentsubmit.push(obj)
          })
          console.log(regimentsubmit)
          var oRequest = {
            "communityId": UUID,
            "isactive": true,
            "regimenLinkingList": regimentsubmit
          }
          console.log(oRequest)
          

        const pageconfigure = API.post(mapRegimentCommunity, oRequest);
        Promise.all([pageconfigure])
            .then(([data]) => {
                console.log(data)
                if (data.status == 200) {
                    successWarning(t('Filter applied / Your filter has been applied'), '');
                    // window.location.reload();
                    configuredPageDetails();
                    setisLoading(false);
                } else {
                    showErrorMessage(t('All fields are mandatory.'), t('Please check all fields before submitting.'),() =>{
                        setisLoading(false);
                    });
                }
                // 
            }).catch(e => {
                showAlert();
                console.log(e)
            })

      }

      const saveintialquestion = (p_data) => {
        console.log(p_data)

      /*  var oRequest = 
            {
                "communityId": UUID,
                "questionList": [
                    {
                        "languageId": languageId,
                        "title": e,
                        "description": e,
                        "questionName": e,
                        "questionType": "text",
                        "questionCategory": "Adherence",
                        "subType": "Initialization",
                        "optionMap": {
                        
                        },
                        "colorMap": {
                          
                        },
                        "isActive": true
                      }
                ]
              
        }*/

        let aQuestionData = []
        for (let l in p_data) {
            let nominals = p_data[l].nominals ? p_data[l].nominals : [], oMap = {}, oColor = {};
             
            let colorValue = p_data[l].colors ? p_data[l].colors : []
            
            aQuestionData.push({
                //  id: 1,
                //languageId: 1,
                // questionId: 1,
                // sequenceId: 1,
                // dependentQuestionsList:[],
                description: p_data[l].title,
                isActive: true,
                isMandatory: null,
                isValidation: null,
                languageId: l,
                optionMap: oMap,
                colorMap: oColor,
                name: p_data[l].title,
                question: p_data[l].title,
                title: p_data[l].title,
                type: "text",
                questionCategory: modeltype,
                subType: "Initialization",
                // validations:[]
            })
        }
        let oRequest = {
            communityId: UUID,
            questionList: aQuestionData
        }
        console.log(oRequest)
        API.post(addCommunityQuestionsBasedOnCategory, oRequest).then((res) => {
                console.log(res);
            successWarning(t('Filter applied / Your filter has been applied'), '');
            configuredPageDetails()
            //window.location.reload();
            // resetPage();
            // loadQuestions();
        })
            .catch((err) => {
                showAlert()
                // setLoading(false);
            });
      }

      const updateintialquestion = (p_data) => {
        console.log(p_data)
        let quesId = 0;
        let aQuestionData = [];
        for (let l in p_data) {
            let nominals = p_data[l].nominals ? p_data[l].nominals : [], oMap = {}, oColor = {};
           
            let colorValue = p_data[l].colors ? p_data[l].colors : []
          

            quesId = p_data[l].questionId;
            aQuestionData.push({
                dependentQuestionsList: [],
                id: p_data[l].questionId,
                description: p_data[l].title,
                isActive: true,
                isMandatory:null,
                isValidation: null,
                languageId: l,
                optionMap: oMap,
                colorMap: oColor,
                name: p_data[l].title,
                question: p_data[l].title,
                questionId: p_data[l].questionId,
                title: p_data[l].title,
                type: "text",
                validations: [],
                questionCategory: modeltype,
                subType: "Initialization",
            })
        }

        let oRequest = {
            communityId: UUID,
            questionList: aQuestionData
        }
        console.log(oRequest)

       API.post(editCommunityQuestionByCategory, oRequest).then((res) => {
            successWarning(t('Filter applied / Your filter has been applied'), '');
            configuredPageDetails()
        })
            .catch((err) => {
                showAlert()
            });
      }

      const reminderOptionsave = (e,index,value) => {
          var temparray = intiquestionsave.questionList.slice();
          console.log(temparray,index)
          if(temparray.length == 0 || temparray == undefined || temparray == null){
              temparray[index] = {
                  questionName:""}
          }

        if(value == "remaindertext"){

            temparray[index].questionName = e.target.value;
        }
         
          console.log(temparray)
          setintiquestionsave(temparray)

      }

      const handleInputChange = (p_val, p_name, p_id) => {
        console.log(p_val, p_name, p_id)
        console.log(QuestionDataInt)
        let oData = { ...QuestionDataInt };
        if (!oData[p_id]) {
            oData[p_id] = {}
        }
        oData[p_id][p_name] = p_val;
        console.log(oData)
        setQuestionDataInt(oData);
    }

      console.log(QuestionDataInt)
      
      
     // console.log(intiquestionsave.questionList[0].questionName)
    return (
        <>
         <Loader isLoading={isloading} />
        <Container className="mx-0 text-white">
        <Row className="my-12">
            <Col className="text-white" sm="12">
                <Card>
                    <Card.Header>{t('Select Model')}</Card.Header>
                    <Card.Body>
                        <Row>
                            <Col sm={6}>
                            <Form.Check type="radio" id={`radio~1`} custom>
                        <Form.Check.Input type="radio" checked={productbasevalue == t("Treatment adherenece")} name="probased" onChange={e => handleProductChange(e, t('Treatment adherenece'))} />
                        <Form.Check.Label>{t('Treatment Aherenece')}</Form.Check.Label>
                        </Form.Check>
                            </Col>
                            <Col sm={6}>
                            <Form.Check type="radio" id={`radio`} custom>
                                    <Form.Check.Input type="radio" name="probased" checked={productbasevalue == t("Ormalin")} onChange={e => handleProductChange(e, t('Ormalin'))} />
                                    <Form.Check.Label>{t('General Reminder')}</Form.Check.Label>
                                </Form.Check>
                            </Col>
                        </Row>
                        
                        
                    </Card.Body>
                </Card>
            </Col>
        </Row>
        {productbase && (
                <Container>
                
                <Row className="my-12 hide">
                    <Col className="text-white" sm="12">
                        <Card>
                            <Card.Header>{t('Select Time period')}</Card.Header>
                            <Card.Body>
                                <label className="hide">{t('Select Time period')}</label>
                                <Form.Check type="radio" id={`radio`} custom>
                                    <Form.Check.Input type="radio" name="checkbased" checked={reminderValue == t("Pre-defined")} onChange={e => handleChange(e, t('Pre-defined'))} />
                                    <Form.Check.Label>{t('Pre-defined')}</Form.Check.Label>
                                </Form.Check>
                                <Form.Check type="radio" id={`radio~1`} custom>
                                    <Form.Check.Input type="radio" checked={reminderValue == t("User-specific")} name="checkbased" onChange={e => handleChange(e, t('User-specific'))} />
                                    <Form.Check.Label>{t('User-specific')}</Form.Check.Label>
                                </Form.Check>
                            </Card.Body>
                        </Card>


                    </Col>
                </Row>
                <Row>
                    <Col>
                        <Card>
                            <Card.Header>{t('Reminder - Name')}</Card.Header>
                            <Card.Body className="pb-0">

                                <Row>
                                    <Col sm={6}>
                                        <label className="control-label">{t("Reminder name")}</label>
                                        <input
                                            type="text"
                                            name="name"
                                            placeholder={t('Enter reminder name')}
                                            className="form-control"
                                            id="reminder_name"
                                            onChange={e => reminderForText(e)}
                                            value={reminderValueFor}
                                        />
                                    </Col>
                                    <Col sm={6}>
                                        <label className="control-label">{t("Reminder icon")}</label>
                                        <input type="file"
                                            name="logo"
                                            className="communityLogo_fileupload form-control-file"
                                            accept=".jpg, .jpeg, .png"
                                            onChange={e => changeImgHandler(e, 'logo')}
                                        // value={{value:imgPath}}
                                        //value={imgPath}
                                        />
                                        <div className="col-lg-6 logoThumbnails text-right my-2">
                                            <img
                                                alt=""
                                                src={imgPath}
                                                className="img-responsive noImage"

                                            />
                                        </div>

                                    </Col>

                                </Row>

                                <Row>
                                    <Col sm="12" className="my-2">
                                        <hr className="text-white border-top" />
                                    </Col>
                                </Row>
                                <Row>

                                    {inputFields.map((inputfield, index) => (
                                        <Col sm="12" className="my-2">
                                            <Card className="text-left">
                                                <Card.Header>{t('Set Reminder')}</Card.Header>

                                                <div key={index}>
                                                    <Card.Body className="pb-0">
                                                        <Row className="mt-0">
                                                            <Col sm={4}>
                                                                <label className="control-label">{t("I would like to set reminder for")}</label>
                                                                <Row>
                                                                    <Col sm={6}>
                                                                        <Form.Group className="mb-0">
                                                                            <Form.Label className="hide">{t('Select Number')}</Form.Label>
                                                                            <Select
                                                                                isMulti={false}
                                                                                name="reminder1"
                                                                                value={inputFields != "" && inputFields[index] != undefined ? { label: inputFields[index].remainderSetNumber, value: inputFields[index].remainderSetNumber } : {}}
                                                                                options={numberList}
                                                                                onChange={e => freq1Function(e, index, t("remainderSetNumber"))}
                                                                            />
                                                                        </Form.Group>
                                                                    </Col>
                                                                    <Col sm={6}>
                                                                        <Form.Group className="mb-0">
                                                                            <Form.Label className="hide">{t('Select Calendar')}</Form.Label>
                                                                            <Select
                                                                                isMulti={false}
                                                                                name="reminder"
                                                                                placeholder={t('Select Calendar')}
                                                                                options={calendarOptions}
                                                                                onChange={e => { dispatch(e); freq1Function(e, index, t("remainderSetForTimeConfiguration")) }}
                                                                                value={inputFields != "" && inputFields[index] != undefined ? { label: inputFields[index].remainderSetForTimeConfiguration, value: inputFields[index].remainderSetForTimeConfiguration } : {}}

                                                                            />
                                                                        </Form.Group>
                                                                    </Col>

                                                                </Row>


                                                            </Col>
                                                            <Col sm={4}>
                                                                <label className="control-label">{t("To remind me")}</label>
                                                                <Form.Group className="mb-0">
                                                                    <Form.Label className="hide">{t('Select Number')}</Form.Label>
                                                                    <Select
                                                                        isMulti={false}
                                                                        name="reminder1"
                                                                        value={inputFields != "" && inputFields[index] != undefined ? { label: inputFields[index].remainderSetForRemainderType, value: inputFields[index].remainderSetForRemainderType } : {}}

                                                                        options={channelList}
                                                                        onChange={e => { dispatchValue({ e, index }); freq1Function(e, index, t("remainderSetForRemainderType")) }}
                                                                    />
                                                                </Form.Group>
                                                            </Col>

                                                            <Col sm={4}>
                                                                <label className="control-label">{t("In a")}</label>
                                                                <Form.Group className="mb-0">
                                                                    <Form.Label className="hide">{t('Select Calendar')}</Form.Label>
                                                                    <Select
                                                                        isMulti={false}
                                                                        name="reminder1"
                                                                        value={inputFields != "" && inputFields[index] != undefined ? { label: inputFields[index].remainderSetForIntervalSelection, value: inputFields[index].remainderSetForIntervalSelection } : {}}

                                                                        options={calendarOptions}
                                                                        onChange={e => { dispatchValue({ e, index }); freq1Function(e, index, t("remainderSetForIntervalSelection")) }}
                                                                    />
                                                                </Form.Group>
                                                            </Col>
                                                        </Row>
                                                        <Row className="mt-4">

                                                            <Col sm={6}>
                                                                {itervalflag[index] != undefined && itervalflag[index].flag == true ?
                                                                    <Card className="text-left">
                                                                        <Card.Header>{t('Gap between 1st & 2nd Interval')}</Card.Header>
                                                                        <Card.Body>

                                                                            <Card.Text>
                                                                                <Row className="mt-0">
                                                                                    <Col sm={6}>
                                                                                        <label className="control-label">{t("Interval")}</label>
                                                                                        <Row>

                                                                                            <Col sm={12}>
                                                                                                {itervalflag[index] != undefined && itervalflag[index].flag == true ?
                                                                                                    <Form.Group className="mb-0">



                                                                                                        <Select
                                                                                                            isMulti={false}
                                                                                                            name="reminder1"
                                                                                                            options={numberList1}
                                                                                                            onChange={e => freq1Function(e, index, t("intervalconfig1"))}
                                                                                                            value={inputFields != "" && inputFields[index].intervalSectionList != undefined && inputFields[index].intervalSectionList.length != 0 ? { label: inputFields[index].intervalSectionList[0].intervalDays, value: inputFields[index].intervalSectionList[0].intervalDays } : {}}
                                                                                                        />
                                                                                                    </Form.Group>
                                                                                                    : ""
                                                                                                }
                                                                                            </Col>
                                                                                        </Row>
                                                                                    </Col>
                                                                                    <Col sm={6}>
                                                                                        <label className="control-label">{t("Description")}</label>

                                                                                        <Row>
                                                                                            <Col sm={12}>

                                                                                                <input
                                                                                                    type="text"
                                                                                                    name="name"
                                                                                                    placeholder={t('Enter description')}
                                                                                                    className="form-control"
                                                                                                    id="community_name"
                                                                                                    onChange={e => freq1Function(e, index, t("decription1"))}
                                                                                                    value={inputFields != "" && inputFields[index].intervalSectionList != undefined && inputFields[index].intervalSectionList.length != 0 ? inputFields[index].intervalSectionList[0].intervalDescription : ""}

                                                                                                />

                                                                                            </Col>

                                                                                        </Row>

                                                                                    </Col>

                                                                                </Row>
                                                                            </Card.Text>

                                                                        </Card.Body>

                                                                    </Card>
                                                                    : ""
                                                                }
                                                            </Col>
                                                            <Col sm={6}>
                                                                {itervalflag[index] != undefined && itervalflag[index].flag1 == true ?
                                                                    <Card className="text-left">
                                                                        <Card.Header>{t('Gap between 2nd & 3rd Interval')}</Card.Header>
                                                                        <Card.Body>

                                                                            <Card.Text>
                                                                                <Row className="mt-0">
                                                                                    <Col sm={6}>
                                                                                        <label className="control-label">{t("Interval")}</label>
                                                                                        <Row>

                                                                                            <Col sm={12}>

                                                                                                <Form.Group className="mb-0">

                                                                                                    <Select
                                                                                                        isMulti={false}
                                                                                                        name="reminder1"
                                                                                                        options={numberList1}
                                                                                                        onChange={e => freq1Function(e, index, t("intervalconfig2"))}
                                                                                                        value={inputFields != "" && inputFields[index].intervalSectionList != undefined && inputFields[index].intervalSectionList.length != 0 ? { label: inputFields[index].intervalSectionList[1].intervalDays, value: inputFields[index].intervalSectionList[1].intervalDays } : {}}
                                                                                                    />
                                                                                                </Form.Group>

                                                                                            </Col>
                                                                                        </Row>
                                                                                    </Col>
                                                                                    <Col sm={6}>
                                                                                        <label className="control-label">{t("Description")}</label>
                                                                                        <Row>
                                                                                            <Col sm={12}>

                                                                                                <input
                                                                                                    type="text"
                                                                                                    name="name"
                                                                                                    placeholder={t('Enter description')}
                                                                                                    className="form-control"
                                                                                                    id="community_name"
                                                                                                    onChange={e => freq1Function(e, index, t("decription2"))}
                                                                                                    value={inputFields != "" && inputFields[index].intervalSectionList != undefined && inputFields[index].intervalSectionList.length != 0 ? inputFields[index].intervalSectionList[1].intervalDescription : ""}

                                                                                                />

                                                                                            </Col>

                                                                                        </Row>
                                                                                    </Col>
                                                                                </Row>
                                                                            </Card.Text>

                                                                        </Card.Body>

                                                                    </Card>
                                                                    : ""
                                                                }
                                                            </Col>
                                                        </Row>

                                                    </Card.Body>
                                                    <Card.Footer className="text-muted">
                                                        <Row className="text-left mt-0">
                                                            <Col sm="12" className="my-0">

                                                                {inputFields.length !== 0 && (<button className="btn btn-primary text-white mr-3" onClick={() => { handleAddfileds() }}>{t('Add')}</button>)}
                                                                {inputFields.length - 1 !== index && (<button className="btn btn-danger text-white " onClick={() => handleRemovefileds(index)}>{t('Remove')}</button>)}
                                                            </Col>
                                                        </Row>
                                                    </Card.Footer>
                                                </div>

                                            </Card>
                                        </Col>
                                    ))}

                                </Row>




                            </Card.Body>
                        </Card>
                    </Col>
                </Row>

                <Row className="my-12">
                    <Col sm="12" className="">
                        <Card>
                            <Card.Header>{t('Reminder Questionnaire')}</Card.Header>
                            <Card.Body>
                                <Row className="my-12">
                                    <Col sm="12" className="my-6">
                                        <label className="control-label">{t("Initial question: What is the initial question that you would ask the user to enter the initial date?")}</label>
                                    </Col>
                                    {languageList.map((languageName, languageId, locale ) => (
                                        
                                        <Col sm="3" className="my-6">
                                             <label className="control-label">{languageName.languageName}</label>
                                        <input
                                            type="text"
                                            name="name"
                                            placeholder={t('Enter description text')}
                                            className="form-control"
                                            onChange={({ target }) => handleInputChange(target.value, 'title', languageName.languageId)}
                                            value={QuestionDataInt[languageName.languageId] ? QuestionDataInt[languageName.languageId].title : ''}
                                            //onChange={e => reminderOptionsave(e, 0, t('remaindertext'))}
                                           // value={intiquestionsave.length != 0 && intiquestionsave.questionList.length != 0 ? intiquestionsave.questionList[0].questionName : "" }
                                        />
                                        </Col>
                                    ))}
                                   { /* <Col sm="3" className="my-6">
                                        
                                        <input
                                            type="text"
                                            name="name"
                                            placeholder="Enter description text"
                                            className="form-control"
                                            onChange={e => reminderOptions(e, 0, t('remaindertext'))}
                                            value={reminderValueOptionsTemp}
                                        />
                                       
                                    </Col>
                                    */ }
                                     <Col sm="12" className="text-center mt-4">
                                    {Object.keys(QuestionDataInt).length != 0 && QuestionDataInt[languageId].questionId != undefined ? <Button variant="primary" onClick={e => updateintialquestion(QuestionDataInt)}>{t('Update')}</Button> : <Button variant="primary" onClick={e => saveintialquestion(QuestionDataInt)}>{t('Save')}</Button> }
                                    </Col>
                                    <Col sm="12" className="my-12">
                                        <hr className="text-white border-top" />
                                    </Col>
                                    <Col sm="12" className="my-6">
                                        <label className="control-label">{t("What is the question that you would ask the user to setup his daily/weekly/monthly reminder?")}</label>
                                    </Col>
                                    <Col sm="3" className="my-6">
                                        {
                                            addQuestionModal &&
                                            <AddQuestionModal
                                                isOpen={addQuestionModal}
                                                toggleModal={toggleQuestionModal}
                                                addQuestion={addQuestion}
                                                currentQuestion={currentQuestion}
                                                editQuestion={editQuestion}
                                            />
                                        }
                                        <Row>
                                            <Col sm="12" className="text-right my-3">
                                                {questionList.length == 0 ?
                                                    <Button variant="primary" onClick={toggleQuestionModal}>{t('Add Question')}</Button> : ''
                                                }
                                            </Col>
                                            <Col>
                                                {
                                                    questionList.length > 0 ? renderAccordion(questionList) :
                                                        <div className="my-2 text-white">
                                                            <strong>{t('Questions not found')}</strong>
                                                        </div>
                                                }
                                            </Col>
                                        </Row>
                                    </Col>

                                </Row>
                            </Card.Body>
                            <Card.Footer className="bg-transparent text-center border-top-blue">
                                {submitFlag && (
                                    <Button variant="primary" onClick={e => submit()}>{t('Submit')}</Button>
                                )}

                                {submitFlag1 && (

                                    <Button variant="primary" onClick={e => update()}>{t('Update')}</Button>
                                )}
                            </Card.Footer>
                        </Card>
                    </Col>
                </Row>
                
               </Container>
               )}
        {productbase == false && (
        <Container>
            <Row className="my-12">
                <Col className="text-white" sm="12">
                    <Accordion defaultActiveKey="0">
                    <Card>
                        <Accordion.Toggle as={Card.Header} eventKey="0">Define Medicines</Accordion.Toggle>
                            <Accordion.Collapse eventKey="0">
                                <Card.Body>
                                    <Row>
                                        <Col>
                                            <BootstrapTable selectRow={ selectRow } search={ true } data={products} cellEdit={ cellEdit } options={ options }  insertRow >
                                                <TableHeaderColumn dataField='id' isKey autoValue={true} hidden>Id</TableHeaderColumn>
                                                <TableHeaderColumn dataField='medicineName' editable={true}>Medicine name</TableHeaderColumn>
                                                <TableHeaderColumn dataField='technicalName'>Technical Name</TableHeaderColumn>
                                                <TableHeaderColumn dataField='unit'>Units (ml/mg)</TableHeaderColumn>
                                                <TableHeaderColumn dataField='quantity'>Quantity</TableHeaderColumn>
                                                <TableHeaderColumn dataField='companyName'>Manufacture</TableHeaderColumn>
                                                <TableHeaderColumn dataField='medicineType'>Medicine type</TableHeaderColumn>
                                            </BootstrapTable>
                                        </Col>
                                    </Row>
                                </Card.Body>
                        </Accordion.Collapse>
                    </Card>
                    <Card>
                        <Accordion.Toggle as={Card.Header} eventKey="1">Define Treatments</Accordion.Toggle>
                            <Accordion.Collapse eventKey="1">
                                <Card.Body>
                                    <Row>
                                        <Col>
                                        <Card className="text-left">
                                        <Card.Header>{t('Treatment Configuration ')}</Card.Header>
                                            <Card.Body className="pb-0  mb-5">
                                            <Bootstraptabledata productsdata={products}/>
                                                </Card.Body>
                                                </Card>
                                        </Col>
                                        
                                       
                                    <Col>
                                    <Card className="text-left">
                                        <Card.Header>{t('Regimen')}</Card.Header>
                                            <Card.Body className="pb-0  mb-5">
                                                <UserDetailModal />
                                                
                                                </Card.Body>
                                            
                                                </Card>
                                                </Col>
                                                </Row>
                                            </Card.Body>
                                            
                                            </Accordion.Collapse>
                                            
                                            </Card>
                                            <Card>
                                                <Accordion.Toggle as={Card.Header} eventKey="2">
                                                Intiate/Treatment Reminders
                                                </Accordion.Toggle>
                                                <Accordion.Collapse eventKey="2">
                                                <Card.Body>
                                                    <Row>
                                                        <Col sm={12}>
                                                            <label className="control-label">{t("Intiate Models")}</label>
                                                            <Form.Group className="mb-0">
                                                                <Select
                                                                isMulti={true}
                                                                name="reminder1"
                                                                options={regimentdropdwnopt}
                                                                onChange={e => { freq1Function1(e,t("regimentvalue")) }}
                                                                value={regimentoptchange != undefined ? regimentoptchange : ''}
                                                                
                                                                />
                                                            </Form.Group>
                                                        </Col>
                                                        <Col sm="12" className="my-12">
                                        <hr className="text-white border-top" />
                                    </Col>
                                                        <Col sm="12" className="my-6">
                                        <label className="control-label">{t("Initial question: What is the initial question that you would ask the user to enter the initial date?")}</label>
                                        
                                    </Col>
                                     

                                   
                                    {languageList.map((languageName, languageId, locale ) => (
                                        
                                        <Col sm="3" className="my-6">
                                             <label className="control-label">{languageName.languageName}</label>
                                        <input
                                            type="text"
                                            name="name"
                                            placeholder={t('Enter description text')}
                                            className="form-control"
                                            onChange={({ target }) => handleInputChange(target.value, 'title', languageName.languageId)}
                                            value={QuestionDataInt[languageName.languageId] ? QuestionDataInt[languageName.languageId].title : ''}
                                            //onChange={e => reminderOptionsave(e, 0, t('remaindertext'))}
                                           // value={intiquestionsave.length != 0 && intiquestionsave.questionList.length != 0 ? intiquestionsave.questionList[0].questionName : "" }
                                        />
                                        </Col>
                                    ))}
                                    
                                    <Col sm="12" className="text-center mt-4">
                                    {Object.keys(QuestionDataInt).length != 0  && QuestionDataInt[languageId].questionId != undefined ? <Button variant="primary" onClick={e => updateintialquestion(QuestionDataInt)}>{t('Update')}</Button> : <Button variant="primary" onClick={e => saveintialquestion(QuestionDataInt)}>{t('Save')}</Button> }
                                    </Col>
                                    <Col sm="12" className="my-12">
                                        <hr className="text-white border-top" />
                                    </Col>
                                                        <Col sm="12" className="mt-2">
                                                            <label className="control-label">{t("What is the question that you would ask the user to setup his daily/weekly/monthly reminder?")}</label>
                                                        </Col>
                                                        <Col sm="3" className="">
                                                            { addQuestionModal &&
                                                                <AddQuestionModal
                                                                isOpen={addQuestionModal}
                                                                toggleModal={toggleQuestionModal}
                                                                addQuestion={addQuestion}
                                                                currentQuestion={currentQuestion}
                                                                editQuestion={editQuestion}
                                                                />
                                                            }
                                                     <Row>
                                                        <Col sm="12" className="text-right">
                                                            {questionList.length == 0 ?
                                                                <Button variant="primary" onClick={toggleQuestionModal}>{t('Add Question')}</Button> : ''
                                                            }
                                                        </Col>
                                                        <Col>
                                                            {
                                                            questionList.length > 0 ? renderAccordion(questionList) :
                                                            <div className="text-white">
                                                                <strong>{t('Questions not found')}</strong>
                                                            </div>
                                                            }
                                                        </Col>
                                                    </Row>
                                                </Col>
                                            </Row>
                                        </Card.Body>
                                    </Accordion.Collapse>
                                    </Card>
                                </Accordion>
                        </Col>
                </Row>
                </Container>
                )}
                {productbase == false && (
                <Row className="text-center">
                    <Col>
                    <Col>
                    <Button variant="primary" onClick={activatemodel}>{t('Activate selected model')}</Button>
                    </Col>
                    </Col>
                </Row>
                )}
            </Container>
            
        </>
    );
};

const mapStateToProps = ({ communityData, appState, selectedLang }) => {
    // console.log(communityData)
    return {
        UUID: communityData.communityId ? communityData.communityId : null,
        communityData: communityData,
        appState: appState,
        languageId: selectedLang.languageId,
        languageList: communityData.communityLanguageLinking ? communityData.communityLanguageLinking : []
    };
};

export default connect(mapStateToProps, { reloadPage })(GetconfigureCalendar);
