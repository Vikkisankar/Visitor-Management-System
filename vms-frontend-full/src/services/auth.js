import API from './api'
export async function login(email,password){
  const { data } = await API.post('/auth/login', { email, password })
  // backend returns user object; if token present store it
  if(data?.token) localStorage.setItem('vms_token', data.token)
  if(data?.user) localStorage.setItem('vms_user', JSON.stringify(data.user))
  return data
}
export async function register(name,email,password,admin=false){
  const { data } = await API.post('/auth/register', { name, email, password, admin })
  return data
}
export function getCurrentUser(){ try{ return JSON.parse(localStorage.getItem('vms_user')) }catch(e){ return null } }
export function logout(){ localStorage.removeItem('vms_token'); localStorage.removeItem('vms_user') }
