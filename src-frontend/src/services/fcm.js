import axios from "axios";
import lsencryption from "./lsencryption";
import { db, final_config } from "./firebase";
import * as URL from "../../src/services/urls";
import API from "../../src/services";

const oCommunity = JSON.parse(lsencryption.get("community")),
  { communityId } = oCommunity;
const finalServerKey = final_config.serverKey;

let fcmURL = `https://fcm.googleapis.com/v1/projects/${final_config.projectId}/messages:send`;

const instance = axios.create({
  baseURL: "https://fcm.googleapis.com/fcm",
  headers: {
    Authorization: "key=" + finalServerKey,
    "Content-Type": "application/json",
  },
  // timeout: 3000
});
instance.interceptors.response.use(
  function (response) {
    // Any status code that lie within the range of 2xx cause this function to trigger
    // Do something with response data
    return response;
  },
  function (error, response) {
    // Any status codes that falls outside the range of 2xx cause this function to trigger
    // Do something with response error

    // showAlert();
    return Promise.reject(error);
  }
);

const getAccessTokenFCM = async () => {
  if (navigator.onLine) {
    let params = {
      communityId: communityId,
    };

    try {
      const response = await API.post(URL.getAccessTokenFCM, params);

      if (response && response.data && response.data.status === 200) {
        return response.data.data;
      }
    } catch (err) {
      console.log("getAccessTokenFCM Error::", err);
    }
  }
};

const sendFCMNotification = (token, requestOptions) => {
  try {
    if (token) {
      axios
        .post(fcmURL, requestOptions, {
          headers: {
            Authorization: "Bearer " + token,
            "Content-Type": "application/json",
          },
        })
        .then((res) => {})
        .catch((error) => {
          console.error("Error:", error);
        });
    } else {
      console.log("Token not found for request");
    }
  } catch (error) {
    console.log(error);
  }
};

const sendMobileAlert = async (options, userId, callback) => {
  let alertroom = `${communityId}/mobilealert/${userId}`;
  let data = { ...options, read: 0, timestamp: Date.now() };
  let newPostKey = db.ref().child(alertroom).push().key;
  data.msgid = newPostKey;
  let updates = {};
  updates[alertroom + "/" + newPostKey] = data;
  await db
    .ref()
    .update(updates)
    .then((e) => {
      callback(data.msgid);
    });
};

const sendBroadCast = async (id, options) => {
  let alertroom = `${communityId}/mobilealert/${id}`;
  let data = { ...options, read: 0, timestamp: Date.now() };
  let newPostKey = db.ref().child(alertroom).push().key;
  data.msgid = newPostKey;

  let updates = {};
  updates[alertroom + "/" + newPostKey] = data;
  await db.ref().update(updates);
};

const sendMobileBroadCastNotification = (options, userIds) => {
  userIds.forEach(({ id }) => {
    sendBroadCast(id, options);
  });
};

export const FcmNotification = async ({
  message,
  name,
  userId,
  caseId,
  caseStatus,
  fcmId,
  chatType,
}) => {
  let sName = name ? name : "";

  var requestOptions = {
    message: {
      token: fcmId,
      name: sName,
      notification: {
        body: message,
        title: sName,
      },
      data: {
        title: sName,
        body: message,
        page: caseStatus,
        chatType: chatType ? chatType : "",
        msgid: "",
        notification_foreground: "true",
        senderObjId: "",
        senderObImgsrc: "",
        senderObFcmId: "",
        applicant: "",
        caseId: caseId + "",
      },
    },
  };

  var fcmRequestOptions = {
    message: {
      token: fcmId,
      name: sName,
      notification: {
        body: message,
        title: sName,
      },
      data: {
        title: sName,
        body: message,
        page: caseStatus,
        chatType: chatType ? chatType : "",
        msgid: "",
        notification_foreground: "true",
        senderObjId: "",
        senderObImgsrc: "",
        senderObFcmId: "",
        applicant: "",
        caseId: caseId + "",
      },
    },
  };

  let token = await getAccessTokenFCM();
  sendMobileAlert(requestOptions.message.data, userId, (e) => {
    fcmRequestOptions.message.data.msgid = e;
    if (fcmId) {
      //instance.post("/send", requestOptions);
      sendFCMNotification(token, fcmRequestOptions);
    }
  });
};

export const BroadCastMessage = async ({
  message,
  fcmId,
  page,
  pageInfo,
  users,
  pageService,
  chatType,
  name,
}) => {
  const res = [];
  for (let i = 0; i < fcmId.length; i += 1000) {
    const chunk = fcmId.slice(i, i + 1000);
    res.push(chunk);
  }
  const requestOptions = {
    registration_ids: res[0], // res[index],
    priority: "high",
    notification: {
      body: message,
      title: "Broadcast Message",
      notiKey: "notiKey",
      // click_action: "FCM_PLUGIN_ACTIVITY",
      notification_foreground: "true",
      page: page ? page : "",
      chatType: chatType ? chatType : "",
    },
    data: {
      body: message,
      title: "Broadcast Message",
      page: page ? page : "",
      additionalInfo: pageInfo
        ? {
            parentId: pageInfo.parentId,
            contentId: pageInfo.contentId,
            contentName: pageInfo.contentName,
            root: pageInfo.root ? pageInfo.root : "",
            path: pageInfo.path ? pageInfo.path : [],
          }
        : pageService
        ? pageService
        : {},
      notification_foreground: "true",
      chatType: chatType ? chatType : "",
    },
    direct_boot_ok: true,
  };

  var fcmRequestOptions = {
    message: {
      topic: communityId,
      name: name ? name : "Broadcast Message",
      notification: {
        body: message,
        title: name ? name : "Broadcast Message",
      },
      data: {
        title: name ? name : "Broadcast Message",
        body: message,
        page: page ? page : "",
        chatType: chatType ? chatType : "",
        msgid: "",
        notification_foreground: "true",
        senderObjId: "",
        senderObImgsrc: "",
        senderObFcmId: "",
        applicant: "",
        additionalInfo_parentId: pageInfo ? "" + pageInfo.parentId : "",
        additionalInfo_contentId: pageInfo ? "" + pageInfo.contentId : "",
        additionalInfo_contentName: pageInfo ? pageInfo.contentName : "",
        additionalInfo_root: pageInfo ? pageInfo.root : "",
        additionalInfo_path_1: pageInfo ? pageInfo.path[0] : "",
        additionalInfo_path_2: pageInfo ? pageInfo.path[1] : "",
        additionalInfo_id: pageService ? pageService.id + "" : "",
        additionalInfo_type: pageService ? pageService.type : "",
      },
    },
  };

  sendMobileBroadCastNotification(requestOptions.data, users);

  let token = await getAccessTokenFCM();

  if (fcmId) {
    sendFCMNotification(token, fcmRequestOptions);
    // for (let index = 0; index < res.length; index++) {
    //   setTimeout(() => {
    //     requestOptions.registration_ids = res[index];
    //     instance.post("/send", requestOptions);
    //   }, 1000);
    // }
  }
};
