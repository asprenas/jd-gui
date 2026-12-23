package org.jd.gui.view.component;

import org.jd.gui.test.InMemoryContainer;
import org.jd.gui.test.MultiReleaseJarFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.jd.gui.service.type.ClassFileTypeFactoryProvider;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

import javax.tools.ToolProvider;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JDCore140RegressionTest {
    @Test
    void readsJava28PreviewMetadataWithoutChangingDecompilerInput() throws Exception {
        ClassWriter writer = new ClassWriter(0);
        writer.visit(Opcodes.V28 | Opcodes.V_PREVIEW, Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL,
                "Point", null, "java/lang/Object", null);
        writer.visitEnd();
        InMemoryContainer container = new InMemoryContainer();
        container.add("Point.class", writer.toByteArray());
        var entry = container.getEntry("Point.class");
        var api = MultiReleaseJarFixture.api();
        assertEquals("Point", new ClassFileTypeFactoryProvider().make(api, entry, null).getName());
        String output = new ClassFilePage(api, entry).getText();
        assertTrue(output.contains("value class Point"), output);
    }

    @Test
    void preservesRecordComponentNamesWithoutDebugInfo(@TempDir Path dir) throws Exception {
        Path source = dir.resolve("Point.java");
        Files.writeString(source, "public record Point(int horizontal, String label) {}\n");
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "-g:none", "-d", dir.toString(), source.toString()));
        InMemoryContainer container = new InMemoryContainer();
        container.add("Point.class", Files.readAllBytes(dir.resolve("Point.class")));
        String output = new ClassFilePage(MultiReleaseJarFixture.api(), container.getEntry("Point.class")).getText();
        assertTrue(output.contains("int horizontal"), output);
        assertTrue(output.contains("String label"), output);
        Path restored = dir.resolve("restored/Point.java");
        Files.createDirectories(restored.getParent());
        Files.writeString(restored, output);
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "-d", dir.resolve("recompiled").toString(), restored.toString()), output);
    }
}
