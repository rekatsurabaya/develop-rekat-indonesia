import React, { useEffect, useState } from "react";
import { useSelector } from "react-redux";
import ImageList from "./SurveyMultimedia/Image/ImageList";
import VideoList from "./SurveyMultimedia/Video/VideoList";
import AudioList from "./SurveyMultimedia/Audio/AudioList";

function SurveyMedia({ activeTabContent }) {
  const media = useSelector((state) => state.surveyMedia);
  const [image, setImage] = useState([]);
  const [audio, setAudio] = useState([]);
  const [video, setVideo] = useState([]);

  useEffect(() => {
    if (Object.keys(media).length > 0) {
      setImage(media.responseExtension.imageURLs || []);
      setAudio(media.responseExtension.audioURLs || []);
      setVideo(media.responseExtension.videoURLs || []);
    }
  }, [media]);
  return (
    <div className="w-100">
      {activeTabContent.value == "image" ? (
        <>
          <ImageList images={image} />
        </>
      ) : activeTabContent.value == "video" ? (
        <VideoList videos={video} />
      ) : activeTabContent.value == "audio" ? (
        <AudioList audios={audio} />
      ) : (
        ""
      )}
    </div>
  );
}

export default SurveyMedia;
