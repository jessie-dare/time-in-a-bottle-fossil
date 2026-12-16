package com.haoict.tiab.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.haoict.tiab.entities.TimeAcceleratorEntity;

/**
 * Renders the current time rate ("x2", "x4", ...) on all six faces of the
 * invisible {@link TimeAcceleratorEntity}, in the style of the original
 * mod's floating label.
 */
public class RenderTimeAccelerator extends Render {

    private static final float FACE_OFFSET = 0.51F;
    private static final float TANGENT_OFFSET = 0.064F;
    private static final float SCALE = 0.02F;

    public RenderTimeAccelerator() {
        this.shadowSize = 0F;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null; // nothing to bind, the label is drawn with the font renderer
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
        if (!(entity instanceof TimeAcceleratorEntity)) {
            return;
        }
        TimeAcceleratorEntity accelerator = (TimeAcceleratorEntity) entity;
        String text = "x" + accelerator.getClientTimeRate();
        Minecraft minecraft = Minecraft.getMinecraft();
        int halfTextWidth = minecraft.fontRenderer.getStringWidth(text) / 2;

        // In 1.7.10 RenderManager passes camera-relative coordinates, so the
        // entity offset has to be applied here.
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        boolean lightingEnabled = GL11.glIsEnabled(GL11.GL_LIGHTING);
        if (lightingEnabled) {
            GL11.glDisable(GL11.GL_LIGHTING);
        }

        // Front (+Z)
        drawFace(minecraft, text, halfTextWidth, 0F, TANGENT_OFFSET, FACE_OFFSET, 0F, 0F, 1F, 0F);
        // Back (-Z)
        drawFace(minecraft, text, halfTextWidth, 0F, TANGENT_OFFSET, -FACE_OFFSET, 180F, 0F, 1F, 0F);
        // Right (+X)
        drawFace(minecraft, text, halfTextWidth, FACE_OFFSET, TANGENT_OFFSET, 0F, 90F, 0F, 1F, 0F);
        // Left (-X)
        drawFace(minecraft, text, halfTextWidth, -FACE_OFFSET, TANGENT_OFFSET, 0F, -90F, 0F, 1F, 0F);
        // Top (+Y): -90 about X points the glyph normal (+Z) outward (+Y)
        drawFace(minecraft, text, halfTextWidth, 0F, FACE_OFFSET, -TANGENT_OFFSET, -90F, 1F, 0F, 0F);
        // Bottom (-Y): +90 about X points the glyph normal (+Z) outward (-Y)
        drawFace(minecraft, text, halfTextWidth, 0F, -FACE_OFFSET, TANGENT_OFFSET, 90F, 1F, 0F, 0F);

        if (lightingEnabled) {
            GL11.glEnable(GL11.GL_LIGHTING);
        }
        GL11.glPopMatrix();
    }

    private void drawFace(Minecraft minecraft, String text, int halfTextWidth, float offsetX, float offsetY,
        float offsetZ, float rotationDegrees, float rotationAxisX, float rotationAxisY, float rotationAxisZ) {
        GL11.glPushMatrix();
        GL11.glTranslatef(offsetX, offsetY, offsetZ);
        if (rotationDegrees != 0F) {
            GL11.glRotatef(rotationDegrees, rotationAxisX, rotationAxisY, rotationAxisZ);
        }
        GL11.glScalef(SCALE, -SCALE, SCALE);
        minecraft.fontRenderer.drawString(text, -halfTextWidth, 0, 0xFFFFFF);
        GL11.glPopMatrix();
    }
}
