package io.github.kinue01.cli;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.Callable;

import org.antlr.v4.runtime.BailErrorStrategy;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import io.github.kinue01.BrainfuckInterpreter;
import io.github.kinue01.parser.BrainfuckLexer;
import io.github.kinue01.parser.BrainfuckParser;
import io.github.kinue01.parser.BrainfuckParser.ProgramContext;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(name = "brainfuck", mixinStandardHelpOptions = true, version = "Brainfuck interpreter v1.0", description = "Brainfuck interpreter")
public class Interpreter implements Callable<Integer> {
    @Parameters(index = "0", description = "Brainfuck file (.b, .bf)")
    private File file;

    @Override
    public Integer call() throws Exception {
        if (!file.canRead()) {
            return -1;
        }

        Path path = file.toPath();
        CharStream script = CharStreams.fromPath(path);

        BrainfuckLexer lexer = new BrainfuckLexer(script);
        CommonTokenStream tokenStream = new CommonTokenStream(lexer);
        BrainfuckParser parser = new BrainfuckParser(tokenStream);
        parser.setErrorHandler(new BailErrorStrategy());

        ProgramContext programContext = parser.program();

        BrainfuckInterpreter interpreter = new BrainfuckInterpreter();
        interpreter.visit(programContext);

        interpreter.run();

        return 0;
    }
}
