package dev.eriksonn.aeronautics.config.server;

import dev.simulated_team.simulated.api.config.ConfigBase;

public class AeroKinetics extends ConfigBase {

	public final AeroStress stressValues = this.nested(1, AeroStress::new, Comments.stress);

	@Override
	public String getName() {
		return "kinetics";
	}

	private static class Comments {
		static String stress = "Fine tune the kinetic stats of individual components";
	}
}
