import React, { useEffect, useState } from "react";
import voice from "../Video/assests/play-button.png";
import { useSelector } from "react-redux";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { Alert } from "reactstrap";
import VideoModal from "./VideoModal";

function VideoList({ tabName }) {
  const [loading, setLoading] = useState("false");
  const [media, setMedia] = useState([]);
  const [modalShow, setModalShow] = useState(false);
  const [modalvideo, setModalvideo] = useState("");

  const UUID = useSelector((state) =>
    state.communityData.communityId ? state.communityData.communityId : null
  );
  const languageId = useSelector((state) =>
    state.selectedLang.languageId ? state.selectedLang.languageId : null
  );

  useEffect(() => {
    getMultiMediaData();
  }, [tabName]);

  let getMultiMediaData = async (data) => {
    let request = {
      communityId: UUID,
      languageId: languageId,
      identifier: tabName,
    };

    try {
      API.post(URL.getCaseMultimediaDetailsForService, request)
        .then(({ data }) => {
          let setAudioArr = [];
          let dataAudio = data.data.multiMediaDetails;
          Object.keys(dataAudio).forEach((caseId) => {
            dataAudio[caseId].forEach((url, index) => {
              setAudioArr = [
                ...setAudioArr,
                { title: caseId, videoSrc: url, videoNumber: index + 1 },
              ];
            });
          });
          setMedia(setAudioArr);
        })
        .catch((err) => {
          setLoading(false);
        });
    } catch (error) {
      console.log(error);
    }
  };

  return (
    <div className="videoWrapper">
      <div className="videoList">
        {media && media.length > 0 ? (
          media.map((urls) => {
            return (
              <>
                <div
                  class="card audioCard"
                  onClick={() => {
                    setModalShow(true);
                    setModalvideo(urls);
                  }}
                >
                  <p class="cardHeader">
                    <span>{urls.title}</span>
                    <span>&#45;</span>
                    <span>{urls.videoNumber}</span>
                  </p>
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
