package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.RoomCodeGenerator;

import java.security.SecureRandom;
import java.util.Random;

public class RandomRoomCodeGenerator implements RoomCodeGenerator {
    public static final String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    public static final int length = 6;

    private final Random random = new SecureRandom();

    @Override
    public String generate() {
        StringBuilder code = new StringBuilder();
        for (int index = 0; index < length; index++) {
            code.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return code.toString();
    }
}
