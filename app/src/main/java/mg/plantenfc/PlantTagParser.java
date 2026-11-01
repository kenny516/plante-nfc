package mg.plantenfc;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Décode la charge utile d'un enregistrement NDEF Text (RTD_TEXT). */
public final class PlantTagParser {
    private PlantTagParser() {}
    public static String parse(byte[] payload) {
        if (payload == null || payload.length < 2) return null;
        int status = payload[0] & 0xff;
        int languageLength = status & 0x3f;
        int offset = 1 + languageLength;
        if ((status & 0x40) != 0 || offset >= payload.length) return null;
        String value = new String(Arrays.copyOfRange(payload, offset, payload.length),
                (status & 0x80) == 0 ? StandardCharsets.UTF_8 : StandardCharsets.UTF_16).trim();
        return value.matches("plante:[a-z0-9-]{1,40}") ? value.substring(7) : null;
    }
}
