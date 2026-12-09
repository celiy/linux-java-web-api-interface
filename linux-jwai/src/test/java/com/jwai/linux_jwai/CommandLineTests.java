package com.jwai.linux_jwai;

import com.jwai.linux_jwai.system.CommandLine;

public class CommandLineTests {
    public static void main(String[] args) {
        run();
    }

    public static boolean run() {
        CommandLine cmd = new CommandLine();

        System.out.println(cmd.runCMD("ls"));
        System.out.println(cmd.runCMD("ls", "-la"));

        return true;
    }
}
