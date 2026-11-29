import axios from 'axios';

const API_BASE = '/api';

export const api = {
  // Health & Connection Status
  getHealth: async () => {
    const res = await axios.get(`${API_BASE}/health`);
    return res.data;
  },

  // Events API
  submitEvent: async (eventData) => {
    const res = await axios.post(`${API_BASE}/events`, eventData);
    return res.data;
  },

  submitBatchEvents: async (count = 10, pipelineType = 'SERVERLESS') => {
    const res = await axios.post(`${API_BASE}/events/batch?count=${count}&pipelineType=${pipelineType}`);
    return res.data;
  },

  getAllEvents: async (page = 0, size = 50) => {
    const res = await axios.get(`${API_BASE}/events?page=${page}&size=${size}`);
    return res.data;
  },

  getEventById: async (eventId) => {
    const res = await axios.get(`${API_BASE}/events/${eventId}`);
    return res.data;
  },

  replayEvent: async (eventId) => {
    const res = await axios.post(`${API_BASE}/events/replay/${eventId}`);
    return res.data;
  },

  // Analytics API
  getAnalyticsSummary: async () => {
    const res = await axios.get(`${API_BASE}/analytics/summary`);
    return res.data;
  },

  getKpiComparisons: async () => {
    const res = await axios.get(`${API_BASE}/analytics/kpi-comparison`);
    return res.data;
  },

  // Negative Testing API
  runNegativeTest: async (testId) => {
    const res = await axios.post(`${API_BASE}/negative-tests/run/${testId}`);
    return res.data;
  },

  getNegativeTestHistory: async () => {
    const res = await axios.get(`${API_BASE}/negative-tests/history`);
    return res.data;
  }
};
