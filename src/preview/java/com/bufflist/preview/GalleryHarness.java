package com.bufflist.preview;

import com.bufflist.BuffListConfig;
import com.bufflist.BuffListSettingsScreen;
import com.bufflist.EffectListRenderer;
import com.bufflist.HudPositionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** 仅开发用：-Dbufflist.gallery=true 时按当前版本出展示图（MC百科/CurseForge），截到 run/screenshots/gallery_*.png 后退出。 */
@Mod.EventBusSubscriber(modid = "bufflist", value = Dist.CLIENT)
public final class GalleryHarness {
    private static final boolean ON = Boolean.getBoolean("bufflist.gallery");
    private static boolean started;
    private static int ticks = -1;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (!ON || e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (!started && mc.getOverlay() == null && mc.level == null
                && (mc.screen instanceof TitleScreen || mc.screen instanceof AccessibilityOnboardingScreen)) {
            started = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.onboardAccessibility = false;
            mc.options.hideGui = false;
            String name = "gallery" + System.currentTimeMillis();
            LevelSettings ls = new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.PEACEFUL, true,
                    new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(name, ls, new WorldOptions(12345L, false, false),
                    WorldPresets::createNormalWorldDimensions);
            return;
        }
        if (mc.player == null || mc.getSingleplayerServer() == null) return;
        ticks++;
        switch (ticks) {
            case 60 -> {
                BuffListConfig.INVENTORY_ENABLED.set(true);
                BuffListConfig.setCustomPos(-1, -1);
                BuffListConfig.INVENTORY_SIDE.set(BuffListConfig.Side.AUTO);
                BuffListConfig.HUD_ENABLED.set(true);
                BuffListConfig.HUD_MODE.set(BuffListConfig.HudMode.VANILLA);
                BuffListConfig.setHudPos(-1, -1);
                BuffListConfig.DESC_MODE.set(BuffListConfig.DescMode.SHIFT);
                BuffListConfig.SHOW_TOOLTIP.set(true);
                String[] fx = {
                        "speed 3600 1", "jump_boost 600 0", "regeneration 1200 2", "strength infinite 1",
                        "resistance 3600 1", "fire_resistance 1800 0", "night_vision 2400 0", "water_breathing 900 0",
                        "haste 1200 1", "health_boost infinite 1", "luck 300 0",
                        "poison 400 0", "absorption 600 1", "weakness 300 0",
                };
                for (String f : fx) cmd(mc, "effect give @s minecraft:" + f + " true"); // 隐藏粒子，免得挡镜头
                cmd(mc, "give @s minecraft:diamond_sword");
                cmd(mc, "give @s minecraft:golden_apple 16");
                cmd(mc, "give @s minecraft:bread 32");
                cmd(mc, "time set 1000");
                cmd(mc, "weather clear");
            }
            // 1. 背包列表（右上角小标签：齿轮 = 设置，十字 = 拖动）
            case 110 -> { mc.setScreen(new InventoryScreen(mc.player)); moveMouse(mc, 4, 4); }
            case 125 -> shot(mc, "gallery_1_inventory.png");
            // 2. Shift 说明：中毒（随等级的数值）
            case 130 -> { BuffListConfig.DESC_MODE.set(BuffListConfig.DescMode.ALWAYS); hover(mc, "poison"); }
            case 140 -> shot(mc, "gallery_2_tooltip_poison.png");
            // 3. 属性加成：急迫
            case 145 -> hover(mc, "haste");
            case 155 -> shot(mc, "gallery_3_tooltip_haste.png");
            // 4. 拖动面板到左上
            case 160 -> {
                BuffListConfig.DESC_MODE.set(BuffListConfig.DescMode.SHIFT);
                int[] b = EffectListRenderer.LAST_BUTTONS;
                moveMouse(mc, b[2] + 4, b[3] + 4);
                net.minecraftforge.client.ForgeHooksClient.onScreenMouseClickedPre(mc.screen, b[2] + 4, b[3] + 4, 0);
            }
            case 164 -> net.minecraftforge.client.ForgeHooksClient.onScreenMouseDragPre(mc.screen, 150, 60, 0, 0, 0);
            case 168 -> { net.minecraftforge.client.ForgeHooksClient.onScreenMouseDragPre(mc.screen, 90, 40, 0, 0, 0); moveMouse(mc, 90, 40); }
            case 176 -> shot(mc, "gallery_4_drag.png");
            case 178 -> {
                net.minecraftforge.client.ForgeHooksClient.onScreenMouseReleasedPre(mc.screen, 90, 40, 0);
                BuffListConfig.setCustomPos(-1, -1);
                moveMouse(mc, 4, 4);
            }
            // 5. 设置界面（从齿轮进入）
            case 182 -> mc.setScreen(new InventoryScreen(mc.player));
            case 190 -> {
                int[] b = EffectListRenderer.LAST_BUTTONS;
                net.minecraftforge.client.ForgeHooksClient.onScreenMouseClickedPre(mc.screen, b[0] + 4, b[1] + 4, 0);
                moveMouse(mc, 4, 4);
            }
            case 205 -> shot(mc, "gallery_5_settings.png");
            // 6. 常驻显示改成列表，调整位置界面
            case 210 -> {
                BuffListConfig.HUD_MODE.set(BuffListConfig.HudMode.LIST);
                mc.setScreen(new HudPositionScreen(null));
            }
            case 216 -> {
                int sw = mc.getWindow().getGuiScaledWidth();
                int[] l = boxCenter(mc);
                mc.screen.mouseClicked(l[0], l[1], 0);
                mc.screen.mouseDragged(l[0] - 40, l[1] - 10, 0, 0, 0);
                mc.screen.mouseDragged(l[0] - 90, l[1] - 20, 0, 0, 0);
                moveMouse(mc, l[0] - 90, l[1] - 20);
            }
            case 224 -> shot(mc, "gallery_6_hud_position.png");
            case 226 -> { int[] l = boxCenter(mc); mc.screen.mouseReleased(l[0], l[1], 0); mc.screen.onClose(); }
            // 7. 游戏内 HUD 列表
            case 230 -> { mc.setScreen(null); moveMouse(mc, 4, 4); }
            case 260 -> shot(mc, "gallery_7_hud_list.png");
            // 8. 对比用：关掉背包列表的原版样子
            case 262 -> { BuffListConfig.INVENTORY_ENABLED.set(false); mc.setScreen(new InventoryScreen(mc.player)); moveMouse(mc, 4, 4); }
            case 268 -> shot(mc, "gallery_0_vanilla.png");
            case 270 -> {
                BuffListConfig.INVENTORY_ENABLED.set(true);
                mc.setScreen(null);
                BuffListConfig.setHudPos(-1, -1);
                BuffListConfig.HUD_MODE.set(BuffListConfig.HudMode.VANILLA);
                BuffListConfig.save();
                mc.stop();
            }
            default -> {}
        }
    }

