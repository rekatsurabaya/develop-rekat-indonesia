import React,{useState} from 'react';
import {useTranslation} from 'react-i18next';
import { Button, Form,Row,Col } from "react-bootstrap";
import {
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
} from "reactstrap";
import TextArea from '../../../components/Custom/TextArea';
const BroadCastModal = ({isOpen,handleBroadCastModal,submitBroadCast}) =>{
    const [t] = useTranslation();
    const [caseUpdateReason,setcaseUpdateReason] = useState('')

    return (
        <Modal
            className="casedetailsmodal"
            isOpen={isOpen}
            toggle={handleBroadCastModal}
        >
            <ModalHeader toggle={handleBroadCastModal}>
                {t('Message')}
            </ModalHeader>
            <ModalBody>
            <Form>
                <Form.Group controlId="reason">
                    <Form.Label>
                        {t('Message')}
                    </Form.Label>
                    <TextArea
                        className="form-control"
                        rows="3"
                        onChange={e => setcaseUpdateReason(e.target.value)}
                        value={caseUpdateReason}
                    />
                </Form.Group>
            </Form>
            </ModalBody>
            <ModalFooter>
            <Button
                variant="primary"
                onClick={e => submitBroadCast(caseUpdateReason)}
                disabled={caseUpdateReason === "" && true}
            >
                {t('Broadcast Message')}
            </Button>
            <Button variant="danger" onClick={handleBroadCastModal}>
                {t('Cancel')}
            </Button>
            </ModalFooter>
        </Modal>
    )
}
export default BroadCastModal;
