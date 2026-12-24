import React, { useState, useEffect } from 'react';
import { connect } from "react-redux";
import { ListGroup, Card, Button, Row, Col } from 'react-bootstrap';
import { useTranslation } from 'react-i18next';
import Loader from "../../../components/loaders/loader";
import * as URL from "../../../services/urls";
import API from "../../../services";
import RegistrationModal from './RegistrationModal';
import {
    Dropdown,
    DropdownToggle,
    DropdownMenu,
    DropdownItem,
  } from "reactstrap";
import { successWarning,successAlert } from "../../../components/core/errorhandling";

const Registrationform = ({ communityData, content }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [contentData, setContentData] = useState(null);
    const [questionList, setQuestionList] = useState([])
    const [modal, setModal] = useState(false);
    const [currentNode, setCurrentnode] = useState(null);
    const [isEdit, setIsEdit] = useState(false);
    const [reloadPage, setReloadPage] = useState(false);
    const [isLangDropdownOpen, setisLangDropdownOpen] = useState(false);
    const [selectedLang, setselectedLang] = useState(
        communityData.communityLanguageLinking[0]
    );
    const [defaultLanguage,setdefaultLanguage] = useState(communityData.communityLanguageLinking.filter(e => e.isDefault)[0]);
    const [isSliderDropdownOpen,setisSliderDropdownOpen] = useState(false);
    const [selectedSliderView, setSliderView] = useState([]);
    const [defaultSliderView,setdefaultSliderView] = useState([]);
  
    useEffect(() => {
        let oRequest = {
            communityId: communityData.communityId,
          },oDefaultRequest = {
            communityId: communityData.communityId,
          },

          oMap = API.post(URL.getMasterViewTypeList, oRequest),
          oTrend = API.post(URL.getcontentListByCommunityId, oDefaultRequest);
            Promise.all([oMap, oTrend])
          .then(([casestats, mapData]) => {
            setSliderView(casestats.data.data)
            var defaultview = mapData.data.data.contentTypeList.filter(e => e.contentId == content.contentId);
           // console.log(casestats.data.data)
            if(defaultview[0].viewType != null){
                setdefaultSliderView(defaultview[0].viewType);
            }else{
                setdefaultSliderView(casestats.data.data[0].viewType);
            }
            
          })
          .catch((e) => {
            setLoading(false);
          });

    },[communityData]);
    
    useEffect(() => {
        if (defaultLanguage.languageId === selectedLang.languageId) {
            setContentData(null);
            setQuestionList([]);
            setLoading(true);
            loadContentForDashboard();
        }
    }, [communityData, content, defaultLanguage, selectedLang, reloadPage]);

    useEffect(() => {
        if (defaultLanguage.languageId !== selectedLang.languageId) {
            setContentData(null);
            setQuestionList([]);
            setLoading(true);
            let oRequest = {
                contentId: content.contentId,
                parentId: 0,
                communityId: communityData.communityId,
                languageId: selectedLang.languageId,
            };
            API.put(URL.checkIfChildPresent, oRequest).then(({ data }) => {
                let nId = data.data
                if (nId) {
                    loadContentForDashboard();
                } else {
                    successWarning(
                        'Copy',
                        t("Do you want to copy the default language information?"),
                        (willDelete) => {
                            if (willDelete) {
                                copyContentToAnotherLang();
                            } else {
                                setLoading(false);
                            }
                        }
                    );
                }
            })
                .catch((e) => {
                    setLoading(false);
                });
        }
    }, [selectedLang, reloadPage]);

    const copyContentToAnotherLang = () => {
        let oRequest = {
            communityId: communityData.communityId,
            contentType: content.contentType,
            defaultLanguageId: defaultLanguage.languageId,
            targetLanguageId: selectedLang.languageId
        }
        API.post(URL.copyContentToAnotherLanguage, oRequest).then(({ data }) => {
            loadContentForDashboard();
        })
            .catch((e) => {
                setLoading(false);
            });
    }

    const loadContentForDashboard = () => {
        let oRequest = {
            communityId: communityData.communityId,
            contentId: content.contentId,
            languageId: selectedLang.languageId
        }
        API.post(URL.getContentForDashboard, oRequest).then(({ data }) => {
            let oCont = data.data,
                aList = oCont ? oCont.contentList[0].questionList : [];
            setContentData(oCont);

            setQuestionList(aList);
            setLoading(false);
        }).catch((e) => {
            setLoading(false);
        });
    }

    const onEditClick = (e, p_node) => {
        setCurrentnode(p_node);
        setIsEdit(true);
        toggleModal();
    }

    const renderListofQuestions = () => {
        let oList = (
            <ListGroup>
                {
                    questionList.map((e, _ind) => {
                        let { questionName } = e;
                        return (
                            <ListGroup.Item key={_ind} as={Card.Header} className="my-2">
                                {questionName}
                                <div className="float-right">
                                    <button
                                        className="btn btn-sm btn-custom bg-transparent"
                                        type="button"
                                        title="Edit question"
                                        onClick={(evt) =>
                                            onEditClick(evt, e)
                                        }
                                    >
                                        <i className="fa fa-pencil-alt"></i>
                                    </button>
                                </div>
                            </ListGroup.Item>
                        )

                    })
                }
            </ListGroup>
        )
        return oList;
    }

    const toggleModal = () => {
        if (modal) {
            setCurrentnode(null);
            setIsEdit(false);
        }
        setModal((prev) => !prev);
    };

    const handleModal = (p_data) => {
        setLoading(true);
        if (!isEdit && !contentData) {
            addInformation(p_data);
        } else {
            editInformation(p_data);
        }
        toggleModal();
    };

    const addInformation = (p_data) => {
        let aQuestionList = [...questionList, { ...p_data, dependentQuestion: null }],
            oRequest = {
                childs: [],
                communityId: communityData.communityId,
                contentId: content.contentId,
                contentList: [
                    { questionList: aQuestionList }
                ],
                contentName: content.contentName,
                contentType: content.contentType,
                isactive: true,
                // copyToOtherLanguages: true,
                languageId: selectedLang.languageId,
                parentId: 0,
            }

        API.post(URL.addContentFromDashboard, oRequest).then(({ data }) => {
            setReloadPage((prev) => !prev);
        })
            .catch((e) => {
                setLoading(false);
            });
    }

    const editInformation = (p_data) => {
        let { id, contentId, parentId, contentName } = contentData,
            aQuestionList = [...questionList], aFinal = [];
        if (currentNode) {
            aQuestionList.forEach(element => {
                let sId = element.questionId;
                if (currentNode.questionId === sId) {
                    element = {
                        ...element,
                        ...p_data
                    }
                }
                aFinal.push(element);
            });
        } else {
            aFinal = [...aQuestionList, { ...p_data, dependentQuestion: null }]
        }
        let oRequest = {
            id: id,
            communityId: communityData.communityId,
            contentId: contentId,
            parentId: parentId,
            contentName: contentName,
            contentList: [
                { questionList: aFinal }
            ],
            hasChild: false,
            contentType: content.contentType,
            childs: [],
            languageId: selectedLang.languageId,
        }
        if (currentNode) {
            API.put(URL.updateContentFromDashboard, oRequest).then(({ data }) => {
                setReloadPage((prev) => !prev);
            })
                .catch((e) => {
                    setLoading(false);
                });
        } else {
            oRequest.copyToOtherLanguages = true;
            API.post(URL.addContentFromDashboard, oRequest).then(({ data }) => {
                setReloadPage((prev) => !prev);
            })
                .catch((e) => {
                    setLoading(false);
                });
        }

    }

    const addQuestion = () => {
        toggleModal();
    }

    const selectedSliderViewOption = (data) => {
        setdefaultSliderView(data.viewType)
        let oRequest = {
            "communityId": communityData.communityId,
            "contentId": content.contentId,
            "viewId": data.viewId,
            "viewType": data.viewType
        }
        API.post(URL.getdefineViewTypeForContentList, oRequest).then(({ data }) => {
            successAlert('View type changed successfully',()=>{
                setReloadPage((prev) => !prev);
            });
        })
        .catch((e) => {
          setLoading(false);
        });
         
    } 

    return (
        <>
            <Loader isLoading={loading} />
            <Row className="my-2 bgwhite">
                <Col>
                    <Dropdown
                        
                        isOpen={isLangDropdownOpen}
                        toggle={() => setisLangDropdownOpen((prev) => !prev)}
                    >
                        <DropdownToggle caret outline color="light">
                            {selectedLang.languageName}
                        </DropdownToggle>
                        <DropdownMenu>
                            {communityData.communityLanguageLinking.map((ele, ind) => (
                                <DropdownItem
                                    key={ind}
                                    onClick={(e) => setselectedLang(ele)}
                                >
                                    {ele.languageName}
                                </DropdownItem>
                            ))}
                        </DropdownMenu>
                    </Dropdown>
                </Col>
                <Col className="text-right" >

                    {
                        
                          <Dropdown
                          className="d-inline mr-3"
                        isOpen={isSliderDropdownOpen}
                        toggle={() => setisSliderDropdownOpen((prev) => !prev)}
                    >
                        <DropdownToggle caret outline color="light">
                        {defaultSliderView}
                        </DropdownToggle>
                        <DropdownMenu>
                        
                        {
                        selectedSliderView.map((ele, ind) => (
                            <DropdownItem
                            key={ind}
                            onClick={(e) => selectedSliderViewOption(ele)}
                            >
                            {ele.viewType}
                            </DropdownItem>
                        ))}
                        </DropdownMenu>
                    </Dropdown>
                   

                    }
                    {
                        (defaultLanguage.languageId === selectedLang.languageId) && 
                        <Button
                            size="sm"
                            variant="primary"
                            onClick={addQuestion}
                            >
                            {t("Add Question")}
                        </Button>

                    }
                </Col>
                <Col className="text-right hide">
                    {
                        (defaultLanguage.languageId === selectedLang.languageId) &&
                        <Button
                            size="sm"
                            variant="primary"
                            onClick={addQuestion}
                        >
                            {t("Add Question")}
                        </Button>

                    }
                </Col>
            </Row>

            {renderListofQuestions()}
            <>
                {
                    modal && <RegistrationModal
                        isOpen={modal}
                        toggleModal={toggleModal}
                        isEdit={isEdit}
                        currentNode={currentNode}
                        handleModal={handleModal}
                    />
                }
            </>
        </>
    )
}

const mapStateToProps = ({ communityData }) => {
    return { communityData: communityData, languageId: 1 };
};
export default connect(mapStateToProps, null)(Registrationform);
