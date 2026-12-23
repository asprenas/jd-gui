package org.jd.gui.service.indexer;

import org.jd.gui.test.InMemoryContainer;
import org.jd.gui.test.ParserTestSupport;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ValueClassIndexerTest {
    @Test
    void indexesValueClassAndItsMembers() {
        InMemoryContainer container = new InMemoryContainer();
        container.add("Point.java", "package example; public value class Point { int x; int getX() { return x; } }".getBytes(StandardCharsets.UTF_8));
        var entry = container.getEntry("Point.java");
        var listener = ParserTestSupport.parse(entry, new JavaFileIndexerProvider.Listener(entry));
        assertTrue(listener.getTypeDeclarationSet().contains("example/Point"), listener.getTypeDeclarationSet().toString());
        assertTrue(listener.getFieldDeclarationSet().contains("x"));
        assertTrue(listener.getMethodDeclarationSet().contains("getX"));
    }
}
