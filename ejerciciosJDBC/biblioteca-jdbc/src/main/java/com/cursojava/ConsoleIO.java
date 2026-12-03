package com.cursojava;

import java.io.Console;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;

public final class ConsoleIO {

    private ConsoleIO() {
    }

    public static Charset configure() {
        Console console = System.console();
        if (console == null) {
            return Charset.defaultCharset();
        }

        Charset charset = console.charset();
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, charset));
        return charset;
    }
}
