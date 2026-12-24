import React, { useState } from "react";
import {
  Form,
  Container,
  Row,
  Col,
  Card,
  InputGroup,
  FormControl,
  Button,
} from "react-bootstrap";
import Select from "react-select";
import { useHistory } from "react-router-dom";
import API from "../../services";
import * as URL from "../../services/urls";
import Loader from "../../components/loaders/loader";
import {
  showAlert,
  successWarning,
  successAlert,
} from "../../components/core/errorhandling";
import InputComponent from "../../components/Custom/InputComponent";
import minimizedlogo from "../../assets/images/logo.png";
import IMGURL from "../../assets/images/imgurl";

const ForgotPassword = () => {
  const history = useHistory();
  const [loading, setloading] = useState(false);
  const [email, setEmail] = useState("");
  const [emailValid, setemailValid] = useState(true);
  const [communityOptions, setcommunityOptions] = useState([]);
  const [communityVals, setcommunityVals] = useState([]);
  const handleEmailChange = ({ target }) => {
    let { value } = target,
      bIsEmailValid = value.match(/^([\w.%+-]+)@([\w-]+\.)+([\w]{2,})$/i);
    setEmail(value);
    setemailValid(bIsEmailValid);
  };

  const getCommunityList = () => {
    setloading(true);
    let oRequest = { userName: email };
    API.post(URL.getCommunityListForUser, oRequest)
      .then(({ data }) => {
        let aCom = data.data;
        if (aCom) {
          setcommunityOptions(
            aCom.map(({ name, id }) => {
              return {
                value: id,
                label: name,
              };
            })
          );
        } else {
          successWarning(data.message, "Invalid Email Provided!");
        }
        setloading(false);
      })
      .catch((e) => {
        showAlert();
        setloading(false);
      });
  };

  const resetPassword = () => {
    setloading(true);
    let oRequest = {
      changePasswordForCommunities: true,
      // communityId: communityVals.map(e => e.value),
      userName: email,
    };
    API.post(URL.forgotPassword, oRequest)
      .then(({ data }) => {
        successAlert(data.message, function () {
          history.push("/login");
        });
        setloading(false);
      })
      .catch((e) => {
        showAlert();
        setloading(false);
      });
  };
  const handleClearEmail = () => {
    setEmail("");
    setemailValid(true);
  };

  return (
    <div className="app flex-row align-items-center bgLogin">
      <Loader isLoading={loading} />
      <Container>
        <Row className="justify-content-center">
          <Col sm="6">
            <Card className="login-card">
              <Card.Body>
                <Form>
                  <h4 className="text-white">Forgot Password</h4>
                  <InputGroup>
                    <InputComponent
                      type="email"
                      className={emailValid ? "" : "is-invalid"}
                      placeholder="Enter E-mail"
                      value={email}
                      onChange={handleEmailChange}
                      autoComplete="off"
                      style={{
                        backgroundImage: "none",
                        boxSizing: "border-box",
                        marginTop: "13px",
                        marginBottom: "13px",
                      }}
                    />
                    {email.length > 0 && !emailValid && (
                      <span
                        className="input-group-append close-input-group2"
                        style={{ width: "auto" }}
                      >
                        <button
                          type="button"
                          className="btn btn-link"
                          onClick={handleClearEmail}
                          style={{
                            position: "center",
                            color: "#f86c6b",
                            transform: "translateY(-50%)",
                            zIndex: 5,
                            background: "transparent",
                            border: "none",
                            padding: "0",
                            cursor: "pointer",
                            boxSizing: "border-box",
                            width: "80%",
                          }}
                        >
                          <i className="fas fa-times" />
                        </button>
                      </span>
                    )}
                    <em className="error invalid-feedback">
                    {email.length > 0 && !emailValid ? "Enter valid email" : ""}
                    </em>
                  </InputGroup>
                  {communityOptions.length > 0 ? (
                    <Select
                      isMulti={true}
                      name="comminities"
                      className="my-2"
                      placeholder="Select Communities"
                      value={communityVals}
                      onChange={(e) => setcommunityVals(e)}
                      options={communityOptions}
                    />
                  ) : (
                    <Button
                      variant="primary"
                      className="customcss my-2"
                      disabled={!(emailValid && email)}
                      onClick={(e) => resetPassword()}
                    >
                      Submit
                    </Button>
                  )}
                  {communityVals.length > 0 && (
                    <Button
                      variant="primary"
                      className="customcss my-2"
                      onClick={(e) => resetPassword()}
                    >
                      Submit
                    </Button>
                  )}
                </Form>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
      {/* <div className="header">
        <div className="container">Imonitor Nextgen</div>
      </div> */}
      <header className="navbar header border-0" style={styles.header}>
        <div className="navbar-brand position-absolute">
          <img
            className="navbar-brand-full"
            src={minimizedlogo}
            height="52"
            alt="CoreUI Logo"
          />
          <span className="project-title" style={styles.title}>
            iMonitor NextGn
          </span>
        </div>
        {IMGURL.stoptblogo && (
          <img
            className="navbar-brand-full m-auto"
            src={IMGURL.stoptblogo}
            height="52"
            alt="StopTB Logo"
          />
        )}
      </header>
      <footer className="footer">
        <p>Powered By</p>
        <img
          src={require("../../assets/images/durelogowhite.png")}
          alt="gallary"
          className="ml-2"
        />
      </footer>
    </div>
  );
};

const styles = {
  header: {
    background: "#61A6BF",
  },
  title: {
    color: "white",
  },
};

export default ForgotPassword;
