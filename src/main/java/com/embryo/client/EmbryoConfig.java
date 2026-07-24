package com.embryo.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

/**
 * Framework config. Wrap radius is the Overworld finite radius in blocks;
 * Nether/End are 8x per design. Loaded from config/embryo-client.json.
 */
public class EmbryoConfig {
    public int wrapRadius = 100000;   // Overworld finite radius (blocks); Nether/End = 8x
    public boolean seamRender = true; // render duplicate world beyond boundary to hide seam
    public boolean loginGate = true;  // show login prompt until server auth gate passes

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File("config/embryo-client.json");

    public static EmbryoConfig load() {
        try {
            if (FILE.exists()) return GSON.fromJson(new FileReader(FILE), EmbryoConfig.class);
        } catch (Exception e) {
            // framework: fall back to defaults on any parse error
        }
        EmbryoConfig c = new EmbryoConfig();
        save(c);
        return c;
    }

    public static void save(EmbryoConfig c) {
        try {
            FILE.getParentFile().mkdirs();
            GSON.toJson(c, new FileWriter(FILE));
        } catch (Exception e) {
            // framework: ignore persistence failure
        }
    }
}
