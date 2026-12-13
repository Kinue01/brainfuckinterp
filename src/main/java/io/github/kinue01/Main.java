package io.github.kinue01;

import io.github.kinue01.cli.Interpreter;
import picocli.CommandLine;

public class Main {
    public static void main(String[] args) {
        int exitCode = new CommandLine(new Interpreter()).execute(args);
        System.exit(exitCode);
    }
}