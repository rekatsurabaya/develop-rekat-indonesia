import React, { useState, useEffect } from 'react';
import { connect } from "react-redux";
import { useTranslation } from 'react-i18next';
import { ListGroup, Card, Button } from 'react-bootstrap';
import {
    Dropdown,
    DropdownToggle,
    DropdownMenu,
    DropdownItem,
} from "reactstrap";
import Loader from "../../../components/loaders/loader";
import * as URL from "../../../services/urls";
import API from "../../../services";
import TourModal from './TourModal';
import { successWarning } from "../../../components/core/errorhandling";
const Tourguide = ({ communityData, content, addText }) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [contentData, setContentData] = useState(null);
    const [modal, setModal] = useState(false);
    const [currentNode, setCurrentnode] = useState(null);
    const [isEdit, setIsEdit] = useState(false);
    const [reloadPage, setReloadPage] = useState(false);
    const [isLangDropdownOpen, setisLangDropdownOpen] = useState(false);
    const [mobilesections, setmobilesections] = useState([]);
    const [selectedLang, setselectedLang] = useState(
        communityData.communityLanguageLinking[0]
    );

    const [defaultLanguage, setdefaultLanguage] = useState(communityData.communityLanguageLinking.filter(e => e.isDefault)[0]);
    const [isActive,setisActive] = useState(content.isactive)
    useEffect(() => {
        if (defaultLanguage.languageId === selectedLang.languageId) {
            setContentData(null);
            setLoading(true);
            loadContentForDashboard();
        }
    }, [communityData, content, defaultLanguage, selectedLang, reloadPage]);

    useEffect(() => {
        if (defaultLanguage.languageId !== selectedLang.languageId) {
            setContentData(null);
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
    }, [content, selectedLang, reloadPage]);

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
        }, oRequestComp = {
            communityId: communityData.communityId
        }, oDashboard = API.post(URL.getContentForDashboard, oRequest),
            oCompList = API.post(URL.getComponentList, oRequestComp)

        Promise.all([oDashboard, oCompList]).then(([{ data }, comp]) => {
            let oCont = data.data,
                oTempComp = comp.data.data || {},
                { componentList } = oTempComp,
                aSections = componentList ? componentList.mobileSections : [],
                aFinalComponents = [];
            const Recursive = (p_data) => {
                p_data.forEach(({ visible, label, childs }) => {
                    if (visible) {
                        aFinalComponents.push(label)
                    } else if (childs && childs.length) {
                        Recursive(childs);
                    }
                })
            }
            Recursive(aSections);
            setmobilesections(aFinalComponents);
            setContentData(oCont);
            setLoading(false);
        }).catch((e) => {
            setLoading(false);
        });
        /* API.post(URL.getContentForDashboard,oRequest).then(({ data }) => {
            let oCont = data.data;
            setContentData(oCont);
            setLoading(false);
        }).catch((e) => {
            setLoading(false);
        }); */
    }

    const onEditClick = (evt, e) => {
        setCurrentnode(e);
        setIsEdit(true);
        toggleModal();
    }

    const handleActivation = (e, p_node) => {
        e.stopPropagation();
        setLoading(true);
        let { contentId, parentId, isactive } = p_node,
            oRequest = {
                communityId: communityData.communityId,
                contentId: contentId,
                isactive: !isactive
            };
        API.put(URL.updateContentListByContentId, oRequest).then(({ data }) => {
            setisActive(!isactive);
            successWarning('Confirmation', 'Successfully updated status.', '', "success")
            setReloadPage((prev) => !prev);
        }).catch(e => {
            console.log(e);
            setLoading(false);
        })
    }

    const renderTos = () => {
        let aContent = contentData ? contentData.contentList : [{title:content.contentName}],
            oList = (
                <ListGroup>
                    {
                        aContent.map((e, _ind) => {

                            let title = t('Tour Guide');
                            return (
                                <ListGroup.Item key={_ind} as={Card.Header} className="my-2">
                                    {title}
                                    <div className="float-right">
                                        <button
                                            className="btn btn-sm btn-custom bg-transparent"
                                            type="button"
                                            title="Edit tos"
                                            onClick={(evt) =>{
                                                if(contentData){
                                                    onEditClick(evt, e)
                                                }else{
                                                    addTos();
                                                }

                                            }}
                                        >
                                            <i className="fa fa-pencil-alt"></i>
                                        </button>
                                        {
                                            contentData ? 
                                            <button
                                                className={`mx-1 btn btn-sm ${contentData.isactive ? 'bg-success' : 'bg-danger'}`}
                                                type="button"
                                                title="Toggle Activation"
                                                onClick={(evt) => handleActivation(evt, contentData)}
                                            >
                                                {contentData.isactive ? t('Active') : t('In Active')}
                                            </button>
                                            :
                                            <button
                                                className={`mx-1 btn btn-sm ${isActive ? 'bg-success' : 'bg-danger'}`}
                                                type="button"
                                                title="Toggle Activation"
                                                onClick={(evt) => handleActivation(evt, content)}
                                            >
                                                {isActive ? t('Active') : t('In Active')}
                                            </button>

                                        }
                                    </div>
                                </ListGroup.Item>
                            )

                        })
                    }
                </ListGroup>
            )
        return oList;
    }

    const addTos = () => {
        toggleModal();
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
        let { title, description, icon, extension } = p_data,
            oRequest = {
                childs: [],
                communityId: communityData.communityId,
                contentId: content.contentId,
                contentList: [{
                    title: title,
                    description: description,
                    icon: icon,
                    extension: extension
                }],
                contentName: content.contentName,
                contentType: content.contentType,
                isactive: true,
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
            { title, description, icon, extension } = p_data;

        let oRequest = {
            id: id,
            communityId: communityData.communityId,
            contentId: contentId,
            parentId: parentId,
            contentName: contentName,
            contentList: [{
                title: title,
                description: description,
                icon: icon,
                extension: extension
            }],
            hasChild: false,
            contentType: content.contentType,
            // copyToOtherLanguages: true,
            childs: [],
            languageId: selectedLang.languageId,
        }
        API.put(URL.updateContentFromDashboard, oRequest).then(({ data }) => {
            setReloadPage((prev) => !prev);
        })
            .catch((e) => {
                setLoading(false);
            });

    }

    return (
        <>
            <Loader isLoading={loading} />
            <div className="text-right my-2">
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
            </div>

            {
                (contentData || true) ?
                    renderTos() :
                    (defaultLanguage.languageId === selectedLang.languageId) && <Button
                        className="my-4"
                        size="sm"
                        variant="primary"
                        onClick={addTos}
                    >
                        {t(addText)}
                    </Button>
            }

            <>
                {
                    modal && <TourModal
                        isOpen={modal}
                        toggleModal={toggleModal}
                        isEdit={isEdit}
                        currentNode={currentNode}
                        handleModal={handleModal}
                        UUID={communityData.communityId}
                        mobilesections={mobilesections}
                    />
                }
            </>
        </>
    )
}

const mapStateToProps = ({ communityData }) => {
    return { communityData: communityData, languageId: 1 };
};
export default connect(mapStateToProps, null)(Tourguide);

