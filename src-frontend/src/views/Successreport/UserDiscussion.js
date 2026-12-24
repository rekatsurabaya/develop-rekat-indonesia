import React, { useState, useEffect, useRef } from 'react';
import { Button, Form, Row, Col, Card } from 'react-bootstrap';
import { Modal, ModalHeader, ModalBody, ModalFooter } from 'reactstrap';
import { useTranslation } from 'react-i18next';
import moment from 'moment';
import { auth, db } from "../../services/firebase";
import { FcmNotification } from "../../services/fcm";
import { validURL } from '../../helper';
import InputComponent from '../../components/Custom/InputComponent';

const UserDiscussion = ({ data, senderId, userName }) => {
    const [chatModal, setChatModal] = useState(false);
    const [chatText, setChatText] = useState('');
    const [chatRoom, setChatRoom] = useState('');
    const [chatHistory, setChatHistory] = useState([]);
    const [t] = useTranslation();
    const firebaseUser = auth().currentUser;
    const scrollView = useRef();

    useEffect(() => {
        let sChatRoomUrl
        let chatRefId = [data.id, senderId].sort(function (a, b) {
            return a - b;
        });
        sChatRoomUrl = `${data.communityId}/admin/${chatRefId.join('-')}`;
        return () => {
            db.ref(sChatRoomUrl).off("value", chatSnapshot);
        }
    }, [])
    useEffect(() => {
        let sChatRoomUrl = '';
        if (data) {
            let chatRefId = [data.id, senderId].sort(function (a, b) {
                return a - b;
            });
            sChatRoomUrl = `${data.communityId}/admin/${chatRefId.join('-')}`;
            setChatRoom(sChatRoomUrl);
            showDisscussionBoard(sChatRoomUrl)
        }
    }, [data, senderId])

    const scrollDown = () => {
        if (scrollView.current) {
            scrollView.current.scrollIntoView({ behavior: "smooth" });
        }
    }

    useEffect(() => {

        if (chatModal) {
            setTimeout(() => {
                scrollDown();
            }, 100);
        }
    }, [chatModal, chatHistory])

    const chatSnapshot = (snapshot) => {
        let chats = [];
        snapshot.forEach((snap) => {
            var chatNode = {};
            chatNode = snap.val();
            chatNode.key = snap.key;
            chatNode.adminunread = 0;
            db.ref(chatRoom + '/' + chatNode.key).set(chatNode);
            chats.push(chatNode);
        });
        chats.sort(function (a, b) {
            return a.timestamp - b.timestamp;
        });
        setChatHistory(chats);
        scrollDown();
    }

    const showDisscussionBoard = (chatRoom) => {
        if (!chatModal) {
            db.ref(chatRoom).on("value", chatSnapshot);
        }
        setChatModal(prev => !prev);
    }

    const sendChatText = async () => {
        let oChat = {
            content: chatText,
            timestamp: Date.now(),
            fbuid: firebaseUser.uid,
            systemuid: '',
            name: userName,
            avatarurl: '',
            userid: data.id
        },
            sName = userName ? userName : '',
            sFCMID = data.fcmId ? data.fcmId : '',
            oFcmRequest = {
                message: `Message : ${chatText}`,
                name: sName,
                userId: data.id,
                // caseId: data.id,
                fcmId: sFCMID,
                caseStatus: '/layout/adminchat'
            };
        FcmNotification(oFcmRequest);
        await db.ref(chatRoom).push(oChat);
        setChatText('');
    }

    const checkContant = (p_str) => {
        if (validURL(p_str)) {
            return <a href={p_str} style={{ wordBreak: "break-all" }} target="_blank" rel="noopener noreferrer">{p_str}</a>
        }
        return p_str ? p_str : ""
    }
    return (
        <>

            <div className="inbox_chat h-300 px-2 overflow-auto text-dark" style={{ backgroundColor: '#e0dada' }}>
                {
                    chatHistory.map((e, i) => {
                        let sTime = e.timestamp ? moment(e.timestamp).format("MMM Do YYYY, h:mm a") : '';
                        return (
                            firebaseUser.uid === e.fbuid ?
                                <div className="request_chat pb-3" key={`chat_${i}`}>

                                    <div className="chat_content">
                                        <div className="text">{checkContant(e.content)}</div>
                                    </div>
                                    <div className="dateTime"><small> {sTime} </small></div>
                                </div>
                                :
                                <div className="response_chat pb-3" key={`chat_${i}`}>

                                    <div className="chat_content">
                                        <div className="text">{checkContant(e.content)}</div>
                                    </div>
                                    <div className="dateTime"><small> {sTime} </small></div>
                                </div>
                        )
                    })
                }
                <div ref={scrollView}></div>
            </div>
            <div className="sendbtnholder mt-3">
                <Row>
                    <Col lg="11" className="p-0">
                        <Form.Group controlId="formChatText" className="">
                            <InputComponent className="form-control" type="text" placeholder={t('Enter your message here')} value={chatText} onChange={e => setChatText(e.target.value)} />
                        </Form.Group>
                    </Col>
                    <Col lg="1" className="p-0">
                        <Button variant="primary" onClick={sendChatText} disabled={!(chatText && data.isactive)} className="">{t('Send')}</Button>
                    </Col>
                </Row>


            </div>
        </>
    )
}



export default UserDiscussion;
