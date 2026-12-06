package dev.cosmo.visuals.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Turns a world position into GUI coordinates (first person only).
 * Pure maths from the player's eye position and view angles: no render hooks needed.
 */
public final class Projection {
    private Projection() {}

    /** out[0] = x, out[1] = y (GUI pixels), out[2] = distance in front of the camera */
    public static boolean toScreen(Minecraft mc, float partial, double wx, double wy, double wz, float[] out) {
        LocalPlayer p = mc.player;
        if (p == null) return false;

        Vec3 eye = p.getEyePosition(partial);
        double dx = wx - eye.x;
        double dy = wy - eye.y;
        double dz = wz - eye.z;

        double yaw = Math.toRadians(p.getViewYRot(partial));
        double pitch = Math.toRadians(p.getViewXRot(partial));
        double cy = Math.cos(yaw), sy = Math.sin(yaw);
        double cp = Math.cos(pitch), sp = Math.sin(pitch);

        // camera basis: forward, right, up
        double fx = -sy * cp, fy = -sp, fz = cy * cp;
        double rx = -cy, rz = -sy;
        double ux = -rz * fy, uy = rz * fx - rx * fz, uz = rx * fy;

        double zc = dx * fx + dy * fy + dz * fz;
        if (zc < 0.1) return false;
        double xc = dx * rx + dz * rz;
        double yc = dx * ux + dy * uy + dz * uz;

        double th = Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
        int gw = mc.getWindow().getGuiScaledWidth();
        int gh = mc.getWindow().getGuiScaledHeight();
        double aspect = (double) gw / (double) gh;

        double nx = xc / (zc * th * aspect);
        double ny = yc / (zc * th);
        if (Math.abs(nx) > 1.6 || Math.abs(ny) > 1.6) return false;

        out[0] = (float) ((nx * 0.5 + 0.5) * gw);
        out[1] = (float) ((0.5 - ny * 0.5) * gh);
        out[2] = (float) zc;
        return true;
    }

    /** how many GUI pixels one block is tall at the given distance */
    public static float pixelsPerBlock(Minecraft mc, float distance) {
        double th = Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
        int gh = mc.getWindow().getGuiScaledHeight();
        return (float) (gh / (2.0 * th * Math.max(0.1f, distance)));
    }
}
