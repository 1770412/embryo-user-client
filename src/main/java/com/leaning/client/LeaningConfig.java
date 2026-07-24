package com.leaning.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

/**
 * Framework config. Wrap radius is the Overworld finite radius in blocks;
 * Nether/End are 8x per design. Loaded from config/leaning-client.json.
 */
public class LeaningConfig {
    public int wrapRadius = 100000;   // Overworld finite radius (blocks); Nether/End = 8x
    public boolean seamRender = true; // render duplicate world beyond boundary to hide seam
    public boolean loginGate = true;  // show login prompt until server auth gate passes

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File("config/leaning-client.json");

    public static LeaningConfig load() {
        try {
            if (FILE.exists()) return GSON.fromJson(new FileReader(FILE), LeaningConfig.class);
        } catch (Exception e) {
            // framework: fall back to defaults on any parse error
        }
        LeaningConfig c = new LeaningConfig();
        save(c);
        return c;
    }

    public static void save(LeaningConfig c) {
        try {
            FILE.getParentFile().mkdirs();
            GSON.toJson(c, new FileWriter(FILE));
        } catch (Exception e) {
            // framework: ignore persistence failure
        }
    }
}
