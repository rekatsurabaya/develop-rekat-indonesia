import axios from 'axios';
import {showAlert} from '../components/core/errorhandling'


const apiUrl = 'https://api.cloudinary.com/v1_1';

const instance = axios.create({
	baseURL:apiUrl,
  headers: { 'X-Requested-With': 'XMLHttpRequest' },
	// timeout: 3000
});
instance.interceptors.response.use(function (response) {
    // Any status code that lie within the range of 2xx cause this function to trigger
    // Do something with response data
    return response;
  }, function (error) {
    // Any status codes that falls outside the range of 2xx cause this function to trigger
    // Do something with response error
    showAlert();
    return Promise.reject(error);
});

export default instance;

