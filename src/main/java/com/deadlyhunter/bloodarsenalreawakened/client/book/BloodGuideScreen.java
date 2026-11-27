package com.deadlyhunter.bloodarsenalreawakened.client.book;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BloodGuideScreen extends Screen {
    private static final ResourceLocation BOOK = BARMain.id("textures/gui/blood_guide.png");
    private static final ResourceLocation SMUDGE = BARMain.id("textures/gui/blood_smudge.png");
    private static final ResourceLocation SEAL = BARMain.id("textures/gui/blood_seal.png");

    private static final int WIDTH = 360;
    private static final int HEIGHT = 232;
    private static final int LEFT_X = 24;
    private static final int RIGHT_X = 192;
    private static final int PAGE_W = 144;
    private static final int TOP = 20;
    private static final int BOTTOM = 206;
    private static final int ROW_HEIGHT = 17;
    private static final int LINE_HEIGHT = 10;
    private static final int ICON = 16;
    private static final int SLOT = 18;
    private static final int MODEL_H = 74;

    private static final int INK = 0xFF5C1014;
    private static final int INK_DARK = 0xFF3C080C;
    private static final int INK_BRIGHT = 0xFFA01818;
    private static final int FADED = 0xFF8A6A52;
    private static final int RULE = 0xFFA03028;
    private static final int HOVER = 0x26801818;
    private static final int SELECTED = 0x40801818;

    private static final long LINE_DELAY = 70L;
    private static final long LINE_FADE = 160L;
    private static final long TURN_TIME = 260L;

    private int leftPos;
    private int topPos;

    @Nullable
    private BookCategory category;
    @Nullable
    private BookEntry entry;
    private int page;
    private int listScroll;
    private int textScroll;

    private final List<Row> rows = new ArrayList<>();
    private final List<ItemHit> itemHits = new ArrayList<>();
    private Rect prevRect = Rect.EMPTY;
    private Rect nextRect = Rect.EMPTY;
    private Rect modelRect = Rect.EMPTY;

    private final Map<Item, Target> links = new HashMap<>();
    @Nullable
    private List<BookCategory> linkSource;
    private final Map<ResourceLocation, Entity> subjects = new HashMap<>();
    @Nullable
    private ArmorStand armourStand;

    private long revealStart;
    private boolean opened;
    private long turnStart;
    private int turnDir;
    private float spin;
    private boolean dragging;
    private double lastDragX;

    @Nullable
    private static String lastCategory;
    @Nullable
    private static String lastEntry;
    private static int lastPage;

    public BloodGuideScreen() {
        super(Component.literal(BloodGuide.TITLE));
        restore();
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new BloodGuideScreen());
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - WIDTH) / 2;
        this.topPos = (this.height - HEIGHT) / 2;
        if (!opened) {
            opened = true;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 0.8F, 0.4F));
        }
        resetReveal();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void resetReveal() {
        revealStart = Util.getMillis();
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg);
        RenderSystem.enableBlend();
        gg.blit(BOOK, leftPos, topPos, 0, 0, WIDTH, HEIGHT, 512, 256);
        itemHits.clear();
        drawLeftPage(gg, mouseX, mouseY);
        drawRightPage(gg, mouseX, mouseY, partialTick);
        drawTurn(gg);
        super.render(gg, mouseX, mouseY, partialTick);
        if (modelRect.contains(mouseX, mouseY) && !dragging) {
            gg.renderTooltip(this.font, Component.literal("Drag to turn"), mouseX, mouseY);
        }

        for (ItemHit hit : itemHits) {
            if (!hit.rect.contains(mouseX, mouseY)) continue;
            Target target = linkFor(hit.stack);
            if (target == null) {
                gg.renderTooltip(this.font, hit.stack, mouseX, mouseY);
            } else {
                List<Component> tooltip = new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), hit.stack));
                tooltip.add(Component.literal("§8Click to open: §7" + target.entry().name()));
                gg.renderTooltip(this.font, tooltip, Optional.empty(), mouseX, mouseY);
            }
            break;
        }
    }

    private void drawLeftPage(GuiGraphics gg, int mouseX, int mouseY) {
        rows.clear();
        int x = leftPos + LEFT_X;
        int y = topPos + TOP;
        String header = category == null ? BloodGuide.TITLE : category.name();
        gg.drawString(this.font, header, x, y, INK_DARK, false);
        gg.fill(x, y + 11, x + PAGE_W, y + 12, RULE);

        int top = y + 17;
        int visible = (topPos + BOTTOM - top) / ROW_HEIGHT;
        List<Row> all = new ArrayList<>();
        if (category == null) {
            for (BookCategory c : BloodGuide.categories()) all.add(new Row(c.name(), c.icon(), c, null));
        } else {
            all.add(new Row("‹  Back", ItemStack.EMPTY, null, null));
            for (BookEntry e : category.entries()) all.add(new Row(e.name(), e.icon(), category, e));
        }
        listScroll = Mth.clamp(listScroll, 0, Math.max(0, all.size() - visible));

        for (int i = 0; i < visible && i + listScroll < all.size(); i++) {
            Row row = all.get(i + listScroll);
            int rowY = top + i * ROW_HEIGHT;
            Rect rect = new Rect(x - 3, rowY, PAGE_W + 3, ROW_HEIGHT - 1);
            row.rect = rect;
            rows.add(row);
            boolean selected = row.entry != null && row.entry == entry;
            boolean hovered = rect.contains(mouseX, mouseY);
            if (selected) gg.fill(rect.x, rect.y, rect.x + rect.w, rect.y + rect.h, SELECTED);
            else if (hovered) gg.fill(rect.x, rect.y, rect.x + rect.w, rect.y + rect.h, HOVER);

            int textX = x + 3;
            if (!row.icon.isEmpty()) {
                gg.renderItem(row.icon, x, rowY);
                textX = x + ICON + 4;
            }
            boolean locked = row.entry != null && !GuideDiscoveries.known(row.entry.unlock());
            String label = trim(row.label, PAGE_W - (textX - x) - 4);
            int color = locked ? FADED : selected ? INK_BRIGHT : hovered ? INK_DARK : INK;
            if (selected && !locked) gg.drawString(this.font, "›", x - 8, rowY + 4, INK_BRIGHT, false);
            gg.drawString(this.font, label, textX, rowY + 4, color, false);
            if (locked) smudge(gg, textX - 2, rowY + 1, this.font.width(label) + 6, 13, row.label.hashCode());
            else if (selected) gg.fill(textX, rowY + 13, textX + this.font.width(label), rowY + 14, RULE);
        }
        if (all.size() > visible) drawScrollbar(gg, x + PAGE_W + 2, top, visible * ROW_HEIGHT, all.size(), visible, listScroll);
    }

    private void drawRightPage(GuiGraphics gg, int mouseX, int mouseY, float partial) {
        int x = leftPos + RIGHT_X;
        int top = topPos + TOP;
        int bottom = topPos + BOTTOM;
        modelRect = Rect.EMPTY;

        String heading;
        String body;
        List<ItemStack> items = List.of();
        BookRecipes.View recipe = null;
        BookModel model = null;
        boolean locked = false;

        if (entry != null) {
            BookPage current = entry.pages().get(Mth.clamp(page, 0, entry.pages().size() - 1));
            heading = current.title() != null ? current.title() : entry.name();
            body = current.body();
            items = current.items();
            recipe = current.recipe();
            model = current.model();
            locked = !GuideDiscoveries.known(entry.unlock()) || !GuideDiscoveries.known(current.unlock());
        } else if (category != null) {
            heading = category.name();
            body = "§7" + category.blurb() + "\n\n§8Choose an entry on the left.";
        } else {
            heading = "The Arsenal";
            body = "§7Every page in this tome was written by someone who paid for it.\n\n" +
                    "Choose a chapter on the left. Start with §cBeginnings§7 if the altar is still new to you, " +
                    "or with §cHearts§7 if you already know what a soul network costs.§r\n\n" +
                    "§8Pages about things you have not met yet are smeared with blood. Find them, and the tome remembers.";
        }

        gg.drawString(this.font, heading, x, top, INK_DARK, false);
        gg.fill(x, top + 11, x + Math.min(PAGE_W, this.font.width(heading) + 12), top + 12, RULE);
        if (locked) smudge(gg, x - 2, top - 2, this.font.width(heading) + 6, 13, heading.hashCode());
        int y = top + 17;

        if (model != null) {
            modelRect = new Rect(x + (PAGE_W - MODEL_H) / 2, y, MODEL_H, MODEL_H);
            drawModel(gg, model, modelRect, locked || !subjectKnown(model), partial);
            y += MODEL_H + 3;
        }

        int footerY = bottom - 2;
        int itemsHeight = locked ? 0 : recipe != null ? recipeHeight(recipe) + 8 : items.isEmpty() ? 0 : rowsFor(items.size()) * (ICON + 4) + 8;
        int textBottom = footerY - 4 - itemsHeight;
        int maxLines = Math.max(1, (textBottom - y) / LINE_HEIGHT);

        if (locked) {
            for (int i = 0; i < Math.min(maxLines - 2, 6); i++) smudge(gg, x, y + i * 12, PAGE_W - (i % 3) * 18, 11, heading.hashCode() + i * 31);
            int noteY = y + Math.min(maxLines - 2, 6) * 12 + 2;
            for (FormattedCharSequence line : this.font.split(Component.literal("The tome does not remember this yet."), PAGE_W)) {
                gg.drawString(this.font, line, x, noteY, FADED, false);
                noteY += LINE_HEIGHT;
            }
        } else {
            List<FormattedCharSequence> lines = this.font.split(ink(body), PAGE_W);
            textScroll = Mth.clamp(textScroll, 0, Math.max(0, lines.size() - maxLines));
            long elapsed = Util.getMillis() - revealStart;
            gg.enableScissor(x, y, x + PAGE_W + 4, y + maxLines * LINE_HEIGHT);
            int writing = -1;
            for (int i = 0; i < maxLines && i + textScroll < lines.size(); i++) {
                float alpha = Mth.clamp((elapsed - i * LINE_DELAY) / (float) LINE_FADE, 0.0F, 1.0F);
                if (alpha <= 0.0F) break;
                if (alpha < 1.0F) writing = i;
                int a = Math.max(8, (int) (alpha * 255.0F));
                gg.drawString(this.font, lines.get(i + textScroll), x, y + i * LINE_HEIGHT, (a << 24) | (INK & 0xFFFFFF), false);
            }
            gg.disableScissor();
            if (writing >= 0) {
                int qx = x + this.font.width(lines.get(writing + textScroll)) + 2;
                int qy = y + writing * LINE_HEIGHT;
                gg.drawString(this.font, "/", qx, qy, INK_DARK, false);
                gg.fill(qx, qy + 7, qx + 2, qy + 8, INK_BRIGHT);
            }
            if (lines.size() > maxLines) drawScrollbar(gg, x + PAGE_W + 3, y, maxLines * LINE_HEIGHT, lines.size(), maxLines, textScroll);

            if (recipe != null) {
                int recipeTop = textBottom + 6;
                gg.fill(x, recipeTop - 4, x + PAGE_W, recipeTop - 3, RULE);
                drawRecipe(gg, recipe, x, recipeTop);
            } else if (!items.isEmpty()) {
                int itemsTop = textBottom + 6;
                gg.fill(x, itemsTop - 4, x + PAGE_W, itemsTop - 3, RULE);
                int perRow = Math.max(1, PAGE_W / (ICON + 4));
                for (int i = 0; i < items.size(); i++) {
                    int ix = x + (i % perRow) * (ICON + 4);
                    int iy = itemsTop + (i / perRow) * (ICON + 4);
                    drawSlot(gg, items.get(i), ix, iy);
                }
            }
        }
        drawFooter(gg, mouseX, mouseY, x, footerY);
    }

    private boolean subjectKnown(BookModel model) {
        if (model.entity() == null) return true;
        return GuideDiscoveries.known("entity:" + model.entity());
    }

    private void drawModel(GuiGraphics gg, BookModel model, Rect rect, boolean silhouette, float partial) {
        RenderSystem.enableBlend();
        gg.setColor(1.0F, 1.0F, 1.0F, 0.85F);
        gg.blit(SEAL, rect.x - 6, rect.y - 6, rect.w + 12, rect.h + 12, 0, 0, 96, 96, 96, 96);
        gg.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        float time = (Util.getMillis() % 3_600_000L) / 50.0F;
        float yaw = spin + (dragging ? 0.0F : time * 1.2F);
        int cx = rect.x + rect.w / 2;
        int cy = rect.y + rect.h / 2;
        gg.enableScissor(rect.x - 4, rect.y - 4, rect.x + rect.w + 4, rect.y + rect.h + 4);
        if (silhouette) RenderSystem.setShaderColor(0.12F, 0.02F, 0.03F, 1.0F);
        if (!model.item().isEmpty()) {
            drawItemModel(gg, model.item(), cx, cy, rect.h * 0.85F, yaw);
        } else {
            Entity subject = model.armour() ? armourStand() : subject(model.entity());
            if (subject != null) {
                subject.tickCount = (int) time;
                float height = Math.max(subject.getBbHeight(), subject.getBbWidth() * 0.8F);
                float scale = Math.max(4.0F, rect.h * 0.8F / Math.max(0.4F, height) * model.scale());
                float facing = 180.0F + yaw;
                subject.setYRot(facing);
                subject.yRotO = facing;
                subject.setXRot(0.0F);
                if (subject instanceof LivingEntity living) {
                    living.yBodyRot = facing;
                    living.yBodyRotO = facing;
                    living.yHeadRot = facing;
                    living.yHeadRotO = facing;
                }
                float feet = cy + subject.getBbHeight() * scale * 0.5F;
                renderSubject(gg, subject, cx, feet, scale);
            }
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        gg.disableScissor();
    }

    private void renderSubject(GuiGraphics gg, Entity subject, float x, float y, float scale) {
        PoseStack pose = gg.pose();
        pose.pushPose();
        pose.translate(x, y, 50.0F);
        pose.mulPoseMatrix(new Matrix4f().scaling(scale, scale, -scale));
        pose.mulPose(new Quaternionf().rotateZ((float) Math.PI).mul(new Quaternionf().rotateX(-0.15F)));
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);
        RenderSystem.runAsFancy(() -> dispatcher.render(subject, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, pose, gg.bufferSource(), LightTexture.FULL_BRIGHT));
        gg.flush();
        dispatcher.setRenderShadow(true);
        pose.popPose();
        Lighting.setupFor3DItems();
    }

    private void drawItemModel(GuiGraphics gg, ItemStack stack, int cx, int cy, float size, float yaw) {
        Minecraft mc = Minecraft.getInstance();
        PoseStack pose = gg.pose();
        pose.pushPose();
        pose.translate(cx, cy, 150.0F);
        pose.scale(size, -size, size);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.ZP.rotationDegrees(-30.0F));
        Lighting.setupFor3DItems();
        mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, gg.bufferSource(), mc.level, 0);
        gg.flush();
        Lighting.setupForFlatItems();
        pose.popPose();
    }

    @Nullable
    private Entity subject(@Nullable ResourceLocation id) {
        if (id == null || Minecraft.getInstance().level == null) return null;
        return subjects.computeIfAbsent(id, key -> BuiltInRegistries.ENTITY_TYPE.get(key).create(Minecraft.getInstance().level));
    }

    @Nullable
    private ArmorStand armourStand() {
        if (armourStand != null || Minecraft.getInstance().level == null) return armourStand;
        ArmorStand stand = new ArmorStand(EntityType.ARMOR_STAND, Minecraft.getInstance().level);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("ShowArms", true);
        tag.putBoolean("NoBasePlate", true);
        stand.readAdditionalSaveData(tag);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.HELM_OF_BLOODSIGHT.get()));
        stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.BREASTPLATE_OF_FURY.get()));
        stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.HUNTERS_GREAVES.get()));
        stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.BOOTS_OF_THE_FROSTBLOOD.get()));
        armourStand = stand;
        return stand;
    }

    private void smudge(GuiGraphics gg, int x, int y, int w, int h, int seed) {
        RenderSystem.enableBlend();
        int u = Math.floorMod(seed, 64);
        gg.blit(SMUDGE, x, y, w, h, u, 0, 64, 16, 128, 16);
    }

    private void drawTurn(GuiGraphics gg) {
        long since = Util.getMillis() - turnStart;
        if (since >= TURN_TIME) return;
        float t = since / (float) TURN_TIME;
        int spine = leftPos + 181;
        int pageWidth = 165;
        int top = topPos + 12, bottom = topPos + 220;
        float fold = turnDir > 0 ? Mth.cos(t * Mth.PI * 0.5F) : Mth.sin(t * Mth.PI * 0.5F);
        int width = (int) (pageWidth * fold);
        if (width <= 0) return;
        gg.fillGradient(spine, top, spine + width, bottom, 0xFFE2CCA0, 0xFFC8AE82);
        gg.fill(spine + width - 1, top, spine + width, bottom, 0xFF8A6A52);
    }

    private int recipeHeight(BookRecipes.View recipe) {
        if (recipe.kind() != BookRecipes.Kind.CRAFTING) return SLOT;
        int count = (recipe.inputs().size() + recipe.gridWidth() - 1) / Math.max(1, recipe.gridWidth());
        return Math.max(1, count) * SLOT;
    }

    private void drawRecipe(GuiGraphics gg, BookRecipes.View recipe, int x, int top) {
        long tick = Minecraft.getInstance().level == null ? 0L : Minecraft.getInstance().level.getGameTime();
        int height = recipeHeight(recipe);
        int cursor = x + 1;
        if (recipe.kind() == BookRecipes.Kind.CRAFTING) {
            int columns = Math.max(1, recipe.gridWidth());
            for (int i = 0; i < recipe.inputs().size(); i++) {
                drawSlot(gg, BookRecipes.cycle(recipe.inputs().get(i), tick), cursor + (i % columns) * SLOT, top + (i / columns) * SLOT);
            }
            cursor += columns * SLOT + 6;
        } else {
            for (int i = 0; i < recipe.inputs().size(); i++) {
                if (i > 0) {
                    drawGlyph(gg, "+", cursor, top, height);
                    cursor += 12;
                }
                drawSlot(gg, BookRecipes.cycle(recipe.inputs().get(i), tick), cursor, top);
                cursor += SLOT + 2;
            }
            cursor += 2;
        }
        drawGlyph(gg, "→", cursor, top, height);
        cursor += 16;
        int outputY = top + (height - SLOT) / 2;
        gg.fill(cursor - 2, outputY - 2, cursor + ICON + 2, outputY + ICON + 2, 0x40801818);
        drawSlot(gg, recipe.output(), cursor, outputY);
    }

    private void drawSlot(GuiGraphics gg, ItemStack stack, int x, int y) {
        gg.fill(x - 1, y - 1, x + ICON + 1, y + ICON + 1, 0x26401010);
        if (stack.isEmpty()) return;
        gg.renderItem(stack, x, y);
        gg.renderItemDecorations(this.font, stack, x, y);
        itemHits.add(new ItemHit(new Rect(x, y, ICON, ICON), stack));
    }

    private void drawGlyph(GuiGraphics gg, String glyph, int x, int top, int height) {
        gg.drawString(this.font, glyph, x + 2, top + (height - 8) / 2, INK_BRIGHT, false);
    }

    private int rowsFor(int count) {
        int perRow = Math.max(1, PAGE_W / (ICON + 4));
        return (count + perRow - 1) / perRow;
    }

    private void drawFooter(GuiGraphics gg, int mouseX, int mouseY, int x, int y) {
        prevRect = Rect.EMPTY;
        nextRect = Rect.EMPTY;
        if (entry == null) return;
        int total = entry.pages().size();
        String indicator = (page + 1) + " / " + total;
        int centre = x + PAGE_W / 2;
        gg.drawString(this.font, indicator, centre - this.font.width(indicator) / 2, y, FADED, false);
        if (page > 0) {
            prevRect = new Rect(x, y - 3, 14, 13);
            drawArrow(gg, prevRect, "‹", mouseX, mouseY);
        }
        if (page < total - 1) {
            nextRect = new Rect(x + PAGE_W - 14, y - 3, 14, 13);
            drawArrow(gg, nextRect, "›", mouseX, mouseY);
        }
    }

    private void drawArrow(GuiGraphics gg, Rect rect, String glyph, int mouseX, int mouseY) {
        boolean hovered = rect.contains(mouseX, mouseY);
        if (hovered) gg.fill(rect.x, rect.y, rect.x + rect.w, rect.y + rect.h, HOVER);
        int w = this.font.width(glyph);
        gg.drawString(this.font, glyph, rect.x + (rect.w - w) / 2, rect.y + 3, hovered ? INK_BRIGHT : INK, false);
    }

    private void drawScrollbar(GuiGraphics gg, int x, int y, int height, int total, int visible, int scroll) {
        gg.fill(x, y, x + 1, y + height, 0x40401010);
        int barHeight = Math.max(10, height * visible / total);
        int range = height - barHeight;
        int offset = total == visible ? 0 : range * scroll / (total - visible);
        gg.fill(x - 1, y + offset, x + 2, y + offset + barHeight, RULE);
    }

    private String trim(String text, int maxWidth) {
        if (this.font.width(text) <= maxWidth) return text;
        return this.font.plainSubstrByWidth(text, maxWidth - this.font.width("...")) + "...";
    }

    private static int inkColour(char code) {
        return switch (code) {
            case 'f' -> 0x3C080C;
            case '8' -> 0x8A6A52;
            case '6' -> 0x8A5A08;
            case 'e' -> 0x9A6A10;
            case 'c' -> 0xA01818;
            case '4' -> 0x7A0808;
            case 'd' -> 0x8A2A8A;
            case '5' -> 0x5A1A6A;
            case '3' -> 0x1A5A5A;
            case 'b' -> 0x2A6A8A;
            case 'a' -> 0x2A6A1A;
            case '2' -> 0x2A5A1A;
            case '9' -> 0x2A3A9A;
            case '1' -> 0x1A1A6A;
            case '0' -> 0x1A0A0A;
            default -> INK & 0xFFFFFF;
        };
    }

    private static Component ink(String text) {
        MutableComponent out = Component.empty();
        Style style = Style.EMPTY.withColor(TextColor.fromRgb(INK & 0xFFFFFF));
        StringBuilder run = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '§' && i + 1 < text.length()) {
                if (run.length() > 0) {
                    out.append(Component.literal(run.toString()).withStyle(style));
                    run.setLength(0);
                }
                char code = Character.toLowerCase(text.charAt(++i));
                if (code == 'r') style = Style.EMPTY.withColor(TextColor.fromRgb(INK & 0xFFFFFF));
                else if (code == 'l') style = style.withBold(true);
                else if (code == 'o') style = style.withItalic(true);
                else if (code == 'n') style = style.withUnderlined(true);
                else if ("0123456789abcdef".indexOf(code) >= 0) style = Style.EMPTY.withColor(TextColor.fromRgb(inkColour(code)));
                continue;
            }
            run.append(ch);
        }
        if (run.length() > 0) out.append(Component.literal(run.toString()).withStyle(style));
        return out;
    }

    @Nullable
    private Target linkFor(ItemStack stack) {
        if (stack.isEmpty()) return null;
        List<BookCategory> categories = BloodGuide.categories();
        if (linkSource != categories) {
            links.clear();
            for (BookCategory c : categories) {
                for (BookEntry e : c.entries()) links.putIfAbsent(e.icon().getItem(), new Target(c, e));
            }
            linkSource = categories;
        }
        Target target = links.get(stack.getItem());
        return target == null || target.entry() == entry ? null : target;
    }

    private void open(Target target) {
        click(1);
        if (target.category() != category) listScroll = 0;
        category = target.category();
        entry = target.entry();
        page = 0;
        textScroll = 0;
        resetReveal();
    }

    @Override
    public void removed() {
        lastCategory = category == null ? null : category.name();
        lastEntry = entry == null ? null : entry.name();
        lastPage = page;
        super.removed();
    }

    private void restore() {
        if (lastCategory == null) return;
        for (BookCategory c : BloodGuide.categories()) {
            if (!c.name().equals(lastCategory)) continue;
            category = c;
            if (lastEntry == null) return;
            for (BookEntry e : c.entries()) {
                if (e.name().equals(lastEntry)) {
                    entry = e;
                    page = Mth.clamp(lastPage, 0, e.pages().size() - 1);
                    return;
                }
            }
            return;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (modelRect.contains((int) mouseX, (int) mouseY)) {
                dragging = true;
                lastDragX = mouseX;
                return true;
            }
            for (Row row : rows) {
                if (row.rect == null || !row.rect.contains((int) mouseX, (int) mouseY)) continue;
                BookCategory previous = category;
                click(1);
                if (row.category == null) {
                    category = null;
                    entry = null;
                } else {
                    category = row.category;
                    entry = row.entry;
                }
                page = 0;
                textScroll = 0;
                spin = 0.0F;
                if (category != previous) listScroll = 0;
                resetReveal();
                return true;
            }
            for (ItemHit hit : itemHits) {
                if (!hit.rect.contains((int) mouseX, (int) mouseY)) continue;
                Target target = linkFor(hit.stack);
                if (target != null) {
                    open(target);
                    return true;
                }
            }
            if (prevRect.contains((int) mouseX, (int) mouseY)) {
                turn(-1);
                return true;
            }
            if (nextRect.contains((int) mouseX, (int) mouseY)) {
                turn(1);
                return true;
            }
            if (mouseX > leftPos + RIGHT_X - 6) {
                revealStart = 0L;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            float time = (Util.getMillis() % 3_600_000L) / 50.0F;
            if (lastDragX == mouseX && spin == 0.0F) spin = time * 1.2F;
            spin += (float) (mouseX - lastDragX) * 2.5F;
            lastDragX = mouseX;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging) {
            dragging = false;
            float time = (Util.getMillis() % 3_600_000L) / 50.0F;
            spin -= time * 1.2F;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX < leftPos + RIGHT_X - 6) listScroll = Math.max(0, listScroll - (int) Math.signum(delta));
        else textScroll = Math.max(0, textScroll - (int) Math.signum(delta));
        revealStart = 0L;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 263) {
            turn(-1);
            return true;
        }
        if (keyCode == 262) {
            turn(1);
            return true;
        }
        if (keyCode == 259) {
            click(-1);
            if (entry != null) entry = null;
            else if (category != null) category = null;
            else this.onClose();
            page = 0;
            textScroll = 0;
            resetReveal();
            return true;
        }
        if (keyCode == 32) {
            revealStart = 0L;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void turn(int direction) {
        if (entry == null) return;
        int next = Mth.clamp(page + direction, 0, entry.pages().size() - 1);
        if (next == page) return;
        page = next;
        textScroll = 0;
        spin = 0.0F;
        click(direction);
        resetReveal();
    }

    private void click(int direction) {
        turnStart = Util.getMillis();
        turnDir = direction >= 0 ? 1 : -1;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F, 0.6F));
    }

    private static final class Row {
        private final String label;
        private final ItemStack icon;
        @Nullable
        private final BookCategory category;
        @Nullable
        private final BookEntry entry;
        @Nullable
        private Rect rect;

        private Row(String label, ItemStack icon, @Nullable BookCategory category, @Nullable BookEntry entry) {
            this.label = label;
            this.icon = icon;
            this.category = category;
            this.entry = entry;
        }
    }

    private record ItemHit(Rect rect, ItemStack stack) {
    }

    private record Target(BookCategory category, BookEntry entry) {
    }

    private record Rect(int x, int y, int w, int h) {
        private static final Rect EMPTY = new Rect(0, 0, 0, 0);

        private boolean contains(int mouseX, int mouseY) {
            return w > 0 && h > 0 && mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        }
    }
}
