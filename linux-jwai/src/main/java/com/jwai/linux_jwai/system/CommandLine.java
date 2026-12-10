package com.jwai.linux_jwai.system;

import com.jwai.linux_jwai.utils.ErrorHandler;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;

/**
 * Runs a command line in a Linux system.
 * @dir by default is the user's home directory.
 */
public class CommandLine {
    String cmd;
    String args;
    static String dir = System.getProperty("user.home");
    ErrorHandler errorHandler = new ErrorHandler();

    private StringBuilder runPB() throws RuntimeException {
        ProcessBuilder pb = (args != null)
                ? new ProcessBuilder(cmd, args)
                : new ProcessBuilder(cmd);

        pb.directory(new File(dir));

        try {
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            String line;
            StringBuilder res = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                res.append(line).append("\n");
            }

            int exitCode = process.waitFor();

            return res.append("Process finished with exit code ").append(exitCode);
        } catch (IOException | InterruptedException IOEx) {
            errorHandler.logError(IOEx);
        }

        throw new RuntimeException("Could not run");
    }

    public Map<String, Integer> runCMD(String cmd) {
        this.cmd = cmd;

        try {
            return Map.of(runPB().toString(), 200);
        } catch (RuntimeException e) {
            return Map.of(e.toString(), 500);
        }
    }

    public Map<String, Integer> runCMD(String cmd, String args) {
        this.cmd = cmd;
        this.args = args;

        try {
            return Map.of(runPB().toString(), 200);
        } catch (RuntimeException e) {
            return Map.of(e.toString(), 500);
        }
    }

    public void setDir(String dir) {
        CommandLine.dir = dir;
    }

    public String getDir() {
        return dir;
    }
}
