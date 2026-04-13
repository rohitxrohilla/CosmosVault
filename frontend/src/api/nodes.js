import api from './axiosInstance'

export const getNodeHealth = () =>
  api.get('/nodes/health')

export const triggerHealthCheck = () =>
  api.post('/nodes/health/check')