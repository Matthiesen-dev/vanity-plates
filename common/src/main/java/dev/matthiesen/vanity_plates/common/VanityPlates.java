package dev.matthiesen.vanity_plates.common;

import dev.faststats.Token;
import dev.matthiesen.matthiesen_core.common.AbstractCommonMod;
import dev.matthiesen.matthiesen_core.common.api.events.PlatformEvents;
import dev.matthiesen.matthiesen_core.common.api.events.observable.EventObservable;
import dev.matthiesen.matthiesen_core.common.api.platform.loader.ModConfigType;
import dev.matthiesen.vanity_plates.common.commands.VanityCommand;
import dev.matthiesen.vanity_plates.common.config.VPConfig;
import org.jetbrains.annotations.NotNull;

public final class VanityPlates extends AbstractCommonMod {
    public static final String MOD_ID = "vanity_plates";
    private static final String MOD_NAME = "Vanity Plates";
    private static @Token final String METRICS_TOKEN = "15f018eba784241058551101acde151d";
    private static volatile EventObservable.Subscription configSubscription;

    public static final VanityPlates INSTANCE = new VanityPlates();

    public VanityPlates() {
        super(MOD_ID, MOD_NAME);
    }

    @Override
    public void initialize() {
        super.initialize();
        registerModConfig(MOD_ID, ModConfigType.SERVER, VPConfig.SERVER_SPEC, modConfigPath("server"));
        registerModConfig(MOD_ID, ModConfigType.SERVER, VPConfig.GUI_SPEC, modConfigPath("gui"));

        getCommandsRegistryManager().registerCommand(VanityCommand.CMD);

        PlatformEvents.SERVER_STARTED.subscribe(event -> {
            createInfoLog("Server started, setting up");
            configSubscription = PlatformEvents.CONFIG_RELOADING(MOD_ID).subscribe(configEvent -> {
                if (configEvent.config().type() == ModConfigType.SERVER) {
                    VPConfig.clearAvailablePlatesCache();
                    createInfoLog("Cleared available plates cache due to server config reload");
                }
            });
        });
        PlatformEvents.SERVER_STOPPING.subscribe(event -> {
            if (configSubscription != null) {
                configSubscription.unsubscribe();
                configSubscription = null;
            }
        });

        createInfoLog("Initialized");
    }

    @Override
    public @Token @NotNull String getMetricsToken() {
        return METRICS_TOKEN;
    }
}
