package dev.twentyseven.client;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TwentySevenCommon implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("2027-client");

    @Override
    public void onInitialize() {
        LOGGER.info("2027 Client common initializer loaded.");
    }
}
