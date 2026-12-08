package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.ports.IdGenerator;

import java.util.UUID;

public class UuidIdGenerator implements IdGenerator {

    @Override
    public String generate() {
        return UUID.randomUUID().toString();
    }
}
