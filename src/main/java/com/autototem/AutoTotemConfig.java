package com.autototem;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Config en  .minecraft/config/autototem.json
 *
 * enabled         : encendido/apagado (tambien con la tecla K)
 * delayTicks      : espera entre cada intercambio (20 ticks = 1 segundo)
 * healthThreshold : 0 = siempre mantiene un totem en la mano secundaria.
 *                   Si pones por ejemplo 10, solo lo pone cuando tu vida (+absorcion) sea <= 10 (5 corazones).
 */
public class AutoTotemConfig {

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autototem.json");

	public boolean enabled = true;
	public int delayTicks = 2;
	public float healthThreshold = 0.0f;

	public static AutoTotemConfig load() {
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				AutoTotemConfig loaded = GSON.fromJson(reader, AutoTotemConfig.class);
				if (loaded != null) {
					if (loaded.delayTicks < 0) loaded.delayTicks = 0;
					return loaded;
				}
			} catch (Exception e) {
				AutoTotemClient.LOGGER.warn("No se pudo leer autototem.json, usando valores por defecto", e);
			}
		}
		AutoTotemConfig fresh = new AutoTotemConfig();
		fresh.save();
		return fresh;
	}

	public void save() {
		try (Writer writer = Files.newBufferedWriter(FILE)) {
			GSON.toJson(this, writer);
		} catch (IOException e) {
			AutoTotemClient.LOGGER.warn("No se pudo guardar autototem.json", e);
		}
	}
}
