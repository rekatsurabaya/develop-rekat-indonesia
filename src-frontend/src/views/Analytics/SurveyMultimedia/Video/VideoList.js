import React, { useEffect, useState } from "react";
import voice from "../Video/assests/play-button.png";
import { Alert } from "reactstrap";
import VideoModal from "./VideoModal";

function VideoList({ videos }) {
  const [media, setMedia] = useState([]);
  const [modalShow, setModalShow] = useState(false);
  const [modalvideo, setModalvideo] = useState("");

  useEffect(() => {
    setMedia(videos);
  }, [videos]);

  return (
    <div className="surveyvideoWrapper">
      <div className="surveyvideoList">
        {media && media.length > 0 ? (
          media.map((urls) => {
            return (
              <>
                <div
                  class="card surveyvideoCard"
                  onClick={() => {
                    setModalShow(true);
                    setModalvideo(urls);
                  }}
                >
                  <div class="card-body mediaCardBody">
                    <div className="voiceImage">
                      <img src={voice}></img>
                    </div>
                  </div>
                </div>
              </>
            );
          })
        ) : (
          <Alert variant="warning" className="mediaAlert text-center my-3">
            {"Video not available"}
          </Alert>
        )}
      </div>

      <VideoModal
        show={modalShow}
        video={modalvideo}
        onHide={() => setModalShow(false)}
      />
    </div>
  );
}

export default VideoList;
