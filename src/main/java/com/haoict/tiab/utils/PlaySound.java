package com.haoict.tiab.utils;

import net.minecraft.world.World;

/**
 * Plays note block harp sounds when upgrading the time accelerator.
 * Pitch values follow the legacy note table (same as the original mod).
 */
public final class PlaySound {

    public static void playNoteBlockHarpSound(World world, double x, double y, double z, String note) {
        // https://minecraft.gamepedia.com/Note_Block
        float pitch;
        switch (note) {
            // Octave 1
            case "F#":
                pitch = 0.5F;
                break;
            case "G":
                pitch = 0.529732F;
                break;
            case "G#":
                pitch = 0.561231F;
                break;
            case "A":
                pitch = 0.594604F;
                break;
            case "A#":
                pitch = 0.629961F;
                break;
            case "B":
                pitch = 0.667420F;
                break;
            case "C":
                pitch = 0.707107F;
                break;
            case "C#":
                pitch = 0.749154F;
                break;
            case "D":
                pitch = 0.793701F;
                break;
            case "D#":
                pitch = 0.840896F;
                break;
            case "E":
                pitch = 0.890899F;
                break;
            case "F":
                pitch = 0.943874F;
                break;

            // Octave 2
            case "F#2":
                pitch = 1F;
                break;
            case "G2":
                pitch = 1.059463F;
                break;
            case "G#2":
                pitch = 1.122462F;
                break;
            case "A2":
                pitch = 1.189207F;
                break;
            case "A#2":
                pitch = 1.259921F;
                break;
            case "B2":
                pitch = 1.334840F;
                break;
            case "C2":
                pitch = 1.414214F;
                break;
            case "C#2":
                pitch = 1.498307F;
                break;
            case "D2":
                pitch = 1.587401F;
                break;
            case "D#2":
                pitch = 1.681793F;
                break;
            case "E2":
                pitch = 1.781797F;
                break;
            case "F2":
                pitch = 1.887749F;
                break;
            case "F#3":
                pitch = 2F;
                break;

            default:
                // Unknown note - play nothing, just like the original implementation
                return;
        }
        world.playSoundEffect(x, y, z, "note.harp", 0.5F, pitch);
    }

    private PlaySound() {}
}
