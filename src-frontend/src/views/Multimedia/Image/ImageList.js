import React, { useEffect, useState } from "react";
import API from "../../../services";
import * as URL from "../../../services/urls";
import { useSelector } from "react-redux";
import { Alert, Col, Row } from "reactstrap";
import ImageModalPopUp from "./ImageModalPopUp";
import { LazyLoadImage } from "react-lazy-load-image-component";
import "react-lazy-load-image-component/src/effects/blur.css";

function ImageList({ tabName }) {
  const [loading, setLoading] = useState("false");
  const [media, setMedia] = useState({});
  const [modalShow, setModalShow] = useState(false);
  const [modalImg, setModalImg] = useState("");
  const [imgData, setImgData] = useState({});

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
          setMedia(data.data.multiMediaDetails);
        })
        .catch((err) => {
          setLoading(false);
        });
    } catch (error) {
      console.log(error);
    }
  };

  return (
    <>
      <Row>
        {Object.keys(media).length > 0 ? (
          Object.keys(media).map((caseId) => {
            let imgArr = media[caseId];
            return (
              <>
                {imgArr.map((imgUrl, index) => {
                  return (
                    <>
                      <Col lg={4} className="imgIdContainer">
                        {/* <img className="media" src={`${imgUrl}`}></img>
                  <div className="idContainer">{caseId}</div> */}

                        <div class="mediaBody card">
                          <div class="card-header">
                            <p class="cardHeader">
                              <span>{caseId}</span>
                              <span>&#45;</span>
                              <span>{index + 1}</span>
                            </p>
                            <button
                              class="mapfullscreenbtn"
                              onClick={() => {
                                setModalShow(true);
                                setModalImg(imgUrl);
                                setImgData({
                                  caseId: caseId,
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
                })}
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
