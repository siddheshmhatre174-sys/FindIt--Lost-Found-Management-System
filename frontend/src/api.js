import axios from 'axios';
const api=axios.create({baseURL:import.meta.env.VITE_API_BASE_URL||'http://localhost:8080/api',timeout:60000});
api.interceptors.request.use(config=>{const token=localStorage.getItem('findit_token');if(token)config.headers.Authorization=`Bearer ${token}`;return config});
export function getErrorMessage(error){const d=error?.response?.data;if(d?.validationErrors)return Object.values(d.validationErrors).join(', ');if(d?.errors&&typeof d.errors==='object')return Object.values(d.errors).join(', ');return d?.message||d?.error||error?.message||'Something went wrong. Please try again.'}
export default api;
