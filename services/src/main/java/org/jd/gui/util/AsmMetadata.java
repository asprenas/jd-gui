package org.jd.gui.util;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.InputStream;

public final class AsmMetadata {
    private AsmMetadata() {}

    public static ClassReader read(InputStream input) throws IOException {
        byte[] bytes = input.readAllBytes();
        if (bytes.length >= 8 && bytes[4] == -1 && bytes[5] == -1 && bytes[6] == 0 && bytes[7] == Opcodes.V28) {
            bytes[4] = bytes[5] = 0;
        }
        return new ClassReader(bytes);
    }
}
