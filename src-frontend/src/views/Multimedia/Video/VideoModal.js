import React from "react";
import Button from "react-bootstrap/Button";
import Modal from "react-bootstrap/Modal";
import ReactPlayer from "react-player";

function VideoModal(props) {
  return (
    <div>
      <Modal
        {...props}
        size="lg"
        aria-labelledby="contained-modal-title-vcenter"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>
            <p class="cardHeader">
              <span>{props.video.title}</span>
              <span>&#45;</span>
              <span>{props.video.videoNumber}</span>
            </p>
          </Modal.Title>
          <Button
            variant="primary"
            className="userDetailBtn"
            onClick={props.onHide}
          >
            <i className=" fa fa-window-close color-white "></i>
          </Button>
        </Modal.Header>
        <Modal.Body className="videoModalBody">
          <ReactPlayer
            //url="https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/360/Big_Buck_Bunny_360_10s_1MB.mp4"
            // url="https://file-examples-com.github.io/uploads/2017/04/file_example_MP4_480_1_5MG.mp4"
            url={props.video.videoSrc}
            playing={false}
            controls={true}
            // volume={null}
            // muted={false}
            width="100%"
            height="100%"
            paddding="10px"
          />
        </Modal.Body>
      </Modal>
    </div>
  );
}

export default VideoModal;
