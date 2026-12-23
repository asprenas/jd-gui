/*
 * Copyright (c) 2008-2019 Emmanuel Dupuy.
 * This project is distributed under the GPLv3 license.
 * This is a Copyleft license that gives the user the right to use,
 * copy and modify the code freely for non-commercial purposes.
 */

package org.jd.gui.util.parser.antlr;

import org.jd.gui.test.InMemoryContainer;
import org.jd.gui.test.ParserTestSupport;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Every fixture (Java 7 to Java 24) must be parsed without lexer or parser error.
 */
public class JavaGrammarSyntaxTest {
    @Test
    public void parsesNewerJavaPatternsAndValueClasses() {
        List<String> sources = List.of(
                "class Patterns { boolean test(long x) { return x instanceof int i; } }",
                "class Patterns { int test(Object x) { return switch (x) { case int i when i > 0 -> i; default -> 0; }; } }",
                "class Patterns { record R(long x) {} boolean test(Object x) { return x instanceof R(int i); } }",
                "public value class Point { final int x; Point(int x) { this.x = x; } }",
                "class value { int value; value(value value) { this.value = value.value; } }");
        for (String source : sources) {
            List<String> errors = new ArrayList<>();
            BaseErrorListener listener = new BaseErrorListener() {
                @Override
                public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int column, String message, RecognitionException exception) {
                    errors.add(line + ":" + column + " " + message);
                }
            };
            JavaLexer lexer = new JavaLexer(CharStreams.fromString(source));
            lexer.removeErrorListeners();
            lexer.addErrorListener(listener);
            JavaParser parser = new JavaParser(new CommonTokenStream(lexer));
            parser.removeErrorListeners();
            parser.addErrorListener(listener);
            parser.compilationunit();
            assertEquals(List.of(), errors, source);
        }
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("org.jd.gui.test.ParserTestSupport#allFixtures")
    public void testNoSyntaxError(String root, String path) {
        InMemoryContainer container = InMemoryContainer.fromResources(root);
        List<String> errors = ParserTestSupport.syntaxErrors(container.getEntry(path));

        assertEquals(List.of(), errors, "Syntax errors in " + root + '/' + path);
    }
}
