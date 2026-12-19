package dev.xcrafttm.xcvelocitytools.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.velocitypowered.api.network.ProtocolVersion;
import org.junit.jupiter.api.Test;

class ProtocolVersionsTest {

    @Test
    void resolvesKeywordsVersionsAndNumbers() {
        assertEquals(ProtocolVersion.MAXIMUM_VERSION, ProtocolVersions.resolve("LATEST").orElseThrow());
        assertEquals(ProtocolVersion.MINIMUM_VERSION, ProtocolVersions.resolve("OLDEST").orElseThrow());
        assertEquals(ProtocolVersion.MINECRAFT_1_7_2, ProtocolVersions.resolve("1.7.2").orElseThrow());
        assertEquals(ProtocolVersion.MINECRAFT_1_21_4, ProtocolVersions.resolve("1.21.4").orElseThrow());
        assertEquals(ProtocolVersion.MINECRAFT_1_21_4, ProtocolVersions.resolve("769").orElseThrow());
        assertTrue(ProtocolVersions.resolve("not-a-version").isEmpty());
        assertFalse(ProtocolVersions.resolve("1.21.11").isEmpty());
    }
}
