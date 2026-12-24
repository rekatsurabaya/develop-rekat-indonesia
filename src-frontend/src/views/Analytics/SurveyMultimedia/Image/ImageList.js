import React, { useEffect, useState } from "react";
import { Alert, Col, Row } from "reactstrap";
import { LazyLoadImage } from "react-lazy-load-image-component";
import "react-lazy-load-image-component/src/effects/blur.css";
import ImageModalPopUp from "./ImageModalPopUp";

function ImageList({ images }) {
  const [media, setMedia] = useState([]);
  const [modalShow, setModalShow] = useState(false);
  const [modalImg, setModalImg] = useState("");
  const [imgData, setImgData] = useState({});

  useEffect(() => {
    setMedia(images);
  }, [images]);

  return (
    <>
      <Row>
        {media.length > 0 ? (
          media.map((imgUrl, index) => {
            return (
              <>
                <Col lg={4} className="imgIdContainer">
                  {/* <img className="media" src={`${imgUrl}`}></img>
                  <div className="idContainer">{caseId}</div> */}

                  <div class="mediaBody card">
                    <div class="card-header">
                      {/* <p class="cardHeader">
                        <span>{caseId}</span>
                        <span>&#45;</span>
                        <span>{index + 1}</span>
                      </p> */}
                      <button
                        class="mapfullscreenbtn"
                        onClick={() => {
                          setModalShow(true);
                          setModalImg(imgUrl);
                          setImgData({
                            imageNumber: index + 1,
                          });
                        }}
                      >
                        <i class="fas fa-expand"></i>
                      </button>
                    </div>
                    <div class="card-body mediaCardBody">
                      <LazyLoadImage
                        key={index}
                        src={`${imgUrl}`}
                        alt={`Image Alt-${index}`}
                        className="media"
                        placeholderSrc={""}
                        effect="blur" // opacity | black-and-white
                      />
                      {/* <img className="media" src={`${imgUrl}`}></img> */}
                    </div>
                  </div>
                </Col>
              </>
            );
          })
        ) : (
          <Alert variant="warning" className="mediaAlert text-center my-3">
            {"Images not available"}
          </Alert>
        )}
      </Row>
      <ImageModalPopUp
        show={modalShow}
        img={modalImg}
        imageData={imgData}
        onHide={() => setModalShow(false)}
      />
    </>
  );
}

export default ImageList;
