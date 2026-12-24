import React, { useState, useEffect } from 'react';
import { Modal, ModalBody, ModalHeader, ModalFooter, Dropdown, DropdownToggle, DropdownMenu, DropdownItem } from 'reactstrap';
import { connect } from 'react-redux';
import { Card, Button, Row, Col, Form } from "react-bootstrap";
import { useTranslation } from 'react-i18next'

import template1Connect from '../../assets/images/theme1/template1Connect.png'
import template1Nearme from '../../assets/images/theme1/template1Nearme.png'
import template1ContactTracing from '../../assets/images/theme1/template1ContactTracing.png'
import template1Information from '../../assets/images/theme1/template1Information.png'

import template2Connect from '../../assets/images/theme2/template2Chat.png'
import template2Nearme from '../../assets/images/theme2/template2Nearme.png'
import template2ContactTracing from '../../assets/images/theme2/template2Report.png'
import template2Information from '../../assets/images/theme2/template2Information.png'

import template3Connect from '../../assets/images/theme3/template3Chat.png'
import template3Nearme from '../../assets/images/theme3/template3Nearme.png'
import template3ContactTracing from '../../assets/images/theme3/template3Survey.png'
import template3Information from '../../assets/images/theme3/template3Information.png'

import { Carousel } from 'react-responsive-carousel'
import "react-responsive-carousel/lib/styles/carousel.min.css"; // requires a loader
import '../../assets/css/custom.css';
import '../../assets/css/light_theme.css';

const TemplatePreviewModal = ({ isOpen, currentNode, toggleModal }) => {
    const [t] = useTranslation();
    const [node, setNode] = useState(null)

    useEffect(() => {
        // if (currentNode) {
        //     console.log('currentNode', currentNode.e)
        // }
    }, [])

    return (<>
        <Modal isOpen={isOpen} toggle={toggleModal} size="md" >
            <ModalHeader toggle={toggleModal}>
                {t('Template Preview')}

                <Button 
                    variant="primary" 
                    onClick={toggleModal}
                >
                <i className=" fa fa-window-close "></i>
                </Button>

                
            </ModalHeader>
            <ModalBody>
                <Card className="border-0 text-black">
                    <Card.Body>
                        {currentNode != null && currentNode.e == "template1" &&
                            <Carousel showArrows={true}>
                                <div className="img-main">
                                    <img className="carousel-img img-fluid" src={template1Connect} alt="Template 1 Connect" />
                                </div>
                                <div className="img-main">
                                    <img className="carousel-img img-fluid" src={template1Nearme} alt="Template 1 Connect" />
                                </div>
                                <div className="img-main">
                                    <img className="carousel-img img-fluid" src={template1ContactTracing} alt="Template 1 Connect" />
                                </div>
                                <div className="img-main">
                                    <img className="carousel-img img-fluid" src={template1Information} alt="Template 1 Connect" />
                                </div>
                            </Carousel>}

                        {currentNode != null && currentNode.e == "template2" &&
                            <Carousel showArrows={true}>
                                <div >
                                    <img className="carousel-img img-fluid" src={template2Connect} alt="Template 1 Connect" />
                                </div>
                                <div >
                                    <img className="carousel-img img-fluid" src={template2Nearme} alt="Template 1 Connect" />
                                </div>
                                <div >
                                    <img className="carousel-img img-fluid" src={template2ContactTracing} alt="Template 1 Connect" />
                                </div>
                                <div >
                                    <img className="carousel-img img-fluid" src={template2Information} alt="Template 1 Connect" />
                                </div>
                            </Carousel>}

                        {currentNode != null && currentNode.e == "template3" &&
                            <Carousel showArrows={true}>
                                <div >
                                    <img className="carousel-img img-fluid" src={template3Connect} alt="Template 1 Connect" />
                                </div>
                                <div >
                                    <img className="carousel-img img-fluid" src={template3Nearme} alt="Template 1 Connect" />
                                </div>
                                <div >
                                    <img className="carousel-img img-fluid" src={template3ContactTracing} alt="Template 1 Connect" />
                                </div>
                                <div >
                                    <img className="carousel-img img-fluid" src={template3Information} alt="Template 1 Connect" />
                                </div>
                            </Carousel>}
                    </Card.Body>
                </Card>
            </ModalBody>
            <ModalFooter className="modal-footer">
                <Button variant="danger" onClick={toggleModal}>{t('Close')}</Button>
            </ModalFooter>
        </Modal>
    </>
    )
}

export default connect(null, null)(TemplatePreviewModal);