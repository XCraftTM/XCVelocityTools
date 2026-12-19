package dev.xcrafttm.xcvelocitytools.util;

import com.velocitypowered.api.network.ProtocolVersion;
import java.util.Locale;
import java.util.Optional;

public final class ProtocolVersions {

    private ProtocolVersions() {
    }

    public static Optional<ProtocolVersion> resolve(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }

        String trimmed = raw.trim();
        String upper = trimmed.toUpperCase(Locale.ROOT);
        if (upper.equals("LATEST") || upper.equals("MAX")) {
            return Optional.of(ProtocolVersion.MAXIMUM_VERSION);
        }
        if (upper.equals("OLDEST") || upper.equals("MIN")) {
            return Optional.of(ProtocolVersion.MINIMUM_VERSION);
        }

        if (isDigits(trimmed)) {
            try {
                ProtocolVersion byNumber = ProtocolVersion.getProtocolVersion(Integer.parseInt(trimmed));
                if (!byNumber.isUnknown()) {
                    return Optional.of(byNumber);
                }
            } catch (NumberFormatException ignored) {
                return Optional.empty();
            }
        }

        for (ProtocolVersion version : ProtocolVersion.values()) {
            if (version.isUnknown() || version.isLegacy()) {
                continue;
            }
            if (version.getVersionIntroducedIn().equalsIgnoreCase(trimmed)
                || version.getMostRecentSupportedVersion().equalsIgnoreCase(trimmed)) {
                return Optional.of(version);
            }
            for (String supported : version.getVersionsSupportedBy()) {
                if (supported.equalsIgnoreCase(trimmed)) {
                    return Optional.of(version);
                }
            }
        }

        String enumCandidate = "MINECRAFT_" + upper.replace('.', '_');
        try {
            return Optional.of(ProtocolVersion.valueOf(enumCandidate));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    private static boolean isDigits(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return !value.isEmpty();
    }
}
