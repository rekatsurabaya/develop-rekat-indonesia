import firebase from "firebase/app";
import "firebase/auth";
import "firebase/database";
import "firebase/storage";
import lsencryption from "./lsencryption";

let final_config;
let auth;
let db;
let storageRef;

const firebaseDataUrl = () => {
  const fireBaseData = lsencryption.get("firebaseConfig");
  let firebaseDataConfig = fireBaseData && JSON.parse(fireBaseData);
  // Dummy Object
  const firebaseDummyObj = {
    googleMapKey: "",

    apiKey: "",

    authDomain: "",

    databaseURL: "",

    projectId: "",

    storageBucket: "",

    messagingSenderId: "",

    appId: "",

    measurementId: "",

    serverKey:
      "",
  };

  if (firebaseDataConfig == "true") {
    firebaseDataConfig = firebaseDummyObj;
  }
  final_config = firebaseDataConfig;

  if (!firebase.apps.length) {
    firebase.initializeApp(firebaseDataConfig);
  } else {
    firebase.app(); // if already initialized, use that one
  }

  auth = firebase.auth;

  db = firebase.database();
  storageRef= firebase.storage();
};

export { auth, final_config, db, storageRef, firebaseDataUrl };
