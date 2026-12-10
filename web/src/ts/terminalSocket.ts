/**
 * The terminal WebSocket helper module
 * This module is responsible for resolving the terminal WebSocket URL and connection state types.
 */

import { httpBaseToWsUrl } from "@shared/net/wsProtocol";

export type TerminalConnectionState = "disconnected" | "connecting" | "connected" | "error";

const DEFAULT_HTTP_API = "http://127.0.0.1:8080";
const TERMINAL_WS_PATH = "/ws/terminal";

/**
 * Resolves the WebSocket URL for the Java terminal endpoint.
 * @param {string} [apiBaseUrl] Optional HTTP base URL configured on the client
 * @returns {string} WebSocket URL pointing to /ws/terminal
 */
export function resolveTerminalWsUrl(apiBaseUrl?: string): string {
    const candidate = apiBaseUrl?.trim() || DEFAULT_HTTP_API;

    try {
        return httpBaseToWsUrl(candidate, TERMINAL_WS_PATH);
    } catch {
        return httpBaseToWsUrl(DEFAULT_HTTP_API, TERMINAL_WS_PATH);
    }
}
