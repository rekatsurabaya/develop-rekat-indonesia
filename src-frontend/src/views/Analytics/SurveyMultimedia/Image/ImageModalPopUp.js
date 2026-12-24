import React from "react";
import Button from "react-bootstrap/Button";
import Modal from "react-bootstrap/Modal";

function ImageModalPopUp(props) {
  return (
    <div>
      <Modal
        {...props}
        size="lg"
        aria-labelledby="contained-modal-title-vcenter"
        centered
      >
        <Modal.Header>
          <Modal.Title>
            {/* <p class="cardHeader">
              <span>{props.imageData.caseId}</span>
              <span>&#45;</span>
              <span>{props.imageData.imageNumber}</span>
            </p> */}
          </Modal.Title>
          <Button
            variant="primary"
            className="userDetailBtn"
            onClick={props.onHide}
          >
            <i className=" fa fa-window-close color-white "></i>
          </Button>
        </Modal.Header>
        <Modal.Body className="modalBody imageModalBody">
          <img src={`${props.img}`}></img>
        </Modal.Body>
      </Modal>
    </div>
  );
}

export default ImageModalPopUp;
