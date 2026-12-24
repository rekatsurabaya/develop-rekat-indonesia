import React, { useState, useEffect } from "react";
import { NavLink, useHistory } from "react-router-dom";
import API from "../../services";
import { registerUrl } from "../../services/urls";
import { successAlert, showAlert } from "../../components/core/errorhandling";
import Loader from "../../components/loaders/loader";
import InputComponent from "../../components/Custom/InputComponent";

import minimizedlogo from "../../assets/images/logo.png";
import IMGURL from "../../assets/images/imgurl";
const Register = () => {
  const [email, setEmail] = useState("");
  const [description, setDescription] = useState("");
  const [communityName, setCommunityName] = useState("");
  const [emailError, setEmailError] = useState("");
  const [nameError, setNameError] = useState("");
  const [formValid, setFormValid] = useState(false);
  const [isEmailValid, setIsEmailValid] = useState(false);
  const [loading, setLoading] = useState(false);

  const history = useHistory();

  useEffect(() => {
    setFormValid(isEmailValid && communityName);
  }, [isEmailValid, communityName]);

  const handleSubmit = (e) => {
    e.preventDefault();
    setLoading(true);
    /*  */
    let requestOptions = {
      description: description,
      email: email,
      name: communityName,
    };
    API.post(registerUrl, requestOptions)
      .then(({ data }) => {
        setLoading(false);
        successAlert(
          `Community is registered successfully. Kindly check your registered email for the password to access the dashboard.`,
          (willDelete) => {
            history.push("/login");
          },
          "Thank you!"
        );
      })
      .catch((error) => {
        setLoading(false);
        showAlert();
      });
  };

  const handleUserInput = ({ target }) => {
    let { name, value } = target;
    if (name === "email") {
      setEmail(value);
      validateField("email", value);
    } else if (name === "description") {
      setDescription(value);
    } else {
      setCommunityName(value);
      setNameError(value ? "" : "Enter name of the community");
    }
  };
  const validateField = (fieldName, value) => {
    let emailValid,
      fieldValidationErrors = {};
    switch (fieldName) {
      case "email":
        emailValid = value.match(/^([\w.%+-]+)@([\w-]+\.)+([\w]{2,})$/i);
        fieldValidationErrors.email = emailValid ? "" : "Email is invalid";
        setEmailError(fieldValidationErrors.email);
        setIsEmailValid(emailValid);
        break;
      default:
        break;
    }
  };
  const errorClass = (error) => {
    return !error ? "" : "is-invalid";
  };
  return (
    <div className="app flex-row align-items-center bgLogin">
      <Loader isLoading={loading} />
      <div className="container">
        <div className="row justify-content-center">
          <div className="col-md-6">
            <div className="card-group">
              <div className="card p-4 login-card">
                <div className="card-body">
                  <form onSubmit={handleSubmit}>
                    <h1 className="coloryellow">Register</h1>
                    <p className="colorwhite">Register your community</p>
                    <div className="input-group mb-3">
                      <div className="input-group-prepend register-prepend">
                        <span className="input-group-text">
                          <i className="far fa-user"></i>
                        </span>
                      </div>
                      <InputComponent
                        className={`form-control  ${errorClass(emailError)}`}
                        type="email"
                        placeholder="Email"
                        name="email"
                        value={email}
                        onChange={handleUserInput}
                      />
                      <em className="error invalid-feedback">{emailError}</em>
                    </div>
                    <div className="input-group mb-3">
                      <div className="input-group-prepend register-prepend">
                        <span className="input-group-text">
                          <i className="fas fa-users"></i>
                        </span>
                      </div>
                      <InputComponent
                        className={`form-control  ${errorClass(nameError)}`}
                        type="text"
                        placeholder="Enter name of the community"
                        name="communityName"
                        value={communityName}
                        onChange={handleUserInput}
                      />
                      <em className="error invalid-feedback">{nameError}</em>
                    </div>
                    {/* <div className="input-group mb-3">
                                    <div className="input-group-prepend register-prepend">
                                        <span className="input-group-text">
                                            <i className="fas fa-file-alt"></i>
                                        </span>
                                    </div>
                                    <InputComponent
                                        className={`form-control`}
                                        type="text"
                                        placeholder="Enter Description"
                                        name="description"
                                        value={description}
                                        onChange={handleUserInput}
                                    />
                                </div> */}

                    <div className="row">
                      <div className="col-6">
                        <button
                          className="btn btn-primary px-4 customcss"
                          type="submit"
                          // disabled={!formValid}
                        >
                          Register
                        </button>
                      </div>
                      <div className="col-6 text-right">
                        <NavLink
                          to={`/login`}
                          className="btn btn-link px-0 customcss"
                        >
                          Sign-in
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

export default Register;
