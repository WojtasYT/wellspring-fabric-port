package net.mcreator.wellspring;

import net.mcreator.wellspring.init.WellspringModParticles;
import net.mcreator.wellspring.init.WellspringModModels;
import net.mcreator.wellspring.init.WellspringModFluids;
import net.mcreator.wellspring.init.WellspringModBlocks;

import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ClientModInitializer;

@Environment(EnvType.CLIENT)
public class WellspringModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Start of user code block mod constructor
		// End of user code block mod constructor
		WellspringModModels.clientLoad();
		WellspringModBlocks.clientLoad();
		WellspringModParticles.clientLoad();
		WellspringModFluids.clientLoad();
		// Start of user code block mod init
		// End of user code block mod init
	}
	// Start of user code block mod methods
	// End of user code block mod methods
}