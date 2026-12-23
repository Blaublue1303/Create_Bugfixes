package io.github.blaublue1303.createfixes.client;

import com.simibubi.create.content.trains.CameraDistanceModifier;

import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Resets the zoomed-out train camera when the player leaves the world while driving, as in Create's next version. */
public final class TrainCameraReset {
	private TrainCameraReset() {}

	public static void register() {
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> CameraDistanceModifier.reset());
	}
}
