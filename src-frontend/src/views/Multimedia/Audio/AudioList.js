import React, { useEffect, useState } from "react";
import voice from "../Audio/assests/voice-assistant.png";
import AudioModal from "./AudioModal";
import { useSelector } from "react-redux";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { Alert } from "reactstrap";

function AudioList({ tabName }) {
  const [loading, setLoading] = useState("false");
  const [media, setMedia] = useState([]);
  const [audioUrl, setAudioUrl] = useState(null);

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

    console.log("tabss>>", request);
    try {
      API.post(URL.getCaseMultimediaDetailsForService, request)
        .then(({ data }) => {
          console.log(
            "data.data.multiMediaDetails>>",
            data.data.multiMediaDetails
          );
          let setAudioArr = [];
          let dataAudio = data.data.multiMediaDetails;
          Object.keys(dataAudio).forEach((caseId) => {
            dataAudio[caseId].forEach((url, index) => {
              setAudioArr = [
                ...setAudioArr,
                { title: caseId, audioSrc: url, audioNumber: index + 1 },
              ];
            });
          });
          console.log("setAudioArr>>", setAudioArr);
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
    <div className="audioWrapper">
      <AudioModal tracks={audioUrl} />
      <div className="audioList">
        {media && media.length > 0 ? (
          media.map((urls) => {
            return (
              <>
                <div
                  class="card audioCard"
                  onClick={() => {
                    setAudioUrl(urls);
                    console.log("urlss", urls);
                  }}
                >
                  <p class="cardHeader">
                    <span>{urls.title}</span>
                    <span>&#45;</span>
                    <span>{urls.audioNumber}</span>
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
            {"Audio not available"}
          </Alert>
        )}
      </div>
    </div>
  );
}

export default AudioList;
