import React, { useEffect, useState } from "react";
import AudioPlayer from "react-h5-audio-player";
import "react-h5-audio-player/lib/styles.css";

function AudioModal({ tracks }) {
  const [key, setKey] = useState("");
  const { title, audioNumber, audioSrc } = tracks || {};

  useEffect(() => {
    console.log("tracks>>", tracks);
    setKey(Math.random() * 99);
  }, [tracks]);

  return (
    <AudioPlayer
      key={key}
      // style={{ width: "300px" }}
      style={{ borderRadius: "1rem" }}
      autoPlay
      // layout="horizontal"
      src={tracks}
      onPlay={(e) => ""}
      // showSkipControls={true}
      // showJumpControls={false}
      header={`Now playing: ${title != undefined ? title : ""} - ${
        audioNumber != undefined ? audioNumber : ""
      }`}
      showFilledVolume={false}
      // onClickPrevious={handleClickPrevious}
      // onClickNext={handleClickNext}
      // onEnded={handleClickNext}
      // other props here
    />
  );
}

export default AudioModal;
