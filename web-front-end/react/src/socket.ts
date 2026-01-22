import { io } from 'socket.io-client';
import { Environment } from './env';

const URL = import.meta.env.PROD ? undefined : Environment.trade_feed_url;

export const socket = io(URL);
