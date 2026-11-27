package net.fyredeft.legacyboost.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** User-editable config. Experimental optimizations are disabled by default. */
public final class LegacyBoostConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("legacyboost.json");
    private static LegacyBoostConfig INSTANCE = defaults();

    public Lod lod = new Lod();
    public Core core = new Core();
    public Map<String, Boolean> optimizations = new LinkedHashMap<String, Boolean>();
    public Aggressive aggressive = new Aggressive();

    public static final class Lod {
        public double tier0Max = 16.0, tier1Max = 32.0, tier2Max = 48.0;
        public double hostileMax = 40.0, passiveMax = 28.0, droppedItemMax = 16.0, xpOrbMax = 12.0;
        public boolean enableEntityDistanceCaps = true, enableHardDistanceCull = true;
    }
    public static final class Core {
        public boolean sphereFirstFrustum = true, voxelOcclusion = false, blockFaceCulling = false;
        public boolean fastTrig4096 = true, unfocusedThrottle = false, framePacing = true, ramCaches = true;
        public int unfocusedFps = 5;
    }
    public static final class Aggressive {
        public boolean halfRateAnimations = false, hollowLeaves = false, forceNearestFiltering = false;
        public boolean alphaCutoffTranslucency = false, greedyQuadMerging = false, nuclearBlockEntitySkip = false;
        public boolean viewportScaler = false;
        public double viewportScale = 0.75;
        public boolean adaptiveHitboxFallback = false, asyncChunkUpload = false, frozenLighting = false;
    }

    private static final String[] KEYS = {
        "entity_type_caps","painting_backface_culling","block_entity_tiered_culling","particle_distance_rejection","underground_weather_culling",
        "map_frame_detail_culling","armor_held_item_lod","nametag_distance_culling","enchantment_glint_removal","flat_clouds",
        "entity_shadow_culling","beacon_distance_clamp","foliage_distance_culling","rail_redstone_carpet_culling","torch_lantern_chain_simplification",
        "water_lava_surface_culling","underground_sky_culling","sign_text_distance_culling","banner_pattern_lod","clustered_item_xp_culling",
        "portal_starfield_simplification","cobweb_vine_backface_culling","falling_block_entity_cap","vehicle_passenger_lod","block_break_overlay_culling",
        "gl_state_deduplication","texture_bind_cache","offscreen_texture_animation_skip","smart_fog_clamping","draw_call_batching",
        "mipmap_level_cap","hud_vertex_cache","translucent_sort_throttle","matrix_stack_pooling","sky_dome_reduction",
        "vbo_buffer_reuse","alpha_test_batching","lightmap_update_deduplication","gl_error_polling_reduction","font_glyph_batching",
        "gui_item_render_cache","scissor_state_cache","line_width_state_cache","vertex_attribute_cache","weather_strip_reduction",
        "liquid_normal_cache","selection_box_cache","vignette_pass_skip","underwater_fog_simplification","screenshot_readback_optimization",
        "fast_sqrt","biome_color_cache","voxel_shape_collision_cache","client_light_update_batching","chunk_upload_budget",
        "offscreen_mob_look_math_skip","particle_noise_table","audio_range_early_exit","thread_priority_balancing","empty_chunk_section_skip",
        "mutable_blockpos_loops","direction_lookup_cache","blockstate_fluid_fast_path","distant_entity_tick_throttle","redstone_color_table",
        "chunk_visibility_bitmasks","entity_bounding_box_cache","profiler_overhead_reduction","camera_math_simplification","weather_particle_rate_limit",
        "world_border_beacon_uv_cache","chunk_unload_batching","blockpos_hash_mixer","empty_section_raycast_skip","xorshift_visual_rng",
        "bakedquad_vertex_deduplication","blockstate_property_map_sharing","multipart_model_bitmask_cache","nbt_key_string_deduplication","particle_object_pool",
        "font_glyph_width_cache","post_load_cache_cleanup","datafixer_lazy_initialization","resource_index_hash_cache","model_identifier_deduplication",
        "vertexformat_array_cache","lighting_nibble_pool","datatracker_primitive_lookup","sound_instance_pool","chat_buffer_cap",
        "bakedmodel_face_list_trim","biome_id_compression","texture_atlas_native_buffer_release","recipe_book_lazy_cache","packet_buffer_reuse",
        "direction_offset_arrays","block_entity_fast_iteration","itemstack_empty_fast_path","f3_debug_string_cache","direct_buffer_allocator"
    };

    private LegacyBoostConfig() {
        for (String key : KEYS) optimizations.put(key, Boolean.FALSE);
    }
    private static LegacyBoostConfig defaults() { return new LegacyBoostConfig(); }
    public static LegacyBoostConfig get() { return INSTANCE; }

    public static synchronized void load() {
        if (!Files.exists(FILE)) { INSTANCE = defaults(); save(); return; }
        try (Reader reader = Files.newBufferedReader(FILE)) {
            LegacyBoostConfig loaded = GSON.fromJson(reader, LegacyBoostConfig.class);
            INSTANCE = loaded == null ? defaults() : loaded;
            if (INSTANCE.optimizations == null) INSTANCE.optimizations = new LinkedHashMap<String, Boolean>();
            for (String key : KEYS) if (!INSTANCE.optimizations.containsKey(key)) INSTANCE.optimizations.put(key, Boolean.FALSE);
            if (INSTANCE.lod == null) INSTANCE.lod = new Lod();
            if (INSTANCE.core == null) INSTANCE.core = new Core();
            if (INSTANCE.aggressive == null) INSTANCE.aggressive = new Aggressive();
            save();
        } catch (Exception ex) {
            System.err.println("[LegacyBoost] Config read failed; safe defaults loaded: " + ex.getMessage());
            INSTANCE = defaults(); save();
        }
    }
    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) { GSON.toJson(INSTANCE, writer); }
        } catch (IOException ex) {
            System.err.println("[LegacyBoost] Config save failed: " + ex.getMessage());
        }
    }
    public static boolean enabled(String key) {
        Boolean value = INSTANCE.optimizations.get(key);
        return value != null && value.booleanValue();
    }
}
