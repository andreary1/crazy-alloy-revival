package com.crazyalloy.revival.client.alloy;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.alloy.AlloyArmorItem;
import com.crazyalloy.revival.alloy.AlloyComposition;
import com.crazyalloy.revival.alloy.AlloyEffectRule;
import com.crazyalloy.revival.alloy.AlloyEffectType;
import com.crazyalloy.revival.alloy.AlloyMaterial;
import com.crazyalloy.revival.alloy.AlloyMaterials;
import com.crazyalloy.revival.alloy.AlloyPiece;
import com.crazyalloy.revival.alloy.AlloyPoints;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModItems;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jspecify.annotations.Nullable;

/** Client side of Alloy Armor: icon tint, worn model and texture, tooltip. */
@EventBusSubscriber(modid = CrazyAlloyRevival.MOD_ID, value = Dist.CLIENT)
public final class AlloyClient {
    private AlloyClient() {}

    @SubscribeEvent
    static void onTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(CrazyAlloyRevival.id("alloy_section"), AlloySectionTint.CODEC);
    }

    @SubscribeEvent
    static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (AlloyPiece piece : AlloyPiece.values()) {
            event.registerLayerDefinition(AlloyArmorModels.layer(piece), () -> AlloyArmorModels.create(piece));
        }
    }

    @SubscribeEvent
    static void onReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(CrazyAlloyRevival.id("alloy_armor"), (ResourceManagerReloadListener) manager -> {
            AlloyArmorTextures.clear();
            AlloyArmorModels.clear();
        });
    }

    @SubscribeEvent
    static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        Minecraft.getInstance().execute(AlloyArmorTextures::clear);
    }

    @SubscribeEvent
    static void onClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public Model getHumanoidArmorModel(ItemStack stack, EquipmentClientInfo.LayerType layerType, Model original) {
                if (layerType == EquipmentClientInfo.LayerType.HUMANOID_BABY || !(stack.getItem() instanceof AlloyArmorItem item)) {
                    return original;
                }
                return AlloyArmorModels.model(item.piece());
            }

            @Override
            public @Nullable Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier fallback) {
                if (type == EquipmentClientInfo.LayerType.HUMANOID_BABY || !(stack.getItem() instanceof AlloyArmorItem item)) {
                    return null;
                }
                return AlloyArmorTextures.texture(item.piece(), AlloyArmorItem.composition(stack));
            }
        }, ModItems.ALLOY_ARMOR.stream().map(d -> (net.minecraft.world.item.Item) d.get()).toArray(net.minecraft.world.item.Item[]::new));
    }

    // ------------------------------------------------------------------------------------------------------ tooltip
    @SubscribeEvent(priority = EventPriority.LOW)
    static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof AlloyArmorItem item)) {
            return;
        }
        List<Component> lines = event.getToolTip();
        int at = Math.min(lines.size(), 1 + countDesc(lines));
        List<Component> add = new ArrayList<>();
        AlloyComposition c = AlloyArmorItem.composition(stack);
        if (c == null) {
            add.add(Component.translatable("tooltip.crazyalloy_revival.alloy.no_composition").withStyle(ChatFormatting.RED));
            lines.addAll(at, add);
            return;
        }
        add.add(Component.translatable("tooltip.crazyalloy_revival.alloy.points", pointList(c.points())).withStyle(ChatFormatting.GRAY));
        if (Minecraft.getInstance().hasShiftDown()) {
            add.add(Component.translatable("tooltip.crazyalloy_revival.alloy.composition").withStyle(ChatFormatting.GRAY));
            for (int s = 0; s < c.sections().size(); s++) {
                Component region = s < item.piece().sections()
                        ? Component.translatable("alloy_armor.crazyalloy_revival.region." + item.piece().region(s))
                        : Component.literal(String.valueOf((char) ('A' + s)));
                add.add(Component.translatable("tooltip.crazyalloy_revival.alloy.section", region, materialName(c.material(s)))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        } else {
            add.add(Component.translatable("tooltip.crazyalloy_revival.alloy.shift").withStyle(ChatFormatting.DARK_GRAY));
        }
        Player player = event.getEntity();
        if (player != null) {
            boolean worn = player.getItemBySlot(item.piece().slot()) == stack;
            Map<Identifier, Integer> now = AlloyPoints.equipped(player);
            Map<Identifier, Integer> after = worn ? now : AlloyPoints.equippedReplacing(player, item.piece().slot(), stack);
            if (worn) {
                add.add(Component.translatable("tooltip.crazyalloy_revival.alloy.worn", pointList(now)).withStyle(ChatFormatting.BLUE));
            } else {
                add.add(Component.translatable("tooltip.crazyalloy_revival.alloy.if_worn", changeList(now, after)).withStyle(ChatFormatting.BLUE));
            }
            for (Map.Entry<Identifier, Integer> e : after.entrySet()) {
                add.add(effectLine(e.getKey(), e.getValue()));
            }
        }
        lines.addAll(at, add);
    }

    /** Lines right after the name that are item descriptions (added by CrazyAlloyRevivalClient#onTooltip). */
    private static int countDesc(List<Component> lines) {
        int n = 0;
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t && t.getKey().contains(".desc")) {
                n++;
            } else {
                break;
            }
        }
        return n;
    }

    public static MutableComponent materialName(Identifier id) {
        return AlloyMaterials.byId(id).map(m -> m.displayName().copy().withColor(m.palette()[3]))
                .orElse(Component.translatable("alloy_material.crazyalloy_revival.unknown").withStyle(ChatFormatting.DARK_GRAY));
    }

    public static Component pointList(Map<Identifier, Integer> points) {
        if (points.isEmpty()) {
            return Component.translatable("tooltip.crazyalloy_revival.alloy.none");
        }
        MutableComponent out = Component.empty();
        boolean first = true;
        for (AlloyMaterial m : AlloyMaterials.all()) {
            Integer n = points.get(m.id());
            if (n == null) {
                continue;
            }
            if (!first) {
                out.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
            }
            out.append(Component.translatable("tooltip.crazyalloy_revival.alloy.point", materialName(m.id()), n));
            first = false;
        }
        return out;
    }

    private static Component changeList(Map<Identifier, Integer> now, Map<Identifier, Integer> after) {
        Set<Identifier> ids = new LinkedHashSet<>();
        for (AlloyMaterial m : AlloyMaterials.all()) {
            if (now.containsKey(m.id()) || after.containsKey(m.id())) {
                ids.add(m.id());
            }
        }
        if (ids.isEmpty()) {
            return Component.translatable("tooltip.crazyalloy_revival.alloy.none");
        }
        MutableComponent out = Component.empty();
        boolean first = true;
        for (Identifier id : ids) {
            int a = now.getOrDefault(id, 0);
            int b = after.getOrDefault(id, 0);
            if (!first) {
                out.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
            }
            ChatFormatting arrow = b > a ? ChatFormatting.GREEN : b < a ? ChatFormatting.RED : ChatFormatting.GRAY;
            out.append(Component.translatable("tooltip.crazyalloy_revival.alloy.change", materialName(id), a,
                    Component.literal(String.valueOf(b)).withStyle(arrow)));
            first = false;
        }
        return out;
    }

    /** "Jade: +6% speed" for a total of points (as the config of this client describes it). */
    public static Component effectLine(Identifier material, int points) {
        AlloyEffectRule rule = RevivalConfig.alloyRule(material);
        if (rule.type() != AlloyEffectType.NONE && points < rule.minPoints()) {
            return Component.translatable("tooltip.crazyalloy_revival.alloy.locked", materialName(material), rule.minPoints()).withStyle(ChatFormatting.DARK_GRAY);
        }
        return Component.translatable("tooltip.crazyalloy_revival.alloy.effect", materialName(material), effectText(rule, points)).withStyle(ChatFormatting.GRAY);
    }

    public static Component effectText(AlloyEffectRule rule, int points) {
        double v = rule.value(points);
        if (rule.type().unit().equals("%")) {
            v *= 100.0;
        }
        String number = v == Math.rint(v) ? String.valueOf((long) v) : String.format(java.util.Locale.ROOT, "%.1f", v);
        return Component.translatable(rule.type().translationKey(), number);
    }
}
