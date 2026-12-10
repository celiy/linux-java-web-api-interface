<template>
    <main class="flex h-screen flex-col gap-3 bg-background p-4 text-foreground md:p-6">
        <header class="flex flex-wrap items-center justify-between gap-3">
            <div class="flex items-center gap-3">
                <h1 class="text-xl font-semibold tracking-tight">
                    {{ $project.labels.siteTitle }}
                </h1>

                <Badge
                    :label="statusLabel"
                    :variant="statusBadgeVariant"
                />
            </div>

            <div class="flex flex-wrap items-center gap-2">
                <Input
                    v-model="wsUrl"

                    type="text"
                    class="w-72 font-mono text-xs"
                    placeholder="ws://127.0.0.1:8080/ws/terminal"
                    :disabled="connectionState === 'connected' || connectionState === 'connecting'"
                />

                <Button
                    v-if="connectionState === 'connected' || connectionState === 'connecting'"

                    label="Desconectar"
                    leftIcon="fa-link-slash"
                    variant="destructive"
                    size="small"

                    @click="disconnect"
                />

                <Button
                    v-else

                    label="Conectar"
                    leftIcon="fa-plug"
                    variant="primary"
                    size="small"

                    @click="connect"
                />

                <Button
                    label="Limpar"
                    leftIcon="fa-trash"
                    variant="secondary"
                    size="small"

                    @click="clearTerminal"
                />
            </div>
        </header>

        <section
            class="flex min-h-0 flex-1 overflow-hidden rounded-lg border bg-zinc-950 p-3 shadow-sm"

            @click="focusTerminal"
        >
            <div
                ref="terminalContainer"

                class="h-full w-full"
            />
        </section>
    </main>
</template>

<script lang="ts">
import { defineComponent } from "vue";
import { Terminal, type IDisposable } from "@xterm/xterm";
import { FitAddon } from "@xterm/addon-fit";
import "@xterm/xterm/css/xterm.css";
import { http } from "@base/http";
import {
    resolveTerminalWsUrl,
    type TerminalConnectionState
} from "../../ts/terminalSocket";

export default defineComponent({
    name: "IndexPage",

    data() {
        return {
            wsUrl: resolveTerminalWsUrl(http.getBaseURL()),
            socket: null as WebSocket | null,
            connectionState: "disconnected" as TerminalConnectionState,
            terminal: null as Terminal | null,
            fitAddon: null as FitAddon | null,
            dataSubscription: null as IDisposable | null,
            resizeObserver: null as ResizeObserver | null
        };
    },

    computed: {
        statusLabel(): string {
            if (this.connectionState === "connected") {
                return "Conectado";
            }

            if (this.connectionState === "connecting") {
                return "Conectando...";
            }

            if (this.connectionState === "error") {
                return "Erro de conexão";
            }

            return "Desconectado";
        },

        statusBadgeVariant(): "success" | "warning" | "destructive" | "secondary" {
            if (this.connectionState === "connected") {
                return "success";
            }

            if (this.connectionState === "connecting") {
                return "warning";
            }

            if (this.connectionState === "error") {
                return "destructive";
            }

            return "secondary";
        }
    },

    mounted() {
        this.initTerminal();
        this.connect();
    },

    beforeUnmount() {
        this.teardownSocket();
        this.teardownTerminal();
    },

    methods: {
        initTerminal() {
            const container = this.$refs.terminalContainer as HTMLElement | undefined;

            if (!container) {
                return;
            }

            const terminal = new Terminal({
                cursorBlink: true,
                convertEol: true,
                fontFamily: "ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace",
                fontSize: 14,
                theme: {
                    background: "#09090b",
                    foreground: "#f4f4f5",
                    cursor: "#34d399"
                }
            });
            const fitAddon = new FitAddon();

            terminal.loadAddon(fitAddon);
            terminal.open(container);
            fitAddon.fit();

            this.dataSubscription = terminal.onData((data: string) => {
                if (this.socket && this.socket.readyState === WebSocket.OPEN) {
                    this.socket.send(data);
                }
            });

            if (typeof ResizeObserver !== "undefined") {
                this.resizeObserver = new ResizeObserver(() => {
                    this.fitAddon?.fit();
                });
                this.resizeObserver.observe(container);
            }

            this.terminal = terminal;
            this.fitAddon = fitAddon;
        },

        teardownTerminal() {
            this.resizeObserver?.disconnect();
            this.resizeObserver = null;

            this.dataSubscription?.dispose();
            this.dataSubscription = null;

            this.terminal?.dispose();
            this.terminal = null;
            this.fitAddon = null;
        },

        teardownSocket() {
            if (!this.socket) {
                return;
            }

            this.socket.onopen = null;
            this.socket.onmessage = null;
            this.socket.onerror = null;
            this.socket.onclose = null;
            this.socket.close();
            this.socket = null;
        },

        writeSystemLine(message: string) {
            this.terminal?.writeln(`\x1b[36m${message}\x1b[0m`);
        },

        writeErrorLine(message: string) {
            this.terminal?.writeln(`\x1b[31m${message}\x1b[0m`);
        },

        connect() {
            const targetUrl = this.wsUrl.trim();

            if (!targetUrl) {
                this.$toast.error("Informe a URL do WebSocket.");

                return;
            }

            this.teardownSocket();
            this.connectionState = "connecting";
            this.writeSystemLine(`Conectando a ${targetUrl}...`);

            let socket: WebSocket;

            try {
                socket = new WebSocket(targetUrl);
            } catch (err) {
                this.connectionState = "error";
                this.writeErrorLine(`URL inválida: ${String(err)}`);

                return;
            }

            this.socket = socket;

            socket.onopen = () => {
                this.connectionState = "connected";
                this.fitAddon?.fit();
                this.focusTerminal();
            };

            socket.onmessage = (event: MessageEvent) => {
                this.terminal?.write(String(event.data ?? ""));
            };

            socket.onerror = () => {
                this.connectionState = "error";
                this.writeErrorLine("Falha na conexão WebSocket com o servidor Java.");
            };

            socket.onclose = (event: CloseEvent) => {
                this.socket = null;
                this.connectionState = "disconnected";
                this.writeSystemLine(
                    `Conexão encerrada (código ${event.code}${event.reason ? `: ${event.reason}` : ""}).`
                );
            };
        },

        disconnect() {
            this.teardownSocket();
            this.connectionState = "disconnected";
            this.writeSystemLine("Desconectado pelo usuário.");
        },

        clearTerminal() {
            this.terminal?.clear();
            this.focusTerminal();
        },

        focusTerminal() {
            this.terminal?.focus();
        }
    }
});
</script>
