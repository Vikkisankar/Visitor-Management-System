import axios from 'axios'
const API = axios.create({ baseURL: 'http://localhost:8080/api', })
// attach token if present
API.interceptors.request.use(cfg => {
  const token = localStorage.getItem('vms_token')
  if(token) cfg.headers['Authorization'] = 'Bearer ' + token
  return cfg
})
export default API
