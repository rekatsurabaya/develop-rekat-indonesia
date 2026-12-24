import axios from "axios";
import { showAlert } from "../components/core/errorhandling";
import { apiUrl } from "./urls";
import AesUtil from "./AESUtil";
const aesUtil = new AesUtil(256, 1000);

const instance = axios.create({
  baseURL: apiUrl,
  headers: { "Content-Type": "multipart/form-data" },

});

// instance.interceptors.request.use(
//   function (request) {
//       let temp = Object.assign({}, request)
//       console.log('request>>', temp)
//     let paramString = JSON.stringify(request.data),
//       salt = aesUtil.generateSalt(),
//       iv = aesUtil.generateiv(),
//       encryptParam = { _r: aesUtil.encrypt(salt, iv, paramString) };
//     request.data = encryptParam;
//     request.headers["_1"] = salt;
//     request.headers["_2"] = iv;
//     return request;
//   },
//   function (error, response) {
//     showAlert();
//     return Promise.reject(error);
//   }
// );

instance.interceptors.response.use(
  function (response) {
    // Any status code that lie within the range of 2xx cause this function to trigger
    // Do something with response data
    return response;
  },
  function (error) {
    // Any status codes that falls outside the range of 2xx cause this function to trigger
    // Do something with response error
    showAlert();
    return Promise.reject(error);
  }
);

export default instance;