    /** HudPositionScreen 里列表框的中心（反射读 boxX/boxY/boxW/boxH）。 */
    private static int[] boxCenter(Minecraft mc) {
        try {
            int[] v = new int[4];
            String[] f = {"boxX", "boxY", "boxW", "boxH"};
            for (int i = 0; i < 4; i++) {
                var fld = HudPositionScreen.class.getDeclaredField(f[i]);
                fld.setAccessible(true);
                v[i] = fld.getInt(mc.screen);
            }
            return new int[]{v[0] + v[2] / 2, v[1] + v[3] / 2};
        } catch (Exception ex) { throw new RuntimeException(ex); }
    }

    private static void hover(Minecraft mc, String path) {
        for (var en : EffectListRenderer.LAST_ROWS.entrySet()) {
            MobEffect eff = en.getKey();
            if (ForgeRegistries.MOB_EFFECTS.getKey(eff).getPath().equals(path)) {
                int[] r = en.getValue();
                moveMouse(mc, r[0] + r[2] / 2.0, r[1] + r[3] / 2.0);
                return;
            }
        }
    }

    private static void moveMouse(Minecraft mc, double x, double y) {
        double sc = mc.getWindow().getGuiScale();
        try {
            for (String f : new String[]{"xpos", "ypos"}) {
                var fld = net.minecraft.client.MouseHandler.class.getDeclaredField(f);
                fld.setAccessible(true);
                fld.setDouble(mc.mouseHandler, (f.equals("xpos") ? x : y) * sc);
            }
        } catch (Exception ex) { throw new RuntimeException(ex); }
    }

    private static void cmd(Minecraft mc, String c) {
        var server = mc.getSingleplayerServer();
        server.execute(() -> server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withEntity(server.getPlayerList().getPlayers().get(0))
                        .withPermission(4).withSuppressedOutput(), c));
    }

    private static void shot(Minecraft mc, String file) {
        Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), msg -> {});
    }
}
