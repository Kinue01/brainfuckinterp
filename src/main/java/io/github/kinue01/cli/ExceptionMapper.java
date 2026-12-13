package io.github.kinue01.cli;

import java.io.IOException;
import java.nio.file.InvalidPathException;

import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.misc.ParseCancellationException;

import picocli.CommandLine.IExitCodeExceptionMapper;

public class ExceptionMapper implements IExitCodeExceptionMapper {
    @Override
    public int getExitCode(Throwable exception) {
        if (exception instanceof InvalidPathException) {
            return -1;
        } else if (exception instanceof ParseCancellationException) {
            Throwable cause = exception.getCause();
            if (cause instanceof RecognitionException) {
                return -4;
            }
            return -3;
        } else if (exception instanceof IOException) {
            return -2;
        }

        return 0;
    }
}
