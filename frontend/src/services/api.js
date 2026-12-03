import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

export const analyzePosition = async (fen, depth = 3) => {
  const response = await api.post('/engine/analyze', { fen, depth });
  return response.data;
};