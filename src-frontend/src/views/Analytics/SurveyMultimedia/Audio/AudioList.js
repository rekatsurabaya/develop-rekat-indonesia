import React, { useEffect, useState } from "react";
import voice from "../Audio/assests/voice-assistant.png";
import AudioModal from "./AudioModal";
import { useSelector } from "react-redux";
import { Alert } from "reactstrap";

function AudioList({ audios }) {
  const [media, setMedia] = useState([]);
  const [audioUrl, setAudioUrl] = useState(null);

  useEffect(() => {
    setMedia(audios);
  }, [audios]);

  return (
    <div className="surveyaudioWrapper">
      <div className="surveyaudioList">
        {media && media.length > 0 ? (
          media.map((urls) => {
            return (
              <>
                <div
                  class="card surveyaudioCard"
                  onClick={() => {
                    setAudioUrl(urls);
                  }}
                >
                  {/* <p class="cardHeader">
                    <span>{urls.title}</span>
                    <span>&#45;</span>
                    <span>{urls.audioNumber}</span>
                  </p> */}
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
      <div className="surveyAudioModal">
        <AudioModal tracks={audioUrl} />
      </div>
    </div>
  );
}

export default AudioList;
