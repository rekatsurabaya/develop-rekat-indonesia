import React, { useState, useEffect } from "react";
// import { apiServices } from '../services/apiServices';
import { NavLink, useHistory } from "react-router-dom";
import { connect } from "react-redux";
import Loader from "../../components/loaders/loader";
import API from "../../services";
import * as URL from "../../services/urls";
import {
  loginUrl,
  getServerConfigurationByCommunityId,
  getMasterLocationDataByCountryIds,
} from "../../services/urls";
import { setUserDetail } from "../../actions";
import lsencryption from "../../services/lsencryption";
import minimizedlogo from "../../assets/images/logo.png";
import IMGURL from "../../assets/images/imgurl";
import InputComponent from "../../components/Custom/InputComponent";
import imgurl from "../../assets/images/imgurl";
import { firebaseDataUrl } from "../../services/firebase";
import { DashboardOverviewPageUtils } from "../Dashboard/Utils/DashboardOverviewPageUtils";
import { showErrorMessage } from "../../components/core/errorhandling";
import { logError } from "../../helper/auth";
import { reduce } from "lodash";

const Login = ({
  onSuccess,
  setUserDetail,
  onFirstTimeLogin,
  communityDetails,
}) => {
  const history = useHistory();
  const [loading, setLoading] = useState(false);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [emailError, setEmailError] = useState("");
  const [passwordError, setPasswordError] = useState("");
  const [isEmailValid, setIsEmailValid] = useState(false);
  const [isPasswordValid, setIsPasswordValid] = useState(true);
  const [formValid, setFormValid] = useState(false);
  const [responseError, setResponseError] = useState("");
  const [isRevealPwd, setIsRevealPwd] = useState(false);

  useEffect(() => {
    document.cookie = `auth-token = expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/;Secure;SameSite=Strict;HttpOnly`;
    localStorage.removeItem("auth-token");
    DashboardOverviewPageUtils.removeCachedKeyFromLocalStorage();
  }, []);

  useEffect(() => {
    if (localStorage.getItem("session-timed-out")) {
      showErrorMessage("Logged out", "Session timed out");
      localStorage.removeItem("session-timed-out");
    }
  }, []);

  useEffect(() => {
    setFormValid(isEmailValid && isPasswordValid);
  }, [isEmailValid, isPasswordValid]);

  useEffect(() => {
    if (communityDetails) {
      history.push("/firstTimeLogin");
    }
  }, [communityDetails]);

  const cummulativeCalls = (UUID, languageId, roleId) => {
    let cummulativePayload = {
      communityId: UUID,
      languageId: languageId, //languageId,
      locationFilters: {},
      roleId: roleId,
      isDefaultFilters: true,
    };

    API.post(URL.getCumulativeAndMonthWise, cummulativePayload)
      .then((data) => {
        DashboardOverviewPageUtils.setApiResponseInLocalStorage(
          URL.getCumulativeAndMonthWise,
          data,
          cummulativePayload
        );
      })
      .catch((e) => {
        console.log(e);
      });

    const getTbCountPayload = {
      communityId: UUID,
      isDefaultFilters: true,
    };
    setLoading(true);
    API.post(URL.getTBPeopleCount, getTbCountPayload)
      .then((data) => {
        DashboardOverviewPageUtils.setApiResponseInLocalStorage(
          URL.getTBPeopleCount,
          data,
          getTbCountPayload
        );
        setLoading(false);
      })
      .catch((e) => {
        console.log(e);
        const errorObj = {
          component: "Login",
          method: "cummulativeCalls",
          error: e,
        };
        logError(errorObj);
        setLoading(false);
      });
  };

  const userServiceIndicator = (UUID, languageId, roleId) => {
    let oRequest = {
      communityId: UUID,
      indicatorQuestionsMapping: [],
      locationFilters: {},
      dateFilter: {},
      userSpecificData: true,
      isDefaultFilters: true,
      roleId: roleId,
    };

    let aaqRequestbody = { ...oRequest, aaaqIndicator: true };
    API.post(URL.aaaqIndicatorWise, aaqRequestbody)
      .then((data) => {
        DashboardOverviewPageUtils.setApiResponseInLocalStorage(
          URL.aaaqIndicatorWise,
          data,
          oRequest
        );
      })
      .catch((e) => {
        console.log(e);
      });

    let drillDownRequestbody = { ...oRequest, aaaqIndicator: false };
    API.post(URL.aaaqIndicatorWise, drillDownRequestbody)
      .then((data) => {
        DashboardOverviewPageUtils.setApiResponseInLocalStorage(
          URL.aaaqIndicatorWise + "drill",
          data,
          oRequest
        );
      })
      .catch((e) => {
        console.log(e);
      });

    API.post(URL.getIndicatorsDistrictWise, oRequest)
      .then((data) => {
        DashboardOverviewPageUtils.setApiResponseInLocalStorage(
          URL.getIndicatorsDistrictWise,
          data,
          oRequest
        );
      })
      .catch((e) => {
        console.log(e);
      });

    API.post(URL.getFaciltyWiseCounter, oRequest)
      .then((data) => {
        DashboardOverviewPageUtils.setApiResponseInLocalStorage(
          URL.getFaciltyWiseCounter,
          data,
          oRequest
        );
      })
      .catch((e) => {
        console.log(e);
      });
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (isEmailValid && isPasswordValid) {
      let requestOptions = {
        userName: email,
        password: password,
        communityId: "",
      };

      let loginURL = API.post(loginUrl, requestOptions);
      Promise.all([loginURL])
        .then(([loginRequest]) => {
          setLoading(true);
          let data = loginRequest.data;
          if (data.data) {
            let bFirstTimelogin = data.data.firstTimeLogin;
            if (bFirstTimelogin) {
              // cummulativeCalls(
              //   data.data.communityId,
              //   data.data.communityLanguageLinking[0].languageId,
              //   data.data.roleId
              // );
              // userServiceIndicator(data.data.communityId, data.data.roleId);
              onFirstTimeLogin(data.data);
            } else {
              let oRequest = {
                communityId: data.data.communityId,
              };

              let oFirebaseConfig = API.post(
                getServerConfigurationByCommunityId,
                oRequest
              );
              let oAlllocationDataConfig = "";
              // API.post(getMasterLocationDataByCountryIds, {"countryIds": []});
              Promise.all([oFirebaseConfig, oAlllocationDataConfig]).then(
                ([firebaseConfig, AlllocationDataConfig]) => {
                  if (
                    firebaseConfig &&
                    firebaseConfig.data.data.length > 0 &&
                    firebaseConfig.data.data[0].databaseURL != null
                  ) {
                    let config = firebaseConfig.data.data[0];
                    delete config.id;
                    delete config.communityName;
                    lsencryption.set("community", JSON.stringify(data.data));
                    lsencryption.set("firebaseConfig", JSON.stringify(config));
                    firebaseDataUrl();
                    setUserDetail(data.data);
                    lsencryption.set(
                      "communityMobileUrl",
                      data.data.communityMobileUrl
                    );
                    // cummulativeCalls(
                    //   data.data.communityId,
                    //   data.data.communityLanguageLinking[0].languageId,
                    //   data.data.roleId
                    // );
                    // userServiceIndicator(
                    //   data.data.communityId,
                    //   data.data.roleId
                    // );
                    onSuccess();
                  } else {
                    // Please add the configuration from smartsetup.
                    //setResponseError("Something went wrong! Please contact system admin!");
                    lsencryption.set("firebaseConfig", JSON.stringify("true"));
                    lsencryption.set("community", JSON.stringify(data.data));
                    setUserDetail(data.data);
                    lsencryption.set(
                      "communityMobileUrl",
                      data.data.communityMobileUrl
                    );
                    cummulativeCalls(
                      data.data.communityId,
                      data.data.communityLanguageLinking[0].languageId,
                      data.data.roleId
                    );
                    userServiceIndicator(
                      data.data.communityId,
                      data.data.roleId
                    );
                    onSuccess();
                  }
                }
              );
              const defaultLang = data.data.communityLanguageLinking.find(
                (lang) => lang.isDefault
              );
              defaultLang
                ? localStorage.setItem(
                    "LANGUAGE_SELECTED",
                    JSON.stringify(defaultLang)
                  )
                : localStorage.setItem(
                    "LANGUAGE_SELECTED",
                    JSON.stringify(data.data.communityLanguageLinking[0])
                  );
            }
          } else {
            setResponseError(data.message);
          }
          setLoading(false);
        })
        .catch((error) => {
          if (error.response) {
            setResponseError(error.response.data.message);
          } else {
            setResponseError("Something went wrong");
          }
          setLoading(false);
        });
    }
  };

  const handleUserInput = ({ target }) => {
    let { name, value } = target;

    if (name === "field-email-x") {
      setEmail(value);
      if (value === "") {
        setEmailError("");
        setIsEmailValid(false);
      } else {
        validateField("email", value);
      }
    } else {
      // Handle password input
      setPassword(value);
    }
  };

  const validateField = (fieldName, value) => {
    let emailValid,
      passwordValid,
      fieldValidationErrors = {};
    switch (fieldName) {
      case "email":
        emailValid = value.match(/^([\w.%+-]+)@([\w-]+\.)+([\w]{2,})$/i);
        fieldValidationErrors.email = emailValid ? "" : "Email is invalid";
        setEmailError(fieldValidationErrors.email);
        setIsEmailValid(emailValid);
        break;
      case "password":
        // passwordValid = value.length >= 6;
        // fieldValidationErrors.password = passwordValid ? '' : 'Password is too short, atleast 6 character';

        // passwordValid  = value.match(/^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#\$%\^&\*])(?=.{8,})/i);
        passwordValid = value.match(
          /^(?=.*\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[@&_!/.$#]).{8,30}$/
        );
        fieldValidationErrors.password = passwordValid
          ? ""
          : "Enter valid password format";
        setPasswordError(fieldValidationErrors.password);
        setIsPasswordValid(passwordValid);
        break;
      default:
        break;
    }
  };

  const errorClass = (error) => {
    return !error ? "" : "is-invalid";
  };

  const handleClearEmail = () => {
    setEmail("");
    setEmailError("");
    setIsEmailValid(false);
  };
  const errorResp = responseError ? (
    <div
      className="alert alert-danger"
      dangerouslySetInnerHTML={{ __html: responseError }}
    ></div>
  ) : (
    ""
  );

  return (
    <>
      <div className="app flex-row align-items-center bgLogin">
        <Loader isLoading={loading} />
        <div className="container">
          <div
            className="justify-content-center d-flex loginLogos"
            style={{ marginTop: "1%" }}
          >
            <img className="img-fluid" src={imgurl.loginimg1} alt="" />

            <img className="img-fluid" src={imgurl.pop} alt="" />

            <img className="img-fluid" src={imgurl.toss} alt="" />
          </div>
          <div className="row justify-content-center mb-2">
            <div className="col-md-4"></div>
            <div className="col-md-4 imglogin">
              <img className="img-fluid" src={imgurl.laport} alt="" />
            </div>
            <div className="col-md-4"></div>
          </div>
          <div className="row justify-content-center">
            <div className="col-md-6">
              <div className="card-group">
                <div className="card p-4 login-card">
                  <div className="card-body">
                    {errorResp}
                    <form onSubmit={handleSubmit}>
                      <h1 className="coloryellow">Login</h1>
                      <p className="colorwhite">Sign-in to your community</p>
                      <div className="input-group mb-3">
                        <div className="input-group-prepend">
                          <span className="input-group-text">
                            <i className="far fa-user-circle"></i>
                          </span>
                        </div>
                        <InputComponent
                          className={`form-control email-input ${errorClass(
                            emailError
                          )}`}
                          // className={`form-control`}
                          type="email"
                          placeholder="Email"
                          name="field-email-x"
                          value={email}
                          onChange={handleUserInput}
                          style={{
                            backgroundImage: "none",
                            boxSizing: "border-box",
                          }}
                          // autoComplete="off"
                        />
                        {email && !isEmailValid && (
                          <span
                            className="input-group-append close-input-group"
                            style={{ width: "auto" }}
                          >
                            <button
                              type="button"
                              className="btn btn-link"
                              onClick={handleClearEmail}
                              style={{
                                position: "center",
                                color: "#f86c6b",
                                // right: "20px",
                                // top: "50%",
                                transform: "translateY(-50%)",
                                zIndex: 10,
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
                        <em className="error invalid-feedback">{emailError}</em>
                      </div>
                      <div className="input-group mb-4">
                        <div className="input-group-prepend">
                          <span className="input-group-text">
                            <i className="fas fa-fingerprint"></i>
                          </span>
                        </div>
                        <InputComponent
                          className={`form-control  ${errorClass(
                            passwordError
                          )}`}
                          placeholder="Password"
                          name="field-password-x"
                          value={password}
                          onChange={handleUserInput}
                          autoComplete="new-password"
                          type={isRevealPwd ? "text" : "password"}
                          // onKeyDown={this.handleEnter}
                        />
                        <i
                          className={
                            isRevealPwd
                              ? "fa fa-eye-slash eyeiconcss"
                              : "fa fa-eye eyeiconcss"
                          }
                          onClick={() =>
                            setIsRevealPwd((prevState) => !prevState)
                          }
                          aria-hidden="true"
                        ></i>
                        <em className="error invalid-feedback">
                          {passwordError}
                        </em>
                      </div>
                      <div className="row">
                        <div className="col-6">
                          <button
                            className="btn btn-primary px-4 customcss"
                            type="submit"
                            disabled={!formValid}
                            // onKeyDown={this.handleEnter}
                          >
                            Login
                          </button>
                        </div>
                        <div className="col-6 text-right">
                          <NavLink
                            to={`/forgotPassword`}
                            className="btn btn-link px-0 customcss"
                          >
                            Forgot password?
                          </NavLink>
                          <br />
                          <NavLink
                            to={`/register`}
                            className="btn btn-link px-0 customcss hide"
                          >
                            Register
                          </NavLink>
                        </div>
                      </div>
                    </form>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <header className="navbar header border-0 d-none" style={styles.header}>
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
        <footer className="footer d-none">
          <p>Powered By</p>
          <img
            src={require("../../assets/images/durelogowhite.png")}
            alt="gallary"
            className="ml-2"
          />
        </footer>
      </div>
    </>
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

export default connect(null, { setUserDetail })(Login);
