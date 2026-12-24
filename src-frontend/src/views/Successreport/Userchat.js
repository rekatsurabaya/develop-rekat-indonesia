import React,{useState,useEffect} from 'react'
import {
    Modal,
    ModalHeader,
    ModalBody,
    ModalFooter,
    TabContent,
    TabPane,
    Nav,
    NavItem,
    NavLink
} from "reactstrap";
import { useTranslation } from "react-i18next";
import {connect} from 'react-redux';
import { Container, Button, Row, Col,ListGroup,Card,Accordion,Badge } from "react-bootstrap";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import UserDiscussion from './UserDiscussion';
import { auth , db} from "../../services/firebase";
import {compare} from '../../helper';
import InputComponent from '../../components/Custom/InputComponent';
const Userchat = ({isOpen,toggleModal,communityData}) => {
    const [t] = useTranslation();
    const [loading, setLoading] = useState(true);
    const [userList,setuseList] = useState([]);
    const [searchChat,setsearchChat] =  useState("");
    const [searchList,setsearchList] =  useState([]);
    const [reload,setReload] = useState(true);
    const [selectedNode,setselectedNode] = useState(null)

    useEffect(() =>{
        let oRequest = {
            communityId:communityData.communityId
        }
        API.post(URL.getApplicantByCommunityId,oRequest).then(({data}) =>{
            let aData = data.data ? data.data : [],
                oUsers = [],bFlag = true;
           let i = 0;
           aData.forEach(({userName,id,nickName,fcmId,isactive})=>{
               
                let chatRefId = [id,communityData.userId].sort(function(a,b){
                    return a-b;
                }),
                sChatRoomUrl = `${communityData.communityId}/admin/${chatRefId.join('-')}`;
                db.ref(sChatRoomUrl).on("value", (snapshot) => {
                    i++;
                    let chats = [],nAdminUnread = 0;
                    snapshot.forEach((snap) => {
                        var chatNode = {};
                        chatNode = snap.val();
                        chatNode.key = snap.key;
                        nAdminUnread += chatNode.adminunread
                        chats.push(chatNode);
                    });
                    chats.sort(function (a, b) {
                        return a.timestamp - b.timestamp;
                    });
                    if(bFlag){
                        oUsers.push({
                            value:chats[chats.length - 1] ? chats[chats.length - 1].timestamp : 0,id:id,
                            userName,nickName,fcmId,adminunread:nAdminUnread,isactive:isactive
                        }); 
                    }else{
                        setReload(true);
                        let nIndex = oUsers.findIndex(e => id === e.id);
                        oUsers[nIndex] = {...oUsers[nIndex],value:chats[chats.length - 1] ? chats[chats.length - 1].timestamp : 0,adminunread:0} 
                        setuseList(oUsers.sort(compare));
                        setTimeout(()=>{
                            setReload(false);
                        },10);
                    }
                    if(i === aData.length){
                        setuseList(oUsers.sort(compare));
                        setsearchList(oUsers.sort(compare));
                        setLoading(false);
                        bFlag = false;
                    }
                });

           })
        }).catch(e =>{
            setLoading(false);
        });
    },[]);

    useEffect(() => {
        const delayDebounceFn = setTimeout(() => {
          // Send Axios request here
         var serachlistvalue = userList.filter((val) => {
             
                 if(searchChat == ""){
                     return val
                 }else if(val.id.toString().toLowerCase().includes(searchChat.toString().toLowerCase())){
                     return val
                 }
     
                //return false
     
             })
             setsearchList(serachlistvalue);
        }, 1000)
    
        return () => clearTimeout(delayDebounceFn)
      }, [searchChat])

    const computeAccordion = () =>{
        console.log(userList);
        let aList = searchChat ? searchList : userList, 
            aCards = aList.map(({userName,id,nickName,fcmId,adminunread,isactive}) =>{
            return (
                <Card key={id} className="bg-white">
                    
                    <Accordion.Toggle  as={Card.Header} eventKey={id} className="d-flex justify-content-between">
                        {userName || nickName || id }
                        <small className="float-right">
                            {
                                adminunread > 0 && <Badge className="mx-2" variant="light">{adminunread}</Badge>
                            }
                            <i className="fa fa-comment-dots"></i> 
                        </small>
                    </Accordion.Toggle>
                    <Accordion.Collapse eventKey={id}>
                        <Card.Body>
                            {
                                id === selectedNode && 
                                <UserDiscussion 
                                    senderId={communityData.userId}
                                    userName={userName || ''}
                                    data={{communityId:communityData.communityId,id,fcmId,isactive}}
                                />
                            }
                        </Card.Body>
                    </Accordion.Collapse>
                </Card>
            )
        })
        return aCards;
    }

    const toggleModalChat = () =>{
        if(isOpen){
            setselectedNode(null);
        }
        toggleModal();
    }

    return (
        <>
            <Loader isLoading={loading} />
            <Modal isOpen={isOpen} toggle={toggleModalChat} size="lg">
                <ModalHeader toggle={toggleModalChat}>
                    {t('User Chat')}
                </ModalHeader>
                <ModalBody className="h-400 overflow-auto">
                    <Container>
                        <Row>
                        <Col className="my-2">
                            <InputComponent type="text" placeholder={t('Search here..')} value={searchChat} onChange={(event) => setsearchChat(event.target.value)} style={{color:'black',float:'right'}}/> 
                            </Col>
                        </Row>
                        <Row>
                           
                            <Col className="my-2">
                            
                                
                                {
                                    userList.length > 0 && 
                                    <Accordion onSelect={e => setselectedNode(e)}>
                                        {computeAccordion()}
                                    </Accordion>
                                }
                            </Col>
                        </Row>
                    </Container>
                </ModalBody>
                <ModalFooter>
                    <Button variant="danger" onClick={toggleModalChat}>{t('Close')}</Button>
                </ModalFooter>
            </Modal>
        </>
    )

   
}



const mapStateToProps = ({ communityData}) => {
    return {
        communityData: communityData ? communityData : null,
    };
  };
  
export default connect(mapStateToProps)(Userchat);
