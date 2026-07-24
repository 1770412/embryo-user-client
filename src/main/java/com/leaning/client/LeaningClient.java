package com.leaning.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 棱凝 leaning user-client framework mod.
 * Module wiring (seam / auth / menu) is filled in once specifics are confirmed.
 */
public class LeaningClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("leaning-client");
    public static LeaningConfig CONFIG = LeaningConfig.load();

    @Override
    public void onInitializeClient() {
        LOGGER.info("棱凝 leaning client framework init (wrapRadius={}, seamRender={}, loginGate={})",
                CONFIG.wrapRadius, CONFIG.seamRender, CONFIG.loginGate);

        // TODO(frame): wire render/seam (duplicate world beyond boundary by wrapRadius)
        // TODO(frame): wire auth/ui (login prompt driven by server auth gate)
        // TODO(frame): wire menu/ui (death point / waypoint / shops)
        // TODO(frame): wire hud (login state / coords / wrap indicator)

        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> LOGGER.info("棱凝 leaning client ready"));
    }
}
